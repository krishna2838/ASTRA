package com.astra.app.data.remote

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.astra.app.AstraApplication
import com.astra.app.BuildConfig
import com.astra.app.worker.HydrationReminderWorker
import com.astra.app.worker.TaskReminderScheduler
import com.astra.app.worker.WindDownReminderWorker
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

sealed interface AuthState {
    data object Loading : AuthState
    data class Authenticated(
        val userId: String,
        val email: String,
        val name: String,
        val avatarUrl: String?
    ) : AuthState

    data object Guest : AuthState
    data object Unauthenticated : AuthState
}

@Serializable
private data class SupabaseProfileUpsert(
    val id: String,
    val email: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("updated_at") val updatedAt: String
)

object AuthRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    @Volatile
    private var observerJob: Job? = null

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        UserSessionManager.ensureInitialized(appContext)

        if (observerJob?.isActive == true) return
        val client = SupabaseManager.clientOrNull()
        if (client == null) {
            scope.launch {
                resolveOfflineFallbackState(appContext)
            }
            return
        }

        observerJob = scope.launch {
            client.auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Initializing -> {
                        if (_authState.value !is AuthState.Authenticated && _authState.value !is AuthState.Guest) {
                            _authState.value = AuthState.Loading
                        }
                    }

                    is SessionStatus.Authenticated -> {
                        val user = status.session.user ?: client.auth.currentUserOrNull()
                        if (user != null) {
                            activateSupabaseUser(
                                appContext = appContext,
                                user = user,
                                fallbackName = null,
                                fallbackAvatar = null
                            )
                        } else {
                            resolveOfflineFallbackState(appContext)
                        }
                    }

                    is SessionStatus.RefreshFailure -> {
                        // Keep returning Google users signed into their cached profile if offline
                        resolveOfflineFallbackState(appContext)
                    }

                    is SessionStatus.NotAuthenticated -> {
                        val lastMode = UserSessionManager.getLastAuthMode(appContext)
                        val activeNow = client.auth.currentUserOrNull()
                        if (activeNow != null) {
                            activateSupabaseUser(
                                appContext = appContext,
                                user = activeNow,
                                fallbackName = null,
                                fallbackAvatar = null
                            )
                        } else if (lastMode == AuthMode.GUEST && !status.isSignOut) {
                            switchAppUser(appContext, UserSessionManager.GUEST_USER_ID)
                            _authState.value = AuthState.Guest
                        } else {
                            _authState.value = AuthState.Unauthenticated
                        }
                    }
                }
            }
        }
    }

    private suspend fun resolveOfflineFallbackState(appContext: Context) {
        when (UserSessionManager.getLastAuthMode(appContext)) {
            AuthMode.GOOGLE -> {
                val cached = UserSessionManager.getCachedGoogleUser(appContext)
                if (cached != null) {
                    switchAppUser(appContext, cached.userId)
                    _authState.value = AuthState.Authenticated(
                        userId = cached.userId,
                        email = cached.email,
                        name = cached.name,
                        avatarUrl = cached.avatarUrl
                    )
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            }

            AuthMode.GUEST -> {
                UserSessionManager.saveGuestMode(appContext)
                switchAppUser(appContext, UserSessionManager.GUEST_USER_ID)
                _authState.value = AuthState.Guest
            }

            AuthMode.NONE -> {
                _authState.value = AuthState.Unauthenticated
            }
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<AuthState.Authenticated> {
        val appContext = activityContext.applicationContext
        val client = SupabaseManager.clientOrNull()
            ?: return Result.failure(IllegalStateException("Supabase is not configured in local.properties."))
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim().removeSurrounding("\"")
        if (webClientId.isBlank()) {
            return Result.failure(IllegalStateException("GOOGLE_WEB_CLIENT_ID is missing in local.properties."))
        }

        return runCatching {
            val rawNonce = UUID.randomUUID().toString()
            val hashedNonce = sha256Hex(rawNonce)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .setNonce(hashedNonce)
                .build()

            val credentialRequest = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = try {
                withContext(Dispatchers.Main) {
                    credentialManager.getCredential(
                        context = activityContext,
                        request = credentialRequest
                    )
                }
            } catch (primaryErr: GetCredentialException) {
                if (primaryErr is GetCredentialCancellationException) {
                    throw primaryErr
                }
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .setNonce(hashedNonce)
                    .build()
                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()
                withContext(Dispatchers.Main) {
                    credentialManager.getCredential(
                        context = activityContext,
                        request = fallbackRequest
                    )
                }
            }

            val credential = result.credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                throw IllegalStateException("Unexpected credential type returned by Google Sign-In.")
            }

            val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleCredential.idToken

            client.auth.signInWith(IDToken) {
                this.idToken = idToken
                this.provider = Google
                this.nonce = rawNonce
            }

            val user = client.auth.currentUserOrNull()
                ?: throw IllegalStateException("Google authentication succeeded, but Supabase user session was empty.")

            val googleDisplayName = googleCredential.displayName
            val googleAvatar = googleCredential.profilePictureUri?.toString()
            val authUser = activateSupabaseUser(
                appContext = appContext,
                user = user,
                fallbackName = googleDisplayName,
                fallbackAvatar = googleAvatar
            )

            // Upsert distinct cloud profile row for this user
            runCatching {
                client.postgrest["profiles"].upsert(
                    SupabaseProfileUpsert(
                        id = authUser.userId,
                        email = authUser.email,
                        fullName = authUser.name,
                        avatarUrl = authUser.avatarUrl,
                        updatedAt = Instant.now().toString()
                    )
                )
            }

            authUser
        }.recoverCatching { err ->
            val msg = when (err) {
                is GetCredentialCancellationException -> "Google Sign-In was cancelled."
                else -> "${err.javaClass.simpleName}: ${err.message ?: "Google Sign-In failed."}"
            }
            throw IllegalStateException(msg, err)
        }
    }

    suspend fun continueAsGuest(context: Context): AuthState.Guest {
        val appContext = context.applicationContext
        UserSessionManager.saveGuestMode(appContext)
        switchAppUser(appContext, UserSessionManager.GUEST_USER_ID)
        val guest = AuthState.Guest
        _authState.value = guest
        return guest
    }

    suspend fun signOut(context: Context) {
        val appContext = context.applicationContext

        // 1. Cancel user-specific WorkManager jobs cleanly before switching database
        runCatching { HydrationReminderWorker.cancel(appContext) }
        runCatching { WindDownReminderWorker.cancel(appContext) }
        runCatching { TaskReminderScheduler.cancelAll(appContext) }

        // 2. Sign out from Supabase Auth
        runCatching {
            SupabaseManager.clientOrNull()?.auth?.signOut()
        }

        // 3. Clear Android Credential Manager state so next login always opens account chooser
        runCatching {
            CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest())
        }

        // 4. Reset session mode and switch database container away from previous user
        UserSessionManager.clearSessionOnSignOut(appContext)
        switchAppUser(appContext, UserSessionManager.GUEST_USER_ID)
        _authState.value = AuthState.Unauthenticated
    }

    private suspend fun activateSupabaseUser(
        appContext: Context,
        user: UserInfo,
        fallbackName: String?,
        fallbackAvatar: String?
    ): AuthState.Authenticated {
        val meta: JsonObject? = user.userMetadata
        val email = user.email.orEmpty()
        val fullName = meta?.stringField("full_name")
            ?: meta?.stringField("name")
            ?: fallbackName?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@").takeIf { it.isNotBlank() }
            ?: "ASTRA Athlete"
        val avatarUrl = meta?.stringField("avatar_url")
            ?: meta?.stringField("picture")
            ?: fallbackAvatar?.takeIf { it.isNotBlank() }

        UserSessionManager.saveGoogleSession(
            context = appContext,
            userId = user.id,
            email = email,
            name = fullName,
            avatarUrl = avatarUrl
        )
        UserSessionManager.markOnboardingCompleted(appContext, user.id)
        switchAppUser(appContext, user.id)

        val authenticated = AuthState.Authenticated(
            userId = user.id,
            email = email,
            name = fullName,
            avatarUrl = avatarUrl
        )
        _authState.value = authenticated
        return authenticated
    }

    private suspend fun switchAppUser(appContext: Context, userId: String) {
        val app = appContext as? AstraApplication ?: return
        app.switchActiveUser(userId)
    }

    private fun JsonObject.stringField(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotBlank() }

    private fun sha256Hex(raw: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
