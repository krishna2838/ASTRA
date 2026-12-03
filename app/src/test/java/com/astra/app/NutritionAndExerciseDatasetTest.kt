package com.astra.app

import com.astra.app.data.local.ExerciseDatasetLoader
import com.astra.app.data.local.SeedData
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.remote.NutritionMappers
import com.astra.app.data.remote.OffNutriments
import com.astra.app.data.remote.OffProduct
import com.astra.app.data.remote.UsdaFood
import com.astra.app.data.remote.UsdaNutrient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class NutritionAndExerciseDatasetTest {

    @Test
    fun `open food facts mapper scales serving macros and preserves image and barcode`() {
        val product = OffProduct(
            code = "8901058851298",
            productName = "Masala Oats",
            brands = "Saffola",
            servingSize = "40g",
            servingQuantity = 40.0,
            imageFrontSmallUrl = "https://images.openfoodfacts.org/example.jpg",
            nutriments = OffNutriments(
                energyKcal100g = 380.0,
                proteins100g = 11.0,
                carbs100g = 65.0,
                fat100g = 7.0,
                fiber100g = 9.0,
                sodium100g = 0.8
            )
        )
        val item = NutritionMappers.mapOffProductToFoodItem(product)
        assertNotNull(item)
        assertEquals("Saffola Masala Oats", item!!.name)
        assertEquals(152, item.calories)
        assertEquals(4.4, item.proteinG, 0.01)
        assertEquals("OPEN_FOOD_FACTS", item.source)
        assertEquals("8901058851298", item.barcode)
        assertEquals("https://images.openfoodfacts.org/example.jpg", item.imageUrl)
    }

    @Test
    fun `usda mapper extracts standard nutrient ids into food item`() {
        val usda = UsdaFood(
            fdcId = 171077L,
            description = "CHICKEN BREAST, GRILLED",
            foodCategory = "Poultry Products",
            foodNutrients = listOf(
                UsdaNutrient(nutrientId = 1008, value = 165.0),
                UsdaNutrient(nutrientId = 1003, value = 31.0),
                UsdaNutrient(nutrientId = 1005, value = 0.0),
                UsdaNutrient(nutrientId = 1004, value = 3.6),
                UsdaNutrient(nutrientId = 1093, value = 74.0)
            )
        )
        val item = NutritionMappers.mapUsdaFoodToFoodItem(usda)
        assertNotNull(item)
        assertEquals(165, item!!.calories)
        assertEquals(31.0, item.proteinG, 0.01)
        assertEquals(74, item.sodiumMg)
        assertEquals("USDA", item.source)
        assertEquals("usda:171077", item.barcode)
    }

    @Test
    fun `bundled exercises json asset parses 800 plus exercises with demo urls`() {
        val assetFile = File("src/main/assets/exercises.json").takeIf { it.exists() }
            ?: File("app/src/main/assets/exercises.json")
        assertTrue("Expected assets/exercises.json to exist", assetFile.exists())

        val parsed = ExerciseDatasetLoader.parseJson(assetFile.readText())
        assertTrue("Expected 800+ exercises, got ${parsed.size}", parsed.size >= 800)
        assertTrue(parsed.any { it.muscleGroup == MuscleGroup.CHEST && it.gifUrl.isNotBlank() })
        assertTrue(parsed.any { it.name == "Barbell Bench Press" })
    }

    @Test
    fun `expanded indian food catalog contains 30 plus indian entries`() {
        val foods = SeedData.initialFoodItems()
        val indianCount = foods.count { it.isIndianFood }
        assertTrue("Expected 30+ Indian foods, got $indianCount", indianCount >= 30)
    }
}
