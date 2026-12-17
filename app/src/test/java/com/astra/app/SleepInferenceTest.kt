package com.astra.app

import com.astra.app.data.wellness.ScreenEventKind
import com.astra.app.data.wellness.SleepInferenceManager
import com.astra.app.data.wellness.SleepScreenEvent
import com.astra.app.data.wellness.SleepScreenEventStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SleepInferenceTest {

    private val zone = ZoneId.of("UTC")
    private val day = LocalDate.of(2026, 12, 11)
    private val windowStart = day.minusDays(1).atTime(19, 0).atZone(zone).toInstant().toEpochMilli()
    private val windowEnd = day.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()

    private fun ms(date: LocalDate, hour: Int, minute: Int): Long =
        date.atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    @Test
    fun `detects longest overnight inactivity gap of at least 3_5 hours`() {
        val events = listOf(
            // Brief 45-min screen off before final sleep
            SleepScreenEvent(ms(day.minusDays(1), 21, 30), ScreenEventKind.INTERACTIVE_END),
            SleepScreenEvent(ms(day.minusDays(1), 22, 15), ScreenEventKind.INTERACTIVE_START),
            // Overnight sleep 11:35 PM -> 7:00 AM (7h 25m)
            SleepScreenEvent(ms(day.minusDays(1), 23, 35), ScreenEventKind.INTERACTIVE_END),
            SleepScreenEvent(ms(day, 7, 0), ScreenEventKind.INTERACTIVE_START),
            // Morning unlock/lock cycle
            SleepScreenEvent(ms(day, 7, 25), ScreenEventKind.INTERACTIVE_END),
            SleepScreenEvent(ms(day, 8, 5), ScreenEventKind.INTERACTIVE_START)
        )

        val estimate = SleepInferenceManager.inferNightSleepGap(
            events = events,
            windowStartMs = windowStart,
            windowEndMs = windowEnd,
            zoneId = zone
        )

        assertNotNull(estimate)
        assertEquals(23, estimate!!.bedtimeHour)
        assertEquals(35, estimate.bedtimeMinute)
        assertEquals(7, estimate.wakeHour)
        assertEquals(0, estimate.wakeMinute)
        assertEquals("7h 25m", estimate.durationFormatted)
        assertEquals(445, estimate.durationMinutes)
        assertEquals(7.4, estimate.durationHours, 0.05)

        // Short overnight nap >= 210 minutes (3h 35m) is captured cleanly
        val shortSleep = SleepInferenceManager.inferNightSleepGap(
            events = listOf(
                SleepScreenEvent(ms(day.minusDays(1), 23, 0), ScreenEventKind.INTERACTIVE_END),
                SleepScreenEvent(ms(day, 2, 35), ScreenEventKind.INTERACTIVE_START)
            ),
            windowStartMs = windowStart,
            windowEndMs = windowEnd,
            zoneId = zone
        )
        assertNotNull(shortSleep)
        assertEquals(215, shortSleep!!.durationMinutes)
    }

    @Test
    fun `returns null when no overnight gap reaches 3_5 hours`() {
        val events = listOf(
            SleepScreenEvent(ms(day.minusDays(1), 23, 0), ScreenEventKind.INTERACTIVE_END),
            SleepScreenEvent(ms(day, 2, 0), ScreenEventKind.INTERACTIVE_START)
        )

        val estimate = SleepInferenceManager.inferNightSleepGap(
            events = events,
            windowStartMs = windowStart,
            windowEndMs = windowEnd,
            zoneId = zone
        )

        assertNull(estimate)
    }

    @Test
    fun `serializes and parses local screen events accurately`() {
        val sample = listOf(
            SleepScreenEvent(ms(day.minusDays(1), 23, 48), ScreenEventKind.INTERACTIVE_END),
            SleepScreenEvent(ms(day, 7, 20), ScreenEventKind.INTERACTIVE_START)
        )
        val json = SleepScreenEventStore.encodeEventsJson(sample)
        val parsed = SleepScreenEventStore.parseEventsJson(json)
        assertEquals(sample, parsed)
    }

    @Test
    fun `backfills multiple consecutive nights from multi-day event history`() {
        val today = LocalDate.of(2026, 12, 16)
        val events = mutableListOf<SleepScreenEvent>()
        for (offset in 0 until 8) {
            val targetDate = today.minusDays(offset.toLong())
            events.add(SleepScreenEvent(ms(targetDate.minusDays(1), 23, 30), ScreenEventKind.INTERACTIVE_END))
            events.add(SleepScreenEvent(ms(targetDate, 7, 15), ScreenEventKind.INTERACTIVE_START))
        }
        val nowMs = ms(today, 10, 0)
        val nights = SleepInferenceManager.inferMultipleNights(
            events = events,
            today = today,
            daysBack = 8,
            zoneId = zone,
            nowMillis = nowMs
        )
        assertEquals(8, nights.size)
        assertEquals("2026-12-16", nights.first().dateKey)
        assertEquals("2026-12-09", nights.last().dateKey)
        assertEquals(465, nights.first().durationMinutes)
    }
}
