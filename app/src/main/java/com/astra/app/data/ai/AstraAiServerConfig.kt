package com.astra.app.data.ai

import android.content.Context
import android.content.SharedPreferences
import com.astra.app.BuildConfig
import com.astra.app.data.remote.UserSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AstraAiServerSettings(
    val serverBaseUrl: String = AstraAiServerConfig.DEFAULT_SERVER_URL,
    val useSelfHostedAi: Boolean = true
)

/**
 * Persistent configuration store for the self-hosted ASTRA AI Brain Server URL & toggle.
 */
class AstraAiServerConfig private constructor(
    @Volatile private var prefs: SharedPreferences
) {
    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AstraAiServerSettings> = _settings.asStateFlow()

    private fun rebindPrefs(newPrefs: SharedPreferences) {
        prefs = newPrefs
        _settings.value = readSettings()
    }

    private fun readSettings(): AstraAiServerSettings {
        val rawUrl = prefs.getString(KEY_SERVER_BASE_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
        val useSelfHosted = prefs.getBoolean(KEY_USE_SELF_HOSTED_AI, true)
        return AstraAiServerSettings(
            serverBaseUrl = normalizeBaseUrl(rawUrl),
            useSelfHostedAi = useSelfHosted
        )
    }

    fun setServerBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        prefs.edit().putString(KEY_SERVER_BASE_URL, normalized).apply()
        _settings.value = _settings.value.copy(serverBaseUrl = normalized)
        boundUserId?.let { uid -> onSettingsMutatedListener?.invoke(uid) }
    }

    fun setUseSelfHostedAi(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_USE_SELF_HOSTED_AI, enabled).apply()
        _settings.value = _settings.value.copy(useSelfHostedAi = enabled)
        boundUserId?.let { uid -> onSettingsMutatedListener?.invoke(uid) }
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
        _settings.value = AstraAiServerSettings()
    }

    companion object {
        val DEFAULT_SERVER_URL: String = if (BuildConfig.DEBUG) "http://10.0.2.2:8000" else ""
        private const val PREFS_NAME = "astra_ai_server_prefs"
        private const val KEY_SERVER_BASE_URL = "server_base_url"
        private const val KEY_USE_SELF_HOSTED_AI = "use_self_hosted_ai"

        @Volatile
        private var instance: AstraAiServerConfig? = null

        @Volatile
        private var boundUserId: String? = null

        @Volatile
        private var onSettingsMutatedListener: ((String) -> Unit)? = null

        internal fun setOnSettingsMutatedListener(listener: ((String) -> Unit)?) {
            onSettingsMutatedListener = listener
        }

        fun getInstance(context: Context): AstraAiServerConfig {
            val activeUserId = UserSessionManager.getActiveUserId(context)
            val existing = instance
            if (existing != null && boundUserId == activeUserId) return existing
            return synchronized(this) {
                val nowUserId = UserSessionManager.getActiveUserId(context)
                val current = instance
                if (current != null && boundUserId == nowUserId) {
                    current
                } else {
                    AstraAiServerConfig(
                        UserSessionManager.scopedPrefs(context, PREFS_NAME, nowUserId)
                    ).also {
                        instance = it
                        boundUserId = nowUserId
                    }
                }
            }
        }

        fun reloadForUser(context: Context, userId: String): AstraAiServerConfig {
            return synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                boundUserId = sanitized
                val current = instance
                if (current != null) {
                    current.rebindPrefs(scoped)
                    current
                } else {
                    AstraAiServerConfig(scoped).also { instance = it }
                }
            }
        }

        fun getForUser(context: Context, userId: String): AstraAiServerSettings {
            val sanitized = UserSessionManager.sanitizeUserId(userId)
            val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
            val rawUrl = scoped.getString(KEY_SERVER_BASE_URL, DEFAULT_SERVER_URL) ?: DEFAULT_SERVER_URL
            val useSelfHosted = scoped.getBoolean(KEY_USE_SELF_HOSTED_AI, true)
            return AstraAiServerSettings(
                serverBaseUrl = normalizeBaseUrl(rawUrl),
                useSelfHostedAi = useSelfHosted
            )
        }

        fun applyCloudSettings(
            context: Context,
            userId: String,
            useSelfHostedAi: Boolean,
            serverBaseUrl: String
        ) {
            synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                val normalized = normalizeBaseUrl(serverBaseUrl)
                scoped.edit().apply {
                    putBoolean(KEY_USE_SELF_HOSTED_AI, useSelfHostedAi)
                    if (normalized.isNotBlank() && normalized != DEFAULT_SERVER_URL) {
                        putString(KEY_SERVER_BASE_URL, normalized)
                    }
                }.apply()
                if (boundUserId == sanitized) {
                    instance?.rebindPrefs(scoped)
                }
            }
        }

        fun normalizeBaseUrl(raw: String): String {
            val trimmed = raw.trim().trimEnd('/')
            if (trimmed.isEmpty()) return ""
            if (trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true)
            ) {
                return trimmed
            }
            val host = trimmed.substringBefore('/').substringBefore(':').lowercase()
            val isLocalOrLanHost = host == "localhost" ||
                host == "127.0.0.1" ||
                host == "10.0.2.2" ||
                host.startsWith("192.168.") ||
                host.startsWith("10.")
            val scheme = if (isLocalOrLanHost) "http" else "https"
            return "$scheme://$trimmed"
        }
    }
}
