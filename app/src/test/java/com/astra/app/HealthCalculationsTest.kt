package com.astra.app

import com.astra.app.data.local.SeedData
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalRoadmapCalculator
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.RoadmapTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.math.abs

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

    @Test
    fun `goal roadmap builds achievable steps and accurate macro sums across all 4 body tracks`() {
        val today = LocalDate.of(2026, 12, 16)

        // 1. Skinny -> Lean Bulk (54 kg -> 65 kg)
        val skinnyProfile = UserProfileEntity(
            name = "Aarav",
            age = 22,
            gender = Gender.MALE,
            heightCm = 178.0,
            currentWeightKg = 54.0,
            targetWeightKg = 65.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.BULK
        )
        val bulkPlan = GoalRoadmapCalculator.buildRoadmap(skinnyProfile, 54.0, emptyList(), today)
        assertEquals(RoadmapTrack.LEAN_BULK, bulkPlan.track)
        assertTrue(bulkPlan.dailyCalories > bulkPlan.tdee)
        assertTrue(bulkPlan.weeklyPaceKg > 0.0)
        assertTrue(bulkPlan.steps.size >= 4)
        assertEquals(65.0, bulkPlan.steps.last().targetWeightKg, 0.2)
        val bulkMacroCal = bulkPlan.proteinG * 4 + bulkPlan.carbsG * 4 + bulkPlan.fatG * 9
        assertTrue(abs(bulkMacroCal - bulkPlan.dailyCalories) <= 60)

        // 2. Overweight -> Fat Loss (92 kg -> 76 kg, safe floor & diet break)
        val cutProfile = UserProfileEntity(
            name = "Priya",
            age = 30,
            gender = Gender.FEMALE,
            heightCm = 164.0,
            currentWeightKg = 92.0,
            targetWeightKg = 76.0,
            activityLevel = ActivityLevel.LIGHT,
            goal = FitnessGoal.CUT
        )
        val cutPlan = GoalRoadmapCalculator.buildRoadmap(cutProfile, 92.0, emptyList(), today)
        assertEquals(RoadmapTrack.FAT_LOSS, cutPlan.track)
        assertTrue(cutPlan.dailyCalories >= 1200)
        assertTrue(cutPlan.dailyCalories < cutPlan.tdee)
        assertTrue(cutPlan.weeklyPaceKg < 0.0)
        assertTrue(cutPlan.steps.any { it.isDietBreak })
        assertEquals(76.0, cutPlan.steps.last().targetWeightKg, 0.2)
        val cutMacroCal = cutPlan.proteinG * 4 + cutPlan.carbsG * 4 + cutPlan.fatG * 9
        assertTrue(abs(cutMacroCal - cutPlan.dailyCalories) <= 60)

        // 3. Body Recomposition
        val recompProfile = skinnyProfile.copy(currentWeightKg = 72.0, targetWeightKg = 72.0, goal = FitnessGoal.RECOMP)
        val recompPlan = GoalRoadmapCalculator.buildRoadmap(recompProfile, 72.0, emptyList(), today)
        assertEquals(RoadmapTrack.RECOMP, recompPlan.track)
        assertEquals(3, recompPlan.steps.size)
        val recompMacroCal = recompPlan.proteinG * 4 + recompPlan.carbsG * 4 + recompPlan.fatG * 9
        assertTrue(abs(recompMacroCal - recompPlan.dailyCalories) <= 60)

        // 4. Maintenance
        val maintainProfile = skinnyProfile.copy(currentWeightKg = 72.0, targetWeightKg = 72.0, goal = FitnessGoal.MAINTAIN)
        val maintainPlan = GoalRoadmapCalculator.buildRoadmap(maintainProfile, 72.0, emptyList(), today)
        assertEquals(RoadmapTrack.MAINTENANCE, maintainPlan.track)
        assertEquals(maintainPlan.tdee, maintainPlan.dailyCalories)
        assertEquals(3, maintainPlan.steps.size)
        val maintMacroCal = maintainPlan.proteinG * 4 + maintainPlan.carbsG * 4 + maintainPlan.fatG * 9
        assertTrue(abs(maintMacroCal - maintainPlan.dailyCalories) <= 60)
    }

    @Test
    fun `small 2kg fat loss cut folds micro remainder into 1 clean 4-week phase`() {
        val today = LocalDate.of(2026, 12, 17)
        val profile = UserProfileEntity(
            name = "Krishna",
            age = 24,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 72.0,
            targetWeightKg = 70.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.CUT
        )
        val plan = GoalRoadmapCalculator.buildRoadmap(profile, 72.0, emptyList(), today)
        assertEquals(RoadmapTrack.FAT_LOSS, plan.track)
        assertEquals(1, plan.steps.size)
        val onlyStep = plan.steps.first()
        assertEquals(72.0, onlyStep.startWeightKg, 0.05)
        assertEquals(70.0, onlyStep.targetWeightKg, 0.05)
        assertEquals("Weeks 1–4", onlyStep.weekRangeLabel)
    }
}
