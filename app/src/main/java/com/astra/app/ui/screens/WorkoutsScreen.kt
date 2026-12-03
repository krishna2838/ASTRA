package com.astra.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.RoutineWithExercises
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.repository.WorkoutReplaceMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraMediaHelper
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.MultiSelectExercisePicker
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.SectionHeader
import kotlinx.coroutines.delay
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutsScreen(
    state: AstraUiState,
    onStartWorkout: (String, WorkoutPlanEntity?) -> Unit,
    onResolveStartConflict: (WorkoutReplaceMode) -> Unit,
    onDismissStartConflict: () -> Unit,
    onExpandActiveWorkout: () -> Unit,
    onOpenNewRoutineEditor: () -> Unit,
    onOpenEditRoutineEditor: (RoutineWithExercises) -> Unit,
    onDeleteWorkoutPlan: (WorkoutPlanEntity) -> Unit,
    onRepairUnlinkedExercise: (Long, ExerciseEntity) -> Unit,
    onCreateCustomExercise: (
        name: String,
        muscleGroup: MuscleGroup,
        equipment: String,
        formCue: String,
        onCreated: (ExerciseEntity) -> Unit
    ) -> Unit,
    onDeleteSession: (WorkoutSessionEntity) -> Unit,
    onDownloadExerciseDemo: (ExerciseEntity) -> Unit,
    onOpenWorkoutMusic: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val activeSession = state.activeSession
    var showExercisePicker by remember { mutableStateOf(false) }
    var repairRoutineExerciseId by remember { mutableStateOf<Long?>(null) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var customTitleDialog by remember { mutableStateOf(false) }
    var planToDelete by remember { mutableStateOf<WorkoutPlanEntity?>(null) }

    val recentIds = remember(state.allSets) {
        state.allSets.map { it.exerciseId }.filter { it > 0L }.distinct().take(15)
    }

    if (showExercisePicker || repairRoutineExerciseId != null) {
        MultiSelectExercisePicker(
            exercises = state.exercises,
            multiSelect = false,
            recentExerciseIds = recentIds,
            onCancel = {
                showExercisePicker = false
                repairRoutineExerciseId = null
            },
            onConfirmSelection = { picked ->
                val chosen = picked.firstOrNull()
                if (chosen != null) {
                    val repairId = repairRoutineExerciseId
                    if (repairId != null) {
                        onRepairUnlinkedExercise(repairId, chosen)
                        repairRoutineExerciseId = null
                    } else {
                        detailExercise = chosen
                    }
                }
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onShowDetail = { detailExercise = it },
            modifier = modifier
        )

        if (detailExercise != null) {
            val liveExercise = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
            ExerciseDetailDialog(
                exercise = liveExercise,
                hasActiveSession = false,
                onDownloadOffline = { onDownloadExerciseDemo(liveExercise) },
                onAddToWorkout = {},
                onDismiss = { detailExercise = null }
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header with Profile Avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Workouts", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        text = "${state.exercises.size} exercises offline · Routines & history",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onOpenWorkoutMusic,
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Music", maxLines = 1)
                    }
                    ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
                }
            }
        }

        // In-Progress Session Resume Card (when minimized)
        if (activeSession != null) {
            item {
                val vol = state.activeSessionSets.sumOf { it.weightKg * it.reps }.roundToInt()
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp,
                    onClick = onExpandActiveWorkout
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WORKOUT IN PROGRESS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = activeSession.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${state.activeSessionSets.size} sets logged · $vol kg volume",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        PrimaryActionButton(
                            text = "Resume",
                            onClick = onExpandActiveWorkout
                        )
                    }
                }
            }
        }

        // Quick Start Hub Row: Library + Empty Session
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showExercisePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                ) {
                    Text("Library (${state.exercises.size})", maxLines = 1)
                }
                PrimaryActionButton(
                    text = "Empty Session",
                    enabled = !state.workoutStarting,
                    onClick = { customTitleDialog = true },
                    leadingIcon = Icons.Default.Add,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // My Routines Section Header
        item {
            SectionHeader(
                title = "My Routines",
                actionLabel = "+ New Routine",
                onActionClick = onOpenNewRoutineEditor
            )
        }

        if (state.routinesWithExercises.isEmpty()) {
            item {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp
                ) {
                    Text("No saved routines yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Tap \"+ New Routine\" above to build an ordered routine with sets and reps.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.routinesWithExercises, key = { "plan_${it.plan.id}" }) { routine ->
                val plan = routine.plan
                val orderedExercises = remember(routine.exercises) {
                    routine.exercises.sortedBy { it.exercise.position }
                }
                val unlinkedList = remember(orderedExercises) {
                    orderedExercises.map { it.exercise }.filter { it.exerciseId == null }
                }
                val previewLine = remember(orderedExercises, plan.exerciseNamesCsv) {
                    if (orderedExercises.isNotEmpty()) {
                        orderedExercises.joinToString(" · ") { ex ->
                            val setCount = ex.sets.size
                            if (setCount > 0) "${ex.exercise.nameSnapshot} ($setCount)" else ex.exercise.nameSnapshot
                        }
                    } else {
                        plan.exerciseNamesCsv
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .joinToString(" · ")
                    }
                }

                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (plan.isHomeFriendly) {
                                        PillChip(text = "Home")
                                    }
                                }
                                if (plan.subtitle.isNotBlank()) {
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = plan.subtitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row {
                                IconButton(
                                    onClick = { onOpenEditRoutineEditor(routine) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit routine",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { planToDelete = plan },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete routine",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (previewLine.isNotBlank()) {
                            Text(
                                text = previewLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Repair chip for unmatched/ambiguous legacy exercise names
                        unlinkedList.firstOrNull()?.let { unlinked ->
                            PillChip(
                                text = "Repair: ${unlinked.nameSnapshot}",
                                leadingIcon = Icons.Default.Build,
                                leadingTint = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.error,
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                onClick = { repairRoutineExerciseId = unlinked.id }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PrimaryActionButton(
                                text = "Start Routine",
                                enabled = !state.workoutStarting,
                                onClick = { onStartWorkout(plan.name, plan) },
                                leadingIcon = Icons.Default.PlayArrow,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = onOpenWorkoutMusic,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Music", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Recent Workout History
        val completed = state.workoutSessions.filter { it.completedAt != null }
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(title = "Recent Sessions (${completed.size})")
        }

        if (completed.isEmpty()) {
            item {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp
                ) {
                    Text("No completed workouts yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pick a routine above or start an Empty Session to track sets and PRs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(completed.take(15), key = { "session_${it.id}" }) { session ->
                val sets = state.allSets.filter { it.sessionId == session.id }
                val prCount = sets.count { it.isPersonalRecord }
                val vol = sets.sumOf { it.weightKg * it.reps }.roundToInt()
                val dateStr = LocalDate.ofEpochDay(session.dateEpochDay)
                    .format(DateTimeFormatter.ofPattern("EEE, d MMM"))

                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = 14.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                text = "$dateStr · ${sets.size} sets · $vol kg volume" +
                                    if (prCount > 0) " · $prCount PR" else "",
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
                    customTitleDialog = false
                    onStartWorkout(title, null)
                }) { Text("Start") }
            },
            dismissButton = {
                TextButton(onClick = { customTitleDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Conflict guard when an active workout is already running (ROUTINE-3)
    val conflict = state.pendingWorkoutConflict
    if (conflict != null) {
        AlertDialog(
            onDismissRequest = onDismissStartConflict,
            title = { Text("Workout already in progress") },
            text = {
                Text(
                    "\"${conflict.activeSessionTitle}\" is currently active. Resume it or choose how to replace it before starting \"${conflict.newTitle}\"."
                )
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = { onResolveStartConflict(WorkoutReplaceMode.NONE) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Resume Current") }
                    OutlinedButton(
                        onClick = { onResolveStartConflict(WorkoutReplaceMode.FINISH_EXISTING) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Finish Current & Start New") }
                    TextButton(
                        onClick = { onResolveStartConflict(WorkoutReplaceMode.DISCARD_EXISTING) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Discard Current & Start New", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(
                        onClick = onDismissStartConflict,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Cancel") }
                }
            }
        )
    }

    if (planToDelete != null) {
        val target = planToDelete!!
        AlertDialog(
            onDismissRequest = { planToDelete = null },
            title = { Text("Delete routine?") },
            text = { Text("Remove \"${target.name}\" from My Routines?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWorkoutPlan(target)
                        planToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { planToDelete = null }) { Text("Cancel") }
            }
        )
    }

    if (detailExercise != null) {
        val liveExercise = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
        ExerciseDetailDialog(
            exercise = liveExercise,
            hasActiveSession = false,
            onDownloadOffline = { onDownloadExerciseDemo(liveExercise) },
            onAddToWorkout = {},
            onDismiss = { detailExercise = null }
        )
    }
}

@Composable
internal fun ExerciseDetailDialog(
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
                    text = "${exercise.muscleGroup.label} · ${exercise.equipment}",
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
                Button(onClick = onAddToWorkout) { Text("Add to Workout") }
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
