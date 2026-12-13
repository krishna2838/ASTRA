package com.astra.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.ExerciseThumbnail
import com.astra.app.ui.components.MultiSelectExercisePicker
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDaySelector
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricReorderList
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.theme.AstraTheme
import kotlin.math.roundToInt

/**
 * Routine Editor matching W01 (empty routine creator with Cancel / Create Routine / Save,
 * title above divider, dumbbell empty state, full-width + Add exercise) and W04
 * (ordered exercise cards, Rest OFF/duration & Note chips, compact SET/KG/REPS columns,
 * fixed or range reps, per-exercise + Add Set).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoutineEditorScreen(
    state: AstraUiState,
    draft: RoutineEditorDraft,
    onDraftChange: (RoutineEditorDraft) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    onCreateCustomExercise: (
        name: String,
        muscleGroup: MuscleGroup,
        equipment: String,
        formCue: String,
        onCreated: (ExerciseEntity) -> Unit
    ) -> Unit,
    onDownloadExerciseDemo: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    var reorderMode by rememberSaveable { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseEntity?>(null) }
    var restEditorExClientId by remember { mutableStateOf<Long?>(null) }
    var clientIdCounter by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val catalogById = remember(state.exercises) { state.exercises.associateBy { it.id } }
    val recentIds = remember(state.allSets) {
        state.allSets.map { it.exerciseId }.filter { it > 0L }.distinct().take(15)
    }

    if (showPicker) {
        MultiSelectExercisePicker(
            exercises = state.exercises,
            multiSelect = true,
            recentExerciseIds = recentIds,
            onCancel = { showPicker = false },
            onConfirmSelection = { picked ->
                val additions = picked.map { ex ->
                    RoutineExerciseDraft(
                        clientId = clientIdCounter++,
                        exerciseId = ex.id,
                        nameSnapshot = ex.name,
                        muscleGroup = ex.muscleGroup,
                        equipmentSnapshot = ex.equipment,
                        gifUrl = ex.gifUrl,
                        localGifPath = ex.localGifPath,
                        restSeconds = 90,
                        note = "",
                        repMode = RepMode.FIXED,
                        sets = listOf(RoutineSetDraft(clientId = clientIdCounter++))
                    )
                }
                onDraftChange(draft.copy(exercises = draft.exercises + additions))
                showPicker = false
            },
            onCreateCustomExercise = onCreateCustomExercise,
            onShowDetail = { detailExercise = it },
            modifier = modifier
        )

        if (detailExercise != null) {
            val live = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
            ExerciseDetailDialog(
                exercise = live,
                hasActiveSession = false,
                onDownloadOffline = { onDownloadExerciseDemo(live) },
                onAddToWorkout = {},
                onDismiss = { detailExercise = null }
            )
        }
        return
    }

    val allSetsValid = draft.exercises.isNotEmpty() &&
        draft.exercises.all { ex -> ex.sets.isNotEmpty() && ex.sets.all { it.isValid } }
    val canSave = draft.title.trim().isNotEmpty() && allSetsValid

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // W01 / W04 Header: Cancel | Create Routine / Edit Routine | Save
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onCancel,
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("Cancel")
            }
            Text(
                text = if (draft.editingPlanId == null) "Create Routine" else "Edit Routine",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Button(
                onClick = onSave,
                enabled = canSave,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                modifier = Modifier.defaultMinSize(minHeight = 40.dp)
            ) {
                Text("Save", fontWeight = FontWeight.SemiBold)
            }
        }

        // Title Input above divider (W01)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            if (draft.title.isEmpty()) {
                Text(
                    text = "Routine title",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            BasicTextField(
                value = draft.title,
                onValueChange = { onDraftChange(draft.copy(title = it)) },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }

        HorizontalDivider(color = AstraTheme.colors.divider, thickness = 1.dp)

        // Schedule Days Selector + Exercise Reorder Toggle
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Schedule Days",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (draft.exercises.size > 1) {
                    ElectricChip(
                        label = if (reorderMode) "Done Reordering" else "Reorder (${draft.exercises.size})",
                        selected = reorderMode,
                        onClick = { reorderMode = !reorderMode }
                    )
                }
            }
            ElectricDaySelector(
                selectedDays = draft.scheduleDays,
                onToggleDay = { day ->
                    val next = if (day in draft.scheduleDays) {
                        draft.scheduleDays - day
                    } else {
                        draft.scheduleDays + day
                    }
                    onDraftChange(draft.copy(scheduleDays = next))
                }
            )
        }

        HorizontalDivider(color = AstraTheme.colors.divider, thickness = 1.dp)

        if (draft.exercises.isEmpty()) {
            // W01 Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Get started by adding an exercise to your routine.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    PrimaryActionButton(
                        text = "Add exercise",
                        onClick = { showPicker = true },
                        leadingIcon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else if (reorderMode) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Drag or step exercises to reorder your routine",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ElectricReorderList(
                    items = draft.exercises,
                    key = { "reorder_${it.clientId}" },
                    onMove = { fromIdx, toIdx ->
                        if (fromIdx in draft.exercises.indices && toIdx in draft.exercises.indices && fromIdx != toIdx) {
                            val list = draft.exercises.toMutableList()
                            val moved = list.removeAt(fromIdx)
                            list.add(toIdx, moved)
                            onDraftChange(draft.copy(exercises = list))
                        }
                    }
                ) { idx, exDraft ->
                    Column {
                        Text(
                            text = "${idx + 1}. ${exDraft.nameSnapshot}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${exDraft.sets.size} sets · ${exDraft.muscleGroup.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(
                    items = draft.exercises,
                    key = { _, item -> "routine_ex_${item.clientId}" }
                ) { exIndex, exDraft ->
                    val linkedCatalog = exDraft.exerciseId?.let { catalogById[it] }
                    val thumbEntity = linkedCatalog ?: ExerciseEntity(
                        id = 0,
                        name = exDraft.nameSnapshot,
                        muscleGroup = exDraft.muscleGroup,
                        equipment = exDraft.equipmentSnapshot,
                        formCue = "",
                        gifUrl = exDraft.gifUrl,
                        localGifPath = exDraft.localGifPath
                    )
                    var menuOpen by remember { mutableStateOf(false) }
                    var noteOpen by remember(exDraft.clientId) { mutableStateOf(exDraft.note.isNotBlank()) }

                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        contentPadding = 14.dp
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Exercise Header with Thumbnail + Title + Menu
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseThumbnail(exercise = thumbEntity, sizeDp = 40)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = exDraft.nameSnapshot,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(enabled = linkedCatalog != null) {
                                            detailExercise = linkedCatalog
                                        }
                                )
                                Box {
                                    IconButton(
                                        onClick = { menuOpen = true },
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.MoreVert,
                                            contentDescription = "Exercise actions",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuOpen,
                                        onDismissRequest = { menuOpen = false }
                                    ) {
                                        if (exIndex > 0) {
                                            DropdownMenuItem(
                                                text = { Text("Move Up") },
                                                onClick = {
                                                    menuOpen = false
                                                    val list = draft.exercises.toMutableList()
                                                    val moved = list.removeAt(exIndex)
                                                    list.add(exIndex - 1, moved)
                                                    onDraftChange(draft.copy(exercises = list))
                                                }
                                            )
                                        }
                                        if (exIndex < draft.exercises.lastIndex) {
                                            DropdownMenuItem(
                                                text = { Text("Move Down") },
                                                onClick = {
                                                    menuOpen = false
                                                    val list = draft.exercises.toMutableList()
                                                    val moved = list.removeAt(exIndex)
                                                    list.add(exIndex + 1, moved)
                                                    onDraftChange(draft.copy(exercises = list))
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("Remove Exercise") },
                                            onClick = {
                                                menuOpen = false
                                                val list = draft.exercises.toMutableList()
                                                list.removeAt(exIndex)
                                                onDraftChange(draft.copy(exercises = list))
                                            }
                                        )
                                    }
                                }
                            }

                            // Rest & Note Chips
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val restText = exDraft.restSeconds?.let { "Rest: ${formatRoutineRest(it)}" } ?: "Rest: OFF"
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, AstraTheme.colors.divider),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clickable { restEditorExClientId = exDraft.clientId }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Timer,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = restText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        1.dp,
                                        if (noteOpen || exDraft.note.isNotBlank()) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                                        } else {
                                            AstraTheme.colors.divider
                                        }
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 36.dp)
                                        .clickable { noteOpen = !noteOpen }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Note",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            if (noteOpen) {
                                ElectricTextField(
                                    value = exDraft.note,
                                    onValueChange = { updated ->
                                        val list = draft.exercises.toMutableList()
                                        list[exIndex] = exDraft.copy(note = updated)
                                        onDraftChange(draft.copy(exercises = list))
                                    },
                                    placeholder = { Text("Exercise note (e.g., Controlled descent)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // SET | KG | REPS v Header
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
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "KG",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                var repModeMenu by remember { mutableStateOf(false) }
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    Row(
                                        modifier = Modifier
                                            .clickable { repModeMenu = true }
                                            .padding(horizontal = 4.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (exDraft.repMode == RepMode.FIXED) "REPS" else "REP RANGE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = "Select rep mode",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = repModeMenu,
                                        onDismissRequest = { repModeMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Fixed Reps") },
                                            onClick = {
                                                repModeMenu = false
                                                val list = draft.exercises.toMutableList()
                                                val normalizedSets = exDraft.sets.map { s ->
                                                    s.copy(repsMax = s.repsMin)
                                                }
                                                list[exIndex] = exDraft.copy(
                                                    repMode = RepMode.FIXED,
                                                    sets = normalizedSets
                                                )
                                                onDraftChange(draft.copy(exercises = list))
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Rep Range") },
                                            onClick = {
                                                repModeMenu = false
                                                val list = draft.exercises.toMutableList()
                                                list[exIndex] = exDraft.copy(repMode = RepMode.RANGE)
                                                onDraftChange(draft.copy(exercises = list))
                                            }
                                        )
                                    }
                                }
                                if (exDraft.sets.size > 1) {
                                    Spacer(Modifier.width(36.dp))
                                }
                            }

                            // Set target rows
                            exDraft.sets.forEachIndexed { setIdx, setDraft ->
                                var kgText by remember(setDraft.clientId) {
                                    mutableStateOf(
                                        setDraft.kg?.let { k ->
                                            if (k % 1.0 == 0.0) k.roundToInt().toString() else k.toString()
                                        } ?: ""
                                    )
                                }
                                var repsMinText by remember(setDraft.clientId) {
                                    mutableStateOf(setDraft.repsMin?.toString() ?: "")
                                }
                                var repsMaxText by remember(setDraft.clientId) {
                                    mutableStateOf(setDraft.repsMax?.toString() ?: "")
                                }

                                fun updateSet(newSet: RoutineSetDraft) {
                                    val newSets = exDraft.sets.toMutableList()
                                    newSets[setIdx] = newSet
                                    val newExList = draft.exercises.toMutableList()
                                    newExList[exIndex] = exDraft.copy(sets = newSets)
                                    onDraftChange(draft.copy(exercises = newExList))
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(width = 38.dp, height = 36.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        border = BorderStroke(1.dp, AstraTheme.colors.divider)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${setIdx + 1}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    RoutineTargetBox(
                                        value = kgText,
                                        placeholder = "—",
                                        isDecimal = true,
                                        isError = kgText.isNotEmpty() && kgText.toDoubleOrNull() == null,
                                        onValueChange = { raw ->
                                            kgText = raw
                                            val parsed = if (raw.isBlank()) null else raw.toDoubleOrNull()
                                            updateSet(setDraft.copy(kg = parsed))
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    if (exDraft.repMode == RepMode.FIXED) {
                                        RoutineTargetBox(
                                            value = repsMinText,
                                            placeholder = "—",
                                            isDecimal = false,
                                            isError = repsMinText.isNotEmpty() && (repsMinText.toIntOrNull() ?: 0) <= 0,
                                            onValueChange = { raw ->
                                                repsMinText = raw
                                                val parsed = if (raw.isBlank()) null else raw.toIntOrNull()
                                                updateSet(setDraft.copy(repsMin = parsed, repsMax = parsed))
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        val invalidRange = (setDraft.repsMin != null && setDraft.repsMax != null && setDraft.repsMax < setDraft.repsMin)
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RoutineTargetBox(
                                                value = repsMinText,
                                                placeholder = "Min",
                                                isDecimal = false,
                                                isError = invalidRange,
                                                onValueChange = { raw ->
                                                    repsMinText = raw
                                                    updateSet(
                                                        setDraft.copy(
                                                            repsMin = if (raw.isBlank()) null else raw.toIntOrNull()
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text("–", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            RoutineTargetBox(
                                                value = repsMaxText,
                                                placeholder = "Max",
                                                isDecimal = false,
                                                isError = invalidRange,
                                                onValueChange = { raw ->
                                                    repsMaxText = raw
                                                    updateSet(
                                                        setDraft.copy(
                                                            repsMax = if (raw.isBlank()) null else raw.toIntOrNull()
                                                        )
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    if (exDraft.sets.size > 1) {
                                        IconButton(
                                            onClick = {
                                                val newSets = exDraft.sets.toMutableList()
                                                newSets.removeAt(setIdx)
                                                val newExList = draft.exercises.toMutableList()
                                                newExList[exIndex] = exDraft.copy(sets = newSets)
                                                onDraftChange(draft.copy(exercises = newExList))
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.DeleteOutline,
                                                contentDescription = "Remove set",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // + Add Set
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, AstraTheme.colors.divider),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clickable {
                                        val last = exDraft.sets.lastOrNull()
                                        val newSet = RoutineSetDraft(
                                            clientId = clientIdCounter++,
                                            kg = last?.kg,
                                            repsMin = last?.repsMin,
                                            repsMax = last?.repsMax
                                        )
                                        val newExList = draft.exercises.toMutableList()
                                        newExList[exIndex] = exDraft.copy(sets = exDraft.sets + newSet)
                                        onDraftChange(draft.copy(exercises = newExList))
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "+ Add Set",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Final full-width Add exercise CTA (W04)
                item {
                    PrimaryActionButton(
                        text = "Add exercise",
                        onClick = { showPicker = true },
                        leadingIcon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (restEditorExClientId != null) {
        val targetIndex = draft.exercises.indexOfFirst { it.clientId == restEditorExClientId }
        if (targetIndex in draft.exercises.indices) {
            val exDraft = draft.exercises[targetIndex]
            ElectricDialog(
                onDismissRequest = { restEditorExClientId = null },
                title = { Text("Rest Timer — ${exDraft.nameSnapshot}") },
                text = {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf<Int?>(null, 30, 60, 90, 120, 180).forEach { sec ->
                            val label = sec?.let { formatRoutineRest(it) } ?: "OFF"
                            ElectricChip(
                                label = label,
                                selected = exDraft.restSeconds == sec,
                                onClick = {
                                    val newList = draft.exercises.toMutableList()
                                    newList[targetIndex] = exDraft.copy(restSeconds = sec)
                                    onDraftChange(draft.copy(exercises = newList))
                                    restEditorExClientId = null
                                }
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { restEditorExClientId = null }) { Text("Close") }
                }
            )
        }
    }

    if (detailExercise != null) {
        val live = state.exercises.firstOrNull { it.id == detailExercise!!.id } ?: detailExercise!!
        ExerciseDetailDialog(
            exercise = live,
            hasActiveSession = false,
            onDownloadOffline = { onDownloadExerciseDemo(live) },
            onAddToWorkout = {},
            onDismiss = { detailExercise = null }
        )
    }
}

@Composable
private fun RoutineTargetBox(
    value: String,
    placeholder: String,
    isDecimal: Boolean,
    isError: Boolean,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(38.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            1.dp,
            if (isError) MaterialTheme.colorScheme.error else AstraTheme.colors.divider
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = TextStyle(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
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
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun formatRoutineRest(seconds: Int): String {
    val mins = seconds / 60
    val rem = seconds % 60
    return when {
        mins > 0 && rem > 0 -> "${mins}m ${rem}s"
        mins > 0 -> "${mins}m"
        else -> "${rem}s"
    }
}
