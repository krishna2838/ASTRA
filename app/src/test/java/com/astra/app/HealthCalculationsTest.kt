package com.astra.app

import com.astra.app.data.local.SeedData
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthCalculationsTest {

    @Test
    fun `mifflin st jeor bmr and tdee calculations are accurate`() {
        // Male, 70kg, 175cm, 25y -> 700 + 1093.75 - 125 + 5 = 1673.75 -> 1674
        val bmrMale = HealthCalculations.calculateBmr(
            weightKg = 70.0,
            heightCm = 175.0,
            age = 25,
            gender = Gender.MALE
        )
        assertEquals(1674, bmrMale)

        val tdee = HealthCalculations.calculateTdee(bmrMale, ActivityLevel.MODERATE)
        assertEquals(2595, tdee)
    }

    @Test
    fun `calorie and macro targets adapt to fitness goal`() {
        val cutTargets = HealthCalculations.computePersonalizedTargets(
            weightKg = 75.0,
            heightCm = 175.0,
            age = 25,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.CUT
        )
        val bulkTargets = HealthCalculations.computePersonalizedTargets(
            weightKg = 75.0,
            heightCm = 175.0,
            age = 25,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.BULK
        )
        assertTrue(cutTargets.calorieTarget < bulkTargets.calorieTarget)
        assertTrue(cutTargets.proteinTargetG >= 140)
        assertTrue(cutTargets.waterTargetMl >= 3000)
        assertEquals("Healthy", cutTargets.bmiCategory)
    }

    @Test
    fun `exponential smoothing dampens noisy weight fluctuations`() {
        val raw = listOf(
            1L to 74.0,
            2L to 75.2,
            3L to 73.8,
            4L to 73.6
        )
        val smoothed = HealthCalculations.smoothWeightSeries(raw, alpha = 0.3)
        assertEquals(4, smoothed.size)
        // Day 2 spike to 75.2 should be dampened well below 75.2
        assertTrue(smoothed[1].smoothedWeightKg < 74.6)
    }

    @Test
    fun `epley estimated 1rm increases with weight and reps`() {
        val oneRmA = HealthCalculations.estimateOneRepMax(60.0, 8)
        val oneRmB = HealthCalculations.estimateOneRepMax(60.0, 10)
        assertTrue(oneRmB > oneRmA)
        assertEquals(50.0, HealthCalculations.estimateOneRepMax(50.0, 1), 0.01)
    }

    @Test
    fun `seed catalog prioritizes indian foods and starter workout plans`() {
        val foods = SeedData.initialFoodItems()
        val indianCount = foods.count { it.isIndianFood }
        assertTrue("Expected at least 15 Indian foods, found $indianCount", indianCount >= 15)
        assertTrue(SeedData.initialExercises().size >= 20)
        assertTrue(SeedData.initialWorkoutPlans().any { it.isHomeFriendly })
    }

    @Test
    fun `weekly adherence strip computes protein water workout and sleep compliance accurately`() {
        val endDay = 20_800L
        val days = HealthCalculations.computeWeeklyAdherence(
            endEpochDay = endDay,
            proteinByDay = mapOf(endDay to 150.0, endDay - 1 to 80.0),
            proteinTargetG = 160,
            waterByDay = mapOf(endDay to 2600),
            waterTargetMl = 3000,
            workoutDays = setOf(endDay, endDay - 3),
            sleepHoursByDay = mapOf(endDay to 7.5),
            sleepTargetHours = 8.0
        )
        assertEquals(7, days.size)
        val today = days.last()
        assertEquals(endDay, today.epochDay)
        assertTrue(today.proteinHit)
        assertTrue(today.waterHit)
        assertTrue(today.workoutHit)
        assertTrue(today.sleepHit)
        assertEquals(4, today.hitCount)

        val yesterday = days[days.lastIndex - 1]
        assertEquals(0, yesterday.hitCount)
    }
}
