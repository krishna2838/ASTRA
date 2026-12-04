package com.astra.app.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.GoalSubTaskEntity
import com.astra.app.data.local.entity.QuickNoteEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskSubTaskEntity
import com.astra.app.data.local.entity.TaskWithDetails
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.data.model.TaskDraftInput
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.TaskSortOption
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.MonthCalendarView
import com.astra.app.ui.components.PlannerInsightsView
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.TaskComposerSheet
import com.astra.app.ui.components.WidgetGalleryScreen
import com.astra.app.ui.components.launchFeedbackComposer
import com.astra.app.ui.components.launchTasksPrintJob
import com.astra.app.ui.components.parseCategoryColor
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.worker.TaskReminderScheduler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.LaunchedEffect
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private enum class PlanSection(val label: String) {
    TASKS("Tasks"),
    CALENDAR("Calendar"),
    MINE("Insights"),
    FOCUS("Focus"),
    GOALS("Goals"),
    WEEK("Week"),
    NOTES("Notes")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlanScreen(
    state: AstraUiState,
    onSaveTaskDraft: (TaskDraftInput) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onToggleTaskFlag: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onToggleTaskSubTask: (TaskSubTaskEntity) -> Unit,
    onBulkCompleteTasks: (List<Long>, Boolean) -> Unit,
    onBulkFlagTasks: (List<Long>, Boolean) -> Unit,
    onBulkMoveTasksCategory: (List<Long>, Long?) -> Unit,
    onBulkDeleteTasks: (List<Long>) -> Unit,
    onCreateTaskCategory: (String, String) -> Unit,
    onRenameTaskCategory: (TaskCategoryEntity, String) -> Unit,
    onDeleteTaskCategory: (Long, Long?) -> Unit,
    onSetTaskSortOption: (TaskSortOption) -> Unit,
    onSetShowTaskSubtasks: (Boolean) -> Unit,
    onDismissTaskReminderBanner: () -> Unit,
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
    onOpenProfile: () -> Unit = {},
    deepLinkRequest: PlannerWidgetUpdater.PlannerDeepLinkRequest? = null,
    onConsumeDeepLink: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var sectionName by rememberSaveable { mutableStateOf(PlanSection.TASKS.name) }
    val section = remember(sectionName) {
        PlanSection.entries.firstOrNull { it.name == sectionName } ?: PlanSection.TASKS
    }
    var showWidgetGallery by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = showWidgetGallery) { showWidgetGallery = false }

    // Module-local preserved planner state (-1L = All)
    var selectedCategoryIdSaved by rememberSaveable { mutableLongStateOf(-1L) }
    val selectedCategoryId = selectedCategoryIdSaved.takeIf { id ->
        id > 0L && state.taskCategories.any { it.id == id }
    }
    var selectedCalendarEpochDay by rememberSaveable {
        mutableLongStateOf(LocalDate.now().toEpochDay())
    }
    val selectedCalendarDate = remember(selectedCalendarEpochDay) {
        LocalDate.ofEpochDay(selectedCalendarEpochDay)
    }

    var searchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectionMode by rememberSaveable { mutableStateOf(false) }
    val selectedTaskIds = remember { mutableStateMapOf<Long, Boolean>() }

    var showMenuDrawerSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var composerSeedDateEpochDay by remember { mutableStateOf<Long?>(null) }
    var editingTask by remember { mutableStateOf<TaskWithDetails?>(null) }

    var showManageCategoriesDialog by remember { mutableStateOf(false) }
    var showTodayReviewDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showFeaturesDialog by remember { mutableStateOf(false) }
    var showBulkCategoryMoveDialog by remember { mutableStateOf(false) }
    var plannerFeedbackNotice by remember { mutableStateOf<String?>(null) }
    var showReminderExplainDialog by remember { mutableStateOf(false) }

    LaunchedEffect(deepLinkRequest?.token, state.tasksWithDetails) {
        val req = deepLinkRequest ?: return@LaunchedEffect
        showWidgetGallery = req.section == "WIDGETS"
        req.section?.let { target ->
            PlanSection.entries.firstOrNull { it.name == target }?.let { matched ->
                sectionName = matched.name
            }
        }
        req.categoryId?.let { catId -> selectedCategoryIdSaved = catId }
        req.calendarEpochDay?.let { calDay -> selectedCalendarEpochDay = calDay }
        if (req.openComposer) {
            editingTask = null
            composerSeedDateEpochDay = req.composerEpochDay
            showComposer = true
            onConsumeDeepLink()
        } else if (req.taskId != null) {
            val found = state.tasksWithDetails.firstOrNull { it.task.id == req.taskId }
            if (found != null) {
                editingTask = found
                composerSeedDateEpochDay = found.task.dueEpochDay
                showComposer = true
                onConsumeDeepLink()
            }
        } else {
            onConsumeDeepLink()
        }
    }

    var notificationsGranted by remember {
        mutableStateOf(TaskReminderScheduler.hasNotificationPermission(context))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsGranted = TaskReminderScheduler.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsGranted = granted && TaskReminderScheduler.hasNotificationPermission(context)
        if (!granted) {
            showReminderExplainDialog = true
        }
    }

    val filteredTasks = remember(
        state.tasksWithDetails,
        selectedCategoryId,
        searchQuery,
        state.taskSortOption
    ) {
        PlannerDateTime.filterAndSort(
            tasks = state.tasksWithDetails,
            selectedCategoryId = selectedCategoryId,
            searchQuery = if (searchActive) searchQuery else "",
            sortOption = state.taskSortOption
        )
    }

    val activeFilterLabel = remember(selectedCategoryId, state.taskCategories, searchActive, searchQuery) {
        val catLabel = state.taskCategories.firstOrNull { it.id == selectedCategoryId }?.name ?: "All"
        if (searchActive && searchQuery.isNotBlank()) "$catLabel (query: \"${searchQuery.trim()}\")"
        else catLabel
    }

    // Shared P07 Overflow Menu composable
    @Composable
    fun PlannerOverflowMenuButton() {
        Box {
            IconButton(onClick = { showOverflowMenu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Task options")
            }
            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { showOverflowMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Select Tasks") },
                    onClick = {
                        showOverflowMenu = false
                        sectionName = PlanSection.TASKS.name
                        selectionMode = !selectionMode
                        selectedTaskIds.clear()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Manage Categories") },
                    onClick = {
                        showOverflowMenu = false
                        showManageCategoriesDialog = true
                    }
                )
                DropdownMenuItem(
                    text = { Text("Today Review") },
                    onClick = {
                        showOverflowMenu = false
                        showTodayReviewDialog = true
                    }
                )
                DropdownMenuItem(
                    text = { Text("Search") },
                    onClick = {
                        showOverflowMenu = false
                        sectionName = PlanSection.TASKS.name
                        searchActive = !searchActive
                        if (!searchActive) searchQuery = ""
                    }
                )
                DropdownMenuItem(
                    text = { Text("Sort by") },
                    onClick = {
                        showOverflowMenu = false
                        showSortDialog = true
                    }
                )
                DropdownMenuItem(
                    text = { Text("Print") },
                    onClick = {
                        showOverflowMenu = false
                        val started = launchTasksPrintJob(
                            context = context,
                            items = filteredTasks,
                            filterLabel = activeFilterLabel,
                            sortOption = state.taskSortOption,
                            showSubtasks = state.showTaskSubtasks
                        )
                        if (!started) {
                            plannerFeedbackNotice = "System Print service is unavailable on this device."
                        }
                    }
                )
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Show Subtask")
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "ASTRA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Switch(
                                checked = state.showTaskSubtasks,
                                onCheckedChange = { onSetShowTaskSubtasks(it) }
                            )
                        }
                    },
                    onClick = { onSetShowTaskSubtasks(!state.showTaskSubtasks) }
                )
                DropdownMenuItem(
                    text = { Text("Feedback") },
                    onClick = {
                        showOverflowMenu = false
                        val launched = launchFeedbackComposer(context)
                        if (!launched) {
                            plannerFeedbackNotice = "No email or share composer app is available."
                        }
                    }
                )
                DropdownMenuItem(
                    text = { Text("ASTRA Planner Features") },
                    onClick = {
                        showOverflowMenu = false
                        showFeaturesDialog = true
                    }
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (showWidgetGallery) {
            WidgetGalleryScreen(
                tasks = state.tasks,
                categories = state.taskCategories,
                onBack = { showWidgetGallery = false },
                onShowMessage = onShowMessage
            )
        } else {
        Column(modifier = Modifier.fillMaxSize()) {
            // De-congested 2-Row Plan Header: Row 1 (Menu + Plan + Avatar), Row 2 (Tasks | Calendar | Insights)
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box {
                            IconButton(onClick = { showMenuDrawerSheet = true }) {
                                Icon(Icons.Default.Menu, contentDescription = "Planner routes menu")
                            }
                            if (!notificationsGranted) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(top = 8.dp, end = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.error)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Plan",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (section != PlanSection.TASKS && section != PlanSection.CALENDAR && section != PlanSection.MINE) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = section.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    ProfileAvatarButton(
                        name = state.profile?.name ?: "A",
                        onClick = onOpenProfile
                    )
                }

                // Equal-weight full-width segmented pill selector
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(PlanSection.TASKS, PlanSection.CALENDAR, PlanSection.MINE).forEach { target ->
                            val selected = section == target
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 38.dp)
                                    .clickable { sectionName = target.name }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = target.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            when (section) {
                PlanSection.TASKS -> {
                    TasksAgendaContent(
                        state = state,
                        filteredTasks = filteredTasks,
                        selectedCategoryId = selectedCategoryId,
                        onSelectCategoryId = { id -> selectedCategoryIdSaved = id ?: -1L },
                        searchActive = searchActive,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        onCloseSearch = {
                            searchActive = false
                            searchQuery = ""
                        },
                        selectionMode = selectionMode,
                        selectedTaskIds = selectedTaskIds,
                        onToggleSelection = { taskId ->
                            val cur = selectedTaskIds[taskId] == true
                            if (cur) selectedTaskIds.remove(taskId) else selectedTaskIds[taskId] = true
                        },
                        onSelectAll = {
                            filteredTasks.forEach { selectedTaskIds[it.task.id] = true }
                        },
                        onExitSelection = {
                            selectionMode = false
                            selectedTaskIds.clear()
                        },
                        onBulkComplete = { completed ->
                            onBulkCompleteTasks(selectedTaskIds.keys.toList(), completed)
                            selectionMode = false
                            selectedTaskIds.clear()
                        },
                        onBulkFlag = { flagged ->
                            onBulkFlagTasks(selectedTaskIds.keys.toList(), flagged)
                            selectionMode = false
                            selectedTaskIds.clear()
                        },
                        onBulkOpenMoveCategory = { showBulkCategoryMoveDialog = true },
                        onBulkDelete = {
                            onBulkDeleteTasks(selectedTaskIds.keys.toList())
                            selectionMode = false
                            selectedTaskIds.clear()
                        },
                        notificationsGranted = notificationsGranted,
                        onClickReminderBanner = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsGranted) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                showReminderExplainDialog = true
                            }
                        },
                        onDismissReminderBanner = onDismissTaskReminderBanner,
                        overflowMenuButton = { PlannerOverflowMenuButton() },
                        onToggleTask = onToggleTask,
                        onToggleFlag = onToggleTaskFlag,
                        onToggleSubTask = onToggleTaskSubTask,
                        onEditTask = { details ->
                            editingTask = details
                            composerSeedDateEpochDay = details.task.dueEpochDay
                            showComposer = true
                        },
                        onDeleteTask = onDeleteTask
                    )
                }

                PlanSection.CALENDAR -> {
                    MonthCalendarView(
                        allTasks = state.tasksWithDetails,
                        categories = state.taskCategories,
                        selectedDate = selectedCalendarDate,
                        onSelectDate = { d -> selectedCalendarEpochDay = d.toEpochDay() },
                        selectedCategoryId = selectedCategoryId,
                        onSelectCategoryId = { id -> selectedCategoryIdSaved = id ?: -1L },
                        showSubtasks = state.showTaskSubtasks,
                        overflowMenuButton = { PlannerOverflowMenuButton() },
                        onToggleTask = onToggleTask,
                        onToggleFlag = onToggleTaskFlag,
                        onToggleSubTask = onToggleTaskSubTask,
                        onEditTask = { details ->
                            editingTask = details
                            composerSeedDateEpochDay = details.task.dueEpochDay
                            showComposer = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                PlanSection.MINE -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 24.dp)
                    ) {
                        PlannerInsightsView(
                            tasks = state.tasks,
                            focusSessions = state.focusSessions,
                            onOpenWidgetGallery = { showWidgetGallery = true }
                        )
                    }
                }

                PlanSection.FOCUS -> FocusTimerContent(
                    state = state,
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

        // P01 / P03 Floating '+' button to launch Task Composer
        if (!showWidgetGallery && (section == PlanSection.TASKS || section == PlanSection.CALENDAR)) {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    composerSeedDateEpochDay = if (section == PlanSection.CALENDAR) {
                        selectedCalendarDate.toEpochDay()
                    } else {
                        null
                    }
                    showComposer = true
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 18.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create task")
            }
        }
    }

    // P02 Task Composer (create or edit)
    if (showComposer) {
        TaskComposerSheet(
            categories = state.taskCategories,
            initialCategoryId = selectedCategoryId,
            initialDueEpochDay = composerSeedDateEpochDay,
            editingTask = editingTask,
            onSave = { draft ->
                onSaveTaskDraft(draft)
                showComposer = false
                editingTask = null
            },
            onDismiss = {
                showComposer = false
                editingTask = null
            }
        )
    }

    // ≡ Planner Routes Sheet (Tasks, Calendar, Focus, Goals, Week, Notes)
    if (showMenuDrawerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuDrawerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Planner Sections",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                listOf(
                    PlanSection.TASKS to "Grouped agenda, categories, filters & print",
                    PlanSection.CALENDAR to "Month grid & selected-day task agenda",
                    PlanSection.MINE to "Completed/pending overview, heatmap, donut & focus",
                    PlanSection.FOCUS to "Pomodoro focus timer & session history",
                    PlanSection.GOALS to "Long-term goals & milestone sub-tasks",
                    PlanSection.WEEK to "7-day overview with workouts, habits & tasks",
                    PlanSection.NOTES to "Pinned quick notes & brain dump"
                ).forEach { (item, sub) ->
                    Surface(
                        onClick = {
                            sectionName = item.name
                            showWidgetGallery = false
                            showMenuDrawerSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (section == item && !showWidgetGallery) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (section == item && !showWidgetGallery) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Surface(
                    onClick = {
                        showWidgetGallery = true
                        showMenuDrawerSheet = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (showWidgetGallery) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Text(
                            text = "Widget Gallery",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Preview & pin Home Screen widgets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showManageCategoriesDialog) {
        ManageCategoriesDialog(
            categories = state.taskCategories,
            onCreateCategory = onCreateTaskCategory,
            onRenameCategory = onRenameTaskCategory,
            onDeleteCategory = onDeleteTaskCategory,
            onDismiss = { showManageCategoriesDialog = false }
        )
    }

    if (showTodayReviewDialog) {
        TodayReviewDialog(
            allTasks = state.tasksWithDetails,
            onToggleTask = onToggleTask,
            onDismiss = { showTodayReviewDialog = false }
        )
    }

    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text("Sort Tasks by") },
            text = {
                Column {
                    TaskSortOption.entries.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetTaskSortOption(option)
                                    showSortDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.taskSortOption == option,
                                onClick = {
                                    onSetTaskSortOption(option)
                                    showSortDialog = false
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(option.label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) { Text("Done") }
            }
        )
    }

    if (showBulkCategoryMoveDialog) {
        AlertDialog(
            onDismissRequest = { showBulkCategoryMoveDialog = false },
            title = { Text("Move Selected Tasks") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            onBulkMoveTasksCategory(selectedTaskIds.keys.toList(), null)
                            showBulkCategoryMoveDialog = false
                            selectionMode = false
                            selectedTaskIds.clear()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Uncategorized") }
                    state.taskCategories.forEach { cat ->
                        TextButton(
                            onClick = {
                                onBulkMoveTasksCategory(selectedTaskIds.keys.toList(), cat.id)
                                showBulkCategoryMoveDialog = false
                                selectionMode = false
                                selectedTaskIds.clear()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(cat.name) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBulkCategoryMoveDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showReminderExplainDialog) {
        AlertDialog(
            onDismissRequest = { showReminderExplainDialog = false },
            title = { Text("Task Reminder Settings") },
            text = {
                Text(
                    text = if (!notificationsGranted) {
                        "Notifications permission is currently disabled, so scheduled task reminders cannot alert you until enabled in App Settings. ASTRA uses WorkManager for battery-friendly reminders (delivery may vary slightly under OS Doze mode)."
                    } else {
                        "Notifications are enabled. ASTRA schedules one uniquely keyed WorkManager reminder per task. Under battery optimization / Doze, OS delivery may be slightly delayed."
                    }
                )
            },
            confirmButton = {
                Button(onClick = {
                    showReminderExplainDialog = false
                    openAppNotificationSettings(context)
                }) { Text("Open Notification Settings") }
            },
            dismissButton = {
                TextButton(onClick = { showReminderExplainDialog = false }) { Text("Close") }
            }
        )
    }

    if (showFeaturesDialog) {
        AlertDialog(
            onDismissRequest = { showFeaturesDialog = false },
            title = { Text("ASTRA Planner Features") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("All planner features are included locally for free in ASTRA:")
                    Text("• Natural-date parsing & voice phrase capture")
                    Text("• Subtask checklists & inline task expansion")
                    Text("• Custom categories with safe reassignment")
                    Text("• Month calendar, Today Review, Search & Sort")
                    Text("• Bulk edit, System Print export & local reminders")
                }
            },
            confirmButton = {
                Button(onClick = { showFeaturesDialog = false }) { Text("Got it") }
            }
        )
    }

    if (plannerFeedbackNotice != null) {
        AlertDialog(
            onDismissRequest = { plannerFeedbackNotice = null },
            title = { Text("Planner Notice") },
            text = { Text(plannerFeedbackNotice!!) },
            confirmButton = {
                TextButton(onClick = { plannerFeedbackNotice = null }) { Text("OK") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasksAgendaContent(
    state: AstraUiState,
    filteredTasks: List<TaskWithDetails>,
    selectedCategoryId: Long?,
    onSelectCategoryId: (Long?) -> Unit,
    searchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    selectionMode: Boolean,
    selectedTaskIds: Map<Long, Boolean>,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onExitSelection: () -> Unit,
    onBulkComplete: (Boolean) -> Unit,
    onBulkFlag: (Boolean) -> Unit,
    onBulkOpenMoveCategory: () -> Unit,
    onBulkDelete: () -> Unit,
    notificationsGranted: Boolean,
    onClickReminderBanner: () -> Unit,
    onDismissReminderBanner: () -> Unit,
    overflowMenuButton: @Composable () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onToggleFlag: (TaskEntity) -> Unit,
    onToggleSubTask: (TaskSubTaskEntity) -> Unit,
    onEditTask: (TaskWithDetails) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    val hasScheduledReminders = remember(state.tasks) {
        state.tasks.any { !it.isCompleted && it.reminderAtMillis != null }
    }
    val showReminderBanner = (!notificationsGranted || hasScheduledReminders) && !state.taskReminderBannerDismissed

    // Group tasks cleanly matching P01 collapsible sections
    val pending = remember(filteredTasks) { filteredTasks.filter { !it.task.isCompleted } }
    val completed = remember(filteredTasks) { filteredTasks.filter { it.task.isCompleted } }

    val overdueList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay != null && it.task.dueEpochDay < today }
    }
    val todayList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay == today }
    }
    val tomorrowList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay == today + 1 }
    }
    val futureList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay != null && it.task.dueEpochDay > today + 1 }
    }
    val undatedList = remember(pending) {
        pending.filter { it.task.dueEpochDay == null }
    }

    val collapsedGroups = remember { mutableStateMapOf<String, Boolean>() }

    Column(modifier = Modifier.fillMaxSize()) {
        // P01 Horizontally scrollable Category Pill Bar + non-colliding Trailing Overflow Menu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onSelectCategoryId(null) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        label = { Text("All") }
                    )
                }
                items(state.taskCategories, key = { "cat_pill_${it.id}" }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { onSelectCategoryId(cat.id) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        label = { Text(cat.name) }
                    )
                }
            }
            overflowMenuButton()
        }

        // P01 Conditional Blue Reminder Banner
        if (showReminderBanner) {
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onClickReminderBanner)
                        .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (!notificationsGranted) {
                            "Notifications blocked — reminders will not alert. Check your reminder settings."
                        } else {
                            "Reminders may be delayed. Check your reminder settings."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissReminderBanner) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Dismiss reminder banner",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }

        // P07 Live Search Bar (when active)
        if (searchActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search tasks, categories, notes...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = onCloseSearch) {
                            Icon(Icons.Default.Close, contentDescription = "Close search")
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // P07 Bulk Edit Action Bar (when Select Tasks active)
        if (selectionMode) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${selectedTaskIds.count { it.value }} selected",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            TextButton(onClick = onSelectAll) { Text("Select All") }
                            TextButton(onClick = onExitSelection) { Text("Done") }
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onBulkComplete(true) },
                            enabled = selectedTaskIds.isNotEmpty()
                        ) { Text("Complete") }
                        OutlinedButton(
                            onClick = { onBulkFlag(true) },
                            enabled = selectedTaskIds.isNotEmpty()
                        ) { Text("Flag") }
                        OutlinedButton(
                            onClick = onBulkOpenMoveCategory,
                            enabled = selectedTaskIds.isNotEmpty()
                        ) { Text("Category") }
                        OutlinedButton(
                            onClick = onBulkDelete,
                            enabled = selectedTaskIds.isNotEmpty(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Delete") }
                    }
                }
            }
        }

        val groups = listOf(
            "Overdue" to overdueList,
            "Today" to todayList,
            "Tomorrow" to tomorrowList,
            "Future" to futureList,
            "No Due Date" to undatedList,
            "Completed" to completed
        ).filter { it.second.isNotEmpty() }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (groups.isEmpty()) {
                item {
                    BentoCard(
                        cornerRadius = 18.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (searchActive && searchQuery.isNotBlank()) {
                                "No tasks matched \"${searchQuery.trim()}\"."
                            } else {
                                "No tasks in this category yet. Tap + to create one."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                groups.forEach { (groupName, groupItems) ->
                    val isCollapsed = collapsedGroups[groupName] == true
                    item(key = "header_$groupName") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { collapsedGroups[groupName] = !isCollapsed }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$groupName (${groupItems.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (groupName == "Overdue") {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (isCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                contentDescription = if (isCollapsed) "Expand $groupName" else "Collapse $groupName",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (!isCollapsed) {
                        items(groupItems, key = { "task_row_${it.task.id}" }) { entry ->
                            PlannerTaskRowCard(
                                entry = entry,
                                showSubtasks = state.showTaskSubtasks,
                                selectionMode = selectionMode,
                                isSelected = selectedTaskIds[entry.task.id] == true,
                                onToggleSelect = { onToggleSelection(entry.task.id) },
                                onToggleTask = { onToggleTask(entry.task) },
                                onToggleFlag = { onToggleFlag(entry.task) },
                                onToggleSubTask = onToggleSubTask,
                                onClickRow = {
                                    if (selectionMode) onToggleSelection(entry.task.id)
                                    else onEditTask(entry)
                                },
                                onDeleteTask = { onDeleteTask(entry.task) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerTaskRowCard(
    entry: TaskWithDetails,
    showSubtasks: Boolean,
    selectionMode: Boolean,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onToggleTask: () -> Unit,
    onToggleFlag: () -> Unit,
    onToggleSubTask: (TaskSubTaskEntity) -> Unit,
    onClickRow: () -> Unit,
    onDeleteTask: () -> Unit
) {
    val task = entry.task
    val schedText = remember(task.dueEpochDay, task.dueMinuteOfDay) {
        PlannerDateTime.formatTaskSchedule(task.dueEpochDay, task.dueMinuteOfDay)
    }

    BentoCard(
        cornerRadius = 16.dp,
        contentPadding = 12.dp,
        onClick = onClickRow,
        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else AstraTheme.colors.divider,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() }
                )
            } else {
                IconButton(
                    onClick = onToggleTask,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (task.isCompleted) "Reopen ${task.title}" else "Complete ${task.title}",
                        tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (schedText.isNotBlank()) {
                        Text(
                            text = schedText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (task.reminderAtMillis != null && !task.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = "Reminder scheduled",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    if (entry.category != null) {
                        val catColor = parseCategoryColor(entry.category.colorHex, MaterialTheme.colorScheme.primary)
                        Text(
                            text = entry.category.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = catColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (entry.subtasks.isNotEmpty()) {
                        val doneSubs = entry.subtasks.count { it.isCompleted }
                        Text(
                            text = "$doneSubs/${entry.subtasks.size} steps",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showSubtasks && entry.subtasks.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        entry.subtasks.sortedBy { it.position }.forEach { sub ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleSubTask(sub) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (sub.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Toggle step ${sub.title}",
                                    tint = if (sub.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = sub.title,
                                    style = MaterialTheme.typography.bodySmall,
                                    textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else null,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onToggleFlag,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = if (task.isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                    contentDescription = if (task.isFlagged) "Unflag ${task.title}" else "Flag ${task.title}",
                    tint = if (task.isFlagged) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (task.isCompleted) {
                IconButton(
                    onClick = onDeleteTask,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete ${task.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ManageCategoriesDialog(
    categories: List<TaskCategoryEntity>,
    onCreateCategory: (String, String) -> Unit,
    onRenameCategory: (TaskCategoryEntity, String) -> Unit,
    onDeleteCategory: (Long, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var renamingCat by remember { mutableStateOf<TaskCategoryEntity?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deletingCat by remember { mutableStateOf<TaskCategoryEntity?>(null) }
    var reassignTargetId by remember { mutableStateOf<Long?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Categories") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("New category name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(onClick = {
                        if (newName.isNotBlank()) {
                            onCreateCategory(newName.trim(), "#006AB9")
                            newName = ""
                        }
                    }) { Text("Add") }
                }

                HorizontalDivider(color = AstraTheme.colors.divider)

                categories.forEach { cat ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            IconButton(onClick = {
                                renamingCat = cat
                                renameText = cat.name
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Rename ${cat.name}", modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                deletingCat = cat
                                reassignTargetId = categories.firstOrNull { it.id != cat.id }?.id
                            }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete ${cat.name}", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )

    if (renamingCat != null) {
        AlertDialog(
            onDismissRequest = { renamingCat = null },
            title = { Text("Rename Category") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (renameText.isNotBlank()) {
                        onRenameCategory(renamingCat!!, renameText.trim())
                    }
                    renamingCat = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renamingCat = null }) { Text("Cancel") }
            }
        )
    }

    if (deletingCat != null) {
        val target = deletingCat!!
        val remaining = categories.filter { it.id != target.id }
        AlertDialog(
            onDismissRequest = { deletingCat = null },
            title = { Text("Delete \"${target.name}\"?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Choose where to reassign tasks currently in \"${target.name}\":")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { reassignTargetId = null },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = reassignTargetId == null, onClick = { reassignTargetId = null })
                        Text("Uncategorized")
                    }
                    remaining.forEach { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { reassignTargetId = cat.id },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = reassignTargetId == cat.id, onClick = { reassignTargetId = cat.id })
                            Text(cat.name)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(target.id, reassignTargetId)
                        deletingCat = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text("Delete & Reassign") }
            },
            dismissButton = {
                TextButton(onClick = { deletingCat = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TodayReviewDialog(
    allTasks: List<TaskWithDetails>,
    onToggleTask: (TaskEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    val zone = ZoneId.systemDefault()
    val dueToday = allTasks.filter { !it.task.isCompleted && it.task.dueEpochDay == today }
    val overdue = allTasks.filter { !it.task.isCompleted && it.task.dueEpochDay != null && it.task.dueEpochDay < today }
    val flagged = allTasks.filter { !it.task.isCompleted && it.task.isFlagged }
    val completedToday = allTasks.filter { entry ->
        val c = entry.task.completedAt
        entry.task.isCompleted && c != null &&
            Instant.ofEpochMilli(c).atZone(zone).toLocalDate().toEpochDay() == today
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Today Review") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Due today: ${dueToday.size} · Overdue: ${overdue.size} · Flagged: ${flagged.size} · Completed today: ${completedToday.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                val highlightList = (overdue + dueToday + flagged).distinctBy { it.task.id }
                if (highlightList.isEmpty()) {
                    Text("All clear for today!", style = MaterialTheme.typography.bodyMedium)
                } else {
                    highlightList.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTask(entry.task) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (entry.task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = entry.task.title,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun FocusTimerContent(
    state: AstraUiState,
    onStartFocus: (Int, String, Boolean) -> Unit,
    onStopFocus: () -> Unit,
    onDeleteFocusSession: (FocusSessionEntity) -> Unit
) {
    var focusLabel by remember { mutableStateOf("Deep Focus") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            BentoCard(
                containerColor = if (state.focusRunning) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

        if (state.focusSessions.isNotEmpty()) {
            item {
                Text("Focus Session History", style = MaterialTheme.typography.titleMedium)
            }
            items(state.focusSessions.take(8), key = { "focus_${it.id}" }) { session ->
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
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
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

                BentoCard(
                    cornerRadius = 20.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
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

            BentoCard(
                cornerRadius = 18.dp,
                contentPadding = 14.dp,
                containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            BentoCard(
                cornerRadius = 20.dp,
                contentPadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            BentoCard(
                cornerRadius = 18.dp,
                contentPadding = 14.dp,
                containerColor = if (note.isPinned) {
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

private fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
