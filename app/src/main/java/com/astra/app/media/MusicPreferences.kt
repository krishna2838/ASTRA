package com.astra.app.media

import android.content.Context
import android.content.SharedPreferences
import com.astra.app.data.ai.AiPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the user's preferred workout music player (Spotify or YouTube Music)
 * across sessions and powers Search & Play targeting without UI clutter.
 */
class MusicPreferences private constructor(private val appContext: Context) {

    private val prefs: SharedPreferences = appContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _preferredProvider = MutableStateFlow(loadInitialProvider())
    val preferredProvider: StateFlow<MusicProvider> = _preferredProvider.asStateFlow()

    private fun loadInitialProvider(): MusicProvider {
        val savedName = prefs.getString(KEY_PREFERRED_PROVIDER, null)
        val parsed = MusicProvider.entries.firstOrNull { it.name == savedName }
        if (parsed != null) return parsed

        val legacyPkg = AiPreferences(appContext).getPreferredMusicPackage()
        return MusicProvider.fromPackageName(legacyPkg) ?: MusicProvider.SPOTIFY
    }

    fun setPreferredProvider(provider: MusicProvider) {
        prefs.edit().putString(KEY_PREFERRED_PROVIDER, provider.name).apply()
        AiPreferences(appContext).setPreferredMusicPackage(provider.packageName)
        AiPreferences(appContext).setRememberMusicProvider(true)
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

        fun getInstance(context: Context): MusicPreferences {
            return instance ?: synchronized(this) {
                instance ?: MusicPreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
