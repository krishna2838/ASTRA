package com.astra.app.data.ai

import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.model.MealType
import com.astra.app.ui.AstraUiState
import org.json.JSONArray
import org.json.JSONObject
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class ParsedMealEntry(
    val name: String,
    val servingLabel: String,
    val servings: Double,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val matchedCatalogItem: FoodItemEntity? = null,
    val isUnmatched: Boolean = false
)

data class ParsedMealResult(
    val mealType: MealType,
    val items: List<ParsedMealEntry>,
    val sourceLabel: String,
    val targetEpochDay: Long? = null,
    val sourceRoute: String = ""
)

data class PhotoFoodEstimate(
    val name: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val confidenceNote: String,
    val isManualFallback: Boolean = false,
    val targetEpochDay: Long? = null,
    val targetMealType: MealType = MealType.LUNCH,
    val localPhotoPath: String = ""
)

/**
 * Pure domain intelligence for Module 10 (AI Coach & Smart Features):
 * - Offline-first natural-language meal parser (e.g. "2 rotis and dal for lunch")
 * - Smart macro-budget meal suggestions
 * - Cross-module AI prompt builder & deterministic offline fallbacks
 */
object SmartCoachEngine {

    private val numberWords = mapOf(
        "half" to 0.5,
        "quarter" to 0.25,
        "a" to 1.0,
        "an" to 1.0,
        "one" to 1.0,
        "two" to 2.0,
        "three" to 3.0,
        "four" to 4.0,
        "five" to 5.0,
        "six" to 6.0
    )

    private val indianAliases = mapOf(
        "roti" to "Whole Wheat Roti",
        "rotis" to "Whole Wheat Roti",
        "chapati" to "Whole Wheat Roti",
        "chapatis" to "Whole Wheat Roti",
        "phulka" to "Whole Wheat Roti",
        "dal" to "Toor Dal Tadka",
        "daal" to "Toor Dal Tadka",
        "moong" to "Moong Dal",
        "rice" to "Steamed Basmati Rice",
        "chawal" to "Steamed Basmati Rice",
        "rajma" to "Rajma Masala",
        "chole" to "Chole",
        "paneer" to "Paneer Bhurji",
        "palak" to "Palak Paneer",
        "chicken" to "Home-Style Chicken Curry",
        "bhindi" to "Bhindi Masala",
        "gobi" to "Aloo Gobi",
        "poha" to "Kanda Poha",
        "idli" to "Steamed Idli",
        "idlis" to "Steamed Idli",
        "dosa" to "Plain Dosa",
        "upma" to "Vegetable Upma",
        "curd" to "Fresh Curd",
        "dahi" to "Fresh Curd",
        "chai" to "Masala Chai",
        "thali" to "Simple Vegetarian Thali",
        "egg" to "Boiled Whole Eggs",
        "eggs" to "Boiled Whole Eggs",
        "whey" to "Whey Protein",
        "oats" to "Rolled Oats",
        "banana" to "Banana",
        "apple" to "Apple",
        "peanuts" to "Roasted Peanuts",
        "almonds" to "Soaked Almonds",
        "yogurt" to "Greek Yogurt"
    )

    fun inferMealType(input: String, defaultMeal: MealType = MealType.LUNCH): MealType {
        val lower = input.lowercase()
        return when {
            lower.contains("breakfast") || lower.contains("morning") -> MealType.BREAKFAST
            lower.contains("lunch") || lower.contains("afternoon") -> MealType.LUNCH
            lower.contains("dinner") || lower.contains("night") || lower.contains("supper") -> MealType.DINNER
            lower.contains("snack") || lower.contains("evening") || lower.contains("tea") -> MealType.SNACK
            else -> defaultMeal
        }
    }

    fun parseNaturalLanguageMealOffline(
        input: String,
        catalog: List<FoodItemEntity>
    ): ParsedMealResult {
        val mealType = inferMealType(input)
        val cleaned = input.lowercase()
            .replace(Regex("\\b(for breakfast|for lunch|for dinner|for snacks?|in the morning|at night|had|ate|i ate|log)\\b"), " ")
            .trim()

        val clauses = cleaned
            .split(Regex("\\s*(?:,|\\band\\b|\\bwith\\b|\\+)\\s*"))
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val entries = clauses.mapNotNull { clause ->
            parseSingleClause(clause, catalog)
        }

        return ParsedMealResult(
            mealType = mealType,
            items = entries,
            sourceLabel = "Offline Smart Parser"
        )
    }

    private fun parseSingleClause(
        clause: String,
        catalog: List<FoodItemEntity>
    ): ParsedMealEntry? {
        val tokens = clause.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (tokens.isEmpty()) return null

        var quantity = 1.0
        val firstToken = tokens.first()
        val numericFirst = firstToken.toDoubleOrNull()
        val remainingTokens = when {
            numericFirst != null -> {
                quantity = numericFirst.coerceIn(0.25, 12.0)
                tokens.drop(1)
            }
            numberWords.containsKey(firstToken) -> {
                quantity = numberWords[firstToken] ?: 1.0
                tokens.drop(1)
            }
            else -> tokens
        }

        val unitWords = setOf("katori", "bowl", "bowls", "cup", "cups", "plate", "plates", "scoop", "scoops", "pcs", "piece", "pieces", "medium", "large", "small", "of")
        val queryTokens = remainingTokens.filterNot { it in unitWords }
        if (queryTokens.isEmpty()) return null

        val matched = findBestCatalogMatch(queryTokens, catalog)
        if (matched != null) {
            // Handle items whose base serving is "2 idlis" or "2 large eggs" or "10 almonds"
            val adjustedServings = adjustForMultiUnitBaseServing(quantity, matched)
            return ParsedMealEntry(
                name = matched.name,
                servingLabel = matched.servingLabel,
                servings = adjustedServings,
                calories = (matched.calories * adjustedServings).roundToInt(),
                proteinG = ((matched.proteinG * adjustedServings) * 10.0).roundToInt() / 10.0,
                carbsG = ((matched.carbsG * adjustedServings) * 10.0).roundToInt() / 10.0,
                fatG = ((matched.fatG * adjustedServings) * 10.0).roundToInt() / 10.0,
                matchedCatalogItem = matched
            )
        }

        // Unmatched item: never invent calorie/macro estimates; keep zero for explicit manual entry
        val title = queryTokens.joinToString(" ") { it.replaceFirstChar { c -> c.uppercaseChar() } }
        return ParsedMealEntry(
            name = title,
            servingLabel = "1 serving (enter nutrition)",
            servings = quantity,
            calories = 0,
            proteinG = 0.0,
            carbsG = 0.0,
            fatG = 0.0,
            matchedCatalogItem = null,
            isUnmatched = true
        )
    }

    private fun adjustForMultiUnitBaseServing(requestedCount: Double, item: FoodItemEntity): Double {
        val baseCountMatch = Regex("^(\\d+)\\s+").find(item.servingLabel.lowercase())
        val baseUnits = baseCountMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        return if (baseUnits != null && baseUnits > 1.0 && requestedCount >= 1.0) {
            ((requestedCount / baseUnits) * 100.0).roundToInt() / 100.0
        } else {
            requestedCount
        }
    }

    private fun findBestCatalogMatch(
        queryTokens: List<String>,
        catalog: List<FoodItemEntity>
    ): FoodItemEntity? {
        val joined = queryTokens.joinToString(" ")
        // 1. Direct alias boost
        for (tok in queryTokens) {
            val aliasTarget = indianAliases[tok]
            if (aliasTarget != null) {
                catalog.firstOrNull { it.name.contains(aliasTarget, ignoreCase = true) }?.let {
                    return it
                }
            }
        }
        // 2. Substring match
        catalog.firstOrNull { it.name.contains(joined, ignoreCase = true) }?.let { return it }

        // 3. Token overlap score
        var best: FoodItemEntity? = null
        var bestScore = 0
        for (item in catalog) {
            val itemName = item.name.lowercase()
            val score = queryTokens.count { tok -> tok.length >= 3 && itemName.contains(tok) }
            if (score > bestScore) {
                bestScore = score
                best = item
            }
        }
        return if (bestScore > 0) best else null
    }

    fun parseGeminiMealJson(
        rawJson: String,
        fallbackInput: String,
        catalog: List<FoodItemEntity>
    ): ParsedMealResult? {
        return runCatching {
            val clean = GeminiApiClient.stripMarkdownFences(rawJson)
            val obj = JSONObject(clean)
            val mealStr = obj.optString("mealType", "LUNCH").uppercase()
            val mealType = runCatching { MealType.valueOf(mealStr) }
                .getOrElse { inferMealType(fallbackInput) }
            val arr = obj.optJSONArray("items") ?: JSONArray()
            val items = mutableListOf<ParsedMealEntry>()
            for (i in 0 until arr.length()) {
                val it = arr.getJSONObject(i)
                val name = it.optString("name").trim()
                if (name.isEmpty()) continue
                val matched = findBestCatalogMatch(name.lowercase().split(" "), catalog)
                items.add(
                    ParsedMealEntry(
                        name = name,
                        servingLabel = it.optString("servingLabel", "1 serving"),
                        servings = it.optDouble("servings", 1.0).coerceAtLeast(0.1),
                        calories = it.optInt("calories", 150).coerceAtLeast(0),
                        proteinG = it.optDouble("proteinG", 0.0).coerceAtLeast(0.0),
                        carbsG = it.optDouble("carbsG", 0.0).coerceAtLeast(0.0),
                        fatG = it.optDouble("fatG", 0.0).coerceAtLeast(0.0),
                        matchedCatalogItem = matched
                    )
                )
            }
            if (items.isEmpty()) null else ParsedMealResult(mealType, items, "Gemini AI")
        }.getOrNull()
    }

    fun parsePhotoEstimateJson(rawJson: String): PhotoFoodEstimate? {
        return runCatching {
            val clean = GeminiApiClient.stripMarkdownFences(rawJson)
            val obj = JSONObject(clean)
            PhotoFoodEstimate(
                name = obj.optString("name", "Mixed Meal").ifBlank { "Mixed Meal" },
                servingLabel = obj.optString("servingLabel", "1 plate").ifBlank { "1 plate" },
                calories = obj.optInt("calories", 350).coerceIn(10, 3000),
                proteinG = obj.optDouble("proteinG", 15.0).coerceAtLeast(0.0),
                carbsG = obj.optDouble("carbsG", 40.0).coerceAtLeast(0.0),
                fatG = obj.optDouble("fatG", 12.0).coerceAtLeast(0.0),
                confidenceNote = obj.optString("confidenceNote", "AI visual estimate — review before logging")
            )
        }.getOrNull()
    }

    fun suggestSmartMeals(
        remainingCalories: Int,
        remainingProteinG: Double,
        catalog: List<FoodItemEntity>
    ): List<FoodItemEntity> {
        if (catalog.isEmpty()) return emptyList()
        val calBudget = max(120, remainingCalories)
        return catalog
            .filter { it.calories in 50..(calBudget + 120) }
            .sortedByDescending { item ->
                val proteinDensity = if (item.calories > 0) (item.proteinG * 100.0) / item.calories else 0.0
                val proteinFit = if (remainingProteinG > 20.0) proteinDensity * 2.0 else proteinDensity * 0.5
                val caloriePenalty = abs(item.calories - minOf(calBudget, 350)) * 0.04
                proteinFit - caloriePenalty
            }
            .take(4)
    }

    fun buildCoachContext(state: AstraUiState): String {
        val p = state.profile
        val t = state.targets

        val recentSessions = state.workoutSessions.filter { it.completedAt != null }.take(5)
        val recentSessionIds = recentSessions.map { it.id }.toSet()
        val recentSets = state.allSets.filter { it.sessionId in recentSessionIds }
        val recentVolumeKg = recentSets.sumOf { it.weightKg * it.reps }.roundToInt()
        val recentPrCount = recentSets.count { it.isPersonalRecord }
        val prExercises = recentSets.filter { it.isPersonalRecord }.map { it.exerciseName }.distinct().take(3)
        val recentWorkoutNames = recentSessions.joinToString { it.title }.ifBlank { "None recently" }

        val latestSleep = state.sleepLogs.maxByOrNull { it.dateEpochDay }
        val pendingTasks = state.tasks.filter { !it.isCompleted }
        val pendingTaskSample = pendingTasks.take(3).joinToString { it.title }
        val week = state.weeklyReport

        return buildString {
            if (p != null) {
                appendLine(
                    "User: ${p.name}, Goal: ${p.goal.label}, Weight: ${p.currentWeightKg}kg -> Target: ${p.targetWeightKg}kg"
                )
            } else {
                appendLine("User: Profile not configured yet")
            }
            if (t != null) {
                val remCal = t.calorieTarget - state.totalCalories
                val remProt = (t.proteinTargetG - state.totalProteinG).roundToInt()
                val remCarbs = (t.carbsTargetG - state.totalCarbsG).roundToInt()
                val remFat = (t.fatTargetG - state.totalFatG).roundToInt()
                val remWater = t.waterTargetMl - state.totalWaterMl
                appendLine(
                    "Today Macros: Calories ${state.totalCalories}/${t.calorieTarget} kcal ($remCal left), " +
                        "Protein ${state.totalProteinG}/${t.proteinTargetG}g ($remProt g left), " +
                        "Carbs ${state.totalCarbsG}/${t.carbsTargetG}g ($remCarbs g left), " +
                        "Fat ${state.totalFatG}/${t.fatTargetG}g ($remFat g left), " +
                        "Water ${state.totalWaterMl}/${t.waterTargetMl}ml ($remWater ml left)"
                )
            } else {
                appendLine(
                    "Today Logged: Calories ${state.totalCalories} kcal, Protein ${state.totalProteinG}g, " +
                        "Carbs ${state.totalCarbsG}g, Fat ${state.totalFatG}g, Water ${state.totalWaterMl}ml " +
                        "(targets not configured yet)"
                )
            }
            appendLine(
                "Recent Workouts (${recentSessions.size}): $recentWorkoutNames | Total Volume: $recentVolumeKg kg | PRs: $recentPrCount" +
                    if (prExercises.isNotEmpty()) " (${prExercises.joinToString()})" else ""
            )
            if (latestSleep == null && state.sleepSummary.loggedNightsLast7Days == 0) {
                appendLine("Sleep: No sleep logs recorded yet")
            } else {
                val latestHours = latestSleep?.durationHours ?: state.sleepSummary.avgHoursLast7Days
                appendLine(
                    "Sleep: Latest ${latestHours}h, 7d avg ${state.sleepSummary.avgHoursLast7Days}h, Sleep debt ${state.sleepSummary.sleepDebtHours}h"
                )
            }
            appendLine(
                "Pending Tasks (${pendingTasks.size}): " +
                    if (pendingTaskSample.isNotBlank()) pendingTaskSample else "All clear"
            )
            if (week != null) {
                val nutritionText = if (week.loggedNutritionDays > 0) {
                    "${week.avgDailyCalories} avg kcal, ${week.avgDailyProteinG}g avg protein (${week.loggedNutritionDays}d logged)"
                } else {
                    "0 nutrition days logged"
                }
                appendLine(
                    "Weekly summary: ${week.workoutSessionsCount} workouts, $nutritionText, " +
                        "mood ${week.avgMoodScore}/5 (${week.moodTrendLabel}), habit consistency ${week.habitConsistencyPercent}%"
                )
            }
        }
    }

    fun generateOfflineCoachReply(query: String, state: AstraUiState): String {
        val lower = query.lowercase()
        val targets = state.targets
        val remCal = targets?.let { max(0, it.calorieTarget - state.totalCalories) }
        val remProtein = targets?.let { max(0, (it.proteinTargetG - state.totalProteinG).roundToInt()) }

        return when {
            lower.contains("protein") || lower.contains("eat") || lower.contains("meal") || lower.contains("hungry") -> {
                if (targets == null) {
                    "Logged today: ${state.totalCalories} kcal and ${state.totalProteinG}g protein (no personalized nutrition targets configured yet). Log foods via Search or Create Custom Food to track your intake."
                } else {
                    val picks = suggestSmartMeals(remCal!!, remProtein!!.toDouble(), state.foodCatalog)
                    val suggestionsBlock = if (picks.isNotEmpty()) {
                        val listText = picks.joinToString("\n") {
                            "• ${it.name} (${it.servingLabel}): ${it.calories} kcal, ${it.proteinG}g protein"
                        }
                        "\n\nTop high-fit options from your saved food catalog:\n$listText"
                    } else {
                        "\n\nYour food catalog is empty right now — use Search Online or Create Custom Food in Nutrition to add meals."
                    }
                    "You have ~$remCal kcal and ${remProtein}g protein left today (${loggedStatusSuffix(state)}).$suggestionsBlock"
                }
            }
            lower.contains("sore") || lower.contains("leg") || lower.contains("20") || lower.contains("workout") || lower.contains("home") -> {
                "Here is a 20-minute upper/core recovery session that spares sore legs:\n" +
                    "1. Push-Ups — 3 × 10–15 reps (60s rest)\n" +
                    "2. Inverted Bodyweight Row or Dumbbell Row — 3 × 10–12 reps\n" +
                    "3. Pike Push-Ups — 3 × 8–10 reps\n" +
                    "4. Dead Bug — 3 × 12/side\n" +
                    "5. 10-min easy walk + 4-7-8 breathing to aid recovery."
            }
            lower.contains("sleep") || lower.contains("tired") || lower.contains("mood") -> {
                if (state.sleepLogs.isEmpty() && state.sleepSummary.loggedNightsLast7Days == 0) {
                    "No sleep logs recorded yet. Log your first night in Wellness → Sleep so ASTRA can track your 7-day average, sleep debt, and recovery."
                } else {
                    val debt = state.sleepSummary.sleepDebtHours
                    "Your 7-day sleep average is ${state.sleepSummary.avgHoursLast7Days}h with ${debt}h sleep debt. " +
                        if (debt >= 3.0) {
                            "Aim to start winding down 45 minutes earlier tonight (no screens/caffeine) and add 250–500ml water early in the day."
                        } else {
                            "Sleep recovery looks solid! Keep your evening wind-down consistent and log today's mood check-in."
                        }
                }
            }
            else -> {
                val nutritionSummary = if (targets != null) {
                    "${state.totalCalories} kcal logged ($remCal kcal and ${remProtein}g protein remaining)"
                } else {
                    "${state.totalCalories} kcal and ${state.totalProteinG}g protein logged"
                }
                val completedWorkouts = state.workoutSessions.count { it.completedAt != null }
                val habitText = if (state.habitStats.isNotEmpty()) {
                    ", ${state.habitStats.count { it.completedToday }}/${state.habitStats.size} habits done"
                } else {
                    ""
                }
                "Today's real snapshot: $nutritionSummary, ${state.totalWaterMl} ml water, $completedWorkouts completed workouts logged$habitText.\n\n" +
                    "Try asking:\n• \"What should I eat to hit my protein goal?\"\n• \"Give me a 20-minute home workout when sore from leg day\""
            }
        }
    }

    private fun loggedStatusSuffix(state: AstraUiState): String =
        if (state.foodLogs.isEmpty()) "0 food entries logged so far"
        else "${state.totalCalories} kcal logged across ${state.foodLogs.size} entries"

    fun generateOfflineWeeklyInsights(state: AstraUiState): List<String> {
        val insights = mutableListOf<String>()
        val today = LocalDate.now().toEpochDay()
        val start = today - 6L
        val recentFoods = state.weeklyReport?.let {
            // Use allFoodLogs if available via allFoodLogs in state? Wait: weeklyReport already aggregates 7 days;
            // we can inspect weekday vs weekend protein if food logs exist
            state.foodLogs
        } ?: emptyList()

        val targets = state.targets
        if (targets != null && state.weeklyReport != null) {
            val avgProt = state.weeklyReport.avgDailyProteinG
            if (state.weeklyReport.loggedNutritionDays >= 2 && avgProt < (targets.proteinTargetG * 0.8).roundToInt()) {
                insights.add(
                    "Protein averaged ${avgProt}g/day vs your ${targets.proteinTargetG}g target. Adding 1 scoop whey, 2 boiled eggs, or 150g paneer bhurji daily closes the gap easily."
                )
            } else if (state.weeklyReport.loggedNutritionDays >= 2) {
                insights.add("Great protein pacing this week (${avgProt}g/day average vs ${targets.proteinTargetG}g target).")
            }
        }

        // Weekday vs weekend nutrition check if logs span multiple days
        val weekdayLogs = recentFoods.filter {
            val dow = LocalDate.ofEpochDay(it.dateEpochDay).dayOfWeek
            dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY && it.dateEpochDay in start..today
        }
        if (weekdayLogs.isNotEmpty() && state.weeklyReport != null && state.weeklyReport.avgDailyProteinG > 0) {
            // Covered above cleanly without guessing unlogged days
        }

        state.weeklyReport?.insights?.forEach { existing ->
            if (!insights.contains(existing)) insights.add(existing)
        }

        if (state.focusSessions.isNotEmpty()) {
            val focusMins = state.focusSessions.filter { it.dateEpochDay in start..today }.sumOf { it.durationMinutes }
            if (focusMins > 0) {
                insights.add("Deep focus logged this week: $focusMins minutes across Pomodoro blocks.")
            }
        }

        return insights.ifEmpty {
            listOf("Log meals, sleep, mood, and workouts across the week to unlock deeper AI pattern detection.")
        }
    }
}
