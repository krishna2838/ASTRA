package com.astra.app

import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.PersonalRecordEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.reports.AstraReportTimeframe
import com.astra.app.data.reports.AstraReportType
import com.astra.app.data.reports.ReportAnalyticsBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReportAnalyticsTest {

    private val profile = UserProfileEntity(
        name = "Krishna",
        age = 26,
        gender = Gender.MALE,
        heightCm = 178.0,
        currentWeightKg = 72.0,
        targetWeightKg = 76.0,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.BULK
    )

    @Test
    fun `report analytics accurately computes epley 1rm volume protein per kg and adherence`() {
        val today = LocalDate.of(2026, 12, 16)
        val day1 = today.minusDays(1).toEpochDay()
        val day2 = today.toEpochDay()

        val foods = listOf(
            FoodLogEntity(
                dateEpochDay = day1,
                mealType = MealType.LUNCH,
                foodName = "Chicken Breast",
                servingLabel = "200g",
                servings = 1.0,
                calories = 2800,
                proteinG = 150.0,
                carbsG = 320.0,
                fatG = 80.0
            ),
            FoodLogEntity(
                dateEpochDay = day2,
                mealType = MealType.DINNER,
                foodName = "Whey Protein",
                servingLabel = "1 scoop",
                servings = 1.0,
                calories = 3000,
                proteinG = 138.0,
                carbsG = 350.0,
                fatG = 90.0
            )
        )
        val water = listOf(
            WaterLogEntity(dateEpochDay = day1, amountMl = 3200, label = "Water"),
            WaterLogEntity(dateEpochDay = day2, amountMl = 3000, label = "Water")
        )
        val sessions = listOf(
            WorkoutSessionEntity(
                id = 10L,
                dateEpochDay = day2,
                title = "Push Day",
                startedAt = 1_000_000L,
                completedAt = 1_000_000L + (50 * 60_000L)
            )
        )
        val sets = listOf(
            WorkoutSetEntity(
                id = 1L,
                sessionId = 10L,
                exerciseId = 101L,
                exerciseName = "Bench Press",
                muscleGroup = MuscleGroup.CHEST,
                setNumber = 1,
                reps = 5,
                weightKg = 100.0
            ),
            WorkoutSetEntity(
                id = 2L,
                sessionId = 10L,
                exerciseId = 101L,
                exerciseName = "Bench Press",
                muscleGroup = MuscleGroup.CHEST,
                setNumber = 2,
                reps = 5,
                weightKg = 100.0
            )
        )
        val prs = listOf(
            PersonalRecordEntity(
                exerciseId = 101L,
                exerciseName = "Bench Press",
                sessionId = 10L,
                weightKg = 100.0,
                reps = 5,
                estimatedOneRmKg = 116.7,
                volumeKg = 500.0,
                prDetail = "100 kg x 5"
            )
        )
        val sleep = listOf(
            SleepLogEntity(dateEpochDay = day2, durationHours = 7.5, qualityRating = 4)
        )
        val habits = listOf(HabitEntity(id = 1L, title = "Creatine 5g"))
        val habitLogs = listOf(HabitLogEntity(habitId = 1L, dateEpochDay = day2, dateKey = today.toString()))

        val snapshot = ReportAnalyticsBuilder.build(
            reportType = AstraReportType.COMPLETE_PERFORMANCE,
            timeframe = AstraReportTimeframe.SEVEN_DAYS,
            userName = "Krishna",
            userEmail = "krishna@astra.app",
            profile = profile,
            weightUnit = WeightUnit.KG,
            calorieTargetOverride = 2900,
            proteinTargetOverride = 145,
            waterTargetOverrideMl = 3000,
            foodLogs = foods,
            waterLogs = water,
            weightLogs = listOf(WeightLogEntity(dateEpochDay = day1, weightKg = 71.5), WeightLogEntity(dateEpochDay = day2, weightKg = 72.0)),
            workoutSessions = sessions,
            workoutSets = sets,
            personalRecords = prs,
            sleepLogs = sleep,
            habits = habits,
            habitLogs = habitLogs,
            today = today
        )

        assertEquals(2900, snapshot.avgDailyCalories)
        assertEquals(100, snapshot.calorieAdherencePct)
        assertEquals(144.0, snapshot.avgDailyProteinG, 0.1)
        assertEquals(2.0, snapshot.proteinPerKg ?: 0.0, 0.01)
        assertEquals(3100, snapshot.avgWaterMl)
        assertEquals(100, snapshot.hydrationAdherencePct)
        assertEquals(1, snapshot.totalSessions)
        assertEquals(50, snapshot.avgSessionDurationMin)
        assertEquals(1000.0, snapshot.totalVolumeKg, 0.01)
        assertEquals(2, snapshot.totalSets)
        assertEquals(116.7, snapshot.topExercises.first().estimatedOneRmKg, 0.1)
        assertEquals(7.5, snapshot.avgSleepHours ?: 0.0, 0.01)
        assertTrue(snapshot.personalRecords.size == 1)
    }

    @Test
    fun `empty room state produces clean zeroed snapshot without crashes`() {
        val today = LocalDate.of(2026, 12, 16)
        val snapshot = ReportAnalyticsBuilder.build(
            reportType = AstraReportType.GYM_STRENGTH,
            timeframe = AstraReportTimeframe.THIRTY_DAYS,
            userName = "Guest",
            userEmail = "",
            profile = null,
            weightUnit = WeightUnit.KG,
            calorieTargetOverride = null,
            proteinTargetOverride = null,
            waterTargetOverrideMl = null,
            foodLogs = emptyList(),
            waterLogs = emptyList(),
            weightLogs = emptyList(),
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            personalRecords = emptyList(),
            sleepLogs = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList(),
            today = today
        )
        assertEquals(0, snapshot.totalSessions)
        assertEquals(0.0, snapshot.totalVolumeKg, 0.01)
        assertNull(snapshot.calorieAdherencePct)
        assertNull(snapshot.avgSleepHours)
        assertTrue(snapshot.topExercises.isEmpty())
    }
}
