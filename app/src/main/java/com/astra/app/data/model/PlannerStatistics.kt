package com.astra.app.data.model

import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.roundToInt

enum class DonutPeriod(val label: String, val days: Int?) {
    SEVEN_DAYS("In 7 days", 7),
    THIRTY_DAYS("In 30 days", 30),
    ALL_TIME("All time", null)
}

enum class DonutMode(val label: String) {
    COMPLETED_VS_PENDING("Completed Tasks"),
    BY_PRIORITY("All Tasks Breakdown")
}

data class DailyCompletionBar(
    val date: LocalDate,
    val dayLabel: String,
    val count: Int
)

data class DailyFocusBar(
    val date: LocalDate,
    val dayLabel: String,
    val minutes: Int
)

data class PlannerWeekMetrics(
    val weekStartSunday: LocalDate,
    val weekEndSaturday: LocalDate,
    val weekRangeLabel: String,
    val dailyCompletedBars: List<DailyCompletionBar>,
    val tasksDueInWeek: Int,
    val completedDueInWeek: Int,
    val completionRatePct: Int,
    val mostProductiveDay: LocalDate?,
    val mostProductiveLabel: String,
    val dailyFocusBars: List<DailyFocusBar>,
    val totalFocusMinutes: Int
)

data class AnnualHeatmapData(
    val year: Int,
    val cellsByDate: Map<LocalDate, Int>,
    val startSunday: LocalDate,
    val endSaturday: LocalDate,
    val totalCompletions: Int,
    val maxDayCount: Int
)

data class DonutBreakdown(
    val completedCount: Int,
    val pendingCount: Int,
    val totalCount: Int
)

data class CategoryTaskSummary(
    val categoryId: Long?,
    val name: String,
    val colorHex: String,
    val completedCount: Int,
    val totalCount: Int
)

data class CompactPlannerInsights(
    val doneToday: Int,
    val pendingTotal: Int,
    val sevenDayRatePct: Int,
    val dailyBarsLast7Days: List<DailyCompletionBar>,
    val categoryBreakdowns: List<CategoryTaskSummary>,
    val onTimePct: Int?,
    val streakDays: Int,
    val totalTasks: Int
)

object PlannerStatistics {

    private val shortWeekDayLabels = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    private val rangeFormatter = DateTimeFormatter.ofPattern("d/M")
    private val productiveDayFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")

    fun sundayOfWeek(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))

    fun completedLocalDate(task: TaskEntity, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate? {
        val ts = task.completedAt ?: return null
        if (!task.isCompleted) return null
        return Instant.ofEpochMilli(ts).atZone(zoneId).toLocalDate()
    }

    fun computeOverallCounts(tasks: List<TaskEntity>): Pair<Int, Int> {
        val completed = tasks.count { it.isCompleted }
        val pending = tasks.count { !it.isCompleted }
        return completed to pending
    }

    fun computeAnnualHeatmap(
        tasks: List<TaskEntity>,
        year: Int,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): AnnualHeatmapData {
        val counts = mutableMapOf<LocalDate, Int>()
        for (task in tasks) {
            val doneDate = completedLocalDate(task, zoneId) ?: continue
            if (doneDate.year == year) {
                counts[doneDate] = (counts[doneDate] ?: 0) + 1
            }
        }
        val firstDay = LocalDate.of(year, 1, 1)
        val lastDay = LocalDate.of(year, 12, 31)
        val startSunday = firstDay.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        val endSaturday = lastDay.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
        return AnnualHeatmapData(
            year = year,
            cellsByDate = counts,
            startSunday = startSunday,
            endSaturday = endSaturday,
            totalCompletions = counts.values.sum(),
            maxDayCount = counts.values.maxOrNull() ?: 0
        )
    }

    fun computeDonutBreakdown(
        tasks: List<TaskEntity>,
        period: DonutPeriod,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): DonutBreakdown {
        val days = period.days
        val filtered = if (days == null) {
            tasks
        } else {
            val windowStartEpoch = today.minusDays((days - 1).toLong()).toEpochDay()
            val windowEndEpoch = today.plusDays((days - 1).toLong()).toEpochDay()
            tasks.filter { t ->
                val doneDay = completedLocalDate(t, zoneId)?.toEpochDay()
                val dueDay = t.dueEpochDay
                (doneDay != null && doneDay in windowStartEpoch..windowEndEpoch) ||
                    (dueDay != null && dueDay in windowStartEpoch..windowEndEpoch)
            }
        }
        val completed = filtered.count { it.isCompleted }
        val pending = filtered.count { !it.isCompleted }
        return DonutBreakdown(
            completedCount = completed,
            pendingCount = pending,
            totalCount = filtered.size
        )
    }

    fun computeWeekMetrics(
        tasks: List<TaskEntity>,
        focusSessions: List<FocusSessionEntity>,
        weekStartSunday: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): PlannerWeekMetrics {
        val startSunday = sundayOfWeek(weekStartSunday)
        val endSaturday = startSunday.plusDays(6)
        val weekRange = "${startSunday.format(rangeFormatter)}-${endSaturday.format(rangeFormatter)}"

        val completionsByDate = mutableMapOf<LocalDate, Int>()
        for (t in tasks) {
            val doneDate = completedLocalDate(t, zoneId) ?: continue
            if (!doneDate.isBefore(startSunday) && !doneDate.isAfter(endSaturday)) {
                completionsByDate[doneDate] = (completionsByDate[doneDate] ?: 0) + 1
            }
        }

        val dailyBars = (0..6).map { offset ->
            val d = startSunday.plusDays(offset.toLong())
            DailyCompletionBar(
                date = d,
                dayLabel = shortWeekDayLabels[offset],
                count = completionsByDate[d] ?: 0
            )
        }

        val startEpoch = startSunday.toEpochDay()
        val endEpoch = endSaturday.toEpochDay()
        val dueInWeek = tasks.filter { t ->
            val d = t.dueEpochDay
            d != null && d in startEpoch..endEpoch
        }
        val completedDueInWeek = dueInWeek.count { it.isCompleted }
        val completionRatePct = if (dueInWeek.isEmpty()) {
            0
        } else {
            ((completedDueInWeek * 100.0) / dueInWeek.size.toDouble()).roundToInt()
        }

        // Most productive day: max completions (> 0), ties break to earliest date in week
        val bestBar = dailyBars
            .filter { it.count > 0 }
            .maxWithOrNull(compareBy<DailyCompletionBar> { it.count }.thenByDescending { it.date })
        val bestDate = bestBar?.date
        val bestLabel = bestDate?.format(productiveDayFormatter) ?: "--"

        val focusByEpoch = mutableMapOf<Long, Int>()
        for (f in focusSessions) {
            if (f.dateEpochDay in startEpoch..endEpoch) {
                focusByEpoch[f.dateEpochDay] = (focusByEpoch[f.dateEpochDay] ?: 0) + f.durationMinutes.coerceAtLeast(0)
            }
        }
        val dailyFocusBars = (0..6).map { offset ->
            val d = startSunday.plusDays(offset.toLong())
            DailyFocusBar(
                date = d,
                dayLabel = shortWeekDayLabels[offset],
                minutes = focusByEpoch[d.toEpochDay()] ?: 0
            )
        }

        return PlannerWeekMetrics(
            weekStartSunday = startSunday,
            weekEndSaturday = endSaturday,
            weekRangeLabel = weekRange,
            dailyCompletedBars = dailyBars,
            tasksDueInWeek = dueInWeek.size,
            completedDueInWeek = completedDueInWeek,
            completionRatePct = completionRatePct,
            mostProductiveDay = bestDate,
            mostProductiveLabel = bestLabel,
            dailyFocusBars = dailyFocusBars,
            totalFocusMinutes = dailyFocusBars.sumOf { it.minutes }
        )
    }

    fun computeCompactInsights(
        tasks: List<TaskEntity>,
        categories: List<TaskCategoryEntity>,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): CompactPlannerInsights {
        val windowStart = today.minusDays(6)
        val windowStartEpoch = windowStart.toEpochDay()
        val todayEpoch = today.toEpochDay()

        val completionsByDate = mutableMapOf<LocalDate, Int>()
        var doneToday = 0
        var dueOrDoneLast7Total = 0
        var dueOrDoneLast7Completed = 0
        var withDueCompletedCount = 0
        var onTimeCount = 0

        for (t in tasks) {
            val doneDate = completedLocalDate(t, zoneId)
            if (doneDate != null) {
                completionsByDate[doneDate] = (completionsByDate[doneDate] ?: 0) + 1
                if (doneDate == today) doneToday++
                if (t.dueEpochDay != null) {
                    withDueCompletedCount++
                    if (doneDate.toEpochDay() <= t.dueEpochDay) {
                        onTimeCount++
                    }
                }
            }
            val dueEpoch = t.dueEpochDay
            val doneInWindow = doneDate != null && doneDate.toEpochDay() in windowStartEpoch..todayEpoch
            val dueInWindow = dueEpoch != null && dueEpoch in windowStartEpoch..todayEpoch
            if (doneInWindow || dueInWindow) {
                dueOrDoneLast7Total++
                if (t.isCompleted) dueOrDoneLast7Completed++
            }
        }

        val sevenDayRatePct = if (dueOrDoneLast7Total > 0) {
            ((dueOrDoneLast7Completed * 100.0) / dueOrDoneLast7Total.toDouble()).roundToInt().coerceIn(0, 100)
        } else 0

        val dailyBars = (0..6).map { offset ->
            val d = windowStart.plusDays(offset.toLong())
            DailyCompletionBar(
                date = d,
                dayLabel = d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.US),
                count = completionsByDate[d] ?: 0
            )
        }

        // Consecutive days streak with >= 1 completion (anchored at today or yesterday)
        var streak = 0
        var cursor = if ((completionsByDate[today] ?: 0) > 0) today else today.minusDays(1)
        while ((completionsByDate[cursor] ?: 0) > 0) {
            streak++
            cursor = cursor.minusDays(1)
        }

        val catById = categories.associateBy { it.id }
        val groupedByCat = tasks.groupBy { t ->
            val cid = t.categoryId
            if (cid != null && cid in catById) cid else null
        }
        val categorySummaries = groupedByCat.entries
            .filter { it.value.isNotEmpty() }
            .map { (cid, list) ->
                val cat = cid?.let { catById[it] }
                CategoryTaskSummary(
                    categoryId = cid,
                    name = cat?.name ?: "Uncategorized",
                    colorHex = cat?.colorHex ?: "#3E8EF7",
                    completedCount = list.count { it.isCompleted },
                    totalCount = list.size
                )
            }
            .sortedByDescending { it.totalCount }

        val onTimePct = if (withDueCompletedCount > 0) {
            ((onTimeCount * 100.0) / withDueCompletedCount.toDouble()).roundToInt().coerceIn(0, 100)
        } else null

        return CompactPlannerInsights(
            doneToday = doneToday,
            pendingTotal = tasks.count { !it.isCompleted },
            sevenDayRatePct = sevenDayRatePct,
            dailyBarsLast7Days = dailyBars,
            categoryBreakdowns = categorySummaries,
            onTimePct = onTimePct,
            streakDays = streak,
            totalTasks = tasks.size
        )
    }
}
