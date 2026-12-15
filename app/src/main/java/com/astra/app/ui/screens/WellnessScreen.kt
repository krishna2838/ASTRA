package com.astra.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.ExperimentalMaterial3Api
import com.astra.app.data.wellness.DetectedSleepEstimate
import com.astra.app.data.wellness.SleepInferenceManager
import com.astra.app.ui.components.AiCoachHeaderPill
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astra.app.data.local.SeedData
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.JournalEntryEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.model.BreathingPattern
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckbox
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricSegmentedControl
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
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

enum class WellnessSection(val label: String) {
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

@Composable
fun WellnessScreen(
    state: AstraUiState,
    onLogMood: (Int, Int, Int, String) -> Unit,
    onDeleteMoodLog: (MoodLogEntity) -> Unit,
    onSaveJournal: (JournalType, String, String) -> Unit,
    onDeleteJournal: (JournalEntryEntity) -> Unit,
    onLogSleep: (Double, Int, String, String, List<String>, String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteSleepLog: (SleepLogEntity) -> Unit = {},
    onUpdateSleepSettings: (Double, Boolean) -> Unit,
    onAddHabit: (String, RoutineTime, String) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onOpenProfile: () -> Unit = {},
    onOpenAiCoach: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var section by rememberSaveable { mutableStateOf(WellnessSection.RECOVERY) }

    Column(modifier = modifier.fillMaxSize()) {
        ElectricTopBar(
            title = "Wellness",
            subtitle = when {
                state.readiness.hasAnyRealData -> "${state.readiness.score}% readiness"
                state.habitStats.isNotEmpty() -> "${state.habitStats.count { it.completedToday }}/${state.habitStats.size} habits today"
                else -> null
            },
            actions = {
                if (onOpenAiCoach != null) {
                    AiCoachHeaderPill(onClick = onOpenAiCoach)
                }
                ProfileAvatarButton(
                    name = state.profile?.name ?: "A",
                    onClick = onOpenProfile
                )
            },
            bottomContent = {
                ElectricSegmentedControl(
                    options = WellnessSection.entries,
                    selectedOption = section,
                    optionLabel = { it.label },
                    onSelect = { section = it }
                )
            },
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
        )

        when (section) {
            WellnessSection.RECOVERY -> RecoveryTabContent(
                state = state,
                onLogMood = onLogMood,
                onDeleteMoodLog = onDeleteMoodLog,
                onSaveJournal = onSaveJournal,
                onDeleteJournal = onDeleteJournal
            )
            WellnessSection.SLEEP -> SleepTabContent(
                state = state,
                onLogSleep = onLogSleep,
                onUpdateSleepSettings = onUpdateSleepSettings
            )
            WellnessSection.HABITS -> HabitsTabContent(
                state = state,
                onAddHabit = onAddHabit,
                onDeleteHabit = onDeleteHabit,
                onToggleHabit = onToggleHabit
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecoveryTabContent(
    state: AstraUiState,
    onLogMood: (Int, Int, Int, String) -> Unit,
    onDeleteMoodLog: (MoodLogEntity) -> Unit,
    onSaveJournal: (JournalType, String, String) -> Unit,
    onDeleteJournal: (JournalEntryEntity) -> Unit
) {
    val readiness = state.readiness
    val todayMoodLog = remember(state.moodLogs, state.selectedEpochDay) {
        state.moodLogs.firstOrNull { it.dateEpochDay == state.selectedEpochDay }
    }
    var selectedMood by remember(todayMoodLog?.id) {
        mutableIntStateOf(todayMoodLog?.moodScore ?: 4)
    }
    var stressTier by remember(todayMoodLog?.id) {
        mutableIntStateOf(
            when {
                todayMoodLog == null -> 1
                todayMoodLog.stressLevel <= 2 -> 1
                todayMoodLog.stressLevel == 3 -> 3
                else -> 5
            }
        )
    }
    var savedTodayFeedback by remember(todayMoodLog?.id) {
        mutableStateOf(todayMoodLog != null)
    }

    var showGroundingDialog by remember { mutableStateOf(false) }
    var showJournalDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }

    // Inline 1-Minute Box Breathing Timer (expands strictly when started)
    var pacerRunning by remember { mutableStateOf(false) }
    var pacerPhase by remember { mutableStateOf("Ready") }
    var pacerSeconds by remember { mutableIntStateOf(4) }
    var totalRemainingSec by remember { mutableIntStateOf(60) }
    var pacerScale by remember { mutableFloatStateOf(0.55f) }

    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    val animatedPacerScale by animateFloatAsState(
        targetValue = pacerScale,
        animationSpec = tween(durationMillis = 850),
        label = "inlineBoxBreathScale"
    )

    LaunchedEffect(pacerRunning) {
        if (!pacerRunning) {
            pacerPhase = "Ready"
            pacerSeconds = 4
            totalRemainingSec = 60
            pacerScale = 0.55f
            return@LaunchedEffect
        }
        totalRemainingSec = 60
        val boxPhases = listOf(
            Triple("Inhale", 4, 1.0f),
            Triple("Hold", 4, 1.0f),
            Triple("Exhale", 4, 0.52f),
            Triple("Hold", 4, 0.52f)
        )
        while (pacerRunning && totalRemainingSec > 0) {
            for ((label, secs, targetSc) in boxPhases) {
                if (!pacerRunning || totalRemainingSec <= 0) break
                pacerPhase = label
                pacerScale = targetSc
                haptics.tick(view)
                for (sec in secs downTo 1) {
                    if (!pacerRunning || totalRemainingSec <= 0) break
                    pacerSeconds = sec
                    delay(1_000L)
                    totalRemainingSec = (totalRemainingSec - 1).coerceAtLeast(0)
                }
            }
        }
        if (pacerRunning && totalRemainingSec == 0) {
            haptics.confirm(view)
            pacerRunning = false
        }
    }

    fun persistQuickCheckIn(moodScore: Int, stressValue: Int) {
        val inferredEnergy = ((moodScore + (6 - stressValue)) / 2f).roundToInt().coerceIn(1, 5)
        onLogMood(moodScore, stressValue, inferredEnergy, "")
        savedTodayFeedback = true
        haptics.tick(view)
    }

    val scrollBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(92.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = scrollBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Compact Hero Daily Readiness & Recovery Score Card
        BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val gaugeColor = when {
                        !readiness.hasAnyRealData -> AstraTheme.colors.textTertiary
                        readiness.score >= 75 -> AstraTheme.colors.electricBlue
                        readiness.score >= 50 -> AstraTheme.colors.electricIceBlue
                        else -> AstraTheme.colors.prAccent
                    }
                    ElectricArcGauge(
                        progress = if (readiness.hasAnyRealData) (readiness.score / 100f) else 0f,
                        centerText = if (readiness.hasAnyRealData) "${readiness.score}%" else "--",
                        subtitle = "Readiness",
                        arcColor = gaugeColor,
                        gaugeSize = 84.dp,
                        strokeWidth = 9.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Daily Readiness Score",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstraTheme.colors.contrastHeroContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                !readiness.hasAnyRealData -> "Tap mood below or log sleep to compute readiness."
                                readiness.score >= 75 -> "Primed for high-output training."
                                readiness.score >= 50 -> "Moderate — balance volume & recovery."
                                else -> "Recovery debt — prioritize sleep & water."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = AstraTheme.colors.contrastHeroMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReadinessSignalPill(
                                label = "Sleep",
                                value = if (readiness.sleepScore > 0) "${readiness.sleepScore}%" else "--",
                                modifier = Modifier.weight(1f)
                            )
                            ReadinessSignalPill(
                                label = "Water",
                                value = "${readiness.hydrationPercent}%",
                                modifier = Modifier.weight(1f)
                            )
                            ReadinessSignalPill(
                                label = "Strain",
                                value = if (readiness.strainLoadKg > 0) "${readiness.strainLoadKg}kg" else "0kg",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                val topRec = readiness.recommendations.firstOrNull()
                if (!topRec.isNullOrBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .electricWell(cornerRadius = 10.dp)
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(AstraTheme.colors.electricBlue)
                        )
                        Text(
                            text = topRec,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. 1-Tap Emoji Mood Strip + 3-Pill Stress Selector (auto-saves on tap)
        BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            "Quick Mood & Stress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ElectricStatusBadge(
                        label = if (savedTodayFeedback) "Saved" else "Tap to log",
                        active = savedTodayFeedback
                    )
                }

                val moodOptions = listOf(
                    1 to "😫",
                    2 to "😕",
                    3 to "😐",
                    4 to "🙂",
                    5 to "⚡"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moodOptions.forEach { (score, emoji) ->
                        val selected = selectedMood == score
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            } else {
                                AstraTheme.colors.recessedTrack
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else AstraTheme.colors.recessedBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    selectedMood = score
                                    persistQuickCheckIn(score, stressTier)
                                }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1 to "Low", 3 to "Moderate", 5 to "High").forEach { (tierVal, label) ->
                        val selected = stressTier == tierVal
                        ElectricChip(
                            label = label,
                            selected = selected,
                            onClick = {
                                stressTier = tierVal
                                persistQuickCheckIn(selectedMood, tierVal)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Compact Inline 1-Minute Box Breathing Pill (expands only when started)
        BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Default.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "1-Min Box Breathing",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (pacerRunning) "$pacerPhase • ${totalRemainingSec}s remaining" else "Inhale • Hold • Exhale",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    ElectricButton(
                        text = if (pacerRunning) "Stop" else "Start",
                        onClick = { pacerRunning = !pacerRunning },
                        primaryAccent = true,
                        animatedGlow = pacerRunning
                    )
                }

                AnimatedVisibility(visible = pacerRunning) {
                    val haloColor = ElectricTokens.Blue
                    val coreColor = AstraTheme.colors.electricBlue
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .electricWell(cornerRadius = 14.dp)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(72.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(68.dp)) {
                                val r = (size.minDimension / 2f) * animatedPacerScale
                                drawCircle(
                                    color = haloColor.copy(alpha = 0.25f),
                                    radius = r
                                )
                                drawCircle(
                                    color = coreColor.copy(alpha = 0.55f),
                                    radius = r * 0.72f
                                )
                            }
                            Text(
                                text = "${pacerSeconds}s",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = pacerPhase,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = coreColor
                            )
                            Text(
                                text = "4s Inhale • 4s Hold • 4s Exhale • 4s Hold",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4. Compact Bottom Quick Actions (Journal / Grounding / Logs)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElectricButton(
                text = "Journal (${state.journalEntries.size})",
                icon = Icons.Default.EditNote,
                onClick = { showJournalDialog = true },
                modifier = Modifier.weight(1f)
            )
            ElectricButton(
                text = "5-4-3-2-1",
                onClick = { showGroundingDialog = true },
                modifier = Modifier.weight(1f)
            )
            ElectricButton(
                text = "Logs (${state.moodLogs.size})",
                onClick = { showHistoryDialog = true },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showGroundingDialog) {
        GroundingDialog(onDismiss = { showGroundingDialog = false })
    }

    if (showJournalDialog) {
        JournalEntryDialog(
            onDismiss = { showJournalDialog = false },
            onSave = { type, prompt, content ->
                onSaveJournal(type, prompt, content)
                showJournalDialog = false
            }
        )
    }

    if (showHistoryDialog) {
        ElectricDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Mood & Journal Logs") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (state.moodLogs.isEmpty() && state.journalEntries.isEmpty()) {
                        Text(
                            text = "No check-ins or journal entries saved yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.moodLogs.take(5).forEach { log ->
                            val dateStr = LocalDate.ofEpochDay(log.dateEpochDay)
                                .format(DateTimeFormatter.ofPattern("EEE, d MMM"))
                            val emoji = when (log.moodScore) {
                                1 -> "😫"
                                2 -> "😕"
                                3 -> "😐"
                                4 -> "🙂"
                                else -> "⚡"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .electricWell(cornerRadius = 10.dp)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("$emoji Mood ${log.moodScore}/5 • Stress ${log.stressLevel}/5", style = MaterialTheme.typography.labelLarge)
                                    Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteMoodLog(log) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete mood log")
                                }
                            }
                        }
                        state.journalEntries.take(5).forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .electricWell(cornerRadius = 10.dp)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.entryType.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(entry.content, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { onDeleteJournal(entry) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete journal entry")
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                ElectricButton(text = "Done", onClick = { showHistoryDialog = false }, primaryAccent = true)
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun SleepTabContent(
    state: AstraUiState,
    onLogSleep: (Double, Int, String, String, List<String>, String) -> Unit,
    onUpdateSleepSettings: (Double, Boolean) -> Unit
) {
    val profile = state.profile ?: return
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasUsageAccess by remember { mutableStateOf(SleepInferenceManager.hasUsageAccess(context)) }
    var detectedSleep by remember { mutableStateOf<DetectedSleepEstimate?>(null) }
    var showManualSleepSheet by remember { mutableStateOf(false) }

    LaunchedEffect(hasUsageAccess) {
        detectedSleep = SleepInferenceManager.detectLastNightSleep(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasUsageAccess = SleepInferenceManager.hasUsageAccess(context)
                detectedSleep = SleepInferenceManager.detectLastNightSleep(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val lastNightRoomLog = remember(state.sleepLogs, state.selectedEpochDay) {
        state.sleepLogs.firstOrNull { it.dateEpochDay == state.selectedEpochDay }
            ?: state.sleepLogs.firstOrNull()
    }
    val sleepBars = remember(state.sleepLogs, profile.sleepTargetHours, state.selectedEpochDay) {
        WellnessCalculations.compute7DaySleepBars(
            logs = state.sleepLogs,
            targetHours = profile.sleepTargetHours,
            todayEpochDay = state.selectedEpochDay
        )
    }
    val consistencyPct = remember(state.sleepLogs, profile.sleepTargetHours, detectedSleep) {
        val target = profile.sleepTargetHours.coerceAtLeast(1.0)
        when {
            state.sleepLogs.isNotEmpty() -> {
                val recent = state.sleepLogs.take(7)
                val avg = recent.map { it.durationHours }.average()
                ((avg / target) * 100.0).roundToInt().coerceIn(0, 100)
            }
            detectedSleep != null -> {
                ((detectedSleep!!.durationHours / target) * 100.0).roundToInt().coerceIn(0, 100)
            }
            else -> 0
        }
    }

    val displayDuration = when {
        detectedSleep != null -> detectedSleep!!.durationFormatted
        lastNightRoomLog != null -> formatDurationHoursCompact(lastNightRoomLog.durationHours)
        else -> "No sleep window detected yet"
    }
    val displayBed = detectedSleep?.bedtimeLabel ?: lastNightRoomLog?.bedtimeLabel ?: "--"
    val displayWake = detectedSleep?.wakeTimeLabel ?: lastNightRoomLog?.wakeTimeLabel ?: "--"

    val scrollBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(92.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = scrollBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!hasUsageAccess) {
            BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = 12.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Enable Auto Sleep Access",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Detect overnight screen-off sleep automatically.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    ElectricButton(
                        text = "Enable",
                        onClick = { SleepInferenceManager.openUsageAccessSettings(context) },
                        primaryAccent = true
                    )
                }
            }
        }

        // 1. Hero Sleep Summary Card (Auto-Detected Nightly Data + Edit / Log Manual Trigger)
        BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = 16.dp) {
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
                            text = "Last Night's Sleep",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstraTheme.colors.contrastHeroContent
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Target ${profile.sleepTargetHours.toInt()}h",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = AstraTheme.colors.contrastHeroMuted
                        )
                        TextButton(
                            onClick = { showManualSleepSheet = true },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit or log sleep manually",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Edit / Log")
                        }
                    }
                }

                Text(
                    text = displayDuration,
                    style = if (detectedSleep != null || lastNightRoomLog != null) {
                        MaterialTheme.typography.headlineMedium.tabular()
                    } else {
                        MaterialTheme.typography.titleMedium
                    },
                    fontWeight = FontWeight.Bold,
                    color = if (detectedSleep != null || lastNightRoomLog != null) {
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
                        sub = "Screen off",
                        modifier = Modifier.weight(1f)
                    )
                    SleepStatTile(
                        label = "Woke Up",
                        value = displayWake,
                        sub = "First unlock",
                        modifier = Modifier.weight(1f)
                    )
                    SleepStatTile(
                        label = "Consistency",
                        value = "$consistencyPct%",
                        sub = "vs ${profile.sleepTargetHours}h",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2. Compact 7-Day Sleep Bar Row (110.dp tall)
        BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "7-Day Auto-Detected Sleep",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ElectricWeeklyBarChart(
                    days = sleepBars,
                    barMaxHeight = 62.dp,
                    verticalPadding = 10.dp,
                    modifier = Modifier.height(110.dp)
                )
            }
        }

        // 3. Recovery Readiness & Sleep Debt Indicator
        BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = 14.dp) {
            val avg7dHrs = state.sleepSummary.avgHoursLast7Days
            val sleepDebt = state.sleepSummary.sleepDebtHours
            val readinessScore = state.readiness.score
            val recoveryLabel = when {
                !state.readiness.hasAnyRealData && state.sleepSummary.loggedNightsLast7Days == 0 ->
                    "Log workouts & sleep to calibrate recovery"
                readinessScore >= 80 -> "High recovery — cleared for heavy sessions"
                readinessScore >= 60 -> "Steady recovery — maintain sleep consistency"
                else -> "Elevated recovery need — prioritize ${profile.sleepTargetHours.toInt()}h sleep"
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recovery Readiness",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state.readiness.hasAnyRealData) "$readinessScore% · 7d avg ${formatDurationHoursCompact(avg7dHrs)}" else "7d debt ${sleepDebt}h",
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = recoveryLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 4. Compact Wind-Down & Detection Status Row
        BentoCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = 12.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ElectricStatusBadge(
                        label = "Auto-Tracking Active",
                        active = hasUsageAccess || detectedSleep != null || lastNightRoomLog != null
                    )
                    Text(
                        text = if (hasUsageAccess) "Usage + Screen Receiver" else "Screen Receiver Backup",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Wind-Down Bedtime Reminder", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "10:00 PM screen-off nudge",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ElectricToggle(
                        checked = profile.windDownRemindersEnabled,
                        onCheckedChange = { enabled ->
                            onUpdateSleepSettings(profile.sleepTargetHours, enabled)
                        },
                        accessibilityLabel = "Wind-Down Bedtime Reminder"
                    )
                }
            }
        }
    }

    if (showManualSleepSheet) {
        var durationHours by remember {
            mutableStateOf(
                detectedSleep?.durationHours
                    ?: lastNightRoomLog?.durationHours
                    ?: profile.sleepTargetHours
            )
        }
        var quality by remember { mutableIntStateOf(lastNightRoomLog?.qualityRating ?: 4) }
        var bedText by remember { mutableStateOf(if (displayBed == "--") "11:00 PM" else displayBed) }
        var wakeText by remember { mutableStateOf(if (displayWake == "--") "07:00 AM" else displayWake) }
        var isNap by remember { mutableStateOf(false) }
        var noteText by remember { mutableStateOf("") }

        ElectricBottomSheet(
            onDismissRequest = { showManualSleepSheet = false },
            title = "Edit / Log Sleep Manually"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(1.0 to "1h Nap", 6.0 to "6h", 7.0 to "7h", 7.5 to "7.5h", 8.0 to "8h", 9.0 to "9h").forEach { (hrs, lbl) ->
                        ElectricChip(
                            label = lbl,
                            selected = kotlin.math.abs(durationHours - hrs) < 0.05,
                            onClick = {
                                durationHours = hrs
                                isNap = hrs <= 2.5
                            }
                        )
                    }
                }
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
                    placeholder = { Text("e.g. Afternoon power nap or adjusted window") },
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HabitsTabContent(
    state: AstraUiState,
    onAddHabit: (String, RoutineTime, String) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleHabit: (Long) -> Unit
) {
    var filterRoutine by remember { mutableStateOf<RoutineTime?>(null) }
    var quickHabitTitle by remember { mutableStateOf("") }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.habitStats, filterRoutine) {
        state.habitStats.filter { filterRoutine == null || it.habit.routineTime == filterRoutine }
    }
    val bestStreak = remember(state.habitStats) {
        state.habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0
    }
    val doneToday = remember(state.habitStats) {
        state.habitStats.count { it.completedToday }
    }
    val totalHabits = state.habitStats.size

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(92.dp)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Compact Summary Bar + Inline + Quick Add Habit
        item {
            BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp, contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today: $doneToday/$totalHabits completed",
                            style = MaterialTheme.typography.titleMedium,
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
                            placeholder = { Text("Quick add daily habit...") },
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

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ElectricChip(
                            label = "All ($totalHabits)",
                            selected = filterRoutine == null,
                            onClick = { filterRoutine = null }
                        )
                        RoutineTime.entries.forEach { routine ->
                            ElectricChip(
                                label = routine.label,
                                selected = filterRoutine == routine,
                                onClick = { filterRoutine = routine }
                            )
                        }
                    }
                }
            }
        }

        if (state.habitStats.isEmpty()) {
            item {
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No daily habits yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Create your first daily habit with an optional habit-stack anchor to start building a forgiving streak.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PrimaryActionButton(
                            text = "Create First Habit",
                            leadingIcon = Icons.Default.Add,
                            onClick = { showAddHabitDialog = true }
                        )
                    }
                }
            }
        } else if (filtered.isEmpty()) {
            item {
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "No ${filterRoutine?.label?.lowercase().orEmpty()} habits",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Add a habit for this window or view all habits.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { filterRoutine = null }) { Text("Show All") }
                            PrimaryActionButton(
                                text = "Add Habit",
                                leadingIcon = Icons.Default.Add,
                                onClick = { showAddHabitDialog = true }
                            )
                        }
                    }
                }
            }
        } else {
            items(filtered, key = { it.habit.id }) { stats ->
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
                                        "${stats.habit.routineTime.label} • ${stats.habit.stackAnchor}"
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
                                        color = if (stats.forgivingStreakDays > 0) AstraTheme.colors.electricBlue else MaterialTheme.colorScheme.onSurfaceVariant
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
private fun GuidedBreathingDialog(
    initialPattern: BreathingPattern = BreathingPattern.BOX,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    var pattern by remember { mutableStateOf(initialPattern) }
    var running by remember { mutableStateOf(true) }
    var phaseText by remember { mutableStateOf("Inhale") }
    var secondsLeft by remember { mutableIntStateOf(pattern.inhaleSec) }
    var targetScale by remember { mutableFloatStateOf(1.0f) }
    var cyclesDone by remember { mutableIntStateOf(0) }

    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = tween(durationMillis = 900),
        label = "breathScale"
    )

    LaunchedEffect(pattern, running) {
        if (!running) return@LaunchedEffect
        val steps = buildList {
            add(Triple("Inhale", pattern.inhaleSec, 1.0f))
            if (pattern.holdAfterInhaleSec > 0) add(Triple("Hold", pattern.holdAfterInhaleSec, 1.0f))
            add(Triple("Exhale", pattern.exhaleSec, 0.52f))
            if (pattern.holdAfterExhaleSec > 0) add(Triple("Hold", pattern.holdAfterExhaleSec, 0.52f))
        }
        while (running) {
            for ((label, duration, scale) in steps) {
                phaseText = label
                targetScale = scale
                haptics.tick(view)
                for (sec in duration downTo 1) {
                    secondsLeft = sec
                    delay(1_000L)
                    if (!running) break
                }
                if (!running) break
            }
            if (running) {
                cyclesDone += 1
                haptics.confirm(view)
            }
        }
    }

    val primary = AstraTheme.colors.electricBlue

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Guided Breathing") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BreathingPattern.entries.forEach { p ->
                        ElectricChip(
                            label = p.title.substringBefore(" ("),
                            selected = pattern == p,
                            onClick = {
                                pattern = p
                                cyclesDone = 0
                            }
                        )
                    }
                }
                Text(
                    text = pattern.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Box(
                    modifier = Modifier.size(164.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(154.dp)) {
                        drawCircle(
                            color = ElectricTokens.Blue.copy(alpha = 0.24f),
                            radius = (size.minDimension / 2f) * animatedScale
                        )
                        drawCircle(
                            color = primary.copy(alpha = 0.45f),
                            radius = (size.minDimension / 2f) * animatedScale * 0.74f
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(phaseText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${secondsLeft}s", style = MaterialTheme.typography.headlineMedium.tabular(), color = primary)
                    }
                }

                Text("Cycles completed: $cyclesDone", style = MaterialTheme.typography.labelMedium)
            }
        },
        confirmButton = {
            ElectricButton(
                text = if (running) "Pause" else "Resume",
                onClick = { running = !running },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun GroundingDialog(onDismiss: () -> Unit) {
    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("5-4-3-2-1 Grounding Reset") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Slow down your breath and name gently:", style = MaterialTheme.typography.bodyMedium)
                Text("• 5 things you can see around you", style = MaterialTheme.typography.bodyMedium)
                Text("• 4 things you can physically feel", style = MaterialTheme.typography.bodyMedium)
                Text("• 3 things you can hear right now", style = MaterialTheme.typography.bodyMedium)
                Text("• 2 things you can smell", style = MaterialTheme.typography.bodyMedium)
                Text("• 1 thing you appreciate or are grateful for", style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            ElectricButton(
                text = "I Feel Steadier",
                onClick = onDismiss,
                primaryAccent = true
            )
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JournalEntryDialog(
    onDismiss: () -> Unit,
    onSave: (JournalType, String, String) -> Unit
) {
    var entryType by remember { mutableStateOf(JournalType.JOURNAL) }
    var promptIdx by remember { mutableIntStateOf(0) }
    var usePrompt by remember { mutableStateOf(true) }
    var content by remember { mutableStateOf("") }

    val activePrompt = if (usePrompt) SeedData.journalPrompts[promptIdx % SeedData.journalPrompts.size] else ""

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Reflection") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JournalType.entries.forEach { t ->
                        ElectricChip(
                            label = t.label,
                            selected = entryType == t,
                            onClick = { entryType = t }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Guided prompt", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            usePrompt = true
                            promptIdx += 1
                        }) {
                            Icon(Icons.Default.Shuffle, contentDescription = "Next prompt")
                        }
                        ElectricCheckbox(checked = usePrompt, onCheckedChange = { usePrompt = it })
                    }
                }
                if (usePrompt) {
                    Text(
                        text = activePrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                ElectricTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Write freely...") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save",
                onClick = {
                    if (content.isNotBlank()) onSave(entryType, activePrompt, content)
                },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoutineTime.entries.forEach { r ->
                        ElectricChip(
                            label = r.label,
                            selected = routine == r,
                            onClick = { routine = r }
                        )
                    }
                }
                ElectricTextField(
                    value = stackAnchor,
                    onValueChange = { stackAnchor = it },
                    label = { Text("Habit-Stack Anchor (optional)") },
                    placeholder = { Text("Pair with an existing habit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { s ->
                        ElectricChip(
                            label = s,
                            selected = stackAnchor == s,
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
