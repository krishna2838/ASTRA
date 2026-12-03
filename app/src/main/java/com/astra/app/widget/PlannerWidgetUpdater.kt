package com.astra.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.view.View
import android.widget.RemoteViews
import com.astra.app.MainActivity
import com.astra.app.R
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.worker.TaskReminderScheduler
import com.astra.app.worker.TaskReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

object PlannerWidgetUpdater {

    data class PlannerDeepLinkRequest(
        val token: Long = System.nanoTime(),
        val section: String? = null,
        val openComposer: Boolean = false,
        val composerEpochDay: Long? = null,
        val calendarEpochDay: Long? = null,
        val taskId: Long? = null,
        val categoryId: Long? = null
    )

    fun extractDeepLink(intent: Intent?): PlannerDeepLinkRequest? {
        if (intent == null) return null
        if (intent.getStringExtra(TaskReminderWorker.EXTRA_OPEN_TAB) != "PLAN") return null
        val section = intent.getStringExtra(EXTRA_OPEN_PLAN_SECTION)
        val openComposer = intent.getBooleanExtra(EXTRA_OPEN_TASK_COMPOSER, false)
        val composerDay = if (intent.hasExtra(EXTRA_COMPOSER_EPOCH_DAY)) {
            intent.getLongExtra(EXTRA_COMPOSER_EPOCH_DAY, LocalDate.now().toEpochDay())
        } else null
        val calendarDay = if (intent.hasExtra(EXTRA_CALENDAR_EPOCH_DAY)) {
            intent.getLongExtra(EXTRA_CALENDAR_EPOCH_DAY, LocalDate.now().toEpochDay())
        } else null
        val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L).takeIf { it > 0L }
        val categoryId = intent.getLongExtra(EXTRA_CATEGORY_ID, -1L).takeIf { it > 0L }
        return PlannerDeepLinkRequest(
            section = section,
            openComposer = openComposer,
            composerEpochDay = composerDay,
            calendarEpochDay = calendarDay,
            taskId = taskId,
            categoryId = categoryId
        )
    }

    const val ACTION_TOGGLE_TASK = "com.astra.app.widget.ACTION_TOGGLE_TASK"
    const val ACTION_SHIFT_DAY = "com.astra.app.widget.ACTION_SHIFT_DAY"
    const val ACTION_SHIFT_MONTH = "com.astra.app.widget.ACTION_SHIFT_MONTH"
    const val ACTION_SELECT_DAY = "com.astra.app.widget.ACTION_SELECT_DAY"
    const val ACTION_SHIFT_FOCUS = "com.astra.app.widget.ACTION_SHIFT_FOCUS"
    const val ACTION_PIN_SUCCESS = "com.astra.app.widget.ACTION_PIN_SUCCESS"

    const val EXTRA_APP_WIDGET_ID = AppWidgetManager.EXTRA_APPWIDGET_ID
    const val EXTRA_TASK_ID = TaskReminderWorker.EXTRA_TASK_ID
    const val EXTRA_DELTA = "extra_delta"
    const val EXTRA_EPOCH_DAY = "extra_epoch_day"
    const val EXTRA_WIDGET_FAMILY = "extra_widget_family"

    const val EXTRA_OPEN_PLAN_SECTION = "extra_open_plan_section"
    const val EXTRA_OPEN_TASK_COMPOSER = "extra_open_task_composer"
    const val EXTRA_COMPOSER_EPOCH_DAY = "extra_composer_epoch_day"
    const val EXTRA_CALENDAR_EPOCH_DAY = "extra_calendar_epoch_day"
    const val EXTRA_CATEGORY_ID = "extra_category_id"

    private val shortDateFmt = DateTimeFormatter.ofPattern("EEE, d MMM")
    private val monthYearFmt = DateTimeFormatter.ofPattern("MMM yyyy")
    private val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")

    suspend fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        val db = AstraDatabase.getInstance(appContext)
        val tasks = db.productivityDao().getAllTasksOnce()
        val categories = db.productivityDao().getAllTaskCategoriesOnce()
        refreshProvider(appContext, manager, QuickTaskWidgetProvider::class.java, PlannerWidgetVariant.TODAY_TASK, tasks, categories)
        refreshProvider(appContext, manager, TaskListWidgetProvider::class.java, PlannerWidgetVariant.STANDARD, tasks, categories)
        refreshProvider(appContext, manager, ScheduleWidgetProvider::class.java, PlannerWidgetVariant.WEEK_GRID, tasks, categories)
        refreshProvider(appContext, manager, MonthlyOverviewWidgetProvider::class.java, PlannerWidgetVariant.MONTHLY_DARK, tasks, categories)
    }

    suspend fun refreshSingleWidget(
        context: Context,
        manager: AppWidgetManager,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        defaultVariant: PlannerWidgetVariant
    ) {
        val appContext = context.applicationContext
        val db = AstraDatabase.getInstance(appContext)
        val tasks = db.productivityDao().getAllTasksOnce()
        val categories = db.productivityDao().getAllTaskCategoriesOnce()
        val views = buildRemoteViews(
            context = appContext,
            appWidgetId = appWidgetId,
            providerClass = providerClass,
            defaultVariant = defaultVariant,
            tasks = tasks,
            categories = categories
        )
        manager.updateAppWidget(appWidgetId, views)
    }

    private fun refreshProvider(
        context: Context,
        manager: AppWidgetManager,
        providerClass: Class<out AppWidgetProvider>,
        defaultVariant: PlannerWidgetVariant,
        tasks: List<TaskEntity>,
        categories: List<TaskCategoryEntity>
    ) {
        val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
        for (id in ids) {
            val rv = buildRemoteViews(
                context = context,
                appWidgetId = id,
                providerClass = providerClass,
                defaultVariant = defaultVariant,
                tasks = tasks,
                categories = categories
            )
            manager.updateAppWidget(id, rv)
        }
    }

    fun handleBroadcast(
        context: Context,
        intent: Intent,
        providerClass: Class<out AppWidgetProvider>,
        defaultVariant: PlannerWidgetVariant
    ) {
        val action = intent.action ?: return
        if (action !in setOf(
                ACTION_TOGGLE_TASK,
                ACTION_SHIFT_DAY,
                ACTION_SHIFT_MONTH,
                ACTION_SELECT_DAY,
                ACTION_SHIFT_FOCUS
            )
        ) return

        val appWidgetId = intent.getIntExtra(EXTRA_APP_WIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            when (action) {
                ACTION_TOGGLE_TASK -> {
                    val taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
                    if (taskId > 0L) {
                        val db = AstraDatabase.getInstance(appContext)
                        val dao = db.productivityDao()
                        val existing = dao.getTaskByIdOnce(taskId)
                        if (existing != null) {
                            val nowDone = !existing.isCompleted
                            val updated = existing.copy(
                                isCompleted = nowDone,
                                completedAt = if (nowDone) System.currentTimeMillis() else null
                            )
                            dao.updateTask(updated)
                            TaskReminderScheduler.scheduleOrCancelForTask(appContext, updated)
                        }
                    }
                    refreshAll(appContext)
                }

                ACTION_SHIFT_DAY -> {
                    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        val cfg = WidgetPrefs.loadConfig(appContext, appWidgetId, defaultVariant)
                        val baseDay = cfg.selectedEpochDay ?: LocalDate.now().toEpochDay()
                        val delta = intent.getIntExtra(EXTRA_DELTA, 0).toLong()
                        WidgetPrefs.updateSelectedDay(appContext, appWidgetId, baseDay + delta)
                    }
                    refreshSingleWidget(appContext, AppWidgetManager.getInstance(appContext), appWidgetId, providerClass, defaultVariant)
                }

                ACTION_SHIFT_MONTH -> {
                    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        val cfg = WidgetPrefs.loadConfig(appContext, appWidgetId, defaultVariant)
                        val baseDay = cfg.selectedEpochDay ?: LocalDate.now().toEpochDay()
                        val delta = intent.getIntExtra(EXTRA_DELTA, 0).toLong()
                        val targetMonthDay = LocalDate.ofEpochDay(baseDay)
                            .plusMonths(delta)
                            .withDayOfMonth(1)
                            .toEpochDay()
                        WidgetPrefs.updateSelectedDay(appContext, appWidgetId, targetMonthDay)
                    }
                    refreshSingleWidget(appContext, AppWidgetManager.getInstance(appContext), appWidgetId, providerClass, defaultVariant)
                }

                ACTION_SELECT_DAY -> {
                    val epochDay = intent.getLongExtra(EXTRA_EPOCH_DAY, LocalDate.now().toEpochDay())
                    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        WidgetPrefs.updateSelectedDay(appContext, appWidgetId, epochDay)
                    }
                    refreshSingleWidget(appContext, AppWidgetManager.getInstance(appContext), appWidgetId, providerClass, defaultVariant)
                }

                ACTION_SHIFT_FOCUS -> {
                    if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                        val cfg = WidgetPrefs.loadConfig(appContext, appWidgetId, defaultVariant)
                        val delta = intent.getIntExtra(EXTRA_DELTA, 0)
                        WidgetPrefs.updateFocusIndex(appContext, appWidgetId, (cfg.focusIndex + delta).coerceAtLeast(0))
                    }
                    refreshSingleWidget(appContext, AppWidgetManager.getInstance(appContext), appWidgetId, providerClass, defaultVariant)
                }
            }
        }
    }

    internal fun buildRemoteViews(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        defaultVariant: PlannerWidgetVariant,
        tasks: List<TaskEntity>,
        categories: List<TaskCategoryEntity>,
        today: LocalDate = LocalDate.now()
    ): RemoteViews {
        val config = WidgetPrefs.loadConfig(context, appWidgetId, defaultVariant)
        val filtered = config.categoryId?.let { catId ->
            tasks.filter { it.categoryId == catId }
        } ?: tasks
        val categoryLabel = config.categoryId?.let { id ->
            categories.firstOrNull { it.id == id }?.name
        } ?: "All Tasks"
        val useDark = isDarkWidget(context, config.themeMode)

        return when (config.variant.family) {
            PlannerWidgetFamily.QUICK_TASK -> buildQuickViews(
                context, appWidgetId, providerClass, config, filtered, categoryLabel, useDark, today
            )
            PlannerWidgetFamily.TASK_LIST -> buildTaskListViews(
                context, appWidgetId, providerClass, config, filtered, categoryLabel, useDark, today
            )
            PlannerWidgetFamily.SCHEDULE_PLANNING -> buildScheduleViews(
                context, appWidgetId, providerClass, config, filtered, categoryLabel, useDark, today
            )
            PlannerWidgetFamily.MONTHLY_OVERVIEW -> buildMonthlyViews(
                context, appWidgetId, providerClass, config, filtered, categoryLabel, useDark, today
            )
        }
    }

    private fun buildQuickViews(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        config: PlannerWidgetConfig,
        tasks: List<TaskEntity>,
        categoryLabel: String,
        useDark: Boolean,
        today: LocalDate
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_planner_quick)
        applyContainerTheme(views, R.id.pw_quick_root, useDark)
        val colors = palette(useDark)
        views.setTextColor(R.id.pw_quick_title, colors.title)
        views.setTextColor(R.id.pw_quick_subtitle, colors.secondary)
        views.setTextColor(R.id.pw_quick_footer, colors.secondary)

        val todayEpoch = today.toEpochDay()
        val orderedPending = sortTasksForWidget(tasks.filter { !it.isCompleted })
        val displayTasks = when (config.variant) {
            PlannerWidgetVariant.LITE -> orderedPending.take(3)
            PlannerWidgetVariant.TODAY_TASK -> {
                val todayOrOverdue = orderedPending.filter { it.dueEpochDay == null || it.dueEpochDay <= todayEpoch }
                (if (todayOrOverdue.isNotEmpty()) todayOrOverdue else orderedPending).take(3)
            }
            PlannerWidgetVariant.TODAY_NEXT -> {
                if (orderedPending.isEmpty()) emptyList()
                else {
                    val idx = config.focusIndex.coerceIn(0, orderedPending.lastIndex)
                    listOf(orderedPending[idx])
                }
            }
            else -> orderedPending.take(3)
        }

        val title = when (config.variant) {
            PlannerWidgetVariant.LITE -> "Quick Tasks"
            PlannerWidgetVariant.TODAY_TASK -> "Today · ${today.format(shortDateFmt)}"
            PlannerWidgetVariant.TODAY_NEXT -> "Next Focus"
            else -> "Quick Tasks"
        }
        val subtitle = when (config.variant) {
            PlannerWidgetVariant.TODAY_NEXT -> if (orderedPending.isEmpty()) {
                "$categoryLabel · All caught up"
            } else {
                val idx = config.focusIndex.coerceIn(0, orderedPending.lastIndex) + 1
                "$categoryLabel · ${idx}/${orderedPending.size}"
            }
            else -> categoryLabel
        }
        views.setTextViewText(R.id.pw_quick_title, title)
        views.setTextViewText(R.id.pw_quick_subtitle, subtitle)

        val showNav = config.variant == PlannerWidgetVariant.TODAY_NEXT && orderedPending.size > 1
        views.setViewVisibility(R.id.pw_quick_prev, if (showNav) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.pw_quick_next, if (showNav) View.VISIBLE else View.GONE)
        if (showNav) {
            views.setOnClickPendingIntent(
                R.id.pw_quick_prev,
                actionBroadcastPendingIntent(context, appWidgetId, providerClass, ACTION_SHIFT_FOCUS, slot = 1, delta = -1)
            )
            views.setOnClickPendingIntent(
                R.id.pw_quick_next,
                actionBroadcastPendingIntent(context, appWidgetId, providerClass, ACTION_SHIFT_FOCUS, slot = 2, delta = 1)
            )
        }

        views.setOnClickPendingIntent(
            R.id.pw_quick_header_click,
            openPlanPendingIntent(context, appWidgetId, slot = 3, section = "TASKS", categoryId = config.categoryId)
        )
        views.setOnClickPendingIntent(
            R.id.pw_quick_add,
            openComposerPendingIntent(context, appWidgetId, slot = 4, epochDay = todayEpoch, categoryId = config.categoryId)
        )

        val rows = listOf(
            Triple(R.id.pw_quick_row_0, R.id.pw_quick_check_0, R.id.pw_quick_text_0),
            Triple(R.id.pw_quick_row_1, R.id.pw_quick_check_1, R.id.pw_quick_text_1),
            Triple(R.id.pw_quick_row_2, R.id.pw_quick_check_2, R.id.pw_quick_text_2)
        )
        bindTaskRows(context, views, appWidgetId, providerClass, rows, displayTasks, colors, emptyLabel = "No pending tasks")

        val doneCount = tasks.count { it.isCompleted }
        views.setTextViewText(R.id.pw_quick_footer, "${orderedPending.size} pending · $doneCount done")
        return views
    }

    private fun buildTaskListViews(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        config: PlannerWidgetConfig,
        tasks: List<TaskEntity>,
        categoryLabel: String,
        useDark: Boolean,
        today: LocalDate
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_planner_list)
        applyContainerTheme(views, R.id.pw_list_root, useDark)
        val colors = palette(useDark)
        views.setTextColor(R.id.pw_list_title, colors.title)
        views.setTextColor(R.id.pw_list_footer, colors.secondary)

        val isWeekVariant = config.variant == PlannerWidgetVariant.WEEK
        val selectedDate = config.selectedEpochDay?.let { LocalDate.ofEpochDay(it) } ?: today
        val selectedEpoch = selectedDate.toEpochDay()

        views.setViewVisibility(R.id.pw_list_prev_week, if (isWeekVariant) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.pw_list_next_week, if (isWeekVariant) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.pw_list_week_strip, if (isWeekVariant) View.VISIBLE else View.GONE)

        if (isWeekVariant) {
            views.setTextViewText(R.id.pw_list_title, "${selectedDate.format(shortDateFmt)} · $categoryLabel")
            views.setOnClickPendingIntent(
                R.id.pw_list_prev_week,
                actionBroadcastPendingIntent(context, appWidgetId, providerClass, ACTION_SHIFT_DAY, slot = 10, delta = -7)
            )
            views.setOnClickPendingIntent(
                R.id.pw_list_next_week,
                actionBroadcastPendingIntent(context, appWidgetId, providerClass, ACTION_SHIFT_DAY, slot = 11, delta = 7)
            )
            val sunday = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
            val dayIds = listOf(
                R.id.pw_list_day_0, R.id.pw_list_day_1, R.id.pw_list_day_2, R.id.pw_list_day_3,
                R.id.pw_list_day_4, R.id.pw_list_day_5, R.id.pw_list_day_6
            )
            dayIds.forEachIndexed { idx, id ->
                val day = sunday.plusDays(idx.toLong())
                val isSelected = day == selectedDate
                views.setTextViewText(id, "${dayLetters[idx]}\n${day.dayOfMonth}")
                views.setTextColor(id, if (isSelected) colors.title else colors.primary)
                views.setOnClickPendingIntent(
                    id,
                    selectDayPendingIntent(context, appWidgetId, providerClass, slot = 20 + idx, epochDay = day.toEpochDay())
                )
            }
        } else {
            views.setTextViewText(R.id.pw_list_title, "Task List · $categoryLabel")
        }

        views.setOnClickPendingIntent(
            R.id.pw_list_title,
            openPlanPendingIntent(
                context, appWidgetId, slot = 12,
                section = if (isWeekVariant) "CALENDAR" else "TASKS",
                calendarEpochDay = if (isWeekVariant) selectedEpoch else null,
                categoryId = config.categoryId
            )
        )
        views.setOnClickPendingIntent(
            R.id.pw_list_add,
            openComposerPendingIntent(
                context, appWidgetId, slot = 13,
                epochDay = if (isWeekVariant) selectedEpoch else today.toEpochDay(),
                categoryId = config.categoryId
            )
        )

        val scopedTasks = if (isWeekVariant) {
            sortTasksForWidget(tasks.filter { it.dueEpochDay == selectedEpoch })
        } else {
            sortTasksForWidget(tasks)
        }.take(4)

        val rows = listOf(
            Triple(R.id.pw_list_row_0, R.id.pw_list_check_0, R.id.pw_list_text_0),
            Triple(R.id.pw_list_row_1, R.id.pw_list_check_1, R.id.pw_list_text_1),
            Triple(R.id.pw_list_row_2, R.id.pw_list_check_2, R.id.pw_list_text_2),
            Triple(R.id.pw_list_row_3, R.id.pw_list_check_3, R.id.pw_list_text_3)
        )
        bindTaskRows(
            context, views, appWidgetId, providerClass, rows, scopedTasks, colors,
            emptyLabel = if (isWeekVariant) "No tasks on ${selectedDate.format(shortDateFmt)}" else "No tasks"
        )

        val totalPending = tasks.count { !it.isCompleted }
        val totalDone = tasks.count { it.isCompleted }
        views.setTextViewText(R.id.pw_list_footer, "$totalPending pending · $totalDone completed")
        return views
    }

    private fun buildScheduleViews(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        config: PlannerWidgetConfig,
        tasks: List<TaskEntity>,
        categoryLabel: String,
        useDark: Boolean,
        today: LocalDate
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_planner_schedule)
        applyContainerTheme(views, R.id.pw_sched_root, useDark)
        val colors = palette(useDark)
        views.setTextColor(R.id.pw_sched_title, colors.title)
        views.setTextColor(R.id.pw_sched_agenda_header, colors.secondary)

        val selectedDate = config.selectedEpochDay?.let { LocalDate.ofEpochDay(it) } ?: today
        val selectedEpoch = selectedDate.toEpochDay()
        val isMonthList = config.variant == PlannerWidgetVariant.MONTH_LIST

        val sunday = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        val dayIds = listOf(
            R.id.pw_sched_day_0, R.id.pw_sched_day_1, R.id.pw_sched_day_2, R.id.pw_sched_day_3,
            R.id.pw_sched_day_4, R.id.pw_sched_day_5, R.id.pw_sched_day_6
        )
        dayIds.forEachIndexed { idx, id ->
            val day = sunday.plusDays(idx.toLong())
            val count = tasks.count { it.dueEpochDay == day.toEpochDay() && !it.isCompleted }
            val dot = if (count > 0) "•$count" else ""
            views.setTextViewText(id, "${dayLetters[idx]}\n${day.dayOfMonth}\n$dot")
            views.setTextColor(id, if (day == selectedDate) colors.title else colors.primary)
            views.setOnClickPendingIntent(
                id,
                selectDayPendingIntent(context, appWidgetId, providerClass, slot = 30 + idx, epochDay = day.toEpochDay())
            )
        }

        val headerTitle = if (isMonthList) {
            "${selectedDate.format(monthYearFmt).uppercase()} · ${tasks.count {
                it.dueEpochDay != null && LocalDate.ofEpochDay(it.dueEpochDay).let { d ->
                    d.year == selectedDate.year && d.month == selectedDate.month && !it.isCompleted
                }
            }} open"
        } else {
            "Week of ${sunday.format(shortDateFmt)}"
        }
        views.setTextViewText(R.id.pw_sched_title, headerTitle)
        views.setTextViewText(R.id.pw_sched_agenda_header, "${selectedDate.format(shortDateFmt)} · $categoryLabel")

        views.setOnClickPendingIntent(
            R.id.pw_sched_prev,
            actionBroadcastPendingIntent(
                context, appWidgetId, providerClass,
                if (isMonthList) ACTION_SHIFT_MONTH else ACTION_SHIFT_DAY,
                slot = 14, delta = if (isMonthList) -1 else -7
            )
        )
        views.setOnClickPendingIntent(
            R.id.pw_sched_next,
            actionBroadcastPendingIntent(
                context, appWidgetId, providerClass,
                if (isMonthList) ACTION_SHIFT_MONTH else ACTION_SHIFT_DAY,
                slot = 15, delta = if (isMonthList) 1 else 7
            )
        )
        views.setOnClickPendingIntent(
            R.id.pw_sched_title,
            openPlanPendingIntent(context, appWidgetId, slot = 16, section = "CALENDAR", calendarEpochDay = selectedEpoch)
        )
        views.setOnClickPendingIntent(
            R.id.pw_sched_add,
            openComposerPendingIntent(context, appWidgetId, slot = 17, epochDay = selectedEpoch, categoryId = config.categoryId)
        )

        val dayTasks = sortTasksForWidget(tasks.filter { it.dueEpochDay == selectedEpoch }).take(3)
        val rows = listOf(
            Triple(R.id.pw_sched_row_0, R.id.pw_sched_check_0, R.id.pw_sched_text_0),
            Triple(R.id.pw_sched_row_1, R.id.pw_sched_check_1, R.id.pw_sched_text_1),
            Triple(R.id.pw_sched_row_2, R.id.pw_sched_check_2, R.id.pw_sched_text_2)
        )
        bindTaskRows(
            context, views, appWidgetId, providerClass, rows, dayTasks, colors,
            emptyLabel = "Nothing scheduled on ${selectedDate.format(shortDateFmt)}"
        )
        return views
    }

    private fun buildMonthlyViews(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        config: PlannerWidgetConfig,
        tasks: List<TaskEntity>,
        categoryLabel: String,
        useDarkFromConfig: Boolean,
        today: LocalDate
    ): RemoteViews {
        val darkMode = when (config.variant) {
            PlannerWidgetVariant.MONTHLY_DARK -> if (config.themeMode == "LIGHT") false else true
            PlannerWidgetVariant.MONTHLY_LIGHT -> config.themeMode == "DARK"
            else -> useDarkFromConfig
        }
        val views = RemoteViews(context.packageName, R.layout.widget_planner_monthly)
        applyContainerTheme(views, R.id.pw_month_root, darkMode)
        val colors = palette(darkMode)
        views.setTextColor(R.id.pw_month_title, colors.title)
        views.setTextColor(R.id.pw_month_summary, colors.secondary)

        val anchorDate = config.selectedEpochDay?.let { LocalDate.ofEpochDay(it) } ?: today
        val ym = YearMonth.of(anchorDate.year, anchorDate.month)
        val gridDates = PlannerDateTime.monthGridDates(ym)
        val weekIds = listOf(
            R.id.pw_month_week_0, R.id.pw_month_week_1, R.id.pw_month_week_2,
            R.id.pw_month_week_3, R.id.pw_month_week_4, R.id.pw_month_week_5
        )
        val countsByEpoch = tasks
            .filter { !it.isCompleted && it.dueEpochDay != null }
            .groupingBy { it.dueEpochDay!! }
            .eachCount()

        views.setTextViewText(R.id.pw_month_title, ym.format(monthYearFmt).uppercase())
        views.setOnClickPendingIntent(
            R.id.pw_month_prev,
            actionBroadcastPendingIntent(context, appWidgetId, providerClass, ACTION_SHIFT_MONTH, slot = 40, delta = -1)
        )
        views.setOnClickPendingIntent(
            R.id.pw_month_next,
            actionBroadcastPendingIntent(context, appWidgetId, providerClass, ACTION_SHIFT_MONTH, slot = 41, delta = 1)
        )
        views.setOnClickPendingIntent(
            R.id.pw_month_add,
            openComposerPendingIntent(context, appWidgetId, slot = 42, epochDay = today.toEpochDay(), categoryId = config.categoryId)
        )
        views.setOnClickPendingIntent(
            R.id.pw_month_title,
            openPlanPendingIntent(context, appWidgetId, slot = 43, section = "CALENDAR", calendarEpochDay = ym.atDay(1).toEpochDay())
        )

        val weeks = gridDates.chunked(7)
        weekIds.forEachIndexed { rowIdx, viewId ->
            val rowDates = weeks.getOrNull(rowIdx)
            if (rowDates == null) {
                views.setViewVisibility(viewId, View.GONE)
            } else {
                views.setViewVisibility(viewId, View.VISIBLE)
                views.setTextColor(viewId, colors.primary)
                val line = rowDates.joinToString(" ") { day ->
                    if (day.month != ym.month) {
                        "   "
                    } else {
                        val c = countsByEpoch[day.toEpochDay()] ?: 0
                        val marker = when {
                            day == today -> "*"
                            c > 0 -> "•"
                            else -> " "
                        }
                        "%2d%s".format(day.dayOfMonth, marker)
                    }
                }
                views.setTextViewText(viewId, line)
                val firstInMonth = rowDates.firstOrNull { it.month == ym.month } ?: rowDates.first()
                views.setOnClickPendingIntent(
                    viewId,
                    openPlanPendingIntent(
                        context, appWidgetId, slot = 50 + rowIdx,
                        section = "CALENDAR",
                        calendarEpochDay = firstInMonth.toEpochDay()
                    )
                )
            }
        }

        val monthTasks = tasks.filter { t ->
            t.dueEpochDay?.let {
                val d = LocalDate.ofEpochDay(it)
                d.year == ym.year && d.month == ym.month
            } == true
        }
        val pendingMonth = monthTasks.count { !it.isCompleted }
        val doneMonth = monthTasks.count { it.isCompleted }
        views.setTextViewText(
            R.id.pw_month_summary,
            "$categoryLabel · $pendingMonth pending, $doneMonth done this month"
        )
        return views
    }

    private fun bindTaskRows(
        context: Context,
        views: RemoteViews,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        rows: List<Triple<Int, Int, Int>>,
        tasks: List<TaskEntity>,
        colors: WidgetPalette,
        emptyLabel: String
    ) {
        rows.forEachIndexed { idx, (rowId, checkId, textId) ->
            val task = tasks.getOrNull(idx)
            if (task == null) {
                if (idx == 0) {
                    views.setViewVisibility(rowId, View.VISIBLE)
                    views.setViewVisibility(checkId, View.GONE)
                    views.setTextViewText(textId, emptyLabel)
                    views.setTextColor(textId, colors.secondary)
                    views.setOnClickPendingIntent(
                        rowId,
                        openPlanPendingIntent(context, appWidgetId, slot = 70 + idx, section = "TASKS")
                    )
                } else {
                    views.setViewVisibility(rowId, View.GONE)
                }
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                views.setViewVisibility(checkId, View.VISIBLE)
                views.setTextViewText(checkId, if (task.isCompleted) "✓" else "○")
                views.setTextColor(checkId, if (task.isCompleted) 0xFF1E8E5A.toInt() else colors.title)
                val sched = PlannerDateTime.formatTaskSchedule(task.dueEpochDay, task.dueMinuteOfDay)
                val label = if (sched.isNotEmpty()) "${task.title} · $sched" else task.title
                views.setTextViewText(textId, label)
                views.setTextColor(textId, if (task.isCompleted) colors.secondary else colors.primary)
                views.setOnClickPendingIntent(
                    checkId,
                    toggleTaskPendingIntent(context, appWidgetId, providerClass, slot = 80 + idx, taskId = task.id)
                )
                views.setOnClickPendingIntent(
                    rowId,
                    openTaskPendingIntent(context, appWidgetId, slot = 90 + idx, taskId = task.id)
                )
            }
        }
    }

    private fun sortTasksForWidget(tasks: List<TaskEntity>): List<TaskEntity> =
        tasks.sortedWith(
            compareBy<TaskEntity>(
                { it.isCompleted },
                { it.dueEpochDay ?: Long.MAX_VALUE },
                { it.dueMinuteOfDay ?: Int.MAX_VALUE },
                { -it.priority.ordinal },
                { -it.createdAt }
            )
        )

    private fun applyContainerTheme(views: RemoteViews, rootId: Int, dark: Boolean) {
        views.setInt(
            rootId,
            "setBackgroundResource",
            if (dark) R.drawable.widget_bg_dark else R.drawable.widget_bg
        )
    }

    private data class WidgetPalette(
        val title: Int,
        val primary: Int,
        val secondary: Int
    )

    private fun palette(dark: Boolean): WidgetPalette = if (dark) {
        WidgetPalette(
            title = 0xFF5FB8FF.toInt(),
            primary = 0xFFF3F6FA.toInt(),
            secondary = 0xFFA6B4C3.toInt()
        )
    } else {
        WidgetPalette(
            title = 0xFF006AB9.toInt(),
            primary = 0xFF192B3A.toInt(),
            secondary = 0xFF4F6170.toInt()
        )
    }

    private fun isDarkWidget(context: Context, themeMode: String): Boolean = when (themeMode.uppercase()) {
        "DARK" -> true
        "LIGHT" -> false
        else -> {
            val mask = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            mask == Configuration.UI_MODE_NIGHT_YES
        }
    }

    private fun requestCode(appWidgetId: Int, slot: Int, kind: Int): Int =
        abs((appWidgetId * 131) + (slot * 37) + kind).coerceAtLeast(1)

    private fun actionBroadcastPendingIntent(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        action: String,
        slot: Int,
        delta: Int
    ): PendingIntent {
        val intent = Intent(context, providerClass).apply {
            this.action = action
            putExtra(EXTRA_APP_WIDGET_ID, appWidgetId)
            putExtra(EXTRA_DELTA, delta)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(appWidgetId, slot, 1),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun selectDayPendingIntent(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        slot: Int,
        epochDay: Long
    ): PendingIntent {
        val intent = Intent(context, providerClass).apply {
            action = ACTION_SELECT_DAY
            putExtra(EXTRA_APP_WIDGET_ID, appWidgetId)
            putExtra(EXTRA_EPOCH_DAY, epochDay)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(appWidgetId, slot, 2),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun toggleTaskPendingIntent(
        context: Context,
        appWidgetId: Int,
        providerClass: Class<out AppWidgetProvider>,
        slot: Int,
        taskId: Long
    ): PendingIntent {
        val intent = Intent(context, providerClass).apply {
            action = ACTION_TOGGLE_TASK
            putExtra(EXTRA_APP_WIDGET_ID, appWidgetId)
            putExtra(EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode(appWidgetId, slot, 3),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openPlanPendingIntent(
        context: Context,
        appWidgetId: Int,
        slot: Int,
        section: String,
        calendarEpochDay: Long? = null,
        categoryId: Long? = null
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TaskReminderWorker.EXTRA_OPEN_TAB, "PLAN")
            putExtra(EXTRA_OPEN_PLAN_SECTION, section)
            if (calendarEpochDay != null) putExtra(EXTRA_CALENDAR_EPOCH_DAY, calendarEpochDay)
            if (categoryId != null) putExtra(EXTRA_CATEGORY_ID, categoryId)
        }
        return PendingIntent.getActivity(
            context,
            requestCode(appWidgetId, slot, 4),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openTaskPendingIntent(
        context: Context,
        appWidgetId: Int,
        slot: Int,
        taskId: Long
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TaskReminderWorker.EXTRA_OPEN_TAB, "PLAN")
            putExtra(EXTRA_OPEN_PLAN_SECTION, "TASKS")
            putExtra(TaskReminderWorker.EXTRA_TASK_ID, taskId)
        }
        return PendingIntent.getActivity(
            context,
            requestCode(appWidgetId, slot, 5),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openComposerPendingIntent(
        context: Context,
        appWidgetId: Int,
        slot: Int,
        epochDay: Long,
        categoryId: Long?
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TaskReminderWorker.EXTRA_OPEN_TAB, "PLAN")
            putExtra(EXTRA_OPEN_PLAN_SECTION, "TASKS")
            putExtra(EXTRA_OPEN_TASK_COMPOSER, true)
            putExtra(EXTRA_COMPOSER_EPOCH_DAY, epochDay)
            if (categoryId != null) putExtra(EXTRA_CATEGORY_ID, categoryId)
        }
        return PendingIntent.getActivity(
            context,
            requestCode(appWidgetId, slot, 6),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

abstract class BasePlannerWidgetProvider(
    private val defaultVariant: PlannerWidgetVariant
) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        val cls = this::class.java
        CoroutineScope(Dispatchers.IO).launch {
            try {
                for (id in appWidgetIds) {
                    PlannerWidgetUpdater.refreshSingleWidget(
                        context = appContext,
                        manager = appWidgetManager,
                        appWidgetId = id,
                        providerClass = cls,
                        defaultVariant = defaultVariant
                    )
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        PlannerWidgetUpdater.handleBroadcast(
            context = context,
            intent = intent,
            providerClass = this::class.java,
            defaultVariant = defaultVariant
        )
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        for (id in appWidgetIds) {
            WidgetPrefs.removeConfig(context, id)
        }
    }
}

class QuickTaskWidgetProvider : BasePlannerWidgetProvider(PlannerWidgetVariant.TODAY_TASK)
class TaskListWidgetProvider : BasePlannerWidgetProvider(PlannerWidgetVariant.STANDARD)
class ScheduleWidgetProvider : BasePlannerWidgetProvider(PlannerWidgetVariant.WEEK_GRID)
class MonthlyOverviewWidgetProvider : BasePlannerWidgetProvider(PlannerWidgetVariant.MONTHLY_DARK)

class WidgetPinSuccessReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PlannerWidgetUpdater.ACTION_PIN_SUCCESS) return
        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) return
        val familyName = intent.getStringExtra(PlannerWidgetUpdater.EXTRA_WIDGET_FAMILY)
        val family = PlannerWidgetFamily.entries.firstOrNull { it.name == familyName }
            ?: PlannerWidgetFamily.QUICK_TASK
        val fallback = PlannerWidgetVariant.forFamily(family).first()
        val cfg = WidgetPrefs.consumePendingPinConfig(context, family, fallback)
        WidgetPrefs.saveConfig(context, appWidgetId, cfg)

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PlannerWidgetUpdater.refreshAll(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
