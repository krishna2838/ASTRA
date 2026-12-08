package com.astra.app

import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.GamificationCalculations
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.ui.AstraUiState
import com.astra.app.data.ai.SmartCoachEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BlankSlateDomainPhase01Test {

    @Test
    fun `blank slate calculations produce zero fake metrics when user logs are empty`() {
        val today = LocalDate.of(2026, 12, 8).toEpochDay()

        val sleepSummary = WellnessCalculations.computeSleepSummary(
            logs = emptyList(),
            targetHours = 8.0,
            todayEpochDay = today
        )
        assertEquals(0, sleepSummary.loggedNightsLast7Days)
        assertEquals(0.0, sleepSummary.avgHoursLast7Days, 0.001)
        assertEquals(0.0, sleepSummary.sleepDebtHours, 0.001)

        val report = WellnessCalculations.computeWeeklyReport(
            todayEpochDay = today,
            sleepTargetHours = 8.0,
            foodLogs = emptyList(),
            sessions = emptyList(),
            sets = emptyList(),
            sleepLogs = emptyList(),
            moodLogs = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList()
        )
        assertEquals(0, report.loggedNutritionDays)
        assertEquals(0, report.avgDailyCalories)
        assertEquals(0, report.avgDailyProteinG)
        assertEquals(0, report.workoutSessionsCount)
        assertEquals(0, report.totalTrainingVolumeKg)
        assertEquals(0, report.habitConsistencyPercent)
        assertEquals(0.0, report.avgMoodScore, 0.001)
        assertEquals("No check-ins yet", report.moodTrendLabel)

        val gamification = GamificationCalculations.computeSummary(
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
            goals = emptyList(),
            subTasks = emptyList()
        )
        assertEquals(0, gamification.totalXp)
        assertEquals(1, gamification.level)
        assertEquals(0, gamification.unlockedCount)

        val weightSummary = NutritionCalculations.computeWeightSummary(emptyList())
        assertEquals(0, weightSummary.observedCount)
        assertEquals(null, weightSummary.startKg)
        assertEquals(null, weightSummary.currentKg)
        assertEquals(null, weightSummary.changeKg)
    }

    @Test
    fun `coach context reports zero logged state accurately without dummy numbers`() {
        val targets = HealthCalculations.computePersonalizedTargets(
            weightKg = 70.0,
            heightCm = 175.0,
            age = 25,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )
        val blankState = AstraUiState(
            isLoading = false,
            targets = targets
        )
        val context = SmartCoachEngine.buildCoachContext(blankState)
        assertTrue(context.contains("Calories 0/${targets.calorieTarget}"))
        assertTrue(context.contains("Recent Workouts (0): None recently"))
        assertTrue(context.contains("Pending Tasks (0): All clear"))
    }
}
