package com.astra.app.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.speech.RecognizerIntent
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskSubTaskEntity
import com.astra.app.data.local.entity.TaskWithDetails
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.data.model.TaskDraftInput
import com.astra.app.data.model.TaskNaturalParser
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.TaskSortOption
import com.astra.app.ui.theme.AstraTheme
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

fun parseCategoryColor(hex: String, fallback: Color): Color {
    val clean = hex.trim().removePrefix("#")
    return if (clean.length == 6) {
        runCatching { Color(android.graphics.Color.parseColor("#$clean")) }.getOrDefault(fallback)
    } else {
        fallback
    }
}

/**
 * P02 Task Composer bottom sheet: supports natural date/time inference with editable confirmation,
 * optional voice dictation input (system recognizer or graceful fallback dialog), categories,
 * due date/time/reminder, subtasks checklist, notes, flag, priority, and edit-in-place.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskComposerSheet(
    categories: List<TaskCategoryEntity>,
    initialCategoryId: Long?,
    initialDueEpochDay: Long?,
    editingTask: TaskWithDetails?,
    onSave: (TaskDraftInput) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }

    var title by remember(editingTask?.task?.id) { mutableStateOf(editingTask?.task?.title ?: "") }
    var categoryId by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.categoryId ?: initialCategoryId)
    }
    var dueEpochDay by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.dueEpochDay ?: initialDueEpochDay)
    }
    var dueMinuteOfDay by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.dueMinuteOfDay)
    }
    var reminderOffsetMinutes by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.reminderOffsetMinutes)
    }
    var priority by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.priority ?: TaskPriority.MEDIUM)
    }
    var isFlagged by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.isFlagged == true)
    }
    var notes by remember(editingTask?.task?.id) {
        mutableStateOf(editingTask?.task?.notes ?: "")
    }
    var expanded by remember { mutableStateOf(editingTask != null) }
    var showChecklist by remember {
        mutableStateOf(editingTask?.subtasks?.isNotEmpty() == true)
    }
    var newSubtaskText by remember { mutableStateOf("") }
    val subtasks = remember(editingTask?.task?.id) {
        mutableStateListOf<String>().apply {
            editingTask?.subtasks?.sortedBy { it.position }?.forEach { add(it.title) }
        }
    }

    var dateManuallyConfirmed by remember(editingTask?.task?.id) { mutableStateOf(editingTask != null) }
    var showDateTimeDialog by remember { mutableStateOf(false) }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showDictationFallbackDialog by remember { mutableStateOf(false) }

    val parsedSuggestion = remember(title) {
        TaskNaturalParser.parse(title, referenceDate = today)
    }

    // Automatically apply newly inferred date/time unless user manually confirmed/edited it
    LaunchedEffect(parsedSuggestion.inferredEpochDay, parsedSuggestion.inferredMinuteOfDay) {
        if (!dateManuallyConfirmed) {
            if (parsedSuggestion.inferredEpochDay != null) {
                dueEpochDay = parsedSuggestion.inferredEpochDay
            }
            if (parsedSuggestion.inferredMinuteOfDay != null) {
                dueMinuteOfDay = parsedSuggestion.inferredMinuteOfDay
                if (reminderOffsetMinutes == null && dueEpochDay != null) {
                    reminderOffsetMinutes = 0
                }
            }
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                dateManuallyConfirmed = false
                title = spoken
            }
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (editingTask != null) "Edit Task" else "New Task",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }

            // Large task input with Mic + Expand affordances (P02)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                placeholder = { Text("Call Mom tonight at 8") },
                textStyle = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(
                                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                                )
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a task and time")
                            }
                            try {
                                speechLauncher.launch(intent)
                            } catch (_: ActivityNotFoundException) {
                                showDictationFallbackDialog = true
                            }
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = "Dictate task")
                        }
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(
                                imageVector = if (expanded) Icons.Default.CloseFullscreen else Icons.Default.OpenInFull,
                                contentDescription = if (expanded) "Collapse options" else "Expand options"
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Editable inferred / confirmed schedule strip
            if (parsedSuggestion.summaryLabel.isNotBlank() || dueEpochDay != null || dueMinuteOfDay != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val dateText = dueEpochDay?.let {
                            LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
                        } ?: "No due date"
                        val timeText = dueMinuteOfDay?.let { PlannerDateTime.formatTime(it) } ?: "No time"
                        val remText = when (reminderOffsetMinutes) {
                            null -> "Reminder Off"
                            0 -> "Remind at time"
                            else -> "Remind ${reminderOffsetMinutes}m before"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                if (parsedSuggestion.summaryLabel.isNotBlank()) {
                                    Text(
                                        text = "Parsed: ${parsedSuggestion.summaryLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Confirmed: $dateText · $timeText · $remText",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            TextButton(onClick = { showDateTimeDialog = true }) {
                                Text("Edit")
                            }
                        }
                    }
                }
            }

            if (expanded) {
                Text("Priority", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (showChecklist) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, AstraTheme.colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Checklist (${subtasks.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        subtasks.forEachIndexed { idx, sub ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• $sub",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { subtasks.removeAt(idx) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove subtask", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newSubtaskText,
                                onValueChange = { newSubtaskText = it },
                                placeholder = { Text("Add step...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    val cleaned = newSubtaskText.trim()
                                    if (cleaned.isNotEmpty()) {
                                        subtasks.add(cleaned)
                                        newSubtaskText = ""
                                    }
                                }
                            ) {
                                Text("Add")
                            }
                        }
                    }
                }
            }

            // Bottom composer toolbar (Category, Date/Time, Flag, Checklist, Notes/Options, Send)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box {
                        val selectedCat = categories.firstOrNull { it.id == categoryId }
                        Surface(
                            onClick = { showCategoryMenu = true },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, AstraTheme.colors.divider)
                        ) {
                            Text(
                                text = selectedCat?.name ?: "Category",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showCategoryMenu,
                            onDismissRequest = { showCategoryMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Uncategorized") },
                                onClick = {
                                    categoryId = null
                                    showCategoryMenu = false
                                }
                            )
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        categoryId = cat.id
                                        showCategoryMenu = false
                                    }
                                )
                            }
                        }
                    }

                    IconButton(onClick = { showDateTimeDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Set due date and time",
                            tint = if (dueEpochDay != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { isFlagged = !isFlagged }) {
                        Icon(
                            imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                            contentDescription = "Toggle flag",
                            tint = if (isFlagged) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showChecklist = !showChecklist }) {
                        Icon(
                            imageVector = Icons.Default.Checklist,
                            contentDescription = "Checklist subtasks",
                            tint = if (showChecklist || subtasks.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = Icons.Default.TextFields,
                            contentDescription = "Task notes and priority",
                            tint = if (expanded || notes.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val canSave = title.trim().isNotEmpty()
                Surface(
                    onClick = {
                        if (canSave) {
                            val finalSubtasks = subtasks.toMutableList()
                            val pendingSub = newSubtaskText.trim()
                            if (pendingSub.isNotEmpty()) {
                                finalSubtasks.add(pendingSub)
                            }
                            onSave(
                                TaskDraftInput(
                                    editingTaskId = editingTask?.task?.id,
                                    title = title.trim(),
                                    priority = priority,
                                    categoryId = categoryId,
                                    dueEpochDay = dueEpochDay,
                                    dueMinuteOfDay = dueMinuteOfDay,
                                    isFlagged = isFlagged,
                                    reminderOffsetMinutes = reminderOffsetMinutes,
                                    notes = notes,
                                    parentTaskId = editingTask?.task?.parentTaskId,
                                    subtasks = finalSubtasks
                                )
                            )
                        }
                    },
                    enabled = canSave,
                    shape = CircleShape,
                    color = if (canSave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Save task",
                            tint = if (canSave) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showDateTimeDialog) {
        DateTimeReminderDialog(
            initialEpochDay = dueEpochDay,
            initialMinuteOfDay = dueMinuteOfDay,
            initialReminderOffset = reminderOffsetMinutes,
            onConfirm = { newDay, newMin, newOffset ->
                dateManuallyConfirmed = true
                dueEpochDay = newDay
                dueMinuteOfDay = newMin
                reminderOffsetMinutes = if (newDay == null) null else newOffset
                showDateTimeDialog = false
            },
            onDismiss = { showDateTimeDialog = false }
        )
    }

    if (showDictationFallbackDialog) {
        var dictatedDraft by remember { mutableStateOf(title.ifBlank { "Call Mom tonight at 8" }) }
        AlertDialog(
            onDismissRequest = { showDictationFallbackDialog = false },
            title = { Text("Voice Dictation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "System speech recognizer isn't available on this device. Enter a dictated phrase to preview natural-date parsing:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = dictatedDraft,
                        onValueChange = { dictatedDraft = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (dictatedDraft.isNotBlank()) {
                        dateManuallyConfirmed = false
                        title = dictatedDraft.trim()
                    }
                    showDictationFallbackDialog = false
                }) { Text("Apply Phrase") }
            },
            dismissButton = {
                TextButton(onClick = { showDictationFallbackDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DateTimeReminderDialog(
    initialEpochDay: Long?,
    initialMinuteOfDay: Int?,
    initialReminderOffset: Int?,
    onConfirm: (Long?, Int?, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val today = remember { LocalDate.now() }
    var chosenDate by remember {
        mutableStateOf(initialEpochDay?.let { LocalDate.ofEpochDay(it) })
    }
    var displayMonth by remember {
        mutableStateOf(YearMonth.from(chosenDate ?: today))
    }
    var timeEnabled by remember { mutableStateOf(initialMinuteOfDay != null) }
    var hourText by remember { mutableStateOf(((initialMinuteOfDay ?: 18 * 60) / 60).toString().padStart(2, '0')) }
    var minuteText by remember { mutableStateOf(((initialMinuteOfDay ?: 0) % 60).toString().padStart(2, '0')) }
    var reminderOffset by remember { mutableStateOf(initialReminderOffset) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Date, Time & Reminder") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = chosenDate == today,
                        onClick = {
                            chosenDate = today
                            displayMonth = YearMonth.from(today)
                        },
                        label = { Text("Today") }
                    )
                    FilterChip(
                        selected = chosenDate == today.plusDays(1),
                        onClick = {
                            chosenDate = today.plusDays(1)
                            displayMonth = YearMonth.from(today.plusDays(1))
                        },
                        label = { Text("Tomorrow") }
                    )
                    FilterChip(
                        selected = chosenDate == LocalDate.of(2026, 12, 4),
                        onClick = {
                            val d = LocalDate.of(2026, 12, 4)
                            chosenDate = d
                            displayMonth = YearMonth.from(d)
                        },
                        label = { Text("4 Dec 2026") }
                    )
                    FilterChip(
                        selected = chosenDate == null,
                        onClick = {
                            chosenDate = null
                            timeEnabled = false
                            reminderOffset = null
                        },
                        label = { Text("No Date") }
                    )
                }

                // Month mini-grid inside dialog so any date/month/year edge is pickable cleanly
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { displayMonth = displayMonth.minusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(
                        text = displayMonth.format(DateTimeFormatter.ofPattern("MMM yyyy")),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { displayMonth = displayMonth.plusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }

                val cells = remember(displayMonth) { PlannerDateTime.monthGridDates(displayMonth) }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Text(
                                text = d,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEach { day ->
                                val inMonth = YearMonth.from(day) == displayMonth
                                val isSel = day == chosenDate
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(CircleShape)
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable {
                                            chosenDate = day
                                            displayMonth = YearMonth.from(day)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = when {
                                            isSel -> MaterialTheme.colorScheme.onPrimary
                                            inMonth -> MaterialTheme.colorScheme.onSurface
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (chosenDate != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Time (24h HH:MM)", style = MaterialTheme.typography.labelLarge)
                        Switch(checked = timeEnabled, onCheckedChange = {
                            timeEnabled = it
                            if (it && reminderOffset == null) reminderOffset = 0
                            if (!it) reminderOffset = null
                        })
                    }
                    if (timeEnabled) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = hourText,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(2)
                                    hourText = digits
                                },
                                label = { Text("Hour (0-23)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = minuteText,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }.take(2)
                                    minuteText = digits
                                },
                                label = { Text("Min (0-59)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Reminder", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            null to "Off",
                            0 to "At time",
                            10 to "10m before",
                            30 to "30m before",
                            60 to "1h before"
                        ).forEach { (offset, label) ->
                            FilterChip(
                                selected = reminderOffset == offset,
                                onClick = { reminderOffset = offset },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val mins = if (chosenDate != null && timeEnabled) {
                    val h = (hourText.toIntOrNull() ?: 9).coerceIn(0, 23)
                    val m = (minuteText.toIntOrNull() ?: 0).coerceIn(0, 59)
                    h * 60 + m
                } else null
                onConfirm(chosenDate?.toEpochDay(), mins, if (chosenDate != null) reminderOffset else null)
            }) { Text("Confirm") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

/**
 * P03 Month Calendar & Selected-Day Agenda.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthCalendarView(
    allTasks: List<TaskWithDetails>,
    categories: List<TaskCategoryEntity>,
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    selectedCategoryId: Long?,
    onSelectCategoryId: (Long?) -> Unit,
    showSubtasks: Boolean,
    overflowMenuButton: @Composable () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onToggleFlag: (TaskEntity) -> Unit,
    onToggleSubTask: (TaskSubTaskEntity) -> Unit,
    onEditTask: (TaskWithDetails) -> Unit,
    modifier: Modifier = Modifier
) {
    var displayedMonth by remember { mutableStateOf(YearMonth.from(selectedDate)) }
    LaunchedEffect(selectedDate) {
        val selYm = YearMonth.from(selectedDate)
        if (selYm != displayedMonth) {
            displayedMonth = selYm
        }
    }
    var agendaOnlyMode by remember { mutableStateOf(false) }
    var filterMenuOpen by remember { mutableStateOf(false) }

    val today = remember { LocalDate.now() }
    val filteredTasks = remember(allTasks, selectedCategoryId) {
        allTasks.filter { selectedCategoryId == null || it.task.categoryId == selectedCategoryId }
    }
    val tasksByEpochDay = remember(filteredTasks) {
        filteredTasks.filter { it.task.dueEpochDay != null }.groupBy { it.task.dueEpochDay!! }
    }
    val dayTasks = remember(tasksByEpochDay, selectedDate) {
        (tasksByEpochDay[selectedDate.toEpochDay()] ?: emptyList()).sortedWith(
            compareBy<TaskWithDetails> { it.task.isCompleted }
                .thenBy { it.task.dueMinuteOfDay ?: Int.MAX_VALUE }
                .thenByDescending { it.task.isFlagged }
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // P03 Calendar Top Bar: < Dec 2026 > + Filter + View Switch + Overflow
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val prev = displayedMonth.minusMonths(1)
                    displayedMonth = prev
                    onSelectDate(PlannerDateTime.clampDayForMonth(selectedDate, prev))
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = displayedMonth.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.US)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = {
                    val next = displayedMonth.plusMonths(1)
                    displayedMonth = next
                    onSelectDate(PlannerDateTime.clampDayForMonth(selectedDate, next))
                }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconButton(onClick = { filterMenuOpen = true }) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = "Filter calendar category",
                            tint = if (selectedCategoryId != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(expanded = filterMenuOpen, onDismissRequest = { filterMenuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("All Categories") },
                            onClick = {
                                onSelectCategoryId(null)
                                filterMenuOpen = false
                            }
                        )
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    onSelectCategoryId(cat.id)
                                    filterMenuOpen = false
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = { agendaOnlyMode = !agendaOnlyMode }) {
                    Icon(
                        imageVector = if (agendaOnlyMode) Icons.Default.CalendarMonth else Icons.Default.ViewAgenda,
                        contentDescription = if (agendaOnlyMode) "Show month grid" else "Show agenda list",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                overflowMenuButton()
            }
        }

        if (!agendaOnlyMode) {
            // Sunday-first Month Grid (P03)
            val cells = remember(displayedMonth) { PlannerDateTime.monthGridDates(displayedMonth) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { header ->
                        Text(
                            text = header,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 4.dp)
                        )
                    }
                }
                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { day ->
                            val inCurrentMonth = YearMonth.from(day) == displayedMonth
                            val isSelected = day == selectedDate
                            val isToday = day == today
                            val dayCount = tasksByEpochDay[day.toEpochDay()]?.size ?: 0

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectDate(day) }
                                    .padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .then(
                                            if (isToday && !isSelected) {
                                                Modifier.border(1.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                            } else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                        color = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isToday -> MaterialTheme.colorScheme.primary
                                            inCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                        }
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .size(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (dayCount > 0) MaterialTheme.colorScheme.primary
                                            else Color.Transparent
                                        )
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(
                color = AstraTheme.colors.divider,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Selected Day / Full Agenda List
        val listItems = if (agendaOnlyMode) {
            filteredTasks.sortedWith(
                compareBy<TaskWithDetails> { it.task.dueEpochDay ?: Long.MAX_VALUE }
                    .thenBy { it.task.dueMinuteOfDay ?: Int.MAX_VALUE }
            )
        } else {
            dayTasks
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                val label = if (agendaOnlyMode) {
                    "All scheduled & pending tasks (${listItems.size})"
                } else {
                    "${selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))} · ${listItems.size} task(s)"
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (listItems.isEmpty()) {
                item {
                    BentoCard(
                        cornerRadius = 16.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No tasks for this date. Tap + to create one.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(listItems, key = { "cal_task_${it.task.id}" }) { entry ->
                    val t = entry.task
                    val accentColor = entry.category?.colorHex?.let {
                        parseCategoryColor(it, MaterialTheme.colorScheme.primary)
                    } ?: MaterialTheme.colorScheme.primary

                    Surface(
                        onClick = { onEditTask(entry) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, AstraTheme.colors.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(58.dp)
                                    .background(accentColor)
                            )
                            IconButton(onClick = { onToggleTask(t) }) {
                                Icon(
                                    imageVector = if (t.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Complete task",
                                    tint = if (t.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = t.title,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = if (t.isCompleted) TextDecoration.LineThrough else null,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (t.reminderAtMillis != null) {
                                        Icon(
                                            Icons.Default.NotificationsActive,
                                            contentDescription = "Reminder set",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                val timePart = t.dueMinuteOfDay?.let { PlannerDateTime.formatTime(it) } ?: "Any time"
                                val catPart = entry.category?.name?.let { "$it · " }.orEmpty()
                                val datePart = if (agendaOnlyMode && t.dueEpochDay != null) {
                                    LocalDate.ofEpochDay(t.dueEpochDay).format(DateTimeFormatter.ofPattern("d MMM")) + " · "
                                } else ""
                                Text(
                                    text = "$catPart$datePart$timePart",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (showSubtasks && entry.subtasks.isNotEmpty()) {
                                    entry.subtasks.sortedBy { it.position }.forEach { sub ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onToggleSubTask(sub) }
                                                .padding(top = 4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (sub.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = if (sub.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = sub.title,
                                                style = MaterialTheme.typography.bodySmall,
                                                textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else null
                                            )
                                        }
                                    }
                                }
                            }
                            IconButton(onClick = { onToggleFlag(t) }) {
                                Icon(
                                    imageVector = if (t.isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                                    contentDescription = "Toggle flag",
                                    tint = if (t.isFlagged) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private var retainedPrintWebView: WebView? = null

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Triggers Android's native PrintManager via WebView using the currently filtered/sorted tasks.
 * Keeps an active WebView reference until print is dispatched and unwraps Activity context
 * for PrintManager's window token.
 */
fun launchTasksPrintJob(
    context: Context,
    items: List<TaskWithDetails>,
    filterLabel: String,
    sortOption: TaskSortOption,
    showSubtasks: Boolean
): Boolean {
    val hostActivity = context.findActivity() ?: return false
    val printManager = hostActivity.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return false
    val html = PlannerDateTime.buildPrintableTaskHtml(
        items = items,
        filterLabel = filterLabel,
        sortOption = sortOption,
        showSubtasks = showSubtasks
    )
    return try {
        val webView = WebView(hostActivity)
        var dispatched = false
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (dispatched) return
                dispatched = true
                val adapter = webView.createPrintDocumentAdapter("ASTRA_Tasks")
                printManager.print(
                    "ASTRA_Tasks",
                    adapter,
                    PrintAttributes.Builder().build()
                )
            }
        }
        retainedPrintWebView = webView
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
        true
    } catch (_: Throwable) {
        false
    }
}

fun launchFeedbackComposer(context: Context): Boolean {
    val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:support@astra.local")
        putExtra(Intent.EXTRA_SUBJECT, "ASTRA Planner Feedback")
        putExtra(Intent.EXTRA_TEXT, "Feedback on ASTRA Planner:")
    }
    return try {
        context.startActivity(Intent.createChooser(mailIntent, "Send Feedback"))
        true
    } catch (_: ActivityNotFoundException) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "ASTRA Planner Feedback")
            putExtra(Intent.EXTRA_TEXT, "Feedback on ASTRA Planner:")
        }
        try {
            context.startActivity(Intent.createChooser(shareIntent, "Send Feedback"))
            true
        } catch (_: Throwable) {
            false
        }
    }
}
