package com.astra.app.data.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import android.util.Base64

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Error(val message: String) : GeminiResult()
}

/**
 * Lightweight Gemini REST API client (generativelanguage.googleapis.com) supporting
 * text coaching, structured NLP parsing, and multimodal food-photo analysis.
 */
object GeminiApiClient {

    private const val MODEL = "gemini-2.5-flash"
    private const val ENDPOINT_BASE =
        "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    suspend fun generateText(
        apiKey: String,
        systemInstruction: String,
        userPrompt: String
    ): GeminiResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) {
            return@withContext GeminiResult.Error("No Gemini API key configured.")
        }

        val body = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemInstruction))
                )
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", userPrompt))
                    )
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.4)
                }
            )
        }

        executePost(trimmedKey, body)
    }

    suspend fun analyzeFoodImage(
        apiKey: String,
        jpegBytes: ByteArray,
        userHint: String = ""
    ): GeminiResult = withContext(Dispatchers.IO) {
        val trimmedKey = apiKey.trim()
        if (trimmedKey.isEmpty()) {
            return@withContext GeminiResult.Error("No Gemini API key configured.")
        }

        val base64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        val prompt = buildString {
            append(
                "Identify the food on this plate and estimate nutrition for the visible portion. " +
                    "Return ONLY valid JSON with keys: " +
                    "\"name\" (string), \"servingLabel\" (string), \"calories\" (integer), " +
                    "\"proteinG\" (number), \"carbsG\" (number), \"fatG\" (number), " +
                    "\"confidenceNote\" (short string)."
            )
            if (userHint.isNotBlank()) {
                append(" User note: $userHint")
            }
        }

        val parts = JSONArray().apply {
            put(
                JSONObject().put(
                    "inlineData",
                    JSONObject().apply {
                        put("mimeType", "image/jpeg")
                        put("data", base64)
                    }
                )
            )
            put(JSONObject().put("text", prompt))
        }

        val body = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(JSONObject().put("parts", parts))
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", 0.2)
                    put("responseMimeType", "application/json")
                }
            )
        }

        executePost(trimmedKey, body)
    }

    private fun executePost(apiKey: String, payload: JSONObject): GeminiResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("$ENDPOINT_BASE?key=$apiKey")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 30_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
            }

            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val raw = stream?.let {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() }
            }.orEmpty()

            if (code !in 200..299) {
                val errMsg = runCatching {
                    JSONObject(raw).optJSONObject("error")?.optString("message")
                }.getOrNull()
                return GeminiResult.Error(errMsg?.takeIf { it.isNotBlank() } ?: "HTTP $code from Gemini API")
            }

            val json = JSONObject(raw)
            val candidates = json.optJSONArray("candidates")
            val text = candidates
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                .orEmpty()

            if (text.isBlank()) {
                GeminiResult.Error("Empty response from Gemini API.")
            } else {
                GeminiResult.Success(text.trim())
            }
        } catch (e: Exception) {
            GeminiResult.Error(e.localizedMessage ?: "Network request failed")
        } finally {
            conn?.disconnect()
        }
    }

    fun stripMarkdownFences(raw: String): String {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("```")) return trimmed
        val lines = trimmed.lines()
        if (lines.size <= 2) return trimmed.replace("```", "").trim()
        return lines.drop(1).dropLastWhile { it.trim().startsWith("```") }.joinToString("\n").trim()
    }
}
