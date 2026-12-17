package com.astra.app.data.ai

import android.content.Context
import android.content.SharedPreferences
import com.astra.app.data.remote.UserSessionManager
import org.json.JSONArray
import org.json.JSONObject

data class StoredAiMessageRichData(
    val citations: List<AstraAiCitation> = emptyList(),
    val uiBlocksJson: List<String> = emptyList(),
    val appActionsJson: List<String> = emptyList(),
    val appliedActionIndices: Set<Int> = emptySet(),
    val dismissedActionIndices: Set<Int> = emptySet()
)

/**
 * Persistent SharedPreferences store attaching rich structured citations, ui_blocks,
 * and app_actions status onto saved AiMessageEntity IDs without requiring Room schema churn.
 */
class AiMessagePayloadStore private constructor(
    private val prefs: SharedPreferences
) {
    fun savePayload(messageId: Long, payload: AstraAiResponsePayload) {
        if (messageId <= 0L) return
        if (payload.citations.isEmpty() && payload.uiBlocksJson.isEmpty() && payload.appActionsJson.isEmpty()) {
            return
        }
        saveStoredPayload(
            messageId = messageId,
            stored = StoredAiMessageRichData(
                citations = payload.citations,
                uiBlocksJson = payload.uiBlocksJson,
                appActionsJson = payload.appActionsJson
            )
        )
    }

    fun saveStoredPayload(messageId: Long, stored: StoredAiMessageRichData) {
        if (messageId <= 0L) return
        if (stored.citations.isEmpty() &&
            stored.uiBlocksJson.isEmpty() &&
            stored.appActionsJson.isEmpty() &&
            stored.appliedActionIndices.isEmpty() &&
            stored.dismissedActionIndices.isEmpty()
        ) {
            return
        }
        val obj = JSONObject().apply {
            put(
                "citations",
                JSONArray().apply {
                    stored.citations.forEach { cit ->
                        put(
                            JSONObject().apply {
                                put("title", cit.title)
                                put("url", cit.url)
                                put("domain", cit.domain)
                            }
                        )
                    }
                }
            )
            put("ui_blocks", JSONArray(stored.uiBlocksJson))
            put("app_actions", JSONArray(stored.appActionsJson))
            put("applied", JSONArray(stored.appliedActionIndices.sorted()))
            put("dismissed", JSONArray(stored.dismissedActionIndices.sorted()))
        }
        prefs.edit().putString(keyFor(messageId), obj.toString()).apply()
    }

    fun getAll(): Map<Long, StoredAiMessageRichData> {
        val result = mutableMapOf<Long, StoredAiMessageRichData>()
        prefs.all.forEach { (k, v) ->
            val id = k.removePrefix("msg_").toLongOrNull() ?: return@forEach
            val raw = v as? String ?: return@forEach
            parseStored(raw)?.let { result[id] = it }
        }
        return result
    }

    fun markActionApplied(messageId: Long, actionIndex: Int) {
        updateIndexSet(messageId, field = "applied", index = actionIndex)
    }

    fun markActionDismissed(messageId: Long, actionIndex: Int) {
        updateIndexSet(messageId, field = "dismissed", index = actionIndex)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    private fun updateIndexSet(messageId: Long, field: String, index: Int) {
        val key = keyFor(messageId)
        val raw = prefs.getString(key, null) ?: return
        runCatching {
            val obj = JSONObject(raw)
            val arr = obj.optJSONArray(field) ?: JSONArray()
            val existing = (0 until arr.length()).map { arr.optInt(it, -1) }.toMutableSet()
            existing.add(index)
            obj.put(field, JSONArray(existing.sorted()))
            prefs.edit().putString(key, obj.toString()).apply()
        }
    }

    private fun parseStored(raw: String): StoredAiMessageRichData? = runCatching {
        val obj = JSONObject(raw)
        val citArr = obj.optJSONArray("citations") ?: JSONArray()
        val citations = (0 until citArr.length()).mapNotNull { i ->
            val c = citArr.optJSONObject(i) ?: return@mapNotNull null
            val url = c.optString("url", "")
            if (url.isBlank()) null
            else AstraAiCitation(
                title = c.optString("title", url),
                url = url,
                domain = c.optString("domain", AstraAiClient.extractDomain(url))
            )
        }
        val uiArr = obj.optJSONArray("ui_blocks") ?: JSONArray()
        val uiBlocks = (0 until uiArr.length()).mapNotNull { uiArr.optString(it, "").takeIf { s -> s.isNotBlank() } }

        val actArr = obj.optJSONArray("app_actions") ?: JSONArray()
        val actions = (0 until actArr.length()).mapNotNull { actArr.optString(it, "").takeIf { s -> s.isNotBlank() } }

        val appArr = obj.optJSONArray("applied") ?: JSONArray()
        val applied = (0 until appArr.length()).map { appArr.optInt(it, -1) }.filter { it >= 0 }.toSet()

        val disArr = obj.optJSONArray("dismissed") ?: JSONArray()
        val dismissed = (0 until disArr.length()).map { disArr.optInt(it, -1) }.filter { it >= 0 }.toSet()

        StoredAiMessageRichData(
            citations = citations,
            uiBlocksJson = uiBlocks,
            appActionsJson = actions,
            appliedActionIndices = applied,
            dismissedActionIndices = dismissed
        )
    }.getOrNull()

    private fun keyFor(messageId: Long): String = "msg_$messageId"

    companion object {
        private const val PREFS_NAME = "astra_ai_message_payloads"

        @Volatile
        private var instance: AiMessagePayloadStore? = null

        @Volatile
        private var boundUserId: String? = null

        fun getInstance(context: Context): AiMessagePayloadStore {
            val activeUserId = UserSessionManager.getActiveUserId(context)
            val existing = instance
            if (existing != null && boundUserId == activeUserId) return existing
            return synchronized(this) {
                val nowUserId = UserSessionManager.getActiveUserId(context)
                val current = instance
                if (current != null && boundUserId == nowUserId) {
                    current
                } else {
                    AiMessagePayloadStore(
                        UserSessionManager.scopedPrefs(context, PREFS_NAME, nowUserId)
                    ).also {
                        instance = it
                        boundUserId = nowUserId
                    }
                }
            }
        }

        fun reloadForUser(context: Context, userId: String): AiMessagePayloadStore {
            return synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                AiMessagePayloadStore(
                    UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                ).also {
                    instance = it
                    boundUserId = sanitized
                }
            }
        }

        fun forUser(context: Context, userId: String): AiMessagePayloadStore {
            val sanitized = UserSessionManager.sanitizeUserId(userId)
            synchronized(this) {
                if (boundUserId == sanitized && instance != null) {
                    return instance!!
                }
            }
            return AiMessagePayloadStore(
                UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
            )
        }
    }
}
