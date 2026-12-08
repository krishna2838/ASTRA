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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.WorkoutHistoryCalculator
import com.astra.app.data.repository.WorkoutReplaceMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AiCoachHeaderPill
import com.astra.app.ui.components.AstraMediaHelper
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.ExerciseRecordsSheet
import com.astra.app.ui.components.MultiSelectExercisePicker
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.SecondaryActionButton
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.components.workoutHistoryFeedItems
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.electricPress
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

private enum class WorkoutsSubTab(val label: String) {
    ROUTINES("Routines"),
    HISTORY("History & Records")
}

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
    musicNotificationAccessGranted: Boolean = true,
    onConnectMusicAccess: () -> Unit = {},
    onDismissMusicPrompt: () -> Unit = {},
    onOpenAiCoach: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val activeSession = state.activeSession
    var selectedTab by rememberSaveable { mutableStateOf(WorkoutsSubTab.ROUTINES) }
    var showExercisePicker by remember { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var planToDelete by remember { mutableStateOf<WorkoutPlanEntity?>(null) }
    var selectedRecordSummary by remember { mutableStateOf<ExerciseRecordSummary?>(null) }

    val recentIds = remember(state.allSets) {
        state.allSets.map { it.exerciseId }.filter { it > 0L }.distinct().take(15)
    }

    if (showExercisePicker) {
        MultiSelectExercisePicker(
            exercises = state.exercises,
            multiSelect = false,
            recentExerciseIds = recentIds,
            onCancel = { showExercisePicker = false },
            onConfirmSelection = { picked ->
                picked.firstOrNull()?.let { detailExercise = it }
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onShowDetail = { detailExercise = it },
            modifier = modifier
        )

        if (detailExercise != null) {
            val liveExercise = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
            val historySummary = WorkoutHistoryCalculator.buildExerciseRecords(
                exerciseId = liveExercise.id,
                exerciseName = liveExercise.name,
                allSets = state.allSets,
                sessions = state.workoutSessions
            ) ?: WorkoutHistoryCalculator.emptySummary(
                exerciseId = liveExercise.id,
                exerciseName = liveExercise.name,
                muscleGroup = liveExercise.muscleGroup
            )
            ExerciseRecordsSheet(
                summary = historySummary,
                onDismiss = { detailExercise = null },
                exercise = liveExercise,
                onDownloadOffline = { onDownloadExerciseDemo(liveExercise) }
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header with Coach Pill + Music + Profile Avatar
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AiCoachHeaderPill(onClick = onOpenAiCoach)
                    OutlinedButton(
                        onClick = onOpenWorkoutMusic,
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Workout music",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
                }
            }
            if (!musicNotificationAccessGranted && state.miniPlayerEnabled && !state.musicPromptDismissed) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = androidx.compose.foundation.BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onConnectMusicAccess)
                            .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Connect Spotify / YT Music",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        IconButton(
                            onClick = onDismissMusicPrompt,
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss music prompt",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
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

        // Two-Column Primary Hub: + Create Routine (Electric Primary) + Explore Library
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PrimaryActionButton(
                    text = "Create Routine",
                    leadingIcon = Icons.Default.Add,
                    onClick = onOpenNewRoutineEditor,
                    modifier = Modifier
                        .weight(1f)
                        .electricPress(cornerRadius = 12.dp)
                )
                SecondaryActionButton(
                    text = "Library (${state.exercises.size})",
                    leadingIcon = Icons.Default.Search,
                    onClick = { showExercisePicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .electricPress(cornerRadius = 12.dp)
                )
            }
        }

        // Segmented Selector: Routines | History & Records
        item {
            ElectricSegmentedControl(
                options = WorkoutsSubTab.entries,
                selectedOption = selectedTab,
                optionLabel = { it.label },
                onSelect = { selectedTab = it }
            )
        }

        if (selectedTab == WorkoutsSubTab.ROUTINES) {
            item {
                SectionHeader(title = "My Routines (${state.routinesWithExercises.size})")
            }

            if (state.routinesWithExercises.isEmpty()) {
                item {
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        contentPadding = 16.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("No saved routines yet", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Build an ordered routine with target sets, weights, and rep ranges to track Progressive Overload & PRs.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PrimaryActionButton(
                                text = "Create First Routine",
                                leadingIcon = Icons.Default.Add,
                                onClick = onOpenNewRoutineEditor
                            )
                        }
                    }
                }
            } else {
                items(state.routinesWithExercises, key = { "plan_${it.plan.id}" }) { routine ->
                    val plan = routine.plan
                    val orderedExercises = remember(routine.exercises) {
                        routine.exercises.sortedBy { it.exercise.position }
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
                        cornerRadius = 16.dp,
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
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.defaultMinSize(minHeight = 46.dp)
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
        } else {
            workoutHistoryFeedItems(
                sessions = state.workoutSessions,
                allSets = state.allSets,
                exercises = state.exercises,
                onDeleteSession = onDeleteSession,
                onSelectExerciseRecord = { selectedRecordSummary = it }
            )
        }
    }

    if (selectedRecordSummary != null) {
        val sum = selectedRecordSummary!!
        val matchedCatalog = state.exercises.firstOrNull {
            (sum.exerciseId > 0L && it.id == sum.exerciseId) ||
                it.name.equals(sum.exerciseName, ignoreCase = true)
        }
        ExerciseRecordsSheet(
            summary = sum,
            onDismiss = { selectedRecordSummary = null },
            exercise = matchedCatalog,
            onDownloadOffline = matchedCatalog?.let { ex -> { onDownloadExerciseDemo(ex) } }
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
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Hold below to permanently remove \"${target.name}\" from My Routines.")
                    ElectricHoldButton(
                        label = "Hold to Delete Routine",
                        onConfirmed = {
                            onDeleteWorkoutPlan(target)
                            planToDelete = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { planToDelete = null }) { Text("Cancel") }
            }
        )
    }

    if (detailExercise != null) {
        val liveExercise = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
        val historySummary = WorkoutHistoryCalculator.buildExerciseRecords(
            exerciseId = liveExercise.id,
            exerciseName = liveExercise.name,
            allSets = state.allSets,
            sessions = state.workoutSessions
        ) ?: WorkoutHistoryCalculator.emptySummary(
            exerciseId = liveExercise.id,
            exerciseName = liveExercise.name,
            muscleGroup = liveExercise.muscleGroup
        )
        ExerciseRecordsSheet(
            summary = historySummary,
            onDismiss = { detailExercise = null },
            exercise = liveExercise,
            onDownloadOffline = { onDownloadExerciseDemo(liveExercise) }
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
