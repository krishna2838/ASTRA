package com.astra.app.data.repository

import android.content.Context
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.ExerciseDatasetLoader
import com.astra.app.data.local.SeedData
import com.astra.app.data.remote.NutritionApiClients
import com.astra.app.data.remote.NutritionMappers
import com.astra.app.ui.components.AstraMediaHelper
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
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import kotlin.math.roundToInt

class AstraRepository(private val db: AstraDatabase) {

    private val profileDao = db.profileDao()
    private val weightDao = db.weightDao()
    private val nutritionDao = db.nutritionDao()
    private val hydrationDao = db.hydrationDao()
    private val workoutDao = db.workoutDao()
    private val wellnessDao = db.wellnessDao()
    private val productivityDao = db.productivityDao()
    private val aiDao = db.aiDao()

    val profile: Flow<UserProfileEntity?> = profileDao.observeProfile()
    val allWeights: Flow<List<WeightLogEntity>> = weightDao.observeAllWeights()
    val foodCatalog: Flow<List<FoodItemEntity>> = nutritionDao.observeFoodCatalog()
    val allFoodLogs: Flow<List<FoodLogEntity>> = nutritionDao.observeAllFoodLogs()
    val allWaterLogs: Flow<List<WaterLogEntity>> = hydrationDao.observeAllWaterLogs()
    val exercises: Flow<List<ExerciseEntity>> = workoutDao.observeExercises()
    val workoutPlans: Flow<List<WorkoutPlanEntity>> = workoutDao.observeWorkoutPlans()
    val workoutSessions: Flow<List<WorkoutSessionEntity>> = workoutDao.observeSessions()
    val activeSession: Flow<WorkoutSessionEntity?> = workoutDao.observeActiveSession()
    val allSets: Flow<List<WorkoutSetEntity>> = workoutDao.observeAllSets()
    val allMoodLogs: Flow<List<MoodLogEntity>> = wellnessDao.observeAllMoodLogs()
    val journalEntries: Flow<List<JournalEntryEntity>> = wellnessDao.observeJournalEntries()
    val sleepLogs: Flow<List<SleepLogEntity>> = wellnessDao.observeSleepLogs()
    val habits: Flow<List<HabitEntity>> = wellnessDao.observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = wellnessDao.observeHabitLogs()
    val tasks: Flow<List<TaskEntity>> = productivityDao.observeTasks()
    val goals: Flow<List<GoalEntity>> = productivityDao.observeGoals()
    val goalSubTasks: Flow<List<GoalSubTaskEntity>> = productivityDao.observeGoalSubTasks()
    val focusSessions: Flow<List<FocusSessionEntity>> = productivityDao.observeFocusSessions()
    val quickNotes: Flow<List<QuickNoteEntity>> = productivityDao.observeQuickNotes()
    val aiMessages: Flow<List<AiMessageEntity>> = aiDao.observeMessages()

    fun observeFoodLogsForDay(epochDay: Long): Flow<List<FoodLogEntity>> =
        nutritionDao.observeFoodLogsForDay(epochDay)

    fun observeFoodLogsSince(startEpochDay: Long): Flow<List<FoodLogEntity>> =
        nutritionDao.observeFoodLogsSince(startEpochDay)

    fun observeWaterLogsForDay(epochDay: Long): Flow<List<WaterLogEntity>> =
        hydrationDao.observeWaterLogsForDay(epochDay)

    fun observeSetsForSession(sessionId: Long): Flow<List<WorkoutSetEntity>> =
        workoutDao.observeSetsForSession(sessionId)

    suspend fun ensureSeeded(context: Context? = null) {
        val existingFoods = nutritionDao.getAllFoodItemsOnce()
        val existingFoodNames = existingFoods.map { it.name.lowercase() }.toSet()
        val missingFoods = SeedData.initialFoodItems().filter { it.name.lowercase() !in existingFoodNames }
        if (missingFoods.isNotEmpty()) {
            nutritionDao.insertFoodItems(missingFoods)
        }

        val currentExercises = workoutDao.getAllExercisesOnce()
        if (currentExercises.size < 50) {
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

        if (workoutDao.countWorkoutPlans() == 0) {
            workoutDao.insertWorkoutPlans(SeedData.initialWorkoutPlans())
        }
        if (wellnessDao.countHabits() == 0) {
            wellnessDao.insertHabits(SeedData.initialHabits())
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
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        val current = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(current.copy(themeMode = mode, updatedAt = System.currentTimeMillis()))
    }

    suspend fun updateHydrationReminders(enabled: Boolean) {
        val current = profileDao.getProfileOnce() ?: return
        profileDao.upsertProfile(
            current.copy(hydrationRemindersEnabled = enabled, updatedAt = System.currentTimeMillis())
        )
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
    }

    suspend fun deleteMoodLog(log: MoodLogEntity) {
        wellnessDao.deleteMoodLog(log)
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
    }

    suspend fun deleteJournalEntry(entry: JournalEntryEntity) {
        wellnessDao.deleteJournalEntry(entry)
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
        wellnessDao.insertSleepLog(
            SleepLogEntity(
                dateEpochDay = epochDay,
                durationHours = durationHours.coerceIn(0.5, 18.0),
                qualityRating = qualityRating.coerceIn(1, 5),
                bedtimeLabel = bedtimeLabel.trim().ifEmpty { "11:00 PM" },
                wakeTimeLabel = wakeTimeLabel.trim().ifEmpty { "07:00 AM" },
                factorsCsv = factors.joinToString(", "),
                note = note.trim()
            )
        )
    }

    suspend fun deleteSleepLog(log: SleepLogEntity) {
        wellnessDao.deleteSleepLog(log)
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
    }

    suspend fun deleteHabit(habit: HabitEntity) {
        wellnessDao.deleteLogsForHabit(habit.id)
        wellnessDao.deleteHabit(habit)
    }

    suspend fun toggleHabitForDay(habitId: Long, epochDay: Long) {
        val existing = wellnessDao.findHabitLogForDay(habitId, epochDay)
        if (existing != null) {
            wellnessDao.deleteHabitLog(existing)
        } else {
            wellnessDao.insertHabitLog(
                HabitLogEntity(habitId = habitId, dateEpochDay = epochDay)
            )
        }
    }

    suspend fun logWeight(weightKg: Double, epochDay: Long, note: String = "") {
        weightDao.insertWeight(
            WeightLogEntity(
                dateEpochDay = epochDay,
                weightKg = weightKg,
                note = note.trim()
            )
        )
        val latest = weightDao.getAllOnce().lastOrNull()
        val profile = profileDao.getProfileOnce()
        if (profile != null && latest != null) {
            profileDao.upsertProfile(
                profile.copy(
                    currentWeightKg = latest.weightKg,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteWeight(log: WeightLogEntity) {
        weightDao.deleteWeight(log)
    }

    suspend fun logFoodItem(
        item: FoodItemEntity,
        mealType: MealType,
        servings: Double,
        epochDay: Long
    ) {
        val persistedId = if (item.id == 0L) cacheFoodItem(item) else item.id
        val safeServings = servings.coerceAtLeast(0.1)
        nutritionDao.insertFoodLog(
            FoodLogEntity(
                dateEpochDay = epochDay,
                mealType = mealType,
                foodItemId = persistedId,
                foodName = item.name,
                servingLabel = item.servingLabel,
                servings = safeServings,
                calories = (item.calories * safeServings).roundToInt(),
                proteinG = ((item.proteinG * safeServings) * 10.0).roundToInt() / 10.0,
                carbsG = ((item.carbsG * safeServings) * 10.0).roundToInt() / 10.0,
                fatG = ((item.fatG * safeServings) * 10.0).roundToInt() / 10.0,
                fiberG = ((item.fiberG * safeServings) * 10.0).roundToInt() / 10.0,
                sugarG = ((item.sugarG * safeServings) * 10.0).roundToInt() / 10.0,
                sodiumMg = (item.sodiumMg * safeServings).roundToInt(),
                imageUrl = item.imageUrl,
                localPhotoPath = item.localPhotoPath
            )
        )
    }

    suspend fun cacheFoodItem(item: FoodItemEntity): Long {
        if (item.barcode.isNotBlank()) {
            nutritionDao.findFoodByBarcode(item.barcode)?.let { return it.id }
        }
        nutritionDao.findFoodByName(item.name)?.let { return it.id }
        return nutritionDao.insertFoodItem(item)
    }

    suspend fun lookupOrFetchBarcode(barcode: String): FoodItemEntity? {
        val clean = barcode.trim()
        if (clean.isEmpty()) return null
        nutritionDao.findFoodByBarcode(clean)?.let { return it }

        val resp = runCatching { NutritionApiClients.openFoodFacts.getProductByBarcode(clean) }.getOrNull()
        val product = resp?.takeIf { it.status == 1 }?.product ?: return null
        val mapped = NutritionMappers.mapOffProductToFoodItem(product, clean) ?: return null
        val id = cacheFoodItem(mapped)
        return mapped.copy(id = id)
    }

    suspend fun searchOnlineFoods(query: String, usdaApiKey: String): List<FoodItemEntity> {
        val q = query.trim()
        if (q.length < 2) return emptyList()
        val results = mutableListOf<FoodItemEntity>()

        // 1. USDA FoodData Central (uses user key or DEMO_KEY fallback)
        val effectiveUsdaKey = usdaApiKey.trim().ifEmpty { "DEMO_KEY" }
        val usdaResp = runCatching {
            NutritionApiClients.usda.searchFoods(query = q, apiKey = effectiveUsdaKey, pageSize = 10)
        }.getOrNull()
        usdaResp?.foods.orEmpty().forEach { usdaFood ->
            NutritionMappers.mapUsdaFoodToFoodItem(usdaFood)?.let { results.add(it) }
        }

        // 2. Open Food Facts search (free, no key)
        val offResp = runCatching {
            NutritionApiClients.openFoodFacts.searchProducts(query = q)
        }.getOrNull()
        offResp?.products.orEmpty().take(10).forEach { prod ->
            NutritionMappers.mapOffProductToFoodItem(prod)?.let { results.add(it) }
        }

        // Cache top fetched results into Room so repeat lookups work offline
        return results.distinctBy { it.name.lowercase() }.map { item ->
            val id = cacheFoodItem(item)
            item.copy(id = id)
        }
    }

    suspend fun cacheExerciseDemo(context: Context, exercise: ExerciseEntity): ExerciseEntity? {
        if (exercise.gifUrl.isBlank()) return null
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
        )
    }

    suspend fun deleteCustomFoodItem(item: FoodItemEntity) {
        if (item.isCustomRecipe) {
            nutritionDao.deleteFoodItem(item)
        }
    }

    suspend fun deleteFoodLog(log: FoodLogEntity) {
        nutritionDao.deleteFoodLog(log)
    }

    suspend fun logWater(amountMl: Int, label: String, epochDay: Long) {
        if (amountMl <= 0) return
        hydrationDao.insertWaterLog(
            WaterLogEntity(
                dateEpochDay = epochDay,
                amountMl = amountMl,
                label = label
            )
        )
    }

    suspend fun deleteWaterLog(log: WaterLogEntity) {
        hydrationDao.deleteWaterLog(log)
    }

    suspend fun startWorkoutSession(title: String, epochDay: Long): Long {
        return workoutDao.insertSession(
            WorkoutSessionEntity(
                dateEpochDay = epochDay,
                title = title.trim().ifEmpty { "Workout Session" }
            )
        )
    }

    suspend fun finishWorkoutSession(session: WorkoutSessionEntity, notes: String = session.notes) {
        workoutDao.updateSession(
            session.copy(
                completedAt = System.currentTimeMillis(),
                notes = notes.trim()
            )
        )
    }

    suspend fun deleteWorkoutSession(session: WorkoutSessionEntity) {
        workoutDao.deleteSessionAndSets(session)
    }

    suspend fun logWorkoutSet(
        sessionId: Long,
        exercise: ExerciseEntity,
        setNumber: Int,
        reps: Int,
        weightKg: Double,
        rpe: Double
    ): Boolean {
        val priorSets = workoutDao.getSetsForExercise(exercise.id)
        val newScore = if (exercise.isBodyweight && weightKg <= 0.0) {
            reps.toDouble()
        } else {
            HealthCalculations.estimateOneRepMax(weightKg, reps)
        }

        val bestPrevious = priorSets.maxOfOrNull { set ->
            if (exercise.isBodyweight && set.weightKg <= 0.0) {
                set.reps.toDouble()
            } else {
                HealthCalculations.estimateOneRepMax(set.weightKg, set.reps)
            }
        } ?: 0.0

        val isPr = priorSets.isNotEmpty() && newScore > bestPrevious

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
                isPersonalRecord = isPr
            )
        )
        return isPr
    }

    suspend fun getLastSetForExercise(exerciseId: Long): WorkoutSetEntity? {
        return workoutDao.getLastSetForExercise(exerciseId)
    }

    suspend fun updateWorkoutSet(set: WorkoutSetEntity) {
        workoutDao.updateSet(set)
    }

    suspend fun deleteWorkoutSet(set: WorkoutSetEntity) {
        workoutDao.deleteSet(set)
    }

    suspend fun saveWorkoutPlan(
        name: String,
        subtitle: String,
        exerciseNames: List<String>,
        isHomeFriendly: Boolean
    ): Long {
        val cleanNames = exerciseNames.map { it.trim() }.filter { it.isNotEmpty() }
        val finalSubtitle = subtitle.trim().ifEmpty {
            "${cleanNames.size} exercises"
        }
        return workoutDao.insertWorkoutPlan(
            WorkoutPlanEntity(
                name = name.trim().ifEmpty { "Custom Routine" },
                subtitle = finalSubtitle,
                exerciseNamesCsv = cleanNames.joinToString(", "),
                isHomeFriendly = isHomeFriendly
            )
        )
    }

    suspend fun deleteWorkoutPlan(plan: WorkoutPlanEntity) {
        workoutDao.deleteWorkoutPlan(plan)
    }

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
                    })
                }
            }
        )

        root.put(
            "customFoods",
            JSONArray().apply {
                nutritionDao.getAllFoodItemsOnce().filter { it.isCustomRecipe }.forEach { f ->
                    put(JSONObject().apply {
                        put("name", f.name)
                        put("servingLabel", f.servingLabel)
                        put("calories", f.calories)
                        put("proteinG", f.proteinG)
                        put("carbsG", f.carbsG)
                        put("fatG", f.fatG)
                        put("ingredientsNote", f.ingredientsNote)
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
            "tasks",
            JSONArray().apply {
                productivityDao.getAllTasksOnce().forEach { t ->
                    put(JSONObject().apply {
                        put("title", t.title)
                        put("priority", t.priority.name)
                        put("dueEpochDay", t.dueEpochDay ?: JSONObject.NULL)
                        put("isCompleted", t.isCompleted)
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

    suspend fun addTask(title: String, priority: TaskPriority, dueEpochDay: Long?) {
        if (title.isBlank()) return
        productivityDao.insertTask(
            TaskEntity(
                title = title.trim(),
                priority = priority,
                dueEpochDay = dueEpochDay
            )
        )
    }

    suspend fun toggleTask(task: TaskEntity) {
        val nextDone = !task.isCompleted
        productivityDao.updateTask(
            task.copy(
                isCompleted = nextDone,
                completedAt = if (nextDone) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun deleteTask(task: TaskEntity) {
        productivityDao.deleteTask(task)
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
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        productivityDao.deleteSubTasksForGoal(goal.id)
        productivityDao.deleteGoal(goal)
    }

    suspend fun addGoalSubTask(goalId: Long, title: String) {
        if (title.isBlank()) return
        productivityDao.insertGoalSubTask(
            GoalSubTaskEntity(goalId = goalId, title = title.trim())
        )
    }

    suspend fun toggleGoalSubTask(subTask: GoalSubTaskEntity) {
        productivityDao.updateGoalSubTask(subTask.copy(isCompleted = !subTask.isCompleted))
    }

    suspend fun deleteGoalSubTask(subTask: GoalSubTaskEntity) {
        productivityDao.deleteGoalSubTask(subTask)
    }

    suspend fun logFocusSession(epochDay: Long, label: String, durationMinutes: Int) {
        productivityDao.insertFocusSession(
            FocusSessionEntity(
                dateEpochDay = epochDay,
                label = label.trim().ifEmpty { "Deep Focus" },
                durationMinutes = durationMinutes.coerceAtLeast(1)
            )
        )
    }

    suspend fun deleteFocusSession(session: FocusSessionEntity) {
        productivityDao.deleteFocusSession(session)
    }

    suspend fun addQuickNote(content: String) {
        if (content.isBlank()) return
        productivityDao.insertQuickNote(QuickNoteEntity(content = content.trim()))
    }

    suspend fun togglePinQuickNote(note: QuickNoteEntity) {
        productivityDao.updateQuickNote(note.copy(isPinned = !note.isPinned))
    }

    suspend fun deleteQuickNote(note: QuickNoteEntity) {
        productivityDao.deleteQuickNote(note)
    }

    suspend fun addAiMessage(role: String, content: String, sourceLabel: String = "") {
        if (content.isBlank()) return
        aiDao.insertMessage(
            AiMessageEntity(
                role = role,
                content = content.trim(),
                sourceLabel = sourceLabel
            )
        )
    }

    suspend fun clearAiMessages() {
        aiDao.clearMessages()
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

    suspend fun wipeAllUserData() {
        aiDao.clearMessages()
        productivityDao.clearQuickNotes()
        productivityDao.clearFocusSessions()
        productivityDao.clearGoalSubTasks()
        productivityDao.clearGoals()
        productivityDao.clearTasks()
        wellnessDao.clearHabitLogs()
        wellnessDao.clearHabits()
        wellnessDao.clearSleepLogs()
        wellnessDao.clearJournalEntries()
        wellnessDao.clearMoodLogs()
        workoutDao.clearSets()
        workoutDao.clearSessions()
        nutritionDao.clearLogs()
        nutritionDao.clearCustomFoodItems()
        hydrationDao.clearAll()
        weightDao.clearAll()
        profileDao.clearAll()
    }
}
