package com.astra.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.astra.app.AstraApplication
import com.astra.app.data.ai.AiMessagePayloadStore
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.ai.AstraAiActionExecutor
import com.astra.app.data.ai.AstraAiClient
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.ai.AstraAiServerSettings
import com.astra.app.data.ai.AstraChatOutcome
import com.astra.app.data.ai.AstraContextSnapshotBuilder
import com.astra.app.data.ai.GeminiApiClient
import com.astra.app.data.ai.GeminiResult
import com.astra.app.data.ai.ParsedMealResult
import com.astra.app.data.ai.PhotoFoodEstimate
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.ai.StoredAiMessageRichData
import com.astra.app.data.local.entity.AiMessageEntity
import com.astra.app.data.local.entity.AuthoredRecipeWithIngredients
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
import com.astra.app.data.local.entity.RoutineWithExercises
import com.astra.app.data.local.entity.SavedMealEntity
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.local.entity.SessionExerciseWithSets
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
import com.astra.app.data.model.CaloriesChartMode
import com.astra.app.data.model.CustomFoodDraft
import com.astra.app.data.model.EffectiveNutritionGoals
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.GamificationCalculations
import com.astra.app.data.model.GamificationSummary
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HabitStats
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.MeasurementsMetric
import com.astra.app.data.model.MeasurementsRange
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.NutritionPeriodReport
import com.astra.app.data.model.OnlineSearchOutcome
import com.astra.app.data.model.ReportRangeOption
import com.astra.app.data.model.SavedMealDraft
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.PendingWorkoutStartConflict
import com.astra.app.data.model.PersonalizedTargets
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.data.model.DailyReadinessSummary
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.SleepSummary
import com.astra.app.data.model.StarterWorkoutSplit
import com.astra.app.data.model.TaskDraftInput
import com.astra.app.data.model.WeightUnit
import com.astra.app.ui.screens.ProfileSetupSubmission
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.TaskSortOption
import com.astra.app.data.model.ThemeMode
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.MusicProvider
import com.astra.app.data.model.WeeklyReport
import com.astra.app.data.model.WeightPoint
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.data.model.WorkoutCelebrationFormatter
import com.astra.app.data.model.WorkoutCelebrationSummary
import com.astra.app.data.remote.AuthMode
import com.astra.app.data.remote.AuthRepository
import com.astra.app.data.remote.AuthState
import com.astra.app.media.MusicPreferences
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.data.remote.CloudSyncManager
import com.astra.app.data.remote.CloudSyncStatus
import com.astra.app.data.remote.LivePlaybackSyncManager
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.wellness.HealthConnectManager
import com.astra.app.data.wellness.HealthConnectSyncState
import com.astra.app.data.wellness.RecoveryProtocolState
import com.astra.app.data.wellness.RecoveryProtocolStore
import com.astra.app.data.remote.WorkoutPhotoStorage
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.repository.StartWorkoutResult
import com.astra.app.data.repository.ToggleSessionSetResult
import com.astra.app.data.repository.WorkoutReplaceMode
import com.astra.app.ui.components.AstraMediaHelper
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.widget.WidgetPrefs
import com.astra.app.worker.HydrationReminderWorker
import com.astra.app.worker.MealReminderWorker
import com.astra.app.worker.TaskReminderScheduler
import com.astra.app.worker.WindDownReminderWorker
import com.astra.app.worker.WorkoutReminderWorker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import kotlin.math.roundToInt

data class AstraUiState(
    val isLoading: Boolean = true,
    val profile: UserProfileEntity? = null,
    val targets: PersonalizedTargets? = null,
    val selectedEpochDay: Long = LocalDate.now().toEpochDay(),
    val foodLogs: List<FoodLogEntity> = emptyList(),
    val foodCatalog: List<FoodItemEntity> = emptyList(),
    val waterLogs: List<WaterLogEntity> = emptyList(),
    val allWaterLogs: List<WaterLogEntity> = emptyList(),
    val rawWeights: List<WeightLogEntity> = emptyList(),
    val smoothedWeights: List<WeightPoint> = emptyList(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val workoutPlans: List<WorkoutPlanEntity> = emptyList(),
    val routinesWithExercises: List<RoutineWithExercises> = emptyList(),
    val workoutSessions: List<WorkoutSessionEntity> = emptyList(),
    val activeSession: WorkoutSessionEntity? = null,
    val activeSessionExercises: List<SessionExerciseWithSets> = emptyList(),
    val activeSessionSets: List<WorkoutSetEntity> = emptyList(),
    val allSets: List<WorkoutSetEntity> = emptyList(),
    val personalRecords: List<PersonalRecordEntity> = emptyList(),
    val plannedExerciseQueue: List<ExerciseEntity> = emptyList(),
    val restTimerRemainingSec: Int = 0,
    val restTimerTotalSec: Int = 90,
    val restTimerRunning: Boolean = false,
    val restTimerExerciseId: Long? = null,
    val pendingWorkoutConflict: PendingWorkoutStartConflict? = null,
    val workoutStarting: Boolean = false,
    val routineEditorDraft: RoutineEditorDraft? = null,
    val moodLogs: List<MoodLogEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val sleepLogs: List<SleepLogEntity> = emptyList(),
    val sleepSummary: SleepSummary = SleepSummary(0.0, 0.0, 0.0, 0),
    val readiness: DailyReadinessSummary = DailyReadinessSummary(),
    val habitStats: List<HabitStats> = emptyList(),
    val weeklyReport: WeeklyReport? = null,
    val taskCategories: List<TaskCategoryEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val tasksWithDetails: List<TaskWithDetails> = emptyList(),
    val taskSortOption: TaskSortOption = TaskSortOption.DUE_DATE,
    val showTaskSubtasks: Boolean = true,
    val taskReminderBannerDismissed: Boolean = false,
    val goals: List<GoalEntity> = emptyList(),
    val goalSubTasks: List<GoalSubTaskEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val quickNotes: List<QuickNoteEntity> = emptyList(),
    val focusRemainingSec: Int = 0,
    val focusTotalSec: Int = 25 * 60,
    val focusRunning: Boolean = false,
    val focusLabel: String = "Deep Focus",
    val focusIsBreak: Boolean = false,
    val gamification: GamificationSummary? = null,
    val aiMessages: List<AiMessageEntity> = emptyList(),
    val aiBusy: Boolean = false,
    val hasGeminiKey: Boolean = false,
    val geminiApiKeyMasked: String = "",
    val hasUsdaKey: Boolean = false,
    val usdaApiKeyMasked: String = "",
    val miniPlayerEnabled: Boolean = true,
    val musicPromptDismissed: Boolean = false,
    val preferredMusicPackage: String? = null,
    val rememberMusicChoice: Boolean = false,
    val customThemeId: String? = null,
    val onlineFoodResults: List<FoodItemEntity> = emptyList(),
    val searchingOnlineFoods: Boolean = false,
    val onlineSearchError: String? = null,
    val scannedFoodItem: FoodItemEntity? = null,
    val scannedFoodTargetEpochDay: Long? = null,
    val scannedFoodTargetMeal: MealType = MealType.SNACK,
    val scannedFoodLookupError: String? = null,
    val scannedNotFoundBarcode: String? = null,
    val allFoodLogs: List<FoodLogEntity> = emptyList(),
    val savedMealsWithItems: List<SavedMealWithItems> = emptyList(),
    val authoredRecipesWithIngredients: List<AuthoredRecipeWithIngredients> = emptyList(),
    val exerciseEnergyForDay: List<ExerciseEnergyEntity> = emptyList(),
    val allExerciseEnergy: List<ExerciseEnergyEntity> = emptyList(),
    val nutritionGoalHistory: List<NutritionGoalHistoryEntity> = emptyList(),
    val stepsLogs: List<StepsLogEntity> = emptyList(),
    val progressRangeOption: ReportRangeOption = ReportRangeOption.WEEK,
    val progressStartEpochDay: Long = NutritionCalculations.weekWindowContaining(LocalDate.now().toEpochDay()).first,
    val progressEndEpochDay: Long = NutritionCalculations.weekWindowContaining(LocalDate.now().toEpochDay()).second,
    val caloriesChartMode: CaloriesChartMode = CaloriesChartMode.NET,
    val nutritionPeriodReport: NutritionPeriodReport? = null,
    val measurementsMetric: MeasurementsMetric = MeasurementsMetric.WEIGHT,
    val measurementsRange: MeasurementsRange = MeasurementsRange.ONE_WEEK,
    val measurementsAnchorEpochDay: Long = LocalDate.now().toEpochDay(),
    val pendingParsedMeal: ParsedMealResult? = null,
    val pendingPhotoEstimate: PhotoFoodEstimate? = null,
    val aiWeeklyInsights: List<String> = emptyList(),
    val aiStatusMessage: String = "",
    val aiStreamingReply: String = "",
    val aiConnectionOnline: Boolean? = null,
    val aiActiveModel: String = "",
    val aiFallbackReason: String = "",
    val aiServerSettings: AstraAiServerSettings = AstraAiServerSettings(),
    val aiMessagePayloads: Map<Long, StoredAiMessageRichData> = emptyMap(),
    val weightUnit: WeightUnit = WeightUnit.KG,
    val heightUnit: HeightUnit = HeightUnit.CM,
    val weeklyWorkoutDaysTarget: Int = 4,
    val activeUserId: String = UserSessionManager.GUEST_USER_ID
) {
    val totalCalories: Int get() = foodLogs.sumOf { it.calories }
    val exerciseCaloriesForDay: Int get() = exerciseEnergyForDay.sumOf { it.caloriesBurned }
    val netCalories: Int get() = totalCalories - exerciseCaloriesForDay
    val totalProteinG: Double get() = ((foodLogs.sumOf { it.proteinG }) * 10.0).roundToInt() / 10.0
    val totalCarbsG: Double get() = ((foodLogs.sumOf { it.carbsG }) * 10.0).roundToInt() / 10.0
    val totalFatG: Double get() = ((foodLogs.sumOf { it.fatG }) * 10.0).roundToInt() / 10.0
    val totalWaterMl: Int get() = waterLogs.sumOf { it.amountMl }
    val foodLoggingStreak: Int get() = NutritionCalculations.computeFoodLoggingStreak(allFoodLogs)
    val effectiveDayGoals: EffectiveNutritionGoals
        get() = NutritionCalculations.effectiveGoalsForDay(selectedEpochDay, nutritionGoalHistory, targets)
    val effectiveDayCalorieGoal: Int
        get() = effectiveDayGoals.calorieTarget
    val moodForSelectedDay: MoodLogEntity? get() = moodLogs.firstOrNull { it.dateEpochDay == selectedEpochDay }
    val sleepForSelectedDay: SleepLogEntity? get() = sleepLogs.firstOrNull { it.dateEpochDay == selectedEpochDay }
}

private data class CoreSlice(
    val userId: String,
    val profile: UserProfileEntity?,
    val epochDay: Long,
    val foodLogs: List<FoodLogEntity>,
    val foodCatalog: List<FoodItemEntity>,
    val waterLogs: List<WaterLogEntity>,
    val rawWeights: List<WeightLogEntity>
)

private data class WorkoutSlice(
    val exercises: List<ExerciseEntity>,
    val plans: List<WorkoutPlanEntity>,
    val routinesWithExercises: List<RoutineWithExercises>,
    val sessions: List<WorkoutSessionEntity>,
    val activeSession: WorkoutSessionEntity?,
    val activeSessionExercises: List<SessionExerciseWithSets>,
    val activeSets: List<WorkoutSetEntity>,
    val allSets: List<WorkoutSetEntity>,
    val personalRecords: List<PersonalRecordEntity>
)

private data class TimerBannerSlice(
    val plannedQueue: List<ExerciseEntity>,
    val remainingSec: Int,
    val totalSec: Int,
    val running: Boolean,
    val restExerciseId: Long?,
    val pendingConflict: PendingWorkoutStartConflict?,
    val workoutStarting: Boolean,
    val editorDraft: RoutineEditorDraft?
)

private data class WellnessSlice(
    val moodLogs: List<MoodLogEntity>,
    val journalEntries: List<JournalEntryEntity>,
    val sleepLogs: List<SleepLogEntity>,
    val habits: List<HabitEntity>,
    val habitLogs: List<HabitLogEntity>,
    val recentFoodLogs: List<FoodLogEntity>
)

private data class ProductivitySlice(
    val taskCategories: List<TaskCategoryEntity>,
    val tasks: List<TaskEntity>,
    val tasksWithDetails: List<TaskWithDetails>,
    val goals: List<GoalEntity>,
    val subTasks: List<GoalSubTaskEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val quickNotes: List<QuickNoteEntity>,
    val allFoodLogs: List<FoodLogEntity>,
    val allWaterLogs: List<WaterLogEntity>,
    val taskSortOption: TaskSortOption,
    val showTaskSubtasks: Boolean,
    val reminderBannerDismissed: Boolean,
    val waterTargetOverrideMl: Int? = null,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val heightUnit: HeightUnit = HeightUnit.CM,
    val weeklyWorkoutDaysTarget: Int = 4,
    val calorieTargetOverride: Int? = null,
    val proteinTargetOverride: Int? = null,
    val carbsTargetOverride: Int? = null,
    val fatTargetOverride: Int? = null
)

private data class FocusTimerSlice(
    val remainingSec: Int,
    val totalSec: Int,
    val running: Boolean,
    val label: String,
    val isBreak: Boolean
)

private data class AiSlice(
    val messages: List<AiMessageEntity>,
    val busy: Boolean,
    val apiKey: String,
    val usdaKey: String,
    val miniPlayerEnabled: Boolean,
    val musicPromptDismissed: Boolean,
    val preferredMusicPackage: String?,
    val rememberMusicChoice: Boolean,
    val parsedMeal: ParsedMealResult?,
    val photoEstimate: PhotoFoodEstimate?,
    val weeklyInsights: List<String>,
    val customThemeId: String?
)

private data class NutritionSearchSlice(
    val onlineResults: List<FoodItemEntity>,
    val searching: Boolean,
    val onlineError: String?,
    val scannedFood: FoodItemEntity?,
    val scannedTargetEpochDay: Long?,
    val scannedTargetMeal: MealType,
    val scannedLookupError: String?,
    val scannedNotFoundBarcode: String?,
    val savedMeals: List<SavedMealWithItems>,
    val authoredRecipes: List<AuthoredRecipeWithIngredients>,
    val exerciseForDay: List<ExerciseEnergyEntity>,
    val allExercise: List<ExerciseEnergyEntity>,
    val goalHistory: List<NutritionGoalHistoryEntity>,
    val stepsLogs: List<StepsLogEntity>,
    val progressRangeOption: ReportRangeOption,
    val progressStartEpochDay: Long,
    val progressEndEpochDay: Long,
    val caloriesChartMode: CaloriesChartMode,
    val rangeFoodLogs: List<FoodLogEntity>,
    val rangeExerciseLogs: List<ExerciseEnergyEntity>,
    val measurementsMetric: MeasurementsMetric,
    val measurementsRange: MeasurementsRange,
    val measurementsAnchorEpochDay: Long
)

private data class AiServerSlice(
    val statusMessage: String,
    val streamingReply: String,
    val connectionOnline: Boolean?,
    val activeModel: String,
    val fallbackReason: String,
    val serverSettings: AstraAiServerSettings,
    val payloads: Map<Long, StoredAiMessageRichData>
)

internal object AstraAccessGuards {
    fun isAiCoachAllowed(authState: AuthState): Boolean =
        authState is AuthState.Authenticated

    fun isWorkoutPhotoAllowed(authState: AuthState, userId: String): Boolean {
        if (authState !is AuthState.Authenticated) return false
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        return sanitized.isNotBlank() && sanitized != UserSessionManager.GUEST_USER_ID
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AstraViewModel(application: Application) : AndroidViewModel(application) {

    private val app: AstraApplication get() = getApplication()
    private val sessionBindingFlow = app.sessionBinding
    private val repo: AstraRepository get() = app.repository
    private val aiPrefs: AiPreferences get() = AiPreferences(app, sessionBindingFlow.value.userId)
    private val aiServerConfig: AstraAiServerConfig get() = AstraAiServerConfig.getInstance(app)
    private val aiPayloadStore: AiMessagePayloadStore get() = AiMessagePayloadStore.getInstance(app)
    private val musicPrefs: com.astra.app.media.MusicPreferences get() = com.astra.app.media.MusicPreferences.getInstance(app)
    private val selectedDayFlow = MutableStateFlow(LocalDate.now().toEpochDay())
    private val plannedQueueFlow = MutableStateFlow<List<ExerciseEntity>>(emptyList())
    private val timerRemainingFlow = MutableStateFlow(0)
    private val timerTotalFlow = MutableStateFlow(90)
    private val timerRunningFlow = MutableStateFlow(false)
    private val timerExerciseIdFlow = MutableStateFlow<Long?>(null)
    private val pendingWorkoutConflictFlow = MutableStateFlow<PendingWorkoutStartConflict?>(null)
    private val workoutStartingFlow = MutableStateFlow(false)
    private val routineEditorDraftFlow = MutableStateFlow<RoutineEditorDraft?>(null)
    private val focusRemainingFlow = MutableStateFlow(0)
    private val focusTotalFlow = MutableStateFlow(25 * 60)
    private val focusRunningFlow = MutableStateFlow(false)
    private val focusLabelFlow = MutableStateFlow("Deep Focus")
    private val focusIsBreakFlow = MutableStateFlow(false)
    private val aiBusyFlow = MutableStateFlow(false)
    private val geminiApiKeyFlow = MutableStateFlow(aiPrefs.getApiKey())
    private val usdaApiKeyFlow = MutableStateFlow(aiPrefs.getUsdaApiKey())
    private val miniPlayerEnabledFlow = MutableStateFlow(aiPrefs.isMiniPlayerEnabled())
    private val musicPromptDismissedFlow = MutableStateFlow(aiPrefs.isMusicPromptDismissed())
    private val preferredMusicPackageFlow = MutableStateFlow<String?>(musicPrefs.preferredProvider.value.packageName)
    private val rememberMusicChoiceFlow = MutableStateFlow(true)
    val authState: StateFlow<AuthState> = AuthRepository.authState
    val lastPhotoUploadError: StateFlow<String?> = WorkoutPhotoStorage.lastPhotoUploadError
    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError

    private val _celebrationSummary = MutableStateFlow<WorkoutCelebrationSummary?>(null)
    val celebrationSummary: StateFlow<WorkoutCelebrationSummary?> = _celebrationSummary

    private val _profileSetupCompleted = MutableStateFlow(true)
    val profileSetupCompleted: StateFlow<Boolean> = _profileSetupCompleted
    private val _profileSetupResolved = MutableStateFlow(false)
    val profileSetupResolved: StateFlow<Boolean> = _profileSetupResolved
    val cloudSyncState: StateFlow<CloudSyncStatus> = CloudSyncManager.syncState
    private val _cloudSyncOnSignInResolved = MutableStateFlow(false)
    val cloudSyncOnSignInResolved: StateFlow<Boolean> = _cloudSyncOnSignInResolved

    private val customThemeIdFlow = MutableStateFlow(loadCustomThemePref(UserSessionManager.getActiveUserId(application)))
    private val recoveryPlanChecksFlow = MutableStateFlow(loadRecoveryPlanChecks(UserSessionManager.getActiveUserId(application)))
    val recoveryPlanChecks: StateFlow<Map<Long, Set<String>>> = recoveryPlanChecksFlow
    val recoveryProtocolState: StateFlow<RecoveryProtocolState> = RecoveryProtocolStore.state
    val healthConnectState: StateFlow<HealthConnectSyncState> = HealthConnectManager.state
    private val taskSortOptionFlow = MutableStateFlow(aiPrefs.getTaskSortOption())
    private val showTaskSubtasksFlow = MutableStateFlow(aiPrefs.isShowTaskSubtasks())
    private val taskReminderBannerDismissedFlow = MutableStateFlow(aiPrefs.isTaskReminderBannerDismissed())
    private val waterTargetOverrideFlow = MutableStateFlow(aiPrefs.getWaterTargetOverrideMl())
    private val weightUnitFlow = MutableStateFlow(aiPrefs.getWeightUnit())
    private val heightUnitFlow = MutableStateFlow(aiPrefs.getHeightUnit())
    private val weeklyWorkoutDaysTargetFlow = MutableStateFlow(aiPrefs.getWeeklyWorkoutTargetDays())
    private val calorieOverrideFlow = MutableStateFlow(aiPrefs.getCalorieTargetOverride())
    private val proteinOverrideFlow = MutableStateFlow(aiPrefs.getProteinTargetOverride())
    private val carbsOverrideFlow = MutableStateFlow(aiPrefs.getCarbsTargetOverride())
    private val fatOverrideFlow = MutableStateFlow(aiPrefs.getFatTargetOverride())
    private val onlineFoodResultsFlow = MutableStateFlow<List<FoodItemEntity>>(emptyList())
    private val searchingOnlineFoodsFlow = MutableStateFlow(false)
    private val onlineSearchErrorFlow = MutableStateFlow<String?>(null)
    private val scannedFoodFlow = MutableStateFlow<FoodItemEntity?>(null)
    private val scannedFoodTargetDayFlow = MutableStateFlow<Long?>(null)
    private val scannedFoodTargetMealFlow = MutableStateFlow(MealType.SNACK)
    private val scannedFoodLookupErrorFlow = MutableStateFlow<String?>(null)
    private val scannedNotFoundBarcodeFlow = MutableStateFlow<String?>(null)
    private val parsedMealFlow = MutableStateFlow<ParsedMealResult?>(null)
    private val photoEstimateFlow = MutableStateFlow<PhotoFoodEstimate?>(null)
    private val aiWeeklyInsightsFlow = MutableStateFlow<List<String>>(emptyList())
    private val aiStatusMessageFlow = MutableStateFlow("")
    private val aiStreamingReplyFlow = MutableStateFlow("")
    private val aiConnectionOnlineFlow = MutableStateFlow<Boolean?>(null)
    private val aiActiveModelFlow = MutableStateFlow("")
    private val aiFallbackReasonFlow = MutableStateFlow("")
    private val aiPayloadsFlow = MutableStateFlow(aiPayloadStore.getAll())
    private val progressAnchorEpochDayFlow = MutableStateFlow(LocalDate.now().toEpochDay())
    private val progressRangeOptionFlow = MutableStateFlow(ReportRangeOption.WEEK)
    private val caloriesChartModeFlow = MutableStateFlow(CaloriesChartMode.NET)
    private val measurementsMetricFlow = MutableStateFlow(MeasurementsMetric.WEIGHT)
    private val measurementsRangeFlow = MutableStateFlow(MeasurementsRange.ONE_WEEK)
    private val measurementsAnchorEpochDayFlow = MutableStateFlow(LocalDate.now().toEpochDay())
    private val quickAddDedupMap = mutableMapOf<String, Long>()

    private var timerJob: Job? = null
    private var focusTimerJob: Job? = null
    private var onlineSearchJob: Job? = null
    private var activeNutritionLookupCount = 0
    private val inFlightAiActions = mutableSetOf<String>()

    init {
        MediaPlaybackController.setPreferredPackage(musicPrefs.preferredProvider.value.packageName)
        viewModelScope.launch {
            runCatching {
                val binding = sessionBindingFlow.value
                binding.repository.ensureSeeded(getApplication())
                val allowBootAutoSleep =
                    UserSessionManager.getLastAuthMode(app) == AuthMode.GUEST ||
                        UserSessionManager.getLastCloudSyncedAtMillis(app, binding.userId) > 0L
                if (allowBootAutoSleep) {
                    syncAutoDetectedSleep()
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                android.util.Log.w("AstraViewModel", "Startup seed/sleep sync skipped", err)
            }
        }
        viewModelScope.launch {
            var resolvedAuthUserId: String? = null
            AuthRepository.authState.collect { auth ->
                when (auth) {
                    is AuthState.Authenticated -> {
                        val isSameAlreadyResolved = resolvedAuthUserId == auth.userId &&
                            _cloudSyncOnSignInResolved.value &&
                            sessionBindingFlow.value.userId == auth.userId
                        if (isSameAlreadyResolved) {
                            return@collect
                        }
                        _cloudSyncOnSignInResolved.value = false
                        _profileSetupResolved.value = false
                        _authError.value = null
                        val activeBinding = app.switchActiveUser(auth.userId)
                        withTimeoutOrNull(25_000L) {
                            CloudSyncManager.syncOnSignIn(app, auth.userId, activeBinding.repository)
                        }
                        reloadUserPreferenceFlows(auth.userId)
                        syncProfileSetupForUser(auth.userId)
                        resolvedAuthUserId = auth.userId
                        _cloudSyncOnSignInResolved.value = true
                        syncAutoDetectedSleep()
                        retryPendingWorkoutPhotoUploads()
                        LivePlaybackSyncManager.startPublishingForUser(app, auth.userId)
                    }
                    AuthState.Guest -> {
                        resolvedAuthUserId = null
                        LivePlaybackSyncManager.stopAndClearSession()
                        _cloudSyncOnSignInResolved.value = true
                        syncProfileSetupForUser(UserSessionManager.GUEST_USER_ID)
                        _authError.value = null
                    }
                    AuthState.Unauthenticated, AuthState.Loading -> {
                        resolvedAuthUserId = null
                        LivePlaybackSyncManager.stopAndClearSession()
                        _profileSetupResolved.value = false
                        _cloudSyncOnSignInResolved.value = false
                    }
                }
            }
        }
        viewModelScope.launch {
            sessionBindingFlow
                .distinctUntilChangedBy { it.userId }
                .drop(1)
                .collect { binding ->
                    resetInMemoryStateForUserSwitch(binding.userId)
                    if (binding.userId == UserSessionManager.GUEST_USER_ID) {
                        syncAutoDetectedSleep()
                    }
                }
        }
        viewModelScope.launch {
            sessionBindingFlow
                .flatMapLatest { b -> b.repository.activeSession.map { b to it } }
                .catchClosedDatabaseTransient()
                .distinctUntilChangedBy { (b, session) -> Triple(b.userId, session?.id, session?.restTimerDeadlineMs) }
                .collect { (b, session) ->
                    val deadline = session?.restTimerDeadlineMs
                    if (session != null && deadline != null) {
                        val rem = ((deadline - System.currentTimeMillis() + 999L) / 1000L).toInt()
                        if (rem > 0) {
                            resumeTimerWithDeadline(
                                exerciseId = session.restTimerExerciseId,
                                deadlineMs = deadline
                            )
                        } else {
                            runCatching {
                                b.repository.updateSessionRestTimer(session.id, null, null)
                            }.onFailure { err ->
                                if (err is CancellationException) throw err
                            }
                            stopTimerJobOnly()
                        }
                    } else if (session == null) {
                        stopTimerJobOnly()
                    }
                }
        }
    }

    private fun <T> Flow<T>.catchClosedDatabaseTransient(): Flow<T> = catch { err ->
        if (err is CancellationException) throw err
        if (err is IllegalStateException && err.message?.contains("closed", ignoreCase = true) == true) {
            android.util.Log.w("AstraViewModel", "Ignored transient closed-DB flow error", err)
        } else {
            throw err
        }
    }

    private fun resetInMemoryStateForUserSwitch(newUserId: String) {
        stopTimerJobOnly()
        focusTimerJob?.cancel()
        focusTimerJob = null
        focusRemainingFlow.value = 0
        focusTotalFlow.value = 25 * 60
        focusRunningFlow.value = false
        focusLabelFlow.value = "Deep Focus"
        focusIsBreakFlow.value = false

        val today = LocalDate.now().toEpochDay()
        selectedDayFlow.value = today
        plannedQueueFlow.value = emptyList()
        timerRemainingFlow.value = 0
        timerTotalFlow.value = 90
        timerRunningFlow.value = false
        timerExerciseIdFlow.value = null
        pendingWorkoutConflictFlow.value = null
        workoutStartingFlow.value = false
        routineEditorDraftFlow.value = null
        aiBusyFlow.value = false
        onlineFoodResultsFlow.value = emptyList()
        searchingOnlineFoodsFlow.value = false
        onlineSearchErrorFlow.value = null
        scannedFoodFlow.value = null
        scannedFoodTargetDayFlow.value = null
        scannedFoodTargetMealFlow.value = MealType.SNACK
        scannedFoodLookupErrorFlow.value = null
        scannedNotFoundBarcodeFlow.value = null
        parsedMealFlow.value = null
        photoEstimateFlow.value = null
        aiWeeklyInsightsFlow.value = emptyList()
        aiStatusMessageFlow.value = ""
        aiStreamingReplyFlow.value = ""
        aiConnectionOnlineFlow.value = null
        aiActiveModelFlow.value = ""
        aiFallbackReasonFlow.value = ""
        progressAnchorEpochDayFlow.value = today
        progressRangeOptionFlow.value = ReportRangeOption.WEEK
        caloriesChartModeFlow.value = CaloriesChartMode.NET
        measurementsMetricFlow.value = MeasurementsMetric.WEIGHT
        measurementsRangeFlow.value = MeasurementsRange.ONE_WEEK
        measurementsAnchorEpochDayFlow.value = today
        quickAddDedupMap.clear()
        _celebrationSummary.value = null
        reloadUserPreferenceFlows(newUserId)
    }

    private fun reloadUserPreferenceFlows(userId: String) {
        ElectricPreferences.reloadForUser(app, userId)
        AstraAiServerConfig.reloadForUser(app, userId)
        MusicPreferences.reloadForUser(app, userId)
        val userPrefs = AiPreferences(app, userId)
        val userMusic = MusicPreferences.getInstance(app)
        val userPayloads = AiMessagePayloadStore.getInstance(app)
        geminiApiKeyFlow.value = userPrefs.getApiKey()
        usdaApiKeyFlow.value = userPrefs.getUsdaApiKey()
        miniPlayerEnabledFlow.value = userPrefs.isMiniPlayerEnabled()
        musicPromptDismissedFlow.value = userPrefs.isMusicPromptDismissed()
        preferredMusicPackageFlow.value = userMusic.preferredProvider.value.packageName
        rememberMusicChoiceFlow.value = true
        customThemeIdFlow.value = loadCustomThemePref(userId)
        recoveryPlanChecksFlow.value = loadRecoveryPlanChecks(userId)
        RecoveryProtocolStore.reloadForUser(app, userId)
        taskSortOptionFlow.value = userPrefs.getTaskSortOption()
        showTaskSubtasksFlow.value = userPrefs.isShowTaskSubtasks()
        taskReminderBannerDismissedFlow.value = userPrefs.isTaskReminderBannerDismissed()
        waterTargetOverrideFlow.value = userPrefs.getWaterTargetOverrideMl()
        weightUnitFlow.value = userPrefs.getWeightUnit()
        heightUnitFlow.value = userPrefs.getHeightUnit()
        weeklyWorkoutDaysTargetFlow.value = userPrefs.getWeeklyWorkoutTargetDays()
        calorieOverrideFlow.value = userPrefs.getCalorieTargetOverride()
        proteinOverrideFlow.value = userPrefs.getProteinTargetOverride()
        carbsOverrideFlow.value = userPrefs.getCarbsTargetOverride()
        fatOverrideFlow.value = userPrefs.getFatTargetOverride()
        aiPayloadsFlow.value = userPayloads.getAll()
        MediaPlaybackController.setPreferredPackage(userMusic.preferredProvider.value.packageName, app)
        viewModelScope.launch {
            runCatching {
                PlannerWidgetUpdater.refreshAll(app)
            }.onFailure { err ->
                if (err is CancellationException) throw err
            }
        }
    }

    private val foodLogsForDay = combine(sessionBindingFlow, selectedDayFlow) { b, day -> b to day }
        .flatMapLatest { (b, day) -> b.repository.observeFoodLogsForDay(day) }
        .catchClosedDatabaseTransient()

    private val waterLogsForDay = combine(sessionBindingFlow, selectedDayFlow) { b, day -> b to day }
        .flatMapLatest { (b, day) -> b.repository.observeWaterLogsForDay(day) }
        .catchClosedDatabaseTransient()

    private val exerciseEnergyForDay = combine(sessionBindingFlow, selectedDayFlow) { b, day -> b to day }
        .flatMapLatest { (b, day) -> b.repository.observeExerciseEnergyForDay(day) }
        .catchClosedDatabaseTransient()

    private val progressBoundsFlow = combine(
        progressAnchorEpochDayFlow,
        progressRangeOptionFlow
    ) { anchor, option ->
        when (option) {
            ReportRangeOption.WEEK -> {
                val (s, e) = NutritionCalculations.weekWindowContaining(anchor)
                Triple(option, s, e)
            }
            ReportRangeOption.TWO_WEEKS -> Triple(option, anchor - 13L, anchor)
            ReportRangeOption.MONTH -> Triple(option, anchor - 29L, anchor)
            ReportRangeOption.DAY -> Triple(option, anchor, anchor)
        }
    }

    private val progressRangeLogsFlow = combine(sessionBindingFlow, progressBoundsFlow) { b, bounds ->
        b to bounds
    }.flatMapLatest { (b, bounds) ->
        val (option, start, end) = bounds
        combine(
            b.repository.observeFoodLogsInRange(start, end),
            b.repository.observeExerciseEnergyInRange(start, end),
            caloriesChartModeFlow
        ) { foods, ex, mode ->
            listOf(option, start, end, mode, foods, ex)
        }
    }.catchClosedDatabaseTransient()

    private val measurementsStateFlow = combine(
        measurementsMetricFlow,
        measurementsRangeFlow,
        measurementsAnchorEpochDayFlow
    ) { m, r, a -> Triple(m, r, a) }

    private val activeSessionSets = sessionBindingFlow.flatMapLatest { b ->
        b.repository.activeSession.flatMapLatest { session ->
            if (session == null) flowOf(emptyList()) else b.repository.observeSetsForSession(session.id)
        }
    }.catchClosedDatabaseTransient()

    private val activeSessionExercises = sessionBindingFlow.flatMapLatest { b ->
        b.repository.activeSession.flatMapLatest { session ->
            if (session == null) flowOf(emptyList()) else b.repository.observeSessionExercisesWithSets(session.id)
        }
    }.catchClosedDatabaseTransient()

    private val coreFlow = sessionBindingFlow.flatMapLatest { b ->
        combine(
            b.repository.profile,
            selectedDayFlow,
            foodLogsForDay,
            b.repository.foodCatalog,
            waterLogsForDay,
            b.repository.allWeights
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            CoreSlice(
                userId = b.userId,
                profile = values[0] as UserProfileEntity?,
                epochDay = values[1] as Long,
                foodLogs = values[2] as List<FoodLogEntity>,
                foodCatalog = values[3] as List<FoodItemEntity>,
                waterLogs = values[4] as List<WaterLogEntity>,
                rawWeights = values[5] as List<WeightLogEntity>
            )
        }
    }.catchClosedDatabaseTransient()

    private val workoutFlow = sessionBindingFlow.flatMapLatest { b ->
        combine(
            b.repository.exercises,
            b.repository.workoutPlans,
            b.repository.routinesWithExercises,
            b.repository.workoutSessions,
            b.repository.activeSession,
            activeSessionExercises,
            activeSessionSets,
            b.repository.allSets,
            b.repository.personalRecords
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            WorkoutSlice(
                exercises = values[0] as List<ExerciseEntity>,
                plans = values[1] as List<WorkoutPlanEntity>,
                routinesWithExercises = values[2] as List<RoutineWithExercises>,
                sessions = values[3] as List<WorkoutSessionEntity>,
                activeSession = values[4] as WorkoutSessionEntity?,
                activeSessionExercises = values[5] as List<SessionExerciseWithSets>,
                activeSets = values[6] as List<WorkoutSetEntity>,
                allSets = values[7] as List<WorkoutSetEntity>,
                personalRecords = values[8] as List<PersonalRecordEntity>
            )
        }
    }.catchClosedDatabaseTransient()

    private val timerBannerFlow = combine(
        plannedQueueFlow,
        timerRemainingFlow,
        timerTotalFlow,
        timerRunningFlow,
        timerExerciseIdFlow,
        pendingWorkoutConflictFlow,
        workoutStartingFlow,
        routineEditorDraftFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        TimerBannerSlice(
            plannedQueue = values[0] as List<ExerciseEntity>,
            remainingSec = values[1] as Int,
            totalSec = values[2] as Int,
            running = values[3] as Boolean,
            restExerciseId = values[4] as Long?,
            pendingConflict = values[5] as PendingWorkoutStartConflict?,
            workoutStarting = values[6] as Boolean,
            editorDraft = values[7] as RoutineEditorDraft?
        )
    }

    private val recentFoodLogs = sessionBindingFlow.flatMapLatest { b ->
        b.repository.observeFoodLogsSince(LocalDate.now().toEpochDay() - 6L)
    }.catchClosedDatabaseTransient()

    private val wellnessFlow = sessionBindingFlow.flatMapLatest { b ->
        combine(
            b.repository.allMoodLogs,
            b.repository.journalEntries,
            b.repository.sleepLogs,
            b.repository.habits,
            b.repository.habitLogs,
            recentFoodLogs
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            WellnessSlice(
                moodLogs = values[0] as List<MoodLogEntity>,
                journalEntries = values[1] as List<JournalEntryEntity>,
                sleepLogs = values[2] as List<SleepLogEntity>,
                habits = values[3] as List<HabitEntity>,
                habitLogs = values[4] as List<HabitLogEntity>,
                recentFoodLogs = values[5] as List<FoodLogEntity>
            )
        }
    }.catchClosedDatabaseTransient()

    private data class UnitAndTargetPrefsTuple(
        val weightUnit: WeightUnit,
        val heightUnit: HeightUnit,
        val weeklyWorkoutDaysTarget: Int,
        val calorieOverride: Int?,
        val proteinOverride: Int?,
        val carbsOverride: Int?,
        val fatOverride: Int?
    )

    private val macroOverrideFlow = combine(
        calorieOverrideFlow,
        proteinOverrideFlow,
        carbsOverrideFlow,
        fatOverrideFlow
    ) { cal, pro, carb, fat ->
        listOf(cal, pro, carb, fat)
    }

    private val unitAndTargetPrefsFlow = combine(
        weightUnitFlow,
        heightUnitFlow,
        weeklyWorkoutDaysTargetFlow,
        macroOverrideFlow
    ) { wUnit, hUnit, weeklyDays, macros ->
        UnitAndTargetPrefsTuple(
            weightUnit = wUnit,
            heightUnit = hUnit,
            weeklyWorkoutDaysTarget = weeklyDays,
            calorieOverride = macros[0],
            proteinOverride = macros[1],
            carbsOverride = macros[2],
            fatOverride = macros[3]
        )
    }

    private data class PlannerPrefsTuple(
        val sortOption: TaskSortOption,
        val showSubtasks: Boolean,
        val reminderBannerDismissed: Boolean,
        val waterTargetOverrideMl: Int?,
        val unitAndTarget: UnitAndTargetPrefsTuple
    )

    private val plannerSettingsFlow = combine(
        taskSortOptionFlow,
        showTaskSubtasksFlow,
        taskReminderBannerDismissedFlow,
        waterTargetOverrideFlow,
        unitAndTargetPrefsFlow
    ) { sortOpt, showSubs, dismissed, waterOverride, unitPrefs ->
        PlannerPrefsTuple(sortOpt, showSubs, dismissed, waterOverride, unitPrefs)
    }

    private val productivityFlow = sessionBindingFlow.flatMapLatest { b ->
        combine(
            b.repository.taskCategories,
            b.repository.tasks,
            b.repository.tasksWithDetails,
            b.repository.goals,
            b.repository.goalSubTasks,
            b.repository.focusSessions,
            b.repository.quickNotes,
            b.repository.allFoodLogs,
            b.repository.allWaterLogs,
            plannerSettingsFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val prefs = values[9] as PlannerPrefsTuple
            ProductivitySlice(
                taskCategories = values[0] as List<TaskCategoryEntity>,
                tasks = values[1] as List<TaskEntity>,
                tasksWithDetails = values[2] as List<TaskWithDetails>,
                goals = values[3] as List<GoalEntity>,
                subTasks = values[4] as List<GoalSubTaskEntity>,
                focusSessions = values[5] as List<FocusSessionEntity>,
                quickNotes = values[6] as List<QuickNoteEntity>,
                allFoodLogs = values[7] as List<FoodLogEntity>,
                allWaterLogs = values[8] as List<WaterLogEntity>,
                taskSortOption = prefs.sortOption,
                showTaskSubtasks = prefs.showSubtasks,
                reminderBannerDismissed = prefs.reminderBannerDismissed,
                waterTargetOverrideMl = prefs.waterTargetOverrideMl,
                weightUnit = prefs.unitAndTarget.weightUnit,
                heightUnit = prefs.unitAndTarget.heightUnit,
                weeklyWorkoutDaysTarget = prefs.unitAndTarget.weeklyWorkoutDaysTarget,
                calorieTargetOverride = prefs.unitAndTarget.calorieOverride,
                proteinTargetOverride = prefs.unitAndTarget.proteinOverride,
                carbsTargetOverride = prefs.unitAndTarget.carbsOverride,
                fatTargetOverride = prefs.unitAndTarget.fatOverride
            )
        }
    }.catchClosedDatabaseTransient()

    private val focusTimerFlow = combine(
        focusRemainingFlow,
        focusTotalFlow,
        focusRunningFlow,
        focusLabelFlow,
        focusIsBreakFlow
    ) { rem, total, running, label, isBreak ->
        FocusTimerSlice(rem, total, running, label, isBreak)
    }

    private val aiFlow = sessionBindingFlow.flatMapLatest { b ->
        combine(
            b.repository.aiMessages,
            aiBusyFlow,
            geminiApiKeyFlow,
            usdaApiKeyFlow,
            miniPlayerEnabledFlow,
            musicPromptDismissedFlow,
            preferredMusicPackageFlow,
            rememberMusicChoiceFlow,
            parsedMealFlow,
            photoEstimateFlow,
            aiWeeklyInsightsFlow,
            customThemeIdFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            AiSlice(
                messages = values[0] as List<AiMessageEntity>,
                busy = values[1] as Boolean,
                apiKey = values[2] as String,
                usdaKey = values[3] as String,
                miniPlayerEnabled = values[4] as Boolean,
                musicPromptDismissed = values[5] as Boolean,
                preferredMusicPackage = values[6] as String?,
                rememberMusicChoice = values[7] as Boolean,
                parsedMeal = values[8] as ParsedMealResult?,
                photoEstimate = values[9] as PhotoFoodEstimate?,
                weeklyInsights = values[10] as List<String>,
                customThemeId = values[11] as String?
            )
        }
    }.catchClosedDatabaseTransient()

    private val nutritionMetaFlow = sessionBindingFlow.flatMapLatest { b ->
        combine(
            b.repository.savedMealsWithItems,
            b.repository.authoredRecipesWithIngredients,
            exerciseEnergyForDay,
            b.repository.allExerciseEnergy,
            b.repository.nutritionGoalHistory,
            b.repository.allStepsLogs,
            progressRangeLogsFlow,
            measurementsStateFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            arrayOf(
                values[0] as List<SavedMealWithItems>,
                values[1] as List<AuthoredRecipeWithIngredients>,
                values[2] as List<ExerciseEnergyEntity>,
                values[3] as List<ExerciseEnergyEntity>,
                values[4] as List<NutritionGoalHistoryEntity>,
                values[5] as List<StepsLogEntity>,
                values[6] as List<Any>,
                values[7] as Triple<MeasurementsMetric, MeasurementsRange, Long>
            )
        }
    }.catchClosedDatabaseTransient()

    private val nutritionSearchFlow = combine(
        onlineFoodResultsFlow,
        searchingOnlineFoodsFlow,
        onlineSearchErrorFlow,
        scannedFoodFlow,
        scannedFoodTargetDayFlow,
        scannedFoodTargetMealFlow,
        scannedFoodLookupErrorFlow,
        scannedNotFoundBarcodeFlow,
        nutritionMetaFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val meta = values[8] as Array<Any>
        @Suppress("UNCHECKED_CAST")
        val pRangeList = meta[6] as List<Any>
        @Suppress("UNCHECKED_CAST")
        val mTriple = meta[7] as Triple<MeasurementsMetric, MeasurementsRange, Long>
        @Suppress("UNCHECKED_CAST")
        NutritionSearchSlice(
            onlineResults = values[0] as List<FoodItemEntity>,
            searching = values[1] as Boolean,
            onlineError = values[2] as String?,
            scannedFood = values[3] as FoodItemEntity?,
            scannedTargetEpochDay = values[4] as Long?,
            scannedTargetMeal = values[5] as MealType,
            scannedLookupError = values[6] as String?,
            scannedNotFoundBarcode = values[7] as String?,
            savedMeals = meta[0] as List<SavedMealWithItems>,
            authoredRecipes = meta[1] as List<AuthoredRecipeWithIngredients>,
            exerciseForDay = meta[2] as List<ExerciseEnergyEntity>,
            allExercise = meta[3] as List<ExerciseEnergyEntity>,
            goalHistory = meta[4] as List<NutritionGoalHistoryEntity>,
            stepsLogs = meta[5] as List<StepsLogEntity>,
            progressRangeOption = pRangeList[0] as ReportRangeOption,
            progressStartEpochDay = pRangeList[1] as Long,
            progressEndEpochDay = pRangeList[2] as Long,
            caloriesChartMode = pRangeList[3] as CaloriesChartMode,
            rangeFoodLogs = pRangeList[4] as List<FoodLogEntity>,
            rangeExerciseLogs = pRangeList[5] as List<ExerciseEnergyEntity>,
            measurementsMetric = mTriple.first,
            measurementsRange = mTriple.second,
            measurementsAnchorEpochDay = mTriple.third
        )
    }

    private val aiServerFlow = sessionBindingFlow.flatMapLatest { _ ->
        combine(
            aiStatusMessageFlow,
            aiStreamingReplyFlow,
            aiConnectionOnlineFlow,
            aiActiveModelFlow,
            aiFallbackReasonFlow,
            AstraAiServerConfig.getInstance(app).settings,
            aiPayloadsFlow
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            AiServerSlice(
                statusMessage = values[0] as String,
                streamingReply = values[1] as String,
                connectionOnline = values[2] as Boolean?,
                activeModel = values[3] as String,
                fallbackReason = values[4] as String,
                serverSettings = values[5] as AstraAiServerSettings,
                payloads = values[6] as Map<Long, StoredAiMessageRichData>
            )
        }
    }

    val uiState: StateFlow<AstraUiState> = combine(
        coreFlow,
        workoutFlow,
        timerBannerFlow,
        wellnessFlow,
        productivityFlow,
        focusTimerFlow,
        aiFlow,
        nutritionSearchFlow,
        aiServerFlow
    ) { values ->
        val core = values[0] as CoreSlice
        val workout = values[1] as WorkoutSlice
        val tb = values[2] as TimerBannerSlice
        val wellness = values[3] as WellnessSlice
        val prod = values[4] as ProductivitySlice
        val focus = values[5] as FocusTimerSlice
        val ai = values[6] as AiSlice
        val nutSearch = values[7] as NutritionSearchSlice
        val aiServer = values[8] as AiServerSlice

        val p = core.profile
        val targets = p?.let {
            val base = HealthCalculations.computePersonalizedTargets(
                weightKg = it.currentWeightKg,
                heightCm = it.heightCm,
                age = it.age,
                gender = it.gender,
                activityLevel = it.activityLevel,
                goal = it.goal
            )
            base.copy(
                calorieTarget = prod.calorieTargetOverride ?: base.calorieTarget,
                proteinTargetG = prod.proteinTargetOverride ?: base.proteinTargetG,
                carbsTargetG = prod.carbsTargetOverride ?: base.carbsTargetG,
                fatTargetG = prod.fatTargetOverride ?: base.fatTargetG,
                waterTargetMl = prod.waterTargetOverrideMl ?: base.waterTargetMl
            )
        }
        val smoothed = HealthCalculations.smoothWeightSeries(
            core.rawWeights.map { it.dateEpochDay to it.weightKg }
        )
        val today = LocalDate.now().toEpochDay()
        val sleepTarget = p?.sleepTargetHours ?: 8.0
        val sleepSummary = WellnessCalculations.computeSleepSummary(
            logs = wellness.sleepLogs,
            targetHours = sleepTarget,
            todayEpochDay = today
        )
        val readiness = WellnessCalculations.computeDailyReadiness(
            epochDay = core.epochDay,
            sleepTargetHours = sleepTarget,
            waterTargetMl = targets?.waterTargetMl ?: 2500,
            sleepLogs = wellness.sleepLogs,
            workoutSessions = workout.sessions,
            workoutSets = workout.allSets,
            waterLogsForDay = core.waterLogs,
            habits = wellness.habits,
            habitLogs = wellness.habitLogs,
            foodLogsForDay = core.foodLogs,
            proteinTargetG = targets?.proteinTargetG ?: 0
        )
        val logsByHabit = wellness.habitLogs.groupBy { it.habitId }
        val habitStats = wellness.habits.map { habit ->
            val days = logsByHabit[habit.id].orEmpty()
                .filter { it.completed }
                .map { log ->
                    if (log.dateKey.isNotBlank()) {
                        runCatching { LocalDate.parse(log.dateKey).toEpochDay() }.getOrDefault(log.dateEpochDay)
                    } else {
                        log.dateEpochDay
                    }
                }
                .toSet()
            WellnessCalculations.computeHabitStats(
                habit = habit,
                completedEpochDays = days,
                todayEpochDay = core.epochDay
            )
        }
        val weeklyReport = WellnessCalculations.computeWeeklyReport(
            todayEpochDay = today,
            sleepTargetHours = sleepTarget,
            foodLogs = wellness.recentFoodLogs,
            sessions = workout.sessions,
            sets = workout.allSets,
            sleepLogs = wellness.sleepLogs,
            moodLogs = wellness.moodLogs,
            habits = wellness.habits,
            habitLogs = wellness.habitLogs
        )
        val nutritionPeriodReport = NutritionCalculations.computePeriodReport(
            startEpochDay = nutSearch.progressStartEpochDay,
            endEpochDay = nutSearch.progressEndEpochDay,
            todayEpochDay = today,
            allFoodLogs = nutSearch.rangeFoodLogs,
            allExerciseLogs = nutSearch.rangeExerciseLogs,
            goalHistory = nutSearch.goalHistory,
            fallbackTargets = targets
        )
        val gamification = GamificationCalculations.computeSummary(
            workoutSessions = workout.sessions,
            workoutSets = workout.allSets,
            foodLogs = prod.allFoodLogs,
            waterLogs = prod.allWaterLogs,
            waterTargetMl = targets?.waterTargetMl ?: 2500,
            habitStats = habitStats,
            habitLogs = wellness.habitLogs,
            moodLogs = wellness.moodLogs,
            sleepLogs = wellness.sleepLogs,
            focusSessions = prod.focusSessions,
            tasks = prod.tasks,
            goals = prod.goals,
            subTasks = prod.subTasks
        )

        AstraUiState(
            isLoading = false,
            profile = p,
            targets = targets,
            selectedEpochDay = core.epochDay,
            foodLogs = core.foodLogs,
            foodCatalog = core.foodCatalog,
            waterLogs = core.waterLogs,
            rawWeights = core.rawWeights,
            smoothedWeights = smoothed,
            exercises = workout.exercises,
            workoutPlans = workout.plans,
            routinesWithExercises = workout.routinesWithExercises,
            workoutSessions = workout.sessions,
            activeSession = workout.activeSession,
            activeSessionExercises = workout.activeSessionExercises,
            activeSessionSets = workout.activeSets,
            allSets = workout.allSets,
            personalRecords = workout.personalRecords,
            plannedExerciseQueue = tb.plannedQueue,
            restTimerRemainingSec = tb.remainingSec,
            restTimerTotalSec = tb.totalSec,
            restTimerRunning = tb.running,
            restTimerExerciseId = tb.restExerciseId,
            pendingWorkoutConflict = tb.pendingConflict,
            workoutStarting = tb.workoutStarting,
            routineEditorDraft = tb.editorDraft,
            moodLogs = wellness.moodLogs,
            journalEntries = wellness.journalEntries,
            sleepLogs = wellness.sleepLogs,
            sleepSummary = sleepSummary,
            readiness = readiness,
            habitStats = habitStats,
            weeklyReport = weeklyReport,
            taskCategories = prod.taskCategories,
            tasks = prod.tasks,
            tasksWithDetails = prod.tasksWithDetails,
            taskSortOption = prod.taskSortOption,
            showTaskSubtasks = prod.showTaskSubtasks,
            taskReminderBannerDismissed = prod.reminderBannerDismissed,
            goals = prod.goals,
            goalSubTasks = prod.subTasks,
            focusSessions = prod.focusSessions,
            quickNotes = prod.quickNotes,
            focusRemainingSec = focus.remainingSec,
            focusTotalSec = focus.totalSec,
            focusRunning = focus.running,
            focusLabel = focus.label,
            focusIsBreak = focus.isBreak,
            gamification = gamification,
            aiMessages = ai.messages,
            aiBusy = ai.busy,
            hasGeminiKey = ai.apiKey.isNotBlank(),
            geminiApiKeyMasked = if (ai.apiKey.length >= 6) "••••${ai.apiKey.takeLast(4)}" else "",
            hasUsdaKey = ai.usdaKey.isNotBlank(),
            usdaApiKeyMasked = if (ai.usdaKey.length >= 6) "••••${ai.usdaKey.takeLast(4)}" else "",
            miniPlayerEnabled = ai.miniPlayerEnabled,
            musicPromptDismissed = ai.musicPromptDismissed,
            preferredMusicPackage = ai.preferredMusicPackage,
            rememberMusicChoice = ai.rememberMusicChoice,
            customThemeId = ai.customThemeId,
            onlineFoodResults = nutSearch.onlineResults,
            searchingOnlineFoods = nutSearch.searching,
            onlineSearchError = nutSearch.onlineError,
            scannedFoodItem = nutSearch.scannedFood,
            scannedFoodTargetEpochDay = nutSearch.scannedTargetEpochDay,
            scannedFoodTargetMeal = nutSearch.scannedTargetMeal,
            scannedFoodLookupError = nutSearch.scannedLookupError,
            scannedNotFoundBarcode = nutSearch.scannedNotFoundBarcode,
            allFoodLogs = prod.allFoodLogs,
            allWaterLogs = prod.allWaterLogs,
            savedMealsWithItems = nutSearch.savedMeals,
            authoredRecipesWithIngredients = nutSearch.authoredRecipes,
            exerciseEnergyForDay = nutSearch.exerciseForDay,
            allExerciseEnergy = nutSearch.allExercise,
            nutritionGoalHistory = nutSearch.goalHistory,
            stepsLogs = nutSearch.stepsLogs,
            progressRangeOption = nutSearch.progressRangeOption,
            progressStartEpochDay = nutSearch.progressStartEpochDay,
            progressEndEpochDay = nutSearch.progressEndEpochDay,
            caloriesChartMode = nutSearch.caloriesChartMode,
            nutritionPeriodReport = nutritionPeriodReport,
            measurementsMetric = nutSearch.measurementsMetric,
            measurementsRange = nutSearch.measurementsRange,
            measurementsAnchorEpochDay = nutSearch.measurementsAnchorEpochDay,
            pendingParsedMeal = ai.parsedMeal,
            pendingPhotoEstimate = ai.photoEstimate,
            aiWeeklyInsights = ai.weeklyInsights,
            aiStatusMessage = aiServer.statusMessage,
            aiStreamingReply = aiServer.streamingReply,
            aiConnectionOnline = aiServer.connectionOnline,
            aiActiveModel = aiServer.activeModel,
            aiFallbackReason = aiServer.fallbackReason,
            aiServerSettings = aiServer.serverSettings,
            aiMessagePayloads = aiServer.payloads,
            weightUnit = prod.weightUnit,
            heightUnit = prod.heightUnit,
            weeklyWorkoutDaysTarget = prod.weeklyWorkoutDaysTarget,
            activeUserId = core.userId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AstraUiState(isLoading = true)
    )

    fun selectEpochDay(epochDay: Long) {
        selectedDayFlow.value = epochDay
    }

    fun shiftSelectedDay(deltaDays: Long) {
        selectedDayFlow.value += deltaDays
    }

    fun selectToday() {
        selectedDayFlow.value = LocalDate.now().toEpochDay()
    }

    fun clearBanner() {
    }

    fun saveProfile(
        name: String,
        age: Int,
        gender: Gender,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        bodyFatPercent: Double?,
        activityLevel: ActivityLevel,
        goal: FitnessGoal
    ) {
        viewModelScope.launch {
            val existing = uiState.value.profile
            val profile = UserProfileEntity(
                name = name.trim().ifEmpty { "Athlete" },
                age = age.coerceIn(13, 100),
                gender = gender,
                heightCm = heightCm.coerceIn(100.0, 250.0),
                currentWeightKg = currentWeightKg.coerceIn(25.0, 300.0),
                targetWeightKg = targetWeightKg.coerceIn(25.0, 300.0),
                bodyFatPercent = bodyFatPercent?.coerceIn(3.0, 60.0),
                activityLevel = activityLevel,
                goal = goal,
                themeMode = existing?.themeMode ?: ThemeMode.LIGHT,
                hydrationRemindersEnabled = existing?.hydrationRemindersEnabled ?: false,
                sleepTargetHours = existing?.sleepTargetHours ?: 8.0,
                windDownRemindersEnabled = existing?.windDownRemindersEnabled ?: false,
                windDownHour = existing?.windDownHour ?: 22,
                windDownMinute = existing?.windDownMinute ?: 0
            )
            repo.saveProfile(profile, recordWeightIfEmpty = existing == null)
            UserSessionManager.markOnboardingCompleted(app, sessionBindingFlow.value.userId)
            persistThemePref(profile.themeMode)
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun signInWithGoogle(
        activityContext: android.content.Context,
        onComplete: (Result<AuthState.Authenticated>) -> Unit = {}
    ) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            try {
                val previousBinding = sessionBindingFlow.value
                val pendingGuestDraft = if (
                    uiState.value.activeSession != null &&
                    previousBinding.userId == UserSessionManager.GUEST_USER_ID
                ) {
                    runCatching { previousBinding.repository.exportActiveWorkoutDraft() }.getOrNull()
                } else {
                    null
                }

                val result = AuthRepository.signInWithGoogle(activityContext)
                result.onSuccess { authUser ->
                    if (pendingGuestDraft != null) {
                        runCatching {
                            repo.importActiveWorkoutDraft(pendingGuestDraft, authUser.userId)
                            previousBinding.repository.deleteWorkoutSession(pendingGuestDraft.session)
                        }
                    }
                    syncProfileSetupForUser(authUser.userId)
                    scheduleCloudPushForActiveUser()
                }.onFailure { err ->
                    val msg = err.message ?: "${err.javaClass.simpleName}: Google Sign-In failed"
                    _authError.value = msg
                }
                onComplete(result)
            } catch (t: Throwable) {
                if (t is kotlinx.coroutines.CancellationException) throw t
                val msg = "${t.javaClass.simpleName}: ${t.message ?: "Google Sign-In failed"}"
                _authError.value = msg
                onComplete(Result.failure(t))
            } finally {
                _authBusy.value = false
            }
        }
    }

    fun continueAsGuest(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            AuthRepository.continueAsGuest(app)
            syncProfileSetupForUser(UserSessionManager.GUEST_USER_ID)
            _authBusy.value = false
            onDone()
        }
    }

    fun signOut(onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _authError.value = null
            _profileSetupResolved.value = false
            AuthRepository.signOut(app)
            onDone()
        }
    }

    fun setWeightUnit(unit: WeightUnit) {
        aiPrefs.setWeightUnit(unit)
        weightUnitFlow.value = unit
        scheduleCloudPushForActiveUser()
    }

    fun setHeightUnit(unit: HeightUnit) {
        aiPrefs.setHeightUnit(unit)
        heightUnitFlow.value = unit
        scheduleCloudPushForActiveUser()
    }

    private fun scheduleCloudPushForActiveUser() {
        val auth = authState.value as? AuthState.Authenticated ?: return
        val binding = sessionBindingFlow.value
        if (binding.userId == auth.userId) {
            CloudSyncManager.scheduleDebouncedPush(app, auth.userId, binding.repository)
        }
    }

    fun syncCloudOnResume() {
        val auth = authState.value as? AuthState.Authenticated ?: return
        if (!_cloudSyncOnSignInResolved.value) return
        val binding = sessionBindingFlow.value
        if (binding.userId != auth.userId) return
        app.applicationScope.launch {
            runCatching {
                val lastSyncedAt = UserSessionManager.getLastCloudSyncedAtMillis(app, auth.userId)
                if (lastSyncedAt <= 0L) {
                    val synced = CloudSyncManager.syncOnSignIn(app, auth.userId, binding.repository)
                    if (synced) {
                        reloadUserPreferenceFlows(auth.userId)
                        syncProfileSetupForUser(auth.userId)
                    }
                    return@launch
                }
                if (UserSessionManager.hasPendingLocalChanges(app, auth.userId)) {
                    CloudSyncManager.cancelDebouncedPush(auth.userId)
                    CloudSyncManager.pushNow(app, auth.userId, binding.repository)
                }
                val pulled = CloudSyncManager.pullIfNewer(app, auth.userId, binding.repository)
                if (pulled) {
                    reloadUserPreferenceFlows(auth.userId)
                    syncProfileSetupForUser(auth.userId)
                }
            }.onFailure { err ->
                if (err !is CancellationException) {
                    android.util.Log.w("AstraViewModel", "Resume cloud sync skipped", err)
                }
            }
        }
    }

    fun flushCloudSyncIfPending() {
        val auth = authState.value as? AuthState.Authenticated ?: return
        if (!_cloudSyncOnSignInResolved.value) return
        if (UserSessionManager.getLastCloudSyncedAtMillis(app, auth.userId) <= 0L) return
        val binding = sessionBindingFlow.value
        if (binding.userId != auth.userId) return
        if (!UserSessionManager.hasPendingLocalChanges(app, auth.userId)) return
        CloudSyncManager.cancelDebouncedPush(auth.userId)
        app.applicationScope.launch {
            runCatching {
                CloudSyncManager.pushNow(app, auth.userId, binding.repository)
            }.onFailure { err ->
                if (err !is CancellationException) {
                    android.util.Log.w("AstraViewModel", "Background flush cloud sync skipped", err)
                }
            }
        }
    }

    fun syncCloudIfNewerInForeground() {
        val auth = authState.value as? AuthState.Authenticated ?: return
        if (!_cloudSyncOnSignInResolved.value) return
        val binding = sessionBindingFlow.value
        if (binding.userId != auth.userId) return
        app.applicationScope.launch {
            runCatching {
                val pulled = CloudSyncManager.pullIfNewer(app, auth.userId, binding.repository)
                if (pulled) {
                    reloadUserPreferenceFlows(auth.userId)
                    syncProfileSetupForUser(auth.userId)
                }
            }.onFailure { err ->
                if (err !is CancellationException) {
                    android.util.Log.w("AstraViewModel", "Foreground cloud pull skipped", err)
                }
            }
        }
    }

    fun syncCloudNow() {
        val auth = authState.value as? AuthState.Authenticated ?: return
        val binding = sessionBindingFlow.value
        app.applicationScope.launch {
            runCatching {
                val switchedBinding = if (binding.userId == auth.userId) {
                    binding
                } else {
                    app.switchActiveUser(auth.userId)
                }
                val didSync = CloudSyncManager.syncOnSignIn(app, auth.userId, switchedBinding.repository)
                if (UserSessionManager.hasPendingLocalChanges(app, auth.userId) || !didSync) {
                    CloudSyncManager.pushNow(app, auth.userId, switchedBinding.repository)
                }
                WorkoutPhotoStorage.retryPendingUploads(switchedBinding.repository, auth.userId)
                WorkoutPhotoStorage.downloadMissingRemotePhotos(app, auth.userId, switchedBinding.repository)
                reloadUserPreferenceFlows(auth.userId)
                syncProfileSetupForUser(auth.userId)
            }.onFailure { err ->
                if (err !is CancellationException) {
                    android.util.Log.w("AstraViewModel", "Manual cloud sync failed", err)
                }
            }
        }
    }

    fun downloadMissingWorkoutPhotos() {
        val auth = authState.value as? AuthState.Authenticated ?: return
        val binding = sessionBindingFlow.value
        if (binding.userId != auth.userId) return
        app.applicationScope.launch {
            runCatching {
                WorkoutPhotoStorage.downloadMissingRemotePhotos(app, auth.userId, binding.repository)
            }.onFailure { err ->
                if (err !is CancellationException) {
                    android.util.Log.w("AstraViewModel", "Missing photo download skipped", err)
                }
            }
        }
    }

    fun completeProfileSetup(submission: ProfileSetupSubmission, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val userId = sessionBindingFlow.value.userId
            val currentPrefs = AiPreferences(app, userId)
            val existing = uiState.value.profile
            val profile = UserProfileEntity(
                name = submission.name.trim().ifEmpty { "Athlete" },
                age = submission.age.coerceIn(13, 100),
                gender = submission.gender,
                heightCm = submission.heightCm.coerceIn(100.0, 250.0),
                currentWeightKg = submission.currentWeightKg.coerceIn(25.0, 300.0),
                targetWeightKg = submission.targetWeightKg.coerceIn(25.0, 300.0),
                bodyFatPercent = existing?.bodyFatPercent,
                activityLevel = submission.activityLevel,
                goal = submission.goal,
                themeMode = existing?.themeMode ?: ThemeMode.LIGHT,
                hydrationRemindersEnabled = existing?.hydrationRemindersEnabled ?: false,
                sleepTargetHours = existing?.sleepTargetHours ?: 8.0,
                windDownRemindersEnabled = existing?.windDownRemindersEnabled ?: false,
                windDownHour = existing?.windDownHour ?: 22,
                windDownMinute = existing?.windDownMinute ?: 0
            )
            repo.saveProfile(profile, recordWeightIfEmpty = true)

            currentPrefs.setWeightUnit(submission.weightUnit)
            currentPrefs.setHeightUnit(submission.heightUnit)
            currentPrefs.setWeeklyWorkoutTargetDays(submission.weeklyWorkoutDaysTarget)
            currentPrefs.setCalorieTargetOverride(submission.calorieTargetOverride)
            currentPrefs.setProteinTargetOverride(submission.proteinTargetOverride)
            currentPrefs.setCarbsTargetOverride(submission.carbsTargetOverride)
            currentPrefs.setFatTargetOverride(submission.fatTargetOverride)
            currentPrefs.setWaterTargetOverrideMl(submission.waterTargetOverrideMl)

            weightUnitFlow.value = submission.weightUnit
            heightUnitFlow.value = submission.heightUnit
            weeklyWorkoutDaysTargetFlow.value = submission.weeklyWorkoutDaysTarget.coerceIn(1, 7)
            calorieOverrideFlow.value = submission.calorieTargetOverride
            proteinOverrideFlow.value = submission.proteinTargetOverride
            carbsOverrideFlow.value = submission.carbsTargetOverride
            fatOverrideFlow.value = submission.fatTargetOverride
            waterTargetOverrideFlow.value = submission.waterTargetOverrideMl

            if (submission.starterSplit != StarterWorkoutSplit.EMPTY) {
                repo.seedStarterSplit(submission.starterSplit)
            }

            UserSessionManager.markOnboardingCompleted(app, userId)
            UserSessionManager.setProfileSetupCompleted(app, userId, true)
            persistThemePref(profile.themeMode, userId)
            _profileSetupCompleted.value = true
            _profileSetupResolved.value = true
            scheduleCloudPushForActiveUser()
            onDone()
        }
    }

    fun retryWorkoutPhotoUpload(sessionId: Long) {
        val currentAuth = authState.value
        val userId = sessionBindingFlow.value.userId
        if (!AstraAccessGuards.isWorkoutPhotoAllowed(currentAuth, userId)) {
            return
        }
        val activeRepo = repo
        app.applicationScope.launch {
            WorkoutPhotoStorage.retryPendingUpload(activeRepo, userId, sessionId)
        }
    }

    fun retryPendingWorkoutPhotoUploads() {
        val currentAuth = authState.value
        val userId = sessionBindingFlow.value.userId
        if (!AstraAccessGuards.isWorkoutPhotoAllowed(currentAuth, userId)) return
        val activeRepo = repo
        app.applicationScope.launch {
            WorkoutPhotoStorage.retryPendingUploads(activeRepo, userId)
        }
    }

    private suspend fun syncProfileSetupForUser(userId: String) {
        _profileSetupResolved.value = false
        val currentBinding = app.switchActiveUser(userId)
        UserSessionManager.markOnboardingCompleted(app, userId)
        val completed = if (UserSessionManager.hasProfileSetupPreferenceSet(app, userId)) {
            UserSessionManager.isProfileSetupCompleted(app, userId)
        } else {
            val hasExistingProfile = currentBinding.repository.hasExistingUserProfileOnce()
            if (hasExistingProfile) {
                UserSessionManager.setProfileSetupCompleted(app, userId, true)
            }
            hasExistingProfile
        }
        _profileSetupCompleted.value = completed
        _profileSetupResolved.value = true
    }

    fun setThemeMode(mode: ThemeMode) {
        setCustomThemeId(null)
        persistThemePref(mode)
        viewModelScope.launch {
            repo.updateThemeMode(mode)
        }
    }

    fun setCustomThemeId(themeId: String?) {
        val cleaned = themeId?.trim()?.takeIf { it.isNotEmpty() }
        customThemeIdFlow.value = cleaned
        persistCustomThemePref(cleaned)
        scheduleCloudPushForActiveUser()
    }

    private fun loadCustomThemePref(
        userId: String = sessionBindingFlow.value.userId
    ): String? {
        return UserSessionManager.scopedPrefs(app, "astra_prefs", userId)
            .getString("custom_theme_id", null)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun persistCustomThemePref(
        themeId: String?,
        userId: String = sessionBindingFlow.value.userId
    ) {
        UserSessionManager.scopedPrefs(app, "astra_prefs", userId)
            .edit()
            .apply {
                if (themeId == null) remove("custom_theme_id") else putString("custom_theme_id", themeId)
            }
            .apply()
    }

    private fun persistThemePref(
        mode: ThemeMode,
        userId: String = sessionBindingFlow.value.userId
    ) {
        UserSessionManager.scopedPrefs(app, "astra_prefs", userId)
            .edit()
            .putString("theme_mode", mode.name)
            .apply()
    }

    fun toggleHydrationReminders(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateHydrationReminders(enabled)
            val app = getApplication<AstraApplication>()
            if (enabled) {
                HydrationReminderWorker.schedule(app)
            } else {
                HydrationReminderWorker.cancel(app)
            }
        }
    }

    fun toggleMealReminders(enabled: Boolean) {
        aiPrefs.setMealRemindersEnabled(enabled)
        if (enabled) {
            MealReminderWorker.schedule(app)
        } else {
            MealReminderWorker.cancel(app)
        }
        scheduleCloudPushForActiveUser()
    }

    fun toggleWorkoutReminders(enabled: Boolean) {
        aiPrefs.setWorkoutRemindersEnabled(enabled)
        if (enabled) {
            WorkoutReminderWorker.scheduleDaily(app, hour = 18, minute = 0)
        } else {
            WorkoutReminderWorker.cancel(app)
        }
        scheduleCloudPushForActiveUser()
    }

    fun logWeight(
        weightKg: Double,
        note: String = "",
        epochDay: Long = selectedDayFlow.value,
        photoBytes: ByteArray? = null
    ) {
        viewModelScope.launch {
            val savedPath = photoBytes?.let {
                AstraMediaHelper.saveWeightPhotoBytes(getApplication(), it)
            }.orEmpty()
            repo.logWeight(weightKg, epochDay, note, savedPath)
        }
    }

    fun updateWeightEntry(
        existing: WeightLogEntity,
        weightKg: Double,
        epochDay: Long,
        note: String,
        newPhotoBytes: ByteArray? = null,
        clearPhoto: Boolean = false
    ) {
        viewModelScope.launch {
            val newPath = newPhotoBytes?.let {
                AstraMediaHelper.saveWeightPhotoBytes(getApplication(), it)
            }.orEmpty()
            repo.updateWeight(existing, weightKg, epochDay, note, newPath, clearPhoto)
        }
    }

    fun deleteWeight(log: WeightLogEntity) {
        viewModelScope.launch { repo.deleteWeight(log) }
    }

    fun shiftProgressPeriod(delta: Int) {
        val step = when (progressRangeOptionFlow.value) {
            ReportRangeOption.WEEK -> 7L
            ReportRangeOption.TWO_WEEKS -> 14L
            ReportRangeOption.MONTH -> 30L
            ReportRangeOption.DAY -> 1L
        }
        progressAnchorEpochDayFlow.value += (delta * step)
    }

    fun setProgressRangeOption(option: ReportRangeOption) {
        progressRangeOptionFlow.value = option
    }

    fun selectProgressWeekContaining(epochDay: Long) {
        progressAnchorEpochDayFlow.value = epochDay
    }

    fun setCaloriesChartMode(mode: CaloriesChartMode) {
        caloriesChartModeFlow.value = mode
    }

    fun saveNutritionGoalForDay(
        effectiveEpochDay: Long,
        calorieTarget: Int,
        carbsPct: Int,
        fatPct: Int,
        proteinPct: Int,
        fiberTargetG: Double? = null,
        sugarTargetG: Double? = null,
        sodiumTargetMg: Int? = null,
        saturatedFatTargetG: Double? = null,
        cholesterolTargetMg: Double? = null
    ) {
        val safeKcal = calorieTarget.coerceIn(800, 10_000)
        val totalPct = (carbsPct + fatPct + proteinPct).coerceAtLeast(1)
        val normC = ((carbsPct.toDouble() / totalPct) * 100.0).roundToInt()
        val normF = ((fatPct.toDouble() / totalPct) * 100.0).roundToInt()
        val normP = (100 - normC - normF).coerceAtLeast(0)
        val cG = ((safeKcal * (normC / 100.0)) / 4.0).roundToInt()
        val fG = ((safeKcal * (normF / 100.0)) / 9.0).roundToInt()
        val pG = ((safeKcal * (normP / 100.0)) / 4.0).roundToInt()
        viewModelScope.launch {
            repo.saveNutritionGoalHistory(
                NutritionGoalHistoryEntity(
                    effectiveEpochDay = effectiveEpochDay,
                    calorieTarget = safeKcal,
                    proteinTargetG = pG,
                    carbsTargetG = cG,
                    fatTargetG = fG,
                    proteinPct = normP,
                    carbsPct = normC,
                    fatPct = normF,
                    fiberTargetG = fiberTargetG,
                    sugarTargetG = sugarTargetG,
                    sodiumTargetMg = sodiumTargetMg,
                    saturatedFatTargetG = saturatedFatTargetG,
                    cholesterolTargetMg = cholesterolTargetMg,
                    isEstimate = 0
                )
            )
        }
    }

    fun setMeasurementsMetric(metric: MeasurementsMetric) {
        measurementsMetricFlow.value = metric
    }

    fun setMeasurementsRange(range: MeasurementsRange) {
        measurementsRangeFlow.value = range
    }

    fun shiftMeasurementsPeriod(delta: Int) {
        val step = measurementsRangeFlow.value.days?.toLong() ?: 30L
        measurementsAnchorEpochDayFlow.value += (delta * step)
    }

    fun logManualSteps(epochDay: Long, steps: Int) {
        viewModelScope.launch {
            repo.logManualSteps(epochDay, steps)
        }
    }

    fun clearStepsForDay(epochDay: Long) {
        viewModelScope.launch {
            repo.clearStepsForDay(epochDay)
        }
    }

    fun exportNutritionProgressCsv(): String {
        val state = uiState.value
        val report = state.nutritionPeriodReport ?: return ""
        return NutritionCalculations.buildNutritionProgressCsv(report, state.caloriesChartMode)
    }

    fun exportMeasurementsCsv(): String {
        val state = uiState.value
        val end = state.measurementsAnchorEpochDay
        val start = when (val days = state.measurementsRange.days) {
            null -> {
                val minW = state.rawWeights.minOfOrNull { it.dateEpochDay }
                val minS = state.stepsLogs.minOfOrNull { it.dateEpochDay }
                listOfNotNull(minW, minS, end - 29L).minOrNull() ?: (end - 29L)
            }
            else -> end - (days.toLong() - 1L)
        }
        val effectiveEnd = if (state.measurementsRange == MeasurementsRange.ALL) {
            listOfNotNull(
                end,
                state.rawWeights.maxOfOrNull { it.dateEpochDay },
                state.stepsLogs.maxOfOrNull { it.dateEpochDay }
            ).maxOrNull() ?: end
        } else {
            end
        }
        return NutritionCalculations.buildMeasurementsCsv(
            metric = state.measurementsMetric,
            startEpochDay = start,
            endEpochDay = effectiveEnd,
            weights = state.rawWeights,
            stepsLogs = state.stepsLogs
        )
    }

    fun logFoodItem(
        item: FoodItemEntity,
        mealType: MealType,
        servings: Double,
        epochDay: Long = selectedDayFlow.value
    ) {
        val dedupKey = "${epochDay}_${mealType.name}_${item.id}_${item.name}_${servings}"
        val now = System.currentTimeMillis()
        val prev = quickAddDedupMap[dedupKey] ?: 0L
        if (now - prev < 500L) return
        quickAddDedupMap[dedupKey] = now

        viewModelScope.launch {
            repo.logFoodItem(item, mealType, servings, epochDay)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun updateFoodLogPortion(
        log: FoodLogEntity,
        newServings: Double,
        newMealType: MealType = log.mealType
    ) {
        viewModelScope.launch {
            repo.updateFoodLogPortion(log, newServings, newMealType)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun restoreFoodLog(log: FoodLogEntity) {
        viewModelScope.launch {
            repo.restoreFoodLog(log)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun copyMealToDestination(
        sourceEpochDay: Long,
        sourceMealType: MealType,
        targetEpochDay: Long,
        targetMealType: MealType
    ) {
        viewModelScope.launch {
            repo.copyMealToDestination(sourceEpochDay, sourceMealType, targetEpochDay, targetMealType)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun clearMealForDay(epochDay: Long, mealType: MealType) {
        viewModelScope.launch {
            repo.clearMealForDay(epochDay, mealType)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun saveSavedMeal(draft: SavedMealDraft) {
        viewModelScope.launch {
            repo.saveSavedMeal(draft)
        }
    }

    fun logSavedMeal(
        savedMeal: SavedMealWithItems,
        mealType: MealType,
        epochDay: Long = selectedDayFlow.value,
        scaleFactor: Double = 1.0
    ) {
        viewModelScope.launch {
            repo.logSavedMeal(savedMeal, epochDay, mealType, scaleFactor)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun deleteSavedMeal(meal: SavedMealEntity) {
        viewModelScope.launch { repo.deleteSavedMeal(meal) }
    }

    fun saveAuthoredRecipe(
        draft: AuthoredRecipeDraft,
        logToMeal: MealType? = null,
        epochDay: Long = selectedDayFlow.value,
        servingsToLog: Double = 1.0
    ) {
        viewModelScope.launch {
            val catalogFood = repo.saveAuthoredRecipe(draft)
            if (logToMeal != null) {
                repo.logFoodItem(catalogFood, logToMeal, servingsToLog, epochDay)
                PlannerWidgetUpdater.refreshAll(getApplication())
            } else {
            }
        }
    }

    fun deleteAuthoredRecipe(recipeWithIngredients: AuthoredRecipeWithIngredients) {
        viewModelScope.launch { repo.deleteAuthoredRecipe(recipeWithIngredients) }
    }

    fun saveCustomFood(
        draft: CustomFoodDraft,
        logToMeal: MealType? = null,
        epochDay: Long = selectedDayFlow.value,
        servingsToLog: Double = 1.0
    ) {
        viewModelScope.launch {
            val food = repo.saveCustomFood(draft)
            if (logToMeal != null) {
                repo.logFoodItem(food, logToMeal, servingsToLog, epochDay)
                PlannerWidgetUpdater.refreshAll(getApplication())
            } else {
            }
        }
    }

    fun logQuickFood(
        name: String,
        mealType: MealType,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        epochDay: Long = selectedDayFlow.value
    ) {
        viewModelScope.launch {
            repo.logQuickFood(name, mealType, calories, proteinG, carbsG, fatG, epochDay)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun updateWaterTargetMl(targetMl: Int) {
        val clamped = targetMl.coerceIn(500, 10_000)
        aiPrefs.setWaterTargetOverrideMl(clamped)
        waterTargetOverrideFlow.value = clamped
        scheduleCloudPushForActiveUser()
        viewModelScope.launch {
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun logExerciseEnergy(
        title: String,
        caloriesBurned: Int,
        durationMinutes: Int = 30,
        epochDay: Long = selectedDayFlow.value
    ) {
        viewModelScope.launch {
            repo.logExerciseEnergy(epochDay, title, caloriesBurned, durationMinutes)
        }
    }

    fun deleteExerciseEnergy(entry: ExerciseEnergyEntity) {
        viewModelScope.launch { repo.deleteExerciseEnergy(entry) }
    }

    fun saveCustomRecipeAndLog(
        name: String,
        servingLabel: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        ingredientsNote: String,
        mealType: MealType?,
        localPhotoPath: String = ""
    ) {
        viewModelScope.launch {
            val id = repo.saveCustomRecipe(
                name = name,
                servingLabel = servingLabel,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG,
                fiberG = fiberG,
                ingredientsNote = ingredientsNote,
                localPhotoPath = localPhotoPath
            )
            if (mealType != null) {
                repo.logFoodItem(
                    FoodItemEntity(
                        id = id,
                        name = name.trim(),
                        category = "Custom Recipes",
                        servingLabel = servingLabel.trim().ifEmpty { "1 serving" },
                        servingGrams = 100,
                        calories = calories,
                        proteinG = proteinG,
                        carbsG = carbsG,
                        fatG = fatG,
                        fiberG = fiberG,
                        isIndianFood = true,
                        isCustomRecipe = true,
                        ingredientsNote = ingredientsNote,
                        source = "CUSTOM_RECIPE",
                        localPhotoPath = localPhotoPath
                    ),
                    mealType = mealType,
                    servings = 1.0,
                    epochDay = selectedDayFlow.value
                )
                PlannerWidgetUpdater.refreshAll(getApplication())
            }
        }
    }

    fun searchOnlineFoods(query: String) {
        val q = query.trim()
        onlineSearchJob?.cancel()
        if (q.length < 2) {
            onlineFoodResultsFlow.value = emptyList()
            onlineSearchErrorFlow.value = null
            searchingOnlineFoodsFlow.value = activeNutritionLookupCount > 0
            return
        }
        onlineSearchJob = viewModelScope.launch {
            activeNutritionLookupCount++
            searchingOnlineFoodsFlow.value = true
            onlineSearchErrorFlow.value = null
            try {
                when (val outcome = repo.searchOnlineFoodsDetailed(q, usdaApiKeyFlow.value)) {
                    is OnlineSearchOutcome.Success -> {
                        if (!coroutineContext.isActive) return@launch
                        onlineFoodResultsFlow.value = outcome.items
                        if (outcome.items.isEmpty()) {
                            onlineSearchErrorFlow.value = "No online matches found for \"$q\""
                        }
                    }
                    is OnlineSearchOutcome.Error -> {
                        if (!coroutineContext.isActive) return@launch
                        onlineFoodResultsFlow.value = emptyList()
                        onlineSearchErrorFlow.value = outcome.message
                    }
                }
            } finally {
                activeNutritionLookupCount = (activeNutritionLookupCount - 1).coerceAtLeast(0)
                searchingOnlineFoodsFlow.value = activeNutritionLookupCount > 0
            }
        }
    }

    fun clearOnlineFoodSearch() {
        onlineSearchJob?.cancel()
        onlineFoodResultsFlow.value = emptyList()
        onlineSearchErrorFlow.value = null
        searchingOnlineFoodsFlow.value = activeNutritionLookupCount > 0
    }

    fun lookupBarcode(
        barcode: String,
        targetEpochDay: Long = selectedDayFlow.value,
        targetMealType: MealType = MealType.SNACK
    ) {
        scannedFoodFlow.value = null
        scannedFoodTargetDayFlow.value = targetEpochDay
        scannedFoodTargetMealFlow.value = targetMealType
        scannedFoodLookupErrorFlow.value = null
        scannedNotFoundBarcodeFlow.value = null
        viewModelScope.launch {
            activeNutritionLookupCount++
            searchingOnlineFoodsFlow.value = true
            try {
                when (val res = repo.lookupOrFetchBarcodeDetailed(barcode)) {
                    is BarcodeLookupOutcome.Found -> {
                        scannedFoodFlow.value = res.item
                    }
                    is BarcodeLookupOutcome.NotFound -> {
                        scannedNotFoundBarcodeFlow.value = res.barcode
                        scannedFoodLookupErrorFlow.value = "Product ${res.barcode} not found in database."
                    }
                    is BarcodeLookupOutcome.Error -> {
                        scannedNotFoundBarcodeFlow.value = res.barcode
                        scannedFoodLookupErrorFlow.value = res.message
                    }
                }
            } finally {
                activeNutritionLookupCount = (activeNutritionLookupCount - 1).coerceAtLeast(0)
                searchingOnlineFoodsFlow.value = activeNutritionLookupCount > 0
            }
        }
    }

    fun clearScannedFood() {
        scannedFoodFlow.value = null
        scannedFoodLookupErrorFlow.value = null
        scannedNotFoundBarcodeFlow.value = null
    }

    fun downloadExerciseDemo(exercise: ExerciseEntity) {
        viewModelScope.launch {
            repo.cacheExerciseDemo(getApplication(), exercise)
        }
    }

    fun deleteCustomRecipe(item: FoodItemEntity) {
        viewModelScope.launch { repo.deleteCustomFoodItem(item) }
    }

    fun deleteFoodLog(log: FoodLogEntity) {
        viewModelScope.launch {
            repo.deleteFoodLog(log)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun logWater(amountMl: Int, label: String, epochDay: Long = selectedDayFlow.value) {
        viewModelScope.launch {
            repo.logWater(amountMl, label, epochDay)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun deleteWaterLog(log: WaterLogEntity) {
        viewModelScope.launch {
            repo.deleteWaterLog(log)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun openNewRoutineEditor() {
        routineEditorDraftFlow.value = RoutineEditorDraft()
    }

    fun openEditRoutineEditor(routine: RoutineWithExercises) {
        val catalogById = uiState.value.exercises.associateBy { it.id }
        val sortedExercises = routine.exercises.sortedBy { it.exercise.position }
        routineEditorDraftFlow.value = RoutineEditorDraft(
            editingPlanId = routine.plan.id,
            title = routine.plan.name,
            subtitle = routine.plan.subtitle,
            isHomeFriendly = routine.plan.isHomeFriendly,
            scheduleDays = com.astra.app.data.model.parseScheduleDaysCsv(routine.plan.scheduleDaysCsv),
            exercises = sortedExercises.mapIndexed { idx, exWithSets ->
                val ex = exWithSets.exercise
                val catalog = ex.exerciseId?.let { catalogById[it] }
                    ?: com.astra.app.data.model.ExerciseFuzzyMatcher.resolve(ex.nameSnapshot, uiState.value.exercises)
                val sets = exWithSets.sets.sortedBy { it.position }
                RoutineExerciseDraft(
                    clientId = ex.id.takeIf { it > 0L } ?: (System.nanoTime() + idx),
                    exerciseId = catalog?.id ?: ex.exerciseId,
                    nameSnapshot = ex.nameSnapshot,
                    muscleGroup = catalog?.muscleGroup ?: MuscleGroup.CHEST,
                    equipmentSnapshot = catalog?.equipment.orEmpty(),
                    gifUrl = catalog?.gifUrl.orEmpty(),
                    localGifPath = catalog?.localGifPath.orEmpty(),
                    restSeconds = ex.restSeconds,
                    note = ex.note,
                    repMode = ex.repMode,
                    sets = if (sets.isEmpty()) {
                        listOf(RoutineSetDraft(clientId = System.nanoTime() + idx))
                    } else {
                        sets.mapIndexed { sIdx, s ->
                            RoutineSetDraft(
                                clientId = s.id.takeIf { it > 0L } ?: (System.nanoTime() + sIdx),
                                kg = s.kg,
                                repsMin = s.repsMin,
                                repsMax = s.repsMax
                            )
                        }
                    }
                )
            }
        )
    }

    fun updateRoutineEditorDraft(draft: RoutineEditorDraft) {
        routineEditorDraftFlow.value = draft
    }

    fun dismissRoutineEditor() {
        routineEditorDraftFlow.value = null
    }

    fun saveRoutineEditorDraft(onSaved: () -> Unit = {}) {
        val draft = routineEditorDraftFlow.value ?: return
        viewModelScope.launch {
            runCatching {
                repo.saveRoutineDraft(draft)
            }.onSuccess {
                routineEditorDraftFlow.value = null
                onSaved()
            }
        }
    }

    fun createCustomExercise(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: String,
        formCue: String,
        onCreated: (ExerciseEntity) -> Unit
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val created = repo.createCustomExercise(name, muscleGroup, equipment, formCue)
            onCreated(created)
        }
    }

    fun repairUnlinkedRoutineExercise(routineExerciseId: Long, chosen: ExerciseEntity) {
        viewModelScope.launch {
            repo.repairUnlinkedRoutineExercise(routineExerciseId, chosen)
        }
    }

    fun startWorkout(
        title: String,
        plan: WorkoutPlanEntity? = null,
        onSessionReady: () -> Unit = {}
    ) {
        if (workoutStartingFlow.value) return
        workoutStartingFlow.value = true
        viewModelScope.launch {
            try {
                when (
                    val res = repo.startWorkoutTransaction(
                        title = title,
                        planId = plan?.id,
                        epochDay = LocalDate.now().toEpochDay(),
                        replaceMode = WorkoutReplaceMode.NONE
                    )
                ) {
                    is StartWorkoutResult.Started,
                    is StartWorkoutResult.ResumedExisting -> {
                        pendingWorkoutConflictFlow.value = null
                        onSessionReady()
                    }
                    is StartWorkoutResult.ConflictActiveSession -> {
                        pendingWorkoutConflictFlow.value = PendingWorkoutStartConflict(
                            newTitle = title,
                            newPlanId = plan?.id,
                            activeSessionTitle = res.existing.title
                        )
                    }
                }
            } finally {
                workoutStartingFlow.value = false
            }
        }
    }

    fun resolveWorkoutConflict(
        mode: WorkoutReplaceMode,
        onSessionReady: () -> Unit = {}
    ) {
        val conflict = pendingWorkoutConflictFlow.value ?: return
        pendingWorkoutConflictFlow.value = null
        if (mode == WorkoutReplaceMode.NONE) {
            onSessionReady()
            return
        }
        viewModelScope.launch {
            workoutStartingFlow.value = true
            try {
                repo.startWorkoutTransaction(
                    title = conflict.newTitle,
                    planId = conflict.newPlanId,
                    epochDay = LocalDate.now().toEpochDay(),
                    replaceMode = mode
                )
                stopTimerJobOnly()
                onSessionReady()
            } finally {
                workoutStartingFlow.value = false
            }
        }
    }

    fun dismissWorkoutConflict() {
        pendingWorkoutConflictFlow.value = null
    }

    fun addExerciseToActiveSession(exercise: ExerciseEntity) {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.addExerciseToSession(session.id, exercise)
        }
    }

    fun removeSessionExercise(sessionExerciseId: Long) {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.removeSessionExercise(session.id, sessionExerciseId)
        }
    }

    fun moveSessionExercise(sessionExerciseId: Long, delta: Int) {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.moveSessionExercise(session.id, sessionExerciseId, delta)
        }
    }

    fun updateSessionExerciseRest(sessionExerciseId: Long, restSeconds: Int?) {
        viewModelScope.launch {
            repo.updateSessionExerciseRest(sessionExerciseId, restSeconds)
        }
    }

    fun updateSessionExerciseNote(sessionExerciseId: Long, note: String) {
        viewModelScope.launch {
            repo.updateSessionExerciseNote(sessionExerciseId, note)
        }
    }

    fun addSetToSessionExercise(sessionExerciseId: Long) {
        viewModelScope.launch {
            repo.addSetToSessionExercise(sessionExerciseId)
        }
    }

    fun deleteSessionSetRow(sessionSetId: Long) {
        viewModelScope.launch {
            repo.deleteSessionSetRow(sessionSetId)
        }
    }

    fun updateSessionSetDraft(sessionSetId: Long, draftKgText: String, draftRepsText: String) {
        viewModelScope.launch {
            repo.updateSessionSetDraft(sessionSetId, draftKgText, draftRepsText)
        }
    }

    fun toggleSessionSetCompletion(sessionSetId: Long, targetCompleted: Boolean? = null) {
        viewModelScope.launch {
            when (val res = repo.toggleSessionSetCompletion(sessionSetId, targetCompleted)) {
                is ToggleSessionSetResult.Completed -> {
                    val restSec = res.restSeconds
                    if (restSec != null && restSec > 0) {
                        startRestTimer(restSec, exerciseId = findExerciseIdForSessionSet(sessionSetId))
                    }
                }
                ToggleSessionSetResult.InvalidInput,
                ToggleSessionSetResult.Unchecked,
                ToggleSessionSetResult.AlreadyCompleted -> Unit
            }
        }
    }

    private fun findExerciseIdForSessionSet(sessionSetId: Long): Long? {
        return uiState.value.activeSessionExercises.firstOrNull { group ->
            group.sets.any { it.id == sessionSetId }
        }?.exercise?.id
    }

    suspend fun getLastSetForExercise(exerciseId: Long): WorkoutSetEntity? =
        repo.getLastSetForExercise(exerciseId)

    fun saveWorkoutPlan(
        name: String,
        subtitle: String,
        exerciseNames: List<String>,
        isHomeFriendly: Boolean
    ) {
        viewModelScope.launch {
            repo.saveWorkoutPlan(name, subtitle, exerciseNames, isHomeFriendly)
        }
    }

    fun deleteWorkoutPlan(plan: WorkoutPlanEntity) {
        viewModelScope.launch {
            repo.deleteWorkoutPlan(plan)
        }
    }

    fun dismissWorkoutCelebration() {
        _celebrationSummary.value = null
    }

    fun saveAndCompleteWorkoutSession(
        title: String,
        notes: String,
        completedAtMillis: Long,
        dateEpochDay: Long,
        gymName: String?,
        photoUri: android.net.Uri?,
        onSavedTransition: () -> Unit = {}
    ) {
        val snapshotState = uiState.value
        val session = snapshotState.activeSession ?: return
        val sessionSetsSnapshot = snapshotState.activeSessionSets
        val userId = sessionBindingFlow.value.userId
        val activeRepo = repo
        val currentAuth = authState.value

        viewModelScope.launch {
            val (savedSession, totalCompletedCount) = activeRepo.finishWorkoutSessionDetails(
                session = session,
                title = title,
                notes = notes,
                dateEpochDay = dateEpochDay,
                startedAt = session.startedAt,
                completedAt = completedAtMillis,
                gymName = gymName,
                ownerUserId = userId
            )

            plannedQueueFlow.value = emptyList()
            stopTimerJobOnly()

            val totalVolumeKg = sessionSetsSnapshot.sumOf { it.weightKg * it.reps }
            val durationMinutes = ((completedAtMillis - savedSession.startedAt) / 60_000L)
                .toInt()
                .coerceAtLeast(1)
            val topExerciseLabel = sessionSetsSnapshot
                .groupBy { it.exerciseName }
                .maxByOrNull { (_, sets) -> sets.sumOf { it.weightKg * it.reps } }
                ?.let { (name, sets) ->
                    val best = sets.maxByOrNull { it.weightKg * it.reps }
                    if (best != null && best.weightKg > 0.0) {
                        "$name · ${best.weightKg} kg × ${best.reps}"
                    } else {
                        "$name · ${sets.size} sets"
                    }
                }
            val prSets = sessionSetsSnapshot.filter { it.isPersonalRecord }
            val prHighlights = prSets.map { s ->
                if (s.prDetail.isNotBlank()) "${s.exerciseName} (${s.prDetail})" else s.exerciseName
            }.distinct()

            val authName = (currentAuth as? AuthState.Authenticated)?.name
                ?: snapshotState.profile?.name
                ?: "ASTRA"
            val authEmail = (currentAuth as? AuthState.Authenticated)?.email
            val handle = WorkoutCelebrationFormatter.deriveUserHandle(authName, authEmail)

            val allowPhoto = AstraAccessGuards.isWorkoutPhotoAllowed(currentAuth, userId)
            val effectivePhotoUri = if (allowPhoto) photoUri else null
            val localPhotoFile = if (effectivePhotoUri != null) {
                val staged = WorkoutPhotoStorage.saveLocalWorkoutPhoto(
                    context = app,
                    userId = userId,
                    sessionId = savedSession.id,
                    sourceUri = effectivePhotoUri
                )
                if (staged != null) {
                    activeRepo.updateSessionPhotoMetadata(
                        sessionId = savedSession.id,
                        ownerUserId = userId,
                        photoLocalPath = staged.absolutePath,
                        photoRemoteUrl = null,
                        photoSyncStatus = com.astra.app.data.remote.PhotoSyncStatus.PENDING
                    )
                }
                staged
            } else null

            _celebrationSummary.value = WorkoutCelebrationSummary(
                sessionId = savedSession.id,
                title = savedSession.title,
                notes = savedSession.notes,
                durationMinutes = durationMinutes,
                totalVolumeKg = totalVolumeKg,
                totalSets = sessionSetsSnapshot.size,
                completedWorkoutsCount = totalCompletedCount.coerceAtLeast(1),
                gymName = savedSession.gymName,
                photoLocalPath = localPhotoFile?.absolutePath,
                photoUriString = effectivePhotoUri?.toString(),
                topExerciseLabel = topExerciseLabel,
                prCount = prSets.size,
                prHighlights = prHighlights,
                handle = handle,
                completedAtMillis = completedAtMillis
            )
            onSavedTransition()

            if (localPhotoFile != null) {
                app.applicationScope.launch {
                    WorkoutPhotoStorage.uploadLocalPhotoToSupabase(
                        repository = activeRepo,
                        userId = userId,
                        sessionId = savedSession.id,
                        localFile = localPhotoFile
                    )
                }
            }
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun finishActiveWorkout(notes: String = "") {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.finishWorkoutSession(session, notes)
            plannedQueueFlow.value = emptyList()
            stopTimerJobOnly()
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun discardActiveWorkout() {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.deleteWorkoutSession(session)
            plannedQueueFlow.value = emptyList()
            stopTimerJobOnly()
        }
    }

    fun deleteWorkoutSession(session: WorkoutSessionEntity) {
        viewModelScope.launch { repo.deleteWorkoutSession(session) }
    }

    fun startRestTimer(seconds: Int, exerciseId: Long? = null) {
        val safeSec = seconds.coerceIn(10, 600)
        val deadline = System.currentTimeMillis() + safeSec * 1000L
        timerTotalFlow.value = safeSec
        timerExerciseIdFlow.value = exerciseId
        uiState.value.activeSession?.let { active ->
            viewModelScope.launch {
                repo.updateSessionRestTimer(active.id, exerciseId, deadline)
            }
        }
        resumeTimerWithDeadline(exerciseId, deadline)
    }

    private fun resumeTimerWithDeadline(exerciseId: Long?, deadlineMs: Long) {
        timerJob?.cancel()
        timerExerciseIdFlow.value = exerciseId
        val initialRem = ((deadlineMs - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
        if (initialRem <= 0) {
            stopTimerJobOnly()
            return
        }
        if (initialRem > timerTotalFlow.value) {
            timerTotalFlow.value = initialRem
        }
        timerRemainingFlow.value = initialRem
        timerRunningFlow.value = true
        timerJob = viewModelScope.launch {
            while (true) {
                val rem = ((deadlineMs - System.currentTimeMillis() + 999L) / 1000L).toInt()
                if (rem <= 0) {
                    timerRemainingFlow.value = 0
                    timerRunningFlow.value = false
                    timerExerciseIdFlow.value = null
                    uiState.value.activeSession?.let { active ->
                        repo.updateSessionRestTimer(active.id, null, null)
                    }
                    break
                }
                timerRemainingFlow.value = rem
                delay(500L)
            }
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val active = uiState.value.activeSession
        val currentDeadline = active?.restTimerDeadlineMs
        val currentRem = if (currentDeadline != null) {
            ((currentDeadline - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
        } else {
            timerRemainingFlow.value
        }
        val updated = (currentRem + deltaSeconds).coerceAtLeast(0)
        if (updated == 0) {
            stopRestTimer()
            return
        }
        val newDeadline = System.currentTimeMillis() + updated * 1000L
        if (updated > timerTotalFlow.value) {
            timerTotalFlow.value = updated
        }
        val exId = timerExerciseIdFlow.value ?: active?.restTimerExerciseId
        if (active != null) {
            viewModelScope.launch {
                repo.updateSessionRestTimer(active.id, exId, newDeadline)
            }
        }
        resumeTimerWithDeadline(exId, newDeadline)
    }

    fun stopRestTimer() {
        stopTimerJobOnly()
        uiState.value.activeSession?.let { active ->
            viewModelScope.launch {
                repo.updateSessionRestTimer(active.id, null, null)
            }
        }
    }

    private fun stopTimerJobOnly() {
        timerJob?.cancel()
        timerRunningFlow.value = false
        timerRemainingFlow.value = 0
        timerExerciseIdFlow.value = null
    }

    suspend fun exportJsonString(): String = repo.exportAllDataJson()

    suspend fun importJsonBackup(rawJson: String): Result<String> {
        val result = repo.importAllDataJson(rawJson)
        return result
    }

    suspend fun exportWeeklyCsvString(): String =
        repo.exportWeeklySummaryCsv(LocalDate.now().toEpochDay())

    fun computeReportRecordCounts(timeframe: com.astra.app.data.reports.AstraReportTimeframe): com.astra.app.data.reports.ReportRecordCounts {
        val snap = uiState.value
        return com.astra.app.data.reports.ReportAnalyticsBuilder.computeRecordCounts(
            timeframe = timeframe,
            foodLogs = snap.allFoodLogs,
            waterLogs = snap.allWaterLogs,
            workoutSessions = snap.workoutSessions,
            sleepLogs = snap.sleepLogs,
            weightLogs = snap.rawWeights
        )
    }

    suspend fun generatePdfReport(
        reportType: com.astra.app.data.reports.AstraReportType,
        timeframe: com.astra.app.data.reports.AstraReportTimeframe
    ): Result<com.astra.app.data.reports.GeneratedPdfReport> = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        runCatching {
            val app = getApplication<AstraApplication>()
            val binding = sessionBindingFlow.value
            val db = binding.database
            val userId = binding.userId
            val userPrefs = AiPreferences(app, userId)
            val currentAuth = authState.value
            val profile = db.profileDao().getProfileOnce()
            val userName = (currentAuth as? AuthState.Authenticated)?.name
                ?: profile?.name
                ?: "ASTRA Athlete"
            val userEmail = (currentAuth as? AuthState.Authenticated)?.email.orEmpty()

            val snapshot = com.astra.app.data.reports.ReportAnalyticsBuilder.build(
                reportType = reportType,
                timeframe = timeframe,
                userName = userName,
                userEmail = userEmail,
                profile = profile,
                weightUnit = userPrefs.getWeightUnit(),
                calorieTargetOverride = userPrefs.getCalorieTargetOverride(),
                proteinTargetOverride = userPrefs.getProteinTargetOverride(),
                waterTargetOverrideMl = userPrefs.getWaterTargetOverrideMl(),
                foodLogs = db.nutritionDao().getAllFoodLogsOnce(),
                waterLogs = db.hydrationDao().getAllWaterLogsOnce(),
                weightLogs = db.weightDao().getAllOnce(),
                workoutSessions = db.workoutDao().getAllSessionsOnce(),
                workoutSets = db.workoutDao().getAllSetsOnce(),
                personalRecords = db.workoutDao().observePersonalRecords().first(),
                sleepLogs = db.wellnessDao().getAllSleepLogsOnce(),
                habits = db.wellnessDao().getAllHabitsOnce(),
                habitLogs = db.wellnessDao().getAllHabitLogsOnce()
            )
            com.astra.app.data.reports.AstraPdfReportGenerator.generate(
                context = app,
                snapshot = snapshot,
                userId = userId
            )
        }
    }

    fun saveJournalEntry(entryType: JournalType, prompt: String, content: String) {
        viewModelScope.launch {
            repo.saveJournalEntry(selectedDayFlow.value, entryType, prompt, content)
        }
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) {
        viewModelScope.launch { repo.deleteJournalEntry(entry) }
    }

    fun logSleep(
        durationHours: Double,
        qualityRating: Int,
        bedtimeLabel: String,
        wakeTimeLabel: String,
        factors: List<String>,
        note: String
    ) {
        viewModelScope.launch {
            repo.logSleep(
                epochDay = selectedDayFlow.value,
                durationHours = durationHours,
                qualityRating = qualityRating,
                bedtimeLabel = bedtimeLabel,
                wakeTimeLabel = wakeTimeLabel,
                factors = factors,
                note = note
            )
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun deleteSleepLog(log: SleepLogEntity) {
        viewModelScope.launch { repo.deleteSleepLog(log) }
    }

    fun syncAutoDetectedSleep(daysBack: Int = 8) {
        if (authState.value is AuthState.Authenticated && !_cloudSyncOnSignInResolved.value) {
            return
        }
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val app = getApplication<AstraApplication>()
                val estimates = com.astra.app.data.wellness.SleepInferenceManager.syncRecentNights(
                    context = app,
                    daysBack = daysBack
                )
                if (estimates.isEmpty()) return@launch
                val activeBinding = sessionBindingFlow.value
                val savedCount = activeBinding.repository.upsertAutoDetectedNights(estimates)
                val today = LocalDate.now().toEpochDay()
                if (savedCount > 0 && estimates.any { it.targetEpochDay == today }) {
                    com.astra.app.data.model.DockBadgeEventStore.getInstance(app)
                        .markSleepReportReady(today)
                }
                if (savedCount > 0) {
                    PlannerWidgetUpdater.refreshAll(app)
                }
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                android.util.Log.w("AstraViewModel", "Auto-detected sleep sync skipped", t)
            }
        }
    }

    fun updateSleepSettings(targetHours: Double, windDownEnabled: Boolean) {
        viewModelScope.launch {
            repo.updateSleepSettings(targetHours, windDownEnabled)
            val app = getApplication<AstraApplication>()
            val profile = uiState.value.profile
            if (windDownEnabled) {
                WindDownReminderWorker.scheduleDaily(
                    app,
                    profile?.windDownHour ?: 22,
                    profile?.windDownMinute ?: 0
                )
            } else {
                WindDownReminderWorker.cancel(app)
            }
        }
    }

    fun addHabit(title: String, routineTime: RoutineTime, stackAnchor: String) {
        viewModelScope.launch {
            repo.addHabit(title, routineTime, stackAnchor)
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch { repo.deleteHabit(habit) }
    }

    fun toggleHabitToday(habitId: Long) {
        viewModelScope.launch {
            repo.toggleHabitForDay(habitId, selectedDayFlow.value)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun addTask(title: String, priority: TaskPriority, dueEpochDay: Long?) {
        saveTaskDraft(
            TaskDraftInput(
                title = title,
                priority = priority,
                dueEpochDay = dueEpochDay
            )
        )
    }

    fun saveTaskDraft(draft: TaskDraftInput) {
        viewModelScope.launch {
            val saved = repo.saveTaskDraft(draft) ?: return@launch
            TaskReminderScheduler.scheduleOrCancelForTask(getApplication(), saved)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch {
            val updated = repo.toggleTask(task)
            TaskReminderScheduler.scheduleOrCancelForTask(getApplication(), updated)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun restoreTask(task: TaskEntity) {
        viewModelScope.launch {
            val restored = repo.restoreTask(task)
            TaskReminderScheduler.scheduleOrCancelForTask(getApplication(), restored)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun toggleTaskFlag(task: TaskEntity) {
        viewModelScope.launch {
            repo.toggleTaskFlag(task)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            TaskReminderScheduler.cancelForTask(getApplication(), task.id)
            repo.deleteTask(task)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun toggleTaskSubTask(subTask: TaskSubTaskEntity) {
        viewModelScope.launch {
            repo.toggleTaskSubTask(subTask)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun addTaskSubTask(taskId: Long, title: String) {
        viewModelScope.launch {
            repo.addTaskSubTask(taskId, title)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun deleteTaskSubTask(subTask: TaskSubTaskEntity) {
        viewModelScope.launch {
            repo.deleteTaskSubTask(subTask)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun bulkCompleteTasks(taskIds: List<Long>, completed: Boolean) {
        viewModelScope.launch {
            repo.bulkCompleteTasks(taskIds, completed)
            val app = getApplication<AstraApplication>()
            if (completed) {
                taskIds.forEach { TaskReminderScheduler.cancelForTask(app, it) }
            } else {
                TaskReminderScheduler.cancelAllAndReschedulePending(app)
            }
            PlannerWidgetUpdater.refreshAll(app)
        }
    }

    fun bulkFlagTasks(taskIds: List<Long>, flagged: Boolean) {
        viewModelScope.launch {
            repo.bulkFlagTasks(taskIds, flagged)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun bulkMoveTasksCategory(taskIds: List<Long>, categoryId: Long?) {
        viewModelScope.launch {
            repo.bulkMoveTasksCategory(taskIds, categoryId)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun bulkDeleteTasks(taskIds: List<Long>) {
        viewModelScope.launch {
            val app = getApplication<AstraApplication>()
            taskIds.forEach { TaskReminderScheduler.cancelForTask(app, it) }
            repo.bulkDeleteTasks(taskIds)
            PlannerWidgetUpdater.refreshAll(app)
        }
    }

    fun createTaskCategory(name: String, colorHex: String = "#006AB9") {
        viewModelScope.launch {
            repo.createTaskCategory(name, colorHex)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun renameTaskCategory(category: TaskCategoryEntity, newName: String) {
        viewModelScope.launch {
            repo.renameTaskCategory(category, newName)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun deleteTaskCategory(categoryId: Long, reassignToCategoryId: Long?) {
        viewModelScope.launch {
            repo.deleteTaskCategory(categoryId, reassignToCategoryId)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun setTaskSortOption(option: TaskSortOption) {
        aiPrefs.setTaskSortOption(option)
        taskSortOptionFlow.value = option
        scheduleCloudPushForActiveUser()
    }

    fun setShowTaskSubtasks(show: Boolean) {
        aiPrefs.setShowTaskSubtasks(show)
        showTaskSubtasksFlow.value = show
        scheduleCloudPushForActiveUser()
    }

    fun dismissTaskReminderBanner() {
        aiPrefs.setTaskReminderBannerDismissed(true)
        taskReminderBannerDismissedFlow.value = true
    }

    fun addGoal(
        title: String,
        category: GoalCategory,
        targetEpochDay: Long?,
        notes: String,
        initialSubTasks: List<String>
    ) {
        viewModelScope.launch {
            repo.addGoal(title, category, targetEpochDay, notes, initialSubTasks)
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch { repo.deleteGoal(goal) }
    }

    fun addGoalSubTask(goalId: Long, title: String) {
        viewModelScope.launch { repo.addGoalSubTask(goalId, title) }
    }

    fun toggleGoalSubTask(subTask: GoalSubTaskEntity) {
        viewModelScope.launch { repo.toggleGoalSubTask(subTask) }
    }

    fun deleteGoalSubTask(subTask: GoalSubTaskEntity) {
        viewModelScope.launch { repo.deleteGoalSubTask(subTask) }
    }

    fun startFocusTimer(minutes: Int, label: String, isBreak: Boolean = false) {
        focusTimerJob?.cancel()
        val safeSec = (minutes.coerceIn(1, 120)) * 60
        focusTotalFlow.value = safeSec
        focusRemainingFlow.value = safeSec
        focusLabelFlow.value = label.trim().ifEmpty { if (isBreak) "Break" else "Deep Focus" }
        focusIsBreakFlow.value = isBreak
        focusRunningFlow.value = true

        focusTimerJob = viewModelScope.launch {
            while (focusRemainingFlow.value > 0) {
                delay(1_000L)
                focusRemainingFlow.value -= 1
            }
            focusRunningFlow.value = false
            if (!isBreak) {
                repo.logFocusSession(
                    epochDay = LocalDate.now().toEpochDay(),
                    label = focusLabelFlow.value,
                    durationMinutes = minutes
                )
                PlannerWidgetUpdater.refreshAll(getApplication())
            } else {
            }
        }
    }

    fun stopFocusTimer() {
        focusTimerJob?.cancel()
        focusRunningFlow.value = false
        focusRemainingFlow.value = 0
    }

    fun deleteFocusSession(session: FocusSessionEntity) {
        viewModelScope.launch {
            repo.deleteFocusSession(session)
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun addQuickNote(content: String) {
        viewModelScope.launch { repo.addQuickNote(content) }
    }

    fun togglePinQuickNote(note: QuickNoteEntity) {
        viewModelScope.launch { repo.togglePinQuickNote(note) }
    }

    fun deleteQuickNote(note: QuickNoteEntity) {
        viewModelScope.launch { repo.deleteQuickNote(note) }
    }

    fun saveGeminiApiKey(key: String) {
        val cleaned = key.trim()
        aiPrefs.setApiKey(cleaned)
        geminiApiKeyFlow.value = cleaned
    }

    fun saveUsdaApiKey(key: String) {
        val cleaned = key.trim()
        aiPrefs.setUsdaApiKey(cleaned)
        usdaApiKeyFlow.value = cleaned
    }

    fun setMiniPlayerEnabled(enabled: Boolean) {
        aiPrefs.setMiniPlayerEnabled(enabled)
        miniPlayerEnabledFlow.value = enabled
        scheduleCloudPushForActiveUser()
    }

    private fun loadRecoveryPlanChecks(userId: String): Map<Long, Set<String>> {
        val prefs = UserSessionManager.scopedPrefs(app, "astra_recovery_plan", userId)
        val result = mutableMapOf<Long, Set<String>>()
        for ((key, value) in prefs.all) {
            if (key.startsWith("done_") && value is Set<*>) {
                val epochDay = key.removePrefix("done_").toLongOrNull() ?: continue
                result[epochDay] = value.filterIsInstance<String>().toSet()
            }
        }
        return result
    }

    fun toggleRecoveryPlanItem(epochDay: Long, itemId: String) {
        val userId = sessionBindingFlow.value.userId
        val prefs = UserSessionManager.scopedPrefs(app, "astra_recovery_plan", userId)
        val currentMap = recoveryPlanChecksFlow.value
        val existing = currentMap[epochDay].orEmpty()
        val updated = if (itemId in existing) existing - itemId else existing + itemId
        recoveryPlanChecksFlow.value = currentMap + (epochDay to updated)
        prefs.edit().apply {
            if (updated.isEmpty()) remove("done_$epochDay")
            else putStringSet("done_$epochDay", updated)
        }.apply()
    }

    fun setNextRoutineOverride(epochDay: Long, overrideValue: String?) {
        val userId = sessionBindingFlow.value.userId
        RecoveryProtocolStore.setRoutineOverride(app, userId, epochDay, overrideValue)
        scheduleCloudPushForActiveUser()
    }

    fun toggleProtocolManualStep(epochDay: Long, phase: String, stepId: String) {
        val userId = sessionBindingFlow.value.userId
        RecoveryProtocolStore.toggleManualCheckoff(app, userId, epochDay, phase, stepId)
        scheduleCloudPushForActiveUser()
    }

    fun resolveProtocolMiss(epochDay: Long, phaseKey: String, stepId: String, status: String) {
        val userId = sessionBindingFlow.value.userId
        RecoveryProtocolStore.setResolvedMiss(app, userId, epochDay, phaseKey, stepId, status)
        scheduleCloudPushForActiveUser()
    }

    fun syncHealthConnect(date: LocalDate = LocalDate.ofEpochDay(selectedDayFlow.value)) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            runCatching {
                HealthConnectManager.syncForeground(
                    context = getApplication(),
                    date = date,
                    onSaveSleepNights = { nights ->
                        sessionBindingFlow.value.repository.upsertHealthConnectSleepSessions(nights)
                    }
                )
            }
        }
    }

    fun dismissMusicPrompt() {
        aiPrefs.setMusicPromptDismissed(true)
        musicPromptDismissedFlow.value = true
    }

    fun selectMusicProvider(provider: MusicProvider) {
        musicPrefs.setPreferredProvider(provider)
        preferredMusicPackageFlow.value = provider.packageName
        rememberMusicChoiceFlow.value = true
        MediaPlaybackController.setPreferredPackage(provider.packageName, getApplication())
        scheduleCloudPushForActiveUser()
    }

    fun setRememberMusicChoice(remember: Boolean) {
        aiPrefs.setRememberMusicProvider(remember)
        rememberMusicChoiceFlow.value = remember
        if (remember) {
            preferredMusicPackageFlow.value?.let { aiPrefs.setPreferredMusicPackage(it) }
        } else {
            aiPrefs.setPreferredMusicPackage(null)
        }
        scheduleCloudPushForActiveUser()
    }

    fun clearRememberedMusicProvider() {
        aiPrefs.setRememberMusicProvider(false)
        aiPrefs.setPreferredMusicPackage(null)
        rememberMusicChoiceFlow.value = false
        preferredMusicPackageFlow.value = null
        MediaPlaybackController.setPreferredPackage(null, getApplication())
        scheduleCloudPushForActiveUser()
    }

    fun switchActiveMediaSession(packageName: String) {
        preferredMusicPackageFlow.value = packageName
        if (rememberMusicChoiceFlow.value && MusicProvider.fromPackageName(packageName) != null) {
            aiPrefs.setPreferredMusicPackage(packageName)
        }
        MediaPlaybackController.setPreferredPackage(packageName, getApplication())
    }

    fun updateAiServerStatus(online: Boolean, model: String) {
        aiConnectionOnlineFlow.value = online
        if (model.isNotBlank()) aiActiveModelFlow.value = model
        if (online) aiFallbackReasonFlow.value = ""
    }

    fun askAiCoach(prompt: String) {
        if (!AstraAccessGuards.isAiCoachAllowed(authState.value)) {
            return
        }
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || aiBusyFlow.value) return
        val snapshot = uiState.value

        viewModelScope.launch {
            repo.addAiMessage("user", trimmed)
            aiBusyFlow.value = true
            aiStreamingReplyFlow.value = ""
            aiStatusMessageFlow.value = "Analyzing your data..."
            aiFallbackReasonFlow.value = ""
            try {
                val serverCfg = aiServerConfig.settings.value
                var handledBySelfHosted = false
                if (serverCfg.useSelfHostedAi && serverCfg.serverBaseUrl.isNotBlank()) {
                    val contextJson = AstraContextSnapshotBuilder.build(snapshot)
                    val history = snapshot.aiMessages.takeLast(10).map { it.role to it.content }
                    when (
                        val res = AstraAiClient.chat(
                            baseUrl = serverCfg.serverBaseUrl,
                            message = trimmed,
                            conversationHistory = history,
                            userContext = contextJson,
                            onStatus = { st -> aiStatusMessageFlow.value = st },
                            onTokenDelta = { delta -> aiStreamingReplyFlow.value += delta }
                        )
                    ) {
                        is AstraChatOutcome.Success -> {
                            handledBySelfHosted = true
                            aiConnectionOnlineFlow.value = true
                            aiFallbackReasonFlow.value = ""
                            val msgId = repo.addAiMessage("assistant", res.payload.replyMarkdown, "ASTRA AI")
                            aiPayloadStore.savePayload(msgId, res.payload)
                            aiPayloadsFlow.value = aiPayloadStore.getAll()
                            scheduleCloudPushForActiveUser()
                        }
                        is AstraChatOutcome.FallbackOffline -> {
                            aiStreamingReplyFlow.value = ""
                            aiConnectionOnlineFlow.value = false
                            aiFallbackReasonFlow.value = AstraAiClient.formatShortFailureReason(res.reason)
                        }
                    }
                } else {
                    aiFallbackReasonFlow.value = if (!serverCfg.useSelfHostedAi) "Self-hosted disabled" else "Server URL empty"
                }

                if (!handledBySelfHosted) {
                    val reasonNote = aiFallbackReasonFlow.value
                    val fallbackSourceLabel = if (reasonNote.isNotBlank()) {
                        "Offline Local Mode ($reasonNote)"
                    } else {
                        "Offline Local Mode"
                    }
                    val key = geminiApiKeyFlow.value
                    if (key.isNotBlank()) {
                        aiStatusMessageFlow.value = "Querying Gemini fallback..."
                        val system = "You are ASTRA Coach, a practical personal fitness, nutrition, and wellness coach. " +
                            "Keep advice concise, actionable, and grounded strictly in the user's logged metrics below. " +
                            "Never diagnose medical conditions."
                        val context = SmartCoachEngine.buildCoachContext(snapshot)
                        val fullPrompt = "User Context:\n$context\nQuestion: $trimmed"
                        when (val res = GeminiApiClient.generateText(key, system, fullPrompt)) {
                            is GeminiResult.Success -> repo.addAiMessage("assistant", res.text, "Gemini AI")
                            is GeminiResult.Error -> {
                                val fallback = SmartCoachEngine.generateOfflineCoachReply(trimmed, snapshot)
                                repo.addAiMessage(
                                    "assistant",
                                    fallback,
                                    fallbackSourceLabel
                                )
                            }
                        }
                    } else {
                        val reply = SmartCoachEngine.generateOfflineCoachReply(trimmed, snapshot)
                        repo.addAiMessage("assistant", reply, fallbackSourceLabel)
                    }
                }
            } finally {
                aiStatusMessageFlow.value = ""
                aiStreamingReplyFlow.value = ""
                aiBusyFlow.value = false
            }
        }
    }

    fun clearAiChat() {
        viewModelScope.launch {
            repo.clearAiMessages()
            aiPayloadStore.clearAll()
            aiPayloadsFlow.value = emptyMap()
            scheduleCloudPushForActiveUser()
        }
    }

    fun applyAiAction(messageId: Long, actionIndex: Int, rawActionJson: String) {
        val currentPayload = aiPayloadStore.getAll()[messageId]
        if (currentPayload != null && actionIndex in currentPayload.appliedActionIndices) {
            return
        }
        val actionKey = "msg_${messageId}_$actionIndex"
        if (!inFlightAiActions.add(actionKey)) return
        val parsedAction = AstraAiActionExecutor.parseAction(rawActionJson) ?: run {
            inFlightAiActions.remove(actionKey)
            return
        }
        val catalog = uiState.value.exercises
        viewModelScope.launch {
            try {
                val result = AstraAiActionExecutor.execute(
                    action = parsedAction,
                    repo = repo,
                    catalogExercises = catalog
                )
                if (result.success) {
                    syncAiActionSideEffects(parsedAction)
                    aiPayloadStore.markActionApplied(messageId, actionIndex)
                    aiPayloadsFlow.value = aiPayloadStore.getAll()
                    scheduleCloudPushForActiveUser()
                }
            } finally {
                inFlightAiActions.remove(actionKey)
            }
        }
    }

    fun dismissAiAction(messageId: Long, actionIndex: Int) {
        aiPayloadStore.markActionDismissed(messageId, actionIndex)
        aiPayloadsFlow.value = aiPayloadStore.getAll()
        scheduleCloudPushForActiveUser()
    }

    fun executeAdHocAiAction(rawActionJson: String) {
        val actionKey = "adhoc_${rawActionJson.hashCode()}"
        if (!inFlightAiActions.add(actionKey)) return
        val parsedAction = AstraAiActionExecutor.parseAction(rawActionJson) ?: run {
            inFlightAiActions.remove(actionKey)
            return
        }
        val catalog = uiState.value.exercises
        viewModelScope.launch {
            try {
                val result = AstraAiActionExecutor.execute(
                    action = parsedAction,
                    repo = repo,
                    catalogExercises = catalog
                )
                if (result.success) {
                    syncAiActionSideEffects(parsedAction)
                    scheduleCloudPushForActiveUser()
                }
            } finally {
                inFlightAiActions.remove(actionKey)
            }
        }
    }

    private suspend fun syncAiActionSideEffects(action: com.astra.app.data.ai.AstraProposedAction) {
        if (action is com.astra.app.data.ai.AstraProposedAction.UpdateMacroTargets) {
            aiPrefs.setCalorieTargetOverride(action.calories)
            aiPrefs.setProteinTargetOverride(action.proteinG)
            aiPrefs.setCarbsTargetOverride(action.carbsG)
            aiPrefs.setFatTargetOverride(action.fatsG)
            calorieOverrideFlow.value = action.calories
            proteinOverrideFlow.value = action.proteinG
            carbsOverrideFlow.value = action.carbsG
            fatOverrideFlow.value = action.fatsG
        }
        PlannerWidgetUpdater.refreshAll(getApplication())
    }

    fun parseNaturalLanguageMeal(
        input: String,
        targetEpochDay: Long = selectedDayFlow.value,
        fallbackMealType: MealType? = null,
        sourceRoute: String = "NUTRITION"
    ) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return
        val catalog = uiState.value.foodCatalog

        viewModelScope.launch {
            aiBusyFlow.value = true
            try {
                val key = geminiApiKeyFlow.value
                val parsedRaw = if (key.isNotBlank()) {
                    val system = "Parse food log text into strict JSON ONLY: " +
                        "{\"mealType\":\"BREAKFAST|LUNCH|DINNER|SNACK\",\"items\":[{\"name\":\"...\",\"servingLabel\":\"...\",\"servings\":1.0,\"calories\":100,\"proteinG\":5.0,\"carbsG\":15.0,\"fatG\":2.0}]}. " +
                        "Use realistic Indian home-cooked portions when applicable."
                    when (val res = GeminiApiClient.generateText(key, system, trimmed)) {
                        is GeminiResult.Success ->
                            SmartCoachEngine.parseGeminiMealJson(res.text, trimmed, catalog)
                                ?: SmartCoachEngine.parseNaturalLanguageMealOffline(trimmed, catalog)
                        is GeminiResult.Error ->
                            SmartCoachEngine.parseNaturalLanguageMealOffline(trimmed, catalog)
                    }
                } else {
                    SmartCoachEngine.parseNaturalLanguageMealOffline(trimmed, catalog)
                }
                val finalMeal = if (fallbackMealType != null && !Regex("\\b(breakfast|lunch|dinner|snack|snacks|morning|night)\\b", RegexOption.IGNORE_CASE).containsMatchIn(trimmed)) {
                    fallbackMealType
                } else {
                    parsedRaw.mealType
                }
                parsedMealFlow.value = parsedRaw.copy(
                    mealType = finalMeal,
                    targetEpochDay = targetEpochDay,
                    sourceRoute = sourceRoute
                )
            } finally {
                aiBusyFlow.value = false
            }
        }
    }

    fun dismissParsedMeal() {
        parsedMealFlow.value = null
    }

    fun confirmParsedMeal(mealType: MealType, items: List<com.astra.app.data.ai.ParsedMealEntry>) {
        val targetDay = parsedMealFlow.value?.targetEpochDay ?: selectedDayFlow.value
        val validItems = items.filter { it.name.isNotBlank() && it.calories > 0 }
        viewModelScope.launch {
            validItems.forEach { entry ->
                val catalogMatch = entry.matchedCatalogItem
                if (catalogMatch != null && NutritionCalculations.isSameScaledDouble(entry.calories.toDouble(), catalogMatch.calories * entry.servings)) {
                    repo.logFoodItem(catalogMatch, mealType, entry.servings, targetDay)
                } else {
                    repo.logQuickFood(
                        name = entry.name,
                        mealType = mealType,
                        calories = entry.calories,
                        proteinG = entry.proteinG,
                        carbsG = entry.carbsG,
                        fatG = entry.fatG,
                        epochDay = targetDay
                    )
                }
            }
            parsedMealFlow.value = null
            PlannerWidgetUpdater.refreshAll(getApplication())
            if (validItems.isNotEmpty()) {
            }
        }
    }

    fun analyzeFoodPhoto(
        jpegBytes: ByteArray,
        hint: String = "",
        targetEpochDay: Long = selectedDayFlow.value,
        targetMealType: MealType = MealType.LUNCH
    ) {
        viewModelScope.launch {
            aiBusyFlow.value = true
            try {
                val savedPath = AstraMediaHelper.saveRecipePhotoBytes(getApplication(), jpegBytes) ?: ""
                val key = geminiApiKeyFlow.value
                val estimate = if (key.isNotBlank()) {
                    when (val res = GeminiApiClient.analyzeFoodImage(key, jpegBytes, hint)) {
                        is GeminiResult.Success ->
                            SmartCoachEngine.parsePhotoEstimateJson(res.text)
                                ?: PhotoFoodEstimate(
                                    name = hint,
                                    servingLabel = "1 plate",
                                    calories = 0,
                                    proteinG = 0.0,
                                    carbsG = 0.0,
                                    fatG = 0.0,
                                    confidenceNote = "Could not parse AI response — enter food details manually below (no values invented).",
                                    isManualFallback = true
                                )
                        is GeminiResult.Error ->
                            PhotoFoodEstimate(
                                name = hint,
                                servingLabel = "1 plate",
                                calories = 0,
                                proteinG = 0.0,
                                carbsG = 0.0,
                                fatG = 0.0,
                                confidenceNote = "Gemini unavailable (${res.message}) — enter food details manually below.",
                                isManualFallback = true
                            )
                    }
                } else {
                    PhotoFoodEstimate(
                        name = hint,
                        servingLabel = "1 plate",
                        calories = 0,
                        proteinG = 0.0,
                        carbsG = 0.0,
                        fatG = 0.0,
                        confidenceNote = "No Gemini AI key configured — enter meal details manually below (no estimate invented).",
                        isManualFallback = true
                    )
                }
                photoEstimateFlow.value = estimate.copy(
                    targetEpochDay = targetEpochDay,
                    targetMealType = targetMealType,
                    localPhotoPath = savedPath
                )
            } finally {
                aiBusyFlow.value = false
            }
        }
    }

    fun dismissPhotoEstimate() {
        photoEstimateFlow.value = null
    }

    fun confirmPhotoEstimate(
        name: String,
        mealType: MealType,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ) {
        val current = photoEstimateFlow.value
        val targetDay = current?.targetEpochDay ?: selectedDayFlow.value
        val trimmed = name.trim()
        if (trimmed.isEmpty() || calories <= 0) return
        viewModelScope.launch {
            repo.logQuickFood(trimmed, mealType, calories, proteinG, carbsG, fatG, targetDay)
            photoEstimateFlow.value = null
            PlannerWidgetUpdater.refreshAll(getApplication())
        }
    }

    fun generateWeeklyAiInsights() {
        val snapshot = uiState.value
        viewModelScope.launch {
            aiBusyFlow.value = true
            try {
                val key = geminiApiKeyFlow.value
                if (key.isNotBlank()) {
                    val context = SmartCoachEngine.buildCoachContext(snapshot)
                    val system = "Generate exactly 3 concise bullet-point weekly coaching insights from the user's metrics. One sentence each, practical and encouraging."
                    when (val res = GeminiApiClient.generateText(key, system, context)) {
                        is GeminiResult.Success -> {
                            val lines = res.text.lines()
                                .map { it.trim().trimStart('•', '-', '*').trim() }
                                .filter { it.isNotBlank() }
                                .take(4)
                            aiWeeklyInsightsFlow.value = if (lines.isNotEmpty()) {
                                lines
                            } else {
                                SmartCoachEngine.generateOfflineWeeklyInsights(snapshot)
                            }
                        }
                        is GeminiResult.Error -> {
                            aiWeeklyInsightsFlow.value = SmartCoachEngine.generateOfflineWeeklyInsights(snapshot)
                        }
                    }
                } else {
                    aiWeeklyInsightsFlow.value = SmartCoachEngine.generateOfflineWeeklyInsights(snapshot)
                }
            } finally {
                aiBusyFlow.value = false
            }
        }
    }

    fun wipeAllData() {
        viewModelScope.launch {
            stopRestTimer()
            stopFocusTimer()
            plannedQueueFlow.value = emptyList()
            parsedMealFlow.value = null
            photoEstimateFlow.value = null
            aiWeeklyInsightsFlow.value = emptyList()
            aiPrefs.clear()
            geminiApiKeyFlow.value = ""
            usdaApiKeyFlow.value = ""
            val app = getApplication<AstraApplication>()
            uiState.value.tasks.forEach { TaskReminderScheduler.cancelForTask(app, it.id) }
            miniPlayerEnabledFlow.value = true
            musicPromptDismissedFlow.value = false
            preferredMusicPackageFlow.value = null
            rememberMusicChoiceFlow.value = false
            taskSortOptionFlow.value = TaskSortOption.DUE_DATE
            showTaskSubtasksFlow.value = true
            taskReminderBannerDismissedFlow.value = false
            waterTargetOverrideFlow.value = null
            weightUnitFlow.value = WeightUnit.KG
            heightUnitFlow.value = HeightUnit.CM
            weeklyWorkoutDaysTargetFlow.value = 4
            calorieOverrideFlow.value = null
            proteinOverrideFlow.value = null
            carbsOverrideFlow.value = null
            fatOverrideFlow.value = null
            val currentUserId = sessionBindingFlow.value.userId
            UserSessionManager.setProfileSetupCompleted(app, currentUserId, false)
            _profileSetupCompleted.value = false
            _profileSetupResolved.value = true
            MediaPlaybackController.setPreferredPackage(null, app)
            onlineFoodResultsFlow.value = emptyList()
            onlineSearchErrorFlow.value = null
            scannedFoodFlow.value = null
            scannedFoodLookupErrorFlow.value = null
            scannedNotFoundBarcodeFlow.value = null
            com.astra.app.ui.components.AstraMediaHelper.clearCachedMedia(app)
            HydrationReminderWorker.cancel(app)
            MealReminderWorker.cancel(app)
            WorkoutReminderWorker.cancel(app)
            WindDownReminderWorker.cancel(app)
            val today = LocalDate.now().toEpochDay()
            progressAnchorEpochDayFlow.value = today
            progressRangeOptionFlow.value = ReportRangeOption.WEEK
            caloriesChartModeFlow.value = CaloriesChartMode.NET
            measurementsMetricFlow.value = MeasurementsMetric.WEIGHT
            measurementsRangeFlow.value = MeasurementsRange.ONE_WEEK
            measurementsAnchorEpochDayFlow.value = today
            repo.wipeAllUserData()
            musicPrefs.resetToDefaults()
            com.astra.app.data.model.DockBadgeEventStore.getInstance(app).clearAll()
            persistThemePref(ThemeMode.LIGHT)
            customThemeIdFlow.value = null
            persistCustomThemePref(null)
            WidgetPrefs.clearAll(app)
            PlannerWidgetUpdater.refreshAll(app)
        }
    }

    fun deleteAccountAndData(onComplete: (Result<String>) -> Unit = {}) {
        viewModelScope.launch {
            stopRestTimer()
            stopFocusTimer()
            plannedQueueFlow.value = emptyList()
            parsedMealFlow.value = null
            photoEstimateFlow.value = null
            aiWeeklyInsightsFlow.value = emptyList()
            val app = getApplication<AstraApplication>()
            uiState.value.tasks.forEach { TaskReminderScheduler.cancelForTask(app, it.id) }
            com.astra.app.ui.components.AstraMediaHelper.clearCachedMedia(app)
            WidgetPrefs.clearAll(app)
            com.astra.app.data.model.DockBadgeEventStore.getInstance(app).clearAll()

            val result = AuthRepository.deleteAccountAndData(app)
            app.switchActiveUser(UserSessionManager.GUEST_USER_ID)
            reloadUserPreferenceFlows(UserSessionManager.GUEST_USER_ID)
            _cloudSyncOnSignInResolved.value = false
            _profileSetupCompleted.value = false
            _profileSetupResolved.value = false
            PlannerWidgetUpdater.refreshAll(app)
            onComplete(result)
        }
    }
}
