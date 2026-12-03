package com.astra.app.data.ai

import android.content.Context

class AiPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "astra_ai_prefs",
        Context.MODE_PRIVATE
    )

    fun getApiKey(): String = prefs.getString(KEY_GEMINI_API_KEY, "") ?: ""

    fun setApiKey(key: String) {
        prefs.edit().putString(KEY_GEMINI_API_KEY, key.trim()).apply()
    }

    fun getUsdaApiKey(): String = prefs.getString(KEY_USDA_API_KEY, "") ?: ""

    fun setUsdaApiKey(key: String) {
        prefs.edit().putString(KEY_USDA_API_KEY, key.trim()).apply()
    }

    fun isMiniPlayerEnabled(): Boolean = prefs.getBoolean(KEY_MINI_PLAYER_ENABLED, true)

    fun setMiniPlayerEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MINI_PLAYER_ENABLED, enabled).apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_USDA_API_KEY = "usda_api_key"
        private const val KEY_MINI_PLAYER_ENABLED = "mini_player_enabled"
    }
}
