package com.astra.app

import com.astra.app.data.ai.GeminiApiClient
import com.astra.app.data.ai.GeminiResult
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.SleepSummary
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.remote.NutritionApiClients
import com.astra.app.data.remote.NutritionMappers
import com.astra.app.data.remote.OffProductResponse
import com.astra.app.data.remote.UsdaSearchResponse
import com.astra.app.ui.AstraUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionApiAndCoachPhase05Test {

    @Test
    fun openFoodFactsBarcodeJson_parsesEnergyProteinCarbsFatAndServingCleanly() {
        val raw = """
            {
              "status": 1,
              "code": "3017620422003",
              "product": {
                "code": "3017620422003",
                "product_name": "Nutella",
                "brands": "Ferrero",
                "serving_size": "15 g",
                "serving_quantity": 15.0,
                "nutriments": {
                  "energy-kcal_100g": 539.0,
                  "proteins_100g": 6.3,
                  "carbohydrates_100g": 57.5,
                  "fat_100g": 30.9,
                  "sugars_100g": 56.3,
                  "saturated-fat_100g": 10.6
                }
              }
            }
        """.trimIndent()
        val parsed = NutritionApiClients.json.decodeFromString<OffProductResponse>(raw)
        val food = NutritionMappers.mapOffProductToFoodItem(parsed.product!!, "3017620422003")
        assertNotNull(food)
        assertEquals("Ferrero Nutella", food!!.name)
        assertEquals(81, food.calories) // 539 * 0.15 = 80.85 -> 81
        assertEquals(0.9, food.proteinG, 0.15)
        assertEquals(8.6, food.carbsG, 0.15)
        assertEquals(4.6, food.fatG, 0.15)
        assertEquals("OPEN_FOOD_FACTS", food.source)
        assertEquals("3017620422003", food.barcode)
    }

    @Test
    fun usdaSearchJson_mapsNutrientsAndHttpsEndpoints() {
        val raw = """
            {
              "foods": [
                {
                  "fdcId": 171077,
                  "description": "Chicken breast roasted",
                  "foodCategory": "Poultry Products",
                  "foodNutrients": [
                    {"nutrientId": 1008, "nutrientName": "Energy", "unitName": "KCAL", "value": 165.0},
                    {"nutrientId": 1003, "nutrientName": "Protein", "unitName": "G", "value": 31.0},
                    {"nutrientId": 1005, "nutrientName": "Carbohydrate", "unitName": "G", "value": 0.0},
                    {"nutrientId": 1004, "nutrientName": "Total lipid (fat)", "unitName": "G", "value": 3.6}
                  ]
                }
              ]
            }
        """.trimIndent()
        val resp = NutritionApiClients.json.decodeFromString<UsdaSearchResponse>(raw)
        val food = NutritionMappers.mapUsdaFoodToFoodItem(resp.foods.first())!!
        assertEquals("Chicken breast roasted", food.name)
        assertEquals(165, food.calories)
        assertEquals(31.0, food.proteinG, 0.01)
        assertEquals(3.6, food.fatG, 0.01)
        assertEquals("USDA", food.source)
    }

    @Test
    fun coachContext_containsMacrosWorkoutVolumePrsSleepAndPendingTasks() {
        val profile = UserProfileEntity(
            name = "Krishna",
            age = 25,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 70.0,
            targetWeightKg = 68.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )
        val targets = HealthCalculations.computePersonalizedTargets(
            70.0, 175.0, 25, Gender.MALE, ActivityLevel.MODERATE, FitnessGoal.MAINTAIN
        )
        val state = AstraUiState(
            isLoading = false,
            profile = profile,
            targets = targets,
            foodLogs = listOf(
                FoodLogEntity(
                    id = 1L,
                    dateEpochDay = 20790L,
                    mealType = MealType.LUNCH,
                    foodName = "Paneer Bowl",
                    servingLabel = "1 bowl",
                    servings = 1.0,
                    calories = 520,
                    proteinG = 32.0,
                    carbsG = 48.0,
                    fatG = 20.0
                )
            ),
            workoutSessions = listOf(
                WorkoutSessionEntity(id = 1L, dateEpochDay = 20790L, title = "Push Day", startedAt = 1000L, completedAt = 5000L)
            ),
            allSets = listOf(
                WorkoutSetEntity(
                    id = 1L,
                    sessionId = 1L,
                    exerciseId = 10L,
                    exerciseName = "Barbell Bench Press",
                    muscleGroup = MuscleGroup.CHEST,
                    setNumber = 1,
                    reps = 8,
                    weightKg = 62.5,
                    isPersonalRecord = true,
                    prDetail = "+2.5 kg"
                )
            ),
            sleepLogs = listOf(SleepLogEntity(id = 1L, dateEpochDay = 20790L, durationHours = 7.5, qualityRating = 4)),
            sleepSummary = SleepSummary(avgHoursLast7Days = 7.5, avgQualityLast7Days = 4.0, sleepDebtHours = 0.5, loggedNightsLast7Days = 1),
            tasks = listOf(TaskEntity(id = 1L, title = "Prep high-protein dinner", priority = TaskPriority.HIGH, isCompleted = false))
        )

        val ctx = SmartCoachEngine.buildCoachContext(state)
        assertTrue(ctx.contains("520/"))
        assertTrue(ctx.contains("Protein 32.0/"))
        assertTrue(ctx.contains("Carbs 48.0/"))
        assertTrue(ctx.contains("Fat 20.0/"))
        assertTrue(ctx.contains("Total Volume: 500 kg"))
        assertTrue(ctx.contains("PRs: 1 (Barbell Bench Press)"))
        assertTrue(ctx.contains("Sleep: Latest 7.5h"))
        assertTrue(ctx.contains("Pending Tasks (1): Prep high-protein dinner"))
    }

    @Test
    fun coachEngine_blankSlateNeverCitesDummyTargetsOrSolidSleep() {
        val blankState = AstraUiState(isLoading = false)
        val ctx = SmartCoachEngine.buildCoachContext(blankState)
        assertTrue(ctx.contains("Profile not configured yet"))
        assertTrue(ctx.contains("targets not configured yet"))
        assertTrue(ctx.contains("No sleep logs recorded yet"))
        assertTrue(!ctx.contains("/2000 kcal"))
        assertTrue(!ctx.contains("Sleep: Latest 0.0h"))

        val sleepReply = SmartCoachEngine.generateOfflineCoachReply("How is my sleep recovery?", blankState)
        assertTrue(sleepReply.contains("No sleep logs recorded yet"))
        assertTrue(!sleepReply.contains("Sleep recovery looks solid", ignoreCase = true))

        val proteinReply = SmartCoachEngine.generateOfflineCoachReply("What should I eat for protein?", blankState)
        assertTrue(proteinReply.contains("0 kcal"))
        assertTrue(proteinReply.contains("0.0g protein"))
    }

    @Test
    fun geminiClient_missingKeyReturnsClearSetupError() = runBlocking {
        val result = GeminiApiClient.generateText(
            apiKey = "   ",
            systemInstruction = "Coach",
            userPrompt = "Hello"
        )
        assertTrue(result is GeminiResult.Error)
        assertTrue((result as GeminiResult.Error).message.contains("No Gemini API key"))
    }
}
