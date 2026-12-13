package com.astra.app.data.model

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

data class DailyAdherenceDay(
    val epochDay: Long,
    val shortLabel: String,
    val proteinHit: Boolean,
    val waterHit: Boolean,
    val workoutHit: Boolean,
    val sleepHit: Boolean
) {
    val hitCount: Int
        get() = (if (proteinHit) 1 else 0) +
            (if (waterHit) 1 else 0) +
            (if (workoutHit) 1 else 0) +
            (if (sleepHit) 1 else 0)
}

data class PersonalizedTargets(
    val bmr: Int,
    val tdee: Int,
    val calorieTarget: Int,
    val proteinTargetG: Int,
    val carbsTargetG: Int,
    val fatTargetG: Int,
    val bmi: Double,
    val bmiCategory: String,
    val idealWeightMinKg: Double,
    val idealWeightMaxKg: Double,
    val waterTargetMl: Int
)

data class WeightPoint(
    val dateEpochDay: Long,
    val rawWeightKg: Double,
    val smoothedWeightKg: Double
)

/**
 * Pure domain calculations for Module 1 (PRs), Module 3 (BMR/TDEE/BMI/Ideal Weight/Goals),
 * and Module 6 (Hydration target).
 */
object HealthCalculations {

    /**
     * Mifflin-St Jeor equation for Basal Metabolic Rate (kcal/day).
     */
    fun calculateBmr(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: Gender
    ): Int {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        val offset = when (gender) {
            Gender.MALE -> 5.0
            Gender.FEMALE -> -161.0
            Gender.OTHER -> -78.0
        }
        return max(900, (base + offset).roundToInt())
    }

    fun calculateTdee(bmr: Int, activityLevel: ActivityLevel): Int {
        return (bmr * activityLevel.multiplier).roundToInt()
    }

    fun calculateDailyCalorieTarget(
        tdee: Int,
        goal: FitnessGoal,
        gender: Gender
    ): Int {
        val floor = if (gender == Gender.FEMALE) 1200 else 1450
        return max(floor, tdee + goal.calorieDelta)
    }

    fun calculateMacroTargets(
        weightKg: Double,
        calorieTarget: Int,
        goal: FitnessGoal
    ): Triple<Int, Int, Int> {
        val proteinG = max(60, (weightKg * goal.proteinPerKg).roundToInt())
        val fatCalories = calorieTarget * goal.fatShare
        val fatG = max(35, (fatCalories / 9.0).roundToInt())
        val remainingCalories = max(0, calorieTarget - (proteinG * 4) - (fatG * 9))
        val carbsG = max(50, (remainingCalories / 4.0).roundToInt())
        return Triple(proteinG, carbsG, fatG)
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): Double {
        if (heightCm <= 0.0) return 0.0
        val heightM = heightCm / 100.0
        val raw = weightKg / heightM.pow(2)
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun bmiCategory(bmi: Double): String = when {
        bmi <= 0.0 -> "Unknown"
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Healthy"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }

    /**
     * Healthy BMI range (18.5 - 24.9) mapped to the user's height.
     */
    fun calculateIdealWeightRange(heightCm: Double): Pair<Double, Double> {
        if (heightCm <= 0.0) return 0.0 to 0.0
        val heightM = heightCm / 100.0
        val minKg = ((18.5 * heightM.pow(2)) * 10.0).roundToInt() / 10.0
        val maxKg = ((24.9 * heightM.pow(2)) * 10.0).roundToInt() / 10.0
        return minKg to maxKg
    }

    /**
     * Personalized daily hydration target (ml): 35 ml per kg body weight + activity bonus.
     */
    fun calculateDailyWaterTargetMl(weightKg: Double, activityLevel: ActivityLevel): Int {
        val base = (weightKg * 35.0).roundToInt()
        val total = base + activityLevel.waterBonusMl
        // Round to nearest 50 ml for clean UI presentation
        return max(1800, ((total + 25) / 50) * 50)
    }

    fun computePersonalizedTargets(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        gender: Gender,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ): PersonalizedTargets {
        val bmr = calculateBmr(weightKg, heightCm, age, gender)
        val tdee = calculateTdee(bmr, activityLevel)
        val calories = calculateDailyCalorieTarget(tdee, goal, gender)
        val (proteinG, carbsG, fatG) = calculateMacroTargets(weightKg, calories, goal)
        val bmi = calculateBmi(weightKg, heightCm)
        val (idealMin, idealMax) = calculateIdealWeightRange(heightCm)
        val waterMl = calculateDailyWaterTargetMl(weightKg, activityLevel)

        return PersonalizedTargets(
            bmr = bmr,
            tdee = tdee,
            calorieTarget = calories,
            proteinTargetG = proteinG,
            carbsTargetG = carbsG,
            fatTargetG = fatG,
            bmi = bmi,
            bmiCategory = bmiCategory(bmi),
            idealWeightMinKg = idealMin,
            idealWeightMaxKg = idealMax,
            waterTargetMl = waterMl
        )
    }

    /**
     * Exponential Moving Average smoothing to reduce day-to-day water/sodium noise.
     */
    fun smoothWeightSeries(
        chronologicalEntries: List<Pair<Long, Double>>,
        alpha: Double = 0.30
    ): List<WeightPoint> {
        if (chronologicalEntries.isEmpty()) return emptyList()
        val result = ArrayList<WeightPoint>(chronologicalEntries.size)
        var ema = chronologicalEntries.first().second
        for ((epochDay, weight) in chronologicalEntries) {
            ema = (alpha * weight) + ((1.0 - alpha) * ema)
            val roundedEma = (ema * 100.0).roundToInt() / 100.0
            result.add(WeightPoint(epochDay, weight, roundedEma))
        }
        return result
    }

    /**
     * Epley estimated 1-Rep Max for PR and progressive overload comparisons.
     */
    fun estimateOneRepMax(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }

    /**
     * Computes 7-day rolling consistency indicators (Protein, Water, Workout, Sleep)
     * ending at [endEpochDay] strictly from persisted Room aggregates.
     */
    fun computeWeeklyAdherence(
        endEpochDay: Long,
        proteinByDay: Map<Long, Double>,
        proteinTargetG: Int,
        waterByDay: Map<Long, Int>,
        waterTargetMl: Int,
        workoutDays: Set<Long>,
        sleepHoursByDay: Map<Long, Double>,
        sleepTargetHours: Double
    ): List<DailyAdherenceDay> {
        val minProtein = (proteinTargetG * 0.85).coerceAtLeast(1.0)
        val minWater = (waterTargetMl * 0.80).roundToInt().coerceAtLeast(1)
        val minSleep = (sleepTargetHours * 0.88).coerceAtLeast(1.0)
        return (6L downTo 0L).map { offset ->
            val day = endEpochDay - offset
            val label = LocalDate.ofEpochDay(day)
                .dayOfWeek
                .getDisplayName(TextStyle.NARROW, Locale.getDefault())
            DailyAdherenceDay(
                epochDay = day,
                shortLabel = label,
                proteinHit = (proteinByDay[day] ?: 0.0) >= minProtein,
                waterHit = (waterByDay[day] ?: 0) >= minWater,
                workoutHit = workoutDays.contains(day),
                sleepHit = (sleepHoursByDay[day] ?: 0.0) >= minSleep
            )
        }
    }
}
