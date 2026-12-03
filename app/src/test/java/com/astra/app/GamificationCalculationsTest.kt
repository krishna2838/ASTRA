package com.astra.app

import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.GoalSubTaskEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.GamificationCalculations
import com.astra.app.data.model.HabitStats
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationCalculationsTest {

    @Test
    fun `xp levels and milestone badges unlock accurately from real consistency`() {
        val today = 20_100L
        val habit = HabitEntity(id = 1L, title = "Read")
        val habitStats = listOf(
            HabitStats(
                habit = habit,
                completedToday = true,
                forgivingStreakDays = 7,
                resiliencePercent = 100,
                missedYesterdayPreserved = false
            )
        )
        val habitLogs = (0L..6L).map { offset ->
            HabitLogEntity(habitId = 1L, dateEpochDay = today - offset)
        }
        val workouts = listOf(
            WorkoutSessionEntity(id = 1L, dateEpochDay = today, title = "Push", completedAt = 1000L)
        )
        val sets = listOf(
            WorkoutSetEntity(
                sessionId = 1L,
                exerciseId = 1L,
                exerciseName = "Bench",
                muscleGroup = MuscleGroup.CHEST,
                setNumber = 1,
                reps = 8,
                weightKg = 60.0,
                isPersonalRecord = true
            )
        )
        val waterLogs = listOf(
            WaterLogEntity(dateEpochDay = today, amountMl = 2600, label = "Total")
        )
        val focusSessions = listOf(
            FocusSessionEntity(dateEpochDay = today, label = "DSA", durationMinutes = 35),
            FocusSessionEntity(dateEpochDay = today, label = "Project", durationMinutes = 30)
        )
        val goals = listOf(GoalEntity(id = 5L, title = "Ship App"))
        val subTasks = listOf(
            GoalSubTaskEntity(goalId = 5L, title = "UI", isCompleted = true),
            GoalSubTaskEntity(goalId = 5L, title = "Tests", isCompleted = true)
        )
        val tasks = listOf(TaskEntity(title = "Buy whey", isCompleted = true))
        val foodLogs = listOf(
            FoodLogEntity(
                dateEpochDay = today,
                mealType = MealType.LUNCH,
                foodName = "Dal",
                servingLabel = "1 bowl",
                servings = 1.0,
                calories = 180,
                proteinG = 9.0,
                carbsG = 22.0,
                fatG = 5.0
            )
        )
        val moodLogs = (0L..4L).map { MoodLogEntity(dateEpochDay = today - it, moodScore = 4) }
        val sleepLogs = (0L..4L).map { SleepLogEntity(dateEpochDay = today - it, durationHours = 7.5, qualityRating = 4) }

        val summary = GamificationCalculations.computeSummary(
            workoutSessions = workouts,
            workoutSets = sets,
            foodLogs = foodLogs,
            waterLogs = waterLogs,
            waterTargetMl = 2500,
            habitStats = habitStats,
            habitLogs = habitLogs,
            moodLogs = moodLogs,
            sleepLogs = sleepLogs,
            focusSessions = focusSessions,
            tasks = tasks,
            goals = goals,
            subTasks = subTasks
        )

        // XP: 20 (workout) + 70 (habits) + 15 (food day) + 50 (sleep) + 50 (mood) + 30 (focus) + 10 (task) + 35 (goal) = 280
        assertEquals(280, summary.totalXp)
        assertEquals(2, summary.level)
        assertEquals(8, summary.unlockedCount)
        assertTrue(summary.badges.all { it.unlocked })
    }

    @Test
    fun `badges stay locked until thresholds are reached`() {
        val summary = GamificationCalculations.computeSummary(
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            foodLogs = emptyList(),
            waterLogs = emptyList(),
            waterTargetMl = 2500,
            habitStats = emptyList(),
            habitLogs = emptyList(),
            moodLogs = emptyList(),
            sleepLogs = emptyList(),
            focusSessions = emptyList(),
            tasks = emptyList(),
            goals = listOf(GoalEntity(id = 1L, title = "Empty Goal")),
            subTasks = emptyList()
        )

        assertEquals(0, summary.totalXp)
        assertEquals(1, summary.level)
        assertEquals(0, summary.unlockedCount)
        assertFalse(summary.badges.any { it.unlocked })
    }
}
