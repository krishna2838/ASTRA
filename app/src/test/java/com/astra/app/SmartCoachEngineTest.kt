package com.astra.app

import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.SeedData
import com.astra.app.data.model.MealType
import com.astra.app.ui.AstraUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SmartCoachEngineTest {

    private val catalog = SeedData.initialFoodItems()

    @Test
    fun `offline nlp parses indian meal with quantities and meal type`() {
        val parsed = SmartCoachEngine.parseNaturalLanguageMealOffline(
            input = "2 rotis and dal for lunch",
            catalog = catalog
        )
        assertEquals(MealType.LUNCH, parsed.mealType)
        assertEquals(2, parsed.items.size)
        assertTrue(parsed.items[0].name.contains("Roti", ignoreCase = true))
        assertEquals(208, parsed.items[0].calories)
        assertTrue(parsed.items[1].name.contains("Dal", ignoreCase = true))
    }

    @Test
    fun `smart meal suggestions prioritize high protein fits`() {
        val suggestions = SmartCoachEngine.suggestSmartMeals(
            remainingCalories = 350,
            remainingProteinG = 45.0,
            catalog = catalog
        )
        assertTrue(suggestions.isNotEmpty())
        assertTrue(suggestions.all { it.calories <= 470 })
        assertTrue(suggestions.first().proteinG >= 15.0)
    }

    @Test
    fun `gemini meal json parser strips markdown fences and parses items`() {
        val raw = """
            ```json
            {
              "mealType": "DINNER",
              "items": [
                {"name": "Paneer Bhurji", "servingLabel": "1 bowl", "servings": 1.0, "calories": 315, "proteinG": 18.5, "carbsG": 6.2, "fatG": 24.0}
              ]
            }
            ```
        """.trimIndent()
        val parsed = SmartCoachEngine.parseGeminiMealJson(raw, "paneer bhurji", catalog)
        assertNotNull(parsed)
        assertEquals(MealType.DINNER, parsed!!.mealType)
        assertEquals(1, parsed.items.size)
        assertEquals(315, parsed.items.first().calories)
    }

    @Test
    fun `photo estimate json parser extracts nutrition breakdown`() {
        val raw = """
            {"name":"Chicken Curry Plate","servingLabel":"1 plate","calories":520,"proteinG":34.0,"carbsG":48.0,"fatG":20.0,"confidenceNote":"Estimated"}
        """.trimIndent()
        val est = SmartCoachEngine.parsePhotoEstimateJson(raw)
        assertNotNull(est)
        assertEquals("Chicken Curry Plate", est!!.name)
        assertEquals(520, est.calories)
    }

    @Test
    fun `offline coach answers protein and sore leg workout queries`() {
        val state = AstraUiState(isLoading = false, foodCatalog = catalog)
        val foodReply = SmartCoachEngine.generateOfflineCoachReply("what should I eat for protein?", state)
        assertTrue(foodReply.contains("protein", ignoreCase = true))

        val workoutReply = SmartCoachEngine.generateOfflineCoachReply("20 min home workout sore from leg day", state)
        assertTrue(workoutReply.contains("Push-Ups", ignoreCase = true))
    }
}
