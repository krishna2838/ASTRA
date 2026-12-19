package com.astra.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed interface CloudSyncStatus {
    data object Idle : CloudSyncStatus
    data object Syncing : CloudSyncStatus
    data class Synced(val timestampMillis: Long) : CloudSyncStatus
    data class Error(val message: String) : CloudSyncStatus
}

@Serializable
data class UserCloudVaultRow(
    @SerialName("user_id") val userId: String,
    @SerialName("schema_version") val schemaVersion: Int = 1,
    val snapshot: AstraCloudSnapshot,
    @SerialName("last_device_id") val lastDeviceId: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
data class UserCloudVaultMetaRow(
    @SerialName("user_id") val userId: String = "",
    @SerialName("last_device_id") val lastDeviceId: String = "",
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
data class AstraCloudSnapshot(
    val schemaVersion: Int = 1,
    val exportedAtMillis: Long = 0L,
    val deviceId: String = "",
    val preferences: CloudUserPreferences? = null,
    val profile: CloudUserProfile? = null,
    val weightLogs: List<CloudWeightLog> = emptyList(),
    val customFoods: List<CloudFoodItem> = emptyList(),
    val foodLogs: List<CloudFoodLog> = emptyList(),
    val savedMeals: List<CloudSavedMeal> = emptyList(),
    val authoredRecipes: List<CloudAuthoredRecipe> = emptyList(),
    val exerciseEnergyLogs: List<CloudExerciseEnergy> = emptyList(),
    val nutritionGoalHistory: List<CloudNutritionGoalHistory> = emptyList(),
    val stepsLogs: List<CloudStepsLog> = emptyList(),
    val waterLogs: List<CloudWaterLog> = emptyList(),
    val customExercises: List<CloudExercise> = emptyList(),
    val routines: List<CloudWorkoutPlan> = emptyList(),
    val workoutSessions: List<CloudWorkoutSession> = emptyList(),
    val workoutSets: List<CloudWorkoutSet> = emptyList(),
    val personalRecords: List<CloudPersonalRecord> = emptyList(),
    val moodLogs: List<CloudMoodLog> = emptyList(),
    val journalEntries: List<CloudJournalEntry> = emptyList(),
    val sleepLogs: List<CloudSleepLog> = emptyList(),
    val habits: List<CloudHabit> = emptyList(),
    val habitLogs: List<CloudHabitLog> = emptyList(),
    val taskCategories: List<CloudTaskCategory> = emptyList(),
    val tasks: List<CloudTask> = emptyList(),
    val goals: List<CloudGoal> = emptyList(),
    val focusSessions: List<CloudFocusSession> = emptyList(),
    val quickNotes: List<CloudQuickNote> = emptyList(),
    val aiMessages: List<CloudAiMessage> = emptyList(),
    val deletedRecordKeys: Map<String, Long> = emptyMap()
) {
    fun hasMeaningfulData(): Boolean {
        return profile != null ||
            weightLogs.isNotEmpty() ||
            customFoods.isNotEmpty() ||
            foodLogs.isNotEmpty() ||
            savedMeals.isNotEmpty() ||
            authoredRecipes.isNotEmpty() ||
            exerciseEnergyLogs.isNotEmpty() ||
            nutritionGoalHistory.isNotEmpty() ||
            stepsLogs.isNotEmpty() ||
            waterLogs.isNotEmpty() ||
            customExercises.isNotEmpty() ||
            routines.isNotEmpty() ||
            workoutSessions.isNotEmpty() ||
            workoutSets.isNotEmpty() ||
            personalRecords.isNotEmpty() ||
            moodLogs.isNotEmpty() ||
            journalEntries.isNotEmpty() ||
            sleepLogs.isNotEmpty() ||
            habits.isNotEmpty() ||
            habitLogs.isNotEmpty() ||
            taskCategories.any { !it.isSystemSeed } ||
            tasks.isNotEmpty() ||
            goals.isNotEmpty() ||
            focusSessions.isNotEmpty() ||
            quickNotes.isNotEmpty() ||
            aiMessages.isNotEmpty() ||
            deletedRecordKeys.isNotEmpty()
    }
}

@Serializable
data class CloudElectricPreferences(
    val masterEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val hapticIntensity: String = "MEDIUM",
    val sparkParticlesEnabled: Boolean = true,
    val glowAndSpringPhysicsEnabled: Boolean = true,
    val prCelebrationEffectsEnabled: Boolean = true
)

@Serializable
data class CloudMusicPreferences(
    val preferredProvider: String? = null,
    val miniPlayerEnabled: Boolean = true,
    val rememberMusicProvider: Boolean = false
)

@Serializable
data class CloudReminderPreferences(
    val hydrationRemindersEnabled: Boolean = false,
    val mealRemindersEnabled: Boolean = false,
    val workoutRemindersEnabled: Boolean = false,
    val windDownRemindersEnabled: Boolean = false,
    val windDownHour: Int = 22,
    val windDownMinute: Int = 0
)

@Serializable
data class CloudAiCoachConfig(
    val useSelfHostedAi: Boolean = true,
    val serverBaseUrl: String = ""
)

@Serializable
data class CloudRecoveryProtocolState(
    val routineOverrideByDate: Map<Long, String> = emptyMap(),
    val manualCheckoffs: Map<String, Boolean> = emptyMap(),
    val resolvedMisses: Map<String, String> = emptyMap()
)

@Serializable
data class CloudUserPreferences(
    val preferredWeightUnit: String = "KG",
    val preferredHeightUnit: String = "CM",
    val selectedTheme: String? = null,
    val themeMode: String = "LIGHT",
    val profileSetupCompleted: Boolean = false,
    val waterTargetOverrideMl: Int? = null,
    val weeklyWorkoutTargetDays: Int = 4,
    val calorieTargetOverride: Int? = null,
    val proteinTargetOverride: Int? = null,
    val carbsTargetOverride: Int? = null,
    val fatTargetOverride: Int? = null,
    val mealRemindersEnabled: Boolean = false,
    val workoutRemindersEnabled: Boolean = false,
    val taskSortOption: String = "DUE_DATE",
    val showTaskSubtasks: Boolean = true,
    val miniPlayerEnabled: Boolean = true,
    val preferredMusicPackage: String? = null,
    val rememberMusicProvider: Boolean = false,
    val electricPreferences: CloudElectricPreferences? = null,
    val musicPreferences: CloudMusicPreferences? = null,
    val reminderPreferences: CloudReminderPreferences? = null,
    val aiCoachConfig: CloudAiCoachConfig? = null,
    val recoveryProtocolState: CloudRecoveryProtocolState? = null
)

@Serializable
data class CloudUserProfile(
    val name: String = "",
    val age: Int = 24,
    val gender: String = "MALE",
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 70.0,
    val targetWeightKg: Double = 70.0,
    val bodyFatPercent: Double? = null,
    val activityLevel: String = "MODERATE",
    val goal: String = "MAINTAIN",
    val themeMode: String = "LIGHT",
    val hydrationRemindersEnabled: Boolean = false,
    val sleepTargetHours: Double = 8.0,
    val windDownRemindersEnabled: Boolean = false,
    val windDownHour: Int = 22,
    val windDownMinute: Int = 0,
    val updatedAt: Long = 0L
)

@Serializable
data class CloudWeightLog(
    val dateEpochDay: Long = 0L,
    val weightKg: Double = 0.0,
    val note: String = "",
    val photoPath: String = "",
    val loggedAt: Long = 0L
)

@Serializable
data class CloudFoodItem(
    val name: String = "",
    val category: String = "",
    val servingLabel: String = "1 serving",
    val servingGrams: Int = 100,
    val calories: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0,
    val isIndianFood: Boolean = false,
    val isCustomRecipe: Boolean = false,
    val ingredientsNote: String = "",
    val barcode: String = "",
    val source: String = "CUSTOM",
    val imageUrl: String = "",
    val saturatedFatG: Double? = null,
    val polyFatG: Double? = null,
    val monoFatG: Double? = null,
    val transFatG: Double? = null,
    val cholesterolMg: Double? = null,
    val isCustomFood: Boolean = false,
    val isVerified: Boolean = false,
    val nutrientPresenceFlags: String = ""
)

@Serializable
data class CloudFoodLog(
    val dateEpochDay: Long = 0L,
    val mealType: String = "SNACK",
    val foodName: String = "",
    val servingLabel: String = "1 serving",
    val servings: Double = 1.0,
    val calories: Int = 0,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Int = 0,
    val imageUrl: String = "",
    val loggedAt: Long = 0L,
    val saturatedFatG: Double? = null,
    val polyFatG: Double? = null,
    val monoFatG: Double? = null,
    val transFatG: Double? = null,
    val cholesterolMg: Double? = null,
    val nutrientPresenceFlags: String = "",
    val sourceTag: String = ""
)

@Serializable
data class CloudSavedMeal(
    val name: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val items: List<CloudSavedMealItem> = emptyList()
)

@Serializable
data class CloudSavedMealItem(
    val position: Int = 0,
    val foodName: String = "",
    val servingLabel: String = "1 serving",
    val servings: Double = 1.0,
    val baseCalories: Int = 0,
    val baseProteinG: Double = 0.0,
    val baseCarbsG: Double = 0.0,
    val baseFatG: Double = 0.0,
    val baseFiberG: Double = 0.0,
    val baseSugarG: Double = 0.0,
    val baseSodiumMg: Int = 0,
    val baseSaturatedFatG: Double? = null,
    val basePolyFatG: Double? = null,
    val baseMonoFatG: Double? = null,
    val baseTransFatG: Double? = null,
    val baseCholesterolMg: Double? = null,
    val nutrientPresenceFlags: String = "",
    val imageUrl: String = ""
)

@Serializable
data class CloudAuthoredRecipe(
    val name: String = "",
    val catalogFoodName: String? = null,
    val yieldServings: Double = 1.0,
    val servingLabel: String = "1 serving",
    val notes: String = "",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val ingredients: List<CloudRecipeIngredient> = emptyList()
)

@Serializable
data class CloudRecipeIngredient(
    val position: Int = 0,
    val ingredientName: String = "",
    val servingLabel: String = "1 serving",
    val servings: Double = 1.0,
    val baseCalories: Int = 0,
    val baseProteinG: Double = 0.0,
    val baseCarbsG: Double = 0.0,
    val baseFatG: Double = 0.0,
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

@Serializable
data class CloudExerciseEnergy(
    val dateEpochDay: Long = 0L,
    val title: String = "",
    val caloriesBurned: Int = 0,
    val durationMinutes: Int = 30,
    val sourceSessionStartedAt: Long? = null,
    val originKey: String? = null,
    val createdAt: Long = 0L
)

@Serializable
data class CloudNutritionGoalHistory(
    val effectiveEpochDay: Long = 0L,
    val calorieTarget: Int = 2000,
    val proteinTargetG: Int = 150,
    val carbsTargetG: Int = 200,
    val fatTargetG: Int = 65,
    val proteinPct: Int = 25,
    val carbsPct: Int = 45,
    val fatPct: Int = 30,
    val fiberTargetG: Double? = null,
    val sugarTargetG: Double? = null,
    val sodiumTargetMg: Int? = null,
    val saturatedFatTargetG: Double? = null,
    val cholesterolTargetMg: Double? = null,
    val isEstimate: Int = 0,
    val updatedAt: Long = 0L
)

@Serializable
data class CloudStepsLog(
    val dateEpochDay: Long = 0L,
    val steps: Int = 0,
    val source: String = "MANUAL",
    val updatedAt: Long = 0L
)

@Serializable
data class CloudWaterLog(
    val dateEpochDay: Long = 0L,
    val amountMl: Int = 0,
    val label: String = "Water",
    val loggedAt: Long = 0L
)

@Serializable
data class CloudExercise(
    val name: String = "",
    val muscleGroup: String = "CHEST",
    val equipment: String = "",
    val formCue: String = "",
    val isBodyweight: Boolean = false,
    val gifUrl: String = "",
    val videoUrl: String = "",
    val instructions: String = ""
)

@Serializable
data class CloudWorkoutPlan(
    val id: Long = 0L,
    val name: String = "",
    val subtitle: String = "",
    val exerciseNamesCsv: String = "",
    val isHomeFriendly: Boolean = false,
    val scheduleDaysCsv: String = "",
    val exercises: List<CloudRoutineExercise> = emptyList()
)

@Serializable
data class CloudRoutineExercise(
    val nameSnapshot: String = "",
    val position: Int = 0,
    val restSeconds: Int? = 90,
    val note: String = "",
    val repMode: String = "FIXED",
    val sets: List<CloudRoutineSet> = emptyList()
)

@Serializable
data class CloudRoutineSet(
    val position: Int = 0,
    val kg: Double? = null,
    val repsMin: Int? = null,
    val repsMax: Int? = null
)

@Serializable
data class CloudWorkoutSession(
    val id: Long = 0L,
    val dateEpochDay: Long = 0L,
    val title: String = "",
    val startedAt: Long = 0L,
    val completedAt: Long? = null,
    val notes: String = "",
    val sourcePlanName: String? = null,
    val ownerUserId: String = "",
    val gymName: String? = null,
    val photoRemoteUrl: String? = null,
    val photoSyncStatus: String = "NONE",
    val exercises: List<CloudSessionExercise> = emptyList()
)

@Serializable
data class CloudSessionExercise(
    val nameSnapshot: String = "",
    val muscleGroup: String = "CHEST",
    val equipmentSnapshot: String = "",
    val isBodyweight: Boolean = false,
    val position: Int = 0,
    val restSeconds: Int? = 90,
    val note: String = "",
    val repMode: String = "FIXED",
    val sets: List<CloudSessionSet> = emptyList()
)

@Serializable
data class CloudSessionSet(
    val id: Long = 0L,
    val position: Int = 0,
    val targetKg: Double? = null,
    val targetRepsMin: Int? = null,
    val targetRepsMax: Int? = null,
    val draftKgText: String = "",
    val draftRepsText: String = "",
    val isCompleted: Boolean = false
)

@Serializable
data class CloudWorkoutSet(
    val sourceSessionId: Long = 0L,
    val sourceSessionStartedAt: Long = 0L,
    val sourceSessionTitle: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = "CHEST",
    val setNumber: Int = 1,
    val reps: Int = 0,
    val weightKg: Double = 0.0,
    val rpe: Double = 8.0,
    val isPersonalRecord: Boolean = false,
    val prDetail: String = "",
    val loggedAt: Long = 0L,
    val sourceSessionSetId: Long? = null
)

@Serializable
data class CloudPersonalRecord(
    val exerciseName: String = "",
    val sourceSessionId: Long = 0L,
    val sourceSessionStartedAt: Long = 0L,
    val sourceSessionTitle: String = "",
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val estimatedOneRmKg: Double = 0.0,
    val volumeKg: Double = 0.0,
    val prDetail: String = "",
    val achievedAt: Long = 0L,
    val sourceSessionSetId: Long? = null
)

@Serializable
data class CloudMoodLog(
    val dateEpochDay: Long = 0L,
    val moodScore: Int = 3,
    val stressLevel: Int = 3,
    val energyLevel: Int = 3,
    val note: String = "",
    val loggedAt: Long = 0L
)

@Serializable
data class CloudJournalEntry(
    val dateEpochDay: Long = 0L,
    val entryType: String = "JOURNAL",
    val prompt: String = "",
    val content: String = "",
    val createdAt: Long = 0L
)

@Serializable
data class CloudSleepLog(
    val dateEpochDay: Long = 0L,
    val durationHours: Double = 7.5,
    val qualityRating: Int = 3,
    val bedtimeLabel: String = "11:00 PM",
    val wakeTimeLabel: String = "07:00 AM",
    val factorsCsv: String = "",
    val note: String = "",
    val loggedAt: Long = 0L,
    val dateKey: String = "",
    val bedtimeMillis: Long? = null,
    val wakeTimeMillis: Long? = null
)

@Serializable
data class CloudHabit(
    val id: Long = 0L,
    val title: String = "",
    val routineTime: String = "ANYTIME",
    val stackAnchor: String = "",
    val createdAt: Long = 0L
)

@Serializable
data class CloudHabitLog(
    val habitId: Long = 0L,
    val habitTitle: String = "",
    val dateEpochDay: Long = 0L,
    val completedAt: Long = 0L,
    val dateKey: String = "",
    val completed: Boolean = true
)

@Serializable
data class CloudTaskCategory(
    val id: Long = 0L,
    val name: String = "",
    val colorHex: String = "#006AB9",
    val position: Int = 0,
    val isSystemSeed: Boolean = false
)

@Serializable
data class CloudTask(
    val id: Long = 0L,
    val title: String = "",
    val priority: String = "MEDIUM",
    val dueEpochDay: Long? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = 0L,
    val categoryName: String? = null,
    val dueMinuteOfDay: Int? = null,
    val isFlagged: Boolean = false,
    val flagColorHex: String = "",
    val reminderAtMillis: Long? = null,
    val reminderOffsetMinutes: Int? = null,
    val notes: String = "",
    val subtasks: List<CloudTaskSubTask> = emptyList()
)

@Serializable
data class CloudTaskSubTask(
    val title: String = "",
    val position: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = 0L
)

@Serializable
data class CloudGoal(
    val title: String = "",
    val category: String = "PERSONAL",
    val targetEpochDay: Long? = null,
    val notes: String = "",
    val createdAt: Long = 0L,
    val subtasks: List<CloudGoalSubTask> = emptyList()
)

@Serializable
data class CloudGoalSubTask(
    val title: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = 0L
)

@Serializable
data class CloudFocusSession(
    val dateEpochDay: Long = 0L,
    val label: String = "",
    val durationMinutes: Int = 25,
    val completedAt: Long = 0L
)

@Serializable
data class CloudQuickNote(
    val content: String = "",
    val isPinned: Boolean = false,
    val createdAt: Long = 0L
)

@Serializable
data class CloudAiCitation(
    val title: String = "",
    val url: String = "",
    val domain: String = ""
)

@Serializable
data class CloudAiMessagePayload(
    val citations: List<CloudAiCitation> = emptyList(),
    val uiBlocksJson: List<String> = emptyList(),
    val appActionsJson: List<String> = emptyList(),
    val appliedActionIndices: Set<Int> = emptySet(),
    val dismissedActionIndices: Set<Int> = emptySet()
)

@Serializable
data class CloudAiMessage(
    val role: String = "user",
    val content: String = "",
    val sourceLabel: String = "",
    val createdAt: Long = 0L,
    val aiPayload: CloudAiMessagePayload? = null
)

object CloudSyncTombstones {
    const val MAX_AGE_MILLIS: Long = 30L * 24L * 3_600_000L

    fun workoutKey(startedAt: Long, title: String, dateEpochDay: Long): String =
        "workout:$startedAt|${title.trim().lowercase()}|$dateEpochDay"

    fun taskKey(title: String, createdAt: Long): String =
        "task:${title.trim().lowercase()}|$createdAt"

    fun foodKey(
        dateEpochDay: Long,
        mealType: String,
        foodName: String,
        loggedAt: Long,
        calories: Int
    ): String = "food:$dateEpochDay|${mealType.trim().uppercase()}|${foodName.trim().lowercase()}|$loggedAt|$calories"

    fun habitKey(title: String, routineTime: String, createdAt: Long): String =
        "habit:${title.trim().lowercase()}|${routineTime.trim().uppercase()}|$createdAt"

    fun routineKey(name: String): String =
        "routine:${name.trim().lowercase()}"

    fun weightKey(dateEpochDay: Long, loggedAt: Long, weightKg: Double): String =
        "weight:$dateEpochDay|$loggedAt|$weightKg"

    fun prune(
        tombstones: Map<String, Long>,
        nowMillis: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = MAX_AGE_MILLIS
    ): Map<String, Long> {
        if (tombstones.isEmpty()) return emptyMap()
        return tombstones.filterValues { deletedAt ->
            deletedAt > 0L && (nowMillis - deletedAt) <= maxAgeMillis
        }
    }

    fun merge(
        local: Map<String, Long>,
        cloud: Map<String, Long>,
        nowMillis: Long = System.currentTimeMillis(),
        maxAgeMillis: Long = MAX_AGE_MILLIS
    ): Map<String, Long> {
        if (local.isEmpty() && cloud.isEmpty()) return emptyMap()
        val combined = LinkedHashMap<String, Long>(local.size + cloud.size)
        local.forEach { (k, ts) ->
            combined[k] = maxOf(combined[k] ?: 0L, ts)
        }
        cloud.forEach { (k, ts) ->
            combined[k] = maxOf(combined[k] ?: 0L, ts)
        }
        return prune(combined, nowMillis, maxAgeMillis)
    }
}

/**
 * Pure deterministic snapshot merge engine used by cross-device tests and mirror verification.
 * Respects deletion tombstones across all modules and guarantees empty/0-duration sleep records
 * never overwrite valid auto-detected or logged sleep nights.
 */
internal fun mergeCloudSnapshots(
    local: AstraCloudSnapshot,
    cloud: AstraCloudSnapshot,
    nowMillis: Long = System.currentTimeMillis()
): AstraCloudSnapshot {
    val tombstones = CloudSyncTombstones.merge(
        local = local.deletedRecordKeys,
        cloud = cloud.deletedRecordKeys,
        nowMillis = nowMillis
    )

    val mergedProfile = listOfNotNull(local.profile, cloud.profile)
        .maxByOrNull { it.updatedAt }

    val mergedPrefs = when {
        local.preferences != null && cloud.preferences != null -> {
            val cloudNewer = cloud.exportedAtMillis >= local.exportedAtMillis
            val primary = if (cloudNewer) cloud.preferences else local.preferences
            val secondary = if (cloudNewer) local.preferences else cloud.preferences
            primary.copy(
                selectedTheme = primary.selectedTheme ?: secondary.selectedTheme,
                waterTargetOverrideMl = primary.waterTargetOverrideMl ?: secondary.waterTargetOverrideMl,
                calorieTargetOverride = primary.calorieTargetOverride ?: secondary.calorieTargetOverride,
                proteinTargetOverride = primary.proteinTargetOverride ?: secondary.proteinTargetOverride,
                carbsTargetOverride = primary.carbsTargetOverride ?: secondary.carbsTargetOverride,
                fatTargetOverride = primary.fatTargetOverride ?: secondary.fatTargetOverride,
                preferredMusicPackage = primary.preferredMusicPackage ?: secondary.preferredMusicPackage,
                electricPreferences = primary.electricPreferences ?: secondary.electricPreferences,
                musicPreferences = primary.musicPreferences ?: secondary.musicPreferences,
                reminderPreferences = primary.reminderPreferences ?: secondary.reminderPreferences,
                aiCoachConfig = when {
                    primary.aiCoachConfig != null && primary.aiCoachConfig.serverBaseUrl.isNotBlank() -> primary.aiCoachConfig
                    secondary.aiCoachConfig != null && secondary.aiCoachConfig.serverBaseUrl.isNotBlank() -> secondary.aiCoachConfig
                    else -> primary.aiCoachConfig ?: secondary.aiCoachConfig
                },
                profileSetupCompleted = primary.profileSetupCompleted || secondary.profileSetupCompleted,
                recoveryProtocolState = mergeRecoveryProtocolStates(
                    primary = primary.recoveryProtocolState,
                    secondary = secondary.recoveryProtocolState
                )
            )
        }
        else -> cloud.preferences ?: local.preferences
    }

    val mergedWeights = (local.weightLogs + cloud.weightLogs)
        .filterNot { w ->
            CloudSyncTombstones.weightKey(w.dateEpochDay, w.loggedAt, w.weightKg) in tombstones
        }
        .distinctBy { Triple(it.dateEpochDay, it.loggedAt, it.weightKg) }

    val mergedCustomFoods = (local.customFoods + cloud.customFoods)
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.trim().lowercase() }

    val mergedFoodLogs = (local.foodLogs + cloud.foodLogs)
        .filterNot { fl ->
            CloudSyncTombstones.foodKey(fl.dateEpochDay, fl.mealType, fl.foodName, fl.loggedAt, fl.calories) in tombstones
        }
        .distinctBy {
            CloudSyncTombstones.foodKey(it.dateEpochDay, it.mealType, it.foodName, it.loggedAt, it.calories)
        }

    val mergedSavedMeals = (local.savedMeals + cloud.savedMeals)
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.trim().lowercase() }

    val mergedRecipes = (local.authoredRecipes + cloud.authoredRecipes)
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.trim().lowercase() }

    val mergedNutritionGoals = (local.nutritionGoalHistory + cloud.nutritionGoalHistory)
        .groupBy { it.effectiveEpochDay }
        .values
        .mapNotNull { group -> group.maxByOrNull { it.updatedAt } }

    val mergedSteps = (local.stepsLogs + cloud.stepsLogs)
        .groupBy { it.dateEpochDay }
        .values
        .mapNotNull { group -> group.maxByOrNull { it.updatedAt } }

    val mergedWaters = (local.waterLogs + cloud.waterLogs)
        .distinctBy { Triple(it.dateEpochDay, it.loggedAt, it.amountMl) }

    val mergedCustomExercises = (local.customExercises + cloud.customExercises)
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.trim().lowercase() }

    val mergedRoutines = (local.routines + cloud.routines)
        .filter { it.name.isNotBlank() && CloudSyncTombstones.routineKey(it.name) !in tombstones }
        .distinctBy { it.name.trim().lowercase() }

    val activeWorkoutKeys = (local.workoutSessions + cloud.workoutSessions)
        .filterNot { s ->
            CloudSyncTombstones.workoutKey(s.startedAt, s.title, s.dateEpochDay) in tombstones
        }
        .groupBy { CloudSyncTombstones.workoutKey(it.startedAt, it.title, it.dateEpochDay) }

    val mergedWorkouts = activeWorkoutKeys.values.map { duplicates ->
        val first = duplicates.first()
        val withCompleted = duplicates.firstOrNull { it.completedAt != null } ?: first
        val withRemotePhoto = duplicates.firstOrNull { !it.photoRemoteUrl.isNullOrBlank() } ?: first
        val withNotes = duplicates.firstOrNull { it.notes.isNotBlank() } ?: first
        val withGym = duplicates.firstOrNull { !it.gymName.isNullOrBlank() } ?: first
        withCompleted.copy(
            notes = withNotes.notes,
            gymName = withGym.gymName,
            photoRemoteUrl = withRemotePhoto.photoRemoteUrl,
            photoSyncStatus = if (!withRemotePhoto.photoRemoteUrl.isNullOrBlank()) "UPLOADED" else withCompleted.photoSyncStatus
        )
    }

    val liveWorkoutStartedAt = mergedWorkouts.map { it.startedAt }.toSet()
    val mergedSets = (local.workoutSets + cloud.workoutSets)
        .filter { ws -> ws.sourceSessionStartedAt in liveWorkoutStartedAt || ws.sourceSessionStartedAt == 0L }
        .distinctBy { "${it.sourceSessionStartedAt}|${it.exerciseName.trim().lowercase()}|${it.setNumber}|${it.loggedAt}" }

    val mergedPrs = (local.personalRecords + cloud.personalRecords)
        .filter { pr -> pr.sourceSessionStartedAt in liveWorkoutStartedAt || pr.sourceSessionStartedAt == 0L }
        .distinctBy { "${it.exerciseName.trim().lowercase()}|${it.achievedAt}|${it.weightKg}|${it.reps}" }

    val mergedEnergy = (local.exerciseEnergyLogs + cloud.exerciseEnergyLogs)
        .filter { ee -> ee.sourceSessionStartedAt == null || ee.sourceSessionStartedAt in liveWorkoutStartedAt }
        .distinctBy { it.originKey ?: "${it.dateEpochDay}|${it.title}|${it.createdAt}" }

    val mergedMoods = (local.moodLogs + cloud.moodLogs)
        .distinctBy { it.dateEpochDay to it.loggedAt }

    val mergedJournals = (local.journalEntries + cloud.journalEntries)
        .distinctBy { Triple(it.dateEpochDay, it.createdAt, it.content) }

    // Sleep protection: never overwrite valid sleep (> 0h) with empty/0-hour placeholder entries
    val mergedSleepByKey = LinkedHashMap<String, CloudSleepLog>()
    (local.sleepLogs + cloud.sleepLogs).forEach { candidate ->
        if (candidate.durationHours <= 0.0) return@forEach
        val key = candidate.dateKey.ifBlank { candidate.dateEpochDay.toString() }
        val current = mergedSleepByKey[key]
        if (current == null || current.durationHours <= 0.0 || candidate.loggedAt > current.loggedAt) {
            mergedSleepByKey[key] = candidate
        }
    }

    val mergedHabits = (local.habits + cloud.habits)
        .filterNot { h ->
            CloudSyncTombstones.habitKey(h.title, h.routineTime, h.createdAt) in tombstones
        }
        .distinctBy { "${it.title.trim().lowercase()}|${it.routineTime}" }

    val liveHabitTitles = mergedHabits.map { it.title.trim().lowercase() }.toSet()
    val mergedHabitLogs = (local.habitLogs + cloud.habitLogs)
        .filter { it.habitTitle.trim().lowercase() in liveHabitTitles }
        .distinctBy { "${it.habitTitle.trim().lowercase()}|${it.dateKey}" }

    val mergedCategories = (local.taskCategories + cloud.taskCategories)
        .filter { it.name.isNotBlank() }
        .distinctBy { it.name.trim().lowercase() }

    val mergedTasks = (local.tasks + cloud.tasks)
        .filterNot { t -> CloudSyncTombstones.taskKey(t.title, t.createdAt) in tombstones }
        .groupBy { CloudSyncTombstones.taskKey(it.title, it.createdAt) }
        .values
        .map { variants ->
            val completed = variants.firstOrNull { it.isCompleted }
            completed ?: variants.first()
        }

    val mergedGoals = (local.goals + cloud.goals)
        .distinctBy { it.title to it.createdAt }

    val mergedFocus = (local.focusSessions + cloud.focusSessions)
        .distinctBy { Triple(it.completedAt, it.durationMinutes, it.label) }

    val mergedNotes = (local.quickNotes + cloud.quickNotes)
        .distinctBy { it.createdAt to it.content }

    val mergedAiMessages = (local.aiMessages + cloud.aiMessages)
        .groupBy { Triple(it.createdAt, it.role, it.content) }
        .values
        .map { variants ->
            val base = variants.first()
            val payloads = variants.mapNotNull { it.aiPayload }
            if (payloads.isEmpty()) {
                base
            } else {
                val primaryPayload = payloads.first()
                base.copy(
                    aiPayload = primaryPayload.copy(
                        appliedActionIndices = payloads.flatMap { it.appliedActionIndices }.toSet(),
                        dismissedActionIndices = payloads.flatMap { it.dismissedActionIndices }.toSet()
                    )
                )
            }
        }
        .sortedBy { it.createdAt }

    return AstraCloudSnapshot(
        schemaVersion = maxOf(local.schemaVersion, cloud.schemaVersion),
        exportedAtMillis = maxOf(local.exportedAtMillis, cloud.exportedAtMillis, nowMillis),
        deviceId = local.deviceId.ifBlank { cloud.deviceId },
        preferences = mergedPrefs,
        profile = mergedProfile,
        weightLogs = mergedWeights,
        customFoods = mergedCustomFoods,
        foodLogs = mergedFoodLogs,
        savedMeals = mergedSavedMeals,
        authoredRecipes = mergedRecipes,
        exerciseEnergyLogs = mergedEnergy,
        nutritionGoalHistory = mergedNutritionGoals,
        stepsLogs = mergedSteps,
        waterLogs = mergedWaters,
        customExercises = mergedCustomExercises,
        routines = mergedRoutines,
        workoutSessions = mergedWorkouts,
        workoutSets = mergedSets,
        personalRecords = mergedPrs,
        moodLogs = mergedMoods,
        journalEntries = mergedJournals,
        sleepLogs = mergedSleepByKey.values.toList(),
        habits = mergedHabits,
        habitLogs = mergedHabitLogs,
        taskCategories = mergedCategories,
        tasks = mergedTasks,
        goals = mergedGoals,
        focusSessions = mergedFocus,
        quickNotes = mergedNotes,
        aiMessages = mergedAiMessages,
        deletedRecordKeys = tombstones
    )
}

private fun mergeRecoveryProtocolStates(
    primary: CloudRecoveryProtocolState?,
    secondary: CloudRecoveryProtocolState?
): CloudRecoveryProtocolState? {
    if (primary == null && secondary == null) return null
    val p = primary ?: CloudRecoveryProtocolState()
    val s = secondary ?: CloudRecoveryProtocolState()
    return CloudRecoveryProtocolState(
        routineOverrideByDate = s.routineOverrideByDate + p.routineOverrideByDate,
        manualCheckoffs = s.manualCheckoffs + p.manualCheckoffs,
        resolvedMisses = s.resolvedMisses + p.resolvedMisses
    )
}
