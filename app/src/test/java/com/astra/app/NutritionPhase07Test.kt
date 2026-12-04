package com.astra.app

import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.local.entity.StepsLogEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.CaloriesChartMode
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MeasurementsMetric
import com.astra.app.data.model.NutrientCoverage
import com.astra.app.data.model.NutrientFlags
import com.astra.app.data.model.NutritionCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NutritionPhase07Test {

    private val dec1 = LocalDate.of(2026, 12, 1).toEpochDay()
    private val dec2 = LocalDate.of(2026, 12, 2).toEpochDay()
    private val dec3 = LocalDate.of(2026, 12, 3).toEpochDay()
    private val dec4 = LocalDate.of(2026, 12, 4).toEpochDay()
    private val nov29 = LocalDate.of(2026, 11, 29).toEpochDay()
    private val dec5 = LocalDate.of(2026, 12, 5).toEpochDay()

    private val fixtureTargets = HealthCalculations.computePersonalizedTargets(
        weightKg = 59.0,
        heightCm = 170.0,
        age = 26,
        gender = Gender.MALE,
        activityLevel = ActivityLevel.MODERATE,
        goal = FitnessGoal.MAINTAIN
    ).copy(calorieTarget = 2000)

    private val fixtureLogs = listOf(
        FoodLogEntity(
            id = 1L,
            dateEpochDay = dec3,
            mealType = MealType.LUNCH,
            foodName = "Fixture bowl",
            servingLabel = "1 serving",
            servings = 2.0,
            calories = 340,
            proteinG = 16.0,
            carbsG = 42.0,
            fatG = 12.0,
            nutrientPresenceFlags = ""
        ),
        FoodLogEntity(
            id = 2L,
            dateEpochDay = dec3,
            mealType = MealType.SNACK,
            foodName = "Fixture juice",
            servingLabel = "1 glass",
            servings = 1.0,
            calories = 100,
            proteinG = 0.0,
            carbsG = 25.0,
            fatG = 0.0,
            nutrientPresenceFlags = ""
        )
    )

    private val fixtureExercise = listOf(
        ExerciseEnergyEntity(
            id = 10L,
            dateEpochDay = dec3,
            title = "Cardio",
            caloriesBurned = 100,
            durationMinutes = 20
        )
    )

    @Test
    fun fixturesJsonNutritionWeek_matchesEveryArithmeticFieldAndRanking() {
        val (weekStart, weekEnd) = NutritionCalculations.weekWindowContaining(dec3)
        assertEquals(nov29, weekStart)
        assertEquals(dec5, weekEnd)

        val goalAtStart = listOf(
            NutritionGoalHistoryEntity(
                effectiveEpochDay = nov29,
                calorieTarget = 2000,
                proteinTargetG = 100,
                carbsTargetG = 250,
                fatTargetG = 67,
                proteinPct = 20,
                carbsPct = 50,
                fatPct = 30
            )
        )

        val report = NutritionCalculations.computePeriodReport(
            startEpochDay = weekStart,
            endEpochDay = weekEnd,
            todayEpochDay = dec3,
            allFoodLogs = fixtureLogs,
            allExerciseLogs = fixtureExercise,
            goalHistory = goalAtStart,
            fallbackTargets = fixtureTargets
        )

        assertEquals(7, report.dayCount)
        assertTrue(report.isPartialThroughToday)
        assertEquals(440, report.totalIntakeKcal)
        assertEquals(340, report.totalNetKcal)
        assertEquals(62.86, report.avgIntakeKcal, 0.001)
        assertEquals(48.57, report.avgNetKcal, 0.001)
        assertEquals(13660, report.netUnderGoalKcal)
        assertEquals(13560, report.totalUnderGoalKcal)
        assertFalse(report.hasEstimateGoalDays)

        assertEquals(60.91, report.macroCarbsPct, 0.01)
        assertEquals(24.55, report.macroFatPct, 0.01)
        assertEquals(14.55, report.macroProteinPct, 0.01)

        assertEquals("Fixture bowl", report.rankedFoodsByKcal.first().foodName)
        assertEquals(340, report.rankedFoodsByKcal.first().totalCalories)
        assertEquals("Fixture bowl", report.rankedFoodsByCarbs.first().foodName)
        assertEquals(42.0, report.rankedFoodsByCarbs.first().carbsG, 0.01)
        assertEquals("Fixture bowl", report.rankedFoodsByProtein.first().foodName)
        assertEquals(16.0, report.rankedFoodsByProtein.first().proteinG, 0.01)
    }

    @Test
    fun blankWeek_hasZeroAveragesAndNoExampleFoodsOrDivByZero() {
        val prevStart = nov29 - 7L
        val prevEnd = dec5 - 7L
        val report = NutritionCalculations.computePeriodReport(
            startEpochDay = prevStart,
            endEpochDay = prevEnd,
            todayEpochDay = dec3,
            allFoodLogs = fixtureLogs,
            allExerciseLogs = fixtureExercise,
            goalHistory = emptyList(),
            fallbackTargets = fixtureTargets
        )

        assertEquals(0, report.totalIntakeKcal)
        assertEquals(0.0, report.avgIntakeKcal, 0.0)
        assertEquals(0.0, report.avgNetKcal, 0.0)
        assertEquals(0.0, report.macroCarbsPct, 0.0)
        assertEquals(0.0, report.macroFatPct, 0.0)
        assertEquals(0.0, report.macroProteinPct, 0.0)
        assertTrue(report.rankedFoodsByKcal.isEmpty())
        assertTrue(report.hasEstimateGoalDays)
        // 11 nutrient rows present and none fabricated as non-zero
        assertEquals(11, report.nutrientRows.size)
        assertTrue(report.nutrientRows.all { it.avgPerDay == 0.0 })
    }

    @Test
    fun nutrientTable_distinguishesUnknownPartialKnownAndMissingGoals() {
        val mixedLogs = listOf(
            FoodLogEntity(
                dateEpochDay = dec3,
                mealType = MealType.BREAKFAST,
                foodName = "Partial Food",
                servingLabel = "1",
                servings = 1.0,
                calories = 200,
                proteinG = 14.0,
                carbsG = 28.0,
                fatG = 4.0,
                fiberG = 7.0,
                sugarG = 0.0,
                sodiumMg = 120,
                saturatedFatG = null,
                polyFatG = null,
                monoFatG = null,
                transFatG = null,
                cholesterolMg = null,
                nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSodium = true)
            ),
            FoodLogEntity(
                dateEpochDay = dec3,
                mealType = MealType.LUNCH,
                foodName = "Unlabelled Snack",
                servingLabel = "1",
                servings = 1.0,
                calories = 100,
                proteinG = 2.0,
                carbsG = 12.0,
                fatG = 4.0,
                nutrientPresenceFlags = ""
            )
        )

        val report = NutritionCalculations.computePeriodReport(
            startEpochDay = nov29,
            endEpochDay = dec5,
            todayEpochDay = dec3,
            allFoodLogs = mixedLogs,
            allExerciseLogs = emptyList(),
            goalHistory = emptyList(),
            fallbackTargets = fixtureTargets
        )

        val byKey = report.nutrientRows.associateBy { it.key }
        assertEquals(NutrientCoverage.KNOWN, byKey["protein"]!!.coverage)
        assertEquals(NutrientCoverage.PARTIAL, byKey["fiber"]!!.coverage)
        assertEquals(1.0, byKey["fiber"]!!.avgPerDay!!, 0.01) // 7g / 7d
        assertEquals(NutrientCoverage.UNKNOWN, byKey["sat_fat"]!!.coverage)
        assertNull(byKey["sat_fat"]!!.avgPerDay)
        assertNull(byKey["sat_fat"]!!.leftPerDay)
        assertEquals(NutrientCoverage.UNKNOWN, byKey["poly_fat"]!!.coverage)
        assertNull(byKey["poly_fat"]!!.goalPerDay)
        assertEquals(NutrientCoverage.UNKNOWN, byKey["cholesterol"]!!.coverage)
        assertNull(byKey["cholesterol"]!!.avgPerDay)
    }

    @Test
    fun historicGoals_applyByEffectiveDateWithoutMutatingEarlierDates() {
        val goals = listOf(
            NutritionGoalHistoryEntity(
                effectiveEpochDay = nov29,
                calorieTarget = 2000,
                proteinTargetG = 125,
                carbsTargetG = 225,
                fatTargetG = 67,
                proteinPct = 25,
                carbsPct = 45,
                fatPct = 30
            ),
            NutritionGoalHistoryEntity(
                effectiveEpochDay = dec4,
                calorieTarget = 2400,
                proteinTargetG = 150,
                carbsTargetG = 270,
                fatTargetG = 80,
                proteinPct = 25,
                carbsPct = 45,
                fatPct = 30
            )
        )

        val dec3Goals = NutritionCalculations.effectiveGoalsForDay(dec3, goals, fixtureTargets)
        val dec4Goals = NutritionCalculations.effectiveGoalsForDay(dec4, goals, fixtureTargets)
        val nov28Goals = NutritionCalculations.effectiveGoalsForDay(nov29 - 1L, goals, fixtureTargets)

        assertEquals(2000, dec3Goals.calorieTarget)
        assertFalse(dec3Goals.isEstimate)
        assertEquals(2400, dec4Goals.calorieTarget)
        assertFalse(dec4Goals.isEstimate)
        assertTrue(nov28Goals.isEstimate) // Falls back cleanly before first goal entry

        val report = NutritionCalculations.computePeriodReport(
            startEpochDay = nov29,
            endEpochDay = dec5,
            todayEpochDay = dec5,
            allFoodLogs = fixtureLogs,
            allExerciseLogs = fixtureExercise,
            goalHistory = goals,
            fallbackTargets = fixtureTargets
        )
        // 5 days * 2000 + 2 days * 2400 = 14800; minus 340 net = 14460
        assertEquals(14800, report.summedGoalKcal)
        assertEquals(14460, report.netUnderGoalKcal)
    }

    @Test
    fun measurementsWeightAndSteps_handleSparseObservationsAndExports() {
        val weights = listOf(
            WeightLogEntity(id = 1L, dateEpochDay = dec1, weightKg = 58.5, photoPath = "/tmp/w1.jpg"),
            WeightLogEntity(id = 2L, dateEpochDay = dec3, weightKg = 59.0)
        )
        val wSummary = NutritionCalculations.computeWeightSummary(weights, dec1, dec3)
        assertEquals(2, wSummary.observedCount)
        assertEquals(58.5, wSummary.startKg!!, 0.01)
        assertEquals(59.0, wSummary.currentKg!!, 0.01)
        assertEquals(0.5, wSummary.changeKg!!, 0.01)

        // Single observation draws 1 point with 0 change
        val singleSummary = NutritionCalculations.computeWeightSummary(weights.take(1))
        assertEquals(1, singleSummary.observedCount)
        assertEquals(0.0, singleSummary.changeKg!!, 0.01)

        // Steps distinguish missing vs explicit zero vs recorded manual steps
        val steps = listOf(
            StepsLogEntity(dateEpochDay = dec2, steps = 0, source = "MANUAL"),
            StepsLogEntity(dateEpochDay = dec3, steps = 3200, source = "MANUAL")
        )
        val statuses = NutritionCalculations.buildStepStatusesForRange(dec1, dec3, steps)
        assertEquals(3, statuses.size)
        assertNull(statuses[0].steps)
        assertTrue(statuses[0].isMissing)
        assertEquals(0, statuses[1].steps)
        assertFalse(statuses[1].isMissing)
        assertEquals(3200, statuses[2].steps)

        val stepsCsv = NutritionCalculations.buildMeasurementsCsv(
            metric = MeasurementsMetric.STEPS,
            startEpochDay = dec1,
            endEpochDay = dec3,
            weights = weights,
            stepsLogs = steps
        )
        assertTrue(stepsCsv.contains("metric,Steps"))
        assertTrue(stepsCsv.contains("unit,steps"))
        assertTrue(stepsCsv.contains("2026-12-01,missing,steps,NONE,missing"))
        assertTrue(stepsCsv.contains("2026-12-02,0,steps,MANUAL,recorded"))
        assertTrue(stepsCsv.contains("2026-12-03,3200,steps,MANUAL,recorded"))

        val weightCsv = NutritionCalculations.buildMeasurementsCsv(
            metric = MeasurementsMetric.WEIGHT,
            startEpochDay = dec1,
            endEpochDay = dec3,
            weights = weights,
            stepsLogs = steps
        )
        assertTrue(weightCsv.contains("metric,Weight"))
        assertTrue(weightCsv.contains("unit,kg"))
        assertTrue(weightCsv.contains("2026-12-01,58.5,kg,USER_LOG,true"))

        val report = NutritionCalculations.computePeriodReport(
            startEpochDay = nov29,
            endEpochDay = dec5,
            todayEpochDay = dec3,
            allFoodLogs = fixtureLogs,
            allExerciseLogs = fixtureExercise,
            goalHistory = emptyList(),
            fallbackTargets = fixtureTargets
        )
        val nutCsv = NutritionCalculations.buildNutritionProgressCsv(report, CaloriesChartMode.NET)
        assertTrue(nutCsv.contains("2026-11-29 to 2026-12-05"))
        assertTrue(nutCsv.contains("net_under_goal_kcal,13660"))
        assertTrue(nutCsv.contains("\"Saturated Fat\",g,unknown"))
        assertTrue(nutCsv.contains("\"Fixture bowl\",340"))
    }
}
