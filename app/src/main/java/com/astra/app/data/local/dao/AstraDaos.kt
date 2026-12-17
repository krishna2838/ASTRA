package com.astra.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.astra.app.data.local.entity.AiMessageEntity
import com.astra.app.data.local.entity.AuthoredRecipeEntity
import com.astra.app.data.local.entity.AuthoredRecipeWithIngredients
import com.astra.app.data.local.entity.ExerciseEnergyEntity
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
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.local.entity.PersonalRecordEntity
import com.astra.app.data.local.entity.QuickNoteEntity
import com.astra.app.data.local.entity.RecipeIngredientEntity
import com.astra.app.data.local.entity.RoutineExerciseEntity
import com.astra.app.data.local.entity.RoutineSetEntity
import com.astra.app.data.local.entity.RoutineWithExercises
import com.astra.app.data.local.entity.SavedMealEntity
import com.astra.app.data.local.entity.SavedMealItemEntity
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.local.entity.SessionExerciseEntity
import com.astra.app.data.local.entity.SessionExerciseWithSets
import com.astra.app.data.local.entity.SessionSetEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.StepsLogEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskSubTaskEntity
import com.astra.app.data.local.entity.TaskWithDetails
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

    @Update
    suspend fun updateWeight(log: WeightLogEntity)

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

    @Query("SELECT * FROM food_logs WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay ASC, loggedAt ASC")
    fun observeFoodLogsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<FoodLogEntity>>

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

    @Update
    suspend fun updateFoodLog(log: FoodLogEntity)

    @Delete
    suspend fun deleteFoodLog(log: FoodLogEntity)

    @Query("SELECT * FROM food_logs WHERE dateEpochDay = :epochDay AND mealType = :mealType ORDER BY loggedAt ASC, id ASC")
    suspend fun getFoodLogsForDayAndMealOnce(epochDay: Long, mealType: com.astra.app.data.model.MealType): List<FoodLogEntity>

    @Query("DELETE FROM food_logs WHERE dateEpochDay = :epochDay AND mealType = :mealType")
    suspend fun deleteFoodLogsForDayAndMeal(epochDay: Long, mealType: com.astra.app.data.model.MealType)

    @Query("SELECT * FROM food_items WHERE id = :id LIMIT 1")
    suspend fun getFoodItemByIdOnce(id: Long): FoodItemEntity?

    @Update
    suspend fun updateFoodItem(item: FoodItemEntity)

    @Query("DELETE FROM food_logs")
    suspend fun clearLogs()

    @Query("DELETE FROM food_items WHERE isCustomRecipe = 1 OR isCustomFood = 1")
    suspend fun clearCustomFoodItems()

    // Saved Meals
    @Transaction
    @Query("SELECT * FROM saved_meals ORDER BY updatedAt DESC, id DESC")
    fun observeSavedMealsWithItems(): Flow<List<SavedMealWithItems>>

    @Transaction
    @Query("SELECT * FROM saved_meals ORDER BY updatedAt DESC, id DESC")
    suspend fun getAllSavedMealsWithItemsOnce(): List<SavedMealWithItems>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeal(meal: SavedMealEntity): Long

    @Update
    suspend fun updateSavedMeal(meal: SavedMealEntity)

    @Delete
    suspend fun deleteSavedMeal(meal: SavedMealEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMealItems(items: List<SavedMealItemEntity>)

    @Query("DELETE FROM saved_meal_items WHERE savedMealId = :mealId")
    suspend fun deleteSavedMealItemsForMeal(mealId: Long)

    @Query("DELETE FROM saved_meal_items")
    suspend fun clearSavedMealItems()

    @Query("DELETE FROM saved_meals")
    suspend fun clearSavedMeals()

    // Authored Recipes & Ingredients
    @Transaction
    @Query("SELECT * FROM authored_recipes ORDER BY updatedAt DESC, id DESC")
    fun observeAuthoredRecipesWithIngredients(): Flow<List<AuthoredRecipeWithIngredients>>

    @Transaction
    @Query("SELECT * FROM authored_recipes ORDER BY updatedAt DESC, id DESC")
    suspend fun getAllAuthoredRecipesWithIngredientsOnce(): List<AuthoredRecipeWithIngredients>

    @Query("SELECT * FROM authored_recipes WHERE catalogFoodId = :catalogFoodId LIMIT 1")
    suspend fun findAuthoredRecipeByCatalogFoodId(catalogFoodId: Long): AuthoredRecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuthoredRecipe(recipe: AuthoredRecipeEntity): Long

    @Update
    suspend fun updateAuthoredRecipe(recipe: AuthoredRecipeEntity)

    @Delete
    suspend fun deleteAuthoredRecipe(recipe: AuthoredRecipeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredients(ingredients: List<RecipeIngredientEntity>)

    @Query("DELETE FROM recipe_ingredients WHERE recipeId = :recipeId")
    suspend fun deleteRecipeIngredientsForRecipe(recipeId: Long)

    @Query("DELETE FROM recipe_ingredients")
    suspend fun clearRecipeIngredients()

    @Query("DELETE FROM authored_recipes")
    suspend fun clearAuthoredRecipes()

    // Exercise Energy Logs
    @Query("SELECT * FROM exercise_energy_logs WHERE dateEpochDay = :epochDay ORDER BY createdAt DESC, id DESC")
    fun observeExerciseEnergyForDay(epochDay: Long): Flow<List<ExerciseEnergyEntity>>

    @Query("SELECT * FROM exercise_energy_logs WHERE dateEpochDay BETWEEN :startEpochDay AND :endEpochDay ORDER BY dateEpochDay ASC, createdAt ASC")
    fun observeExerciseEnergyInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ExerciseEnergyEntity>>

    @Query("SELECT * FROM exercise_energy_logs ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeAllExerciseEnergy(): Flow<List<ExerciseEnergyEntity>>

    @Query("SELECT * FROM exercise_energy_logs ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getAllExerciseEnergyOnce(): List<ExerciseEnergyEntity>

    @Query("SELECT * FROM exercise_energy_logs WHERE originKey = :originKey LIMIT 1")
    suspend fun findExerciseEnergyByOrigin(originKey: String): ExerciseEnergyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExerciseEnergy(entry: ExerciseEnergyEntity): Long

    @Delete
    suspend fun deleteExerciseEnergy(entry: ExerciseEnergyEntity)

    @Query("DELETE FROM exercise_energy_logs")
    suspend fun clearExerciseEnergyLogs()

    // Nutrition Goal History
    @Query("SELECT * FROM nutrition_goal_history ORDER BY effectiveEpochDay DESC")
    fun observeNutritionGoalHistory(): Flow<List<NutritionGoalHistoryEntity>>

    @Query("SELECT * FROM nutrition_goal_history ORDER BY effectiveEpochDay DESC")
    suspend fun getAllNutritionGoalHistoryOnce(): List<NutritionGoalHistoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNutritionGoalHistory(entry: NutritionGoalHistoryEntity): Long

    @Query("DELETE FROM nutrition_goal_history")
    suspend fun clearNutritionGoalHistory()

    // Steps Logs
    @Query("SELECT * FROM steps_logs ORDER BY dateEpochDay DESC")
    fun observeAllSteps(): Flow<List<StepsLogEntity>>

    @Query("SELECT * FROM steps_logs WHERE dateEpochDay = :epochDay LIMIT 1")
    fun observeStepsForDay(epochDay: Long): Flow<StepsLogEntity?>

    @Query("SELECT * FROM steps_logs ORDER BY dateEpochDay DESC")
    suspend fun getAllStepsOnce(): List<StepsLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSteps(entry: StepsLogEntity): Long

    @Query("DELETE FROM steps_logs WHERE dateEpochDay = :epochDay")
    suspend fun deleteStepsForDay(epochDay: Long)

    @Query("DELETE FROM steps_logs")
    suspend fun clearStepsLogs()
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

    @Query("DELETE FROM exercises WHERE id IN (:ids)")
    suspend fun deleteExercisesByIds(ids: List<Long>)

    @Query("SELECT * FROM workout_plans ORDER BY id ASC")
    fun observeWorkoutPlans(): Flow<List<WorkoutPlanEntity>>

    @Transaction
    @Query("SELECT * FROM workout_plans ORDER BY id ASC")
    fun observeRoutinesWithExercises(): Flow<List<RoutineWithExercises>>

    @Transaction
    @Query("SELECT * FROM workout_plans WHERE id = :planId LIMIT 1")
    suspend fun getRoutineWithExercisesOnce(planId: Long): RoutineWithExercises?

    @Query("SELECT * FROM workout_plans ORDER BY id ASC")
    suspend fun getAllWorkoutPlansOnce(): List<WorkoutPlanEntity>

    @Query("SELECT COUNT(*) FROM workout_plans")
    suspend fun countWorkoutPlans(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutPlans(plans: List<WorkoutPlanEntity>)

    @Insert
    suspend fun insertWorkoutPlan(plan: WorkoutPlanEntity): Long

    @Update
    suspend fun updateWorkoutPlan(plan: WorkoutPlanEntity)

    @Delete
    suspend fun deleteWorkoutPlan(plan: WorkoutPlanEntity)

    @Query("DELETE FROM workout_plans")
    suspend fun clearWorkoutPlans()

    @Insert
    suspend fun insertRoutineExercise(item: RoutineExerciseEntity): Long

    @Update
    suspend fun updateRoutineExercise(item: RoutineExerciseEntity)

    @Query("SELECT * FROM routine_exercise WHERE planId = :planId ORDER BY position ASC")
    suspend fun getRoutineExercisesForPlanOnce(planId: Long): List<RoutineExerciseEntity>

    @Query("SELECT * FROM routine_exercise ORDER BY planId ASC, position ASC")
    suspend fun getAllRoutineExercisesOnce(): List<RoutineExerciseEntity>

    @Query("SELECT * FROM routine_exercise WHERE exerciseId IS NULL")
    suspend fun getUnlinkedRoutineExercisesOnce(): List<RoutineExerciseEntity>

    @Query("SELECT COUNT(*) FROM routine_exercise WHERE planId = :planId")
    suspend fun countRoutineExercisesForPlan(planId: Long): Int

    @Query("DELETE FROM routine_exercise WHERE planId = :planId")
    suspend fun deleteRoutineExercisesForPlan(planId: Long)

    @Insert
    suspend fun insertRoutineSets(sets: List<RoutineSetEntity>)

    @Query("SELECT * FROM routine_set WHERE routineExerciseId = :routineExerciseId ORDER BY position ASC")
    suspend fun getRoutineSetsForExerciseOnce(routineExerciseId: Long): List<RoutineSetEntity>

    @Query("SELECT * FROM routine_set ORDER BY routineExerciseId ASC, position ASC")
    suspend fun getAllRoutineSetsOnce(): List<RoutineSetEntity>

    @Query("SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startedAt DESC")
    fun observeSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE completedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    fun observeActiveSession(): Flow<WorkoutSessionEntity?>

    @Query("SELECT * FROM workout_sessions WHERE completedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    suspend fun getActiveSessionOnce(): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sessions ORDER BY dateEpochDay DESC, startedAt DESC")
    suspend fun getAllSessionsOnce(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): WorkoutSessionEntity?

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE completedAt IS NOT NULL")
    suspend fun countCompletedSessions(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Delete
    suspend fun deleteSession(session: WorkoutSessionEntity)

    @Transaction
    @Query("SELECT * FROM session_exercise WHERE sessionId = :sessionId ORDER BY position ASC")
    fun observeSessionExercisesWithSets(sessionId: Long): Flow<List<SessionExerciseWithSets>>

    @Query("SELECT * FROM session_exercise WHERE sessionId = :sessionId ORDER BY position ASC")
    suspend fun getSessionExercisesOnce(sessionId: Long): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_exercise ORDER BY sessionId ASC, position ASC")
    suspend fun getAllSessionExercisesOnce(): List<SessionExerciseEntity>

    @Query("SELECT * FROM session_exercise WHERE id = :id LIMIT 1")
    suspend fun getSessionExerciseById(id: Long): SessionExerciseEntity?

    @Insert
    suspend fun insertSessionExercise(item: SessionExerciseEntity): Long

    @Update
    suspend fun updateSessionExercise(item: SessionExerciseEntity)

    @Delete
    suspend fun deleteSessionExercise(item: SessionExerciseEntity)

    @Query("SELECT * FROM session_set WHERE sessionExerciseId = :sessionExerciseId ORDER BY position ASC")
    suspend fun getSessionSetsOnce(sessionExerciseId: Long): List<SessionSetEntity>

    @Query("SELECT * FROM session_set ORDER BY sessionExerciseId ASC, position ASC")
    suspend fun getAllSessionSetsOnce(): List<SessionSetEntity>

    @Query("SELECT * FROM session_set WHERE id = :id LIMIT 1")
    suspend fun getSessionSetById(id: Long): SessionSetEntity?

    @Insert
    suspend fun insertSessionSet(set: SessionSetEntity): Long

    @Insert
    suspend fun insertSessionSets(sets: List<SessionSetEntity>)

    @Update
    suspend fun updateSessionSet(set: SessionSetEntity)

    @Delete
    suspend fun deleteSessionSet(set: SessionSetEntity)

    @Query("DELETE FROM session_set WHERE isCompleted = 0 AND sessionExerciseId IN (SELECT id FROM session_exercise WHERE sessionId = :sessionId)")
    suspend fun deleteIncompleteSessionSets(sessionId: Long)

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY loggedAt ASC")
    fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets ORDER BY loggedAt DESC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId")
    suspend fun getSetsForExercise(exerciseId: Long): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets WHERE LOWER(exerciseName) = LOWER(:exerciseName)")
    suspend fun getSetsForExerciseName(exerciseName: String): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets WHERE sessionSetId = :sessionSetId LIMIT 1")
    suspend fun getSetBySessionSetId(sessionSetId: Long): WorkoutSetEntity?

    @Query("DELETE FROM workout_sets WHERE sessionSetId = :sessionSetId")
    suspend fun deleteSetBySessionSetId(sessionSetId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSetIfAbsent(set: WorkoutSetEntity): Long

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

    @Query("SELECT * FROM personal_records ORDER BY achievedAt DESC")
    fun observePersonalRecords(): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records ORDER BY achievedAt DESC")
    suspend fun getAllPersonalRecordsOnce(): List<PersonalRecordEntity>

    @Query("SELECT * FROM personal_records WHERE exerciseId = :exerciseId ORDER BY achievedAt DESC")
    suspend fun getPersonalRecordsForExerciseOnce(exerciseId: Long): List<PersonalRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPersonalRecord(record: PersonalRecordEntity): Long

    @Query("DELETE FROM personal_records WHERE sessionSetId = :sessionSetId")
    suspend fun deletePersonalRecordBySessionSetId(sessionSetId: Long)

    @Query("DELETE FROM personal_records WHERE sessionId = :sessionId")
    suspend fun deletePersonalRecordsForSession(sessionId: Long)

    @Transaction
    suspend fun deleteSessionAndSets(session: WorkoutSessionEntity) {
        deletePersonalRecordsForSession(session.id)
        deleteSetsForSession(session.id)
        deleteSession(session)
    }

    @Query("DELETE FROM personal_records")
    suspend fun clearPersonalRecords()

    @Query("DELETE FROM routine_set")
    suspend fun clearRoutineSets()

    @Query("DELETE FROM routine_exercise")
    suspend fun clearRoutineExercises()

    @Query("DELETE FROM session_set")
    suspend fun clearSessionSets()

    @Query("DELETE FROM session_exercise")
    suspend fun clearSessionExercises()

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

    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId AND dateKey = :dateKey LIMIT 1")
    suspend fun findHabitLogForDateKey(habitId: Long, dateKey: String): HabitLogEntity?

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
    // Task Categories
    @Query("SELECT * FROM task_categories ORDER BY position ASC, id ASC")
    fun observeTaskCategories(): Flow<List<TaskCategoryEntity>>

    @Query("SELECT * FROM task_categories ORDER BY position ASC, id ASC")
    suspend fun getAllTaskCategoriesOnce(): List<TaskCategoryEntity>

    @Query("SELECT COUNT(*) FROM task_categories")
    suspend fun countTaskCategories(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTaskCategory(category: TaskCategoryEntity): Long

    @Update
    suspend fun updateTaskCategory(category: TaskCategoryEntity)

    @Query("UPDATE tasks SET categoryId = :newCategoryId WHERE categoryId = :oldCategoryId")
    suspend fun reassignTaskCategory(oldCategoryId: Long, newCategoryId: Long?)

    @Query("DELETE FROM task_categories WHERE id = :categoryId")
    suspend fun deleteTaskCategoryById(categoryId: Long)

    @Query("DELETE FROM task_categories WHERE isSystemSeed = 0")
    suspend fun clearCustomTaskCategories()

    // Tasks & Subtasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Transaction
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeTasksWithDetails(): Flow<List<TaskWithDetails>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskByIdOnce(taskId: Long): TaskEntity?

    @Query("SELECT * FROM tasks WHERE isCompleted = 0 AND reminderAtMillis IS NOT NULL")
    suspend fun getPendingTasksWithRemindersOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id IN (:taskIds)")
    suspend fun deleteTasksByIds(taskIds: List<Long>)

    @Query("UPDATE tasks SET isCompleted = :completed, completedAt = :completedAt WHERE id IN (:taskIds)")
    suspend fun setTasksCompletedByIds(taskIds: List<Long>, completed: Boolean, completedAt: Long?)

    @Query("UPDATE tasks SET isFlagged = :flagged WHERE id IN (:taskIds)")
    suspend fun setTasksFlaggedByIds(taskIds: List<Long>, flagged: Boolean)

    @Query("UPDATE tasks SET categoryId = :categoryId WHERE id IN (:taskIds)")
    suspend fun setTasksCategoryByIds(taskIds: List<Long>, categoryId: Long?)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    // Task Subtasks
    @Query("SELECT * FROM task_subtasks ORDER BY taskId ASC, position ASC, id ASC")
    fun observeTaskSubTasks(): Flow<List<TaskSubTaskEntity>>

    @Query("SELECT * FROM task_subtasks WHERE taskId = :taskId ORDER BY position ASC, id ASC")
    suspend fun getSubTasksForTaskOnce(taskId: Long): List<TaskSubTaskEntity>

    @Query("SELECT * FROM task_subtasks ORDER BY taskId ASC, position ASC, id ASC")
    suspend fun getAllTaskSubTasksOnce(): List<TaskSubTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTaskSubTask(subTask: TaskSubTaskEntity): Long

    @Update
    suspend fun updateTaskSubTask(subTask: TaskSubTaskEntity)

    @Delete
    suspend fun deleteTaskSubTask(subTask: TaskSubTaskEntity)

    @Query("DELETE FROM task_subtasks WHERE taskId = :taskId")
    suspend fun deleteTaskSubTasksForTask(taskId: Long)

    @Query("DELETE FROM task_subtasks")
    suspend fun clearTaskSubTasks()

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

    @Query("SELECT * FROM ai_messages ORDER BY createdAt ASC, id ASC")
    suspend fun getAllMessagesOnce(): List<AiMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: AiMessageEntity): Long

    @Query("DELETE FROM ai_messages")
    suspend fun clearMessages()
}
