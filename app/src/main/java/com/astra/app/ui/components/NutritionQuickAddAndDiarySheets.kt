package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.model.MealType
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.theme.AstraTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

/**
 * N13 Quick-add bottom sheet:
 * - 2x2 grid: Log Food, Barcode Scan, Voice Log, Meal Scan
 * - 3 full-width rows: Water, Weight, Exercise
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    selectedDateLabel: String,
    onDismiss: () -> Unit,
    onLogFood: () -> Unit,
    onBarcodeScan: () -> Unit,
    onVoiceLog: () -> Unit,
    onMealScan: () -> Unit,
    onLogWater: () -> Unit,
    onLogWeight: () -> Unit,
    onLogExercise: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Quick Add · $selectedDateLabel",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAddGridTile(
                    icon = Icons.Default.Search,
                    label = "Log Food",
                    tint = Color(0xFF3B82F6),
                    onClick = onLogFood,
                    modifier = Modifier.weight(1f)
                )
                QuickAddGridTile(
                    icon = Icons.Default.QrCodeScanner,
                    label = "Barcode Scan",
                    tint = Color(0xFFEC4899),
                    onClick = onBarcodeScan,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAddGridTile(
                    icon = Icons.Default.Mic,
                    label = "Voice Log",
                    tint = Color(0xFFA855F7),
                    onClick = onVoiceLog,
                    modifier = Modifier.weight(1f)
                )
                QuickAddGridTile(
                    icon = Icons.Default.CameraAlt,
                    label = "Meal Scan",
                    tint = Color(0xFF14B8A6),
                    onClick = onMealScan,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, AstraTheme.colors.divider)
            ) {
                Column {
                    QuickAddActionRow(
                        icon = Icons.Default.WaterDrop,
                        label = "Water",
                        tint = AstraTheme.colors.water,
                        onClick = onLogWater
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    QuickAddActionRow(
                        icon = Icons.Default.MonitorWeight,
                        label = "Weight",
                        tint = AstraTheme.colors.success,
                        onClick = onLogWeight
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    QuickAddActionRow(
                        icon = Icons.Default.LocalFireDepartment,
                        label = "Exercise",
                        tint = Color(0xFFF59E0B),
                        onClick = onLogExercise
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAddGridTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, AstraTheme.colors.divider),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = tint.copy(alpha = 0.18f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun QuickAddActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionDatePickerDialog(
    selectedEpochDay: Long,
    onSelectEpochDay: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val initialUtcMillis = remember(selectedEpochDay) {
        LocalDate.ofEpochDay(selectedEpochDay)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val day = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
                        onSelectEpochDay(day)
                    }
                    onDismiss()
                }
            ) {
                Text("Select")
            }
        },
        dismissButton = {
            Row {
                TextButton(
                    onClick = {
                        onSelectEpochDay(LocalDate.now().toEpochDay())
                        onDismiss()
                    }
                ) {
                    Text("Today")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullFoodDiarySheet(
    selectedEpochDay: Long,
    foodLogsForDay: List<FoodLogEntity>,
    exerciseForDay: List<ExerciseEnergyEntity>,
    onShiftDay: (Long) -> Unit,
    onOpenDatePicker: () -> Unit,
    onOpenMealPicker: (MealType) -> Unit,
    onEditFoodLog: (FoodLogEntity) -> Unit,
    onDeleteFoodLog: (FoodLogEntity) -> Unit,
    onDeleteExerciseEnergy: (ExerciseEnergyEntity) -> Unit,
    onCopyMeal: (MealType) -> Unit,
    onDismiss: () -> Unit
) {
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM yyyy") }
    val dateLabel = LocalDate.ofEpochDay(selectedEpochDay).format(dateFmt)
    var search by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onShiftDay(-1L) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                }
                Text(
                    text = "Diary · $dateLabel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onOpenDatePicker)
                )
                IconButton(onClick = { onShiftDay(1L) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Filter diary entries...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 460.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(MealType.entries) { mealType ->
                    val rows = foodLogsForDay.filter {
                        it.mealType == mealType &&
                            (search.isBlank() || it.foodName.contains(search, ignoreCase = true))
                    }
                    val totalKcal = rows.sumOf { it.calories }
                    BentoCard(contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(mealType.label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "$totalKcal kcal",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row {
                                IconButton(onClick = { onCopyMeal(mealType) }) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy meal into ${mealType.label}", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { onOpenMealPicker(mealType) }) {
                                    Icon(Icons.Default.Add, contentDescription = "Add to ${mealType.label}")
                                }
                            }
                        }
                        if (rows.isEmpty()) {
                            Text(
                                text = "No entries",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            rows.forEach { log ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onEditFoodLog(log) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(log.foodName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                        Text(
                                            text = "${log.servings}x ${log.servingLabel} • P ${log.proteinG}g · C ${log.carbsG}g · F ${log.fatG}g",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text("${log.calories} kcal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    IconButton(onClick = { onEditFoodLog(log) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit portion", modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(onClick = { onDeleteFoodLog(log) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete log", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                if (exerciseForDay.isNotEmpty()) {
                    item {
                        BentoCard(contentPadding = 12.dp) {
                            Text(
                                text = "Exercise Energy (-${exerciseForDay.sumOf { it.caloriesBurned }} kcal)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.height(6.dp))
                            exerciseForDay.forEach { ex ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ex.title, style = MaterialTheme.typography.bodyMedium)
                                        Text("${ex.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("-${ex.caloriesBurned} kcal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = { onDeleteExerciseEnergy(ex) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove exercise log", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditFoodLogDialog(
    log: FoodLogEntity,
    onSave: (Double, MealType) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    var servingsText by remember(log) { mutableStateOf(log.servings.toString()) }
    var meal by remember(log) { mutableStateOf(log.mealType) }
    val newServings = (servingsText.toDoubleOrNull() ?: log.servings).coerceAtLeast(0.05)
    val factor = newServings / log.servings.coerceAtLeast(0.05)
    val newKcal = (log.calories * factor).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${log.foodName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Original snapshot: ${log.servings}x ${log.servingLabel} (${log.calories} kcal)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealType.entries.forEach { m ->
                        FilterChip(selected = meal == m, onClick = { meal = m }, label = { Text(m.label) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.5, 1.0, 1.5, 2.0, 3.0).forEach { preset ->
                        FilterChip(
                            selected = kotlin.math.abs(newServings - preset) < 0.01,
                            onClick = { servingsText = preset.toString() },
                            label = { Text("${preset}x") }
                        )
                    }
                }
                ElectricStepper(
                    valueLabel = "${String.format("%.2f", newServings)}x",
                    canDecrement = newServings > 0.25,
                    decrementDescription = "Decrease servings",
                    incrementDescription = "Increase servings",
                    onDecrement = {
                        val next = ((newServings - 0.25).coerceAtLeast(0.25) * 100.0).roundToInt() / 100.0
                        servingsText = next.toString()
                    },
                    onIncrement = {
                        val next = ((newServings + 0.25).coerceAtMost(20.0) * 100.0).roundToInt() / 100.0
                        servingsText = next.toString()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = servingsText,
                    onValueChange = { servingsText = it },
                    label = { Text("Servings") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Updated: $newKcal kcal • P ${((log.proteinG * factor) * 10).roundToInt() / 10.0}g · " +
                        "C ${((log.carbsG * factor) * 10).roundToInt() / 10.0}g · F ${((log.fatG * factor) * 10).roundToInt() / 10.0}g",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(newServings, meal) }) {
                Text("Save ($newKcal kcal)")
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
fun CopyPreviousMealDialog(
    targetEpochDay: Long,
    targetMealType: MealType,
    allFoodLogs: List<FoodLogEntity>,
    onConfirmCopy: (Long, MealType) -> Unit,
    onDismiss: () -> Unit
) {
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM") }
    val candidates = remember(allFoodLogs, targetEpochDay, targetMealType) {
        allFoodLogs
            .groupBy { it.dateEpochDay to it.mealType }
            .filterKeys { (day, meal) -> !(day == targetEpochDay && meal == targetMealType) }
            .toList()
            .sortedWith(compareByDescending<Pair<Pair<Long, MealType>, List<FoodLogEntity>>> { it.first.first }.thenBy { it.first.second.ordinal })
            .take(12)
    }
    var selectedIdx by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Copy Meal to ${targetMealType.label}") },
        text = {
            if (candidates.isEmpty()) {
                Text(
                    text = "No previous logged meals found yet. Log at least one meal first to copy it quickly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    candidates.forEachIndexed { idx, (key, logs) ->
                        val (srcDay, srcMeal) = key
                        val selected = idx == selectedIdx
                        Surface(
                            onClick = { selectedIdx = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${LocalDate.ofEpochDay(srcDay).format(dateFmt)} · ${srcMeal.label}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${logs.sumOf { it.calories }} kcal · ${logs.joinToString { "${it.servings}x ${it.foodName}" }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (candidates.isNotEmpty()) {
                Button(onClick = {
                    val chosen = candidates[selectedIdx].first
                    onConfirmCopy(chosen.first, chosen.second)
                }) {
                    Text("Copy Items")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun QuickWaterLogDialog(
    dateLabel: String,
    onLogWater: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    var customMl by remember { mutableStateOf("250") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Water · $dateLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(100, 250, 500, 750).forEach { ml ->
                        FilterChip(
                            selected = customMl == ml.toString(),
                            onClick = { customMl = ml.toString() },
                            label = { Text("+${ml}ml") }
                        )
                    }
                }
                ElectricStepper(
                    valueLabel = "${customMl.toIntOrNull() ?: 250} ml",
                    canDecrement = (customMl.toIntOrNull() ?: 250) > 50,
                    decrementDescription = "Decrease water 50ml",
                    incrementDescription = "Increase water 50ml",
                    onDecrement = {
                        val next = ((customMl.toIntOrNull() ?: 250) - 50).coerceAtLeast(50)
                        customMl = next.toString()
                    },
                    onIncrement = {
                        val next = ((customMl.toIntOrNull() ?: 250) + 50).coerceAtMost(3000)
                        customMl = next.toString()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customMl,
                    onValueChange = { customMl = it.filter(Char::isDigit) },
                    label = { Text("Amount (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val amount = customMl.toIntOrNull() ?: 0
            Button(
                onClick = { if (amount > 0) onLogWater(amount, "Quick Water") },
                enabled = amount > 0
            ) {
                Text("Add Water")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun QuickWeightLogDialog(
    dateLabel: String,
    initialWeightKg: Double,
    onLogWeight: (Double, String) -> Unit,
    onDismiss: () -> Unit
) {
    var kgText by remember { mutableStateOf(initialWeightKg.toString()) }
    var note by remember { mutableStateOf("") }
    val validKg = kgText.toDoubleOrNull()?.takeIf { it in 20.0..350.0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight · $dateLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = kgText,
                    onValueChange = { kgText = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (validKg != null) onLogWeight(validKg, note.trim()) },
                enabled = validKg != null
            ) {
                Text("Save Weight")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun QuickExerciseEnergyDialog(
    dateLabel: String,
    onLogExercise: (String, Int, Int) -> Unit,
    onOpenWorkouts: () -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("Cardio / Workout") }
    var kcalText by remember { mutableStateOf("100") }
    var minText by remember { mutableStateOf("30") }
    val kcal = kcalText.toIntOrNull()?.takeIf { it > 0 }
    val mins = minText.toIntOrNull()?.coerceIn(1, 600) ?: 30

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Exercise · $dateLabel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = kcalText,
                        onValueChange = { kcalText = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = minText,
                        onValueChange = { minText = it.filter(Char::isDigit) },
                        label = { Text("Duration (min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenWorkouts()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Or Start Strength Workout")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (kcal != null && title.isNotBlank()) onLogExercise(title.trim(), kcal, mins) },
                enabled = kcal != null && title.isNotBlank()
            ) {
                Text("Log Exercise")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
