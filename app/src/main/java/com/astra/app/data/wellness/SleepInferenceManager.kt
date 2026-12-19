package com.astra.app.data.wellness

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.util.Log
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

enum class ScreenEventKind {
    INTERACTIVE_END,
    INTERACTIVE_START
}

data class SleepScreenEvent(
    val timestampMs: Long,
    val kind: ScreenEventKind
)

data class DetectedSleepEstimate(
    val bedtimeMillis: Long,
    val wakeTimeMillis: Long,
    val bedtimeHour: Int,
    val bedtimeMinute: Int,
    val wakeHour: Int,
    val wakeMinute: Int,
    val bedtimeLabel: String,
    val wakeTimeLabel: String,
    val durationHours: Double,
    val durationMinutes: Int,
    val durationFormatted: String,
    val targetEpochDay: Long = 0L,
    val dateKey: String = ""
)

/**
 * Infers overnight sleep windows purely on-device via Android UsageStatsManager
 * screen-off / keyguard inactivity gaps merged with local ScreenStateReceiver timestamps
 * across recent nights (19:00 previous evening -> 12:00 noon target date).
 */
object SleepInferenceManager {

    private const val MIN_SLEEP_GAP_MINUTES = 210L // 3.5 hours minimum overnight inactivity
    private val clockFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    fun hasUsageAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openUsageAccessSettings(context: Context) {
        val packageIntent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching { context.startActivity(packageIntent) }.isSuccess
        if (!launched) {
            val fallback = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
    }

    /**
     * Queries UsageStatsManager + local ScreenStateReceiver history across the past [daysBack]
     * nights (default 8 nights) and returns one DetectedSleepEstimate per night that shows an
     * inactivity gap >= 210 minutes.
     */
    fun syncRecentNights(
        context: Context,
        daysBack: Int = 8,
        zoneId: ZoneId = ZoneId.systemDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): List<DetectedSleepEstimate> {
        val safeDays = daysBack.coerceIn(1, 14)
        val today = LocalDate.now(zoneId)
        val earliestNightStart = today.minusDays(safeDays.toLong()).atTime(19, 0)
            .atZone(zoneId).toInstant().toEpochMilli()
        val endBound = minOf(
            today.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli(),
            nowMillis
        ).coerceAtLeast(earliestNightStart)

        val mergedEvents = collectMergedScreenEvents(
            context = context,
            rangeStartMs = earliestNightStart,
            rangeEndMs = endBound
        )
        return inferMultipleNights(
            events = mergedEvents,
            today = today,
            daysBack = safeDays,
            zoneId = zoneId,
            nowMillis = nowMillis
        )
    }

    fun detectLastNightSleep(
        context: Context,
        zoneId: ZoneId = ZoneId.systemDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): DetectedSleepEstimate? {
        return syncRecentNights(
            context = context,
            daysBack = 1,
            zoneId = zoneId,
            nowMillis = nowMillis
        ).firstOrNull()
    }

    private fun collectMergedScreenEvents(
        context: Context,
        rangeStartMs: Long,
        rangeEndMs: Long
    ): List<SleepScreenEvent> {
        if (rangeEndMs <= rangeStartMs) return emptyList()
        val combined = mutableListOf<SleepScreenEvent>()

        if (hasUsageAccess(context)) {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            val usageEvents = usm?.let {
                runCatching { it.queryEvents(rangeStartMs, rangeEndMs) }.getOrNull()
            }
            if (usageEvents != null) {
                runCatching {
                    val event = UsageEvents.Event()
                    while (usageEvents.hasNextEvent()) {
                        if (!usageEvents.getNextEvent(event)) break
                        val kind = mapUsageEventType(event.eventType)
                        if (kind != null) {
                            combined.add(SleepScreenEvent(event.timeStamp, kind))
                        }
                    }
                }.onFailure { err ->
                    Log.w("SleepInferenceManager", "UsageEvents iteration skipped", err)
                }
            }
        }

        combined.addAll(SleepScreenEventStore.readEventsBetween(context, rangeStartMs, rangeEndMs))
        return combined.sortedBy { it.timestampMs }
    }

    /**
     * Pure multi-night scanner exposed for deterministic JVM unit tests:
     * iterates `0 until daysBack` from [today] backwards and detects each night's longest
     * overnight inactivity gap (`19:00` prior evening to `12:00` noon targetDate).
     */
    fun inferMultipleNights(
        events: List<SleepScreenEvent>,
        today: LocalDate,
        daysBack: Int = 8,
        zoneId: ZoneId = ZoneId.systemDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): List<DetectedSleepEstimate> {
        if (events.isEmpty() || daysBack <= 0) return emptyList()
        val sortedAll = events.sortedBy { it.timestampMs }
        val results = mutableListOf<DetectedSleepEstimate>()

        for (offset in 0 until daysBack) {
            val targetDate = today.minusDays(offset.toLong())
            val windowStartMs = targetDate.minusDays(1).atTime(19, 0)
                .atZone(zoneId).toInstant().toEpochMilli()
            val windowNoonMs = targetDate.atTime(12, 0)
                .atZone(zoneId).toInstant().toEpochMilli()
            val windowEndMs = if (offset == 0) minOf(windowNoonMs, nowMillis) else windowNoonMs
            if (windowEndMs <= windowStartMs) continue

            val estimate = inferNightSleepGap(
                events = sortedAll,
                windowStartMs = windowStartMs,
                windowEndMs = windowEndMs,
                minGapMinutes = MIN_SLEEP_GAP_MINUTES,
                zoneId = zoneId,
                targetDate = targetDate,
                allowTrailingOpenGap = offset > 0 || nowMillis >= windowNoonMs
            )
            if (estimate != null) {
                results.add(estimate)
            }
        }
        return results
    }

    internal fun mapUsageEventType(eventType: Int): ScreenEventKind? {
        return when {
            eventType == UsageEvents.Event.SCREEN_NON_INTERACTIVE -> ScreenEventKind.INTERACTIVE_END
            eventType == UsageEvents.Event.SCREEN_INTERACTIVE -> ScreenEventKind.INTERACTIVE_START
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                eventType == UsageEvents.Event.KEYGUARD_SHOWN -> ScreenEventKind.INTERACTIVE_END
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
                eventType == UsageEvents.Event.KEYGUARD_HIDDEN -> ScreenEventKind.INTERACTIVE_START
            else -> null
        }
    }

    /**
     * Pure gap finder exposed for deterministic JVM tests: finds the longest continuous
     * screen-off / locked interval >= [minGapMinutes] within [windowStartMs]..[windowEndMs].
     */
    fun inferNightSleepGap(
        events: List<SleepScreenEvent>,
        windowStartMs: Long,
        windowEndMs: Long,
        minGapMinutes: Long = MIN_SLEEP_GAP_MINUTES,
        zoneId: ZoneId = ZoneId.systemDefault(),
        targetDate: LocalDate? = null,
        allowTrailingOpenGap: Boolean = true
    ): DetectedSleepEstimate? {
        if (windowEndMs <= windowStartMs) return null
        val sorted = events
            .filter { it.timestampMs in windowStartMs..windowEndMs }
            .sortedBy { it.timestampMs }

        val lastBefore = events
            .filter { it.timestampMs < windowStartMs }
            .maxByOrNull { it.timestampMs }
        val hasPreWindowInactive =
            lastBefore?.kind == ScreenEventKind.INTERACTIVE_END &&
                (windowStartMs - lastBefore.timestampMs) <= 2L * 3_600_000L
        if (sorted.isEmpty() && !hasPreWindowInactive) return null

        var inactiveSinceMs: Long? = if (hasPreWindowInactive) {
            lastBefore!!.timestampMs
        } else {
            null
        }
        var bestStartMs = 0L
        var bestEndMs = 0L
        var bestDurationMs = 0L

        for (ev in sorted) {
            when (ev.kind) {
                ScreenEventKind.INTERACTIVE_END -> {
                    if (inactiveSinceMs == null) {
                        inactiveSinceMs = ev.timestampMs
                    }
                }
                ScreenEventKind.INTERACTIVE_START -> {
                    val start = inactiveSinceMs
                    if (start != null && ev.timestampMs > start) {
                        val gap = ev.timestampMs - start
                        if (gap > bestDurationMs) {
                            bestDurationMs = gap
                            bestStartMs = start
                            bestEndMs = ev.timestampMs
                        }
                    }
                    inactiveSinceMs = null
                }
            }
        }

        if (allowTrailingOpenGap) {
            val trailingStart = inactiveSinceMs
            if (trailingStart != null && windowEndMs > trailingStart) {
                val gap = windowEndMs - trailingStart
                if (gap > bestDurationMs) {
                    bestDurationMs = gap
                    bestStartMs = trailingStart
                    bestEndMs = windowEndMs
                }
            }
        }

        val minDurationMs = minGapMinutes * 60_000L
        if (bestDurationMs < minDurationMs || bestEndMs <= bestStartMs) return null

        val totalMinutes = (bestDurationMs / 60_000L).toInt().coerceAtLeast(1)
        val hours = ((totalMinutes / 60.0) * 10.0).roundToInt() / 10.0
        val hPart = totalMinutes / 60
        val mPart = totalMinutes % 60
        val formatted = if (mPart == 0) "${hPart}h" else "${hPart}h ${mPart}m"

        val bedTime = Instant.ofEpochMilli(bestStartMs).atZone(zoneId).toLocalTime()
        val wakeTime = Instant.ofEpochMilli(bestEndMs).atZone(zoneId).toLocalTime()
        val resolvedDate = targetDate ?: Instant.ofEpochMilli(windowEndMs).atZone(zoneId).toLocalDate()

        return DetectedSleepEstimate(
            bedtimeMillis = bestStartMs,
            wakeTimeMillis = bestEndMs,
            bedtimeHour = bedTime.hour,
            bedtimeMinute = bedTime.minute,
            wakeHour = wakeTime.hour,
            wakeMinute = wakeTime.minute,
            bedtimeLabel = bedTime.format(clockFormatter),
            wakeTimeLabel = wakeTime.format(clockFormatter),
            durationHours = hours,
            durationMinutes = totalMinutes,
            durationFormatted = formatted,
            targetEpochDay = resolvedDate.toEpochDay(),
            dateKey = resolvedDate.toString()
        )
    }
}
