package com.astra.app.data.wellness

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight backup screen-state listener registered in AstraApplication so ASTRA
 * still records exact phone put-down (SCREEN_OFF) and morning pickup (SCREEN_ON /
 * USER_PRESENT) timestamps even on OEMs that prune historical UsageStats events.
 */
class ScreenStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val ctx = context ?: return
        val action = intent?.action ?: return
        val kind = when (action) {
            Intent.ACTION_SCREEN_OFF -> ScreenEventKind.INTERACTIVE_END
            Intent.ACTION_SCREEN_ON,
            Intent.ACTION_USER_PRESENT -> ScreenEventKind.INTERACTIVE_START
            else -> return
        }
        SleepScreenEventStore.recordEvent(
            context = ctx.applicationContext,
            kind = kind,
            timestampMs = System.currentTimeMillis()
        )
    }
}

object SleepScreenEventStore {
    private const val PREFS_NAME = "astra_sleep_screen_events"
    private const val KEY_EVENTS_JSON = "events_json"
    private const val RETENTION_MS = 10L * 24L * 3_600_000L
    private const val MAX_EVENTS = 1200

    fun recordEvent(
        context: Context,
        kind: ScreenEventKind,
        timestampMs: Long = System.currentTimeMillis()
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = parseEventsJson(prefs.getString(KEY_EVENTS_JSON, "[]") ?: "[]")
        val cutoff = timestampMs - RETENTION_MS
        val updated = (existing.filter { it.timestampMs >= cutoff } + SleepScreenEvent(timestampMs, kind))
            .takeLast(MAX_EVENTS)
        prefs.edit().putString(KEY_EVENTS_JSON, encodeEventsJson(updated)).apply()
    }

    fun readEventsBetween(
        context: Context,
        startMs: Long,
        endMs: Long
    ): List<SleepScreenEvent> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_EVENTS_JSON, "[]") ?: "[]"
        return parseEventsJson(raw).filter { it.timestampMs in startMs..endMs }
    }

    internal fun encodeEventsJson(events: List<SleepScreenEvent>): String {
        val arr = JSONArray()
        events.forEach { ev ->
            val obj = JSONObject()
            obj.put("t", ev.timestampMs)
            obj.put("k", ev.kind.name)
            arr.put(obj)
        }
        return arr.toString()
    }

    internal fun parseEventsJson(raw: String): List<SleepScreenEvent> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val ts = obj.optLong("t", -1L)
                    val kindName = obj.optString("k", "")
                    if (ts <= 0L) continue
                    val kind = runCatching { ScreenEventKind.valueOf(kindName) }.getOrNull() ?: continue
                    add(SleepScreenEvent(ts, kind))
                }
            }
        }.getOrDefault(emptyList())
    }
}
