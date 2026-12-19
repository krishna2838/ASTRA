package com.astra.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.expandVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Text as M3Text
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.SessionExerciseEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.model.WorkoutHistoryCalculator
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.ExerciseRecordsSheet
import com.astra.app.ui.components.ExerciseThumbnail
import com.astra.app.ui.components.MultiSelectExercisePicker
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckButton
import com.astra.app.ui.electric.AstraActionTag
import com.astra.app.ui.electric.AstraFilterTabItem
import com.astra.app.ui.electric.AstraFilterTabs
import com.astra.app.ui.electric.ElectricCodeInput
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricKeypad
import com.astra.app.ui.electric.ElectricSlideToConfirm
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricTimerPill
import com.astra.app.ui.electric.electricSparkBurst
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.delay
import java.text.NumberFormat
import kotlin.math.roundToInt

/**
 * Snapshot-backed live workout logger driven by Room SessionExerciseEntity / SessionSetEntity.
 * Persists typed drafts, notes, rest choices, active timer deadlines, and idempotent checks.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogWorkoutScreen(
    state: AstraUiState,
    onMinimize: () -> Unit,
    onLoadLastSetForExercise: suspend (Long) -> WorkoutSetEntity?,
    onAddExerciseToSession: (ExerciseEntity) -> Unit,
    onRemoveSessionExercise: (Long) -> Unit,
    onMoveSessionExercise: (Long, Int) -> Unit,
    onUpdateSessionExerciseRest: (Long, Int?) -> Unit,
    onUpdateSessionExerciseNote: (Long, String) -> Unit,
    onAddSetToSessionExercise: (Long) -> Unit,
    onDeleteSessionSetRow: (Long) -> Unit,
    onUpdateSessionSetDraft: (Long, String, String) -> Unit,
    onToggleSessionSetCompletion: (Long, Boolean) -> Unit,
    onCreateCustomExercise: (
        name: String,
        muscleGroup: MuscleGroup,
        equipment: String,
        formCue: String,
        onCreated: (ExerciseEntity) -> Unit
    ) -> Unit,
    onFinishWorkout: (String) -> Unit,
    onDiscardWorkout: () -> Unit,
    onStartRestTimer: (Int, Long?) -> Unit,
    onAdjustRestTimer: (Int) -> Unit,
    onStopRestTimer: () -> Unit,
    onDownloadExerciseDemo: (ExerciseEntity) -> Unit,
    onOpenMusicSheet: () -> Unit,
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
    val sessionPrCount = state.activeSessionSets.count { it.isPersonalRecord }
    val context = LocalContext.current
    val view = LocalView.current
    val electricHaptics = remember(context) { ElectricHaptics.getInstance(context) }
    var previousPrCount by remember(activeSession.id) { mutableStateOf(sessionPrCount) }
    var prBurstKey by remember(activeSession.id) { mutableIntStateOf(0) }
    LaunchedEffect(sessionPrCount) {
        if (sessionPrCount > previousPrCount) {
            prBurstKey += 1
            electricHaptics.prCelebration(view)
        }
        previousPrCount = sessionPrCount
    }

    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showExercisePicker by rememberSaveable { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var restDialogExercise by remember { mutableStateOf<SessionExerciseEntity?>(null) }
    var selectedRecordSummary by remember { mutableStateOf<ExerciseRecordSummary?>(null) }
    var selectedRecordExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var keypadTarget by remember { mutableStateOf<Triple<Long, Boolean, String>?>(null) }
    var keypadApplyTarget by remember { mutableStateOf<((String) -> Unit)?>(null) }

    val lastSetCache = remember(activeSession.id) { mutableStateMapOf<Long, WorkoutSetEntity?>() }
    val noteEditorVisible = remember(activeSession.id) { mutableStateMapOf<Long, Boolean>() }
    val catalogById = remember(state.exercises) { state.exercises.associateBy { it.id } }
    val actualBySessionSetId = remember(state.activeSessionSets) {
        state.activeSessionSets.mapNotNull { actual ->
            actual.sessionSetId?.let { it to actual }
        }.toMap()
    }

    val orderedGroups = remember(state.activeSessionExercises) {
        state.activeSessionExercises.sortedBy { it.exercise.position }
    }

    val recentIds = remember(state.allSets) {
        state.allSets.map { it.exerciseId }.filter { it > 0L }.distinct().take(15)
    }

    if (showExercisePicker) {
        MultiSelectExercisePicker(
            exercises = state.exercises,
            multiSelect = true,
            recentExerciseIds = recentIds,
            onCancel = { showExercisePicker = false },
            onConfirmSelection = { picked ->
                picked.forEach { onAddExerciseToSession(it) }
                showExercisePicker = false
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onShowDetail = { detailExercise = it },
            modifier = modifier
        )

        if (detailExercise != null) {
            val liveEx = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
            ExerciseDetailDialog(
                exercise = liveEx,
                hasActiveSession = true,
                onDownloadOffline = { onDownloadExerciseDemo(liveEx) },
                onAddToWorkout = {
                    onAddExerciseToSession(liveEx)
                    detailExercise = null
                    showExercisePicker = false
                },
                onDismiss = { detailExercise = null }
            )
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        // Header Row: Minimize chevron + "Log Workout" + "Finish" pill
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
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column {
                    Text(
                        text = "Log Workout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (activeSession.title.isNotBlank() &&
                        !activeSession.title.equals("Log Workout", ignoreCase = true)
                    ) {
                        Text(
                            text = activeSession.title,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ElectricIconButton(
                    icon = Icons.Default.MusicNote,
                    contentDescription = "Workout music",
                    onClick = onOpenMusicSheet,
                    sizeDp = 36.dp
                )
                Button(
                    onClick = { onFinishWorkout("") },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AstraTheme.colors.accentPrimary,
                        contentColor = androidx.compose.ui.graphics.Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = "Finish",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = androidx.compose.ui.graphics.Color.White,
                        maxLines = 1
                    )
                }
            }
        }

        // 4-Column Metrics Strip (Duration | Volume | Sets | Records)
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = durationText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Column {
                Text(
                    text = "Volume",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = UnitConverters.formatVolume(totalVolumeKg.toDouble(), state.weightUnit, roundWhole = true),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Sets",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${state.activeSessionSets.size}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.electricSparkBurst(
                    burstKey = prBurstKey,
                    primaryColor = AstraTheme.colors.prAccent,
                    secondaryColor = MaterialTheme.colorScheme.primary,
                    sparkCount = 12
                )
            ) {
                Text(
                    text = "Records",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Session PRs",
                        tint = if (sessionPrCount > 0) AstraTheme.colors.prAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "$sessionPrCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (sessionPrCount > 0) AstraTheme.colors.prAccent else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        HorizontalDivider(color = AstraTheme.colors.divider, thickness = 1.dp)

        if (state.restTimerRunning && state.restTimerRemainingSec > 0) {
            val totalSec = state.restTimerTotalSec.coerceAtLeast(1)
            val progress = state.restTimerRemainingSec.toFloat() / totalSec.toFloat()
            ElectricTimerPill(
                timeText = "Rest · ${formatRestLabel(state.restTimerRemainingSec)}",
                progress = progress,
                isRunning = true,
                onTogglePlayPause = {
                    val activeEx = orderedGroups.firstOrNull { it.exercise.id == state.restTimerExerciseId }?.exercise
                        ?: orderedGroups.firstOrNull()?.exercise
                    if (activeEx != null) restDialogExercise = activeEx
                },
                onReset = onStopRestTimer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (orderedGroups.isEmpty()) {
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
                                text = "Pick from ${state.exercises.size} exercises with prescribed sets, form cues, and previous-set history.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(
                    items = orderedGroups,
                    key = { _, grp -> "sess_ex_${grp.exercise.id}" }
                ) { exIdx, exGroup ->
                    val sessEx = exGroup.exercise
                    val catalog = sessEx.exerciseId?.let { catalogById[it] }
                    val orderedSets = remember(exGroup.sets) { exGroup.sets.sortedBy { it.position } }

                    // Query repository getLastSetForExercise(exerciseId)
                    LaunchedEffect(
                        sessEx.exerciseId,
                        state.allSets.size,
                        state.workoutSessions.size
                    ) {
                        val catId = sessEx.exerciseId
                        if (catId != null && catId > 0L) {
                            lastSetCache[catId] = onLoadLastSetForExercise(catId)
                        }
                    }

                    // Build per-set previous hints from most recent completed session ONLY
                    val previousSetsByNumber = remember(
                        state.allSets,
                        state.workoutSessions,
                        sessEx.exerciseId,
                        activeSession.id
                    ) {
                        val catId = sessEx.exerciseId ?: return@remember emptyMap()
                        val completedIds = state.workoutSessions
                            .filter { it.completedAt != null && it.id != activeSession.id }
                            .sortedByDescending { it.completedAt ?: 0L }
                            .map { it.id }
                        val priorExSets = state.allSets.filter {
                            it.exerciseId == catId && it.sessionId != activeSession.id
                        }
                        val latestSessionId = completedIds.firstOrNull { sid ->
                            priorExSets.any { it.sessionId == sid }
                        } ?: return@remember emptyMap()
                        priorExSets
                            .filter { it.sessionId == latestSessionId }
                            .sortedBy { it.setNumber }
                            .associateBy { it.setNumber }
                    }
                    val fallbackLastSet = sessEx.exerciseId?.let { lastSetCache[it] }

                    val isTimerActiveHere = state.restTimerRunning && state.restTimerExerciseId == sessEx.id
                    var menuExpanded by remember { mutableStateOf(false) }

                    var localNote by remember(sessEx.id) { mutableStateOf(sessEx.note) }
                    LaunchedEffect(sessEx.note) {
                        if (sessEx.note != localNote) localNote = sessEx.note
                    }

                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = 16.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Exercise Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExerciseThumbnail(exercise = catalog, sizeDp = 38)
                                Text(
                                    text = sessEx.nameSnapshot,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            selectedRecordExercise = catalog
                                            selectedRecordSummary = WorkoutHistoryCalculator.buildExerciseRecords(
                                                exerciseId = sessEx.exerciseId ?: 0L,
                                                exerciseName = sessEx.nameSnapshot,
                                                allSets = state.allSets,
                                                sessions = state.workoutSessions
                                            ) ?: WorkoutHistoryCalculator.emptySummary(
                                                exerciseId = sessEx.exerciseId ?: 0L,
                                                exerciseName = sessEx.nameSnapshot,
                                                muscleGroup = sessEx.muscleGroup
                                            )
                                        }
                                )
                                Box {
                                    IconButton(
                                        onClick = { menuExpanded = true },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MoreHoriz,
                                            contentDescription = "Exercise options",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        if (catalog != null) {
                                            DropdownMenuItem(
                                                text = { M3Text("Form & Demo") },
                                                onClick = {
                                                    menuExpanded = false
                                                    detailExercise = catalog
                                                }
                                            )
                                        }
                                        if (exIdx > 0) {
                                            DropdownMenuItem(
                                                text = { M3Text("Move Up") },
                                                onClick = {
                                                    menuExpanded = false
                                                    onMoveSessionExercise(sessEx.id, -1)
                                                }
                                            )
                                        }
                                        if (exIdx < orderedGroups.lastIndex) {
                                            DropdownMenuItem(
                                                text = { M3Text("Move Down") },
                                                onClick = {
                                                    menuExpanded = false
                                                    onMoveSessionExercise(sessEx.id, +1)
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { M3Text("Remove Exercise") },
                                            onClick = {
                                                menuExpanded = false
                                                onRemoveSessionExercise(sessEx.id)
                                            }
                                        )
                                    }
                                }
                            }

                            // Rest & Note Chips
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val restLabel = when {
                                    isTimerActiveHere -> "Rest: ${formatRestLabel(state.restTimerRemainingSec)}"
                                    sessEx.restSeconds == null -> "Rest: OFF"
                                    else -> "Rest: ${formatRestLabel(sessEx.restSeconds)}"
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isTimerActiveHere) MaterialTheme.colorScheme.primary else AstraTheme.colors.divider
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clickable { restDialogExercise = sessEx }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = AstraTheme.colors.protein,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = restLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isTimerActiveHere) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                val noteOpen = noteEditorVisible[sessEx.id] == true || localNote.isNotBlank()
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (noteOpen) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        } else {
                                            AstraTheme.colors.divider
                                        }
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clickable {
                                            noteEditorVisible[sessEx.id] = !(noteEditorVisible[sessEx.id] == true)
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
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (localNote.isNotBlank()) localNote else "Note",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (localNote.isNotBlank()) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            if (noteEditorVisible[sessEx.id] == true) {
                                ElectricTextField(
                                    value = localNote,
                                    onValueChange = { updated ->
                                        localNote = updated
                                        onUpdateSessionExerciseNote(sessEx.id, updated)
                                    },
                                    placeholder = {
                                        Text(
                                            text = catalog?.formCue?.ifBlank { "Add note..." } ?: "Add exercise note...",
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
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(38.dp)
                                )
                                Text(
                                    text = "PREVIOUS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 10.dp)
                                )
                                Text(
                                    text = state.weightUnit.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(66.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "REPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(66.dp)
                                )
                                Spacer(Modifier.width(44.dp))
                            }

                            // Session Set Rows
                            orderedSets.forEachIndexed { idx, setRow ->
                                val displayNum = idx + 1
                                val prevForRow = previousSetsByNumber[displayNum] ?: fallbackLastSet
                                val prevText = formatPreviousSetHint(prevForRow, sessEx.isBodyweight, state.weightUnit)
                                val linkedActual = actualBySessionSetId[setRow.id]

                                var kgLocal by remember(setRow.id, state.weightUnit) {
                                    mutableStateOf(formatWeightDraftDisplay(setRow.draftKgText, state.weightUnit))
                                }
                                var repsLocal by remember(setRow.id) { mutableStateOf(setRow.draftRepsText) }
                                var kgFocused by remember { mutableStateOf(false) }
                                var repsFocused by remember { mutableStateOf(false) }

                                LaunchedEffect(setRow.draftKgText, state.weightUnit) {
                                    val expectedDisplay = formatWeightDraftDisplay(setRow.draftKgText, state.weightUnit)
                                    if (!kgFocused && expectedDisplay != kgLocal) {
                                        kgLocal = expectedDisplay
                                    }
                                }
                                LaunchedEffect(setRow.draftRepsText) {
                                    if (!repsFocused && setRow.draftRepsText != repsLocal) {
                                        repsLocal = setRow.draftRepsText
                                    }
                                }

                                val repsPlaceholder = when {
                                    setRow.targetRepsMin != null &&
                                        setRow.targetRepsMax != null &&
                                        setRow.targetRepsMax > setRow.targetRepsMin ->
                                        "${setRow.targetRepsMin}–${setRow.targetRepsMax}"
                                    else -> "—"
                                }
                                val kgPlaceholder = if (sessEx.isBodyweight) "BW" else "—"

                                val hasValidReps = (repsLocal.trim().toIntOrNull() ?: 0) > 0
                                val hasValidKg = (sessEx.isBodyweight && kgLocal.isBlank()) ||
                                    (kgLocal.trim().toDoubleOrNull()?.let { it >= 0.0 } == true)
                                val readyToCheck = hasValidReps && hasValidKg

                                var setMenuOpen by remember { mutableStateOf(false) }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box {
                                        SetNumberPill(
                                            number = displayNum,
                                            onClick = { setMenuOpen = true }
                                        )
                                        DropdownMenu(
                                            expanded = setMenuOpen,
                                            onDismissRequest = { setMenuOpen = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { M3Text("Delete Set") },
                                                onClick = {
                                                    setMenuOpen = false
                                                    onDeleteSessionSetRow(setRow.id)
                                                }
                                            )
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 10.dp, end = 6.dp)
                                    ) {
                                        Text(
                                            text = prevText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (linkedActual?.isPersonalRecord == true) {
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.EmojiEvents,
                                                contentDescription = "PR",
                                                tint = AstraTheme.colors.prAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    SetValueBox(
                                        value = kgLocal,
                                        placeholder = kgPlaceholder,
                                        isDecimal = true,
                                        onFocusChange = { kgFocused = it },
                                        onValueChange = { updated ->
                                            kgLocal = updated
                                            toStorageKgString(updated, state.weightUnit)?.let { storageKg ->
                                                onUpdateSessionSetDraft(setRow.id, storageKg, repsLocal)
                                            }
                                        },
                                        modifier = Modifier.width(66.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    SetValueBox(
                                        value = repsLocal,
                                        placeholder = repsPlaceholder,
                                        isDecimal = false,
                                        onFocusChange = { repsFocused = it },
                                        onValueChange = { updated ->
                                            repsLocal = updated
                                            val storageKg = toStorageKgString(kgLocal, state.weightUnit) ?: setRow.draftKgText
                                            onUpdateSessionSetDraft(setRow.id, storageKg, updated)
                                        },
                                        modifier = Modifier.width(66.dp)
                                    )

                                    var lastToggleTapMs by remember(setRow.id) { mutableLongStateOf(0L) }
                                    ElectricCheckButton(
                                        checked = setRow.isCompleted,
                                        ready = readyToCheck,
                                        isCircle = true,
                                        buttonSize = 34.dp,
                                        sparkColor = if (linkedActual?.isPersonalRecord == true) {
                                            AstraTheme.colors.prAccent
                                        } else {
                                            MaterialTheme.colorScheme.primary
                                        },
                                        contentDescription = if (setRow.isCompleted) "Set completed" else "Complete set",
                                        onCheckedChange = { nextChecked ->
                                            val now = android.os.SystemClock.elapsedRealtime()
                                            if (now - lastToggleTapMs >= 400L) {
                                                lastToggleTapMs = now
                                                onToggleSessionSetCompletion(setRow.id, nextChecked)
                                            }
                                        }
                                    )
                                }

                                AnimatedVisibility(
                                    visible = kgFocused || repsFocused,
                                    enter = fadeIn() + expandVertically()
                                ) {
                                    val curKg = kgLocal.toDoubleOrNull() ?: 0.0
                                    val curReps = repsLocal.toIntOrNull() ?: 0
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 44.dp, top = 6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (!sessEx.isBodyweight) {
                                                val step = if (state.weightUnit == WeightUnit.LBS) 5.0 else 2.5
                                                ElectricStepper(
                                                    valueLabel = "${formatWeightInput(curKg)} ${state.weightUnit.label}",
                                                    canDecrement = curKg >= step,
                                                    decrementDescription = "Decrease weight $step ${state.weightUnit.label}",
                                                    incrementDescription = "Increase weight $step ${state.weightUnit.label}",
                                                    buttonSize = 28.dp,
                                                    modifier = Modifier.weight(1f),
                                                    onDecrement = {
                                                        val next = formatWeightInput((curKg - step).coerceAtLeast(0.0))
                                                        kgLocal = next
                                                        toStorageKgString(next, state.weightUnit)?.let { storageKg ->
                                                            onUpdateSessionSetDraft(setRow.id, storageKg, repsLocal)
                                                        }
                                                    },
                                                    onIncrement = {
                                                        val next = formatWeightInput(curKg + step)
                                                        kgLocal = next
                                                        toStorageKgString(next, state.weightUnit)?.let { storageKg ->
                                                            onUpdateSessionSetDraft(setRow.id, storageKg, repsLocal)
                                                        }
                                                    }
                                                )
                                            }
                                            ElectricStepper(
                                                valueLabel = "$curReps reps",
                                                canDecrement = curReps > 1,
                                                decrementDescription = "Decrease reps",
                                                incrementDescription = "Increase reps",
                                                buttonSize = 28.dp,
                                                modifier = Modifier.weight(1f),
                                                onDecrement = {
                                                    val next = (curReps - 1).coerceAtLeast(1).toString()
                                                    repsLocal = next
                                                    val storageKg = toStorageKgString(kgLocal, state.weightUnit) ?: setRow.draftKgText
                                                    onUpdateSessionSetDraft(setRow.id, storageKg, next)
                                                },
                                                onIncrement = {
                                                    val next = (curReps + 1).toString()
                                                    repsLocal = next
                                                    val storageKg = toStorageKgString(kgLocal, state.weightUnit) ?: setRow.draftKgText
                                                    onUpdateSessionSetDraft(setRow.id, storageKg, next)
                                                }
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            AstraActionTag(
                                                label = "Pad",
                                                isActive = false,
                                                onClick = {
                                                    val targetIsKg = !sessEx.isBodyweight && kgFocused
                                                    keypadApplyTarget = { entered ->
                                                        if (targetIsKg) {
                                                            kgLocal = entered
                                                            toStorageKgString(entered, state.weightUnit)?.let { storageKg ->
                                                                onUpdateSessionSetDraft(setRow.id, storageKg, repsLocal)
                                                            }
                                                        } else {
                                                            repsLocal = entered
                                                            val storageKg = toStorageKgString(kgLocal, state.weightUnit) ?: setRow.draftKgText
                                                            onUpdateSessionSetDraft(setRow.id, storageKg, entered)
                                                        }
                                                    }
                                                    keypadTarget = Triple(
                                                        setRow.id,
                                                        targetIsKg,
                                                        if (targetIsKg) kgLocal else repsLocal
                                                    )
                                                }
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(
                                    visible = linkedActual?.isPersonalRecord == true,
                                    enter = fadeIn() + expandVertically()
                                ) {
                                    val detailSuffix = linkedActual?.prDetail?.takeIf { it.isNotBlank() }?.let { " · $it" }.orEmpty()
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = AstraTheme.colors.prAccent.copy(alpha = 0.14f),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, AstraTheme.colors.prAccent),
                                        modifier = Modifier
                                            .padding(start = 44.dp, top = 4.dp, bottom = 2.dp)
                                            .electricGlow(
                                                enabled = true,
                                                animated = false,
                                                color = AstraTheme.colors.prAccent,
                                                glowColor = AstraTheme.colors.prAccent,
                                                cornerRadius = 8.dp,
                                                blurRadius = 8.dp
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EmojiEvents,
                                                contentDescription = null,
                                                tint = AstraTheme.colors.prAccent,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "NEW PR!$detailSuffix",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = AstraTheme.colors.prAccent
                                            )
                                        }
                                    }
                                }
                            }

                            // + Add Set
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, AstraTheme.colors.divider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clickable { onAddSetToSessionExercise(sessEx.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "+ Add Set",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Actions
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PrimaryActionButton(
                        text = "Add Exercise",
                        onClick = { showExercisePicker = true },
                        leadingIcon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ElectricSlideToConfirm(
                        label = "Slide to Finish Workout",
                        onConfirmed = { onFinishWorkout("") }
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

    if (detailExercise != null) {
        val liveEx = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
        ExerciseDetailDialog(
            exercise = liveEx,
            hasActiveSession = true,
            onDownloadOffline = { onDownloadExerciseDemo(liveEx) },
            onAddToWorkout = {
                onAddExerciseToSession(liveEx)
                detailExercise = null
            },
            onDismiss = { detailExercise = null }
        )
    }

    if (selectedRecordSummary != null) {
        val liveRecEx = selectedRecordExercise?.let { ex ->
            state.exercises.firstOrNull { it.id == ex.id } ?: ex
        }
        ExerciseRecordsSheet(
            summary = selectedRecordSummary!!,
            onDismiss = {
                selectedRecordSummary = null
                selectedRecordExercise = null
            },
            exercise = liveRecEx,
            onDownloadOffline = liveRecEx?.let { ex -> { onDownloadExerciseDemo(ex) } },
            weightUnit = state.weightUnit
        )
    }

    if (keypadTarget != null) {
        val (_, isKgMode, initialBuffer) = keypadTarget!!
        var buffer by remember(keypadTarget) { mutableStateOf(initialBuffer) }
        ElectricDialog(
            onDismissRequest = {
                keypadTarget = null
                keypadApplyTarget = null
            },
            title = { Text(if (isKgMode) "Enter Weight (${state.weightUnit.label})" else "Enter Reps") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ElectricCodeInput(
                        code = buffer.padStart(1, '0'),
                        length = 4.coerceAtLeast(buffer.length.coerceAtMost(6))
                    )
                    ElectricKeypad(
                        allowDecimal = isKgMode,
                        submitLabel = "Apply",
                        onDigit = { ch ->
                            if (ch == '.' && (!isKgMode || buffer.contains('.'))) return@ElectricKeypad
                            if (buffer.length < 6) buffer += ch
                        },
                        onBackspace = {
                            if (buffer.isNotEmpty()) buffer = buffer.dropLast(1)
                        },
                        onSubmit = {
                            val clean = buffer.trim().trimEnd('.')
                            if (clean.isNotEmpty()) {
                                keypadApplyTarget?.invoke(clean)
                            }
                            keypadTarget = null
                            keypadApplyTarget = null
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = {
                    keypadTarget = null
                    keypadApplyTarget = null
                }) { Text("Close") }
            }
        )
    }

    if (restDialogExercise != null) {
        val ex = restDialogExercise!!
        val selectedRest = ex.restSeconds
        val timerActiveHere = state.restTimerRunning && state.restTimerExerciseId == ex.id

        ElectricDialog(
            onDismissRequest = { restDialogExercise = null },
            title = { Text("Rest Timer — ${ex.nameSnapshot}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (state.restTimerRunning) {
                        val rem = state.restTimerRemainingSec
                        ElectricStepper(
                            valueLabel = "Rest: ${formatRestLabel(rem)}",
                            canDecrement = rem >= 15,
                            decrementDescription = "Decrease rest 15s",
                            incrementDescription = "Increase rest 15s",
                            onDecrement = { onAdjustRestTimer(-15) },
                            onIncrement = { onAdjustRestTimer(15) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        TextButton(
                            onClick = { onStopRestTimer() },
                            modifier = Modifier.align(Alignment.End)
                        ) { Text("Skip Timer") }
                    }
                    Text(
                        text = "Auto-rest after completing a set:",
                        style = MaterialTheme.typography.labelLarge
                    )
                    AstraFilterTabs(
                        items = listOf<Int?>(null, 30, 60, 90, 120, 180).map { sec ->
                            AstraFilterTabItem(sec, sec?.let { formatRestLabel(it) } ?: "OFF")
                        },
                        selectedValue = selectedRest,
                        onSelect = { sec ->
                            onUpdateSessionExerciseRest(ex.id, sec)
                            restDialogExercise = ex.copy(restSeconds = sec)
                            if (sec == null && timerActiveHere) {
                                onStopRestTimer()
                            }
                        },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val activeDur = selectedRest
                if (activeDur != null && activeDur > 0) {
                    ElectricButton(
                        text = if (state.restTimerRunning) "Restart Timer" else "Start Now",
                        onClick = {
                            onStartRestTimer(activeDur, ex.id)
                            restDialogExercise = null
                        },
                        primaryAccent = true
                    )
                } else {
                    ElectricButton(
                        text = "Done",
                        onClick = { restDialogExercise = null },
                        primaryAccent = true
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { restDialogExercise = null }) { Text("Close") }
            }
        )
    }

    if (showFinishDialog) {
        var notes by remember { mutableStateOf("") }
        val totalPlanned = orderedGroups.sumOf { it.sets.size }
        val completedCount = state.activeSessionSets.size
        val uncheckedCount = (totalPlanned - completedCount).coerceAtLeast(0)
        ElectricDialog(
            onDismissRequest = { showFinishDialog = false },
            title = {
                Text(
                    if (uncheckedCount > 0) {
                        "Finish with $completedCount completed sets?"
                    } else {
                        "Finish Workout"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uncheckedCount > 0) {
                        Text(
                            text = "$uncheckedCount unchecked set rows will not be saved to history.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ElectricTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Session Notes (optional)") },
                        placeholder = { Text("Energy felt high, add +2.5kg next session") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Complete Session",
                    onClick = {
                        onFinishWorkout(notes)
                        showFinishDialog = false
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) { Text("Keep Going") }
            }
        )
    }

    if (showDiscardDialog) {
        ElectricDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard workout?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Hold below to permanently delete \"${activeSession.title}\" and any sets logged in this session.")
                    ElectricHoldButton(
                        label = "Hold to Discard Workout",
                        onConfirmed = {
                            showDiscardDialog = false
                            onDiscardWorkout()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showDiscardDialog = false }) { Text("Keep Going") }
            }
        )
    }
}

@Composable
private fun SetNumberPill(
    number: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(width = 38.dp, height = 34.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, AstraTheme.colors.divider)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun SetValueBox(
    value: String,
    placeholder: String,
    isDecimal: Boolean,
    onFocusChange: (Boolean) -> Unit,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, AstraTheme.colors.divider)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    text = placeholder,
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                        fontSize = 13.sp,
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
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { onFocusChange(it.isFocused) }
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
        mins > 0 -> "${mins}m"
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

private fun formatWeightDraftDisplay(draftKgText: String, weightUnit: WeightUnit): String {
    if (weightUnit == WeightUnit.KG || draftKgText.isBlank()) return draftKgText
    val kg = draftKgText.trim().toDoubleOrNull() ?: return draftKgText
    return UnitConverters.formatWeightNumber(kg, WeightUnit.LBS)
}

private fun toStorageKgString(displayText: String, weightUnit: WeightUnit): String? {
    if (weightUnit == WeightUnit.KG) return displayText
    val trimmed = displayText.trim()
    if (trimmed.isEmpty()) return ""
    val parsed = trimmed.toDoubleOrNull() ?: return null
    val kg = UnitConverters.toStorageKg(parsed, WeightUnit.LBS)
    return String.format(java.util.Locale.US, "%.2f", kg)
        .trimEnd('0')
        .trimEnd('.')
}

private fun formatPreviousSetHint(
    set: WorkoutSetEntity?,
    isBodyweight: Boolean,
    weightUnit: WeightUnit = WeightUnit.KG
): String {
    if (set == null) return "—"
    val weightStr = if (isBodyweight && set.weightKg <= 0.0) {
        "BW"
    } else {
        UnitConverters.formatWeight(set.weightKg, weightUnit)
    }
    return "$weightStr × ${set.reps}"
}
