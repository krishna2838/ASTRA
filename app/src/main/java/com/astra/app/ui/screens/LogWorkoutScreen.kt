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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.theme.AstraOnBackground
import com.astra.app.ui.theme.AstraOnPrimary
import com.astra.app.ui.theme.AstraOnSurfaceVariant
import com.astra.app.ui.theme.AstraOutline
import com.astra.app.ui.theme.AstraPrimary
import com.astra.app.ui.theme.AstraSecondary
import com.astra.app.ui.theme.AstraSurfaceVariant
import com.astra.app.ui.theme.PrGoldColor
import kotlinx.coroutines.delay
import java.text.NumberFormat
import kotlin.math.roundToInt

private data class DraftSetRow(
    val key: Int,
    val weightText: String = "",
    val repsText: String = ""
)

/**
 * Full-screen live workout logger matching the Log Workout Bento redesign.
 * Renders inline editable set tables (SET / PREVIOUS / KG / REPS / check),
 * live session duration/volume/sets header, rest-timer chips, and + Add Set.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogWorkoutScreen(
    state: AstraUiState,
    onMinimize: () -> Unit,
    onLoadLastSetForExercise: suspend (Long) -> WorkoutSetEntity?,
    onAddExerciseToQueue: (ExerciseEntity) -> Unit,
    onRemoveExerciseFromQueue: (Long) -> Unit,
    onLogSet: (ExerciseEntity, Int, Double, Double, Int) -> Unit,
    onUpdateSet: (WorkoutSetEntity, Int, Double) -> Unit,
    onDeleteSet: (WorkoutSetEntity) -> Unit,
    onFinishWorkout: (String) -> Unit,
    onDiscardWorkout: () -> Unit,
    onStartRestTimer: (Int) -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onStopRestTimer: () -> Unit,
    onDownloadExerciseDemo: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSession = state.activeSession ?: return
    val numberFmt = remember { NumberFormat.getIntegerInstance() }

    var nowMillis by remember(activeSession.id) { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeSession.id) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val elapsedSec = ((nowMillis - activeSession.startedAt) / 1000L).coerceAtLeast(0L)
    val durationText = "${elapsedSec / 60L}m ${(elapsedSec % 60L).toString().padStart(2, '0')}s"
    val totalVolumeKg = state.activeSessionSets.sumOf { it.weightKg * it.reps }.roundToInt()

    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }

    var activeRestExerciseId by remember(activeSession.id) { mutableStateOf<Long?>(null) }
    var restDialogExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    val restSecondsByExercise = remember(activeSession.id) { mutableStateMapOf<Long, Int>() }
    val exerciseNotes = remember(activeSession.id) { mutableStateMapOf<Long, String>() }
    val noteEditorVisible = remember(activeSession.id) { mutableStateMapOf<Long, Boolean>() }
    val lastSetCache = remember(activeSession.id) { mutableStateMapOf<Long, WorkoutSetEntity?>() }
    val draftSetsByExercise = remember(activeSession.id) {
        mutableStateMapOf<Long, MutableList<DraftSetRow>>()
    }
    var nextDraftKey by remember(activeSession.id) { mutableIntStateOf(1) }

    val sessionExerciseIds = state.activeSessionSets.map { it.exerciseId }.distinct()
    val orderedExercises = remember(state.plannedExerciseQueue, sessionExerciseIds, state.exercises) {
        buildList {
            state.plannedExerciseQueue.forEach { add(it) }
            sessionExerciseIds.forEach { id ->
                if (none { it.id == id }) {
                    state.exercises.firstOrNull { it.id == id }?.let { add(it) }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header Row: Minimize chevron + "Log Workout" + Teal "Finish" pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onMinimize,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize workout",
                        tint = AstraOnBackground
                    )
                }
                Column {
                    Text(
                        text = "Log Workout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = AstraOnBackground
                    )
                    if (activeSession.title.isNotBlank() &&
                        !activeSession.title.equals("Log Workout", ignoreCase = true)
                    ) {
                        Text(
                            text = activeSession.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = AstraOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Button(
                onClick = { showFinishDialog = true },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AstraPrimary,
                    contentColor = AstraOnPrimary
                ),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text(
                    text = "Finish",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3-Column Metrics Strip (Duration | Volume | Sets)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Duration",
                    style = MaterialTheme.typography.labelMedium,
                    color = AstraOnSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = durationText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AstraPrimary
                )
            }
            Column {
                Text(
                    text = "Volume",
                    style = MaterialTheme.typography.labelMedium,
                    color = AstraOnSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${numberFmt.format(totalVolumeKg)} kg",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AstraOnBackground
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Sets",
                    style = MaterialTheme.typography.labelMedium,
                    color = AstraOnSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${state.activeSessionSets.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AstraOnBackground
                )
            }
        }

        HorizontalDivider(color = AstraOutline, thickness = 1.dp)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (orderedExercises.isEmpty()) {
                item {
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = 20.dp
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Add your first exercise",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pick from ${state.exercises.size} exercises with form cues and previous-set history.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AstraOnSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(orderedExercises, key = { "log_ex_${it.id}" }) { exercise ->
                    // Query repository getLastSetForExercise(exerciseId) once per exercise
                    LaunchedEffect(exercise.id) {
                        if (!lastSetCache.containsKey(exercise.id)) {
                            lastSetCache[exercise.id] = onLoadLastSetForExercise(exercise.id)
                        }
                    }

                    // Ensure at least 1 editable draft set row is always present per exercise
                    val draftRows = draftSetsByExercise.getOrPut(exercise.id) {
                        mutableStateListOf(DraftSetRow(key = nextDraftKey++))
                    }
                    if (draftRows.isEmpty()) {
                        draftRows.add(DraftSetRow(key = nextDraftKey++))
                    }

                    val setsForExercise = remember(state.activeSessionSets, exercise.id) {
                        state.activeSessionSets
                            .filter { it.exerciseId == exercise.id }
                            .sortedWith(compareBy({ it.setNumber }, { it.id }))
                    }

                    // Build per-set previous hints from most recent completed session,
                    // falling back to getLastSetForExercise(exercise.id)
                    val previousSetsByNumber = remember(state.allSets, state.workoutSessions, exercise.id, activeSession.id) {
                        val completedIds = state.workoutSessions
                            .filter { it.completedAt != null && it.id != activeSession.id }
                            .sortedByDescending { it.completedAt ?: 0L }
                            .map { it.id }
                        val priorExSets = state.allSets.filter {
                            it.exerciseId == exercise.id && it.sessionId != activeSession.id
                        }
                        val latestSessionId = completedIds.firstOrNull { sid ->
                            priorExSets.any { it.sessionId == sid }
                        } ?: priorExSets.firstOrNull()?.sessionId
                        priorExSets
                            .filter { it.sessionId == latestSessionId }
                            .sortedBy { it.setNumber }
                            .associateBy { it.setNumber }
                    }
                    val fallbackLastSet = lastSetCache[exercise.id]

                    val perExerciseRest = restSecondsByExercise[exercise.id] ?: 70
                    val isTimerActiveHere = state.restTimerRunning && activeRestExerciseId == exercise.id

                    var menuExpanded by remember { mutableStateOf(false) }

                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = 16.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Card Title Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = CircleShape,
                                    color = AstraSurfaceVariant,
                                    border = BorderStroke(1.dp, AstraOutline)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.FitnessCenter,
                                            contentDescription = null,
                                            tint = AstraPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = exercise.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box {
                                    IconButton(
                                        onClick = { menuExpanded = true },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreHoriz,
                                            contentDescription = "Exercise options",
                                            tint = AstraOnSurfaceVariant
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Form & Demo") },
                                            onClick = {
                                                menuExpanded = false
                                                detailExercise = exercise
                                            }
                                        )
                                        if (setsForExercise.isEmpty()) {
                                            DropdownMenuItem(
                                                text = { Text("Remove Exercise") },
                                                onClick = {
                                                    menuExpanded = false
                                                    onRemoveExerciseFromQueue(exercise.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Chips Row: Rest timer pill + Note pill
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val restLabel = if (isTimerActiveHere) {
                                    "Rest: ${formatRestLabel(state.restTimerRemainingSec)}"
                                } else {
                                    "Rest: ${formatRestLabel(perExerciseRest)}"
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = AstraSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isTimerActiveHere) AstraPrimary else AstraOutline
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clickable { restDialogExercise = exercise }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = AstraSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = restLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isTimerActiveHere) AstraPrimary else AstraOnBackground
                                        )
                                    }
                                }

                                val currentNote = exerciseNotes[exercise.id].orEmpty()
                                val noteOpen = noteEditorVisible[exercise.id] == true
                                Surface(
                                    shape = CircleShape,
                                    color = AstraSurfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (noteOpen || currentNote.isNotBlank()) AstraPrimary.copy(alpha = 0.55f) else AstraOutline
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clickable {
                                            noteEditorVisible[exercise.id] = !noteOpen
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = AstraOnSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (currentNote.isNotBlank()) "Note •" else "Note",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (currentNote.isNotBlank()) AstraOnBackground else AstraOnSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (noteEditorVisible[exercise.id] == true || !exerciseNotes[exercise.id].isNullOrBlank()) {
                                OutlinedTextField(
                                    value = exerciseNotes[exercise.id].orEmpty(),
                                    onValueChange = { exerciseNotes[exercise.id] = it },
                                    placeholder = {
                                        Text(
                                            text = exercise.formCue.ifBlank { "Add cue or note for ${exercise.name}..." },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Inline Set Table Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "SET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AstraOnSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(38.dp)
                                )
                                Text(
                                    text = "PREVIOUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AstraOnSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 10.dp)
                                )
                                Text(
                                    text = "KG",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AstraOnSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(66.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "REPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AstraOnSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(66.dp)
                                )
                                Spacer(Modifier.width(44.dp))
                            }

                            // Completed Set Rows
                            setsForExercise.forEachIndexed { idx, set ->
                                val displayNum = idx + 1
                                val prevForRow = previousSetsByNumber[displayNum] ?: fallbackLastSet
                                val prevText = formatPreviousSetHint(prevForRow, exercise.isBodyweight)

                                var weightInput by remember(set.id, set.weightKg) {
                                    mutableStateOf(formatWeightInput(set.weightKg))
                                }
                                var repsInput by remember(set.id, set.reps) {
                                    mutableStateOf(set.reps.toString())
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SetNumberPill(number = displayNum)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp, end = 6.dp)
                                    ) {
                                        Text(
                                            text = prevText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AstraOnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (set.isPersonalRecord) {
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.EmojiEvents,
                                                contentDescription = "PR",
                                                tint = PrGoldColor,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    SetValueBox(
                                        value = weightInput,
                                        placeholder = formatWeightInput(prevForRow?.weightKg ?: 0.0),
                                        isDecimal = true,
                                        onValueChange = { updated ->
                                            weightInput = updated
                                            val w = updated.toDoubleOrNull()
                                            val r = repsInput.toIntOrNull()
                                            if (w != null && r != null && r > 0) {
                                                onUpdateSet(set, r, w)
                                            }
                                        },
                                        modifier = Modifier.width(66.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    SetValueBox(
                                        value = repsInput,
                                        placeholder = (prevForRow?.reps ?: 10).toString(),
                                        isDecimal = false,
                                        onValueChange = { updated ->
                                            repsInput = updated
                                            val r = updated.toIntOrNull()
                                            val w = weightInput.toDoubleOrNull() ?: 0.0
                                            if (r != null && r > 0) {
                                                onUpdateSet(set, r, w)
                                            }
                                        },
                                        modifier = Modifier.width(66.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .clickable { onDeleteSet(set) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(AstraPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Set completed",
                                                tint = AstraOnPrimary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Pending Editable Draft Rows
                            draftRows.forEachIndexed { draftIdx, draft ->
                                val displayNum = setsForExercise.size + draftIdx + 1
                                val prevForRow = previousSetsByNumber[displayNum] ?: fallbackLastSet
                                val prevText = formatPreviousSetHint(prevForRow, exercise.isBodyweight)
                                val parsedReps = draft.repsText.toIntOrNull() ?: prevForRow?.reps
                                val parsedWeight = draft.weightText.toDoubleOrNull()
                                    ?: prevForRow?.weightKg
                                    ?: 0.0
                                val canComplete = parsedReps != null && parsedReps > 0

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SetNumberPill(number = displayNum)
                                    Text(
                                        text = prevText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = AstraOnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp, end = 6.dp)
                                    )
                                    SetValueBox(
                                        value = draft.weightText,
                                        placeholder = if (prevForRow != null) formatWeightInput(prevForRow.weightKg) else "",
                                        isDecimal = true,
                                        onValueChange = { updated ->
                                            draftRows[draftIdx] = draft.copy(weightText = updated)
                                        },
                                        modifier = Modifier.width(66.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    SetValueBox(
                                        value = draft.repsText,
                                        placeholder = prevForRow?.reps?.toString() ?: "",
                                        isDecimal = false,
                                        onValueChange = { updated ->
                                            draftRows[draftIdx] = draft.copy(repsText = updated)
                                        },
                                        modifier = Modifier.width(66.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = canComplete) {
                                                val finalReps = parsedReps ?: return@clickable
                                                val finalWeight = parsedWeight ?: 0.0
                                                activeRestExerciseId = exercise.id
                                                onLogSet(
                                                    exercise,
                                                    finalReps,
                                                    finalWeight,
                                                    8.0,
                                                    perExerciseRest
                                                )
                                                draftRows.removeAt(draftIdx)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(AstraSurfaceVariant)
                                                .border(
                                                    1.dp,
                                                    if (canComplete && draft.repsText.isNotBlank()) AstraPrimary.copy(alpha = 0.7f) else AstraOutline,
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Complete set",
                                                tint = if (canComplete && draft.repsText.isNotBlank()) AstraPrimary else AstraOnSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // + Add Set button
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = AstraSurfaceVariant,
                                border = BorderStroke(1.dp, AstraOutline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clickable {
                                        draftRows.add(DraftSetRow(key = nextDraftKey++))
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "+ Add Set",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = AstraOnBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Actions inside workout logger
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryActionButton(
                        text = "Add Exercise",
                        onClick = { showExercisePicker = true },
                        leadingIcon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth()
                    )
                    TextButton(
                        onClick = { showDiscardDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Discard Workout",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    // Exercise Library Picker
    if (showExercisePicker) {
        ExercisePickerSheet(
            exercises = state.exercises,
            onSelectExercise = { ex ->
                onAddExerciseToQueue(ex)
                showExercisePicker = false
            },
            onShowDetail = { ex -> detailExercise = ex },
            onDismiss = { showExercisePicker = false }
        )
    }

    // Exercise Demo / Form Dialog
    if (detailExercise != null) {
        val liveEx = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
        ExerciseDetailDialog(
            exercise = liveEx,
            hasActiveSession = true,
            onDownloadOffline = { onDownloadExerciseDemo(liveEx) },
            onAddToWorkout = {
                onAddExerciseToQueue(liveEx)
                detailExercise = null
                showExercisePicker = false
            },
            onDismiss = { detailExercise = null }
        )
    }

    // Per-Exercise Rest Timer Dialog
    if (restDialogExercise != null) {
        val ex = restDialogExercise!!
        val selectedRest = restSecondsByExercise[ex.id] ?: 70
        val timerActiveHere = state.restTimerRunning && activeRestExerciseId == ex.id

        AlertDialog(
            onDismissRequest = { restDialogExercise = null },
            title = { Text("Rest Timer — ${ex.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.restTimerRunning) {
                        val rem = state.restTimerRemainingSec
                        Text(
                            text = "Running: ${formatRestLabel(rem)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstraPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onAdjustRestTimer(-15) },
                                modifier = Modifier.weight(1f)
                            ) { Text("-15s") }
                            OutlinedButton(
                                onClick = { onAdjustRestTimer(15) },
                                modifier = Modifier.weight(1f)
                            ) { Text("+15s") }
                            TextButton(
                                onClick = {
                                    onStopRestTimer()
                                    if (timerActiveHere) activeRestExerciseId = null
                                }
                            ) { Text("Skip") }
                        }
                    }
                    Text(
                        text = "Auto-rest after completing a set:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0, 60, 70, 80, 90, 120).forEach { sec ->
                            val label = if (sec == 0) "Off" else formatRestLabel(sec)
                            FilterChip(
                                selected = selectedRest == sec,
                                onClick = { restSecondsByExercise[ex.id] = sec },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (selectedRest > 0) {
                    Button(onClick = {
                        activeRestExerciseId = ex.id
                        onStartRestTimer(selectedRest)
                        restDialogExercise = null
                    }) {
                        Text(if (state.restTimerRunning) "Restart Timer" else "Start Now")
                    }
                } else {
                    Button(onClick = { restDialogExercise = null }) { Text("Done") }
                }
            },
            dismissButton = {
                TextButton(onClick = { restDialogExercise = null }) { Text("Close") }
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
                    placeholder = { Text("Energy felt high, add +2.5kg next session") },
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

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard workout?") },
            text = {
                Text("This will delete \"${activeSession.title}\" and any sets logged in this session.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onDiscardWorkout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Discard") }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Keep Going") }
            }
        )
    }
}

@Composable
private fun SetNumberPill(number: Int) {
    Surface(
        modifier = Modifier.size(width = 38.dp, height = 34.dp),
        shape = RoundedCornerShape(10.dp),
        color = AstraSurfaceVariant,
        border = BorderStroke(1.dp, AstraOutline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = AstraOnBackground
            )
        }
    }
}

@Composable
private fun SetValueBox(
    value: String,
    placeholder: String,
    isDecimal: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(10.dp),
        color = AstraSurfaceVariant,
        border = BorderStroke(1.dp, AstraOutline)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = TextStyle(
                        color = AstraOnSurfaceVariant.copy(alpha = 0.55f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { raw ->
                    val filtered = if (isDecimal) {
                        var dotSeen = false
                        raw.filter { ch ->
                            when {
                                ch.isDigit() -> true
                                ch == '.' && !dotSeen -> {
                                    dotSeen = true
                                    true
                                }
                                else -> false
                            }
                        }
                    } else {
                        raw.filter { it.isDigit() }
                    }
                    onValueChange(filtered)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number
                ),
                textStyle = TextStyle(
                    color = AstraOnBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(AstraPrimary),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun formatRestLabel(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val rem = safe % 60
    return when {
        mins > 0 && rem > 0 -> "${mins}m ${rem}s"
        mins > 0 -> "${mins}m 00s"
        else -> "${rem}s"
    }
}

private fun formatWeightInput(weightKg: Double): String {
    return if (weightKg % 1.0 == 0.0) {
        weightKg.roundToInt().toString()
    } else {
        String.format("%.1f", weightKg)
    }
}

private fun formatPreviousSetHint(set: WorkoutSetEntity?, isBodyweight: Boolean): String {
    if (set == null) return "—"
    val weightStr = if (isBodyweight && set.weightKg <= 0.0) {
        "BW"
    } else {
        "${formatWeightInput(set.weightKg)}kg"
    }
    return "$weightStr × ${set.reps}"
}
