package com.astra.app

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.ThemeMode
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.MusicProvider
import com.astra.app.worker.TaskReminderWorker
import com.astra.app.ui.AstraViewModel
import com.astra.app.ui.components.ActiveWorkoutMiniBar
import com.astra.app.ui.components.NowPlayingMiniBar
import com.astra.app.ui.components.SecondaryIconButton
import com.astra.app.ui.components.WorkoutMusicSheet
import com.astra.app.ui.screens.AiCoachScreen
import com.astra.app.ui.screens.BodyMetricsScreen
import com.astra.app.ui.screens.ChangelogScreen
import com.astra.app.ui.screens.DashboardScreen
import com.astra.app.ui.screens.ElectricExperienceScreen
import com.astra.app.ui.screens.GamificationScreen
import com.astra.app.ui.screens.LogWorkoutScreen
import com.astra.app.ui.screens.NutritionScreen
import com.astra.app.ui.screens.NutritionSubSection
import com.astra.app.ui.screens.OnboardingScreen
import com.astra.app.ui.screens.PlanScreen
import com.astra.app.ui.screens.ProfileScreen
import com.astra.app.ui.screens.RoutineEditorScreen
import com.astra.app.ui.screens.WeeklyReportScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.widget.PlannerWidgetUpdater
import kotlinx.coroutines.launch

private enum class AstraTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    NUTRITION("Nutrition", Icons.Default.Restaurant),
    WORKOUTS("Workouts", Icons.Default.FitnessCenter),
    WELLNESS("Wellness", Icons.Default.DarkMode),
    PLAN("Plan", Icons.Default.CheckBox)
}

private enum class SecondaryScreen(val title: String) {
    PROFILE("Profile"),
    AI_COACH("AI Coach"),
    BODY_METRICS("Body & Targets"),
    WEEKLY_REPORT("Weekly Report"),
    BADGES("Milestones & Badges"),
    CHANGELOG("What's New"),
    ELECTRIC_EXPERIENCE("Electric Experience")
}

class MainActivity : ComponentActivity() {

    private var deepLinkState by mutableStateOf<PlannerWidgetUpdater.PlannerDeepLinkRequest?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        val savedPref = getSharedPreferences("astra_prefs", Context.MODE_PRIVATE)
            .getString("theme_mode", ThemeMode.LIGHT.name)
        val initialMode = runCatching { ThemeMode.valueOf(savedPref ?: ThemeMode.LIGHT.name) }
            .getOrDefault(ThemeMode.LIGHT)
        val osDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val initialDark = when (initialMode) {
            ThemeMode.SYSTEM -> osDark
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        window.setBackgroundDrawable(
            ColorDrawable(if (initialDark) 0xFF0A0A0C.toInt() else 0xFFEFF3F6.toInt())
        )
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = if (initialDark) {
                SystemBarStyle.dark(android.graphics.Color.BLACK)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            },
            navigationBarStyle = if (initialDark) {
                SystemBarStyle.dark(android.graphics.Color.BLACK)
            } else {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            }
        )
        deepLinkState = PlannerWidgetUpdater.extractDeepLink(intent)
        val openTab = if (intent?.getStringExtra(TaskReminderWorker.EXTRA_OPEN_TAB) == "PLAN") {
            AstraTab.PLAN
        } else {
            AstraTab.TODAY
        }
        setContent {
            AstraRoot(
                initialThemeMode = initialMode,
                initialTab = openTab,
                deepLinkRequest = deepLinkState,
                onConsumeDeepLink = { deepLinkState = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        PlannerWidgetUpdater.extractDeepLink(intent)?.let { req ->
            deepLinkState = req
        }
    }
}

@Composable
private fun AstraRoot(
    initialThemeMode: ThemeMode = ThemeMode.LIGHT,
    initialTab: AstraTab = AstraTab.TODAY,
    deepLinkRequest: PlannerWidgetUpdater.PlannerDeepLinkRequest? = null,
    onConsumeDeepLink: () -> Unit = {},
    viewModel: AstraViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val nowPlaying by MediaPlaybackController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val uiScope = androidx.compose.runtime.rememberCoroutineScope()
    var currentTab by rememberSaveable { mutableStateOf(initialTab) }
    var secondaryScreen by rememberSaveable { mutableStateOf<SecondaryScreen?>(null) }
    var secondaryReturnToRoot by rememberSaveable { mutableStateOf(false) }
    var nutritionSubSectionName by rememberSaveable { mutableStateOf(NutritionSubSection.TODAY.name) }
    var nutritionProgressTabName by rememberSaveable { mutableStateOf(ProgressSubTab.OVERVIEW.name) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }
    var isWorkoutLoggerExpanded by rememberSaveable { mutableStateOf(false) }
    var showWorkoutMusicSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deepLinkRequest?.token) {
        if (deepLinkRequest != null) {
            secondaryScreen = null
            currentTab = AstraTab.PLAN
        }
    }

    LaunchedEffect(state.activeSession?.id) {
        if (state.activeSession == null) {
            isWorkoutLoggerExpanded = false
        }
    }

    BackHandler(enabled = editingProfile || state.routineEditorDraft != null || isWorkoutLoggerExpanded || secondaryScreen != null) {
        when {
            editingProfile -> editingProfile = false
            state.routineEditorDraft != null -> viewModel.dismissRoutineEditor()
            isWorkoutLoggerExpanded -> isWorkoutLoggerExpanded = false
            secondaryScreen == SecondaryScreen.BODY_METRICS ||
                secondaryScreen == SecondaryScreen.WEEKLY_REPORT ||
                secondaryScreen == SecondaryScreen.BADGES ||
                secondaryScreen == SecondaryScreen.CHANGELOG ||
                secondaryScreen == SecondaryScreen.ELECTRIC_EXPERIENCE -> {
                secondaryScreen = if (secondaryReturnToRoot) null else SecondaryScreen.PROFILE
                if (secondaryReturnToRoot) secondaryReturnToRoot = false
            }
            else -> secondaryScreen = null
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                MediaPlaybackController.syncPermissionAndRefresh(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        MediaPlaybackController.syncPermissionAndRefresh(context)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    LaunchedEffect(state.profile?.themeMode) {
        val mode = state.profile?.themeMode ?: return@LaunchedEffect
        context.getSharedPreferences("astra_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("theme_mode", mode.name)
            .apply()
    }

    AstraTheme(themeMode = state.profile?.themeMode ?: initialThemeMode) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.profile == null || editingProfile -> {
                Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
                    OnboardingScreen(
                        existingProfile = state.profile,
                        onSave = { name, age, gender, height, weight, targetWeight, bf, activity, goal ->
                            viewModel.saveProfile(
                                name = name,
                                age = age,
                                gender = gender,
                                heightCm = height,
                                currentWeightKg = weight,
                                targetWeightKg = targetWeight,
                                bodyFatPercent = bf,
                                activityLevel = activity,
                                goal = goal
                            )
                            editingProfile = false
                        },
                        modifier = Modifier.padding(padding)
                    )
                }
            }
            else -> if (state.routineEditorDraft != null) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { padding ->
                    RoutineEditorScreen(
                        state = state,
                        draft = state.routineEditorDraft!!,
                        onDraftChange = viewModel::updateRoutineEditorDraft,
                        onCancel = viewModel::dismissRoutineEditor,
                        onSave = { viewModel.saveRoutineEditorDraft() },
                        onCreateCustomExercise = viewModel::createCustomExercise,
                        onDownloadExerciseDemo = viewModel::downloadExerciseDemo,
                        modifier = Modifier.padding(padding)
                    )
                }
            } else if (isWorkoutLoggerExpanded && state.activeSession != null) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { padding ->
                    LogWorkoutScreen(
                        state = state,
                        onMinimize = { isWorkoutLoggerExpanded = false },
                        onLoadLastSetForExercise = viewModel::getLastSetForExercise,
                        onAddExerciseToSession = viewModel::addExerciseToActiveSession,
                        onRemoveSessionExercise = viewModel::removeSessionExercise,
                        onMoveSessionExercise = viewModel::moveSessionExercise,
                        onUpdateSessionExerciseRest = viewModel::updateSessionExerciseRest,
                        onUpdateSessionExerciseNote = viewModel::updateSessionExerciseNote,
                        onAddSetToSessionExercise = viewModel::addSetToSessionExercise,
                        onDeleteSessionSetRow = viewModel::deleteSessionSetRow,
                        onUpdateSessionSetDraft = viewModel::updateSessionSetDraft,
                        onToggleSessionSetCompletion = viewModel::toggleSessionSetCompletion,
                        onCreateCustomExercise = viewModel::createCustomExercise,
                        onFinishWorkout = { notes ->
                            viewModel.finishActiveWorkout(notes)
                            isWorkoutLoggerExpanded = false
                        },
                        onDiscardWorkout = {
                            viewModel.discardActiveWorkout()
                            isWorkoutLoggerExpanded = false
                        },
                        onStartRestTimer = viewModel::startRestTimer,
                        onAdjustRestTimer = viewModel::adjustRestTimer,
                        onStopRestTimer = viewModel::stopRestTimer,
                        onDownloadExerciseDemo = viewModel::downloadExerciseDemo,
                        onOpenMusicSheet = { showWorkoutMusicSheet = true },
                        modifier = Modifier.padding(padding)
                    )
                }
            } else {
                val activeMiniExerciseName = remember(
                    state.activeSession,
                    state.activeSessionExercises,
                    state.activeSessionSets
                ) {
                    val ordered = state.activeSessionExercises.sortedBy { it.exercise.position }
                    val nextIncomplete = ordered.firstOrNull { grp -> grp.sets.any { !it.isCompleted } }
                    nextIncomplete?.exercise?.nameSnapshot
                        ?: ordered.lastOrNull()?.exercise?.nameSnapshot
                        ?: state.activeSessionSets.lastOrNull()?.exerciseName
                        ?: state.activeSession?.title.orEmpty()
                }
                val showMediaMiniBar = state.miniPlayerEnabled &&
                    nowPlaying.hasPermission &&
                    nowPlaying.hasActiveSession &&
                    (
                        nowPlaying.isPlaying ||
                            (secondaryScreen == null && currentTab == AstraTab.WORKOUTS)
                        )
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        Column {
                            val activeSession = state.activeSession
                            if (activeSession != null) {
                                ActiveWorkoutMiniBar(
                                    session = activeSession,
                                    currentExerciseName = activeMiniExerciseName,
                                    setsCount = state.activeSessionSets.size,
                                    onExpand = { isWorkoutLoggerExpanded = true },
                                    onDiscard = {
                                        viewModel.discardActiveWorkout()
                                        isWorkoutLoggerExpanded = false
                                    }
                                )
                            }
                            if (showMediaMiniBar) {
                                NowPlayingMiniBar(
                                    nowPlaying = nowPlaying,
                                    onTogglePlayPause = { MediaPlaybackController.togglePlayPause() },
                                    onNext = { MediaPlaybackController.skipNext() },
                                    onPrevious = { MediaPlaybackController.skipPrevious() },
                                    onGrantAccess = { MediaPlaybackController.openNotificationAccessSettings(context) },
                                    onOpenMusicSheet = { showWorkoutMusicSheet = true }
                                )
                            }
                            HorizontalDivider(color = AstraTheme.colors.navDivider, thickness = 0.5.dp)
                            NavigationBar(
                                containerColor = AstraTheme.colors.navBarBackground,
                                tonalElevation = 0.dp
                            ) {
                                AstraTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = secondaryScreen == null && currentTab == tab,
                                        onClick = {
                                            secondaryScreen = null
                                            currentTab = tab
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = if (AstraTheme.colors.isDark) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            unselectedIconColor = AstraTheme.colors.navInactive,
                                            unselectedTextColor = AstraTheme.colors.navInactive
                                        ),
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) }
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    val contentModifier = Modifier.padding(padding)
                    val activeSecondary = secondaryScreen
                    if (activeSecondary == SecondaryScreen.PROFILE) {
                        ProfileScreen(
                            state = state,
                            onBack = { secondaryScreen = null },
                            onEditProfile = { editingProfile = true },
                            onOpenBodyMetrics = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.BODY_METRICS
                            },
                            onOpenWeeklyReport = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.WEEKLY_REPORT
                            },
                            onOpenBadges = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.BADGES
                            },
                            onOpenChangelog = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.CHANGELOG
                            },
                            onOpenElectricExperience = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.ELECTRIC_EXPERIENCE
                            },
                            onOpenWorkouts = {
                                secondaryScreen = null
                                currentTab = AstraTab.WORKOUTS
                            },
                            onThemeModeChange = viewModel::setThemeMode,
                            onToggleHydrationReminders = viewModel::toggleHydrationReminders,
                            onToggleWindDownReminders = { enabled ->
                                viewModel.updateSleepSettings(
                                    state.profile?.sleepTargetHours ?: 8.0,
                                    enabled
                                )
                            },
                            onToggleMiniPlayer = viewModel::setMiniPlayerEnabled,
                            onExportJson = viewModel::exportJsonString,
                            onExportCsv = viewModel::exportWeeklyCsvString,
                            onSaveGeminiKey = viewModel::saveGeminiApiKey,
                            onSaveUsdaKey = viewModel::saveUsdaApiKey,
                            onWipeAllData = {
                                viewModel.wipeAllData()
                                secondaryScreen = null
                                currentTab = AstraTab.TODAY
                            },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary != null) {
                        Column(modifier = contentModifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SecondaryIconButton(
                                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Back",
                                    onClick = {
                                        secondaryScreen = when (activeSecondary) {
                                            SecondaryScreen.BODY_METRICS,
                                            SecondaryScreen.WEEKLY_REPORT,
                                            SecondaryScreen.BADGES,
                                            SecondaryScreen.CHANGELOG,
                                            SecondaryScreen.ELECTRIC_EXPERIENCE -> if (secondaryReturnToRoot) null else SecondaryScreen.PROFILE
                                            else -> null
                                        }
                                        if (secondaryScreen == null) secondaryReturnToRoot = false
                                    }
                                )
                                Text(
                                    text = activeSecondary.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            when (activeSecondary) {
                                SecondaryScreen.AI_COACH -> AiCoachScreen(
                                    state = state,
                                    onSendPrompt = viewModel::askAiCoach,
                                    onClearChat = viewModel::clearAiChat,
                                    onSaveApiKey = viewModel::saveGeminiApiKey,
                                    onQuickLogSuggestedFood = { food, meal ->
                                        viewModel.logFoodItem(food, meal, 1.0)
                                    }
                                )
                                SecondaryScreen.BODY_METRICS -> BodyMetricsScreen(
                                    state = state,
                                    onSelectMetric = viewModel::setMeasurementsMetric,
                                    onSelectRange = viewModel::setMeasurementsRange,
                                    onShiftPeriod = viewModel::shiftMeasurementsPeriod,
                                    onLogWeight = { kg, note, day, bytes -> viewModel.logWeight(kg, note, day, bytes) },
                                    onUpdateWeight = viewModel::updateWeightEntry,
                                    onDeleteWeight = viewModel::deleteWeight,
                                    onLogSteps = viewModel::logManualSteps,
                                    onClearSteps = viewModel::clearStepsForDay,
                                    onExportCsv = viewModel::exportMeasurementsCsv,
                                    onEditProfile = { editingProfile = true }
                                )
                                SecondaryScreen.WEEKLY_REPORT -> WeeklyReportScreen(
                                    state = state,
                                    onExportCsv = viewModel::exportWeeklyCsvString,
                                    onGenerateAiInsights = viewModel::generateWeeklyAiInsights
                                )
                                SecondaryScreen.BADGES -> GamificationScreen(state = state)
                                SecondaryScreen.CHANGELOG -> ChangelogScreen()
                                SecondaryScreen.ELECTRIC_EXPERIENCE -> ElectricExperienceScreen()
                                SecondaryScreen.PROFILE -> Unit
                            }
                        }
                    } else {
                        when (currentTab) {
                            AstraTab.TODAY -> DashboardScreen(
                                state = state,
                                onShiftDay = viewModel::shiftSelectedDay,
                                onSelectToday = viewModel::selectToday,
                                onQuickAddWater = { ml, label -> viewModel.logWater(ml, label) },
                                onDeleteWaterLog = viewModel::deleteWaterLog,
                                onQuickLogMood = { score ->
                                    viewModel.logMood(score, stressLevel = 3, energyLevel = 3, note = "")
                                },
                                onToggleHabit = viewModel::toggleHabitToday,
                                onToggleTask = viewModel::toggleTask,
                                onNavigateToNutrition = { currentTab = AstraTab.NUTRITION },
                                onNavigateToWorkouts = {
                                    if (state.activeSession != null) {
                                        isWorkoutLoggerExpanded = true
                                    } else {
                                        currentTab = AstraTab.WORKOUTS
                                    }
                                },
                                onCreateRoutine = viewModel::openNewRoutineEditor,
                                onOpenWorkoutMusic = { showWorkoutMusicSheet = true },
                                onNavigateToWellness = { currentTab = AstraTab.WELLNESS },
                                onNavigateToPlan = { currentTab = AstraTab.PLAN },
                                onNavigateToAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                modifier = contentModifier
                            )
                            AstraTab.NUTRITION -> NutritionScreen(
                                state = state,
                                selectedSubSection = NutritionSubSection.entries.firstOrNull { it.name == nutritionSubSectionName } ?: NutritionSubSection.TODAY,
                                onSelectSubSection = { nutritionSubSectionName = it.name },
                                selectedProgressTab = ProgressSubTab.entries.firstOrNull { it.name == nutritionProgressTabName } ?: ProgressSubTab.OVERVIEW,
                                onSelectProgressTab = { nutritionProgressTabName = it.name },
                                onSelectEpochDay = viewModel::selectEpochDay,
                                onShiftDay = viewModel::shiftSelectedDay,
                                onLogFoodItem = viewModel::logFoodItem,
                                onUpdateFoodLogPortion = viewModel::updateFoodLogPortion,
                                onLogQuickFood = viewModel::logQuickFood,
                                onDeleteFoodLog = viewModel::deleteFoodLog,
                                onRestoreFoodLog = viewModel::restoreFoodLog,
                                onCopyMeal = viewModel::copyMealToDestination,
                                onClearMeal = viewModel::clearMealForDay,
                                onSaveSavedMeal = viewModel::saveSavedMeal,
                                onLogSavedMeal = viewModel::logSavedMeal,
                                onDeleteSavedMeal = viewModel::deleteSavedMeal,
                                onSaveAuthoredRecipe = { draft, meal, day ->
                                    viewModel.saveAuthoredRecipe(draft, meal, day)
                                },
                                onDeleteAuthoredRecipe = viewModel::deleteAuthoredRecipe,
                                onSaveCustomFood = { draft, meal, day ->
                                    viewModel.saveCustomFood(draft, meal, day)
                                },
                                onDeleteCustomFood = viewModel::deleteCustomRecipe,
                                onSearchOnlineFoods = viewModel::searchOnlineFoods,
                                onClearOnlineSearch = viewModel::clearOnlineFoodSearch,
                                onLookupBarcode = viewModel::lookupBarcode,
                                onClearScannedFood = viewModel::clearScannedFood,
                                onParseNaturalLanguageMeal = viewModel::parseNaturalLanguageMeal,
                                onConfirmParsedMeal = viewModel::confirmParsedMeal,
                                onDismissParsedMeal = viewModel::dismissParsedMeal,
                                onAnalyzeFoodPhoto = viewModel::analyzeFoodPhoto,
                                onConfirmPhotoEstimate = viewModel::confirmPhotoEstimate,
                                onDismissPhotoEstimate = viewModel::dismissPhotoEstimate,
                                onLogWater = viewModel::logWater,
                                onLogWeight = { kg, note, day -> viewModel.logWeight(kg, note, day) },
                                onLogExerciseEnergy = viewModel::logExerciseEnergy,
                                onDeleteExerciseEnergy = viewModel::deleteExerciseEnergy,
                                onNavigateToWorkouts = { currentTab = AstraTab.WORKOUTS },
                                onOpenWeeklyReport = {
                                    secondaryReturnToRoot = true
                                    secondaryScreen = SecondaryScreen.WEEKLY_REPORT
                                },
                                onOpenBodyMetrics = { metric ->
                                    viewModel.setMeasurementsMetric(metric)
                                    secondaryReturnToRoot = true
                                    secondaryScreen = SecondaryScreen.BODY_METRICS
                                },
                                onShiftProgressPeriod = viewModel::shiftProgressPeriod,
                                onSelectProgressRangeOption = viewModel::setProgressRangeOption,
                                onSetCaloriesChartMode = viewModel::setCaloriesChartMode,
                                onSaveNutritionGoalForDay = viewModel::saveNutritionGoalForDay,
                                onExportProgressCsv = viewModel::exportNutritionProgressCsv,
                                onOpenProfile = {
                                    secondaryReturnToRoot = false
                                    secondaryScreen = SecondaryScreen.PROFILE
                                },
                                modifier = contentModifier
                            )
                            AstraTab.WORKOUTS -> WorkoutsScreen(
                                state = state,
                                onStartWorkout = { title, plan ->
                                    viewModel.startWorkout(
                                        title = title,
                                        plan = plan,
                                        onSessionReady = { isWorkoutLoggerExpanded = true }
                                    )
                                },
                                onResolveStartConflict = { mode ->
                                    viewModel.resolveWorkoutConflict(
                                        mode = mode,
                                        onSessionReady = { isWorkoutLoggerExpanded = true }
                                    )
                                },
                                onDismissStartConflict = viewModel::dismissWorkoutConflict,
                                onExpandActiveWorkout = { isWorkoutLoggerExpanded = true },
                                onOpenNewRoutineEditor = viewModel::openNewRoutineEditor,
                                onOpenEditRoutineEditor = viewModel::openEditRoutineEditor,
                                onDeleteWorkoutPlan = viewModel::deleteWorkoutPlan,
                                onCreateCustomExercise = viewModel::createCustomExercise,
                                onDeleteSession = viewModel::deleteWorkoutSession,
                                onDownloadExerciseDemo = viewModel::downloadExerciseDemo,
                                onOpenWorkoutMusic = { showWorkoutMusicSheet = true },
                                musicNotificationAccessGranted = nowPlaying.hasPermission,
                                onConnectMusicAccess = { MediaPlaybackController.openNotificationAccessSettings(context) },
                                onDismissMusicPrompt = viewModel::dismissMusicPrompt,
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                modifier = contentModifier
                            )
                            AstraTab.WELLNESS -> WellnessScreen(
                                state = state,
                                onLogMood = viewModel::logMood,
                                onDeleteMoodLog = viewModel::deleteMoodLog,
                                onSaveJournal = viewModel::saveJournalEntry,
                                onDeleteJournal = viewModel::deleteJournalEntry,
                                onLogSleep = viewModel::logSleep,
                                onDeleteSleepLog = viewModel::deleteSleepLog,
                                onUpdateSleepSettings = viewModel::updateSleepSettings,
                                onAddHabit = viewModel::addHabit,
                                onDeleteHabit = viewModel::deleteHabit,
                                onToggleHabit = viewModel::toggleHabitToday,
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                modifier = contentModifier
                            )
                            AstraTab.PLAN -> PlanScreen(
                                state = state,
                                onSaveTaskDraft = viewModel::saveTaskDraft,
                                onToggleTask = viewModel::toggleTask,
                                onToggleTaskFlag = viewModel::toggleTaskFlag,
                                onDeleteTask = viewModel::deleteTask,
                                onToggleTaskSubTask = viewModel::toggleTaskSubTask,
                                onBulkCompleteTasks = viewModel::bulkCompleteTasks,
                                onBulkFlagTasks = viewModel::bulkFlagTasks,
                                onBulkMoveTasksCategory = viewModel::bulkMoveTasksCategory,
                                onBulkDeleteTasks = viewModel::bulkDeleteTasks,
                                onCreateTaskCategory = viewModel::createTaskCategory,
                                onRenameTaskCategory = viewModel::renameTaskCategory,
                                onDeleteTaskCategory = viewModel::deleteTaskCategory,
                                onSetTaskSortOption = viewModel::setTaskSortOption,
                                onSetShowTaskSubtasks = viewModel::setShowTaskSubtasks,
                                onDismissTaskReminderBanner = viewModel::dismissTaskReminderBanner,
                                onStartFocus = viewModel::startFocusTimer,
                                onStopFocus = viewModel::stopFocusTimer,
                                onDeleteFocusSession = viewModel::deleteFocusSession,
                                onAddGoal = viewModel::addGoal,
                                onDeleteGoal = viewModel::deleteGoal,
                                onAddGoalSubTask = viewModel::addGoalSubTask,
                                onToggleGoalSubTask = viewModel::toggleGoalSubTask,
                                onDeleteGoalSubTask = viewModel::deleteGoalSubTask,
                                onAddQuickNote = viewModel::addQuickNote,
                                onTogglePinNote = viewModel::togglePinQuickNote,
                                onDeleteQuickNote = viewModel::deleteQuickNote,
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                deepLinkRequest = deepLinkRequest,
                                onConsumeDeepLink = onConsumeDeepLink,
                                onShowMessage = { msg -> uiScope.launch { snackbarHostState.showSnackbar(msg) } },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
        if (showWorkoutMusicSheet && state.profile != null) {
            WorkoutMusicSheet(
                nowPlaying = nowPlaying,
                preferredProvider = MusicProvider.fromPackageName(state.preferredMusicPackage),
                rememberProviderChoice = state.rememberMusicChoice,
                onSelectProvider = viewModel::selectMusicProvider,
                onToggleRememberChoice = viewModel::setRememberMusicChoice,
                onClearRememberedProvider = viewModel::clearRememberedMusicProvider,
                onSwitchActiveSessionPackage = viewModel::switchActiveMediaSession,
                onTogglePlayPause = { MediaPlaybackController.togglePlayPause() },
                onNext = { MediaPlaybackController.skipNext() },
                onPrevious = { MediaPlaybackController.skipPrevious() },
                onGrantNotificationAccess = { MediaPlaybackController.openNotificationAccessSettings(context) },
                onDismiss = { showWorkoutMusicSheet = false }
            )
        }
    }
}
