package com.astra.app.data.model

import com.astra.app.data.local.entity.AuthoredRecipeWithIngredients
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.local.entity.SavedMealWithItems
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

enum class FoodPickerTab(val label: String) {
    ALL("All"),
    MY_MEALS("My Meals"),
    MY_RECIPES("My Recipes"),
    MY_FOODS("My Foods")
}

object NutrientFlags {
    const val FIBER = "FIB"
    const val SUGAR = "SUG"
    const val SODIUM = "NA"
    const val SAT_FAT = "SAT"
    const val POLY_FAT = "POLY"
    const val MONO_FAT = "MONO"
    const val TRANS_FAT = "TRANS"
    const val CHOLESTEROL = "CHOL"

    fun buildFlags(
        hasFiber: Boolean = false,
        hasSugar: Boolean = false,
        hasSodium: Boolean = false,
        hasSatFat: Boolean = false,
        hasPolyFat: Boolean = false,
        hasMonoFat: Boolean = false,
        hasTransFat: Boolean = false,
        hasCholesterol: Boolean = false
    ): String {
        val list = mutableListOf<String>()
        if (hasFiber) list += FIBER
        if (hasSugar) list += SUGAR
        if (hasSodium) list += SODIUM
        if (hasSatFat) list += SAT_FAT
        if (hasPolyFat) list += POLY_FAT
        if (hasMonoFat) list += MONO_FAT
        if (hasTransFat) list += TRANS_FAT
        if (hasCholesterol) list += CHOLESTEROL
        return list.joinToString(",")
    }

    fun parse(raw: String): Set<String> =
        raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun mergeAll(masks: List<String>): String =
        masks.flatMap { parse(it) }.distinct().joinToString(",")
}

data class RecipeIngredientDraft(
    val clientId: Long = System.nanoTime(),
    val foodItemId: Long? = null,
    val name: String,
    val servingLabel: String,
    val servings: Double = 1.0,
    val baseCalories: Int,
    val baseProteinG: Double,
    val baseCarbsG: Double,
    val baseFatG: Double,
    val baseFiberG: Double = 0.0,
    val baseSugarG: Double = 0.0,
    val baseSodiumMg: Int = 0,
    val baseSaturatedFatG: Double? = null,
    val basePolyFatG: Double? = null,
    val baseMonoFatG: Double? = null,
    val baseTransFatG: Double? = null,
    val baseCholesterolMg: Double? = null,
    val nutrientPresenceFlags: String = ""
)

data class AuthoredRecipeDraft(
    val editingRecipeId: Long? = null,
    val existingCatalogFoodId: Long? = null,
    val name: String = "",
    val yieldServings: Double = 1.0,
    val servingLabel: String = "1 serving",
    val notes: String = "",
    val localPhotoPath: String = "",
    val ingredients: List<RecipeIngredientDraft> = emptyList(),
    // Fallback manual totals when user creates/edits legacy recipe without individual ingredients
    val manualPerServingCalories: Int? = null,
    val manualPerServingProteinG: Double? = null,
    val manualPerServingCarbsG: Double? = null,
    val manualPerServingFatG: Double? = null,
    val manualPerServingFiberG: Double = 0.0
)

data class SavedMealLineDraft(
    val clientId: Long = System.nanoTime(),
    val foodItemId: Long? = null,
    val foodName: String,
    val servingLabel: String,
    val servings: Double = 1.0,
    val baseCalories: Int,
    val baseProteinG: Double,
    val baseCarbsG: Double,
    val baseFatG: Double,
    val baseFiberG: Double = 0.0,
    val baseSugarG: Double = 0.0,
    val baseSodiumMg: Int = 0,
    val baseSaturatedFatG: Double? = null,
    val basePolyFatG: Double? = null,
    val baseMonoFatG: Double? = null,
    val baseTransFatG: Double? = null,
    val baseCholesterolMg: Double? = null,
    val nutrientPresenceFlags: String = "",
    val imageUrl: String = "",
    val localPhotoPath: String = ""
)

data class SavedMealDraft(
    val editingMealId: Long? = null,
    val name: String = "",
    val lines: List<SavedMealLineDraft> = emptyList()
)

data class CustomFoodDraft(
    val editingFoodId: Long? = null,
    val name: String = "",
    val category: String = "Custom Foods",
    val servingLabel: String = "1 serving",
    val servingGrams: Int = 100,
    val calories: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double? = null,
    val sugarG: Double? = null,
    val sodiumMg: Int? = null,
    val saturatedFatG: Double? = null,
    val polyFatG: Double? = null,
    val monoFatG: Double? = null,
    val transFatG: Double? = null,
    val cholesterolMg: Double? = null,
    val localPhotoPath: String = ""
)

data class DiscoverRecipeItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val yieldServings: Double,
    val servingLabel: String,
    val notes: String,
    val ingredients: List<RecipeIngredientDraft>
)

data class ScaledNutrientSnapshot(
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val sugarG: Double,
    val sodiumMg: Int,
    val saturatedFatG: Double?,
    val polyFatG: Double?,
    val monoFatG: Double?,
    val transFatG: Double?,
    val cholesterolMg: Double?,
    val nutrientPresenceFlags: String
)

data class DailyNutritionTotals(
    val intakeKcal: Int,
    val exerciseKcal: Int,
    val netKcal: Int,
    val goalKcal: Int,
    val remainingKcal: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val macroEnergyCarbsPct: Double,
    val macroEnergyFatPct: Double,
    val macroEnergyProteinPct: Double
)

sealed interface OnlineSearchOutcome {
    data class Success(val items: List<FoodItemEntity>) : OnlineSearchOutcome
    data class Error(val message: String) : OnlineSearchOutcome
}

sealed interface BarcodeLookupOutcome {
    data class Found(val item: FoodItemEntity) : BarcodeLookupOutcome
    data class NotFound(val barcode: String) : BarcodeLookupOutcome
    data class Error(val barcode: String, val message: String) : BarcodeLookupOutcome
}

object NutritionCalculations {

    private fun round1(v: Double): Double = ((v * 10.0).roundToInt() / 10.0)
    private fun round2(v: Double): Double = ((v * 100.0).roundToInt() / 100.0)

    fun scaleFoodItem(item: FoodItemEntity, servings: Double): ScaledNutrientSnapshot {
        val s = servings.coerceAtLeast(0.05)
        return ScaledNutrientSnapshot(
            calories = (item.calories * s).roundToInt(),
            proteinG = round1(item.proteinG * s),
            carbsG = round1(item.carbsG * s),
            fatG = round1(item.fatG * s),
            fiberG = round1(item.fiberG * s),
            sugarG = round1(item.sugarG * s),
            sodiumMg = (item.sodiumMg * s).roundToInt(),
            saturatedFatG = item.saturatedFatG?.let { round1(it * s) },
            polyFatG = item.polyFatG?.let { round1(it * s) },
            monoFatG = item.monoFatG?.let { round1(it * s) },
            transFatG = item.transFatG?.let { round1(it * s) },
            cholesterolMg = item.cholesterolMg?.let { round1(it * s) },
            nutrientPresenceFlags = item.nutrientPresenceFlags
        )
    }

    fun scaleFoodLogPortion(log: FoodLogEntity, newServings: Double): FoodLogEntity {
        val safeOld = log.servings.coerceAtLeast(0.05)
        val safeNew = newServings.coerceAtLeast(0.05)
        val ratio = safeNew / safeOld
        return log.copy(
            servings = round2(safeNew),
            calories = (log.calories * ratio).roundToInt(),
            proteinG = round1(log.proteinG * ratio),
            carbsG = round1(log.carbsG * ratio),
            fatG = round1(log.fatG * ratio),
            fiberG = round1(log.fiberG * ratio),
            sugarG = round1(log.sugarG * ratio),
            sodiumMg = (log.sodiumMg * ratio).roundToInt(),
            saturatedFatG = log.saturatedFatG?.let { round1(it * ratio) },
            polyFatG = log.polyFatG?.let { round1(it * ratio) },
            monoFatG = log.monoFatG?.let { round1(it * ratio) },
            transFatG = log.transFatG?.let { round1(it * ratio) },
            cholesterolMg = log.cholesterolMg?.let { round1(it * ratio) }
        )
    }

    fun computeRecipePerServingTotals(
        ingredients: List<RecipeIngredientDraft>,
        yieldServings: Double
    ): ScaledNutrientSnapshot {
        val safeYield = yieldServings.coerceAtLeast(0.1)
        val sumKcal = ingredients.sumOf { it.baseCalories * it.servings }
        val sumP = ingredients.sumOf { it.baseProteinG * it.servings }
        val sumC = ingredients.sumOf { it.baseCarbsG * it.servings }
        val sumF = ingredients.sumOf { it.baseFatG * it.servings }
        val sumFib = ingredients.sumOf { it.baseFiberG * it.servings }
        val sumSug = ingredients.sumOf { it.baseSugarG * it.servings }
        val sumNa = ingredients.sumOf { it.baseSodiumMg * it.servings }

        fun avgNullable(extract: (RecipeIngredientDraft) -> Double?): Double? {
            val present = ingredients.mapNotNull { ing -> extract(ing)?.let { it * ing.servings } }
            return if (present.isEmpty()) null else round1(present.sum() / safeYield)
        }

        return ScaledNutrientSnapshot(
            calories = (sumKcal / safeYield).roundToInt().coerceAtLeast(0),
            proteinG = round1(sumP / safeYield).coerceAtLeast(0.0),
            carbsG = round1(sumC / safeYield).coerceAtLeast(0.0),
            fatG = round1(sumF / safeYield).coerceAtLeast(0.0),
            fiberG = round1(sumFib / safeYield).coerceAtLeast(0.0),
            sugarG = round1(sumSug / safeYield).coerceAtLeast(0.0),
            sodiumMg = (sumNa / safeYield).roundToInt().coerceAtLeast(0),
            saturatedFatG = avgNullable { it.baseSaturatedFatG },
            polyFatG = avgNullable { it.basePolyFatG },
            monoFatG = avgNullable { it.baseMonoFatG },
            transFatG = avgNullable { it.baseTransFatG },
            cholesterolMg = avgNullable { it.baseCholesterolMg },
            nutrientPresenceFlags = NutrientFlags.mergeAll(ingredients.map { it.nutrientPresenceFlags })
        )
    }

    fun computeDailyTotals(
        foodLogs: List<FoodLogEntity>,
        exerciseLogs: List<ExerciseEnergyEntity>,
        goalKcal: Int
    ): DailyNutritionTotals {
        val intake = foodLogs.sumOf { it.calories }
        val ex = exerciseLogs.sumOf { it.caloriesBurned }
        val net = intake - ex
        val rem = goalKcal - intake
        val p = round1(foodLogs.sumOf { it.proteinG })
        val c = round1(foodLogs.sumOf { it.carbsG })
        val f = round1(foodLogs.sumOf { it.fatG })
        val denom = (4.0 * c) + (4.0 * p) + (9.0 * f)
        val cPct = if (denom > 0.0) round2(((4.0 * c) / denom) * 100.0) else 0.0
        val fPct = if (denom > 0.0) round2(((9.0 * f) / denom) * 100.0) else 0.0
        val pPct = if (denom > 0.0) round2(((4.0 * p) / denom) * 100.0) else 0.0
        return DailyNutritionTotals(
            intakeKcal = intake,
            exerciseKcal = ex,
            netKcal = net,
            goalKcal = goalKcal,
            remainingKcal = rem,
            proteinG = p,
            carbsG = c,
            fatG = f,
            macroEnergyCarbsPct = cPct,
            macroEnergyFatPct = fPct,
            macroEnergyProteinPct = pPct
        )
    }

    fun computeFoodLoggingStreak(
        allLogs: List<FoodLogEntity>,
        today: LocalDate = LocalDate.now()
    ): Int {
        val loggedDays = allLogs.map { it.dateEpochDay }.toHashSet()
        if (loggedDays.isEmpty()) return 0
        var cursor = if (today.toEpochDay() in loggedDays) {
            today.toEpochDay()
        } else {
            today.minusDays(1).toEpochDay()
        }
        var count = 0
        while (cursor in loggedDays) {
            count++
            cursor--
        }
        return count
    }

    fun effectiveGoalForDay(
        epochDay: Long,
        goalHistory: List<NutritionGoalHistoryEntity>,
        fallbackTargets: PersonalizedTargets?
    ): Pair<Int, Boolean> {
        val match = goalHistory
            .filter { it.effectiveEpochDay <= epochDay }
            .maxByOrNull { it.effectiveEpochDay }
        return if (match != null) {
            match.calorieTarget to (match.isEstimate != 0)
        } else {
            (fallbackTargets?.calorieTarget ?: 2000) to true
        }
    }

    fun fromSavedMealToDraft(saved: SavedMealWithItems): SavedMealDraft = SavedMealDraft(
        editingMealId = saved.meal.id,
        name = saved.meal.name,
        lines = saved.items.sortedBy { it.position }.map { line ->
            SavedMealLineDraft(
                clientId = line.id,
                foodItemId = line.foodItemId,
                foodName = line.foodName,
                servingLabel = line.servingLabel,
                servings = line.servings,
                baseCalories = line.baseCalories,
                baseProteinG = line.baseProteinG,
                baseCarbsG = line.baseCarbsG,
                baseFatG = line.baseFatG,
                baseFiberG = line.baseFiberG,
                baseSugarG = line.baseSugarG,
                baseSodiumMg = line.baseSodiumMg,
                baseSaturatedFatG = line.baseSaturatedFatG,
                basePolyFatG = line.basePolyFatG,
                baseMonoFatG = line.baseMonoFatG,
                baseTransFatG = line.baseTransFatG,
                baseCholesterolMg = line.baseCholesterolMg,
                nutrientPresenceFlags = line.nutrientPresenceFlags,
                imageUrl = line.imageUrl,
                localPhotoPath = line.localPhotoPath
            )
        }
    )

    fun fromAuthoredRecipeToDraft(
        recipeWithIngredients: AuthoredRecipeWithIngredients,
        catalogFood: FoodItemEntity?
    ): AuthoredRecipeDraft = AuthoredRecipeDraft(
        editingRecipeId = recipeWithIngredients.recipe.id,
        existingCatalogFoodId = recipeWithIngredients.recipe.catalogFoodId,
        name = recipeWithIngredients.recipe.name,
        yieldServings = recipeWithIngredients.recipe.yieldServings,
        servingLabel = recipeWithIngredients.recipe.servingLabel,
        notes = recipeWithIngredients.recipe.notes,
        localPhotoPath = recipeWithIngredients.recipe.localPhotoPath,
        ingredients = recipeWithIngredients.ingredients.sortedBy { it.position }.map { ing ->
            RecipeIngredientDraft(
                clientId = ing.id,
                foodItemId = ing.foodItemId,
                name = ing.ingredientName,
                servingLabel = ing.servingLabel,
                servings = ing.servings,
                baseCalories = ing.baseCalories,
                baseProteinG = ing.baseProteinG,
                baseCarbsG = ing.baseCarbsG,
                baseFatG = ing.baseFatG,
                baseFiberG = ing.baseFiberG,
                baseSugarG = ing.baseSugarG,
                baseSodiumMg = ing.baseSodiumMg,
                baseSaturatedFatG = ing.baseSaturatedFatG,
                basePolyFatG = ing.basePolyFatG,
                baseMonoFatG = ing.baseMonoFatG,
                baseTransFatG = ing.baseTransFatG,
                baseCholesterolMg = ing.baseCholesterolMg,
                nutrientPresenceFlags = ing.nutrientPresenceFlags
            )
        },
        manualPerServingCalories = catalogFood?.calories,
        manualPerServingProteinG = catalogFood?.proteinG,
        manualPerServingCarbsG = catalogFood?.carbsG,
        manualPerServingFatG = catalogFood?.fatG,
        manualPerServingFiberG = catalogFood?.fiberG ?: 0.0
    )

    fun isSameScaledDouble(a: Double, b: Double): Boolean = abs(a - b) < 0.001
}

object RecipeDiscoveryCatalog {
    fun recipes(): List<DiscoverRecipeItem> = listOf(
        DiscoverRecipeItem(
            id = "disc_paneer_bowl",
            name = "Paneer Tikka Quinoa Bowl",
            subtitle = "High-protein vegetarian bowl",
            yieldServings = 2.0,
            servingLabel = "1 bowl (280g)",
            notes = "Grill spiced paneer cubes over cooked quinoa with sautéed bell peppers and mint yogurt.",
            ingredients = listOf(
                RecipeIngredientDraft(
                    name = "Paneer (Homemade)",
                    servingLabel = "100g cube",
                    servings = 2.0,
                    baseCalories = 265,
                    baseProteinG = 18.3,
                    baseCarbsG = 3.6,
                    baseFatG = 20.8,
                    baseFiberG = 0.0,
                    baseSugarG = 2.0,
                    baseSodiumMg = 25,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                ),
                RecipeIngredientDraft(
                    name = "Cooked Quinoa",
                    servingLabel = "1 cup (185g)",
                    servings = 2.0,
                    baseCalories = 222,
                    baseProteinG = 8.1,
                    baseCarbsG = 39.4,
                    baseFatG = 3.6,
                    baseFiberG = 5.2,
                    baseSugarG = 1.6,
                    baseSodiumMg = 13,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                )
            )
        ),
        DiscoverRecipeItem(
            id = "disc_moong_chilla",
            name = "Masala Oats & Moong Chilla",
            subtitle = "Crisp Indian high-fiber breakfast",
            yieldServings = 2.0,
            servingLabel = "2 chillas",
            notes = "Soak yellow moong dal, blend with ginger & rolled oats, pan-sear on non-stick tawa.",
            ingredients = listOf(
                RecipeIngredientDraft(
                    name = "Moong Dal (Yellow)",
                    servingLabel = "1 katori",
                    servings = 2.0,
                    baseCalories = 148,
                    baseProteinG = 9.2,
                    baseCarbsG = 20.0,
                    baseFatG = 3.2,
                    baseFiberG = 4.5,
                    baseSugarG = 1.0,
                    baseSodiumMg = 290,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                ),
                RecipeIngredientDraft(
                    name = "Rolled Oats",
                    servingLabel = "40g dry",
                    servings = 2.0,
                    baseCalories = 152,
                    baseProteinG = 5.4,
                    baseCarbsG = 27.0,
                    baseFatG = 2.6,
                    baseFiberG = 4.0,
                    baseSugarG = 0.5,
                    baseSodiumMg = 2,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                )
            )
        ),
        DiscoverRecipeItem(
            id = "disc_parfait",
            name = "Greek Yogurt Berry Chia Parfait",
            subtitle = "Quick 5-minute macro dessert or snack",
            yieldServings = 1.0,
            servingLabel = "1 glass jar",
            notes = "Layer strained yogurt, mixed berries, chia seeds, and roasted almonds.",
            ingredients = listOf(
                RecipeIngredientDraft(
                    name = "Greek Yogurt (Plain)",
                    servingLabel = "150g cup",
                    servings = 1.0,
                    baseCalories = 130,
                    baseProteinG = 15.0,
                    baseCarbsG = 6.0,
                    baseFatG = 4.5,
                    baseFiberG = 0.0,
                    baseSugarG = 5.0,
                    baseSodiumMg = 55,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                ),
                RecipeIngredientDraft(
                    name = "Mixed Berries & Chia",
                    servingLabel = "80g topping",
                    servings = 1.0,
                    baseCalories = 115,
                    baseProteinG = 3.2,
                    baseCarbsG = 14.5,
                    baseFatG = 4.8,
                    baseFiberG = 6.2,
                    baseSugarG = 6.0,
                    baseSodiumMg = 4,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                )
            )
        ),
        DiscoverRecipeItem(
            id = "disc_khichdi",
            name = "Palak Dal Khichdi Comfort Bowl",
            subtitle = "Gut-friendly balanced dinner",
            yieldServings = 2.0,
            servingLabel = "1 bowl (260g)",
            notes = "Pressure cook moong dal, rice, and spinach with cumin-garlic ghee tempering.",
            ingredients = listOf(
                RecipeIngredientDraft(
                    name = "Toor Dal Tadka",
                    servingLabel = "1 katori",
                    servings = 2.0,
                    baseCalories = 168,
                    baseProteinG = 8.4,
                    baseCarbsG = 22.5,
                    baseFatG = 4.6,
                    baseFiberG = 5.1,
                    baseSugarG = 1.2,
                    baseSodiumMg = 320,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                ),
                RecipeIngredientDraft(
                    name = "Steamed Basmati Rice",
                    servingLabel = "1 katori",
                    servings = 1.5,
                    baseCalories = 195,
                    baseProteinG = 4.0,
                    baseCarbsG = 42.5,
                    baseFatG = 0.4,
                    baseFiberG = 0.7,
                    baseSugarG = 0.1,
                    baseSodiumMg = 5,
                    nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = true, hasSugar = true, hasSodium = true)
                )
            )
        )
    )
}
