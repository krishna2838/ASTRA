package com.astra.app.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.util.concurrent.ConcurrentHashMap
import com.astra.app.data.local.dao.AiDao
import com.astra.app.data.local.dao.HydrationDao
import com.astra.app.data.local.dao.NutritionDao
import com.astra.app.data.local.dao.ProductivityDao
import com.astra.app.data.local.dao.ProfileDao
import com.astra.app.data.local.dao.WeightDao
import com.astra.app.data.local.dao.WellnessDao
import com.astra.app.data.local.dao.WorkoutDao
import com.astra.app.data.local.entity.AiMessageEntity
import com.astra.app.data.local.entity.AuthoredRecipeEntity
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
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
import com.astra.app.data.local.entity.SavedMealEntity
import com.astra.app.data.local.entity.SavedMealItemEntity
import com.astra.app.data.local.entity.SessionExerciseEntity
import com.astra.app.data.local.entity.SessionSetEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.StepsLogEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskSubTaskEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.remote.UserSessionManager

@Database(
    entities = [
        UserProfileEntity::class,
        WeightLogEntity::class,
        FoodItemEntity::class,
        FoodLogEntity::class,
        SavedMealEntity::class,
        SavedMealItemEntity::class,
        AuthoredRecipeEntity::class,
        RecipeIngredientEntity::class,
        ExerciseEnergyEntity::class,
        NutritionGoalHistoryEntity::class,
        StepsLogEntity::class,
        WaterLogEntity::class,
        ExerciseEntity::class,
        WorkoutPlanEntity::class,
        RoutineExerciseEntity::class,
        RoutineSetEntity::class,
        WorkoutSessionEntity::class,
        SessionExerciseEntity::class,
        SessionSetEntity::class,
        WorkoutSetEntity::class,
        PersonalRecordEntity::class,
        MoodLogEntity::class,
        JournalEntryEntity::class,
        SleepLogEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        TaskCategoryEntity::class,
        TaskEntity::class,
        TaskSubTaskEntity::class,
        GoalEntity::class,
        GoalSubTaskEntity::class,
        FocusSessionEntity::class,
        QuickNoteEntity::class,
        AiMessageEntity::class
    ],
    version = 12,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AstraDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun weightDao(): WeightDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun hydrationDao(): HydrationDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun wellnessDao(): WellnessDao
    abstract fun productivityDao(): ProductivityDao
    abstract fun aiDao(): AiDao

    companion object {
        private val registry = UserDatabaseRegistry<AstraDatabase>(
            isOpen = { it.isOpen },
            closeFn = { db -> runCatching { db.close() } }
        )

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN sleepTargetHours REAL NOT NULL DEFAULT 8.0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN windDownRemindersEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN windDownHour INTEGER NOT NULL DEFAULT 22")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN windDownMinute INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mood_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `moodScore` INTEGER NOT NULL,
                        `stressLevel` INTEGER NOT NULL,
                        `energyLevel` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `loggedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `journal_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `entryType` TEXT NOT NULL,
                        `prompt` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sleep_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `durationHours` REAL NOT NULL,
                        `qualityRating` INTEGER NOT NULL,
                        `bedtimeLabel` TEXT NOT NULL,
                        `wakeTimeLabel` TEXT NOT NULL,
                        `factorsCsv` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `loggedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habits` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `routineTime` TEXT NOT NULL,
                        `stackAnchor` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `habitId` INTEGER NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `priority` TEXT NOT NULL,
                        `dueEpochDay` INTEGER,
                        `isCompleted` INTEGER NOT NULL,
                        `completedAt` INTEGER,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `goals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `targetEpochDay` INTEGER,
                        `notes` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `goal_subtasks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `goalId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `focus_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `label` TEXT NOT NULL,
                        `durationMinutes` INTEGER NOT NULL,
                        `completedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quick_notes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `content` TEXT NOT NULL,
                        `isPinned` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_messages` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `role` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `sourceLabel` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE food_items ADD COLUMN barcode TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_items ADD COLUMN source TEXT NOT NULL DEFAULT 'SEED'")
                db.execSQL("ALTER TABLE food_items ADD COLUMN imageUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_items ADD COLUMN localPhotoPath TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE food_logs ADD COLUMN imageUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE food_logs ADD COLUMN localPhotoPath TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE exercises ADD COLUMN gifUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN videoUrl TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN localGifPath TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE exercises ADD COLUMN instructions TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `routine_exercise` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `exerciseId` INTEGER,
                        `nameSnapshot` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        `restSeconds` INTEGER,
                        `note` TEXT NOT NULL,
                        `repMode` TEXT NOT NULL,
                        FOREIGN KEY(`planId`) REFERENCES `workout_plans`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_exercise_planId_position` ON `routine_exercise` (`planId`, `position`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_routine_exercise_exerciseId` ON `routine_exercise` (`exerciseId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `routine_set` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `routineExerciseId` INTEGER NOT NULL,
                        `position` INTEGER NOT NULL,
                        `kg` REAL,
                        `repsMin` INTEGER,
                        `repsMax` INTEGER,
                        FOREIGN KEY(`routineExerciseId`) REFERENCES `routine_exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_routine_set_routineExerciseId_position` ON `routine_set` (`routineExerciseId`, `position`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `session_exercise` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionId` INTEGER NOT NULL,
                        `exerciseId` INTEGER,
                        `nameSnapshot` TEXT NOT NULL,
                        `muscleGroup` TEXT NOT NULL,
                        `equipmentSnapshot` TEXT NOT NULL,
                        `isBodyweight` INTEGER NOT NULL,
                        `position` INTEGER NOT NULL,
                        `restSeconds` INTEGER,
                        `note` TEXT NOT NULL,
                        `repMode` TEXT NOT NULL,
                        FOREIGN KEY(`sessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`exerciseId`) REFERENCES `exercises`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_session_exercise_sessionId_position` ON `session_exercise` (`sessionId`, `position`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_session_exercise_exerciseId` ON `session_exercise` (`exerciseId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `session_set` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `sessionExerciseId` INTEGER NOT NULL,
                        `position` INTEGER NOT NULL,
                        `targetKg` REAL,
                        `targetRepsMin` INTEGER,
                        `targetRepsMax` INTEGER,
                        `draftKgText` TEXT NOT NULL,
                        `draftRepsText` TEXT NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        FOREIGN KEY(`sessionExerciseId`) REFERENCES `session_exercise`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_session_set_sessionExerciseId_position` ON `session_set` (`sessionExerciseId`, `position`)"
                )

                db.execSQL("ALTER TABLE `workout_sessions` ADD COLUMN `sourcePlanId` INTEGER")
                db.execSQL("ALTER TABLE `workout_sessions` ADD COLUMN `restTimerExerciseId` INTEGER")
                db.execSQL("ALTER TABLE `workout_sessions` ADD COLUMN `restTimerDeadlineMs` INTEGER")

                db.execSQL("ALTER TABLE `workout_sets` ADD COLUMN `sessionSetId` INTEGER")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_workout_sets_sessionSetId` ON `workout_sets` (`sessionSetId`)"
                )

                // Build normalized catalog lookup map (lowercase trimmed name -> unique id or null if ambiguous)
                val catalogMatches = mutableMapOf<String, MutableList<Long>>()
                db.query("SELECT id, name FROM exercises").use { cur ->
                    while (cur.moveToNext()) {
                        val exId = cur.getLong(0)
                        val normName = cur.getString(1).trim().lowercase()
                        catalogMatches.getOrPut(normName) { mutableListOf() }.add(exId)
                    }
                }

                // Backfill legacy workout_plans CSV prescriptions into routine_exercise + 1 blank routine_set each
                val plans = mutableListOf<Pair<Long, String>>()
                db.query("SELECT id, exerciseNamesCsv FROM workout_plans ORDER BY id ASC").use { cur ->
                    while (cur.moveToNext()) {
                        plans.add(cur.getLong(0) to cur.getString(1))
                    }
                }
                for ((planId, csv) in plans) {
                    val tokens = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    tokens.forEachIndexed { pos, rawName ->
                        val candidates = catalogMatches[rawName.lowercase()].orEmpty()
                        val matchedId: Long? = if (candidates.size == 1) candidates.first() else null

                        val reCv = ContentValues().apply {
                            put("planId", planId)
                            if (matchedId != null) put("exerciseId", matchedId) else putNull("exerciseId")
                            put("nameSnapshot", rawName)
                            put("position", pos)
                            put("restSeconds", 90)
                            put("note", "")
                            put("repMode", "FIXED")
                        }
                        val reId = db.insert("routine_exercise", SQLiteDatabase.CONFLICT_ABORT, reCv)

                        val rsCv = ContentValues().apply {
                            put("routineExerciseId", reId)
                            put("position", 0)
                            putNull("kg")
                            putNull("repsMin")
                            putNull("repsMax")
                        }
                        db.insert("routine_set", SQLiteDatabase.CONFLICT_ABORT, rsCv)
                    }
                }

                // Reconstruct session_exercise & session_set rows for any active v5 session from stored workout_sets
                val activeIds = mutableListOf<Long>()
                db.query("SELECT id FROM workout_sessions WHERE completedAt IS NULL").use { cur ->
                    while (cur.moveToNext()) {
                        activeIds.add(cur.getLong(0))
                    }
                }
                val exDetails = mutableMapOf<Long, Triple<String, String, Boolean>>()
                db.query("SELECT id, equipment, isBodyweight FROM exercises").use { cur ->
                    while (cur.moveToNext()) {
                        exDetails[cur.getLong(0)] = Triple(
                            cur.getString(1),
                            cur.getString(1),
                            cur.getInt(2) != 0
                        )
                    }
                }
                for (sessionId in activeIds) {
                    data class OldSetRow(
                        val id: Long,
                        val exerciseId: Long,
                        val exerciseName: String,
                        val muscleGroup: String,
                        val reps: Int,
                        val weightKg: Double
                    )
                    val rows = mutableListOf<OldSetRow>()
                    db.query(
                        "SELECT id, exerciseId, exerciseName, muscleGroup, reps, weightKg FROM workout_sets WHERE sessionId = ? ORDER BY loggedAt ASC, id ASC",
                        arrayOf(sessionId.toString())
                    ).use { cur ->
                        while (cur.moveToNext()) {
                            rows.add(
                                OldSetRow(
                                    id = cur.getLong(0),
                                    exerciseId = cur.getLong(1),
                                    exerciseName = cur.getString(2),
                                    muscleGroup = cur.getString(3),
                                    reps = cur.getInt(4),
                                    weightKg = cur.getDouble(5)
                                )
                            )
                        }
                    }
                    val grouped = linkedMapOf<Long, MutableList<OldSetRow>>()
                    for (r in rows) {
                        grouped.getOrPut(r.exerciseId) { mutableListOf() }.add(r)
                    }
                    var exPos = 0
                    for ((exId, exSets) in grouped) {
                        val first = exSets.first()
                        val details = exDetails[exId]
                        val linkedCatalogId: Long? = if (details != null) exId else null
                        val seCv = ContentValues().apply {
                            put("sessionId", sessionId)
                            if (linkedCatalogId != null) put("exerciseId", linkedCatalogId) else putNull("exerciseId")
                            put("nameSnapshot", first.exerciseName)
                            put("muscleGroup", first.muscleGroup)
                            put("equipmentSnapshot", details?.first ?: "")
                            put("isBodyweight", if (details?.third == true) 1 else 0)
                            put("position", exPos++)
                            put("restSeconds", 90)
                            put("note", "")
                            put("repMode", "FIXED")
                        }
                        val seId = db.insert("session_exercise", SQLiteDatabase.CONFLICT_ABORT, seCv)
                        exSets.forEachIndexed { setPos, setRow ->
                            val kgStr = if (setRow.weightKg % 1.0 == 0.0) {
                                setRow.weightKg.toInt().toString()
                            } else {
                                setRow.weightKg.toString()
                            }
                            val ssCv = ContentValues().apply {
                                put("sessionExerciseId", seId)
                                put("position", setPos)
                                putNull("targetKg")
                                putNull("targetRepsMin")
                                putNull("targetRepsMax")
                                put("draftKgText", kgStr)
                                put("draftRepsText", setRow.reps.toString())
                                put("isCompleted", 1)
                            }
                            val ssId = db.insert("session_set", SQLiteDatabase.CONFLICT_ABORT, ssCv)
                            db.execSQL(
                                "UPDATE workout_sets SET sessionSetId = ? WHERE id = ?",
                                arrayOf(ssId, setRow.id)
                            )
                        }
                    }
                }
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `task_categories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `colorHex` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        `isSystemSeed` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_categories_position` ON `task_categories` (`position`)")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_task_categories_name` ON `task_categories` (`name`)")

                db.execSQL(
                    """
                    INSERT OR IGNORE INTO `task_categories` (`name`, `colorHex`, `position`, `isSystemSeed`)
                    VALUES
                        ('Work', '#006AB9', 0, 1),
                        ('Personal', '#0D9488', 1, 1),
                        ('Wishlist', '#7C3AED', 2, 1),
                        ('Birthday', '#DB2777', 3, 1)
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasks_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `priority` TEXT NOT NULL,
                        `dueEpochDay` INTEGER,
                        `isCompleted` INTEGER NOT NULL,
                        `completedAt` INTEGER,
                        `createdAt` INTEGER NOT NULL,
                        `categoryId` INTEGER,
                        `dueMinuteOfDay` INTEGER,
                        `isFlagged` INTEGER NOT NULL,
                        `flagColorHex` TEXT NOT NULL,
                        `reminderAtMillis` INTEGER,
                        `reminderOffsetMinutes` INTEGER,
                        `notes` TEXT NOT NULL,
                        `parentTaskId` INTEGER,
                        FOREIGN KEY(`categoryId`) REFERENCES `task_categories`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO `tasks_new` (
                        `id`, `title`, `priority`, `dueEpochDay`, `isCompleted`, `completedAt`, `createdAt`,
                        `categoryId`, `dueMinuteOfDay`, `isFlagged`, `flagColorHex`,
                        `reminderAtMillis`, `reminderOffsetMinutes`, `notes`, `parentTaskId`
                    )
                    SELECT
                        `id`, `title`, `priority`, `dueEpochDay`, `isCompleted`, `completedAt`, `createdAt`,
                        NULL, NULL, 0, '', NULL, NULL, '', NULL
                    FROM `tasks`
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE `tasks`")
                db.execSQL("ALTER TABLE `tasks_new` RENAME TO `tasks`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_categoryId` ON `tasks` (`categoryId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_dueEpochDay` ON `tasks` (`dueEpochDay`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_completedAt` ON `tasks` (`completedAt`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_tasks_isFlagged` ON `tasks` (`isFlagged`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `task_subtasks` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `taskId` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        `isCompleted` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`taskId`) REFERENCES `tasks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_subtasks_taskId_position` ON `task_subtasks` (`taskId`, `position`)")
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `weight_logs` ADD COLUMN `photoPath` TEXT NOT NULL DEFAULT ''")

                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `saturatedFatG` REAL")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `polyFatG` REAL")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `monoFatG` REAL")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `transFatG` REAL")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `cholesterolMg` REAL")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `isCustomFood` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `isVerified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `food_items` ADD COLUMN `nutrientPresenceFlags` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "UPDATE `food_items` SET `isVerified` = 1, `nutrientPresenceFlags` = 'FIB,SUG,NA' WHERE `source` = 'SEED'"
                )

                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `saturatedFatG` REAL")
                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `polyFatG` REAL")
                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `monoFatG` REAL")
                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `transFatG` REAL")
                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `cholesterolMg` REAL")
                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `nutrientPresenceFlags` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `food_logs` ADD COLUMN `sourceTag` TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_food_logs_dateEpochDay_mealType` ON `food_logs` (`dateEpochDay`, `mealType`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_meals` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `saved_meal_items` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `savedMealId` INTEGER NOT NULL,
                        `foodItemId` INTEGER,
                        `position` INTEGER NOT NULL,
                        `foodName` TEXT NOT NULL,
                        `servingLabel` TEXT NOT NULL,
                        `servings` REAL NOT NULL,
                        `baseCalories` INTEGER NOT NULL,
                        `baseProteinG` REAL NOT NULL,
                        `baseCarbsG` REAL NOT NULL,
                        `baseFatG` REAL NOT NULL,
                        `baseFiberG` REAL NOT NULL,
                        `baseSugarG` REAL NOT NULL,
                        `baseSodiumMg` INTEGER NOT NULL,
                        `baseSaturatedFatG` REAL,
                        `basePolyFatG` REAL,
                        `baseMonoFatG` REAL,
                        `baseTransFatG` REAL,
                        `baseCholesterolMg` REAL,
                        `nutrientPresenceFlags` TEXT NOT NULL,
                        `imageUrl` TEXT NOT NULL,
                        `localPhotoPath` TEXT NOT NULL,
                        FOREIGN KEY(`savedMealId`) REFERENCES `saved_meals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`foodItemId`) REFERENCES `food_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_saved_meal_items_savedMealId_position` ON `saved_meal_items` (`savedMealId`, `position`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_saved_meal_items_foodItemId` ON `saved_meal_items` (`foodItemId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `authored_recipes` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `name` TEXT NOT NULL,
                        `catalogFoodId` INTEGER,
                        `yieldServings` REAL NOT NULL,
                        `servingLabel` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `localPhotoPath` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        FOREIGN KEY(`catalogFoodId`) REFERENCES `food_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_authored_recipes_catalogFoodId` ON `authored_recipes` (`catalogFoodId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `recipe_ingredients` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `recipeId` INTEGER NOT NULL,
                        `foodItemId` INTEGER,
                        `position` INTEGER NOT NULL,
                        `ingredientName` TEXT NOT NULL,
                        `servingLabel` TEXT NOT NULL,
                        `servings` REAL NOT NULL,
                        `baseCalories` INTEGER NOT NULL,
                        `baseProteinG` REAL NOT NULL,
                        `baseCarbsG` REAL NOT NULL,
                        `baseFatG` REAL NOT NULL,
                        `baseFiberG` REAL NOT NULL,
                        `baseSugarG` REAL NOT NULL,
                        `baseSodiumMg` INTEGER NOT NULL,
                        `baseSaturatedFatG` REAL,
                        `basePolyFatG` REAL,
                        `baseMonoFatG` REAL,
                        `baseTransFatG` REAL,
                        `baseCholesterolMg` REAL,
                        `nutrientPresenceFlags` TEXT NOT NULL,
                        FOREIGN KEY(`recipeId`) REFERENCES `authored_recipes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`foodItemId`) REFERENCES `food_items`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_recipe_ingredients_recipeId_position` ON `recipe_ingredients` (`recipeId`, `position`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_recipe_ingredients_foodItemId` ON `recipe_ingredients` (`foodItemId`)"
                )

                // Preserve existing custom recipes without inventing synthetic ingredients
                db.execSQL(
                    """
                    INSERT INTO `authored_recipes` (`name`, `catalogFoodId`, `yieldServings`, `servingLabel`, `notes`, `localPhotoPath`, `createdAt`, `updatedAt`)
                    SELECT `name`, `id`, 1.0, `servingLabel`, `ingredientsNote`, `localPhotoPath`, 0, 0
                    FROM `food_items`
                    WHERE `isCustomRecipe` = 1
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `exercise_energy_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `caloriesBurned` INTEGER NOT NULL,
                        `durationMinutes` INTEGER NOT NULL,
                        `workoutSessionId` INTEGER,
                        `originKey` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`workoutSessionId`) REFERENCES `workout_sessions`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_exercise_energy_logs_dateEpochDay` ON `exercise_energy_logs` (`dateEpochDay`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_exercise_energy_logs_workoutSessionId` ON `exercise_energy_logs` (`workoutSessionId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_exercise_energy_logs_originKey` ON `exercise_energy_logs` (`originKey`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nutrition_goal_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `effectiveEpochDay` INTEGER NOT NULL,
                        `calorieTarget` INTEGER NOT NULL,
                        `proteinTargetG` INTEGER NOT NULL,
                        `carbsTargetG` INTEGER NOT NULL,
                        `fatTargetG` INTEGER NOT NULL,
                        `proteinPct` INTEGER NOT NULL,
                        `carbsPct` INTEGER NOT NULL,
                        `fatPct` INTEGER NOT NULL,
                        `fiberTargetG` REAL,
                        `sugarTargetG` REAL,
                        `sodiumTargetMg` INTEGER,
                        `saturatedFatTargetG` REAL,
                        `cholesterolTargetMg` REAL,
                        `isEstimate` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_nutrition_goal_history_effectiveEpochDay` ON `nutrition_goal_history` (`effectiveEpochDay`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `steps_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `dateEpochDay` INTEGER NOT NULL,
                        `steps` INTEGER NOT NULL,
                        `source` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_steps_logs_dateEpochDay` ON `steps_logs` (`dateEpochDay`)"
                )
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE workout_sets ADD COLUMN prDetail TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE workout_plans ADD COLUMN scheduleDaysCsv TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `personal_records` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `exerciseId` INTEGER NOT NULL,
                        `exerciseName` TEXT NOT NULL,
                        `sessionId` INTEGER NOT NULL,
                        `weightKg` REAL NOT NULL,
                        `reps` INTEGER NOT NULL,
                        `estimatedOneRmKg` REAL NOT NULL,
                        `volumeKg` REAL NOT NULL,
                        `prDetail` TEXT NOT NULL,
                        `achievedAt` INTEGER NOT NULL,
                        `sessionSetId` INTEGER
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_personal_records_exerciseId` ON `personal_records` (`exerciseId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_personal_records_sessionId` ON `personal_records` (`sessionId`)"
                )
            }
        }

        val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE workout_sessions ADD COLUMN ownerUserId TEXT NOT NULL DEFAULT 'guest'"
                )
                db.execSQL(
                    "ALTER TABLE workout_sessions ADD COLUMN gymName TEXT"
                )
                db.execSQL(
                    "ALTER TABLE workout_sessions ADD COLUMN photoLocalPath TEXT"
                )
                db.execSQL(
                    "ALTER TABLE workout_sessions ADD COLUMN photoRemoteUrl TEXT"
                )
                db.execSQL(
                    "ALTER TABLE workout_sessions ADD COLUMN photoSyncStatus TEXT NOT NULL DEFAULT 'NONE'"
                )
            }
        }

        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE sleep_logs ADD COLUMN dateKey TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "UPDATE sleep_logs SET dateKey = date(dateEpochDay * 86400, 'unixepoch') WHERE dateKey = ''"
                )
                db.execSQL(
                    "ALTER TABLE sleep_logs ADD COLUMN bedtimeMillis INTEGER"
                )
                db.execSQL(
                    "ALTER TABLE sleep_logs ADD COLUMN wakeTimeMillis INTEGER"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_sleep_logs_dateEpochDay` ON `sleep_logs` (`dateEpochDay`)"
                )

                db.execSQL(
                    "ALTER TABLE habit_logs ADD COLUMN dateKey TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "UPDATE habit_logs SET dateKey = date(dateEpochDay * 86400, 'unixepoch') WHERE dateKey = ''"
                )
                db.execSQL(
                    "ALTER TABLE habit_logs ADD COLUMN completed INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_habit_logs_habitId_dateKey` ON `habit_logs` (`habitId`, `dateKey`)"
                )
            }
        }

        fun allMigrations(): Array<Migration> = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12
        )

        fun getInstance(
            context: Context,
            userId: String = UserSessionManager.getActiveUserId(context)
        ): AstraDatabase {
            val sanitizedUser = UserSessionManager.sanitizeUserId(userId)
            val dbName = UserSessionManager.databaseNameForUser(sanitizedUser)
            val appContext = context.applicationContext
            return registry.getOrCreate(dbName) {
                buildDatabase(appContext, dbName)
            }
        }

        private fun buildDatabase(appContext: Context, dbName: String): AstraDatabase {
            return Room.databaseBuilder(
                appContext,
                AstraDatabase::class.java,
                dbName
            )
                .addMigrations(*allMigrations())
                .build()
        }

        fun switchDatabaseForUser(context: Context, userId: String): AstraDatabase {
            return getInstance(context, userId)
        }

        /**
         * Closes and evicts ONLY the specified user's database instance (used strictly during
         * explicit "Delete All Personal Data" cleanup, never during account switching).
         */
        fun closeDatabaseForUser(userId: String) {
            val sanitizedUser = UserSessionManager.sanitizeUserId(userId)
            val dbName = UserSessionManager.databaseNameForUser(sanitizedUser)
            registry.closeAndRemove(dbName)
        }
    }
}

/**
 * Thread-safe per-database-name instance cache ensuring active databases are never closed
 * while another user's session opens, preventing transient "Database is closed" races.
 */
internal class UserDatabaseRegistry<T : Any>(
    private val isOpen: (T) -> Boolean,
    private val closeFn: (T) -> Unit
) {
    private val instances = ConcurrentHashMap<String, T>()
    private val creationLock = Any()

    fun getOrCreate(dbName: String, factory: () -> T): T {
        val cached = instances[dbName]
        if (cached != null && isOpen(cached)) {
            return cached
        }
        return synchronized(creationLock) {
            val rechecked = instances[dbName]
            if (rechecked != null && isOpen(rechecked)) {
                rechecked
            } else {
                if (rechecked != null) {
                    instances.remove(dbName, rechecked)
                }
                instances.computeIfAbsent(dbName) { factory() }
            }
        }
    }

    fun closeAndRemove(dbName: String) {
        synchronized(creationLock) {
            instances.remove(dbName)?.let(closeFn)
        }
    }

    fun activeCount(): Int = instances.size
}
