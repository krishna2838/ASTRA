package com.astra.app.data.ai

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class AstraAiCitation(
    val title: String,
    val url: String,
    val domain: String
)

data class AstraAiResponsePayload(
    val replyMarkdown: String,
    val citations: List<AstraAiCitation> = emptyList(),
    val uiBlocksJson: List<String> = emptyList(),
    val appActionsJson: List<String> = emptyList()
)

data class AstraServerHealth(
    val reachable: Boolean,
    val ollamaReachable: Boolean = false,
    val activeModel: String = "",
    val memoryCount: Int = 0,
    val errorMessage: String? = null
)

sealed interface AstraChatOutcome {
    data class Success(val payload: AstraAiResponsePayload) : AstraChatOutcome
    data class FallbackOffline(val reason: String) : AstraChatOutcome
}

/**
 * OkHttp WebSocket (/ws/chat) + REST (/api/v1/chat, /health) bridge to the self-hosted
 * ASTRA AI Brain Server, with a 45-second timeout and graceful local fallback.
 */
object AstraAiClient {

    private const val TOTAL_TIMEOUT_MS = 45_000L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .callTimeout(45, TimeUnit.SECONDS)
            .pingInterval(20, TimeUnit.SECONDS)
            .build()
    }

    fun formatShortFailureReason(raw: String?): String {
        val msg = raw?.trim().orEmpty()
        if (msg.isEmpty()) return "Server unreachable"
        return when {
            msg.contains("timeout", ignoreCase = true) ||
                msg.contains("timed out", ignoreCase = true) -> "Timeout (45s)"
            msg.contains("HTTP 422", ignoreCase = true) -> "HTTP 422"
            msg.contains("HTTP 502", ignoreCase = true) -> "HTTP 502"
            msg.contains("HTTP 504", ignoreCase = true) -> "HTTP 504"
            msg.contains("HTTP ", ignoreCase = true) -> {
                Regex("HTTP\\s+\\d{3}").find(msg)?.value ?: "HTTP error"
            }
            msg.contains("cleartext", ignoreCase = true) -> "Cleartext blocked (use HTTPS tunnel)"
            msg.contains("ECONNREFUSED", ignoreCase = true) ||
                msg.contains("Failed to connect", ignoreCase = true) -> "Connection refused"
            msg.contains("Unable to resolve host", ignoreCase = true) ||
                msg.contains("UnknownHost", ignoreCase = true) -> "Host not resolved"
            else -> msg.take(36)
        }
    }

    fun buildWebSocketUrl(baseUrl: String): String {
        val clean = AstraAiServerConfig.normalizeBaseUrl(baseUrl).trimEnd('/')
        val wsBase = when {
            clean.startsWith("https://", ignoreCase = true) -> "wss://" + clean.removePrefix("https://")
            clean.startsWith("http://", ignoreCase = true) -> "ws://" + clean.removePrefix("http://")
            else -> "ws://$clean"
        }
        return "$wsBase/ws/chat"
    }

    fun extractDomain(url: String): String {
        return runCatching {
            URI(url).host?.removePrefix("www.") ?: url
        }.getOrDefault(url)
    }

    fun parseHealthJson(raw: String): AstraServerHealth {
        return runCatching {
            val obj = JSONObject(raw)
            val reachableFlag = obj.optBoolean("ollama_reachable", false) ||
                obj.optBoolean("ollama_ok", false)
            val modelName = obj.optString("active_model", "").ifBlank {
                obj.optString("model", "")
            }
            AstraServerHealth(
                reachable = true,
                ollamaReachable = reachableFlag,
                activeModel = modelName,
                memoryCount = obj.optInt("memory_count", 0)
            )
        }.getOrElse { err ->
            AstraServerHealth(reachable = false, errorMessage = err.message ?: "Invalid /health JSON")
        }
    }

    fun parseChatResponseJson(raw: String): AstraAiResponsePayload? {
        return runCatching {
            val obj = JSONObject(raw)
            val reply = obj.optString("reply_markdown", "").trim()
            if (reply.isEmpty()) return null

            val citations = mutableListOf<AstraAiCitation>()
            val citArr = obj.optJSONArray("citations") ?: JSONArray()
            for (i in 0 until citArr.length()) {
                val item = citArr.optJSONObject(i) ?: continue
                val url = item.optString("url", "").trim()
                if (url.isNotEmpty()) {
                    val title = item.optString("title", url).ifBlank { url }
                    citations.add(AstraAiCitation(title = title, url = url, domain = extractDomain(url)))
                }
            }

            val uiBlocks = mutableListOf<String>()
            val blocksArr = obj.optJSONArray("ui_blocks") ?: JSONArray()
            for (i in 0 until blocksArr.length()) {
                blocksArr.optJSONObject(i)?.let { uiBlocks.add(it.toString()) }
            }

            val appActions = mutableListOf<String>()
            val actionsArr = obj.optJSONArray("app_actions") ?: JSONArray()
            for (i in 0 until actionsArr.length()) {
                actionsArr.optJSONObject(i)?.let { appActions.add(it.toString()) }
            }

            AstraAiResponsePayload(
                replyMarkdown = reply,
                citations = citations,
                uiBlocksJson = uiBlocks,
                appActionsJson = appActions
            )
        }.getOrNull()
    }

    suspend fun checkHealth(baseUrl: String): AstraServerHealth = withContext(Dispatchers.IO) {
        val cleanBase = AstraAiServerConfig.normalizeBaseUrl(baseUrl)
        if (cleanBase.isBlank()) {
            return@withContext AstraServerHealth(reachable = false, errorMessage = "Server URL is empty")
        }
        runCatching {
            val req = Request.Builder()
                .url("$cleanBase/health")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    AstraServerHealth(reachable = false, errorMessage = "HTTP ${resp.code}")
                } else {
                    parseHealthJson(body)
                }
            }
        }.getOrElse { err ->
            AstraServerHealth(reachable = false, errorMessage = err.message ?: "Connection failed")
        }
    }

    suspend fun chat(
        baseUrl: String,
        message: String,
        conversationHistory: List<Pair<String, String>>,
        userContext: JSONObject,
        onStatus: (String) -> Unit = {},
        onTokenDelta: (String) -> Unit = {}
    ): AstraChatOutcome = withContext(Dispatchers.IO) {
        val cleanBase = AstraAiServerConfig.normalizeBaseUrl(baseUrl)
        if (cleanBase.isBlank()) {
            return@withContext AstraChatOutcome.FallbackOffline("Server URL is not configured")
        }

        val payloadJson = JSONObject().apply {
            put("message", message)
            put("user_context", userContext)
            put(
                "conversation_history",
                JSONArray().apply {
                    conversationHistory.takeLast(12).forEach { (role, content) ->
                        put(
                            JSONObject().apply {
                                put("role", if (role == "assistant") "assistant" else "user")
                                put("content", content)
                            }
                        )
                    }
                }
            )
        }.toString()

        val startMs = System.currentTimeMillis()
        val wsOutcome = withTimeoutOrNull(TOTAL_TIMEOUT_MS) {
            chatViaWebSocket(cleanBase, payloadJson, onStatus, onTokenDelta)
        }
        if (wsOutcome is AstraChatOutcome.Success) {
            return@withContext wsOutcome
        }
        if (wsOutcome == null) {
            // WebSocket stalled past 45s timeout; only attempt quick REST if we didn't already burn the full window
            return@withContext AstraChatOutcome.FallbackOffline("Timeout (45s)")
        }

        val elapsedMs = System.currentTimeMillis() - startMs
        val restBudgetMs = (TOTAL_TIMEOUT_MS - elapsedMs).coerceAtLeast(15_000L)
        onStatus("Connecting via REST fallback...")
        val restOutcome = withTimeoutOrNull(restBudgetMs) {
            chatViaRest(cleanBase, payloadJson)
        }
        when (restOutcome) {
            is AstraChatOutcome.Success -> restOutcome
            is AstraChatOutcome.FallbackOffline -> AstraChatOutcome.FallbackOffline(
                formatShortFailureReason(restOutcome.reason)
            )
            null -> AstraChatOutcome.FallbackOffline("Timeout (45s)")
        }
    }

    private suspend fun chatViaWebSocket(
        cleanBase: String,
        payloadJson: String,
        onStatus: (String) -> Unit,
        onTokenDelta: (String) -> Unit
    ): AstraChatOutcome {
        val deferred = CompletableDeferred<AstraChatOutcome>()
        val wsUrl = buildWebSocketUrl(cleanBase)
        val request = Request.Builder()
            .url(wsUrl)
            .build()

        val ws = client.newWebSocket(
            request,
            object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    webSocket.send(payloadJson)
                }

                override fun onMessage(webSocket: WebSocket, text: String) {
                    val frame = runCatching { JSONObject(text) }.getOrNull() ?: return
                    when (frame.optString("type")) {
                        "status" -> {
                            val msg = frame.optString("message", "").trim()
                            if (msg.isNotEmpty()) onStatus(msg)
                        }
                        "token" -> {
                            val delta = frame.optString("delta", "")
                            if (delta.isNotEmpty()) onTokenDelta(delta)
                        }
                        "done" -> {
                            val respObj = frame.optJSONObject("response")
                            val parsed = respObj?.toString()?.let { parseChatResponseJson(it) }
                            if (parsed != null) {
                                deferred.complete(AstraChatOutcome.Success(parsed))
                            } else {
                                deferred.complete(AstraChatOutcome.FallbackOffline("Invalid response payload"))
                            }
                            webSocket.close(1000, "done")
                        }
                        "error" -> {
                            val detail = frame.optString("detail", "Server error")
                            deferred.complete(AstraChatOutcome.FallbackOffline(detail))
                            webSocket.close(1000, "error")
                        }
                    }
                }

                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    if (!deferred.isCompleted) {
                        val codePart = response?.code?.let { "HTTP $it " }.orEmpty()
                        deferred.complete(
                            AstraChatOutcome.FallbackOffline(
                                formatShortFailureReason("$codePart${t.message ?: "WebSocket error"}")
                            )
                        )
                    }
                }

                override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                    if (!deferred.isCompleted) {
                        deferred.complete(AstraChatOutcome.FallbackOffline(reason.ifBlank { "Closed" }))
                    }
                }
            }
        )

        deferred.invokeOnCompletion {
            if (deferred.isCancelled) {
                ws.cancel()
            }
        }
        return deferred.await()
    }

    private suspend fun chatViaRest(cleanBase: String, payloadJson: String): AstraChatOutcome =
        suspendCancellableCoroutine { cont ->
            val body = payloadJson.toRequestBody("application/json; charset=utf-8".toMediaType())
            val req = Request.Builder()
                .url("$cleanBase/api/v1/chat")
                .post(body)
                .build()
            val call = client.newCall(req)
            cont.invokeOnCancellation { runCatching { call.cancel() } }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (!cont.isCompleted) {
                        cont.resume(AstraChatOutcome.FallbackOffline(e.message ?: "Server unreachable"))
                    }
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { resp ->
                        val raw = runCatching { resp.body?.string().orEmpty() }.getOrDefault("")
                        val outcome = when {
                            !resp.isSuccessful -> AstraChatOutcome.FallbackOffline("HTTP ${resp.code}")
                            else -> {
                                val parsed = parseChatResponseJson(raw)
                                if (parsed != null) {
                                    AstraChatOutcome.Success(parsed)
                                } else {
                                    AstraChatOutcome.FallbackOffline("Malformed server response")
                                }
                            }
                        }
                        if (!cont.isCompleted) {
                            cont.resume(outcome)
                        }
                    }
                }
            })
        }
}
