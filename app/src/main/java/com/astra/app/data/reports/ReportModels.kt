package com.astra.app.data.reports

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
import com.astra.app.data.model.GoalRoadmapCalculator
import com.astra.app.data.model.GoalRoadmapPlan
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.PersonalizedTargets
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.model.WellnessCalculations
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

enum class AstraReportType(
    val title: String,
    val subtitle: String,
    val fileSlug: String
) {
    COMPLETE_PERFORMANCE(
        title = "Complete Performance",
        subtitle = "All modules: nutrition, training, recovery & goals",
        fileSlug = "Complete_Performance"
    ),
    NUTRITION_METABOLIC(
        title = "Nutrition & Metabolic",
        subtitle = "BMR/TDEE, calorie/macro adherence, hydration & milestones",
        fileSlug = "Nutrition_Metabolic"
    ),
    GYM_STRENGTH(
        title = "Gym & Strength",
        subtitle = "Volume, PRs, Epley 1RM & muscle distribution",
        fileSlug = "Gym_Strength"
    ),
    BODY_RECOVERY(
        title = "Body & Recovery",
        subtitle = "Weight trend, auto-detected sleep, readiness & habits",
        fileSlug = "Body_Recovery"
    )
}

enum class AstraReportTimeframe(
    val label: String,
    val days: Int?
) {
    SEVEN_DAYS("7 Days", 7),
    THIRTY_DAYS("30 Days", 30),
    ALL_TIME("All Time", null)
}

data class ReportRecordCounts(
    val mealsCount: Int,
    val waterEntriesCount: Int,
    val workoutsCount: Int,
    val sleepLogsCount: Int,
    val weightLogsCount: Int
)

data class DailyCalorieReportPoint(
    val epochDay: Long,
    val label: String,
    val calories: Int,
    val proteinG: Double
)

data class TopFoodReportRow(
    val foodName: String,
    val count: Int,
    val avgCalories: Int,
    val avgProteinG: Double
)

data class WeeklyVolumePoint(
    val weekStartEpochDay: Long,
    val label: String,
    val volumeKg: Double,
    val sessionsCount: Int
)

data class MuscleDistributionPoint(
    val muscleGroup: MuscleGroup,
    val setsCount: Int,
    val volumeKg: Double
)

data class Exercise1RmReportRow(
    val exerciseName: String,
    val bestSetLabel: String,
    val estimatedOneRmKg: Double,
    val totalSets: Int
)

data class PersonalRecordRow(
    val exerciseName: String,
    val detail: String,
    val estimatedOneRmKg: Double,
    val achievedEpochDay: Long
)

data class WorkoutSessionReportRow(
    val epochDay: Long,
    val title: String,
    val durationMinutes: Int,
    val setsCount: Int,
    val volumeKg: Double
)

data class WeightReportPoint(
    val epochDay: Long,
    val label: String,
    val weightKg: Double
)

data class DailySleepReportPoint(
    val epochDay: Long,
    val label: String,
    val hours: Double
)

data class HabitRateRow(
    val title: String,
    val completedDays: Int,
    val totalWindowDays: Int,
    val ratePct: Int
)

data class ReportAnalyticsSnapshot(
    val reportType: AstraReportType,
    val timeframe: AstraReportTimeframe,
    val generatedDate: LocalDate,
    val startEpochDay: Long,
    val endEpochDay: Long,
    val rangeLabel: String,
    val userName: String,
    val userEmail: String,
    val profile: UserProfileEntity?,
    val weightUnit: WeightUnit,
    val targets: PersonalizedTargets?,
    val roadmap: GoalRoadmapPlan?,
    // Nutrition & Metabolic
    val daysWithFoodLogs: Int,
    val totalMealsLogged: Int,
    val avgDailyCalories: Int,
    val calorieAdherencePct: Int?,
    val avgDailyProteinG: Double,
    val proteinPerKg: Double?,
    val avgDailyCarbsG: Double,
    val avgDailyFatG: Double,
    val macroProteinPct: Int,
    val macroCarbsPct: Int,
    val macroFatPct: Int,
    val avgWaterMl: Int,
    val hydrationAdherencePct: Int?,
    val dailyCalorieBars: List<DailyCalorieReportPoint>,
    val topFoods: List<TopFoodReportRow>,
    // Gym & Strength
    val totalSessions: Int,
    val sessionsPerWeek: Double,
    val avgSessionDurationMin: Int,
    val totalVolumeKg: Double,
    val totalSets: Int,
    val weeklyVolumeBars: List<WeeklyVolumePoint>,
    val muscleDistribution: List<MuscleDistributionPoint>,
    val topExercises: List<Exercise1RmReportRow>,
    val personalRecords: List<PersonalRecordRow>,
    val sessionLog: List<WorkoutSessionReportRow>,
    // Body, Sleep & Recovery
    val weightPoints: List<WeightReportPoint>,
    val weightChangeKg: Double?,
    val sleepLogsCount: Int,
    val avgSleepHours: Double?,
    val sleepTargetHours: Double,
    val sleepBars: List<DailySleepReportPoint>,
    val avgReadinessScore: Int?,
    val habitCompletionPct: Int?,
    val habitRows: List<HabitRateRow>
)

object ReportAnalyticsBuilder {

    private val shortDayFmt = DateTimeFormatter.ofPattern("d MMM", Locale.US)

    fun resolveEpochBounds(
        timeframe: AstraReportTimeframe,
        today: LocalDate,
        allEpochDays: Sequence<Long>
    ): Pair<Long, Long> {
        val end = today.toEpochDay()
        val days = timeframe.days
        if (days != null) {
            return today.minusDays((days - 1).toLong()).toEpochDay() to end
        }
        val minLogged = allEpochDays.minOrNull()
        val start = minLogged?.coerceAtMost(end) ?: today.minusDays(29).toEpochDay()
        return start to end
    }

    fun computeRecordCounts(
        timeframe: AstraReportTimeframe,
        foodLogs: List<FoodLogEntity>,
        waterLogs: List<WaterLogEntity>,
        workoutSessions: List<WorkoutSessionEntity>,
        sleepLogs: List<SleepLogEntity>,
        weightLogs: List<WeightLogEntity>,
        today: LocalDate = LocalDate.now()
    ): ReportRecordCounts {
        val (start, end) = resolveEpochBounds(
            timeframe = timeframe,
            today = today,
            allEpochDays = sequenceOf(
                foodLogs.asSequence().map { it.dateEpochDay },
                waterLogs.asSequence().map { it.dateEpochDay },
                workoutSessions.asSequence().filter { it.completedAt != null }.map { it.dateEpochDay },
                sleepLogs.asSequence().map { it.dateEpochDay },
                weightLogs.asSequence().map { it.dateEpochDay }
            ).flatten()
        )
        return ReportRecordCounts(
            mealsCount = foodLogs.count { it.dateEpochDay in start..end },
            waterEntriesCount = waterLogs.count { it.dateEpochDay in start..end },
            workoutsCount = workoutSessions.count { it.completedAt != null && it.dateEpochDay in start..end },
            sleepLogsCount = sleepLogs.count { it.dateEpochDay in start..end },
            weightLogsCount = weightLogs.count { it.dateEpochDay in start..end }
        )
    }

    fun build(
        reportType: AstraReportType,
        timeframe: AstraReportTimeframe,
        userName: String,
        userEmail: String,
        profile: UserProfileEntity?,
        weightUnit: WeightUnit,
        calorieTargetOverride: Int?,
        proteinTargetOverride: Int?,
        waterTargetOverrideMl: Int?,
        foodLogs: List<FoodLogEntity>,
        waterLogs: List<WaterLogEntity>,
        weightLogs: List<WeightLogEntity>,
        workoutSessions: List<WorkoutSessionEntity>,
        workoutSets: List<WorkoutSetEntity>,
        personalRecords: List<PersonalRecordEntity>,
        sleepLogs: List<SleepLogEntity>,
        habits: List<HabitEntity>,
        habitLogs: List<HabitLogEntity>,
        today: LocalDate = LocalDate.now()
    ): ReportAnalyticsSnapshot {
        val completedSessionsAll = workoutSessions.filter { it.completedAt != null }
        val (start, end) = resolveEpochBounds(
            timeframe = timeframe,
            today = today,
            allEpochDays = sequenceOf(
                foodLogs.asSequence().map { it.dateEpochDay },
                waterLogs.asSequence().map { it.dateEpochDay },
                weightLogs.asSequence().map { it.dateEpochDay },
                completedSessionsAll.asSequence().map { it.dateEpochDay },
                sleepLogs.asSequence().map { it.dateEpochDay }
            ).flatten()
        )
        val totalWindowDays = ((end - start) + 1L).toInt().coerceAtLeast(1)

        val baseTargets = profile?.let {
            HealthCalculations.computePersonalizedTargets(
                weightKg = it.currentWeightKg,
                heightCm = it.heightCm,
                age = it.age,
                gender = it.gender,
                activityLevel = it.activityLevel,
                goal = it.goal
            )
        }
        val roadmap = profile?.let {
            GoalRoadmapCalculator.buildRoadmap(
                profile = it,
                currentWeightKg = it.currentWeightKg,
                recentWeightLogs = weightLogs,
                today = today
            )
        }
        val calTarget = calorieTargetOverride ?: baseTargets?.calorieTarget ?: 2000
        val protTarget = proteinTargetOverride ?: baseTargets?.proteinTargetG ?: 150
        val waterTarget = waterTargetOverrideMl ?: baseTargets?.waterTargetMl ?: 3000

        // Filter window records strictly from Room data
        val scopedFoods = foodLogs.filter { it.dateEpochDay in start..end }
        val scopedWater = waterLogs.filter { it.dateEpochDay in start..end }
        val scopedWeights = weightLogs.filter { it.dateEpochDay in start..end }
            .sortedWith(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt })
        val scopedSessions = completedSessionsAll.filter { it.dateEpochDay in start..end }
            .sortedByDescending { it.dateEpochDay }
        val scopedSessionIds = scopedSessions.map { it.id }.toSet()
        val scopedSets = workoutSets.filter { it.sessionId in scopedSessionIds }
        val scopedSleep = sleepLogs.filter { it.dateEpochDay in start..end }
            .sortedBy { it.dateEpochDay }

        // Nutrition calculations
        val foodsByDay = scopedFoods.groupBy { it.dateEpochDay }
        val loggedFoodDays = foodsByDay.keys.size
        val avgDailyCalories = if (loggedFoodDays > 0) {
            (scopedFoods.sumOf { it.calories }.toDouble() / loggedFoodDays).roundToInt()
        } else 0
        val avgDailyProtein = if (loggedFoodDays > 0) {
            scopedFoods.sumOf { it.proteinG } / loggedFoodDays
        } else 0.0
        val avgDailyCarbs = if (loggedFoodDays > 0) {
            scopedFoods.sumOf { it.carbsG } / loggedFoodDays
        } else 0.0
        val avgDailyFat = if (loggedFoodDays > 0) {
            scopedFoods.sumOf { it.fatG } / loggedFoodDays
        } else 0.0
        val proteinPerKg = profile?.currentWeightKg?.takeIf { it > 0.0 && loggedFoodDays > 0 }?.let { w ->
            ((avgDailyProtein / w) * 100.0).roundToInt() / 100.0
        }
        val calorieAdherencePct = if (loggedFoodDays > 0 && calTarget > 0) {
            val withinTargetDays = foodsByDay.values.count { dayLogs ->
                val dayCal = dayLogs.sumOf { it.calories }
                dayCal in ((calTarget * 0.80).roundToInt())..((calTarget * 1.15).roundToInt())
            }
            ((withinTargetDays * 100.0) / loggedFoodDays).roundToInt().coerceIn(0, 100)
        } else null

        val pKcal = avgDailyProtein * 4.0
        val cKcal = avgDailyCarbs * 4.0
        val fKcal = avgDailyFat * 9.0
        val macroSumKcal = pKcal + cKcal + fKcal
        val macroProteinPct: Int
        val macroCarbsPct: Int
        val macroFatPct: Int
        if (macroSumKcal > 0.0) {
            macroProteinPct = ((pKcal * 100.0) / macroSumKcal).roundToInt()
            macroCarbsPct = ((cKcal * 100.0) / macroSumKcal).roundToInt()
            macroFatPct = (100 - macroProteinPct - macroCarbsPct).coerceAtLeast(0)
        } else {
            macroProteinPct = 0
            macroCarbsPct = 0
            macroFatPct = 0
        }

        val waterByDay = scopedWater.groupBy { it.dateEpochDay }
        val waterDaysCount = waterByDay.keys.size
        val avgWaterMl = if (waterDaysCount > 0) {
            (scopedWater.sumOf { it.amountMl }.toDouble() / waterDaysCount).roundToInt()
        } else 0
        val hydrationAdherencePct = if (waterDaysCount > 0 && waterTarget > 0) {
            val metDays = waterByDay.values.count { list -> list.sumOf { it.amountMl } >= (waterTarget * 0.85).roundToInt() }
            ((metDays * 100.0) / waterDaysCount).roundToInt().coerceIn(0, 100)
        } else null

        val chartStartDay = max(start, end - 13L)
        val dailyCalorieBars = (chartStartDay..end).map { day ->
            val logs = foodsByDay[day].orEmpty()
            DailyCalorieReportPoint(
                epochDay = day,
                label = LocalDate.ofEpochDay(day).format(shortDayFmt),
                calories = logs.sumOf { it.calories },
                proteinG = logs.sumOf { it.proteinG }
            )
        }

        val topFoods = scopedFoods.groupBy { it.foodName.trim().ifBlank { "Food" } }
            .map { (name, items) ->
                TopFoodReportRow(
                    foodName = name,
                    count = items.size,
                    avgCalories = (items.sumOf { it.calories }.toDouble() / items.size).roundToInt(),
                    avgProteinG = items.sumOf { it.proteinG } / items.size
                )
            }
            .sortedWith(compareByDescending<TopFoodReportRow> { it.count }.thenByDescending { it.avgCalories })
            .take(8)

        // Gym & Strength calculations
        val totalSessions = scopedSessions.size
        val sessionsPerWeek = (((totalSessions.toDouble() / max(1.0, totalWindowDays / 7.0)) * 10.0).roundToInt()) / 10.0
        val totalDurationMin = scopedSessions.sumOf { s ->
            val ended = s.completedAt ?: s.startedAt
            (((ended - s.startedAt) / 60_000L).toInt()).coerceAtLeast(1)
        }
        val avgDurationMin = if (totalSessions > 0) (totalDurationMin.toDouble() / totalSessions).roundToInt() else 0
        val totalVolumeKg = scopedSets.sumOf { it.weightKg * it.reps }
        val totalSets = scopedSets.size

        val setsBySession = scopedSets.groupBy { it.sessionId }
        val weeklyVolumeBars = scopedSessions.groupBy { sess ->
            LocalDate.ofEpochDay(sess.dateEpochDay)
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .toEpochDay()
        }.entries.sortedBy { it.key }.takeLast(8).map { (weekStart, sessions) ->
            val vol = sessions.sumOf { sess ->
                setsBySession[sess.id].orEmpty().sumOf { it.weightKg * it.reps }
            }
            WeeklyVolumePoint(
                weekStartEpochDay = weekStart,
                label = LocalDate.ofEpochDay(weekStart).format(shortDayFmt),
                volumeKg = vol,
                sessionsCount = sessions.size
            )
        }

        val muscleDist = scopedSets.groupBy { it.muscleGroup }
            .map { (group, sets) ->
                MuscleDistributionPoint(
                    muscleGroup = group,
                    setsCount = sets.size,
                    volumeKg = sets.sumOf { it.weightKg * it.reps }
                )
            }
            .sortedByDescending { it.setsCount }

        val topExercises = scopedSets.groupBy { it.exerciseName.ifBlank { "Exercise" } }
            .map { (exName, sets) ->
                val bestSet = sets.maxByOrNull { HealthCalculations.estimateOneRepMax(it.weightKg, it.reps) }
                val bestRm = bestSet?.let { HealthCalculations.estimateOneRepMax(it.weightKg, it.reps) } ?: 0.0
                val bestLabel = bestSet?.let { s ->
                    val wStr = if (s.weightKg % 1.0 == 0.0) s.weightKg.roundToInt().toString() else String.format(Locale.US, "%.1f", s.weightKg)
                    "$wStr × ${s.reps}"
                } ?: "--"
                Exercise1RmReportRow(
                    exerciseName = exName,
                    bestSetLabel = bestLabel,
                    estimatedOneRmKg = ((bestRm * 10.0).roundToInt() / 10.0),
                    totalSets = sets.size
                )
            }
            .sortedByDescending { it.estimatedOneRmKg }
            .take(8)

        val scopedPrs = personalRecords.filter { pr -> pr.sessionId in scopedSessionIds }
            .sortedByDescending { it.achievedAt }
            .take(8)
            .map { pr ->
                val day = scopedSessions.firstOrNull { it.id == pr.sessionId }?.dateEpochDay ?: end
                PersonalRecordRow(
                    exerciseName = pr.exerciseName,
                    detail = pr.prDetail.ifBlank { "${pr.weightKg} × ${pr.reps}" },
                    estimatedOneRmKg = ((pr.estimatedOneRmKg * 10.0).roundToInt() / 10.0),
                    achievedEpochDay = day
                )
            }

        val sessionRows = scopedSessions.take(12).map { sess ->
            val sets = setsBySession[sess.id].orEmpty()
            val ended = sess.completedAt ?: sess.startedAt
            WorkoutSessionReportRow(
                epochDay = sess.dateEpochDay,
                title = sess.title.ifBlank { "Workout Session" },
                durationMinutes = (((ended - sess.startedAt) / 60_000L).toInt()).coerceAtLeast(1),
                setsCount = sets.size,
                volumeKg = sets.sumOf { it.weightKg * it.reps }
            )
        }

        // Body, Sleep & Recovery
        val weightPoints = scopedWeights.takeLast(14).map { w ->
            WeightReportPoint(
                epochDay = w.dateEpochDay,
                label = LocalDate.ofEpochDay(w.dateEpochDay).format(shortDayFmt),
                weightKg = w.weightKg
            )
        }
        val weightChangeKg = if (scopedWeights.size >= 2) {
            val delta = scopedWeights.last().weightKg - scopedWeights.first().weightKg
            ((delta * 10.0).roundToInt() / 10.0)
        } else null

        val sleepTargetHours = profile?.sleepTargetHours ?: 8.0
        val avgSleepHours = if (scopedSleep.isNotEmpty()) {
            val avg = scopedSleep.sumOf { it.durationHours } / scopedSleep.size
            ((avg * 10.0).roundToInt() / 10.0)
        } else null
        val sleepBars = scopedSleep.takeLast(14).map { s ->
            DailySleepReportPoint(
                epochDay = s.dateEpochDay,
                label = LocalDate.ofEpochDay(s.dateEpochDay).format(shortDayFmt),
                hours = s.durationHours
            )
        }

        // Readiness average over days that actually have real data in range
        val readinessDaysToScan = minOf(totalWindowDays, 30)
        val readinessScores = ((end - readinessDaysToScan + 1L)..end).mapNotNull { day ->
            val summary = WellnessCalculations.computeDailyReadiness(
                epochDay = day,
                sleepTargetHours = sleepTargetHours,
                waterTargetMl = waterTarget,
                sleepLogs = sleepLogs,
                workoutSessions = completedSessionsAll,
                workoutSets = workoutSets,
                waterLogsForDay = waterLogs.filter { it.dateEpochDay == day },
                habits = habits,
                habitLogs = habitLogs
            )
            if (summary.hasAnyRealData) summary.score else null
        }
        val avgReadinessScore = if (readinessScores.isNotEmpty()) {
            readinessScores.average().roundToInt()
        } else null

        val completedHabitKeys = habitLogs.filter { it.completed && it.dateEpochDay in start..end }
            .groupBy { it.habitId }
        val habitRows = habits.map { h ->
            val doneDays = completedHabitKeys[h.id].orEmpty().map { it.dateEpochDay }.distinct().size
            val rate = ((doneDays * 100.0) / totalWindowDays).roundToInt().coerceIn(0, 100)
            HabitRateRow(
                title = h.title,
                completedDays = doneDays,
                totalWindowDays = totalWindowDays,
                ratePct = rate
            )
        }.sortedByDescending { it.ratePct }
        val habitCompletionPct = if (habitRows.isNotEmpty()) {
            habitRows.map { it.ratePct }.average().roundToInt()
        } else null

        val rangeLabel = "${LocalDate.ofEpochDay(start).format(shortDayFmt)} – ${LocalDate.ofEpochDay(end).format(shortDayFmt)}"

        return ReportAnalyticsSnapshot(
            reportType = reportType,
            timeframe = timeframe,
            generatedDate = today,
            startEpochDay = start,
            endEpochDay = end,
            rangeLabel = rangeLabel,
            userName = userName.ifBlank { profile?.name ?: "ASTRA Athlete" },
            userEmail = userEmail,
            profile = profile,
            weightUnit = weightUnit,
            targets = baseTargets,
            roadmap = roadmap,
            daysWithFoodLogs = loggedFoodDays,
            totalMealsLogged = scopedFoods.size,
            avgDailyCalories = avgDailyCalories,
            calorieAdherencePct = calorieAdherencePct,
            avgDailyProteinG = avgDailyProtein,
            proteinPerKg = proteinPerKg,
            avgDailyCarbsG = avgDailyCarbs,
            avgDailyFatG = avgDailyFat,
            macroProteinPct = macroProteinPct,
            macroCarbsPct = macroCarbsPct,
            macroFatPct = macroFatPct,
            avgWaterMl = avgWaterMl,
            hydrationAdherencePct = hydrationAdherencePct,
            dailyCalorieBars = dailyCalorieBars,
            topFoods = topFoods,
            totalSessions = totalSessions,
            sessionsPerWeek = sessionsPerWeek,
            avgSessionDurationMin = avgDurationMin,
            totalVolumeKg = totalVolumeKg,
            totalSets = totalSets,
            weeklyVolumeBars = weeklyVolumeBars,
            muscleDistribution = muscleDist,
            topExercises = topExercises,
            personalRecords = scopedPrs,
            sessionLog = sessionRows,
            weightPoints = weightPoints,
            weightChangeKg = weightChangeKg,
            sleepLogsCount = scopedSleep.size,
            avgSleepHours = avgSleepHours,
            sleepTargetHours = sleepTargetHours,
            sleepBars = sleepBars,
            avgReadinessScore = avgReadinessScore,
            habitCompletionPct = habitCompletionPct,
            habitRows = habitRows
        )
    }
}
