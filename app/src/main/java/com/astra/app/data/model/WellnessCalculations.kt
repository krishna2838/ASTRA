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
    val missedYesterdayPreserved: Boolean
)

data class SleepSummary(
    val avgHoursLast7Days: Double,
    val avgQualityLast7Days: Double,
    val sleepDebtHours: Double,
    val loggedNightsLast7Days: Int
)

data class DailyReadinessSummary(
    val score: Int = 0,
    val hasAnyRealData: Boolean = false,
    val sleepScore: Int = 0,
    val strainLoadKg: Int = 0,
    val strainSessionTitle: String = "",
    val hydrationPercent: Int = 0,
    val stressScoreToday: Int? = null,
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

        return HabitStats(
            habit = habit,
            completedToday = completedToday,
            forgivingStreakDays = streak,
            resiliencePercent = resilience,
            missedYesterdayPreserved = missedYesterdayPreserved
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
     * Computes actionable 0–100 Daily Readiness from real Room workout strain, sleep,
     * hydration completion %, and today's stress check-in. Returns score = 0 and
     * hasAnyRealData = false when the user has not logged any inputs yet.
     */
    fun computeDailyReadiness(
        epochDay: Long,
        sleepTargetHours: Double,
        waterTargetMl: Int,
        sleepLogs: List<SleepLogEntity>,
        moodLogs: List<MoodLogEntity>,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        waterLogsForDay: List<WaterLogEntity>
    ): DailyReadinessSummary {
        val yesterdayDay = epochDay - 1L
        val completedSessions = workoutSessions.filter { it.completedAt != null }
        val yesterdaySessions = completedSessions.filter { it.dateEpochDay == yesterdayDay }
        val recentSessions = if (yesterdaySessions.isNotEmpty()) {
            yesterdaySessions
        } else {
            completedSessions.filter { it.dateEpochDay == epochDay }
        }
        val strainIds = recentSessions.map { it.id }.toSet()
        val strainVolumeKg = workoutSets.filter { it.sessionId in strainIds }
            .sumOf { it.weightKg * it.reps }
            .roundToInt()
        val strainTitle = recentSessions.lastOrNull()?.title.orEmpty()

        val recentSleep = sleepLogs.firstOrNull { it.dateEpochDay == epochDay }
            ?: sleepLogs.firstOrNull { it.dateEpochDay == yesterdayDay }
        val sleepScore = if (recentSleep != null) {
            val durRatio = (recentSleep.durationHours / max(4.0, sleepTargetHours)).coerceIn(0.0, 1.15)
            val qualRatio = (recentSleep.qualityRating / 5.0).coerceIn(0.2, 1.0)
            (((durRatio * 0.7) + (qualRatio * 0.3)) * 100.0).roundToInt().coerceIn(10, 100)
        } else 0

        val totalWaterMl = waterLogsForDay.sumOf { it.amountMl }
        val hydrationPercent = if (waterTargetMl > 0) {
            ((totalWaterMl.toDouble() / waterTargetMl.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        } else 0

        val todayMood = moodLogs.firstOrNull { it.dateEpochDay == epochDay }
        val hasSleep = recentSleep != null
        val hasHydration = waterLogsForDay.isNotEmpty()
        val hasStrain = recentSessions.isNotEmpty()
        val hasMood = todayMood != null
        val hasAnyRealData = hasSleep || hasHydration || hasStrain || hasMood

        val totalScore = if (!hasAnyRealData) {
            0
        } else {
            var weightedSum = 0.0
            var weightTotal = 0.0
            if (hasSleep) {
                weightedSum += sleepScore * 0.40
                weightTotal += 0.40
            }
            if (hasHydration) {
                weightedSum += hydrationPercent * 0.20
                weightTotal += 0.20
            }
            if (hasStrain) {
                val strainRecovery = when {
                    strainVolumeKg >= 8_000 -> 62.0
                    strainVolumeKg >= 4_500 -> 74.0
                    strainVolumeKg > 0 -> 86.0
                    else -> 88.0
                }
                weightedSum += strainRecovery * 0.20
                weightTotal += 0.20
            }
            if (hasMood) {
                val stressFactor = ((6 - todayMood!!.stressLevel.coerceIn(1, 5)) / 5.0) * 100.0
                val energyFactor = (todayMood.energyLevel.coerceIn(1, 5) / 5.0) * 100.0
                val moodReadiness = stressFactor * 0.55 + energyFactor * 0.45
                weightedSum += moodReadiness * 0.20
                weightTotal += 0.20
            }
            (weightedSum / max(0.01, weightTotal)).roundToInt().coerceIn(0, 100)
        }

        val recommendations = buildList {
            if (!hasAnyRealData) {
                add("Log last night's sleep to unlock recovery readiness")
                add("Drag the Stress × Energy pad and save a check-in")
                add("Track daily water to calibrate readiness hydration")
            } else {
                if (hasStrain && strainVolumeKg >= 3_500) {
                    add("Heavy $strainTitle yesterday (${strainVolumeKg} kg) → prioritize ${sleepTargetHours}h sleep & +500ml water")
                } else if (hasStrain && strainTitle.isNotBlank()) {
                    add("Fresh from $strainTitle → progressive overload cleared today")
                } else if (!hasSleep) {
                    add("Log last night's sleep to complete recovery scoring")
                }

                if (hasSleep) {
                    val s = recentSleep!!
                    if (s.durationHours < sleepTargetHours - 1.0) {
                        add("Sleep deficit (${s.durationHours}h vs ${sleepTargetHours}h) → run 10m NSDR or early wind-down")
                    } else {
                        add("${s.durationHours}h sleep logged (${s.qualityRating}/5) → strong neural recovery")
                    }
                }

                if (hydrationPercent < 60) {
                    val topUp = (waterTargetMl - totalWaterMl).coerceIn(250, 750)
                    add("Hydration at $hydrationPercent% → add +${topUp}ml water today")
                } else if ((todayMood?.stressLevel ?: 0) >= 4) {
                    add("High stress (${todayMood!!.stressLevel}/5) → do 2 cycles of 4-7-8 breathing")
                } else if (totalScore >= 75) {
                    add("High readiness ($totalScore%) → cleared for heavy compound PRs")
                } else {
                    add("Steady baseline ($totalScore%) → focus on crisp form & hydration")
                }

                if (size < 3 && !hasMood) {
                    add("Log today's Stress × Energy check-in for full Readiness accuracy")
                }
                if (size < 3 && hydrationPercent >= 60 && totalScore < 75) {
                    add("Hydration on track ($hydrationPercent%) — keep electrolytes steady")
                }
            }
        }.take(3)

        return DailyReadinessSummary(
            score = totalScore,
            hasAnyRealData = hasAnyRealData,
            sleepScore = sleepScore,
            strainLoadKg = strainVolumeKg,
            strainSessionTitle = strainTitle,
            hydrationPercent = hydrationPercent,
            stressScoreToday = todayMood?.stressLevel,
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
