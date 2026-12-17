package com.astra.app.media

import android.content.Context
import android.content.SharedPreferences
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.remote.UserSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the user's preferred workout music player (Spotify or YouTube Music)
 * across sessions and powers Search & Play targeting without UI clutter.
 */
class MusicPreferences private constructor(
    private val appContext: Context,
    @Volatile
    private var userId: String
) {

    @Volatile
    private var prefs: SharedPreferences = UserSessionManager.scopedPrefs(
        context = appContext,
        baseName = PREFS_NAME,
        userId = userId
    )

    private val _preferredProvider = MutableStateFlow(loadInitialProvider())
    val preferredProvider: StateFlow<MusicProvider> = _preferredProvider.asStateFlow()

    internal fun rebindUser(newUserId: String) {
        userId = newUserId
        prefs = UserSessionManager.scopedPrefs(
            context = appContext,
            baseName = PREFS_NAME,
            userId = newUserId
        )
        _preferredProvider.value = loadInitialProvider()
    }

    private fun loadInitialProvider(): MusicProvider {
        val savedName = prefs.getString(KEY_PREFERRED_PROVIDER, null)
        val parsed = MusicProvider.entries.firstOrNull { it.name == savedName }
        if (parsed != null) return parsed

        val legacyPkg = AiPreferences(appContext, userId).getPreferredMusicPackage()
        return MusicProvider.fromPackageName(legacyPkg) ?: MusicProvider.SPOTIFY
    }

    fun setPreferredProvider(provider: MusicProvider) {
        prefs.edit().putString(KEY_PREFERRED_PROVIDER, provider.name).apply()
        AiPreferences(appContext, userId).setPreferredMusicPackage(provider.packageName)
        AiPreferences(appContext, userId).setRememberMusicProvider(true)
        _preferredProvider.value = provider
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
        _preferredProvider.value = MusicProvider.SPOTIFY
    }

    companion object {
        private const val PREFS_NAME = "astra_music_prefs"
        private const val KEY_PREFERRED_PROVIDER = "preferred_provider"

        @Volatile
        private var instance: MusicPreferences? = null

        @Volatile
        private var boundUserId: String? = null

        fun getInstance(context: Context): MusicPreferences {
            val activeUserId = UserSessionManager.getActiveUserId(context)
            val existing = instance
            if (existing != null && boundUserId == activeUserId) return existing
            return synchronized(this) {
                val nowUserId = UserSessionManager.getActiveUserId(context)
                val current = instance
                if (current != null && boundUserId == nowUserId) {
                    current
                } else {
                    MusicPreferences(context.applicationContext, nowUserId).also {
                        instance = it
                        boundUserId = nowUserId
                    }
                }
            }
        }

        fun reloadForUser(context: Context, userId: String): MusicPreferences {
            return synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val existing = instance
                if (existing != null) {
                    existing.rebindUser(sanitized)
                    boundUserId = sanitized
                    existing
                } else {
                    MusicPreferences(context.applicationContext, sanitized).also {
                        instance = it
                        boundUserId = sanitized
                    }
                }
            }
        }

        fun getForUser(context: Context, userId: String): MusicProvider {
            val sanitized = UserSessionManager.sanitizeUserId(userId)
            val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
            val savedName = scoped.getString(KEY_PREFERRED_PROVIDER, null)
            val parsed = MusicProvider.entries.firstOrNull { it.name == savedName }
            if (parsed != null) return parsed
            val legacyPkg = AiPreferences(context, sanitized).getPreferredMusicPackage()
            return MusicProvider.fromPackageName(legacyPkg) ?: MusicProvider.SPOTIFY
        }

        fun applyCloudProvider(context: Context, userId: String, provider: MusicProvider) {
            synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                scoped.edit().putString(KEY_PREFERRED_PROVIDER, provider.name).apply()
                AiPreferences(context, sanitized).apply {
                    setPreferredMusicPackage(provider.packageName)
                    setRememberMusicProvider(true)
                }
                if (boundUserId == sanitized) {
                    instance?.rebindUser(sanitized)
                }
            }
        }
    }
}
