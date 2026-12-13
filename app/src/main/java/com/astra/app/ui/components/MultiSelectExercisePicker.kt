package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricIndexList
import com.astra.app.ui.theme.AstraTheme
import java.io.File

/**
 * Full-screen Exercise Picker matching W02 (search, equipment/muscle filters, Create)
 * and W03 (multi-select checkmarks preserving selection order, Info button separated,
 * bottom-pinned "Add N exercises" CTA). Also supports single-select when multiSelect = false.
 */
@Composable
fun MultiSelectExercisePicker(
    exercises: List<ExerciseEntity>,
    multiSelect: Boolean,
    recentExerciseIds: List<Long> = emptyList(),
    onCancel: () -> Unit,
    onConfirmSelection: (List<ExerciseEntity>) -> Unit,
    onCreateCustomExercise: (
        name: String,
        muscleGroup: MuscleGroup,
        equipment: String,
        formCue: String,
        onCreated: (ExerciseEntity) -> Unit
    ) -> Unit,
    onShowDetail: (ExerciseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedEquipment by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedMuscleName by rememberSaveable { mutableStateOf<String?>(null) }
    var azIndexMode by rememberSaveable { mutableStateOf(false) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val selectedIds = remember { mutableStateListOf<Long>() }
    val selectedMuscle = selectedMuscleName?.let { name -> MuscleGroup.entries.firstOrNull { it.name == name } }

    val equipmentOptions = remember {
        listOf("Bodyweight", "Barbell", "Dumbbells", "Cable Machine", "Machine", "Kettlebell")
    }

    val deduplicated = remember(exercises, recentExerciseIds) {
        val recentRank = recentExerciseIds.withIndex().associate { (idx, id) -> id to idx }
        exercises
            .distinctBy { it.name.trim().lowercase() to it.equipment.trim().lowercase() }
            .sortedWith(
                compareBy<ExerciseEntity>(
                    { recentRank[it.id] ?: Int.MAX_VALUE },
                    { it.muscleGroup.ordinal },
                    { it.name }
                )
            )
    }

    val filtered = remember(deduplicated, search, selectedEquipment, selectedMuscle) {
        deduplicated.filter { ex ->
            (selectedMuscle == null || ex.muscleGroup == selectedMuscle) &&
                (selectedEquipment == null || ex.equipment.equals(selectedEquipment, ignoreCase = true)) &&
                (search.isBlank() ||
                    ex.name.contains(search, ignoreCase = true) ||
                    ex.equipment.contains(search, ignoreCase = true) ||
                    ex.muscleGroup.label.contains(search, ignoreCase = true))
        }
    }

    val byId = remember(exercises) { exercises.associateBy { it.id } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        // W02 / W03 Header: Cancel | Add Exercise | Create
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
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
                text = "Add Exercise",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(
                onClick = { showCreateDialog = true },
                modifier = Modifier.defaultMinSize(minHeight = 44.dp)
            ) {
                Text("Create")
            }
        }

        // Search input
        ElectricTextField(
            value = search,
            onValueChange = { search = it },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            placeholder = { Text("Search exercise") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(8.dp))

        // Equipment & Muscle filters
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ElectricChip(
                    label = "All Equipment",
                    selected = selectedEquipment == null,
                    onClick = { selectedEquipment = null }
                )
            }
            items(equipmentOptions) { eq ->
                ElectricChip(
                    label = eq,
                    selected = selectedEquipment == eq,
                    onClick = { selectedEquipment = if (selectedEquipment == eq) null else eq }
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                ElectricChip(
                    label = "All Muscles",
                    selected = selectedMuscle == null,
                    onClick = { selectedMuscleName = null }
                )
            }
            items(MuscleGroup.entries) { group ->
                ElectricChip(
                    label = group.label,
                    selected = selectedMuscle == group,
                    onClick = { selectedMuscleName = if (selectedMuscle == group) null else group.name }
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (recentExerciseIds.isNotEmpty() && search.isBlank() && selectedEquipment == null && selectedMuscle == null && !azIndexMode) {
                    "Recent Exercises"
                } else {
                    "Exercises (${filtered.size})"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            ElectricChip(
                label = "A–Z Index",
                selected = azIndexMode,
                onClick = { azIndexMode = !azIndexMode }
            )
        }

        if (azIndexMode) {
            val azSections = remember(filtered) {
                filtered
                    .sortedBy { it.name.uppercase() }
                    .groupBy { ex ->
                        val ch = ex.name.trim().firstOrNull()?.uppercaseChar() ?: '#'
                        if (ch in 'A'..'Z') ch else '#'
                    }
                    .entries
                    .sortedBy { it.key }
                    .map { it.key to it.value }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                ElectricIndexList(
                    sections = azSections,
                    key = { "az_ex_${it.id}" }
                ) { ex ->
                    val isSelected = selectedIds.contains(ex.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else Color.Transparent
                            )
                            .clickable {
                                if (!multiSelect) {
                                    onConfirmSelection(listOf(ex))
                                } else if (isSelected) {
                                    selectedIds.remove(ex.id)
                                } else {
                                    selectedIds.add(ex.id)
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExerciseThumbnail(exercise = ex, isSelected = isSelected)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ex.muscleGroup.label} · ${ex.equipment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onShowDetail(ex) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Info, contentDescription = "Exercise details", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            // Results List
            LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filtered, key = { "multi_ex_${it.id}" }) { ex ->
                val isSelected = selectedIds.contains(ex.id)
                val rowBg = if (isSelected) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                } else {
                    Color.Transparent
                }

                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .clickable {
                                if (!multiSelect) {
                                    onConfirmSelection(listOf(ex))
                                } else if (isSelected) {
                                    selectedIds.remove(ex.id)
                                } else {
                                    selectedIds.add(ex.id)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExerciseThumbnail(
                            exercise = ex,
                            isSelected = isSelected
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ex.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ex.muscleGroup.label} · ${ex.equipment}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onShowDetail(ex) },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Exercise details",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(
                        color = AstraTheme.colors.divider,
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(start = 76.dp)
                    )
                }
            }
        }
        }

        // Bottom pinned Add N exercises CTA (W03)
        if (multiSelect && selectedIds.isNotEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    val count = selectedIds.size
                    val label = if (count == 1) "Add 1 exercise" else "Add $count exercises"
                    PrimaryActionButton(
                        text = label,
                        onClick = {
                            val picked = selectedIds.mapNotNull { byId[it] }
                            onConfirmSelection(picked)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCustomExerciseDialog(
            onDismiss = { showCreateDialog = false },
            onSave = { name, group, equipment, cue ->
                onCreateCustomExercise(name, group, equipment, cue) { created ->
                    showCreateDialog = false
                    if (!multiSelect) {
                        onConfirmSelection(listOf(created))
                    } else if (!selectedIds.contains(created.id)) {
                        selectedIds.add(created.id)
                    }
                }
            }
        )
    }
}

@Composable
internal fun ExerciseThumbnail(
    exercise: ExerciseEntity?,
    isSelected: Boolean = false,
    sizeDp: Int = 48
) {
    val context = LocalContext.current
    val gifImageLoader = remember(context) { AstraMediaHelper.getGifImageLoader(context) }
    val localFile = exercise?.localGifPath?.takeIf { it.isNotBlank() && File(it).exists() }
    val model: Any? = when {
        localFile != null -> File(localFile)
        !exercise?.gifUrl.isNullOrBlank() -> exercise!!.gifUrl
        else -> null
    }

    Box(modifier = Modifier.size(sizeDp.dp)) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, AstraTheme.colors.divider)
        ) {
            if (model != null) {
                AsyncImage(
                    model = model,
                    imageLoader = gifImageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size((sizeDp * 0.45f).dp)
                    )
                }
            }
        }

        if (isSelected) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateCustomExerciseDialog(
    onDismiss: () -> Unit,
    onSave: (String, MuscleGroup, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedGroup by remember { mutableStateOf(MuscleGroup.CHEST) }
    var equipment by remember { mutableStateOf("Dumbbells") }
    var cue by remember { mutableStateOf("") }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Custom Exercise") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ElectricTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Muscle Group", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MuscleGroup.entries.forEach { group ->
                        ElectricChip(
                            label = group.label,
                            selected = selectedGroup == group,
                            onClick = { selectedGroup = group }
                        )
                    }
                }
                ElectricTextField(
                    value = equipment,
                    onValueChange = { equipment = it },
                    label = { Text("Equipment (e.g., Dumbbells, Bodyweight)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = cue,
                    onValueChange = { cue = it },
                    label = { Text("Form Cue (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Create",
                enabled = name.isNotBlank(),
                onClick = { onSave(name, selectedGroup, equipment, cue) }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
