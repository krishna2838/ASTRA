package com.astra.app.data.ai

import com.astra.app.data.model.NutritionCalculations
import com.astra.app.ui.AstraUiState
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Builds a compact (~1–1.5 KB) live JSON snapshot of the user's real Room metrics
 * so every self-hosted ASTRA AI request is grounded in actual logged data.
 */
object AstraContextSnapshotBuilder {

    const val MAX_SNAPSHOT_CHARS = 1750

    fun build(
        state: AstraUiState,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): JSONObject {
        val profile = state.profile
        val targets = state.targets

        val profileObj = JSONObject().apply {
            put("name", profile?.name ?: "Athlete")
            if (profile != null) {
                put("weight_kg", round1(profile.currentWeightKg))
                put("target_weight_kg", round1(profile.targetWeightKg))
                put("height_cm", profile.heightCm.roundToInt())
                put("goal", profile.goal.label)
            }
            if (targets != null) {
                put("calorie_target", targets.calorieTarget)
                put("protein_target_g", targets.proteinTargetG)
                put("carbs_target_g", targets.carbsTargetG)
                put("fats_target_g", targets.fatTargetG)
                put("water_goal_ml", targets.waterTargetMl)
            }
        }

        val weekStart = todayEpochDay - 6
        val completedLast7d = state.workoutSessions
            .filter { it.completedAt != null && it.dateEpochDay in weekStart..todayEpochDay }
            .sortedByDescending { it.dateEpochDay }
        val setsBySession = state.allSets.groupBy { it.sessionId }
        val totalVol7d = completedLast7d.sumOf { session ->
            setsBySession[session.id].orEmpty().sumOf { it.weightKg * it.reps }
        }.roundToInt()

        val sessionsArr = JSONArray()
        completedLast7d.take(4).forEach { s ->
            val sets = setsBySession[s.id].orEmpty()
            val vol = sets.sumOf { it.weightKg * it.reps }.roundToInt()
            val exNames = sets.map { it.exerciseName }.distinct().take(3)
            sessionsArr.put(
                JSONObject().apply {
                    put("date", LocalDate.ofEpochDay(s.dateEpochDay).toString())
                    put("title", s.title)
                    put("volume_kg", vol)
                    put("top_exercises", JSONArray(exNames))
                }
            )
        }

        val topPrsArr = JSONArray()
        state.personalRecords
            .sortedByDescending { it.achievedAt }
            .distinctBy { it.exerciseName.lowercase() }
            .take(4)
            .forEach { pr ->
                topPrsArr.put(
                    JSONObject().apply {
                        put("exercise", pr.exerciseName)
                        put("weight_kg", round1(pr.weightKg))
                        put("reps", pr.reps)
                        put("est_1rm_kg", round1(pr.estimatedOneRmKg))
                    }
                )
            }

        val workoutsObj = JSONObject().apply {
            put("completed_count_7d", completedLast7d.size)
            put("total_volume_kg_7d", totalVol7d)
            put("active_workout", state.activeSession?.title ?: JSONObject.NULL)
            put("routines", JSONArray(state.routinesWithExercises.take(4).map { it.plan.name }))
            put("recent_sessions", sessionsArr)
            put("top_prs", topPrsArr)
        }

        val effectiveTodayGoals = NutritionCalculations.effectiveGoalsForDay(
            epochDay = todayEpochDay,
            goalHistory = state.nutritionGoalHistory,
            fallbackTargets = targets
        )
        val calTarget = effectiveTodayGoals.calorieTarget
        val proTarget = effectiveTodayGoals.proteinTargetG
        val carbTarget = effectiveTodayGoals.carbsTargetG
        val fatTarget = effectiveTodayGoals.fatTargetG
        val foodSource = if (state.allFoodLogs.isNotEmpty()) state.allFoodLogs else state.foodLogs
        val waterSource = if (state.allWaterLogs.isNotEmpty()) state.allWaterLogs else state.waterLogs
        val todayFoodLogs = foodSource.filter { it.dateEpochDay == todayEpochDay }
        val todayWaterLogs = waterSource.filter { it.dateEpochDay == todayEpochDay }
        val todayCalories = todayFoodLogs.sumOf { it.calories }
        val todayProtein = todayFoodLogs.sumOf { it.proteinG }
        val todayCarbs = todayFoodLogs.sumOf { it.carbsG }
        val todayFat = todayFoodLogs.sumOf { it.fatG }
        val todayWaterMl = todayWaterLogs.sumOf { it.amountMl }
        val nutritionObj = JSONObject().apply {
            put("calories_logged", todayCalories)
            put("calories_remaining", calTarget - todayCalories)
            put("protein_g", round1(todayProtein))
            put("protein_remaining_g", max(0.0, proTarget - todayProtein).roundToInt())
            put("carbs_g", round1(todayCarbs))
            put("carbs_remaining_g", max(0.0, carbTarget - todayCarbs).roundToInt())
            put("fats_g", round1(todayFat))
            put("fats_remaining_g", max(0.0, fatTarget - todayFat).roundToInt())
            put("water_ml", todayWaterMl)
            put("water_goal_ml", targets?.waterTargetMl ?: 3000)
        }

        val latestMood = state.moodLogs.maxByOrNull { it.loggedAt }
        val lastNightSleepHours = state.sleepLogs
            .filter { it.dateEpochDay <= todayEpochDay && it.dateEpochDay >= todayEpochDay - 1 }
            .maxByOrNull { it.dateEpochDay }
            ?.durationHours ?: 0.0
        val wellnessObj = JSONObject().apply {
            put("last_night_sleep_hours", round1(lastNightSleepHours))
            put("sleep_7d_avg_hours", round1(state.sleepSummary.avgHoursLast7Days))
            put("latest_mood_1_5", latestMood?.moodScore ?: JSONObject.NULL)
            put("latest_stress_1_5", latestMood?.stressLevel ?: JSONObject.NULL)
            put("readiness_score", if (state.readiness.hasAnyRealData) state.readiness.score else JSONObject.NULL)
        }

        val pendingToday = state.tasks.filter { !it.isCompleted && it.dueEpochDay == todayEpochDay }
        val overdue = state.tasks.filter { !it.isCompleted && it.dueEpochDay != null && it.dueEpochDay < todayEpochDay }
        val habitArr = JSONArray()
        state.habitStats.take(5).forEach { h ->
            habitArr.put(
                JSONObject().apply {
                    put("title", h.habit.title)
                    put("streak_days", h.forgivingStreakDays)
                    put("done_today", h.completedToday)
                }
            )
        }
        val plannerObj = JSONObject().apply {
            put("pending_today_count", pendingToday.size)
            put("overdue_count", overdue.size)
            put("pending_today_titles", JSONArray(pendingToday.take(4).map { it.title }))
            put("habit_streaks", habitArr)
        }

        val root = JSONObject().apply {
            put("date", LocalDate.ofEpochDay(todayEpochDay).toString())
            put("profile", profileObj)
            put("workouts_7d", workoutsObj)
            put("nutrition_today", nutritionObj)
            put("wellness", wellnessObj)
            put("planner", plannerObj)
        }

        // Enforce compact ~1.7 KB wire payload if user has verbose session/task/routine titles
        if (root.toString().length > MAX_SNAPSHOT_CHARS) {
            workoutsObj.put("recent_sessions", JSONArray())
        }
        if (root.toString().length > MAX_SNAPSHOT_CHARS) {
            workoutsObj.put("top_prs", JSONArray())
            plannerObj.put("pending_today_titles", JSONArray())
        }
        if (root.toString().length > MAX_SNAPSHOT_CHARS) {
            workoutsObj.put("routines", JSONArray())
        }
        if (root.toString().length > MAX_SNAPSHOT_CHARS) {
            plannerObj.put("habit_streaks", JSONArray())
        }
        if (root.toString().length > MAX_SNAPSHOT_CHARS) {
            profileObj.put("name", profileObj.optString("name", "Athlete").take(16))
        }
        return root
    }

    private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0
}

data class AstraDailyBriefing(
    val headline: String,
    val message: String,
    val suggestedPrompt: String
)

/**
 * Computes a concise, deterministic proactive daily briefing from real Room metrics
 * for DashboardScreen's dismissible "ASTRA Insight" card.
 */
object AstraDailyBriefingBuilder {

    fun build(
        state: AstraUiState,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): AstraDailyBriefing {
        val targets = state.targets
        val calTarget = targets?.calorieTarget ?: 2000
        val proteinTarget = (targets?.proteinTargetG ?: 140).toDouble()
        val waterTarget = targets?.waterTargetMl ?: 3000

        val yesterday = todayEpochDay - 1
        val yesterdaySessionIds = state.workoutSessions
            .filter { it.completedAt != null && it.dateEpochDay == yesterday }
            .map { it.id }
            .toSet()
        val yesterdayVolumeKg = state.allSets
            .filter { it.sessionId in yesterdaySessionIds }
            .sumOf { it.weightKg * it.reps }
            .roundToInt()
        val lastNightSleepHours = state.sleepLogs
            .filter { it.dateEpochDay in yesterday..todayEpochDay }
            .maxByOrNull { it.dateEpochDay }
            ?.durationHours ?: 0.0

        if (lastNightSleepHours in 0.5..6.49 && yesterdayVolumeKg >= 1000) {
            val formattedSleep = String.format(java.util.Locale.US, "%.1f", lastNightSleepHours)
            return AstraDailyBriefing(
                headline = "Prioritize recovery today",
                message = "${formattedSleep}h sleep after ${yesterdayVolumeKg} kg yesterday — hydrate well and moderate intensity.",
                suggestedPrompt = "Build a recovery-focused plan given my ${formattedSleep}h sleep and ${yesterdayVolumeKg} kg training load yesterday."
            )
        }

        val proteinLeft = max(0.0, proteinTarget - state.totalProteinG).roundToInt()
        val caloriesLeft = max(0, calTarget - state.totalCalories)
        if (state.foodLogs.isNotEmpty() && proteinLeft >= 30) {
            return AstraDailyBriefing(
                headline = "${proteinLeft}g protein gap remaining",
                message = "You have $caloriesLeft kcal and ${proteinLeft}g protein left today — ask ASTRA for a quick high-protein meal.",
                suggestedPrompt = "High-protein meal for $caloriesLeft kcal and ${proteinLeft}g protein left"
            )
        }

        if (state.readiness.hasAnyRealData && state.readiness.score >= 75) {
            return AstraDailyBriefing(
                headline = "High readiness (${state.readiness.score}%)",
                message = "Recovery signals are green — you're primed for progressive overload or PR sets today.",
                suggestedPrompt = "Plan today's workout for high readiness (${state.readiness.score}%)"
            )
        }

        if (waterTarget > 0 && state.totalWaterMl in 1 until (waterTarget * 0.4).roundToInt()) {
            return AstraDailyBriefing(
                headline = "Hydration check",
                message = "At ${state.totalWaterMl} / $waterTarget ml water today — top up before training.",
                suggestedPrompt = "Analyze my hydration, nutrition, and readiness for today"
            )
        }

        val hasAnyLogs = state.foodLogs.isNotEmpty() || state.workoutSessions.isNotEmpty() || state.sleepLogs.isNotEmpty()
        return if (!hasAnyLogs) {
            AstraDailyBriefing(
                headline = "Blank slate ready",
                message = "Log your first meal, workout, or night of sleep — or ask ASTRA to build your plan.",
                suggestedPrompt = "Plan today's workout and macro targets based on my profile"
            )
        } else {
            AstraDailyBriefing(
                headline = "Steady momentum",
                message = "$caloriesLeft kcal remaining today — ask ASTRA for a 7-day trend check or tonight's meal.",
                suggestedPrompt = "Analyze my last 7 days"
            )
        }
    }
}
