package com.astra.app.data.model

import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class HabitStats(
    val habit: HabitEntity,
    val completedToday: Boolean,
    val forgivingStreakDays: Int,
    val resiliencePercent: Int,
    val missedYesterdayPreserved: Boolean,
    val consecutiveStreakDays: Int = forgivingStreakDays
)

data class SleepSummary(
    val avgHoursLast7Days: Double,
    val avgQualityLast7Days: Double,
    val sleepDebtHours: Double,
    val loggedNightsLast7Days: Int
)

enum class ReadinessTier(val label: String, val directive: String) {
    PEAK("Peak Readiness", "Cleared for heavy lifts & PR attempts"),
    STEADY("Steady Readiness", "Balanced recovery — ready for today"),
    RECOVERY("Recovery Focus", "Prioritize rest & early sleep tonight")
}

enum class ReadinessActionKind {
    ADD_WATER,
    CALM_BREATHING,
    START_WORKOUT
}

data class DailyReadinessSummary(
    val score: Int = 0,
    val hasAnyRealData: Boolean = false,
    val sleepScore: Int = 0,
    val sleepMinutes: Int = 0,
    val strainRecoveryScore: Int = 92,
    val strainLoadKg: Int = 0,
    val strainSessionTitle: String = "",
    val hydrationPercent: Int = 0,
    val habitAdherencePercent: Int = 75,
    val hasCustomHabits: Boolean = false,
    val tier: ReadinessTier = ReadinessTier.RECOVERY,
    val primaryActionLabel: String = "1-Min Calm Breathing",
    val primaryActionKind: ReadinessActionKind = ReadinessActionKind.CALM_BREATHING,
    val recommendations: List<String> = emptyList()
)

data class WeeklyReport(
    val startEpochDay: Long,
    val endEpochDay: Long,
    val workoutSessionsCount: Int,
    val totalTrainingVolumeKg: Int,
    val avgDailyCalories: Int,
    val avgDailyProteinG: Int,
    val loggedNutritionDays: Int,
    val sleepSummary: SleepSummary,
    val avgMoodScore: Double,
    val moodTrendLabel: String,
    val habitConsistencyPercent: Int,
    val insights: List<String>
)

/**
 * Pure domain calculations for Phase 2:
 * - Forgiving habit streak & resilience (Module 7)
 * - Sleep debt & 7-day averages (Module 5)
 * - Weekly auto-generated report & cross-module mood correlations (Modules 4 & 9)
 */
object WellnessCalculations {

    /**
     * Forgiving streak:
     * A single missed day does NOT break the streak if the habit was completed the day before
     * the miss. Two consecutive missed days reset the streak.
     */
    fun computeHabitStats(
        habit: HabitEntity,
        completedEpochDays: Set<Long>,
        todayEpochDay: Long
    ): HabitStats {
        val completedToday = completedEpochDays.contains(todayEpochDay)

        // Start counting backward from today if completed today, else from yesterday if completed yesterday,
        // or from two days ago if yesterday was a single forgiven miss (and today isn't over yet).
        var cursor = when {
            completedToday -> todayEpochDay
            completedEpochDays.contains(todayEpochDay - 1) -> todayEpochDay - 1
            completedEpochDays.contains(todayEpochDay - 2) -> todayEpochDay - 2
            else -> Long.MIN_VALUE
        }

        var streak = 0
        if (cursor != Long.MIN_VALUE) {
            while (completedEpochDays.contains(cursor)) {
                streak += 1
                if (completedEpochDays.contains(cursor - 1)) {
                    cursor -= 1
                } else if (completedEpochDays.contains(cursor - 2)) {
                    // Single missed day forgiven!
                    cursor -= 2
                } else {
                    break
                }
            }
        }

        val createdDay = java.time.Instant.ofEpochMilli(habit.createdAt)
            .atZone(java.time.ZoneId.systemDefault())
            .toLocalDate()
            .toEpochDay()
        val daysSinceCreation = max(1L, (todayEpochDay - createdDay) + 1L)
        val windowDays = min(30L, daysSinceCreation)
        val windowStart = todayEpochDay - windowDays + 1L
        val hitsInWindow = completedEpochDays.count { it in windowStart..todayEpochDay }
        val resilience = ((hitsInWindow.toDouble() / windowDays.toDouble()) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val missedYesterdayPreserved = !completedToday &&
            !completedEpochDays.contains(todayEpochDay - 1) &&
            completedEpochDays.contains(todayEpochDay - 2)

        var strictCursor = when {
            completedToday -> todayEpochDay
            completedEpochDays.contains(todayEpochDay - 1) -> todayEpochDay - 1
            else -> Long.MIN_VALUE
        }
        var strictStreak = 0
        if (strictCursor != Long.MIN_VALUE) {
            while (completedEpochDays.contains(strictCursor)) {
                strictStreak += 1
                strictCursor -= 1
            }
        }

        return HabitStats(
            habit = habit,
            completedToday = completedToday,
            forgivingStreakDays = streak,
            resiliencePercent = resilience,
            missedYesterdayPreserved = missedYesterdayPreserved,
            consecutiveStreakDays = strictStreak
        )
    }

    fun computeSleepSummary(
        logs: List<SleepLogEntity>,
        targetHours: Double,
        todayEpochDay: Long
    ): SleepSummary {
        val start = todayEpochDay - 6L
        val recent = logs.filter { it.dateEpochDay in start..todayEpochDay }
        if (recent.isEmpty()) {
            return SleepSummary(
                avgHoursLast7Days = 0.0,
                avgQualityLast7Days = 0.0,
                sleepDebtHours = 0.0,
                loggedNightsLast7Days = 0
            )
        }
        val avgHours = ((recent.map { it.durationHours }.average()) * 10.0).roundToInt() / 10.0
        val avgQuality = ((recent.map { it.qualityRating }.average()) * 10.0).roundToInt() / 10.0
        val debt = recent.sumOf { max(0.0, targetHours - it.durationHours) }
        val roundedDebt = (debt * 10.0).roundToInt() / 10.0

        return SleepSummary(
            avgHoursLast7Days = avgHours,
            avgQualityLast7Days = avgQuality,
            sleepDebtHours = roundedDebt,
            loggedNightsLast7Days = recent.size
        )
    }

    fun computeWeeklyReport(
        todayEpochDay: Long,
        sleepTargetHours: Double,
        foodLogs: List<FoodLogEntity>,
        sessions: List<WorkoutSessionEntity>,
        sets: List<WorkoutSetEntity>,
        sleepLogs: List<SleepLogEntity>,
        moodLogs: List<MoodLogEntity>,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>
    ): WeeklyReport {
        val start = todayEpochDay - 6L

        // Workouts
        val weekSessions = sessions.filter { it.dateEpochDay in start..todayEpochDay && it.completedAt != null }
        val weekSessionIds = weekSessions.map { it.id }.toSet()
        val weekVolume = sets.filter { it.sessionId in weekSessionIds }
            .sumOf { it.weightKg * it.reps }
            .roundToInt()

        // Nutrition (averaged across days that actually have logs)
        val weekFood = foodLogs.filter { it.dateEpochDay in start..todayEpochDay }
        val foodByDay = weekFood.groupBy { it.dateEpochDay }
        val nutritionDays = foodByDay.size
        val avgCalories = if (nutritionDays > 0) {
            (foodByDay.values.sumOf { day -> day.sumOf { it.calories } } / nutritionDays.toDouble()).roundToInt()
        } else 0
        val avgProtein = if (nutritionDays > 0) {
            (foodByDay.values.sumOf { day -> day.sumOf { it.proteinG } } / nutritionDays.toDouble()).roundToInt()
        } else 0

        // Sleep
        val sleepSummary = computeSleepSummary(sleepLogs, sleepTargetHours, todayEpochDay)

        // Mood
        val weekMoods = moodLogs.filter { it.dateEpochDay in start..todayEpochDay }
            .sortedBy { it.dateEpochDay }
        val avgMood = if (weekMoods.isNotEmpty()) {
            ((weekMoods.map { it.moodScore }.average()) * 10.0).roundToInt() / 10.0
        } else 0.0

        val moodTrend = if (weekMoods.size >= 4) {
            val mid = weekMoods.size / 2
            val firstHalf = weekMoods.take(mid).map { it.moodScore }.average()
            val secondHalf = weekMoods.drop(mid).map { it.moodScore }.average()
            when {
                secondHalf - firstHalf >= 0.4 -> "Improving"
                firstHalf - secondHalf >= 0.4 -> "Dipping"
                else -> "Steady"
            }
        } else if (weekMoods.isNotEmpty()) {
            "Building baseline"
        } else {
            "No check-ins yet"
        }

        // Habit consistency
        val weekHabitHits = habitLogs.count { it.dateEpochDay in start..todayEpochDay }
        val possibleHits = habits.size * 7
        val habitConsistency = if (possibleHits > 0) {
            ((weekHabitHits.toDouble() / possibleHits.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        } else 0

        // Cross-module correlation insights (Module 4 + Module 9)
        val insights = buildCorrelationInsights(
            moodLogs = moodLogs,
            sleepLogs = sleepLogs,
            sessions = sessions,
            sleepSummary = sleepSummary,
            weekSessionsCount = weekSessions.size
        )

        return WeeklyReport(
            startEpochDay = start,
            endEpochDay = todayEpochDay,
            workoutSessionsCount = weekSessions.size,
            totalTrainingVolumeKg = weekVolume,
            avgDailyCalories = avgCalories,
            avgDailyProteinG = avgProtein,
            loggedNutritionDays = nutritionDays,
            sleepSummary = sleepSummary,
            avgMoodScore = avgMood,
            moodTrendLabel = moodTrend,
            habitConsistencyPercent = habitConsistency,
            insights = insights
        )
    }

    private fun buildCorrelationInsights(
        moodLogs: List<MoodLogEntity>,
        sleepLogs: List<SleepLogEntity>,
        sessions: List<WorkoutSessionEntity>,
        sleepSummary: SleepSummary,
        weekSessionsCount: Int
    ): List<String> {
        val insights = mutableListOf<String>()

        // Mood vs Sleep correlation across all matching days
        val sleepByDay = sleepLogs.associateBy { it.dateEpochDay }
        val moodWithSleep = moodLogs.mapNotNull { mood ->
            sleepByDay[mood.dateEpochDay]?.let { sleep -> mood.moodScore to sleep.durationHours }
        }
        val lowSleepMoods = moodWithSleep.filter { it.second < 6.0 }.map { it.first }
        val goodSleepMoods = moodWithSleep.filter { it.second >= 7.0 }.map { it.first }
        if (lowSleepMoods.isNotEmpty() && goodSleepMoods.isNotEmpty()) {
            val lowAvg = ((lowSleepMoods.average()) * 10.0).roundToInt() / 10.0
            val goodAvg = ((goodSleepMoods.average()) * 10.0).roundToInt() / 10.0
            insights.add("Mood averages $goodAvg/5 on 7h+ sleep vs $lowAvg/5 on under 6h sleep.")
        }

        // Mood on Workout Days vs Rest Days
        val workoutDays = sessions.filter { it.completedAt != null }.map { it.dateEpochDay }.toSet()
        val workoutDayMoods = moodLogs.filter { it.dateEpochDay in workoutDays }.map { it.moodScore }
        val restDayMoods = moodLogs.filter { it.dateEpochDay !in workoutDays }.map { it.moodScore }
        if (workoutDayMoods.isNotEmpty() && restDayMoods.isNotEmpty()) {
            val wAvg = ((workoutDayMoods.average()) * 10.0).roundToInt() / 10.0
            val rAvg = ((restDayMoods.average()) * 10.0).roundToInt() / 10.0
            if (wAvg > rAvg) {
                insights.add("Training days lift your mood: $wAvg/5 on workout days vs $rAvg/5 on non-training days.")
            }
        }

        if (sleepSummary.sleepDebtHours >= 4.0) {
            insights.add("You've accumulated ${sleepSummary.sleepDebtHours}h of sleep debt this week—prioritize an earlier wind-down.")
        } else if (sleepSummary.loggedNightsLast7Days >= 4 && sleepSummary.sleepDebtHours <= 1.5) {
            insights.add("Strong sleep consistency this week (${sleepSummary.avgHoursLast7Days}h avg, minimal debt).")
        }

        if (weekSessionsCount >= 3) {
            insights.add("Solid training rhythm: $weekSessionsCount completed workouts in the last 7 days.")
        }

        if (insights.isEmpty()) {
            insights.add("Keep logging mood, sleep, meals, and workouts—ASTRA surfaces cross-module patterns once data overlaps.")
        }

        return insights
    }

    /**
     * Computes actionable 0–100 Day-Wise Readiness strictly from day-scoped Room data:
     * 1. Last Night's Sleep (35%)
     * 2. Yesterday's Training Strain Recovery (25%)
     * 3. Day's Hydration % (20%)
     * 4. Day's Habits Adherence % (20%, neutral 75% baseline when no habits exist)
     */
    fun computeDailyReadiness(
        epochDay: Long,
        sleepTargetHours: Double,
        waterTargetMl: Int,
        sleepLogs: List<SleepLogEntity>,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        waterLogsForDay: List<WaterLogEntity>,
        habits: List<HabitEntity> = emptyList(),
        habitLogs: List<HabitLogEntity> = emptyList()
    ): DailyReadinessSummary {
        val yesterdayDay = epochDay - 1L
        val targetDateKey = LocalDate.ofEpochDay(epochDay).toString()

        // 1. Sleep (35%)
        val sleepForDay = sleepLogs.firstOrNull {
            it.dateEpochDay == epochDay || (it.dateKey.isNotBlank() && it.dateKey == targetDateKey)
        }
        val targetSleepMinutes = (max(4.0, sleepTargetHours) * 60.0).roundToInt()
        val sleepMinutes = sleepForDay?.let { (it.durationHours * 60.0).roundToInt().coerceAtLeast(0) } ?: 0
        val sleepScore = if (sleepForDay != null) {
            ((sleepMinutes.toDouble() / targetSleepMinutes.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        } else 0

        // 2. Yesterday's Training Strain Recovery (25%)
        val completedSessions = workoutSessions.filter { it.completedAt != null }
        val yesterdaySessions = completedSessions.filter { it.dateEpochDay == yesterdayDay }
        val strainIds = yesterdaySessions.map { it.id }.toSet()
        val yesterdaySets = workoutSets.filter { it.sessionId in strainIds }
        val strainVolumeKg = yesterdaySets.sumOf { it.weightKg * it.reps }.roundToInt()
        val strainSetsCount = yesterdaySets.size
        val strainTitle = yesterdaySessions.lastOrNull()?.title.orEmpty()
        val hasYesterdayStrain = yesterdaySessions.isNotEmpty()
        val strainRecoveryScore = when {
            !hasYesterdayStrain -> 92
            strainVolumeKg >= 8_000 || strainSetsCount >= 24 -> 58
            strainVolumeKg >= 4_500 || strainSetsCount >= 16 -> 70
            else -> 82
        }

        // 3. Today's Hydration (20%)
        val totalWaterMl = waterLogsForDay.sumOf { it.amountMl }
        val hydrationPercent = if (waterTargetMl > 0) {
            ((totalWaterMl.toDouble() / waterTargetMl.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        } else 0

        // 4. Today's Habits Adherence (20%)
        val completedHabitIdsForDay = habitLogs
            .filter {
                it.completed && (it.dateKey == targetDateKey || (it.dateKey.isBlank() && it.dateEpochDay == epochDay))
            }
            .map { it.habitId }
            .toSet()
        val hasCustomHabits = habits.isNotEmpty()
        val completedHabitsCount = if (hasCustomHabits) {
            habits.count { it.id in completedHabitIdsForDay }
        } else 0
        val habitAdherencePercent = if (hasCustomHabits) {
            ((completedHabitsCount.toDouble() / habits.size.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        } else 75

        val hasSleep = sleepForDay != null
        val hasHydration = totalWaterMl > 0
        val hasHabitLog = completedHabitsCount > 0
        val hasAnyRealData = hasSleep || hasHydration || hasYesterdayStrain || hasHabitLog

        val totalScore = if (!hasAnyRealData) {
            0
        } else {
            (sleepScore * 0.35 +
                strainRecoveryScore * 0.25 +
                hydrationPercent * 0.20 +
                habitAdherencePercent * 0.20)
                .roundToInt()
                .coerceIn(0, 100)
        }

        val tier = when {
            totalScore >= 80 -> ReadinessTier.PEAK
            totalScore >= 60 -> ReadinessTier.STEADY
            else -> ReadinessTier.RECOVERY
        }

        val (actionKind, actionLabel) = when {
            !hasAnyRealData || tier == ReadinessTier.RECOVERY || (hasSleep && sleepScore < 65) ->
                ReadinessActionKind.CALM_BREATHING to "1-Min Calm Breathing"
            else ->
                ReadinessActionKind.START_WORKOUT to "Start Workout"
        }

        val recommendations = buildList {
            if (!hasAnyRealData) {
                add("Enable Usage Access in Sleep to track automatically")
                add("Yesterday's training strain is factored automatically")
                add("Check off today's habits or start Calm Breathing")
            } else {
                if (hasSleep) {
                    val hrsStr = String.format(Locale.US, "%.1f", sleepMinutes / 60.0)
                    if (sleepScore >= 85) {
                        add("${hrsStr}h sleep hit target ($sleepScore%)")
                    } else {
                        add("${hrsStr}h sleep vs ${sleepTargetHours.toInt()}h target ($sleepScore%)")
                    }
                } else {
                    add("No sleep logged for this night yet")
                }

                if (hasYesterdayStrain) {
                    add("Yesterday: $strainTitle (${strainVolumeKg} kg)")
                } else {
                    add("Rested yesterday — low fatigue load")
                }

                if (hasCustomHabits) {
                    add("Habits today: $completedHabitsCount / ${habits.size} (${habitAdherencePercent}%)")
                } else {
                    add("Ready for today")
                }
            }
        }.take(3)

        return DailyReadinessSummary(
            score = totalScore,
            hasAnyRealData = hasAnyRealData,
            sleepScore = sleepScore,
            sleepMinutes = sleepMinutes,
            strainRecoveryScore = strainRecoveryScore,
            strainLoadKg = strainVolumeKg,
            strainSessionTitle = strainTitle,
            hydrationPercent = hydrationPercent,
            habitAdherencePercent = habitAdherencePercent,
            hasCustomHabits = hasCustomHabits,
            tier = tier,
            primaryActionLabel = actionLabel,
            primaryActionKind = actionKind,
            recommendations = recommendations
        )
    }

    /**
     * Returns 7 bars (earliest to todayEpochDay) normalized 0..1 against sleepTargetHours.
     */
    fun compute7DaySleepBars(
        logs: List<SleepLogEntity>,
        targetHours: Double,
        todayEpochDay: Long
    ): List<Pair<String, Float>> {
        val byDay = logs.associateBy { it.dateEpochDay }
        val denom = max(6.0, targetHours)
        return (6L downTo 0L).map { offset ->
            val day = todayEpochDay - offset
            val label = LocalDate.ofEpochDay(day)
                .dayOfWeek
                .getDisplayName(TextStyle.NARROW, Locale.US)
            val hrs = byDay[day]?.durationHours ?: 0.0
            label to (hrs / denom).toFloat().coerceIn(0f, 1f)
        }
    }
}
