package com.astra.app.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.ExerciseDatasetLoader
import com.astra.app.data.local.SeedData
import com.astra.app.data.remote.AstraCloudSnapshot
import com.astra.app.data.remote.NutritionApiClients
import com.astra.app.data.remote.NutritionMappers
import com.astra.app.data.remote.PhotoSyncStatus
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.ui.components.AstraMediaHelper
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
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.AuthoredRecipeDraft
import com.astra.app.data.model.BarcodeLookupOutcome
import com.astra.app.data.model.CustomFoodDraft
import com.astra.app.data.wellness.DetectedSleepEstimate
import com.astra.app.data.wellness.HealthConnectManager
import com.astra.app.data.wellness.HealthConnectSleepNight
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.NutrientFlags
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.OnlineSearchOutcome
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.SavedMealDraft
import com.astra.app.data.model.StarterWorkoutSplit
import com.astra.app.data.model.TaskDraftInput
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.remote.CloudSyncTombstones
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.roundToInt

enum class WorkoutReplaceMode {
    NONE,
    DISCARD_EXISTING,
    FINISH_EXISTING
}

sealed interface StartWorkoutResult {
    data class Started(val sessionId: Long) : StartWorkoutResult
    data class ResumedExisting(val sessionId: Long) : StartWorkoutResult
    data class ConflictActiveSession(val existing: WorkoutSessionEntity) : StartWorkoutResult
}

sealed interface ToggleSessionSetResult {
    data class Completed(
        val isPersonalRecord: Boolean,
        val restSeconds: Int?,
        val exerciseName: String,
        val prDetail: String = ""
    ) : ToggleSessionSetResult
    data object Unchecked : ToggleSessionSetResult
    data object AlreadyCompleted : ToggleSessionSetResult
    data object InvalidInput : ToggleSessionSetResult
}

data class ActiveWorkoutDraftSnapshot(
    val session: WorkoutSessionEntity,
    val exercises: List<Pair<SessionExerciseEntity, List<SessionSetEntity>>>,
    val loggedSets: List<WorkoutSetEntity>
)

class AstraRepository(private val db: AstraDatabase) {

    val database: AstraDatabase
        get() = db

    private val seedMutex = Mutex()
    private var inMemoryInitialSeedDone = false
    private val workoutStartMutex = Mutex()
    private val setToggleMutex = Mutex()
    private val cacheLock = Any()
    private val barcodeMemoryCache = object : LinkedHashMap<String, FoodItemEntity>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, FoodItemEntity>?): Boolean = size > 64
    }
    private val onlineSearchMemoryCache = object : LinkedHashMap<String, List<FoodItemEntity>>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<FoodItemEntity>>?): Boolean = size > 32
    }

    internal val profileDao = db.profileDao()
    internal val weightDao = db.weightDao()
    internal val nutritionDao = db.nutritionDao()
    internal val hydrationDao = db.hydrationDao()
    internal val workoutDao = db.workoutDao()
    internal val wellnessDao = db.wellnessDao()
    internal val productivityDao = db.productivityDao()
    internal val aiDao = db.aiDao()

    @Volatile
    private var onUserDataMutated: (() -> Unit)? = null

    @Volatile
    private var onRecordDeleted: ((String, Long) -> Unit)? = null

    @Volatile
    private var onRecordRestored: ((String) -> Unit)? = null

    internal fun setOnUserDataMutated(listener: (() -> Unit)?) {
        onUserDataMutated = listener
    }

    internal fun setOnRecordDeleted(listener: ((String, Long) -> Unit)?) {
        onRecordDeleted = listener
    }

    internal fun setOnRecordRestored(listener: ((String) -> Unit)?) {
        onRecordRestored = listener
    }

    private fun notifyUserDataMutated() {
        onUserDataMutated?.invoke()
    }

    private fun recordDeletedTombstone(key: String) {
        if (key.isNotBlank()) {
            onRecordDeleted?.invoke(key, System.currentTimeMillis())
        }
    }

    private fun clearDeletedTombstone(key: String) {
        if (key.isNotBlank()) {
            onRecordRestored?.invoke(key)
        }
    }

    val profile: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val allWeights: Flow<List<WeightLogEntity>> = weightDao.observeAllWeights()
    val foodCatalog: Flow<List<FoodItemEntity>> = nutritionDao.observeFoodCatalog()
    val allFoodLogs: Flow<List<FoodLogEntity>> = nutritionDao.observeAllFoodLogs()
    val savedMealsWithItems: Flow<List<SavedMealWithItems>> = nutritionDao.observeSavedMealsWithItems()
    val authoredRecipesWithIngredients: Flow<List<AuthoredRecipeWithIngredients>> = nutritionDao.observeAuthoredRecipesWithIngredients()
    val allExerciseEnergy: Flow<List<ExerciseEnergyEntity>> = nutritionDao.observeAllExerciseEnergy()
    val nutritionGoalHistory: Flow<List<NutritionGoalHistoryEntity>> = nutritionDao.observeNutritionGoalHistory()
    val allStepsLogs: Flow<List<StepsLogEntity>> = nutritionDao.observeAllSteps()
    fun observeFoodLogsInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<FoodLogEntity>> =
        nutritionDao.observeFoodLogsInRange(startEpochDay, endEpochDay)

    fun observeExerciseEnergyInRange(startEpochDay: Long, endEpochDay: Long): Flow<List<ExerciseEnergyEntity>> =
        nutritionDao.observeExerciseEnergyInRange(startEpochDay, endEpochDay)

    val allWaterLogs: Flow<List<WaterLogEntity>> = hydrationDao.observeAllWaterLogs()
    val exercises: Flow<List<ExerciseEntity>> = workoutDao.observeExercises()
    val workoutPlans: Flow<List<WorkoutPlanEntity>> = workoutDao.observeWorkoutPlans()
    val routinesWithExercises: Flow<List<RoutineWithExercises>> = workoutDao.observeRoutinesWithExercises()
    val workoutSessions: Flow<List<WorkoutSessionEntity>> = workoutDao.observeSessions()
    val activeSession: Flow<WorkoutSessionEntity?> = workoutDao.observeActiveSession()
    val allSets: Flow<List<WorkoutSetEntity>> = workoutDao.observeAllSets()
    val personalRecords: Flow<List<PersonalRecordEntity>> = workoutDao.observePersonalRecords()
    val allMoodLogs: Flow<List<MoodLogEntity>> = wellnessDao.observeAllMoodLogs()
    val journalEntries: Flow<List<JournalEntryEntity>> = wellnessDao.observeJournalEntries()
    val sleepLogs: Flow<List<SleepLogEntity>> = wellnessDao.observeSleepLogs()
    val habits: Flow<List<HabitEntity>> = wellnessDao.observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = wellnessDao.observeHabitLogs()
    val taskCategories: Flow<List<TaskCategoryEntity>> = productivityDao.observeTaskCategories()
    val tasks: Flow<List<TaskEntity>> = productivityDao.observeTasks()
    val tasksWithDetails: Flow<List<TaskWithDetails>> = productivityDao.observeTasksWithDetails()
    val goals: Flow<List<GoalEntity>> = productivityDao.observeGoals()
    val goalSubTasks: Flow<List<GoalSubTaskEntity>> = productivityDao.observeGoalSubTasks()
    val focusSessions: Flow<List<FocusSessionEntity>> = productivityDao.observeFocusSessions()
    val quickNotes: Flow<List<QuickNoteEntity>> = productivityDao.observeQuickNotes()
    val aiMessages: Flow<List<AiMessageEntity>> = aiDao.observeMessages()

    fun observeFoodLogsForDay(epochDay: Long): Flow<List<FoodLogEntity>> =
        nutritionDao.observeFoodLogsForDay(epochDay)

    fun observeFoodLogsSince(startEpochDay: Long): Flow<List<FoodLogEntity>> =
        nutritionDao.observeFoodLogsSince(startEpochDay)

    fun observeExerciseEnergyForDay(epochDay: Long): Flow<List<ExerciseEnergyEntity>> =
        nutritionDao.observeExerciseEnergyForDay(epochDay)

    fun observeWaterLogsForDay(epochDay: Long): Flow<List<WaterLogEntity>> =
        hydrationDao.observeWaterLogsForDay(epochDay)

    fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>> =
        workoutDao.observeSetsForSession(sessionId)

    fun observeSessionExercisesWithSets(sessionId: Long): Flow<List<SessionExerciseWithSets>> =
        workoutDao.observeSessionExercisesWithSets(sessionId)

    suspend fun ensureSeeded(context: Context? = null) = seedMutex.withLock {
        ensureSeededInternal(context)
    }

    private suspend fun ensureSeededInternal(context: Context? = null) {
        val dbName = db.openHelper.databaseName
        val alreadySeeded = if (dbName == null) {
            inMemoryInitialSeedDone
        } else {
            context?.let { hasCompletedInitialSeed(it, dbName) } ?: inMemoryInitialSeedDone
        }

        // Read-only offline food lookup catalog (food_logs starts at 0 items)
        val existingFoods = nutritionDao.getAllFoodItemsOnce()
        val existingFoodNames = existingFoods.map { it.name.lowercase() }.toSet()
        val missingFoods = SeedData.initialFoodItems().filter { it.name.lowercase() !in existingFoodNames }
        if (missingFoods.isNotEmpty()) {
            nutritionDao.insertFoodItems(missingFoods)
        }

        // Read-only offline exercise catalog (assets/exercises.json; workout_plans starts at 0 items)
        val currentExercises = workoutDao.getAllExercisesOnce()
        val dupExerciseIds = mutableListOf<Long>()
        val canonicalByName = mutableMapOf<String, Long>()
        currentExercises.groupBy { it.name.trim().lowercase() }.forEach { (normName, list) ->
            val sorted = list.sortedWith(
                compareByDescending<ExerciseEntity> { it.gifUrl.isNotBlank() }.thenBy { it.id }
            )
            val keep = sorted.first()
            canonicalByName[normName] = keep.id
            if (sorted.size > 1) {
                dupExerciseIds.addAll(sorted.drop(1).map { it.id })
            }
        }

        if (canonicalByName.size < 50) {
            val fullLibrary = if (context != null) {
                ExerciseDatasetLoader.loadFromAssets(context)
            } else {
                SeedData.initialExercises()
            }
            val existingByName = currentExercises.associateBy { it.name.lowercase() }
            val toInsert = mutableListOf<ExerciseEntity>()
            for (ex in fullLibrary) {
                val match = existingByName[ex.name.lowercase()]
                if (match != null) {
                    if (match.gifUrl.isBlank() && ex.gifUrl.isNotBlank()) {
                        workoutDao.updateExercise(
                            match.copy(
                                gifUrl = ex.gifUrl,
                                videoUrl = ex.videoUrl,
                                instructions = ex.instructions.ifBlank { ex.formCue }
                            )
                        )
                    }
                } else {
                    toInsert.add(ex)
                }
            }
            if (toInsert.isNotEmpty()) {
                workoutDao.insertExercises(toInsert)
            }
        }

        if (dupExerciseIds.isNotEmpty()) {
            val freshByName = workoutDao.getAllExercisesOnce()
                .groupBy { it.name.trim().lowercase() }
                .mapValues { (_, list) ->
                    list.sortedWith(
                        compareByDescending<ExerciseEntity> { it.gifUrl.isNotBlank() }.thenBy { it.id }
                    ).first().id
                }
            val unlinkedBeforeDelete = workoutDao.getUnlinkedRoutineExercisesOnce()
            val allPlansForRemap = workoutDao.getAllWorkoutPlansOnce()
            for (p in allPlansForRemap) {
                workoutDao.getRoutineExercisesForPlanOnce(p.id).forEach { re ->
                    if (re.exerciseId != null && re.exerciseId in dupExerciseIds) {
                        val targetId = freshByName[re.nameSnapshot.trim().lowercase()]
                        if (targetId != null && targetId !in dupExerciseIds) {
                            workoutDao.updateRoutineExercise(re.copy(exerciseId = targetId))
                        }
                    }
                }
            }
            if (unlinkedBeforeDelete.isNotEmpty()) {
                normalizeUnlinkedRoutineExercises()
            }
            dupExerciseIds.chunked(400).forEach { chunk ->
                workoutDao.deleteExercisesByIds(chunk)
            }
        }

        // Migrate any existing user/legacy workout plans missing normalized child rows (never auto-seed sample plans)
        if (workoutDao.countWorkoutPlans() > 0) {
            val allPlans = workoutDao.getAllWorkoutPlansOnce()
            db.withTransaction {
                for (plan in allPlans) {
                    if (plan.exerciseNamesCsv.isNotBlank() && workoutDao.countRoutineExercisesForPlan(plan.id) == 0) {
                        backfillPlanChildren(plan.id, plan.exerciseNamesCsv)
                    }
                }
            }
            normalizeUnlinkedRoutineExercises()
        }

        // System task categories are seeded once on first launch; deleted categories, habits, and routines NEVER resurrect.
        if (!alreadySeeded && productivityDao.countTaskCategories() == 0) {
            listOf(
                TaskCategoryEntity(name = "Work", colorHex = "#006AB9", position = 0, isSystemSeed = true),
                TaskCategoryEntity(name = "Personal", colorHex = "#0D9488", position = 1, isSystemSeed = true),
                TaskCategoryEntity(name = "Wishlist", colorHex = "#7C3AED", position = 2, isSystemSeed = true),
                TaskCategoryEntity(name = "Birthday", colorHex = "#DB2777", position = 3, isSystemSeed = true)
            ).forEach { cat ->
                productivityDao.insertTaskCategory(cat)
            }
        }

        inMemoryInitialSeedDone = true
        if (dbName != null) {
            context?.let { markInitialSeedCompleted(it, dbName) }
        }
    }

    private suspend fun backfillPlanChildren(planId: Long, csv: String) {
        val allExercises = workoutDao.getAllExercisesOnce()
        val tokens = csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        tokens.forEachIndexed { pos, rawName ->
            val matched = com.astra.app.data.model.ExerciseFuzzyMatcher.resolve(rawName, allExercises)
            val reId = workoutDao.insertRoutineExercise(
                RoutineExerciseEntity(
                    planId = planId,
                    exerciseId = matched?.id,
                    nameSnapshot = matched?.name ?: rawName,
                    position = pos,
                    restSeconds = 90,
                    note = "",
                    repMode = RepMode.FIXED
                )
            )
            workoutDao.insertRoutineSets(
                listOf(
                    RoutineSetEntity(
                        routineExerciseId = reId,
                        position = 0,
                        kg = null,
                        repsMin = null,
                        repsMax = null
                    )
                )
            )
        }
    }

    private suspend fun normalizeUnlinkedRoutineExercises() {
        val unlinked = workoutDao.getUnlinkedRoutineExercisesOnce()
        if (unlinked.isEmpty()) return
        val allExercises = workoutDao.getAllExercisesOnce()
        for (item in unlinked) {
            val matched = com.astra.app.data.model.ExerciseFuzzyMatcher.resolve(item.nameSnapshot, allExercises)
            if (matched != null) {
                workoutDao.updateRoutineExercise(item.copy(exerciseId = matched.id))
            }
        }
    }

    suspend fun saveProfile(profile: UserProfileEntity, recordWeightIfEmpty: Boolean = true) {
        val stamped = profile.copy(id = 1, updatedAt = System.currentTimeMillis())
        profileDao.upsertProfile(stamped)
        if (recordWeightIfEmpty && weightDao.getAllOnce().isEmpty()) {
            weightDao.insertWeight(
                WeightLogEntity(
                    dateEpochDay = LocalDate.now().toEpochDay(),
                    weightKg = stamped.currentWeightKg,
                    note = "Starting weight"
                )
            )
        }
        notifyUserDataMutated()
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        val current = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(current.copy(themeMode = mode, updatedAt = System.currentTimeMillis()))
        notifyUserDataMutated()
    }

    suspend fun updateHydrationReminders(enabled: Boolean) {
        val current = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(
            current.copy(hydrationRemindersEnabled = enabled, updatedAt = System.currentTimeMillis())
        )
        notifyUserDataMutated()
    }

    suspend fun updateSleepSettings(targetHours: Double, windDownEnabled: Boolean) {
        val current = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(
            current.copy(
                sleepTargetHours = targetHours.coerceIn(5.0, 11.0),
                windDownRemindersEnabled = windDownEnabled,
                updatedAt = System.currentTimeMillis()
            )
        )
        notifyUserDataMutated()
    }

    suspend fun logMood(
        epochDay: Long,
        moodScore: Int,
        stressLevel: Int,
        energyLevel: Int,
        note: String
    ) {
        wellnessDao.insertMoodLog(
            MoodLogEntity(
                dateEpochDay = epochDay,
                moodScore = moodScore.coerceIn(1, 5),
                stressLevel = stressLevel.coerceIn(1, 5),
                energyLevel = energyLevel.coerceIn(1, 5),
                note = note.trim()
            )
        )
        notifyUserDataMutated()
    }

    suspend fun deleteMoodLog(log: MoodLogEntity) {
        wellnessDao.deleteMoodLog(log)
        notifyUserDataMutated()
    }

    suspend fun saveJournalEntry(
        epochDay: Long,
        entryType: JournalType,
        prompt: String,
        content: String
    ) {
        if (content.isBlank()) return
        wellnessDao.insertJournalEntry(
            JournalEntryEntity(
                dateEpochDay = epochDay,
                entryType = entryType,
                prompt = prompt.trim(),
                content = content.trim()
            )
        )
        notifyUserDataMutated()
    }

    suspend fun deleteJournalEntry(entry: JournalEntryEntity) {
        wellnessDao.deleteJournalEntry(entry)
        notifyUserDataMutated()
    }

    suspend fun logSleep(
        epochDay: Long,
        durationHours: Double,
        qualityRating: Int,
        bedtimeLabel: String,
        wakeTimeLabel: String,
        factors: List<String>,
        note: String
    ) {
        val dateKey = LocalDate.ofEpochDay(epochDay).toString()
        val normalizedDuration = durationHours.coerceIn(0.5, 18.0)
        val normalizedQuality = qualityRating.coerceIn(1, 5)
        val cleanBed = bedtimeLabel.trim().ifEmpty { "11:00 PM" }
        val cleanWake = wakeTimeLabel.trim().ifEmpty { "07:00 AM" }
        val factorsCsv = factors.joinToString(", ")
        val cleanNote = note.trim()

        db.withTransaction {
            val existing = wellnessDao.getAllSleepLogsOnce()
                .filter { it.dateEpochDay == epochDay || (it.dateKey.isNotBlank() && it.dateKey == dateKey) }
            val primary = existing.firstOrNull { !it.note.startsWith("Auto-detected") } ?: existing.firstOrNull()
            val entry = if (primary != null) {
                primary.copy(
                    dateEpochDay = epochDay,
                    durationHours = normalizedDuration,
                    qualityRating = normalizedQuality,
                    bedtimeLabel = cleanBed,
                    wakeTimeLabel = cleanWake,
                    factorsCsv = factorsCsv,
                    note = cleanNote,
                    dateKey = dateKey
                )
            } else {
                SleepLogEntity(
                    dateEpochDay = epochDay,
                    durationHours = normalizedDuration,
                    qualityRating = normalizedQuality,
                    bedtimeLabel = cleanBed,
                    wakeTimeLabel = cleanWake,
                    factorsCsv = factorsCsv,
                    note = cleanNote,
                    dateKey = dateKey
                )
            }
            wellnessDao.insertSleepLog(entry)
            existing.filter { it.id != entry.id }.forEach { duplicate ->
                wellnessDao.deleteSleepLog(duplicate)
            }
        }
        notifyUserDataMutated()
    }

    suspend fun upsertAutoDetectedNights(estimates: List<DetectedSleepEstimate>): Int {
        if (estimates.isEmpty()) return 0
        var updatedCount = 0
        db.withTransaction {
            val allExisting = wellnessDao.getAllSleepLogsOnce()
            val byDay = allExisting.groupBy { it.dateEpochDay }
            for (est in estimates) {
                val epochDay = est.targetEpochDay
                if (epochDay <= 0L) continue
                val dateKey = est.dateKey.ifBlank { LocalDate.ofEpochDay(epochDay).toString() }
                val normalizedDuration = est.durationHours.coerceIn(0.5, 18.0)
                val cleanBed = est.bedtimeLabel.trim().ifEmpty { "11:00 PM" }
                val cleanWake = est.wakeTimeLabel.trim().ifEmpty { "07:00 AM" }
                val autoNote = "Auto-detected from nighttime phone inactivity"

                val existingForDay = byDay[epochDay].orEmpty()
                val existingAuto = existingForDay.firstOrNull { it.note.startsWith("Auto-detected") }
                if (existingAuto != null) {
                    val unchanged = kotlin.math.abs(existingAuto.durationHours - normalizedDuration) < 0.05 &&
                        existingAuto.bedtimeLabel == cleanBed &&
                        existingAuto.wakeTimeLabel == cleanWake &&
                        existingAuto.dateKey == dateKey &&
                        existingAuto.bedtimeMillis == est.bedtimeMillis &&
                        existingAuto.wakeTimeMillis == est.wakeTimeMillis
                    if (!unchanged) {
                        wellnessDao.insertSleepLog(
                            existingAuto.copy(
                                durationHours = normalizedDuration,
                                bedtimeLabel = cleanBed,
                                wakeTimeLabel = cleanWake,
                                note = autoNote,
                                dateKey = dateKey,
                                bedtimeMillis = est.bedtimeMillis,
                                wakeTimeMillis = est.wakeTimeMillis
                            )
                        )
                        updatedCount++
                    }
                } else if (existingForDay.isEmpty()) {
                    wellnessDao.insertSleepLog(
                        SleepLogEntity(
                            dateEpochDay = epochDay,
                            durationHours = normalizedDuration,
                            qualityRating = 4,
                            bedtimeLabel = cleanBed,
                            wakeTimeLabel = cleanWake,
                            factorsCsv = "",
                            note = autoNote,
                            dateKey = dateKey,
                            bedtimeMillis = est.bedtimeMillis,
                            wakeTimeMillis = est.wakeTimeMillis
                        )
                    )
                    updatedCount++
                }
            }
        }
        if (updatedCount > 0) {
            notifyUserDataMutated()
        }
        return updatedCount
    }

    /**
     * Upserts real wearable sleep sessions from Android Health Connect.
     * Takes priority over phone-inactivity "Auto-detected" entries for the same night
     * without duplicating rows or overwriting manually logged sleep entries.
     */
    suspend fun upsertHealthConnectSleepSessions(nights: List<HealthConnectSleepNight>): Int {
        if (nights.isEmpty()) return 0
        var updatedCount = 0
        val sourceNote = HealthConnectManager.SOURCE_LABEL
        db.withTransaction {
            val allExisting = wellnessDao.getAllSleepLogsOnce()
            val byDay = allExisting.groupBy { it.dateEpochDay }
            for (night in nights) {
                val epochDay = night.targetEpochDay
                if (epochDay <= 0L) continue
                val dateKey = night.dateKey.ifBlank { LocalDate.ofEpochDay(epochDay).toString() }
                val normalizedDuration = night.durationHours.coerceIn(0.5, 18.0)
                val existingForDay = byDay[epochDay].orEmpty()
                val existingHc = existingForDay.firstOrNull { HealthConnectManager.isHealthConnectSleepNote(it.note) }
                val existingAuto = existingForDay.firstOrNull { HealthConnectManager.isPhoneInferredSleepNote(it.note) }
                when {
                    existingHc != null -> {
                        val unchanged = kotlin.math.abs(existingHc.durationHours - normalizedDuration) < 0.05 &&
                            existingHc.bedtimeLabel == night.bedtimeLabel &&
                            existingHc.wakeTimeLabel == night.wakeTimeLabel &&
                            existingHc.bedtimeMillis == night.bedtimeMillis &&
                            existingHc.wakeTimeMillis == night.wakeTimeMillis
                        if (!unchanged) {
                            wellnessDao.insertSleepLog(
                                existingHc.copy(
                                    durationHours = normalizedDuration,
                                    bedtimeLabel = night.bedtimeLabel,
                                    wakeTimeLabel = night.wakeTimeLabel,
                                    note = sourceNote,
                                    dateKey = dateKey,
                                    bedtimeMillis = night.bedtimeMillis,
                                    wakeTimeMillis = night.wakeTimeMillis
                                )
                            )
                            updatedCount++
                        }
                    }
                    existingAuto != null -> {
                        wellnessDao.insertSleepLog(
                            existingAuto.copy(
                                durationHours = normalizedDuration,
                                bedtimeLabel = night.bedtimeLabel,
                                wakeTimeLabel = night.wakeTimeLabel,
                                note = sourceNote,
                                dateKey = dateKey,
                                bedtimeMillis = night.bedtimeMillis,
                                wakeTimeMillis = night.wakeTimeMillis
                            )
                        )
                        updatedCount++
                    }
                    existingForDay.isEmpty() -> {
                        wellnessDao.insertSleepLog(
                            SleepLogEntity(
                                dateEpochDay = epochDay,
                                durationHours = normalizedDuration,
                                qualityRating = 4,
                                bedtimeLabel = night.bedtimeLabel,
                                wakeTimeLabel = night.wakeTimeLabel,
                                factorsCsv = "",
                                note = sourceNote,
                                dateKey = dateKey,
                                bedtimeMillis = night.bedtimeMillis,
                                wakeTimeMillis = night.wakeTimeMillis
                            )
                        )
                        updatedCount++
                    }
                }
            }
        }
        if (updatedCount > 0) {
            notifyUserDataMutated()
        }
        return updatedCount
    }

    suspend fun upsertAutoDetectedSleep(
        epochDay: Long,
        durationHours: Double,
        bedtimeLabel: String,
        wakeTimeLabel: String,
        bedtimeMillis: Long? = null,
        wakeTimeMillis: Long? = null
    ): Boolean {
        val dateKey = LocalDate.ofEpochDay(epochDay).toString()
        val normalizedDuration = durationHours.coerceIn(0.5, 18.0)
        val cleanBed = bedtimeLabel.trim().ifEmpty { "11:00 PM" }
        val cleanWake = wakeTimeLabel.trim().ifEmpty { "07:00 AM" }
        val autoNote = "Auto-detected from nighttime phone inactivity"

        val existingForDay = wellnessDao.getAllSleepLogsOnce().filter {
            it.dateEpochDay == epochDay || (it.dateKey.isNotBlank() && it.dateKey == dateKey)
        }
        val existingAuto = existingForDay.firstOrNull { it.note.startsWith("Auto-detected") }
        if (existingAuto != null) {
            if (kotlin.math.abs(existingAuto.durationHours - normalizedDuration) < 0.05 &&
                existingAuto.bedtimeLabel == cleanBed &&
                existingAuto.wakeTimeLabel == cleanWake &&
                existingAuto.dateKey == dateKey
            ) {
                return false
            }
            wellnessDao.insertSleepLog(
                existingAuto.copy(
                    durationHours = normalizedDuration,
                    bedtimeLabel = cleanBed,
                    wakeTimeLabel = cleanWake,
                    note = autoNote,
                    dateKey = dateKey,
                    bedtimeMillis = bedtimeMillis ?: existingAuto.bedtimeMillis,
                    wakeTimeMillis = wakeTimeMillis ?: existingAuto.wakeTimeMillis
                )
            )
            notifyUserDataMutated()
            return true
        }
        if (existingForDay.isNotEmpty()) return false

        wellnessDao.insertSleepLog(
            SleepLogEntity(
                dateEpochDay = epochDay,
                durationHours = normalizedDuration,
                qualityRating = 4,
                bedtimeLabel = cleanBed,
                wakeTimeLabel = cleanWake,
                factorsCsv = "",
                note = autoNote,
                dateKey = dateKey,
                bedtimeMillis = bedtimeMillis,
                wakeTimeMillis = wakeTimeMillis
            )
        )
        notifyUserDataMutated()
        return true
    }

    suspend fun deleteSleepLog(log: SleepLogEntity) {
        wellnessDao.deleteSleepLog(log)
        notifyUserDataMutated()
    }

    suspend fun addHabit(title: String, routineTime: RoutineTime, stackAnchor: String) {
        if (title.isBlank()) return
        wellnessDao.insertHabit(
            HabitEntity(
                title = title.trim(),
                routineTime = routineTime,
                stackAnchor = stackAnchor.trim()
            )
        )
        notifyUserDataMutated()
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        wellnessDao.deleteLogsForHabit(habit.id)
        wellnessDao.deleteHabit(habit)
        recordDeletedTombstone(
            CloudSyncTombstones.habitKey(habit.title, habit.routineTime.name, habit.createdAt)
        )
        notifyUserDataMutated()
    }

    suspend fun toggleHabitForDay(habitId: Long, epochDay: Long) {
        val dateKey = LocalDate.ofEpochDay(epochDay).toString()
        val existing = wellnessDao.findHabitLogForDateKey(habitId, dateKey)
            ?: wellnessDao.findHabitLogForDay(habitId, epochDay)
        if (existing != null) {
            wellnessDao.deleteHabitLog(existing)
        } else {
            wellnessDao.insertHabitLog(
                HabitLogEntity(
                    habitId = habitId,
                    dateEpochDay = epochDay,
                    dateKey = dateKey,
                    completed = true
                )
            )
        }
        notifyUserDataMutated()
    }

    suspend fun logWeight(
        weightKg: Double,
        epochDay: Long,
        note: String = "",
        photoPath: String = ""
    ): Long {
        val rowId = weightDao.insertWeight(
            WeightLogEntity(
                dateEpochDay = epochDay,
                weightKg = weightKg,
                note = note.trim(),
                photoPath = photoPath
            )
        )
        syncCurrentWeightWithLatest()
        notifyUserDataMutated()
        return rowId
    }

    suspend fun updateWeight(
        existing: WeightLogEntity,
        weightKg: Double,
        epochDay: Long,
        note: String,
        newPhotoPath: String = "",
        clearPhoto: Boolean = false
    ) {
        val updatedPhotoPath = when {
            newPhotoPath.isNotBlank() -> {
                if (existing.photoPath.isNotBlank() && existing.photoPath != newPhotoPath) {
                    runCatching { java.io.File(existing.photoPath).delete() }
                }
                newPhotoPath
            }
            clearPhoto -> {
                if (existing.photoPath.isNotBlank()) {
                    runCatching { java.io.File(existing.photoPath).delete() }
                }
                ""
            }
            else -> existing.photoPath
        }
        weightDao.updateWeight(
            existing.copy(
                dateEpochDay = epochDay,
                weightKg = weightKg,
                note = note.trim(),
                photoPath = updatedPhotoPath
            )
        )
        syncCurrentWeightWithLatest()
        notifyUserDataMutated()
    }

    suspend fun deleteWeight(log: WeightLogEntity) {
        if (log.photoPath.isNotBlank()) {
            runCatching { java.io.File(log.photoPath).delete() }
        }
        weightDao.deleteWeight(log)
        recordDeletedTombstone(
            CloudSyncTombstones.weightKey(log.dateEpochDay, log.loggedAt, log.weightKg)
        )
        syncCurrentWeightWithLatest()
        notifyUserDataMutated()
    }

    private suspend fun syncCurrentWeightWithLatest() {
        val latest = weightDao.getAllOnce()
            .maxWithOrNull(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }.thenBy { it.id })
        val profile = profileDao.getProfileOnce()
        if (profile != null && latest != null && profile.currentWeightKg != latest.weightKg) {
            profileDao.upsertProfile(
                profile.copy(
                    currentWeightKg = latest.weightKg,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun logFoodItem(
        item: FoodItemEntity,
        mealType: MealType,
        servings: Double,
        epochDay: Long
    ) {
        val persistedId = if (item.id == 0L) cacheFoodItem(item) else item.id
        val safeServings = servings.coerceAtLeast(0.05)
        val scaled = NutritionCalculations.scaleFoodItem(item, safeServings)
        nutritionDao.insertFoodLog(
            FoodLogEntity(
                dateEpochDay = epochDay,
                mealType = mealType,
                foodItemId = persistedId,
                foodName = item.name,
                servingLabel = item.servingLabel,
                servings = safeServings,
                calories = scaled.calories,
                proteinG = scaled.proteinG,
                carbsG = scaled.carbsG,
                fatG = scaled.fatG,
                fiberG = scaled.fiberG,
                sugarG = scaled.sugarG,
                sodiumMg = scaled.sodiumMg,
                saturatedFatG = scaled.saturatedFatG,
                polyFatG = scaled.polyFatG,
                monoFatG = scaled.monoFatG,
                transFatG = scaled.transFatG,
                cholesterolMg = scaled.cholesterolMg,
                nutrientPresenceFlags = scaled.nutrientPresenceFlags,
                sourceTag = item.source,
                imageUrl = item.imageUrl,
                localPhotoPath = item.localPhotoPath
            )
        )
        notifyUserDataMutated()
    }

    suspend fun updateFoodLogPortion(log: FoodLogEntity, newServings: Double, newMealType: MealType = log.mealType) {
        val scaled = NutritionCalculations.scaleFoodLogPortion(log, newServings).copy(mealType = newMealType)
        nutritionDao.updateFoodLog(scaled)
        notifyUserDataMutated()
    }

    suspend fun restoreFoodLog(log: FoodLogEntity): Long =
        nutritionDao.insertFoodLog(log.copy(id = 0)).also {
            clearDeletedTombstone(
                CloudSyncTombstones.foodKey(
                    dateEpochDay = log.dateEpochDay,
                    mealType = log.mealType.name,
                    foodName = log.foodName,
                    loggedAt = log.loggedAt,
                    calories = log.calories
                )
            )
            notifyUserDataMutated()
        }

    suspend fun copyMealToDestination(
        sourceEpochDay: Long,
        sourceMealType: MealType,
        targetEpochDay: Long,
        targetMealType: MealType
    ): Int {
        if (sourceEpochDay == targetEpochDay && sourceMealType == targetMealType) return 0
        return db.withTransaction {
            val sourceRows = nutritionDao.getFoodLogsForDayAndMealOnce(sourceEpochDay, sourceMealType)
            if (sourceRows.isEmpty()) return@withTransaction 0
            val now = System.currentTimeMillis()
            sourceRows.forEachIndexed { idx, row ->
                nutritionDao.insertFoodLog(
                    row.copy(
                        id = 0,
                        dateEpochDay = targetEpochDay,
                        mealType = targetMealType,
                        loggedAt = now + idx
                    )
                )
            }
            sourceRows.size
        }.also { count ->
            if (count > 0) notifyUserDataMutated()
        }
    }

    suspend fun clearMealForDay(epochDay: Long, mealType: MealType) {
        val cleared = nutritionDao.getFoodLogsForDayAndMealOnce(epochDay, mealType)
        nutritionDao.deleteFoodLogsForDayAndMeal(epochDay, mealType)
        cleared.forEach { log ->
            recordDeletedTombstone(
                CloudSyncTombstones.foodKey(
                    dateEpochDay = log.dateEpochDay,
                    mealType = log.mealType.name,
                    foodName = log.foodName,
                    loggedAt = log.loggedAt,
                    calories = log.calories
                )
            )
        }
        notifyUserDataMutated()
    }

    suspend fun saveSavedMeal(draft: SavedMealDraft): Long {
        val trimmedName = draft.name.trim().ifEmpty { "Saved Meal" }
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val mealId = if (draft.editingMealId != null) {
                nutritionDao.updateSavedMeal(
                    SavedMealEntity(id = draft.editingMealId, name = trimmedName, createdAt = now, updatedAt = now)
                )
                nutritionDao.deleteSavedMealItemsForMeal(draft.editingMealId)
                draft.editingMealId
            } else {
                nutritionDao.insertSavedMeal(
                    SavedMealEntity(name = trimmedName, createdAt = now, updatedAt = now)
                )
            }
            val lines = draft.lines.mapIndexed { idx, line ->
                SavedMealItemEntity(
                    savedMealId = mealId,
                    foodItemId = line.foodItemId,
                    position = idx,
                    foodName = line.foodName,
                    servingLabel = line.servingLabel,
                    servings = line.servings.coerceAtLeast(0.05),
                    baseCalories = line.baseCalories.coerceAtLeast(0),
                    baseProteinG = line.baseProteinG.coerceAtLeast(0.0),
                    baseCarbsG = line.baseCarbsG.coerceAtLeast(0.0),
                    baseFatG = line.baseFatG.coerceAtLeast(0.0),
                    baseFiberG = line.baseFiberG.coerceAtLeast(0.0),
                    baseSugarG = line.baseSugarG.coerceAtLeast(0.0),
                    baseSodiumMg = line.baseSodiumMg.coerceAtLeast(0),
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
            nutritionDao.insertSavedMealItems(lines)
            mealId
        }.also { notifyUserDataMutated() }
    }

    suspend fun logSavedMeal(
        savedMeal: SavedMealWithItems,
        targetEpochDay: Long,
        targetMealType: MealType,
        scaleFactor: Double = 1.0
    ): Int {
        val factor = scaleFactor.coerceAtLeast(0.1)
        return db.withTransaction {
            val now = System.currentTimeMillis()
            val lines = savedMeal.items.sortedBy { it.position }
            lines.forEachIndexed { idx, line ->
                val effServings = line.servings * factor
                nutritionDao.insertFoodLog(
                    FoodLogEntity(
                        dateEpochDay = targetEpochDay,
                        mealType = targetMealType,
                        foodItemId = line.foodItemId,
                        foodName = line.foodName,
                        servingLabel = line.servingLabel,
                        servings = ((effServings * 100.0).roundToInt() / 100.0),
                        calories = (line.baseCalories * effServings).roundToInt(),
                        proteinG = ((line.baseProteinG * effServings) * 10.0).roundToInt() / 10.0,
                        carbsG = ((line.baseCarbsG * effServings) * 10.0).roundToInt() / 10.0,
                        fatG = ((line.baseFatG * effServings) * 10.0).roundToInt() / 10.0,
                        fiberG = ((line.baseFiberG * effServings) * 10.0).roundToInt() / 10.0,
                        sugarG = ((line.baseSugarG * effServings) * 10.0).roundToInt() / 10.0,
                        sodiumMg = (line.baseSodiumMg * effServings).roundToInt(),
                        saturatedFatG = line.baseSaturatedFatG?.let { ((it * effServings) * 10.0).roundToInt() / 10.0 },
                        polyFatG = line.basePolyFatG?.let { ((it * effServings) * 10.0).roundToInt() / 10.0 },
                        monoFatG = line.baseMonoFatG?.let { ((it * effServings) * 10.0).roundToInt() / 10.0 },
                        transFatG = line.baseTransFatG?.let { ((it * effServings) * 10.0).roundToInt() / 10.0 },
                        cholesterolMg = line.baseCholesterolMg?.let { ((it * effServings) * 10.0).roundToInt() / 10.0 },
                        nutrientPresenceFlags = line.nutrientPresenceFlags,
                        sourceTag = "SAVED_MEAL",
                        imageUrl = line.imageUrl,
                        localPhotoPath = line.localPhotoPath,
                        loggedAt = now + idx
                    )
                )
            }
            lines.size
        }.also { count ->
            if (count > 0) notifyUserDataMutated()
        }
    }

    suspend fun deleteSavedMeal(meal: SavedMealEntity) {
        nutritionDao.deleteSavedMeal(meal)
        notifyUserDataMutated()
    }

    suspend fun saveAuthoredRecipe(draft: AuthoredRecipeDraft): FoodItemEntity {
        val trimmedName = draft.name.trim().ifEmpty { "Homemade Recipe" }
        val safeYield = draft.yieldServings.coerceAtLeast(0.1)
        val safeServing = draft.servingLabel.trim().ifEmpty { "1 serving" }
        val totals = if (draft.ingredients.isNotEmpty()) {
            NutritionCalculations.computeRecipePerServingTotals(draft.ingredients, safeYield)
        } else {
            val hasFib = draft.manualPerServingFiberG > 0.0
            com.astra.app.data.model.ScaledNutrientSnapshot(
                calories = (draft.manualPerServingCalories ?: 0).coerceAtLeast(0),
                proteinG = (draft.manualPerServingProteinG ?: 0.0).coerceAtLeast(0.0),
                carbsG = (draft.manualPerServingCarbsG ?: 0.0).coerceAtLeast(0.0),
                fatG = (draft.manualPerServingFatG ?: 0.0).coerceAtLeast(0.0),
                fiberG = draft.manualPerServingFiberG.coerceAtLeast(0.0),
                sugarG = 0.0,
                sodiumMg = 0,
                saturatedFatG = null,
                polyFatG = null,
                monoFatG = null,
                transFatG = null,
                cholesterolMg = null,
                nutrientPresenceFlags = NutrientFlags.buildFlags(hasFiber = hasFib)
            )
        }
        val notesSummary = draft.notes.trim().ifEmpty {
            draft.ingredients.joinToString(", ") { "${it.servings}x ${it.name}" }
        }
        val now = System.currentTimeMillis()
        return db.withTransaction {
            val catalogItemBase = FoodItemEntity(
                id = draft.existingCatalogFoodId ?: 0L,
                name = trimmedName,
                category = "Custom Recipes",
                servingLabel = safeServing,
                servingGrams = 100,
                calories = totals.calories,
                proteinG = totals.proteinG,
                carbsG = totals.carbsG,
                fatG = totals.fatG,
                fiberG = totals.fiberG,
                sugarG = totals.sugarG,
                sodiumMg = totals.sodiumMg,
                saturatedFatG = totals.saturatedFatG,
                polyFatG = totals.polyFatG,
                monoFatG = totals.monoFatG,
                transFatG = totals.transFatG,
                cholesterolMg = totals.cholesterolMg,
                isIndianFood = true,
                isCustomRecipe = true,
                isCustomFood = false,
                isVerified = false,
                nutrientPresenceFlags = totals.nutrientPresenceFlags,
                ingredientsNote = notesSummary,
                source = "CUSTOM_RECIPE",
                localPhotoPath = draft.localPhotoPath
            )
            val catalogId = if (draft.existingCatalogFoodId != null) {
                nutritionDao.updateFoodItem(catalogItemBase)
                draft.existingCatalogFoodId
            } else {
                nutritionDao.insertFoodItem(catalogItemBase)
            }

            val recipeEntity = AuthoredRecipeEntity(
                id = draft.editingRecipeId ?: 0L,
                name = trimmedName,
                catalogFoodId = catalogId,
                yieldServings = safeYield,
                servingLabel = safeServing,
                notes = notesSummary,
                localPhotoPath = draft.localPhotoPath,
                createdAt = now,
                updatedAt = now
            )
            val recipeId = if (draft.editingRecipeId != null) {
                nutritionDao.updateAuthoredRecipe(recipeEntity)
                nutritionDao.deleteRecipeIngredientsForRecipe(draft.editingRecipeId)
                draft.editingRecipeId
            } else {
                nutritionDao.insertAuthoredRecipe(recipeEntity)
            }

            val ingRows = draft.ingredients.mapIndexed { idx, ing ->
                RecipeIngredientEntity(
                    recipeId = recipeId,
                    foodItemId = ing.foodItemId,
                    position = idx,
                    ingredientName = ing.name,
                    servingLabel = ing.servingLabel,
                    servings = ing.servings.coerceAtLeast(0.05),
                    baseCalories = ing.baseCalories.coerceAtLeast(0),
                    baseProteinG = ing.baseProteinG.coerceAtLeast(0.0),
                    baseCarbsG = ing.baseCarbsG.coerceAtLeast(0.0),
                    baseFatG = ing.baseFatG.coerceAtLeast(0.0),
                    baseFiberG = ing.baseFiberG.coerceAtLeast(0.0),
                    baseSugarG = ing.baseSugarG.coerceAtLeast(0.0),
                    baseSodiumMg = ing.baseSodiumMg.coerceAtLeast(0),
                    baseSaturatedFatG = ing.baseSaturatedFatG,
                    basePolyFatG = ing.basePolyFatG,
                    baseMonoFatG = ing.baseMonoFatG,
                    baseTransFatG = ing.baseTransFatG,
                    baseCholesterolMg = ing.baseCholesterolMg,
                    nutrientPresenceFlags = ing.nutrientPresenceFlags
                )
            }
            nutritionDao.insertRecipeIngredients(ingRows)
            catalogItemBase.copy(id = catalogId)
        }.also { notifyUserDataMutated() }
    }

    suspend fun deleteAuthoredRecipe(recipeWithIngredients: AuthoredRecipeWithIngredients) {
        db.withTransaction {
            val catalogId = recipeWithIngredients.recipe.catalogFoodId
            nutritionDao.deleteAuthoredRecipe(recipeWithIngredients.recipe)
            if (catalogId != null) {
                nutritionDao.getFoodItemByIdOnce(catalogId)?.let { item ->
                    if (item.isCustomRecipe) nutritionDao.deleteFoodItem(item)
                }
            }
        }
        notifyUserDataMutated()
    }

    suspend fun saveCustomFood(draft: CustomFoodDraft): FoodItemEntity {
        val trimmedName = draft.name.trim().ifEmpty { "Custom Food" }
        val flags = NutrientFlags.buildFlags(
            hasFiber = draft.fiberG != null,
            hasSugar = draft.sugarG != null,
            hasSodium = draft.sodiumMg != null,
            hasSatFat = draft.saturatedFatG != null,
            hasPolyFat = draft.polyFatG != null,
            hasMonoFat = draft.monoFatG != null,
            hasTransFat = draft.transFatG != null,
            hasCholesterol = draft.cholesterolMg != null
        )
        val entity = FoodItemEntity(
            id = draft.editingFoodId ?: 0L,
            name = trimmedName,
            category = draft.category.trim().ifEmpty { "Custom Foods" },
            servingLabel = draft.servingLabel.trim().ifEmpty { "1 serving" },
            servingGrams = draft.servingGrams.coerceAtLeast(1),
            calories = draft.calories.coerceAtLeast(0),
            proteinG = draft.proteinG.coerceAtLeast(0.0),
            carbsG = draft.carbsG.coerceAtLeast(0.0),
            fatG = draft.fatG.coerceAtLeast(0.0),
            fiberG = (draft.fiberG ?: 0.0).coerceAtLeast(0.0),
            sugarG = (draft.sugarG ?: 0.0).coerceAtLeast(0.0),
            sodiumMg = (draft.sodiumMg ?: 0).coerceAtLeast(0),
            saturatedFatG = draft.saturatedFatG?.coerceAtLeast(0.0),
            polyFatG = draft.polyFatG?.coerceAtLeast(0.0),
            monoFatG = draft.monoFatG?.coerceAtLeast(0.0),
            transFatG = draft.transFatG?.coerceAtLeast(0.0),
            cholesterolMg = draft.cholesterolMg?.coerceAtLeast(0.0),
            isIndianFood = false,
            isCustomRecipe = false,
            isCustomFood = true,
            isVerified = false,
            nutrientPresenceFlags = flags,
            source = "CUSTOM_FOOD",
            localPhotoPath = draft.localPhotoPath
        )
        val id = if (draft.editingFoodId != null) {
            nutritionDao.updateFoodItem(entity)
            draft.editingFoodId
        } else {
            nutritionDao.insertFoodItem(entity)
        }
        notifyUserDataMutated()
        return entity.copy(id = id)
    }

    suspend fun logExerciseEnergy(
        epochDay: Long,
        title: String,
        caloriesBurned: Int,
        durationMinutes: Int = 30,
        workoutSessionId: Long? = null,
        originKey: String? = null
    ): Long {
        val cleanOrigin = originKey?.takeIf { it.isNotBlank() }
        if (cleanOrigin != null) {
            val existing = nutritionDao.findExerciseEnergyByOrigin(cleanOrigin)
            if (existing != null) return existing.id
        }
        return nutritionDao.insertExerciseEnergy(
            ExerciseEnergyEntity(
                dateEpochDay = epochDay,
                title = title.trim().ifEmpty { "Exercise" },
                caloriesBurned = caloriesBurned.coerceAtLeast(0),
                durationMinutes = durationMinutes.coerceAtLeast(1),
                workoutSessionId = workoutSessionId,
                originKey = cleanOrigin
            )
        ).also { notifyUserDataMutated() }
    }

    suspend fun deleteExerciseEnergy(entry: ExerciseEnergyEntity) {
        nutritionDao.deleteExerciseEnergy(entry)
        notifyUserDataMutated()
    }

    suspend fun saveNutritionGoalHistory(entry: NutritionGoalHistoryEntity): Long =
        nutritionDao.upsertNutritionGoalHistory(entry).also { notifyUserDataMutated() }

    suspend fun logManualSteps(epochDay: Long, steps: Int) {
        nutritionDao.upsertSteps(
            StepsLogEntity(
                dateEpochDay = epochDay,
                steps = steps.coerceAtLeast(0),
                source = "MANUAL",
                updatedAt = System.currentTimeMillis()
            )
        )
        notifyUserDataMutated()
    }

    suspend fun clearStepsForDay(epochDay: Long) {
        nutritionDao.deleteStepsForDay(epochDay)
        notifyUserDataMutated()
    }

    suspend fun cacheFoodItem(item: FoodItemEntity): Long {
        if (item.barcode.isNotBlank()) {
            nutritionDao.findFoodByBarcode(item.barcode)?.let { return it.id }
        }
        nutritionDao.findFoodByName(item.name)?.let { return it.id }
        return nutritionDao.insertFoodItem(item)
    }

    suspend fun lookupOrFetchBarcode(barcode: String): FoodItemEntity? =
        (lookupOrFetchBarcodeDetailed(barcode) as? BarcodeLookupOutcome.Found)?.item

    suspend fun lookupOrFetchBarcodeDetailed(barcode: String): BarcodeLookupOutcome {
        val clean = barcode.trim()
        if (clean.isEmpty()) return BarcodeLookupOutcome.NotFound("")
        synchronized(cacheLock) { barcodeMemoryCache[clean] }?.let {
            return BarcodeLookupOutcome.Found(it)
        }
        nutritionDao.findFoodByBarcode(clean)?.let { cachedDb ->
            synchronized(cacheLock) { barcodeMemoryCache[clean] = cachedDb }
            return BarcodeLookupOutcome.Found(cachedDb)
        }

        val attempt = runCatching { NutritionApiClients.openFoodFacts.getProductByBarcode(clean) }
        if (attempt.isFailure) {
            return BarcodeLookupOutcome.Error(
                barcode = clean,
                message = "Offline or network error looking up barcode $clean"
            )
        }
        val resp = attempt.getOrNull()
        val product = resp?.takeIf { it.status == 1 }?.product
            ?: return BarcodeLookupOutcome.NotFound(clean)
        val mapped = NutritionMappers.mapOffProductToFoodItem(product, clean)
            ?: return BarcodeLookupOutcome.NotFound(clean)
        val id = cacheFoodItem(mapped)
        val stored = mapped.copy(id = id)
        synchronized(cacheLock) { barcodeMemoryCache[clean] = stored }
        return BarcodeLookupOutcome.Found(stored)
    }

    suspend fun searchOnlineFoods(query: String, usdaApiKey: String): List<FoodItemEntity> =
        when (val res = searchOnlineFoodsDetailed(query, usdaApiKey)) {
            is OnlineSearchOutcome.Success -> res.items
            is OnlineSearchOutcome.Error -> emptyList()
        }

    suspend fun searchOnlineFoodsDetailed(query: String, usdaApiKey: String): OnlineSearchOutcome {
        val q = query.trim()
        if (q.length < 2) return OnlineSearchOutcome.Success(emptyList())
        val normKey = q.lowercase()
        synchronized(cacheLock) { onlineSearchMemoryCache[normKey] }?.let { hit ->
            if (hit.isNotEmpty()) return OnlineSearchOutcome.Success(hit)
        }

        val results = mutableListOf<FoodItemEntity>()

        val effectiveUsdaKey = usdaApiKey.trim().ifEmpty { "DEMO_KEY" }
        val (usdaAttempt, offAttempt) = coroutineScope {
            val usdaDeferred = async {
                runCatching {
                    NutritionApiClients.usda.searchFoods(query = q, apiKey = effectiveUsdaKey, pageSize = 10)
                }.onFailure { if (it is CancellationException) throw it }
            }
            val offDeferred = async {
                runCatching {
                    NutritionApiClients.openFoodFacts.searchProducts(query = q)
                }.onFailure { if (it is CancellationException) throw it }
            }
            usdaDeferred.await() to offDeferred.await()
        }
        usdaAttempt.getOrNull()?.foods.orEmpty().forEach { usdaFood ->
            NutritionMappers.mapUsdaFoodToFoodItem(usdaFood)?.let { results.add(it) }
        }
        offAttempt.getOrNull()?.products.orEmpty().take(10).forEach { prod ->
            NutritionMappers.mapOffProductToFoodItem(prod)?.let { results.add(it) }
        }

        if (usdaAttempt.isFailure && offAttempt.isFailure) {
            val roomCached = nutritionDao.getAllFoodItemsOnce()
                .filter {
                    it.name.contains(q, ignoreCase = true) &&
                        (it.source == "OPEN_FOOD_FACTS" || it.source == "USDA" || it.barcode.isNotBlank())
                }
                .take(15)
            if (roomCached.isNotEmpty()) {
                return OnlineSearchOutcome.Success(roomCached)
            }
            return OnlineSearchOutcome.Error("No network connection — check connection or add custom food below")
        }

        val cached = results.distinctBy { it.name.lowercase() }.map { item ->
            val id = cacheFoodItem(item)
            item.copy(id = id)
        }
        if (cached.isEmpty() && (usdaAttempt.isFailure || offAttempt.isFailure)) {
            return OnlineSearchOutcome.Error("One nutrition service timed out — try again or add custom food below")
        }
        if (cached.isNotEmpty()) {
            synchronized(cacheLock) { onlineSearchMemoryCache[normKey] = cached }
        }
        return OnlineSearchOutcome.Success(cached)
    }

    suspend fun cacheExerciseDemo(context: Context, exercise: ExerciseEntity): ExerciseEntity? {
        if (exercise.gifUrl.isBlank() && exercise.videoUrl.isBlank()) return null
        val path = AstraMediaHelper.downloadExerciseMedia(
            context = context,
            exerciseId = exercise.id,
            primaryUrl = exercise.gifUrl,
            secondaryUrl = exercise.videoUrl
        ) ?: return null
        val updated = exercise.copy(localGifPath = path)
        workoutDao.updateExercise(updated)
        return updated
    }

    suspend fun logQuickFood(
        name: String,
        mealType: MealType,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        epochDay: Long
    ) {
        nutritionDao.insertFoodLog(
            FoodLogEntity(
                dateEpochDay = epochDay,
                mealType = mealType,
                foodItemId = null,
                foodName = name.trim(),
                servingLabel = "Quick entry",
                servings = 1.0,
                calories = calories.coerceAtLeast(0),
                proteinG = proteinG.coerceAtLeast(0.0),
                carbsG = carbsG.coerceAtLeast(0.0),
                fatG = fatG.coerceAtLeast(0.0)
            )
        )
        notifyUserDataMutated()
    }

    suspend fun saveCustomRecipe(
        name: String,
        servingLabel: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double = 0.0,
        ingredientsNote: String = "",
        isIndianFood: Boolean = true,
        localPhotoPath: String = ""
    ): Long {
        return nutritionDao.insertFoodItem(
            FoodItemEntity(
                name = name.trim(),
                category = "Custom Recipes",
                servingLabel = servingLabel.trim().ifEmpty { "1 serving" },
                servingGrams = 100,
                calories = calories.coerceAtLeast(0),
                proteinG = proteinG.coerceAtLeast(0.0),
                carbsG = carbsG.coerceAtLeast(0.0),
                fatG = fatG.coerceAtLeast(0.0),
                fiberG = fiberG.coerceAtLeast(0.0),
                isIndianFood = isIndianFood,
                isCustomRecipe = true,
                ingredientsNote = ingredientsNote.trim(),
                source = "CUSTOM_RECIPE",
                localPhotoPath = localPhotoPath
            )
        ).also { notifyUserDataMutated() }
    }

    suspend fun deleteCustomFoodItem(item: FoodItemEntity) {
        if (item.isCustomRecipe || item.isCustomFood) {
            nutritionDao.deleteFoodItem(item)
            notifyUserDataMutated()
        }
    }

    suspend fun deleteFoodLog(log: FoodLogEntity) {
        nutritionDao.deleteFoodLog(log)
        recordDeletedTombstone(
            CloudSyncTombstones.foodKey(
                dateEpochDay = log.dateEpochDay,
                mealType = log.mealType.name,
                foodName = log.foodName,
                loggedAt = log.loggedAt,
                calories = log.calories
            )
        )
        notifyUserDataMutated()
    }

    suspend fun logWater(amountMl: Int, label: String, epochDay: Long) {
        if (amountMl == 0) return
        val inserted = db.withTransaction {
            val effectiveAmount = if (amountMl < 0) {
                val dayTotal = hydrationDao.getAllWaterLogsOnce()
                    .filter { it.dateEpochDay == epochDay }
                    .sumOf { it.amountMl }
                    .coerceAtLeast(0)
                if (dayTotal <= 0) 0 else -((-amountMl).coerceAtMost(dayTotal))
            } else {
                amountMl
            }
            if (effectiveAmount == 0) {
                false
            } else {
                hydrationDao.insertWaterLog(
                    WaterLogEntity(
                        dateEpochDay = epochDay,
                        amountMl = effectiveAmount,
                        label = label.ifBlank { if (effectiveAmount < 0) "Adjustment" else "Water" }
                    )
                )
                true
            }
        }
        if (inserted) {
            notifyUserDataMutated()
        }
    }

    suspend fun deleteWaterLog(log: WaterLogEntity) {
        hydrationDao.deleteWaterLog(log)
        notifyUserDataMutated()
    }

    suspend fun startWorkoutTransaction(
        title: String,
        planId: Long?,
        epochDay: Long,
        replaceMode: WorkoutReplaceMode = WorkoutReplaceMode.NONE
    ): StartWorkoutResult = workoutStartMutex.withLock {
        db.withTransaction {
            val existing = workoutDao.getActiveSessionOnce()
            if (existing != null) {
                when (replaceMode) {
                    WorkoutReplaceMode.NONE -> {
                        val sameRoutine = planId != null && existing.sourcePlanId == planId
                        val sameEmptyTitle = planId == null && existing.sourcePlanId == null &&
                            existing.title.equals(title.trim().ifEmpty { "Workout Session" }, ignoreCase = true)
                        if (sameRoutine || sameEmptyTitle) {
                            return@withTransaction StartWorkoutResult.ResumedExisting(existing.id)
                        }
                        return@withTransaction StartWorkoutResult.ConflictActiveSession(existing)
                    }
                    WorkoutReplaceMode.DISCARD_EXISTING -> {
                        workoutDao.deleteSessionAndSets(existing)
                    }
                    WorkoutReplaceMode.FINISH_EXISTING -> {
                        workoutDao.deleteIncompleteSessionSets(existing.id)
                        workoutDao.updateSession(
                            existing.copy(
                                completedAt = System.currentTimeMillis(),
                                restTimerDeadlineMs = null,
                                restTimerExerciseId = null
                            )
                        )
                    }
                }
            }

            val routine = if (planId != null) workoutDao.getRoutineWithExercisesOnce(planId) else null
            val finalTitle = routine?.plan?.name
                ?: title.trim().ifEmpty { "Workout Session" }

            val newSessionId = workoutDao.insertSession(
                WorkoutSessionEntity(
                    dateEpochDay = epochDay,
                    title = finalTitle,
                    sourcePlanId = routine?.plan?.id ?: planId,
                    ownerUserId = UserSessionManager.activeUserId.value
                )
            )

            if (routine != null) {
                val allExercises = workoutDao.getAllExercisesOnce()
                val catalogById = allExercises.associateBy { it.id }
                val orderedExercises = routine.exercises.sortedBy { it.exercise.position }
                orderedExercises.forEachIndexed { exPos, exWithSets ->
                    val tmplEx = exWithSets.exercise
                    val catalog = tmplEx.exerciseId?.let { catalogById[it] }
                        ?: com.astra.app.data.model.ExerciseFuzzyMatcher.resolve(tmplEx.nameSnapshot, allExercises)
                    val sessionExId = workoutDao.insertSessionExercise(
                        SessionExerciseEntity(
                            sessionId = newSessionId,
                            exerciseId = catalog?.id ?: tmplEx.exerciseId,
                            nameSnapshot = tmplEx.nameSnapshot,
                            muscleGroup = catalog?.muscleGroup ?: MuscleGroup.CHEST,
                            equipmentSnapshot = catalog?.equipment.orEmpty(),
                            isBodyweight = catalog?.isBodyweight ?: false,
                            position = exPos,
                            restSeconds = tmplEx.restSeconds,
                            note = tmplEx.note,
                            repMode = tmplEx.repMode
                        )
                    )
                    val orderedSets = exWithSets.sets.sortedBy { it.position }
                    val snapshotSets = orderedSets.mapIndexed { setPos, tmplSet ->
                        val fixedReps = tmplSet.repsMin != null && tmplSet.repsMin == tmplSet.repsMax
                        val draftReps = if (fixedReps) tmplSet.repsMin.toString() else ""
                        val draftKg = tmplSet.kg?.let { formatKgString(it) } ?: ""
                        SessionSetEntity(
                            sessionExerciseId = sessionExId,
                            position = setPos,
                            targetKg = tmplSet.kg,
                            targetRepsMin = tmplSet.repsMin,
                            targetRepsMax = tmplSet.repsMax,
                            draftKgText = draftKg,
                            draftRepsText = draftReps,
                            isCompleted = false
                        )
                    }
                    if (snapshotSets.isNotEmpty()) {
                        workoutDao.insertSessionSets(snapshotSets)
                    }
                }
            }
            StartWorkoutResult.Started(newSessionId)
        }
    }

    suspend fun startWorkoutSession(title: String, epochDay: Long): Long {
        return workoutDao.insertSession(
            WorkoutSessionEntity(
                dateEpochDay = epochDay,
                title = title.trim().ifEmpty { "Workout Session" },
                ownerUserId = UserSessionManager.activeUserId.value
            )
        )
    }

    suspend fun getWorkoutSessionById(sessionId: Long): WorkoutSessionEntity? =
        workoutDao.getSessionById(sessionId)

    suspend fun hasExistingUserProfileOnce(): Boolean =
        profileDao.getProfileOnce() != null

    suspend fun finishWorkoutSession(session: WorkoutSessionEntity, notes: String = session.notes) {
        finishWorkoutSessionDetails(
            session = session,
            title = session.title,
            notes = notes.trim().ifEmpty { session.notes },
            dateEpochDay = session.dateEpochDay,
            startedAt = session.startedAt,
            completedAt = System.currentTimeMillis(),
            gymName = session.gymName,
            ownerUserId = UserSessionManager.activeUserId.value
        )
    }

    suspend fun finishWorkoutSessionDetails(
        session: WorkoutSessionEntity,
        title: String,
        notes: String,
        dateEpochDay: Long,
        startedAt: Long,
        completedAt: Long,
        gymName: String?,
        ownerUserId: String
    ): Pair<WorkoutSessionEntity, Int> {
        val sanitizedOwner = UserSessionManager.sanitizeUserId(ownerUserId)
        val updated = session.copy(
            title = title.trim().ifEmpty { session.title },
            notes = notes.trim(),
            dateEpochDay = dateEpochDay,
            startedAt = startedAt,
            completedAt = completedAt,
            gymName = gymName?.trim()?.takeIf { it.isNotEmpty() },
            ownerUserId = sanitizedOwner,
            restTimerExerciseId = null,
            restTimerDeadlineMs = null
        )
        val totalCompleted = db.withTransaction {
            workoutDao.deleteIncompleteSessionSets(session.id)
            workoutDao.updateSession(updated)
            workoutDao.countCompletedSessions()
        }
        notifyUserDataMutated()
        return updated to totalCompleted
    }

    suspend fun getPendingPhotoSessions(): List<WorkoutSessionEntity> =
        db.workoutDao().getAllSessionsOnce().filter { session ->
            !session.photoLocalPath.isNullOrBlank() &&
                (session.photoSyncStatus == PhotoSyncStatus.PENDING ||
                    session.photoSyncStatus == PhotoSyncStatus.FAILED)
        }

    suspend fun getSessionsMissingLocalPhoto(): List<WorkoutSessionEntity> =
        db.workoutDao().getAllSessionsOnce().filter { session ->
            !session.photoRemoteUrl.isNullOrBlank() &&
                (session.photoLocalPath.isNullOrBlank() || !java.io.File(session.photoLocalPath).exists())
        }

    suspend fun updateSessionPhotoMetadata(
        sessionId: Long,
        ownerUserId: String,
        photoLocalPath: String?,
        photoRemoteUrl: String?,
        photoSyncStatus: String,
        notifyCloudSync: Boolean = true
    ) {
        val existing = workoutDao.getSessionById(sessionId) ?: return
        workoutDao.updateSession(
            existing.copy(
                ownerUserId = UserSessionManager.sanitizeUserId(ownerUserId),
                photoLocalPath = photoLocalPath,
                photoRemoteUrl = photoRemoteUrl ?: existing.photoRemoteUrl,
                photoSyncStatus = photoSyncStatus.ifBlank { PhotoSyncStatus.NONE }
            )
        )
        if (notifyCloudSync) {
            notifyUserDataMutated()
        }
    }

    suspend fun deleteWorkoutSession(session: WorkoutSessionEntity) {
        db.withTransaction {
            workoutDao.deleteSessionAndSets(session)
        }
        recordDeletedTombstone(
            CloudSyncTombstones.workoutKey(session.startedAt, session.title, session.dateEpochDay)
        )
        notifyUserDataMutated()
    }

    suspend fun exportActiveWorkoutDraft(): ActiveWorkoutDraftSnapshot? {
        val active = workoutDao.getActiveSessionOnce() ?: return null
        val exercises = workoutDao.getSessionExercisesOnce(active.id)
        val exWithSets = exercises.map { ex ->
            ex to workoutDao.getSessionSetsOnce(ex.id)
        }
        val sets = workoutDao.getAllSetsOnce().filter { it.sessionId == active.id }
        return ActiveWorkoutDraftSnapshot(
            session = active,
            exercises = exWithSets,
            loggedSets = sets
        )
    }

    suspend fun importActiveWorkoutDraft(
        draft: ActiveWorkoutDraftSnapshot,
        newOwnerUserId: String
    ): Long {
        val sanitizedOwner = UserSessionManager.sanitizeUserId(newOwnerUserId)
        return db.withTransaction {
            val existingActive = workoutDao.getActiveSessionOnce()
            if (existingActive != null) {
                workoutDao.deleteSessionAndSets(existingActive)
            }
            val newSessionId = workoutDao.insertSession(
                draft.session.copy(
                    id = 0L,
                    ownerUserId = sanitizedOwner,
                    photoLocalPath = null,
                    photoRemoteUrl = null,
                    photoSyncStatus = PhotoSyncStatus.NONE
                )
            )
            val oldSetIdToNewSetId = mutableMapOf<Long, Long>()
            for ((ex, sets) in draft.exercises) {
                val newExId = workoutDao.insertSessionExercise(
                    ex.copy(id = 0L, sessionId = newSessionId)
                )
                for (set in sets) {
                    val newSetId = workoutDao.insertSessionSet(
                        set.copy(id = 0L, sessionExerciseId = newExId)
                    )
                    oldSetIdToNewSetId[set.id] = newSetId
                }
            }
            for (ws in draft.loggedSets) {
                val mappedSetId = ws.sessionSetId?.let { oldSetIdToNewSetId[it] }
                workoutDao.insertSet(
                    ws.copy(
                        id = 0L,
                        sessionId = newSessionId,
                        sessionSetId = mappedSetId
                    )
                )
            }
            newSessionId
        }
    }

    suspend fun addExerciseToSession(sessionId: Long, exercise: ExerciseEntity) {
        db.withTransaction {
            val current = workoutDao.getSessionExercisesOnce(sessionId)
            val nextPos = (current.maxOfOrNull { it.position } ?: -1) + 1
            val sessExId = workoutDao.insertSessionExercise(
                SessionExerciseEntity(
                    sessionId = sessionId,
                    exerciseId = exercise.id,
                    nameSnapshot = exercise.name,
                    muscleGroup = exercise.muscleGroup,
                    equipmentSnapshot = exercise.equipment,
                    isBodyweight = exercise.isBodyweight,
                    position = nextPos,
                    restSeconds = 90,
                    note = "",
                    repMode = RepMode.FIXED
                )
            )
            workoutDao.insertSessionSet(
                SessionSetEntity(
                    sessionExerciseId = sessExId,
                    position = 0,
                    targetKg = null,
                    targetRepsMin = null,
                    targetRepsMax = null,
                    draftKgText = "",
                    draftRepsText = "",
                    isCompleted = false
                )
            )
        }.also {
            notifyUserDataMutated()
        }
    }

    suspend fun removeSessionExercise(sessionId: Long, sessionExerciseId: Long) {
        db.withTransaction {
            val sets = workoutDao.getSessionSetsOnce(sessionExerciseId)
            sets.forEach {
                workoutDao.deletePersonalRecordBySessionSetId(it.id)
                workoutDao.deleteSetBySessionSetId(it.id)
            }
            val target = workoutDao.getSessionExerciseById(sessionExerciseId) ?: return@withTransaction
            workoutDao.deleteSessionExercise(target)
            reindexSessionExercises(sessionId)
        }
        notifyUserDataMutated()
    }

    suspend fun moveSessionExercise(sessionId: Long, sessionExerciseId: Long, delta: Int) {
        db.withTransaction {
            val ordered = workoutDao.getSessionExercisesOnce(sessionId).sortedBy { it.position }.toMutableList()
            val idx = ordered.indexOfFirst { it.id == sessionExerciseId }
            val targetIdx = idx + delta
            if (idx !in ordered.indices || targetIdx !in ordered.indices) return@withTransaction
            val item = ordered.removeAt(idx)
            ordered.add(targetIdx, item)
            // Assign temporary negative positions first to avoid UNIQUE(sessionId, position) collisions
            ordered.forEachIndexed { pos, ex ->
                workoutDao.updateSessionExercise(ex.copy(position = -(pos + 100)))
            }
            ordered.forEachIndexed { pos, ex ->
                workoutDao.updateSessionExercise(ex.copy(position = pos))
            }
        }
    }

    private suspend fun reindexSessionExercises(sessionId: Long) {
        val remaining = workoutDao.getSessionExercisesOnce(sessionId).sortedBy { it.position }
        remaining.forEachIndexed { pos, ex ->
            workoutDao.updateSessionExercise(ex.copy(position = -(pos + 100)))
        }
        remaining.forEachIndexed { pos, ex ->
            workoutDao.updateSessionExercise(ex.copy(position = pos))
        }
    }

    suspend fun updateSessionExerciseRest(sessionExerciseId: Long, restSeconds: Int?) {
        val ex = workoutDao.getSessionExerciseById(sessionExerciseId) ?: return
        workoutDao.updateSessionExercise(ex.copy(restSeconds = restSeconds))
        notifyUserDataMutated()
    }

    suspend fun updateSessionExerciseNote(sessionExerciseId: Long, note: String) {
        val ex = workoutDao.getSessionExerciseById(sessionExerciseId) ?: return
        workoutDao.updateSessionExercise(ex.copy(note = note))
        notifyUserDataMutated()
    }

    suspend fun addSetToSessionExercise(sessionExerciseId: Long) {
        db.withTransaction {
            val existing = workoutDao.getSessionSetsOnce(sessionExerciseId).sortedBy { it.position }
            val nextPos = (existing.maxOfOrNull { it.position } ?: -1) + 1
            val template = existing.lastOrNull()
            workoutDao.insertSessionSet(
                SessionSetEntity(
                    sessionExerciseId = sessionExerciseId,
                    position = nextPos,
                    targetKg = template?.targetKg,
                    targetRepsMin = template?.targetRepsMin,
                    targetRepsMax = template?.targetRepsMax,
                    draftKgText = template?.draftKgText ?: "",
                    draftRepsText = if (template != null &&
                        template.targetRepsMin != null &&
                        template.targetRepsMin == template.targetRepsMax
                    ) {
                        template.targetRepsMin.toString()
                    } else {
                        ""
                    },
                    isCompleted = false
                )
            )
        }
        notifyUserDataMutated()
    }

    suspend fun deleteSessionSetRow(sessionSetId: Long) {
        db.withTransaction {
            val target = workoutDao.getSessionSetById(sessionSetId) ?: return@withTransaction
            workoutDao.deletePersonalRecordBySessionSetId(target.id)
            workoutDao.deleteSetBySessionSetId(target.id)
            workoutDao.deleteSessionSet(target)
            val remaining = workoutDao.getSessionSetsOnce(target.sessionExerciseId).sortedBy { it.position }
            remaining.forEachIndexed { pos, row ->
                workoutDao.updateSessionSet(row.copy(position = -(pos + 100)))
            }
            remaining.forEachIndexed { pos, row ->
                val updated = row.copy(position = pos)
                workoutDao.updateSessionSet(updated)
                val actual = workoutDao.getSetBySessionSetId(updated.id)
                if (actual != null) {
                    workoutDao.updateSet(actual.copy(setNumber = pos + 1))
                }
            }
        }
        notifyUserDataMutated()
    }

    suspend fun updateSessionSetDraft(
        sessionSetId: Long,
        draftKgText: String,
        draftRepsText: String
    ) = setToggleMutex.withLock {
        db.withTransaction {
            val setRow = workoutDao.getSessionSetById(sessionSetId) ?: return@withTransaction
            val exRow = workoutDao.getSessionExerciseById(setRow.sessionExerciseId) ?: return@withTransaction
            workoutDao.updateSessionSet(
                setRow.copy(
                    draftKgText = draftKgText,
                    draftRepsText = draftRepsText
                )
            )
            if (setRow.isCompleted) {
                val actual = workoutDao.getSetBySessionSetId(setRow.id) ?: return@withTransaction
                val parsedReps = draftRepsText.trim().toIntOrNull()
                val parsedKg = if (exRow.isBodyweight && draftKgText.isBlank()) {
                    0.0
                } else {
                    draftKgText.trim().toDoubleOrNull()?.takeIf { it.isFinite() }
                }
                if (parsedReps != null && parsedReps > 0 && parsedKg != null && parsedKg >= 0.0) {
                    val catalogId = exRow.exerciseId ?: 0L
                    val prEval = evaluatePrAgainstHistory(
                        sessionId = exRow.sessionId,
                        exerciseId = catalogId,
                        exerciseName = exRow.nameSnapshot,
                        isBodyweight = exRow.isBodyweight,
                        weightKg = parsedKg,
                        reps = parsedReps,
                        excludeSessionSetId = setRow.id
                    )
                    workoutDao.updateSet(
                        actual.copy(
                            reps = parsedReps,
                            weightKg = parsedKg,
                            isPersonalRecord = prEval.isPersonalRecord,
                            prDetail = prEval.detailLabel
                        )
                    )
                    workoutDao.deletePersonalRecordBySessionSetId(setRow.id)
                    if (prEval.isPersonalRecord) {
                        workoutDao.insertPersonalRecord(
                            PersonalRecordEntity(
                                exerciseId = catalogId,
                                exerciseName = exRow.nameSnapshot,
                                sessionId = exRow.sessionId,
                                weightKg = parsedKg,
                                reps = parsedReps,
                                estimatedOneRmKg = prEval.estimated1RmKg,
                                volumeKg = prEval.setVolumeKg,
                                prDetail = prEval.detailLabel,
                                sessionSetId = setRow.id
                            )
                        )
                    }
                }
            }
        }
        notifyUserDataMutated()
    }

    suspend fun toggleSessionSetCompletion(
        sessionSetId: Long,
        targetCompleted: Boolean? = null
    ): ToggleSessionSetResult = setToggleMutex.withLock {
        db.withTransaction {
            val setRow = workoutDao.getSessionSetById(sessionSetId)
                ?: return@withTransaction ToggleSessionSetResult.InvalidInput
            val exRow = workoutDao.getSessionExerciseById(setRow.sessionExerciseId)
                ?: return@withTransaction ToggleSessionSetResult.InvalidInput

            val desired = targetCompleted ?: !setRow.isCompleted
            if (!desired) {
                workoutDao.updateSessionSet(setRow.copy(isCompleted = false))
                workoutDao.deletePersonalRecordBySessionSetId(setRow.id)
                workoutDao.deleteSetBySessionSetId(setRow.id)
                return@withTransaction ToggleSessionSetResult.Unchecked
            }

            // Guard against rapid double-tap races via targetCompleted + unique sessionSetId
            val existingActual = workoutDao.getSetBySessionSetId(setRow.id)
            if (setRow.isCompleted || existingActual != null) {
                if (!setRow.isCompleted) {
                    workoutDao.updateSessionSet(setRow.copy(isCompleted = true))
                }
                return@withTransaction ToggleSessionSetResult.AlreadyCompleted
            }

            val parsedReps = setRow.draftRepsText.trim().toIntOrNull()
                ?.takeIf { it > 0 }
                ?: return@withTransaction ToggleSessionSetResult.InvalidInput

            val parsedKg = if (exRow.isBodyweight && setRow.draftKgText.isBlank()) {
                0.0
            } else {
                setRow.draftKgText.trim().toDoubleOrNull()
                    ?.takeIf { it.isFinite() && it >= 0.0 }
                    ?: return@withTransaction ToggleSessionSetResult.InvalidInput
            }

            val catalogId = exRow.exerciseId ?: 0L
            val prEval = evaluatePrAgainstHistory(
                sessionId = exRow.sessionId,
                exerciseId = catalogId,
                exerciseName = exRow.nameSnapshot,
                isBodyweight = exRow.isBodyweight,
                weightKg = parsedKg,
                reps = parsedReps,
                excludeSessionSetId = setRow.id
            )

            val insertedId = workoutDao.insertSetIfAbsent(
                WorkoutSetEntity(
                    sessionId = exRow.sessionId,
                    exerciseId = catalogId,
                    exerciseName = exRow.nameSnapshot,
                    muscleGroup = exRow.muscleGroup,
                    setNumber = setRow.position + 1,
                    reps = parsedReps,
                    weightKg = parsedKg,
                    rpe = 8.0,
                    isPersonalRecord = prEval.isPersonalRecord,
                    prDetail = prEval.detailLabel,
                    sessionSetId = setRow.id
                )
            )
            workoutDao.updateSessionSet(setRow.copy(isCompleted = true))
            if (insertedId == -1L) {
                return@withTransaction ToggleSessionSetResult.AlreadyCompleted
            }
            if (prEval.isPersonalRecord) {
                workoutDao.insertPersonalRecord(
                    PersonalRecordEntity(
                        exerciseId = catalogId,
                        exerciseName = exRow.nameSnapshot,
                        sessionId = exRow.sessionId,
                        weightKg = parsedKg,
                        reps = parsedReps,
                        estimatedOneRmKg = prEval.estimated1RmKg,
                        volumeKg = prEval.setVolumeKg,
                        prDetail = prEval.detailLabel,
                        sessionSetId = setRow.id
                    )
                )
            }
            ToggleSessionSetResult.Completed(
                isPersonalRecord = prEval.isPersonalRecord,
                restSeconds = exRow.restSeconds,
                exerciseName = exRow.nameSnapshot,
                prDetail = prEval.detailLabel
            )
        }.also { res ->
            if (res is ToggleSessionSetResult.Completed || res == ToggleSessionSetResult.Unchecked) {
                notifyUserDataMutated()
            }
        }
    }

    suspend fun updateSessionRestTimer(
        sessionId: Long,
        exerciseId: Long?,
        deadlineMs: Long?
    ) {
        val active = workoutDao.getActiveSessionOnce() ?: return
        if (active.id != sessionId) return
        workoutDao.updateSession(
            active.copy(
                restTimerExerciseId = exerciseId,
                restTimerDeadlineMs = deadlineMs
            )
        )
    }

    suspend fun logWorkoutSet(
        sessionId: Long,
        exercise: ExerciseEntity,
        setNumber: Int,
        reps: Int,
        weightKg: Double,
        rpe: Double
    ): Boolean {
        val safeWeight = weightKg.coerceAtLeast(0.0)
        val safeReps = reps.coerceAtLeast(1)
        val prEval = evaluatePrAgainstHistory(
            sessionId = sessionId,
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            isBodyweight = exercise.isBodyweight,
            weightKg = safeWeight,
            reps = safeReps
        )

        workoutDao.insertSet(
            WorkoutSetEntity(
                sessionId = sessionId,
                exerciseId = exercise.id,
                exerciseName = exercise.name,
                muscleGroup = exercise.muscleGroup,
                setNumber = setNumber,
                reps = reps.coerceAtLeast(1),
                weightKg = weightKg.coerceAtLeast(0.0),
                rpe = rpe.coerceIn(1.0, 10.0),
                isPersonalRecord = prEval.isPersonalRecord,
                prDetail = prEval.detailLabel
            )
        )
        notifyUserDataMutated()
        return prEval.isPersonalRecord
    }

    private suspend fun evaluatePrAgainstHistory(
        sessionId: Long,
        exerciseId: Long,
        exerciseName: String,
        isBodyweight: Boolean,
        weightKg: Double,
        reps: Int,
        excludeSessionSetId: Long? = null
    ): com.astra.app.data.model.PersonalRecordEvaluation {
        val completedOtherSessionIds = workoutDao.getAllSessionsOnce()
            .asSequence()
            .filter { it.completedAt != null && it.id != sessionId }
            .map { it.id }
            .toSet()

        val candidateSets = (
            (if (exerciseId > 0L) workoutDao.getSetsForExercise(exerciseId) else emptyList<WorkoutSetEntity>()) +
                workoutDao.getSetsForExerciseName(exerciseName)
            )
            .distinctBy { it.id }
            .filter { excludeSessionSetId == null || it.sessionSetId != excludeSessionSetId }

        val historicalCompletedSets = candidateSets.filter { it.sessionId in completedOtherSessionIds }
        val baselineSets = if (historicalCompletedSets.isEmpty()) {
            emptyList()
        } else {
            candidateSets.filter { it.sessionId in completedOtherSessionIds || it.sessionId == sessionId }
        }

        return com.astra.app.data.model.PersonalRecordEngine.evaluateSet(
            weightKg = weightKg,
            reps = reps,
            isBodyweight = isBodyweight,
            priorSets = baselineSets
        )
    }

    suspend fun getLastSetForExercise(exerciseId: Long): WorkoutSetEntity? {
        return workoutDao.getLastSetForExercise(exerciseId)
    }

    suspend fun updateWorkoutSet(set: WorkoutSetEntity) {
        workoutDao.updateSet(set)
        notifyUserDataMutated()
    }

    suspend fun deleteWorkoutSet(set: WorkoutSetEntity) {
        workoutDao.deleteSet(set)
        notifyUserDataMutated()
    }

    suspend fun saveRoutineDraft(draft: RoutineEditorDraft): Long {
        val cleanTitle = draft.title.trim()
        require(cleanTitle.isNotEmpty()) { "Routine title cannot be empty" }
        require(draft.exercises.isNotEmpty()) { "Routine requires at least one exercise" }
        draft.exercises.forEach { ex ->
            ex.sets.forEach { set ->
                require(set.isValid) { "Invalid set load or rep range in ${ex.nameSnapshot}" }
            }
        }
        val namesCsv = draft.exercises.joinToString(", ") { it.nameSnapshot.trim() }
        val finalSubtitle = draft.subtitle.trim().ifEmpty {
            "${draft.exercises.size} exercises"
        }

        val scheduleCsv = com.astra.app.data.model.formatScheduleDaysCsv(draft.scheduleDays)
        return db.withTransaction {
            val planId = if (draft.editingPlanId != null && draft.editingPlanId > 0L) {
                workoutDao.updateWorkoutPlan(
                    WorkoutPlanEntity(
                        id = draft.editingPlanId,
                        name = cleanTitle,
                        subtitle = finalSubtitle,
                        exerciseNamesCsv = namesCsv,
                        isHomeFriendly = draft.isHomeFriendly,
                        scheduleDaysCsv = scheduleCsv
                    )
                )
                workoutDao.deleteRoutineExercisesForPlan(draft.editingPlanId)
                draft.editingPlanId
            } else {
                workoutDao.insertWorkoutPlan(
                    WorkoutPlanEntity(
                        name = cleanTitle,
                        subtitle = finalSubtitle,
                        exerciseNamesCsv = namesCsv,
                        isHomeFriendly = draft.isHomeFriendly,
                        scheduleDaysCsv = scheduleCsv
                    )
                )
            }

            val allCatalog = workoutDao.getAllExercisesOnce()
            draft.exercises.forEachIndexed { exPos, exDraft ->
                val resolvedId = exDraft.exerciseId
                    ?: com.astra.app.data.model.ExerciseFuzzyMatcher.resolve(exDraft.nameSnapshot, allCatalog)?.id
                val reId = workoutDao.insertRoutineExercise(
                    RoutineExerciseEntity(
                        planId = planId,
                        exerciseId = resolvedId,
                        nameSnapshot = exDraft.nameSnapshot.trim(),
                        position = exPos,
                        restSeconds = exDraft.restSeconds,
                        note = exDraft.note.trim(),
                        repMode = exDraft.repMode
                    )
                )
                val safeSets = if (exDraft.sets.isEmpty()) {
                    listOf(com.astra.app.data.model.RoutineSetDraft(clientId = 1L))
                } else {
                    exDraft.sets
                }
                workoutDao.insertRoutineSets(
                    safeSets.mapIndexed { setPos, setDraft ->
                        val minR = setDraft.repsMin
                        val maxR = when {
                            exDraft.repMode == RepMode.FIXED -> minR
                            setDraft.repsMax != null -> setDraft.repsMax
                            else -> minR
                        }
                        RoutineSetEntity(
                            routineExerciseId = reId,
                            position = setPos,
                            kg = setDraft.kg,
                            repsMin = minR,
                            repsMax = maxR
                        )
                    }
                )
            }
            planId
        }.also {
            clearDeletedTombstone(CloudSyncTombstones.routineKey(draft.title))
            notifyUserDataMutated()
        }
    }

    suspend fun seedStarterSplit(split: StarterWorkoutSplit) {
        if (split == StarterWorkoutSplit.EMPTY) return
        val existingPlans = workoutDao.getAllWorkoutPlansOnce()
        if (existingPlans.isNotEmpty()) return

        val catalog = workoutDao.getAllExercisesOnce()
        var nextClientId = 1L

        fun buildExerciseDraft(
            preferredNames: List<String>,
            fallbackGroup: MuscleGroup,
            setsCount: Int,
            repsMin: Int,
            repsMax: Int
        ): com.astra.app.data.model.RoutineExerciseDraft {
            val matched = preferredNames.firstNotNullOfOrNull { query ->
                com.astra.app.data.model.ExerciseFuzzyMatcher.resolve(query, catalog)
            } ?: catalog.firstOrNull { it.muscleGroup == fallbackGroup }

            val name = matched?.name ?: preferredNames.first()
            return com.astra.app.data.model.RoutineExerciseDraft(
                clientId = nextClientId++,
                exerciseId = matched?.id,
                nameSnapshot = name,
                muscleGroup = matched?.muscleGroup ?: fallbackGroup,
                equipmentSnapshot = matched?.equipment.orEmpty(),
                gifUrl = matched?.gifUrl.orEmpty(),
                localGifPath = matched?.localGifPath.orEmpty(),
                restSeconds = 90,
                repMode = com.astra.app.data.model.RepMode.RANGE,
                sets = (1..setsCount).map {
                    com.astra.app.data.model.RoutineSetDraft(
                        clientId = nextClientId++,
                        repsMin = repsMin,
                        repsMax = repsMax
                    )
                }
            )
        }

        val drafts = when (split) {
            StarterWorkoutSplit.PPL -> listOf(
                RoutineEditorDraft(
                    title = "Push Day",
                    subtitle = "Chest, Shoulders & Triceps",
                    scheduleDays = setOf(1, 4),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Barbell Bench Press", "Bench Press"), MuscleGroup.CHEST, 3, 6, 8),
                        buildExerciseDraft(listOf("Incline Dumbbell Press", "Incline Bench Press"), MuscleGroup.CHEST, 3, 8, 12),
                        buildExerciseDraft(listOf("Overhead Press", "Shoulder Press"), MuscleGroup.SHOULDERS, 3, 8, 10),
                        buildExerciseDraft(listOf("Lateral Raise", "Dumbbell Lateral Raise"), MuscleGroup.SHOULDERS, 3, 12, 15),
                        buildExerciseDraft(listOf("Tricep Pushdown", "Cable Tricep Pushdown"), MuscleGroup.ARMS, 3, 10, 12)
                    )
                ),
                RoutineEditorDraft(
                    title = "Pull Day",
                    subtitle = "Back, Rear Delts & Biceps",
                    scheduleDays = setOf(2, 5),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Lat Pulldown", "Pull Up"), MuscleGroup.BACK, 3, 8, 12),
                        buildExerciseDraft(listOf("Barbell Row", "Seated Cable Row"), MuscleGroup.BACK, 3, 8, 10),
                        buildExerciseDraft(listOf("Face Pull", "Rear Delt Fly"), MuscleGroup.SHOULDERS, 3, 12, 15),
                        buildExerciseDraft(listOf("Dumbbell Curl", "Barbell Curl"), MuscleGroup.ARMS, 3, 10, 12)
                    )
                ),
                RoutineEditorDraft(
                    title = "Legs Day",
                    subtitle = "Quads, Hamstrings & Calves",
                    scheduleDays = setOf(3, 6),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Barbell Squat", "Squat"), MuscleGroup.LEGS, 3, 6, 8),
                        buildExerciseDraft(listOf("Romanian Deadlift", "Stiff Leg Deadlift"), MuscleGroup.LEGS, 3, 8, 10),
                        buildExerciseDraft(listOf("Leg Press", "Lunges"), MuscleGroup.LEGS, 3, 10, 12),
                        buildExerciseDraft(listOf("Standing Calf Raise", "Calf Raise"), MuscleGroup.LEGS, 3, 12, 16)
                    )
                )
            )

            StarterWorkoutSplit.UPPER_LOWER -> listOf(
                RoutineEditorDraft(
                    title = "Upper Body",
                    subtitle = "Horizontal & Vertical Push/Pull",
                    scheduleDays = setOf(1, 4),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Barbell Bench Press", "Bench Press"), MuscleGroup.CHEST, 3, 6, 8),
                        buildExerciseDraft(listOf("Barbell Row", "Seated Cable Row"), MuscleGroup.BACK, 3, 8, 10),
                        buildExerciseDraft(listOf("Overhead Press", "Dumbbell Shoulder Press"), MuscleGroup.SHOULDERS, 3, 8, 10),
                        buildExerciseDraft(listOf("Lat Pulldown", "Pull Up"), MuscleGroup.BACK, 3, 8, 12),
                        buildExerciseDraft(listOf("Dumbbell Curl", "Tricep Pushdown"), MuscleGroup.ARMS, 3, 10, 12)
                    )
                ),
                RoutineEditorDraft(
                    title = "Lower Body",
                    subtitle = "Squat, Hinge & Core",
                    scheduleDays = setOf(2, 5),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Barbell Squat", "Squat"), MuscleGroup.LEGS, 3, 6, 8),
                        buildExerciseDraft(listOf("Romanian Deadlift"), MuscleGroup.LEGS, 3, 8, 10),
                        buildExerciseDraft(listOf("Leg Extension", "Leg Press"), MuscleGroup.LEGS, 3, 10, 12),
                        buildExerciseDraft(listOf("Seated Leg Curl", "Lying Leg Curl"), MuscleGroup.LEGS, 3, 10, 12),
                        buildExerciseDraft(listOf("Plank", "Hanging Leg Raise"), MuscleGroup.CORE, 3, 12, 15)
                    )
                )
            )

            StarterWorkoutSplit.FULL_BODY -> listOf(
                RoutineEditorDraft(
                    title = "Full Body A",
                    subtitle = "Squat, Push & Pull Compounds",
                    scheduleDays = setOf(1, 3, 5),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Barbell Squat", "Goblet Squat"), MuscleGroup.LEGS, 3, 6, 10),
                        buildExerciseDraft(listOf("Barbell Bench Press", "Push Up"), MuscleGroup.CHEST, 3, 8, 10),
                        buildExerciseDraft(listOf("Barbell Row", "Seated Cable Row"), MuscleGroup.BACK, 3, 8, 12),
                        buildExerciseDraft(listOf("Dumbbell Shoulder Press"), MuscleGroup.SHOULDERS, 3, 8, 12)
                    )
                ),
                RoutineEditorDraft(
                    title = "Full Body B",
                    subtitle = "Hinge, Pull & Conditioning",
                    scheduleDays = setOf(2, 4, 6),
                    exercises = listOf(
                        buildExerciseDraft(listOf("Romanian Deadlift", "Deadlift"), MuscleGroup.LEGS, 3, 6, 8),
                        buildExerciseDraft(listOf("Lat Pulldown", "Pull Up"), MuscleGroup.BACK, 3, 8, 12),
                        buildExerciseDraft(listOf("Incline Dumbbell Press"), MuscleGroup.CHEST, 3, 8, 12),
                        buildExerciseDraft(listOf("Plank", "Crunch"), MuscleGroup.CORE, 3, 12, 15)
                    )
                )
            )

            StarterWorkoutSplit.EMPTY -> emptyList()
        }

        drafts.forEach { draft ->
            saveRoutineDraft(draft)
        }
    }

    suspend fun repairUnlinkedRoutineExercise(routineExerciseId: Long, chosen: ExerciseEntity) {
        db.withTransaction {
            val unlinked = workoutDao.getUnlinkedRoutineExercisesOnce()
                .firstOrNull { it.id == routineExerciseId } ?: return@withTransaction
            workoutDao.updateRoutineExercise(
                unlinked.copy(
                    exerciseId = chosen.id,
                    nameSnapshot = chosen.name
                )
            )
            val routine = workoutDao.getRoutineWithExercisesOnce(unlinked.planId) ?: return@withTransaction
            val updatedCsv = routine.exercises
                .sortedBy { it.exercise.position }
                .joinToString(", ") { it.exercise.nameSnapshot }
            workoutDao.updateWorkoutPlan(routine.plan.copy(exerciseNamesCsv = updatedCsv))
        }
    }

    suspend fun createCustomExercise(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: String,
        formCue: String
    ): ExerciseEntity {
        val cleanName = name.trim()
        val isBw = equipment.equals("Bodyweight", ignoreCase = true)
        val entity = ExerciseEntity(
            name = cleanName,
            muscleGroup = muscleGroup,
            equipment = equipment.trim().ifEmpty { "Dumbbells" },
            formCue = formCue.trim().ifEmpty { "Perform with controlled tempo and full range of motion." },
            isBodyweight = isBw
        )
        val id = workoutDao.insertExercise(entity)
        notifyUserDataMutated()
        return entity.copy(id = id)
    }

    suspend fun saveWorkoutPlan(
        name: String,
        subtitle: String,
        exerciseNames: List<String>,
        isHomeFriendly: Boolean
    ): Long {
        val catalog = workoutDao.getAllExercisesOnce().groupBy { it.name.trim().lowercase() }
        val exercises = exerciseNames.mapNotNull { raw ->
            val trimmed = raw.trim()
            if (trimmed.isEmpty()) return@mapNotNull null
            val matches = catalog[trimmed.lowercase()].orEmpty()
            val match = if (matches.size == 1) matches.first() else null
            com.astra.app.data.model.RoutineExerciseDraft(
                clientId = System.nanoTime(),
                exerciseId = match?.id,
                nameSnapshot = trimmed,
                muscleGroup = match?.muscleGroup ?: MuscleGroup.CHEST,
                equipmentSnapshot = match?.equipment.orEmpty()
            )
        }
        return saveRoutineDraft(
            RoutineEditorDraft(
                title = name,
                subtitle = subtitle,
                isHomeFriendly = isHomeFriendly,
                exercises = exercises
            )
        )
    }

    suspend fun deleteWorkoutPlan(plan: WorkoutPlanEntity) {
        workoutDao.deleteWorkoutPlan(plan)
        recordDeletedTombstone(CloudSyncTombstones.routineKey(plan.name))
        notifyUserDataMutated()
    }

    private fun formatKgString(weightKg: Double): String =
        if (weightKg % 1.0 == 0.0) weightKg.roundToInt().toString() else weightKg.toString()

    suspend fun exportAllDataJson(): String {
        val root = JSONObject()
        root.put("app", "ASTRA")
        root.put("schemaVersion", 3)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val p = profileDao.getProfileOnce()
        if (p != null) {
            root.put(
                "profile",
                JSONObject().apply {
                    put("name", p.name)
                    put("age", p.age)
                    put("gender", p.gender.name)
                    put("heightCm", p.heightCm)
                    put("currentWeightKg", p.currentWeightKg)
                    put("targetWeightKg", p.targetWeightKg)
                    put("bodyFatPercent", p.bodyFatPercent ?: JSONObject.NULL)
                    put("activityLevel", p.activityLevel.name)
                    put("goal", p.goal.name)
                }
            )
        }

        root.put(
            "weightLogs",
            JSONArray().apply {
                weightDao.getAllOnce().forEach { w ->
                    put(JSONObject().apply {
                        put("dateEpochDay", w.dateEpochDay)
                        put("weightKg", w.weightKg)
                        put("note", w.note)
                        put("loggedAt", w.loggedAt)
                        put("photoPath", w.photoPath ?: JSONObject.NULL)
                    })
                }
            }
        )

        root.put(
            "customFoods",
            JSONArray().apply {
                nutritionDao.getAllFoodItemsOnce().filter { it.isCustomRecipe || it.isCustomFood }.forEach { f ->
                    put(JSONObject().apply {
                        put("name", f.name)
                        put("servingLabel", f.servingLabel)
                        put("calories", f.calories)
                        put("proteinG", f.proteinG)
                        put("carbsG", f.carbsG)
                        put("fatG", f.fatG)
                        put("isCustomRecipe", f.isCustomRecipe)
                        put("isCustomFood", f.isCustomFood)
                        put("ingredientsNote", f.ingredientsNote)
                    })
                }
            }
        )

        root.put(
            "savedMeals",
            JSONArray().apply {
                nutritionDao.getAllSavedMealsWithItemsOnce().forEach { sm ->
                    put(JSONObject().apply {
                        put("id", sm.meal.id)
                        put("name", sm.meal.name)
                        put("items", JSONArray().apply {
                            sm.items.forEach { line ->
                                put(JSONObject().apply {
                                    put("foodName", line.foodName)
                                    put("servingLabel", line.servingLabel)
                                    put("servings", line.servings)
                                    put("baseCalories", line.baseCalories)
                                    put("baseProteinG", line.baseProteinG)
                                    put("baseCarbsG", line.baseCarbsG)
                                    put("baseFatG", line.baseFatG)
                                })
                            }
                        })
                    })
                }
            }
        )

        root.put(
            "authoredRecipes",
            JSONArray().apply {
                nutritionDao.getAllAuthoredRecipesWithIngredientsOnce().forEach { ar ->
                    put(JSONObject().apply {
                        put("id", ar.recipe.id)
                        put("name", ar.recipe.name)
                        put("yieldServings", ar.recipe.yieldServings)
                        put("servingLabel", ar.recipe.servingLabel)
                        put("notes", ar.recipe.notes)
                    })
                }
            }
        )

        root.put(
            "exerciseEnergyLogs",
            JSONArray().apply {
                nutritionDao.getAllExerciseEnergyOnce().forEach { ex ->
                    put(JSONObject().apply {
                        put("dateEpochDay", ex.dateEpochDay)
                        put("title", ex.title)
                        put("caloriesBurned", ex.caloriesBurned)
                        put("durationMinutes", ex.durationMinutes)
                    })
                }
            }
        )

        root.put(
            "nutritionGoalHistory",
            JSONArray().apply {
                nutritionDao.getAllNutritionGoalHistoryOnce().forEach { g ->
                    put(JSONObject().apply {
                        put("effectiveEpochDay", g.effectiveEpochDay)
                        put("calorieTarget", g.calorieTarget)
                        put("proteinTargetG", g.proteinTargetG)
                        put("carbsTargetG", g.carbsTargetG)
                        put("fatTargetG", g.fatTargetG)
                    })
                }
            }
        )

        root.put(
            "stepsLogs",
            JSONArray().apply {
                nutritionDao.getAllStepsOnce().forEach { st ->
                    put(JSONObject().apply {
                        put("dateEpochDay", st.dateEpochDay)
                        put("steps", st.steps)
                        put("source", st.source)
                    })
                }
            }
        )

        root.put(
            "foodLogs",
            JSONArray().apply {
                nutritionDao.getAllFoodLogsOnce().forEach { l ->
                    put(JSONObject().apply {
                        put("dateEpochDay", l.dateEpochDay)
                        put("mealType", l.mealType.name)
                        put("foodName", l.foodName)
                        put("servings", l.servings)
                        put("calories", l.calories)
                        put("proteinG", l.proteinG)
                        put("carbsG", l.carbsG)
                        put("fatG", l.fatG)
                    })
                }
            }
        )

        root.put(
            "waterLogs",
            JSONArray().apply {
                hydrationDao.getAllWaterLogsOnce().forEach { w ->
                    put(JSONObject().apply {
                        put("dateEpochDay", w.dateEpochDay)
                        put("amountMl", w.amountMl)
                        put("label", w.label)
                    })
                }
            }
        )

        root.put(
            "workoutSessions",
            JSONArray().apply {
                workoutDao.getAllSessionsOnce().forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("dateEpochDay", s.dateEpochDay)
                        put("title", s.title)
                        put("startedAt", s.startedAt)
                        put("completedAt", s.completedAt ?: JSONObject.NULL)
                    })
                }
            }
        )

        root.put(
            "workoutSets",
            JSONArray().apply {
                workoutDao.getAllSetsOnce().forEach { set ->
                    put(JSONObject().apply {
                        put("sessionId", set.sessionId)
                        put("exerciseName", set.exerciseName)
                        put("setNumber", set.setNumber)
                        put("reps", set.reps)
                        put("weightKg", set.weightKg)
                        put("rpe", set.rpe)
                        put("isPersonalRecord", set.isPersonalRecord)
                    })
                }
            }
        )

        root.put(
            "moodLogs",
            JSONArray().apply {
                wellnessDao.getAllMoodLogsOnce().forEach { m ->
                    put(JSONObject().apply {
                        put("dateEpochDay", m.dateEpochDay)
                        put("moodScore", m.moodScore)
                        put("stressLevel", m.stressLevel)
                        put("energyLevel", m.energyLevel)
                        put("note", m.note)
                    })
                }
            }
        )

        root.put(
            "journalEntries",
            JSONArray().apply {
                wellnessDao.getAllJournalEntriesOnce().forEach { j ->
                    put(JSONObject().apply {
                        put("dateEpochDay", j.dateEpochDay)
                        put("entryType", j.entryType.name)
                        put("prompt", j.prompt)
                        put("content", j.content)
                    })
                }
            }
        )

        root.put(
            "sleepLogs",
            JSONArray().apply {
                wellnessDao.getAllSleepLogsOnce().forEach { s ->
                    put(JSONObject().apply {
                        put("dateEpochDay", s.dateEpochDay)
                        put("durationHours", s.durationHours)
                        put("qualityRating", s.qualityRating)
                        put("factorsCsv", s.factorsCsv)
                        put("note", s.note)
                    })
                }
            }
        )

        root.put(
            "habits",
            JSONArray().apply {
                wellnessDao.getAllHabitsOnce().forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("title", h.title)
                        put("routineTime", h.routineTime.name)
                        put("stackAnchor", h.stackAnchor)
                    })
                }
            }
        )

        root.put(
            "habitLogs",
            JSONArray().apply {
                wellnessDao.getAllHabitLogsOnce().forEach { l ->
                    put(JSONObject().apply {
                        put("habitId", l.habitId)
                        put("dateEpochDay", l.dateEpochDay)
                    })
                }
            }
        )

        root.put(
            "taskCategories",
            JSONArray().apply {
                productivityDao.getAllTaskCategoriesOnce().forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("name", c.name)
                        put("colorHex", c.colorHex)
                        put("position", c.position)
                        put("isSystemSeed", c.isSystemSeed)
                    })
                }
            }
        )

        root.put(
            "tasks",
            JSONArray().apply {
                productivityDao.getAllTasksOnce().forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("priority", t.priority.name)
                        put("categoryId", t.categoryId ?: JSONObject.NULL)
                        put("dueEpochDay", t.dueEpochDay ?: JSONObject.NULL)
                        put("dueMinuteOfDay", t.dueMinuteOfDay ?: JSONObject.NULL)
                        put("isFlagged", t.isFlagged)
                        put("reminderAtMillis", t.reminderAtMillis ?: JSONObject.NULL)
                        put("reminderOffsetMinutes", t.reminderOffsetMinutes ?: JSONObject.NULL)
                        put("notes", t.notes)
                        put("isCompleted", t.isCompleted)
                        put("completedAt", t.completedAt ?: JSONObject.NULL)
                    })
                }
            }
        )

        root.put(
            "taskSubTasks",
            JSONArray().apply {
                productivityDao.getAllTaskSubTasksOnce().forEach { s ->
                    put(JSONObject().apply {
                        put("taskId", s.taskId)
                        put("title", s.title)
                        put("position", s.position)
                        put("isCompleted", s.isCompleted)
                    })
                }
            }
        )

        root.put(
            "goals",
            JSONArray().apply {
                productivityDao.getAllGoalsOnce().forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("title", g.title)
                        put("category", g.category.name)
                        put("targetEpochDay", g.targetEpochDay ?: JSONObject.NULL)
                        put("notes", g.notes)
                    })
                }
            }
        )

        root.put(
            "goalSubTasks",
            JSONArray().apply {
                productivityDao.getAllGoalSubTasksOnce().forEach { s ->
                    put(JSONObject().apply {
                        put("goalId", s.goalId)
                        put("title", s.title)
                        put("isCompleted", s.isCompleted)
                    })
                }
            }
        )

        root.put(
            "focusSessions",
            JSONArray().apply {
                productivityDao.getAllFocusSessionsOnce().forEach { f ->
                    put(JSONObject().apply {
                        put("dateEpochDay", f.dateEpochDay)
                        put("label", f.label)
                        put("durationMinutes", f.durationMinutes)
                    })
                }
            }
        )

        root.put(
            "quickNotes",
            JSONArray().apply {
                productivityDao.getAllQuickNotesOnce().forEach { n ->
                    put(JSONObject().apply {
                        put("content", n.content)
                        put("isPinned", n.isPinned)
                    })
                }
            }
        )

        return root.toString(2)
    }

    suspend fun importAllDataJson(rawJson: String): Result<String> = runCatching {
        val root = JSONObject(rawJson)
        require(root.optString("app") == "ASTRA") { "Not an ASTRA backup file." }
        var restoredCount = 0

        db.withTransaction {
            val profileObj = root.optJSONObject("profile")
            if (profileObj != null) {
                val current = profileDao.getProfileOnce()
                val updated = UserProfileEntity(
                    id = 1,
                    name = profileObj.optString("name", current?.name ?: "Athlete").ifBlank { "Athlete" },
                    age = profileObj.optInt("age", current?.age ?: 24).coerceIn(13, 100),
                    gender = Gender.entries.firstOrNull { g -> g.name == profileObj.optString("gender") }
                        ?: current?.gender ?: Gender.MALE,
                    heightCm = profileObj.optDouble("heightCm", current?.heightCm ?: 175.0),
                    currentWeightKg = profileObj.optDouble("currentWeightKg", current?.currentWeightKg ?: 70.0),
                    targetWeightKg = profileObj.optDouble("targetWeightKg", current?.targetWeightKg ?: 70.0),
                    bodyFatPercent = if (profileObj.isNull("bodyFatPercent")) current?.bodyFatPercent else profileObj.optDouble("bodyFatPercent"),
                    activityLevel = ActivityLevel.entries.firstOrNull { a -> a.name == profileObj.optString("activityLevel") }
                        ?: current?.activityLevel ?: ActivityLevel.MODERATE,
                    goal = FitnessGoal.entries.firstOrNull { f -> f.name == profileObj.optString("goal") }
                        ?: current?.goal ?: FitnessGoal.MAINTAIN,
                    themeMode = current?.themeMode ?: ThemeMode.DARK,
                    hydrationRemindersEnabled = current?.hydrationRemindersEnabled ?: false,
                    sleepTargetHours = current?.sleepTargetHours ?: 8.0,
                    windDownRemindersEnabled = current?.windDownRemindersEnabled ?: false,
                    windDownHour = current?.windDownHour ?: 22,
                    windDownMinute = current?.windDownMinute ?: 0,
                    updatedAt = System.currentTimeMillis()
                )
                profileDao.upsertProfile(updated)
                restoredCount += 1
            }

            root.optJSONArray("weightLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val day = obj.optLong("dateEpochDay", -1L)
                    val kg = obj.optDouble("weightKg", 0.0)
                    if (day > 0L && kg > 0.0) {
                        weightDao.insertWeight(
                            WeightLogEntity(
                                dateEpochDay = day,
                                weightKg = kg,
                                note = obj.optString("note", ""),
                                loggedAt = obj.optLong("loggedAt", System.currentTimeMillis()),
                                photoPath = obj.optString("photoPath", "").takeIf { p -> p.isNotBlank() && p != "null" } ?: ""
                            )
                        )
                        restoredCount += 1
                    }
                }
            }

            root.optJSONArray("waterLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val day = obj.optLong("dateEpochDay", -1L)
                    val ml = obj.optInt("amountMl", 0)
                    if (day > 0L && ml > 0) {
                        hydrationDao.insertWaterLog(
                            WaterLogEntity(
                                dateEpochDay = day,
                                amountMl = ml,
                                label = obj.optString("label", "Water")
                            )
                        )
                        restoredCount += 1
                    }
                }
            }

            root.optJSONArray("foodLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val day = obj.optLong("dateEpochDay", -1L)
                    val name = obj.optString("foodName", "")
                    if (day > 0L && name.isNotBlank()) {
                        val meal = MealType.entries.firstOrNull { m -> m.name == obj.optString("mealType") } ?: MealType.SNACK
                        nutritionDao.insertFoodLog(
                            FoodLogEntity(
                                dateEpochDay = day,
                                mealType = meal,
                                foodName = name,
                                servingLabel = obj.optString("servingLabel", "1 serving").ifBlank { "1 serving" },
                                servings = obj.optDouble("servings", 1.0),
                                calories = obj.optInt("calories", 0),
                                proteinG = obj.optDouble("proteinG", 0.0),
                                carbsG = obj.optDouble("carbsG", 0.0),
                                fatG = obj.optDouble("fatG", 0.0)
                            )
                        )
                        restoredCount += 1
                    }
                }
            }

            root.optJSONArray("sleepLogs")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val day = obj.optLong("dateEpochDay", -1L)
                    val hrs = obj.optDouble("durationHours", 0.0)
                    if (day > 0L && hrs > 0.0) {
                        wellnessDao.insertSleepLog(
                            SleepLogEntity(
                                dateEpochDay = day,
                                durationHours = hrs,
                                qualityRating = obj.optInt("qualityRating", 3).coerceIn(1, 5),
                                factorsCsv = obj.optString("factorsCsv", ""),
                                note = obj.optString("note", "")
                            )
                        )
                        restoredCount += 1
                    }
                }
            }

            root.optJSONArray("habits")?.let { arr ->
                val existingTitles = wellnessDao.getAllHabitsOnce().map { h -> h.title.lowercase() }.toHashSet()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    if (title.isNotEmpty() && existingTitles.add(title.lowercase())) {
                        val routine = RoutineTime.entries.firstOrNull { r -> r.name == obj.optString("routineTime") }
                            ?: RoutineTime.ANYTIME
                        wellnessDao.insertHabit(
                            HabitEntity(
                                title = title,
                                routineTime = routine,
                                stackAnchor = obj.optString("stackAnchor", "")
                            )
                        )
                        restoredCount += 1
                    }
                }
            }

            root.optJSONArray("tasks")?.let { arr ->
                val existingTitles = productivityDao.getAllTasksOnce().map { t -> "${t.title.lowercase()}|${t.dueEpochDay}" }.toHashSet()
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = obj.optString("title", "").trim()
                    val dueDay = if (obj.isNull("dueEpochDay")) null else obj.optLong("dueEpochDay")
                    if (title.isNotEmpty() && existingTitles.add("${title.lowercase()}|$dueDay")) {
                        val priority = TaskPriority.entries.firstOrNull { p -> p.name == obj.optString("priority") }
                            ?: TaskPriority.MEDIUM
                        productivityDao.insertTask(
                            TaskEntity(
                                title = title,
                                priority = priority,
                                dueEpochDay = dueDay,
                                dueMinuteOfDay = if (obj.isNull("dueMinuteOfDay")) null else obj.optInt("dueMinuteOfDay"),
                                isFlagged = obj.optBoolean("isFlagged", false),
                                notes = obj.optString("notes", ""),
                                isCompleted = obj.optBoolean("isCompleted", false),
                                completedAt = if (obj.isNull("completedAt")) null else obj.optLong("completedAt")
                            )
                        )
                        restoredCount += 1
                    }
                }
            }
        }
        "Imported $restoredCount items from backup."
    }

    suspend fun addTask(title: String, priority: TaskPriority, dueEpochDay: Long?) {
        saveTaskDraft(
            TaskDraftInput(
                title = title,
                priority = priority,
                dueEpochDay = dueEpochDay
            )
        )
    }

    suspend fun saveTaskDraft(draft: TaskDraftInput): TaskEntity? {
        val trimmedTitle = draft.title.trim()
        if (trimmedTitle.isEmpty()) return null
        val reminderAt = PlannerDateTime.computeReminderAtMillis(
            dueEpochDay = draft.dueEpochDay,
            dueMinuteOfDay = draft.dueMinuteOfDay,
            offsetMinutes = draft.reminderOffsetMinutes
        )
        return db.withTransaction {
            val existing = draft.editingTaskId?.let { productivityDao.getTaskByIdOnce(it) }
            val entity = if (existing != null) {
                existing.copy(
                    title = trimmedTitle,
                    priority = draft.priority,
                    categoryId = draft.categoryId,
                    dueEpochDay = draft.dueEpochDay,
                    dueMinuteOfDay = draft.dueMinuteOfDay,
                    isFlagged = draft.isFlagged,
                    reminderAtMillis = reminderAt,
                    reminderOffsetMinutes = draft.reminderOffsetMinutes,
                    notes = draft.notes.trim(),
                    parentTaskId = draft.parentTaskId
                ).also { productivityDao.updateTask(it) }
            } else {
                val created = TaskEntity(
                    title = trimmedTitle,
                    priority = draft.priority,
                    categoryId = draft.categoryId,
                    dueEpochDay = draft.dueEpochDay,
                    dueMinuteOfDay = draft.dueMinuteOfDay,
                    isFlagged = draft.isFlagged,
                    reminderAtMillis = reminderAt,
                    reminderOffsetMinutes = draft.reminderOffsetMinutes,
                    notes = draft.notes.trim(),
                    parentTaskId = draft.parentTaskId
                )
                val insertedId = productivityDao.insertTask(created)
                created.copy(id = insertedId)
            }

            // Preserve completion flags for matching subtask titles on edit, rebuild in order
            val existingSubsByTitle = if (existing != null) {
                productivityDao.getSubTasksForTaskOnce(entity.id)
                    .associateBy { it.title.trim().lowercase() }
            } else emptyMap()
            productivityDao.deleteTaskSubTasksForTask(entity.id)
            draft.subtasks.map { it.trim() }.filter { it.isNotEmpty() }.forEachIndexed { idx, subTitle ->
                val priorDone = existingSubsByTitle[subTitle.lowercase()]?.isCompleted == true
                productivityDao.insertTaskSubTask(
                    TaskSubTaskEntity(
                        taskId = entity.id,
                        title = subTitle,
                        position = idx,
                        isCompleted = priorDone
                    )
                )
            }
            entity
        }.also { notifyUserDataMutated() }
    }

    suspend fun toggleTask(task: TaskEntity): TaskEntity {
        val nextDone = !task.isCompleted
        val updated = task.copy(
            isCompleted = nextDone,
            completedAt = if (nextDone) System.currentTimeMillis() else null
        )
        productivityDao.updateTask(updated)
        notifyUserDataMutated()
        return updated
    }

    suspend fun restoreTask(task: TaskEntity): TaskEntity {
        productivityDao.updateTask(task)
        notifyUserDataMutated()
        return task
    }

    suspend fun toggleTaskFlag(task: TaskEntity) {
        productivityDao.updateTask(task.copy(isFlagged = !task.isFlagged))
        notifyUserDataMutated()
    }

    suspend fun deleteTask(task: TaskEntity) {
        productivityDao.deleteTask(task)
        recordDeletedTombstone(CloudSyncTombstones.taskKey(task.title, task.createdAt))
        notifyUserDataMutated()
    }

    suspend fun toggleTaskSubTask(subTask: TaskSubTaskEntity) {
        productivityDao.updateTaskSubTask(subTask.copy(isCompleted = !subTask.isCompleted))
        notifyUserDataMutated()
    }

    suspend fun addTaskSubTask(taskId: Long, title: String) {
        val cleaned = title.trim()
        if (cleaned.isEmpty()) return
        val existingCount = productivityDao.getSubTasksForTaskOnce(taskId).size
        productivityDao.insertTaskSubTask(
            TaskSubTaskEntity(
                taskId = taskId,
                title = cleaned,
                position = existingCount
            )
        )
        notifyUserDataMutated()
    }

    suspend fun deleteTaskSubTask(subTask: TaskSubTaskEntity) {
        productivityDao.deleteTaskSubTask(subTask)
        notifyUserDataMutated()
    }

    suspend fun bulkCompleteTasks(taskIds: List<Long>, completed: Boolean): List<Long> {
        if (taskIds.isEmpty()) return emptyList()
        val now = if (completed) System.currentTimeMillis() else null
        db.withTransaction {
            productivityDao.setTasksCompletedByIds(taskIds, completed, now)
        }
        notifyUserDataMutated()
        return taskIds
    }

    suspend fun bulkFlagTasks(taskIds: List<Long>, flagged: Boolean) {
        if (taskIds.isEmpty()) return
        db.withTransaction {
            productivityDao.setTasksFlaggedByIds(taskIds, flagged)
        }
        notifyUserDataMutated()
    }

    suspend fun bulkMoveTasksCategory(taskIds: List<Long>, categoryId: Long?) {
        if (taskIds.isEmpty()) return
        db.withTransaction {
            productivityDao.setTasksCategoryByIds(taskIds, categoryId)
        }
        notifyUserDataMutated()
    }

    suspend fun bulkDeleteTasks(taskIds: List<Long>) {
        if (taskIds.isEmpty()) return
        val deletedTasks = db.withTransaction {
            val targets = productivityDao.getAllTasksOnce().filter { it.id in taskIds }
            productivityDao.deleteTasksByIds(taskIds)
            targets
        }
        deletedTasks.forEach { task ->
            recordDeletedTombstone(CloudSyncTombstones.taskKey(task.title, task.createdAt))
        }
        notifyUserDataMutated()
    }

    suspend fun createTaskCategory(name: String, colorHex: String = "#006AB9"): TaskCategoryEntity? {
        val cleaned = name.trim()
        if (cleaned.isEmpty()) return null
        val existing = productivityDao.getAllTaskCategoriesOnce()
        if (existing.any { it.name.equals(cleaned, ignoreCase = true) }) {
            return existing.firstOrNull { it.name.equals(cleaned, ignoreCase = true) }
        }
        val nextPos = (existing.maxOfOrNull { it.position } ?: -1) + 1
        val cat = TaskCategoryEntity(
            name = cleaned,
            colorHex = colorHex,
            position = nextPos,
            isSystemSeed = false
        )
        val id = productivityDao.insertTaskCategory(cat)
        notifyUserDataMutated()
        return if (id > 0L) cat.copy(id = id) else productivityDao.getAllTaskCategoriesOnce()
            .firstOrNull { it.name.equals(cleaned, ignoreCase = true) }
    }

    suspend fun renameTaskCategory(category: TaskCategoryEntity, newName: String) {
        val cleaned = newName.trim()
        if (cleaned.isEmpty()) return
        productivityDao.updateTaskCategory(category.copy(name = cleaned))
        notifyUserDataMutated()
    }

    suspend fun deleteTaskCategory(categoryId: Long, reassignToCategoryId: Long?) {
        db.withTransaction {
            productivityDao.reassignTaskCategory(categoryId, reassignToCategoryId)
            productivityDao.deleteTaskCategoryById(categoryId)
        }
        notifyUserDataMutated()
    }

    suspend fun addGoal(
        title: String,
        category: GoalCategory,
        targetEpochDay: Long?,
        notes: String,
        initialSubTasks: List<String>
    ) {
        if (title.isBlank()) return
        val goalId = productivityDao.insertGoal(
            GoalEntity(
                title = title.trim(),
                category = category,
                targetEpochDay = targetEpochDay,
                notes = notes.trim()
            )
        )
        initialSubTasks.filter { it.isNotBlank() }.forEach { sub ->
            productivityDao.insertGoalSubTask(
                GoalSubTaskEntity(goalId = goalId, title = sub.trim())
            )
        }
        notifyUserDataMutated()
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        productivityDao.deleteSubTasksForGoal(goal.id)
        productivityDao.deleteGoal(goal)
        notifyUserDataMutated()
    }

    suspend fun addGoalSubTask(goalId: Long, title: String) {
        if (title.isBlank()) return
        productivityDao.insertGoalSubTask(
            GoalSubTaskEntity(goalId = goalId, title = title.trim())
        )
        notifyUserDataMutated()
    }

    suspend fun toggleGoalSubTask(subTask: GoalSubTaskEntity) {
        productivityDao.updateGoalSubTask(subTask.copy(isCompleted = !subTask.isCompleted))
        notifyUserDataMutated()
    }

    suspend fun deleteGoalSubTask(subTask: GoalSubTaskEntity) {
        productivityDao.deleteGoalSubTask(subTask)
        notifyUserDataMutated()
    }

    suspend fun logFocusSession(epochDay: Long, label: String, durationMinutes: Int) {
        productivityDao.insertFocusSession(
            FocusSessionEntity(
                dateEpochDay = epochDay,
                label = label.trim().ifEmpty { "Deep Focus" },
                durationMinutes = durationMinutes.coerceAtLeast(1)
            )
        )
        notifyUserDataMutated()
    }

    suspend fun deleteFocusSession(session: FocusSessionEntity) {
        productivityDao.deleteFocusSession(session)
        notifyUserDataMutated()
    }

    suspend fun addQuickNote(content: String) {
        if (content.isBlank()) return
        productivityDao.insertQuickNote(QuickNoteEntity(content = content.trim()))
        notifyUserDataMutated()
    }

    suspend fun togglePinQuickNote(note: QuickNoteEntity) {
        productivityDao.updateQuickNote(note.copy(isPinned = !note.isPinned))
        notifyUserDataMutated()
    }

    suspend fun deleteQuickNote(note: QuickNoteEntity) {
        productivityDao.deleteQuickNote(note)
        notifyUserDataMutated()
    }

    suspend fun addAiMessage(role: String, content: String, sourceLabel: String = ""): Long {
        if (content.isBlank()) return -1L
        return aiDao.insertMessage(
            AiMessageEntity(
                role = role,
                content = content.trim(),
                sourceLabel = sourceLabel
            )
        ).also { notifyUserDataMutated() }
    }

    suspend fun clearAiMessages() {
        aiDao.clearMessages()
        notifyUserDataMutated()
    }

    suspend fun exportWeeklySummaryCsv(todayEpochDay: Long): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Calories_kcal,Protein_g,Water_ml,Sleep_hours,Sleep_quality,Mood_1to5,Workouts_completed")
        val foods = nutritionDao.getAllFoodLogsOnce()
        val waters = hydrationDao.getAllWaterLogsOnce()
        val sleeps = wellnessDao.getAllSleepLogsOnce()
        val moods = wellnessDao.getAllMoodLogsOnce()
        val sessions = workoutDao.getAllSessionsOnce()

        for (offset in 6 downTo 0) {
            val day = todayEpochDay - offset
            val date = LocalDate.ofEpochDay(day).toString()
            val dayFood = foods.filter { it.dateEpochDay == day }
            val cals = dayFood.sumOf { it.calories }
            val prot = (dayFood.sumOf { it.proteinG } * 10.0).roundToInt() / 10.0
            val water = waters.filter { it.dateEpochDay == day }.sumOf { it.amountMl }
            val sleep = sleeps.firstOrNull { it.dateEpochDay == day }
            val mood = moods.firstOrNull { it.dateEpochDay == day }
            val workouts = sessions.count { it.dateEpochDay == day && it.completedAt != null }
            sb.appendLine(
                "$date,$cals,$prot,$water,${sleep?.durationHours ?: ""},${sleep?.qualityRating ?: ""},${mood?.moodScore ?: ""},$workouts"
            )
        }
        return sb.toString()
    }

    suspend fun hasMeaningfulLocalData(): Boolean =
        hasMeaningfulLocalDataImpl()

    suspend fun exportFullUserSnapshot(
        context: Context,
        userId: String,
        deviceId: String = UserSessionManager.getOrCreateDeviceId(context)
    ): AstraCloudSnapshot = exportFullUserSnapshotImpl(context, userId, deviceId)

    suspend fun applyCloudSnapshot(
        context: Context,
        userId: String,
        snapshot: AstraCloudSnapshot,
        mergeWithLocal: Boolean
    ) {
        applyCloudSnapshotImpl(context, userId, snapshot, mergeWithLocal)
    }

    suspend fun wipeAllUserData() {
        aiDao.clearMessages()
        productivityDao.clearQuickNotes()
        productivityDao.clearFocusSessions()
        productivityDao.clearGoalSubTasks()
        productivityDao.clearGoals()
        productivityDao.clearTaskSubTasks()
        productivityDao.clearTasks()
        productivityDao.clearCustomTaskCategories()
        wellnessDao.clearHabitLogs()
        wellnessDao.clearHabits()
        wellnessDao.clearSleepLogs()
        wellnessDao.clearJournalEntries()
        wellnessDao.clearMoodLogs()
        workoutDao.clearRoutineSets()
        workoutDao.clearRoutineExercises()
        workoutDao.clearWorkoutPlans()
        workoutDao.clearSessionSets()
        workoutDao.clearSessionExercises()
        workoutDao.clearPersonalRecords()
        workoutDao.clearSets()
        workoutDao.clearSessions()
        nutritionDao.clearLogs()
        nutritionDao.clearSavedMealItems()
        nutritionDao.clearSavedMeals()
        nutritionDao.clearRecipeIngredients()
        nutritionDao.clearAuthoredRecipes()
        nutritionDao.clearExerciseEnergyLogs()
        nutritionDao.clearNutritionGoalHistory()
        nutritionDao.clearStepsLogs()
        nutritionDao.clearCustomFoodItems()
        hydrationDao.clearAll()
        weightDao.clearAll()
        profileDao.clearAll()
    }

    companion object {
        private const val PREFS_NAME = "astra_prefs"
        private const val DEFAULT_DB_NAME = "astra_local.db"
        private const val KEY_HAS_COMPLETED_INITIAL_SEED = "has_completed_initial_seed"
        private const val KEY_INITIAL_SETUP_COMPLETED = "initial_setup_completed"

        private fun prefsForDb(context: Context, dbName: String?): android.content.SharedPreferences {
            val resolvedUser = when {
                dbName == "astra_db_guest.db" -> UserSessionManager.GUEST_USER_ID
                dbName != null && dbName.startsWith("astra_db_") && dbName.endsWith(".db") ->
                    dbName.removePrefix("astra_db_").removeSuffix(".db")
                else -> UserSessionManager.getActiveUserId(context)
            }
            return UserSessionManager.scopedPrefs(context, PREFS_NAME, resolvedUser)
        }

        private fun seedPrefKey(dbName: String?, prefix: String = KEY_HAS_COMPLETED_INITIAL_SEED): String =
            if (dbName.isNullOrBlank() || dbName == DEFAULT_DB_NAME) {
                prefix
            } else {
                "${prefix}_$dbName"
            }

        fun hasCompletedInitialSeed(context: Context, dbName: String? = DEFAULT_DB_NAME): Boolean {
            val prefs = prefsForDb(context, dbName)
            return prefs.getBoolean(seedPrefKey(dbName, KEY_INITIAL_SETUP_COMPLETED), false) ||
                prefs.getBoolean(seedPrefKey(dbName, KEY_HAS_COMPLETED_INITIAL_SEED), false)
        }

        fun markInitialSeedCompleted(context: Context, dbName: String? = DEFAULT_DB_NAME) {
            prefsForDb(context, dbName)
                .edit()
                .putBoolean(seedPrefKey(dbName, KEY_INITIAL_SETUP_COMPLETED), true)
                .putBoolean(seedPrefKey(dbName, KEY_HAS_COMPLETED_INITIAL_SEED), true)
                .apply()
        }
    }
}
