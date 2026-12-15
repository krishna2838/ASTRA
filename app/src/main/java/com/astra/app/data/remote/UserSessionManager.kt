package com.astra.app.data.remote

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

enum class AuthMode {
    NONE,
    GOOGLE,
    GUEST
}

data class CachedGoogleUser(
    val userId: String,
    val email: String,
    val name: String,
    val avatarUrl: String?
)

/**
 * Coordinates the currently active user scope (Authenticated Supabase userId vs offline Guest),
 * user-scoped preference names, per-user Room DB filenames, and per-user workout photo folders.
 *
 * Only `astra_session_prefs` is global (`last_auth_mode` + cached user display metadata).
 * All app settings, onboarding completion flags, themes, AI preferences, and workout data are
 * isolated per `activeUserId`.
 */
object UserSessionManager {

    const val GUEST_USER_ID = "guest"
    private const val GLOBAL_SESSION_PREFS = "astra_session_prefs"
    private const val KEY_LAST_AUTH_MODE = "last_auth_mode"
    private const val KEY_LAST_USER_ID = "last_user_id"
    private const val KEY_LAST_USER_EMAIL = "last_user_email"
    private const val KEY_LAST_USER_NAME = "last_user_name"
    private const val KEY_LAST_USER_AVATAR = "last_user_avatar"
    private const val KEY_ONBOARDING_COMPLETED = "onboarding_completed"
    private const val KEY_PROFILE_SETUP_COMPLETED = "profile_setup_completed"

    private val _activeUserId = MutableStateFlow(GUEST_USER_ID)
    val activeUserId: StateFlow<String> = _activeUserId.asStateFlow()

    @Volatile
    private var initializedFromPrefs = false

    fun sanitizeUserId(raw: String?): String {
        val cleaned = raw?.trim().orEmpty()
        if (cleaned.isEmpty() || cleaned.equals(GUEST_USER_ID, ignoreCase = true)) {
            return GUEST_USER_ID
        }
        val safe = cleaned.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return safe.ifEmpty { GUEST_USER_ID }
    }

    private fun globalPrefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(GLOBAL_SESSION_PREFS, Context.MODE_PRIVATE)

    fun ensureInitialized(context: Context): String {
        if (!initializedFromPrefs) {
            synchronized(this) {
                if (!initializedFromPrefs) {
                    val mode = getLastAuthMode(context)
                    val initialUser = when (mode) {
                        AuthMode.GOOGLE -> sanitizeUserId(globalPrefs(context).getString(KEY_LAST_USER_ID, GUEST_USER_ID))
                        AuthMode.GUEST, AuthMode.NONE -> GUEST_USER_ID
                    }
                    _activeUserId.value = initialUser
                    initializedFromPrefs = true
                }
            }
        }
        return _activeUserId.value
    }

    fun getActiveUserId(context: Context): String = ensureInitialized(context)

    fun setActiveUserId(userId: String) {
        val sanitized = sanitizeUserId(userId)
        _activeUserId.value = sanitized
        initializedFromPrefs = true
    }

    fun getLastAuthMode(context: Context): AuthMode {
        val raw = globalPrefs(context).getString(KEY_LAST_AUTH_MODE, AuthMode.NONE.name)
        return AuthMode.entries.firstOrNull { it.name == raw } ?: AuthMode.NONE
    }

    fun saveGoogleSession(
        context: Context,
        userId: String,
        email: String,
        name: String,
        avatarUrl: String?
    ) {
        val sanitized = sanitizeUserId(userId)
        globalPrefs(context).edit()
            .putString(KEY_LAST_AUTH_MODE, AuthMode.GOOGLE.name)
            .putString(KEY_LAST_USER_ID, sanitized)
            .putString(KEY_LAST_USER_EMAIL, email)
            .putString(KEY_LAST_USER_NAME, name)
            .apply {
                if (avatarUrl.isNullOrBlank()) remove(KEY_LAST_USER_AVATAR)
                else putString(KEY_LAST_USER_AVATAR, avatarUrl)
            }
            .apply()
        setActiveUserId(sanitized)
    }

    fun getCachedGoogleUser(context: Context): CachedGoogleUser? {
        if (getLastAuthMode(context) != AuthMode.GOOGLE) return null
        val p = globalPrefs(context)
        val userId = p.getString(KEY_LAST_USER_ID, null)?.takeIf { it.isNotBlank() } ?: return null
        if (userId == GUEST_USER_ID) return null
        return CachedGoogleUser(
            userId = userId,
            email = p.getString(KEY_LAST_USER_EMAIL, "").orEmpty(),
            name = p.getString(KEY_LAST_USER_NAME, "").orEmpty(),
            avatarUrl = p.getString(KEY_LAST_USER_AVATAR, null)?.takeIf { it.isNotBlank() }
        )
    }

    fun saveGuestMode(context: Context) {
        globalPrefs(context).edit()
            .putString(KEY_LAST_AUTH_MODE, AuthMode.GUEST.name)
            .putString(KEY_LAST_USER_ID, GUEST_USER_ID)
            .apply()
        setActiveUserId(GUEST_USER_ID)
    }

    fun clearSessionOnSignOut(context: Context) {
        globalPrefs(context).edit()
            .putString(KEY_LAST_AUTH_MODE, AuthMode.NONE.name)
            .remove(KEY_LAST_USER_ID)
            .remove(KEY_LAST_USER_EMAIL)
            .remove(KEY_LAST_USER_NAME)
            .remove(KEY_LAST_USER_AVATAR)
            .apply()
        setActiveUserId(GUEST_USER_ID)
    }

    fun databaseNameForUser(userId: String?): String {
        val sanitized = sanitizeUserId(userId)
        return if (sanitized == GUEST_USER_ID) {
            "astra_db_guest.db"
        } else {
            "astra_db_${sanitized}.db"
        }
    }

    fun userPrefsName(baseName: String, userId: String?): String {
        val sanitized = sanitizeUserId(userId)
        return "${baseName}_${sanitized}"
    }

    fun scopedPrefs(
        context: Context,
        baseName: String = "astra_prefs",
        userId: String = getActiveUserId(context)
    ): SharedPreferences {
        return context.applicationContext.getSharedPreferences(
            userPrefsName(baseName, userId),
            Context.MODE_PRIVATE
        )
    }

    fun isOnboardingCompleted(
        context: Context,
        userId: String = getActiveUserId(context)
    ): Boolean {
        return scopedPrefs(context, "astra_prefs", userId)
            .getBoolean(KEY_ONBOARDING_COMPLETED, false)
    }

    fun markOnboardingCompleted(
        context: Context,
        userId: String = getActiveUserId(context)
    ) {
        scopedPrefs(context, "astra_prefs", userId)
            .edit()
            .putBoolean(KEY_ONBOARDING_COMPLETED, true)
            .apply()
    }

    fun hasProfileSetupPreferenceSet(
        context: Context,
        userId: String = getActiveUserId(context)
    ): Boolean {
        return scopedPrefs(context, "astra_prefs", userId)
            .contains(KEY_PROFILE_SETUP_COMPLETED)
    }

    fun isProfileSetupCompleted(
        context: Context,
        userId: String = getActiveUserId(context)
    ): Boolean {
        return scopedPrefs(context, "astra_prefs", userId)
            .getBoolean(KEY_PROFILE_SETUP_COMPLETED, false)
    }

    fun setProfileSetupCompleted(
        context: Context,
        userId: String = getActiveUserId(context),
        completed: Boolean
    ) {
        scopedPrefs(context, "astra_prefs", userId)
            .edit()
            .putBoolean(KEY_PROFILE_SETUP_COMPLETED, completed)
            .apply()
    }

    fun userWorkoutPhotoDir(
        context: Context,
        userId: String = getActiveUserId(context)
    ): File {
        val sanitized = sanitizeUserId(userId)
        return File(context.filesDir, "users/$sanitized/workout_photos").apply { mkdirs() }
    }
}
