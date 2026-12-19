package com.astra.app.data.remote

import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.astra.app.AstraApplication
import com.astra.app.BuildConfig
import com.astra.app.worker.HydrationReminderWorker
import com.astra.app.worker.MealReminderWorker
import com.astra.app.worker.TaskReminderScheduler
import com.astra.app.worker.WindDownReminderWorker
import com.astra.app.worker.WorkoutReminderWorker
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import io.github.jan.supabase.auth.SignOutScope
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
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

internal class AuthSessionStateMachine(
    private val getPersistedMode: () -> AuthMode,
    private val setPersistedMode: (AuthMode) -> Unit,
    private val clearPersistedGoogleSession: () -> Unit,
    private val onSwitchUserDb: suspend (String) -> Unit
) {
    private val _state = MutableStateFlow<AuthState>(AuthState.Loading)
    val state: StateFlow<AuthState> = _state.asStateFlow()
    private val mutex = Mutex()

    suspend fun onAuthenticated(authenticated: AuthState.Authenticated) = mutex.withLock {
        setPersistedMode(AuthMode.GOOGLE)
        onSwitchUserDb(authenticated.userId)
        _state.value = authenticated
    }

    suspend fun continueAsGuest(): AuthState.Guest = mutex.withLock {
        // Persist GUEST BEFORE updating state so any concurrent sessionStatus emission sees GUEST immediately
        setPersistedMode(AuthMode.GUEST)
        onSwitchUserDb(UserSessionManager.GUEST_USER_ID)
        val guest = AuthState.Guest
        _state.value = guest
        guest
    }

    suspend fun signOut(
        cancelWorkers: () -> Unit = {},
        localSignOut: suspend () -> Unit = {},
        clearCredentials: suspend () -> Unit = {}
    ) {
        mutex.withLock {
            clearPersistedGoogleSession()
            setPersistedMode(AuthMode.NONE)
            onSwitchUserDb(UserSessionManager.GUEST_USER_ID)
            _state.value = AuthState.Unauthenticated
        }

        cancelWorkers()
        runCatching {
            withTimeout(1_500L) {
                localSignOut()
            }
        }
        runCatching {
            withTimeout(1_500L) {
                clearCredentials()
            }
        }
    }

    suspend fun handleSessionStatus(
        status: SessionStatus,
        onSupabaseUser: suspend (UserInfo) -> AuthState.Authenticated,
        onOfflineFallback: suspend () -> AuthState
    ) {
        when (status) {
            is SessionStatus.Initializing -> mutex.withLock {
                val current = _state.value
                val mode = getPersistedMode()
                if (current !is AuthState.Authenticated && current !is AuthState.Guest && mode != AuthMode.GUEST) {
                    _state.value = AuthState.Loading
                }
            }

            is SessionStatus.Authenticated -> {
                val user = status.session.user
                if (user != null) {
                    val authed = onSupabaseUser(user)
                    mutex.withLock {
                        setPersistedMode(AuthMode.GOOGLE)
                        onSwitchUserDb(authed.userId)
                        _state.value = authed
                    }
                } else {
                    val fallback = onOfflineFallback()
                    mutex.withLock {
                        if (_state.value is AuthState.Guest || getPersistedMode() == AuthMode.GUEST) {
                            onSwitchUserDb(UserSessionManager.GUEST_USER_ID)
                            _state.value = AuthState.Guest
                        } else {
                            _state.value = fallback
                        }
                    }
                }
            }

            is SessionStatus.RefreshFailure -> mutex.withLock {
                if (_state.value is AuthState.Guest || getPersistedMode() == AuthMode.GUEST) {
                    onSwitchUserDb(UserSessionManager.GUEST_USER_ID)
                    _state.value = AuthState.Guest
                } else {
                    _state.value = onOfflineFallback()
                }
            }

            is SessionStatus.NotAuthenticated -> mutex.withLock {
                val mode = getPersistedMode()
                if (_state.value is AuthState.Guest || mode == AuthMode.GUEST) {
                    // Protect explicit Guest choice even when a delayed NotAuthenticated(isSignOut = true) arrives
                    onSwitchUserDb(UserSessionManager.GUEST_USER_ID)
                    _state.value = AuthState.Guest
                } else {
                    val fallback = onOfflineFallback()
                    if (fallback !is AuthState.Guest) {
                        _state.value = AuthState.Unauthenticated
                    }
                }
            }
        }
    }

    suspend fun applyOfflineFallback(resolve: suspend () -> AuthState) = mutex.withLock {
        if (_state.value is AuthState.Guest || getPersistedMode() == AuthMode.GUEST) {
            onSwitchUserDb(UserSessionManager.GUEST_USER_ID)
            _state.value = AuthState.Guest
        } else {
            _state.value = resolve()
        }
    }
}

object AuthRepository {

    private const val TAG = "AuthRepository"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var appContextRef: Context? = null

    private val stateMachine = AuthSessionStateMachine(
        getPersistedMode = {
            appContextRef?.let { UserSessionManager.getLastAuthMode(it) } ?: AuthMode.NONE
        },
        setPersistedMode = { mode ->
            appContextRef?.let { ctx ->
                when (mode) {
                    AuthMode.GUEST -> UserSessionManager.saveGuestMode(ctx)
                    AuthMode.NONE -> UserSessionManager.clearSessionOnSignOut(ctx)
                    AuthMode.GOOGLE -> Unit // Full Google user metadata saved via UserSessionManager.saveGoogleSession
                }
            }
        },
        clearPersistedGoogleSession = {
            appContextRef?.let { UserSessionManager.clearSessionOnSignOut(it) }
        },
        onSwitchUserDb = { userId ->
            appContextRef?.let { switchAppUser(it, userId) }
        }
    )

    val authState: StateFlow<AuthState> = stateMachine.state

    @Volatile
    private var observerJob: Job? = null

    fun initialize(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext
        UserSessionManager.ensureInitialized(appContext)

        if (observerJob?.isActive == true) return
        val client = SupabaseManager.clientOrNull()
        if (client == null) {
            scope.launch {
                stateMachine.applyOfflineFallback { resolveOfflineFallbackState(appContext) }
            }
            return
        }

        observerJob = scope.launch {
            client.auth.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.NotAuthenticated -> {
                        val activeNow = if (
                            authState.value !is AuthState.Guest &&
                            UserSessionManager.getLastAuthMode(appContext) != AuthMode.GUEST
                        ) {
                            client.auth.currentUserOrNull()
                        } else {
                            null
                        }
                        if (activeNow != null) {
                            val authed = buildAndActivateSupabaseUser(
                                appContext = appContext,
                                user = activeNow,
                                fallbackName = null,
                                fallbackAvatar = null
                            )
                            stateMachine.onAuthenticated(authed)
                        } else {
                            stateMachine.handleSessionStatus(
                                status = status,
                                onSupabaseUser = { user ->
                                    buildAndActivateSupabaseUser(appContext, user, null, null)
                                },
                                onOfflineFallback = { resolveOfflineFallbackState(appContext) }
                            )
                        }
                    }

                    is SessionStatus.Authenticated -> {
                        val user = status.session.user ?: client.auth.currentUserOrNull()
                        if (user != null) {
                            val authed = buildAndActivateSupabaseUser(
                                appContext = appContext,
                                user = user,
                                fallbackName = null,
                                fallbackAvatar = null
                            )
                            stateMachine.onAuthenticated(authed)
                        } else {
                            stateMachine.applyOfflineFallback { resolveOfflineFallbackState(appContext) }
                        }
                    }

                    else -> {
                        stateMachine.handleSessionStatus(
                            status = status,
                            onSupabaseUser = { user ->
                                buildAndActivateSupabaseUser(appContext, user, null, null)
                            },
                            onOfflineFallback = { resolveOfflineFallbackState(appContext) }
                        )
                    }
                }
            }
        }
    }

    private suspend fun resolveOfflineFallbackState(appContext: Context): AuthState {
        return when (UserSessionManager.getLastAuthMode(appContext)) {
            AuthMode.GOOGLE -> {
                val cached = UserSessionManager.getCachedGoogleUser(appContext)
                if (cached != null) {
                    switchAppUser(appContext, cached.userId)
                    AuthState.Authenticated(
                        userId = cached.userId,
                        email = cached.email,
                        name = cached.name,
                        avatarUrl = cached.avatarUrl
                    )
                } else {
                    AuthState.Unauthenticated
                }
            }

            AuthMode.GUEST -> {
                UserSessionManager.saveGuestMode(appContext)
                switchAppUser(appContext, UserSessionManager.GUEST_USER_ID)
                AuthState.Guest
            }

            AuthMode.NONE -> {
                AuthState.Unauthenticated
            }
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<AuthState.Authenticated> {
        return try {
            val appContext = activityContext.applicationContext
            val hostActivity = activityContext.findComponentActivity()
                ?: return Result.failure(
                    IllegalStateException("Google Sign-In requires an active screen (ComponentActivity).")
                )
            val client = SupabaseManager.clientOrNull()
                ?: return Result.failure(IllegalStateException("Supabase is not configured in local.properties."))
            val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim().removeSurrounding("\"")
            if (webClientId.isBlank()) {
                return Result.failure(IllegalStateException("GOOGLE_WEB_CLIENT_ID is missing in local.properties."))
            }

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

            val credentialManager = CredentialManager.create(hostActivity)
            val (result, usedRawNonce) = try {
                val primaryResponse = withContext(Dispatchers.Main) {
                    credentialManager.getCredential(
                        context = hostActivity,
                        request = credentialRequest
                    )
                }
                primaryResponse to rawNonce
            } catch (primaryNoCred: NoCredentialException) {
                Log.w(TAG, "No authorized GoogleIdOption credential, opening explicit GetSignInWithGoogleOption", primaryNoCred)
                fetchSignInWithGoogleFallback(
                    credentialManager = credentialManager,
                    hostActivity = hostActivity,
                    webClientId = webClientId,
                    rawNonce = rawNonce,
                    hashedNonce = hashedNonce
                )
            } catch (primaryErr: GetCredentialException) {
                if (primaryErr is GetCredentialCancellationException) {
                    throw primaryErr
                }
                Log.w(TAG, "Primary GoogleIdOption failed, falling back to GetSignInWithGoogleOption", primaryErr)
                fetchSignInWithGoogleFallback(
                    credentialManager = credentialManager,
                    hostActivity = hostActivity,
                    webClientId = webClientId,
                    rawNonce = rawNonce,
                    hashedNonce = hashedNonce
                )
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
                if (usedRawNonce != null) {
                    this.nonce = usedRawNonce
                }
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

            // Upsert distinct cloud profile row for this user (non-fatal)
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
            }.onFailure { profileErr ->
                Log.w(TAG, "Profile upsert skipped/failed (${profileErr.javaClass.simpleName})")
            }

            Result.success(authUser)
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            Log.e(TAG, "Google Sign-In failed (${t.javaClass.simpleName})")
            val msg = when (t) {
                is GetCredentialCancellationException -> "Google Sign-In was cancelled."
                else -> "${t.javaClass.simpleName}: ${t.message ?: "Google Sign-In failed."}"
            }
            Result.failure(IllegalStateException(msg, t))
        }
    }

    suspend fun continueAsGuest(context: Context): AuthState.Guest {
        val appContext = context.applicationContext
        appContextRef = appContext
        return stateMachine.continueAsGuest()
    }

    suspend fun signOut(context: Context) {
        val appContext = context.applicationContext
        appContextRef = appContext

        val currentAuth = authState.value
        if (currentAuth is AuthState.Authenticated) {
            CloudSyncManager.cancelPendingSyncForUser(currentAuth.userId)
            val app = appContext as? AstraApplication
            if (app != null && UserSessionManager.hasPendingLocalChanges(appContext, currentAuth.userId)) {
                runCatching {
                    withTimeoutOrNull(3_000L) {
                        CloudSyncManager.pushNow(appContext, currentAuth.userId, app.repository)
                    }
                }
            }
            UserSessionManager.setLastCloudSyncedAtMillis(appContext, currentAuth.userId, 0L)
        }
        CloudSyncManager.resetStateForSignOut()
        LivePlaybackSyncManager.stopAndClearSession()

        stateMachine.signOut(
            cancelWorkers = {
                runCatching { HydrationReminderWorker.cancel(appContext) }
                runCatching { WindDownReminderWorker.cancel(appContext) }
                runCatching { TaskReminderScheduler.cancelAll(appContext) }
            },
            localSignOut = {
                SupabaseManager.clientOrNull()?.auth?.signOut(SignOutScope.LOCAL)
            },
            clearCredentials = {
                CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest())
            }
        )
    }

    suspend fun deleteAccountAndData(context: Context): Result<String> {
        val appContext = context.applicationContext
        appContextRef = appContext
        val currentAuth = authState.value
        val activeUserId = when (currentAuth) {
            is AuthState.Authenticated -> currentAuth.userId
            is AuthState.Guest -> UserSessionManager.GUEST_USER_ID
            else -> UserSessionManager.getActiveUserId(appContext)
        }

        var note: String? = null
        if (currentAuth is AuthState.Authenticated) {
            val (_, rpcNote) = CloudSyncManager.deleteCloudAccountData(currentAuth.userId)
            note = rpcNote
        } else {
            CloudSyncManager.resetStateForSignOut()
        }

        LivePlaybackSyncManager.stopAndClearSession()
        runCatching { HydrationReminderWorker.cancel(appContext) }
        runCatching { MealReminderWorker.cancel(appContext) }
        runCatching { WorkoutReminderWorker.cancel(appContext) }
        runCatching { WindDownReminderWorker.cancel(appContext) }
        runCatching { TaskReminderScheduler.cancelAll(appContext) }

        if (currentAuth is AuthState.Authenticated) {
            runCatching {
                withTimeout(3_000L) {
                    SupabaseManager.clientOrNull()?.auth?.signOut(SignOutScope.LOCAL)
                }
            }
        }

        UserSessionManager.clearAllUserScopedData(appContext, activeUserId)
        UserSessionManager.clearSessionOnSignOut(appContext)

        stateMachine.signOut(
            cancelWorkers = {},
            localSignOut = {},
            clearCredentials = {
                CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest())
            }
        )

        return Result.success(
            note ?: if (currentAuth is AuthState.Authenticated) {
                "Account and all cloud & local data deleted."
            } else {
                "All local Guest data deleted."
            }
        )
    }

    private suspend fun fetchSignInWithGoogleFallback(
        credentialManager: CredentialManager,
        hostActivity: ComponentActivity,
        webClientId: String,
        rawNonce: String,
        hashedNonce: String
    ): Pair<GetCredentialResponse, String?> {
        return try {
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                .setNonce(hashedNonce)
                .build()
            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()
            val response = withContext(Dispatchers.Main) {
                credentialManager.getCredential(
                    context = hostActivity,
                    request = fallbackRequest
                )
            }
            response to rawNonce
        } catch (nonceNoCred: NoCredentialException) {
            Log.w(TAG, "No credential for nonce fallback, retrying GetSignInWithGoogleOption without nonce", nonceNoCred)
            fetchPlainGoogleCredential(credentialManager, hostActivity, webClientId) to null
        } catch (nonceErr: GetCredentialException) {
            if (nonceErr is GetCredentialCancellationException) {
                throw nonceErr
            }
            Log.w(TAG, "Fallback with nonce failed, retrying GetSignInWithGoogleOption without nonce", nonceErr)
            fetchPlainGoogleCredential(credentialManager, hostActivity, webClientId) to null
        }
    }

    private suspend fun fetchPlainGoogleCredential(
        credentialManager: CredentialManager,
        hostActivity: ComponentActivity,
        webClientId: String
    ): GetCredentialResponse {
        val plainOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val plainRequest = GetCredentialRequest.Builder()
            .addCredentialOption(plainOption)
            .build()
        return try {
            withContext(Dispatchers.Main) {
                credentialManager.getCredential(
                    context = hostActivity,
                    request = plainRequest
                )
            }
        } catch (noCred: NoCredentialException) {
            throw IllegalStateException(
                "No Google account found on device. Add a Google account in Settings and try again.",
                noCred
            )
        }
    }

    private suspend fun activateSupabaseUser(
        appContext: Context,
        user: UserInfo,
        fallbackName: String?,
        fallbackAvatar: String?
    ): AuthState.Authenticated {
        appContextRef = appContext
        val authenticated = buildAndActivateSupabaseUser(
            appContext = appContext,
            user = user,
            fallbackName = fallbackName,
            fallbackAvatar = fallbackAvatar
        )
        stateMachine.onAuthenticated(authenticated)
        return authenticated
    }

    private suspend fun buildAndActivateSupabaseUser(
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

        val prevUserId = UserSessionManager.getActiveUserId(appContext)
        if (prevUserId != UserSessionManager.sanitizeUserId(user.id) &&
            prevUserId != UserSessionManager.GUEST_USER_ID
        ) {
            CloudSyncManager.cancelPendingSyncForUser(prevUserId)
            LivePlaybackSyncManager.stopAndClearSession()
        }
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

        val app = appContext as? AstraApplication
        if (app != null) {
            app.applicationScope.launch {
                runCatching {
                    WorkoutPhotoStorage.retryPendingUploads(
                        repository = app.repository,
                        activeUserId = user.id
                    )
                }.onFailure { err ->
                    Log.w(TAG, "Background photo retry skipped/failed", err)
                }
            }
        }
        return authenticated
    }

    private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
        is ComponentActivity -> this
        is ContextWrapper -> baseContext.findComponentActivity()
        else -> null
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
