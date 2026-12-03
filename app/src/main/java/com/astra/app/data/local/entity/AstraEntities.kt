package com.astra.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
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
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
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
    val localPhotoPath: String = ""
)

@Entity(tableName = "food_logs")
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
    val loggedAt: Long = System.currentTimeMillis()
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
    val isHomeFriendly: Boolean = false
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val title: String,
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val notes: String = ""
)

@Entity(tableName = "workout_sets")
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
    val loggedAt: Long = System.currentTimeMillis()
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

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateEpochDay: Long,
    val durationHours: Double,
    val qualityRating: Int,
    val bedtimeLabel: String = "11:00 PM",
    val wakeTimeLabel: String = "07:00 AM",
    val factorsCsv: String = "",
    val note: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val routineTime: RoutineTime = RoutineTime.ANYTIME,
    val stackAnchor: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_logs")
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateEpochDay: Long,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueEpochDay: Long? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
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
