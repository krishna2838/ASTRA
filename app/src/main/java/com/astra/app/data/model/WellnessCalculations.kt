package com.astra.app.data.model

import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.RoutineWithExercises
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.wellness.RecoveryProtocolStore
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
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
    PEAK("Fully Recovered", "Ready for heavy training today"),
    STEADY("Good to Train", "Recovered enough for a normal workout"),
    RECOVERY("Need Rest", "Low recovery — take it light or rest today")
}

enum class ReadinessActionKind {
    ADD_WATER,
    CALM_BREATHING,
    START_WORKOUT
}

enum class MuscleRecoveryState(val label: String) {
    REBUILDING("Rebuilding"),
    RECOVERING("Recovering"),
    READY("Ready")
}

data class MuscleRecoveryStatus(
    val muscleGroup: MuscleGroup,
    val recoveryPercent: Int,
    val setsLast72h: Int,
    val volumeKgLast72h: Int,
    val hoursSinceTrained: Int,
    val estimatedHoursRemaining: Int,
    val state: MuscleRecoveryState
)

enum class RecoveryPlanItemKind {
    MOBILITY,
    SLEEP_TARGET,
    PROTEIN_REPAIR,
    DOWNREGULATION
}

data class RecoveryPlanItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val kind: RecoveryPlanItemKind,
    val isAutoTracked: Boolean,
    val isAutoMet: Boolean = false
)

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
    val recommendations: List<String> = emptyList(),
    val recentLoadSummary: String = "Fresh",
    val habitsCompletedCount: Int = 0,
    val habitsTotalCount: Int = 0,
    val muscleRecoveries: List<MuscleRecoveryStatus> = emptyList(),
    val todayFocusRecommendation: String = "All muscle groups fresh — cleared for any session",
    val recoveryPlan: List<RecoveryPlanItem> = emptyList(),
    val proteinLoggedG: Int = 0,
    val proteinTargetG: Int = 0,
    val lastNightSleepDeltaMinutes: Int = 0
)

enum class ProtocolPhase(val key: String, val label: String) {
    POST_WORKOUT("POST", "Post-Workout"),
    PRE_WORKOUT("PRE", "Pre-Workout")
}

data class ProtocolStep(
    val id: String,
    val phase: ProtocolPhase,
    val title: String,
    val subtitle: String,
    val isAutoVerified: Boolean,
    val isAutoMet: Boolean = false,
    val progressFraction: Float? = null,
    val statusLabel: String? = null
)

data class LastWorkoutAnchor(
    val sessionId: Long,
    val title: String,
    val sourcePlanId: Long?,
    val completedAtMillis: Long,
    val hoursSinceCompleted: Int,
    val totalSets: Int,
    val muscleGroups: List<MuscleGroup>,
    val summaryLabel: String
)

data class NextWorkoutPrediction(
    val routineId: Long?,
    val label: String,
    val isRestDay: Boolean,
    val isUserOverride: Boolean,
    val muscleGroups: List<MuscleGroup>
)

data class RecoveryEngineSnapshot(
    val dateEpochDay: Long = 0L,
    val lastWorkout: LastWorkoutAnchor? = null,
    val nextWorkout: NextWorkoutPrediction? = null,
    val defaultPhase: ProtocolPhase = ProtocolPhase.PRE_WORKOUT,
    val muscleRecoveries: List<MuscleRecoveryStatus> = emptyList(),
    val overallMusclePercent: Int? = null,
    val postWorkoutSteps: List<ProtocolStep> = emptyList(),
    val preWorkoutSteps: List<ProtocolStep> = emptyList(),
    val todayFocusRecommendation: String = "All muscle groups fresh — ready for any routine",
    val goalLabel: String = ""
)

enum class MissedProtocolCategory(
    val label: String,
    val phaseKey: String,
    val stepId: String,
    val isManual: Boolean
) {
    SLEEP_LOW("Sleep below target", "POST", "sleep", false),
    PROTEIN_SHORT("Protein short", "POST", "protein", false),
    HYDRATION_LOW("Hydration low", "POST", "rehydration", false),
    WARMUP_SKIPPED("Warm-up skipped", "PRE", "warmup", true),
    COOLDOWN_SKIPPED("Cooldown skipped", "POST", "cooldown", true),
    UNDER_RECOVERED_LIFT("Under-recovered lift", "PRE", "readiness_gate", false)
}

enum class ImpactSeverity(val label: String, val rankWeight: Int) {
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

data class MissedProtocolEntry(
    val dateEpochDay: Long,
    val sessionId: Long,
    val sessionTitle: String,
    val category: MissedProtocolCategory,
    val detail: String,
    val isManual: Boolean
)

data class CategoryImpactBreakdown(
    val category: MissedProtocolCategory,
    val missCount: Int,
    val severity: ImpactSeverity,
    val explanation: String,
    val weightedScore: Int
)

data class MissedSessionGroup(
    val dateEpochDay: Long,
    val sessionId: Long,
    val sessionTitle: String,
    val dateLabel: String,
    val items: List<MissedProtocolEntry>
)

data class ProtocolImpactSummary(
    val windowDays: Int = 7,
    val goalLabel: String = "",
    val evaluatedWorkouts: Int = 0,
    val completedChecks: Int = 0,
    val totalEvaluatedChecks: Int = 0,
    val executionPercent: Int? = null,
    val biggestBottleneck: String = "All protocols on track",
    val categoryBreakdown: List<CategoryImpactBreakdown> = emptyList(),
    val missedSessions: List<MissedSessionGroup> = emptyList()
)

enum class GoalDriverKind(val label: String) {
    TRAINING("Workouts"),
    CALORIES("Calories"),
    PROTEIN("Protein"),
    RECOVERY("Sleep")
}

enum class GoalDriverStatus(val label: String) {
    STRONG("On Track"),
    FAIR("Close"),
    GAP("Behind"),
    NO_DATA("No Data")
}

data class GoalDriverSummary(
    val kind: GoalDriverKind,
    val status: GoalDriverStatus,
    val score: Int?,
    val metricLine: String,
    val progressFraction: Float,
    val tip: String,
    val tileHeroValue: String = "",
    val tileHeroUnit: String = "",
    val tileSubtext: String = ""
)

data class ActiveDaySummary(
    val dateEpochDay: Long,
    val dateLabel: String,
    val sessionTitle: String,
    val muscleGroupsLabel: String,
    val totalSets: Int,
    val sleepLabel: String?,
    val mealsSummary: String
)

data class GoalImpactReport(
    val windowDays: Int = 7,
    val goalLabel: String = "",
    val alignmentScore: Int? = null,
    val headline: String = "Start Logging",
    val subtitle: String = "Log workouts, meals, or sleep to measure alignment",
    val focusText: String = "Log your first workout or meal to unlock insights",
    val drivers: List<GoalDriverSummary> = emptyList(),
    val activeDays: List<ActiveDaySummary> = emptyList(),
    val trainingDaysCount: Int = 0,
    val loggedFoodDaysCount: Int = 0,
    val loggedSleepNightsCount: Int = 0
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
        val recent = logs
            .filter { it.dateEpochDay in start..todayEpochDay }
            .sortedBy { it.id }
            .associateBy { it.dateEpochDay }
            .values
            .toList()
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
        val weekHabitHits = habitLogs.count { it.completed && it.dateEpochDay in start..todayEpochDay }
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

    private const val RECOVERY_WINDOW_MILLIS_72H = 72L * 3_600_000L
    private const val YEAR_2000_MILLIS = 946_684_800_000L

    fun formatDurationMinutesCompact(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        val h = safe / 60
        val m = safe % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m}m"
        }
    }

    /**
     * Estimates recovery (0-100%) per muscle group trained within the 72 hours preceding
     * [epochDay] using elapsed time, completed set volume, and sleep quality/duration factor.
     */
    fun computeMuscleRecovery(
        epochDay: Long,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        sleepMinutesForDay: Int,
        hasSleepLog: Boolean,
        referenceTimeMillis: Long = 0L
    ): List<MuscleRecoveryStatus> {
        val zone = ZoneId.systemDefault()
        val anchorDate = LocalDate.ofEpochDay(epochDay)
        val isToday = anchorDate == LocalDate.now(zone)
        val anchorMs = when {
            referenceTimeMillis > 0L -> referenceTimeMillis
            isToday -> System.currentTimeMillis()
            else -> anchorDate.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
        }

        val completedSessions = workoutSessions.filter { it.completedAt != null }
        if (completedSessions.isEmpty()) return emptyList()

        val setsBySession = workoutSets.groupBy { it.sessionId }
        val sleepFactor = when {
            !hasSleepLog -> 1.0
            sleepMinutesForDay < 390 -> 0.85
            sleepMinutesForDay >= 450 -> 1.0
            else -> 0.95
        }

        data class MuscleAccum(
            var sets: Int = 0,
            var volumeKg: Double = 0.0,
            var mostRecentMs: Long = 0L
        )

        val accum = linkedMapOf<MuscleGroup, MuscleAccum>()
        for (session in completedSessions) {
            val rawCompleted = session.completedAt ?: continue
            val sessionEndMs = if (rawCompleted >= YEAR_2000_MILLIS) {
                rawCompleted
            } else {
                LocalDate.ofEpochDay(session.dateEpochDay)
                    .atTime(18, 0)
                    .atZone(zone)
                    .toInstant()
                    .toEpochMilli()
            }
            val elapsedMs = anchorMs - sessionEndMs
            if (elapsedMs < -3_600_000L || elapsedMs > RECOVERY_WINDOW_MILLIS_72H) continue
            val safeSessionMs = min(sessionEndMs, anchorMs)
            val sessionSets = setsBySession[session.id].orEmpty()
            for (set in sessionSets) {
                val entry = accum.getOrPut(set.muscleGroup) { MuscleAccum() }
                entry.sets += 1
                entry.volumeKg += (set.weightKg * set.reps).coerceAtLeast(0.0)
                if (safeSessionMs > entry.mostRecentMs) {
                    entry.mostRecentMs = safeSessionMs
                }
            }
        }

        if (accum.isEmpty()) return emptyList()

        return accum.entries
            .filter { (group, _) -> group != MuscleGroup.CARDIO }
            .map { (group, data) ->
                val elapsedHours = ((anchorMs - data.mostRecentMs).coerceAtLeast(0L) / 3_600_000.0)
                val baseWindowHours = when (group) {
                    MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.LEGS -> 60.0
                    MuscleGroup.FULL_BODY -> 48.0
                    MuscleGroup.SHOULDERS, MuscleGroup.ARMS, MuscleGroup.CORE -> 36.0
                    MuscleGroup.CARDIO -> 24.0
                }
                val volumeExtraHours = when (group) {
                    MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.LEGS, MuscleGroup.FULL_BODY -> when {
                        data.sets >= 16 -> 12.0
                        data.sets >= 9 -> 6.0
                        else -> 0.0
                    }
                    else -> when {
                        data.sets >= 12 -> 12.0
                        data.sets >= 7 -> 6.0
                        else -> 0.0
                    }
                }
                val effectiveWindow = baseWindowHours + volumeExtraHours
                val effectiveElapsed = elapsedHours * sleepFactor
                val recoveryPct = ((effectiveElapsed / effectiveWindow) * 100.0)
                    .roundToInt()
                    .coerceIn(0, 100)
                val remainingHours = if (recoveryPct >= 100) {
                    0
                } else {
                    (((effectiveWindow - effectiveElapsed) / sleepFactor).roundToInt()).coerceAtLeast(1)
                }
                val state = when {
                    recoveryPct < 60 -> MuscleRecoveryState.REBUILDING
                    recoveryPct < 85 -> MuscleRecoveryState.RECOVERING
                    else -> MuscleRecoveryState.READY
                }
                MuscleRecoveryStatus(
                    muscleGroup = group,
                    recoveryPercent = recoveryPct,
                    setsLast72h = data.sets,
                    volumeKgLast72h = data.volumeKg.roundToInt(),
                    hoursSinceTrained = elapsedHours.roundToInt(),
                    estimatedHoursRemaining = remainingHours,
                    state = state
                )
            }
            .sortedBy { it.recoveryPercent }
    }

    private fun buildTodayFocusRecommendation(recoveries: List<MuscleRecoveryStatus>): String {
        val fatigued = recoveries.filter { it.state != MuscleRecoveryState.READY }
        if (fatigued.isEmpty()) {
            return "All muscle groups fresh — cleared for any session"
        }
        val fatiguedGroups = fatigued.map { it.muscleGroup }.toSet()
        val freshOptions = buildList {
            if (MuscleGroup.CHEST !in fatiguedGroups && MuscleGroup.SHOULDERS !in fatiguedGroups) add("Push")
            if (MuscleGroup.BACK !in fatiguedGroups) add("Pull")
            if (MuscleGroup.LEGS !in fatiguedGroups) add("Legs")
        }
        val topFatigued = fatigued.first()
        val recoverTail = if (topFatigued.estimatedHoursRemaining > 0) {
            "Let ${topFatigued.muscleGroup.label} recover ~${topFatigued.estimatedHoursRemaining}h"
        } else {
            "Keep volume moderate on ${topFatigued.muscleGroup.label}"
        }
        return if (freshOptions.isNotEmpty()) {
            val focusText = when (freshOptions.size) {
                1 -> freshOptions.first()
                2 -> "${freshOptions[0]} or ${freshOptions[1]}"
                else -> "${freshOptions[0]}, ${freshOptions[1]} or ${freshOptions[2]}"
            }
            "Good for $focusText · $recoverTail"
        } else {
            "Active recovery or mobility day · $recoverTail"
        }
    }

    private fun buildRecoveryPlan(
        muscleRecoveries: List<MuscleRecoveryStatus>,
        hasSleepLog: Boolean,
        sleepMinutes: Int,
        targetSleepMinutes: Int,
        sleepScore: Int,
        strainRecoveryScore: Int,
        proteinLoggedG: Int,
        proteinTargetG: Int
    ): List<RecoveryPlanItem> {
        val items = mutableListOf<RecoveryPlanItem>()

        // 1. Targeted Mobility / Decompression (checkable)
        val recent48h = muscleRecoveries.filter { it.hoursSinceTrained <= 48 }
        if (recent48h.isNotEmpty()) {
            val focusMuscles = recent48h.take(2)
            val names = focusMuscles.joinToString(" & ") { it.muscleGroup.label }
            val totalSets = focusMuscles.sumOf { it.setsLast72h }
            val mostRecentHrs = focusMuscles.minOf { it.hoursSinceTrained }
            val ageText = if (mostRecentHrs <= 0) "just logged" else "${mostRecentHrs}h ago"
            items.add(
                RecoveryPlanItem(
                    id = "mobility",
                    title = "10-min $names stretch",
                    subtitle = "$totalSets sets logged $ageText",
                    kind = RecoveryPlanItemKind.MOBILITY,
                    isAutoTracked = false
                )
            )
        } else {
            items.add(
                RecoveryPlanItem(
                    id = "mobility",
                    title = "10-min full-body mobility flow",
                    subtitle = "No heavy muscle load in the last 48h",
                    kind = RecoveryPlanItemKind.MOBILITY,
                    isAutoTracked = false
                )
            )
        }

        // 2. Sleep Recovery Target (auto-evaluated)
        if (hasSleepLog) {
            val met = sleepMinutes >= targetSleepMinutes
            if (met) {
                items.add(
                    RecoveryPlanItem(
                        id = "sleep_target",
                        title = "Sleep target met (${formatDurationMinutesCompact(sleepMinutes)})",
                        subtitle = "Target ${formatDurationMinutesCompact(targetSleepMinutes)} reached",
                        kind = RecoveryPlanItemKind.SLEEP_TARGET,
                        isAutoTracked = true,
                        isAutoMet = true
                    )
                )
            } else {
                val debtMin = targetSleepMinutes - sleepMinutes
                items.add(
                    RecoveryPlanItem(
                        id = "sleep_target",
                        title = "Aim for ${formatDurationMinutesCompact(targetSleepMinutes)}+ tonight",
                        subtitle = "Clear ${formatDurationMinutesCompact(debtMin)} sleep debt (last: ${formatDurationMinutesCompact(sleepMinutes)})",
                        kind = RecoveryPlanItemKind.SLEEP_TARGET,
                        isAutoTracked = true,
                        isAutoMet = false
                    )
                )
            }
        } else {
            items.add(
                RecoveryPlanItem(
                    id = "sleep_target",
                    title = "Aim for ${formatDurationMinutesCompact(targetSleepMinutes)}+ tonight",
                    subtitle = "No sleep logged for this night yet",
                    kind = RecoveryPlanItemKind.SLEEP_TARGET,
                    isAutoTracked = true,
                    isAutoMet = false
                )
            )
        }

        // 3. Protein Repair Check (auto-evaluated, read-only from Nutrition)
        val proteinMet = proteinTargetG > 0 && proteinLoggedG >= (proteinTargetG * 0.90).roundToInt()
        items.add(
            if (proteinTargetG > 0) {
                RecoveryPlanItem(
                    id = "protein_repair",
                    title = if (proteinMet) "Protein repair target hit" else "Hit protein for muscle repair",
                    subtitle = "$proteinLoggedG / ${proteinTargetG}g logged",
                    kind = RecoveryPlanItemKind.PROTEIN_REPAIR,
                    isAutoTracked = true,
                    isAutoMet = proteinMet
                )
            } else {
                RecoveryPlanItem(
                    id = "protein_repair",
                    title = "Log protein for muscle repair",
                    subtitle = "${proteinLoggedG}g logged today",
                    kind = RecoveryPlanItemKind.PROTEIN_REPAIR,
                    isAutoTracked = true,
                    isAutoMet = false
                )
            }
        )

        // 4. Downregulation / Active Recovery (checkable)
        val highStrainOrLowSleep = strainRecoveryScore <= 70 || (hasSleepLog && sleepScore < 75)
        if (highStrainOrLowSleep) {
            items.add(
                RecoveryPlanItem(
                    id = "downregulation_walk",
                    title = "15-min easy walk or foam roll",
                    subtitle = "Ease soreness and bring heart rate down",
                    kind = RecoveryPlanItemKind.DOWNREGULATION,
                    isAutoTracked = false
                )
            )
        } else {
            items.add(
                RecoveryPlanItem(
                    id = "downregulation_breath",
                    title = "1-min calm breathing reset",
                    subtitle = "Tap to open guided breathing",
                    kind = RecoveryPlanItemKind.DOWNREGULATION,
                    isAutoTracked = false
                )
            )
        }

        return items
    }

    /**
     * Computes actionable 0–100 Day-Wise Readiness strictly from day-scoped Room data:
     * 1. Last Night's Sleep (35%)
     * 2. Yesterday's Training Strain Recovery (25%)
     * 3. Day's Hydration % (20%)
     * 4. Day's Habits Adherence % (20%, neutral 75% baseline when no habits exist)
     * Plus 72-hour muscle recovery estimates and a dynamic daily recovery plan.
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
        habitLogs: List<HabitLogEntity> = emptyList(),
        foodLogsForDay: List<FoodLogEntity> = emptyList(),
        proteinTargetG: Int = 0,
        referenceTimeMillis: Long = 0L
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
        val lastNightDeltaMin = if (sleepForDay != null) sleepMinutes - targetSleepMinutes else 0

        // 2. Yesterday's Training Strain Recovery (25%) + 72h Muscle Recovery Analysis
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

        val hasSleep = sleepForDay != null
        val muscleRecoveries = computeMuscleRecovery(
            epochDay = epochDay,
            workoutSessions = completedSessions,
            workoutSets = workoutSets,
            sleepMinutesForDay = sleepMinutes,
            hasSleepLog = hasSleep,
            referenceTimeMillis = referenceTimeMillis
        )
        val totalSetsLast72h = muscleRecoveries.sumOf { it.setsLast72h }
        val recentSessions72h = completedSessions.filter { it.dateEpochDay in (epochDay - 3L)..epochDay }
            .sortedByDescending { it.completedAt ?: it.startedAt }
        val recentLoadSummary = when {
            muscleRecoveries.isEmpty() -> "Fresh"
            else -> {
                val leadSessionTitle = recentSessions72h.firstOrNull()?.title?.trim().orEmpty()
                    .replace(" Day", "", ignoreCase = true)
                    .takeIf { it.isNotBlank() && it.length <= 12 }
                    ?: muscleRecoveries.first().muscleGroup.label
                "$leadSessionTitle · $totalSetsLast72h sets"
            }
        }
        val focusRecommendation = buildTodayFocusRecommendation(muscleRecoveries)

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

        val proteinLoggedG = foodLogsForDay.sumOf { it.proteinG }.roundToInt().coerceAtLeast(0)
        val hasHydration = totalWaterMl > 0
        val hasHabitLog = completedHabitsCount > 0
        val hasAnyRealData = hasSleep || hasHydration || hasYesterdayStrain || hasHabitLog || muscleRecoveries.isNotEmpty()

        val effectiveStrainRecoveryScore = if (!hasAnyRealData) 0 else strainRecoveryScore
        val effectiveHabitAdherencePercent = if (!hasAnyRealData) 0 else habitAdherencePercent

        val totalScore = if (!hasAnyRealData) {
            0
        } else {
            (sleepScore * 0.35 +
                effectiveStrainRecoveryScore * 0.25 +
                hydrationPercent * 0.20 +
                effectiveHabitAdherencePercent * 0.20)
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
                add("Training load over the last 72h factors automatically")
                add("Check off today's habits or start Calm Breathing")
            } else {
                if (hasSleep) {
                    val durStr = formatDurationMinutesCompact(sleepMinutes)
                    if (sleepScore >= 85) {
                        add("$durStr sleep hit target ($sleepScore%)")
                    } else {
                        add("$durStr sleep vs ${formatDurationMinutesCompact(targetSleepMinutes)} target")
                    }
                } else {
                    add("No sleep logged for this night yet")
                }

                if (hasYesterdayStrain) {
                    add("Yesterday: $strainTitle (${strainVolumeKg} kg)")
                } else {
                    add(focusRecommendation)
                }

                if (hasCustomHabits) {
                    add("Habits today: $completedHabitsCount / ${habits.size}")
                } else {
                    add("Recovery plan updated for today")
                }
            }
        }.take(3)

        val recoveryPlan = buildRecoveryPlan(
            muscleRecoveries = muscleRecoveries,
            hasSleepLog = hasSleep,
            sleepMinutes = sleepMinutes,
            targetSleepMinutes = targetSleepMinutes,
            sleepScore = sleepScore,
            strainRecoveryScore = effectiveStrainRecoveryScore,
            proteinLoggedG = proteinLoggedG,
            proteinTargetG = proteinTargetG
        )

        return DailyReadinessSummary(
            score = totalScore,
            hasAnyRealData = hasAnyRealData,
            sleepScore = sleepScore,
            sleepMinutes = sleepMinutes,
            strainRecoveryScore = effectiveStrainRecoveryScore,
            strainLoadKg = strainVolumeKg,
            strainSessionTitle = strainTitle,
            hydrationPercent = hydrationPercent,
            habitAdherencePercent = effectiveHabitAdherencePercent,
            hasCustomHabits = hasCustomHabits,
            tier = tier,
            primaryActionLabel = actionLabel,
            primaryActionKind = actionKind,
            recommendations = recommendations,
            recentLoadSummary = recentLoadSummary,
            habitsCompletedCount = completedHabitsCount,
            habitsTotalCount = habits.size,
            muscleRecoveries = muscleRecoveries,
            todayFocusRecommendation = focusRecommendation,
            recoveryPlan = recoveryPlan,
            proteinLoggedG = proteinLoggedG,
            proteinTargetG = proteinTargetG,
            lastNightSleepDeltaMinutes = lastNightDeltaMin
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

    /**
     * Real Pre/Post Workout Recovery Engine:
     * - Detects the most recent completed workout on or before [epochDay]
     * - Predicts the next routine strictly from user's saved [routines] (or honors [routineOverride])
     * - Computes 72h muscle recovery strictly for trained muscle groups
     * - Generates 4 goal-personalized protocol steps per phase (auto-verified vs manual tap)
     */
    fun computeRecoveryEngine(
        epochDay: Long,
        goal: FitnessGoal,
        calorieTarget: Int,
        proteinTargetG: Int,
        carbsTargetG: Int,
        waterTargetMl: Int,
        sleepTargetHours: Double,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        routines: List<RoutineWithExercises>,
        exercises: List<ExerciseEntity>,
        sleepLogs: List<SleepLogEntity>,
        foodLogsForDay: List<FoodLogEntity>,
        waterLogsForDay: List<WaterLogEntity>,
        routineOverride: String? = null,
        referenceTimeMillis: Long = 0L,
        healthConnectStepsToday: Long? = null,
        stepGoal: Long = 6_000L
    ): RecoveryEngineSnapshot {
        val zone = ZoneId.systemDefault()
        val anchorDate = LocalDate.ofEpochDay(epochDay)
        val isToday = anchorDate == LocalDate.now(zone)
        val anchorMs = when {
            referenceTimeMillis > 0L -> referenceTimeMillis
            isToday -> System.currentTimeMillis()
            else -> anchorDate.atTime(18, 0).atZone(zone).toInstant().toEpochMilli()
        }

        val completedOnOrBefore = workoutSessions
            .filter { it.completedAt != null && it.dateEpochDay <= epochDay }
            .sortedByDescending { session ->
                val raw = session.completedAt ?: 0L
                if (raw >= YEAR_2000_MILLIS) raw else {
                    LocalDate.ofEpochDay(session.dateEpochDay).atTime(18, 0).atZone(zone).toInstant().toEpochMilli()
                }
            }

        val setsBySession = workoutSets.groupBy { it.sessionId }
        val lastSession = completedOnOrBefore.firstOrNull()
        val lastWorkout = lastSession?.let { session ->
            val rawCompleted = session.completedAt ?: 0L
            val completedMs = if (rawCompleted >= YEAR_2000_MILLIS) {
                rawCompleted
            } else {
                LocalDate.ofEpochDay(session.dateEpochDay).atTime(18, 0).atZone(zone).toInstant().toEpochMilli()
            }
            val elapsedHours = ((anchorMs - completedMs).coerceAtLeast(0L) / 3_600_000.0).roundToInt()
            val sessionSets = setsBySession[session.id].orEmpty()
            val groups = sessionSets.map { it.muscleGroup }.distinct().let { list ->
                val nonCardio = list.filter { it != MuscleGroup.CARDIO }
                if (nonCardio.isNotEmpty()) nonCardio else list
            }
            val displayFocus = if (groups.isNotEmpty()) {
                groups.take(2).joinToString(" & ") { it.label }
            } else {
                session.title.ifBlank { "Workout" }
            }
            val ageText = if (elapsedHours <= 0) "just now" else "${elapsedHours}h ago"
            LastWorkoutAnchor(
                sessionId = session.id,
                title = session.title.ifBlank { displayFocus },
                sourcePlanId = session.sourcePlanId,
                completedAtMillis = completedMs,
                hoursSinceCompleted = elapsedHours,
                totalSets = sessionSets.size,
                muscleGroups = groups,
                summaryLabel = "$displayFocus · $ageText"
            )
        }

        // Sleep data for selected date
        val targetDateKey = anchorDate.toString()
        val sleepForDay = sleepLogs.firstOrNull {
            it.dateEpochDay == epochDay || (it.dateKey.isNotBlank() && it.dateKey == targetDateKey)
        }
        val targetSleepMinutes = (max(4.0, sleepTargetHours) * 60.0).roundToInt()
        val sleepMinutes = sleepForDay?.let { (it.durationHours * 60.0).roundToInt().coerceAtLeast(0) } ?: 0
        val hasSleep = sleepForDay != null

        // 72h muscle recovery map
        val muscleRecoveries = computeMuscleRecovery(
            epochDay = epochDay,
            workoutSessions = completedOnOrBefore,
            workoutSets = workoutSets,
            sleepMinutesForDay = sleepMinutes,
            hasSleepLog = hasSleep,
            referenceTimeMillis = anchorMs
        )
        val overallMusclePercent = if (muscleRecoveries.isNotEmpty()) {
            muscleRecoveries.map { it.recoveryPercent }.average().roundToInt().coerceIn(0, 100)
        } else null
        val focusRec = buildTodayFocusRecommendation(muscleRecoveries)

        // Resolve muscle groups for saved routines
        val exerciseById = exercises.associateBy { it.id }
        val exerciseByName = exercises.associateBy { it.name.trim().lowercase() }
        fun routineMuscles(routine: RoutineWithExercises): List<MuscleGroup> {
            val fromEntities = routine.exercises.mapNotNull { rx ->
                val byId = rx.exercise.exerciseId?.let { exerciseById[it] }
                val byName = exerciseByName[rx.exercise.nameSnapshot.trim().lowercase()]
                (byId ?: byName)?.muscleGroup
            }.distinct()
            val nonCardio = fromEntities.filter { it != MuscleGroup.CARDIO }
            return if (nonCardio.isNotEmpty()) nonCardio else fromEntities
        }

        // Predict Next Workout (override -> rotation -> least recently trained -> first -> null)
        val nextWorkout: NextWorkoutPrediction? = when {
            routineOverride == RecoveryProtocolStore.REST_DAY_OVERRIDE -> NextWorkoutPrediction(
                routineId = null,
                label = "Rest Day",
                isRestDay = true,
                isUserOverride = true,
                muscleGroups = emptyList()
            )
            !routineOverride.isNullOrBlank() -> {
                val overrideId = routineOverride.toLongOrNull()
                val matched = routines.firstOrNull { it.plan.id == overrideId }
                if (matched != null) {
                    NextWorkoutPrediction(
                        routineId = matched.plan.id,
                        label = matched.plan.name,
                        isRestDay = false,
                        isUserOverride = true,
                        muscleGroups = routineMuscles(matched)
                    )
                } else {
                    predictNextRoutine(routines, completedOnOrBefore, lastWorkout, ::routineMuscles)
                }
            }
            else -> predictNextRoutine(routines, completedOnOrBefore, lastWorkout, ::routineMuscles)
        }

        // Auto-context default
        val defaultPhase = if (lastWorkout != null && lastWorkout.hoursSinceCompleted <= 16) {
            ProtocolPhase.POST_WORKOUT
        } else {
            ProtocolPhase.PRE_WORKOUT
        }

        // Nutrition & hydration totals for selected date
        val proteinLoggedG = foodLogsForDay.sumOf { it.proteinG }.roundToInt().coerceAtLeast(0)
        val carbsLoggedG = foodLogsForDay.sumOf { it.carbsG }.roundToInt().coerceAtLeast(0)
        val caloriesLogged = foodLogsForDay.sumOf { it.calories }.coerceAtLeast(0)
        val waterLoggedMl = waterLogsForDay.sumOf { it.amountMl }.coerceAtLeast(0)

        // Post-Workout Protocol (strictly only when a workout happened within last 72h)
        val postSteps = if (lastWorkout != null && lastWorkout.hoursSinceCompleted <= 72) {
            val trainedNames = lastWorkout.muscleGroups.take(2).joinToString(" & ") { it.label }
                .ifBlank { lastWorkout.title }
            val elapsedLabel = if (lastWorkout.hoursSinceCompleted <= 0) "just now" else "${lastWorkout.hoursSinceCompleted}h ago"
            val proteinGoalReason = when (goal) {
                FitnessGoal.BULK -> "muscle synthesis"
                FitnessGoal.CUT -> "lean mass protection"
                FitnessGoal.RECOMP -> "recomp & repair"
                FitnessGoal.MAINTAIN -> "muscle maintenance"
            }
            val proteinMet = proteinTargetG > 0 && proteinLoggedG >= (proteinTargetG * 0.90).roundToInt()
            val proteinFrac = if (proteinTargetG > 0) (proteinLoggedG.toFloat() / proteinTargetG).coerceIn(0f, 1f) else 0f

            val waterMet = waterTargetMl > 0 && waterLoggedMl >= (waterTargetMl * 0.85).roundToInt()
            val waterFrac = if (waterTargetMl > 0) (waterLoggedMl.toFloat() / waterTargetMl).coerceIn(0f, 1f) else 0f
            val waterLiters = String.format(Locale.US, "%.1fL", waterLoggedMl / 1000.0)
            val targetLiters = String.format(Locale.US, "%.1fL", waterTargetMl / 1000.0)

            val sleepMet = hasSleep && sleepMinutes >= (targetSleepMinutes * 0.90).roundToInt()
            val sleepFrac = if (hasSleep && targetSleepMinutes > 0) {
                (sleepMinutes.toFloat() / targetSleepMinutes).coerceIn(0f, 1f)
            } else 0f

            listOf(
                ProtocolStep(
                    id = "cooldown",
                    phase = ProtocolPhase.POST_WORKOUT,
                    title = "8-min $trainedNames stretch",
                    subtitle = "${lastWorkout.totalSets} sets logged $elapsedLabel",
                    isAutoVerified = false
                ),
                ProtocolStep(
                    id = "protein",
                    phase = ProtocolPhase.POST_WORKOUT,
                    title = "Protein repair target",
                    subtitle = if (proteinTargetG > 0) {
                        "$proteinLoggedG / ${proteinTargetG}g logged · $proteinGoalReason"
                    } else {
                        "${proteinLoggedG}g logged · $proteinGoalReason"
                    },
                    isAutoVerified = true,
                    isAutoMet = proteinMet,
                    progressFraction = proteinFrac,
                    statusLabel = if (proteinTargetG > 0) "$proteinLoggedG/${proteinTargetG}g" else null
                ),
                ProtocolStep(
                    id = "rehydration",
                    phase = ProtocolPhase.POST_WORKOUT,
                    title = "Post-session rehydration",
                    subtitle = if (waterTargetMl > 0) {
                        "$waterLiters / $targetLiters logged today"
                    } else {
                        "$waterLiters logged today"
                    },
                    isAutoVerified = true,
                    isAutoMet = waterMet,
                    progressFraction = waterFrac,
                    statusLabel = "$waterLiters/$targetLiters"
                ),
                ProtocolStep(
                    id = "sleep",
                    phase = ProtocolPhase.POST_WORKOUT,
                    title = "Overnight repair sleep",
                    subtitle = if (hasSleep) {
                        "${formatDurationMinutesCompact(sleepMinutes)} / ${formatDurationMinutesCompact(targetSleepMinutes)}"
                    } else {
                        "No sleep logged yet"
                    },
                    isAutoVerified = true,
                    isAutoMet = sleepMet,
                    progressFraction = if (hasSleep) sleepFrac else 0f,
                    statusLabel = if (hasSleep) formatDurationMinutesCompact(sleepMinutes) else "--"
                )
            )
        } else {
            emptyList()
        }

        // Pre-Workout Protocol (Rest Day -> active recovery; 0 routines -> empty; routine -> 4 targeted steps)
        val preSteps = when {
            nextWorkout == null -> emptyList()
            nextWorkout.isRestDay -> {
                val proteinMet = proteinTargetG > 0 && proteinLoggedG >= (proteinTargetG * 0.90).roundToInt()
                val waterMet = waterTargetMl > 0 && waterLoggedMl >= (waterTargetMl * 0.80).roundToInt()
                val waterLiters = String.format(Locale.US, "%.1fL", waterLoggedMl / 1000.0)
                val targetLiters = String.format(Locale.US, "%.1fL", waterTargetMl / 1000.0)
                val sleepMet = hasSleep && sleepMinutes >= (targetSleepMinutes * 0.90).roundToInt()
                val restActivityStep = if (healthConnectStepsToday != null) {
                    val safeGoal = stepGoal.coerceAtLeast(1_000L)
                    val formattedSteps = String.format(Locale.US, "%,d", healthConnectStepsToday)
                    val formattedGoal = String.format(Locale.US, "%,d", safeGoal)
                    ProtocolStep(
                        id = "rest_steps",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Active Recovery Steps",
                        subtitle = "$formattedSteps / $formattedGoal steps via Health Connect",
                        isAutoVerified = true,
                        isAutoMet = healthConnectStepsToday >= safeGoal,
                        progressFraction = (healthConnectStepsToday.toFloat() / safeGoal.toFloat()).coerceIn(0f, 1f),
                        statusLabel = formattedSteps
                    )
                } else {
                    ProtocolStep(
                        id = "rest_mobility",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Active mobility or easy walk",
                        subtitle = "15-min light movement to flush soreness",
                        isAutoVerified = false
                    )
                }
                listOf(
                    restActivityStep,
                    ProtocolStep(
                        id = "rest_protein",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Protein maintenance",
                        subtitle = "$proteinLoggedG / ${proteinTargetG}g logged today",
                        isAutoVerified = true,
                        isAutoMet = proteinMet,
                        progressFraction = if (proteinTargetG > 0) (proteinLoggedG.toFloat() / proteinTargetG).coerceIn(0f, 1f) else 0f
                    ),
                    ProtocolStep(
                        id = "rest_hydration",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Hydration baseline",
                        subtitle = "$waterLiters / $targetLiters logged today",
                        isAutoVerified = true,
                        isAutoMet = waterMet,
                        progressFraction = if (waterTargetMl > 0) (waterLoggedMl.toFloat() / waterTargetMl).coerceIn(0f, 1f) else 0f
                    ),
                    ProtocolStep(
                        id = "rest_sleep",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Recovery sleep target",
                        subtitle = if (hasSleep) {
                            "${formatDurationMinutesCompact(sleepMinutes)} / ${formatDurationMinutesCompact(targetSleepMinutes)}"
                        } else {
                            "No sleep logged yet"
                        },
                        isAutoVerified = true,
                        isAutoMet = sleepMet,
                        progressFraction = if (hasSleep && targetSleepMinutes > 0) (sleepMinutes.toFloat() / targetSleepMinutes).coerceIn(0f, 1f) else 0f
                    )
                )
            }
            else -> {
                val targetGroups = nextWorkout.muscleGroups
                val recoveryByGroup = muscleRecoveries.associateBy { it.muscleGroup }
                val fatiguedTargets = targetGroups
                    .mapNotNull { recoveryByGroup[it] }
                    .filter { it.recoveryPercent < 60 && it.hoursSinceTrained >= 12 }
                    .sortedBy { it.recoveryPercent }
                val readinessGateMet = fatiguedTargets.isEmpty()
                val readinessSub = if (!readinessGateMet) {
                    val worst = fatiguedTargets.first()
                    val ageText = if (worst.hoursSinceTrained <= 0) "just now" else "${worst.hoursSinceTrained}h ago"
                    "${worst.muscleGroup.label} at ${worst.recoveryPercent}% (hit $ageText) — swap routine or cut volume"
                } else if (targetGroups.isNotEmpty()) {
                    val names = targetGroups.take(2).joinToString(" & ") { it.label }
                    "$names ready for training (≥ 60%)"
                } else {
                    "All tracked muscles ready for ${nextWorkout.label}"
                }

                val warmupTargetText = if (targetGroups.isNotEmpty()) {
                    targetGroups.take(2).joinToString("/") { it.label.lowercase() }
                } else {
                    "full-body"
                }

                val (prefuelMet, prefuelSub) = when (goal) {
                    FitnessGoal.BULK -> {
                        val pOk = proteinTargetG > 0 && proteinLoggedG >= (proteinTargetG * 0.25).roundToInt()
                        val cOk = carbsTargetG > 0 && carbsLoggedG >= (carbsTargetG * 0.25).roundToInt()
                        (pOk && cOk) to "${proteinLoggedG}g P · ${carbsLoggedG}g C logged (Build Muscle)"
                    }
                    FitnessGoal.CUT -> {
                        val pOk = proteinTargetG > 0 && proteinLoggedG >= (proteinTargetG * 0.25).roundToInt()
                        val calOk = calorieTarget <= 0 || caloriesLogged <= calorieTarget
                        (pOk && calOk) to "${proteinLoggedG}g P · $caloriesLogged / $calorieTarget kcal (Lose Fat)"
                    }
                    FitnessGoal.RECOMP, FitnessGoal.MAINTAIN -> {
                        val pOk = proteinTargetG > 0 && proteinLoggedG >= (proteinTargetG * 0.20).roundToInt()
                        val calOk = caloriesLogged >= 250
                        (pOk && calOk) to "${proteinLoggedG}g P · $caloriesLogged kcal logged (${goal.label})"
                    }
                }

                val preHydroThreshold = if (waterTargetMl > 0) min(500, (waterTargetMl * 0.25).roundToInt()).coerceAtLeast(250) else 500
                val preHydroMet = waterLoggedMl >= preHydroThreshold
                val preHydroLiters = String.format(Locale.US, "%.1fL", waterLoggedMl / 1000.0)
                val targetPreLiters = String.format(Locale.US, "%.2fL", preHydroThreshold / 1000.0)

                listOf(
                    ProtocolStep(
                        id = "readiness_gate",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Muscle readiness gate",
                        subtitle = readinessSub,
                        isAutoVerified = true,
                        isAutoMet = readinessGateMet,
                        progressFraction = if (readinessGateMet) 1f else (fatiguedTargets.first().recoveryPercent / 100f).coerceIn(0f, 1f)
                    ),
                    ProtocolStep(
                        id = "warmup",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "5-min $warmupTargetText mobility",
                        subtitle = "Dynamic prep + 2 light ramp-up sets",
                        isAutoVerified = false
                    ),
                    ProtocolStep(
                        id = "prefuel",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Goal-matched pre-fuel",
                        subtitle = prefuelSub,
                        isAutoVerified = true,
                        isAutoMet = prefuelMet
                    ),
                    ProtocolStep(
                        id = "prehydration",
                        phase = ProtocolPhase.PRE_WORKOUT,
                        title = "Pre-session hydration",
                        subtitle = "$preHydroLiters logged · target $targetPreLiters+ before lifting",
                        isAutoVerified = true,
                        isAutoMet = preHydroMet,
                        progressFraction = (waterLoggedMl.toFloat() / preHydroThreshold.toFloat()).coerceIn(0f, 1f)
                    )
                )
            }
        }

        return RecoveryEngineSnapshot(
            dateEpochDay = epochDay,
            lastWorkout = lastWorkout,
            nextWorkout = nextWorkout,
            defaultPhase = defaultPhase,
            muscleRecoveries = muscleRecoveries,
            overallMusclePercent = overallMusclePercent,
            postWorkoutSteps = postSteps,
            preWorkoutSteps = preSteps,
            todayFocusRecommendation = focusRec,
            goalLabel = goal.label
        )
    }

    private fun predictNextRoutine(
        routines: List<RoutineWithExercises>,
        completedOnOrBefore: List<WorkoutSessionEntity>,
        lastWorkout: LastWorkoutAnchor?,
        musclesFor: (RoutineWithExercises) -> List<MuscleGroup>
    ): NextWorkoutPrediction? {
        if (routines.isEmpty()) return null

        val matchedIdx = if (lastWorkout != null) {
            routines.indexOfFirst { r ->
                (lastWorkout.sourcePlanId != null && r.plan.id == lastWorkout.sourcePlanId) ||
                    r.plan.name.equals(lastWorkout.title, ignoreCase = true)
            }
        } else -1

        val chosen = if (matchedIdx >= 0) {
            routines[(matchedIdx + 1) % routines.size]
        } else {
            // Least recently trained saved routine (or first saved routine if none trained yet)
            val lastSeenAtByRoutineId = mutableMapOf<Long, Long>()
            for (session in completedOnOrBefore) {
                val id = session.sourcePlanId
                    ?: routines.firstOrNull { it.plan.name.equals(session.title, ignoreCase = true) }?.plan?.id
                    ?: continue
                if (id !in lastSeenAtByRoutineId) {
                    lastSeenAtByRoutineId[id] = session.completedAt ?: session.dateEpochDay
                }
            }
            routines.minByOrNull { r -> lastSeenAtByRoutineId[r.plan.id] ?: Long.MIN_VALUE }
                ?: routines.first()
        }

        return NextWorkoutPrediction(
            routineId = chosen.plan.id,
            label = chosen.plan.name,
            isRestDay = false,
            isUserOverride = false,
            muscleGroups = musclesFor(chosen)
        )
    }

    /**
     * Fair missed-protocol & goal-impact analyzer:
     * - Evaluates strictly past dates in [todayEpochDay - windowDays, todayEpochDay - 1]
     *   (never penalizes today's in-progress day or non-workout / rest days).
     * - Honors manual checkoffs and resolved misses (`COMPLETED` / `DISMISSED`).
     * - Ranks categories by real miss count weighted for the user's [goal] using grounded coaching language.
     */
    fun computeProtocolImpact(
        todayEpochDay: Long,
        windowDays: Int,
        goal: FitnessGoal,
        sleepTargetHours: Double,
        proteinTargetG: Int,
        waterTargetMl: Int,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        sleepLogs: List<SleepLogEntity>,
        allFoodLogs: List<FoodLogEntity>,
        allWaterLogs: List<WaterLogEntity>,
        routineOverrideByDate: Map<Long, String> = emptyMap(),
        manualCheckoffs: Map<String, Boolean> = emptyMap(),
        resolvedMisses: Map<String, String> = emptyMap()
    ): ProtocolImpactSummary {
        val safeWindow = if (windowDays == 14) 14 else 7
        val windowStart = todayEpochDay - safeWindow.toLong()
        val windowEnd = todayEpochDay - 1L // Never penalize today's in-progress day

        val zone = ZoneId.systemDefault()
        val dayFmt = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.US)

        val allCompletedSessions = workoutSessions.filter { it.completedAt != null }
        val setsBySession = workoutSets.groupBy { it.sessionId }
        val sleepByDay = sleepLogs.associateBy { it.dateEpochDay }
        val foodByDay = allFoodLogs.groupBy { it.dateEpochDay }
        val waterByDay = allWaterLogs.groupBy { it.dateEpochDay }

        val targetSleepMinutes = (max(4.0, sleepTargetHours) * 60.0).roundToInt()

        val evaluatedSessions = allCompletedSessions
            .filter { s ->
                s.dateEpochDay in windowStart..windowEnd &&
                    !(routineOverrideByDate[s.dateEpochDay] == RecoveryProtocolStore.REST_DAY_OVERRIDE && s.completedAt == null)
            }
            .sortedByDescending { it.dateEpochDay }

        if (evaluatedSessions.isEmpty()) {
            return ProtocolImpactSummary(
                windowDays = safeWindow,
                goalLabel = goal.label,
                evaluatedWorkouts = 0,
                completedChecks = 0,
                totalEvaluatedChecks = 0,
                executionPercent = null,
                biggestBottleneck = "No workouts to evaluate yet"
            )
        }

        var completedChecks = 0
        var totalChecks = 0
        val allMisses = mutableListOf<MissedProtocolEntry>()
        val missedGroups = mutableListOf<MissedSessionGroup>()

        for (session in evaluatedSessions) {
            val day = session.dateEpochDay
            val sessionSets = setsBySession[session.id].orEmpty()
            val muscleLabels = sessionSets.map { it.muscleGroup }
                .filter { it != MuscleGroup.CARDIO }
                .distinct()
                .take(2)
                .joinToString(" & ") { it.label }
            val sessionLabel = session.title.ifBlank { muscleLabels.ifBlank { "Workout" } }
            val sessionMisses = mutableListOf<MissedProtocolEntry>()

            fun evaluateStep(
                category: MissedProtocolCategory,
                isMet: Boolean,
                missDetail: String
            ) {
                val key = RecoveryProtocolStore.stepKey(day, category.phaseKey, category.stepId)
                val resolved = resolvedMisses[key]
                if (resolved == "DISMISSED") {
                    return // Excluded fairly from denominator & misses
                }
                totalChecks += 1
                if (resolved == "COMPLETED" || isMet) {
                    completedChecks += 1
                } else {
                    val entry = MissedProtocolEntry(
                        dateEpochDay = day,
                        sessionId = session.id,
                        sessionTitle = sessionLabel,
                        category = category,
                        detail = missDetail,
                        isManual = category.isManual
                    )
                    allMisses.add(entry)
                    sessionMisses.add(entry)
                }
            }

            // 1. SLEEP_LOW (sleep logged on or after that training day < 85% of target)
            val sleepLog = sleepByDay[day + 1L] ?: sleepByDay[day]
            val sleepMinutes = sleepLog?.let { (it.durationHours * 60.0).roundToInt().coerceAtLeast(0) } ?: 0
            val sleepMet = sleepLog != null && sleepMinutes >= (targetSleepMinutes * 0.85).roundToInt()
            val sleepDetail = if (sleepLog != null) {
                "${formatDurationMinutesCompact(sleepMinutes)} / ${formatDurationMinutesCompact(targetSleepMinutes)}"
            } else {
                "No sleep logged (target ${formatDurationMinutesCompact(targetSleepMinutes)})"
            }
            evaluateStep(MissedProtocolCategory.SLEEP_LOW, sleepMet, sleepDetail)

            // 2. PROTEIN_SHORT (< 85% of target when target > 0)
            if (proteinTargetG > 0) {
                val proteinLogged = foodByDay[day].orEmpty().sumOf { it.proteinG }.roundToInt().coerceAtLeast(0)
                val proteinMet = proteinLogged >= (proteinTargetG * 0.85).roundToInt()
                evaluateStep(
                    MissedProtocolCategory.PROTEIN_SHORT,
                    proteinMet,
                    "$proteinLogged / ${proteinTargetG}g logged"
                )
            }

            // 3. HYDRATION_LOW (< 75% of target when target > 0)
            if (waterTargetMl > 0) {
                val waterLogged = waterByDay[day].orEmpty().sumOf { it.amountMl }.coerceAtLeast(0)
                val waterMet = waterLogged >= (waterTargetMl * 0.75).roundToInt()
                val wl = String.format(Locale.US, "%.1fL", waterLogged / 1000.0)
                val tl = String.format(Locale.US, "%.1fL", waterTargetMl / 1000.0)
                evaluateStep(
                    MissedProtocolCategory.HYDRATION_LOW,
                    waterMet,
                    "$wl / $tl logged"
                )
            }

            // 4. WARMUP_SKIPPED (manual PRE_warmup unchecked)
            val warmupChecked = manualCheckoffs[RecoveryProtocolStore.stepKey(day, "PRE", "warmup")] == true
            evaluateStep(
                MissedProtocolCategory.WARMUP_SKIPPED,
                warmupChecked,
                "Dynamic prep not checked off"
            )

            // 5. COOLDOWN_SKIPPED (manual POST_cooldown unchecked)
            val cooldownChecked = manualCheckoffs[RecoveryProtocolStore.stepKey(day, "POST", "cooldown")] == true
            evaluateStep(
                MissedProtocolCategory.COOLDOWN_SKIPPED,
                cooldownChecked,
                "Post-session stretch not checked off"
            )

            // 6. UNDER_RECOVERED_LIFT (primary muscle trained < 60% recovered from earlier session within 48h)
            val sessionStartMs = if (session.startedAt >= YEAR_2000_MILLIS) {
                session.startedAt
            } else {
                LocalDate.ofEpochDay(day).atTime(17, 0).atZone(zone).toInstant().toEpochMilli()
            }
            val earlierSessions = allCompletedSessions.filter { prev ->
                prev.id != session.id &&
                    prev.dateEpochDay < day &&
                    (sessionStartMs - (prev.completedAt ?: 0L)) >= 12L * 3_600_000L
            }
            val trainedPrimary = sessionSets.map { it.muscleGroup }.filter { it != MuscleGroup.CARDIO }.distinct()
            if (trainedPrimary.isNotEmpty()) {
                val priorRecoveries = computeMuscleRecovery(
                    epochDay = day,
                    workoutSessions = earlierSessions,
                    workoutSets = workoutSets,
                    sleepMinutesForDay = sleepByDay[day]?.let { (it.durationHours * 60.0).roundToInt() } ?: 0,
                    hasSleepLog = sleepByDay[day] != null,
                    referenceTimeMillis = sessionStartMs
                )
                val fatigued = priorRecoveries.firstOrNull {
                    it.muscleGroup in trainedPrimary &&
                        it.hoursSinceTrained in 12..48 &&
                        it.recoveryPercent < 60
                }
                evaluateStep(
                    MissedProtocolCategory.UNDER_RECOVERED_LIFT,
                    isMet = fatigued == null,
                    missDetail = if (fatigued != null) {
                        "${fatigued.muscleGroup.label} was ${fatigued.recoveryPercent}% recovered (${fatigued.hoursSinceTrained}h since last hit)"
                    } else ""
                )
            }

            if (sessionMisses.isNotEmpty()) {
                val dateLabel = LocalDate.ofEpochDay(day).format(dayFmt)
                val displayTitle = if (muscleLabels.isNotBlank() && !sessionLabel.contains(muscleLabels)) {
                    "$sessionLabel · $muscleLabels"
                } else {
                    sessionLabel
                }
                missedGroups.add(
                    MissedSessionGroup(
                        dateEpochDay = day,
                        sessionId = session.id,
                        sessionTitle = displayTitle,
                        dateLabel = dateLabel,
                        items = sessionMisses
                    )
                )
            }
        }

        val executionPercent = if (totalChecks == 0) {
            null
        } else {
            ((completedChecks.toDouble() / totalChecks.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        }

        val breakdown = allMisses
            .groupBy { it.category }
            .map { (category, entries) ->
                val (severity, explanation) = goalImpactMeta(goal, category)
                val weight = severity.rankWeight * entries.size
                CategoryImpactBreakdown(
                    category = category,
                    missCount = entries.size,
                    severity = severity,
                    explanation = explanation,
                    weightedScore = weight
                )
            }
            .sortedWith(compareByDescending<CategoryImpactBreakdown> { it.weightedScore }.thenByDescending { it.missCount })

        val bottleneck = if (breakdown.isEmpty()) {
            "All protocols on track"
        } else {
            val top = breakdown.first()
            val noun = when (top.category) {
                MissedProtocolCategory.SLEEP_LOW -> "Sleep under target"
                MissedProtocolCategory.PROTEIN_SHORT -> "Protein below target"
                MissedProtocolCategory.HYDRATION_LOW -> "Hydration below target"
                MissedProtocolCategory.WARMUP_SKIPPED -> "Warm-up skipped"
                MissedProtocolCategory.COOLDOWN_SKIPPED -> "Cooldown skipped"
                MissedProtocolCategory.UNDER_RECOVERED_LIFT -> "Lifting under-recovered"
            }
            val wLabel = if (evaluatedSessions.size == 1) "workout" else "workouts"
            "$noun after ${top.missCount} of ${evaluatedSessions.size} $wLabel"
        }

        return ProtocolImpactSummary(
            windowDays = safeWindow,
            goalLabel = goal.label,
            evaluatedWorkouts = evaluatedSessions.size,
            completedChecks = completedChecks,
            totalEvaluatedChecks = totalChecks,
            executionPercent = executionPercent,
            biggestBottleneck = bottleneck,
            categoryBreakdown = breakdown,
            missedSessions = missedGroups
        )
    }

    private fun goalImpactMeta(
        goal: FitnessGoal,
        category: MissedProtocolCategory
    ): Pair<ImpactSeverity, String> = when (goal) {
        FitnessGoal.BULK -> when (category) {
            MissedProtocolCategory.SLEEP_LOW -> ImpactSeverity.HIGH to "Slows overnight muscle repair and lean-gain momentum"
            MissedProtocolCategory.PROTEIN_SHORT -> ImpactSeverity.HIGH to "Limits building blocks needed for muscle synthesis"
            MissedProtocolCategory.UNDER_RECOVERED_LIFT -> ImpactSeverity.HIGH to "Hitting fatigued muscles limits force output and progression"
            MissedProtocolCategory.HYDRATION_LOW -> ImpactSeverity.MEDIUM to "Reduces training pump, stamina, and recovery efficiency"
            MissedProtocolCategory.WARMUP_SKIPPED -> ImpactSeverity.MEDIUM to "Cuts joint readiness before heavy working sets"
            MissedProtocolCategory.COOLDOWN_SKIPPED -> ImpactSeverity.MEDIUM to "Leaves tight muscles slower to loosen before next session"
        }
        FitnessGoal.CUT -> when (category) {
            MissedProtocolCategory.PROTEIN_SHORT -> ImpactSeverity.HIGH to "Makes lean-mass retention harder while eating in a deficit"
            MissedProtocolCategory.SLEEP_LOW -> ImpactSeverity.HIGH to "Makes energy consistency and hunger control harder in a cut"
            MissedProtocolCategory.UNDER_RECOVERED_LIFT -> ImpactSeverity.MEDIUM to "Adds extra fatigue while recovery calories are lower"
            MissedProtocolCategory.HYDRATION_LOW -> ImpactSeverity.MEDIUM to "Dips training output and daytime energy in a deficit"
            MissedProtocolCategory.WARMUP_SKIPPED -> ImpactSeverity.MEDIUM to "Raises stiffness on joints during lower-energy sessions"
            MissedProtocolCategory.COOLDOWN_SKIPPED -> ImpactSeverity.MEDIUM to "Slows down post-session downregulation and soreness relief"
        }
        FitnessGoal.RECOMP, FitnessGoal.MAINTAIN -> when (category) {
            MissedProtocolCategory.SLEEP_LOW -> ImpactSeverity.HIGH to "Lowers daily recovery rate and workout consistency"
            MissedProtocolCategory.PROTEIN_SHORT -> ImpactSeverity.HIGH to "Slows tissue repair and makes strength retention harder"
            MissedProtocolCategory.UNDER_RECOVERED_LIFT -> ImpactSeverity.MEDIUM to "Reduces quality reps on target muscle groups"
            MissedProtocolCategory.HYDRATION_LOW -> ImpactSeverity.MEDIUM to "Lowers focus, endurance, and recovery feel"
            MissedProtocolCategory.WARMUP_SKIPPED -> ImpactSeverity.LOW to "Skips movement prep before heavier working sets"
            MissedProtocolCategory.COOLDOWN_SKIPPED -> ImpactSeverity.LOW to "Misses an easy window for mobility and recovery"
        }
    }

    /**
     * Clean, day-deduplicated Goal Impact engine driven strictly by 4 genuine factors:
     * 1. Training Consistency (unique training days vs prorated weekly target)
     * 2. Calorie Alignment (averaged strictly over days with meals logged)
     * 3. Protein Intake (averaged strictly over days with meals logged)
     * 4. Recovery & Rest (average sleep + strictly earlier-day back-to-back muscle overlap)
     *
     * Never penalizes unlogged meal days as 0g failures, never counts multiple sessions on the
     * same calendar day twice, and never triggers 0h same-day muscle fatigue warnings.
     */
    fun computeGoalImpactReport(
        endEpochDay: Long,
        windowDays: Int,
        goal: FitnessGoal,
        weeklyWorkoutDaysTarget: Int,
        calorieTarget: Int,
        proteinTargetG: Int,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        sleepLogs: List<SleepLogEntity>,
        allFoodLogs: List<FoodLogEntity>
    ): GoalImpactReport {
        val safeWindow = when (windowDays) {
            1 -> 1
            14 -> 14
            else -> 7
        }
        val isTodayMode = safeWindow == 1
        val windowStart = endEpochDay - (safeWindow.toLong() - 1L)
        val priorStart = windowStart - safeWindow.toLong()
        val priorEnd = windowStart - 1L
        val dayFmt = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.US)

        val completedSessions = workoutSessions.filter { it.completedAt != null }
        val setsBySession = workoutSets.groupBy { it.sessionId }

        // Group completed sessions strictly by unique calendar day
        val sessionsByDay = completedSessions
            .filter { it.dateEpochDay in windowStart..endEpochDay }
            .groupBy { it.dateEpochDay }
            .toSortedMap()

        val priorSessionsByDay = completedSessions
            .filter { it.dateEpochDay in priorStart..priorEnd }
            .groupBy { it.dateEpochDay }

        val sleepByDay = sleepLogs
            .filter { it.dateEpochDay in windowStart..endEpochDay }
            .sortedBy { it.id }
            .associateBy { it.dateEpochDay }

        val foodByDay = allFoodLogs
            .filter { it.dateEpochDay in windowStart..endEpochDay }
            .groupBy { it.dateEpochDay }
            .filterValues { logs -> logs.isNotEmpty() && (logs.sumOf { it.calories } > 0 || logs.sumOf { it.proteinG } > 0.0) }

        val trainingDaysCount = sessionsByDay.size
        val loggedFoodDaysCount = foodByDay.size
        val loggedSleepNightsCount = sleepByDay.size

        // Helper for distinct primary muscles on a calendar day
        fun dayPrimaryMuscles(sessions: List<WorkoutSessionEntity>): List<MuscleGroup> {
            val allGroups = sessions.flatMap { s ->
                setsBySession[s.id].orEmpty().map { it.muscleGroup }
            }.distinct()
            val nonCardio = allGroups.filter { it != MuscleGroup.CARDIO }
            return if (nonCardio.isNotEmpty()) nonCardio else allGroups
        }

        // Factor 1: Training Consistency
        val totalSetsInWindow = sessionsByDay.values.flatten().sumOf { setsBySession[it.id].orEmpty().size }
        val totalVolInWindow = sessionsByDay.values.flatten().sumOf { s ->
            setsBySession[s.id].orEmpty().sumOf { it.weightKg * it.reps }
        }
        val priorVol = priorSessionsByDay.values.flatten().sumOf { s ->
            setsBySession[s.id].orEmpty().sumOf { it.weightKg * it.reps }
        }
        val weeklyTarget = weeklyWorkoutDaysTarget.coerceIn(1, 7)
        val weekTrainingDays = if (isTodayMode) {
            workoutSessions
                .filter { it.completedAt != null && it.dateEpochDay in (endEpochDay - 6L)..endEpochDay }
                .map { it.dateEpochDay }
                .distinct()
                .size
        } else {
            trainingDaysCount
        }
        val targetDays = if (isTodayMode) {
            1
        } else {
            (weeklyTarget * (safeWindow / 7.0))
                .roundToInt()
                .coerceAtLeast(1)
        }

        val windowPhrase = if (safeWindow == 7) "this week" else "in 14 days"
        val trainingDriver = if (isTodayMode) {
            if (trainingDaysCount == 0) {
                val leftThisWeek = (weeklyTarget - weekTrainingDays).coerceAtLeast(0)
                val weekMsg = if (leftThisWeek == 0) {
                    "Weekly workout goal hit ($weekTrainingDays/$weeklyTarget)"
                } else {
                    "$leftThisWeek more ${if (leftThisWeek == 1) "workout" else "workouts"} needed this week"
                }
                GoalDriverSummary(
                    kind = GoalDriverKind.TRAINING,
                    status = GoalDriverStatus.NO_DATA,
                    score = null,
                    metricLine = "Not trained yet today\n$weekTrainingDays of $weeklyTarget done this week",
                    progressFraction = (weekTrainingDays.toFloat() / weeklyTarget.toFloat()).coerceIn(0f, 1f),
                    tip = weekMsg,
                    tileHeroValue = "Not Trained",
                    tileSubtext = "$weekTrainingDays of $weeklyTarget this wk"
                )
            } else {
                GoalDriverSummary(
                    kind = GoalDriverKind.TRAINING,
                    status = GoalDriverStatus.STRONG,
                    score = 95,
                    metricLine = "Worked out today ($totalSetsInWindow sets)",
                    progressFraction = 1f,
                    tip = "Worked out today ($totalSetsInWindow sets)",
                    tileHeroValue = "Goal Hit ✓",
                    tileSubtext = "$totalSetsInWindow sets today"
                )
            }
        } else if (trainingDaysCount == 0) {
            val wNoun = if (targetDays == 1) "workout" else "workouts"
            GoalDriverSummary(
                kind = GoalDriverKind.TRAINING,
                status = GoalDriverStatus.NO_DATA,
                score = null,
                metricLine = "Short by $targetDays $wNoun\n0 of $targetDays done $windowPhrase",
                progressFraction = 0f,
                tip = "$targetDays more $wNoun needed $windowPhrase",
                tileHeroValue = "Short $targetDays",
                tileSubtext = "0 of $targetDays done"
            )
        } else {
            val ratio = (trainingDaysCount.toDouble() / targetDays.toDouble())
            val status = when {
                ratio >= 0.80 -> GoalDriverStatus.STRONG
                ratio >= 0.50 -> GoalDriverStatus.FAIR
                else -> GoalDriverStatus.GAP
            }
            val score = (ratio * 100.0).roundToInt().coerceIn(20, 100)
            val behind = (targetDays - trainingDaysCount).coerceAtLeast(0)
            val wNoun = if (behind == 1) "workout" else "workouts"
            val leadLine = if (behind == 0) "Goal hit ✓" else "Short by $behind $wNoun"
            val tip = if (behind > 0) {
                "$behind more $wNoun needed $windowPhrase"
            } else {
                "Workout goal hit ($trainingDaysCount of $targetDays done)"
            }
            GoalDriverSummary(
                kind = GoalDriverKind.TRAINING,
                status = status,
                score = score,
                metricLine = "$leadLine\n$trainingDaysCount of $targetDays done $windowPhrase",
                progressFraction = ratio.toFloat().coerceIn(0f, 1f),
                tip = tip,
                tileHeroValue = if (behind == 0) "Goal Hit ✓" else "Short $behind",
                tileSubtext = "$trainingDaysCount of $targetDays done"
            )
        }

        // Factor 2: Calorie Alignment (strictly over loggedFoodDaysCount > 0)
        val caloriesDriver = if (loggedFoodDaysCount == 0 || calorieTarget <= 0) {
            GoalDriverSummary(
                kind = GoalDriverKind.CALORIES,
                status = GoalDriverStatus.NO_DATA,
                score = null,
                metricLine = when {
                    calorieTarget <= 0 -> "Set a calorie target"
                    isTodayMode -> "Not logged today"
                    else -> "No meals logged yet"
                },
                progressFraction = 0f,
                tip = if (isTodayMode) "Log today's meals to track calories" else "Log meals to measure calorie progress",
                tileHeroValue = "Not Logged",
                tileSubtext = if (calorieTarget <= 0) "Set target" else "Log meals"
            )
        } else {
            val totalKcal = foodByDay.values.sumOf { d -> d.sumOf { it.calories } }
            val avgKcal = (totalKcal / loggedFoodDaysCount.toDouble()).roundToInt()
            val ratio = avgKcal.toDouble() / calorieTarget.toDouble()
            val fmtAvg = String.format(Locale.US, "%,d", avgKcal)
            val fmtTgt = String.format(Locale.US, "%,d", calorieTarget)
            val absDiff = kotlin.math.abs(avgKcal - calorieTarget)
            val fmtAbsDiff = String.format(Locale.US, "%,d", absDiff)
            val isUnder = avgKcal < calorieTarget
            val daysLabel = if (loggedFoodDaysCount == 1) "1 day logged" else "$loggedFoodDaysCount days logged"

            val (status, score, baseTip) = when (goal) {
                FitnessGoal.BULK -> when {
                    ratio >= 0.90 -> Triple(GoalDriverStatus.STRONG, (90 + ((min(ratio, 1.15) - 0.90) * 40)).roundToInt().coerceIn(85, 100), "Calories on track for lean gains")
                    ratio >= 0.78 -> Triple(GoalDriverStatus.FAIR, (60 + ((ratio - 0.78) / 0.12 * 19)).roundToInt().coerceIn(60, 79), "Eating $fmtAbsDiff kcal/day below your goal")
                    else -> Triple(GoalDriverStatus.GAP, (ratio / 0.78 * 55).roundToInt().coerceIn(20, 55), "Eating $fmtAbsDiff kcal/day below your goal")
                }
                FitnessGoal.CUT -> when {
                    ratio in 0.70..1.05 -> Triple(GoalDriverStatus.STRONG, 92, "Calories on track for your cut")
                    ratio in 1.0501..1.15 -> Triple(GoalDriverStatus.FAIR, 70, "Eating $fmtAbsDiff kcal/day above your goal")
                    ratio in 0.60..0.6999 -> Triple(GoalDriverStatus.FAIR, 70, "Eating $fmtAbsDiff kcal/day below your goal")
                    ratio > 1.15 -> Triple(GoalDriverStatus.GAP, 42, "Eating $fmtAbsDiff kcal/day above your goal")
                    else -> Triple(GoalDriverStatus.GAP, 45, "Eating $fmtAbsDiff kcal/day below your goal")
                }
                FitnessGoal.RECOMP, FitnessGoal.MAINTAIN -> {
                    val diff = kotlin.math.abs(ratio - 1.0)
                    val dirTip = if (isUnder) {
                        "Eating $fmtAbsDiff kcal/day below your goal"
                    } else {
                        "Eating $fmtAbsDiff kcal/day above your goal"
                    }
                    when {
                        diff <= 0.10 -> Triple(GoalDriverStatus.STRONG, (100 - diff * 100).roundToInt().coerceIn(88, 100), "Calories right around your goal")
                        diff <= 0.18 -> Triple(GoalDriverStatus.FAIR, (79 - (diff - 0.10) * 200).roundToInt().coerceIn(60, 79), dirTip)
                        else -> Triple(GoalDriverStatus.GAP, 45, dirTip)
                    }
                }
            }

            val metricLine = if (isTodayMode) {
                val left = calorieTarget - totalKcal
                val leadLine = when {
                    left > 0 -> "Short by ${String.format(Locale.US, "%,d", left)} kcal"
                    left < 0 -> "Over by ${String.format(Locale.US, "%,d", -left)} kcal"
                    else -> "On target ✓"
                }
                "$leadLine\n$fmtAvg of $fmtTgt kcal today"
            } else {
                val leadLine = when {
                    status == GoalDriverStatus.STRONG -> "On target ✓"
                    isUnder -> "Short by $fmtAbsDiff kcal/day"
                    absDiff > 0 -> "Over by $fmtAbsDiff kcal/day"
                    else -> "On target ✓"
                }
                "$leadLine\nAvg $fmtAvg of $fmtTgt kcal ($daysLabel)"
            }
            val tip = if (isTodayMode) {
                val left = calorieTarget - totalKcal
                when {
                    status == GoalDriverStatus.STRONG -> baseTip
                    left > 0 -> "Eating ${String.format(Locale.US, "%,d", left)} kcal below today's goal"
                    left < 0 -> "Eating ${String.format(Locale.US, "%,d", -left)} kcal above today's goal"
                    else -> baseTip
                }
            } else {
                baseTip
            }
            val (tileCalHero, tileCalUnit, tileCalSub) = if (isTodayMode) {
                val left = calorieTarget - totalKcal
                when {
                    left > 0 -> Triple("Short ${String.format(Locale.US, "%,d", left)}", "kcal", "$fmtAvg / $fmtTgt")
                    left < 0 -> Triple("Over ${String.format(Locale.US, "%,d", -left)}", "kcal", "$fmtAvg / $fmtTgt")
                    else -> Triple("On Target ✓", "", "$fmtAvg / $fmtTgt")
                }
            } else {
                when {
                    status == GoalDriverStatus.STRONG -> Triple("On Target ✓", "", "$fmtAvg / $fmtTgt avg")
                    isUnder -> Triple("Short $fmtAbsDiff", "kcal/d", "$fmtAvg / $fmtTgt avg")
                    absDiff > 0 -> Triple("Over $fmtAbsDiff", "kcal/d", "$fmtAvg / $fmtTgt avg")
                    else -> Triple("On Target ✓", "", "$fmtAvg / $fmtTgt avg")
                }
            }
            GoalDriverSummary(
                kind = GoalDriverKind.CALORIES,
                status = status,
                score = score,
                metricLine = metricLine,
                progressFraction = ratio.toFloat().coerceIn(0f, 1f),
                tip = tip,
                tileHeroValue = tileCalHero,
                tileHeroUnit = tileCalUnit,
                tileSubtext = tileCalSub
            )
        }

        // Factor 3: Protein Intake (strictly over loggedFoodDaysCount > 0)
        val proteinDriver = if (loggedFoodDaysCount == 0 || proteinTargetG <= 0) {
            GoalDriverSummary(
                kind = GoalDriverKind.PROTEIN,
                status = GoalDriverStatus.NO_DATA,
                score = null,
                metricLine = when {
                    proteinTargetG <= 0 -> "Set a protein target"
                    isTodayMode -> "Not logged today"
                    else -> "No meals logged yet"
                },
                progressFraction = 0f,
                tip = if (isTodayMode) "Log today's meals to track protein" else "Log meals to track daily protein",
                tileHeroValue = "Not Logged",
                tileSubtext = if (proteinTargetG <= 0) "Set target" else "Log meals"
            )
        } else {
            val totalProtein = foodByDay.values.sumOf { d -> d.sumOf { it.proteinG } }.roundToInt()
            val avgProtein = (totalProtein / loggedFoodDaysCount.toDouble()).roundToInt()
            val ratio = avgProtein.toDouble() / proteinTargetG.toDouble()
            val absShort = (proteinTargetG - avgProtein).coerceAtLeast(0)
            val daysLabel = if (loggedFoodDaysCount == 1) "1 day logged" else "$loggedFoodDaysCount days logged"
            val (status, score, baseTip) = when {
                ratio >= 0.85 -> Triple(GoalDriverStatus.STRONG, (85 + ((min(ratio, 1.05) - 0.85) * 75)).roundToInt().coerceIn(85, 100), "Protein supporting muscle repair")
                ratio >= 0.65 -> Triple(GoalDriverStatus.FAIR, (60 + ((ratio - 0.65) / 0.20 * 19)).roundToInt().coerceIn(60, 79), "Getting ${absShort}g/day protein below your goal")
                else -> Triple(GoalDriverStatus.GAP, (ratio / 0.65 * 55).roundToInt().coerceIn(20, 55), "Getting ${absShort}g/day protein below your goal")
            }
            val metricLine = if (isTodayMode) {
                val left = (proteinTargetG - totalProtein).coerceAtLeast(0)
                val leadLine = if (left > 0) "Short by ${left}g protein" else "Goal hit ✓"
                "$leadLine\n${totalProtein}g of ${proteinTargetG}g today"
            } else {
                val leadLine = if (absShort > 0 && status != GoalDriverStatus.STRONG) {
                    "Short by ${absShort}g/day"
                } else {
                    "Goal hit ✓"
                }
                "$leadLine\nAvg ${avgProtein}g of ${proteinTargetG}g ($daysLabel)"
            }
            val tip = if (isTodayMode) {
                val left = (proteinTargetG - totalProtein).coerceAtLeast(0)
                if (left > 0 && status != GoalDriverStatus.STRONG) {
                    "Getting ${left}g protein below today's goal"
                } else {
                    baseTip
                }
            } else {
                baseTip
            }
            val (tileProHero, tileProUnit, tileProSub) = if (isTodayMode) {
                val left = (proteinTargetG - totalProtein).coerceAtLeast(0)
                if (left > 0) {
                    Triple("Short ${left}g", "", "${totalProtein} / ${proteinTargetG}g")
                } else {
                    Triple("Goal Hit ✓", "", "${totalProtein} / ${proteinTargetG}g")
                }
            } else {
                if (absShort > 0 && status != GoalDriverStatus.STRONG) {
                    Triple("Short ${absShort}g", "/d", "${avgProtein} / ${proteinTargetG}g avg")
                } else {
                    Triple("Goal Hit ✓", "", "${avgProtein} / ${proteinTargetG}g avg")
                }
            }
            GoalDriverSummary(
                kind = GoalDriverKind.PROTEIN,
                status = status,
                score = score,
                metricLine = metricLine,
                progressFraction = ratio.toFloat().coerceIn(0f, 1f),
                tip = tip,
                tileHeroValue = tileProHero,
                tileHeroUnit = tileProUnit,
                tileSubtext = tileProSub
            )
        }

        // Factor 4: Recovery & Rest (average sleep + strictly earlier-day consecutive muscle overlap)
        val sortedTrainingDays = sessionsByDay.keys.toList()
        var backToBackOverlaps = 0
        for (i in 1 until sortedTrainingDays.size) {
            val prevDay = sortedTrainingDays[i - 1]
            val currDay = sortedTrainingDays[i]
            if (currDay - prevDay == 1L) {
                val prevMuscles = dayPrimaryMuscles(sessionsByDay[prevDay].orEmpty()).filter { it != MuscleGroup.CARDIO }.toSet()
                val currMuscles = dayPrimaryMuscles(sessionsByDay[currDay].orEmpty()).filter { it != MuscleGroup.CARDIO }.toSet()
                val shared = prevMuscles.intersect(currMuscles)
                if (shared.isNotEmpty()) {
                    // When real wall-clock timestamps exist, ensure >= 12h separation so same-block midnight edges don't false-flag
                    val prevLastMs = sessionsByDay[prevDay].orEmpty().mapNotNull { it.completedAt }.maxOrNull() ?: 0L
                    val currFirstMs = sessionsByDay[currDay].orEmpty().map { it.startedAt }.minOrNull() ?: 0L
                    val gapOk = prevLastMs < YEAR_2000_MILLIS || currFirstMs < YEAR_2000_MILLIS || (currFirstMs - prevLastMs) >= 12L * 3_600_000L
                    if (gapOk) {
                        backToBackOverlaps += 1
                    }
                }
            }
        }

        val avgSleepMin = if (loggedSleepNightsCount > 0) {
            sleepByDay.values.map { (it.durationHours * 60.0) }.average().roundToInt().coerceAtLeast(0)
        } else 0

        val recoveryDriver = if (loggedSleepNightsCount == 0 && (isTodayMode || trainingDaysCount == 0)) {
            GoalDriverSummary(
                kind = GoalDriverKind.RECOVERY,
                status = GoalDriverStatus.NO_DATA,
                score = null,
                metricLine = if (isTodayMode) "No sleep logged last night" else "No sleep or workout data yet",
                progressFraction = 0f,
                tip = if (isTodayMode) "Log or sync last night's sleep" else "Sync sleep or log a workout to track recovery",
                tileHeroValue = "Not Logged",
                tileSubtext = "7h goal"
            )
        } else {
            val status = when {
                (loggedSleepNightsCount > 0 && avgSleepMin < 360) || backToBackOverlaps >= 2 -> GoalDriverStatus.GAP
                (loggedSleepNightsCount > 0 && avgSleepMin in 360..419) || backToBackOverlaps == 1 -> GoalDriverStatus.FAIR
                else -> GoalDriverStatus.STRONG
            }
            val score = when (status) {
                GoalDriverStatus.STRONG -> 92
                GoalDriverStatus.FAIR -> if (backToBackOverlaps == 1) 72 else 74
                GoalDriverStatus.GAP -> if (avgSleepMin in 1..359) 45 else 48
                GoalDriverStatus.NO_DATA -> null
            }
            val shortFrom7h = (420 - avgSleepMin).coerceAtLeast(0)
            val overlapSuffix = if (backToBackOverlaps > 0) {
                val oLabel = if (backToBackOverlaps == 1) "overlap" else "overlaps"
                " · $backToBackOverlaps back-to-back $oLabel"
            } else {
                ""
            }
            val metricLine = if (isTodayMode) {
                val leadLine = if (shortFrom7h > 0) {
                    "Short by ${formatDurationMinutesCompact(shortFrom7h)}"
                } else {
                    "On target ✓"
                }
                "$leadLine\n${formatDurationMinutesCompact(avgSleepMin)} last night (7h goal)"
            } else {
                buildString {
                    if (loggedSleepNightsCount > 0) {
                        val leadLine = if (shortFrom7h > 0) {
                            "Short by ${formatDurationMinutesCompact(shortFrom7h)}/night"
                        } else {
                            "On target ✓"
                        }
                        append("$leadLine\nAvg ${formatDurationMinutesCompact(avgSleepMin)} vs 7h goal$overlapSuffix")
                    } else {
                        append("No sleep logged$overlapSuffix")
                    }
                }
            }
            val progressFrac = if (loggedSleepNightsCount > 0) {
                (avgSleepMin / 450.0).toFloat().coerceIn(0f, 1f)
            } else {
                if (backToBackOverlaps == 0) 0.85f else 0.45f
            }
            val tip = when {
                isTodayMode && shortFrom7h > 0 -> "Slept ${formatDurationMinutesCompact(shortFrom7h)} less than your 7h goal"
                isTodayMode -> "Slept ${formatDurationMinutesCompact(avgSleepMin)} last night"
                loggedSleepNightsCount > 0 && shortFrom7h > 0 -> "Averaging ${formatDurationMinutesCompact(shortFrom7h)}/night below 7h sleep"
                backToBackOverlaps >= 2 -> "Space out repeat muscle days by 24–48h ($backToBackOverlaps overlaps)"
                backToBackOverlaps == 1 -> "Avoid back-to-back repeat muscle sessions"
                else -> "Sleep and spacing support recovery"
            }
            val (tileSleepHero, tileSleepUnit, tileSleepSub) = if (loggedSleepNightsCount == 0) {
                Triple("Not Logged", "", "7h goal")
            } else if (isTodayMode) {
                if (shortFrom7h > 0) {
                    Triple("Short ${formatDurationMinutesCompact(shortFrom7h)}", "", "${formatDurationMinutesCompact(avgSleepMin)} / 7h")
                } else {
                    Triple("On Target ✓", "", "${formatDurationMinutesCompact(avgSleepMin)} / 7h")
                }
            } else {
                if (shortFrom7h > 0) {
                    Triple("Short ${formatDurationMinutesCompact(shortFrom7h)}", "/night", "${formatDurationMinutesCompact(avgSleepMin)} / 7h")
                } else {
                    Triple("On Target ✓", "", "${formatDurationMinutesCompact(avgSleepMin)} / 7h")
                }
            }
            GoalDriverSummary(
                kind = GoalDriverKind.RECOVERY,
                status = status,
                score = score,
                metricLine = metricLine,
                progressFraction = progressFrac,
                tip = tip,
                tileHeroValue = tileSleepHero,
                tileHeroUnit = tileSleepUnit,
                tileSubtext = tileSleepSub
            )
        }

        val drivers = listOf(trainingDriver, caloriesDriver, proteinDriver, recoveryDriver)

        // Weighted overall score strictly over active drivers (status != NO_DATA)
        val weightByKind = when (goal) {
            FitnessGoal.BULK -> mapOf(
                GoalDriverKind.TRAINING to 0.30,
                GoalDriverKind.CALORIES to 0.25,
                GoalDriverKind.PROTEIN to 0.25,
                GoalDriverKind.RECOVERY to 0.20
            )
            FitnessGoal.CUT -> mapOf(
                GoalDriverKind.TRAINING to 0.25,
                GoalDriverKind.CALORIES to 0.30,
                GoalDriverKind.PROTEIN to 0.30,
                GoalDriverKind.RECOVERY to 0.15
            )
            FitnessGoal.RECOMP, FitnessGoal.MAINTAIN -> mapOf(
                GoalDriverKind.TRAINING to 0.25,
                GoalDriverKind.CALORIES to 0.25,
                GoalDriverKind.PROTEIN to 0.25,
                GoalDriverKind.RECOVERY to 0.25
            )
        }

        val activeDrivers = drivers.filter { it.status != GoalDriverStatus.NO_DATA && it.score != null }
        val alignmentScore = if (activeDrivers.isEmpty()) {
            null
        } else {
            val weightSum = activeDrivers.sumOf { weightByKind[it.kind] ?: 0.25 }
            val weighted = activeDrivers.sumOf { (it.score ?: 0) * (weightByKind[it.kind] ?: 0.25) }
            (weighted / weightSum).roundToInt().coerceIn(0, 100)
        }

        val headline = when {
            alignmentScore == null -> "Start Logging"
            alignmentScore >= 80 -> "On Track"
            alignmentScore >= 60 -> "Steady Progress"
            else -> "Needs Focus"
        }

        val subtitle = if (isTodayMode) {
            val tLabel = if (trainingDaysCount > 0) "Trained today" else "Rest day"
            val mLabel = if (loggedFoodDaysCount > 0) "Meals logged" else "Meals not logged"
            "$tLabel · $mLabel"
        } else {
            val tLabel = if (trainingDaysCount == 1) "1 training day" else "$trainingDaysCount training days"
            val mLabel = if (loggedFoodDaysCount == 1) "1 meal day logged" else "$loggedFoodDaysCount meal days logged"
            "$tLabel · $mLabel"
        }

        val focusText = when {
            activeDrivers.isEmpty() -> "Log workouts, meals, or sleep to unlock insights"
            activeDrivers.all { it.status == GoalDriverStatus.STRONG } -> "All tracked areas are on track for ${goal.label}"
            else -> activeDrivers.minByOrNull { it.score ?: 100 }?.tip
                ?: "Keep logging consistently for ${goal.label}"
        }

        // Deduplicated Active Days (one compact row per unique calendar day)
        val activeDays = sessionsByDay.entries
            .sortedByDescending { it.key }
            .map { (day, sessions) ->
                val primaryMuscles = dayPrimaryMuscles(sessions)
                val muscleLabel = primaryMuscles.joinToString(", ") { it.label }
                val uniqueTitles = sessions.map { it.title.trim() }.filter { it.isNotEmpty() }.distinct()
                val titleText = when {
                    uniqueTitles.size == 1 && muscleLabel.isNotBlank() && !uniqueTitles.first().contains(muscleLabel, ignoreCase = true) ->
                        "${uniqueTitles.first()} ($muscleLabel)"
                    uniqueTitles.size == 1 -> uniqueTitles.first()
                    muscleLabel.isNotBlank() -> muscleLabel
                    else -> uniqueTitles.joinToString(" & ").ifBlank { "Workout" }
                }
                val totalSets = sessions.sumOf { setsBySession[it.id].orEmpty().size }
                val sleepEntry = sleepByDay[day]
                val sleepLabel = sleepEntry?.let {
                    "Sleep ${formatDurationMinutesCompact((it.durationHours * 60.0).roundToInt())}"
                }
                val foodEntries = foodByDay[day].orEmpty()
                val mealsSummary = if (foodEntries.isNotEmpty()) {
                    val p = foodEntries.sumOf { it.proteinG }.roundToInt()
                    val k = String.format(Locale.US, "%,d", foodEntries.sumOf { it.calories })
                    "${p}g protein · $k kcal"
                } else {
                    "Meals not logged"
                }
                ActiveDaySummary(
                    dateEpochDay = day,
                    dateLabel = LocalDate.ofEpochDay(day).format(dayFmt),
                    sessionTitle = titleText,
                    muscleGroupsLabel = muscleLabel,
                    totalSets = totalSets,
                    sleepLabel = sleepLabel,
                    mealsSummary = mealsSummary
                )
            }

        return GoalImpactReport(
            windowDays = safeWindow,
            goalLabel = goal.label,
            alignmentScore = alignmentScore,
            headline = headline,
            subtitle = subtitle,
            focusText = focusText,
            drivers = drivers,
            activeDays = activeDays,
            trainingDaysCount = trainingDaysCount,
            loggedFoodDaysCount = loggedFoodDaysCount,
            loggedSleepNightsCount = loggedSleepNightsCount
        )
    }
}
