package com.astra.app.data.model

import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.GoalSubTaskEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class GamificationSummary(
    val totalXp: Int,
    val level: Int,
    val rankTitle: String,
    val xpIntoLevel: Int,
    val xpPerLevel: Int,
    val badges: List<AchievementBadge>
) {
    val unlockedCount: Int get() = badges.count { it.unlocked }
}

/**
 * Pure domain calculations for Module 11 (Gamification & Motivation):
 * rewards consistency across all modules and unlocks meaningful milestone badges.
 */
object GamificationCalculations {

    private const val XP_PER_LEVEL = 150

    fun rankForLevel(level: Int): String = when {
        level >= 15 -> "Astra Legend"
        level >= 10 -> "Disciplined"
        level >= 6 -> "Momentum"
        level >= 3 -> "Consistent"
        else -> "Builder"
    }

    fun computeSummary(
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        foodLogs: List<FoodLogEntity>,
        waterLogs: List<WaterLogEntity>,
        waterTargetMl: Int,
        habitStats: List<HabitStats>,
        habitLogs: List<HabitLogEntity>,
        moodLogs: List<MoodLogEntity>,
        sleepLogs: List<SleepLogEntity>,
        focusSessions: List<FocusSessionEntity>,
        tasks: List<TaskEntity>,
        goals: List<GoalEntity>,
        subTasks: List<GoalSubTaskEntity>
    ): GamificationSummary {
        val completedWorkouts = workoutSessions.count { it.completedAt != null }
        val distinctFoodDays = foodLogs.map { it.dateEpochDay }.distinct().size
        val distinctSleepDays = sleepLogs.map { it.dateEpochDay }.distinct().size
        val distinctMoodDays = moodLogs.map { it.dateEpochDay }.distinct().size
        val completedTasks = tasks.count { it.isCompleted }

        val subTasksByGoal = subTasks.groupBy { it.goalId }
        val completedGoals = goals.count { goal ->
            val children = subTasksByGoal[goal.id].orEmpty()
            children.isNotEmpty() && children.all { it.isCompleted }
        }

        val totalXp = (completedWorkouts * 20) +
            (habitLogs.count { it.completed } * 10) +
            (distinctFoodDays * 15) +
            (distinctSleepDays * 10) +
            (distinctMoodDays * 10) +
            (focusSessions.size * 15) +
            (completedTasks * 10) +
            (completedGoals * 35)

        val level = 1 + (totalXp / XP_PER_LEVEL)
        val xpIntoLevel = totalXp % XP_PER_LEVEL

        val maxHabitStreak = habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0
        val waterByDay = waterLogs.groupBy { it.dateEpochDay }.mapValues { (_, list) -> list.sumOf { it.amountMl } }
        val hydratedDays = waterByDay.values.count { it >= waterTargetMl && waterTargetMl > 0 }
        val prCount = workoutSets.count { it.isPersonalRecord }
        val totalFocusMinutes = focusSessions.sumOf { it.durationMinutes }

        val badges = listOf(
            AchievementBadge(
                id = "first_workout",
                title = "First Rep",
                description = "Complete your first workout session",
                unlocked = completedWorkouts >= 1,
                progressLabel = "$completedWorkouts / 1 workout"
            ),
            AchievementBadge(
                id = "seven_day_streak",
                title = "7-Day Resilience",
                description = "Build a 7-day forgiving habit streak",
                unlocked = maxHabitStreak >= 7,
                progressLabel = "${maxHabitStreak.coerceAtMost(7)} / 7 days"
            ),
            AchievementBadge(
                id = "hydration_hero",
                title = "Hydration Hero",
                description = "Hit your personalized daily water target",
                unlocked = hydratedDays >= 1,
                progressLabel = "$hydratedDays day(s) met"
            ),
            AchievementBadge(
                id = "pr_breaker",
                title = "PR Breaker",
                description = "Set a new Personal Record on any exercise",
                unlocked = prCount >= 1,
                progressLabel = "$prCount PR(s)"
            ),
            AchievementBadge(
                id = "deep_focus",
                title = "Deep Focus",
                description = "Log 60+ minutes of Pomodoro focus sessions",
                unlocked = totalFocusMinutes >= 60,
                progressLabel = "${totalFocusMinutes.coerceAtMost(60)} / 60 min"
            ),
            AchievementBadge(
                id = "mindful_checkin",
                title = "Mindful Rhythm",
                description = "Log 5 mood check-ins",
                unlocked = distinctMoodDays >= 5,
                progressLabel = "${distinctMoodDays.coerceAtMost(5)} / 5 days"
            ),
            AchievementBadge(
                id = "sleep_guardian",
                title = "Sleep Guardian",
                description = "Track 5 nights of sleep",
                unlocked = distinctSleepDays >= 5,
                progressLabel = "${distinctSleepDays.coerceAtMost(5)} / 5 nights"
            ),
            AchievementBadge(
                id = "goal_crusher",
                title = "Goal Finisher",
                description = "Complete all sub-tasks for a Goal",
                unlocked = completedGoals >= 1,
                progressLabel = "$completedGoals goal(s) done"
            )
        )

        return GamificationSummary(
            totalXp = totalXp,
            level = level,
            rankTitle = rankForLevel(level),
            xpIntoLevel = xpIntoLevel,
            xpPerLevel = XP_PER_LEVEL,
            badges = badges
        )
    }
}
