package com.astra.app

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.model.AuthoredRecipeDraft
import com.astra.app.data.model.CustomFoodDraft
import com.astra.app.data.model.MealType
import com.astra.app.data.model.RecipeIngredientDraft
import com.astra.app.data.model.SavedMealDraft
import com.astra.app.data.model.SavedMealLineDraft
import com.astra.app.data.repository.AstraRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class Migration7To8AndNutritionTest {

    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AstraDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migration7To8PreservesFoodsLogsAndMapsLegacyCustomRecipes() {
        val dbName = "migration_7_to_8_test.db"
        val dec1 = LocalDate.of(2026, 12, 1).toEpochDay()

        migrationHelper.createDatabase(dbName, 7).apply {
            execSQL(
                """
                INSERT INTO food_items (id, name, category, servingLabel, servingGrams, calories, proteinG, carbsG, fatG, fiberG, sugarG, sodiumMg, isIndianFood, isCustomRecipe, ingredientsNote, barcode, source, imageUrl, localPhotoPath)
                VALUES
                    (1, 'Seed Roti', 'Breads', '1 roti', 35, 104, 3.1, 21.0, 0.8, 2.8, 0.4, 95, 1, 0, '', '', 'SEED', '', ''),
                    (2, 'Legacy Mom Dal', 'Custom Recipes', '1 bowl', 150, 210, 10.0, 24.0, 6.0, 4.0, 1.0, 300, 1, 1, 'Dal + ghee', '', 'CUSTOM_RECIPE', '', '')
                """.trimIndent()
            )
            execSQL(
                """
                INSERT INTO food_logs (id, dateEpochDay, mealType, foodItemId, foodName, servingLabel, servings, calories, proteinG, carbsG, fatG, fiberG, sugarG, sodiumMg, imageUrl, localPhotoPath, loggedAt)
                VALUES
                    (10, $dec1, 'LUNCH', 1, 'Seed Roti', '1 roti', 2.0, 208, 6.2, 42.0, 1.6, 5.6, 0.8, 190, '', '', 1764500000000)
                """.trimIndent()
            )
            close()
        }

        val migrated = migrationHelper.runMigrationsAndValidate(
            dbName,
            8,
            true,
            AstraDatabase.MIGRATION_7_8
        )

        migrated.query("SELECT isVerified, nutrientPresenceFlags FROM food_items WHERE id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(1, c.getInt(0))
            assertEquals("FIB,SUG,NA", c.getString(1))
        }

        // Legacy custom recipe mapped into authored_recipes without inventing ingredients
        migrated.query("SELECT id, name, catalogFoodId, yieldServings FROM authored_recipes WHERE catalogFoodId = 2").use { c ->
            assertTrue(c.moveToFirst())
            val recId = c.getLong(0)
            assertEquals("Legacy Mom Dal", c.getString(1))
            assertEquals(1.0, c.getDouble(3), 0.01)
            migrated.query("SELECT COUNT(*) FROM recipe_ingredients WHERE recipeId = $recId").use { ic ->
                assertTrue(ic.moveToFirst())
                assertEquals(0, ic.getInt(0))
            }
        }

        // Old food_log row intact & empty presence flags (unknown micronutrients not faked as 0)
        migrated.query("SELECT dateEpochDay, calories, nutrientPresenceFlags FROM food_logs WHERE id = 10").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(dec1, c.getLong(0))
            assertEquals(208, c.getInt(1))
            assertEquals("", c.getString(2))
        }
    }

    @Test
    fun savedMealsRecipesCustomFoodsAndExerciseEnergyDeduplicateCleanly() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val db = Room.inMemoryDatabaseBuilder(ctx, AstraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AstraRepository(db)
            val day1 = LocalDate.of(2026, 12, 1).toEpochDay()
            val day2 = LocalDate.of(2026, 12, 3).toEpochDay()

            // Save a custom food (distinct from recipe) WITHOUT logging
            val cf = repo.saveCustomFood(
                CustomFoodDraft(
                    name = "Fixture Shake",
                    servingLabel = "1 bottle",
                    calories = 220,
                    proteinG = 25.0,
                    carbsG = 14.0,
                    fatG = 6.0
                )
            )
            assertTrue(cf.isCustomFood)
            assertFalse(cf.isCustomRecipe)
            assertEquals(0, db.nutritionDao().getAllFoodLogsOnce().size)

            // Save 2-serving authored recipe WITHOUT logging
            val recFood = repo.saveAuthoredRecipe(
                AuthoredRecipeDraft(
                    name = "Two-Serving Bowl",
                    yieldServings = 2.0,
                    servingLabel = "1 bowl",
                    ingredients = listOf(
                        RecipeIngredientDraft(
                            name = "Ing A",
                            servingLabel = "100g",
                            servings = 2.0,
                            baseCalories = 170,
                            baseProteinG = 8.0,
                            baseCarbsG = 21.0,
                            baseFatG = 6.0
                        )
                    )
                )
            )
            assertTrue(recFood.isCustomRecipe)
            assertFalse(recFood.isCustomFood)
            assertEquals(170, recFood.calories)
            assertEquals(0, db.nutritionDao().getAllFoodLogsOnce().size)

            // Save & log a Saved Meal atomically to day1 LUNCH, then copy to day2 DINNER
            val mealId = repo.saveSavedMeal(
                SavedMealDraft(
                    name = "Fixture Lunch Combo",
                    lines = listOf(
                        SavedMealLineDraft(
                            foodItemId = recFood.id,
                            foodName = recFood.name,
                            servingLabel = recFood.servingLabel,
                            servings = 2.0,
                            baseCalories = recFood.calories,
                            baseProteinG = recFood.proteinG,
                            baseCarbsG = recFood.carbsG,
                            baseFatG = recFood.fatG
                        )
                    )
                )
            )
            val savedMeal = db.nutritionDao().getAllSavedMealsWithItemsOnce().first { it.meal.id == mealId }
            val inserted = repo.logSavedMeal(savedMeal, day1, MealType.LUNCH, scaleFactor = 1.0)
            assertEquals(1, inserted)

            val day1Lunch = db.nutritionDao().getFoodLogsForDayAndMealOnce(day1, MealType.LUNCH)
            assertEquals(1, day1Lunch.size)
            assertEquals(340, day1Lunch.first().calories)

            val copied = repo.copyMealToDestination(day1, MealType.LUNCH, day2, MealType.DINNER)
            assertEquals(1, copied)
            val day2Dinner = db.nutritionDao().getFoodLogsForDayAndMealOnce(day2, MealType.DINNER)
            assertEquals(1, day2Dinner.size)
            assertEquals(340, day2Dinner.first().calories)

            // Exercise energy deduplicates by originKey
            val idA = repo.logExerciseEnergy(day2, "Workout A", 250, 45, originKey = "workout:42")
            val idB = repo.logExerciseEnergy(day2, "Workout A", 250, 45, originKey = "workout:42")
            assertEquals(idA, idB)
            assertEquals(1, db.nutritionDao().getAllExerciseEnergyOnce().size)

            // Phase 07: Weight + Photo persistence, update without duplication, GoalHistory, and Steps (missing vs 0 vs 3200)
            val jpegHeader = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10)
            val photoPath = com.astra.app.ui.components.AstraMediaHelper.saveWeightPhotoBytes(ctx, jpegHeader)!!
            val wId1 = repo.logWeight(58.5, day1, "Initial", photoPath = photoPath)
            val wId2 = repo.logWeight(59.0, day2, "Afternoon")
            assertTrue(wId1 > 0 && wId2 > 0)
            val allW = db.weightDao().getAllOnce()
            assertEquals(2, allW.size)
            val firstW = allW.first { it.id == wId1 }
            assertEquals(photoPath, firstW.photoPath)
            assertTrue(java.io.File(firstW.photoPath).exists())

            repo.updateWeight(firstW, 58.7, day1, "Edited", newPhotoPath = "", clearPhoto = false)
            assertEquals(2, db.weightDao().getAllOnce().size)
            assertEquals(58.7, db.weightDao().getAllOnce().first { it.id == wId1 }.weightKg, 0.01)
            assertEquals(photoPath, db.weightDao().getAllOnce().first { it.id == wId1 }.photoPath)

            repo.logManualSteps(day2, 3200)
            repo.logManualSteps(day1, 0)
            val steps = db.nutritionDao().getAllStepsOnce()
            assertEquals(2, steps.size)
            assertEquals(3200, steps.first { it.dateEpochDay == day2 }.steps)
            assertEquals(0, steps.first { it.dateEpochDay == day1 }.steps)
            repo.clearStepsForDay(day1)
            assertEquals(1, db.nutritionDao().getAllStepsOnce().size)

            repo.saveNutritionGoalHistory(
                NutritionGoalHistoryEntity(
                    effectiveEpochDay = day2,
                    calorieTarget = 2200,
                    proteinTargetG = 140,
                    carbsTargetG = 240,
                    fatTargetG = 73,
                    proteinPct = 25,
                    carbsPct = 45,
                    fatPct = 30
                )
            )
            assertEquals(2200, db.nutritionDao().getAllNutritionGoalHistoryOnce().first().calorieTarget)
        } finally {
            db.close()
        }
    }
}
