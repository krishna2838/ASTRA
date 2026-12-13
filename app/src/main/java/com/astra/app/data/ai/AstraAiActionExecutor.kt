package com.astra.app.data.ai

import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.model.ExerciseFuzzyMatcher
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.formatScheduleDaysCsv
import com.astra.app.data.repository.AstraRepository
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.roundToInt

data class AiRoutineExerciseSpec(
    val name: String,
    val sets: Int = 3,
    val reps: Int = 10,
    val restSeconds: Int = 90
)

sealed interface AstraProposedAction {
    val actionTitle: String
    val previewDescription: String

    data class CreateRoutine(
        val name: String,
        val days: Set<Int>,
        val exercises: List<AiRoutineExerciseSpec>
    ) : AstraProposedAction {
        override val actionTitle: String = "Create Routine"
        override val previewDescription: String
            get() {
                val exSummary = exercises.take(4).joinToString(", ") { "${it.name} (${it.sets}×${it.reps})" }
                return if (exercises.size > 4) "$name · $exSummary +${exercises.size - 4} more" else "$name · $exSummary"
            }
    }

    data class LogFoodEntry(
        val name: String,
        val calories: Int,
        val proteinG: Double,
        val carbsG: Double,
        val fatsG: Double,
        val mealType: MealType
    ) : AstraProposedAction {
        override val actionTitle: String = "Log Meal (${mealType.label})"
        override val previewDescription: String
            get() = "$name · $calories kcal (${proteinG.roundToInt()}g P · ${carbsG.roundToInt()}g C · ${fatsG.roundToInt()}g F)"
    }

    data class LogWater(
        val amountMl: Int
    ) : AstraProposedAction {
        override val actionTitle: String = "Log Hydration"
        override val previewDescription: String
            get() = "Add +$amountMl ml water to today's hydration log"
    }

    data class AddPlannerTask(
        val title: String,
        val dueDateIso: String?,
        val priority: TaskPriority
    ) : AstraProposedAction {
        override val actionTitle: String = "Add Planner Task"
        override val previewDescription: String
            get() = "$title · ${priority.label} priority" + if (!dueDateIso.isNullOrBlank()) " · Due $dueDateIso" else ""
    }

    data class AddHabit(
        val title: String
    ) : AstraProposedAction {
        override val actionTitle: String = "Add Daily Habit"
        override val previewDescription: String
            get() = "Create recurring daily habit: \"$title\""
    }

    data class UpdateMacroTargets(
        val calories: Int,
        val proteinG: Int,
        val carbsG: Int,
        val fatsG: Int
    ) : AstraProposedAction {
        override val actionTitle: String = "Update Macro Targets"
        override val previewDescription: String
            get() = "$calories kcal · ${proteinG}g P · ${carbsG}g C · ${fatsG}g F"
    }
}

data class AstraActionExecutionResult(
    val success: Boolean,
    val toastMessage: String
)

/**
 * Bidirectional executor mapping AI `app_actions` JSON proposals to verified Room writes
 * only after explicit 1-tap user approval inside AiCoachScreen.
 */
object AstraAiActionExecutor {

    fun parseAction(rawJson: String): AstraProposedAction? = runCatching {
        val obj = JSONObject(rawJson)
        when (obj.optString("action_type", obj.optString("type", "")).trim().lowercase()) {
            "create_routine" -> {
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) return null
                val daysArr = obj.optJSONArray("days") ?: JSONArray()
                val days = (0 until daysArr.length())
                    .mapNotNull { idx -> daysArr.optInt(idx, -1).takeIf { it in 0..6 } }
                    .toSet()
                val exArr = obj.optJSONArray("exercises") ?: JSONArray()
                val specs = (0 until exArr.length()).mapNotNull { i ->
                    when (val entry = exArr.opt(i)) {
                        is JSONObject -> {
                            val exName = entry.optString("name", "").trim()
                            if (exName.isEmpty()) null
                            else AiRoutineExerciseSpec(
                                name = exName,
                                sets = entry.optInt("sets", 3).coerceIn(1, 10),
                                reps = parseRepsInt(entry.opt("reps")),
                                restSeconds = entry.optInt("rest_sec", 90).coerceIn(15, 300)
                            )
                        }
                        is String -> entry.trim().takeIf { it.isNotEmpty() }?.let { AiRoutineExerciseSpec(name = it) }
                        else -> null
                    }
                }
                if (specs.isEmpty()) return null
                AstraProposedAction.CreateRoutine(name = name, days = days, exercises = specs)
            }
            "log_food_entry" -> {
                val name = obj.optString("name", "").trim()
                if (name.isEmpty()) return null
                val cal = obj.optInt("calories", 0).coerceIn(0, 5000)
                val p = obj.optDouble("protein", 0.0).coerceAtLeast(0.0)
                val c = obj.optDouble("carbs", 0.0).coerceAtLeast(0.0)
                val f = obj.optDouble("fats", obj.optDouble("fat", 0.0)).coerceAtLeast(0.0)
                val mealStr = obj.optString("meal_type", "SNACK").trim().uppercase()
                val meal = MealType.entries.firstOrNull { it.name == mealStr } ?: MealType.SNACK
                AstraProposedAction.LogFoodEntry(name, cal, p, c, f, meal)
            }
            "log_water" -> {
                val ml = obj.optInt("amount_ml", 250).coerceIn(50, 3000)
                AstraProposedAction.LogWater(ml)
            }
            "add_planner_task" -> {
                val title = obj.optString("title", "").trim()
                if (title.isEmpty()) return null
                val due = obj.optString("due_date", "").trim().takeIf { it.isNotEmpty() }
                val prioStr = obj.optString("priority", "MEDIUM").trim().uppercase()
                val prio = TaskPriority.entries.firstOrNull { it.name == prioStr } ?: TaskPriority.MEDIUM
                AstraProposedAction.AddPlannerTask(title, due, prio)
            }
            "add_habit" -> {
                val title = obj.optString("title", "").trim()
                if (title.isEmpty()) return null
                AstraProposedAction.AddHabit(title)
            }
            "update_macro_targets" -> {
                val cal = obj.optInt("calories", 2000).coerceIn(900, 10000)
                val p = obj.optInt("protein", 140).coerceIn(30, 500)
                val c = obj.optInt("carbs", 220).coerceIn(20, 1000)
                val f = obj.optInt("fats", obj.optInt("fat", 65)).coerceIn(15, 400)
                AstraProposedAction.UpdateMacroTargets(cal, p, c, f)
            }
            else -> null
        }
    }.getOrNull()

    fun computeMacroPercentages(calories: Int, proteinG: Int, carbsG: Int, fatsG: Int): Triple<Int, Int, Int> {
        val pKcal = max(0, proteinG * 4)
        val cKcal = max(0, carbsG * 4)
        val fKcal = max(0, fatsG * 9)
        val sum = (pKcal + cKcal + fKcal).coerceAtLeast(1)
        val cPct = ((cKcal.toDouble() / sum) * 100.0).roundToInt().coerceIn(5, 85)
        val fPct = ((fKcal.toDouble() / sum) * 100.0).roundToInt().coerceIn(5, 85)
        val pPct = (100 - cPct - fPct).coerceAtLeast(0)
        return Triple(pPct, cPct, fPct)
    }

    suspend fun execute(
        action: AstraProposedAction,
        repo: AstraRepository,
        catalogExercises: List<ExerciseEntity>,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): AstraActionExecutionResult {
        return runCatching {
            when (action) {
                is AstraProposedAction.CreateRoutine -> {
                    val exerciseDrafts = action.exercises.mapIndexed { idx, spec ->
                        val matched = ExerciseFuzzyMatcher.resolve(spec.name, catalogExercises)
                        val setsList = (1..spec.sets).map { setIdx ->
                            RoutineSetDraft(
                                clientId = ((idx + 1) * 100L) + setIdx,
                                kg = null,
                                repsMin = spec.reps,
                                repsMax = spec.reps
                            )
                        }
                        RoutineExerciseDraft(
                            clientId = idx + 1L,
                            exerciseId = matched?.id,
                            nameSnapshot = matched?.name ?: spec.name,
                            muscleGroup = matched?.muscleGroup ?: MuscleGroup.FULL_BODY,
                            equipmentSnapshot = matched?.equipment.orEmpty(),
                            gifUrl = matched?.gifUrl.orEmpty(),
                            localGifPath = matched?.localGifPath.orEmpty(),
                            restSeconds = spec.restSeconds,
                            repMode = RepMode.FIXED,
                            sets = setsList
                        )
                    }
                    repo.saveRoutineDraft(
                        RoutineEditorDraft(
                            title = action.name,
                            subtitle = "${exerciseDrafts.size} exercises · ASTRA AI",
                            isHomeFriendly = false,
                            scheduleDays = action.days,
                            exercises = exerciseDrafts
                        )
                    )
                    AstraActionExecutionResult(true, "Saved routine \"${action.name}\"")
                }

                is AstraProposedAction.LogFoodEntry -> {
                    repo.logQuickFood(
                        name = action.name,
                        mealType = action.mealType,
                        calories = action.calories,
                        proteinG = action.proteinG,
                        carbsG = action.carbsG,
                        fatG = action.fatsG,
                        epochDay = todayEpochDay
                    )
                    AstraActionExecutionResult(true, "Logged \"${action.name}\" (+${action.calories} kcal)")
                }

                is AstraProposedAction.LogWater -> {
                    repo.logWater(action.amountMl, "ASTRA AI", todayEpochDay)
                    AstraActionExecutionResult(true, "Added +${action.amountMl} ml water")
                }

                is AstraProposedAction.AddPlannerTask -> {
                    val dueEpoch = action.dueDateIso?.let { iso ->
                        runCatching { LocalDate.parse(iso).toEpochDay() }.getOrNull()
                    } ?: todayEpochDay
                    repo.addTask(
                        title = action.title,
                        priority = action.priority,
                        dueEpochDay = dueEpoch
                    )
                    AstraActionExecutionResult(true, "Added task \"${action.title}\"")
                }

                is AstraProposedAction.AddHabit -> {
                    repo.addHabit(
                        title = action.title,
                        routineTime = RoutineTime.ANYTIME,
                        stackAnchor = "ASTRA AI"
                    )
                    AstraActionExecutionResult(true, "Added daily habit \"${action.title}\"")
                }

                is AstraProposedAction.UpdateMacroTargets -> {
                    val (pPct, cPct, fPct) = computeMacroPercentages(
                        calories = action.calories,
                        proteinG = action.proteinG,
                        carbsG = action.carbsG,
                        fatsG = action.fatsG
                    )
                    repo.saveNutritionGoalHistory(
                        NutritionGoalHistoryEntity(
                            effectiveEpochDay = todayEpochDay,
                            calorieTarget = action.calories,
                            proteinTargetG = action.proteinG,
                            carbsTargetG = action.carbsG,
                            fatTargetG = action.fatsG,
                            proteinPct = pPct,
                            carbsPct = cPct,
                            fatPct = fPct,
                            isEstimate = 0
                        )
                    )
                    AstraActionExecutionResult(
                        true,
                        "Updated targets: ${action.calories} kcal (${action.proteinG}g P / ${action.carbsG}g C / ${action.fatsG}g F)"
                    )
                }
            }
        }.getOrElse { err ->
            AstraActionExecutionResult(false, err.message ?: "Action failed")
        }
    }

    private fun parseRepsInt(raw: Any?): Int {
        return when (raw) {
            is Number -> raw.toInt().coerceIn(1, 100)
            is String -> Regex("(\\d+)").find(raw)?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(1, 100) ?: 10
            else -> 10
        }
    }
}
