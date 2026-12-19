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
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.astra.app.data.model.DockBadgeEventStore
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.model.computeDockBadges
import com.astra.app.data.permissions.PermissionHelper
import com.astra.app.data.remote.AuthState
import com.astra.app.data.remote.LivePlaybackSyncManager
import com.astra.app.data.remote.REMOTE_CMD_NEXT
import com.astra.app.data.remote.REMOTE_CMD_PAUSE
import com.astra.app.data.remote.REMOTE_CMD_PLAY
import com.astra.app.data.remote.REMOTE_CMD_PREVIOUS
import com.astra.app.data.remote.REMOTE_CMD_STOP
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.reports.AstraReportTimeframe
import com.astra.app.data.reports.AstraReportType
import com.astra.app.data.wellness.HealthConnectAvailability
import com.astra.app.data.wellness.HealthConnectManager
import com.astra.app.media.InAppMusicPlayer
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.MusicProvider
import com.astra.app.worker.MotivationReminderWorker
import com.astra.app.worker.TaskReminderWorker
import com.astra.app.ui.AstraViewModel
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.AstraWordmark
import com.astra.app.ui.components.NowBarStack
import com.astra.app.ui.components.ReportCenterSheet
import com.astra.app.ui.components.SecondaryIconButton
import com.astra.app.ui.components.WorkoutMusicSheet
import com.astra.app.ui.electric.ElectricDockBadge
import com.astra.app.ui.electric.ElectricDockTab
import com.astra.app.ui.electric.ElectricFloatingDock
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.screens.AiCoachScreen
import com.astra.app.ui.screens.BodyMetricsScreen
import com.astra.app.ui.screens.ChangelogScreen
import com.astra.app.ui.screens.DashboardScreen
import com.astra.app.ui.screens.EditBodyProfileScreen
import com.astra.app.ui.screens.ElectricExperienceScreen
import com.astra.app.ui.screens.GamificationScreen
import com.astra.app.ui.screens.LogWorkoutScreen
import com.astra.app.ui.screens.NutritionScreen
import com.astra.app.ui.screens.NutritionSubSection
import com.astra.app.ui.screens.OnboardingScreen
import com.astra.app.ui.screens.PermissionSetupScreen
import com.astra.app.ui.screens.PlanScreen
import com.astra.app.ui.screens.ProfileScreen
import com.astra.app.ui.screens.ProfileSetupScreen
import com.astra.app.ui.screens.RoutineEditorScreen
import com.astra.app.ui.screens.SaveWorkoutScreen
import com.astra.app.ui.screens.SettingsScreen
import com.astra.app.ui.screens.WeeklyReportScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.screens.WorkoutCelebrationScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.screens.WorkoutsSubTab
import com.astra.app.ui.screens.settings.AiCoachSettingsScreen
import com.astra.app.ui.screens.settings.AppearanceSettingsScreen
import com.astra.app.ui.screens.settings.DataAndUnitsSettingsScreen
import com.astra.app.ui.screens.settings.MusicSettingsScreen
import com.astra.app.ui.screens.settings.NotificationSettingsScreen
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.AstraThemeRegistry
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.widget.PlannerWidgetUpdater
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
    SETTINGS_APPEARANCE("Appearance"),
    SETTINGS_MUSIC("Workout Music"),
    SETTINGS_AI_COACH("AI Coach"),
    SETTINGS_NOTIFICATIONS("Notifications"),
    SETTINGS_DATA("Units, Backup & Data"),
    AI_COACH("AI Coach"),
    BODY_METRICS("Body & Targets"),
    WEEKLY_REPORT("Weekly Report"),
    BADGES("Milestones & Badges"),
    CHANGELOG("What's New"),
    ELECTRIC_EXPERIENCE("Electric Experience")
}

class MainActivity : ComponentActivity() {

    private var deepLinkState by mutableStateOf<PlannerWidgetUpdater.PlannerDeepLinkRequest?>(null)
    private var launchActionState by mutableStateOf<Pair<Long, String>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_ASTRA)
        UserSessionManager.ensureInitialized(this)
        val prefs = UserSessionManager.scopedPrefs(this, "astra_prefs")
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
        launchActionState = PlannerWidgetUpdater.extractLaunchAction(intent)?.let { System.nanoTime() to it }
        val openTab = when {
            intent?.getStringExtra(TaskReminderWorker.EXTRA_OPEN_TAB) == "PLAN" -> AstraTab.PLAN
            PlannerWidgetUpdater.extractLaunchAction(intent) == PlannerWidgetUpdater.ACTION_LAUNCH_WORKOUTS -> AstraTab.WORKOUTS
            PlannerWidgetUpdater.extractLaunchAction(intent) == PlannerWidgetUpdater.ACTION_LAUNCH_NUTRITION -> AstraTab.NUTRITION
            PlannerWidgetUpdater.extractLaunchAction(intent) == PlannerWidgetUpdater.ACTION_LAUNCH_BARCODE_SCANNER -> AstraTab.NUTRITION
            PlannerWidgetUpdater.extractLaunchAction(intent) == PlannerWidgetUpdater.ACTION_LAUNCH_WELLNESS -> AstraTab.WELLNESS
            else -> AstraTab.TODAY
        }
        setContent {
            AstraRoot(
                initialThemeMode = initialMode,
                initialCustomThemeId = savedCustomThemeId,
                initialTab = openTab,
                deepLinkRequest = deepLinkState,
                onConsumeDeepLink = { deepLinkState = null },
                launchActionRequest = launchActionState,
                onConsumeLaunchAction = { launchActionState = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        PlannerWidgetUpdater.extractDeepLink(intent)?.let { req ->
            deepLinkState = req
        }
        PlannerWidgetUpdater.extractLaunchAction(intent)?.let { action ->
            launchActionState = System.nanoTime() to action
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
    launchActionRequest: Pair<Long, String>? = null,
    onConsumeLaunchAction: () -> Unit = {},
    viewModel: AstraViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val authState by viewModel.authState.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val profileSetupCompleted by viewModel.profileSetupCompleted.collectAsStateWithLifecycle()
    val profileSetupResolved by viewModel.profileSetupResolved.collectAsStateWithLifecycle()
    val cloudSyncOnSignInResolved by viewModel.cloudSyncOnSignInResolved.collectAsStateWithLifecycle()
    val celebrationSummary by viewModel.celebrationSummary.collectAsStateWithLifecycle()
    val recoveryPlanChecks by viewModel.recoveryPlanChecks.collectAsStateWithLifecycle()
    val recoveryProtocolState by viewModel.recoveryProtocolState.collectAsStateWithLifecycle()
    val healthConnectState by viewModel.healthConnectState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val healthConnectPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = HealthConnectManager.createRequestPermissionsContract()
    ) { granted ->
        if (granted.containsAll(HealthConnectManager.REQUIRED_PERMISSIONS)) {
            viewModel.syncHealthConnect()
        }
    }
    val onConnectHealthConnect: () -> Unit = {
        when (HealthConnectManager.getAvailability(context)) {
            HealthConnectAvailability.AVAILABLE -> {
                runCatching {
                    healthConnectPermissionLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                }
            }
            HealthConnectAvailability.UPDATE_REQUIRED -> {
                HealthConnectManager.openHealthConnectStore(context)
            }
            HealthConnectAvailability.UNAVAILABLE -> Unit
        }
    }
    val externalNowPlaying by MediaPlaybackController.state.collectAsStateWithLifecycle()
    val inAppPlayerState by InAppMusicPlayer.state.collectAsStateWithLifecycle()
    val remotePlaybackState by LivePlaybackSyncManager.remotePlaybackState.collectAsStateWithLifecycle()
    val nowPlaying = remember(inAppPlayerState, externalNowPlaying) {
        InAppMusicPlayer.resolveMergedNowPlaying(inAppPlayerState, externalNowPlaying)
    }

    LaunchedEffect(Unit) {
        InAppMusicPlayer.ensureInitialized(context)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    var currentTab by rememberSaveable { mutableStateOf(initialTab) }
    var secondaryScreen by rememberSaveable { mutableStateOf<SecondaryScreen?>(null) }
    var secondaryReturnToRoot by rememberSaveable { mutableStateOf(false) }
    var nutritionSubSectionName by rememberSaveable { mutableStateOf(NutritionSubSection.TODAY.name) }
    var nutritionProgressTabName by rememberSaveable { mutableStateOf(ProgressSubTab.OVERVIEW.name) }
    var editingProfile by rememberSaveable { mutableStateOf(false) }
    var isWorkoutLoggerExpanded by rememberSaveable { mutableStateOf(false) }
    var showSaveWorkoutStep by rememberSaveable { mutableStateOf(false) }
    var showWorkoutMusicSheet by rememberSaveable { mutableStateOf(false) }
    var requestedWorkoutsSubTab by rememberSaveable { mutableStateOf<WorkoutsSubTab?>(null) }
    var reportCenterLaunch by remember { mutableStateOf<Pair<AstraReportType, AstraReportTimeframe>?>(null) }
    var signedOutToSwitch by rememberSaveable { mutableStateOf(false) }
    var prefilledCoachPrompt by rememberSaveable { mutableStateOf<String?>(null) }
    var isMiniPlayerDismissed by rememberSaveable { mutableStateOf(false) }
    var launchBarcodeScanToken by rememberSaveable { mutableStateOf(0L) }
    var dismissedTrackSignature by rememberSaveable { mutableStateOf("") }
    var dismissedSawPaused by rememberSaveable { mutableStateOf(false) }
    var dismissedRemoteSignature by rememberSaveable { mutableStateOf("") }
    var showMusicAccessDisclosure by remember { mutableStateOf(false) }
    var initialPermissionsPrompted by rememberSaveable {
        mutableStateOf(
            UserSessionManager.isInitialPermissionsPrompted(context) ||
                PermissionHelper.areAllRequiredPermissionsGranted(context).also { allGranted ->
                    if (allGranted) {
                        UserSessionManager.setInitialPermissionsPrompted(context, true)
                    }
                }
        )
    }

    LaunchedEffect(currentTab, authState) {
        if (currentTab == AstraTab.WELLNESS &&
            com.astra.app.data.wellness.SleepInferenceManager.hasUsageAccess(context)
        ) {
            viewModel.syncAutoDetectedSleep()
        }
        if (authState is AuthState.Authenticated) {
            viewModel.syncCloudIfNewerInForeground()
        }
        viewModel.syncHealthConnect()
    }

    LaunchedEffect(authState, lifecycleOwner) {
        val authed = authState as? AuthState.Authenticated
        if (authed != null) {
            LivePlaybackSyncManager.startPublishingForUser(context, authed.userId)
            lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
                coroutineScope {
                    launch {
                        while (true) {
                            delay(15_000L)
                            viewModel.syncCloudIfNewerInForeground()
                        }
                    }
                    launch {
                        LivePlaybackSyncManager.runForegroundRealtimeSession(context, authed.userId)
                    }
                }
            }
        } else {
            LivePlaybackSyncManager.stopAndClearSession()
        }
    }

    LaunchedEffect(isMiniPlayerDismissed) {
        LivePlaybackSyncManager.notifyLocalExternalDismissed(isMiniPlayerDismissed)
    }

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

    LaunchedEffect(
        remotePlaybackState?.sourceDeviceId,
        remotePlaybackState?.title,
        remotePlaybackState?.artist,
        remotePlaybackState?.isPlaying
    ) {
        val remote = remotePlaybackState
        if (remote == null) {
            dismissedRemoteSignature = ""
        } else {
            val remoteSig = "${remote.sourceDeviceId}|${remote.title}|${remote.artist}"
            if (remote.isPlaying && remoteSig != dismissedRemoteSignature) {
                dismissedRemoteSignature = ""
                isMiniPlayerDismissed = false
            }
        }
    }

    LaunchedEffect(deepLinkRequest?.token) {
        if (deepLinkRequest != null) {
            secondaryScreen = null
            currentTab = AstraTab.PLAN
        }
    }

    LaunchedEffect(launchActionRequest?.first) {
        val action = launchActionRequest?.second ?: return@LaunchedEffect
        secondaryScreen = null
        when (action) {
            PlannerWidgetUpdater.ACTION_LAUNCH_BARCODE_SCANNER -> {
                nutritionSubSectionName = NutritionSubSection.TODAY.name
                currentTab = AstraTab.NUTRITION
                launchBarcodeScanToken = System.nanoTime()
            }
            PlannerWidgetUpdater.ACTION_LAUNCH_NUTRITION -> {
                nutritionSubSectionName = NutritionSubSection.TODAY.name
                currentTab = AstraTab.NUTRITION
            }
            PlannerWidgetUpdater.ACTION_LAUNCH_WORKOUTS -> {
                currentTab = AstraTab.WORKOUTS
            }
            PlannerWidgetUpdater.ACTION_LAUNCH_WELLNESS -> {
                currentTab = AstraTab.WELLNESS
            }
        }
        onConsumeLaunchAction()
    }

    LaunchedEffect(state.activeSession?.id) {
        if (state.activeSession == null) {
            isWorkoutLoggerExpanded = false
            showSaveWorkoutStep = false
        }
    }

    BackHandler(enabled = editingProfile || state.routineEditorDraft != null || celebrationSummary != null || showSaveWorkoutStep || isWorkoutLoggerExpanded || secondaryScreen != null) {
        when {
            editingProfile -> editingProfile = false
            state.routineEditorDraft != null -> viewModel.dismissRoutineEditor()
            celebrationSummary != null -> {
                viewModel.dismissWorkoutCelebration()
                showSaveWorkoutStep = false
                isWorkoutLoggerExpanded = false
            }
            showSaveWorkoutStep -> showSaveWorkoutStep = false
            isWorkoutLoggerExpanded -> isWorkoutLoggerExpanded = false
            secondaryScreen == SecondaryScreen.SETTINGS -> {
                secondaryScreen = SecondaryScreen.PROFILE
            }
            secondaryScreen == SecondaryScreen.SETTINGS_AI_COACH -> {
                secondaryScreen = if (secondaryReturnToRoot) SecondaryScreen.AI_COACH else SecondaryScreen.SETTINGS
                if (secondaryReturnToRoot) secondaryReturnToRoot = false
            }
            secondaryScreen == SecondaryScreen.SETTINGS_APPEARANCE ||
                secondaryScreen == SecondaryScreen.SETTINGS_MUSIC ||
                secondaryScreen == SecondaryScreen.SETTINGS_NOTIFICATIONS ||
                secondaryScreen == SecondaryScreen.SETTINGS_DATA -> {
                secondaryScreen = SecondaryScreen.SETTINGS
            }
            secondaryScreen == SecondaryScreen.CHANGELOG -> {
                secondaryScreen = if (secondaryReturnToRoot) null else SecondaryScreen.SETTINGS_DATA
                if (secondaryReturnToRoot) secondaryReturnToRoot = false
            }
            secondaryScreen == SecondaryScreen.BODY_METRICS ||
                secondaryScreen == SecondaryScreen.WEEKLY_REPORT ||
                secondaryScreen == SecondaryScreen.BADGES ||
                secondaryScreen == SecondaryScreen.ELECTRIC_EXPERIENCE -> {
                secondaryScreen = if (secondaryReturnToRoot) null else SecondaryScreen.PROFILE
                if (secondaryReturnToRoot) secondaryReturnToRoot = false
            }
            else -> secondaryScreen = null
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    MediaPlaybackController.syncPermissionAndRefresh(context)
                    if (com.astra.app.data.wellness.SleepInferenceManager.hasUsageAccess(context)) {
                        viewModel.syncAutoDetectedSleep()
                    }
                    viewModel.syncCloudOnResume()
                    runCatching { MotivationReminderWorker.ensureScheduled(context) }
                    if (!initialPermissionsPrompted && PermissionHelper.areAllRequiredPermissionsGranted(context)) {
                        UserSessionManager.setInitialPermissionsPrompted(context, true)
                        initialPermissionsPrompted = true
                    }
                }
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    viewModel.flushCloudSyncIfPending()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        MediaPlaybackController.syncPermissionAndRefresh(context)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.profile?.themeMode, state.activeUserId) {
        val mode = state.profile?.themeMode ?: return@LaunchedEffect
        UserSessionManager.scopedPrefs(context, "astra_prefs", state.activeUserId)
            .edit()
            .putString("theme_mode", mode.name)
            .apply()
    }

    AstraTheme(
        themeMode = state.profile?.themeMode ?: initialThemeMode,
        customThemeId = state.customThemeId ?: initialCustomThemeId
    ) {
        val scaffoldBg = if (AstraTheme.colors.hasCustomBackdrop) Color.Transparent else MaterialTheme.colorScheme.background
        val isAuthenticated = authState is AuthState.Authenticated
        val expectedUserId = (authState as? AuthState.Authenticated)?.userId
            ?: if (authState is AuthState.Guest) UserSessionManager.GUEST_USER_ID else null
        val isDbSynchronized = expectedUserId != null &&
            !state.isLoading &&
            state.activeUserId == expectedUserId &&
            profileSetupResolved &&
            (!isAuthenticated || cloudSyncOnSignInResolved)

        val rootRoute = when {
            authState is AuthState.Loading -> "splash"
            authState is AuthState.Unauthenticated -> "onboarding"
            !isDbSynchronized -> "splash"
            showSaveWorkoutStep && state.activeSession != null -> "main"
            !profileSetupCompleted || state.profile == null -> "profile_setup"
            !initialPermissionsPrompted -> "permissions_setup"
            editingProfile -> "edit_profile"
            else -> "main"
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AstraTheme.spec.backdropRenderer?.invoke()
            Crossfade(
                targetState = rootRoute,
                animationSpec = tween(durationMillis = 320),
                label = "astraAuthRootRoute"
            ) { route ->
                when (route) {
                    "splash" -> {
                        val logoScale = remember { Animatable(0.94f) }
                        val logoAlpha = remember { Animatable(0f) }
                        LaunchedEffect(Unit) {
                            launch {
                                logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 280))
                            }
                            launch {
                                logoScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF0A0A0B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                                modifier = Modifier.graphicsLayer {
                                    scaleX = logoScale.value
                                    scaleY = logoScale.value
                                    alpha = logoAlpha.value
                                }
                            ) {
                                AstraLogoMark(
                                    size = 104.dp,
                                    tint = Color.White
                                )
                                AstraWordmark(
                                    modifier = Modifier.width(216.dp),
                                    tint = Color.White,
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }
                    }

                    "onboarding" -> {
                        OnboardingScreen(
                            initialPage = if (signedOutToSwitch) 2 else 0,
                            isSigningIn = authBusy,
                            authError = authError,
                            onContinueWithGoogle = {
                                viewModel.signInWithGoogle(context) { res ->
                                    if (res.isSuccess) {
                                        signedOutToSwitch = false
                                    }
                                }
                            },
                            onContinueAsGuest = {
                                viewModel.continueAsGuest {
                                    signedOutToSwitch = false
                                }
                            }
                        )
                    }

                    "profile_setup" -> {
                        val setupInitialName = (authState as? AuthState.Authenticated)?.name.orEmpty()
                        ProfileSetupScreen(
                            initialName = setupInitialName,
                            onCompleteSetup = { submission ->
                                viewModel.completeProfileSetup(submission) {
                                    secondaryScreen = null
                                    currentTab = AstraTab.TODAY
                                }
                            }
                        )
                    }

                    "permissions_setup" -> {
                        PermissionSetupScreen(
                            onUsageAccessGranted = {
                                viewModel.syncAutoDetectedSleep()
                            },
                            onMusicAccessGranted = {
                                MediaPlaybackController.syncPermissionAndRefresh(context)
                            },
                            onComplete = {
                                initialPermissionsPrompted = true
                                secondaryScreen = null
                                currentTab = AstraTab.TODAY
                                runCatching { MotivationReminderWorker.ensureScheduled(context) }
                            }
                        )
                    }

                    "edit_profile" -> {
                        Scaffold(containerColor = scaffoldBg) { padding ->
                            EditBodyProfileScreen(
                                existingProfile = state.profile,
                                weightUnit = state.weightUnit,
                                heightUnit = state.heightUnit,
                                onWeightUnitChange = viewModel::setWeightUnit,
                                onHeightUnitChange = viewModel::setHeightUnit,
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
                                onBack = { editingProfile = false },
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
            } else if (celebrationSummary != null) {
                Scaffold(containerColor = scaffoldBg) { padding ->
                    WorkoutCelebrationScreen(
                        summary = celebrationSummary!!,
                        weightUnit = state.weightUnit,
                        onDone = {
                            viewModel.dismissWorkoutCelebration()
                            showSaveWorkoutStep = false
                            isWorkoutLoggerExpanded = false
                            secondaryScreen = null
                            currentTab = AstraTab.WORKOUTS
                        },
                        onShowMessage = {},
                        modifier = Modifier.padding(top = padding.calculateTopPadding())
                    )
                }
            } else if (showSaveWorkoutStep && state.activeSession != null) {
                Scaffold(containerColor = scaffoldBg) { padding ->
                    SaveWorkoutScreen(
                        session = state.activeSession!!,
                        sessionSets = state.activeSessionSets,
                        authState = authState,
                        activeUserId = state.activeUserId,
                        authBusy = authBusy,
                        authError = authError,
                        onSignInWithGoogle = { viewModel.signInWithGoogle(context) },
                        weightUnit = state.weightUnit,
                        onBackToWorkout = { showSaveWorkoutStep = false },
                        onSaveWorkout = { title, notes, completedMillis, epochDay, gymName, photoUri ->
                            viewModel.saveAndCompleteWorkoutSession(
                                title = title,
                                notes = notes,
                                completedAtMillis = completedMillis,
                                dateEpochDay = epochDay,
                                gymName = gymName,
                                photoUri = photoUri
                            ) {
                                showSaveWorkoutStep = false
                                isWorkoutLoggerExpanded = false
                            }
                        },
                        onDiscardWorkout = {
                            showSaveWorkoutStep = false
                            isWorkoutLoggerExpanded = false
                            viewModel.discardActiveWorkout()
                        },
                        modifier = Modifier.padding(top = padding.calculateTopPadding())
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
                        onFinishWorkout = { _ ->
                            showSaveWorkoutStep = true
                        },
                        onDiscardWorkout = {
                            showSaveWorkoutStep = false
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
                val activeSession = state.activeSession
                val hasLocalInApp = inAppPlayerState.currentTrack != null && !inAppPlayerState.isDismissed
                val hasLocalExternal = externalNowPlaying.hasPermission &&
                    externalNowPlaying.hasActiveSession &&
                    !isMiniPlayerDismissed
                val hasLocalAudio = hasLocalInApp || hasLocalExternal
                val activeRemotePlayback = if (!hasLocalAudio && !isMiniPlayerDismissed && authState is AuthState.Authenticated) {
                    remotePlaybackState?.takeIf { remote ->
                        val remoteSig = "${remote.sourceDeviceId}|${remote.title}|${remote.artist}"
                        remoteSig != dismissedRemoteSignature
                    }
                } else null
                val barNowPlaying = remember(nowPlaying, activeRemotePlayback) {
                    activeRemotePlayback?.toNowPlayingState() ?: nowPlaying
                }
                val showNowPlayingBar = state.miniPlayerEnabled &&
                    (hasLocalInApp || hasLocalExternal || activeRemotePlayback != null)
                val hasDeck = activeSession != null && showNowPlayingBar
                val hasSingleBar = (activeSession != null) xor showNowPlayingBar
                val floatingStackHeight = when {
                    hasDeck -> 148.dp
                    hasSingleBar -> 138.dp
                    else -> 72.dp
                }

                Scaffold(
                    containerColor = scaffoldBg
                ) { padding ->
                    val contentModifier = Modifier.padding(top = padding.calculateTopPadding())
                    val bottomDockClearance = padding.calculateBottomPadding() + floatingStackHeight
                    CompositionLocalProvider(LocalBottomDockClearance provides bottomDockClearance) {
                        Box(modifier = Modifier.fillMaxSize()) {
                    val activeSecondary = secondaryScreen
                    if (activeSecondary == SecondaryScreen.PROFILE) {
                        ProfileScreen(
                            state = state,
                            authState = authState,
                            onSignInWithGoogle = { viewModel.signInWithGoogle(context) },
                            onSignOut = {
                                signedOutToSwitch = true
                                viewModel.signOut {
                                    secondaryScreen = null
                                    currentTab = AstraTab.TODAY
                                }
                            },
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
                                requestedWorkoutsSubTab = WorkoutsSubTab.HISTORY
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
                            authState = authState,
                            onSignInWithGoogle = { viewModel.signInWithGoogle(context) },
                            onSignOut = {
                                signedOutToSwitch = true
                                viewModel.signOut {
                                    secondaryScreen = null
                                    currentTab = AstraTab.TODAY
                                }
                            },
                            onBack = { secondaryScreen = SecondaryScreen.PROFILE },
                            onOpenAppearance = { secondaryScreen = SecondaryScreen.SETTINGS_APPEARANCE },
                            onOpenMusic = { secondaryScreen = SecondaryScreen.SETTINGS_MUSIC },
                            onOpenAiCoach = { secondaryScreen = SecondaryScreen.SETTINGS_AI_COACH },
                            onOpenNotifications = { secondaryScreen = SecondaryScreen.SETTINGS_NOTIFICATIONS },
                            onOpenDataAndUnits = { secondaryScreen = SecondaryScreen.SETTINGS_DATA },
                            onOpenPdfReports = {
                                reportCenterLaunch = AstraReportType.COMPLETE_PERFORMANCE to AstraReportTimeframe.SEVEN_DAYS
                            },
                            healthConnectState = healthConnectState,
                            onConnectHealthConnect = onConnectHealthConnect,
                            onSyncHealthConnect = { viewModel.syncHealthConnect() },
                            onDeleteAccountAndData = { onDone ->
                                viewModel.deleteAccountAndData { res ->
                                    if (res.isSuccess) {
                                        secondaryScreen = null
                                        currentTab = AstraTab.TODAY
                                    }
                                    onDone(res)
                                }
                            },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary == SecondaryScreen.SETTINGS_APPEARANCE) {
                        AppearanceSettingsScreen(
                            state = state,
                            onThemeModeChange = viewModel::setThemeMode,
                            onCustomThemeChange = viewModel::setCustomThemeId,
                            onBack = { secondaryScreen = SecondaryScreen.SETTINGS },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary == SecondaryScreen.SETTINGS_MUSIC) {
                        MusicSettingsScreen(
                            state = state,
                            onToggleMiniPlayer = viewModel::setMiniPlayerEnabled,
                            onSelectMusicProvider = viewModel::selectMusicProvider,
                            onBack = { secondaryScreen = SecondaryScreen.SETTINGS },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary == SecondaryScreen.SETTINGS_AI_COACH) {
                        AiCoachSettingsScreen(
                            state = state,
                            onAiServerStatusUpdated = viewModel::updateAiServerStatus,
                            onSaveGeminiKey = viewModel::saveGeminiApiKey,
                            onSaveUsdaKey = viewModel::saveUsdaApiKey,
                            onBack = {
                                if (secondaryReturnToRoot) {
                                    secondaryReturnToRoot = false
                                    secondaryScreen = SecondaryScreen.AI_COACH
                                } else {
                                    secondaryScreen = SecondaryScreen.SETTINGS
                                }
                            },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary == SecondaryScreen.SETTINGS_NOTIFICATIONS) {
                        NotificationSettingsScreen(
                            state = state,
                            onToggleHydrationReminders = viewModel::toggleHydrationReminders,
                            onToggleMealReminders = viewModel::toggleMealReminders,
                            onToggleWorkoutReminders = viewModel::toggleWorkoutReminders,
                            onToggleWindDownReminders = { enabled ->
                                viewModel.updateSleepSettings(
                                    state.profile?.sleepTargetHours ?: 8.0,
                                    enabled
                                )
                            },
                            onBack = { secondaryScreen = SecondaryScreen.SETTINGS },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary == SecondaryScreen.SETTINGS_DATA) {
                        DataAndUnitsSettingsScreen(
                            state = state,
                            onWeightUnitChange = viewModel::setWeightUnit,
                            onHeightUnitChange = viewModel::setHeightUnit,
                            onExportJson = viewModel::exportJsonString,
                            onImportJson = viewModel::importJsonBackup,
                            onOpenPdfReports = {
                                reportCenterLaunch = AstraReportType.COMPLETE_PERFORMANCE to AstraReportTimeframe.SEVEN_DAYS
                            },
                            onOpenChangelog = {
                                secondaryReturnToRoot = false
                                secondaryScreen = SecondaryScreen.CHANGELOG
                            },
                            onWipeAllData = {
                                viewModel.wipeAllData()
                                secondaryScreen = null
                                currentTab = AstraTab.TODAY
                            },
                            onBack = { secondaryScreen = SecondaryScreen.SETTINGS },
                            modifier = contentModifier
                        )
                    } else if (activeSecondary == SecondaryScreen.AI_COACH) {
                        AiCoachScreen(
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
                            onConsumeInitialPrompt = { prefilledCoachPrompt = null },
                            onBack = { secondaryScreen = null },
                            onOpenSettings = {
                                secondaryReturnToRoot = true
                                secondaryScreen = SecondaryScreen.SETTINGS_AI_COACH
                            },
                            isAuthenticated = authState is AuthState.Authenticated,
                            authBusy = authBusy,
                            authError = authError,
                            onSignInWithGoogle = { viewModel.signInWithGoogle(context) },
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
                                            SecondaryScreen.CHANGELOG -> if (secondaryReturnToRoot) null else SecondaryScreen.SETTINGS_DATA
                                            SecondaryScreen.BODY_METRICS,
                                            SecondaryScreen.WEEKLY_REPORT,
                                            SecondaryScreen.BADGES,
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
                                    onEditProfile = { editingProfile = true }
                                )
                                SecondaryScreen.WEEKLY_REPORT -> WeeklyReportScreen(
                                    state = state,
                                    onOpenPdfReport = {
                                        reportCenterLaunch = AstraReportType.COMPLETE_PERFORMANCE to AstraReportTimeframe.SEVEN_DAYS
                                    },
                                    onGenerateAiInsights = viewModel::generateWeeklyAiInsights
                                )
                                SecondaryScreen.BADGES -> GamificationScreen(state = state)
                                SecondaryScreen.CHANGELOG -> ChangelogScreen()
                                SecondaryScreen.ELECTRIC_EXPERIENCE -> ElectricExperienceScreen()
                                SecondaryScreen.PROFILE,
                                SecondaryScreen.SETTINGS,
                                SecondaryScreen.SETTINGS_APPEARANCE,
                                SecondaryScreen.SETTINGS_MUSIC,
                                SecondaryScreen.SETTINGS_AI_COACH,
                                SecondaryScreen.SETTINGS_NOTIFICATIONS,
                                SecondaryScreen.SETTINGS_DATA -> Unit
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
                                healthConnectState = healthConnectState,
                                onConnectHealthConnect = onConnectHealthConnect,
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
                                onOpenNutritionPdf = {
                                    reportCenterLaunch = AstraReportType.NUTRITION_METABOLIC to AstraReportTimeframe.THIRTY_DAYS
                                },
                                onOpenProfile = {
                                    secondaryReturnToRoot = false
                                    secondaryScreen = SecondaryScreen.PROFILE
                                },
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                launchBarcodeScanToken = launchBarcodeScanToken,
                                onConsumeLaunchBarcodeScan = { launchBarcodeScanToken = 0L },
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
                                onConnectMusicAccess = { showMusicAccessDisclosure = true },
                                onDismissMusicPrompt = viewModel::dismissMusicPrompt,
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                onRetryPhotoUpload = viewModel::retryWorkoutPhotoUpload,
                                onRetryPendingPhotoUploads = viewModel::retryPendingWorkoutPhotoUploads,
                                onDownloadMissingWorkoutPhotos = viewModel::downloadMissingWorkoutPhotos,
                                requestedSubTab = requestedWorkoutsSubTab,
                                onConsumeRequestedSubTab = { requestedWorkoutsSubTab = null },
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                modifier = contentModifier
                            )
                            AstraTab.WELLNESS -> WellnessScreen(
                                state = state,
                                onShiftDay = viewModel::shiftSelectedDay,
                                onSelectToday = viewModel::selectToday,
                                onQuickAddWater = { ml, label -> viewModel.logWater(ml, label) },
                                onNavigateToWorkouts = {
                                    if (state.activeSession != null) {
                                        isWorkoutLoggerExpanded = true
                                    } else {
                                        currentTab = AstraTab.WORKOUTS
                                    }
                                },
                                onLogSleep = viewModel::logSleep,
                                onDeleteSleepLog = viewModel::deleteSleepLog,
                                onUpdateSleepSettings = viewModel::updateSleepSettings,
                                onAddHabit = viewModel::addHabit,
                                onDeleteHabit = viewModel::deleteHabit,
                                onToggleHabit = viewModel::toggleHabitToday,
                                onSyncAutoSleep = viewModel::syncAutoDetectedSleep,
                                completedRecoveryPlanIds = recoveryPlanChecks[state.selectedEpochDay].orEmpty(),
                                onToggleRecoveryPlanItem = { itemId ->
                                    viewModel.toggleRecoveryPlanItem(state.selectedEpochDay, itemId)
                                },
                                recoveryProtocolState = recoveryProtocolState,
                                onSelectNextRoutineOverride = { overrideValue ->
                                    viewModel.setNextRoutineOverride(state.selectedEpochDay, overrideValue)
                                },
                                onToggleProtocolStep = { phase, stepId ->
                                    viewModel.toggleProtocolManualStep(state.selectedEpochDay, phase, stepId)
                                },
                                onResolveProtocolMiss = { epochDay, phaseKey, stepId, status ->
                                    viewModel.resolveProtocolMiss(epochDay, phaseKey, stepId, status)
                                },
                                healthConnectState = healthConnectState,
                                onConnectHealthConnect = onConnectHealthConnect,
                                onSyncHealthConnect = { viewModel.syncHealthConnect() },
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                modifier = contentModifier
                            )
                            AstraTab.PLAN -> PlanScreen(
                                state = state,
                                onSaveTaskDraft = viewModel::saveTaskDraft,
                                onToggleTask = viewModel::toggleTask,
                                onRestoreTask = viewModel::restoreTask,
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
                                onAddHabit = viewModel::addHabit,
                                onDeleteHabit = viewModel::deleteHabit,
                                onToggleHabit = viewModel::toggleHabitToday,
                                onOpenProfile = { secondaryScreen = SecondaryScreen.PROFILE },
                                onOpenAiCoach = { secondaryScreen = SecondaryScreen.AI_COACH },
                                deepLinkRequest = deepLinkRequest,
                                onConsumeDeepLink = onConsumeDeepLink,
                                onShowMessage = {},
                                modifier = contentModifier
                            )
                        }
                    }
                            if (activeSecondary != SecondaryScreen.AI_COACH) {
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Transparent)
                                        .navigationBarsPadding()
                                ) {
                                if (activeSession != null || showNowPlayingBar) {
                                    NowBarStack(
                                        activeSession = activeSession,
                                        currentExerciseName = activeMiniExerciseName,
                                        setsCount = state.activeSessionSets.size,
                                        onExpandWorkout = { isWorkoutLoggerExpanded = true },
                                        onDiscardWorkout = viewModel::discardActiveWorkout,
                                        nowPlaying = barNowPlaying,
                                        showMusicBar = showNowPlayingBar,
                                        onTogglePlayPause = {
                                            val authed = authState as? AuthState.Authenticated
                                            when {
                                                activeRemotePlayback != null && authed != null -> {
                                                    val cmd = if (barNowPlaying.isPlaying) REMOTE_CMD_PAUSE else REMOTE_CMD_PLAY
                                                    LivePlaybackSyncManager.sendRemoteCommand(
                                                        context = context,
                                                        userId = authed.userId,
                                                        command = cmd
                                                    )
                                                }
                                                inAppPlayerState.currentTrack != null -> InAppMusicPlayer.togglePlayPause()
                                                else -> MediaPlaybackController.togglePlayPause()
                                            }
                                        },
                                        onPlay = {
                                            val authed = authState as? AuthState.Authenticated
                                            when {
                                                activeRemotePlayback != null && authed != null -> {
                                                    LivePlaybackSyncManager.sendRemoteCommand(
                                                        context = context,
                                                        userId = authed.userId,
                                                        command = REMOTE_CMD_PLAY
                                                    )
                                                }
                                                inAppPlayerState.currentTrack != null -> InAppMusicPlayer.play()
                                                else -> MediaPlaybackController.playPlayback()
                                            }
                                        },
                                        onPause = {
                                            val authed = authState as? AuthState.Authenticated
                                            when {
                                                activeRemotePlayback != null && authed != null -> {
                                                    LivePlaybackSyncManager.sendRemoteCommand(
                                                        context = context,
                                                        userId = authed.userId,
                                                        command = REMOTE_CMD_PAUSE
                                                    )
                                                }
                                                inAppPlayerState.currentTrack != null -> InAppMusicPlayer.pause()
                                                else -> MediaPlaybackController.pausePlayback()
                                            }
                                        },
                                        onNextTrack = {
                                            val authed = authState as? AuthState.Authenticated
                                            when {
                                                activeRemotePlayback != null && authed != null -> {
                                                    LivePlaybackSyncManager.sendRemoteCommand(
                                                        context = context,
                                                        userId = authed.userId,
                                                        command = REMOTE_CMD_NEXT
                                                    )
                                                }
                                                inAppPlayerState.currentTrack != null -> InAppMusicPlayer.next()
                                                else -> MediaPlaybackController.skipNext()
                                            }
                                        },
                                        onPreviousTrack = {
                                            val authed = authState as? AuthState.Authenticated
                                            when {
                                                activeRemotePlayback != null && authed != null -> {
                                                    LivePlaybackSyncManager.sendRemoteCommand(
                                                        context = context,
                                                        userId = authed.userId,
                                                        command = REMOTE_CMD_PREVIOUS
                                                    )
                                                }
                                                inAppPlayerState.currentTrack != null -> InAppMusicPlayer.previous()
                                                else -> MediaPlaybackController.skipPrevious()
                                            }
                                        },
                                        onGrantMusicAccess = { showMusicAccessDisclosure = true },
                                        onOpenMusicSheet = { showWorkoutMusicSheet = true },
                                        onDismissMusic = {
                                            val authed = authState as? AuthState.Authenticated
                                            if (activeRemotePlayback != null && authed != null) {
                                                dismissedRemoteSignature = "${activeRemotePlayback.sourceDeviceId}|${activeRemotePlayback.title}|${activeRemotePlayback.artist}"
                                                isMiniPlayerDismissed = true
                                                LivePlaybackSyncManager.sendRemoteCommand(
                                                    context = context,
                                                    userId = authed.userId,
                                                    command = REMOTE_CMD_STOP
                                                )
                                            } else {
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
                                        }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                }
                                val todayEpoch = LocalDate.now().toEpochDay()
                                val dockEventStore = remember(context, state.activeUserId) {
                                    DockBadgeEventStore.getInstance(context)
                                }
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
                        }
                    }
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
                onGrantNotificationAccess = { showMusicAccessDisclosure = true },
                onDismiss = { showWorkoutMusicSheet = false }
            )
        }
        if (showMusicAccessDisclosure) {
            com.astra.app.ui.components.NotificationAccessDisclosureDialog(
                onConfirmContinue = {
                    showMusicAccessDisclosure = false
                    MediaPlaybackController.openNotificationAccessSettings(context)
                },
                onDismiss = { showMusicAccessDisclosure = false }
            )
        }
        reportCenterLaunch?.let { (initialType, initialTimeframe) ->
            ReportCenterSheet(
                initialReportType = initialType,
                initialTimeframe = initialTimeframe,
                recordRefreshKey = Triple(
                    state.allFoodLogs.size,
                    state.allWaterLogs.size,
                    state.workoutSessions.size + state.sleepLogs.size + state.rawWeights.size
                ),
                onComputeCounts = viewModel::computeReportRecordCounts,
                onGeneratePdf = viewModel::generatePdfReport,
                onShowMessage = {},
                onDismiss = { reportCenterLaunch = null }
            )
        }
    }
}
