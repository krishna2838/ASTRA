package com.astra.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
import com.astra.app.data.local.entity.WorkoutPlanEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraMediaHelper
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.theme.AstraPrimary
import com.astra.app.ui.theme.AstraPrimaryContainerDark
import kotlinx.coroutines.delay
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutsScreen(
    state: AstraUiState,
    onStartWorkout: (String, WorkoutPlanEntity?) -> Unit,
    onExpandActiveWorkout: () -> Unit,
    onSaveWorkoutPlan: (name: String, subtitle: String, exerciseNames: List<String>, isHomeFriendly: Boolean) -> Unit,
    onDeleteWorkoutPlan: (WorkoutPlanEntity) -> Unit,
    onDeleteSession: (WorkoutSessionEntity) -> Unit,
    onDownloadExerciseDemo: (ExerciseEntity) -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val activeSession = state.activeSession
    var showExercisePicker by remember { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var customTitleDialog by remember { mutableStateOf(false) }
    var showCreateRoutineSheet by remember { mutableStateOf(false) }
    var planToDelete by remember { mutableStateOf<WorkoutPlanEntity?>(null) }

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
                ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
            }
        }

        // In-Progress Session Resume Card (when minimized)
        if (activeSession != null) {
            item {
                val vol = state.activeSessionSets.sumOf { it.weightKg * it.reps }.roundToInt()
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AstraPrimaryContainerDark,
                    borderColor = AstraPrimary.copy(alpha = 0.45f),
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
                                color = AstraPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = activeSession.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${state.activeSessionSets.size} sets logged · $vol kg volume",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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

        // Quick Start Hub Row: Exercise Library + Empty Session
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
                onActionClick = { showCreateRoutineSheet = true }
            )
        }

        if (state.workoutPlans.isEmpty()) {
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
                        text = "Tap \"+ New Routine\" above to build your own split.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.workoutPlans, key = { "plan_${it.id}" }) { plan ->
                val previewLine = remember(plan.exerciseNamesCsv) {
                    plan.exerciseNamesCsv
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .joinToString(" · ")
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

                        if (previewLine.isNotBlank()) {
                            Text(
                                text = previewLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        PrimaryActionButton(
                            text = "Start Routine",
                            onClick = { onStartWorkout(plan.name, plan) },
                            leadingIcon = Icons.Default.PlayArrow,
                            modifier = Modifier.fillMaxWidth()
                        )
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

    // Exercise Library Sheet
    if (showExercisePicker) {
        ExercisePickerSheet(
            exercises = state.exercises,
            onSelectExercise = { ex -> detailExercise = ex },
            onShowDetail = { ex -> detailExercise = ex },
            onDismiss = { showExercisePicker = false }
        )
    }

    // Create Custom Routine Bottom Sheet
    if (showCreateRoutineSheet) {
        CreateRoutineSheet(
            exercises = state.exercises,
            onSave = { name, subtitle, exerciseNames, homeFriendly ->
                onSaveWorkoutPlan(name, subtitle, exerciseNames, homeFriendly)
                showCreateRoutineSheet = false
            },
            onDismiss = { showCreateRoutineSheet = false }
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun CreateRoutineSheet(
    exercises: List<ExerciseEntity>,
    onSave: (name: String, subtitle: String, exerciseNames: List<String>, homeFriendly: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var routineName by remember { mutableStateOf("") }
    var routineNote by remember { mutableStateOf("") }
    var isHomeFriendly by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    val selectedNames = remember { mutableStateListOf<String>() }

    val filtered = remember(exercises, search) {
        exercises.filter { ex ->
            search.isBlank() ||
                ex.name.contains(search, ignoreCase = true) ||
                ex.muscleGroup.label.contains(search, ignoreCase = true) ||
                ex.equipment.contains(search, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Create Custom Routine", style = MaterialTheme.typography.titleLarge)

            OutlinedTextField(
                value = routineName,
                onValueChange = { routineName = it },
                label = { Text("Routine Name") },
                placeholder = { Text("e.g., Upper Body Hypertrophy") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = routineNote,
                onValueChange = { routineNote = it },
                label = { Text("Subtitle (optional)") },
                placeholder = { Text("e.g., 4x/week · Heavy compound focus") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = isHomeFriendly,
                    onClick = { isHomeFriendly = !isHomeFriendly },
                    label = { Text("Home / No Equipment") }
                )
                Text(
                    text = "${selectedNames.size} selected",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (selectedNames.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedNames.forEach { name ->
                        FilterChip(
                            selected = true,
                            onClick = { selectedNames.remove(name) },
                            label = { Text("$name ×") }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter exercises to add...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered.take(120), key = { "routine_pick_${it.id}" }) { ex ->
                    val picked = selectedNames.contains(ex.name)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (picked) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (picked) {
                                    selectedNames.remove(ex.name)
                                } else {
                                    selectedNames.add(ex.name)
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
                                Text(
                                    text = "${ex.muscleGroup.label} · ${ex.equipment}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (picked) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            PrimaryActionButton(
                text = "Save Routine",
                enabled = routineName.isNotBlank() && selectedNames.isNotEmpty(),
                onClick = {
                    val subtitle = routineNote.trim().ifEmpty {
                        "${selectedNames.size} exercises"
                    }
                    onSave(routineName, subtitle, selectedNames.toList(), isHomeFriendly)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExercisePickerSheet(
    exercises: List<ExerciseEntity>,
    onSelectExercise: (ExerciseEntity) -> Unit,
    onShowDetail: (ExerciseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedGroup by remember { mutableStateOf<MuscleGroup?>(null) }
    var selectedEquipment by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    val equipmentOptions = remember {
        listOf("Bodyweight", "Barbell", "Dumbbells", "Cable Machine", "Machine", "Kettlebell")
    }

    val filtered = remember(exercises, selectedGroup, selectedEquipment, search) {
        exercises.filter { ex ->
            (selectedGroup == null || ex.muscleGroup == selectedGroup) &&
                (selectedEquipment == null || ex.equipment.equals(selectedEquipment, ignoreCase = true)) &&
                (search.isBlank() || ex.name.contains(search, ignoreCase = true) || ex.equipment.contains(search, ignoreCase = true))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                items(filtered, key = { "picker_${it.id}" }) { ex ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectExercise(ex) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ex.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                val offlineBadge = if (ex.localGifPath.isNotBlank()) " · Offline Demo" else ""
                                Text(
                                    text = "${ex.muscleGroup.label} · ${ex.equipment}$offlineBadge",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onShowDetail(ex) }) {
                                Icon(Icons.Default.Info, contentDescription = "View demo & instructions")
                            }
                        }
                    }
                }
            }
        }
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
