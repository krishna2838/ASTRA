package com.astra.app

import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.model.DonutPeriod
import com.astra.app.data.model.PlannerStatistics
import com.astra.app.data.model.TaskPriority
import com.astra.app.widget.AstraWidgetKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class PlannerStatisticsAndWidgetTest {

    private val zone: ZoneId = ZoneId.of("UTC")

    private fun epochMillis(date: LocalDate, hour: Int = 12): Long =
        LocalDateTime.of(date.year, date.month, date.dayOfMonth, hour, 0)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()

    @Test
    fun plannerFixtureMatchesPhase05AcceptanceNumbers() {
        val nov29 = LocalDate.of(2026, 11, 29)
        val dec2 = LocalDate.of(2026, 12, 2)
        val dec3 = LocalDate.of(2026, 12, 3)
        val dec4 = LocalDate.of(2026, 12, 4)

        val tasks = listOf(
            TaskEntity(
                id = 1,
                title = "Yoga class at 6pm",
                priority = TaskPriority.MEDIUM,
                dueEpochDay = dec4.toEpochDay(),
                dueMinuteOfDay = 18 * 60,
                isCompleted = false,
                completedAt = null
            ),
            TaskEntity(
                id = 2,
                title = "A",
                dueEpochDay = dec2.toEpochDay(),
                isCompleted = true,
                completedAt = epochMillis(dec2, 10)
            ),
            TaskEntity(
                id = 3,
                title = "B",
                dueEpochDay = dec2.toEpochDay(),
                isCompleted = true,
                completedAt = epochMillis(dec2, 14)
            ),
            TaskEntity(
                id = 4,
                title = "C",
                dueEpochDay = dec3.toEpochDay(),
                isCompleted = true,
                completedAt = epochMillis(dec3, 16)
            )
        )
        val focusSessions = listOf(
            FocusSessionEntity(id = 1, dateEpochDay = dec2.toEpochDay(), label = "Deep Work", durationMinutes = 25),
            FocusSessionEntity(id = 2, dateEpochDay = dec3.toEpochDay(), label = "Study", durationMinutes = 20)
        )

        val (completed, pending) = PlannerStatistics.computeOverallCounts(tasks)
        assertEquals(3, completed)
        assertEquals(1, pending)

        val week = PlannerStatistics.computeWeekMetrics(
            tasks = tasks,
            focusSessions = focusSessions,
            weekStartSunday = nov29,
            zoneId = zone
        )
        assertEquals(75, week.completionRatePct)
        assertEquals(dec2, week.mostProductiveDay)
        assertEquals(45, week.totalFocusMinutes)
        assertEquals("29/11-5/12", week.weekRangeLabel)
        assertEquals(listOf(0, 0, 0, 2, 1, 0, 0), week.dailyCompletedBars.map { it.count })
        assertEquals(listOf(0, 0, 0, 25, 20, 0, 0), week.dailyFocusBars.map { it.minutes })
    }

    @Test
    fun tieOnMostProductiveDayResolvesToEarliestDateAndEmptyWeekShowsDash() {
        val nov29 = LocalDate.of(2026, 11, 29)
        val dec1 = LocalDate.of(2026, 12, 1)
        val dec3 = LocalDate.of(2026, 12, 3)

        val tiedTasks = listOf(
            TaskEntity(id = 1, title = "T1", dueEpochDay = dec1.toEpochDay(), isCompleted = true, completedAt = epochMillis(dec1)),
            TaskEntity(id = 2, title = "T2", dueEpochDay = dec3.toEpochDay(), isCompleted = true, completedAt = epochMillis(dec3))
        )
        val tiedMetrics = PlannerStatistics.computeWeekMetrics(
            tasks = tiedTasks,
            focusSessions = emptyList(),
            weekStartSunday = nov29,
            zoneId = zone
        )
        assertEquals(dec1, tiedMetrics.mostProductiveDay)
        assertEquals(100, tiedMetrics.completionRatePct)
        assertEquals(0, tiedMetrics.totalFocusMinutes)

        val emptyMetrics = PlannerStatistics.computeWeekMetrics(
            tasks = tiedTasks,
            focusSessions = emptyList(),
            weekStartSunday = LocalDate.of(2026, 11, 15),
            zoneId = zone
        )
        assertNull(emptyMetrics.mostProductiveDay)
        assertEquals("--", emptyMetrics.mostProductiveLabel)
        assertEquals(0, emptyMetrics.completionRatePct)
        assertEquals(0, emptyMetrics.totalFocusMinutes)
    }

    @Test
    fun undatedTasksIncludedInOverallAndAllTimeDonutAndHeatmapCountsByYear() {
        val dec3 = LocalDate.of(2026, 12, 3)
        val lastYear = LocalDate.of(2025, 6, 10)
        val tasks = listOf(
            TaskEntity(id = 1, title = "Undated pending", dueEpochDay = null, isCompleted = false),
            TaskEntity(id = 2, title = "Undated done 2026", dueEpochDay = null, isCompleted = true, completedAt = epochMillis(dec3)),
            TaskEntity(id = 3, title = "Done 2025", dueEpochDay = lastYear.toEpochDay(), isCompleted = true, completedAt = epochMillis(lastYear))
        )

        assertEquals(2 to 1, PlannerStatistics.computeOverallCounts(tasks))

        val allTime = PlannerStatistics.computeDonutBreakdown(tasks, DonutPeriod.ALL_TIME, today = dec3, zoneId = zone)
        assertEquals(2, allTime.completedCount)
        assertEquals(1, allTime.pendingCount)

        val sevenDays = PlannerStatistics.computeDonutBreakdown(tasks, DonutPeriod.SEVEN_DAYS, today = dec3, zoneId = zone)
        assertEquals(1, sevenDays.completedCount)
        assertEquals(0, sevenDays.pendingCount)

        val heatmap2026 = PlannerStatistics.computeAnnualHeatmap(tasks, 2026, zoneId = zone)
        assertEquals(1, heatmap2026.totalCompletions)
        assertEquals(1, heatmap2026.cellsByDate[dec3])

        val heatmap2024 = PlannerStatistics.computeAnnualHeatmap(tasks, 2024, zoneId = zone)
        assertEquals(0, heatmap2024.totalCompletions)
    }

    @Test
    fun widgetGalleryCoversFourHighUtilityAstraWidgets() {
        assertEquals(
            listOf(
                AstraWidgetKind.QUICK_ACTIONS,
                AstraWidgetKind.WATER,
                AstraWidgetKind.TODAY_TASKS,
                AstraWidgetKind.DAILY_SNAPSHOT
            ),
            AstraWidgetKind.entries
        )
        assertEquals(4, AstraWidgetKind.entries.size)
    }

    @Test
    fun computeCompactInsightsAggregatesTodayRateStreakAndNonEmptyCategories() {
        val dec16 = LocalDate.of(2026, 12, 16)
        val dec15 = dec16.minusDays(1)
        val cats = listOf(
            TaskCategoryEntity(id = 1L, name = "Work", colorHex = "#3E8EF7"),
            TaskCategoryEntity(id = 2L, name = "Empty", colorHex = "#22C55E")
        )
        val tasks = listOf(
            TaskEntity(
                id = 1L,
                title = "Done today",
                categoryId = 1L,
                dueEpochDay = dec16.toEpochDay(),
                isCompleted = true,
                completedAt = epochMillis(dec16, 10)
            ),
            TaskEntity(
                id = 2L,
                title = "Done yesterday",
                categoryId = 1L,
                dueEpochDay = dec15.toEpochDay(),
                isCompleted = true,
                completedAt = epochMillis(dec15, 11)
            ),
            TaskEntity(
                id = 3L,
                title = "Pending today",
                categoryId = 1L,
                dueEpochDay = dec16.toEpochDay(),
                isCompleted = false
            )
        )
        val insights = PlannerStatistics.computeCompactInsights(tasks, cats, today = dec16, zoneId = zone)
        assertEquals(1, insights.doneToday)
        assertEquals(1, insights.pendingTotal)
        assertEquals(67, insights.sevenDayRatePct)
        assertEquals(2, insights.streakDays)
        assertEquals(100, insights.onTimePct)
        assertEquals(1, insights.categoryBreakdowns.size)
        assertEquals("Work", insights.categoryBreakdowns.first().name)
    }
}
