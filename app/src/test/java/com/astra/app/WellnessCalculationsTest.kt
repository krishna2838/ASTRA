package com.astra.app

import com.astra.app.data.local.SeedData
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.ReadinessActionKind
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.WellnessCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WellnessCalculationsTest {

    @Test
    fun `forgiving habit streak preserves streak across a single missed day`() {
        val today = LocalDate.of(2026, 12, 3).toEpochDay()
        val createdMillis = LocalDate.of(2026, 11, 20)
            .atStartOfDay(java.time.ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val habit = HabitEntity(
            id = 1L,
            title = "Read 10 pages",
            routineTime = RoutineTime.ANYTIME,
            createdAt = createdMillis
        )

        // Completed today, missed yesterday (today - 1), completed (today - 2) and (today - 3)
        val completed = setOf(today, today - 2, today - 3)
        val stats = WellnessCalculations.computeHabitStats(habit, completed, today)

        assertTrue(stats.completedToday)
        assertEquals(3, stats.forgivingStreakDays)
        assertFalse(stats.missedYesterdayPreserved)
    }

    @Test
    fun `forgiving habit streak resets after two consecutive missed days`() {
        val today = LocalDate.of(2026, 12, 3).toEpochDay()
        val habit = HabitEntity(id = 2L, title = "Practice DSA", routineTime = RoutineTime.ANYTIME)

        // Completed today, missed (today - 1) AND (today - 2), completed (today - 3)
        val completed = setOf(today, today - 3)
        val stats = WellnessCalculations.computeHabitStats(habit, completed, today)

        assertEquals(1, stats.forgivingStreakDays)
    }

    @Test
    fun `sleep debt calculates hours owed against target`() {
        val today = 20_000L
        val logs = listOf(
            SleepLogEntity(dateEpochDay = today, durationHours = 6.5, qualityRating = 3),
            SleepLogEntity(dateEpochDay = today - 1, durationHours = 8.5, qualityRating = 5),
            SleepLogEntity(dateEpochDay = today - 2, durationHours = 7.0, qualityRating = 4)
        )
        val summary = WellnessCalculations.computeSleepSummary(logs, targetHours = 8.0, todayEpochDay = today)

        // Debt = (8 - 6.5) + 0 + (8 - 7.0) = 2.5h
        assertEquals(2.5, summary.sleepDebtHours, 0.01)
        assertEquals(3, summary.loggedNightsLast7Days)
        assertEquals(7.3, summary.avgHoursLast7Days, 0.1)
    }

    @Test
    fun `weekly report surfaces sleep vs mood correlation insight`() {
        val today = 20_000L
        val sleepLogs = listOf(
            SleepLogEntity(dateEpochDay = today, durationHours = 5.5, qualityRating = 2),
            SleepLogEntity(dateEpochDay = today - 1, durationHours = 7.5, qualityRating = 4),
            SleepLogEntity(dateEpochDay = today - 2, durationHours = 8.0, qualityRating = 5)
        )
        val moodLogs = listOf(
            MoodLogEntity(dateEpochDay = today, moodScore = 2),
            MoodLogEntity(dateEpochDay = today - 1, moodScore = 4),
            MoodLogEntity(dateEpochDay = today - 2, moodScore = 5)
        )
        val foodLogs = listOf(
            FoodLogEntity(
                dateEpochDay = today,
                mealType = MealType.LUNCH,
                foodName = "Dal & Roti",
                servingLabel = "1 plate",
                servings = 1.0,
                calories = 500,
                proteinG = 20.0,
                carbsG = 75.0,
                fatG = 10.0
            )
        )
        val sessions = listOf(
            WorkoutSessionEntity(id = 10L, dateEpochDay = today - 1, title = "Push Day", completedAt = 123456L)
        )
        val sets = listOf(
            WorkoutSetEntity(
                sessionId = 10L,
                exerciseId = 1L,
                exerciseName = "Bench Press",
                muscleGroup = MuscleGroup.CHEST,
                setNumber = 1,
                reps = 10,
                weightKg = 60.0
            )
        )
        val habits = listOf(HabitEntity(id = 1L, title = "Read"))
        val habitLogs = listOf(HabitLogEntity(habitId = 1L, dateEpochDay = today))

        val report = WellnessCalculations.computeWeeklyReport(
            todayEpochDay = today,
            sleepTargetHours = 8.0,
            foodLogs = foodLogs,
            sessions = sessions,
            sets = sets,
            sleepLogs = sleepLogs,
            moodLogs = moodLogs,
            habits = habits,
            habitLogs = habitLogs
        )

        assertEquals(1, report.workoutSessionsCount)
        assertEquals(600, report.totalTrainingVolumeKg)
        assertEquals(500, report.avgDailyCalories)
        assertTrue(report.insights.any { it.contains("7h+ sleep") && it.contains("under 6h sleep") })
    }

    @Test
    fun `seed habits and journal prompts are populated`() {
        assertTrue(SeedData.initialHabits().size >= 4)
        assertTrue(SeedData.journalPrompts.isNotEmpty())
    }

    @Test
    fun `daily readiness returns zero score when no real data exists`() {
        val summary = WellnessCalculations.computeDailyReadiness(
            epochDay = 20_000L,
            sleepTargetHours = 8.0,
            waterTargetMl = 2500,
            sleepLogs = emptyList(),
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            waterLogsForDay = emptyList()
        )
        assertFalse(summary.hasAnyRealData)
        assertEquals(0, summary.score)
        assertEquals(3, summary.recommendations.size)
        assertTrue(summary.primaryActionKind != ReadinessActionKind.ADD_WATER)
        assertTrue(summary.recommendations.none { it.contains("log water", ignoreCase = true) })
    }

    @Test
    fun `daily readiness scores day-wise sleep strain hydration and habits cleanly`() {
        val today = 20_000L
        val summary = WellnessCalculations.computeDailyReadiness(
            epochDay = today,
            sleepTargetHours = 8.0,
            waterTargetMl = 2000,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = today, durationHours = 8.0, qualityRating = 5)),
            workoutSessions = listOf(WorkoutSessionEntity(id = 11L, dateEpochDay = today - 1, title = "Heavy Push", completedAt = 999L)),
            workoutSets = listOf(
                WorkoutSetEntity(
                    sessionId = 11L,
                    exerciseId = 1L,
                    exerciseName = "Bench Press",
                    muscleGroup = MuscleGroup.CHEST,
                    setNumber = 1,
                    reps = 10,
                    weightKg = 400.0
                )
            ),
            waterLogsForDay = listOf(WaterLogEntity(dateEpochDay = today, amountMl = 2000, label = "Water"))
        )
        assertTrue(summary.hasAnyRealData)
        assertTrue(summary.score in 80..100)
        assertEquals(4000, summary.strainLoadKg)
        assertEquals(100, summary.hydrationPercent)
        assertEquals(75, summary.habitAdherencePercent)
        assertTrue(summary.recommendations.any { it.contains("Heavy Push") })
    }

    @Test
    fun `habit completion stays scoped to its dateKey so next day starts fresh`() {
        val today = LocalDate.of(2026, 12, 16)
        val tomorrow = today.plusDays(1)
        val habit = HabitEntity(id = 7L, title = "Creatine 5g", routineTime = RoutineTime.MORNING)
        val log = HabitLogEntity(
            habitId = 7L,
            dateEpochDay = today.toEpochDay(),
            dateKey = today.toString(),
            completed = true
        )
        val completedDays = setOf(LocalDate.parse(log.dateKey).toEpochDay())

        val statsToday = WellnessCalculations.computeHabitStats(habit, completedDays, today.toEpochDay())
        val statsTomorrow = WellnessCalculations.computeHabitStats(habit, completedDays, tomorrow.toEpochDay())

        assertTrue(statsToday.completedToday)
        assertEquals(1, statsToday.consecutiveStreakDays)
        assertFalse(statsTomorrow.completedToday)
        assertEquals(1, statsTomorrow.consecutiveStreakDays)
    }
}
