package com.astra.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.JournalEntryEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.ReadinessTier
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.data.wellness.DetectedSleepEstimate
import com.astra.app.data.wellness.SleepInferenceManager
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraAiLogoButton
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.MindfulBreathingCard
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckbox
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
    HABITS("Habits")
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

    var filterRoutine by remember { mutableStateOf<RoutineTime?>(null) }
    var quickHabitTitle by remember { mutableStateOf("") }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    suspend fun refreshSleepDetection(triggerRepoSync: Boolean) {
        hasUsageAccess = SleepInferenceManager.hasUsageAccess(context)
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
                    refreshSleepDetection(triggerRepoSync = true)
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
    val doneHabitsCount = remember(state.habitStats) { state.habitStats.count { it.completedToday } }
    val totalHabitsCount = state.habitStats.size
    val bestStreak = remember(state.habitStats) { state.habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0 }
    val filteredHabits = remember(state.habitStats, filterRoutine) {
        state.habitStats.filter { filterRoutine == null || it.habit.routineTime == filterRoutine }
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTab) {
                WellnessMainTab.RECOVERY -> {
                    // 1. Readiness Hero Card (Sleep, Training Strain, Habits; no Water CTA)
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
                                        subtitle = "Readiness",
                                        arcColor = gaugeColor,
                                        gaugeSize = 86.dp,
                                        strokeWidth = 9.dp
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (readiness.hasAnyRealData) readiness.tier.label else "Calibrating Readiness",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = AstraTheme.colors.contrastHeroContent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                readiness.hasAnyRealData -> "Ready for today · ${readiness.tier.directive}"
                                                !hasUsageAccess -> "Enable Usage Access in Sleep to track automatically"
                                                else -> "Sync sleep or check a habit to score readiness"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AstraTheme.colors.contrastHeroMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // 3 Recovery Contributing Factor Pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ReadinessSignalPill(
                                        label = "Sleep",
                                        value = if (readiness.sleepMinutes > 0) "${readiness.sleepScore}%" else "--",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ReadinessSignalPill(
                                        label = "Training Strain",
                                        value = "${readiness.strainRecoveryScore}%",
                                        modifier = Modifier.weight(1f)
                                    )
                                    ReadinessSignalPill(
                                        label = "Habits",
                                        value = if (readiness.hasCustomHabits) "${readiness.habitAdherencePercent}%" else "75%",
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    // 2. 1-Minute Mindful Breathing Card (Box 4-4-4-4 | Calm 4-6)
                    item(key = "mindful_breathing_card") {
                        MindfulBreathingCard()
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
                                        onClick = { SleepInferenceManager.openUsageAccessSettings(context) },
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

                WellnessMainTab.HABITS -> {
                    // Habits Section: Inline + Add Habit Card
                    item(key = "habits_summary_header") {
                        BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = 16.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$doneHabitsCount/$totalHabitsCount completed",
                                        style = MaterialTheme.typography.titleMedium.tabular(),
                                        fontWeight = FontWeight.Bold,
                                        color = AstraTheme.colors.contrastHeroContent
                                    )
                                    ElectricStatusBadge(
                                        label = "Best Streak: ${bestStreak}d",
                                        active = bestStreak > 0
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ElectricTextField(
                                        value = quickHabitTitle,
                                        onValueChange = { quickHabitTitle = it },
                                        placeholder = { Text("Add daily habit...") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ElectricButton(
                                        text = "Add",
                                        icon = Icons.Default.Add,
                                        onClick = {
                                            val trimmed = quickHabitTitle.trim()
                                            if (trimmed.isNotEmpty()) {
                                                onAddHabit(trimmed, filterRoutine ?: RoutineTime.ANYTIME, "")
                                                quickHabitTitle = ""
                                            } else {
                                                showAddHabitDialog = true
                                            }
                                        },
                                        primaryAccent = true
                                    )
                                }

                                AstraFilterTabs(
                                    items = listOf(AstraFilterTabItem<RoutineTime?>(null, "All", totalHabitsCount)) +
                                        RoutineTime.entries.map { AstraFilterTabItem<RoutineTime?>(it, it.label) },
                                    selectedValue = filterRoutine,
                                    onSelect = { filterRoutine = it },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    if (state.habitStats.isEmpty()) {
                        item(key = "habits_empty_hint") {
                            Text(
                                text = "Type a habit above and tap + Add to start your daily streak.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            )
                        }
                    } else if (filteredHabits.isEmpty()) {
                        item(key = "habits_filtered_empty") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "No ${filterRoutine?.label?.lowercase().orEmpty()} habits",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(onClick = { filterRoutine = null }) {
                                    Text("Show All")
                                }
                            }
                        }
                    } else {
                        items(filteredHabits, key = { "habit_${it.habit.id}" }) { stats ->
                            ElectricSwipeRow(
                                onSwipeComplete = { onToggleHabit(stats.habit.id) },
                                actionLabel = if (stats.completedToday) "Undo" else "Complete",
                                onSwipeLeftDelete = { onDeleteHabit(stats.habit) },
                                deleteLabel = "Delete"
                            ) {
                                BentoCard(
                                    cornerRadius = 16.dp,
                                    contentPadding = 12.dp,
                                    onClick = { onToggleHabit(stats.habit.id) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ElectricCheckbox(
                                                checked = stats.completedToday,
                                                onCheckedChange = { onToggleHabit(stats.habit.id) }
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stats.habit.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val stackText = if (stats.habit.stackAnchor.isNotBlank()) {
                                                    "${stats.habit.routineTime.label} · ${stats.habit.stackAnchor}"
                                                } else {
                                                    stats.habit.routineTime.label
                                                }
                                                Text(
                                                    text = stackText,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .electricWell(cornerRadius = 10.dp)
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "🔥 ${stats.forgivingStreakDays}d",
                                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (stats.forgivingStreakDays > 0) {
                                                        AstraTheme.colors.electricBlue
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                    }
                                                )
                                            }
                                            IconButton(onClick = { onDeleteHabit(stats.habit) }) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete habit")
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

    if (showAddHabitDialog) {
        AddHabitDialog(
            onDismiss = { showAddHabitDialog = false },
            onAdd = { title, routine, anchor ->
                onAddHabit(title, routine, anchor)
                showAddHabitDialog = false
            }
        )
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
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.tabular(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHabitDialog(
    onDismiss: () -> Unit,
    onAdd: (String, RoutineTime, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var routine by remember { mutableStateOf(RoutineTime.ANYTIME) }
    var stackAnchor by remember { mutableStateOf("") }

    val suggestions = listOf("After morning coffee", "Right after workout", "After dinner", "Before bed")

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Habit") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElectricTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit Name") },
                    placeholder = { Text("e.g. Read 15 pages") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Routine Window", style = MaterialTheme.typography.labelLarge)
                AstraSegmentedPicker(
                    options = RoutineTime.entries,
                    selectedOption = routine,
                    optionLabel = { it.label },
                    onSelect = { routine = it },
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = stackAnchor,
                    onValueChange = { stackAnchor = it },
                    label = { Text("Anchor (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { s ->
                        AstraActionTag(
                            label = s,
                            isActive = stackAnchor == s,
                            onClick = { stackAnchor = s }
                        )
                    }
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Add Habit",
                onClick = {
                    if (title.isNotBlank()) onAdd(title, routine, stackAnchor)
                },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
