package com.astra.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.astra.app.AstraApplication
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.ai.GeminiApiClient
import com.astra.app.data.ai.GeminiResult
import com.astra.app.data.ai.ParsedMealResult
import com.astra.app.data.ai.PhotoFoodEstimate
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.entity.AiMessageEntity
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
import com.astra.app.data.local.entity.QuickNoteEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.GamificationCalculations
import com.astra.app.data.model.GamificationSummary
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HabitStats
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MealType
import com.astra.app.data.model.PersonalizedTargets
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.SleepSummary
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.model.WeeklyReport
import com.astra.app.data.model.WeightPoint
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.widget.AstraQuickWidgetProvider
import com.astra.app.worker.HydrationReminderWorker
import com.astra.app.worker.WindDownReminderWorker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
    val rawWeights: List<WeightLogEntity> = emptyList(),
    val smoothedWeights: List<WeightPoint> = emptyList(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val workoutPlans: List<WorkoutPlanEntity> = emptyList(),
    val workoutSessions: List<WorkoutSessionEntity> = emptyList(),
    val activeSession: WorkoutSessionEntity? = null,
    val activeSessionSets: List<WorkoutSetEntity> = emptyList(),
    val allSets: List<WorkoutSetEntity> = emptyList(),
    val plannedExerciseQueue: List<ExerciseEntity> = emptyList(),
    val restTimerRemainingSec: Int = 0,
    val restTimerTotalSec: Int = 90,
    val restTimerRunning: Boolean = false,
    val moodLogs: List<MoodLogEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val sleepLogs: List<SleepLogEntity> = emptyList(),
    val sleepSummary: SleepSummary = SleepSummary(0.0, 0.0, 0.0, 0),
    val habitStats: List<HabitStats> = emptyList(),
    val weeklyReport: WeeklyReport? = null,
    val tasks: List<TaskEntity> = emptyList(),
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
    val onlineFoodResults: List<FoodItemEntity> = emptyList(),
    val searchingOnlineFoods: Boolean = false,
    val scannedFoodItem: FoodItemEntity? = null,
    val pendingParsedMeal: ParsedMealResult? = null,
    val pendingPhotoEstimate: PhotoFoodEstimate? = null,
    val aiWeeklyInsights: List<String> = emptyList(),
    val bannerMessage: String? = null
) {
    val totalCalories: Int get() = foodLogs.sumOf { it.calories }
    val totalProteinG: Double get() = ((foodLogs.sumOf { it.proteinG }) * 10.0).roundToInt() / 10.0
    val totalCarbsG: Double get() = ((foodLogs.sumOf { it.carbsG }) * 10.0).roundToInt() / 10.0
    val totalFatG: Double get() = ((foodLogs.sumOf { it.fatG }) * 10.0).roundToInt() / 10.0
    val totalWaterMl: Int get() = waterLogs.sumOf { it.amountMl }
    val moodForSelectedDay: MoodLogEntity? get() = moodLogs.firstOrNull { it.dateEpochDay == selectedEpochDay }
    val sleepForSelectedDay: SleepLogEntity? get() = sleepLogs.firstOrNull { it.dateEpochDay == selectedEpochDay }
}

private data class CoreSlice(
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
    val sessions: List<WorkoutSessionEntity>,
    val activeSession: WorkoutSessionEntity?,
    val activeSets: List<WorkoutSetEntity>,
    val allSets: List<WorkoutSetEntity>
)

private data class TimerBannerSlice(
    val plannedQueue: List<ExerciseEntity>,
    val remainingSec: Int,
    val totalSec: Int,
    val running: Boolean,
    val banner: String?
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
    val tasks: List<TaskEntity>,
    val goals: List<GoalEntity>,
    val subTasks: List<GoalSubTaskEntity>,
    val focusSessions: List<FocusSessionEntity>,
    val quickNotes: List<QuickNoteEntity>,
    val allFoodLogs: List<FoodLogEntity>,
    val allWaterLogs: List<WaterLogEntity>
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
    val parsedMeal: ParsedMealResult?,
    val photoEstimate: PhotoFoodEstimate?,
    val weeklyInsights: List<String>
)

private data class NutritionSearchSlice(
    val onlineResults: List<FoodItemEntity>,
    val searching: Boolean,
    val scannedFood: FoodItemEntity?
)

@OptIn(ExperimentalCoroutinesApi::class)
class AstraViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as AstraApplication).repository
    private val aiPrefs = AiPreferences(application)
    private val selectedDayFlow = MutableStateFlow(LocalDate.now().toEpochDay())
    private val plannedQueueFlow = MutableStateFlow<List<ExerciseEntity>>(emptyList())
    private val timerRemainingFlow = MutableStateFlow(0)
    private val timerTotalFlow = MutableStateFlow(90)
    private val timerRunningFlow = MutableStateFlow(false)
    private val bannerFlow = MutableStateFlow<String?>(null)
    private val focusRemainingFlow = MutableStateFlow(0)
    private val focusTotalFlow = MutableStateFlow(25 * 60)
    private val focusRunningFlow = MutableStateFlow(false)
    private val focusLabelFlow = MutableStateFlow("Deep Focus")
    private val focusIsBreakFlow = MutableStateFlow(false)
    private val aiBusyFlow = MutableStateFlow(false)
    private val geminiApiKeyFlow = MutableStateFlow(aiPrefs.getApiKey())
    private val usdaApiKeyFlow = MutableStateFlow(aiPrefs.getUsdaApiKey())
    private val miniPlayerEnabledFlow = MutableStateFlow(aiPrefs.isMiniPlayerEnabled())
    private val onlineFoodResultsFlow = MutableStateFlow<List<FoodItemEntity>>(emptyList())
    private val searchingOnlineFoodsFlow = MutableStateFlow(false)
    private val scannedFoodFlow = MutableStateFlow<FoodItemEntity?>(null)
    private val parsedMealFlow = MutableStateFlow<ParsedMealResult?>(null)
    private val photoEstimateFlow = MutableStateFlow<PhotoFoodEstimate?>(null)
    private val aiWeeklyInsightsFlow = MutableStateFlow<List<String>>(emptyList())

    private var timerJob: Job? = null
    private var focusTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repo.ensureSeeded(getApplication())
        }
    }

    private val foodLogsForDay = selectedDayFlow.flatMapLatest { day ->
        repo.observeFoodLogsForDay(day)
    }

    private val waterLogsForDay = selectedDayFlow.flatMapLatest { day ->
        repo.observeWaterLogsForDay(day)
    }

    private val activeSessionSets = repo.activeSession.flatMapLatest { session ->
        if (session == null) flowOf(emptyList()) else repo.observeSetsForSession(session.id)
    }

    private val coreFlow = combine(
        repo.profile,
        selectedDayFlow,
        foodLogsForDay,
        repo.foodCatalog,
        waterLogsForDay,
        repo.allWeights
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        CoreSlice(
            profile = values[0] as UserProfileEntity?,
            epochDay = values[1] as Long,
            foodLogs = values[2] as List<FoodLogEntity>,
            foodCatalog = values[3] as List<FoodItemEntity>,
            waterLogs = values[4] as List<WaterLogEntity>,
            rawWeights = values[5] as List<WeightLogEntity>
        )
    }

    private val workoutFlow = combine(
        repo.exercises,
        repo.workoutPlans,
        repo.workoutSessions,
        repo.activeSession,
        activeSessionSets,
        repo.allSets
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        WorkoutSlice(
            exercises = values[0] as List<ExerciseEntity>,
            plans = values[1] as List<WorkoutPlanEntity>,
            sessions = values[2] as List<WorkoutSessionEntity>,
            activeSession = values[3] as WorkoutSessionEntity?,
            activeSets = values[4] as List<WorkoutSetEntity>,
            allSets = values[5] as List<WorkoutSetEntity>
        )
    }

    private val timerBannerFlow = combine(
        plannedQueueFlow,
        timerRemainingFlow,
        timerTotalFlow,
        timerRunningFlow,
        bannerFlow
    ) { queue, rem, total, running, banner ->
        TimerBannerSlice(queue, rem, total, running, banner)
    }

    private val recentFoodLogs = repo.observeFoodLogsSince(LocalDate.now().toEpochDay() - 6L)

    private val wellnessFlow = combine(
        repo.allMoodLogs,
        repo.journalEntries,
        repo.sleepLogs,
        repo.habits,
        repo.habitLogs,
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

    private val productivityFlow = combine(
        repo.tasks,
        repo.goals,
        repo.goalSubTasks,
        repo.focusSessions,
        repo.quickNotes,
        repo.allFoodLogs,
        repo.allWaterLogs
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        ProductivitySlice(
            tasks = values[0] as List<TaskEntity>,
            goals = values[1] as List<GoalEntity>,
            subTasks = values[2] as List<GoalSubTaskEntity>,
            focusSessions = values[3] as List<FocusSessionEntity>,
            quickNotes = values[4] as List<QuickNoteEntity>,
            allFoodLogs = values[5] as List<FoodLogEntity>,
            allWaterLogs = values[6] as List<WaterLogEntity>
        )
    }

    private val focusTimerFlow = combine(
        focusRemainingFlow,
        focusTotalFlow,
        focusRunningFlow,
        focusLabelFlow,
        focusIsBreakFlow
    ) { rem, total, running, label, isBreak ->
        FocusTimerSlice(rem, total, running, label, isBreak)
    }

    private val aiFlow = combine(
        repo.aiMessages,
        aiBusyFlow,
        geminiApiKeyFlow,
        usdaApiKeyFlow,
        miniPlayerEnabledFlow,
        parsedMealFlow,
        photoEstimateFlow,
        aiWeeklyInsightsFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        AiSlice(
            messages = values[0] as List<AiMessageEntity>,
            busy = values[1] as Boolean,
            apiKey = values[2] as String,
            usdaKey = values[3] as String,
            miniPlayerEnabled = values[4] as Boolean,
            parsedMeal = values[5] as ParsedMealResult?,
            photoEstimate = values[6] as PhotoFoodEstimate?,
            weeklyInsights = values[7] as List<String>
        )
    }

    private val nutritionSearchFlow = combine(
        onlineFoodResultsFlow,
        searchingOnlineFoodsFlow,
        scannedFoodFlow
    ) { results, searching, scanned ->
        NutritionSearchSlice(results, searching, scanned)
    }

    val uiState: StateFlow<AstraUiState> = combine(
        coreFlow,
        workoutFlow,
        timerBannerFlow,
        wellnessFlow,
        productivityFlow,
        focusTimerFlow,
        aiFlow,
        nutritionSearchFlow
    ) { values ->
        val core = values[0] as CoreSlice
        val workout = values[1] as WorkoutSlice
        val tb = values[2] as TimerBannerSlice
        val wellness = values[3] as WellnessSlice
        val prod = values[4] as ProductivitySlice
        val focus = values[5] as FocusTimerSlice
        val ai = values[6] as AiSlice
        val nutSearch = values[7] as NutritionSearchSlice

        val p = core.profile
        val targets = p?.let {
            HealthCalculations.computePersonalizedTargets(
                weightKg = it.currentWeightKg,
                heightCm = it.heightCm,
                age = it.age,
                gender = it.gender,
                activityLevel = it.activityLevel,
                goal = it.goal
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
        val logsByHabit = wellness.habitLogs.groupBy { it.habitId }
        val habitStats = wellness.habits.map { habit ->
            val days = logsByHabit[habit.id].orEmpty().map { it.dateEpochDay }.toSet()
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
            workoutSessions = workout.sessions,
            activeSession = workout.activeSession,
            activeSessionSets = workout.activeSets,
            allSets = workout.allSets,
            plannedExerciseQueue = tb.plannedQueue,
            restTimerRemainingSec = tb.remainingSec,
            restTimerTotalSec = tb.totalSec,
            restTimerRunning = tb.running,
            moodLogs = wellness.moodLogs,
            journalEntries = wellness.journalEntries,
            sleepLogs = wellness.sleepLogs,
            sleepSummary = sleepSummary,
            habitStats = habitStats,
            weeklyReport = weeklyReport,
            tasks = prod.tasks,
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
            onlineFoodResults = nutSearch.onlineResults,
            searchingOnlineFoods = nutSearch.searching,
            scannedFoodItem = nutSearch.scannedFood,
            pendingParsedMeal = ai.parsedMeal,
            pendingPhotoEstimate = ai.photoEstimate,
            aiWeeklyInsights = ai.weeklyInsights,
            bannerMessage = tb.banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AstraUiState(isLoading = true)
    )

    fun shiftSelectedDay(deltaDays: Long) {
        selectedDayFlow.value += deltaDays
    }

    fun selectToday() {
        selectedDayFlow.value = LocalDate.now().toEpochDay()
    }

    fun clearBanner() {
        bannerFlow.value = null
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
                themeMode = existing?.themeMode ?: ThemeMode.SYSTEM,
                hydrationRemindersEnabled = existing?.hydrationRemindersEnabled ?: false,
                sleepTargetHours = existing?.sleepTargetHours ?: 8.0,
                windDownRemindersEnabled = existing?.windDownRemindersEnabled ?: false,
                windDownHour = existing?.windDownHour ?: 22,
                windDownMinute = existing?.windDownMinute ?: 0
            )
            repo.saveProfile(profile, recordWeightIfEmpty = existing == null)
            bannerFlow.value = "Personalized targets updated"
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repo.updateThemeMode(mode)
        }
    }

    fun toggleHydrationReminders(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateHydrationReminders(enabled)
            val app = getApplication<AstraApplication>()
            if (enabled) {
                HydrationReminderWorker.schedule(app)
                bannerFlow.value = "Hydration reminders enabled (every 2 hrs, 8 AM–9 PM)"
            } else {
                HydrationReminderWorker.cancel(app)
                bannerFlow.value = "Hydration reminders turned off"
            }
        }
    }

    fun logWeight(weightKg: Double, note: String = "") {
        viewModelScope.launch {
            repo.logWeight(weightKg, selectedDayFlow.value, note)
            bannerFlow.value = "Logged ${String.format("%.1f", weightKg)} kg"
        }
    }

    fun deleteWeight(log: WeightLogEntity) {
        viewModelScope.launch { repo.deleteWeight(log) }
    }

    fun logFoodItem(item: FoodItemEntity, mealType: MealType, servings: Double) {
        viewModelScope.launch {
            repo.logFoodItem(item, mealType, servings, selectedDayFlow.value)
            AstraQuickWidgetProvider.refreshAll(getApplication())
        }
    }

    fun logQuickFood(
        name: String,
        mealType: MealType,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ) {
        viewModelScope.launch {
            repo.logQuickFood(name, mealType, calories, proteinG, carbsG, fatG, selectedDayFlow.value)
            AstraQuickWidgetProvider.refreshAll(getApplication())
        }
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
                AstraQuickWidgetProvider.refreshAll(getApplication())
            }
            bannerFlow.value = "Saved custom meal \"$name\""
        }
    }

    fun searchOnlineFoods(query: String) {
        val q = query.trim()
        if (q.length < 2) {
            onlineFoodResultsFlow.value = emptyList()
            return
        }
        viewModelScope.launch {
            searchingOnlineFoodsFlow.value = true
            try {
                val results = repo.searchOnlineFoods(q, usdaApiKeyFlow.value)
                onlineFoodResultsFlow.value = results
                if (results.isEmpty()) {
                    bannerFlow.value = "No online matches found for \"$q\""
                }
            } finally {
                searchingOnlineFoodsFlow.value = false
            }
        }
    }

    fun clearOnlineFoodSearch() {
        onlineFoodResultsFlow.value = emptyList()
    }

    fun lookupBarcode(barcode: String) {
        viewModelScope.launch {
            searchingOnlineFoodsFlow.value = true
            try {
                val found = repo.lookupOrFetchBarcode(barcode)
                if (found != null) {
                    scannedFoodFlow.value = found
                } else {
                    bannerFlow.value = "Product $barcode not found in Open Food Facts"
                }
            } finally {
                searchingOnlineFoodsFlow.value = false
            }
        }
    }

    fun clearScannedFood() {
        scannedFoodFlow.value = null
    }

    fun downloadExerciseDemo(exercise: ExerciseEntity) {
        viewModelScope.launch {
            val updated = repo.cacheExerciseDemo(getApplication(), exercise)
            bannerFlow.value = if (updated != null) {
                "Downloaded \"${exercise.name}\" for offline gym use"
            } else {
                "Could not download demo right now"
            }
        }
    }

    fun deleteCustomRecipe(item: FoodItemEntity) {
        viewModelScope.launch { repo.deleteCustomFoodItem(item) }
    }

    fun deleteFoodLog(log: FoodLogEntity) {
        viewModelScope.launch {
            repo.deleteFoodLog(log)
            AstraQuickWidgetProvider.refreshAll(getApplication())
        }
    }

    fun logWater(amountMl: Int, label: String) {
        viewModelScope.launch {
            repo.logWater(amountMl, label, selectedDayFlow.value)
            AstraQuickWidgetProvider.refreshAll(getApplication())
        }
    }

    fun deleteWaterLog(log: WaterLogEntity) {
        viewModelScope.launch {
            repo.deleteWaterLog(log)
            AstraQuickWidgetProvider.refreshAll(getApplication())
        }
    }

    fun startWorkout(title: String, plan: WorkoutPlanEntity? = null) {
        viewModelScope.launch {
            val existing = uiState.value.activeSession
            if (existing != null) {
                repo.finishWorkoutSession(existing)
            }
            repo.startWorkoutSession(title, LocalDate.now().toEpochDay())
            if (plan != null) {
                val allExercises = uiState.value.exercises
                val names = plan.exerciseNamesCsv.split(",").map { it.trim() }
                val matched = names.mapNotNull { name ->
                    allExercises.firstOrNull { it.name.equals(name, ignoreCase = true) }
                }
                plannedQueueFlow.value = matched
            } else {
                plannedQueueFlow.value = emptyList()
            }
        }
    }

    fun addExerciseToQueue(exercise: ExerciseEntity) {
        val current = plannedQueueFlow.value
        if (current.none { it.id == exercise.id }) {
            plannedQueueFlow.value = current + exercise
        }
    }

    fun removeExerciseFromQueue(exerciseId: Long) {
        plannedQueueFlow.value = plannedQueueFlow.value.filterNot { it.id == exerciseId }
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
            bannerFlow.value = "Routine \"$name\" saved"
        }
    }

    fun deleteWorkoutPlan(plan: WorkoutPlanEntity) {
        viewModelScope.launch {
            repo.deleteWorkoutPlan(plan)
            bannerFlow.value = "Routine deleted"
        }
    }

    fun logSet(
        exercise: ExerciseEntity,
        reps: Int,
        weightKg: Double,
        rpe: Double,
        autoStartRestSeconds: Int = 90
    ) {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            val nextSetNum = uiState.value.activeSessionSets.count { it.exerciseId == exercise.id } + 1
            val isPr = repo.logWorkoutSet(
                sessionId = session.id,
                exercise = exercise,
                setNumber = nextSetNum,
                reps = reps,
                weightKg = weightKg,
                rpe = rpe
            )
            if (isPr) {
                bannerFlow.value = "New Personal Record on ${exercise.name}!"
            }
            if (autoStartRestSeconds > 0) {
                startRestTimer(autoStartRestSeconds)
            }
        }
    }

    fun updateSet(set: WorkoutSetEntity, reps: Int, weightKg: Double) {
        viewModelScope.launch {
            repo.updateWorkoutSet(
                set.copy(
                    reps = reps.coerceAtLeast(1),
                    weightKg = weightKg.coerceAtLeast(0.0)
                )
            )
        }
    }

    fun deleteSet(set: WorkoutSetEntity) {
        viewModelScope.launch { repo.deleteWorkoutSet(set) }
    }

    fun finishActiveWorkout(notes: String = "") {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.finishWorkoutSession(session, notes)
            plannedQueueFlow.value = emptyList()
            stopRestTimer()
            bannerFlow.value = "Workout saved! Nice work."
        }
    }

    fun discardActiveWorkout() {
        val session = uiState.value.activeSession ?: return
        viewModelScope.launch {
            repo.deleteWorkoutSession(session)
            plannedQueueFlow.value = emptyList()
            stopRestTimer()
            bannerFlow.value = "Workout discarded"
        }
    }

    fun deleteWorkoutSession(session: WorkoutSessionEntity) {
        viewModelScope.launch { repo.deleteWorkoutSession(session) }
    }

    fun startRestTimer(seconds: Int) {
        timerJob?.cancel()
        val safeSec = seconds.coerceIn(10, 600)
        timerTotalFlow.value = safeSec
        timerRemainingFlow.value = safeSec
        timerRunningFlow.value = true
        timerJob = viewModelScope.launch {
            while (timerRemainingFlow.value > 0) {
                delay(1_000L)
                timerRemainingFlow.value -= 1
            }
            timerRunningFlow.value = false
            bannerFlow.value = "Rest timer complete — ready for next set"
        }
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val updated = (timerRemainingFlow.value + deltaSeconds).coerceAtLeast(0)
        timerRemainingFlow.value = updated
        if (updated > timerTotalFlow.value) {
            timerTotalFlow.value = updated
        }
        if (updated == 0) {
            stopRestTimer()
        }
    }

    fun stopRestTimer() {
        timerJob?.cancel()
        timerRunningFlow.value = false
        timerRemainingFlow.value = 0
    }

    suspend fun exportJsonString(): String = repo.exportAllDataJson()

    suspend fun exportWeeklyCsvString(): String =
        repo.exportWeeklySummaryCsv(LocalDate.now().toEpochDay())

    fun logMood(moodScore: Int, stressLevel: Int, energyLevel: Int, note: String) {
        viewModelScope.launch {
            repo.logMood(selectedDayFlow.value, moodScore, stressLevel, energyLevel, note)
            bannerFlow.value = "Mood check-in saved"
        }
    }

    fun deleteMoodLog(log: MoodLogEntity) {
        viewModelScope.launch { repo.deleteMoodLog(log) }
    }

    fun saveJournalEntry(entryType: JournalType, prompt: String, content: String) {
        viewModelScope.launch {
            repo.saveJournalEntry(selectedDayFlow.value, entryType, prompt, content)
            bannerFlow.value = "${entryType.label} entry saved"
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
            bannerFlow.value = "Sleep logged (${String.format("%.1f", durationHours)}h)"
        }
    }

    fun deleteSleepLog(log: SleepLogEntity) {
        viewModelScope.launch { repo.deleteSleepLog(log) }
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
                bannerFlow.value = "Evening wind-down reminder enabled (10:00 PM)"
            } else {
                WindDownReminderWorker.cancel(app)
                bannerFlow.value = "Evening wind-down reminder turned off"
            }
        }
    }

    fun addHabit(title: String, routineTime: RoutineTime, stackAnchor: String) {
        viewModelScope.launch {
            repo.addHabit(title, routineTime, stackAnchor)
            bannerFlow.value = "Habit added"
        }
    }

    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch { repo.deleteHabit(habit) }
    }

    fun toggleHabitToday(habitId: Long) {
        viewModelScope.launch {
            repo.toggleHabitForDay(habitId, selectedDayFlow.value)
        }
    }

    fun addTask(title: String, priority: TaskPriority, dueEpochDay: Long?) {
        viewModelScope.launch {
            repo.addTask(title, priority, dueEpochDay)
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch { repo.toggleTask(task) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repo.deleteTask(task) }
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
            bannerFlow.value = "Goal created"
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
                bannerFlow.value = "Focus session complete (+15 XP)!"
            } else {
                bannerFlow.value = "Break finished — ready for next focus block"
            }
        }
    }

    fun stopFocusTimer() {
        focusTimerJob?.cancel()
        focusRunningFlow.value = false
        focusRemainingFlow.value = 0
    }

    fun deleteFocusSession(session: FocusSessionEntity) {
        viewModelScope.launch { repo.deleteFocusSession(session) }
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
        bannerFlow.value = if (cleaned.isNotBlank()) "Gemini API key saved locally" else "Gemini API key cleared"
    }

    fun saveUsdaApiKey(key: String) {
        val cleaned = key.trim()
        aiPrefs.setUsdaApiKey(cleaned)
        usdaApiKeyFlow.value = cleaned
        bannerFlow.value = if (cleaned.isNotBlank()) "USDA API key saved locally" else "USDA API key cleared (using DEMO_KEY)"
    }

    fun setMiniPlayerEnabled(enabled: Boolean) {
        aiPrefs.setMiniPlayerEnabled(enabled)
        miniPlayerEnabledFlow.value = enabled
    }

    fun askAiCoach(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || aiBusyFlow.value) return
        val snapshot = uiState.value

        viewModelScope.launch {
            repo.addAiMessage("user", trimmed)
            aiBusyFlow.value = true
            try {
                val key = geminiApiKeyFlow.value
                if (key.isNotBlank()) {
                    val system = "You are ASTRA Coach, a practical personal fitness, Indian-diet nutrition, and wellness coach. " +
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
                                "$fallback\n\n(Gemini unavailable: ${res.message})",
                                "Offline Smart Coach"
                            )
                        }
                    }
                } else {
                    val reply = SmartCoachEngine.generateOfflineCoachReply(trimmed, snapshot)
                    repo.addAiMessage("assistant", reply, "Offline Smart Coach")
                }
            } finally {
                aiBusyFlow.value = false
            }
        }
    }

    fun clearAiChat() {
        viewModelScope.launch { repo.clearAiMessages() }
    }

    fun parseNaturalLanguageMeal(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return
        val catalog = uiState.value.foodCatalog

        viewModelScope.launch {
            aiBusyFlow.value = true
            try {
                val key = geminiApiKeyFlow.value
                val parsed = if (key.isNotBlank()) {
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
                parsedMealFlow.value = parsed
            } finally {
                aiBusyFlow.value = false
            }
        }
    }

    fun dismissParsedMeal() {
        parsedMealFlow.value = null
    }

    fun confirmParsedMeal(mealType: MealType, items: List<com.astra.app.data.ai.ParsedMealEntry>) {
        viewModelScope.launch {
            items.forEach { entry ->
                val catalogMatch = entry.matchedCatalogItem
                if (catalogMatch != null && entry.calories == (catalogMatch.calories * entry.servings).toInt()) {
                    repo.logFoodItem(catalogMatch, mealType, entry.servings, selectedDayFlow.value)
                } else {
                    repo.logQuickFood(
                        name = entry.name,
                        mealType = mealType,
                        calories = entry.calories,
                        proteinG = entry.proteinG,
                        carbsG = entry.carbsG,
                        fatG = entry.fatG,
                        epochDay = selectedDayFlow.value
                    )
                }
            }
            parsedMealFlow.value = null
            AstraQuickWidgetProvider.refreshAll(getApplication())
            bannerFlow.value = "Logged ${items.size} item(s) to ${mealType.label}"
        }
    }

    fun analyzeFoodPhoto(jpegBytes: ByteArray, hint: String = "") {
        viewModelScope.launch {
            aiBusyFlow.value = true
            try {
                val key = geminiApiKeyFlow.value
                val estimate = if (key.isNotBlank()) {
                    when (val res = GeminiApiClient.analyzeFoodImage(key, jpegBytes, hint)) {
                        is GeminiResult.Success ->
                            SmartCoachEngine.parsePhotoEstimateJson(res.text)
                                ?: PhotoFoodEstimate(
                                    name = hint.ifBlank { "Plate Meal" },
                                    servingLabel = "1 plate",
                                    calories = 420,
                                    proteinG = 18.0,
                                    carbsG = 52.0,
                                    fatG = 14.0,
                                    confidenceNote = "Could not parse AI response — edit values before logging."
                                )
                        is GeminiResult.Error ->
                            PhotoFoodEstimate(
                                name = hint.ifBlank { "Plate Meal" },
                                servingLabel = "1 plate",
                                calories = 420,
                                proteinG = 18.0,
                                carbsG = 52.0,
                                fatG = 14.0,
                                confidenceNote = "Gemini unavailable (${res.message}) — adjust estimate manually."
                            )
                    }
                } else {
                    PhotoFoodEstimate(
                        name = hint.ifBlank { "Home Plate Meal" },
                        servingLabel = "1 plate",
                        calories = 450,
                        proteinG = 18.0,
                        carbsG = 55.0,
                        fatG = 15.0,
                        confidenceNote = "Offline mode: add a Gemini API key in Settings for auto vision recognition, or edit values below."
                    )
                }
                photoEstimateFlow.value = estimate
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
        viewModelScope.launch {
            repo.logQuickFood(name, mealType, calories, proteinG, carbsG, fatG, selectedDayFlow.value)
            photoEstimateFlow.value = null
            AstraQuickWidgetProvider.refreshAll(getApplication())
            bannerFlow.value = "Logged \"$name\" to ${mealType.label}"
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
            miniPlayerEnabledFlow.value = true
            onlineFoodResultsFlow.value = emptyList()
            scannedFoodFlow.value = null
            val app = getApplication<AstraApplication>()
            com.astra.app.ui.components.AstraMediaHelper.clearCachedMedia(app)
            HydrationReminderWorker.cancel(app)
            WindDownReminderWorker.cancel(app)
            repo.wipeAllUserData()
            AstraQuickWidgetProvider.refreshAll(app)
        }
    }
}
