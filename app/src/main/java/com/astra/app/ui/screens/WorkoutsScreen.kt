package com.astra.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.astra.app.ui.components.AstraMediaHelper
import kotlinx.coroutines.delay
import java.io.File
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.theme.PrGoldColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutsScreen(
    state: AstraUiState,
    onStartWorkout: (String, WorkoutPlanEntity?) -> Unit,
    onAddExerciseToQueue: (ExerciseEntity) -> Unit,
    onLogSet: (ExerciseEntity, Int, Double, Double, Int) -> Unit,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
    onFinishWorkout: (String) -> Unit,
    onDeleteSession: (WorkoutSessionEntity) -> Unit,
    onStartRestTimer: (Int) -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onStopRestTimer: () -> Unit,
    onDownloadExerciseDemo: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSession = state.activeSession
    var showExercisePicker by remember { mutableStateOf(false) }
    var exerciseToLog by remember { mutableStateOf<ExerciseEntity?>(null) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var customTitleDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Active Rest Timer Banner (if running or paused > 0)
        if (state.restTimerRunning || state.restTimerRemainingSec > 0) {
            item {
                val mins = state.restTimerRemainingSec / 60
                val secs = state.restTimerRemainingSec % 60
                val progress = if (state.restTimerTotalSec > 0) {
                    state.restTimerRemainingSec.toFloat() / state.restTimerTotalSec.toFloat()
                } else 0f

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Timer, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Rest Timer • ${mins}:${secs.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = onStopRestTimer) {
                                Icon(Icons.Default.Close, contentDescription = "Skip rest")
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onAdjustRestTimer(-15) }) { Text("-15s") }
                            OutlinedButton(onClick = { onAdjustRestTimer(15) }) { Text("+15s") }
                            TextButton(onClick = onStopRestTimer) { Text("Skip") }
                        }
                    }
                }
            }
        }

        if (activeSession != null) {
            // Active Workout Logger View
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ACTIVE WORKOUT", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(activeSession.title, style = MaterialTheme.typography.headlineMedium)
                                val vol = state.activeSessionSets.sumOf { it.weightKg * it.reps }.roundToInt()
                                Text(
                                    text = "${state.activeSessionSets.size} sets logged • $vol kg volume",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(onClick = { showFinishDialog = true }) {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Finish")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { showExercisePicker = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Add Exercise")
                            }
                            OutlinedButton(onClick = { onStartRestTimer(90) }) {
                                Icon(Icons.Default.Timer, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("90s Rest")
                            }
                        }
                    }
                }
            }

            // Combine queued exercises + exercises already logged in this session
            val sessionExerciseIds = state.activeSessionSets.map { it.exerciseId }.distinct()
            val orderedExercises = buildList {
                state.plannedExerciseQueue.forEach { add(it) }
                sessionExerciseIds.forEach { id ->
                    if (none { it.id == id }) {
                        state.exercises.firstOrNull { it.id == id }?.let { add(it) }
                    }
                }
            }

            if (orderedExercises.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Tap \"Add Exercise\" to start logging sets", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Includes gym lifts, bodyweight moves, and automatic PR tracking.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(orderedExercises, key = { it.id }) { exercise ->
                    val setsForExercise = state.activeSessionSets.filter { it.exerciseId == exercise.id }
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${exercise.muscleGroup.label} • ${exercise.equipment}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { detailExercise = exercise }) {
                                    Icon(Icons.Default.Info, contentDescription = "Exercise demo & form")
                                }
                                FilledTonalButton(onClick = { exerciseToLog = exercise }) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Log Set")
                                }
                            }
                            Text(
                                text = exercise.formCue,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            if (setsForExercise.isNotEmpty()) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                setsForExercise.forEachIndexed { idx, set ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Set ${idx + 1}: ${set.weightKg} kg × ${set.reps} reps (RPE ${set.rpe})",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            if (set.isPersonalRecord) {
                                                Spacer(Modifier.width(8.dp))
                                                Surface(
                                                    color = PrGoldColor.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            Icons.Default.EmojiEvents,
                                                            contentDescription = null,
                                                            tint = PrGoldColor,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(Modifier.width(2.dp))
                                                        Text("PR", style = MaterialTheme.typography.labelMedium, color = PrGoldColor)
                                                    }
                                                }
                                            }
                                        }
                                        IconButton(onClick = { onDeleteSet(set) }) {
                                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete set")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Start Workout Hub: Pre-Built Plans + Custom + History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Workouts", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "${state.exercises.size} exercises offline • Start routine or browse library",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { showExercisePicker = true }) {
                            Text("Library")
                        }
                        Button(onClick = { customTitleDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Empty")
                        }
                    }
                }
            }

            items(state.workoutPlans, key = { it.id }) { plan ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plan.name, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = plan.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(onClick = { onStartWorkout(plan.name, plan) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Start")
                        }
                    }
                }
            }

            // Recent Workout History
            val completed = state.workoutSessions.filter { it.completedAt != null }
            item {
                Spacer(Modifier.height(6.dp))
                Text("Recent Sessions (${completed.size})", style = MaterialTheme.typography.titleLarge)
            }

            if (completed.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("No completed workouts yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Pick Push/Pull/Legs, Full Body, or Home No-Equipment above—or browse all ${state.exercises.size} exercises with demos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(completed.take(15), key = { it.id }) { session ->
                    val sets = state.allSets.filter { it.sessionId == session.id }
                    val prCount = sets.count { it.isPersonalRecord }
                    val vol = sets.sumOf { it.weightKg * it.reps }.roundToInt()
                    val dateStr = LocalDate.ofEpochDay(session.dateEpochDay)
                        .format(DateTimeFormatter.ofPattern("EEE, d MMM"))

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(session.title, style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "$dateStr • ${sets.size} sets • $vol kg volume" +
                                        if (prCount > 0) " • $prCount PR" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteSession(session) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete session")
                            }
                        }
                    }
                }
            }
        }
    }

    // Exercise Picker Bottom Sheet (Phase 6: 898+ exercises, muscle + equipment filter + demos)
    if (showExercisePicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }
        var selectedEquipment by remember { mutableStateOf<String?>(null) }
        var search by remember { mutableStateOf("") }

        val equipmentOptions = remember {
            listOf("Bodyweight", "Barbell", "Dumbbells", "Cable Machine", "Machine", "Kettlebell")
        }

        val filtered = remember(state.exercises, selectedGroup, selectedEquipment, search) {
            state.exercises.filter { ex ->
                (selectedGroup == null || ex.muscleGroup == selectedGroup) &&
                    (selectedEquipment == null || ex.equipment.equals(selectedEquipment, ignoreCase = true)) &&
                    (search.isBlank() || ex.name.contains(search, ignoreCase = true) || ex.equipment.contains(search, ignoreCase = true))
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showExercisePicker = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Exercise Library (${filtered.size})", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search squat, bench, push-ups, cable...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("All Muscles") }
                    )
                    MuscleGroup.entries.forEach { group ->
                        FilterChip(
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group },
                            label = { Text(group.label) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = selectedEquipment == null,
                        onClick = { selectedEquipment = null },
                        label = { Text("All Equipment") }
                    )
                    equipmentOptions.forEach { eq ->
                        FilterChip(
                            selected = selectedEquipment == eq,
                            onClick = { selectedEquipment = if (selectedEquipment == eq) null else eq },
                            label = { Text(eq) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.id }) { ex ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (activeSession != null) {
                                        onAddExerciseToQueue(ex)
                                        showExercisePicker = false
                                        exerciseToLog = ex
                                    } else {
                                        detailExercise = ex
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    val offlineBadge = if (ex.localGifPath.isNotBlank()) " • Offline Demo" else ""
                                    Text(
                                        text = "${ex.muscleGroup.label} • ${ex.equipment}$offlineBadge",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { detailExercise = ex }) {
                                    Icon(Icons.Default.Info, contentDescription = "View demo & instructions")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Log Set Dialog
    if (exerciseToLog != null) {
        val ex = exerciseToLog!!
        val lastSet = remember(state.allSets, ex.id) {
            state.allSets.firstOrNull { it.exerciseId == ex.id }
        }
        var weightText by remember(ex) {
            mutableStateOf((lastSet?.weightKg ?: if (ex.isBodyweight) 0.0 else 20.0).toString())
        }
        var repsText by remember(ex) { mutableStateOf((lastSet?.reps ?: 10).toString()) }
        var rpeText by remember(ex) { mutableStateOf((lastSet?.rpe ?: 8.0).toString()) }
        var restSeconds by remember { mutableStateOf(90) }

        AlertDialog(
            onDismissRequest = { exerciseToLog = null },
            title = { Text("Log Set — ${ex.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (lastSet != null) {
                        Text(
                            text = "Last logged: ${lastSet.weightKg} kg × ${lastSet.reps} reps",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = repsText,
                            onValueChange = { repsText = it },
                            label = { Text("Reps") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = rpeText,
                        onValueChange = { rpeText = it },
                        label = { Text("RPE (1–10)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Auto-start rest timer:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(0 to "Off", 60 to "60s", 90 to "90s", 120 to "120s").forEach { (sec, lbl) ->
                            FilterChip(
                                selected = restSeconds == sec,
                                onClick = { restSeconds = sec },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val reps = repsText.toIntOrNull() ?: 0
                    val weight = weightText.toDoubleOrNull() ?: 0.0
                    val rpe = rpeText.toDoubleOrNull() ?: 8.0
                    if (reps > 0) {
                        onLogSet(ex, reps, weight, rpe, restSeconds)
                        exerciseToLog = null
                    }
                }) { Text("Save Set") }
            },
            dismissButton = {
                TextButton(onClick = { exerciseToLog = null }) { Text("Cancel") }
            }
        )
    }

    if (showFinishDialog) {
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text("Finish Workout") },
            text = {
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Session Notes (optional)") },
                    placeholder = { Text("Energy felt high, increase bench +2.5kg next week") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onFinishWorkout(notes)
                    showFinishDialog = false
                }) { Text("Complete Session") }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Keep Going") }
            }
        )
    }

    if (customTitleDialog) {
        var title by remember { mutableStateOf("Custom Workout") }
        AlertDialog(
            onDismissRequest = { customTitleDialog = false },
            title = { Text("New Workout Session") },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Workout Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onStartWorkout(title, null)
                    customTitleDialog = false
                }) { Text("Start") }
            },
            dismissButton = {
                TextButton(onClick = { customTitleDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (detailExercise != null) {
        val liveExercise = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
        ExerciseDetailDialog(
            exercise = liveExercise,
            hasActiveSession = activeSession != null,
            onDownloadOffline = { onDownloadExerciseDemo(liveExercise) },
            onAddToWorkout = {
                onAddExerciseToQueue(liveExercise)
                detailExercise = null
                showExercisePicker = false
                exerciseToLog = liveExercise
            },
            onDismiss = { detailExercise = null }
        )
    }
}

@Composable
private fun ExerciseDetailDialog(
    exercise: ExerciseEntity,
    hasActiveSession: Boolean,
    onDownloadOffline: () -> Unit,
    onAddToWorkout: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val gifImageLoader = remember(context) { AstraMediaHelper.getGifImageLoader(context) }
    var showSecondFrame by remember { mutableStateOf(false) }

    val localPrimary = exercise.localGifPath.takeIf { it.isNotBlank() && File(it).exists() }
    val localSecondary = remember(localPrimary) {
        localPrimary?.let { AstraMediaHelper.resolveSecondaryLocalFrame(it) }
    }

    val hasTwoFrames = (localPrimary != null && localSecondary != null) ||
        (exercise.gifUrl.isNotBlank() && exercise.videoUrl.isNotBlank())

    LaunchedEffect(exercise.id, hasTwoFrames) {
        if (!hasTwoFrames) return@LaunchedEffect
        while (true) {
            delay(950L)
            showSecondFrame = !showSecondFrame
        }
    }

    val mediaModel: Any? = when {
        localPrimary != null -> if (showSecondFrame && localSecondary != null) localSecondary else File(localPrimary)
        exercise.gifUrl.isNotBlank() -> if (showSecondFrame && exercise.videoUrl.isNotBlank()) exercise.videoUrl else exercise.gifUrl
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(exercise.name) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${exercise.muscleGroup.label} • ${exercise.equipment}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                if (mediaModel != null) {
                    AsyncImage(
                        model = mediaModel,
                        imageLoader = gifImageLoader,
                        contentDescription = "${exercise.name} demo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                if (exercise.gifUrl.isNotBlank()) {
                    OutlinedButton(
                        onClick = onDownloadOffline,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (localPrimary != null) "Cached for Offline Gym Use ✓" else "Download Demo Offline"
                        )
                    }
                }

                val instr = exercise.instructions.ifBlank { exercise.formCue }
                Text(instr, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            if (hasActiveSession) {
                Button(onClick = onAddToWorkout) { Text("Log Set") }
            } else {
                Button(onClick = onDismiss) { Text("Close") }
            }
        },
        dismissButton = {
            if (hasActiveSession) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
