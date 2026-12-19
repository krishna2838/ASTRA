package com.astra.app.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.astra.app.data.ai.AiMessagePayloadStore
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.ai.AstraAiCitation
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.ai.StoredAiMessageRichData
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
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.TaskSortOption
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.permissions.PermissionHelper
import com.astra.app.data.remote.AstraCloudSnapshot
import com.astra.app.data.remote.CloudAiCitation
import com.astra.app.data.remote.CloudAiCoachConfig
import com.astra.app.data.remote.CloudRecoveryProtocolState
import com.astra.app.data.wellness.RecoveryProtocolState
import com.astra.app.data.wellness.RecoveryProtocolStore
import com.astra.app.data.remote.CloudAiMessage
import com.astra.app.data.remote.CloudAiMessagePayload
import com.astra.app.data.remote.CloudAuthoredRecipe
import com.astra.app.data.remote.CloudExercise
import com.astra.app.data.remote.CloudExerciseEnergy
import com.astra.app.data.remote.CloudElectricPreferences
import com.astra.app.data.remote.CloudFocusSession
import com.astra.app.data.remote.CloudFoodItem
import com.astra.app.data.remote.CloudFoodLog
import com.astra.app.data.remote.CloudGoal
import com.astra.app.data.remote.CloudGoalSubTask
import com.astra.app.data.remote.CloudHabit
import com.astra.app.data.remote.CloudHabitLog
import com.astra.app.data.remote.CloudJournalEntry
import com.astra.app.data.remote.CloudMoodLog
import com.astra.app.data.remote.CloudMusicPreferences
import com.astra.app.data.remote.CloudNutritionGoalHistory
import com.astra.app.data.remote.CloudPersonalRecord
import com.astra.app.data.remote.CloudQuickNote
import com.astra.app.data.remote.CloudRecipeIngredient
import com.astra.app.data.remote.CloudReminderPreferences
import com.astra.app.data.remote.CloudRoutineExercise
import com.astra.app.data.remote.CloudRoutineSet
import com.astra.app.data.remote.CloudSavedMeal
import com.astra.app.data.remote.CloudSavedMealItem
import com.astra.app.data.remote.CloudSessionExercise
import com.astra.app.data.remote.CloudSessionSet
import com.astra.app.data.remote.CloudSleepLog
import com.astra.app.data.remote.CloudStepsLog
import com.astra.app.data.remote.CloudSyncTombstones
import com.astra.app.data.remote.CloudTask
import com.astra.app.data.remote.CloudTaskCategory
import com.astra.app.data.remote.CloudTaskSubTask
import com.astra.app.data.remote.CloudUserPreferences
import com.astra.app.data.remote.CloudUserProfile
import com.astra.app.data.remote.CloudWaterLog
import com.astra.app.data.remote.CloudWeightLog
import com.astra.app.data.remote.CloudWorkoutPlan
import com.astra.app.data.remote.CloudWorkoutSession
import com.astra.app.data.remote.CloudWorkoutSet
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.media.MusicPreferences
import com.astra.app.media.MusicProvider
import com.astra.app.ui.electric.ElectricConfig
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.HapticStrength
import com.astra.app.worker.HydrationReminderWorker
import com.astra.app.worker.MealReminderWorker
import com.astra.app.worker.TaskReminderScheduler
import com.astra.app.worker.WindDownReminderWorker
import com.astra.app.worker.WorkoutReminderWorker
import java.io.File
import java.time.LocalDate

suspend fun AstraRepository.hasMeaningfulLocalDataImpl(): Boolean {
    return database.withTransaction {
        if (profileDao.getProfileOnce() != null) return@withTransaction true
        if (weightDao.getAllOnce().isNotEmpty()) return@withTransaction true
        if (hydrationDao.getAllWaterLogsOnce().isNotEmpty()) return@withTransaction true
        if (nutritionDao.getAllFoodLogsOnce().isNotEmpty()) return@withTransaction true
        if (nutritionDao.getAllFoodItemsOnce().any { it.isCustomFood || it.isCustomRecipe || it.source != "SEED" }) return@withTransaction true
        if (nutritionDao.getAllSavedMealsWithItemsOnce().isNotEmpty()) return@withTransaction true
        if (nutritionDao.getAllAuthoredRecipesWithIngredientsOnce().isNotEmpty()) return@withTransaction true
        if (nutritionDao.getAllExerciseEnergyOnce().isNotEmpty()) return@withTransaction true
        if (nutritionDao.getAllNutritionGoalHistoryOnce().isNotEmpty()) return@withTransaction true
        if (nutritionDao.getAllStepsOnce().isNotEmpty()) return@withTransaction true
        if (workoutDao.getAllWorkoutPlansOnce().isNotEmpty()) return@withTransaction true
        if (workoutDao.getAllSessionsOnce().any { it.completedAt != null || it.notes.isNotBlank() || !it.photoRemoteUrl.isNullOrBlank() }) return@withTransaction true
        if (workoutDao.getAllSetsOnce().isNotEmpty()) return@withTransaction true
        if (workoutDao.getAllPersonalRecordsOnce().isNotEmpty()) return@withTransaction true
        if (wellnessDao.getAllMoodLogsOnce().isNotEmpty()) return@withTransaction true
        if (wellnessDao.getAllJournalEntriesOnce().isNotEmpty()) return@withTransaction true
        if (wellnessDao.getAllSleepLogsOnce().isNotEmpty()) return@withTransaction true
        if (wellnessDao.getAllHabitsOnce().isNotEmpty()) return@withTransaction true
        if (wellnessDao.getAllHabitLogsOnce().isNotEmpty()) return@withTransaction true
        if (productivityDao.getAllTaskCategoriesOnce().any { !it.isSystemSeed }) return@withTransaction true
        if (productivityDao.getAllTasksOnce().isNotEmpty()) return@withTransaction true
        if (productivityDao.getAllGoalsOnce().isNotEmpty()) return@withTransaction true
        if (productivityDao.getAllFocusSessionsOnce().isNotEmpty()) return@withTransaction true
        if (productivityDao.getAllQuickNotesOnce().isNotEmpty()) return@withTransaction true
        if (aiDao.getAllMessagesOnce().isNotEmpty()) return@withTransaction true
        false
    }
}

suspend fun AstraRepository.exportFullUserSnapshotImpl(
    context: Context,
    userId: String,
    deviceId: String = UserSessionManager.getOrCreateDeviceId(context)
): AstraCloudSnapshot {
    val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
    val aiPrefs = AiPreferences(context, sanitizedUserId)
    val astraPrefs = UserSessionManager.scopedPrefs(context, "astra_prefs", sanitizedUserId)
    val electricCfg = ElectricPreferences.loadForUser(context, sanitizedUserId)
    val musicProvider = MusicPreferences.getForUser(context, sanitizedUserId)
    val aiServerCfg = AstraAiServerConfig.getForUser(context, sanitizedUserId)
    val aiPayloadsByMessageId = AiMessagePayloadStore.forUser(context, sanitizedUserId).getAll()
    val recoveryState = RecoveryProtocolStore.loadForUser(context, sanitizedUserId)
    val deletedTombstones = UserSessionManager.getDeletedTombstones(context, sanitizedUserId)

    val prefsSnapshot = CloudUserPreferences(
        preferredWeightUnit = aiPrefs.getWeightUnit().name,
        preferredHeightUnit = aiPrefs.getHeightUnit().name,
        selectedTheme = astraPrefs.getString("custom_theme_id", null),
        themeMode = astraPrefs.getString("theme_mode", ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name,
        profileSetupCompleted = UserSessionManager.isProfileSetupCompleted(context, sanitizedUserId),
        waterTargetOverrideMl = aiPrefs.getWaterTargetOverrideMl(),
        weeklyWorkoutTargetDays = aiPrefs.getWeeklyWorkoutTargetDays(),
        calorieTargetOverride = aiPrefs.getCalorieTargetOverride(),
        proteinTargetOverride = aiPrefs.getProteinTargetOverride(),
        carbsTargetOverride = aiPrefs.getCarbsTargetOverride(),
        fatTargetOverride = aiPrefs.getFatTargetOverride(),
        mealRemindersEnabled = aiPrefs.isMealRemindersEnabled(),
        workoutRemindersEnabled = aiPrefs.isWorkoutRemindersEnabled(),
        taskSortOption = aiPrefs.getTaskSortOption().name,
        showTaskSubtasks = aiPrefs.isShowTaskSubtasks(),
        miniPlayerEnabled = aiPrefs.isMiniPlayerEnabled(),
        preferredMusicPackage = aiPrefs.getPreferredMusicPackage(),
        rememberMusicProvider = aiPrefs.isRememberMusicProvider(),
        electricPreferences = CloudElectricPreferences(
            masterEnabled = electricCfg.masterEnabled,
            hapticsEnabled = electricCfg.hapticsEnabled,
            hapticIntensity = electricCfg.hapticIntensity.name,
            sparkParticlesEnabled = electricCfg.sparkParticlesEnabled,
            glowAndSpringPhysicsEnabled = electricCfg.glowAndSpringPhysicsEnabled,
            prCelebrationEffectsEnabled = electricCfg.prCelebrationEffectsEnabled
        ),
        musicPreferences = CloudMusicPreferences(
            preferredProvider = musicProvider.name,
            miniPlayerEnabled = aiPrefs.isMiniPlayerEnabled(),
            rememberMusicProvider = aiPrefs.isRememberMusicProvider()
        ),
        aiCoachConfig = CloudAiCoachConfig(
            useSelfHostedAi = aiServerCfg.useSelfHostedAi,
            serverBaseUrl = aiServerCfg.serverBaseUrl
                .takeIf { it.isNotBlank() && it != AstraAiServerConfig.DEFAULT_SERVER_URL }
                .orEmpty()
        ),
        recoveryProtocolState = CloudRecoveryProtocolState(
            routineOverrideByDate = recoveryState.routineOverrideByDate,
            manualCheckoffs = recoveryState.manualCheckoffs,
            resolvedMisses = recoveryState.resolvedMisses
        )
    )

    return database.withTransaction {
        val profile = profileDao.getProfileOnce()
        val weightLogs = weightDao.getAllOnce()
        val allFoods = nutritionDao.getAllFoodItemsOnce()
        val foodById = allFoods.associateBy { it.id }
        val customFoods = allFoods.filter { it.isCustomFood || it.isCustomRecipe || it.source != "SEED" }
        val foodLogs = nutritionDao.getAllFoodLogsOnce()
        val savedMeals = nutritionDao.getAllSavedMealsWithItemsOnce()
        val authoredRecipes = nutritionDao.getAllAuthoredRecipesWithIngredientsOnce()
        val exerciseEnergy = nutritionDao.getAllExerciseEnergyOnce()
        val goalHistory = nutritionDao.getAllNutritionGoalHistoryOnce()
        val stepsLogs = nutritionDao.getAllStepsOnce()
        val waterLogs = hydrationDao.getAllWaterLogsOnce()

        val allExercises = workoutDao.getAllExercisesOnce()
        val customExercises = allExercises.filter { it.gifUrl.isBlank() && it.videoUrl.isBlank() && it.instructions.isBlank() }

        val plans = workoutDao.getAllWorkoutPlansOnce()
        val planById = plans.associateBy { it.id }
        val allRoutineExercises = workoutDao.getAllRoutineExercisesOnce()
        val routineExercisesByPlan = allRoutineExercises.groupBy { it.planId }
        val routineSetsByEx = workoutDao.getAllRoutineSetsOnce().groupBy { it.routineExerciseId }

        val sessions = workoutDao.getAllSessionsOnce()
        val sessionById = sessions.associateBy { it.id }
        val sessionExercisesBySession = workoutDao.getAllSessionExercisesOnce().groupBy { it.sessionId }
        val sessionSetsByEx = workoutDao.getAllSessionSetsOnce().groupBy { it.sessionExerciseId }
        val workoutSets = workoutDao.getAllSetsOnce()
        val personalRecords = workoutDao.getAllPersonalRecordsOnce()

        val moodLogs = wellnessDao.getAllMoodLogsOnce()
        val journalEntries = wellnessDao.getAllJournalEntriesOnce()
        val sleepLogs = wellnessDao.getAllSleepLogsOnce()
        val habits = wellnessDao.getAllHabitsOnce()
        val habitById = habits.associateBy { it.id }
        val habitLogs = wellnessDao.getAllHabitLogsOnce()

        val taskCategories = productivityDao.getAllTaskCategoriesOnce()
        val categoryById = taskCategories.associateBy { it.id }
        val tasks = productivityDao.getAllTasksOnce()
        val taskSubTasksByTask = productivityDao.getAllTaskSubTasksOnce().groupBy { it.taskId }
        val goals = productivityDao.getAllGoalsOnce()
        val goalSubTasksByGoal = productivityDao.getAllGoalSubTasksOnce().groupBy { it.goalId }
        val focusSessions = productivityDao.getAllFocusSessionsOnce()
        val quickNotes = productivityDao.getAllQuickNotesOnce()
        val aiMessages = aiDao.getAllMessagesOnce()

        AstraCloudSnapshot(
            schemaVersion = 1,
            exportedAtMillis = System.currentTimeMillis(),
            deviceId = deviceId,
            preferences = prefsSnapshot.copy(
                themeMode = profile?.themeMode?.name ?: prefsSnapshot.themeMode,
                reminderPreferences = CloudReminderPreferences(
                    hydrationRemindersEnabled = profile?.hydrationRemindersEnabled ?: false,
                    mealRemindersEnabled = prefsSnapshot.mealRemindersEnabled,
                    workoutRemindersEnabled = prefsSnapshot.workoutRemindersEnabled,
                    windDownRemindersEnabled = profile?.windDownRemindersEnabled ?: false,
                    windDownHour = profile?.windDownHour ?: 22,
                    windDownMinute = profile?.windDownMinute ?: 0
                )
            ),
            profile = profile?.let { p ->
                CloudUserProfile(
                    name = p.name,
                    age = p.age,
                    gender = p.gender.name,
                    heightCm = p.heightCm,
                    currentWeightKg = p.currentWeightKg,
                    targetWeightKg = p.targetWeightKg,
                    bodyFatPercent = p.bodyFatPercent,
                    activityLevel = p.activityLevel.name,
                    goal = p.goal.name,
                    themeMode = p.themeMode.name,
                    hydrationRemindersEnabled = p.hydrationRemindersEnabled,
                    sleepTargetHours = p.sleepTargetHours,
                    windDownRemindersEnabled = p.windDownRemindersEnabled,
                    windDownHour = p.windDownHour,
                    windDownMinute = p.windDownMinute,
                    updatedAt = p.updatedAt
                )
            },
            weightLogs = weightLogs.map { w ->
                CloudWeightLog(
                    dateEpochDay = w.dateEpochDay,
                    weightKg = w.weightKg,
                    note = w.note,
                    photoPath = w.photoPath,
                    loggedAt = w.loggedAt
                )
            },
            customFoods = customFoods.map { f ->
                CloudFoodItem(
                    name = f.name,
                    category = f.category,
                    servingLabel = f.servingLabel,
                    servingGrams = f.servingGrams,
                    calories = f.calories,
                    proteinG = f.proteinG,
                    carbsG = f.carbsG,
                    fatG = f.fatG,
                    fiberG = f.fiberG,
                    sugarG = f.sugarG,
                    sodiumMg = f.sodiumMg,
                    isIndianFood = f.isIndianFood,
                    isCustomRecipe = f.isCustomRecipe,
                    ingredientsNote = f.ingredientsNote,
                    barcode = f.barcode,
                    source = f.source,
                    imageUrl = f.imageUrl,
                    saturatedFatG = f.saturatedFatG,
                    polyFatG = f.polyFatG,
                    monoFatG = f.monoFatG,
                    transFatG = f.transFatG,
                    cholesterolMg = f.cholesterolMg,
                    isCustomFood = f.isCustomFood,
                    isVerified = f.isVerified,
                    nutrientPresenceFlags = f.nutrientPresenceFlags
                )
            },
            foodLogs = foodLogs.map { fl ->
                CloudFoodLog(
                    dateEpochDay = fl.dateEpochDay,
                    mealType = fl.mealType.name,
                    foodName = fl.foodName,
                    servingLabel = fl.servingLabel,
                    servings = fl.servings,
                    calories = fl.calories,
                    proteinG = fl.proteinG,
                    carbsG = fl.carbsG,
                    fatG = fl.fatG,
                    fiberG = fl.fiberG,
                    sugarG = fl.sugarG,
                    sodiumMg = fl.sodiumMg,
                    imageUrl = fl.imageUrl,
                    loggedAt = fl.loggedAt,
                    saturatedFatG = fl.saturatedFatG,
                    polyFatG = fl.polyFatG,
                    monoFatG = fl.monoFatG,
                    transFatG = fl.transFatG,
                    cholesterolMg = fl.cholesterolMg,
                    nutrientPresenceFlags = fl.nutrientPresenceFlags,
                    sourceTag = fl.sourceTag
                )
            },
            savedMeals = savedMeals.map { sm ->
                CloudSavedMeal(
                    name = sm.meal.name,
                    createdAt = sm.meal.createdAt,
                    updatedAt = sm.meal.updatedAt,
                    items = sm.items.sortedBy { it.position }.map { line ->
                        CloudSavedMealItem(
                            position = line.position,
                            foodName = line.foodName,
                            servingLabel = line.servingLabel,
                            servings = line.servings,
                            baseCalories = line.baseCalories,
                            baseProteinG = line.baseProteinG,
                            baseCarbsG = line.baseCarbsG,
                            baseFatG = line.baseFatG,
                            baseFiberG = line.baseFiberG,
                            baseSugarG = line.baseSugarG,
                            baseSodiumMg = line.baseSodiumMg,
                            baseSaturatedFatG = line.baseSaturatedFatG,
                            basePolyFatG = line.basePolyFatG,
                            baseMonoFatG = line.baseMonoFatG,
                            baseTransFatG = line.baseTransFatG,
                            baseCholesterolMg = line.baseCholesterolMg,
                            nutrientPresenceFlags = line.nutrientPresenceFlags,
                            imageUrl = line.imageUrl
                        )
                    }
                )
            },
            authoredRecipes = authoredRecipes.map { ar ->
                CloudAuthoredRecipe(
                    name = ar.recipe.name,
                    catalogFoodName = ar.recipe.catalogFoodId?.let { foodById[it]?.name },
                    yieldServings = ar.recipe.yieldServings,
                    servingLabel = ar.recipe.servingLabel,
                    notes = ar.recipe.notes,
                    createdAt = ar.recipe.createdAt,
                    updatedAt = ar.recipe.updatedAt,
                    ingredients = ar.ingredients.sortedBy { it.position }.map { ing ->
                        CloudRecipeIngredient(
                            position = ing.position,
                            ingredientName = ing.ingredientName,
                            servingLabel = ing.servingLabel,
                            servings = ing.servings,
                            baseCalories = ing.baseCalories,
                            baseProteinG = ing.baseProteinG,
                            baseCarbsG = ing.baseCarbsG,
                            baseFatG = ing.baseFatG,
                            baseFiberG = ing.baseFiberG,
                            baseSugarG = ing.baseSugarG,
                            baseSodiumMg = ing.baseSodiumMg,
                            baseSaturatedFatG = ing.baseSaturatedFatG,
                            basePolyFatG = ing.basePolyFatG,
                            baseMonoFatG = ing.baseMonoFatG,
                            baseTransFatG = ing.baseTransFatG,
                            baseCholesterolMg = ing.baseCholesterolMg,
                            nutrientPresenceFlags = ing.nutrientPresenceFlags
                        )
                    }
                )
            },
            exerciseEnergyLogs = exerciseEnergy.map { ee ->
                CloudExerciseEnergy(
                    dateEpochDay = ee.dateEpochDay,
                    title = ee.title,
                    caloriesBurned = ee.caloriesBurned,
                    durationMinutes = ee.durationMinutes,
                    sourceSessionStartedAt = ee.workoutSessionId?.let { sessionById[it]?.startedAt },
                    originKey = ee.originKey,
                    createdAt = ee.createdAt
                )
            },
            nutritionGoalHistory = goalHistory.map { g ->
                CloudNutritionGoalHistory(
                    effectiveEpochDay = g.effectiveEpochDay,
                    calorieTarget = g.calorieTarget,
                    proteinTargetG = g.proteinTargetG,
                    carbsTargetG = g.carbsTargetG,
                    fatTargetG = g.fatTargetG,
                    proteinPct = g.proteinPct,
                    carbsPct = g.carbsPct,
                    fatPct = g.fatPct,
                    fiberTargetG = g.fiberTargetG,
                    sugarTargetG = g.sugarTargetG,
                    sodiumTargetMg = g.sodiumTargetMg,
                    saturatedFatTargetG = g.saturatedFatTargetG,
                    cholesterolTargetMg = g.cholesterolTargetMg,
                    isEstimate = g.isEstimate,
                    updatedAt = g.updatedAt
                )
            },
            stepsLogs = stepsLogs.map { s ->
                CloudStepsLog(
                    dateEpochDay = s.dateEpochDay,
                    steps = s.steps,
                    source = s.source,
                    updatedAt = s.updatedAt
                )
            },
            waterLogs = waterLogs.map { w ->
                CloudWaterLog(
                    dateEpochDay = w.dateEpochDay,
                    amountMl = w.amountMl,
                    label = w.label,
                    loggedAt = w.loggedAt
                )
            },
            customExercises = customExercises.map { ex ->
                CloudExercise(
                    name = ex.name,
                    muscleGroup = ex.muscleGroup.name,
                    equipment = ex.equipment,
                    formCue = ex.formCue,
                    isBodyweight = ex.isBodyweight,
                    gifUrl = ex.gifUrl,
                    videoUrl = ex.videoUrl,
                    instructions = ex.instructions
                )
            },
            routines = plans.map { p ->
                val exList = routineExercisesByPlan[p.id].orEmpty().sortedBy { it.position }
                CloudWorkoutPlan(
                    id = p.id,
                    name = p.name,
                    subtitle = p.subtitle,
                    exerciseNamesCsv = p.exerciseNamesCsv,
                    isHomeFriendly = p.isHomeFriendly,
                    scheduleDaysCsv = p.scheduleDaysCsv,
                    exercises = exList.map { re ->
                        val setsList = routineSetsByEx[re.id].orEmpty().sortedBy { it.position }
                        CloudRoutineExercise(
                            nameSnapshot = re.nameSnapshot,
                            position = re.position,
                            restSeconds = re.restSeconds,
                            note = re.note,
                            repMode = re.repMode.name,
                            sets = setsList.map { rs ->
                                CloudRoutineSet(
                                    position = rs.position,
                                    kg = rs.kg,
                                    repsMin = rs.repsMin,
                                    repsMax = rs.repsMax
                                )
                            }
                        )
                    }
                )
            },
            workoutSessions = sessions.map { s ->
                val exList = sessionExercisesBySession[s.id].orEmpty().sortedBy { it.position }
                CloudWorkoutSession(
                    id = s.id,
                    dateEpochDay = s.dateEpochDay,
                    title = s.title,
                    startedAt = s.startedAt,
                    completedAt = s.completedAt,
                    notes = s.notes,
                    sourcePlanName = s.sourcePlanId?.let { planById[it]?.name },
                    ownerUserId = s.ownerUserId,
                    gymName = s.gymName,
                    photoRemoteUrl = s.photoRemoteUrl,
                    photoSyncStatus = s.photoSyncStatus,
                    exercises = exList.map { se ->
                        val setsList = sessionSetsByEx[se.id].orEmpty().sortedBy { it.position }
                        CloudSessionExercise(
                            nameSnapshot = se.nameSnapshot,
                            muscleGroup = se.muscleGroup.name,
                            equipmentSnapshot = se.equipmentSnapshot,
                            isBodyweight = se.isBodyweight,
                            position = se.position,
                            restSeconds = se.restSeconds,
                            note = se.note,
                            repMode = se.repMode.name,
                            sets = setsList.map { ss ->
                                CloudSessionSet(
                                    id = ss.id,
                                    position = ss.position,
                                    targetKg = ss.targetKg,
                                    targetRepsMin = ss.targetRepsMin,
                                    targetRepsMax = ss.targetRepsMax,
                                    draftKgText = ss.draftKgText,
                                    draftRepsText = ss.draftRepsText,
                                    isCompleted = ss.isCompleted
                                )
                            }
                        )
                    }
                )
            },
            workoutSets = workoutSets.map { ws ->
                val s = sessionById[ws.sessionId]
                CloudWorkoutSet(
                    sourceSessionId = ws.sessionId,
                    sourceSessionStartedAt = s?.startedAt ?: 0L,
                    sourceSessionTitle = s?.title ?: "",
                    exerciseName = ws.exerciseName,
                    muscleGroup = ws.muscleGroup.name,
                    setNumber = ws.setNumber,
                    reps = ws.reps,
                    weightKg = ws.weightKg,
                    rpe = ws.rpe,
                    isPersonalRecord = ws.isPersonalRecord,
                    prDetail = ws.prDetail,
                    loggedAt = ws.loggedAt,
                    sourceSessionSetId = ws.sessionSetId
                )
            },
            personalRecords = personalRecords.map { pr ->
                val s = sessionById[pr.sessionId]
                CloudPersonalRecord(
                    exerciseName = pr.exerciseName,
                    sourceSessionId = pr.sessionId,
                    sourceSessionStartedAt = s?.startedAt ?: 0L,
                    sourceSessionTitle = s?.title ?: "",
                    weightKg = pr.weightKg,
                    reps = pr.reps,
                    estimatedOneRmKg = pr.estimatedOneRmKg,
                    volumeKg = pr.volumeKg,
                    prDetail = pr.prDetail,
                    achievedAt = pr.achievedAt,
                    sourceSessionSetId = pr.sessionSetId
                )
            },
            moodLogs = moodLogs.map { m ->
                CloudMoodLog(
                    dateEpochDay = m.dateEpochDay,
                    moodScore = m.moodScore,
                    stressLevel = m.stressLevel,
                    energyLevel = m.energyLevel,
                    note = m.note,
                    loggedAt = m.loggedAt
                )
            },
            journalEntries = journalEntries.map { j ->
                CloudJournalEntry(
                    dateEpochDay = j.dateEpochDay,
                    entryType = j.entryType.name,
                    prompt = j.prompt,
                    content = j.content,
                    createdAt = j.createdAt
                )
            },
            sleepLogs = sleepLogs.filter { it.durationHours > 0.0 }.map { sl ->
                CloudSleepLog(
                    dateEpochDay = sl.dateEpochDay,
                    durationHours = sl.durationHours,
                    qualityRating = sl.qualityRating,
                    bedtimeLabel = sl.bedtimeLabel,
                    wakeTimeLabel = sl.wakeTimeLabel,
                    factorsCsv = sl.factorsCsv,
                    note = sl.note,
                    loggedAt = sl.loggedAt,
                    dateKey = sl.dateKey,
                    bedtimeMillis = sl.bedtimeMillis,
                    wakeTimeMillis = sl.wakeTimeMillis
                )
            },
            habits = habits.map { h ->
                CloudHabit(
                    id = h.id,
                    title = h.title,
                    routineTime = h.routineTime.name,
                    stackAnchor = h.stackAnchor,
                    createdAt = h.createdAt
                )
            },
            habitLogs = habitLogs.map { hl ->
                CloudHabitLog(
                    habitId = hl.habitId,
                    habitTitle = habitById[hl.habitId]?.title.orEmpty(),
                    dateEpochDay = hl.dateEpochDay,
                    completedAt = hl.completedAt,
                    dateKey = hl.dateKey,
                    completed = hl.completed
                )
            },
            taskCategories = taskCategories.map { tc ->
                CloudTaskCategory(
                    id = tc.id,
                    name = tc.name,
                    colorHex = tc.colorHex,
                    position = tc.position,
                    isSystemSeed = tc.isSystemSeed
                )
            },
            tasks = tasks.map { t ->
                CloudTask(
                    id = t.id,
                    title = t.title,
                    priority = t.priority.name,
                    dueEpochDay = t.dueEpochDay,
                    isCompleted = t.isCompleted,
                    completedAt = t.completedAt,
                    createdAt = t.createdAt,
                    categoryName = t.categoryId?.let { categoryById[it]?.name },
                    dueMinuteOfDay = t.dueMinuteOfDay,
                    isFlagged = t.isFlagged,
                    flagColorHex = t.flagColorHex,
                    reminderAtMillis = t.reminderAtMillis,
                    reminderOffsetMinutes = t.reminderOffsetMinutes,
                    notes = t.notes,
                    subtasks = taskSubTasksByTask[t.id].orEmpty().sortedBy { it.position }.map { st ->
                        CloudTaskSubTask(
                            title = st.title,
                            position = st.position,
                            isCompleted = st.isCompleted,
                            createdAt = st.createdAt
                        )
                    }
                )
            },
            goals = goals.map { g ->
                CloudGoal(
                    title = g.title,
                    category = g.category.name,
                    targetEpochDay = g.targetEpochDay,
                    notes = g.notes,
                    createdAt = g.createdAt,
                    subtasks = goalSubTasksByGoal[g.id].orEmpty().map { gs ->
                        CloudGoalSubTask(
                            title = gs.title,
                            isCompleted = gs.isCompleted,
                            createdAt = gs.createdAt
                        )
                    }
                )
            },
            focusSessions = focusSessions.map { fs ->
                CloudFocusSession(
                    dateEpochDay = fs.dateEpochDay,
                    label = fs.label,
                    durationMinutes = fs.durationMinutes,
                    completedAt = fs.completedAt
                )
            },
            quickNotes = quickNotes.map { qn ->
                CloudQuickNote(
                    content = qn.content,
                    isPinned = qn.isPinned,
                    createdAt = qn.createdAt
                )
            },
            aiMessages = aiMessages.map { am ->
                val rich = aiPayloadsByMessageId[am.id]
                CloudAiMessage(
                    role = am.role,
                    content = am.content,
                    sourceLabel = am.sourceLabel,
                    createdAt = am.createdAt,
                    aiPayload = rich?.let {
                        CloudAiMessagePayload(
                            citations = it.citations.map { cit ->
                                CloudAiCitation(
                                    title = cit.title,
                                    url = cit.url,
                                    domain = cit.domain
                                )
                            },
                            uiBlocksJson = it.uiBlocksJson,
                            appActionsJson = it.appActionsJson,
                            appliedActionIndices = it.appliedActionIndices,
                            dismissedActionIndices = it.dismissedActionIndices
                        )
                    }
                )
            },
            deletedRecordKeys = deletedTombstones
        )
    }
}

suspend fun AstraRepository.applyCloudSnapshotImpl(
    context: Context,
    userId: String,
    snapshot: AstraCloudSnapshot,
    mergeWithLocal: Boolean
) {
    val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
    val mergedTombstones = UserSessionManager.mergeAndSaveDeletedTombstones(
        context = context,
        userId = sanitizedUserId,
        incoming = snapshot.deletedRecordKeys
    )
    val payloadStore = AiMessagePayloadStore.forUser(context, sanitizedUserId)
    val deletedTaskIdsForNotificationCancel = mutableListOf<Long>()

    database.withTransaction {
        // Capture existing local photo paths before any wipe so valid local files stay attached
        val localPhotosBySignature = workoutDao.getAllSessionsOnce()
            .mapNotNull { s ->
                val path = s.photoLocalPath?.takeIf { File(it).exists() } ?: return@mapNotNull null
                sessionSignature(s.startedAt, s.title, s.dateEpochDay) to path
            }
            .toMap()

        if (!mergeWithLocal) {
            wipeAllUserData()
        } else if (mergedTombstones.isNotEmpty()) {
            // Apply deletion tombstones locally so deleted items on another device stay deleted
            weightDao.getAllOnce().forEach { w ->
                val key = CloudSyncTombstones.weightKey(w.dateEpochDay, w.loggedAt, w.weightKg)
                if (key in mergedTombstones) {
                    weightDao.deleteWeight(w)
                }
            }
            nutritionDao.getAllFoodLogsOnce().forEach { fl ->
                val key = CloudSyncTombstones.foodKey(
                    dateEpochDay = fl.dateEpochDay,
                    mealType = fl.mealType.name,
                    foodName = fl.foodName,
                    loggedAt = fl.loggedAt,
                    calories = fl.calories
                )
                if (key in mergedTombstones) {
                    nutritionDao.deleteFoodLog(fl)
                }
            }
            workoutDao.getAllWorkoutPlansOnce().forEach { p ->
                if (CloudSyncTombstones.routineKey(p.name) in mergedTombstones) {
                    workoutDao.deleteWorkoutPlan(p)
                }
            }
            workoutDao.getAllSessionsOnce().forEach { s ->
                if (CloudSyncTombstones.workoutKey(s.startedAt, s.title, s.dateEpochDay) in mergedTombstones) {
                    workoutDao.deleteSessionAndSets(s)
                }
            }
            wellnessDao.getAllHabitsOnce().forEach { h ->
                if (CloudSyncTombstones.habitKey(h.title, h.routineTime.name, h.createdAt) in mergedTombstones) {
                    wellnessDao.deleteLogsForHabit(h.id)
                    wellnessDao.deleteHabit(h)
                }
            }
            productivityDao.getAllTasksOnce().forEach { t ->
                if (CloudSyncTombstones.taskKey(t.title, t.createdAt) in mergedTombstones) {
                    productivityDao.deleteTaskSubTasksForTask(t.id)
                    productivityDao.deleteTask(t)
                    deletedTaskIdsForNotificationCancel += t.id
                }
            }
        }

        // 1. Profile
        snapshot.profile?.let { cp ->
            val current = profileDao.getProfileOnce()
            if (current == null || !mergeWithLocal || cp.updatedAt >= current.updatedAt) {
                profileDao.upsertProfile(
                    UserProfileEntity(
                        id = 1,
                        name = cp.name.ifBlank { current?.name ?: "Athlete" },
                        age = cp.age.coerceIn(13, 100),
                        gender = enumOrDefault(cp.gender, Gender.MALE),
                        heightCm = cp.heightCm.takeIf { it > 0.0 } ?: (current?.heightCm ?: 175.0),
                        currentWeightKg = cp.currentWeightKg.takeIf { it > 0.0 } ?: (current?.currentWeightKg ?: 70.0),
                        targetWeightKg = cp.targetWeightKg.takeIf { it > 0.0 } ?: (current?.targetWeightKg ?: 70.0),
                        bodyFatPercent = cp.bodyFatPercent,
                        activityLevel = enumOrDefault(cp.activityLevel, ActivityLevel.MODERATE),
                        goal = enumOrDefault(cp.goal, FitnessGoal.MAINTAIN),
                        themeMode = enumOrDefault(cp.themeMode, ThemeMode.LIGHT),
                        hydrationRemindersEnabled = cp.hydrationRemindersEnabled,
                        sleepTargetHours = cp.sleepTargetHours.coerceIn(4.0, 12.0),
                        windDownRemindersEnabled = cp.windDownRemindersEnabled,
                        windDownHour = cp.windDownHour.coerceIn(0, 23),
                        windDownMinute = cp.windDownMinute.coerceIn(0, 59),
                        updatedAt = cp.updatedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
                    )
                )
            }
        }

        // 2. Weight Logs
        val existingWeights = weightDao.getAllOnce()
            .map { Triple(it.dateEpochDay, it.loggedAt, it.weightKg) }
            .toMutableSet()
        snapshot.weightLogs.forEach { w ->
            if (CloudSyncTombstones.weightKey(w.dateEpochDay, w.loggedAt, w.weightKg) in mergedTombstones) {
                return@forEach
            }
            val key = Triple(w.dateEpochDay, w.loggedAt, w.weightKg)
            if (existingWeights.add(key)) {
                weightDao.insertWeight(
                    WeightLogEntity(
                        dateEpochDay = w.dateEpochDay,
                        weightKg = w.weightKg,
                        note = w.note,
                        photoPath = w.photoPath,
                        loggedAt = w.loggedAt
                    )
                )
            }
        }

        // 3. Custom Foods
        val foodByLowerName = nutritionDao.getAllFoodItemsOnce()
            .associateBy { it.name.trim().lowercase() }
            .toMutableMap()
        snapshot.customFoods.forEach { cf ->
            val key = cf.name.trim().lowercase()
            if (key.isNotBlank() && key !in foodByLowerName) {
                val insertedId = nutritionDao.insertFoodItem(
                    FoodItemEntity(
                        name = cf.name.trim(),
                        category = cf.category,
                        servingLabel = cf.servingLabel,
                        servingGrams = cf.servingGrams,
                        calories = cf.calories,
                        proteinG = cf.proteinG,
                        carbsG = cf.carbsG,
                        fatG = cf.fatG,
                        fiberG = cf.fiberG,
                        sugarG = cf.sugarG,
                        sodiumMg = cf.sodiumMg,
                        isIndianFood = cf.isIndianFood,
                        isCustomRecipe = cf.isCustomRecipe,
                        ingredientsNote = cf.ingredientsNote,
                        barcode = cf.barcode,
                        source = cf.source,
                        imageUrl = cf.imageUrl,
                        localPhotoPath = "",
                        saturatedFatG = cf.saturatedFatG,
                        polyFatG = cf.polyFatG,
                        monoFatG = cf.monoFatG,
                        transFatG = cf.transFatG,
                        cholesterolMg = cf.cholesterolMg,
                        isCustomFood = cf.isCustomFood,
                        isVerified = cf.isVerified,
                        nutrientPresenceFlags = cf.nutrientPresenceFlags
                    )
                )
                nutritionDao.getFoodItemByIdOnce(insertedId)?.let { foodByLowerName[key] = it }
            }
        }

        // 4. Food Logs
        val existingFoodLogs = nutritionDao.getAllFoodLogsOnce()
            .map { "${it.dateEpochDay}|${it.mealType.name}|${it.foodName}|${it.loggedAt}|${it.calories}" }
            .toMutableSet()
        snapshot.foodLogs.forEach { fl ->
            val tombKey = CloudSyncTombstones.foodKey(
                dateEpochDay = fl.dateEpochDay,
                mealType = fl.mealType,
                foodName = fl.foodName,
                loggedAt = fl.loggedAt,
                calories = fl.calories
            )
            if (tombKey in mergedTombstones) return@forEach
            val key = "${fl.dateEpochDay}|${fl.mealType}|${fl.foodName}|${fl.loggedAt}|${fl.calories}"
            if (existingFoodLogs.add(key)) {
                val matchedFoodId = foodByLowerName[fl.foodName.trim().lowercase()]?.id
                nutritionDao.insertFoodLog(
                    FoodLogEntity(
                        dateEpochDay = fl.dateEpochDay,
                        mealType = enumOrDefault(fl.mealType, MealType.SNACK),
                        foodItemId = matchedFoodId,
                        foodName = fl.foodName,
                        servingLabel = fl.servingLabel,
                        servings = fl.servings,
                        calories = fl.calories,
                        proteinG = fl.proteinG,
                        carbsG = fl.carbsG,
                        fatG = fl.fatG,
                        fiberG = fl.fiberG,
                        sugarG = fl.sugarG,
                        sodiumMg = fl.sodiumMg,
                        imageUrl = fl.imageUrl,
                        localPhotoPath = "",
                        loggedAt = fl.loggedAt,
                        saturatedFatG = fl.saturatedFatG,
                        polyFatG = fl.polyFatG,
                        monoFatG = fl.monoFatG,
                        transFatG = fl.transFatG,
                        cholesterolMg = fl.cholesterolMg,
                        nutrientPresenceFlags = fl.nutrientPresenceFlags,
                        sourceTag = fl.sourceTag
                    )
                )
            }
        }

        // 5. Saved Meals
        val existingSavedMealNames = nutritionDao.getAllSavedMealsWithItemsOnce()
            .map { it.meal.name.trim().lowercase() }
            .toMutableSet()
        snapshot.savedMeals.forEach { sm ->
            val key = sm.name.trim().lowercase()
            if (key.isNotBlank() && existingSavedMealNames.add(key)) {
                val mealId = nutritionDao.insertSavedMeal(
                    SavedMealEntity(
                        name = sm.name,
                        createdAt = sm.createdAt,
                        updatedAt = sm.updatedAt
                    )
                )
                val items = sm.items.mapIndexed { idx, line ->
                    SavedMealItemEntity(
                        savedMealId = mealId,
                        foodItemId = foodByLowerName[line.foodName.trim().lowercase()]?.id,
                        position = idx,
                        foodName = line.foodName,
                        servingLabel = line.servingLabel,
                        servings = line.servings,
                        baseCalories = line.baseCalories,
                        baseProteinG = line.baseProteinG,
                        baseCarbsG = line.baseCarbsG,
                        baseFatG = line.baseFatG,
                        baseFiberG = line.baseFiberG,
                        baseSugarG = line.baseSugarG,
                        baseSodiumMg = line.baseSodiumMg,
                        baseSaturatedFatG = line.baseSaturatedFatG,
                        basePolyFatG = line.basePolyFatG,
                        baseMonoFatG = line.baseMonoFatG,
                        baseTransFatG = line.baseTransFatG,
                        baseCholesterolMg = line.baseCholesterolMg,
                        nutrientPresenceFlags = line.nutrientPresenceFlags,
                        imageUrl = line.imageUrl,
                        localPhotoPath = ""
                    )
                }
                if (items.isNotEmpty()) {
                    nutritionDao.insertSavedMealItems(items)
                }
            }
        }

        // 6. Authored Recipes
        val existingRecipeNames = nutritionDao.getAllAuthoredRecipesWithIngredientsOnce()
            .map { it.recipe.name.trim().lowercase() }
            .toMutableSet()
        snapshot.authoredRecipes.forEach { ar ->
            val key = ar.name.trim().lowercase()
            if (key.isNotBlank() && existingRecipeNames.add(key)) {
                val catalogId = ar.catalogFoodName?.trim()?.lowercase()?.let { foodByLowerName[it]?.id }
                val recipeId = nutritionDao.insertAuthoredRecipe(
                    AuthoredRecipeEntity(
                        name = ar.name,
                        catalogFoodId = catalogId,
                        yieldServings = ar.yieldServings,
                        servingLabel = ar.servingLabel,
                        notes = ar.notes,
                        localPhotoPath = "",
                        createdAt = ar.createdAt,
                        updatedAt = ar.updatedAt
                    )
                )
                val ingredients = ar.ingredients.mapIndexed { idx, ing ->
                    RecipeIngredientEntity(
                        recipeId = recipeId,
                        foodItemId = foodByLowerName[ing.ingredientName.trim().lowercase()]?.id,
                        position = idx,
                        ingredientName = ing.ingredientName,
                        servingLabel = ing.servingLabel,
                        servings = ing.servings,
                        baseCalories = ing.baseCalories,
                        baseProteinG = ing.baseProteinG,
                        baseCarbsG = ing.baseCarbsG,
                        baseFatG = ing.baseFatG,
                        baseFiberG = ing.baseFiberG,
                        baseSugarG = ing.baseSugarG,
                        baseSodiumMg = ing.baseSodiumMg,
                        baseSaturatedFatG = ing.baseSaturatedFatG,
                        basePolyFatG = ing.basePolyFatG,
                        baseMonoFatG = ing.baseMonoFatG,
                        baseTransFatG = ing.baseTransFatG,
                        baseCholesterolMg = ing.baseCholesterolMg,
                        nutrientPresenceFlags = ing.nutrientPresenceFlags
                    )
                }
                if (ingredients.isNotEmpty()) {
                    nutritionDao.insertRecipeIngredients(ingredients)
                }
            }
        }

        // 7. Nutrition Goal History
        val existingGoalsByDay = nutritionDao.getAllNutritionGoalHistoryOnce()
            .associateBy { it.effectiveEpochDay }
            .toMutableMap()
        snapshot.nutritionGoalHistory.forEach { g ->
            val local = existingGoalsByDay[g.effectiveEpochDay]
            if (local == null || g.updatedAt >= local.updatedAt) {
                nutritionDao.upsertNutritionGoalHistory(
                    NutritionGoalHistoryEntity(
                        id = local?.id ?: 0L,
                        effectiveEpochDay = g.effectiveEpochDay,
                        calorieTarget = g.calorieTarget,
                        proteinTargetG = g.proteinTargetG,
                        carbsTargetG = g.carbsTargetG,
                        fatTargetG = g.fatTargetG,
                        proteinPct = g.proteinPct,
                        carbsPct = g.carbsPct,
                        fatPct = g.fatPct,
                        fiberTargetG = g.fiberTargetG,
                        sugarTargetG = g.sugarTargetG,
                        sodiumTargetMg = g.sodiumTargetMg,
                        saturatedFatTargetG = g.saturatedFatTargetG,
                        cholesterolTargetMg = g.cholesterolTargetMg,
                        isEstimate = g.isEstimate,
                        updatedAt = g.updatedAt
                    )
                )
            }
        }

        // 8. Steps Logs
        val existingStepsByDay = nutritionDao.getAllStepsOnce()
            .associateBy { it.dateEpochDay }
            .toMutableMap()
        snapshot.stepsLogs.forEach { s ->
            val local = existingStepsByDay[s.dateEpochDay]
            if (local == null || s.updatedAt >= local.updatedAt) {
                nutritionDao.upsertSteps(
                    StepsLogEntity(
                        id = local?.id ?: 0L,
                        dateEpochDay = s.dateEpochDay,
                        steps = s.steps,
                        source = s.source,
                        updatedAt = s.updatedAt
                    )
                )
            }
        }

        // 9. Water Logs
        val existingWaters = hydrationDao.getAllWaterLogsOnce()
            .map { Triple(it.dateEpochDay, it.loggedAt, it.amountMl) }
            .toMutableSet()
        snapshot.waterLogs.forEach { w ->
            val key = Triple(w.dateEpochDay, w.loggedAt, w.amountMl)
            if (existingWaters.add(key)) {
                hydrationDao.insertWaterLog(
                    WaterLogEntity(
                        dateEpochDay = w.dateEpochDay,
                        amountMl = w.amountMl,
                        label = w.label,
                        loggedAt = w.loggedAt
                    )
                )
            }
        }

        // 10. Custom Exercises + Exercise Name Lookup
        val exerciseByLowerName = workoutDao.getAllExercisesOnce()
            .associateBy { it.name.trim().lowercase() }
            .toMutableMap()

        suspend fun resolveOrCreateExerciseId(
            name: String,
            muscleGroup: MuscleGroup = MuscleGroup.CHEST,
            equipment: String = "",
            isBodyweight: Boolean = false
        ): Long {
            val clean = name.trim()
            val key = clean.lowercase()
            exerciseByLowerName[key]?.let { return it.id }
            val created = ExerciseEntity(
                name = clean.ifBlank { "Exercise" },
                muscleGroup = muscleGroup,
                equipment = equipment.ifBlank { "Barbell" },
                formCue = "Controlled tempo and full range of motion.",
                isBodyweight = isBodyweight
            )
            val id = workoutDao.insertExercise(created)
            val saved = created.copy(id = id)
            exerciseByLowerName[key] = saved
            return id
        }

        snapshot.customExercises.forEach { ce ->
            val key = ce.name.trim().lowercase()
            if (key.isNotBlank() && key !in exerciseByLowerName) {
                val created = ExerciseEntity(
                    name = ce.name.trim(),
                    muscleGroup = enumOrDefault(ce.muscleGroup, MuscleGroup.CHEST),
                    equipment = ce.equipment,
                    formCue = ce.formCue,
                    isBodyweight = ce.isBodyweight,
                    gifUrl = ce.gifUrl,
                    videoUrl = ce.videoUrl,
                    instructions = ce.instructions
                )
                val id = workoutDao.insertExercise(created)
                exerciseByLowerName[key] = created.copy(id = id)
            }
        }

        // 11. Workout Plans / Routines
        val planIdByNameLower = workoutDao.getAllWorkoutPlansOnce()
            .associateBy { it.name.trim().lowercase() }
            .mapValues { it.value.id }
            .toMutableMap()

        snapshot.routines.forEach { cp ->
            val key = cp.name.trim().lowercase()
            if (key.isNotBlank() &&
                key !in planIdByNameLower &&
                CloudSyncTombstones.routineKey(cp.name) !in mergedTombstones
            ) {
                val planId = workoutDao.insertWorkoutPlan(
                    WorkoutPlanEntity(
                        name = cp.name,
                        subtitle = cp.subtitle,
                        exerciseNamesCsv = cp.exerciseNamesCsv,
                        isHomeFriendly = cp.isHomeFriendly,
                        scheduleDaysCsv = cp.scheduleDaysCsv
                    )
                )
                planIdByNameLower[key] = planId
                cp.exercises.sortedBy { it.position }.forEachIndexed { exIdx, re ->
                    val exId = resolveOrCreateExerciseId(re.nameSnapshot)
                    val reId = workoutDao.insertRoutineExercise(
                        RoutineExerciseEntity(
                            planId = planId,
                            exerciseId = exId,
                            nameSnapshot = re.nameSnapshot,
                            position = exIdx,
                            restSeconds = re.restSeconds,
                            note = re.note,
                            repMode = enumOrDefault(re.repMode, RepMode.FIXED)
                        )
                    )
                    val sets = re.sets.sortedBy { it.position }.mapIndexed { sIdx, rs ->
                        RoutineSetEntity(
                            routineExerciseId = reId,
                            position = sIdx,
                            kg = rs.kg,
                            repsMin = rs.repsMin,
                            repsMax = rs.repsMax
                        )
                    }
                    if (sets.isNotEmpty()) {
                        workoutDao.insertRoutineSets(sets)
                    }
                }
            }
        }

        // 12. Workout Sessions, SessionExercises, SessionSets
        val existingSessions = workoutDao.getAllSessionsOnce()
        val sessionIdBySignature = existingSessions
            .associateBy { sessionSignature(it.startedAt, it.title, it.dateEpochDay) }
            .mapValues { it.value.id }
            .toMutableMap()
        val existingSessionBySig = existingSessions
            .associateBy { sessionSignature(it.startedAt, it.title, it.dateEpochDay) }

        val oldToNewSessionId = mutableMapOf<Long, Long>()
        val oldToNewSessionSetId = mutableMapOf<Long, Long>()
        val sessionIdByStartedAt = existingSessions.associateBy { it.startedAt }
            .mapValues { it.value.id }
            .toMutableMap()

        snapshot.workoutSessions.forEach { cs ->
            if (CloudSyncTombstones.workoutKey(cs.startedAt, cs.title, cs.dateEpochDay) in mergedTombstones) {
                return@forEach
            }
            val sig = sessionSignature(cs.startedAt, cs.title, cs.dateEpochDay)
            val existingLocal = existingSessionBySig[sig]
            val keptLocalPhoto = localPhotosBySignature[sig]?.takeIf { File(it).exists() }
            if (existingLocal != null) {
                oldToNewSessionId[cs.id] = existingLocal.id
                sessionIdByStartedAt[cs.startedAt] = existingLocal.id
                // Merge photoRemoteUrl / completedAt / notes / gymName if cloud has richer fields
                val mergedRemote = existingLocal.photoRemoteUrl?.takeIf { it.isNotBlank() } ?: cs.photoRemoteUrl
                val mergedStatus = if (!mergedRemote.isNullOrBlank()) "UPLOADED" else existingLocal.photoSyncStatus
                val mergedLocalPath = existingLocal.photoLocalPath?.takeIf { File(it).exists() } ?: keptLocalPhoto
                if (mergedRemote != existingLocal.photoRemoteUrl ||
                    mergedStatus != existingLocal.photoSyncStatus ||
                    mergedLocalPath != existingLocal.photoLocalPath ||
                    (existingLocal.completedAt == null && cs.completedAt != null)
                ) {
                    workoutDao.updateSession(
                        existingLocal.copy(
                            completedAt = existingLocal.completedAt ?: cs.completedAt,
                            notes = existingLocal.notes.ifBlank { cs.notes },
                            gymName = existingLocal.gymName ?: cs.gymName,
                            photoLocalPath = mergedLocalPath,
                            photoRemoteUrl = mergedRemote,
                            photoSyncStatus = mergedStatus
                        )
                    )
                }
            } else {
                val sourcePlanId = cs.sourcePlanName?.trim()?.lowercase()?.let { planIdByNameLower[it] }
                val newSessionId = workoutDao.insertSession(
                    WorkoutSessionEntity(
                        dateEpochDay = cs.dateEpochDay,
                        title = cs.title,
                        startedAt = cs.startedAt,
                        completedAt = cs.completedAt,
                        notes = cs.notes,
                        sourcePlanId = sourcePlanId,
                        ownerUserId = sanitizedUserId,
                        gymName = cs.gymName,
                        photoLocalPath = keptLocalPhoto,
                        photoRemoteUrl = cs.photoRemoteUrl,
                        photoSyncStatus = if (!cs.photoRemoteUrl.isNullOrBlank()) "UPLOADED" else cs.photoSyncStatus
                    )
                )
                sessionIdBySignature[sig] = newSessionId
                oldToNewSessionId[cs.id] = newSessionId
                sessionIdByStartedAt[cs.startedAt] = newSessionId

                cs.exercises.sortedBy { it.position }.forEachIndexed { exIdx, se ->
                    val mg = enumOrDefault(se.muscleGroup, MuscleGroup.CHEST)
                    val exId = resolveOrCreateExerciseId(
                        name = se.nameSnapshot,
                        muscleGroup = mg,
                        equipment = se.equipmentSnapshot,
                        isBodyweight = se.isBodyweight
                    )
                    val newSeId = workoutDao.insertSessionExercise(
                        SessionExerciseEntity(
                            sessionId = newSessionId,
                            exerciseId = exId,
                            nameSnapshot = se.nameSnapshot,
                            muscleGroup = mg,
                            equipmentSnapshot = se.equipmentSnapshot,
                            isBodyweight = se.isBodyweight,
                            position = exIdx,
                            restSeconds = se.restSeconds,
                            note = se.note,
                            repMode = enumOrDefault(se.repMode, RepMode.FIXED)
                        )
                    )
                    se.sets.sortedBy { it.position }.forEachIndexed { setIdx, ss ->
                        val newSsId = workoutDao.insertSessionSet(
                            SessionSetEntity(
                                sessionExerciseId = newSeId,
                                position = setIdx,
                                targetKg = ss.targetKg,
                                targetRepsMin = ss.targetRepsMin,
                                targetRepsMax = ss.targetRepsMax,
                                draftKgText = ss.draftKgText,
                                draftRepsText = ss.draftRepsText,
                                isCompleted = ss.isCompleted
                            )
                        )
                        if (ss.id > 0L) {
                            oldToNewSessionSetId[ss.id] = newSsId
                        }
                    }
                }
            }
        }

        // 13. Workout Sets
        val existingSetKeys = workoutDao.getAllSetsOnce()
            .map { "${it.sessionId}|${it.exerciseName}|${it.setNumber}|${it.loggedAt}" }
            .toMutableSet()
        val existingSessionSetIds = workoutDao.getAllSetsOnce()
            .mapNotNull { it.sessionSetId }
            .toMutableSet()

        snapshot.workoutSets.forEach { ws ->
            val mappedSessionId = oldToNewSessionId[ws.sourceSessionId]
                ?: sessionIdBySignature[sessionSignature(ws.sourceSessionStartedAt, ws.sourceSessionTitle, 0L)]
                ?: sessionIdByStartedAt[ws.sourceSessionStartedAt]
                ?: 0L
            val mappedSessionSetId = ws.sourceSessionSetId?.let { oldToNewSessionSetId[it] }
            if (mappedSessionSetId != null && mappedSessionSetId in existingSessionSetIds) return@forEach
            val key = "$mappedSessionId|${ws.exerciseName}|${ws.setNumber}|${ws.loggedAt}"
            if (existingSetKeys.add(key)) {
                val mg = enumOrDefault(ws.muscleGroup, MuscleGroup.CHEST)
                val exId = resolveOrCreateExerciseId(ws.exerciseName, mg)
                workoutDao.insertSetIfAbsent(
                    WorkoutSetEntity(
                        sessionId = mappedSessionId,
                        exerciseId = exId,
                        exerciseName = ws.exerciseName,
                        muscleGroup = mg,
                        setNumber = ws.setNumber,
                        reps = ws.reps,
                        weightKg = ws.weightKg,
                        rpe = ws.rpe,
                        isPersonalRecord = ws.isPersonalRecord,
                        prDetail = ws.prDetail,
                        loggedAt = ws.loggedAt,
                        sessionSetId = mappedSessionSetId
                    )
                )
                if (mappedSessionSetId != null) {
                    existingSessionSetIds.add(mappedSessionSetId)
                }
            }
        }

        // 14. Personal Records
        val existingPrKeys = workoutDao.getAllPersonalRecordsOnce()
            .map { "${it.exerciseName.lowercase()}|${it.achievedAt}|${it.weightKg}|${it.reps}" }
            .toMutableSet()
        snapshot.personalRecords.forEach { pr ->
            val key = "${pr.exerciseName.lowercase()}|${pr.achievedAt}|${pr.weightKg}|${pr.reps}"
            if (existingPrKeys.add(key)) {
                val mappedSessionId = oldToNewSessionId[pr.sourceSessionId]
                    ?: sessionIdByStartedAt[pr.sourceSessionStartedAt]
                    ?: 0L
                val mappedSessionSetId = pr.sourceSessionSetId?.let { oldToNewSessionSetId[it] }
                val exId = resolveOrCreateExerciseId(pr.exerciseName)
                workoutDao.insertPersonalRecord(
                    PersonalRecordEntity(
                        exerciseId = exId,
                        exerciseName = pr.exerciseName,
                        sessionId = mappedSessionId,
                        weightKg = pr.weightKg,
                        reps = pr.reps,
                        estimatedOneRmKg = pr.estimatedOneRmKg,
                        volumeKg = pr.volumeKg,
                        prDetail = pr.prDetail,
                        achievedAt = pr.achievedAt,
                        sessionSetId = mappedSessionSetId
                    )
                )
            }
        }

        // 15. Exercise Energy Logs
        val existingEnergyOrigins = nutritionDao.getAllExerciseEnergyOnce()
            .map { it.originKey ?: "${it.dateEpochDay}|${it.title}|${it.createdAt}" }
            .toMutableSet()
        snapshot.exerciseEnergyLogs.forEach { ee ->
            val key = ee.originKey ?: "${ee.dateEpochDay}|${ee.title}|${ee.createdAt}"
            if (existingEnergyOrigins.add(key)) {
                val mappedSessionId = ee.sourceSessionStartedAt?.let { sessionIdByStartedAt[it] }
                nutritionDao.insertExerciseEnergy(
                    ExerciseEnergyEntity(
                        dateEpochDay = ee.dateEpochDay,
                        title = ee.title,
                        caloriesBurned = ee.caloriesBurned,
                        durationMinutes = ee.durationMinutes,
                        workoutSessionId = mappedSessionId,
                        originKey = ee.originKey,
                        createdAt = ee.createdAt
                    )
                )
            }
        }

        // 16. Mood Logs & Journal Entries
        val existingMoods = wellnessDao.getAllMoodLogsOnce()
            .map { it.dateEpochDay to it.loggedAt }
            .toMutableSet()
        snapshot.moodLogs.forEach { m ->
            if (existingMoods.add(m.dateEpochDay to m.loggedAt)) {
                wellnessDao.insertMoodLog(
                    MoodLogEntity(
                        dateEpochDay = m.dateEpochDay,
                        moodScore = m.moodScore,
                        stressLevel = m.stressLevel,
                        energyLevel = m.energyLevel,
                        note = m.note,
                        loggedAt = m.loggedAt
                    )
                )
            }
        }

        val existingJournals = wellnessDao.getAllJournalEntriesOnce()
            .map { Triple(it.dateEpochDay, it.createdAt, it.content) }
            .toMutableSet()
        snapshot.journalEntries.forEach { j ->
            if (existingJournals.add(Triple(j.dateEpochDay, j.createdAt, j.content))) {
                wellnessDao.insertJournalEntry(
                    JournalEntryEntity(
                        dateEpochDay = j.dateEpochDay,
                        entryType = enumOrDefault(j.entryType, JournalType.JOURNAL),
                        prompt = j.prompt,
                        content = j.content,
                        createdAt = j.createdAt
                    )
                )
            }
        }

        // 17. Sleep Logs (protect valid nights from 0-duration placeholders)
        val existingSleepByKey = wellnessDao.getAllSleepLogsOnce()
            .associateBy { sl ->
                sl.dateKey.ifBlank { LocalDate.ofEpochDay(sl.dateEpochDay).toString() }
            }
            .toMutableMap()
        snapshot.sleepLogs.forEach { sl ->
            if (sl.durationHours <= 0.0) return@forEach
            val key = sl.dateKey.ifBlank { LocalDate.ofEpochDay(sl.dateEpochDay).toString() }
            val existing = existingSleepByKey[key]
            if (existing == null || existing.durationHours <= 0.0 || sl.loggedAt > existing.loggedAt) {
                val inserted = SleepLogEntity(
                    id = existing?.id ?: 0L,
                    dateEpochDay = sl.dateEpochDay,
                    durationHours = sl.durationHours,
                    qualityRating = sl.qualityRating,
                    bedtimeLabel = sl.bedtimeLabel,
                    wakeTimeLabel = sl.wakeTimeLabel,
                    factorsCsv = sl.factorsCsv,
                    note = sl.note,
                    loggedAt = sl.loggedAt,
                    dateKey = key,
                    bedtimeMillis = sl.bedtimeMillis,
                    wakeTimeMillis = sl.wakeTimeMillis
                )
                val id = wellnessDao.insertSleepLog(inserted)
                existingSleepByKey[key] = inserted.copy(id = id)
            }
        }

        // 18. Habits & Habit Logs
        val existingHabits = wellnessDao.getAllHabitsOnce()
        val habitIdByKey = existingHabits
            .associateBy { "${it.title.trim().lowercase()}|${it.routineTime.name}" }
            .mapValues { it.value.id }
            .toMutableMap()
        val oldToNewHabitId = mutableMapOf<Long, Long>()

        snapshot.habits.forEach { h ->
            if (CloudSyncTombstones.habitKey(h.title, h.routineTime, h.createdAt) in mergedTombstones) {
                return@forEach
            }
            val key = "${h.title.trim().lowercase()}|${h.routineTime}"
            val mappedId = habitIdByKey[key] ?: wellnessDao.insertHabit(
                HabitEntity(
                    title = h.title,
                    routineTime = enumOrDefault(h.routineTime, RoutineTime.ANYTIME),
                    stackAnchor = h.stackAnchor,
                    createdAt = h.createdAt
                )
            ).also { habitIdByKey[key] = it }
            oldToNewHabitId[h.id] = mappedId
        }

        val existingHabitLogs = wellnessDao.getAllHabitLogsOnce()
            .map { hl ->
                val dk = hl.dateKey.ifBlank { LocalDate.ofEpochDay(hl.dateEpochDay).toString() }
                hl.habitId to dk
            }
            .toMutableSet()
        snapshot.habitLogs.forEach { hl ->
            val mappedHabitId = oldToNewHabitId[hl.habitId]
                ?: habitIdByKey.entries.firstOrNull {
                    it.key.startsWith("${hl.habitTitle.trim().lowercase()}|")
                }?.value
                ?: return@forEach
            val dk = hl.dateKey.ifBlank { LocalDate.ofEpochDay(hl.dateEpochDay).toString() }
            if (existingHabitLogs.add(mappedHabitId to dk)) {
                wellnessDao.insertHabitLog(
                    HabitLogEntity(
                        habitId = mappedHabitId,
                        dateEpochDay = hl.dateEpochDay,
                        completedAt = hl.completedAt,
                        dateKey = dk,
                        completed = hl.completed
                    )
                )
            }
        }

        // 19. Task Categories
        val categoryIdByLowerName = productivityDao.getAllTaskCategoriesOnce()
            .associateBy { it.name.trim().lowercase() }
            .mapValues { it.value.id }
            .toMutableMap()
        snapshot.taskCategories.forEach { tc ->
            val key = tc.name.trim().lowercase()
            if (key.isNotBlank() && key !in categoryIdByLowerName) {
                val insertedId = productivityDao.insertTaskCategory(
                    TaskCategoryEntity(
                        name = tc.name,
                        colorHex = tc.colorHex,
                        position = tc.position,
                        isSystemSeed = tc.isSystemSeed
                    )
                )
                if (insertedId > 0L) {
                    categoryIdByLowerName[key] = insertedId
                } else {
                    productivityDao.getAllTaskCategoriesOnce()
                        .firstOrNull { it.name.trim().lowercase() == key }
                        ?.let { categoryIdByLowerName[key] = it.id }
                }
            }
        }

        // 20. Tasks & Subtasks
        val existingTasks = productivityDao.getAllTasksOnce()
            .map { it.title to it.createdAt }
            .toMutableSet()
        snapshot.tasks.forEach { t ->
            if (CloudSyncTombstones.taskKey(t.title, t.createdAt) in mergedTombstones) {
                return@forEach
            }
            if (existingTasks.add(t.title to t.createdAt)) {
                val catId = t.categoryName?.trim()?.lowercase()?.let { categoryIdByLowerName[it] }
                val newTaskId = productivityDao.insertTask(
                    TaskEntity(
                        title = t.title,
                        priority = enumOrDefault(t.priority, TaskPriority.MEDIUM),
                        dueEpochDay = t.dueEpochDay,
                        isCompleted = t.isCompleted,
                        completedAt = t.completedAt,
                        createdAt = t.createdAt,
                        categoryId = catId,
                        dueMinuteOfDay = t.dueMinuteOfDay,
                        isFlagged = t.isFlagged,
                        flagColorHex = t.flagColorHex,
                        reminderAtMillis = t.reminderAtMillis,
                        reminderOffsetMinutes = t.reminderOffsetMinutes,
                        notes = t.notes
                    )
                )
                t.subtasks.sortedBy { it.position }.forEachIndexed { idx, st ->
                    productivityDao.insertTaskSubTask(
                        TaskSubTaskEntity(
                            taskId = newTaskId,
                            title = st.title,
                            position = idx,
                            isCompleted = st.isCompleted,
                            createdAt = st.createdAt
                        )
                    )
                }
            }
        }

        // 21. Goals & Subtasks
        val existingGoals = productivityDao.getAllGoalsOnce()
            .map { it.title to it.createdAt }
            .toMutableSet()
        snapshot.goals.forEach { g ->
            if (existingGoals.add(g.title to g.createdAt)) {
                val newGoalId = productivityDao.insertGoal(
                    GoalEntity(
                        title = g.title,
                        category = enumOrDefault(g.category, GoalCategory.PERSONAL),
                        targetEpochDay = g.targetEpochDay,
                        notes = g.notes,
                        createdAt = g.createdAt
                    )
                )
                g.subtasks.forEach { gs ->
                    productivityDao.insertGoalSubTask(
                        GoalSubTaskEntity(
                            goalId = newGoalId,
                            title = gs.title,
                            isCompleted = gs.isCompleted,
                            createdAt = gs.createdAt
                        )
                    )
                }
            }
        }

        // 22. Focus Sessions, Quick Notes, AI Messages
        val existingFocus = productivityDao.getAllFocusSessionsOnce()
            .map { Triple(it.completedAt, it.durationMinutes, it.label) }
            .toMutableSet()
        snapshot.focusSessions.forEach { fs ->
            if (existingFocus.add(Triple(fs.completedAt, fs.durationMinutes, fs.label))) {
                productivityDao.insertFocusSession(
                    FocusSessionEntity(
                        dateEpochDay = fs.dateEpochDay,
                        label = fs.label,
                        durationMinutes = fs.durationMinutes,
                        completedAt = fs.completedAt
                    )
                )
            }
        }

        val existingNotes = productivityDao.getAllQuickNotesOnce()
            .map { it.createdAt to it.content }
            .toMutableSet()
        snapshot.quickNotes.forEach { qn ->
            if (existingNotes.add(qn.createdAt to qn.content)) {
                productivityDao.insertQuickNote(
                    QuickNoteEntity(
                        content = qn.content,
                        isPinned = qn.isPinned,
                        createdAt = qn.createdAt
                    )
                )
            }
        }

        val existingAiMsgsMap = aiDao.getAllMessagesOnce()
            .associateBy { Triple(it.createdAt, it.role, it.content) }
            .toMutableMap()
        val existingPayloadMap = payloadStore.getAll()
        snapshot.aiMessages.forEach { am ->
            val key = Triple(am.createdAt, am.role, am.content)
            val existingMsg = existingAiMsgsMap[key]
            val targetId = if (existingMsg == null) {
                val insertedId = aiDao.insertMessage(
                    AiMessageEntity(
                        role = am.role,
                        content = am.content,
                        sourceLabel = am.sourceLabel,
                        createdAt = am.createdAt
                    )
                )
                existingAiMsgsMap[key] = AiMessageEntity(
                    id = insertedId,
                    role = am.role,
                    content = am.content,
                    sourceLabel = am.sourceLabel,
                    createdAt = am.createdAt
                )
                insertedId
            } else {
                existingMsg.id
            }
            am.aiPayload?.let { incomingPayload ->
                val prev = existingPayloadMap[targetId]
                val mergedStored = StoredAiMessageRichData(
                    citations = incomingPayload.citations.map { cit ->
                        AstraAiCitation(
                            title = cit.title,
                            url = cit.url,
                            domain = cit.domain
                        )
                    }.ifEmpty { prev?.citations.orEmpty() },
                    uiBlocksJson = incomingPayload.uiBlocksJson.ifEmpty { prev?.uiBlocksJson.orEmpty() },
                    appActionsJson = incomingPayload.appActionsJson.ifEmpty { prev?.appActionsJson.orEmpty() },
                    appliedActionIndices = incomingPayload.appliedActionIndices + (prev?.appliedActionIndices ?: emptySet()),
                    dismissedActionIndices = incomingPayload.dismissedActionIndices + (prev?.dismissedActionIndices ?: emptySet())
                )
                payloadStore.saveStoredPayload(targetId, mergedStored)
            }
        }
    }

    deletedTaskIdsForNotificationCancel.forEach { taskId ->
        runCatching { TaskReminderScheduler.cancelForTask(context, taskId) }
    }

    // Restore per-user preferences outside DB transaction
    snapshot.preferences?.let { prefs ->
        val aiPrefs = AiPreferences(context, sanitizedUserId)
        val reminderPrefs = prefs.reminderPreferences
        aiPrefs.setWeightUnit(enumOrDefault(prefs.preferredWeightUnit, WeightUnit.KG))
        aiPrefs.setHeightUnit(enumOrDefault(prefs.preferredHeightUnit, HeightUnit.CM))
        aiPrefs.setWaterTargetOverrideMl(prefs.waterTargetOverrideMl)
        aiPrefs.setWeeklyWorkoutTargetDays(prefs.weeklyWorkoutTargetDays)
        aiPrefs.setCalorieTargetOverride(prefs.calorieTargetOverride)
        aiPrefs.setProteinTargetOverride(prefs.proteinTargetOverride)
        aiPrefs.setCarbsTargetOverride(prefs.carbsTargetOverride)
        aiPrefs.setFatTargetOverride(prefs.fatTargetOverride)
        aiPrefs.setMealRemindersEnabled(reminderPrefs?.mealRemindersEnabled ?: prefs.mealRemindersEnabled)
        aiPrefs.setWorkoutRemindersEnabled(reminderPrefs?.workoutRemindersEnabled ?: prefs.workoutRemindersEnabled)
        aiPrefs.setTaskSortOption(enumOrDefault(prefs.taskSortOption, TaskSortOption.DUE_DATE))
        aiPrefs.setShowTaskSubtasks(prefs.showTaskSubtasks)
        aiPrefs.setMiniPlayerEnabled(prefs.musicPreferences?.miniPlayerEnabled ?: prefs.miniPlayerEnabled)
        aiPrefs.setPreferredMusicPackage(prefs.preferredMusicPackage)
        aiPrefs.setRememberMusicProvider(prefs.musicPreferences?.rememberMusicProvider ?: prefs.rememberMusicProvider)

        prefs.electricPreferences?.let { ep ->
            val currentElectric = ElectricPreferences.loadForUser(context, sanitizedUserId)
            ElectricPreferences.applyCloudConfig(
                context = context,
                userId = sanitizedUserId,
                updated = currentElectric.copy(
                    masterEnabled = ep.masterEnabled,
                    hapticsEnabled = ep.hapticsEnabled,
                    hapticIntensity = enumOrDefault(ep.hapticIntensity, HapticStrength.MEDIUM),
                    sparkParticlesEnabled = ep.sparkParticlesEnabled,
                    glowAndSpringPhysicsEnabled = ep.glowAndSpringPhysicsEnabled,
                    prCelebrationEffectsEnabled = ep.prCelebrationEffectsEnabled
                )
            )
        }

        prefs.musicPreferences?.preferredProvider?.let { rawProvider ->
            val provider = MusicProvider.entries.firstOrNull { it.name.equals(rawProvider, ignoreCase = true) }
            if (provider != null) {
                MusicPreferences.applyCloudProvider(context, sanitizedUserId, provider)
            }
        }
        aiPrefs.setRememberMusicProvider(prefs.musicPreferences?.rememberMusicProvider ?: prefs.rememberMusicProvider)

        prefs.recoveryProtocolState?.let { rp ->
            RecoveryProtocolStore.applyCloudState(
                context = context,
                userId = sanitizedUserId,
                cloudState = RecoveryProtocolState(
                    routineOverrideByDate = rp.routineOverrideByDate,
                    manualCheckoffs = rp.manualCheckoffs,
                    resolvedMisses = rp.resolvedMisses
                )
            )
        }

        prefs.aiCoachConfig?.let { ac ->
            AstraAiServerConfig.applyCloudSettings(
                context = context,
                userId = sanitizedUserId,
                useSelfHostedAi = ac.useSelfHostedAi,
                serverBaseUrl = ac.serverBaseUrl
            )
        }

        val scopedAstra = UserSessionManager.scopedPrefs(context, "astra_prefs", sanitizedUserId)
        scopedAstra.edit()
            .putString("theme_mode", prefs.themeMode)
            .apply {
                if (prefs.selectedTheme.isNullOrBlank()) remove("custom_theme_id")
                else putString("custom_theme_id", prefs.selectedTheme)
            }
            .apply()

        val shouldMarkSetupComplete = prefs.profileSetupCompleted || snapshot.profile != null
        UserSessionManager.setProfileSetupCompleted(context, sanitizedUserId, shouldMarkSetupComplete)
        if (shouldMarkSetupComplete) {
            UserSessionManager.markOnboardingCompleted(context, sanitizedUserId)
        }

        if (PermissionHelper.isNotificationGranted(context)) {
            val hydrationEnabled = reminderPrefs?.hydrationRemindersEnabled
                ?: snapshot.profile?.hydrationRemindersEnabled
                ?: false
            val mealEnabled = reminderPrefs?.mealRemindersEnabled ?: prefs.mealRemindersEnabled
            val workoutEnabled = reminderPrefs?.workoutRemindersEnabled ?: prefs.workoutRemindersEnabled
            val windDownEnabled = reminderPrefs?.windDownRemindersEnabled
                ?: snapshot.profile?.windDownRemindersEnabled
                ?: false
            val windDownHour = reminderPrefs?.windDownHour ?: snapshot.profile?.windDownHour ?: 22
            val windDownMinute = reminderPrefs?.windDownMinute ?: snapshot.profile?.windDownMinute ?: 0

            runCatching {
                if (hydrationEnabled) HydrationReminderWorker.schedule(context)
                else HydrationReminderWorker.cancel(context)
            }
            runCatching {
                if (mealEnabled) MealReminderWorker.schedule(context)
                else MealReminderWorker.cancel(context)
            }
            runCatching {
                if (workoutEnabled) WorkoutReminderWorker.scheduleDaily(context, hour = 18, minute = 0)
                else WorkoutReminderWorker.cancel(context)
            }
            runCatching {
                if (windDownEnabled) WindDownReminderWorker.scheduleDaily(context, windDownHour, windDownMinute)
                else WindDownReminderWorker.cancel(context)
            }
        }
    } ?: run {
        if (snapshot.profile != null) {
            UserSessionManager.setProfileSetupCompleted(context, sanitizedUserId, true)
            UserSessionManager.markOnboardingCompleted(context, sanitizedUserId)
        }
    }

    if (PermissionHelper.isNotificationGranted(context)) {
        runCatching {
            TaskReminderScheduler.cancelAllAndReschedulePending(context, database)
        }
    }
}

private fun sessionSignature(startedAt: Long, title: String, dateEpochDay: Long): String =
    "$startedAt|${title.trim().lowercase()}|$dateEpochDay"

private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
    if (raw.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: default
}
