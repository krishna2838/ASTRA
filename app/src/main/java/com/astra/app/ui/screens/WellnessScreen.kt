package com.astra.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.local.SeedData
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.JournalEntryEntity
import com.astra.app.data.local.entity.MoodLogEntity
import com.astra.app.data.local.entity.SleepLogEntity
import com.astra.app.data.model.BreathingPattern
import com.astra.app.data.model.JournalType
import com.astra.app.data.model.RoutineTime
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckButton
import com.astra.app.ui.electric.ElectricCheckbox
import com.astra.app.ui.electric.ElectricChecklistGroup
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricEqualizer
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSlider
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricXYPad
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

enum class WellnessSection(val label: String) {
    MIND("Mind"),
    SLEEP("Sleep"),
    HABITS("Habits")
}

@Composable
fun WellnessScreen(
    state: AstraUiState,
    onLogMood: (Int, Int, Int, String) -> Unit,
    onDeleteMoodLog: (MoodLogEntity) -> Unit,
    onSaveJournal: (JournalType, String, String) -> Unit,
    onDeleteJournal: (JournalEntryEntity) -> Unit,
    onLogSleep: (Double, Int, String, String, List<String>, String) -> Unit,
    onDeleteSleepLog: (SleepLogEntity) -> Unit,
    onUpdateSleepSettings: (Double, Boolean) -> Unit,
    onAddHabit: (String, RoutineTime, String) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleHabit: (Long) -> Unit,
    onOpenProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var section by rememberSaveable { mutableStateOf(WellnessSection.MIND) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Wellness",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                ProfileAvatarButton(
                    name = state.profile?.name ?: "A",
                    onClick = onOpenProfile
                )
            }
            Spacer(Modifier.height(10.dp))
            ElectricSegmentedControl(
                options = WellnessSection.entries,
                selectedOption = section,
                optionLabel = { it.label },
                onSelect = { section = it }
            )
        }

        when (section) {
            WellnessSection.MIND -> MindTabContent(
                state = state,
                onLogMood = onLogMood,
                onDeleteMoodLog = onDeleteMoodLog,
                onSaveJournal = onSaveJournal,
                onDeleteJournal = onDeleteJournal
            )
            WellnessSection.SLEEP -> SleepTabContent(
                state = state,
                onLogSleep = onLogSleep,
                onDeleteSleepLog = onDeleteSleepLog,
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
private fun MindTabContent(
    state: AstraUiState,
    onLogMood: (Int, Int, Int, String) -> Unit,
    onDeleteMoodLog: (MoodLogEntity) -> Unit,
    onSaveJournal: (JournalType, String, String) -> Unit,
    onDeleteJournal: (JournalEntryEntity) -> Unit
) {
    var selectedMood by remember { mutableIntStateOf(4) }
    var stressLevel by remember { mutableIntStateOf(2) }
    var energyLevel by remember { mutableIntStateOf(3) }
    var moodNote by remember { mutableStateOf("") }

    var showBreathingSheet by remember { mutableStateOf(false) }
    var showGroundingDialog by remember { mutableStateOf(false) }
    var showJournalDialog by remember { mutableStateOf(false) }
    var calmMinutesRemaining by remember { mutableIntStateOf(0) }
    var calmRunning by remember { mutableStateOf(false) }

    LaunchedEffect(calmRunning) {
        while (calmRunning && calmMinutesRemaining > 0) {
            delay(1_000L)
            calmMinutesRemaining -= 1
            if (calmMinutesRemaining <= 0) {
                calmRunning = false
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daily Mood & Stress Check-In
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Mood & Stress Check-In", style = MaterialTheme.typography.titleLarge)
                    }

                    val moodOptions = listOf(
                        Triple(1, "😞", "Low"),
                        Triple(2, "😕", "Meh"),
                        Triple(3, "😐", "Okay"),
                        Triple(4, "🙂", "Good"),
                        Triple(5, "😄", "Great")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        moodOptions.forEach { (score, emoji, label) ->
                            val selected = selectedMood == score
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else AstraTheme.colors.divider
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMood = score }
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = emoji, fontSize = 20.sp)
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    // Interactive 2D Stress x Energy XY Pad + quick readout badges
                    ElectricXYPad(
                        xValue = ((stressLevel - 1) / 4f).coerceIn(0f, 1f),
                        yValue = ((energyLevel - 1) / 4f).coerceIn(0f, 1f),
                        xLabel = "Stress",
                        yLabel = "Energy",
                        onValueChange = { nx, ny ->
                            stressLevel = (1 + (nx * 4f).roundToInt()).coerceIn(1, 5)
                            energyLevel = (1 + (ny * 4f).roundToInt()).coerceIn(1, 5)
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Stress Level", style = MaterialTheme.typography.labelMedium)
                                Text("$stressLevel/5", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Energy Level", style = MaterialTheme.typography.labelMedium)
                                Text("$energyLevel/5", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = moodNote,
                        onValueChange = { moodNote = it },
                        label = { Text("Quick note (optional)") },
                        placeholder = { Text("What's influencing your headspace?") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ElectricButton(
                            text = "Save Check-In",
                            onClick = {
                                onLogMood(selectedMood, stressLevel, energyLevel, moodNote)
                                moodNote = ""
                            },
                            modifier = Modifier.weight(1f),
                            primaryAccent = true
                        )

                        if (stressLevel >= 4) {
                            OutlinedButton(onClick = { showGroundingDialog = true }) {
                                Text("Coping Reset")
                            }
                        }
                    }
                }
            }
        }

        // Daily Readiness Equalizer synced from real Room logs
        item {
            val sleepFrac = if (state.sleepSummary.loggedNightsLast7Days > 0) {
                (state.sleepSummary.avgHoursLast7Days.toFloat() / 8f).coerceIn(0f, 1f)
            } else 0f
            val waterTarget = (state.targets?.waterTargetMl ?: 2500).coerceAtLeast(1)
            val waterFrac = (state.totalWaterMl.toFloat() / waterTarget.toFloat()).coerceIn(0f, 1f)
            val calTarget = (state.targets?.calorieTarget ?: 2000).coerceAtLeast(1)
            val nutritionFrac = if (state.foodLogs.isNotEmpty()) {
                (state.totalCalories.toFloat() / calTarget.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val recoveryFrac = ((energyLevel - 1) / 4f).coerceIn(0f, 1f)
            val focusMins = state.focusSessions.sumOf { it.durationMinutes }
            val focusFrac = (focusMins / 60f).coerceIn(0f, 1f)

            var bands by remember(sleepFrac, waterFrac, nutritionFrac, recoveryFrac, focusFrac) {
                mutableStateOf(
                    listOf(
                        "Sleep" to sleepFrac,
                        "Water" to waterFrac,
                        "Food" to nutritionFrac,
                        "Rec" to recoveryFrac,
                        "Focus" to focusFrac
                    )
                )
            }
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Daily Readiness Equalizer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    ElectricEqualizer(
                        bands = bands,
                        onBandChange = { idx, nextVal ->
                            bands = bands.mapIndexed { i, pair ->
                                if (i == idx) pair.copy(second = nextVal) else pair
                            }
                        }
                    )
                }
            }
        }

        // Guided Breathing & Calm Session Card
        item {
            BentoCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SelfImprovement, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Breathing & Calm Sessions", style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "Short nervous-system resets: Box Breathing (4-4-4-4), 4-7-8 Relax, or a silent calm timer.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ElectricButton(
                            text = "Guided Breathing",
                            onClick = { showBreathingSheet = true },
                            modifier = Modifier.weight(1f),
                            primaryAccent = true
                        )
                        OutlinedButton(onClick = { showGroundingDialog = true }) {
                            Text("5-4-3-2-1 Grounding")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    if (calmRunning || calmMinutesRemaining > 0) {
                        val m = calmMinutesRemaining / 60
                        val s = calmMinutesRemaining % 60
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Calm Meditation: ${m}:${s.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            TextButton(onClick = {
                                calmRunning = false
                                calmMinutesRemaining = 0
                            }) { Text("End") }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(3, 5, 10).forEach { mins ->
                                FilledTonalButton(
                                    onClick = {
                                        calmMinutesRemaining = mins * 60
                                        calmRunning = true
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("${mins}m") }
                            }
                        }
                    }
                }
            }
        }

        // Journaling & Gratitude Card
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Journal & Gratitude", style = MaterialTheme.typography.titleLarge)
                        }
                        ElectricButton(
                            text = "Write",
                            icon = Icons.Default.Add,
                            onClick = { showJournalDialog = true },
                            primaryAccent = true
                        )
                    }

                    if (state.journalEntries.isEmpty()) {
                        Text(
                            text = "Capture a quick reflection, gratitude note, or stress check-in.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.journalEntries.take(5).forEach { entry ->
                            val dateStr = LocalDate.ofEpochDay(entry.dateEpochDay)
                                .format(DateTimeFormatter.ofPattern("d MMM"))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${entry.entryType.label} • $dateStr",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (entry.prompt.isNotBlank()) {
                                            Text(
                                                text = entry.prompt,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(entry.content, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    IconButton(onClick = { onDeleteJournal(entry) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete journal entry")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Mood Logs
        item {
            Text("Recent Mood Check-Ins (${state.moodLogs.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (state.moodLogs.isEmpty()) {
            item {
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No mood check-ins logged yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Save today's check-in to start building your mood, stress, and energy history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PrimaryActionButton(
                            text = "Log Check-In Now",
                            onClick = {
                                onLogMood(selectedMood, stressLevel, energyLevel, moodNote)
                                moodNote = ""
                            }
                        )
                    }
                }
            }
        } else {
            items(state.moodLogs.take(7), key = { it.id }) { log ->
                val dateStr = LocalDate.ofEpochDay(log.dateEpochDay)
                    .format(DateTimeFormatter.ofPattern("EEE, d MMM"))
                val emoji = when (log.moodScore) {
                    1 -> "😞"
                    2 -> "😕"
                    3 -> "😐"
                    4 -> "🙂"
                    else -> "😄"
                }
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$emoji Mood ${log.moodScore}/5 • Stress ${log.stressLevel}/5 • Energy ${log.energyLevel}/5",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (log.note.isBlank()) dateStr else "$dateStr • ${log.note}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteMoodLog(log) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete mood log")
                        }
                    }
                }
            }
        }

        // Important Wellness Boundary Note (PDF Module 4)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Wellness Note: ASTRA supports day-to-day mindfulness and mood awareness, not clinical therapy or medical care. If you're going through persistent distress, please reach out to a licensed mental health professional.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showBreathingSheet) {
        GuidedBreathingDialog(onDismiss = { showBreathingSheet = false })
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
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SleepTabContent(
    state: AstraUiState,
    onLogSleep: (Double, Int, String, String, List<String>, String) -> Unit,
    onDeleteSleepLog: (SleepLogEntity) -> Unit,
    onUpdateSleepSettings: (Double, Boolean) -> Unit
) {
    val profile = state.profile ?: return
    val summary = state.sleepSummary
    var showLogSleepDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Bedtime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Sleep & Recovery", style = MaterialTheme.typography.titleLarge)
                        }
                        ElectricButton(
                            text = "Log Sleep",
                            icon = Icons.Default.Add,
                            onClick = { showLogSleepDialog = true },
                            primaryAccent = true
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        SleepStatTile(
                            label = "7d Average",
                            value = if (summary.loggedNightsLast7Days > 0) "${summary.avgHoursLast7Days}h" else "--",
                            sub = "Target ${profile.sleepTargetHours}h",
                            modifier = Modifier.weight(1f)
                        )
                        SleepStatTile(
                            label = "Sleep Debt (7d)",
                            value = if (summary.loggedNightsLast7Days > 0) "${summary.sleepDebtHours}h" else "--",
                            sub = when {
                                summary.loggedNightsLast7Days == 0 -> "No nights logged"
                                summary.sleepDebtHours > 3.0 -> "Owed vs target"
                                else -> "Well recovered"
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SleepStatTile(
                            label = "Avg Quality",
                            value = if (summary.loggedNightsLast7Days > 0) "${summary.avgQualityLast7Days}/5" else "--",
                            sub = "${summary.loggedNightsLast7Days} nights",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Text("Target Sleep Hours", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(7.0, 7.5, 8.0, 8.5).forEach { target ->
                            ElectricChip(
                                label = "${target}h",
                                selected = profile.sleepTargetHours == target,
                                onClick = { onUpdateSleepSettings(target, profile.windDownRemindersEnabled) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Evening Wind-Down Reminder", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Daily nudge at 10:00 PM to step away from screens",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricToggle(
                            checked = profile.windDownRemindersEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSleepSettings(profile.sleepTargetHours, enabled)
                            },
                            accessibilityLabel = "Evening Wind-Down Reminder"
                        )
                    }
                }
            }
        }

        item {
            Text("Sleep History (${state.sleepLogs.size})", style = MaterialTheme.typography.titleLarge)
        }

        if (state.sleepLogs.isEmpty()) {
            item {
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No sleep logs yet", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Log last night's sleep to track your sleep debt and mood correlations.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        PrimaryActionButton(
                            text = "Log Sleep",
                            leadingIcon = Icons.Default.Add,
                            onClick = { showLogSleepDialog = true }
                        )
                    }
                }
            }
        } else {
            items(state.sleepLogs.take(14), key = { it.id }) { log ->
                val dateStr = LocalDate.ofEpochDay(log.dateEpochDay)
                    .format(DateTimeFormatter.ofPattern("EEE, d MMM"))
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${log.durationHours}h • Quality ${log.qualityRating}/5",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$dateStr (${log.bedtimeLabel} → ${log.wakeTimeLabel})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (log.factorsCsv.isNotBlank()) {
                                Text(
                                    text = "Factors: ${log.factorsCsv}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteSleepLog(log) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete sleep log")
                        }
                    }
                }
            }
        }
    }

    if (showLogSleepDialog) {
        LogSleepDialog(
            defaultTarget = profile.sleepTargetHours,
            onDismiss = { showLogSleepDialog = false },
            onSave = { hrs, qual, bed, wake, factors, note ->
                onLogSleep(hrs, qual, bed, wake, factors, note)
                showLogSleepDialog = false
            }
        )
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
    var showAddHabitDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.habitStats, filterRoutine) {
        state.habitStats.filter { filterRoutine == null || it.habit.routineTime == filterRoutine }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Daily Habits & Routines", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Forgiving streaks: 1 missed day preserves resilience.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ElectricButton(
                    text = "Habit",
                    icon = Icons.Default.Add,
                    onClick = { showAddHabitDialog = true },
                    primaryAccent = true
                )
            }
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ElectricChip(
                    label = "All (${state.habitStats.size})",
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
            item(key = "habits_checklist_group") {
                ElectricChecklistGroup(
                    title = "Daily Habits Checklist",
                    items = filtered.map { it.habit.title to it.completedToday },
                    onToggleItem = { idx ->
                        filtered.getOrNull(idx)?.let { onToggleHabit(it.habit.id) }
                    },
                    onToggleAll = { targetState ->
                        filtered.filter { it.completedToday != targetState }.forEach { onToggleHabit(it.habit.id) }
                    }
                )
            }
            items(filtered, key = { it.habit.id }) { stats ->
                BentoCard(
                    cornerRadius = 18.dp,
                    contentPadding = 14.dp,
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
                            ElectricCheckButton(
                                checked = stats.completedToday,
                                onCheckedChange = { onToggleHabit(stats.habit.id) },
                                contentDescription = "Toggle habit",
                                isCircle = true,
                                buttonSize = 28.dp,
                                useSnapSound = true
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = stats.habit.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                val stackText = if (stats.habit.stackAnchor.isNotBlank()) {
                                    "${stats.habit.routineTime.label} • Stack: ${stats.habit.stackAnchor}"
                                } else {
                                    stats.habit.routineTime.label
                                }
                                Text(
                                    text = stackText,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${stats.forgivingStreakDays}d streak • ${stats.resiliencePercent}% resilience",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (stats.missedYesterdayPreserved) {
                                    Text(
                                        text = "1 miss forgiven — complete today to keep your streak!",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onDeleteHabit(stats.habit) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete habit")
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
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GuidedBreathingDialog(onDismiss: () -> Unit) {
    var pattern by remember { mutableStateOf(BreathingPattern.BOX) }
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
                for (sec in duration downTo 1) {
                    secondsLeft = sec
                    delay(1_000L)
                    if (!running) break
                }
                if (!running) break
            }
            if (running) cyclesDone += 1
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer

    AlertDialog(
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
                    modifier = Modifier.size(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(150.dp)) {
                        drawCircle(
                            color = container,
                            radius = (size.minDimension / 2f) * animatedScale
                        )
                        drawCircle(
                            color = primary.copy(alpha = 0.35f),
                            radius = (size.minDimension / 2f) * animatedScale * 0.78f
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(phaseText, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${secondsLeft}s", style = MaterialTheme.typography.headlineMedium, color = primary)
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
    AlertDialog(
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

    AlertDialog(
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
                OutlinedTextField(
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
private fun LogSleepDialog(
    defaultTarget: Double,
    onDismiss: () -> Unit,
    onSave: (Double, Int, String, String, List<String>, String) -> Unit
) {
    var hoursText by remember { mutableStateOf(defaultTarget.toString()) }
    var quality by remember { mutableIntStateOf(4) }
    var bedtime by remember { mutableStateOf("11:00 PM") }
    var wakeTime by remember { mutableStateOf("07:00 AM") }
    var note by remember { mutableStateOf("") }
    val selectedFactors = remember { mutableStateListOf<String>() }

    val factorOptions = listOf(
        "Late Caffeine",
        "Screen Time",
        "High Stress",
        "Late Meal",
        "Hard Workout",
        "Cool Dark Room"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Sleep") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = hoursText,
                    onValueChange = { hoursText = it },
                    label = { Text("Hours Slept (e.g. 7.5)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bedtime,
                        onValueChange = { bedtime = it },
                        label = { Text("Bedtime") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = wakeTime,
                        onValueChange = { wakeTime = it },
                        label = { Text("Wake Time") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Sleep Quality: $quality / 5", style = MaterialTheme.typography.labelLarge)
                ElectricSlider(
                    value = quality.toFloat(),
                    onValueChange = { quality = it.roundToInt().coerceIn(1, 5) },
                    valueRange = 1f..5f,
                    tickSteps = 4,
                    accessibilityLabel = "Sleep Quality"
                )
                Text("Contributing Factors", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    factorOptions.forEach { factor ->
                        val active = selectedFactors.contains(factor)
                        ElectricChip(
                            label = factor,
                            selected = active,
                            onClick = {
                                if (active) selectedFactors.remove(factor) else selectedFactors.add(factor)
                            }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notes (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save Sleep",
                onClick = {
                    val hrs = hoursText.toDoubleOrNull()
                    if (hrs != null && hrs in 0.5..18.0) {
                        onSave(hrs, quality, bedtime, wakeTime, selectedFactors.toList(), note)
                    }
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Habit") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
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
                OutlinedTextField(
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
