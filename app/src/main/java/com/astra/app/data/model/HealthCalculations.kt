package com.astra.app.data.model

import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WeightLogEntity
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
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

enum class RoadmapTrack(val label: String) {
    LEAN_BULK("Lean Bulk"),
    FAT_LOSS("Fat Loss"),
    RECOMP("Body Recomposition"),
    MAINTENANCE("Maintenance & Performance")
}

data class RoadmapMilestoneStep(
    val stepNumber: Int,
    val title: String,
    val weekRangeLabel: String,
    val startWeightKg: Double,
    val targetWeightKg: Double,
    val dailyCalories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val waterMl: Int,
    val focusSummary: String,
    val isDietBreak: Boolean = false,
    val isCompleted: Boolean = false,
    val isCurrent: Boolean = false
)

data class GoalRoadmapPlan(
    val track: RoadmapTrack,
    val bmr: Int,
    val tdee: Int,
    val currentBmi: Double,
    val bmiCategory: String,
    val startWeightKg: Double,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val dailyCalories: Int,
    val calorieDeltaFromTdee: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val waterMl: Int,
    val weeklyPaceKg: Double,
    val estimatedWeeks: Int,
    val projectedCompletionDate: LocalDate,
    val steps: List<RoadmapMilestoneStep>,
    val currentStepIndex: Int,
    val overallProgressFraction: Float,
    val weightShiftFromBaselineKg: Double
)

/**
 * Scientific multi-case milestone engine using Mifflin-St Jeor (1990) BMR, activity-adjusted TDEE,
 * safe clinical calorie floors, protein retention targets, and multi-phase checkpoints.
 */
object GoalRoadmapCalculator {

    private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0

    /**
     * Folds tiny micro-remainders (<= 0.4 kg or <= 25% of one 4-week phase) into the previous
     * phase so small goals like 72 -> 70 kg at -0.5 kg/wk produce 1 clean 4-week phase.
     */
    private fun computePhaseCount(totalDeltaKg: Double, phaseSpanKg: Double): Int {
        if (totalDeltaKg <= 0.0 || phaseSpanKg <= 0.0) return 1
        val rawCount = ceil(totalDeltaKg / phaseSpanKg).toInt().coerceIn(1, 10)
        if (rawCount <= 1) return 1
        val remainder = totalDeltaKg - (rawCount - 1) * phaseSpanKg
        val foldThreshold = max(0.4, phaseSpanKg * 0.25)
        return if (remainder <= foldThreshold) rawCount - 1 else rawCount
    }

    fun buildRoadmap(
        profile: UserProfileEntity,
        currentWeightKg: Double = profile.currentWeightKg,
        recentWeightLogs: List<WeightLogEntity> = emptyList(),
        today: LocalDate = LocalDate.now()
    ): GoalRoadmapPlan {
        val chronological = recentWeightLogs.sortedWith(
            compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }
        )
        val safeWeight = (chronological.lastOrNull()?.weightKg ?: currentWeightKg).coerceIn(30.0, 300.0)
        val baselineWeight = (chronological.firstOrNull()?.weightKg ?: safeWeight).coerceIn(30.0, 300.0)
        val targetWeight = (if (profile.targetWeightKg > 25.0) profile.targetWeightKg else safeWeight)
            .coerceIn(30.0, 300.0)

        val bmr = HealthCalculations.calculateBmr(
            weightKg = safeWeight,
            heightCm = profile.heightCm,
            age = profile.age,
            gender = profile.gender
        )
        val tdee = HealthCalculations.calculateTdee(bmr, profile.activityLevel)
        val bmi = HealthCalculations.calculateBmi(safeWeight, profile.heightCm)
        val bmiLabel = HealthCalculations.bmiCategory(bmi)
        val heightM = (profile.heightCm / 100.0).coerceAtLeast(1.0)
        val waterMl = max(1800, (((safeWeight * 37.5).roundToInt() + profile.activityLevel.waterBonusMl + 25) / 50) * 50)

        val deltaToTarget = targetWeight - safeWeight
        val track = when {
            profile.goal == FitnessGoal.BULK -> RoadmapTrack.LEAN_BULK
            profile.goal == FitnessGoal.CUT -> RoadmapTrack.FAT_LOSS
            profile.goal == FitnessGoal.RECOMP -> RoadmapTrack.RECOMP
            bmi < 18.5 && deltaToTarget > 0.3 -> RoadmapTrack.LEAN_BULK
            deltaToTarget >= 1.5 -> RoadmapTrack.LEAN_BULK
            deltaToTarget <= -1.5 -> RoadmapTrack.FAT_LOSS
            else -> RoadmapTrack.MAINTENANCE
        }

        val floorKcal = if (profile.gender == Gender.FEMALE) 1200 else 1500
        val dailyCalories = when (track) {
            RoadmapTrack.LEAN_BULK -> tdee + if (bmi < 20.0) 325 else 275
            RoadmapTrack.FAT_LOSS -> max(floorKcal, tdee - if (bmi >= 30.0) 480 else 420)
            RoadmapTrack.RECOMP -> max(floorKcal, tdee - 100)
            RoadmapTrack.MAINTENANCE -> tdee
        }

        val refWeightForProtein = when {
            track == RoadmapTrack.FAT_LOSS && bmi >= 30.0 -> {
                val ceilingAtBmi25 = 25.0 * heightM.pow(2)
                max(ceilingAtBmi25, targetWeight).coerceAtMost(safeWeight)
            }
            else -> safeWeight
        }

        val rawProteinG = when (track) {
            RoadmapTrack.LEAN_BULK -> (refWeightForProtein * 1.9).roundToInt()
            RoadmapTrack.FAT_LOSS -> (refWeightForProtein * 2.0).roundToInt()
            RoadmapTrack.RECOMP -> (refWeightForProtein * 2.1).roundToInt()
            RoadmapTrack.MAINTENANCE -> (refWeightForProtein * 1.75).roundToInt()
        }.coerceAtLeast(60)

        val minFatG = when (track) {
            RoadmapTrack.FAT_LOSS -> max(32, (safeWeight * 0.75).roundToInt())
            RoadmapTrack.LEAN_BULK -> max(38, (safeWeight * 0.90).roundToInt())
            RoadmapTrack.RECOMP, RoadmapTrack.MAINTENANCE -> max(35, (safeWeight * 0.85).roundToInt())
        }
        val fatByPct = ((dailyCalories * 0.26) / 9.0).roundToInt()
        val maxFatAllowed = max(32, (dailyCalories - rawProteinG * 4 - 50 * 4) / 9)
        val fatG = max(minFatG, fatByPct).coerceAtMost(maxFatAllowed).coerceAtLeast(32)

        val remainingForCarbs = max(200, dailyCalories - (rawProteinG * 4) - (fatG * 9))
        val carbsG = max(50, (remainingForCarbs / 4.0).roundToInt())
        val fiberG = ((dailyCalories / 1000.0) * 14.0).roundToInt().coerceAtLeast(20)

        val weeklyPaceKg: Double
        val steps = mutableListOf<RoadmapMilestoneStep>()

        when (track) {
            RoadmapTrack.LEAN_BULK -> {
                val pace = if (bmi < 20.0) 0.32 else 0.25
                weeklyPaceKg = round1(pace)
                val gainStart = minOf(baselineWeight, safeWeight)
                val totalGain = max(0.5, targetWeight - gainStart)
                val phaseSpanKg = pace * 4.0
                val phaseCount = computePhaseCount(totalGain, phaseSpanKg)
                var cursorWeight = gainStart
                var weekStart = 1
                for (idx in 0 until phaseCount) {
                    val isLast = idx == phaseCount - 1
                    val nextWeight = if (isLast) targetWeight else round1(minOf(targetWeight, cursorWeight + phaseSpanKg))
                    val weekEnd = weekStart + 3
                    val title = when {
                        idx == 0 -> "Build Surplus Habit"
                        isLast -> "Target Lean Weight"
                        else -> "Lean Mass Phase ${idx + 1}"
                    }
                    val completed = safeWeight >= nextWeight - 0.1
                    steps.add(
                        RoadmapMilestoneStep(
                            stepNumber = idx + 1,
                            title = title,
                            weekRangeLabel = "Weeks $weekStart–$weekEnd",
                            startWeightKg = round1(cursorWeight),
                            targetWeightKg = round1(nextWeight),
                            dailyCalories = dailyCalories,
                            proteinG = rawProteinG,
                            carbsG = carbsG,
                            fatG = fatG,
                            waterMl = waterMl,
                            focusSummary = "${round1(cursorWeight)} → ${round1(nextWeight)} kg · Hit $dailyCalories kcal & ${rawProteinG}g protein",
                            isCompleted = completed
                        )
                    )
                    cursorWeight = nextWeight
                    weekStart = weekEnd + 1
                }
            }

            RoadmapTrack.FAT_LOSS -> {
                val rawLossRate = (safeWeight * 0.0065).coerceIn(0.35, 0.70)
                weeklyPaceKg = -round1(rawLossRate)
                val lossStart = maxOf(baselineWeight, safeWeight)
                val totalLoss = max(0.5, lossStart - targetWeight)
                val phaseLossKg = rawLossRate * 4.0
                val cutBlocks = computePhaseCount(totalLoss, phaseLossKg)
                var cursorWeight = lossStart
                var weekCursor = 1
                var stepNum = 1
                for (block in 0 until cutBlocks) {
                    val isLast = block == cutBlocks - 1
                    val nextWeight = if (isLast) targetWeight else round1(maxOf(targetWeight, cursorWeight - phaseLossKg))
                    val weekEnd = weekCursor + 3
                    val title = when {
                        block == 0 -> "Metabolic Deficit Setup"
                        isLast -> "Final Cut Checkpoint"
                        else -> "Fat Loss Block ${block + 1}"
                    }
                    val completed = safeWeight <= nextWeight + 0.1
                    steps.add(
                        RoadmapMilestoneStep(
                            stepNumber = stepNum++,
                            title = title,
                            weekRangeLabel = "Weeks $weekCursor–$weekEnd",
                            startWeightKg = round1(cursorWeight),
                            targetWeightKg = round1(nextWeight),
                            dailyCalories = dailyCalories,
                            proteinG = rawProteinG,
                            carbsG = carbsG,
                            fatG = fatG,
                            waterMl = waterMl,
                            focusSummary = "${round1(cursorWeight)} → ${round1(nextWeight)} kg · $dailyCalories kcal & ${rawProteinG}g protein",
                            isCompleted = completed
                        )
                    )
                    cursorWeight = nextWeight
                    weekCursor = weekEnd + 1

                    if (!isLast && (block + 1) % 3 == 0) {
                        val breakCarbs = max(60, ((tdee - rawProteinG * 4 - fatG * 9) / 4.0).roundToInt())
                        steps.add(
                            RoadmapMilestoneStep(
                                stepNumber = stepNum++,
                                title = "Maintenance Reset (Diet Break)",
                                weekRangeLabel = "Week $weekCursor",
                                startWeightKg = round1(cursorWeight),
                                targetWeightKg = round1(cursorWeight),
                                dailyCalories = tdee,
                                proteinG = rawProteinG,
                                carbsG = breakCarbs,
                                fatG = fatG,
                                waterMl = waterMl,
                                focusSummary = "Refeed at $tdee kcal maintenance to stabilize hormones & training output",
                                isDietBreak = true,
                                isCompleted = safeWeight <= cursorWeight + 0.1
                            )
                        )
                        weekCursor += 1
                    }
                }
            }

            RoadmapTrack.RECOMP -> {
                weeklyPaceKg = 0.0
                val daySpanWeeks = if (chronological.size >= 2) {
                    ((chronological.last().dateEpochDay - chronological.first().dateEpochDay) / 7L).toInt().coerceAtLeast(0)
                } else 0
                val specs = listOf(
                    Triple("Phase 1: Protein & Sleep", "Weeks 1–4", "Lock in ${rawProteinG}g protein/day & 7.5h+ recovery sleep"),
                    Triple("Phase 2: Progressive Overload", "Weeks 5–8", "Increase key compound lifts at ~$dailyCalories kcal"),
                    Triple("Phase 3: Waist-to-Weight Check", "Weeks 9–12", "Re-measure waist & strength density around ${round1(safeWeight)} kg")
                )
                specs.forEachIndexed { idx, (title, wk, focus) ->
                    steps.add(
                        RoadmapMilestoneStep(
                            stepNumber = idx + 1,
                            title = title,
                            weekRangeLabel = wk,
                            startWeightKg = round1(safeWeight),
                            targetWeightKg = round1(targetWeight),
                            dailyCalories = dailyCalories,
                            proteinG = rawProteinG,
                            carbsG = carbsG,
                            fatG = fatG,
                            waterMl = waterMl,
                            focusSummary = focus,
                            isCompleted = daySpanWeeks >= (idx + 1) * 4
                        )
                    )
                }
            }

            RoadmapTrack.MAINTENANCE -> {
                weeklyPaceKg = 0.0
                val daySpanWeeks = if (chronological.size >= 2) {
                    ((chronological.last().dateEpochDay - chronological.first().dateEpochDay) / 7L).toInt().coerceAtLeast(0)
                } else 0
                val specs = listOf(
                    Triple("Calorie Balance (±10%)", "Weeks 1–2", "Hold steady around $tdee kcal maintenance"),
                    Triple("Protein & Hydration Floor", "Weeks 3–4", "Hit >= 90% of ${rawProteinG}g protein & $waterMl ml water"),
                    Triple("Performance Consistency", "Weeks 5–8", "Sustain strength output & energy at ${round1(safeWeight)} kg")
                )
                specs.forEachIndexed { idx, (title, wk, focus) ->
                    steps.add(
                        RoadmapMilestoneStep(
                            stepNumber = idx + 1,
                            title = title,
                            weekRangeLabel = wk,
                            startWeightKg = round1(safeWeight),
                            targetWeightKg = round1(targetWeight),
                            dailyCalories = dailyCalories,
                            proteinG = rawProteinG,
                            carbsG = carbsG,
                            fatG = fatG,
                            waterMl = waterMl,
                            focusSummary = focus,
                            isCompleted = daySpanWeeks >= (idx + 1) * 2
                        )
                    )
                }
            }
        }

        val firstPending = steps.indexOfFirst { !it.isCompleted }
        val activeIdx = if (firstPending >= 0) firstPending else (steps.size - 1).coerceAtLeast(0)
        val markedSteps = steps.mapIndexed { idx, step ->
            step.copy(isCurrent = idx == activeIdx && !step.isCompleted)
        }

        val estimatedWeeks = when (track) {
            RoadmapTrack.LEAN_BULK, RoadmapTrack.FAT_LOSS -> {
                val absPace = abs(weeklyPaceKg).coerceAtLeast(0.15)
                val baseWks = ceil(abs(targetWeight - safeWeight) / absPace).toInt().coerceAtLeast(1)
                val breakWeeks = markedSteps.count { it.isDietBreak && !it.isCompleted }
                baseWks + breakWeeks
            }
            RoadmapTrack.RECOMP -> 12
            RoadmapTrack.MAINTENANCE -> 8
        }

        val progressFrac = when (track) {
            RoadmapTrack.LEAN_BULK -> {
                val span = targetWeight - minOf(baselineWeight, safeWeight)
                if (span > 0.1) ((safeWeight - minOf(baselineWeight, safeWeight)) / span).toFloat().coerceIn(0f, 1f) else 1f
            }
            RoadmapTrack.FAT_LOSS -> {
                val span = maxOf(baselineWeight, safeWeight) - targetWeight
                if (span > 0.1) ((maxOf(baselineWeight, safeWeight) - safeWeight) / span).toFloat().coerceIn(0f, 1f) else 1f
            }
            RoadmapTrack.RECOMP, RoadmapTrack.MAINTENANCE -> {
                val doneCount = markedSteps.count { it.isCompleted }
                (doneCount.toFloat() / markedSteps.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            }
        }

        return GoalRoadmapPlan(
            track = track,
            bmr = bmr,
            tdee = tdee,
            currentBmi = bmi,
            bmiCategory = bmiLabel,
            startWeightKg = round1(baselineWeight),
            currentWeightKg = round1(safeWeight),
            targetWeightKg = round1(targetWeight),
            dailyCalories = dailyCalories,
            calorieDeltaFromTdee = dailyCalories - tdee,
            proteinG = rawProteinG,
            carbsG = carbsG,
            fatG = fatG,
            fiberG = fiberG,
            waterMl = waterMl,
            weeklyPaceKg = weeklyPaceKg,
            estimatedWeeks = estimatedWeeks,
            projectedCompletionDate = today.plusWeeks(estimatedWeeks.toLong()),
            steps = markedSteps,
            currentStepIndex = activeIdx,
            overallProgressFraction = progressFrac,
            weightShiftFromBaselineKg = round1(safeWeight - baselineWeight)
        )
    }
}
