package com.astra.app.data.model

import com.astra.app.data.local.entity.AuthoredRecipeWithIngredients
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.local.entity.StepsLogEntity
import com.astra.app.data.local.entity.WeightLogEntity
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs
import kotlin.math.roundToInt

enum class ProgressSubTab(val label: String) {
    OVERVIEW("Overview"),
    CALORIES("Calories"),
    NUTRIENTS("Nutrients"),
    MACROS("Macros")
}

enum class CaloriesChartMode(val label: String) {
    TOTAL("Total"),
    NET("Net")
}

enum class ReportRangeOption(val label: String, val days: Int) {
    WEEK("Week View", 7),
    TWO_WEEKS("2 Weeks", 14),
    MONTH("Month View", 30),
    DAY("Day View", 1)
}

enum class MeasurementsMetric(val label: String, val unit: String) {
    WEIGHT("Weight", "kg"),
    STEPS("Steps", "steps")
}

enum class MeasurementsRange(val label: String, val days: Int?) {
    ONE_WEEK("1 Week", 7),
    ONE_MONTH("1 Month", 30),
    THREE_MONTHS("3 Months", 90),
    ALL("All", null)
}

enum class MacroFocus(val label: String) {
    CARBS("Carbohydrates"),
    FAT("Fat"),
    PROTEIN("Protein")
}

enum class NutrientCoverage {
    KNOWN,
    PARTIAL,
    UNKNOWN
}

data class EffectiveNutritionGoals(
    val calorieTarget: Int,
    val proteinTargetG: Int,
    val carbsTargetG: Int,
    val fatTargetG: Int,
    val proteinPct: Int,
    val carbsPct: Int,
    val fatPct: Int,
    val fiberTargetG: Double,
    val sugarTargetG: Double,
    val sodiumTargetMg: Int,
    val saturatedFatTargetG: Double,
    val cholesterolTargetMg: Double,
    val polyFatTargetG: Double? = null,
    val monoFatTargetG: Double? = null,
    val transFatTargetG: Double? = null,
    val isEstimate: Boolean = true
)

data class NutrientReportRow(
    val key: String,
    val label: String,
    val unit: String,
    val avgPerDay: Double?,
    val goalPerDay: Double?,
    val leftPerDay: Double?,
    val coverage: NutrientCoverage,
    val reportedLogsCount: Int,
    val totalLogsCount: Int
)

data class RankedFoodEntry(
    val foodName: String,
    val totalCalories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val entriesCount: Int
)

data class NutritionDaySummary(
    val epochDay: Long,
    val intakeKcal: Int,
    val exerciseKcal: Int,
    val netKcal: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val goalKcal: Int,
    val goalIsEstimate: Boolean,
    val loggedItemsCount: Int
)

data class NutritionPeriodReport(
    val startEpochDay: Long,
    val endEpochDay: Long,
    val dayCount: Int,
    val isPartialThroughToday: Boolean,
    val days: List<NutritionDaySummary>,
    val totalIntakeKcal: Int,
    val totalExerciseKcal: Int,
    val totalNetKcal: Int,
    val avgIntakeKcal: Double,
    val avgNetKcal: Double,
    val summedGoalKcal: Int,
    val avgGoalKcal: Double,
    val totalUnderGoalKcal: Int,
    val netUnderGoalKcal: Int,
    val hasEstimateGoalDays: Boolean,
    val avgProteinG: Double,
    val avgCarbsG: Double,
    val avgFatG: Double,
    val totalProteinG: Double,
    val totalCarbsG: Double,
    val totalFatG: Double,
    val macroCarbsPct: Double,
    val macroFatPct: Double,
    val macroProteinPct: Double,
    val goalCarbsPct: Int,
    val goalFatPct: Int,
    val goalProteinPct: Int,
    val nutrientRows: List<NutrientReportRow>,
    val rankedFoodsByKcal: List<RankedFoodEntry>,
    val rankedFoodsByCarbs: List<RankedFoodEntry>,
    val rankedFoodsByProtein: List<RankedFoodEntry>,
    val rankedFoodsByFat: List<RankedFoodEntry>
)

data class WeightSummary(
    val startKg: Double?,
    val startEpochDay: Long?,
    val currentKg: Double?,
    val currentEpochDay: Long?,
    val changeKg: Double?,
    val observedCount: Int
)

data class StepDayStatus(
    val epochDay: Long,
    val steps: Int?,
    val source: String?
) {
    val isMissing: Boolean get() = steps == null
}

enum class FoodPickerTab(val label: String) {
    ALL("All"),
    MY_MEALS("Favorites"),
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

    /** Returns the Sunday-through-Saturday 7-day range containing [anchorEpochDay]. */
    fun weekWindowContaining(anchorEpochDay: Long): Pair<Long, Long> {
        val date = LocalDate.ofEpochDay(anchorEpochDay)
        val sunday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        val saturday = sunday.plusDays(6)
        return sunday.toEpochDay() to saturday.toEpochDay()
    }

    /** Returns the effective macro, calorie and micronutrient targets for [epochDay]. */
    fun effectiveGoalsForDay(
        epochDay: Long,
        goalHistory: List<NutritionGoalHistoryEntity>,
        fallbackTargets: PersonalizedTargets?
    ): EffectiveNutritionGoals {
        val match = goalHistory
            .filter { it.effectiveEpochDay <= epochDay }
            .maxByOrNull { it.effectiveEpochDay }
        if (match != null) {
            return EffectiveNutritionGoals(
                calorieTarget = match.calorieTarget,
                proteinTargetG = match.proteinTargetG,
                carbsTargetG = match.carbsTargetG,
                fatTargetG = match.fatTargetG,
                proteinPct = match.proteinPct,
                carbsPct = match.carbsPct,
                fatPct = match.fatPct,
                fiberTargetG = match.fiberTargetG ?: 30.0,
                sugarTargetG = match.sugarTargetG ?: ((match.calorieTarget * 0.10) / 4.0).roundToInt().toDouble(),
                sodiumTargetMg = match.sodiumTargetMg ?: 2300,
                saturatedFatTargetG = match.saturatedFatTargetG ?: ((match.calorieTarget * 0.10) / 9.0).roundToInt().toDouble(),
                cholesterolTargetMg = match.cholesterolTargetMg ?: 300.0,
                isEstimate = match.isEstimate != 0
            )
        }
        val kcal = fallbackTargets?.calorieTarget ?: 2000
        val pG = fallbackTargets?.proteinTargetG ?: 130
        val cG = fallbackTargets?.carbsTargetG ?: 225
        val fG = fallbackTargets?.fatTargetG ?: 65
        val denom = (4.0 * cG) + (4.0 * pG) + (9.0 * fG)
        val cPct = if (denom > 0.0) ((4.0 * cG / denom) * 100.0).roundToInt() else 50
        val fPct = if (denom > 0.0) ((9.0 * fG / denom) * 100.0).roundToInt() else 30
        val pPct = (100 - cPct - fPct).coerceAtLeast(0)
        return EffectiveNutritionGoals(
            calorieTarget = kcal,
            proteinTargetG = pG,
            carbsTargetG = cG,
            fatTargetG = fG,
            proteinPct = pPct,
            carbsPct = cPct,
            fatPct = fPct,
            fiberTargetG = 30.0,
            sugarTargetG = ((kcal * 0.10) / 4.0).roundToInt().toDouble(),
            sodiumTargetMg = 2300,
            saturatedFatTargetG = ((kcal * 0.10) / 9.0).roundToInt().toDouble(),
            cholesterolTargetMg = 300.0,
            isEstimate = true
        )
    }

    /** Computes period nutrition summary, historic goal balance, 11-row nutrient table and food rankings. */
    fun computePeriodReport(
        startEpochDay: Long,
        endEpochDay: Long,
        todayEpochDay: Long,
        allFoodLogs: List<FoodLogEntity>,
        allExerciseLogs: List<ExerciseEnergyEntity>,
        goalHistory: List<NutritionGoalHistoryEntity>,
        fallbackTargets: PersonalizedTargets?
    ): NutritionPeriodReport {
        val safeStart = minOf(startEpochDay, endEpochDay)
        val safeEnd = maxOf(startEpochDay, endEpochDay)
        val dayCount = (safeEnd - safeStart + 1).toInt().coerceAtLeast(1)

        val periodFoodLogs = allFoodLogs.filter { it.dateEpochDay in safeStart..safeEnd }
        val periodExerciseLogs = allExerciseLogs.filter { it.dateEpochDay in safeStart..safeEnd }
        val foodByDay = periodFoodLogs.groupBy { it.dateEpochDay }
        val exByDay = periodExerciseLogs.groupBy { it.dateEpochDay }

        val daySummaries = (safeStart..safeEnd).map { day ->
            val dLogs = foodByDay[day].orEmpty()
            val dEx = exByDay[day].orEmpty().sumOf { it.caloriesBurned }
            val dIntake = dLogs.sumOf { it.calories }
            val eff = effectiveGoalsForDay(day, goalHistory, fallbackTargets)
            NutritionDaySummary(
                epochDay = day,
                intakeKcal = dIntake,
                exerciseKcal = dEx,
                netKcal = dIntake - dEx,
                proteinG = round1(dLogs.sumOf { it.proteinG }),
                carbsG = round1(dLogs.sumOf { it.carbsG }),
                fatG = round1(dLogs.sumOf { it.fatG }),
                goalKcal = eff.calorieTarget,
                goalIsEstimate = eff.isEstimate,
                loggedItemsCount = dLogs.size
            )
        }

        val totalIntake = daySummaries.sumOf { it.intakeKcal }
        val totalExercise = daySummaries.sumOf { it.exerciseKcal }
        val totalNet = totalIntake - totalExercise
        val summedGoal = daySummaries.sumOf { it.goalKcal }
        val avgIntake = round2(totalIntake.toDouble() / dayCount)
        val avgNet = round2(totalNet.toDouble() / dayCount)
        val avgGoal = round2(summedGoal.toDouble() / dayCount)

        val totalP = round1(periodFoodLogs.sumOf { it.proteinG })
        val totalC = round1(periodFoodLogs.sumOf { it.carbsG })
        val totalF = round1(periodFoodLogs.sumOf { it.fatG })
        val avgP = round1(totalP / dayCount)
        val avgC = round1(totalC / dayCount)
        val avgF = round1(totalF / dayCount)

        val macroDenom = (4.0 * totalC) + (4.0 * totalP) + (9.0 * totalF)
        val cPct = if (macroDenom > 0.0) round2(((4.0 * totalC) / macroDenom) * 100.0) else 0.0
        val fPct = if (macroDenom > 0.0) round2(((9.0 * totalF) / macroDenom) * 100.0) else 0.0
        val pPct = if (macroDenom > 0.0) round2(((4.0 * totalP) / macroDenom) * 100.0) else 0.0

        val endGoals = effectiveGoalsForDay(safeEnd, goalHistory, fallbackTargets)

        val avgGoalProtein = round1(daySummaries.map { effectiveGoalsForDay(it.epochDay, goalHistory, fallbackTargets).proteinTargetG }.average())
        val avgGoalCarbs = round1(daySummaries.map { effectiveGoalsForDay(it.epochDay, goalHistory, fallbackTargets).carbsTargetG }.average())
        val avgGoalFat = round1(daySummaries.map { effectiveGoalsForDay(it.epochDay, goalHistory, fallbackTargets).fatTargetG }.average())

        val totalLogs = periodFoodLogs.size

        fun buildNutrientRow(
            key: String,
            label: String,
            unit: String,
            goal: Double?,
            alwaysKnown: Boolean = false,
            isReported: (FoodLogEntity) -> Boolean,
            extractValue: (FoodLogEntity) -> Double
        ): NutrientReportRow {
            if (totalLogs == 0) {
                return NutrientReportRow(
                    key = key,
                    label = label,
                    unit = unit,
                    avgPerDay = 0.0,
                    goalPerDay = goal,
                    leftPerDay = goal,
                    coverage = NutrientCoverage.KNOWN,
                    reportedLogsCount = 0,
                    totalLogsCount = 0
                )
            }
            val reportedLogs = if (alwaysKnown) periodFoodLogs else periodFoodLogs.filter(isReported)
            val repCount = reportedLogs.size
            val coverage = when {
                alwaysKnown || repCount == totalLogs -> NutrientCoverage.KNOWN
                repCount > 0 -> NutrientCoverage.PARTIAL
                else -> NutrientCoverage.UNKNOWN
            }
            val avg = if (coverage == NutrientCoverage.UNKNOWN) {
                null
            } else {
                round1(reportedLogs.sumOf(extractValue) / dayCount)
            }
            val left = if (avg != null && goal != null) round1(goal - avg) else null
            return NutrientReportRow(
                key = key,
                label = label,
                unit = unit,
                avgPerDay = avg,
                goalPerDay = goal,
                leftPerDay = left,
                coverage = coverage,
                reportedLogsCount = repCount,
                totalLogsCount = totalLogs
            )
        }

        val nutrientRows = listOf(
            buildNutrientRow("protein", "Protein", "g", avgGoalProtein, alwaysKnown = true, { true }) { it.proteinG },
            buildNutrientRow("carbs", "Carbohydrates", "g", avgGoalCarbs, alwaysKnown = true, { true }) { it.carbsG },
            buildNutrientRow(
                key = "fiber",
                label = "Fiber",
                unit = "g",
                goal = endGoals.fiberTargetG,
                isReported = { NutrientFlags.FIBER in NutrientFlags.parse(it.nutrientPresenceFlags) || it.fiberG > 0.0 }
            ) { it.fiberG },
            buildNutrientRow(
                key = "sugar",
                label = "Sugar",
                unit = "g",
                goal = endGoals.sugarTargetG,
                isReported = { NutrientFlags.SUGAR in NutrientFlags.parse(it.nutrientPresenceFlags) || it.sugarG > 0.0 }
            ) { it.sugarG },
            buildNutrientRow("fat", "Fat", "g", avgGoalFat, alwaysKnown = true, { true }) { it.fatG },
            buildNutrientRow(
                key = "sat_fat",
                label = "Saturated Fat",
                unit = "g",
                goal = endGoals.saturatedFatTargetG,
                isReported = { it.saturatedFatG != null }
            ) { it.saturatedFatG ?: 0.0 },
            buildNutrientRow(
                key = "poly_fat",
                label = "Polyunsaturated Fat",
                unit = "g",
                goal = endGoals.polyFatTargetG,
                isReported = { it.polyFatG != null }
            ) { it.polyFatG ?: 0.0 },
            buildNutrientRow(
                key = "mono_fat",
                label = "Monounsaturated Fat",
                unit = "g",
                goal = endGoals.monoFatTargetG,
                isReported = { it.monoFatG != null }
            ) { it.monoFatG ?: 0.0 },
            buildNutrientRow(
                key = "trans_fat",
                label = "Trans Fat",
                unit = "g",
                goal = endGoals.transFatTargetG,
                isReported = { it.transFatG != null }
            ) { it.transFatG ?: 0.0 },
            buildNutrientRow(
                key = "cholesterol",
                label = "Cholesterol",
                unit = "mg",
                goal = endGoals.cholesterolTargetMg,
                isReported = { it.cholesterolMg != null }
            ) { it.cholesterolMg ?: 0.0 },
            buildNutrientRow(
                key = "sodium",
                label = "Sodium",
                unit = "mg",
                goal = endGoals.sodiumTargetMg.toDouble(),
                isReported = { NutrientFlags.SODIUM in NutrientFlags.parse(it.nutrientPresenceFlags) || it.sodiumMg > 0 }
            ) { it.sodiumMg.toDouble() }
        )

        val groupedFoods = periodFoodLogs.groupBy { it.foodName.trim().ifEmpty { "Logged Food" } }
            .map { (name, list) ->
                RankedFoodEntry(
                    foodName = name,
                    totalCalories = list.sumOf { it.calories },
                    proteinG = round1(list.sumOf { it.proteinG }),
                    carbsG = round1(list.sumOf { it.carbsG }),
                    fatG = round1(list.sumOf { it.fatG }),
                    entriesCount = list.size
                )
            }

        return NutritionPeriodReport(
            startEpochDay = safeStart,
            endEpochDay = safeEnd,
            dayCount = dayCount,
            isPartialThroughToday = todayEpochDay in safeStart..safeEnd,
            days = daySummaries,
            totalIntakeKcal = totalIntake,
            totalExerciseKcal = totalExercise,
            totalNetKcal = totalNet,
            avgIntakeKcal = avgIntake,
            avgNetKcal = avgNet,
            summedGoalKcal = summedGoal,
            avgGoalKcal = avgGoal,
            totalUnderGoalKcal = summedGoal - totalIntake,
            netUnderGoalKcal = summedGoal - totalNet,
            hasEstimateGoalDays = daySummaries.any { it.goalIsEstimate },
            avgProteinG = avgP,
            avgCarbsG = avgC,
            avgFatG = avgF,
            totalProteinG = totalP,
            totalCarbsG = totalC,
            totalFatG = totalF,
            macroCarbsPct = cPct,
            macroFatPct = fPct,
            macroProteinPct = pPct,
            goalCarbsPct = endGoals.carbsPct,
            goalFatPct = endGoals.fatPct,
            goalProteinPct = endGoals.proteinPct,
            nutrientRows = nutrientRows,
            rankedFoodsByKcal = groupedFoods.sortedWith(compareByDescending<RankedFoodEntry> { it.totalCalories }.thenBy { it.foodName }),
            rankedFoodsByCarbs = groupedFoods.sortedWith(compareByDescending<RankedFoodEntry> { it.carbsG }.thenBy { it.foodName }),
            rankedFoodsByProtein = groupedFoods.sortedWith(compareByDescending<RankedFoodEntry> { it.proteinG }.thenBy { it.foodName }),
            rankedFoodsByFat = groupedFoods.sortedWith(compareByDescending<RankedFoodEntry> { it.fatG }.thenBy { it.foodName })
        )
    }

    /** Summarizes weight change strictly from observed [WeightLogEntity] entries. */
    fun computeWeightSummary(
        weights: List<WeightLogEntity>,
        startEpochDay: Long? = null,
        endEpochDay: Long? = null
    ): WeightSummary {
        val filtered = weights
            .filter { w ->
                (startEpochDay == null || w.dateEpochDay >= startEpochDay) &&
                    (endEpochDay == null || w.dateEpochDay <= endEpochDay)
            }
            .sortedWith(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }.thenBy { it.id })
        if (filtered.isEmpty()) {
            return WeightSummary(null, null, null, null, null, 0)
        }
        val first = filtered.first()
        val last = filtered.last()
        return WeightSummary(
            startKg = first.weightKg,
            startEpochDay = first.dateEpochDay,
            currentKg = last.weightKg,
            currentEpochDay = last.dateEpochDay,
            changeKg = round1(last.weightKg - first.weightKg),
            observedCount = filtered.size
        )
    }

    /** Builds date-by-date step statuses, keeping unrecorded days explicitly missing (never fabricated 0). */
    fun buildStepStatusesForRange(
        startEpochDay: Long,
        endEpochDay: Long,
        stepLogs: List<StepsLogEntity>
    ): List<StepDayStatus> {
        val safeStart = minOf(startEpochDay, endEpochDay)
        val safeEnd = maxOf(startEpochDay, endEpochDay)
        val byDay = stepLogs.associateBy { it.dateEpochDay }
        return (safeStart..safeEnd).map { day ->
            val rec = byDay[day]
            StepDayStatus(
                epochDay = day,
                steps = rec?.steps,
                source = rec?.source
            )
        }
    }

    /** Exports Nutrition Progress for the displayed range as structured CSV with units & unknown markers. */
    fun buildNutritionProgressCsv(
        report: NutritionPeriodReport,
        mode: CaloriesChartMode
    ): String = buildString {
        val startStr = LocalDate.ofEpochDay(report.startEpochDay).toString()
        val endStr = LocalDate.ofEpochDay(report.endEpochDay).toString()
        appendLine("ASTRA Nutrition Progress Export")
        appendLine("range,$startStr to $endStr")
        appendLine("calorie_view,${mode.label}")
        appendLine("day_count,${report.dayCount}")
        appendLine("is_partial_period,${report.isPartialThroughToday}")
        appendLine("avg_intake_kcal,${report.avgIntakeKcal}")
        appendLine("avg_net_kcal,${report.avgNetKcal}")
        appendLine("summed_goal_kcal,${report.summedGoalKcal}")
        appendLine("total_under_goal_kcal,${report.totalUnderGoalKcal}")
        appendLine("net_under_goal_kcal,${report.netUnderGoalKcal}")
        appendLine("macro_share_carbs_pct,${report.macroCarbsPct}")
        appendLine("macro_share_fat_pct,${report.macroFatPct}")
        appendLine("macro_share_protein_pct,${report.macroProteinPct}")
        appendLine()
        appendLine("date,intake_kcal,exercise_kcal,net_kcal,goal_kcal,goal_source,protein_g,carbs_g,fat_g,logged_items")
        report.days.forEach { d ->
            val dayStr = LocalDate.ofEpochDay(d.epochDay).toString()
            val gSrc = if (d.goalIsEstimate) "profile_estimate" else "goal_history"
            appendLine("$dayStr,${d.intakeKcal},${d.exerciseKcal},${d.netKcal},${d.goalKcal},$gSrc,${d.proteinG},${d.carbsG},${d.fatG},${d.loggedItemsCount}")
        }
        appendLine()
        appendLine("nutrient,unit,avg_per_day,goal_per_day,left_per_day,coverage")
        report.nutrientRows.forEach { n ->
            val avgStr = n.avgPerDay?.toString() ?: "unknown"
            val goalStr = n.goalPerDay?.toString() ?: "missing_goal"
            val leftStr = n.leftPerDay?.toString() ?: "unknown"
            appendLine("\"${n.label}\",${n.unit},$avgStr,$goalStr,$leftStr,${n.coverage.name}")
        }
        appendLine()
        appendLine("top_foods_by_kcal,kcal,protein_g,carbs_g,fat_g")
        if (report.rankedFoodsByKcal.isEmpty()) {
            appendLine("none,0,0.0,0.0,0.0")
        } else {
            report.rankedFoodsByKcal.forEach { f ->
                appendLine("\"${f.foodName.replace("\"", "\"\"")}\",${f.totalCalories},${f.proteinG},${f.carbsG},${f.fatG}")
            }
        }
    }

    /** Exports Measurements (Weight or Steps) for [startEpochDay]..[endEpochDay] with units and missing markers. */
    fun buildMeasurementsCsv(
        metric: MeasurementsMetric,
        startEpochDay: Long,
        endEpochDay: Long,
        weights: List<WeightLogEntity>,
        stepsLogs: List<StepsLogEntity>
    ): String = buildString {
        val safeStart = minOf(startEpochDay, endEpochDay)
        val safeEnd = maxOf(startEpochDay, endEpochDay)
        val startStr = LocalDate.ofEpochDay(safeStart).toString()
        val endStr = LocalDate.ofEpochDay(safeEnd).toString()
        appendLine("ASTRA Measurements Export")
        appendLine("metric,${metric.label}")
        appendLine("unit,${metric.unit}")
        appendLine("range,$startStr to $endStr")
        appendLine()
        when (metric) {
            MeasurementsMetric.WEIGHT -> {
                appendLine("date,weight_kg,unit,source,has_photo,note")
                val inRange = weights
                    .filter { it.dateEpochDay in safeStart..safeEnd }
                    .sortedWith(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }.thenBy { it.id })
                if (inRange.isEmpty()) {
                    appendLine("$startStr..$endStr,missing,kg,USER_LOG,false,\"No weight entries\"")
                } else {
                    inRange.forEach { w ->
                        val d = LocalDate.ofEpochDay(w.dateEpochDay).toString()
                        val hasPhoto = !w.photoPath.isNullOrBlank()
                        val safeNote = w.note.replace("\"", "\"\"")
                        appendLine("$d,${w.weightKg},kg,USER_LOG,$hasPhoto,\"$safeNote\"")
                    }
                }
            }
            MeasurementsMetric.STEPS -> {
                appendLine("date,steps,unit,source,status")
                buildStepStatusesForRange(safeStart, safeEnd, stepsLogs).forEach { s ->
                    val d = LocalDate.ofEpochDay(s.epochDay).toString()
                    if (s.steps == null) {
                        appendLine("$d,missing,steps,NONE,missing")
                    } else {
                        appendLine("$d,${s.steps},steps,${s.source ?: "MANUAL"},recorded")
                    }
                }
            }
        }
    }

    /** Formats a human-readable share summary for a single weigh-in entry. */
    fun buildWeightEntryShareText(entry: WeightLogEntity): String {
        val dateStr = LocalDate.ofEpochDay(entry.dateEpochDay)
            .format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy"))
        return buildString {
            append("ASTRA Weight Entry · $dateStr: ${round1(entry.weightKg)} kg")
            if (entry.note.isNotBlank()) append("\nNote: ${entry.note}")
        }
    }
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
