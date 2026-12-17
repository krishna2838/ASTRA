package com.astra.app.`data`.local

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import com.astra.app.`data`.local.dao.AiDao
import com.astra.app.`data`.local.dao.AiDao_Impl
import com.astra.app.`data`.local.dao.HydrationDao
import com.astra.app.`data`.local.dao.HydrationDao_Impl
import com.astra.app.`data`.local.dao.NutritionDao
import com.astra.app.`data`.local.dao.NutritionDao_Impl
import com.astra.app.`data`.local.dao.ProductivityDao
import com.astra.app.`data`.local.dao.ProductivityDao_Impl
import com.astra.app.`data`.local.dao.ProfileDao
import com.astra.app.`data`.local.dao.ProfileDao_Impl
import com.astra.app.`data`.local.dao.WeightDao
import com.astra.app.`data`.local.dao.WeightDao_Impl
import com.astra.app.`data`.local.dao.WellnessDao
import com.astra.app.`data`.local.dao.WellnessDao_Impl
import com.astra.app.`data`.local.dao.WorkoutDao
import com.astra.app.`data`.local.dao.WorkoutDao_Impl
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AstraDatabase_Impl : AstraDatabase() {
  private val _profileDao: Lazy<ProfileDao> = lazy {
    ProfileDao_Impl(this)
  }

  private val _weightDao: Lazy<WeightDao> = lazy {
    WeightDao_Impl(this)
  }

  private val _nutritionDao: Lazy<NutritionDao> = lazy {
    NutritionDao_Impl(this)
  }

  private val _hydrationDao: Lazy<HydrationDao> = lazy {
    HydrationDao_Impl(this)
  }

  private val _workoutDao: Lazy<WorkoutDao> = lazy {
    WorkoutDao_Impl(this)
  }

  private val _wellnessDao: Lazy<WellnessDao> = lazy {
    WellnessDao_Impl(this)
  }

  private val _productivityDao: Lazy<ProductivityDao> = lazy {
    ProductivityDao_Impl(this)
  }

  private val _aiDao: Lazy<AiDao> = lazy {
    AiDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(12, "8c93393cc3450393810e023050d7618c", "054cf46e1144f4ba1e14dfdac632c149") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `user_profile` (`id` INTEGER NOT NULL, `name` TEXT NOT NULL, `age` INTEGER NOT NULL, `gender` TEXT NOT NULL, `heightCm` REAL NOT NULL, `currentWeightKg` REAL NOT NULL, `targetWeightKg` REAL NOT NULL, `bodyFatPercent` REAL, `activityLevel` TEXT NOT NULL, `goal` TEXT NOT NULL, `themeMode` TEXT NOT NULL, `hydrationRemindersEnabled` INTEGER NOT NULL, `sleepTargetHours` REAL NOT NULL, `windDownRemindersEnabled` INTEGER NOT NULL, `windDownHour` INTEGER NOT NULL, `windDownMinute` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `weight_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `weightKg` REAL NOT NULL, `note` TEXT NOT NULL, `photoPath` TEXT NOT NULL, `loggedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `food_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `category` TEXT NOT NULL, `servingLabel` TEXT NOT NULL, `servingGrams` INTEGER NOT NULL, `calories` INTEGER NOT NULL, `proteinG` REAL NOT NULL, `carbsG` REAL NOT NULL, `fatG` REAL NOT NULL, `fiberG` REAL NOT NULL, `sugarG` REAL NOT NULL, `sodiumMg` INTEGER NOT NULL, `isIndianFood` INTEGER NOT NULL, `isCustomRecipe` INTEGER NOT NULL, `ingredientsNote` TEXT NOT NULL, `barcode` TEXT NOT NULL, `source` TEXT NOT NULL, `imageUrl` TEXT NOT NULL, `localPhotoPath` TEXT NOT NULL, `saturatedFatG` REAL, `polyFatG` REAL, `monoFatG` REAL, `transFatG` REAL, `cholesterolMg` REAL, `isCustomFood` INTEGER NOT NULL, `isVerified` INTEGER NOT NULL, `nutrientPresenceFlags` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `food_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `mealType` TEXT NOT NULL, `foodItemId` INTEGER, `foodName` TEXT NOT NULL, `servingLabel` TEXT NOT NULL, `servings` REAL NOT NULL, `calories` INTEGER NOT NULL, `proteinG` REAL NOT NULL, `carbsG` REAL NOT NULL, `fatG` REAL NOT NULL, `fiberG` REAL NOT NULL, `sugarG` REAL NOT NULL, `sodiumMg` INTEGER NOT NULL, `imageUrl` TEXT NOT NULL, `localPhotoPath` TEXT NOT NULL, `loggedAt` INTEGER NOT NULL, `saturatedFatG` REAL, `polyFatG` REAL, `monoFatG` REAL, `transFatG` REAL, `cholesterolMg` REAL, `nutrientPresenceFlags` TEXT NOT NULL, `sourceTag` TEXT NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_food_logs_dateEpochDay_mealType` ON `food_logs` (`dateEpochDay`, `mealType`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `saved_meals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `saved_meal_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `savedMealId` INTEGER NOT NULL, `foodItemId` INTEGER, `position` INTEGER NOT NULL, `foodName` TEXT NOT NULL, `servingLabel` TEXT NOT NULL, `servings` REAL NOT NULL, `baseCalories` INTEGER NOT NULL, `baseProteinG` REAL NOT NULL, `baseCarbsG` REAL NOT NULL, `baseFatG` REAL NOT NULL, `baseFiberG` REAL NOT NULL, `baseSugarG` REAL NOT NULL, `baseSodiumMg` INTEGER NOT NULL, `baseSaturatedFatG` REAL, `basePolyFatG` REAL, `baseMonoFatG` REAL, `baseTransFatG` REAL, `baseCholesterolMg` REAL, `nutrientPresenceFlags` TEXT NOT NULL, `imageUrl` TEXT NOT NULL, `localPhotoPath` TEXT NOT NULL, FOREIGN KEY(`savedMealId`) REFERENCES `saved_meals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`foodItemId`) REFERENCES `food_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_meal_items_savedMealId_position` ON `saved_meal_items` (`savedMealId`, `position`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_saved_meal_items_foodItemId` ON `saved_meal_items` (`foodItemId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `authored_recipes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `catalogFoodId` INTEGER, `yieldServings` REAL NOT NULL, `servingLabel` TEXT NOT NULL, `notes` TEXT NOT NULL, `localPhotoPath` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, FOREIGN KEY(`catalogFoodId`) REFERENCES `food_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_authored_recipes_catalogFoodId` ON `authored_recipes` (`catalogFoodId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `recipe_ingredients` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recipeId` INTEGER NOT NULL, `foodItemId` INTEGER, `position` INTEGER NOT NULL, `ingredientName` TEXT NOT NULL, `servingLabel` TEXT NOT NULL, `servings` REAL NOT NULL, `baseCalories` INTEGER NOT NULL, `baseProteinG` REAL NOT NULL, `baseCarbsG` REAL NOT NULL, `baseFatG` REAL NOT NULL, `baseFiberG` REAL NOT NULL, `baseSugarG` REAL NOT NULL, `baseSodiumMg` INTEGER NOT NULL, `baseSaturatedFatG` REAL, `basePolyFatG` REAL, `baseMonoFatG` REAL, `baseTransFatG` REAL, `baseCholesterolMg` REAL, `nutrientPresenceFlags` TEXT NOT NULL, FOREIGN KEY(`recipeId`) REFERENCES `authored_recipes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`foodItemId`) REFERENCES `food_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_recipe_ingredients_recipeId_position` ON `recipe_ingredients` (`recipeId`, `position`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_recipe_ingredients_foodItemId` ON `recipe_ingredients` (`foodItemId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `exercise_energy_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `title` TEXT NOT NULL, `caloriesBurned` INTEGER NOT NULL, `durationMinutes` INTEGER NOT NULL, `workoutSessionId` INTEGER, `originKey` TEXT, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`workoutSessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_energy_logs_dateEpochDay` ON `exercise_energy_logs` (`dateEpochDay`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_exercise_energy_logs_workoutSessionId` ON `exercise_energy_logs` (`workoutSessionId`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_exercise_energy_logs_originKey` ON `exercise_energy_logs` (`originKey`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `nutrition_goal_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `effectiveEpochDay` INTEGER NOT NULL, `calorieTarget` INTEGER NOT NULL, `proteinTargetG` INTEGER NOT NULL, `carbsTargetG` INTEGER NOT NULL, `fatTargetG` INTEGER NOT NULL, `proteinPct` INTEGER NOT NULL, `carbsPct` INTEGER NOT NULL, `fatPct` INTEGER NOT NULL, `fiberTargetG` REAL, `sugarTargetG` REAL, `sodiumTargetMg` INTEGER, `saturatedFatTargetG` REAL, `cholesterolTargetMg` REAL, `isEstimate` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_nutrition_goal_history_effectiveEpochDay` ON `nutrition_goal_history` (`effectiveEpochDay`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `steps_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `steps` INTEGER NOT NULL, `source` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_steps_logs_dateEpochDay` ON `steps_logs` (`dateEpochDay`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `water_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `amountMl` INTEGER NOT NULL, `label` TEXT NOT NULL, `loggedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `exercises` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `muscleGroup` TEXT NOT NULL, `equipment` TEXT NOT NULL, `formCue` TEXT NOT NULL, `isBodyweight` INTEGER NOT NULL, `gifUrl` TEXT NOT NULL, `videoUrl` TEXT NOT NULL, `localGifPath` TEXT NOT NULL, `instructions` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `workout_plans` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `subtitle` TEXT NOT NULL, `exerciseNamesCsv` TEXT NOT NULL, `isHomeFriendly` INTEGER NOT NULL, `scheduleDaysCsv` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `routine_exercise` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `planId` INTEGER NOT NULL, `exerciseId` INTEGER, `nameSnapshot` TEXT NOT NULL, `position` INTEGER NOT NULL, `restSeconds` INTEGER, `note` TEXT NOT NULL, `repMode` TEXT NOT NULL, FOREIGN KEY(`planId`) REFERENCES `workout_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_exercise_planId_position` ON `routine_exercise` (`planId`, `position`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_routine_exercise_exerciseId` ON `routine_exercise` (`exerciseId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `routine_set` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `routineExerciseId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `kg` REAL, `repsMin` INTEGER, `repsMax` INTEGER, FOREIGN KEY(`routineExerciseId`) REFERENCES `routine_exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_set_routineExerciseId_position` ON `routine_set` (`routineExerciseId`, `position`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `workout_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `title` TEXT NOT NULL, `startedAt` INTEGER NOT NULL, `completedAt` INTEGER, `notes` TEXT NOT NULL, `sourcePlanId` INTEGER, `restTimerExerciseId` INTEGER, `restTimerDeadlineMs` INTEGER, `ownerUserId` TEXT NOT NULL, `gymName` TEXT, `photoLocalPath` TEXT, `photoRemoteUrl` TEXT, `photoSyncStatus` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `session_exercise` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `exerciseId` INTEGER, `nameSnapshot` TEXT NOT NULL, `muscleGroup` TEXT NOT NULL, `equipmentSnapshot` TEXT NOT NULL, `isBodyweight` INTEGER NOT NULL, `position` INTEGER NOT NULL, `restSeconds` INTEGER, `note` TEXT NOT NULL, `repMode` TEXT NOT NULL, FOREIGN KEY(`sessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_session_exercise_sessionId_position` ON `session_exercise` (`sessionId`, `position`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_session_exercise_exerciseId` ON `session_exercise` (`exerciseId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `session_set` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionExerciseId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `targetKg` REAL, `targetRepsMin` INTEGER, `targetRepsMax` INTEGER, `draftKgText` TEXT NOT NULL, `draftRepsText` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL, FOREIGN KEY(`sessionExerciseId`) REFERENCES `session_exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_session_set_sessionExerciseId_position` ON `session_set` (`sessionExerciseId`, `position`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `workout_sets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `exerciseId` INTEGER NOT NULL, `exerciseName` TEXT NOT NULL, `muscleGroup` TEXT NOT NULL, `setNumber` INTEGER NOT NULL, `reps` INTEGER NOT NULL, `weightKg` REAL NOT NULL, `rpe` REAL NOT NULL, `isPersonalRecord` INTEGER NOT NULL, `prDetail` TEXT NOT NULL, `loggedAt` INTEGER NOT NULL, `sessionSetId` INTEGER)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_workout_sets_sessionSetId` ON `workout_sets` (`sessionSetId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `personal_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `exerciseId` INTEGER NOT NULL, `exerciseName` TEXT NOT NULL, `sessionId` INTEGER NOT NULL, `weightKg` REAL NOT NULL, `reps` INTEGER NOT NULL, `estimatedOneRmKg` REAL NOT NULL, `volumeKg` REAL NOT NULL, `prDetail` TEXT NOT NULL, `achievedAt` INTEGER NOT NULL, `sessionSetId` INTEGER)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_records_exerciseId` ON `personal_records` (`exerciseId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_personal_records_sessionId` ON `personal_records` (`sessionId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `mood_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `moodScore` INTEGER NOT NULL, `stressLevel` INTEGER NOT NULL, `energyLevel` INTEGER NOT NULL, `note` TEXT NOT NULL, `loggedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `journal_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `entryType` TEXT NOT NULL, `prompt` TEXT NOT NULL, `content` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `sleep_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `durationHours` REAL NOT NULL, `qualityRating` INTEGER NOT NULL, `bedtimeLabel` TEXT NOT NULL, `wakeTimeLabel` TEXT NOT NULL, `factorsCsv` TEXT NOT NULL, `note` TEXT NOT NULL, `loggedAt` INTEGER NOT NULL, `dateKey` TEXT NOT NULL, `bedtimeMillis` INTEGER, `wakeTimeMillis` INTEGER)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_sleep_logs_dateEpochDay` ON `sleep_logs` (`dateEpochDay`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `habits` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `routineTime` TEXT NOT NULL, `stackAnchor` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `habit_logs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `habitId` INTEGER NOT NULL, `dateEpochDay` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL, `dateKey` TEXT NOT NULL, `completed` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_habit_logs_habitId_dateKey` ON `habit_logs` (`habitId`, `dateKey`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `task_categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `colorHex` TEXT NOT NULL, `position` INTEGER NOT NULL, `isSystemSeed` INTEGER NOT NULL)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_task_categories_position` ON `task_categories` (`position`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_task_categories_name` ON `task_categories` (`name`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `tasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `priority` TEXT NOT NULL, `dueEpochDay` INTEGER, `isCompleted` INTEGER NOT NULL, `completedAt` INTEGER, `createdAt` INTEGER NOT NULL, `categoryId` INTEGER, `dueMinuteOfDay` INTEGER, `isFlagged` INTEGER NOT NULL, `flagColorHex` TEXT NOT NULL, `reminderAtMillis` INTEGER, `reminderOffsetMinutes` INTEGER, `notes` TEXT NOT NULL, `parentTaskId` INTEGER, FOREIGN KEY(`categoryId`) REFERENCES `task_categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_categoryId` ON `tasks` (`categoryId`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_dueEpochDay` ON `tasks` (`dueEpochDay`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_completedAt` ON `tasks` (`completedAt`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_isFlagged` ON `tasks` (`isFlagged`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `task_subtasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `taskId` INTEGER NOT NULL, `title` TEXT NOT NULL, `position` INTEGER NOT NULL, `isCompleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`taskId`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_task_subtasks_taskId_position` ON `task_subtasks` (`taskId`, `position`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `goals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `category` TEXT NOT NULL, `targetEpochDay` INTEGER, `notes` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `goal_subtasks` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `goalId` INTEGER NOT NULL, `title` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `focus_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `dateEpochDay` INTEGER NOT NULL, `label` TEXT NOT NULL, `durationMinutes` INTEGER NOT NULL, `completedAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `quick_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `content` TEXT NOT NULL, `isPinned` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `ai_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `role` TEXT NOT NULL, `content` TEXT NOT NULL, `sourceLabel` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '8c93393cc3450393810e023050d7618c')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `user_profile`")
        connection.execSQL("DROP TABLE IF EXISTS `weight_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `food_items`")
        connection.execSQL("DROP TABLE IF EXISTS `food_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `saved_meals`")
        connection.execSQL("DROP TABLE IF EXISTS `saved_meal_items`")
        connection.execSQL("DROP TABLE IF EXISTS `authored_recipes`")
        connection.execSQL("DROP TABLE IF EXISTS `recipe_ingredients`")
        connection.execSQL("DROP TABLE IF EXISTS `exercise_energy_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `nutrition_goal_history`")
        connection.execSQL("DROP TABLE IF EXISTS `steps_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `water_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `exercises`")
        connection.execSQL("DROP TABLE IF EXISTS `workout_plans`")
        connection.execSQL("DROP TABLE IF EXISTS `routine_exercise`")
        connection.execSQL("DROP TABLE IF EXISTS `routine_set`")
        connection.execSQL("DROP TABLE IF EXISTS `workout_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `session_exercise`")
        connection.execSQL("DROP TABLE IF EXISTS `session_set`")
        connection.execSQL("DROP TABLE IF EXISTS `workout_sets`")
        connection.execSQL("DROP TABLE IF EXISTS `personal_records`")
        connection.execSQL("DROP TABLE IF EXISTS `mood_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `journal_entries`")
        connection.execSQL("DROP TABLE IF EXISTS `sleep_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `habits`")
        connection.execSQL("DROP TABLE IF EXISTS `habit_logs`")
        connection.execSQL("DROP TABLE IF EXISTS `task_categories`")
        connection.execSQL("DROP TABLE IF EXISTS `tasks`")
        connection.execSQL("DROP TABLE IF EXISTS `task_subtasks`")
        connection.execSQL("DROP TABLE IF EXISTS `goals`")
        connection.execSQL("DROP TABLE IF EXISTS `goal_subtasks`")
        connection.execSQL("DROP TABLE IF EXISTS `focus_sessions`")
        connection.execSQL("DROP TABLE IF EXISTS `quick_notes`")
        connection.execSQL("DROP TABLE IF EXISTS `ai_messages`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsUserProfile: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsUserProfile.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("age", TableInfo.Column("age", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("gender", TableInfo.Column("gender", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("heightCm", TableInfo.Column("heightCm", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("currentWeightKg", TableInfo.Column("currentWeightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("targetWeightKg", TableInfo.Column("targetWeightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("bodyFatPercent", TableInfo.Column("bodyFatPercent", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("activityLevel", TableInfo.Column("activityLevel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("goal", TableInfo.Column("goal", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("themeMode", TableInfo.Column("themeMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("hydrationRemindersEnabled", TableInfo.Column("hydrationRemindersEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("sleepTargetHours", TableInfo.Column("sleepTargetHours", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("windDownRemindersEnabled", TableInfo.Column("windDownRemindersEnabled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("windDownHour", TableInfo.Column("windDownHour", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("windDownMinute", TableInfo.Column("windDownMinute", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsUserProfile.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysUserProfile: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesUserProfile: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoUserProfile: TableInfo = TableInfo("user_profile", _columnsUserProfile, _foreignKeysUserProfile, _indicesUserProfile)
        val _existingUserProfile: TableInfo = read(connection, "user_profile")
        if (!_infoUserProfile.equals(_existingUserProfile)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |user_profile(com.astra.app.data.local.entity.UserProfileEntity).
              | Expected:
              |""".trimMargin() + _infoUserProfile + """
              |
              | Found:
              |""".trimMargin() + _existingUserProfile)
        }
        val _columnsWeightLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWeightLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeightLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeightLogs.put("weightKg", TableInfo.Column("weightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeightLogs.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeightLogs.put("photoPath", TableInfo.Column("photoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWeightLogs.put("loggedAt", TableInfo.Column("loggedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWeightLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWeightLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWeightLogs: TableInfo = TableInfo("weight_logs", _columnsWeightLogs, _foreignKeysWeightLogs, _indicesWeightLogs)
        val _existingWeightLogs: TableInfo = read(connection, "weight_logs")
        if (!_infoWeightLogs.equals(_existingWeightLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |weight_logs(com.astra.app.data.local.entity.WeightLogEntity).
              | Expected:
              |""".trimMargin() + _infoWeightLogs + """
              |
              | Found:
              |""".trimMargin() + _existingWeightLogs)
        }
        val _columnsFoodItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFoodItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("servingLabel", TableInfo.Column("servingLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("servingGrams", TableInfo.Column("servingGrams", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("calories", TableInfo.Column("calories", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("proteinG", TableInfo.Column("proteinG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("carbsG", TableInfo.Column("carbsG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("fatG", TableInfo.Column("fatG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("fiberG", TableInfo.Column("fiberG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("sugarG", TableInfo.Column("sugarG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("sodiumMg", TableInfo.Column("sodiumMg", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("isIndianFood", TableInfo.Column("isIndianFood", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("isCustomRecipe", TableInfo.Column("isCustomRecipe", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("ingredientsNote", TableInfo.Column("ingredientsNote", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("barcode", TableInfo.Column("barcode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("source", TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("imageUrl", TableInfo.Column("imageUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("localPhotoPath", TableInfo.Column("localPhotoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("saturatedFatG", TableInfo.Column("saturatedFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("polyFatG", TableInfo.Column("polyFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("monoFatG", TableInfo.Column("monoFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("transFatG", TableInfo.Column("transFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("cholesterolMg", TableInfo.Column("cholesterolMg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("isCustomFood", TableInfo.Column("isCustomFood", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("isVerified", TableInfo.Column("isVerified", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodItems.put("nutrientPresenceFlags", TableInfo.Column("nutrientPresenceFlags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFoodItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFoodItems: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFoodItems: TableInfo = TableInfo("food_items", _columnsFoodItems, _foreignKeysFoodItems, _indicesFoodItems)
        val _existingFoodItems: TableInfo = read(connection, "food_items")
        if (!_infoFoodItems.equals(_existingFoodItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |food_items(com.astra.app.data.local.entity.FoodItemEntity).
              | Expected:
              |""".trimMargin() + _infoFoodItems + """
              |
              | Found:
              |""".trimMargin() + _existingFoodItems)
        }
        val _columnsFoodLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFoodLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("mealType", TableInfo.Column("mealType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("foodItemId", TableInfo.Column("foodItemId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("foodName", TableInfo.Column("foodName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("servingLabel", TableInfo.Column("servingLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("servings", TableInfo.Column("servings", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("calories", TableInfo.Column("calories", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("proteinG", TableInfo.Column("proteinG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("carbsG", TableInfo.Column("carbsG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("fatG", TableInfo.Column("fatG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("fiberG", TableInfo.Column("fiberG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("sugarG", TableInfo.Column("sugarG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("sodiumMg", TableInfo.Column("sodiumMg", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("imageUrl", TableInfo.Column("imageUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("localPhotoPath", TableInfo.Column("localPhotoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("loggedAt", TableInfo.Column("loggedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("saturatedFatG", TableInfo.Column("saturatedFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("polyFatG", TableInfo.Column("polyFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("monoFatG", TableInfo.Column("monoFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("transFatG", TableInfo.Column("transFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("cholesterolMg", TableInfo.Column("cholesterolMg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("nutrientPresenceFlags", TableInfo.Column("nutrientPresenceFlags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFoodLogs.put("sourceTag", TableInfo.Column("sourceTag", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFoodLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFoodLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesFoodLogs.add(TableInfo.Index("index_food_logs_dateEpochDay_mealType", false, listOf("dateEpochDay", "mealType"), listOf("ASC", "ASC")))
        val _infoFoodLogs: TableInfo = TableInfo("food_logs", _columnsFoodLogs, _foreignKeysFoodLogs, _indicesFoodLogs)
        val _existingFoodLogs: TableInfo = read(connection, "food_logs")
        if (!_infoFoodLogs.equals(_existingFoodLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |food_logs(com.astra.app.data.local.entity.FoodLogEntity).
              | Expected:
              |""".trimMargin() + _infoFoodLogs + """
              |
              | Found:
              |""".trimMargin() + _existingFoodLogs)
        }
        val _columnsSavedMeals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavedMeals.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMeals.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMeals.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMeals.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavedMeals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSavedMeals: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSavedMeals: TableInfo = TableInfo("saved_meals", _columnsSavedMeals, _foreignKeysSavedMeals, _indicesSavedMeals)
        val _existingSavedMeals: TableInfo = read(connection, "saved_meals")
        if (!_infoSavedMeals.equals(_existingSavedMeals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |saved_meals(com.astra.app.data.local.entity.SavedMealEntity).
              | Expected:
              |""".trimMargin() + _infoSavedMeals + """
              |
              | Found:
              |""".trimMargin() + _existingSavedMeals)
        }
        val _columnsSavedMealItems: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSavedMealItems.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("savedMealId", TableInfo.Column("savedMealId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("foodItemId", TableInfo.Column("foodItemId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("foodName", TableInfo.Column("foodName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("servingLabel", TableInfo.Column("servingLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("servings", TableInfo.Column("servings", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseCalories", TableInfo.Column("baseCalories", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseProteinG", TableInfo.Column("baseProteinG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseCarbsG", TableInfo.Column("baseCarbsG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseFatG", TableInfo.Column("baseFatG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseFiberG", TableInfo.Column("baseFiberG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseSugarG", TableInfo.Column("baseSugarG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseSodiumMg", TableInfo.Column("baseSodiumMg", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseSaturatedFatG", TableInfo.Column("baseSaturatedFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("basePolyFatG", TableInfo.Column("basePolyFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseMonoFatG", TableInfo.Column("baseMonoFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseTransFatG", TableInfo.Column("baseTransFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("baseCholesterolMg", TableInfo.Column("baseCholesterolMg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("nutrientPresenceFlags", TableInfo.Column("nutrientPresenceFlags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("imageUrl", TableInfo.Column("imageUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSavedMealItems.put("localPhotoPath", TableInfo.Column("localPhotoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSavedMealItems: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSavedMealItems.add(TableInfo.ForeignKey("saved_meals", "CASCADE", "NO ACTION", listOf("savedMealId"), listOf("id")))
        _foreignKeysSavedMealItems.add(TableInfo.ForeignKey("food_items", "SET NULL", "NO ACTION", listOf("foodItemId"), listOf("id")))
        val _indicesSavedMealItems: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSavedMealItems.add(TableInfo.Index("index_saved_meal_items_savedMealId_position", true, listOf("savedMealId", "position"), listOf("ASC", "ASC")))
        _indicesSavedMealItems.add(TableInfo.Index("index_saved_meal_items_foodItemId", false, listOf("foodItemId"), listOf("ASC")))
        val _infoSavedMealItems: TableInfo = TableInfo("saved_meal_items", _columnsSavedMealItems, _foreignKeysSavedMealItems, _indicesSavedMealItems)
        val _existingSavedMealItems: TableInfo = read(connection, "saved_meal_items")
        if (!_infoSavedMealItems.equals(_existingSavedMealItems)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |saved_meal_items(com.astra.app.data.local.entity.SavedMealItemEntity).
              | Expected:
              |""".trimMargin() + _infoSavedMealItems + """
              |
              | Found:
              |""".trimMargin() + _existingSavedMealItems)
        }
        val _columnsAuthoredRecipes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAuthoredRecipes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("catalogFoodId", TableInfo.Column("catalogFoodId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("yieldServings", TableInfo.Column("yieldServings", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("servingLabel", TableInfo.Column("servingLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("localPhotoPath", TableInfo.Column("localPhotoPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAuthoredRecipes.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAuthoredRecipes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysAuthoredRecipes.add(TableInfo.ForeignKey("food_items", "SET NULL", "NO ACTION", listOf("catalogFoodId"), listOf("id")))
        val _indicesAuthoredRecipes: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesAuthoredRecipes.add(TableInfo.Index("index_authored_recipes_catalogFoodId", false, listOf("catalogFoodId"), listOf("ASC")))
        val _infoAuthoredRecipes: TableInfo = TableInfo("authored_recipes", _columnsAuthoredRecipes, _foreignKeysAuthoredRecipes, _indicesAuthoredRecipes)
        val _existingAuthoredRecipes: TableInfo = read(connection, "authored_recipes")
        if (!_infoAuthoredRecipes.equals(_existingAuthoredRecipes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |authored_recipes(com.astra.app.data.local.entity.AuthoredRecipeEntity).
              | Expected:
              |""".trimMargin() + _infoAuthoredRecipes + """
              |
              | Found:
              |""".trimMargin() + _existingAuthoredRecipes)
        }
        val _columnsRecipeIngredients: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRecipeIngredients.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("recipeId", TableInfo.Column("recipeId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("foodItemId", TableInfo.Column("foodItemId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("ingredientName", TableInfo.Column("ingredientName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("servingLabel", TableInfo.Column("servingLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("servings", TableInfo.Column("servings", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseCalories", TableInfo.Column("baseCalories", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseProteinG", TableInfo.Column("baseProteinG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseCarbsG", TableInfo.Column("baseCarbsG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseFatG", TableInfo.Column("baseFatG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseFiberG", TableInfo.Column("baseFiberG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseSugarG", TableInfo.Column("baseSugarG", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseSodiumMg", TableInfo.Column("baseSodiumMg", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseSaturatedFatG", TableInfo.Column("baseSaturatedFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("basePolyFatG", TableInfo.Column("basePolyFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseMonoFatG", TableInfo.Column("baseMonoFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseTransFatG", TableInfo.Column("baseTransFatG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("baseCholesterolMg", TableInfo.Column("baseCholesterolMg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRecipeIngredients.put("nutrientPresenceFlags", TableInfo.Column("nutrientPresenceFlags", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRecipeIngredients: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysRecipeIngredients.add(TableInfo.ForeignKey("authored_recipes", "CASCADE", "NO ACTION", listOf("recipeId"), listOf("id")))
        _foreignKeysRecipeIngredients.add(TableInfo.ForeignKey("food_items", "SET NULL", "NO ACTION", listOf("foodItemId"), listOf("id")))
        val _indicesRecipeIngredients: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesRecipeIngredients.add(TableInfo.Index("index_recipe_ingredients_recipeId_position", true, listOf("recipeId", "position"), listOf("ASC", "ASC")))
        _indicesRecipeIngredients.add(TableInfo.Index("index_recipe_ingredients_foodItemId", false, listOf("foodItemId"), listOf("ASC")))
        val _infoRecipeIngredients: TableInfo = TableInfo("recipe_ingredients", _columnsRecipeIngredients, _foreignKeysRecipeIngredients, _indicesRecipeIngredients)
        val _existingRecipeIngredients: TableInfo = read(connection, "recipe_ingredients")
        if (!_infoRecipeIngredients.equals(_existingRecipeIngredients)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |recipe_ingredients(com.astra.app.data.local.entity.RecipeIngredientEntity).
              | Expected:
              |""".trimMargin() + _infoRecipeIngredients + """
              |
              | Found:
              |""".trimMargin() + _existingRecipeIngredients)
        }
        val _columnsExerciseEnergyLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsExerciseEnergyLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("caloriesBurned", TableInfo.Column("caloriesBurned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("durationMinutes", TableInfo.Column("durationMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("workoutSessionId", TableInfo.Column("workoutSessionId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("originKey", TableInfo.Column("originKey", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExerciseEnergyLogs.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysExerciseEnergyLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysExerciseEnergyLogs.add(TableInfo.ForeignKey("workout_sessions", "SET NULL", "NO ACTION", listOf("workoutSessionId"), listOf("id")))
        val _indicesExerciseEnergyLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesExerciseEnergyLogs.add(TableInfo.Index("index_exercise_energy_logs_dateEpochDay", false, listOf("dateEpochDay"), listOf("ASC")))
        _indicesExerciseEnergyLogs.add(TableInfo.Index("index_exercise_energy_logs_workoutSessionId", false, listOf("workoutSessionId"), listOf("ASC")))
        _indicesExerciseEnergyLogs.add(TableInfo.Index("index_exercise_energy_logs_originKey", true, listOf("originKey"), listOf("ASC")))
        val _infoExerciseEnergyLogs: TableInfo = TableInfo("exercise_energy_logs", _columnsExerciseEnergyLogs, _foreignKeysExerciseEnergyLogs, _indicesExerciseEnergyLogs)
        val _existingExerciseEnergyLogs: TableInfo = read(connection, "exercise_energy_logs")
        if (!_infoExerciseEnergyLogs.equals(_existingExerciseEnergyLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |exercise_energy_logs(com.astra.app.data.local.entity.ExerciseEnergyEntity).
              | Expected:
              |""".trimMargin() + _infoExerciseEnergyLogs + """
              |
              | Found:
              |""".trimMargin() + _existingExerciseEnergyLogs)
        }
        val _columnsNutritionGoalHistory: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsNutritionGoalHistory.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("effectiveEpochDay", TableInfo.Column("effectiveEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("calorieTarget", TableInfo.Column("calorieTarget", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("proteinTargetG", TableInfo.Column("proteinTargetG", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("carbsTargetG", TableInfo.Column("carbsTargetG", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("fatTargetG", TableInfo.Column("fatTargetG", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("proteinPct", TableInfo.Column("proteinPct", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("carbsPct", TableInfo.Column("carbsPct", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("fatPct", TableInfo.Column("fatPct", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("fiberTargetG", TableInfo.Column("fiberTargetG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("sugarTargetG", TableInfo.Column("sugarTargetG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("sodiumTargetMg", TableInfo.Column("sodiumTargetMg", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("saturatedFatTargetG", TableInfo.Column("saturatedFatTargetG", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("cholesterolTargetMg", TableInfo.Column("cholesterolTargetMg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("isEstimate", TableInfo.Column("isEstimate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsNutritionGoalHistory.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysNutritionGoalHistory: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesNutritionGoalHistory: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesNutritionGoalHistory.add(TableInfo.Index("index_nutrition_goal_history_effectiveEpochDay", true, listOf("effectiveEpochDay"), listOf("ASC")))
        val _infoNutritionGoalHistory: TableInfo = TableInfo("nutrition_goal_history", _columnsNutritionGoalHistory, _foreignKeysNutritionGoalHistory, _indicesNutritionGoalHistory)
        val _existingNutritionGoalHistory: TableInfo = read(connection, "nutrition_goal_history")
        if (!_infoNutritionGoalHistory.equals(_existingNutritionGoalHistory)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |nutrition_goal_history(com.astra.app.data.local.entity.NutritionGoalHistoryEntity).
              | Expected:
              |""".trimMargin() + _infoNutritionGoalHistory + """
              |
              | Found:
              |""".trimMargin() + _existingNutritionGoalHistory)
        }
        val _columnsStepsLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsStepsLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStepsLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStepsLogs.put("steps", TableInfo.Column("steps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStepsLogs.put("source", TableInfo.Column("source", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsStepsLogs.put("updatedAt", TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysStepsLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesStepsLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesStepsLogs.add(TableInfo.Index("index_steps_logs_dateEpochDay", true, listOf("dateEpochDay"), listOf("ASC")))
        val _infoStepsLogs: TableInfo = TableInfo("steps_logs", _columnsStepsLogs, _foreignKeysStepsLogs, _indicesStepsLogs)
        val _existingStepsLogs: TableInfo = read(connection, "steps_logs")
        if (!_infoStepsLogs.equals(_existingStepsLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |steps_logs(com.astra.app.data.local.entity.StepsLogEntity).
              | Expected:
              |""".trimMargin() + _infoStepsLogs + """
              |
              | Found:
              |""".trimMargin() + _existingStepsLogs)
        }
        val _columnsWaterLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWaterLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWaterLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWaterLogs.put("amountMl", TableInfo.Column("amountMl", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWaterLogs.put("label", TableInfo.Column("label", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWaterLogs.put("loggedAt", TableInfo.Column("loggedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWaterLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWaterLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWaterLogs: TableInfo = TableInfo("water_logs", _columnsWaterLogs, _foreignKeysWaterLogs, _indicesWaterLogs)
        val _existingWaterLogs: TableInfo = read(connection, "water_logs")
        if (!_infoWaterLogs.equals(_existingWaterLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |water_logs(com.astra.app.data.local.entity.WaterLogEntity).
              | Expected:
              |""".trimMargin() + _infoWaterLogs + """
              |
              | Found:
              |""".trimMargin() + _existingWaterLogs)
        }
        val _columnsExercises: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsExercises.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("muscleGroup", TableInfo.Column("muscleGroup", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("equipment", TableInfo.Column("equipment", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("formCue", TableInfo.Column("formCue", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("isBodyweight", TableInfo.Column("isBodyweight", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("gifUrl", TableInfo.Column("gifUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("videoUrl", TableInfo.Column("videoUrl", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("localGifPath", TableInfo.Column("localGifPath", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsExercises.put("instructions", TableInfo.Column("instructions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysExercises: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesExercises: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoExercises: TableInfo = TableInfo("exercises", _columnsExercises, _foreignKeysExercises, _indicesExercises)
        val _existingExercises: TableInfo = read(connection, "exercises")
        if (!_infoExercises.equals(_existingExercises)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |exercises(com.astra.app.data.local.entity.ExerciseEntity).
              | Expected:
              |""".trimMargin() + _infoExercises + """
              |
              | Found:
              |""".trimMargin() + _existingExercises)
        }
        val _columnsWorkoutPlans: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWorkoutPlans.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutPlans.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutPlans.put("subtitle", TableInfo.Column("subtitle", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutPlans.put("exerciseNamesCsv", TableInfo.Column("exerciseNamesCsv", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutPlans.put("isHomeFriendly", TableInfo.Column("isHomeFriendly", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutPlans.put("scheduleDaysCsv", TableInfo.Column("scheduleDaysCsv", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWorkoutPlans: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWorkoutPlans: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWorkoutPlans: TableInfo = TableInfo("workout_plans", _columnsWorkoutPlans, _foreignKeysWorkoutPlans, _indicesWorkoutPlans)
        val _existingWorkoutPlans: TableInfo = read(connection, "workout_plans")
        if (!_infoWorkoutPlans.equals(_existingWorkoutPlans)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |workout_plans(com.astra.app.data.local.entity.WorkoutPlanEntity).
              | Expected:
              |""".trimMargin() + _infoWorkoutPlans + """
              |
              | Found:
              |""".trimMargin() + _existingWorkoutPlans)
        }
        val _columnsRoutineExercise: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRoutineExercise.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("planId", TableInfo.Column("planId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("exerciseId", TableInfo.Column("exerciseId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("nameSnapshot", TableInfo.Column("nameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("restSeconds", TableInfo.Column("restSeconds", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineExercise.put("repMode", TableInfo.Column("repMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRoutineExercise: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysRoutineExercise.add(TableInfo.ForeignKey("workout_plans", "CASCADE", "NO ACTION", listOf("planId"), listOf("id")))
        _foreignKeysRoutineExercise.add(TableInfo.ForeignKey("exercises", "SET NULL", "NO ACTION", listOf("exerciseId"), listOf("id")))
        val _indicesRoutineExercise: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesRoutineExercise.add(TableInfo.Index("index_routine_exercise_planId_position", true, listOf("planId", "position"), listOf("ASC", "ASC")))
        _indicesRoutineExercise.add(TableInfo.Index("index_routine_exercise_exerciseId", false, listOf("exerciseId"), listOf("ASC")))
        val _infoRoutineExercise: TableInfo = TableInfo("routine_exercise", _columnsRoutineExercise, _foreignKeysRoutineExercise, _indicesRoutineExercise)
        val _existingRoutineExercise: TableInfo = read(connection, "routine_exercise")
        if (!_infoRoutineExercise.equals(_existingRoutineExercise)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |routine_exercise(com.astra.app.data.local.entity.RoutineExerciseEntity).
              | Expected:
              |""".trimMargin() + _infoRoutineExercise + """
              |
              | Found:
              |""".trimMargin() + _existingRoutineExercise)
        }
        val _columnsRoutineSet: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsRoutineSet.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineSet.put("routineExerciseId", TableInfo.Column("routineExerciseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineSet.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineSet.put("kg", TableInfo.Column("kg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineSet.put("repsMin", TableInfo.Column("repsMin", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsRoutineSet.put("repsMax", TableInfo.Column("repsMax", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysRoutineSet: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysRoutineSet.add(TableInfo.ForeignKey("routine_exercise", "CASCADE", "NO ACTION", listOf("routineExerciseId"), listOf("id")))
        val _indicesRoutineSet: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesRoutineSet.add(TableInfo.Index("index_routine_set_routineExerciseId_position", true, listOf("routineExerciseId", "position"), listOf("ASC", "ASC")))
        val _infoRoutineSet: TableInfo = TableInfo("routine_set", _columnsRoutineSet, _foreignKeysRoutineSet, _indicesRoutineSet)
        val _existingRoutineSet: TableInfo = read(connection, "routine_set")
        if (!_infoRoutineSet.equals(_existingRoutineSet)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |routine_set(com.astra.app.data.local.entity.RoutineSetEntity).
              | Expected:
              |""".trimMargin() + _infoRoutineSet + """
              |
              | Found:
              |""".trimMargin() + _existingRoutineSet)
        }
        val _columnsWorkoutSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWorkoutSessions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("startedAt", TableInfo.Column("startedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("completedAt", TableInfo.Column("completedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("sourcePlanId", TableInfo.Column("sourcePlanId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("restTimerExerciseId", TableInfo.Column("restTimerExerciseId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("restTimerDeadlineMs", TableInfo.Column("restTimerDeadlineMs", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("ownerUserId", TableInfo.Column("ownerUserId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("gymName", TableInfo.Column("gymName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("photoLocalPath", TableInfo.Column("photoLocalPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("photoRemoteUrl", TableInfo.Column("photoRemoteUrl", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSessions.put("photoSyncStatus", TableInfo.Column("photoSyncStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWorkoutSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWorkoutSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoWorkoutSessions: TableInfo = TableInfo("workout_sessions", _columnsWorkoutSessions, _foreignKeysWorkoutSessions, _indicesWorkoutSessions)
        val _existingWorkoutSessions: TableInfo = read(connection, "workout_sessions")
        if (!_infoWorkoutSessions.equals(_existingWorkoutSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |workout_sessions(com.astra.app.data.local.entity.WorkoutSessionEntity).
              | Expected:
              |""".trimMargin() + _infoWorkoutSessions + """
              |
              | Found:
              |""".trimMargin() + _existingWorkoutSessions)
        }
        val _columnsSessionExercise: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSessionExercise.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("sessionId", TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("exerciseId", TableInfo.Column("exerciseId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("nameSnapshot", TableInfo.Column("nameSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("muscleGroup", TableInfo.Column("muscleGroup", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("equipmentSnapshot", TableInfo.Column("equipmentSnapshot", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("isBodyweight", TableInfo.Column("isBodyweight", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("restSeconds", TableInfo.Column("restSeconds", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionExercise.put("repMode", TableInfo.Column("repMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSessionExercise: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSessionExercise.add(TableInfo.ForeignKey("workout_sessions", "CASCADE", "NO ACTION", listOf("sessionId"), listOf("id")))
        _foreignKeysSessionExercise.add(TableInfo.ForeignKey("exercises", "SET NULL", "NO ACTION", listOf("exerciseId"), listOf("id")))
        val _indicesSessionExercise: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSessionExercise.add(TableInfo.Index("index_session_exercise_sessionId_position", true, listOf("sessionId", "position"), listOf("ASC", "ASC")))
        _indicesSessionExercise.add(TableInfo.Index("index_session_exercise_exerciseId", false, listOf("exerciseId"), listOf("ASC")))
        val _infoSessionExercise: TableInfo = TableInfo("session_exercise", _columnsSessionExercise, _foreignKeysSessionExercise, _indicesSessionExercise)
        val _existingSessionExercise: TableInfo = read(connection, "session_exercise")
        if (!_infoSessionExercise.equals(_existingSessionExercise)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |session_exercise(com.astra.app.data.local.entity.SessionExerciseEntity).
              | Expected:
              |""".trimMargin() + _infoSessionExercise + """
              |
              | Found:
              |""".trimMargin() + _existingSessionExercise)
        }
        val _columnsSessionSet: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSessionSet.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("sessionExerciseId", TableInfo.Column("sessionExerciseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("targetKg", TableInfo.Column("targetKg", "REAL", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("targetRepsMin", TableInfo.Column("targetRepsMin", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("targetRepsMax", TableInfo.Column("targetRepsMax", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("draftKgText", TableInfo.Column("draftKgText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("draftRepsText", TableInfo.Column("draftRepsText", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSessionSet.put("isCompleted", TableInfo.Column("isCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSessionSet: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysSessionSet.add(TableInfo.ForeignKey("session_exercise", "CASCADE", "NO ACTION", listOf("sessionExerciseId"), listOf("id")))
        val _indicesSessionSet: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSessionSet.add(TableInfo.Index("index_session_set_sessionExerciseId_position", true, listOf("sessionExerciseId", "position"), listOf("ASC", "ASC")))
        val _infoSessionSet: TableInfo = TableInfo("session_set", _columnsSessionSet, _foreignKeysSessionSet, _indicesSessionSet)
        val _existingSessionSet: TableInfo = read(connection, "session_set")
        if (!_infoSessionSet.equals(_existingSessionSet)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |session_set(com.astra.app.data.local.entity.SessionSetEntity).
              | Expected:
              |""".trimMargin() + _infoSessionSet + """
              |
              | Found:
              |""".trimMargin() + _existingSessionSet)
        }
        val _columnsWorkoutSets: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsWorkoutSets.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("sessionId", TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("exerciseId", TableInfo.Column("exerciseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("exerciseName", TableInfo.Column("exerciseName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("muscleGroup", TableInfo.Column("muscleGroup", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("setNumber", TableInfo.Column("setNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("reps", TableInfo.Column("reps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("weightKg", TableInfo.Column("weightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("rpe", TableInfo.Column("rpe", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("isPersonalRecord", TableInfo.Column("isPersonalRecord", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("prDetail", TableInfo.Column("prDetail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("loggedAt", TableInfo.Column("loggedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsWorkoutSets.put("sessionSetId", TableInfo.Column("sessionSetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysWorkoutSets: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesWorkoutSets: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesWorkoutSets.add(TableInfo.Index("index_workout_sets_sessionSetId", true, listOf("sessionSetId"), listOf("ASC")))
        val _infoWorkoutSets: TableInfo = TableInfo("workout_sets", _columnsWorkoutSets, _foreignKeysWorkoutSets, _indicesWorkoutSets)
        val _existingWorkoutSets: TableInfo = read(connection, "workout_sets")
        if (!_infoWorkoutSets.equals(_existingWorkoutSets)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |workout_sets(com.astra.app.data.local.entity.WorkoutSetEntity).
              | Expected:
              |""".trimMargin() + _infoWorkoutSets + """
              |
              | Found:
              |""".trimMargin() + _existingWorkoutSets)
        }
        val _columnsPersonalRecords: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPersonalRecords.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("exerciseId", TableInfo.Column("exerciseId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("exerciseName", TableInfo.Column("exerciseName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("sessionId", TableInfo.Column("sessionId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("weightKg", TableInfo.Column("weightKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("reps", TableInfo.Column("reps", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("estimatedOneRmKg", TableInfo.Column("estimatedOneRmKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("volumeKg", TableInfo.Column("volumeKg", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("prDetail", TableInfo.Column("prDetail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("achievedAt", TableInfo.Column("achievedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPersonalRecords.put("sessionSetId", TableInfo.Column("sessionSetId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPersonalRecords: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPersonalRecords: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPersonalRecords.add(TableInfo.Index("index_personal_records_exerciseId", false, listOf("exerciseId"), listOf("ASC")))
        _indicesPersonalRecords.add(TableInfo.Index("index_personal_records_sessionId", false, listOf("sessionId"), listOf("ASC")))
        val _infoPersonalRecords: TableInfo = TableInfo("personal_records", _columnsPersonalRecords, _foreignKeysPersonalRecords, _indicesPersonalRecords)
        val _existingPersonalRecords: TableInfo = read(connection, "personal_records")
        if (!_infoPersonalRecords.equals(_existingPersonalRecords)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |personal_records(com.astra.app.data.local.entity.PersonalRecordEntity).
              | Expected:
              |""".trimMargin() + _infoPersonalRecords + """
              |
              | Found:
              |""".trimMargin() + _existingPersonalRecords)
        }
        val _columnsMoodLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMoodLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMoodLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMoodLogs.put("moodScore", TableInfo.Column("moodScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMoodLogs.put("stressLevel", TableInfo.Column("stressLevel", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMoodLogs.put("energyLevel", TableInfo.Column("energyLevel", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMoodLogs.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMoodLogs.put("loggedAt", TableInfo.Column("loggedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMoodLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesMoodLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoMoodLogs: TableInfo = TableInfo("mood_logs", _columnsMoodLogs, _foreignKeysMoodLogs, _indicesMoodLogs)
        val _existingMoodLogs: TableInfo = read(connection, "mood_logs")
        if (!_infoMoodLogs.equals(_existingMoodLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |mood_logs(com.astra.app.data.local.entity.MoodLogEntity).
              | Expected:
              |""".trimMargin() + _infoMoodLogs + """
              |
              | Found:
              |""".trimMargin() + _existingMoodLogs)
        }
        val _columnsJournalEntries: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsJournalEntries.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournalEntries.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournalEntries.put("entryType", TableInfo.Column("entryType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournalEntries.put("prompt", TableInfo.Column("prompt", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournalEntries.put("content", TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsJournalEntries.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysJournalEntries: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesJournalEntries: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoJournalEntries: TableInfo = TableInfo("journal_entries", _columnsJournalEntries, _foreignKeysJournalEntries, _indicesJournalEntries)
        val _existingJournalEntries: TableInfo = read(connection, "journal_entries")
        if (!_infoJournalEntries.equals(_existingJournalEntries)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |journal_entries(com.astra.app.data.local.entity.JournalEntryEntity).
              | Expected:
              |""".trimMargin() + _infoJournalEntries + """
              |
              | Found:
              |""".trimMargin() + _existingJournalEntries)
        }
        val _columnsSleepLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSleepLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("durationHours", TableInfo.Column("durationHours", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("qualityRating", TableInfo.Column("qualityRating", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("bedtimeLabel", TableInfo.Column("bedtimeLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("wakeTimeLabel", TableInfo.Column("wakeTimeLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("factorsCsv", TableInfo.Column("factorsCsv", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("loggedAt", TableInfo.Column("loggedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("dateKey", TableInfo.Column("dateKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("bedtimeMillis", TableInfo.Column("bedtimeMillis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSleepLogs.put("wakeTimeMillis", TableInfo.Column("wakeTimeMillis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSleepLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSleepLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesSleepLogs.add(TableInfo.Index("index_sleep_logs_dateEpochDay", false, listOf("dateEpochDay"), listOf("ASC")))
        val _infoSleepLogs: TableInfo = TableInfo("sleep_logs", _columnsSleepLogs, _foreignKeysSleepLogs, _indicesSleepLogs)
        val _existingSleepLogs: TableInfo = read(connection, "sleep_logs")
        if (!_infoSleepLogs.equals(_existingSleepLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |sleep_logs(com.astra.app.data.local.entity.SleepLogEntity).
              | Expected:
              |""".trimMargin() + _infoSleepLogs + """
              |
              | Found:
              |""".trimMargin() + _existingSleepLogs)
        }
        val _columnsHabits: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHabits.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("routineTime", TableInfo.Column("routineTime", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("stackAnchor", TableInfo.Column("stackAnchor", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabits.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHabits: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHabits: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoHabits: TableInfo = TableInfo("habits", _columnsHabits, _foreignKeysHabits, _indicesHabits)
        val _existingHabits: TableInfo = read(connection, "habits")
        if (!_infoHabits.equals(_existingHabits)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |habits(com.astra.app.data.local.entity.HabitEntity).
              | Expected:
              |""".trimMargin() + _infoHabits + """
              |
              | Found:
              |""".trimMargin() + _existingHabits)
        }
        val _columnsHabitLogs: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsHabitLogs.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabitLogs.put("habitId", TableInfo.Column("habitId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabitLogs.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabitLogs.put("completedAt", TableInfo.Column("completedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabitLogs.put("dateKey", TableInfo.Column("dateKey", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsHabitLogs.put("completed", TableInfo.Column("completed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysHabitLogs: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesHabitLogs: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesHabitLogs.add(TableInfo.Index("index_habit_logs_habitId_dateKey", false, listOf("habitId", "dateKey"), listOf("ASC", "ASC")))
        val _infoHabitLogs: TableInfo = TableInfo("habit_logs", _columnsHabitLogs, _foreignKeysHabitLogs, _indicesHabitLogs)
        val _existingHabitLogs: TableInfo = read(connection, "habit_logs")
        if (!_infoHabitLogs.equals(_existingHabitLogs)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |habit_logs(com.astra.app.data.local.entity.HabitLogEntity).
              | Expected:
              |""".trimMargin() + _infoHabitLogs + """
              |
              | Found:
              |""".trimMargin() + _existingHabitLogs)
        }
        val _columnsTaskCategories: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTaskCategories.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskCategories.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskCategories.put("colorHex", TableInfo.Column("colorHex", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskCategories.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskCategories.put("isSystemSeed", TableInfo.Column("isSystemSeed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTaskCategories: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesTaskCategories: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTaskCategories.add(TableInfo.Index("index_task_categories_position", false, listOf("position"), listOf("ASC")))
        _indicesTaskCategories.add(TableInfo.Index("index_task_categories_name", true, listOf("name"), listOf("ASC")))
        val _infoTaskCategories: TableInfo = TableInfo("task_categories", _columnsTaskCategories, _foreignKeysTaskCategories, _indicesTaskCategories)
        val _existingTaskCategories: TableInfo = read(connection, "task_categories")
        if (!_infoTaskCategories.equals(_existingTaskCategories)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |task_categories(com.astra.app.data.local.entity.TaskCategoryEntity).
              | Expected:
              |""".trimMargin() + _infoTaskCategories + """
              |
              | Found:
              |""".trimMargin() + _existingTaskCategories)
        }
        val _columnsTasks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTasks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("priority", TableInfo.Column("priority", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("dueEpochDay", TableInfo.Column("dueEpochDay", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("isCompleted", TableInfo.Column("isCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("completedAt", TableInfo.Column("completedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("categoryId", TableInfo.Column("categoryId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("dueMinuteOfDay", TableInfo.Column("dueMinuteOfDay", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("isFlagged", TableInfo.Column("isFlagged", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("flagColorHex", TableInfo.Column("flagColorHex", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("reminderAtMillis", TableInfo.Column("reminderAtMillis", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("reminderOffsetMinutes", TableInfo.Column("reminderOffsetMinutes", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTasks.put("parentTaskId", TableInfo.Column("parentTaskId", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTasks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysTasks.add(TableInfo.ForeignKey("task_categories", "SET NULL", "NO ACTION", listOf("categoryId"), listOf("id")))
        val _indicesTasks: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTasks.add(TableInfo.Index("index_tasks_categoryId", false, listOf("categoryId"), listOf("ASC")))
        _indicesTasks.add(TableInfo.Index("index_tasks_dueEpochDay", false, listOf("dueEpochDay"), listOf("ASC")))
        _indicesTasks.add(TableInfo.Index("index_tasks_completedAt", false, listOf("completedAt"), listOf("ASC")))
        _indicesTasks.add(TableInfo.Index("index_tasks_isFlagged", false, listOf("isFlagged"), listOf("ASC")))
        val _infoTasks: TableInfo = TableInfo("tasks", _columnsTasks, _foreignKeysTasks, _indicesTasks)
        val _existingTasks: TableInfo = read(connection, "tasks")
        if (!_infoTasks.equals(_existingTasks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |tasks(com.astra.app.data.local.entity.TaskEntity).
              | Expected:
              |""".trimMargin() + _infoTasks + """
              |
              | Found:
              |""".trimMargin() + _existingTasks)
        }
        val _columnsTaskSubtasks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsTaskSubtasks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskSubtasks.put("taskId", TableInfo.Column("taskId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskSubtasks.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskSubtasks.put("position", TableInfo.Column("position", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskSubtasks.put("isCompleted", TableInfo.Column("isCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsTaskSubtasks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysTaskSubtasks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysTaskSubtasks.add(TableInfo.ForeignKey("tasks", "CASCADE", "NO ACTION", listOf("taskId"), listOf("id")))
        val _indicesTaskSubtasks: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesTaskSubtasks.add(TableInfo.Index("index_task_subtasks_taskId_position", false, listOf("taskId", "position"), listOf("ASC", "ASC")))
        val _infoTaskSubtasks: TableInfo = TableInfo("task_subtasks", _columnsTaskSubtasks, _foreignKeysTaskSubtasks, _indicesTaskSubtasks)
        val _existingTaskSubtasks: TableInfo = read(connection, "task_subtasks")
        if (!_infoTaskSubtasks.equals(_existingTaskSubtasks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |task_subtasks(com.astra.app.data.local.entity.TaskSubTaskEntity).
              | Expected:
              |""".trimMargin() + _infoTaskSubtasks + """
              |
              | Found:
              |""".trimMargin() + _existingTaskSubtasks)
        }
        val _columnsGoals: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGoals.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoals.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoals.put("category", TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoals.put("targetEpochDay", TableInfo.Column("targetEpochDay", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoals.put("notes", TableInfo.Column("notes", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoals.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGoals: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGoals: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoGoals: TableInfo = TableInfo("goals", _columnsGoals, _foreignKeysGoals, _indicesGoals)
        val _existingGoals: TableInfo = read(connection, "goals")
        if (!_infoGoals.equals(_existingGoals)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |goals(com.astra.app.data.local.entity.GoalEntity).
              | Expected:
              |""".trimMargin() + _infoGoals + """
              |
              | Found:
              |""".trimMargin() + _existingGoals)
        }
        val _columnsGoalSubtasks: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGoalSubtasks.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoalSubtasks.put("goalId", TableInfo.Column("goalId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoalSubtasks.put("title", TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoalSubtasks.put("isCompleted", TableInfo.Column("isCompleted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGoalSubtasks.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGoalSubtasks: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGoalSubtasks: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoGoalSubtasks: TableInfo = TableInfo("goal_subtasks", _columnsGoalSubtasks, _foreignKeysGoalSubtasks, _indicesGoalSubtasks)
        val _existingGoalSubtasks: TableInfo = read(connection, "goal_subtasks")
        if (!_infoGoalSubtasks.equals(_existingGoalSubtasks)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |goal_subtasks(com.astra.app.data.local.entity.GoalSubTaskEntity).
              | Expected:
              |""".trimMargin() + _infoGoalSubtasks + """
              |
              | Found:
              |""".trimMargin() + _existingGoalSubtasks)
        }
        val _columnsFocusSessions: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsFocusSessions.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFocusSessions.put("dateEpochDay", TableInfo.Column("dateEpochDay", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFocusSessions.put("label", TableInfo.Column("label", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFocusSessions.put("durationMinutes", TableInfo.Column("durationMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsFocusSessions.put("completedAt", TableInfo.Column("completedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysFocusSessions: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesFocusSessions: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoFocusSessions: TableInfo = TableInfo("focus_sessions", _columnsFocusSessions, _foreignKeysFocusSessions, _indicesFocusSessions)
        val _existingFocusSessions: TableInfo = read(connection, "focus_sessions")
        if (!_infoFocusSessions.equals(_existingFocusSessions)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |focus_sessions(com.astra.app.data.local.entity.FocusSessionEntity).
              | Expected:
              |""".trimMargin() + _infoFocusSessions + """
              |
              | Found:
              |""".trimMargin() + _existingFocusSessions)
        }
        val _columnsQuickNotes: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsQuickNotes.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuickNotes.put("content", TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuickNotes.put("isPinned", TableInfo.Column("isPinned", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsQuickNotes.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysQuickNotes: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesQuickNotes: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoQuickNotes: TableInfo = TableInfo("quick_notes", _columnsQuickNotes, _foreignKeysQuickNotes, _indicesQuickNotes)
        val _existingQuickNotes: TableInfo = read(connection, "quick_notes")
        if (!_infoQuickNotes.equals(_existingQuickNotes)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |quick_notes(com.astra.app.data.local.entity.QuickNoteEntity).
              | Expected:
              |""".trimMargin() + _infoQuickNotes + """
              |
              | Found:
              |""".trimMargin() + _existingQuickNotes)
        }
        val _columnsAiMessages: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAiMessages.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAiMessages.put("role", TableInfo.Column("role", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAiMessages.put("content", TableInfo.Column("content", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAiMessages.put("sourceLabel", TableInfo.Column("sourceLabel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAiMessages.put("createdAt", TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAiMessages: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAiMessages: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAiMessages: TableInfo = TableInfo("ai_messages", _columnsAiMessages, _foreignKeysAiMessages, _indicesAiMessages)
        val _existingAiMessages: TableInfo = read(connection, "ai_messages")
        if (!_infoAiMessages.equals(_existingAiMessages)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |ai_messages(com.astra.app.data.local.entity.AiMessageEntity).
              | Expected:
              |""".trimMargin() + _infoAiMessages + """
              |
              | Found:
              |""".trimMargin() + _existingAiMessages)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "user_profile", "weight_logs", "food_items", "food_logs", "saved_meals", "saved_meal_items", "authored_recipes", "recipe_ingredients", "exercise_energy_logs", "nutrition_goal_history", "steps_logs", "water_logs", "exercises", "workout_plans", "routine_exercise", "routine_set", "workout_sessions", "session_exercise", "session_set", "workout_sets", "personal_records", "mood_logs", "journal_entries", "sleep_logs", "habits", "habit_logs", "task_categories", "tasks", "task_subtasks", "goals", "goal_subtasks", "focus_sessions", "quick_notes", "ai_messages")
  }

  public override fun clearAllTables() {
    super.performClear(true, "user_profile", "weight_logs", "food_items", "food_logs", "saved_meals", "saved_meal_items", "authored_recipes", "recipe_ingredients", "exercise_energy_logs", "nutrition_goal_history", "steps_logs", "water_logs", "exercises", "workout_plans", "routine_exercise", "routine_set", "workout_sessions", "session_exercise", "session_set", "workout_sets", "personal_records", "mood_logs", "journal_entries", "sleep_logs", "habits", "habit_logs", "task_categories", "tasks", "task_subtasks", "goals", "goal_subtasks", "focus_sessions", "quick_notes", "ai_messages")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(ProfileDao::class, ProfileDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(WeightDao::class, WeightDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(NutritionDao::class, NutritionDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(HydrationDao::class, HydrationDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(WorkoutDao::class, WorkoutDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(WellnessDao::class, WellnessDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(ProductivityDao::class, ProductivityDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(AiDao::class, AiDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun profileDao(): ProfileDao = _profileDao.value

  public override fun weightDao(): WeightDao = _weightDao.value

  public override fun nutritionDao(): NutritionDao = _nutritionDao.value

  public override fun hydrationDao(): HydrationDao = _hydrationDao.value

  public override fun workoutDao(): WorkoutDao = _workoutDao.value

  public override fun wellnessDao(): WellnessDao = _wellnessDao.value

  public override fun productivityDao(): ProductivityDao = _productivityDao.value

  public override fun aiDao(): AiDao = _aiDao.value
}
