package com.astra.app

import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.SeedData
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.model.MealType
import com.astra.app.data.model.NutrientFlags
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.RecipeIngredientDraft
import com.astra.app.data.remote.NutritionMappers
import com.astra.app.data.remote.OffNutriments
import com.astra.app.data.remote.OffProduct
import com.astra.app.data.remote.UsdaFood
import com.astra.app.data.remote.UsdaNutrient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class NutritionPhase06Test {

    @Test
    fun nutritionFixtureMatchesExactKcalNetMacrosAndPercentages() {
        val dec3 = LocalDate.of(2026, 12, 3).toEpochDay()
        val bowlItem = FoodItemEntity(
            id = 1L,
            name = "Fixture bowl",
            category = "Test",
            servingLabel = "1 bowl",
            servingGrams = 200,
            calories = 170,
            proteinG = 8.0,
            carbsG = 21.0,
            fatG = 6.0,
            isVerified = false
        )
        val juiceItem = FoodItemEntity(
            id = 2L,
            name = "Fixture juice",
            category = "Test",
            servingLabel = "1 glass",
            servingGrams = 250,
            calories = 100,
            proteinG = 0.0,
            carbsG = 25.0,
            fatG = 0.0,
            isVerified = false
        )

        val bowlScaled = NutritionCalculations.scaleFoodItem(bowlItem, 2.0)
        val juiceScaled = NutritionCalculations.scaleFoodItem(juiceItem, 1.0)

        val logs = listOf(
            FoodLogEntity(
                dateEpochDay = dec3,
                mealType = MealType.LUNCH,
                foodItemId = bowlItem.id,
                foodName = bowlItem.name,
                servingLabel = bowlItem.servingLabel,
                servings = 2.0,
                calories = bowlScaled.calories,
                proteinG = bowlScaled.proteinG,
                carbsG = bowlScaled.carbsG,
                fatG = bowlScaled.fatG
            ),
            FoodLogEntity(
                dateEpochDay = dec3,
                mealType = MealType.SNACK,
                foodItemId = juiceItem.id,
                foodName = juiceItem.name,
                servingLabel = juiceItem.servingLabel,
                servings = 1.0,
                calories = juiceScaled.calories,
                proteinG = juiceScaled.proteinG,
                carbsG = juiceScaled.carbsG,
                fatG = juiceScaled.fatG
            )
        )
        val exercise = listOf(
            ExerciseEnergyEntity(
                dateEpochDay = dec3,
                title = "Cardio",
                caloriesBurned = 100
            )
        )

        val totals = NutritionCalculations.computeDailyTotals(
            foodLogs = logs,
            exerciseLogs = exercise,
            goalKcal = 2000
        )

        assertEquals(440, totals.intakeKcal)
        assertEquals(1560, totals.remainingKcal)
        assertEquals(340, totals.netKcal)
        assertEquals(16.0, totals.proteinG, 0.01)
        assertEquals(67.0, totals.carbsG, 0.01)
        assertEquals(12.0, totals.fatG, 0.01)
        assertEquals(60.91, totals.macroEnergyCarbsPct, 0.01)
        assertEquals(24.55, totals.macroEnergyFatPct, 0.01)
        assertEquals(14.55, totals.macroEnergyProteinPct, 0.01)

        // Changing portion size scales stored snapshot cleanly without re-reading catalog
        val doubledJuice = NutritionCalculations.scaleFoodLogPortion(logs[1], 2.5)
        assertEquals(250, doubledJuice.calories)
        assertEquals(62.5, doubledJuice.carbsG, 0.01)
    }

    @Test
    fun twoServingRecipeDividesIngredientsOnceAndPreservesFlags() {
        val ingredients = listOf(
            RecipeIngredientDraft(
                name = "Rice",
                servingLabel = "1 cup",
                servings = 2.0,
                baseCalories = 200,
                baseProteinG = 4.0,
                baseCarbsG = 44.0,
                baseFatG = 0.5,
                baseFiberG = 1.0,
                nutrientPresenceFlags = NutrientFlags.FIBER
            ),
            RecipeIngredientDraft(
                name = "Paneer",
                servingLabel = "100g",
                servings = 1.0,
                baseCalories = 260,
                baseProteinG = 18.0,
                baseCarbsG = 4.0,
                baseFatG = 20.0,
                baseSaturatedFatG = 12.0,
                nutrientPresenceFlags = NutrientFlags.SAT_FAT
            )
        )
        val perServing = NutritionCalculations.computeRecipePerServingTotals(ingredients, yieldServings = 2.0)
        // Total = 400 + 260 = 660 kcal -> 330/serving
        assertEquals(330, perServing.calories)
        assertEquals(13.0, perServing.proteinG, 0.01)
        assertEquals(46.0, perServing.carbsG, 0.01)
        assertEquals(10.5, perServing.fatG, 0.01)
        assertEquals(6.0, perServing.saturatedFatG ?: -1.0, 0.01)
        val parsedFlags = NutrientFlags.parse(perServing.nutrientPresenceFlags)
        assertTrue(NutrientFlags.FIBER in parsedFlags)
        assertTrue(NutrientFlags.SAT_FAT in parsedFlags)
        assertFalse(NutrientFlags.CHOLESTEROL in parsedFlags)
    }

    @Test
    fun offAndUsdaMappersMapConsistentPerServingVs100gAndMicronutrients() {
        val off = OffProduct(
            code = "890123",
            productName = "Protein Bar",
            servingQuantity = 50.0,
            servingSize = "1 bar (50g)",
            nutriments = OffNutriments(
                energyKcal100g = 400.0,
                energyKcalServing = 210.0,
                proteins100g = 40.0,
                proteinsServing = 20.0,
                carbs100g = 30.0,
                carbsServing = 15.0,
                fat100g = 10.0,
                fatServing = 5.0,
                satFatServing = 2.0
            )
        )
        val mappedOff = NutritionMappers.mapOffProductToFoodItem(off)!!
        assertEquals(210, mappedOff.calories)
        assertEquals(20.0, mappedOff.proteinG, 0.01)
        assertEquals(2.0, mappedOff.saturatedFatG ?: -1.0, 0.01)
        assertNull(mappedOff.cholesterolMg)
        assertTrue(mappedOff.isVerified)

        val usda = UsdaFood(
            fdcId = 999L,
            description = "Chicken Breast",
            foodNutrients = listOf(
                UsdaNutrient(1008, "Energy", "kcal", 165.0),
                UsdaNutrient(1003, "Protein", "g", 31.0),
                UsdaNutrient(1005, "Carbohydrate", "g", 0.0),
                UsdaNutrient(1004, "Total lipid", "g", 3.6),
                UsdaNutrient(1258, "Saturated fat", "g", 1.0),
                UsdaNutrient(1253, "Cholesterol", "mg", 85.0)
            )
        )
        val mappedUsda = NutritionMappers.mapUsdaFoodToFoodItem(usda)!!
        assertEquals(165, mappedUsda.calories)
        assertEquals(1.0, mappedUsda.saturatedFatG ?: -1.0, 0.01)
        assertEquals(85.0, mappedUsda.cholesterolMg ?: -1.0, 0.01)
        assertNull(mappedUsda.transFatG)
        assertTrue(mappedUsda.isVerified)
    }

    @Test
    fun offlineNlpDoesNotInventNutritionForUnknownFoodAndStreakCountsLocalDays() {
        val catalog = SeedData.initialFoodItems()
        val unknown = SmartCoachEngine.parseNaturalLanguageMealOffline("1 exotic dragonfruit salad", catalog)
        assertEquals(1, unknown.items.size)
        assertTrue(unknown.items[0].isUnmatched)
        assertEquals(0, unknown.items[0].calories)

        val today = LocalDate.of(2026, 12, 3)
        val logs = listOf(
            FoodLogEntity(dateEpochDay = today.toEpochDay(), mealType = MealType.LUNCH, foodName = "A", servingLabel = "1", servings = 1.0, calories = 100, proteinG = 5.0, carbsG = 10.0, fatG = 2.0),
            FoodLogEntity(dateEpochDay = today.minusDays(1).toEpochDay(), mealType = MealType.LUNCH, foodName = "B", servingLabel = "1", servings = 1.0, calories = 100, proteinG = 5.0, carbsG = 10.0, fatG = 2.0),
            FoodLogEntity(dateEpochDay = today.minusDays(3).toEpochDay(), mealType = MealType.LUNCH, foodName = "C", servingLabel = "1", servings = 1.0, calories = 100, proteinG = 5.0, carbsG = 10.0, fatG = 2.0)
        )
        assertEquals(2, NutritionCalculations.computeFoodLoggingStreak(logs, today))
    }
}
