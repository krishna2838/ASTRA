package com.astra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import com.astra.app.data.model.ThemeMode
import com.astra.app.media.MediaPlaybackController
import com.astra.app.ui.AstraViewModel
import com.astra.app.ui.components.ActiveWorkoutMiniBar
import com.astra.app.ui.components.NowPlayingMiniBar
import com.astra.app.ui.components.SecondaryIconButton
import com.astra.app.ui.screens.AiCoachScreen
import com.astra.app.ui.screens.BodyMetricsScreen
import com.astra.app.ui.screens.ChangelogScreen
import com.astra.app.ui.screens.DashboardScreen
import com.astra.app.ui.screens.GamificationScreen
import com.astra.app.ui.screens.LogWorkoutScreen
import com.astra.app.ui.screens.NutritionScreen
import com.astra.app.ui.screens.OnboardingScreen
import com.astra.app.ui.screens.PlanScreen
import com.astra.app.ui.screens.ProfileScreen
import com.astra.app.ui.screens.WeeklyReportScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.theme.AstraNavBarBackground
import com.astra.app.ui.theme.AstraNavInactive
import com.astra.app.ui.theme.AstraOnPrimary
import com.astra.app.ui.theme.AstraOutline
import com.astra.app.ui.theme.AstraPrimary
import com.astra.app.ui.theme.AstraPrimaryContainerDark
import com.astra.app.ui.theme.AstraTheme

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
    CHANGELOG("What's New")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AstraRoot()
        }
    }
}

@Composable
private fun AstraRoot(viewModel: AstraViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val nowPlaying by MediaPlaybackController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(AstraTab.TODAY) }
    var secondaryScreen by rememberSaveable { mutableStateOf<SecondaryScreen?>(null) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }
    var isWorkoutLoggerExpanded by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.activeSession?.id) {
        if (state.activeSession == null) {
            isWorkoutLoggerExpanded = false
        }
    }

    BackHandler(enabled = editingProfile || isWorkoutLoggerExpanded || secondaryScreen != null) {
        when {
            editingProfile -> editingProfile = false
            isWorkoutLoggerExpanded -> isWorkoutLoggerExpanded = false
            secondaryScreen == SecondaryScreen.BODY_METRICS ||
                secondaryScreen == SecondaryScreen.WEEKLY_REPORT ||
                secondaryScreen == SecondaryScreen.BADGES ||
                secondaryScreen == SecondaryScreen.CHANGELOG -> {
                secondaryScreen = SecondaryScreen.PROFILE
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

    AstraTheme(themeMode = state.profile?.themeMode ?: ThemeMode.SYSTEM) {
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
            else -> if (isWorkoutLoggerExpanded && state.activeSession != null) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { padding ->
                    LogWorkoutScreen(
                        state = state,
                        onMinimize = { isWorkoutLoggerExpanded = false },
                        onLoadLastSetForExercise = viewModel::getLastSetForExercise,
                        onAddExerciseToQueue = viewModel::addExerciseToQueue,
                        onRemoveExerciseFromQueue = viewModel::removeExerciseFromQueue,
                        onLogSet = viewModel::logSet,
                        onUpdateSet = viewModel::updateSet,
                        onDeleteSet = viewModel::deleteSet,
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
                        modifier = Modifier.padding(padding)
                    )
                }
            } else {
                val showAiFab = secondaryScreen == null || secondaryScreen == SecondaryScreen.PROFILE
                val activeMiniExerciseName = remember(
                    state.activeSession,
                    state.plannedExerciseQueue,
                    state.activeSessionSets
                ) {
                    val nextUnlogged = state.plannedExerciseQueue.firstOrNull { ex ->
                        state.activeSessionSets.none { it.exerciseId == ex.id }
                    }
                    nextUnlogged?.name
                        ?: state.activeSessionSets.lastOrNull()?.exerciseName
                        ?: state.plannedExerciseQueue.firstOrNull()?.name
                        ?: state.activeSession?.title.orEmpty()
                }
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        if (showAiFab) {
                            FloatingActionButton(
                                onClick = { secondaryScreen = SecondaryScreen.AI_COACH },
                                shape = CircleShape,
                                containerColor = AstraPrimary,
                                contentColor = AstraOnPrimary,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Open AI Coach"
                                )
                            }
                        }
                    },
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
                            if (state.miniPlayerEnabled) {
                                NowPlayingMiniBar(
                                    nowPlaying = nowPlaying,
                                    onTogglePlayPause = { MediaPlaybackController.togglePlayPause() },
                                    onNext = { MediaPlaybackController.skipNext() },
                                    onPrevious = { MediaPlaybackController.skipPrevious() },
                                    onGrantAccess = { MediaPlaybackController.openNotificationAccessSettings(context) }
                                )
                            }
                            HorizontalDivider(color = AstraOutline, thickness = 0.5.dp)
                            NavigationBar(
                                containerColor = AstraNavBarBackground,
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
                                            selectedIconColor = AstraPrimary,
                                            selectedTextColor = AstraPrimary,
                                            indicatorColor = AstraPrimaryContainerDark,
                                            unselectedIconColor = AstraNavInactive,
                                            unselectedTextColor = AstraNavInactive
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
                            onOpenBodyMetrics = { secondaryScreen = SecondaryScreen.BODY_METRICS },
                            onOpenWeeklyReport = { secondaryScreen = SecondaryScreen.WEEKLY_REPORT },
                            onOpenBadges = { secondaryScreen = SecondaryScreen.BADGES },
                            onOpenChangelog = { secondaryScreen = SecondaryScreen.CHANGELOG },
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
                                            SecondaryScreen.CHANGELOG -> SecondaryScreen.PROFILE
                                            else -> null
                                        }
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
                                    onLogWeight = viewModel::logWeight,
                                    onDeleteWeight = viewModel::deleteWeight,
                                    onEditProfile = { editingProfile = true }
                                )
                                SecondaryScreen.WEEKLY_REPORT -> WeeklyReportScreen(
                                    state = state,
                                    onExportCsv = viewModel::exportWeeklyCsvString,
                                    onGenerateAiInsights = viewModel::generateWeeklyAiInsights
                                )
                                SecondaryScreen.BADGES -> GamificationScreen(state = state)
                                SecondaryScreen.CHANGELOG -> ChangelogScreen()
                                SecondaryScreen.PROFILE -> Unit
                            }
                        }
                    } else {
                        when (currentTab) {
                            AstraTab.TODAY -> DashboardScreen(
                                state = state,
                                onShiftDay = viewModel::shiftSelectedDay,
                                onSelectToday = viewModel::selectToday,
                                onQuickAddWater = viewModel::logWater,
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
                                onNavigateToWellness = { currentTab = AstraTab.WELLNESS },
                                onNavigateToPlan = { currentTab = AstraTab.PLAN },
                                onNavigateToAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                modifier = contentModifier
                            )
                            AstraTab.NUTRITION -> NutritionScreen(
                                state = state,
                                onLogFoodItem = viewModel::logFoodItem,
                                onLogQuickFood = viewModel::logQuickFood,
                                onSaveCustomRecipeAndLog = viewModel::saveCustomRecipeAndLog,
                                onDeleteFoodLog = viewModel::deleteFoodLog,
                                onDeleteCustomRecipe = viewModel::deleteCustomRecipe,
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
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                modifier = contentModifier
                            )
                            AstraTab.WORKOUTS -> WorkoutsScreen(
                                state = state,
                                onStartWorkout = { title, plan ->
                                    viewModel.startWorkout(title, plan)
                                    isWorkoutLoggerExpanded = true
                                },
                                onExpandActiveWorkout = { isWorkoutLoggerExpanded = true },
                                onSaveWorkoutPlan = viewModel::saveWorkoutPlan,
                                onDeleteWorkoutPlan = viewModel::deleteWorkoutPlan,
                                onDeleteSession = viewModel::deleteWorkoutSession,
                                onDownloadExerciseDemo = viewModel::downloadExerciseDemo,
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
                                onAddTask = viewModel::addTask,
                                onToggleTask = viewModel::toggleTask,
                                onDeleteTask = viewModel::deleteTask,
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
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
