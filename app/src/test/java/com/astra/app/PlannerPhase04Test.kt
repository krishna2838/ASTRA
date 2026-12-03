package com.astra.app

import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskSubTaskEntity
import com.astra.app.data.local.entity.TaskWithDetails
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.data.model.TaskNaturalParser
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.TaskSortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class PlannerPhase04Test {

    @Test
    fun naturalDateParserRecognizesFixturesAndManualDates() {
        val ref = LocalDate.of(2026, 12, 3)

        val yoga = TaskNaturalParser.parse("Yoga class at 6pm", referenceDate = ref)
        assertNull(yoga.inferredEpochDay)
        assertEquals(18 * 60, yoga.inferredMinuteOfDay)

        val tonightCall = TaskNaturalParser.parse("Call Mom tonight at 8", referenceDate = ref)
        assertEquals(ref.toEpochDay(), tonightCall.inferredEpochDay)
        assertEquals(20 * 60, tonightCall.inferredMinuteOfDay)

        val explicit = TaskNaturalParser.parse("Dentist 4 Dec 2026 at 18:00", referenceDate = ref)
        assertEquals(LocalDate.of(2026, 12, 4).toEpochDay(), explicit.inferredEpochDay)
        assertEquals(18 * 60, explicit.inferredMinuteOfDay)

        val tomorrow = TaskNaturalParser.parse("Pay rent tomorrow 9:30am", referenceDate = ref)
        assertEquals(LocalDate.of(2026, 12, 4).toEpochDay(), tomorrow.inferredEpochDay)
        assertEquals(9 * 60 + 30, tomorrow.inferredMinuteOfDay)
    }

    @Test
    fun reminderCalculationRespectsZoneAndOffset() {
        val dec4 = LocalDate.of(2026, 12, 4).toEpochDay()
        val ist = ZoneId.of("Asia/Kolkata")
        val utc = ZoneId.of("UTC")

        val istMs = PlannerDateTime.computeReminderAtMillis(
            dueEpochDay = dec4,
            dueMinuteOfDay = 18 * 60,
            offsetMinutes = 10,
            zoneId = ist
        )!!
        val zonedIst = Instant.ofEpochMilli(istMs).atZone(ist)
        assertEquals(2026, zonedIst.year)
        assertEquals(12, zonedIst.monthValue)
        assertEquals(4, zonedIst.dayOfMonth)
        assertEquals(17, zonedIst.hour)
        assertEquals(50, zonedIst.minute)

        val utcMs = PlannerDateTime.computeReminderAtMillis(
            dueEpochDay = dec4,
            dueMinuteOfDay = 18 * 60,
            offsetMinutes = 0,
            zoneId = utc
        )!!
        assertTrue(utcMs > istMs)

        assertNull(PlannerDateTime.computeReminderAtMillis(null, 18 * 60, 0, utc))
        assertNull(PlannerDateTime.computeReminderAtMillis(dec4, 18 * 60, null, utc))
    }

    @Test
    fun calendarMonthGridAndEdgeClampingAreValid() {
        val dec2026 = YearMonth.of(2026, 12)
        val grid = PlannerDateTime.monthGridDates(dec2026)
        assertEquals(DayOfWeek.SUNDAY, grid.first().dayOfWeek)
        assertEquals(DayOfWeek.SATURDAY, grid.last().dayOfWeek)
        assertEquals(LocalDate.of(2026, 11, 29), grid.first())

        val clampedNonLeap = PlannerDateTime.clampDayForMonth(
            LocalDate.of(2026, 1, 31),
            YearMonth.of(2026, 2)
        )
        assertEquals(LocalDate.of(2026, 2, 28), clampedNonLeap)

        val clampedLeap = PlannerDateTime.clampDayForMonth(
            LocalDate.of(2024, 1, 31),
            YearMonth.of(2024, 2)
        )
        assertEquals(LocalDate.of(2024, 2, 29), clampedLeap)
    }

    @Test
    fun filterSortAndPrintableHtmlReflectActiveSettings() {
        val workCat = TaskCategoryEntity(id = 1L, name = "Work", isSystemSeed = true)
        val personalCat = TaskCategoryEntity(id = 2L, name = "Personal", position = 1, isSystemSeed = true)
        val dec4 = LocalDate.of(2026, 12, 4).toEpochDay()
        val dec5 = LocalDate.of(2026, 12, 5).toEpochDay()

        val yoga = TaskWithDetails(
            task = TaskEntity(
                id = 10L,
                title = "Yoga class at 6pm",
                categoryId = 1L,
                dueEpochDay = dec5,
                dueMinuteOfDay = 18 * 60,
                isFlagged = true
            ),
            category = workCat,
            subtasks = listOf(
                TaskSubTaskEntity(id = 100L, taskId = 10L, title = "Pack mat", position = 0)
            )
        )
        val groceries = TaskWithDetails(
            task = TaskEntity(
                id = 11L,
                title = "Buy greens",
                categoryId = 2L,
                dueEpochDay = dec4,
                priority = TaskPriority.HIGH
            ),
            category = personalCat
        )

        val workOnly = PlannerDateTime.filterAndSort(
            tasks = listOf(yoga, groceries),
            selectedCategoryId = 1L,
            searchQuery = "",
            sortOption = TaskSortOption.DUE_DATE
        )
        assertEquals(listOf("Yoga class at 6pm"), workOnly.map { it.task.title })

        val subtaskMatch = PlannerDateTime.filterAndSort(
            tasks = listOf(yoga, groceries),
            selectedCategoryId = null,
            searchQuery = "Pack mat",
            sortOption = TaskSortOption.TITLE
        )
        assertEquals(listOf("Yoga class at 6pm"), subtaskMatch.map { it.task.title })

        val htmlWithSub = PlannerDateTime.buildPrintableTaskHtml(
            items = workOnly,
            filterLabel = "Work",
            sortOption = TaskSortOption.DUE_DATE,
            showSubtasks = true
        )
        assertTrue(htmlWithSub.contains("Yoga class at 6pm"))
        assertTrue(htmlWithSub.contains("Filter: Work"))
        assertTrue(htmlWithSub.contains("Pack mat"))

        val htmlNoSub = PlannerDateTime.buildPrintableTaskHtml(
            items = workOnly,
            filterLabel = "Work",
            sortOption = TaskSortOption.DUE_DATE,
            showSubtasks = false
        )
        assertFalse(htmlNoSub.contains("Pack mat"))
    }
}
