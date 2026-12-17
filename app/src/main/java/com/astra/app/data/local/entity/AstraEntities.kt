package com.astra.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val age: Int,
    val gender: Gender,
    val heightCm: Double,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val bodyFatPercent: Double? = null,
    val activityLevel: ActivityLevel,
    val goal: FitnessGoal,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val hydrationRemindersEnabled: Boolean = false,
    val sleepTargetHours: Double = 8.0,
    val windDownRemindersEnabled: Boolean = false,
    val windDownHour: Int = 22,
    val windDownMinute: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val weightKg: Double,
    val note: String = "",
    val photoPath: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val servingLabel: String,
    val servingGrams: Int,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0,
    val isIndianFood: Boolean = false,
    val isCustomRecipe: Boolean = false,
    val ingredientsNote: String = "",
    val barcode: String = "",
    val source: String = "SEED",
    val imageUrl: String = "",
    val localPhotoPath: String = "",
    val saturatedFatG: Double? = null,
    val polyFatG: Double? = null,
    val monoFatG: Double? = null,
    val transFatG: Double? = null,
    val cholesterolMg: Double? = null,
    val isCustomFood: Boolean = false,
    val isVerified: Boolean = false,
    val nutrientPresenceFlags: String = ""
)

@Entity(
    tableName = "food_logs",
    indices = [Index(value = ["dateEpochDay", "mealType"])]
)
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val mealType: MealType,
    val foodItemId: Long? = null,
    val foodName: String,
    val servingLabel: String,
    val servings: Double,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0,
    val imageUrl: String = "",
    val localPhotoPath: String = "",
    val loggedAt: Long = System.currentTimeMillis(),
    val saturatedFatG: Double? = null,
    val polyFatG: Double? = null,
    val monoFatG: Double? = null,
    val transFatG: Double? = null,
    val cholesterolMg: Double? = null,
    val nutrientPresenceFlags: String = "",
    val sourceTag: String = ""
)

@Entity(tableName = "saved_meals")
data class SavedMealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "saved_meal_items",
    foreignKeys = [
        ForeignKey(
            entity = SavedMealEntity::class,
            parentColumns = ["id"],
            childColumns = ["savedMealId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FoodItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["foodItemId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["savedMealId", "position"], unique = true),
        Index(value = ["foodItemId"])
    ]
)
data class SavedMealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val savedMealId: Long,
    val foodItemId: Long? = null,
    val position: Int,
    val foodName: String,
    val servingLabel: String,
    val servings: Double,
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

@Entity(
    tableName = "authored_recipes",
    foreignKeys = [
        ForeignKey(
            entity = FoodItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["catalogFoodId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["catalogFoodId"])]
)
data class AuthoredRecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val catalogFoodId: Long? = null,
    val yieldServings: Double = 1.0,
    val servingLabel: String = "1 serving",
    val notes: String = "",
    val localPhotoPath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "recipe_ingredients",
    foreignKeys = [
        ForeignKey(
            entity = AuthoredRecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FoodItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["foodItemId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["recipeId", "position"], unique = true),
        Index(value = ["foodItemId"])
    ]
)
data class RecipeIngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recipeId: Long,
    val foodItemId: Long? = null,
    val position: Int,
    val ingredientName: String,
    val servingLabel: String,
    val servings: Double,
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

@Entity(
    tableName = "exercise_energy_logs",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutSessionId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["dateEpochDay"]),
        Index(value = ["workoutSessionId"]),
        Index(value = ["originKey"], unique = true)
    ]
)
data class ExerciseEnergyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val title: String,
    val caloriesBurned: Int,
    val durationMinutes: Int = 30,
    val workoutSessionId: Long? = null,
    val originKey: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "nutrition_goal_history",
    indices = [Index(value = ["effectiveEpochDay"], unique = true)]
)
data class NutritionGoalHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val effectiveEpochDay: Long,
    val calorieTarget: Int,
    val proteinTargetG: Int,
    val carbsTargetG: Int,
    val fatTargetG: Int,
    val proteinPct: Int = 25,
    val carbsPct: Int = 45,
    val fatPct: Int = 30,
    val fiberTargetG: Double? = null,
    val sugarTargetG: Double? = null,
    val sodiumTargetMg: Int? = null,
    val saturatedFatTargetG: Double? = null,
    val cholesterolTargetMg: Double? = null,
    val isEstimate: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "steps_logs",
    indices = [Index(value = ["dateEpochDay"], unique = true)]
)
data class StepsLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val steps: Int,
    val source: String = "MANUAL",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val amountMl: Int,
    val label: String,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipment: String,
    val formCue: String,
    val isBodyweight: Boolean = false,
    val gifUrl: String = "",
    val videoUrl: String = "",
    val localGifPath: String = "",
    val instructions: String = ""
)

@Entity(tableName = "workout_plans")
data class WorkoutPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val subtitle: String,
    val exerciseNamesCsv: String,
    val isHomeFriendly: Boolean = false,
    val scheduleDaysCsv: String = ""
)

@Entity(
    tableName = "routine_exercise",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutPlanEntity::class,
            parentColumns = ["id"],
            childColumns = ["planId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["planId", "position"], unique = true),
        Index(value = ["exerciseId"])
    ]
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planId: Long,
    val exerciseId: Long?,
    val nameSnapshot: String,
    val position: Int,
    val restSeconds: Int? = 90,
    val note: String = "",
    val repMode: RepMode = RepMode.FIXED
)

@Entity(
    tableName = "routine_set",
    foreignKeys = [
        ForeignKey(
            entity = RoutineExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["routineExerciseId", "position"], unique = true)
    ]
)
data class RoutineSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineExerciseId: Long,
    val position: Int,
    val kg: Double? = null,
    val repsMin: Int? = null,
    val repsMax: Int? = null
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val title: String,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val notes: String = "",
    val sourcePlanId: Long? = null,
    val restTimerExerciseId: Long? = null,
    val restTimerDeadlineMs: Long? = null,
    val ownerUserId: String = "guest",
    val gymName: String? = null,
    val photoLocalPath: String? = null,
    val photoRemoteUrl: String? = null,
    val photoSyncStatus: String = "NONE"
)

@Entity(
    tableName = "session_exercise",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["sessionId", "position"], unique = true),
        Index(value = ["exerciseId"])
    ]
)
data class SessionExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long?,
    val nameSnapshot: String,
    val muscleGroup: MuscleGroup = MuscleGroup.CHEST,
    val equipmentSnapshot: String = "",
    val isBodyweight: Boolean = false,
    val position: Int,
    val restSeconds: Int? = 90,
    val note: String = "",
    val repMode: RepMode = RepMode.FIXED
)

@Entity(
    tableName = "session_set",
    foreignKeys = [
        ForeignKey(
            entity = SessionExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionExerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sessionExerciseId", "position"], unique = true)
    ]
)
data class SessionSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionExerciseId: Long,
    val position: Int,
    val targetKg: Double? = null,
    val targetRepsMin: Int? = null,
    val targetRepsMax: Int? = null,
    val draftKgText: String = "",
    val draftRepsText: String = "",
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "workout_sets",
    indices = [
        Index(value = ["sessionSetId"], unique = true)
    ]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val muscleGroup: MuscleGroup,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val rpe: Double = 8.0,
    val isPersonalRecord: Boolean = false,
    val prDetail: String = "",
    val loggedAt: Long = System.currentTimeMillis(),
    val sessionSetId: Long? = null
)

@Entity(
    tableName = "personal_records",
    indices = [
        Index(value = ["exerciseId"]),
        Index(value = ["sessionId"])
    ]
)
data class PersonalRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val exerciseName: String,
    val sessionId: Long,
    val weightKg: Double,
    val reps: Int,
    val estimatedOneRmKg: Double,
    val volumeKg: Double,
    val prDetail: String = "",
    val achievedAt: Long = System.currentTimeMillis(),
    val sessionSetId: Long? = null
)

@Entity(tableName = "mood_logs")
data class MoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val moodScore: Int,
    val stressLevel: Int = 3,
    val energyLevel: Int = 3,
    val note: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val entryType: JournalType = JournalType.JOURNAL,
    val prompt: String = "",
    val content: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sleep_logs",
    indices = [Index(value = ["dateEpochDay"])]
)
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val durationHours: Double,
    val qualityRating: Int,
    val bedtimeLabel: String = "11:00 PM",
    val wakeTimeLabel: String = "07:00 AM",
    val factorsCsv: String = "",
    val note: String = "",
    val loggedAt: Long = System.currentTimeMillis(),
    val dateKey: String = "",
    val bedtimeMillis: Long? = null,
    val wakeTimeMillis: Long? = null
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val routineTime: RoutineTime = RoutineTime.ANYTIME,
    val stackAnchor: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    indices = [Index(value = ["habitId", "dateKey"])]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateEpochDay: Long,
    val completedAt: Long = System.currentTimeMillis(),
    val dateKey: String = "",
    val completed: Boolean = true
)

@Entity(
    tableName = "task_categories",
    indices = [
        Index(value = ["position"]),
        Index(value = ["name"], unique = true)
    ]
)
data class TaskCategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val colorHex: String = "#006AB9",
    val position: Int = 0,
    val isSystemSeed: Boolean = false
)

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskCategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["dueEpochDay"]),
        Index(value = ["completedAt"]),
        Index(value = ["isFlagged"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueEpochDay: Long? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val categoryId: Long? = null,
    val dueMinuteOfDay: Int? = null,
    val isFlagged: Boolean = false,
    val flagColorHex: String = "",
    val reminderAtMillis: Long? = null,
    val reminderOffsetMinutes: Int? = null,
    val notes: String = "",
    val parentTaskId: Long? = null
)

@Entity(
    tableName = "task_subtasks",
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["taskId", "position"])]
)
data class TaskSubTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val title: String,
    val position: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: GoalCategory = GoalCategory.PERSONAL,
    val targetEpochDay: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goal_subtasks")
data class GoalSubTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val title: String,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val label: String,
    val durationMinutes: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quick_notes")
data class QuickNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_messages")
data class AiMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "assistant"
    val content: String,
    val sourceLabel: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class RoutineExerciseWithSets(
    @Embedded val exercise: RoutineExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "routineExerciseId"
    )
    val sets: List<RoutineSetEntity>
)

data class RoutineWithExercises(
    @Embedded val plan: WorkoutPlanEntity,
    @Relation(
        entity = RoutineExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "planId"
    )
    val exercises: List<RoutineExerciseWithSets>
)

data class SessionExerciseWithSets(
    @Embedded val exercise: SessionExerciseEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "sessionExerciseId"
    )
    val sets: List<SessionSetEntity>
)

data class TaskWithDetails(
    @Embedded val task: TaskEntity,
    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: TaskCategoryEntity? = null,
    @Relation(
        parentColumn = "id",
        entityColumn = "taskId"
    )
    val subtasks: List<TaskSubTaskEntity> = emptyList()
)

data class SavedMealWithItems(
    @Embedded val meal: SavedMealEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "savedMealId"
    )
    val items: List<SavedMealItemEntity> = emptyList()
)

data class AuthoredRecipeWithIngredients(
    @Embedded val recipe: AuthoredRecipeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recipeId"
    )
    val ingredients: List<RecipeIngredientEntity> = emptyList()
)
