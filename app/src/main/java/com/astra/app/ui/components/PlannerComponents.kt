package com.astra.app.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.astra.app.ui.electric.AstraActionTag
import com.astra.app.ui.electric.AstraFilterTabItem
import com.astra.app.ui.electric.AstraFilterTabs
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCalendarGrid
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricWheelTimePicker
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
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
    onDismiss: () -> Unit,
    onCreateCategory: ((String, String) -> Unit)? = null
) {
    val today = LocalDate.now()
    val titleFocusRequester = remember { FocusRequester() }

    var title by remember(editingTask?.task?.id) { mutableStateOf(editingTask?.task?.title ?: "") }
    var categoryId by remember(editingTask?.task?.id) {
        mutableStateOf(if (editingTask != null) editingTask.task.categoryId else initialCategoryId)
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
    var showScheduleDrawer by remember { mutableStateOf(false) }
    var showPriorityDrawer by remember { mutableStateOf(false) }
    var showCategoryDrawer by remember { mutableStateOf(false) }
    var showNewCategoryField by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var pendingNewCategoryName by remember { mutableStateOf<String?>(null) }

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
    var lastAutoDay by remember(editingTask?.task?.id) { mutableStateOf<Long?>(null) }
    var lastAutoMinute by remember(editingTask?.task?.id) { mutableStateOf<Int?>(null) }
    var lastAutoReminderApplied by remember(editingTask?.task?.id) { mutableStateOf(false) }
    var showDateTimeDialog by remember { mutableStateOf(false) }
    var showDictationFallbackDialog by remember { mutableStateOf(false) }

    val parsedSuggestion = remember(title, today) {
        TaskNaturalParser.parse(title, referenceDate = today)
    }

    LaunchedEffect(editingTask?.task?.id) {
        if (editingTask == null) {
            runCatching { titleFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(categories, pendingNewCategoryName) {
        val targetName = pendingNewCategoryName ?: return@LaunchedEffect
        categories.firstOrNull { it.name.equals(targetName, ignoreCase = true) }?.let { created ->
            categoryId = created.id
            pendingNewCategoryName = null
        }
    }

    LaunchedEffect(parsedSuggestion.inferredEpochDay, parsedSuggestion.inferredMinuteOfDay) {
        if (!dateManuallyConfirmed) {
            if (parsedSuggestion.inferredEpochDay != null) {
                dueEpochDay = parsedSuggestion.inferredEpochDay
                lastAutoDay = parsedSuggestion.inferredEpochDay
            } else if (lastAutoDay != null && dueEpochDay == lastAutoDay) {
                dueEpochDay = initialDueEpochDay
                lastAutoDay = null
            }
            if (parsedSuggestion.inferredMinuteOfDay != null) {
                dueMinuteOfDay = parsedSuggestion.inferredMinuteOfDay
                lastAutoMinute = parsedSuggestion.inferredMinuteOfDay
                if (reminderOffsetMinutes == null && dueEpochDay != null) {
                    reminderOffsetMinutes = 0
                    lastAutoReminderApplied = true
                }
            } else if (lastAutoMinute != null && dueMinuteOfDay == lastAutoMinute) {
                dueMinuteOfDay = null
                lastAutoMinute = null
                if (lastAutoReminderApplied) {
                    reminderOffsetMinutes = null
                    lastAutoReminderApplied = false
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

    val scheduleTagLabel = remember(dueEpochDay, dueMinuteOfDay, today) {
        when (val day = dueEpochDay) {
            null -> "Schedule"
            today.toEpochDay() -> {
                val time = dueMinuteOfDay?.let { " · ${PlannerDateTime.formatTime(it)}" }.orEmpty()
                "Today$time"
            }
            today.plusDays(1).toEpochDay() -> {
                val time = dueMinuteOfDay?.let { " · ${PlannerDateTime.formatTime(it)}" }.orEmpty()
                "Tomorrow$time"
            }
            else -> PlannerDateTime.formatTaskSchedule(day, dueMinuteOfDay).ifBlank { "Scheduled" }
        }
    }
    val priorityTint = when (priority) {
        TaskPriority.HIGH -> Color(0xFFEF4444)
        TaskPriority.MEDIUM -> Color(0xFFF59E0B)
        TaskPriority.LOW -> AstraTheme.colors.accentPrimary
    }
    val selectedCat = categories.firstOrNull { it.id == categoryId }

    ElectricBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp)
                ) {
                    if (title.isEmpty()) {
                        Text(
                            text = "What needs to get done?",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(AstraTheme.colors.accentPrimary),
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(titleFocusRequester)
                    )
                }
                IconButton(
                    onClick = {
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
                    },
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Dictate task",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp)
            ) {
                if (notes.isEmpty()) {
                    Text(
                        text = "Add note...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                BasicTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    cursorBrush = SolidColor(AstraTheme.colors.accentPrimary),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!dateManuallyConfirmed && parsedSuggestion.summaryLabel.isNotBlank()) {
                Text(
                    text = "Detected: ${parsedSuggestion.summaryLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AstraTheme.colors.accentPrimary
                )
            }

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    AstraActionTag(
                        label = scheduleTagLabel,
                        icon = Icons.Default.CalendarMonth,
                        isActive = dueEpochDay != null || showScheduleDrawer,
                        onClick = {
                            showScheduleDrawer = !showScheduleDrawer
                            showPriorityDrawer = false
                            showCategoryDrawer = false
                        }
                    )
                }
                item {
                    AstraActionTag(
                        label = priority.label,
                        icon = Icons.Default.Flag,
                        isActive = showPriorityDrawer || priority != TaskPriority.MEDIUM,
                        accentColor = priorityTint,
                        onClick = {
                            showPriorityDrawer = !showPriorityDrawer
                            showScheduleDrawer = false
                            showCategoryDrawer = false
                        }
                    )
                }
                item {
                    val catAccent = selectedCat?.let {
                        parseCategoryColor(it.colorHex, AstraTheme.colors.accentPrimary)
                    } ?: AstraTheme.colors.accentPrimary
                    AstraActionTag(
                        label = selectedCat?.name ?: "Category",
                        icon = Icons.Default.Category,
                        isActive = selectedCat != null || showCategoryDrawer,
                        accentColor = catAccent,
                        onClick = {
                            showCategoryDrawer = !showCategoryDrawer
                            showScheduleDrawer = false
                            showPriorityDrawer = false
                        }
                    )
                }
                item {
                    AstraActionTag(
                        label = if (subtasks.isNotEmpty()) "Subtasks (${subtasks.size})" else "Subtask",
                        icon = Icons.Default.Checklist,
                        isActive = showChecklist || subtasks.isNotEmpty(),
                        onClick = { showChecklist = !showChecklist }
                    )
                }
                item {
                    AstraActionTag(
                        label = if (isFlagged) "Flagged" else "Flag",
                        icon = if (isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                        isActive = isFlagged,
                        accentColor = Color(0xFFEF4444),
                        onClick = { isFlagged = !isFlagged }
                    )
                }
            }

            AnimatedVisibility(visible = showScheduleDrawer) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AstraTheme.colors.recessedTrack,
                    border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val dayIdx = when (dueEpochDay) {
                            today.toEpochDay() -> 0
                            today.plusDays(1).toEpochDay() -> 1
                            today.plusDays(7).toEpochDay() -> 2
                            null -> 3
                            else -> null
                        }
                        AstraSegmentedPicker(
                            options = listOf(0, 1, 2, 3),
                            selectedOption = dayIdx,
                            optionLabel = { idx ->
                                when (idx) {
                                    0 -> "Today"
                                    1 -> "Tomorrow"
                                    2 -> "Next Week"
                                    else -> "No Date"
                                }
                            },
                            onSelect = { idx ->
                                dateManuallyConfirmed = true
                                when (idx) {
                                    0 -> dueEpochDay = today.toEpochDay()
                                    1 -> dueEpochDay = today.plusDays(1).toEpochDay()
                                    2 -> dueEpochDay = today.plusDays(7).toEpochDay()
                                    else -> {
                                        dueEpochDay = null
                                        dueMinuteOfDay = null
                                        reminderOffsetMinutes = null
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        val timePresets = listOf(
                            "Morning" to 9 * 60,
                            "Afternoon" to 14 * 60,
                            "Evening" to 18 * 60,
                            "Tonight" to 21 * 60
                        )
                        AstraSegmentedPicker(
                            options = timePresets.map { it.second },
                            selectedOption = dueMinuteOfDay?.takeIf { m -> timePresets.any { it.second == m } },
                            optionLabel = { minuteOfDay ->
                                timePresets.firstOrNull { it.second == minuteOfDay }?.first ?: ""
                            },
                            onSelect = { minuteOfDay ->
                                dateManuallyConfirmed = true
                                dueEpochDay = dueEpochDay ?: today.toEpochDay()
                                dueMinuteOfDay = minuteOfDay
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AstraActionTag(
                                label = "Custom Date & Time",
                                icon = Icons.Default.CalendarMonth,
                                isActive = false,
                                onClick = { showDateTimeDialog = true }
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Remind me",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                ElectricToggle(
                                    checked = reminderOffsetMinutes != null,
                                    onCheckedChange = { enabled ->
                                        dateManuallyConfirmed = true
                                        if (enabled) {
                                            dueEpochDay = dueEpochDay ?: today.toEpochDay()
                                            dueMinuteOfDay = dueMinuteOfDay ?: (9 * 60)
                                            reminderOffsetMinutes = 0
                                        } else {
                                            reminderOffsetMinutes = null
                                        }
                                    },
                                    accessibilityLabel = "Remind me"
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showPriorityDrawer) {
                AstraSegmentedPicker(
                    options = TaskPriority.entries,
                    selectedOption = priority,
                    optionLabel = { it.label },
                    optionTint = { prio ->
                        when (prio) {
                            TaskPriority.HIGH -> Color(0xFFEF4444)
                            TaskPriority.MEDIUM -> Color(0xFFF59E0B)
                            TaskPriority.LOW -> null
                        }
                    },
                    onSelect = {
                        priority = it
                        showPriorityDrawer = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            AnimatedVisibility(visible = showCategoryDrawer) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AstraTheme.colors.recessedTrack,
                    border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AstraActionTag(
                                label = "None",
                                isActive = categoryId == null,
                                onClick = {
                                    categoryId = null
                                    showCategoryDrawer = false
                                }
                            )
                            categories.forEach { cat ->
                                val cColor = parseCategoryColor(cat.colorHex, AstraTheme.colors.accentPrimary)
                                AstraActionTag(
                                    label = cat.name,
                                    isActive = categoryId == cat.id,
                                    accentColor = cColor,
                                    onClick = {
                                        categoryId = cat.id
                                        showCategoryDrawer = false
                                    }
                                )
                            }
                            if (onCreateCategory != null) {
                                AstraActionTag(
                                    label = "+ New",
                                    isActive = showNewCategoryField,
                                    onClick = { showNewCategoryField = !showNewCategoryField }
                                )
                            }
                        }
                        if (showNewCategoryField && onCreateCategory != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ElectricTextField(
                                    value = newCategoryName,
                                    onValueChange = { newCategoryName = it },
                                    placeholder = { Text("Category name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                ElectricButton(
                                    text = "Add",
                                    onClick = {
                                        val clean = newCategoryName.trim()
                                        if (clean.isNotEmpty()) {
                                            pendingNewCategoryName = clean
                                            onCreateCategory(clean, "#3E8EF7")
                                            newCategoryName = ""
                                            showNewCategoryField = false
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showChecklist) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AstraTheme.colors.recessedTrack,
                    border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Subtasks (${subtasks.size})",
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
                                    modifier = Modifier.size(30.dp)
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
                            ElectricTextField(
                                value = newSubtaskText,
                                onValueChange = { newSubtaskText = it },
                                placeholder = { Text("Add step...") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            ElectricButton(
                                text = "Add",
                                onClick = {
                                    val cleaned = newSubtaskText.trim()
                                    if (cleaned.isNotEmpty()) {
                                        subtasks.add(cleaned)
                                        newSubtaskText = ""
                                    }
                                }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = AstraTheme.colors.divider)

            val canSave = title.trim().isNotEmpty()
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                ElectricButton(
                    text = if (editingTask != null) "Save Task" else "Add Task",
                    primaryAccent = true,
                    enabled = canSave,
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
                    }
                )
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
        ElectricDialog(
            onDismissRequest = { showDictationFallbackDialog = false },
            title = { Text("Voice Dictation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "System speech recognizer isn't available on this device. Enter a dictated phrase to preview natural-date parsing:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ElectricTextField(
                        value = dictatedDraft,
                        onValueChange = { dictatedDraft = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Apply Phrase",
                    onClick = {
                        if (dictatedDraft.isNotBlank()) {
                            dateManuallyConfirmed = false
                            title = dictatedDraft.trim()
                        }
                        showDictationFallbackDialog = false
                    }
                )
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
    val today = LocalDate.now()
    var chosenDate by remember {
        mutableStateOf(initialEpochDay?.let { LocalDate.ofEpochDay(it) })
    }
    var displayMonth by remember {
        mutableStateOf(YearMonth.from(chosenDate ?: today))
    }
    var timeEnabled by remember { mutableStateOf(initialMinuteOfDay != null) }
    var selectedHour by remember { mutableIntStateOf((initialMinuteOfDay ?: 18 * 60) / 60) }
    var selectedMinute by remember { mutableIntStateOf((initialMinuteOfDay ?: 0) % 60) }
    var reminderOffset by remember { mutableStateOf(initialReminderOffset) }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Date, Time & Reminder") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val datePresetIndex = when (chosenDate) {
                    today -> 0
                    today.plusDays(1) -> 1
                    today.plusDays(7) -> 2
                    null -> 3
                    else -> null
                }
                AstraSegmentedPicker(
                    options = listOf(0, 1, 2, 3),
                    selectedOption = datePresetIndex,
                    optionLabel = { idx ->
                        when (idx) {
                            0 -> "Today"
                            1 -> "Tomorrow"
                            2 -> "Next Week"
                            else -> "No Date"
                        }
                    },
                    onSelect = { idx ->
                        when (idx) {
                            0 -> {
                                chosenDate = today
                                displayMonth = YearMonth.from(today)
                            }
                            1 -> {
                                chosenDate = today.plusDays(1)
                                displayMonth = YearMonth.from(today.plusDays(1))
                            }
                            2 -> {
                                chosenDate = today.plusDays(7)
                                displayMonth = YearMonth.from(today.plusDays(7))
                            }
                            else -> {
                                chosenDate = null
                                timeEnabled = false
                                reminderOffset = null
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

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
                        ElectricToggle(
                            checked = timeEnabled,
                            onCheckedChange = {
                                timeEnabled = it
                                if (it && reminderOffset == null) reminderOffset = 0
                                if (!it) reminderOffset = null
                            }
                        )
                    }
                    if (timeEnabled) {
                        ElectricWheelTimePicker(
                            hour = selectedHour,
                            minute = selectedMinute,
                            onTimeChanged = { h, m ->
                                selectedHour = h
                                selectedMinute = m
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text("Reminder", style = MaterialTheme.typography.labelLarge)
                    AstraFilterTabs(
                        items = listOf(
                            null to "Off",
                            0 to "At time",
                            10 to "10m before",
                            30 to "30m before",
                            60 to "1h before"
                        ).map { (offset, label) -> AstraFilterTabItem(offset, label) },
                        selectedValue = reminderOffset,
                        onSelect = { reminderOffset = it },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Confirm",
                onClick = {
                    val mins = if (chosenDate != null && timeEnabled) {
                        selectedHour.coerceIn(0, 23) * 60 + selectedMinute.coerceIn(0, 59)
                    } else null
                    onConfirm(chosenDate?.toEpochDay(), mins, if (chosenDate != null) reminderOffset else null)
                }
            )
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

    val today = LocalDate.now()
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
            val highlighted = remember(tasksByEpochDay) {
                tasksByEpochDay.keys.map { LocalDate.ofEpochDay(it) }.toSet()
            }
            ElectricCalendarGrid(
                month = displayedMonth,
                selectedDate = selectedDate,
                highlightedDays = highlighted,
                onSelectDate = onSelectDate,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            )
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

        val calBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = calBottomPadding),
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
                    val prioColor = when (t.priority) {
                        TaskPriority.HIGH -> Color(0xFFEF4444)
                        TaskPriority.MEDIUM -> Color(0xFFF59E0B)
                        TaskPriority.LOW -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    }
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
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable { onToggleTask(t) },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (t.isCompleted) prioColor else Color.Transparent)
                                        .border(1.8.dp, prioColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (t.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Reopen ${t.title}",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp),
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
                                    if (t.reminderAtMillis != null && !t.isCompleted) {
                                        Icon(
                                            Icons.Default.NotificationsActive,
                                            contentDescription = "Reminder set",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                val timePart = t.dueMinuteOfDay?.let { PlannerDateTime.formatTime(it) }
                                val catPart = entry.category?.name
                                val datePart = if (agendaOnlyMode && t.dueEpochDay != null) {
                                    LocalDate.ofEpochDay(t.dueEpochDay).format(DateTimeFormatter.ofPattern("d MMM"))
                                } else null
                                val metaLine = listOfNotNull(timePart ?: "Any time", catPart, datePart).joinToString(" · ")
                                Text(
                                    text = metaLine,
                                    style = MaterialTheme.typography.labelSmall.tabular(),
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
                            IconButton(onClick = { onToggleFlag(t) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = if (t.isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                                    contentDescription = "Toggle flag",
                                    tint = if (t.isFlagged) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}
