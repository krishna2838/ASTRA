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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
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
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.GoalSubTaskEntity
import com.astra.app.data.local.entity.HabitEntity
import com.astra.app.data.local.entity.QuickNoteEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.TaskSubTaskEntity
import com.astra.app.data.local.entity.TaskWithDetails
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskDraftInput
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.TaskSortOption
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraAiLogoButton
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.MonthCalendarView
import com.astra.app.ui.components.PlannerInsightsView
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.TaskComposerSheet
import com.astra.app.ui.components.WidgetGalleryScreen
import com.astra.app.ui.components.parseCategoryColor
import com.astra.app.ui.electric.AstraActionTag
import com.astra.app.ui.electric.AstraFilterTabItem
import com.astra.app.ui.electric.AstraFilterTabs
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckbox
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.electricWell
import com.astra.app.ui.theme.tabular
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSwipeRow
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import kotlin.math.roundToInt
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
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
    HABITS("Habits"),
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
    onRestoreTask: (TaskEntity) -> Unit = onToggleTask,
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
    onAddHabit: (String, RoutineTime, String) -> Unit = { _, _, _ -> },
    onDeleteHabit: (HabitEntity) -> Unit = {},
    onToggleHabit: (Long) -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenAiCoach: (() -> Unit)? = null,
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

    var showMenuDrawerSheet by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showComposer by remember { mutableStateOf(false) }
    var composerSeedDateEpochDay by remember { mutableStateOf<Long?>(null) }
    var editingTask by remember { mutableStateOf<TaskWithDetails?>(null) }

    var showManageCategoriesDialog by remember { mutableStateOf(false) }
    var showSortDialog by remember { mutableStateOf(false) }
    var showReminderExplainDialog by remember { mutableStateOf(false) }
    var undoNotice by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }

    LaunchedEffect(undoNotice) {
        if (undoNotice != null) {
            kotlinx.coroutines.delay(4000)
            undoNotice = null
        }
    }

    fun performToggleWithUndo(entry: TaskWithDetails) {
        val original = entry.task
        val wasDone = original.isCompleted
        onToggleTask(original)
        val label = if (wasDone) "Reopened \"${original.title}\"" else "Completed \"${original.title}\""
        undoNotice = label to {
            onRestoreTask(original)
        }
    }

    fun performDeleteWithUndo(entry: TaskWithDetails) {
        val snapshot = entry.task
        val subTitles = entry.subtasks.sortedBy { it.position }.map { it.title }
        onDeleteTask(snapshot)
        undoNotice = "Deleted \"${snapshot.title}\"" to {
            onSaveTaskDraft(
                TaskDraftInput(
                    editingTaskId = null,
                    title = snapshot.title,
                    priority = snapshot.priority,
                    categoryId = snapshot.categoryId,
                    dueEpochDay = snapshot.dueEpochDay,
                    dueMinuteOfDay = snapshot.dueMinuteOfDay,
                    isFlagged = snapshot.isFlagged,
                    reminderOffsetMinutes = snapshot.reminderOffsetMinutes,
                    notes = snapshot.notes,
                    parentTaskId = snapshot.parentTaskId,
                    subtasks = subTitles
                )
            )
        }
    }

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
                if (req.categoryId == null) {
                    selectedCategoryIdSaved = found.task.categoryId ?: -1L
                }
                editingTask = found
                composerSeedDateEpochDay = found.task.dueEpochDay
                showComposer = true
                onConsumeDeepLink()
            } else if (!state.isLoading) {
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

    // Clean rounded 4-item Overflow Menu
    @Composable
    fun PlannerOverflowMenuButton() {
        Box {
            IconButton(onClick = { showOverflowMenu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Task options")
            }
            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { showOverflowMenu = false },
                shape = RoundedCornerShape(16.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    text = { Text(if (searchActive) "Hide Search" else "Search") },
                    onClick = {
                        showOverflowMenu = false
                        sectionName = PlanSection.TASKS.name
                        searchActive = !searchActive
                        if (!searchActive) searchQuery = ""
                    }
                )
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    text = { Text("Sort by") },
                    onClick = {
                        showOverflowMenu = false
                        showSortDialog = true
                    }
                )
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    text = { Text("Manage Categories") },
                    onClick = {
                        showOverflowMenu = false
                        showManageCategoriesDialog = true
                    }
                )
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Checklist,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp)
                        )
                    },
                    text = { Text("Show Subtasks") },
                    trailingIcon = {
                        ElectricToggle(
                            checked = state.showTaskSubtasks,
                            onCheckedChange = { onSetShowTaskSubtasks(it) },
                            accessibilityLabel = "Show Subtasks"
                        )
                    },
                    onClick = { onSetShowTaskSubtasks(!state.showTaskSubtasks) }
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (showWidgetGallery) {
            val targets = state.targets
            val calLeft = ((targets?.calorieTarget ?: 2000) - state.totalCalories).coerceAtLeast(0)
            val protLeft = ((targets?.proteinTargetG ?: 150) - state.totalProteinG.roundToInt()).coerceAtLeast(0)
            val waterTarget = targets?.waterTargetMl ?: 3000
            val readinessLabel = when (state.readiness.tier) {
                com.astra.app.data.model.ReadinessTier.PEAK -> "Peak"
                com.astra.app.data.model.ReadinessTier.STEADY -> "Steady"
                com.astra.app.data.model.ReadinessTier.RECOVERY -> "Recovery"
            }
            WidgetGalleryScreen(
                tasks = state.tasks,
                categories = state.taskCategories,
                waterMl = state.totalWaterMl,
                waterTargetMl = waterTarget,
                caloriesLeft = calLeft,
                proteinLeftG = protLeft,
                readinessScore = state.readiness.score,
                readinessLabel = if (state.readiness.hasAnyRealData) readinessLabel else "Score",
                onBack = { showWidgetGallery = false },
                onShowMessage = onShowMessage
            )
        } else {
        Column(modifier = Modifier.fillMaxSize()) {
            val primarySections = listOf(PlanSection.TASKS, PlanSection.HABITS, PlanSection.CALENDAR, PlanSection.MINE)
            ElectricTopBar(
                title = if (section in primarySections) {
                    "Plan"
                } else {
                    "Plan · ${section.label}"
                },
                navigationIcon = {
                    ElectricIconButton(
                        icon = Icons.Default.Menu,
                        contentDescription = "Planner routes menu",
                        badgeDot = !notificationsGranted,
                        onClick = { showMenuDrawerSheet = true }
                    )
                },
                actions = {
                    if (onOpenAiCoach != null) {
                        AstraAiLogoButton(onClick = onOpenAiCoach)
                    }
                    ProfileAvatarButton(
                        name = state.profile?.name ?: "A",
                        onClick = onOpenProfile
                    )
                },
                bottomContent = {
                    // Equal-weight full-width Electric segmented pill selector (Tasks / Habits / Calendar / Insights)
                    ElectricSegmentedControl(
                        options = primarySections,
                        selectedOption = if (section in primarySections) {
                            section
                        } else {
                            PlanSection.TASKS
                        },
                        optionLabel = { it.label },
                        onSelect = { sectionName = it.name }
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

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
                        onToggleTask = { entry -> performToggleWithUndo(entry) },
                        onToggleFlag = onToggleTaskFlag,
                        onToggleSubTask = onToggleTaskSubTask,
                        onEditTask = { details ->
                            editingTask = details
                            composerSeedDateEpochDay = details.task.dueEpochDay
                            showComposer = true
                        },
                        onDeleteTask = { entry -> performDeleteWithUndo(entry) },
                        onClickAddTask = {
                            editingTask = null
                            composerSeedDateEpochDay = null
                            showComposer = true
                        }
                    )
                }

                PlanSection.HABITS -> {
                    PlanHabitsContent(
                        state = state,
                        onAddHabit = onAddHabit,
                        onDeleteHabit = onDeleteHabit,
                        onToggleHabit = onToggleHabit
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
                        onToggleTask = { target ->
                            val details = state.tasksWithDetails.firstOrNull { it.task.id == target.id }
                            if (details != null) {
                                performToggleWithUndo(details)
                            } else {
                                onToggleTask(target)
                            }
                        },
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
                    val mineBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = mineBottomPadding)
                    ) {
                        PlannerInsightsView(
                            tasks = state.tasks,
                            categories = state.taskCategories,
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
                    .padding(end = 20.dp, bottom = LocalBottomDockClearance.current + 14.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create task")
            }
        }

        undoNotice?.let { (message, undoAction) ->
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = AstraTheme.colors.contrastHeroCard,
                border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 88.dp, bottom = LocalBottomDockClearance.current + 18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.labelMedium,
                        color = AstraTheme.colors.contrastHeroContent,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    TextButton(
                        onClick = {
                            undoAction()
                            undoNotice = null
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Undo",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AstraTheme.colors.accentSecondary
                        )
                    }
                }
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
            onCreateCategory = onCreateTaskCategory,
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
        ElectricBottomSheet(
            onDismissRequest = { showMenuDrawerSheet = false }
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
                    PlanSection.TASKS to "Agenda, categories & quick filters",
                    PlanSection.HABITS to "Daily routines, streaks & check-offs",
                    PlanSection.CALENDAR to "Month grid & daily schedule",
                    PlanSection.MINE to "7-day rate, trend & streaks",
                    PlanSection.FOCUS to "Pomodoro focus timer & sessions",
                    PlanSection.GOALS to "Long-term goals & milestones",
                    PlanSection.WEEK to "7-day workouts, habits & tasks",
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
                            text = "Home Screen Widgets",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Preview & pin interactive ASTRA widgets",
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

    if (showSortDialog) {
        ElectricDialog(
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

    if (showReminderExplainDialog) {
        ElectricDialog(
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
                ElectricButton(
                    text = "Open Notification Settings",
                    onClick = {
                        showReminderExplainDialog = false
                        openAppNotificationSettings(context)
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = { showReminderExplainDialog = false }) { Text("Close") }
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
    notificationsGranted: Boolean,
    onClickReminderBanner: () -> Unit,
    onDismissReminderBanner: () -> Unit,
    overflowMenuButton: @Composable () -> Unit,
    onToggleTask: (TaskWithDetails) -> Unit,
    onToggleFlag: (TaskEntity) -> Unit,
    onToggleSubTask: (TaskSubTaskEntity) -> Unit,
    onEditTask: (TaskWithDetails) -> Unit,
    onDeleteTask: (TaskWithDetails) -> Unit,
    onClickAddTask: () -> Unit
) {
    val today = LocalDate.now().toEpochDay()
    val hasScheduledReminders = remember(state.tasks) {
        state.tasks.any { !it.isCompleted && it.reminderAtMillis != null }
    }
    val showReminderBanner = (!notificationsGranted || hasScheduledReminders) && !state.taskReminderBannerDismissed

    val pending = remember(filteredTasks) { filteredTasks.filter { !it.task.isCompleted } }
    val completed = remember(filteredTasks) { filteredTasks.filter { it.task.isCompleted } }

    val overdueList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay != null && it.task.dueEpochDay < today }
    }
    val todayList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay == today }
    }
    val upcomingList = remember(pending, today) {
        pending.filter { it.task.dueEpochDay == null || it.task.dueEpochDay > today }
    }

    val collapsedGroups = remember { mutableStateMapOf<String, Boolean>() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Borderless Category Tabs + trailing Overflow Menu
        val pendingCountByCat = remember(state.tasksWithDetails) {
            state.tasksWithDetails.filter { !it.task.isCompleted }.groupingBy { it.task.categoryId }.eachCount()
        }
        val totalPending = remember(state.tasksWithDetails) {
            state.tasksWithDetails.count { !it.task.isCompleted }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AstraFilterTabs(
                items = listOf(AstraFilterTabItem<Long?>(null, "All", totalPending)) +
                    state.taskCategories.map { cat ->
                        AstraFilterTabItem<Long?>(cat.id, cat.name, pendingCountByCat[cat.id] ?: 0)
                    },
                selectedValue = selectedCategoryId,
                onSelect = onSelectCategoryId,
                modifier = Modifier.weight(1f)
            )
            overflowMenuButton()
        }

        // Conditional Blue Reminder Banner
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

        // Live Search Bar (when active)
        if (searchActive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElectricTextField(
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

        val groups = listOf(
            "Overdue" to overdueList,
            "Today" to todayList,
            "Upcoming" to upcomingList,
            "Completed" to completed
        ).filter { it.second.isNotEmpty() }

        val context = LocalContext.current
        val view = LocalView.current
        val haptics = remember(context) { ElectricHaptics.getInstance(context) }

        val tasksBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = tasksBottomPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (groups.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 56.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(AstraTheme.colors.accentPrimary.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = AstraTheme.colors.accentPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = if (searchActive && searchQuery.isNotBlank()) "No matching tasks" else "All clear",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (searchActive && searchQuery.isNotBlank()) {
                                "Nothing matched \"${searchQuery.trim()}\"."
                            } else {
                                "Enjoy the space or capture your next focus."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!(searchActive && searchQuery.isNotBlank())) {
                            Spacer(Modifier.height(4.dp))
                            AstraActionTag(
                                label = "New Task",
                                icon = Icons.Default.Add,
                                isActive = true,
                                onClick = onClickAddTask
                            )
                        }
                    }
                }
            } else {
                groups.forEach { (groupName, groupItems) ->
                    val defaultCollapsed = groupName == "Completed"
                    val isCollapsed = collapsedGroups[groupName] ?: defaultCollapsed
                    val isOverdueGroup = groupName == "Overdue"
                    item(key = "header_$groupName") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 32.dp)
                                .clickable { collapsedGroups[groupName] = !isCollapsed }
                                .padding(top = 6.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$groupName · ${groupItems.size}",
                                style = MaterialTheme.typography.titleSmall.tabular(),
                                fontWeight = FontWeight.SemiBold,
                                color = if (isOverdueGroup) {
                                    Color(0xFFEF4444)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = if (isCollapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                contentDescription = if (isCollapsed) "Expand $groupName" else "Collapse $groupName",
                                tint = if (isOverdueGroup) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (!isCollapsed) {
                        items(groupItems, key = { "task_row_${it.task.id}" }) { entry ->
                            ElectricSwipeRow(
                                onSwipeComplete = {
                                    haptics.tick(view)
                                    onToggleTask(entry)
                                },
                                actionLabel = if (entry.task.isCompleted) "Reopen" else "Done",
                                onSwipeLeftDelete = {
                                    haptics.tick(view)
                                    onDeleteTask(entry)
                                },
                                deleteLabel = "Delete"
                            ) {
                                PlannerTaskRowCard(
                                    entry = entry,
                                    todayEpochDay = today,
                                    showSubtasks = state.showTaskSubtasks,
                                    onToggleTask = {
                                        haptics.tick(view)
                                        onToggleTask(entry)
                                    },
                                    onToggleFlag = { onToggleFlag(entry.task) },
                                    onToggleSubTask = onToggleSubTask,
                                    onClickRow = { onEditTask(entry) },
                                    onDeleteTask = { onDeleteTask(entry) }
                                )
                            }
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
    todayEpochDay: Long,
    showSubtasks: Boolean,
    onToggleTask: () -> Unit,
    onToggleFlag: () -> Unit,
    onToggleSubTask: (TaskSubTaskEntity) -> Unit,
    onClickRow: () -> Unit,
    onDeleteTask: () -> Unit
) {
    val task = entry.task
    val isOverdue = !task.isCompleted && task.dueEpochDay != null && task.dueEpochDay < todayEpochDay
    val schedText = remember(task.dueEpochDay, task.dueMinuteOfDay) {
        PlannerDateTime.formatTaskSchedule(task.dueEpochDay, task.dueMinuteOfDay)
    }
    val priorityTint = when (task.priority) {
        TaskPriority.HIGH -> Color(0xFFEF4444)
        TaskPriority.MEDIUM -> Color(0xFFF59E0B)
        TaskPriority.LOW -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
    }

    val metadataParts = buildList {
        if (schedText.isNotBlank()) add(schedText)
        entry.category?.name?.takeIf { it.isNotBlank() }?.let { add(it) }
        if (entry.subtasks.isNotEmpty()) {
            val doneSubs = entry.subtasks.count { it.isCompleted }
            add("$doneSubs/${entry.subtasks.size} steps")
        }
    }
    val metadataLine = metadataParts.joinToString(" · ")

    BentoCard(
        cornerRadius = 16.dp,
        contentPadding = 14.dp,
        onClick = onClickRow,
        borderColor = AstraTheme.colors.divider,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleTask),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(21.dp)
                        .clip(CircleShape)
                        .background(if (task.isCompleted) priorityTint else Color.Transparent)
                        .border(
                            width = 1.8.dp,
                            color = if (task.isCompleted) priorityTint else priorityTint.copy(alpha = 0.85f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Reopen ${task.title}",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )

                if (metadataLine.isNotBlank() || (task.reminderAtMillis != null && !task.isCompleted)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (metadataLine.isNotBlank()) {
                            Text(
                                text = metadataLine,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = if (isOverdue) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                        if (task.reminderAtMillis != null && !task.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = "Reminder scheduled",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                        }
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
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (task.isFlagged) Icons.Filled.Flag else Icons.Outlined.Flag,
                    contentDescription = if (task.isFlagged) "Unflag ${task.title}" else "Flag ${task.title}",
                    tint = if (task.isFlagged) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.size(17.dp)
                )
            }
            if (task.isCompleted) {
                IconButton(
                    onClick = onDeleteTask,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete ${task.title}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(17.dp)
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

    ElectricDialog(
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
                    ElectricTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        placeholder = { Text("New category name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricButton(
                        text = "Add",
                        onClick = {
                            if (newName.isNotBlank()) {
                                onCreateCategory(newName.trim(), "#006AB9")
                                newName = ""
                            }
                        },
                        primaryAccent = true
                    )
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
            ElectricButton(
                text = "Done",
                onClick = onDismiss,
                primaryAccent = true
            )
        }
    )

    if (renamingCat != null) {
        ElectricDialog(
            onDismissRequest = { renamingCat = null },
            title = { Text("Rename Category") },
            text = {
                ElectricTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                ElectricButton(
                    text = "Save",
                    onClick = {
                        if (renameText.isNotBlank()) {
                            onRenameCategory(renamingCat!!, renameText.trim())
                        }
                        renamingCat = null
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = { renamingCat = null }) { Text("Cancel") }
            }
        )
    }

    if (deletingCat != null) {
        val target = deletingCat!!
        val remaining = categories.filter { it.id != target.id }
        ElectricDialog(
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
                ElectricButton(
                    text = "Delete & Reassign",
                    onClick = {
                        onDeleteCategory(target.id, reassignTargetId)
                        deletingCat = null
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = { deletingCat = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FocusTimerContent(
    state: AstraUiState,
    onStartFocus: (Int, String, Boolean) -> Unit,
    onStopFocus: () -> Unit,
    onDeleteFocusSession: (FocusSessionEntity) -> Unit
) {
    var focusLabel by remember { mutableStateOf("Deep Focus") }

    val sectionBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = sectionBottomPadding),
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
                        ElectricMeterBar(
                            label = "Focus Progress",
                            valueText = "${(progress.coerceIn(0f, 1f) * 100f).roundToInt()}%",
                            progress = progress.coerceIn(0f, 1f)
                        )
                        OutlinedButton(onClick = onStopFocus) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Stop Session")
                        }
                    } else {
                        ElectricTextField(
                            value = focusLabel,
                            onValueChange = { focusLabel = it },
                            label = { Text("Focus on...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ElectricButton(
                                text = "25m",
                                onClick = { onStartFocus(25, focusLabel, false) },
                                modifier = Modifier.weight(1f),
                                primaryAccent = true
                            )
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

    val sectionBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = sectionBottomPadding),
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
                ElectricButton(
                    text = "Goal",
                    icon = Icons.Default.Add,
                    onClick = { showAddGoalDialog = true },
                    primaryAccent = true
                )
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

                        ElectricMeterBar(
                            label = "Goal Progress",
                            valueText = "${(progress.coerceIn(0f, 1f) * 100f).roundToInt()}%",
                            progress = progress.coerceIn(0f, 1f)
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
        ElectricDialog(
            onDismissRequest = { addSubTaskForGoalId = null },
            title = { Text("Add Sub-Task") },
            text = {
                ElectricTextField(
                    value = subTitle,
                    onValueChange = { subTitle = it },
                    label = { Text("Milestone / Step") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                ElectricButton(
                    text = "Add",
                    onClick = {
                        if (subTitle.isNotBlank()) {
                            onAddGoalSubTask(goalId, subTitle)
                            addSubTaskForGoalId = null
                        }
                    },
                    primaryAccent = true
                )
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

    val sectionBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = sectionBottomPadding),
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

    val sectionBottomPadding = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = sectionBottomPadding),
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
                    ElectricTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Capture a quick idea, reminder, or thought...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ElectricButton(
                        text = "Save Note",
                        onClick = {
                            if (draft.isNotBlank()) {
                                onAddQuickNote(draft)
                                draft = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        primaryAccent = true,
                        animatedGlow = true
                    )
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

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Goal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElectricTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal Title") },
                    placeholder = { Text("e.g. Ship Hackathon MVP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Category", style = MaterialTheme.typography.labelLarge)
                AstraFilterTabs(
                    items = GoalCategory.entries.map { AstraFilterTabItem(it, it.label) },
                    selectedValue = category,
                    onSelect = { category = it },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Target Window", style = MaterialTheme.typography.labelLarge)
                AstraSegmentedPicker(
                    options = listOf<Long?>(7L, 14L, 30L, null),
                    selectedOption = targetOffsetDays,
                    optionLabel = { days ->
                        when (days) {
                            7L -> "1 Week"
                            14L -> "2 Weeks"
                            30L -> "30 Days"
                            else -> "Open"
                        }
                    },
                    onSelect = { targetOffsetDays = it },
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = subTasksText,
                    onValueChange = { subTasksText = it },
                    label = { Text("Initial Sub-tasks (comma separated)") },
                    placeholder = { Text("Design schema, Build UI, Test") },
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Why this matters (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Create Goal",
                onClick = {
                    if (title.isNotBlank()) {
                        val subs = subTasksText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        onAdd(title, category, targetOffsetDays?.let { today + it }, notes, subs)
                    }
                },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanHabitsContent(
    state: AstraUiState,
    onAddHabit: (String, RoutineTime, String) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onToggleHabit: (Long) -> Unit
) {
    var filterRoutine by remember { mutableStateOf<RoutineTime?>(null) }
    var quickHabitTitle by remember { mutableStateOf("") }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    val doneHabitsCount = remember(state.habitStats) { state.habitStats.count { it.completedToday } }
    val totalHabitsCount = state.habitStats.size
    val bestStreak = remember(state.habitStats) { state.habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0 }
    val filteredHabits = remember(state.habitStats, filterRoutine) {
        state.habitStats.filter { filterRoutine == null || it.habit.routineTime == filterRoutine }
    }
    val bottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "habits_summary_header") {
            BentoHeroCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$doneHabitsCount/$totalHabitsCount completed",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = AstraTheme.colors.contrastHeroContent
                        )
                        ElectricStatusBadge(
                            label = "Best Streak: ${bestStreak}d",
                            active = bestStreak > 0
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ElectricTextField(
                            value = quickHabitTitle,
                            onValueChange = { quickHabitTitle = it },
                            placeholder = { Text("Add daily habit...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        ElectricButton(
                            text = "Add",
                            icon = Icons.Default.Add,
                            onClick = {
                                val trimmed = quickHabitTitle.trim()
                                if (trimmed.isNotEmpty()) {
                                    onAddHabit(trimmed, filterRoutine ?: RoutineTime.ANYTIME, "")
                                    quickHabitTitle = ""
                                } else {
                                    showAddHabitDialog = true
                                }
                            },
                            primaryAccent = true
                        )
                    }

                    AstraFilterTabs(
                        items = listOf(AstraFilterTabItem<RoutineTime?>(null, "All", totalHabitsCount)) +
                            RoutineTime.entries.map { AstraFilterTabItem<RoutineTime?>(it, it.label) },
                        selectedValue = filterRoutine,
                        onSelect = { filterRoutine = it },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        if (state.habitStats.isEmpty()) {
            item(key = "habits_empty_hint") {
                Text(
                    text = "Type a habit above and tap + Add to start your daily streak.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                )
            }
        } else if (filteredHabits.isEmpty()) {
            item(key = "habits_filtered_empty") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "No ${filterRoutine?.label?.lowercase().orEmpty()} habits",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { filterRoutine = null }) {
                        Text("Show All")
                    }
                }
            }
        } else {
            items(filteredHabits, key = { "habit_${it.habit.id}" }) { stats ->
                ElectricSwipeRow(
                    onSwipeComplete = { onToggleHabit(stats.habit.id) },
                    actionLabel = if (stats.completedToday) "Undo" else "Complete",
                    onSwipeLeftDelete = { onDeleteHabit(stats.habit) },
                    deleteLabel = "Delete"
                ) {
                    BentoCard(
                        cornerRadius = 16.dp,
                        contentPadding = 12.dp,
                        onClick = { onToggleHabit(stats.habit.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ElectricCheckbox(
                                    checked = stats.completedToday,
                                    onCheckedChange = { onToggleHabit(stats.habit.id) }
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stats.habit.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val stackText = if (stats.habit.stackAnchor.isNotBlank()) {
                                        "${stats.habit.routineTime.label} · ${stats.habit.stackAnchor}"
                                    } else {
                                        stats.habit.routineTime.label
                                    }
                                    Text(
                                        text = stackText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .electricWell(cornerRadius = 10.dp)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "🔥 ${stats.forgivingStreakDays}d",
                                        style = MaterialTheme.typography.labelMedium.tabular(),
                                        fontWeight = FontWeight.Bold,
                                        color = if (stats.forgivingStreakDays > 0) {
                                            AstraTheme.colors.electricBlue
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                                IconButton(onClick = { onDeleteHabit(stats.habit) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete habit")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddHabitDialog) {
        PlanAddHabitDialog(
            onDismiss = { showAddHabitDialog = false },
            onAdd = { title, routine, anchor ->
                onAddHabit(title, routine, anchor)
                showAddHabitDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlanAddHabitDialog(
    onDismiss: () -> Unit,
    onAdd: (String, RoutineTime, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var routine by remember { mutableStateOf(RoutineTime.ANYTIME) }
    var stackAnchor by remember { mutableStateOf("") }

    val suggestions = listOf("After morning coffee", "Right after workout", "After dinner", "Before bed")

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Habit") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ElectricTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Habit Name") },
                    placeholder = { Text("e.g. Read 15 pages") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Routine Window", style = MaterialTheme.typography.labelLarge)
                AstraSegmentedPicker(
                    options = RoutineTime.entries,
                    selectedOption = routine,
                    optionLabel = { it.label },
                    onSelect = { routine = it },
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = stackAnchor,
                    onValueChange = { stackAnchor = it },
                    label = { Text("Anchor (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { s ->
                        AstraActionTag(
                            label = s,
                            isActive = stackAnchor == s,
                            onClick = { stackAnchor = s }
                        )
                    }
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Add Habit",
                onClick = {
                    if (title.isNotBlank()) onAdd(title, routine, stackAnchor)
                },
                primaryAccent = true
            )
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
