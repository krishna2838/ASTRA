package com.astra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.astra.app.data.local.entity.AiMessageEntity
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.GoalSubTaskEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.HabitLogEntity
import com.astra.app.data.local.entity.JournalEntryEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.QuickNoteEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearAll()
}

@Dao
interface WeightDao {
    @Query("SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, loggedAt ASC")
    fun observeAllWeights(): Flow<List<WeightLogEntity>>

    @Query("SELECT * FROM weight_logs ORDER BY dateEpochDay ASC, loggedAt ASC")
    suspend fun getAllOnce(): List<WeightLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(log: WeightLogEntity): Long

    @Delete
    suspend fun deleteWeight(log: WeightLogEntity)

    @Query("DELETE FROM weight_logs")
    suspend fun clearAll()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM food_items ORDER BY isCustomRecipe DESC, isIndianFood DESC, name ASC")
    fun observeFoodCatalog(): Flow<List<FoodItemEntity>>

    @Query("SELECT COUNT(*) FROM food_items")
    suspend fun countFoodItems(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItems(items: List<FoodItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodItem(item: FoodItemEntity): Long

    @Delete
    suspend fun deleteFoodItem(item: FoodItemEntity)

    @Query("SELECT * FROM food_logs WHERE dateEpochDay = :epochDay ORDER BY loggedAt DESC")
    fun observeFoodLogsForDay(epochDay: Long): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE dateEpochDay >= :startEpochDay ORDER BY dateEpochDay DESC")
    fun observeFoodLogsSince(startEpochDay: Long): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs ORDER BY dateEpochDay DESC")
    fun observeAllFoodLogs(): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs ORDER BY dateEpochDay DESC, loggedAt DESC")
    suspend fun getAllFoodLogsOnce(): List<FoodLogEntity>

    @Query("SELECT * FROM food_items WHERE barcode = :barcode AND barcode != '' LIMIT 1")
    suspend fun findFoodByBarcode(barcode: String): FoodItemEntity?

    @Query("SELECT * FROM food_items WHERE name = :name LIMIT 1")
    suspend fun findFoodByName(name: String): FoodItemEntity?

    @Query("SELECT * FROM food_items")
    suspend fun getAllFoodItemsOnce(): List<FoodItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoodLog(log: FoodLogEntity): Long

    @Delete
    suspend fun deleteFoodLog(log: FoodLogEntity)

    @Query("DELETE FROM food_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM food_items WHERE isCustomRecipe = 1")
    suspend fun clearCustomFoodItems()
}

@Dao
interface HydrationDao {
    @Query("SELECT * FROM water_logs WHERE dateEpochDay = :epochDay ORDER BY loggedAt DESC")
    fun observeWaterLogsForDay(epochDay: Long): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY dateEpochDay DESC")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY dateEpochDay DESC, loggedAt DESC")
    suspend fun getAllWaterLogsOnce(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity): Long

    @Delete
    suspend fun deleteWaterLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs")
    suspend fun clearAll()
}

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM exercises ORDER BY muscleGroup ASC, name ASC")
    fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY muscleGroup ASC, name ASC")
    suspend fun getAllExercisesOnce(): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Query("SELECT * FROM exercises WHERE name = :name LIMIT 1")
    suspend fun findExerciseByName(name: String): ExerciseEntity?

    @Query("SELECT * FROM workout_plans ORDER BY id ASC")
    fun observeWorkoutPlans(): Flow<List<WorkoutPlanEntity>>

    @Query("SELECT COUNT(*) FROM workout_plans")
    suspend fun countWorkoutPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutPlans(plans: List<WorkoutPlanEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutPlan(plan: WorkoutPlanEntity): Long

    @Delete
    suspend fun deleteWorkoutPlan(plan: WorkoutPlanEntity)

    @Query("SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startedAt DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE completedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startedAt DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteSession(session: WorkoutSessionEntity)

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY loggedAt ASC")
    fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY loggedAt DESC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId")
    suspend fun getSetsForExercise(exerciseId: Long): List<WorkoutSetEntity>

    @Query(
        """
        SELECT ws.* FROM workout_sets ws
        INNER JOIN workout_sessions s ON ws.sessionId = s.id
        WHERE ws.exerciseId = :exerciseId AND s.completedAt IS NOT NULL
        ORDER BY s.completedAt DESC, ws.loggedAt DESC
        LIMIT 1
        """
    )
    suspend fun getLastSetForExercise(exerciseId: Long): WorkoutSetEntity?

    @Query("SELECT * FROM workout_sets ORDER BY loggedAt DESC")
    suspend fun getAllSetsOnce(): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity): Long

    @Update
    suspend fun updateSet(set: WorkoutSetEntity)

    @Delete
    suspend fun deleteSet(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE sessionId = :sessionId")
    suspend fun deleteSetsForSession(sessionId: Long)

    @Transaction
    suspend fun deleteSessionAndSets(session: WorkoutSessionEntity) {
        deleteSetsForSession(session.id)
        deleteSession(session)
    }

    @Query("DELETE FROM workout_sets")
    suspend fun clearSets()

    @Query("DELETE FROM workout_sessions")
    suspend fun clearSessions()
}

@Dao
interface WellnessDao {
    // Mood
    @Query("SELECT * FROM mood_logs ORDER BY dateEpochDay DESC, loggedAt DESC")
    fun observeAllMoodLogs(): Flow<List<MoodLogEntity>>

    @Query("SELECT * FROM mood_logs ORDER BY dateEpochDay DESC, loggedAt DESC")
    suspend fun getAllMoodLogsOnce(): List<MoodLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodLog(log: MoodLogEntity): Long

    @Delete
    suspend fun deleteMoodLog(log: MoodLogEntity)

    @Query("DELETE FROM mood_logs")
    suspend fun clearMoodLogs()

    // Journal & Gratitude
    @Query("SELECT * FROM journal_entries ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getAllJournalEntriesOnce(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntryEntity): Long

    @Delete
    suspend fun deleteJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournalEntries()

    // Sleep
    @Query("SELECT * FROM sleep_logs ORDER BY dateEpochDay DESC, loggedAt DESC")
    fun observeSleepLogs(): Flow<List<SleepLogEntity>>

    @Query("SELECT * FROM sleep_logs ORDER BY dateEpochDay DESC, loggedAt DESC")
    suspend fun getAllSleepLogsOnce(): List<SleepLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepLog(log: SleepLogEntity): Long

    @Delete
    suspend fun deleteSleepLog(log: SleepLogEntity)

    @Query("DELETE FROM sleep_logs")
    suspend fun clearSleepLogs()

    // Habits
    @Query("SELECT * FROM habits ORDER BY routineTime ASC, id ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT COUNT(*) FROM habits")
    suspend fun countHabits(): Int

    @Query("SELECT * FROM habits ORDER BY id ASC")
    suspend fun getAllHabitsOnce(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Delete
    suspend fun deleteHabit(habit: HabitEntity)

    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay DESC")
    fun observeHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay DESC")
    suspend fun getAllHabitLogsOnce(): List<HabitLogEntity>

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay LIMIT 1")
    suspend fun findHabitLogForDay(habitId: Long, epochDay: Long): HabitLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity): Long

    @Delete
    suspend fun deleteHabitLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()

    @Query("DELETE FROM habits")
    suspend fun clearHabits()
}

@Dao
interface ProductivityDao {
    // Tasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    // Goals & Subtasks
    @Query("SELECT * FROM goals ORDER BY createdAt DESC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY createdAt DESC")
    suspend fun getAllGoalsOnce(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT * FROM goal_subtasks ORDER BY isCompleted ASC, id ASC")
    fun observeGoalSubTasks(): Flow<List<GoalSubTaskEntity>>

    @Query("SELECT * FROM goal_subtasks")
    suspend fun getAllGoalSubTasksOnce(): List<GoalSubTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoalSubTask(subTask: GoalSubTaskEntity): Long

    @Update
    suspend fun updateGoalSubTask(subTask: GoalSubTaskEntity)

    @Delete
    suspend fun deleteGoalSubTask(subTask: GoalSubTaskEntity)

    @Query("DELETE FROM goal_subtasks WHERE goalId = :goalId")
    suspend fun deleteSubTasksForGoal(goalId: Long)

    @Query("DELETE FROM goal_subtasks")
    suspend fun clearGoalSubTasks()

    @Query("DELETE FROM goals")
    suspend fun clearGoals()

    // Pomodoro Focus Sessions
    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    fun observeFocusSessions(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions ORDER BY completedAt DESC")
    suspend fun getAllFocusSessionsOnce(): List<FocusSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    @Delete
    suspend fun deleteFocusSession(session: FocusSessionEntity)

    @Query("DELETE FROM focus_sessions")
    suspend fun clearFocusSessions()

    // Quick Notes / Brain Dump
    @Query("SELECT * FROM quick_notes ORDER BY isPinned DESC, createdAt DESC")
    fun observeQuickNotes(): Flow<List<QuickNoteEntity>>

    @Query("SELECT * FROM quick_notes ORDER BY createdAt DESC")
    suspend fun getAllQuickNotesOnce(): List<QuickNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuickNote(note: QuickNoteEntity): Long

    @Update
    suspend fun updateQuickNote(note: QuickNoteEntity)

    @Delete
    suspend fun deleteQuickNote(note: QuickNoteEntity)

    @Query("DELETE FROM quick_notes")
    suspend fun clearQuickNotes()
}

@Dao
interface AiDao {
    @Query("SELECT * FROM ai_messages ORDER BY createdAt ASC, id ASC")
    fun observeMessages(): Flow<List<AiMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiMessageEntity): Long

    @Query("DELETE FROM ai_messages")
    suspend fun clearMessages()
}
