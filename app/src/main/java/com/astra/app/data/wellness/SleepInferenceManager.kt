package com.astra.app.data.wellness

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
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
    val durationFormatted: String
)

/**
 * Infers overnight sleep windows purely on-device via Android UsageStatsManager
 * screen-off / keyguard inactivity gaps (9:00 PM previous night -> 12:00 PM today).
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
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun detectLastNightSleep(
        context: Context,
        zoneId: ZoneId = ZoneId.systemDefault(),
        nowMillis: Long = System.currentTimeMillis()
    ): DetectedSleepEstimate? {
        val today = LocalDate.now(zoneId)
        val windowStartMs = today.minusDays(1).atTime(19, 0).atZone(zoneId).toInstant().toEpochMilli()
        val windowEndMs = minOf(
            today.atTime(12, 0).atZone(zoneId).toInstant().toEpochMilli(),
            nowMillis
        )
        if (windowEndMs <= windowStartMs) return null

        val usageEventsList = mutableListOf<SleepScreenEvent>()
        if (hasUsageAccess(context)) {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            val usageEvents = usm?.let {
                runCatching { it.queryEvents(windowStartMs, windowEndMs) }.getOrNull()
            }
            if (usageEvents != null) {
                val event = UsageEvents.Event()
                while (usageEvents.hasNextEvent()) {
                    if (!usageEvents.getNextEvent(event)) break
                    val kind = mapUsageEventType(event.eventType)
                    if (kind != null) {
                        usageEventsList.add(SleepScreenEvent(event.timeStamp, kind))
                    }
                }
            }
        }

        val primaryEstimate = if (usageEventsList.isNotEmpty()) {
            inferNightSleepGap(
                events = usageEventsList,
                windowStartMs = windowStartMs,
                windowEndMs = windowEndMs,
                minGapMinutes = MIN_SLEEP_GAP_MINUTES,
                zoneId = zoneId
            )
        } else null

        if (primaryEstimate != null) return primaryEstimate

        // Backup source: ScreenStateReceiver timestamps recorded locally across lock/unlock
        val localEvents = SleepScreenEventStore.readEventsBetween(context, windowStartMs, windowEndMs)
        if (localEvents.isEmpty()) return null

        return inferNightSleepGap(
            events = localEvents,
            windowStartMs = windowStartMs,
            windowEndMs = windowEndMs,
            minGapMinutes = MIN_SLEEP_GAP_MINUTES,
            zoneId = zoneId
        )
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
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DetectedSleepEstimate? {
        if (windowEndMs <= windowStartMs) return null
        val sorted = events
            .filter { it.timestampMs in windowStartMs..windowEndMs }
            .sortedBy { it.timestampMs }
        if (sorted.isEmpty()) return null

        var inactiveSinceMs: Long? = null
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

        // Handle case where user hasn't touched phone yet up to windowEndMs or woke up before a late query
        val trailingStart = inactiveSinceMs
        if (trailingStart != null && windowEndMs > trailingStart) {
            val gap = windowEndMs - trailingStart
            if (gap > bestDurationMs) {
                bestDurationMs = gap
                bestStartMs = trailingStart
                bestEndMs = windowEndMs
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
            durationFormatted = formatted
        )
    }
}
