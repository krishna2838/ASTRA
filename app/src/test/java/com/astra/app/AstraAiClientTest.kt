package com.astra.app

import com.astra.app.data.ai.ApiKeyKeystoreCipher
import com.astra.app.data.ai.AstraAiActionExecutor
import com.astra.app.data.ai.AstraAiClient
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.ai.AstraContextSnapshotBuilder
import com.astra.app.data.ai.AstraDailyBriefingBuilder
import com.astra.app.data.ai.AstraProposedAction
import com.astra.app.ui.components.AiVisualBlock
import com.astra.app.ui.components.AiVisualBlockParser
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.PersonalRecordEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.DailyReadinessSummary
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HabitStats
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.SleepSummary
import com.astra.app.data.model.TaskPriority
import com.astra.app.ui.AstraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AstraAiClientTest {

    @Test
    fun urlNormalizationAndWebSocketBuilderHandleHttpAndHttps() {
        assertEquals(
            "http://192.168.1.42:8000",
            AstraAiServerConfig.normalizeBaseUrl(" 192.168.1.42:8000/ ")
        )
        assertEquals(
            "http://10.0.2.2:8000",
            AstraAiServerConfig.normalizeBaseUrl("10.0.2.2:8000")
        )
        assertEquals(
            "http://localhost:8000",
            AstraAiServerConfig.normalizeBaseUrl("localhost:8000")
        )
        assertEquals(
            "https://ai.astra.fit",
            AstraAiServerConfig.normalizeBaseUrl("ai.astra.fit/")
        )
        assertEquals(
            "https://astra.trycloudflare.com",
            AstraAiServerConfig.normalizeBaseUrl("https://astra.trycloudflare.com/")
        )
        val enc1 = ApiKeyKeystoreCipher.encrypt("AIzaTestSecretKey123")
        val enc2 = ApiKeyKeystoreCipher.encrypt("AIzaTestSecretKey123")
        assertTrue(enc1.startsWith(ApiKeyKeystoreCipher.ENC_PREFIX))
        assertTrue(enc2.startsWith(ApiKeyKeystoreCipher.ENC_PREFIX))
        assertFalse(enc1 == enc2)
        assertEquals("AIzaTestSecretKey123", ApiKeyKeystoreCipher.decrypt(enc1))
        assertEquals("AIzaTestSecretKey123", ApiKeyKeystoreCipher.decrypt(enc2))
        assertEquals(
            "ws://192.168.1.42:8000/ws/chat",
            AstraAiClient.buildWebSocketUrl("http://192.168.1.42:8000/")
        )
        assertEquals(
            "wss://astra.trycloudflare.com/ws/chat",
            AstraAiClient.buildWebSocketUrl("https://astra.trycloudflare.com")
        )
    }

    @Test
    fun parseHealthAndStructuredChatResponseExtractCitationsBlocksAndActions() {
        val health = AstraAiClient.parseHealthJson(
            """{"status":"ok","ollama_reachable":true,"active_model":"qwen2.5:7b","memory_count":4}"""
        )
        assertTrue(health.reachable)
        assertTrue(health.ollamaReachable)
        assertEquals("qwen2.5:7b", health.activeModel)
        assertEquals(4, health.memoryCount)

        val aliasHealth = AstraAiClient.parseHealthJson(
            """{"ok":true,"status":"ok","ollama_ok":true,"model":"qwen2.5:7b"}"""
        )
        assertTrue(aliasHealth.reachable)
        assertTrue(aliasHealth.ollamaReachable)
        assertEquals("qwen2.5:7b", aliasHealth.activeModel)

        val badHealth = AstraAiClient.parseHealthJson("not json")
        assertFalse(badHealth.reachable)

        assertEquals("Timeout (45s)", AstraAiClient.formatShortFailureReason("SocketTimeoutException: timeout"))
        assertEquals("HTTP 422", AstraAiClient.formatShortFailureReason("HTTP 422 Unprocessable"))
        assertEquals("Connection refused", AstraAiClient.formatShortFailureReason("Failed to connect to /127.0.0.1:8000"))

        val chatRaw = """
            {
              "reply_markdown": "Hit 45g protein at dinner.",
              "citations": [
                {"title": "ISSN Protein Stand", "url": "https://jissn.biomedcentral.com/articles/protein"}
              ],
              "ui_blocks": [
                {"type": "macro_card", "title": "Remaining Today", "calories_current": 1600, "calories_target": 2300}
              ],
              "app_actions": [
                {"action_type": "log_water", "amount_ml": 500}
              ]
            }
        """.trimIndent()
        val parsed = AstraAiClient.parseChatResponseJson(chatRaw)
        assertNotNull(parsed)
        assertEquals("Hit 45g protein at dinner.", parsed!!.replyMarkdown)
        assertEquals(1, parsed.citations.size)
        assertEquals("jissn.biomedcentral.com", parsed.citations[0].domain)
        assertEquals(1, parsed.uiBlocksJson.size)
        assertEquals(1, parsed.appActionsJson.size)
    }

    @Test
    fun contextSnapshotBuilderProducesCompactJsonWithAllRealModules() {
        val today = LocalDate.of(2026, 12, 12).toEpochDay()
        val profile = UserProfileEntity(
            name = "Krishna",
            age = 24,
            gender = Gender.MALE,
            heightCm = 178.0,
            currentWeightKg = 76.0,
            targetWeightKg = 74.0,
            activityLevel = ActivityLevel.ACTIVE,
            goal = FitnessGoal.MAINTAIN
        )
        val targets = HealthCalculations.computePersonalizedTargets(
            weightKg = profile.currentWeightKg,
            heightCm = profile.heightCm,
            age = profile.age,
            gender = profile.gender,
            activityLevel = profile.activityLevel,
            goal = profile.goal
        )
        val dummyFood = FoodItemEntity(
            id = 1L,
            name = "Paneer Bowl",
            category = "Meal",
            servingLabel = "1 bowl",
            servingGrams = 300,
            calories = 520,
            proteinG = 38.0,
            carbsG = 42.0,
            fatG = 20.0
        )
        val state = AstraUiState(
            isLoading = false,
            profile = profile,
            targets = targets,
            selectedEpochDay = today,
            foodLogs = listOf(
                FoodLogEntity(
                    id = 1L,
                    dateEpochDay = today,
                    mealType = MealType.LUNCH,
                    foodItemId = dummyFood.id,
                    foodName = dummyFood.name,
                    servingLabel = "1 bowl",
                    servings = 1.0,
                    calories = 520,
                    proteinG = 38.0,
                    carbsG = 42.0,
                    fatG = 20.0
                )
            ),
            waterLogs = listOf(WaterLogEntity(id = 1L, dateEpochDay = today, amountMl = 1250, label = "Bottles")),
            workoutPlans = listOf(WorkoutPlanEntity(id = 1L, name = "Upper Push", subtitle = "Chest & Triceps", exerciseNamesCsv = "Bench Press")),
            workoutSessions = listOf(
                WorkoutSessionEntity(
                    id = 10L,
                    title = "Upper Push",
                    dateEpochDay = today - 1,
                    startedAt = 1000L,
                    completedAt = 4000L
                )
            ),
            allSets = listOf(
                WorkoutSetEntity(
                    id = 1L,
                    sessionId = 10L,
                    exerciseId = 10L,
                    exerciseName = "Bench Press",
                    muscleGroup = MuscleGroup.CHEST,
                    setNumber = 1,
                    weightKg = 85.0,
                    reps = 5,
                    isPersonalRecord = true
                )
            ),
            personalRecords = listOf(
                PersonalRecordEntity(
                    id = 1L,
                    exerciseId = 10L,
                    exerciseName = "Bench Press",
                    sessionId = 10L,
                    weightKg = 85.0,
                    reps = 5,
                    estimatedOneRmKg = 99.2,
                    volumeKg = 425.0,
                    prDetail = "85kg x 5",
                    achievedAt = 4000L
                )
            ),
            sleepLogs = listOf(SleepLogEntity(id = 1L, dateEpochDay = today, durationHours = 7.4, qualityRating = 4)),
            sleepSummary = SleepSummary(avgHoursLast7Days = 7.2, avgQualityLast7Days = 4.0, sleepDebtHours = 0.8, loggedNightsLast7Days = 5),
            moodLogs = listOf(MoodLogEntity(id = 1L, dateEpochDay = today, moodScore = 4, stressLevel = 2, energyLevel = 4)),
            readiness = DailyReadinessSummary(score = 81, hasAnyRealData = true),
            tasks = listOf(
                TaskEntity(id = 1L, title = "Prep dinner", dueEpochDay = today, priority = TaskPriority.HIGH, isCompleted = false)
            ),
            habitStats = listOf(
                HabitStats(
                    habit = HabitEntity(id = 1L, title = "Creatine 5g"),
                    completedToday = true,
                    forgivingStreakDays = 6,
                    resiliencePercent = 100,
                    missedYesterdayPreserved = false
                )
            )
        )

        val snapshot = AstraContextSnapshotBuilder.build(state, todayEpochDay = today)
        val wire = snapshot.toString()

        assertTrue(wire.length <= AstraContextSnapshotBuilder.MAX_SNAPSHOT_CHARS)
        assertEquals("Krishna", snapshot.getJSONObject("profile").getString("name"))
        assertEquals(520, snapshot.getJSONObject("nutrition_today").getInt("calories_logged"))
        assertEquals(1250, snapshot.getJSONObject("nutrition_today").getInt("water_ml"))
        assertEquals(81, snapshot.getJSONObject("wellness").getInt("readiness_score"))
        assertEquals(1, snapshot.getJSONObject("workouts_7d").getInt("completed_count_7d"))
        assertEquals(1, snapshot.getJSONObject("planner").getInt("pending_today_count"))
    }

    @Test
    fun actionExecutorParsesAllSixSupportedAppActionTypes() {
        val routine = AstraAiActionExecutor.parseAction(
            """{"action_type":"create_routine","name":"Push A","days":[1,4],"exercises":[{"name":"Incline Bench","sets":4,"reps":10,"rest_sec":90}]}"""
        ) as AstraProposedAction.CreateRoutine
        assertEquals("Push A", routine.name)
        assertEquals(setOf(1, 4), routine.days)
        assertEquals(4, routine.exercises.first().sets)

        val food = AstraAiActionExecutor.parseAction(
            """{"action_type":"log_food_entry","name":"Whey + Oats","calories":410,"protein":36,"carbs":44,"fats":9,"meal_type":"BREAKFAST"}"""
        ) as AstraProposedAction.LogFoodEntry
        assertEquals(410, food.calories)
        assertEquals(MealType.BREAKFAST, food.mealType)

        val water = AstraAiActionExecutor.parseAction("""{"action_type":"log_water","amount_ml":500}""")
            as AstraProposedAction.LogWater
        assertEquals(500, water.amountMl)

        val task = AstraAiActionExecutor.parseAction(
            """{"action_type":"add_planner_task","title":"Prep meals","due_date":"2026-12-13","priority":"HIGH"}"""
        ) as AstraProposedAction.AddPlannerTask
        assertEquals("Prep meals", task.title)
        assertEquals(TaskPriority.HIGH, task.priority)

        val habit = AstraAiActionExecutor.parseAction("""{"action_type":"add_habit","title":"Creatine 5g"}""")
            as AstraProposedAction.AddHabit
        assertEquals("Creatine 5g", habit.title)

        val macros = AstraAiActionExecutor.parseAction(
            """{"action_type":"update_macro_targets","calories":2300,"protein":165,"carbs":245,"fats":70}"""
        ) as AstraProposedAction.UpdateMacroTargets
        assertEquals(2300, macros.calories)
        assertEquals(165, macros.proteinG)
    }

    @Test
    fun visualBlockParserSupportsAllFourGenerativeBlockTypes() {
        val macroBlock = AiVisualBlockParser.parse(
            """{"type":"macro_card","title":"Remaining","calories_current":1400,"calories_target":2200,"protein_g":95,"protein_target_g":160,"carbs_g":150,"carbs_target_g":230,"fats_g":42,"fats_target_g":70}"""
        ) as AiVisualBlock.MacroCard
        assertEquals(1400, macroBlock.caloriesCurrent)
        assertEquals(160, macroBlock.proteinTargetG)

        val workoutBlock = AiVisualBlockParser.parse(
            """{"type":"workout_plan_card","routine_name":"Lower Strength","schedule_days":[2,5],"exercises":[{"name":"Barbell Squat","sets":4,"reps":"6-8","rest_sec":120}]}"""
        ) as AiVisualBlock.WorkoutPlanCard
        assertEquals("Lower Strength", workoutBlock.routineName)
        assertEquals(listOf(2, 5), workoutBlock.scheduleDays)
        assertEquals(1, workoutBlock.exercises.size)
        val routineJson = workoutBlock.toCreateRoutineActionJson()
        val parsedRoutine = AstraAiActionExecutor.parseAction(routineJson) as AstraProposedAction.CreateRoutine
        assertEquals(6, parsedRoutine.exercises.first().reps)

        val trendBlock = AiVisualBlockParser.parse(
            """{"type":"trend_chart_card","title":"7-Day Sleep","subtitle":"Target 8h","metric_value":"7.4h avg","points":[{"label":"M","value":7.2},{"label":"T","value":7.5},{"label":"W","value":7.1},{"label":"T","value":7.8}]}"""
        ) as AiVisualBlock.TrendChartCard
        assertEquals(4, trendBlock.points.size)
        assertEquals("7.4h avg", trendBlock.metricValue)

        val demoBlock = AiVisualBlockParser.parse(
            """{"type":"exercise_demo_card","exercise_name":"Incline Dumbbell Press","cue":"Drive elbows at 45 degrees"}"""
        ) as AiVisualBlock.ExerciseDemoCard
        assertEquals("Incline Dumbbell Press", demoBlock.exerciseName)
    }

    @Test
    fun dailyBriefingBuilderPrioritizesRecoveryProteinGapAndCleanEmptySlate() {
        val today = LocalDate.of(2026, 12, 12).toEpochDay()
        val emptyBrief = AstraDailyBriefingBuilder.build(AstraUiState(isLoading = false), todayEpochDay = today)
        assertEquals("Blank slate ready", emptyBrief.headline)

        val recoveryState = AstraUiState(
            isLoading = false,
            workoutSessions = listOf(
                WorkoutSessionEntity(
                    id = 5L,
                    title = "Heavy Legs",
                    dateEpochDay = today - 1,
                    startedAt = 1000L,
                    completedAt = 5000L
                )
            ),
            allSets = listOf(
                WorkoutSetEntity(
                    id = 1L,
                    sessionId = 5L,
                    exerciseId = 1L,
                    exerciseName = "Squat",
                    muscleGroup = MuscleGroup.LEGS,
                    setNumber = 1,
                    weightKg = 120.0,
                    reps = 10
                )
            ),
            sleepLogs = listOf(SleepLogEntity(id = 1L, dateEpochDay = today, durationHours = 5.5, qualityRating = 2))
        )
        val recoveryBrief = AstraDailyBriefingBuilder.build(recoveryState, todayEpochDay = today)
        assertEquals("Prioritize recovery today", recoveryBrief.headline)
        assertTrue(recoveryBrief.suggestedPrompt.contains("5.5h sleep"))
    }
}
