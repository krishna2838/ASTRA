package com.astra.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.GoalSubTaskEntity
import com.astra.app.data.local.entity.QuickNoteEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.TaskPriority
import com.astra.app.ui.AstraUiState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private enum class PlanSection(val label: String) {
    TASKS_FOCUS("Tasks"),
    GOALS("Goals"),
    WEEK("Week"),
    NOTES("Notes")
}

@Composable
fun PlanScreen(
    state: AstraUiState,
    onAddTask: (String, TaskPriority, Long?) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onStartFocus: (Int, String, Boolean) -> Unit,
    onStopFocus: () -> Unit,
    onDeleteFocusSession: (FocusSessionEntity) -> Unit,
    onAddGoal: (String, GoalCategory, Long?, String, List<String>) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onAddGoalSubTask: (Long, String) -> Unit,
    onToggleGoalSubTask: (GoalSubTaskEntity) -> Unit,
    onDeleteGoalSubTask: (GoalSubTaskEntity) -> Unit,
    onAddQuickNote: (String) -> Unit,
    onTogglePinNote: (QuickNoteEntity) -> Unit,
    onDeleteQuickNote: (QuickNoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var section by rememberSaveable { mutableStateOf(PlanSection.TASKS_FOCUS) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text("Life & Productivity", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(10.dp))
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                PlanSection.entries.forEachIndexed { idx, item ->
                    SegmentedButton(
                        selected = section == item,
                        onClick = { section = item },
                        shape = SegmentedButtonDefaults.itemShape(idx, PlanSection.entries.size),
                        label = { Text(item.label) }
                    )
                }
            }
        }

        when (section) {
            PlanSection.TASKS_FOCUS -> TasksAndFocusContent(
                state = state,
                onAddTask = onAddTask,
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onStartFocus = onStartFocus,
                onStopFocus = onStopFocus,
                onDeleteFocusSession = onDeleteFocusSession
            )
            PlanSection.GOALS -> GoalsContent(
                state = state,
                onAddGoal = onAddGoal,
                onDeleteGoal = onDeleteGoal,
                onAddGoalSubTask = onAddGoalSubTask,
                onToggleGoalSubTask = onToggleGoalSubTask,
                onDeleteGoalSubTask = onDeleteGoalSubTask
            )
            PlanSection.WEEK -> WeeklyPlannerContent(state = state)
            PlanSection.NOTES -> BrainDumpContent(
                state = state,
                onAddQuickNote = onAddQuickNote,
                onTogglePinNote = onTogglePinNote,
                onDeleteQuickNote = onDeleteQuickNote
            )
        }
    }
}

@Composable
private fun TasksAndFocusContent(
    state: AstraUiState,
    onAddTask: (String, TaskPriority, Long?) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onStartFocus: (Int, String, Boolean) -> Unit,
    onStopFocus: () -> Unit,
    onDeleteFocusSession: (FocusSessionEntity) -> Unit
) {
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var focusLabel by remember { mutableStateOf("Deep Focus") }

    val sortedTasks = remember(state.tasks) {
        state.tasks.sortedWith(
            compareBy<TaskEntity> { it.isCompleted }
                .thenBy { it.priority.sortOrder }
                .thenBy { it.dueEpochDay ?: Long.MAX_VALUE }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Pomodoro Focus Timer Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (state.focusRunning) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Focus Timer (Pomodoro)", style = MaterialTheme.typography.titleLarge)
                        }
                        if (state.focusSessions.isNotEmpty()) {
                            val totalMin = state.focusSessions.sumOf { it.durationMinutes }
                            Text(
                                text = "${totalMin}m total",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (state.focusRunning || state.focusRemainingSec > 0) {
                        val mins = state.focusRemainingSec / 60
                        val secs = state.focusRemainingSec % 60
                        val progress = if (state.focusTotalSec > 0) {
                            1f - (state.focusRemainingSec.toFloat() / state.focusTotalSec.toFloat())
                        } else 0f

                        Text(
                            text = "${state.focusLabel} • ${mins}:${secs.toString().padStart(2, '0')}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        LinearProgressIndicator(
                            progress = { progress.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        OutlinedButton(onClick = onStopFocus) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Stop Session")
                        }
                    } else {
                        OutlinedTextField(
                            value = focusLabel,
                            onValueChange = { focusLabel = it },
                            label = { Text("Focus on...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onStartFocus(25, focusLabel, false) },
                                modifier = Modifier.weight(1f)
                            ) { Text("25m") }
                            FilledTonalButton(
                                onClick = { onStartFocus(45, focusLabel, false) },
                                modifier = Modifier.weight(1f)
                            ) { Text("45m") }
                            OutlinedButton(
                                onClick = { onStartFocus(5, "Short Break", true) },
                                modifier = Modifier.weight(1f)
                            ) { Text("5m Break") }
                        }
                    }
                }
            }
        }

        // Tasks Header + Add
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val openCount = sortedTasks.count { !it.isCompleted }
                Text("Tasks ($openCount open)", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { showAddTaskDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(" Task")
                }
            }
        }

        if (sortedTasks.isEmpty()) {
            item {
                Text(
                    text = "No tasks yet. Add priorities and due dates to stay organized alongside your workouts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(sortedTasks, key = { it.id }) { task ->
                val dueLabel = task.dueEpochDay?.let { day ->
                    val today = LocalDate.now().toEpochDay()
                    when (day) {
                        today -> "Today"
                        today + 1 -> "Tomorrow"
                        else -> LocalDate.ofEpochDay(day).format(DateTimeFormatter.ofPattern("d MMM"))
                    }
                } ?: "No due date"

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleTask(task) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = "Toggle task",
                                tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                                )
                                Text(
                                    text = "${task.priority.label} priority • $dueLabel",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (task.priority == TaskPriority.HIGH && !task.isCompleted) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteTask(task) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete task")
                        }
                    }
                }
            }
        }

        // Recent Focus History
        if (state.focusSessions.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text("Focus Session History", style = MaterialTheme.typography.titleMedium)
            }
            items(state.focusSessions.take(8), key = { it.id }) { session ->
                val dateStr = LocalDate.ofEpochDay(session.dateEpochDay)
                    .format(DateTimeFormatter.ofPattern("d MMM"))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(session.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "$dateStr • ${session.durationMinutes} min",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteFocusSession(session) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete focus log")
                        }
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onAdd = { title, priority, due ->
                onAddTask(title, priority, due)
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
private fun GoalsContent(
    state: AstraUiState,
    onAddGoal: (String, GoalCategory, Long?, String, List<String>) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onAddGoalSubTask: (Long, String) -> Unit,
    onToggleGoalSubTask: (GoalSubTaskEntity) -> Unit,
    onDeleteGoalSubTask: (GoalSubTaskEntity) -> Unit
) {
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var addSubTaskForGoalId by remember { mutableStateOf<Long?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Goals & Milestones", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Projects, hackathons, fitness targets, or college submissions broken into sub-tasks.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { showAddGoalDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text(" Goal")
                }
            }
        }

        if (state.goals.isEmpty()) {
            item {
                Text(
                    text = "No goals yet. Create one and break it into actionable sub-tasks.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.goals, key = { it.id }) { goal ->
                val subTasks = state.goalSubTasks.filter { it.goalId == goal.id }
                val done = subTasks.count { it.isCompleted }
                val progress = if (subTasks.isNotEmpty()) done.toFloat() / subTasks.size.toFloat() else 0f

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    val targetText = goal.targetEpochDay?.let {
                                        " • Due ${LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("d MMM"))}"
                                    } ?: ""
                                    Text(
                                        text = "${goal.category.label}$targetText",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteGoal(goal) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete goal")
                            }
                        }

                        if (goal.notes.isNotBlank()) {
                            Text(goal.notes, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("$done / ${subTasks.size} sub-tasks", style = MaterialTheme.typography.labelMedium)
                            TextButton(onClick = { addSubTaskForGoalId = goal.id }) {
                                Text("+ Sub-task")
                            }
                        }

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        if (subTasks.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            subTasks.forEach { sub ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleGoalSubTask(sub) }
                                        .padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = if (sub.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (sub.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = sub.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else null
                                        )
                                    }
                                    IconButton(onClick = { onDeleteGoalSubTask(sub) }) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete sub-task", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGoalDialog) {
        AddGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onAdd = { title, category, targetDay, notes, subs ->
                onAddGoal(title, category, targetDay, notes, subs)
                showAddGoalDialog = false
            }
        )
    }

    if (addSubTaskForGoalId != null) {
        val goalId = addSubTaskForGoalId!!
        var subTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { addSubTaskForGoalId = null },
            title = { Text("Add Sub-Task") },
            text = {
                OutlinedTextField(
                    value = subTitle,
                    onValueChange = { subTitle = it },
                    label = { Text("Milestone / Step") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (subTitle.isNotBlank()) {
                        onAddGoalSubTask(goalId, subTitle)
                        addSubTaskForGoalId = null
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { addSubTaskForGoalId = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun WeeklyPlannerContent(state: AstraUiState) {
    val today = LocalDate.now().toEpochDay()
    val days = remember(today) { (-2L..4L).map { today + it } }
    val fmt = DateTimeFormatter.ofPattern("EEE, d MMM")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Weekly Planning View", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Workouts, tasks, and habits together across your week",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(days) { day ->
            val dateStr = LocalDate.ofEpochDay(day).format(fmt)
            val isToday = day == today
            val dayWorkouts = state.workoutSessions.filter { it.dateEpochDay == day }
            val dayTasks = state.tasks.filter { it.dueEpochDay == day }
            val habitsLabel = "${state.habitStats.count { it.completedToday && isToday }}/${state.habitStats.size} habits"

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isToday) "$dateStr (Today)" else dateStr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (isToday) {
                            Text(habitsLabel, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    val workoutText = if (dayWorkouts.isNotEmpty()) {
                        "Workouts: ${dayWorkouts.joinToString { it.title }}"
                    } else {
                        "Workouts: None scheduled/logged"
                    }
                    Text(workoutText, style = MaterialTheme.typography.bodyMedium)

                    if (dayTasks.isNotEmpty()) {
                        dayTasks.forEach { t ->
                            Text(
                                text = "• [${t.priority.label}] ${t.title}" + if (t.isCompleted) " ✓" else "",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        Text(
                            text = "Tasks: Clear",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrainDumpContent(
    state: AstraUiState,
    onAddQuickNote: (String) -> Unit,
    onTogglePinNote: (QuickNoteEntity) -> Unit,
    onDeleteQuickNote: (QuickNoteEntity) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Quick Notes / Brain Dump", style = MaterialTheme.typography.titleLarge)
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Capture a quick idea, reminder, or thought...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (draft.isNotBlank()) {
                                onAddQuickNote(draft)
                                draft = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Note") }
                }
            }
        }

        items(state.quickNotes, key = { it.id }) { note ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (note.isPinned) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Row {
                        IconButton(onClick = { onTogglePinNote(note) }) {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = "Pin note",
                                tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteQuickNote(note) }) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete note")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (String, TaskPriority, Long?) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var dueDay by remember { mutableStateOf<Long?>(today) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Priority", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.label) }
                        )
                    }
                }
                Text("Due Date", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = dueDay == today, onClick = { dueDay = today }, label = { Text("Today") })
                    FilterChip(selected = dueDay == today + 1, onClick = { dueDay = today + 1 }, label = { Text("Tomorrow") })
                    FilterChip(selected = dueDay == null, onClick = { dueDay = null }, label = { Text("Anytime") })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) onAdd(title, priority, dueDay)
            }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddGoalDialog(
    onDismiss: () -> Unit,
    onAdd: (String, GoalCategory, Long?, String, List<String>) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(GoalCategory.CAREER) }
    var targetOffsetDays by remember { mutableStateOf<Long?>(14L) }
    var notes by remember { mutableStateOf("") }
    var subTasksText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Goal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Title") },
                    placeholder = { Text("e.g. Ship Hackathon MVP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GoalCategory.entries.forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c.label) }
                        )
                    }
                }
                Text("Target Window", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = targetOffsetDays == 7L, onClick = { targetOffsetDays = 7L }, label = { Text("1 Week") })
                    FilterChip(selected = targetOffsetDays == 14L, onClick = { targetOffsetDays = 14L }, label = { Text("2 Weeks") })
                    FilterChip(selected = targetOffsetDays == 30L, onClick = { targetOffsetDays = 30L }, label = { Text("30 Days") })
                    FilterChip(selected = targetOffsetDays == null, onClick = { targetOffsetDays = null }, label = { Text("Open") })
                }
                OutlinedTextField(
                    value = subTasksText,
                    onValueChange = { subTasksText = it },
                    label = { Text("Initial Sub-tasks (comma separated)") },
                    placeholder = { Text("Design schema, Build UI, Test") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Why this matters (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank()) {
                    val subs = subTasksText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onAdd(title, category, targetOffsetDays?.let { today + it }, notes, subs)
                }
            }) { Text("Create Goal") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
