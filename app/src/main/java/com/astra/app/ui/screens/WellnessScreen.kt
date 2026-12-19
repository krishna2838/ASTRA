package com.astra.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.JournalEntryEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.model.GoalDriverKind
import com.astra.app.data.model.GoalDriverStatus
import com.astra.app.data.model.GoalDriverSummary
import com.astra.app.data.model.ImpactSeverity
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.MuscleRecoveryState
import com.astra.app.data.model.MuscleRecoveryStatus
import com.astra.app.data.model.ProtocolPhase
import com.astra.app.data.model.ProtocolStep
import com.astra.app.data.model.ReadinessTier
import com.astra.app.data.model.RecoveryPlanItem
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.data.wellness.DetectedSleepEstimate
import com.astra.app.data.wellness.HealthConnectAvailability
import com.astra.app.data.wellness.HealthConnectManager
import com.astra.app.data.wellness.HealthConnectSyncState
import com.astra.app.data.wellness.RecoveryProtocolState
import com.astra.app.data.wellness.RecoveryProtocolStore
import com.astra.app.data.wellness.SleepInferenceManager
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraAiLogoButton
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.MindfulBreathingLauncherRow
import com.astra.app.ui.components.MindfulBreathingSheet
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.UsageAccessDisclosureDialog
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckbox
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.AstraActionTag
import com.astra.app.ui.electric.AstraFilterTabItem
import com.astra.app.ui.electric.AstraFilterTabs
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.electric.ElectricSwipeRow
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.electric.ElectricWeeklyBarChart
import com.astra.app.ui.electric.electricWell
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

enum class WellnessMainTab(val label: String) {
    RECOVERY("Recovery"),
    SLEEP("Sleep"),
    IMPACT("Impact")
}

private fun formatDurationHoursCompact(hours: Double): String {
    val totalMinutes = (hours * 60.0).roundToInt().coerceAtLeast(0)
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (m == 0) "${h}h" else "${h}h ${m}m"
}

@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WellnessScreen(
    state: AstraUiState,
    onShiftDay: (Long) -> Unit = {},
    onSelectToday: () -> Unit = {},
    onQuickAddWater: (Int, String) -> Unit = { _, _ -> },
    onNavigateToWorkouts: () -> Unit = {},
    onLogMood: (Int, Int, Int, String) -> Unit = { _, _, _, _ -> },
    onDeleteMoodLog: (MoodLogEntity) -> Unit = {},
    onSaveJournal: (JournalType, String, String) -> Unit = { _, _, _ -> },
    onDeleteJournal: (JournalEntryEntity) -> Unit = {},
    onLogSleep: (Double, Int, String, String, List<String>, String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteSleepLog: (SleepLogEntity) -> Unit = {},
    onUpdateSleepSettings: (Double, Boolean) -> Unit,
    onAddHabit: (String, RoutineTime, String) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onSyncAutoSleep: () -> Unit = {},
    completedRecoveryPlanIds: Set<String> = emptySet(),
    onToggleRecoveryPlanItem: (String) -> Unit = {},
    recoveryProtocolState: RecoveryProtocolState = RecoveryProtocolState(),
    onSelectNextRoutineOverride: (String?) -> Unit = {},
    onToggleProtocolStep: (String, String) -> Unit = { _, _ -> },
    onResolveProtocolMiss: (Long, String, String, String) -> Unit = { _, _, _, _ -> },
    healthConnectState: HealthConnectSyncState = HealthConnectSyncState(),
    onConnectHealthConnect: () -> Unit = {},
    onSyncHealthConnect: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenAiCoach: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var activeTab by rememberSaveable { mutableStateOf(WellnessMainTab.RECOVERY) }
    var hasUsageAccess by remember { mutableStateOf(SleepInferenceManager.hasUsageAccess(context)) }
    var detectedNights by remember { mutableStateOf<List<DetectedSleepEstimate>>(emptyList()) }
    var isSyncingSleep by remember { mutableStateOf(false) }
    var selectedSleepEpochDay by remember(state.selectedEpochDay) {
        mutableStateOf(state.selectedEpochDay)
    }
    var showManualSleepSheet by remember { mutableStateOf(false) }

    var showUsageDisclosureDialog by remember { mutableStateOf(false) }
    var showBreathingSheet by rememberSaveable { mutableStateOf(false) }
    var showNextRoutinePickerSheet by remember { mutableStateOf(false) }
    var selectedProtocolPhaseOverride by rememberSaveable(state.selectedEpochDay) {
        mutableStateOf<ProtocolPhase?>(null)
    }
    var impactWindowDays by rememberSaveable { mutableIntStateOf(7) }
    var selectedDriverKind by rememberSaveable { mutableStateOf<GoalDriverKind?>(null) }
    var activeDaysExpanded by rememberSaveable { mutableStateOf(false) }
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    suspend fun refreshSleepDetection(triggerRepoSync: Boolean) {
        hasUsageAccess = SleepInferenceManager.hasUsageAccess(context)
        if (!hasUsageAccess) {
            detectedNights = emptyList()
            return
        }
        val scanned = withContext(Dispatchers.IO) {
            SleepInferenceManager.syncRecentNights(context, daysBack = 8)
        }
        detectedNights = scanned
        if (triggerRepoSync) {
            onSyncAutoSleep()
        }
    }

    LaunchedEffect(hasUsageAccess, activeTab) {
        refreshSleepDetection(triggerRepoSync = hasUsageAccess)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                scope.launch {
                    val granted = SleepInferenceManager.hasUsageAccess(context)
                    refreshSleepDetection(triggerRepoSync = granted)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val nightsMap = remember(state.sleepLogs, detectedNights) {
        val combined = linkedMapOf<Long, SleepLogEntity>()
        state.sleepLogs.forEach { log ->
            combined.putIfAbsent(log.dateEpochDay, log)
        }
        detectedNights.forEach { est ->
            if (est.targetEpochDay > 0L) {
                combined.putIfAbsent(
                    est.targetEpochDay,
                    SleepLogEntity(
                        dateEpochDay = est.targetEpochDay,
                        durationHours = est.durationHours,
                        qualityRating = 4,
                        bedtimeLabel = est.bedtimeLabel,
                        wakeTimeLabel = est.wakeTimeLabel,
                        note = "Auto-detected from nighttime phone inactivity",
                        dateKey = est.dateKey,
                        bedtimeMillis = est.bedtimeMillis,
                        wakeTimeMillis = est.wakeTimeMillis
                    )
                )
            }
        }
        combined
    }

    val mergedLogsList = remember(nightsMap) {
        nightsMap.values.sortedByDescending { it.dateEpochDay }
    }
    val selectedNightLog = remember(nightsMap, selectedSleepEpochDay) {
        nightsMap[selectedSleepEpochDay]
    }
    val selectedDetected = remember(detectedNights, selectedSleepEpochDay) {
        detectedNights.firstOrNull { it.targetEpochDay == selectedSleepEpochDay }
    }

    val sleepBars = remember(mergedLogsList, profile.sleepTargetHours, state.selectedEpochDay) {
        WellnessCalculations.compute7DaySleepBars(
            logs = mergedLogsList,
            targetHours = profile.sleepTargetHours,
            todayEpochDay = state.selectedEpochDay
        )
    }
    val selectedBarIndex = remember(selectedSleepEpochDay, state.selectedEpochDay) {
        val diff = (state.selectedEpochDay - selectedSleepEpochDay).toInt()
        if (diff in 0..6) 6 - diff else null
    }
    val consistencyPct = remember(mergedLogsList, profile.sleepTargetHours) {
        val target = profile.sleepTargetHours.coerceAtLeast(1.0)
        if (mergedLogsList.isNotEmpty()) {
            val avg = mergedLogsList.take(7).map { it.durationHours }.average()
            ((avg / target) * 100.0).roundToInt().coerceIn(0, 100)
        } else 0
    }

    val displayDuration = when {
        selectedDetected != null -> selectedDetected.durationFormatted
        selectedNightLog != null -> formatDurationHoursCompact(selectedNightLog.durationHours)
        else -> "No sleep detected"
    }
    val displayBed = selectedDetected?.bedtimeLabel ?: selectedNightLog?.bedtimeLabel ?: "--"
    val displayWake = selectedDetected?.wakeTimeLabel ?: selectedNightLog?.wakeTimeLabel ?: "--"

    val todayDate = LocalDate.now()
    val selectedDate = LocalDate.ofEpochDay(state.selectedEpochDay)
    val isTodaySelected = selectedDate == todayDate
    val dayFmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM", Locale.US) }
    val selectedDayLabel = if (isTodaySelected) {
        "Today · ${selectedDate.format(dayFmt)}"
    } else {
        selectedDate.format(dayFmt)
    }

    val selectedNightTitle = if (selectedSleepEpochDay == state.selectedEpochDay) {
        if (isTodaySelected) "Last Night" else selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
    } else {
        LocalDate.ofEpochDay(selectedSleepEpochDay)
            .format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
    }

    val readiness = state.readiness
    val recoveryEngine = remember(
        state.selectedEpochDay,
        profile.goal,
        state.targets,
        profile.sleepTargetHours,
        state.workoutSessions,
        state.allSets,
        state.routinesWithExercises,
        state.exercises,
        mergedLogsList,
        state.foodLogs,
        state.waterLogs,
        recoveryProtocolState.routineOverrideByDate
    ) {
        WellnessCalculations.computeRecoveryEngine(
            epochDay = state.selectedEpochDay,
            goal = profile.goal,
            calorieTarget = state.targets?.calorieTarget ?: 0,
            proteinTargetG = state.targets?.proteinTargetG ?: 0,
            carbsTargetG = state.targets?.carbsTargetG ?: 0,
            waterTargetMl = state.targets?.waterTargetMl ?: 2500,
            sleepTargetHours = profile.sleepTargetHours,
            workoutSessions = state.workoutSessions,
            workoutSets = state.allSets,
            routines = state.routinesWithExercises,
            exercises = state.exercises,
            sleepLogs = mergedLogsList,
            foodLogsForDay = state.foodLogs,
            waterLogsForDay = state.waterLogs,
            routineOverride = recoveryProtocolState.overrideForDate(state.selectedEpochDay),
            healthConnectStepsToday = if (healthConnectState.hasPermissions) healthConnectState.stepsToday else null
        )
    }
    val activeProtocolPhase = selectedProtocolPhaseOverride ?: recoveryEngine.defaultPhase
    val activeProtocolSteps = when (activeProtocolPhase) {
        ProtocolPhase.POST_WORKOUT -> recoveryEngine.postWorkoutSteps
        ProtocolPhase.PRE_WORKOUT -> recoveryEngine.preWorkoutSteps
    }
    val activeProtocolDoneCount = activeProtocolSteps.count { step ->
        if (step.isAutoVerified) step.isAutoMet
        else recoveryProtocolState.isManualStepChecked(state.selectedEpochDay, activeProtocolPhase.key, step.id)
    }
    val goalImpactReport = remember(
        state.selectedEpochDay,
        impactWindowDays,
        profile.goal,
        state.weeklyWorkoutDaysTarget,
        state.targets,
        state.workoutSessions,
        state.allSets,
        mergedLogsList,
        state.allFoodLogs
    ) {
        WellnessCalculations.computeGoalImpactReport(
            endEpochDay = state.selectedEpochDay,
            windowDays = impactWindowDays,
            goal = profile.goal,
            weeklyWorkoutDaysTarget = state.weeklyWorkoutDaysTarget,
            calorieTarget = state.targets?.calorieTarget ?: 0,
            proteinTargetG = state.targets?.proteinTargetG ?: 0,
            workoutSessions = state.workoutSessions,
            workoutSets = state.allSets,
            sleepLogs = mergedLogsList,
            allFoodLogs = state.allFoodLogs
        )
    }

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)

    Column(modifier = modifier.fillMaxSize()) {
        ElectricTopBar(
            title = "Wellness",
            subtitleContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = { onShiftDay(-1L) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous day",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = selectedDayLabel,
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clickable(enabled = !isTodaySelected, onClick = onSelectToday)
                            .padding(horizontal = 4.dp)
                    )
                    IconButton(
                        onClick = { if (!isTodaySelected) onShiftDay(1L) },
                        enabled = !isTodaySelected,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next day",
                            tint = if (isTodaySelected) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            actions = {
                if (onOpenAiCoach != null) {
                    AstraAiLogoButton(onClick = onOpenAiCoach)
                }
                ProfileAvatarButton(
                    name = profile.name,
                    onClick = onOpenProfile
                )
            },
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
        )

        AstraSegmentedPicker(
            options = WellnessMainTab.entries,
            selectedOption = activeTab,
            optionLabel = { tab -> tab.label },
            onSelect = { activeTab = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 10.dp)
        )

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = listBottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (activeTab) {
                WellnessMainTab.RECOVERY -> {
                    // 1. Compact Cycle Hero Card (Readiness gauge + Last/Next training loop + 3 pills)
                    item(key = "readiness_hero") {
                        BentoHeroCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 22.dp,
                            contentPadding = 16.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val gaugeColor = when {
                                        !readiness.hasAnyRealData -> AstraTheme.colors.textTertiary
                                        readiness.tier == ReadinessTier.PEAK -> AstraTheme.colors.electricBlue
                                        readiness.tier == ReadinessTier.STEADY -> AstraTheme.colors.electricIceBlue
                                        else -> AstraTheme.colors.prAccent
                                    }
                                    ElectricArcGauge(
                                        progress = if (readiness.hasAnyRealData) (readiness.score / 100f) else 0f,
                                        centerText = if (readiness.hasAnyRealData) "${readiness.score}%" else "--",
                                        subtitle = "Recovered",
                                        arcColor = gaugeColor,
                                        gaugeSize = 84.dp,
                                        strokeWidth = 9.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (readiness.hasAnyRealData) readiness.tier.label else "No Data Yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraTheme.colors.contrastHeroContent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                readiness.hasAnyRealData -> readiness.tier.directive
                                                !hasUsageAccess -> "Enable Usage Access in Sleep to track automatically"
                                                else -> "Log sleep or a workout to see recovery"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AstraTheme.colors.contrastHeroMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "Last: ${recoveryEngine.lastWorkout?.summaryLabel ?: "No workouts yet"}",
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = AstraTheme.colors.contrastHeroMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            onClick = { showNextRoutinePickerSheet = true },
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Next: ${recoveryEngine.nextWorkout?.label ?: "No routines saved yet"}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = AstraTheme.colors.contrastHeroContent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Icon(
                                                    imageVector = Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Change next workout",
                                                    tint = AstraTheme.colors.contrastHeroContent,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                // 3 Human-Readable Pills: Sleep, Muscle, Protocol
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ReadinessSignalPill(
                                        label = "Sleep",
                                        value = if (readiness.sleepMinutes > 0) {
                                            WellnessCalculations.formatDurationMinutesCompact(readiness.sleepMinutes)
                                        } else "--",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ReadinessSignalPill(
                                        label = "Muscle",
                                        value = recoveryEngine.overallMusclePercent?.let { "$it%" } ?: "Fresh",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ReadinessSignalPill(
                                        label = "Checklist",
                                        value = if (activeProtocolSteps.isNotEmpty()) {
                                            "$activeProtocolDoneCount/${activeProtocolSteps.size}"
                                        } else "--",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // 2. Pre/Post Workout Protocol Card (4 goal-personalized steps per phase)
                    item(key = "pre_post_protocol_card") {
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = 16.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Pre & Post Workout",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (activeProtocolSteps.isNotEmpty()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = AstraTheme.colors.recessedTrack,
                                            border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder)
                                        ) {
                                            Text(
                                                text = "$activeProtocolDoneCount/${activeProtocolSteps.size} done",
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (activeProtocolDoneCount == activeProtocolSteps.size) {
                                                    Color(0xFF22C55E)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                AstraSegmentedPicker(
                                    options = ProtocolPhase.entries,
                                    selectedOption = activeProtocolPhase,
                                    optionLabel = { it.label },
                                    onSelect = { selectedProtocolPhaseOverride = it },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (activeProtocolSteps.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = AstraTheme.colors.recessedTrack,
                                        border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (activeProtocolPhase == ProtocolPhase.POST_WORKOUT) {
                                                "Complete a workout to unlock post-workout recovery"
                                            } else {
                                                "No routines saved yet — create one in Workouts"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                        )
                                    }
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        activeProtocolSteps.forEach { step ->
                                            val isDone = if (step.isAutoVerified) {
                                                step.isAutoMet
                                            } else {
                                                recoveryProtocolState.isManualStepChecked(
                                                    state.selectedEpochDay,
                                                    activeProtocolPhase.key,
                                                    step.id
                                                )
                                            }
                                            ProtocolStepRow(
                                                step = step,
                                                isCompleted = isDone,
                                                onToggleManual = {
                                                    haptics.tick(view)
                                                    onToggleProtocolStep(activeProtocolPhase.key, step.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Compact Muscle Recovery Strip (only muscles trained in last 72h)
                    item(key = "muscle_recovery_strip") {
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = 16.dp
                        ) {
                            if (recoveryEngine.muscleRecoveries.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Muscle Recovery",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Last 72h",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    recoveryEngine.muscleRecoveries.forEach { status ->
                                        MuscleRecoveryBarRow(status = status)
                                    }
                                }
                            } else {
                                Text(
                                    text = "All muscle groups fresh — ready for any routine",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // 4. Minimized "Mindful Breathing" Launcher Row
                    item(key = "mindful_breathing_launcher") {
                        MindfulBreathingLauncherRow(
                            onOpenSheet = { showBreathingSheet = true }
                        )
                    }
                }

                WellnessMainTab.SLEEP -> {
                    if (!hasUsageAccess) {
                        item(key = "sleep_usage_access_card") {
                            BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = 16.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = "Automatic Phone Sleep Tracking",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Grant Usage Access so ASTRA detects overnight bedtime, wake time, and sleep duration from screen-off history.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    ElectricButton(
                                        text = "Enable Auto Sleep Access",
                                        onClick = { showUsageDisclosureDialog = true },
                                        primaryAccent = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Selected Night Hero Card
                    item(key = "sleep_hero_card") {
                        BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = 16.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Bedtime,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = selectedNightTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraTheme.colors.contrastHeroContent
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        TextButton(
                                            enabled = !isSyncingSleep,
                                            onClick = {
                                                scope.launch {
                                                    isSyncingSleep = true
                                                    refreshSleepDetection(triggerRepoSync = true)
                                                    isSyncingSleep = false
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = "Sync auto-detected sleep",
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (isSyncingSleep) "Syncing" else "Sync")
                                        }
                                        TextButton(
                                            onClick = { showManualSleepSheet = true },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit or log sleep manually",
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Edit")
                                        }
                                    }
                                }

                                Text(
                                    text = displayDuration,
                                    style = if (selectedNightLog != null) {
                                        MaterialTheme.typography.headlineMedium.tabular()
                                    } else {
                                        MaterialTheme.typography.titleMedium
                                    },
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedNightLog != null) {
                                        AstraTheme.colors.electricBlue
                                    } else {
                                        AstraTheme.colors.contrastHeroMuted
                                    }
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    SleepStatTile(
                                        label = "Fell Asleep",
                                        value = displayBed,
                                        sub = "Bedtime",
                                        modifier = Modifier.weight(1f)
                                    )
                                    SleepStatTile(
                                        label = "Woke Up",
                                        value = displayWake,
                                        sub = "Wake",
                                        modifier = Modifier.weight(1f)
                                    )
                                    SleepStatTile(
                                        label = "Consistency",
                                        value = "$consistencyPct%",
                                        sub = "vs ${profile.sleepTargetHours.toInt()}h",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // Interactive 7-Day Auto-Sleep Bar Chart
                    item(key = "sleep_7d_chart") {
                        BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "7-Day Sleep",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ElectricWeeklyBarChart(
                                    days = sleepBars,
                                    barMaxHeight = 62.dp,
                                    verticalPadding = 10.dp,
                                    selectedIndex = selectedBarIndex,
                                    onSelectIndex = { idx ->
                                        selectedSleepEpochDay = state.selectedEpochDay - (6 - idx).toLong()
                                    },
                                    modifier = Modifier.height(110.dp)
                                )
                            }
                        }
                    }

                    // Night-by-Night History
                    val historyNights = mergedLogsList.take(10)
                    item(key = "sleep_nightly_history") {
                        BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = 14.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Night-by-Night History",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                if (historyNights.isEmpty()) {
                                    Text(
                                        text = if (hasUsageAccess) {
                                            "No overnight gaps (>= 3.5h) detected yet. Tap Sync to rescan."
                                        } else {
                                            "Enable Usage Access above to populate your recent nights automatically."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US) }
                                    historyNights.forEach { night ->
                                        val dateText = LocalDate.ofEpochDay(night.dateEpochDay).format(dateFmt)
                                        val isSelected = night.dateEpochDay == selectedSleepEpochDay
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .electricWell(cornerRadius = 12.dp)
                                                .then(
                                                    if (isSelected) {
                                                        Modifier.border(
                                                            1.dp,
                                                            AstraTheme.colors.accentPrimary,
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                    } else Modifier
                                                )
                                                .clickable { selectedSleepEpochDay = night.dateEpochDay }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "$dateText · ${night.bedtimeLabel} → ${night.wakeTimeLabel}",
                                                style = MaterialTheme.typography.bodySmall.tabular(),
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = formatDurationHoursCompact(night.durationHours),
                                                style = MaterialTheme.typography.labelLarge.tabular(),
                                                fontWeight = FontWeight.Bold,
                                                color = AstraTheme.colors.accentPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Wind-Down Reminder Row
                    item(key = "sleep_wind_down_card") {
                        BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = 14.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Wind-Down Reminder",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "10:00 PM bedtime cue",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ElectricToggle(
                                    checked = profile.windDownRemindersEnabled,
                                    onCheckedChange = { enabled ->
                                        onUpdateSleepSettings(profile.sleepTargetHours, enabled)
                                    },
                                    accessibilityLabel = "Wind-Down Reminder"
                                )
                            }
                        }
                    }
                }

                WellnessMainTab.IMPACT -> {
                    // Card 1 — Upgraded Editorial Bento Hero
                    item(key = "goal_impact_hero") {
                        val targetsHitCount = goalImpactReport.drivers.count { it.status == GoalDriverStatus.STRONG }
                        val score = goalImpactReport.alignmentScore
                        val gaugeColor = when {
                            score == null -> AstraTheme.colors.textTertiary
                            score >= 80 -> Color(0xFF22C55E)
                            score >= 60 -> Color(0xFFF59E0B)
                            else -> Color(0xFFEF4444)
                        }
                        BentoHeroCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            contentPadding = 18.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AstraSegmentedPicker(
                                        options = listOf(1, 7, 14),
                                        selectedOption = impactWindowDays,
                                        optionLabel = { if (it == 1) "Today" else "${it}D" },
                                        onSelect = { impactWindowDays = it },
                                        modifier = Modifier.width(172.dp)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Flag,
                                                contentDescription = null,
                                                tint = AstraTheme.colors.contrastHeroContent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = goalImpactReport.goalLabel.ifBlank { profile.goal.label },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = AstraTheme.colors.contrastHeroContent,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ElectricArcGauge(
                                        progress = score?.div(100f) ?: 0f,
                                        centerText = score?.let { "$it%" } ?: "--",
                                        subtitle = "On Track",
                                        arcColor = gaugeColor,
                                        trackColor = Color.White.copy(alpha = 0.14f),
                                        gaugeSize = 84.dp,
                                        strokeWidth = 9.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = goalImpactReport.headline,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraTheme.colors.contrastHeroContent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = goalImpactReport.subtitle,
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = AstraTheme.colors.contrastHeroMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.10f)
                                        ) {
                                            Text(
                                                text = "$targetsHitCount/4 targets hit",
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                fontWeight = FontWeight.SemiBold,
                                                color = AstraTheme.colors.contrastHeroContent,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                // Integrated Top Fix Callout Strip
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(26.dp)
                                                .clip(CircleShape)
                                                .background(gaugeColor)
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bolt,
                                                    contentDescription = null,
                                                    tint = gaugeColor,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Top Fix",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AstraTheme.colors.contrastHeroContent
                                                )
                                            }
                                            Text(
                                                text = goalImpactReport.focusText,
                                                fontSize = 12.5.sp,
                                                lineHeight = 17.sp,
                                                color = AstraTheme.colors.contrastHeroMuted,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Card 2 — Unified "Goal Balance" Vertical Capsule Visualizer
                    item(key = "goal_balance_capsules_card") {
                        val driverByKind = goalImpactReport.drivers.associateBy { it.kind }
                        val defaultDriverKind = goalImpactReport.drivers
                            .filter { it.status != GoalDriverStatus.NO_DATA && it.score != null }
                            .minByOrNull { it.score ?: 100 }
                            ?.kind
                            ?: GoalDriverKind.TRAINING
                        val activeKind = selectedDriverKind ?: defaultDriverKind
                        val activeDriver = driverByKind[activeKind] ?: goalImpactReport.drivers.firstOrNull()
                        val horizonColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)

                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 24.dp,
                            contentPadding = 18.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Goal Balance",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Tap a bar to inspect",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // 4 Vertical Fuel-Bar Capsules + Shared GOAL Horizon
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    // Dashed GOAL horizon aligned with top of the 128.dp capsule tracks (below 22.dp top delta)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 22.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Canvas(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(1.dp)
                                        ) {
                                            drawLine(
                                                color = horizonColor,
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, 0f),
                                                strokeWidth = 1.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "GOAL",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.6.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 26.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        goalImpactReport.drivers.forEach { driver ->
                                            GoalBalanceCapsuleColumn(
                                                driver = driver,
                                                selected = activeKind == driver.kind,
                                                onClick = {
                                                    haptics.tick(view)
                                                    selectedDriverKind = driver.kind
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }

                                // Integrated Live Inspector Footer
                                activeDriver?.let { inspected ->
                                    val inspectedColor = when (inspected.status) {
                                        GoalDriverStatus.STRONG -> Color(0xFF22C55E)
                                        GoalDriverStatus.FAIR -> Color(0xFFF59E0B)
                                        GoalDriverStatus.GAP -> Color(0xFFEF4444)
                                        GoalDriverStatus.NO_DATA -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    val leadText = inspected.metricLine.substringBefore('\n')
                                    val contextText = inspected.metricLine.substringAfter('\n', inspected.tip)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = AstraTheme.colors.recessedTrack,
                                        border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(inspectedColor.copy(alpha = 0.14f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = impactDriverIcon(inspected.kind),
                                                    contentDescription = null,
                                                    tint = inspectedColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "${inspected.kind.label} · $leadText",
                                                    style = MaterialTheme.typography.labelLarge.tabular(),
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = contextText,
                                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = inspectedColor.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = inspected.status.label,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = inspectedColor,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Card 3 — Collapsible Active Days Card (collapsed by default)
                    item(key = "active_days_summary_card") {
                        val chevronRotation by animateFloatAsState(
                            targetValue = if (activeDaysExpanded) 180f else 0f,
                            label = "activeDaysChevronRotation"
                        )
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 20.dp,
                            contentPadding = 14.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { activeDaysExpanded = !activeDaysExpanded },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(AstraTheme.colors.accentPrimary.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CalendarToday,
                                                contentDescription = null,
                                                tint = AstraTheme.colors.accentPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Text(
                                            text = "Active Days",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = AstraTheme.colors.recessedTrack
                                        ) {
                                            Text(
                                                text = "${goalImpactReport.activeDays.size}",
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = if (activeDaysExpanded) "Collapse active days" else "Expand active days",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.rotate(chevronRotation)
                                    )
                                }
                                if (activeDaysExpanded) {
                                    if (goalImpactReport.activeDays.isEmpty()) {
                                        Text(
                                            text = "No completed workout days in this window yet.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        goalImpactReport.activeDays.forEachIndexed { idx, day ->
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(
                                                    text = "${day.dateLabel} · ${day.sessionTitle}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (day.sleepLabel != null) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = AstraTheme.colors.recessedTrack
                                                        ) {
                                                            Text(
                                                                text = day.sleepLabel,
                                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = AstraTheme.colors.recessedTrack
                                                    ) {
                                                        Text(
                                                            text = day.mealsSummary,
                                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            if (idx < goalImpactReport.activeDays.lastIndex) {
                                                HorizontalDivider(color = AstraTheme.colors.divider)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualSleepSheet) {
        var durationHours by remember {
            mutableStateOf(
                selectedNightLog?.durationHours
                    ?: profile.sleepTargetHours
            )
        }
        var quality by remember { mutableIntStateOf(selectedNightLog?.qualityRating ?: 4) }
        var bedText by remember { mutableStateOf(if (displayBed == "--") "11:00 PM" else displayBed) }
        var wakeText by remember { mutableStateOf(if (displayWake == "--") "07:00 AM" else displayWake) }
        var isNap by remember { mutableStateOf(false) }
        var noteText by remember { mutableStateOf("") }

        ElectricBottomSheet(
            onDismissRequest = { showManualSleepSheet = false },
            title = "Edit Sleep Log"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AstraFilterTabs(
                    items = listOf(1.0 to "1h Nap", 6.0 to "6h", 7.0 to "7h", 7.5 to "7.5h", 8.0 to "8h", 9.0 to "9h")
                        .map { (hrs, lbl) -> AstraFilterTabItem(hrs, lbl) },
                    selectedValue = listOf(1.0, 6.0, 7.0, 7.5, 8.0, 9.0)
                        .firstOrNull { kotlin.math.abs(durationHours - it) < 0.05 } ?: -1.0,
                    onSelect = { hrs ->
                        durationHours = hrs
                        isNap = hrs <= 2.5
                    },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricStepper(
                    valueLabel = "Duration · ${formatDurationHoursCompact(durationHours)}",
                    canDecrement = durationHours > 0.5,
                    onDecrement = { durationHours = (durationHours - 0.5).coerceAtLeast(0.5) },
                    onIncrement = { durationHours = (durationHours + 0.5).coerceAtMost(16.0) },
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricStepper(
                    valueLabel = "Quality · $quality / 5",
                    canDecrement = quality > 1,
                    onDecrement = { quality = (quality - 1).coerceAtLeast(1) },
                    onIncrement = { quality = (quality + 1).coerceAtMost(5) },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    ElectricTextField(
                        value = bedText,
                        onValueChange = { bedText = it },
                        label = { Text("Bedtime") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = wakeText,
                        onValueChange = { wakeText = it },
                        label = { Text("Wake time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                ElectricTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricButton(
                    text = "Save Sleep Log",
                    primaryAccent = true,
                    onClick = {
                        onLogSleep(
                            durationHours,
                            quality,
                            bedText,
                            wakeText,
                            if (isNap) listOf("Power Nap") else emptyList(),
                            noteText
                        )
                        showManualSleepSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showUsageDisclosureDialog) {
        UsageAccessDisclosureDialog(
            onConfirmContinue = {
                showUsageDisclosureDialog = false
                SleepInferenceManager.openUsageAccessSettings(context)
            },
            onDismiss = { showUsageDisclosureDialog = false }
        )
    }

    if (showNextRoutinePickerSheet) {
        ElectricBottomSheet(
            onDismissRequest = { showNextRoutinePickerSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Next Workout",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Choose your upcoming session or switch to a Rest Day.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val currentOverride = recoveryProtocolState.overrideForDate(state.selectedEpochDay)
                Surface(
                    onClick = {
                        onSelectNextRoutineOverride(null)
                        showNextRoutinePickerSheet = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = AstraTheme.colors.recessedTrack,
                    border = BorderStroke(
                        1.dp,
                        if (currentOverride == null) AstraTheme.colors.accentPrimary else AstraTheme.colors.recessedBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Auto-detect next routine",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
                Surface(
                    onClick = {
                        onSelectNextRoutineOverride(RecoveryProtocolStore.REST_DAY_OVERRIDE)
                        showNextRoutinePickerSheet = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = AstraTheme.colors.recessedTrack,
                    border = BorderStroke(
                        1.dp,
                        if (currentOverride == RecoveryProtocolStore.REST_DAY_OVERRIDE) AstraTheme.colors.accentPrimary else AstraTheme.colors.recessedBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Rest Day",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
                if (state.routinesWithExercises.isEmpty()) {
                    Text(
                        text = "No routines saved yet — create one in Workouts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    state.routinesWithExercises.forEach { routine ->
                        val isSelected = currentOverride == routine.plan.id.toString()
                        Surface(
                            onClick = {
                                onSelectNextRoutineOverride(routine.plan.id.toString())
                                showNextRoutinePickerSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = AstraTheme.colors.recessedTrack,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) AstraTheme.colors.accentPrimary else AstraTheme.colors.recessedBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = routine.plan.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (routine.plan.subtitle.isNotBlank()) {
                                    Text(
                                        text = routine.plan.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBreathingSheet) {
        MindfulBreathingSheet(
            onDismiss = { showBreathingSheet = false }
        )
    }
}

@Composable
private fun ProtocolStepRow(
    step: ProtocolStep,
    isCompleted: Boolean,
    onToggleManual: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AstraTheme.colors.recessedTrack,
        border = BorderStroke(
            1.dp,
            if (isCompleted) Color(0xFF22C55E).copy(alpha = 0.35f) else AstraTheme.colors.recessedBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (!step.isAutoVerified) Modifier.clickable(onClick = onToggleManual) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step.isAutoVerified) {
                if (step.isAutoMet) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Auto-verified complete",
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = AstraTheme.colors.accentPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "Auto",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTheme.colors.accentPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            } else {
                ElectricCheckbox(
                    checked = isCompleted,
                    onCheckedChange = { onToggleManual() }
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = step.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = step.subtitle,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MuscleRecoveryBarRow(
    status: MuscleRecoveryStatus
) {
    val barColor = when (status.state) {
        MuscleRecoveryState.REBUILDING -> Color(0xFFF97316)
        MuscleRecoveryState.RECOVERING -> Color(0xFF38BDF8)
        MuscleRecoveryState.READY -> Color(0xFF22C55E)
    }
    val ageLabel = if (status.hoursSinceTrained <= 0) "just now" else "${status.hoursSinceTrained}h ago"
    val metaText = "${status.setsLast72h} sets · $ageLabel"

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = status.muscleGroup.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${status.recoveryPercent}%",
                    style = MaterialTheme.typography.labelMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = barColor
                )
                Surface(
                    shape = CircleShape,
                    color = barColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = status.state.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = barColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(AstraTheme.colors.recessedTrack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((status.recoveryPercent / 100f).coerceIn(0.03f, 1f))
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun RecoveryPlanItemRow(
    item: RecoveryPlanItem,
    isCompleted: Boolean,
    onToggleManual: () -> Unit,
    onOpenAction: (() -> Unit)? = null
) {
    val rowClick = when {
        onOpenAction != null -> onOpenAction
        !item.isAutoTracked -> onToggleManual
        else -> null
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AstraTheme.colors.recessedTrack,
        border = BorderStroke(
            1.dp,
            if (isCompleted) Color(0xFF22C55E).copy(alpha = 0.35f) else AstraTheme.colors.recessedBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .then(if (rowClick != null) Modifier.clickable(onClick = rowClick) else Modifier)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (item.isAutoTracked) {
                if (item.isAutoMet) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Auto-completed",
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = AstraTheme.colors.accentPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "Auto",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTheme.colors.accentPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            } else {
                ElectricCheckbox(
                    checked = isCompleted,
                    onCheckedChange = { onToggleManual() }
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ReadinessSignalPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .electricWell(cornerRadius = 10.dp)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AstraTheme.colors.contrastHeroMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = AstraTheme.colors.contrastHeroContent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SleepStatTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AstraTheme.colors.recessedTrack,
        contentColor = AstraTheme.colors.contrastHeroContent,
        border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = AstraTheme.colors.contrastHeroMuted)
            Text(
                value,
                style = MaterialTheme.typography.titleMedium.tabular(),
                fontWeight = FontWeight.Bold,
                color = AstraTheme.colors.contrastHeroContent
            )
            Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun impactDriverIcon(kind: GoalDriverKind) = when (kind) {
    GoalDriverKind.TRAINING -> Icons.Rounded.FitnessCenter
    GoalDriverKind.CALORIES -> Icons.Rounded.LocalFireDepartment
    GoalDriverKind.PROTEIN -> Icons.Rounded.Bolt
    GoalDriverKind.RECOVERY -> Icons.Rounded.Bedtime
}

private fun formatCapsuleDelta(driver: GoalDriverSummary): String {
    val hero = driver.tileHeroValue
    if (driver.status == GoalDriverStatus.NO_DATA && (hero == "Not Logged" || hero == "Not Trained")) {
        return "--"
    }
    if (hero.contains("✓")) return "✓"
    val isOver = hero.startsWith("Over", ignoreCase = true)
    val sign = if (isOver) "+" else "-"
    return when (driver.kind) {
        GoalDriverKind.TRAINING -> {
            val digits = hero.filter { it.isDigit() }
            if (digits.isNotEmpty()) "$sign$digits" else "--"
        }
        GoalDriverKind.CALORIES -> {
            val num = hero.filter { it.isDigit() }.toIntOrNull() ?: return "--"
            if (num >= 1000) {
                "$sign${String.format(Locale.US, "%.1fk", num / 1000.0)}"
            } else {
                "$sign$num"
            }
        }
        GoalDriverKind.PROTEIN -> {
            val digits = hero.filter { it.isDigit() }
            if (digits.isNotEmpty()) "${sign}${digits}g" else "--"
        }
        GoalDriverKind.RECOVERY -> {
            val raw = hero.removePrefix("Short ").trim()
            if (raw.isNotEmpty()) "$sign$raw" else "--"
        }
    }
}

@Composable
private fun GoalBalanceCapsuleColumn(
    driver: GoalDriverSummary,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (driver.status) {
        GoalDriverStatus.STRONG -> Color(0xFF22C55E)
        GoalDriverStatus.FAIR -> Color(0xFFF59E0B)
        GoalDriverStatus.GAP -> Color(0xFFEF4444)
        GoalDriverStatus.NO_DATA -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val hasBarData = driver.status != GoalDriverStatus.NO_DATA
    val rawFrac = if (hasBarData) driver.progressFraction.coerceIn(0f, 1f) else 0f
    val targetFrac = if (rawFrac > 0f) rawFrac.coerceAtLeast(0.065f) else 0f
    val animatedFrac by animateFloatAsState(
        targetValue = targetFrac,
        label = "goalCapsuleFill"
    )
    val columnAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        label = "goalCapsuleAlpha"
    )
    val pctText = "${(rawFrac * 100f).roundToInt().coerceIn(0, 100)}%"
    val deltaText = formatCapsuleDelta(driver)

    Column(
        modifier = modifier
            .alpha(columnAlpha)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // 1. Top Shortfall / Delta
        Text(
            text = deltaText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = when {
                deltaText == "--" -> MaterialTheme.colorScheme.onSurfaceVariant
                deltaText == "✓" -> Color(0xFF22C55E)
                else -> statusColor
            },
            maxLines = 1
        )

        // 2. Tall Capsule Track (38.dp x 128.dp, CircleShape)
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(128.dp)
                .clip(CircleShape)
                .background(AstraTheme.colors.recessedTrack)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) statusColor else AstraTheme.colors.recessedBorder,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            if (animatedFrac > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(animatedFrac)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    statusColor.copy(alpha = 0.85f),
                                    statusColor
                                )
                            )
                        )
                )
            }
            Text(
                text = pctText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = if (animatedFrac >= 0.24f) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // 3. Bottom Icon + Label
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = impactDriverIcon(driver.kind),
                contentDescription = null,
                tint = if (selected) statusColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = driver.kind.label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
