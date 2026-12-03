package com.astra.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraViewModel
import com.astra.app.ui.screens.AiCoachScreen
import com.astra.app.ui.screens.BodyMetricsScreen
import com.astra.app.ui.screens.DashboardScreen
import com.astra.app.ui.screens.GamificationScreen
import com.astra.app.ui.screens.NutritionScreen
import com.astra.app.ui.screens.OnboardingScreen
import com.astra.app.ui.screens.PlanScreen
import com.astra.app.ui.screens.SettingsScreen
import com.astra.app.ui.screens.WeeklyReportScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.theme.AstraTheme

private enum class AstraTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    NUTRITION("Nutrition", Icons.Default.Restaurant),
    WORKOUTS("Workouts", Icons.Default.FitnessCenter),
    WELLNESS("Wellness", Icons.Default.SelfImprovement),
    PLAN("Plan", Icons.Default.CheckCircle)
}

private enum class ProgressSection(val label: String) {
    AI("Coach"),
    BODY("Body"),
    REPORT("Weekly"),
    BADGES("Badges"),
    SETTINGS("Settings")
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
    val snackbarHostState = remember { SnackbarHostState() }
    var currentTab by rememberSaveable { mutableStateOf(AstraTab.TODAY) }
    var showProgressHub by rememberSaveable { mutableStateOf(false) }
    var progressSection by rememberSaveable { mutableStateOf(ProgressSection.AI) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }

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
            else -> {
                Scaffold(
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar {
                            AstraTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = !showProgressHub && currentTab == tab,
                                    onClick = {
                                        showProgressHub = false
                                        currentTab = tab
                                    },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                ) { padding ->
                    val contentModifier = Modifier.padding(padding)
                    if (showProgressHub) {
                        Column(modifier = contentModifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { showProgressHub = false }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                                }
                                SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                                    ProgressSection.entries.forEachIndexed { idx, sec ->
                                        SegmentedButton(
                                            selected = progressSection == sec,
                                            onClick = { progressSection = sec },
                                            shape = SegmentedButtonDefaults.itemShape(idx, ProgressSection.entries.size),
                                            label = { Text(sec.label) }
                                        )
                                    }
                                }
                            }
                            when (progressSection) {
                                ProgressSection.AI -> AiCoachScreen(
                                    state = state,
                                    onSendPrompt = viewModel::askAiCoach,
                                    onClearChat = viewModel::clearAiChat,
                                    onSaveApiKey = viewModel::saveGeminiApiKey,
                                    onQuickLogSuggestedFood = { food, meal ->
                                        viewModel.logFoodItem(food, meal, 1.0)
                                    }
                                )
                                ProgressSection.BODY -> BodyMetricsScreen(
                                    state = state,
                                    onLogWeight = viewModel::logWeight,
                                    onDeleteWeight = viewModel::deleteWeight,
                                    onEditProfile = { editingProfile = true }
                                )
                                ProgressSection.REPORT -> WeeklyReportScreen(
                                    state = state,
                                    onExportCsv = viewModel::exportWeeklyCsvString,
                                    onGenerateAiInsights = viewModel::generateWeeklyAiInsights
                                )
                                ProgressSection.BADGES -> GamificationScreen(state = state)
                                ProgressSection.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onEditProfile = { editingProfile = true },
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onToggleHydrationReminders = viewModel::toggleHydrationReminders,
                                    onToggleWindDownReminders = { enabled ->
                                        viewModel.updateSleepSettings(
                                            state.profile?.sleepTargetHours ?: 8.0,
                                            enabled
                                        )
                                    },
                                    onExportJson = viewModel::exportJsonString,
                                    onExportCsv = viewModel::exportWeeklyCsvString,
                                    onSaveGeminiKey = viewModel::saveGeminiApiKey,
                                    onWipeAllData = {
                                        viewModel.wipeAllData()
                                        showProgressHub = false
                                        currentTab = AstraTab.TODAY
                                    }
                                )
                            }
                        }
                    } else {
                        when (currentTab) {
                            AstraTab.TODAY -> DashboardScreen(
                                state = state,
                                onShiftDay = viewModel::shiftSelectedDay,
                                onSelectToday = viewModel::selectToday,
                                onQuickAddWater = viewModel::logWater,
                                onQuickLogMood = { score ->
                                    viewModel.logMood(score, stressLevel = 3, energyLevel = 3, note = "")
                                },
                                onToggleHabit = viewModel::toggleHabitToday,
                                onToggleTask = viewModel::toggleTask,
                                onLogWeight = viewModel::logWeight,
                                onNavigateToNutrition = { currentTab = AstraTab.NUTRITION },
                                onNavigateToWorkouts = { currentTab = AstraTab.WORKOUTS },
                                onNavigateToWellness = { currentTab = AstraTab.WELLNESS },
                                onNavigateToPlan = { currentTab = AstraTab.PLAN },
                                onNavigateToBody = {
                                    progressSection = ProgressSection.BODY
                                    showProgressHub = true
                                },
                                onNavigateToWeeklyReport = {
                                    progressSection = ProgressSection.REPORT
                                    showProgressHub = true
                                },
                                onNavigateToBadges = {
                                    progressSection = ProgressSection.BADGES
                                    showProgressHub = true
                                },
                                onNavigateToAiCoach = {
                                    progressSection = ProgressSection.AI
                                    showProgressHub = true
                                },
                                onNavigateToSettings = {
                                    progressSection = ProgressSection.SETTINGS
                                    showProgressHub = true
                                },
                                modifier = contentModifier
                            )
                            AstraTab.NUTRITION -> NutritionScreen(
                                state = state,
                                onLogFoodItem = viewModel::logFoodItem,
                                onLogQuickFood = viewModel::logQuickFood,
                                onSaveCustomRecipeAndLog = viewModel::saveCustomRecipeAndLog,
                                onDeleteFoodLog = viewModel::deleteFoodLog,
                                onDeleteCustomRecipe = viewModel::deleteCustomRecipe,
                                onParseNaturalLanguageMeal = viewModel::parseNaturalLanguageMeal,
                                onConfirmParsedMeal = viewModel::confirmParsedMeal,
                                onDismissParsedMeal = viewModel::dismissParsedMeal,
                                onAnalyzeFoodPhoto = viewModel::analyzeFoodPhoto,
                                onConfirmPhotoEstimate = viewModel::confirmPhotoEstimate,
                                onDismissPhotoEstimate = viewModel::dismissPhotoEstimate,
                                modifier = contentModifier
                            )
                            AstraTab.WORKOUTS -> WorkoutsScreen(
                                state = state,
                                onStartWorkout = viewModel::startWorkout,
                                onAddExerciseToQueue = viewModel::addExerciseToQueue,
                                onLogSet = viewModel::logSet,
                                onDeleteSet = viewModel::deleteSet,
                                onFinishWorkout = viewModel::finishActiveWorkout,
                                onDeleteSession = viewModel::deleteWorkoutSession,
                                onStartRestTimer = viewModel::startRestTimer,
                                onAdjustRestTimer = viewModel::adjustRestTimer,
                                onStopRestTimer = viewModel::stopRestTimer,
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
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
    }
}
