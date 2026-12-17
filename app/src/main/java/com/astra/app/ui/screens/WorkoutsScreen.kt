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
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.RoutineWithExercises
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.WorkoutHistoryCalculator
import com.astra.app.data.model.formatScheduleDaysSummary
import com.astra.app.data.model.parseScheduleDaysCsv
import com.astra.app.data.repository.WorkoutReplaceMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraAiLogoButton
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.ExerciseDemoPlayer
import com.astra.app.ui.components.ExerciseRecordsSheet
import com.astra.app.ui.components.MultiSelectExercisePicker
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.components.workoutHistoryFeedItems
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.electric.electricPress
import com.astra.app.ui.theme.LocalBottomDockClearance
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

enum class WorkoutsSubTab(val label: String) {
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
    onRetryPhotoUpload: (Long) -> Unit = {},
    onRetryPendingPhotoUploads: () -> Unit = {},
    onDownloadMissingWorkoutPhotos: () -> Unit = {},
    requestedSubTab: WorkoutsSubTab? = null,
    onConsumeRequestedSubTab: () -> Unit = {},
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val activeSession = state.activeSession
    var selectedTab by rememberSaveable { mutableStateOf(WorkoutsSubTab.ROUTINES) }
    LaunchedEffect(requestedSubTab) {
        if (requestedSubTab != null) {
            selectedTab = requestedSubTab
            onConsumeRequestedSubTab()
        }
    }
    var showExercisePicker by remember { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var planToDelete by remember { mutableStateOf<WorkoutPlanEntity?>(null) }
    var selectedRecordSummary by remember { mutableStateOf<ExerciseRecordSummary?>(null) }

    LaunchedEffect(state.activeUserId, selectedTab) {
        onRetryPendingPhotoUploads()
        if (selectedTab == WorkoutsSubTab.HISTORY) {
            onDownloadMissingWorkoutPhotos()
        }
    }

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

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Clean Workouts header with full "Workouts" title and icon-only controls on right
        item {
            ElectricTopBar(
                title = "Workouts",
                actions = {
                    AstraAiLogoButton(onClick = onOpenAiCoach)
                    ElectricIconButton(
                        icon = Icons.Default.MusicNote,
                        contentDescription = "Workout music",
                        onClick = onOpenWorkoutMusic,
                        active = musicNotificationAccessGranted
                    )
                    ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
                }
            )
            if (!musicNotificationAccessGranted && state.miniPlayerEnabled && !state.musicPromptDismissed) {
                Spacer(Modifier.height(10.dp))
                ElectricStatusBadge(
                    label = "Connect Spotify / YT Music",
                    active = true,
                    onClick = onConnectMusicAccess,
                    onDismiss = onDismissMusicPrompt,
                    dismissDescription = "Dismiss music prompt"
                )
            }
        }

        // Two-Column Primary Hub: + Create Routine (Electric Primary) + Explore Library
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElectricButton(
                    text = "Create Routine",
                    icon = Icons.Default.Add,
                    primaryAccent = true,
                    animatedGlow = true,
                    onClick = onOpenNewRoutineEditor,
                    modifier = Modifier.weight(1f)
                )
                ElectricButton(
                    text = "Library (${state.exercises.size})",
                    icon = Icons.Default.Search,
                    primaryAccent = false,
                    onClick = { showExercisePicker = true },
                    modifier = Modifier.weight(1f)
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
                                        val scheduleLabel = remember(plan.scheduleDaysCsv) {
                                            formatScheduleDaysSummary(parseScheduleDaysCsv(plan.scheduleDaysCsv))
                                        }
                                        if (scheduleLabel.isNotBlank()) {
                                            ElectricStatusBadge(label = scheduleLabel, active = true)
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
                                    animatedGlow = state.routinesWithExercises.firstOrNull()?.plan?.id == plan.id,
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
                onSelectExerciseRecord = { selectedRecordSummary = it },
                onRetryPhotoUpload = onRetryPhotoUpload,
                weightUnit = state.weightUnit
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
            onDownloadOffline = matchedCatalog?.let { ex -> { onDownloadExerciseDemo(ex) } },
            weightUnit = state.weightUnit
        )
    }

    // Conflict guard when an active workout is already running (ROUTINE-3)
    val conflict = state.pendingWorkoutConflict
    if (conflict != null) {
        ElectricDialog(
            onDismissRequest = onDismissStartConflict,
            title = { Text("Workout already in progress") },
            text = {
                Text(
                    "\"${conflict.activeSessionTitle}\" is currently active. Resume it or choose how to replace it before starting \"${conflict.newTitle}\"."
                )
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricButton(
                        text = "Resume Current",
                        onClick = { onResolveStartConflict(WorkoutReplaceMode.NONE) },
                        modifier = Modifier.fillMaxWidth(),
                        primaryAccent = true
                    )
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
        ElectricDialog(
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
    val localPrimary = exercise.localGifPath.takeIf { it.isNotBlank() && File(it).exists() }
    val hasMedia = localPrimary != null || exercise.gifUrl.isNotBlank() || exercise.videoUrl.isNotBlank()

    ElectricDialog(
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

                if (hasMedia) {
                    ExerciseDemoPlayer(
                        exercise = exercise,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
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
                ElectricButton(text = "Add to Workout", onClick = onAddToWorkout, primaryAccent = true)
            } else {
                ElectricButton(text = "Close", onClick = onDismiss, primaryAccent = true)
            }
        },
        dismissButton = {
            if (hasActiveSession) {
                TextButton(onClick = onDismiss) { Text("Close") }
            }
        }
    )
}
