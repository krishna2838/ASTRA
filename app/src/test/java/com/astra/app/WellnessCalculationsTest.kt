package com.astra.app

import com.astra.app.data.local.SeedData
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.RoutineExerciseEntity
import com.astra.app.data.local.entity.RoutineExerciseWithSets
import com.astra.app.data.local.entity.RoutineWithExercises
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.GoalDriverKind
import com.astra.app.data.model.GoalDriverStatus
import com.astra.app.data.model.ImpactSeverity
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MissedProtocolCategory
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.MuscleRecoveryState
import com.astra.app.data.model.ProtocolPhase
import com.astra.app.data.model.ReadinessActionKind
import com.astra.app.data.model.ReadinessTier
import com.astra.app.data.model.RecoveryPlanItemKind
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.data.wellness.RecoveryProtocolStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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

    @Test
    fun `muscle recovery 72h engine tracks fatigue windows and excludes old sessions`() {
        val anchorMs = 1_760_000_000_000L
        val today = LocalDate.of(2026, 12, 19).toEpochDay()
        val hourMs = 3_600_000L

        val chestSession = WorkoutSessionEntity(id = 1L, dateEpochDay = today - 1L, title = "Push Day", completedAt = anchorMs - 19L * hourMs)
        val armsSession = WorkoutSessionEntity(id = 2L, dateEpochDay = today - 1L, title = "Arms", completedAt = anchorMs - 30L * hourMs)
        val oldSession = WorkoutSessionEntity(id = 3L, dateEpochDay = today - 4L, title = "Old Legs", completedAt = anchorMs - 80L * hourMs)

        val chestSets = (1..14).map { idx ->
            WorkoutSetEntity(
                sessionId = 1L, exerciseId = 1L, exerciseName = "Bench Press",
                muscleGroup = MuscleGroup.CHEST, setNumber = idx, reps = 8, weightKg = 80.0
            )
        }
        val armSets = (1..4).map { idx ->
            WorkoutSetEntity(
                sessionId = 2L, exerciseId = 2L, exerciseName = "Curl",
                muscleGroup = MuscleGroup.ARMS, setNumber = idx, reps = 10, weightKg = 15.0
            )
        }
        val oldSets = (1..10).map { idx ->
            WorkoutSetEntity(
                sessionId = 3L, exerciseId = 3L, exerciseName = "Squat",
                muscleGroup = MuscleGroup.LEGS, setNumber = idx, reps = 8, weightKg = 100.0
            )
        }

        val summary = WellnessCalculations.computeDailyReadiness(
            epochDay = today,
            sleepTargetHours = 8.0,
            waterTargetMl = 2500,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = today, durationHours = 6.3333, qualityRating = 3)),
            workoutSessions = listOf(chestSession, armsSession, oldSession),
            workoutSets = chestSets + armSets + oldSets,
            waterLogsForDay = emptyList(),
            foodLogsForDay = listOf(
                FoodLogEntity(
                    dateEpochDay = today, mealType = MealType.LUNCH, foodName = "Chicken Bowl",
                    servingLabel = "1 bowl", servings = 1.0, calories = 600, proteinG = 84.0, carbsG = 50.0, fatG = 12.0
                )
            ),
            proteinTargetG = 150,
            referenceTimeMillis = anchorMs
        )

        // Old Legs (80h ago) must be excluded from 72h recovery
        assertTrue(summary.muscleRecoveries.none { it.muscleGroup == MuscleGroup.LEGS })

        val chest = summary.muscleRecoveries.first { it.muscleGroup == MuscleGroup.CHEST }
        assertEquals(MuscleRecoveryState.REBUILDING, chest.state)
        assertTrue(chest.recoveryPercent < 60)
        assertEquals(14, chest.setsLast72h)
        assertTrue(chest.estimatedHoursRemaining > 0)

        val arms = summary.muscleRecoveries.first { it.muscleGroup == MuscleGroup.ARMS }
        assertTrue(arms.recoveryPercent > chest.recoveryPercent)

        assertTrue(summary.todayFocusRecommendation.contains("Chest"))
        assertTrue(summary.todayFocusRecommendation.contains("Pull") || summary.todayFocusRecommendation.contains("Legs"))

        // Recovery Plan checks
        val mobility = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.MOBILITY }
        assertTrue(mobility.title.contains("Chest") && mobility.title.contains("Arms"))
        assertTrue(mobility.subtitle.contains("18 sets logged 19h ago"))

        val sleepItem = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.SLEEP_TARGET }
        assertTrue(sleepItem.isAutoTracked)
        assertFalse(sleepItem.isAutoMet)
        assertTrue(sleepItem.subtitle.contains("1h 40m"))

        val proteinItem = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.PROTEIN_REPAIR }
        assertTrue(proteinItem.isAutoTracked)
        assertFalse(proteinItem.isAutoMet)
        assertTrue(proteinItem.subtitle.contains("84 / 150g"))

        assertFalse(ReadinessTier.STEADY.directive.contains("ready for today", ignoreCase = true))
    }

    @Test
    fun `recovery plan auto-completes sleep and protein targets on fresh rest day`() {
        val today = LocalDate.of(2026, 12, 19).toEpochDay()
        val summary = WellnessCalculations.computeDailyReadiness(
            epochDay = today,
            sleepTargetHours = 8.0,
            waterTargetMl = 2500,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = today, durationHours = 8.2, qualityRating = 5)),
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            waterLogsForDay = emptyList(),
            foodLogsForDay = listOf(
                FoodLogEntity(
                    dateEpochDay = today, mealType = MealType.DINNER, foodName = "Whey + Steak",
                    servingLabel = "1 plate", servings = 1.0, calories = 900, proteinG = 140.0, carbsG = 30.0, fatG = 25.0
                )
            ),
            proteinTargetG = 150
        )

        assertTrue(summary.muscleRecoveries.isEmpty())
        assertEquals("Fresh", summary.recentLoadSummary)
        assertTrue(summary.todayFocusRecommendation.contains("fresh", ignoreCase = true))

        val mobility = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.MOBILITY }
        assertEquals("10-min full-body mobility flow", mobility.title)

        val sleepItem = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.SLEEP_TARGET }
        assertTrue(sleepItem.isAutoMet)

        val proteinItem = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.PROTEIN_REPAIR }
        assertTrue(proteinItem.isAutoMet) // 140 / 150 >= 90%

        val breathItem = summary.recoveryPlan.first { it.kind == RecoveryPlanItemKind.DOWNREGULATION }
        assertEquals("1-min calm breathing reset", breathItem.title)
    }

    @Test
    fun `recovery engine returns honest blank slate when no workouts or routines exist`() {
        val today = LocalDate.of(2026, 12, 19).toEpochDay()
        val snap = WellnessCalculations.computeRecoveryEngine(
            epochDay = today,
            goal = FitnessGoal.BULK,
            calorieTarget = 2800,
            proteinTargetG = 160,
            carbsTargetG = 350,
            waterTargetMl = 3000,
            sleepTargetHours = 8.0,
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            routines = emptyList(),
            exercises = emptyList(),
            sleepLogs = emptyList(),
            foodLogsForDay = emptyList(),
            waterLogsForDay = emptyList()
        )
        assertNull(snap.lastWorkout)
        assertNull(snap.nextWorkout)
        assertNull(snap.overallMusclePercent)
        assertTrue(snap.muscleRecoveries.isEmpty())
        assertTrue(snap.postWorkoutSteps.isEmpty())
        assertTrue(snap.preWorkoutSteps.isEmpty())
        assertEquals(ProtocolPhase.PRE_WORKOUT, snap.defaultPhase)
    }

    @Test
    fun `recovery engine rotates routines honors overrides and personalizes Bulk vs Cut`() {
        val anchorMs = 1_760_000_000_000L
        val today = LocalDate.of(2026, 12, 19).toEpochDay()
        val hourMs = 3_600_000L

        val bench = ExerciseEntity(id = 1L, name = "Bench Press", muscleGroup = MuscleGroup.CHEST, equipment = "Barbell", formCue = "Retract scapula")
        val row = ExerciseEntity(id = 2L, name = "Barbell Row", muscleGroup = MuscleGroup.BACK, equipment = "Barbell", formCue = "Brace core")
        val pushRoutine = RoutineWithExercises(
            plan = WorkoutPlanEntity(id = 10L, name = "Push", subtitle = "Chest", exerciseNamesCsv = "Bench Press"),
            exercises = listOf(RoutineExerciseWithSets(RoutineExerciseEntity(id = 100L, planId = 10L, exerciseId = 1L, nameSnapshot = "Bench Press", position = 0), emptyList()))
        )
        val pullRoutine = RoutineWithExercises(
            plan = WorkoutPlanEntity(id = 20L, name = "Pull", subtitle = "Back", exerciseNamesCsv = "Barbell Row"),
            exercises = listOf(RoutineExerciseWithSets(RoutineExerciseEntity(id = 200L, planId = 20L, exerciseId = 2L, nameSnapshot = "Barbell Row", position = 0), emptyList()))
        )
        val lastPush = WorkoutSessionEntity(id = 5L, dateEpochDay = today, title = "Push", sourcePlanId = 10L, completedAt = anchorMs - 6L * hourMs)
        val pushSets = (1..12).map {
            WorkoutSetEntity(sessionId = 5L, exerciseId = 1L, exerciseName = "Bench Press", muscleGroup = MuscleGroup.CHEST, setNumber = it, reps = 8, weightKg = 80.0)
        }

        // Auto-detect: 6h since Push -> defaults to POST_WORKOUT, predicts next = Pull
        val bulkSnap = WellnessCalculations.computeRecoveryEngine(
            epochDay = today,
            goal = FitnessGoal.BULK,
            calorieTarget = 2800,
            proteinTargetG = 160,
            carbsTargetG = 320,
            waterTargetMl = 3000,
            sleepTargetHours = 8.0,
            workoutSessions = listOf(lastPush),
            workoutSets = pushSets,
            routines = listOf(pushRoutine, pullRoutine),
            exercises = listOf(bench, row),
            sleepLogs = emptyList(),
            foodLogsForDay = listOf(
                FoodLogEntity(dateEpochDay = today, mealType = MealType.LUNCH, foodName = "Rice + Chicken", servingLabel = "1 bowl", servings = 1.0, calories = 700, proteinG = 50.0, carbsG = 90.0, fatG = 10.0)
            ),
            waterLogsForDay = listOf(WaterLogEntity(dateEpochDay = today, amountMl = 600, label = "Water")),
            referenceTimeMillis = anchorMs
        )
        assertEquals(ProtocolPhase.POST_WORKOUT, bulkSnap.defaultPhase)
        assertEquals("Pull", bulkSnap.nextWorkout?.label)
        assertTrue(bulkSnap.postWorkoutSteps.first { it.id == "protein" }.subtitle.contains("muscle synthesis"))
        assertTrue(bulkSnap.preWorkoutSteps.first { it.id == "prefuel" }.isAutoMet)
        assertTrue(bulkSnap.preWorkoutSteps.first { it.id == "readiness_gate" }.isAutoMet)

        // Override to Push while Chest is fatigued (< 60%) -> readiness gate warns!
        val pushOverrideCut = WellnessCalculations.computeRecoveryEngine(
            epochDay = today,
            goal = FitnessGoal.CUT,
            calorieTarget = 2000,
            proteinTargetG = 160,
            carbsTargetG = 200,
            waterTargetMl = 3000,
            sleepTargetHours = 8.0,
            workoutSessions = listOf(lastPush.copy(completedAt = anchorMs - 22L * hourMs)),
            workoutSets = pushSets,
            routines = listOf(pushRoutine, pullRoutine),
            exercises = listOf(bench, row),
            sleepLogs = emptyList(),
            foodLogsForDay = listOf(
                FoodLogEntity(dateEpochDay = today, mealType = MealType.LUNCH, foodName = "Turkey Salad", servingLabel = "1 bowl", servings = 1.0, calories = 450, proteinG = 50.0, carbsG = 15.0, fatG = 10.0)
            ),
            waterLogsForDay = emptyList(),
            routineOverride = "10",
            referenceTimeMillis = anchorMs
        )
        assertEquals(ProtocolPhase.PRE_WORKOUT, pushOverrideCut.defaultPhase)
        assertEquals("Push", pushOverrideCut.nextWorkout?.label)
        assertTrue(pushOverrideCut.nextWorkout?.isUserOverride == true)
        assertTrue(pushOverrideCut.postWorkoutSteps.first { it.id == "protein" }.subtitle.contains("lean mass protection"))
        assertFalse(pushOverrideCut.preWorkoutSteps.first { it.id == "readiness_gate" }.isAutoMet)
        assertTrue(pushOverrideCut.preWorkoutSteps.first { it.id == "readiness_gate" }.subtitle.contains("Chest"))

        // Override to Rest Day -> 4 active-recovery pre-workout steps
        val restDaySnap = WellnessCalculations.computeRecoveryEngine(
            epochDay = today,
            goal = FitnessGoal.MAINTAIN,
            calorieTarget = 2400,
            proteinTargetG = 150,
            carbsTargetG = 260,
            waterTargetMl = 2500,
            sleepTargetHours = 8.0,
            workoutSessions = listOf(lastPush),
            workoutSets = pushSets,
            routines = listOf(pushRoutine, pullRoutine),
            exercises = listOf(bench, row),
            sleepLogs = emptyList(),
            foodLogsForDay = emptyList(),
            waterLogsForDay = emptyList(),
            routineOverride = RecoveryProtocolStore.REST_DAY_OVERRIDE,
            referenceTimeMillis = anchorMs
        )
        assertTrue(restDaySnap.nextWorkout?.isRestDay == true)
        assertEquals("Rest Day", restDaySnap.nextWorkout?.label)
        assertEquals(4, restDaySnap.preWorkoutSteps.size)
        assertEquals("rest_mobility", restDaySnap.preWorkoutSteps.first().id)

        // With real Health Connect steps >= 6,000, Rest Day auto-verifies Active Recovery Steps
        val hcRestDaySnap = WellnessCalculations.computeRecoveryEngine(
            epochDay = today,
            goal = FitnessGoal.MAINTAIN,
            calorieTarget = 2400,
            proteinTargetG = 150,
            carbsTargetG = 260,
            waterTargetMl = 2500,
            sleepTargetHours = 8.0,
            workoutSessions = listOf(lastPush),
            workoutSets = pushSets,
            routines = listOf(pushRoutine, pullRoutine),
            exercises = listOf(bench, row),
            sleepLogs = emptyList(),
            foodLogsForDay = emptyList(),
            waterLogsForDay = emptyList(),
            routineOverride = RecoveryProtocolStore.REST_DAY_OVERRIDE,
            referenceTimeMillis = anchorMs,
            healthConnectStepsToday = 7_420L
        )
        val stepsRow = hcRestDaySnap.preWorkoutSteps.first { it.id == "rest_steps" }
        assertTrue(stepsRow.isAutoVerified)
        assertTrue(stepsRow.isAutoMet)
        assertTrue(stepsRow.subtitle.contains("7,420 / 6,000"))
    }

    @Test
    fun `protocol impact ignores today and rest days and updates live on complete or dismiss`() {
        val today = LocalDate.of(2026, 12, 19).toEpochDay()
        val yesterday = today - 1L
        val twoDaysAgo = today - 2L
        val threeDaysAgo = today - 3L

        // Only today's workout and a rest day -> 0 evaluated workouts (never penalize today or rest days!)
        val emptyImpact = WellnessCalculations.computeProtocolImpact(
            todayEpochDay = today,
            windowDays = 7,
            goal = FitnessGoal.BULK,
            sleepTargetHours = 8.0,
            proteinTargetG = 160,
            waterTargetMl = 3000,
            workoutSessions = listOf(
                WorkoutSessionEntity(id = 1L, dateEpochDay = today, title = "Today Push", completedAt = 1_760_000_000_000L)
            ),
            workoutSets = emptyList(),
            sleepLogs = emptyList(),
            allFoodLogs = emptyList(),
            allWaterLogs = emptyList(),
            routineOverrideByDate = mapOf(yesterday to RecoveryProtocolStore.REST_DAY_OVERRIDE)
        )
        assertEquals(0, emptyImpact.evaluatedWorkouts)
        assertNull(emptyImpact.executionPercent)
        assertTrue(emptyImpact.categoryBreakdown.isEmpty())

        // Past completed workout with fatigued Chest (< 60% from prior session within 48h), short sleep/protein/water, unchecked warmup/cooldown
        val priorChest = WorkoutSessionEntity(
            id = 10L, dateEpochDay = threeDaysAgo, title = "Chest A",
            startedAt = 1_759_800_000_000L, completedAt = 1_759_803_600_000L
        )
        val fatiguedChest = WorkoutSessionEntity(
            id = 11L, dateEpochDay = twoDaysAgo, title = "Chest B",
            startedAt = 1_759_880_000_000L, completedAt = 1_759_883_600_000L
        )
        val chestSetsA = (1..12).map {
            WorkoutSetEntity(sessionId = 10L, exerciseId = 1L, exerciseName = "Bench", muscleGroup = MuscleGroup.CHEST, setNumber = it, reps = 8, weightKg = 80.0)
        }
        val chestSetsB = (1..6).map {
            WorkoutSetEntity(sessionId = 11L, exerciseId = 1L, exerciseName = "Bench", muscleGroup = MuscleGroup.CHEST, setNumber = it, reps = 8, weightKg = 80.0)
        }

        val rawImpact = WellnessCalculations.computeProtocolImpact(
            todayEpochDay = today,
            windowDays = 7,
            goal = FitnessGoal.BULK,
            sleepTargetHours = 8.0,
            proteinTargetG = 160,
            waterTargetMl = 3000,
            workoutSessions = listOf(priorChest, fatiguedChest),
            workoutSets = chestSetsA + chestSetsB,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = twoDaysAgo + 1L, durationHours = 5.5, qualityRating = 3)),
            allFoodLogs = listOf(
                FoodLogEntity(dateEpochDay = twoDaysAgo, mealType = MealType.LUNCH, foodName = "Meal", servingLabel = "1", servings = 1.0, calories = 600, proteinG = 80.0, carbsG = 50.0, fatG = 10.0)
            ),
            allWaterLogs = listOf(WaterLogEntity(dateEpochDay = twoDaysAgo, amountMl = 1200, label = "Water")),
            manualCheckoffs = mapOf(
                RecoveryProtocolStore.stepKey(threeDaysAgo, "PRE", "warmup") to true,
                RecoveryProtocolStore.stepKey(threeDaysAgo, "POST", "cooldown") to true
            )
        )
        assertEquals(2, rawImpact.evaluatedWorkouts)
        assertTrue(rawImpact.executionPercent != null && rawImpact.executionPercent!! < 100)
        assertTrue(rawImpact.categoryBreakdown.any { it.category == MissedProtocolCategory.SLEEP_LOW && it.severity == ImpactSeverity.HIGH })
        assertTrue(rawImpact.categoryBreakdown.any { it.category == MissedProtocolCategory.PROTEIN_SHORT && it.explanation.contains("muscle synthesis") })
        assertTrue(rawImpact.categoryBreakdown.any { it.category == MissedProtocolCategory.UNDER_RECOVERED_LIFT })

        // Mark warmup as COMPLETED ("Did it ✓") and dismiss cooldown on twoDaysAgo
        val resolved = mapOf(
            RecoveryProtocolStore.stepKey(twoDaysAgo, "PRE", "warmup") to "COMPLETED",
            RecoveryProtocolStore.stepKey(twoDaysAgo, "POST", "cooldown") to "DISMISSED"
        )
        val updatedImpact = WellnessCalculations.computeProtocolImpact(
            todayEpochDay = today,
            windowDays = 7,
            goal = FitnessGoal.CUT,
            sleepTargetHours = 8.0,
            proteinTargetG = 160,
            waterTargetMl = 3000,
            workoutSessions = listOf(priorChest, fatiguedChest),
            workoutSets = chestSetsA + chestSetsB,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = twoDaysAgo + 1L, durationHours = 5.5, qualityRating = 3)),
            allFoodLogs = listOf(
                FoodLogEntity(dateEpochDay = twoDaysAgo, mealType = MealType.LUNCH, foodName = "Meal", servingLabel = "1", servings = 1.0, calories = 600, proteinG = 80.0, carbsG = 50.0, fatG = 10.0)
            ),
            allWaterLogs = listOf(WaterLogEntity(dateEpochDay = twoDaysAgo, amountMl = 1200, label = "Water")),
            manualCheckoffs = mapOf(
                RecoveryProtocolStore.stepKey(threeDaysAgo, "PRE", "warmup") to true,
                RecoveryProtocolStore.stepKey(threeDaysAgo, "POST", "cooldown") to true
            ),
            resolvedMisses = resolved
        )
        assertEquals(rawImpact.totalEvaluatedChecks - 1, updatedImpact.totalEvaluatedChecks)
        assertEquals(rawImpact.completedChecks + 1, updatedImpact.completedChecks)
        assertTrue((updatedImpact.executionPercent ?: 0) > (rawImpact.executionPercent ?: 0))
        assertTrue(updatedImpact.categoryBreakdown.any { it.category == MissedProtocolCategory.PROTEIN_SHORT && it.explanation.contains("deficit") })
    }

    @Test
    fun `goal impact deduplicates same-day sessions avoids 0h fatigue and separates unlogged meals`() {
        val dec17 = LocalDate.of(2026, 12, 17).toEpochDay()
        val dec19 = LocalDate.of(2026, 12, 19).toEpochDay()

        // Two sessions on the exact same day (Arms + Chest) -> 1 unique training day, 0 overlaps!
        val s1 = WorkoutSessionEntity(
            id = 1L, dateEpochDay = dec17, title = "Arms",
            startedAt = 1_765_970_000_000L, completedAt = 1_765_971_800_000L
        )
        val s2 = WorkoutSessionEntity(
            id = 2L, dateEpochDay = dec17, title = "Chest",
            startedAt = 1_765_972_000_000L, completedAt = 1_765_974_000_000L
        )
        val sets = listOf(
            WorkoutSetEntity(sessionId = 1L, exerciseId = 1L, exerciseName = "Curl", muscleGroup = MuscleGroup.ARMS, setNumber = 1, reps = 10, weightKg = 15.0),
            WorkoutSetEntity(sessionId = 2L, exerciseId = 2L, exerciseName = "Bench", muscleGroup = MuscleGroup.CHEST, setNumber = 1, reps = 8, weightKg = 80.0)
        )

        // No food logged, 6h 36m sleep (396 min) -> Calories & Protein = NO_DATA, Recovery = FAIR
        val reportUnlogged = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = dec19,
            windowDays = 7,
            goal = FitnessGoal.BULK,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2600,
            proteinTargetG = 140,
            workoutSessions = listOf(s1, s2),
            workoutSets = sets,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = dec17, durationHours = 6.6, qualityRating = 4)),
            allFoodLogs = emptyList()
        )
        assertEquals(1, reportUnlogged.trainingDaysCount)
        assertEquals(1, reportUnlogged.activeDays.size)
        assertEquals("Meals not logged", reportUnlogged.activeDays.first().mealsSummary)
        assertTrue(reportUnlogged.activeDays.first().muscleGroupsLabel.contains("Arms"))
        assertTrue(reportUnlogged.activeDays.first().muscleGroupsLabel.contains("Chest"))
        assertEquals(GoalDriverStatus.NO_DATA, reportUnlogged.drivers.first { it.kind == GoalDriverKind.CALORIES }.status)
        assertEquals(GoalDriverStatus.NO_DATA, reportUnlogged.drivers.first { it.kind == GoalDriverKind.PROTEIN }.status)
        assertEquals(GoalDriverStatus.FAIR, reportUnlogged.drivers.first { it.kind == GoalDriverKind.RECOVERY }.status)
        assertFalse(reportUnlogged.drivers.first { it.kind == GoalDriverKind.RECOVERY }.metricLine.contains("0 overlaps"))
        assertEquals("Sleep", GoalDriverKind.RECOVERY.label)
        assertEquals("On Track", GoalDriverStatus.STRONG.label)
        assertEquals("Close", GoalDriverStatus.FAIR.label)
        assertEquals("Behind", GoalDriverStatus.GAP.label)
        assertEquals("Fully Recovered", ReadinessTier.PEAK.label)
        assertEquals("Good to Train", ReadinessTier.STEADY.label)
        assertEquals("Need Rest", ReadinessTier.RECOVERY.label)

        // Low sleep (< 6h) -> RECOVERY = GAP; logging strong meals -> CALORIES & PROTEIN = STRONG & score rises!
        val reportLowSleepWithMeals = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = dec19,
            windowDays = 7,
            goal = FitnessGoal.BULK,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2600,
            proteinTargetG = 140,
            workoutSessions = listOf(s1, s2),
            workoutSets = sets,
            sleepLogs = listOf(SleepLogEntity(dateEpochDay = dec17, durationHours = 5.5, qualityRating = 2)),
            allFoodLogs = listOf(
                FoodLogEntity(dateEpochDay = dec17, mealType = MealType.DINNER, foodName = "Feast", servingLabel = "1", servings = 1.0, calories = 2500, proteinG = 135.0, carbsG = 280.0, fatG = 75.0)
            )
        )
        assertEquals(GoalDriverStatus.GAP, reportLowSleepWithMeals.drivers.first { it.kind == GoalDriverKind.RECOVERY }.status)
        assertEquals(GoalDriverStatus.STRONG, reportLowSleepWithMeals.drivers.first { it.kind == GoalDriverKind.CALORIES }.status)
        assertEquals(GoalDriverStatus.STRONG, reportLowSleepWithMeals.drivers.first { it.kind == GoalDriverKind.PROTEIN }.status)
        assertTrue((reportLowSleepWithMeals.alignmentScore ?: 0) != (reportUnlogged.alignmentScore ?: 0))
    }

    @Test
    fun `goal impact returns null alignment when all four drivers have no data`() {
        val today = LocalDate.of(2026, 12, 19).toEpochDay()
        val report = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = today,
            windowDays = 7,
            goal = FitnessGoal.MAINTAIN,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2400,
            proteinTargetG = 140,
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            sleepLogs = emptyList(),
            allFoodLogs = emptyList()
        )
        assertNull(report.alignmentScore)
        assertEquals("Start Logging", report.headline)
        assertTrue(report.drivers.all { it.status == GoalDriverStatus.NO_DATA })
    }

    @Test
    fun `goal impact computes Today 7D and 14D shortfall deltas with exact daily and cumulative math`() {
        val dec19 = LocalDate.of(2026, 12, 19).toEpochDay()
        val dec18 = dec19 - 1L
        val dec17 = dec19 - 2L
        val dec16 = dec19 - 3L
        val dec15 = dec19 - 4L
        val dec10 = dec19 - 9L // inside 14D, outside 7D

        val sessions = listOf(
            WorkoutSessionEntity(id = 1L, dateEpochDay = dec17, title = "Push", startedAt = 1_765_970_000_000L, completedAt = 1_765_973_600_000L),
            WorkoutSessionEntity(id = 2L, dateEpochDay = dec10, title = "Pull", startedAt = 1_765_365_200_000L, completedAt = 1_765_368_800_000L)
        )
        val sets = (1..10).map { idx ->
            WorkoutSetEntity(sessionId = 1L, exerciseId = idx.toLong(), exerciseName = "Press $idx", muscleGroup = MuscleGroup.CHEST, setNumber = 1, reps = 8, weightKg = 60.0)
        } + (1..6).map { idx ->
            WorkoutSetEntity(sessionId = 2L, exerciseId = (20 + idx).toLong(), exerciseName = "Row $idx", muscleGroup = MuscleGroup.BACK, setNumber = 1, reps = 10, weightKg = 50.0)
        }
        // 5 food days in 7D (dec15..dec19): each 2,450 kcal & 96g protein vs 2,792 kcal & 116g target
        // Daily delta: -342 kcal/day, -1,710 over 5d; -20g protein/day, -100g over 5d
        val foodLogs = listOf(dec15, dec16, dec17, dec18, dec19).map { day ->
            FoodLogEntity(
                dateEpochDay = day,
                mealType = MealType.DINNER,
                foodName = "Daily Meals",
                servingLabel = "1",
                servings = 1.0,
                calories = 2450,
                proteinG = 96.0,
                carbsG = 280.0,
                fatG = 75.0
            )
        }
        // Sleep: 6h 36m (396m -> 24m under 7h) on dec19, plus 6h 0m (360m) on dec17 -> avg 378m (6h 18m -> -42m/night)
        val sleepLogs = listOf(
            SleepLogEntity(dateEpochDay = dec19, durationHours = 6.6, qualityRating = 4),
            SleepLogEntity(dateEpochDay = dec17, durationHours = 6.0, qualityRating = 3)
        )

        // 1. Today mode (windowDays = 1)
        val todayReport = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = dec19,
            windowDays = 1,
            goal = FitnessGoal.BULK,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2792,
            proteinTargetG = 116,
            workoutSessions = sessions,
            workoutSets = sets,
            sleepLogs = sleepLogs,
            allFoodLogs = foodLogs
        )
        assertEquals(1, todayReport.windowDays)
        assertEquals(
            "Not trained yet today\n1 of 4 done this week",
            todayReport.drivers.first { it.kind == GoalDriverKind.TRAINING }.metricLine
        )
        assertEquals(
            "Short by 342 kcal\n2,450 of 2,792 kcal today",
            todayReport.drivers.first { it.kind == GoalDriverKind.CALORIES }.metricLine
        )
        assertEquals(
            "Short by 20g protein\n96g of 116g today",
            todayReport.drivers.first { it.kind == GoalDriverKind.PROTEIN }.metricLine
        )
        assertEquals(
            "Short by 24m\n6h 36m last night (7h goal)",
            todayReport.drivers.first { it.kind == GoalDriverKind.RECOVERY }.metricLine
        )

        // 2. 7D mode (windowDays = 7)
        val report7d = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = dec19,
            windowDays = 7,
            goal = FitnessGoal.BULK,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2792,
            proteinTargetG = 116,
            workoutSessions = sessions,
            workoutSets = sets,
            sleepLogs = sleepLogs,
            allFoodLogs = foodLogs
        )
        assertEquals(7, report7d.windowDays)
        assertEquals(
            "Short by 3 workouts\n1 of 4 done this week",
            report7d.drivers.first { it.kind == GoalDriverKind.TRAINING }.metricLine
        )
        assertEquals(
            "Short by 342 kcal/day\nAvg 2,450 of 2,792 kcal (5 days logged)",
            report7d.drivers.first { it.kind == GoalDriverKind.CALORIES }.metricLine
        )
        assertEquals(
            "Short by 20g/day\nAvg 96g of 116g (5 days logged)",
            report7d.drivers.first { it.kind == GoalDriverKind.PROTEIN }.metricLine
        )
        assertEquals(
            "Short by 42m/night\nAvg 6h 18m vs 7h goal",
            report7d.drivers.first { it.kind == GoalDriverKind.RECOVERY }.metricLine
        )
        assertTrue(report7d.focusText.contains("3 more workouts needed"))
        assertTrue(report7d.drivers.none { it.metricLine.contains("--") })
        assertFalse(report7d.focusText.contains("--"))

        // 3. 14D mode (windowDays = 14) -> picks up dec10 workout too (Short by 6 workouts)
        val report14d = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = dec19,
            windowDays = 14,
            goal = FitnessGoal.BULK,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2792,
            proteinTargetG = 116,
            workoutSessions = sessions,
            workoutSets = sets,
            sleepLogs = sleepLogs,
            allFoodLogs = foodLogs
        )
        assertEquals(14, report14d.windowDays)
        assertEquals(
            "Short by 6 workouts\n2 of 8 done in 14 days",
            report14d.drivers.first { it.kind == GoalDriverKind.TRAINING }.metricLine
        )

        // 4. Zero-protein / low-kcal edge case never emits double-minus (--116g/day)
        val zeroProteinReport = WellnessCalculations.computeGoalImpactReport(
            endEpochDay = dec19,
            windowDays = 7,
            goal = FitnessGoal.BULK,
            weeklyWorkoutDaysTarget = 4,
            calorieTarget = 2792,
            proteinTargetG = 116,
            workoutSessions = emptyList(),
            workoutSets = emptyList(),
            sleepLogs = emptyList(),
            allFoodLogs = listOf(
                FoodLogEntity(
                    dateEpochDay = dec19,
                    mealType = MealType.SNACK,
                    foodName = "Apple",
                    servingLabel = "1",
                    servings = 1.0,
                    calories = 39,
                    proteinG = 0.0,
                    carbsG = 10.0,
                    fatG = 0.0
                )
            )
        )
        assertEquals(
            "Short by 2,753 kcal/day\nAvg 39 of 2,792 kcal (1 day logged)",
            zeroProteinReport.drivers.first { it.kind == GoalDriverKind.CALORIES }.metricLine
        )
        assertEquals(
            "Short by 116g/day\nAvg 0g of 116g (1 day logged)",
            zeroProteinReport.drivers.first { it.kind == GoalDriverKind.PROTEIN }.metricLine
        )
        assertEquals("Short 2,753", zeroProteinReport.drivers.first { it.kind == GoalDriverKind.CALORIES }.tileHeroValue)
        assertEquals("kcal/d", zeroProteinReport.drivers.first { it.kind == GoalDriverKind.CALORIES }.tileHeroUnit)
        assertEquals("Short 116g", zeroProteinReport.drivers.first { it.kind == GoalDriverKind.PROTEIN }.tileHeroValue)
        assertEquals("/d", zeroProteinReport.drivers.first { it.kind == GoalDriverKind.PROTEIN }.tileHeroUnit)
        assertTrue(zeroProteinReport.drivers.none { it.metricLine.contains("--") })
        assertFalse(zeroProteinReport.focusText.contains("--"))
    }
}
