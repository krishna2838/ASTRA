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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.astra.app.data.model.DockBadgeEventStore
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.model.computeDockBadges
import com.astra.app.media.InAppMusicPlayer
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.MusicProvider
import com.astra.app.worker.TaskReminderWorker
import com.astra.app.ui.AstraViewModel
import com.astra.app.ui.components.NowBarStack
import com.astra.app.ui.components.SecondaryIconButton
import com.astra.app.ui.components.WorkoutMusicSheet
import com.astra.app.ui.electric.ElectricDockBadge
import com.astra.app.ui.electric.ElectricDockTab
import com.astra.app.ui.electric.ElectricFloatingDock
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricToast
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
import com.astra.app.ui.screens.SettingsScreen
import com.astra.app.ui.screens.WeeklyReportScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.AstraThemeRegistry
import com.astra.app.widget.PlannerWidgetUpdater
import kotlinx.coroutines.delay
import java.time.LocalDate

private enum class AstraTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    NUTRITION("Nutrition", Icons.Default.Restaurant),
    WORKOUTS("Workouts", Icons.Default.FitnessCenter),
    WELLNESS("Wellness", Icons.Default.DarkMode),
    PLAN("Plan", Icons.Default.CheckBox)
}

private enum class SecondaryScreen(val title: String) {
    PROFILE("Profile"),
    SETTINGS("Settings"),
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
        val prefs = getSharedPreferences("astra_prefs", Context.MODE_PRIVATE)
        val savedPref = prefs.getString("theme_mode", ThemeMode.LIGHT.name)
        val initialMode = runCatching { ThemeMode.valueOf(savedPref ?: ThemeMode.LIGHT.name) }
            .getOrDefault(ThemeMode.LIGHT)
        val savedCustomThemeId = prefs.getString("custom_theme_id", null)
        val osDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val initialSpec = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = savedCustomThemeId,
            themeMode = initialMode,
            isSystemDark = osDark
        )
        val initialDark = initialSpec.isDarkSurface
        window.setBackgroundDrawable(ColorDrawable(initialSpec.windowBackgroundArgb))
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
                initialCustomThemeId = savedCustomThemeId,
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
    initialCustomThemeId: String? = null,
    initialTab: AstraTab = AstraTab.TODAY,
    deepLinkRequest: PlannerWidgetUpdater.PlannerDeepLinkRequest? = null,
    onConsumeDeepLink: () -> Unit = {},
    viewModel: AstraViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val externalNowPlaying by MediaPlaybackController.state.collectAsStateWithLifecycle()
    val inAppPlayerState by InAppMusicPlayer.state.collectAsStateWithLifecycle()
    val nowPlaying = remember(inAppPlayerState, externalNowPlaying) {
        InAppMusicPlayer.resolveMergedNowPlaying(inAppPlayerState, externalNowPlaying)
    }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        InAppMusicPlayer.ensureInitialized(context)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var currentTab by rememberSaveable { mutableStateOf(initialTab) }
    var secondaryScreen by rememberSaveable { mutableStateOf<SecondaryScreen?>(null) }
    var secondaryReturnToRoot by rememberSaveable { mutableStateOf(false) }
    var nutritionSubSectionName by rememberSaveable { mutableStateOf(NutritionSubSection.TODAY.name) }
    var nutritionProgressTabName by rememberSaveable { mutableStateOf(ProgressSubTab.OVERVIEW.name) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }
    var isWorkoutLoggerExpanded by rememberSaveable { mutableStateOf(false) }
    var showWorkoutMusicSheet by rememberSaveable { mutableStateOf(false) }
    var prefilledCoachPrompt by rememberSaveable { mutableStateOf<String?>(null) }
    var isMiniPlayerDismissed by rememberSaveable { mutableStateOf(false) }
    var dismissedTrackSignature by rememberSaveable { mutableStateOf("") }
    var dismissedSawPaused by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(showWorkoutMusicSheet) {
        if (showWorkoutMusicSheet) {
            isMiniPlayerDismissed = false
            InAppMusicPlayer.clearDismissed()
        }
    }

    LaunchedEffect(
        externalNowPlaying.hasActiveSession,
        externalNowPlaying.packageName,
        externalNowPlaying.title,
        externalNowPlaying.artist,
        externalNowPlaying.isPlaying
    ) {
        if (isMiniPlayerDismissed && externalNowPlaying.hasActiveSession) {
            val sig = "${externalNowPlaying.packageName}|${externalNowPlaying.title}|${externalNowPlaying.artist}"
            if (!externalNowPlaying.isPlaying) {
                dismissedSawPaused = true
            }
            if (externalNowPlaying.isPlaying && (sig != dismissedTrackSignature || dismissedSawPaused)) {
                isMiniPlayerDismissed = false
            }
        } else if (!externalNowPlaying.hasActiveSession) {
            dismissedSawPaused = false
        }
    }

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
            secondaryScreen == SecondaryScreen.SETTINGS -> {
                secondaryScreen = SecondaryScreen.PROFILE
            }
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
                viewModel.syncAutoDetectedSleep()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        MediaPlaybackController.syncPermissionAndRefresh(context)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (msg != null) {
            toastMessage = msg
            viewModel.clearBanner()
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2_400L)
            toastMessage = null
        }
    }

    LaunchedEffect(state.profile?.themeMode) {
        val mode = state.profile?.themeMode ?: return@LaunchedEffect
        context.getSharedPreferences("astra_prefs", Context.MODE_PRIVATE)
            .edit()
            .putString("theme_mode", mode.name)
            .apply()
    }

    AstraTheme(
        themeMode = state.profile?.themeMode ?: initialThemeMode,
        customThemeId = state.customThemeId ?: initialCustomThemeId
    ) {
        val scaffoldBg = if (AstraTheme.colors.hasCustomBackdrop) Color.Transparent else MaterialTheme.colorScheme.background
        Box(modifier = Modifier.fillMaxSize()) {
            AstraTheme.spec.backdropRenderer?.invoke()
            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ElectricSpinner(label = "Loading ASTRA", spinnerSize = 34.dp)
                    }
                }
                state.profile == null || editingProfile -> {
                    Scaffold(containerColor = scaffoldBg) { padding ->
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
                    containerColor = scaffoldBg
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
                    containerColor = scaffoldBg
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
                Scaffold(
                    containerColor = scaffoldBg,
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            val activeSession = state.activeSession
                            val showNowPlayingBar = state.miniPlayerEnabled &&
                                !inAppPlayerState.isDismissed &&
                                nowPlaying.hasPermission &&
                                nowPlaying.hasActiveSession &&
                                (inAppPlayerState.currentTrack != null || !isMiniPlayerDismissed)
                            if (activeSession != null || showNowPlayingBar) {
                                NowBarStack(
                                    activeSession = activeSession,
                                    currentExerciseName = activeMiniExerciseName,
                                    setsCount = state.activeSessionSets.size,
                                    onExpandWorkout = { isWorkoutLoggerExpanded = true },
                                    onDiscardWorkout = viewModel::discardActiveWorkout,
                                    nowPlaying = nowPlaying,
                                    showMusicBar = showNowPlayingBar,
                                    onTogglePlayPause = {
                                        if (inAppPlayerState.currentTrack != null) {
                                            InAppMusicPlayer.togglePlayPause()
                                        } else {
                                            MediaPlaybackController.togglePlayPause()
                                        }
                                    },
                                    onNextTrack = {
                                        if (inAppPlayerState.currentTrack != null) {
                                            InAppMusicPlayer.next()
                                        } else {
                                            MediaPlaybackController.skipNext()
                                        }
                                    },
                                    onPreviousTrack = {
                                        if (inAppPlayerState.currentTrack != null) {
                                            InAppMusicPlayer.previous()
                                        } else {
                                            MediaPlaybackController.skipPrevious()
                                        }
                                    },
                                    onGrantMusicAccess = { MediaPlaybackController.openNotificationAccessSettings(context) },
                                    onOpenMusicSheet = { showWorkoutMusicSheet = true },
                                    onDismissMusic = {
                                        if (inAppPlayerState.currentTrack != null) {
                                            InAppMusicPlayer.stopAndClear(dismissed = true)
                                        }
                                        if (externalNowPlaying.hasActiveSession) {
                                            MediaPlaybackController.pausePlayback()
                                            dismissedTrackSignature = "${externalNowPlaying.packageName}|${externalNowPlaying.title}|${externalNowPlaying.artist}"
                                            dismissedSawPaused = !externalNowPlaying.isPlaying
                                        }
                                        isMiniPlayerDismissed = true
                                    }
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            val todayEpoch = remember { LocalDate.now().toEpochDay() }
                            val dockEventStore = remember(context) { DockBadgeEventStore.getInstance(context) }
                            val dockEvents by dockEventStore.events.collectAsStateWithLifecycle()
                            val dockBadges = computeDockBadges(
                                todayEpoch = todayEpoch,
                                events = dockEvents,
                                activeSession = state.activeSession,
                                restTimerRunning = state.restTimerRunning,
                                activeSessionHasPr = state.activeSessionSets.any { it.isPersonalRecord },
                                tasks = state.tasks,
                                habitStats = state.habitStats
                            )

                            ElectricFloatingDock(
                                items = AstraTab.entries.map { tab ->
                                    val badge = when (tab) {
                                        AstraTab.TODAY -> null
                                        AstraTab.NUTRITION -> if (dockBadges.nutritionActive) {
                                            ElectricDockBadge.EventDot
                                        } else null
                                        AstraTab.WORKOUTS -> if (dockBadges.workoutsActive) {
                                            ElectricDockBadge.EventDot
                                        } else null
                                        AstraTab.WELLNESS -> if (dockBadges.wellnessActive) {
                                            ElectricDockBadge.EventDot
                                        } else null
                                        AstraTab.PLAN -> if (dockBadges.planPendingCount > 0) {
                                            ElectricDockBadge.Counter(dockBadges.planPendingCount)
                                        } else null
                                    }
                                    ElectricDockTab(
                                        label = tab.label,
                                        icon = tab.icon,
                                        selected = secondaryScreen == null && currentTab == tab,
                                        badge = badge
                                    )
                                },
                                onSelect = { index ->
                                    val chosen = AstraTab.entries[index]
                                    if (chosen == AstraTab.NUTRITION) {
                                        dockEventStore.dismissNutritionReminder(todayEpoch)
                                    } else if (chosen == AstraTab.WELLNESS) {
                                        dockEventStore.dismissWellnessEvents(todayEpoch)
                                    }
                                    secondaryScreen = null
                                    currentTab = chosen
                                }
                            )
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
                            onOpenSettings = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.SETTINGS
                            },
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
                            onCustomThemeChange = viewModel::setCustomThemeId,
                            onToggleHydrationReminders = viewModel::toggleHydrationReminders,
                            onToggleWindDownReminders = { enabled ->
                                viewModel.updateSleepSettings(
                                    state.profile?.sleepTargetHours ?: 8.0,
                                    enabled
                                )
                            },
                            onToggleMiniPlayer = viewModel::setMiniPlayerEnabled,
                            onSelectMusicProvider = viewModel::selectMusicProvider,
                            onAiServerStatusUpdated = viewModel::updateAiServerStatus,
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
                    } else if (activeSecondary == SecondaryScreen.SETTINGS) {
                        SettingsScreen(
                            state = state,
                            onBack = { secondaryScreen = SecondaryScreen.PROFILE },
                            onEditProfile = { editingProfile = true },
                            onThemeModeChange = viewModel::setThemeMode,
                            onCustomThemeChange = viewModel::setCustomThemeId,
                            onToggleHydrationReminders = viewModel::toggleHydrationReminders,
                            onToggleWindDownReminders = { enabled ->
                                viewModel.updateSleepSettings(
                                    state.profile?.sleepTargetHours ?: 8.0,
                                    enabled
                                )
                            },
                            onToggleMiniPlayer = viewModel::setMiniPlayerEnabled,
                            onSelectMusicProvider = viewModel::selectMusicProvider,
                            onAiServerStatusUpdated = viewModel::updateAiServerStatus,
                            onExportJson = viewModel::exportJsonString,
                            onImportJson = viewModel::importJsonBackup,
                            onExportCsv = viewModel::exportWeeklyCsvString,
                            onSaveGeminiKey = viewModel::saveGeminiApiKey,
                            onSaveUsdaKey = viewModel::saveUsdaApiKey,
                            onOpenChangelog = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.CHANGELOG
                            },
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
                                    },
                                    onApplyAiAction = viewModel::applyAiAction,
                                    onDismissAiAction = viewModel::dismissAiAction,
                                    onExecuteAdHocAction = viewModel::executeAdHocAiAction,
                                    initialPrompt = prefilledCoachPrompt,
                                    onConsumeInitialPrompt = { prefilledCoachPrompt = null }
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
                                SecondaryScreen.PROFILE, SecondaryScreen.SETTINGS -> Unit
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
                                onAskAstraWithContext = { prompt ->
                                    prefilledCoachPrompt = prompt
                                    secondaryScreen = SecondaryScreen.AI_COACH
                                },
                                onLogSavedMeal = { saved, meal, scale ->
                                    viewModel.logSavedMeal(saved, meal, state.selectedEpochDay, scale)
                                },
                                onQuickLogFood = { name, meal, kcal, p, c, f ->
                                    viewModel.logQuickFood(name, meal, kcal, p, c, f, state.selectedEpochDay)
                                },
                                onQuickAddTask = { title, prio, due ->
                                    viewModel.addTask(title, prio, due)
                                },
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
                                onUpdateWaterTarget = viewModel::updateWaterTargetMl,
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
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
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
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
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
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                deepLinkRequest = deepLinkRequest,
                                onConsumeDeepLink = onConsumeDeepLink,
                                onShowMessage = { msg -> toastMessage = msg },
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }
        }
            ElectricToast(
                message = toastMessage.orEmpty(),
                visible = toastMessage != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
            )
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
                onTogglePlayPause = {
                    if (inAppPlayerState.currentTrack != null) {
                        InAppMusicPlayer.togglePlayPause()
                    } else {
                        MediaPlaybackController.togglePlayPause()
                    }
                },
                onNext = {
                    if (inAppPlayerState.currentTrack != null) {
                        InAppMusicPlayer.next()
                    } else {
                        MediaPlaybackController.skipNext()
                    }
                },
                onPrevious = {
                    if (inAppPlayerState.currentTrack != null) {
                        InAppMusicPlayer.previous()
                    } else {
                        MediaPlaybackController.skipPrevious()
                    }
                },
                onSeekTo = { pos ->
                    if (inAppPlayerState.currentTrack != null) {
                        InAppMusicPlayer.seekTo(pos)
                    } else {
                        MediaPlaybackController.seekTo(pos)
                    }
                },
                onSkipBySeconds = { delta ->
                    if (inAppPlayerState.currentTrack != null) {
                        if (delta >= 0) InAppMusicPlayer.skipForward(delta * 1000L)
                        else InAppMusicPlayer.skipBackward(-delta * 1000L)
                    } else {
                        MediaPlaybackController.skipBySeconds(delta)
                    }
                },
                onGrantNotificationAccess = { MediaPlaybackController.openNotificationAccessSettings(context) },
                onDismiss = { showWorkoutMusicSheet = false }
            )
        }
    }
}
