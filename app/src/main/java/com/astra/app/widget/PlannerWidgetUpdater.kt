package com.astra.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.astra.app.MainActivity
import com.astra.app.R
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.data.model.ReadinessTier
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.worker.TaskReminderWorker
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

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

    const val ACTION_WIDGET_ADD_WATER = "com.astra.app.widget.ACTION_WIDGET_ADD_WATER"
    const val ACTION_WIDGET_TOGGLE_TASK = "com.astra.app.widget.ACTION_WIDGET_TOGGLE_TASK"
    const val ACTION_PIN_SUCCESS = "com.astra.app.widget.ACTION_PIN_SUCCESS"

    const val EXTRA_WATER_ML = "extra_water_ml"
    const val EXTRA_WATER_LABEL = "extra_water_label"
    const val EXTRA_TASK_ID = TaskReminderWorker.EXTRA_TASK_ID
    const val EXTRA_APP_WIDGET_ID = AppWidgetManager.EXTRA_APPWIDGET_ID
    const val EXTRA_WIDGET_KIND = "extra_widget_kind"

    const val EXTRA_LAUNCH_ACTION = "extra_launch_action"
    const val ACTION_LAUNCH_BARCODE_SCANNER = "LAUNCH_BARCODE_SCANNER"
    const val ACTION_LAUNCH_WORKOUTS = "LAUNCH_WORKOUTS"
    const val ACTION_LAUNCH_NUTRITION = "LAUNCH_NUTRITION"
    const val ACTION_LAUNCH_WELLNESS = "LAUNCH_WELLNESS"

    const val EXTRA_OPEN_PLAN_SECTION = "extra_open_plan_section"
    const val EXTRA_OPEN_TASK_COMPOSER = "extra_open_task_composer"
    const val EXTRA_COMPOSER_EPOCH_DAY = "extra_composer_epoch_day"
    const val EXTRA_CALENDAR_EPOCH_DAY = "extra_calendar_epoch_day"
    const val EXTRA_CATEGORY_ID = "extra_category_id"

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

    fun extractLaunchAction(intent: Intent?): String? =
        intent?.getStringExtra(EXTRA_LAUNCH_ACTION)?.takeIf { it.isNotBlank() }

    private data class SnapshotData(
        val todayEpochDay: Long,
        val waterMl: Int,
        val waterTargetMl: Int,
        val caloriesEaten: Int,
        val calorieTarget: Int,
        val proteinEatenG: Double,
        val proteinTargetG: Int,
        val readinessScore: Int,
        val readinessTierLabel: String,
        val hasReadinessData: Boolean,
        val tasks: List<TaskEntity>,
        val categories: List<TaskCategoryEntity>
    )

    private suspend fun loadSnapshot(context: Context): SnapshotData {
        val appContext = context.applicationContext
        UserSessionManager.ensureInitialized(appContext)
        val activeUserId = UserSessionManager.getActiveUserId(appContext)
        val aiPrefs = AiPreferences(appContext, activeUserId)
        val db = AstraDatabase.getInstance(appContext, activeUserId)
        val today = LocalDate.now()
        val todayEpochDay = today.toEpochDay()

        val profile = db.profileDao().getProfileOnce()
        val goalHistory = db.nutritionDao().getAllNutritionGoalHistoryOnce()
            .filter { it.effectiveEpochDay <= todayEpochDay }
            .maxByOrNull { it.effectiveEpochDay }
        val computedTargets = profile?.let {
            HealthCalculations.computePersonalizedTargets(
                weightKg = it.currentWeightKg,
                heightCm = it.heightCm,
                age = it.age,
                gender = it.gender,
                activityLevel = it.activityLevel,
                goal = it.goal
            )
        }

        val calorieTarget = aiPrefs.getCalorieTargetOverride()
            ?: goalHistory?.calorieTarget
            ?: computedTargets?.calorieTarget
            ?: 2000
        val proteinTargetG = aiPrefs.getProteinTargetOverride()
            ?: goalHistory?.proteinTargetG
            ?: computedTargets?.proteinTargetG
            ?: 150
        val waterTargetMl = aiPrefs.getWaterTargetOverrideMl()
            ?: computedTargets?.waterTargetMl
            ?: 3000

        val foodLogs = db.nutritionDao().observeFoodLogsForDay(todayEpochDay).first()
        val waterLogs = db.hydrationDao().observeWaterLogsForDay(todayEpochDay).first()
        val sleepLogs = db.wellnessDao().getAllSleepLogsOnce()
        val workoutSessions = db.workoutDao().getAllSessionsOnce()
        val workoutSets = db.workoutDao().getAllSetsOnce()
        val habits = db.wellnessDao().getAllHabitsOnce()
        val habitLogs = db.wellnessDao().getAllHabitLogsOnce()
        val tasks = db.productivityDao().getAllTasksOnce()
        val categories = db.productivityDao().getAllTaskCategoriesOnce()

        val readiness = WellnessCalculations.computeDailyReadiness(
            epochDay = todayEpochDay,
            sleepTargetHours = profile?.sleepTargetHours ?: 8.0,
            waterTargetMl = waterTargetMl,
            sleepLogs = sleepLogs,
            workoutSessions = workoutSessions,
            workoutSets = workoutSets,
            waterLogsForDay = waterLogs,
            habits = habits,
            habitLogs = habitLogs
        )
        val tierLabel = when (readiness.tier) {
            ReadinessTier.PEAK -> "Peak"
            ReadinessTier.STEADY -> "Steady"
            ReadinessTier.RECOVERY -> "Recovery"
        }

        return SnapshotData(
            todayEpochDay = todayEpochDay,
            waterMl = waterLogs.sumOf { it.amountMl },
            waterTargetMl = waterTargetMl,
            caloriesEaten = foodLogs.sumOf { it.calories },
            calorieTarget = calorieTarget,
            proteinEatenG = foodLogs.sumOf { it.proteinG },
            proteinTargetG = proteinTargetG,
            readinessScore = readiness.score,
            readinessTierLabel = tierLabel,
            hasReadinessData = readiness.hasAnyRealData,
            tasks = tasks,
            categories = categories
        )
    }

    suspend fun refreshAll(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        val snapshot = loadSnapshot(appContext)

        val qaIds = manager.getAppWidgetIds(ComponentName(appContext, QuickActionsWidgetProvider::class.java))
        if (qaIds.isNotEmpty()) {
            val views = buildQuickActionsRemoteViews(appContext)
            qaIds.forEach { id -> manager.updateAppWidget(id, views) }
        }

        val waterIds = manager.getAppWidgetIds(ComponentName(appContext, WaterWidgetProvider::class.java))
        if (waterIds.isNotEmpty()) {
            val views = buildWaterRemoteViews(appContext, snapshot.waterMl, snapshot.waterTargetMl)
            waterIds.forEach { id -> manager.updateAppWidget(id, views) }
        }

        val taskIds = manager.getAppWidgetIds(ComponentName(appContext, TodayTasksWidgetProvider::class.java))
        for (id in taskIds) {
            val cfg = WidgetPrefs.loadConfig(appContext, id, AstraWidgetKind.TODAY_TASKS)
            val views = buildTodayTasksRemoteViews(
                context = appContext,
                appWidgetId = id,
                tasks = snapshot.tasks,
                categories = snapshot.categories,
                categoryId = cfg.categoryId,
                todayEpochDay = snapshot.todayEpochDay
            )
            manager.updateAppWidget(id, views)
        }

        val snapIds = manager.getAppWidgetIds(ComponentName(appContext, DailySnapshotWidgetProvider::class.java))
        if (snapIds.isNotEmpty()) {
            val views = buildDailySnapshotRemoteViews(appContext, snapshot)
            snapIds.forEach { id -> manager.updateAppWidget(id, views) }
        }
    }

    fun buildQuickActionsRemoteViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_quick_actions)
        views.setOnClickPendingIntent(
            R.id.qa_btn_water,
            addWaterBroadcastPendingIntent(context, 4101, 250, "Widget +250 ml")
        )
        views.setOnClickPendingIntent(
            R.id.qa_btn_scan,
            launchActionActivityPendingIntent(context, 4102, ACTION_LAUNCH_BARCODE_SCANNER)
        )
        views.setOnClickPendingIntent(
            R.id.qa_btn_task,
            quickTaskOverlayPendingIntent(context, 4103)
        )
        views.setOnClickPendingIntent(
            R.id.qa_btn_workout,
            launchActionActivityPendingIntent(context, 4104, ACTION_LAUNCH_WORKOUTS)
        )
        return views
    }

    fun buildWaterRemoteViews(
        context: Context,
        waterMl: Int,
        waterTargetMl: Int
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_water)
        val safeTarget = waterTargetMl.coerceAtLeast(500)
        val pct = ((waterMl * 100f) / safeTarget.toFloat()).roundToInt().coerceIn(0, 100)
        views.setTextViewText(R.id.water_pct_text, "$pct%")
        views.setTextViewText(R.id.water_value_text, "${formatLiters(waterMl)} / ${formatLiters(safeTarget)}")
        views.setProgressBar(R.id.water_progress, 100, pct, false)

        val openNutrition = launchActionActivityPendingIntent(context, 4200, ACTION_LAUNCH_NUTRITION)
        views.setOnClickPendingIntent(R.id.water_root, openNutrition)
        views.setOnClickPendingIntent(
            R.id.water_btn_250,
            addWaterBroadcastPendingIntent(context, 4201, 250, "Widget +250 ml")
        )
        views.setOnClickPendingIntent(
            R.id.water_btn_500,
            addWaterBroadcastPendingIntent(context, 4202, 500, "Widget +500 ml")
        )
        return views
    }

    fun buildTodayTasksRemoteViews(
        context: Context,
        appWidgetId: Int,
        tasks: List<TaskEntity>,
        categories: List<TaskCategoryEntity>,
        categoryId: Long? = null,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_today_tasks)
        val scoped = tasks.filter { categoryId == null || it.categoryId == categoryId }
        val pendingTodayOrOverdue = scoped.filter {
            !it.isCompleted && (it.dueEpochDay == null || it.dueEpochDay <= todayEpochDay)
        }.sortedWith(
            compareBy<TaskEntity> { it.dueEpochDay ?: Long.MAX_VALUE }
                .thenBy { it.dueMinuteOfDay ?: Int.MAX_VALUE }
                .thenBy { it.priority.sortOrder }
        )
        val displayTasks = pendingTodayOrOverdue.ifEmpty {
            scoped.filter { !it.isCompleted }.sortedBy { it.dueEpochDay ?: Long.MAX_VALUE }
        }
        val catName = categoryId?.let { cid -> categories.firstOrNull { it.id == cid }?.name }
        views.setTextViewText(R.id.tasks_title, catName ?: "Today's Tasks")
        views.setTextViewText(R.id.tasks_count, "${displayTasks.size} pending")
        val basePiCode = 100_000 + ((appWidgetId and 0xFFFF) * 50)
        views.setOnClickPendingIntent(R.id.tasks_btn_add, quickTaskOverlayPendingIntent(context, basePiCode))
        views.setOnClickPendingIntent(
            R.id.tasks_root,
            openPlanPendingIntent(context, basePiCode + 1, taskId = null, categoryId = categoryId)
        )

        val rowIds = listOf(R.id.task_row_1, R.id.task_row_2, R.id.task_row_3, R.id.task_row_4)
        val checkIds = listOf(R.id.task_check_1, R.id.task_check_2, R.id.task_check_3, R.id.task_check_4)
        val titleIds = listOf(R.id.task_title_1, R.id.task_title_2, R.id.task_title_3, R.id.task_title_4)
        val metaIds = listOf(R.id.task_meta_1, R.id.task_meta_2, R.id.task_meta_3, R.id.task_meta_4)

        val visibleRows = displayTasks.take(4)
        if (visibleRows.isEmpty()) {
            views.setViewVisibility(R.id.tasks_empty_text, View.VISIBLE)
        } else {
            views.setViewVisibility(R.id.tasks_empty_text, View.GONE)
        }

        rowIds.forEachIndexed { idx, rowId ->
            val task = visibleRows.getOrNull(idx)
            if (task == null) {
                views.setViewVisibility(rowId, View.GONE)
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                views.setTextViewText(checkIds[idx], if (task.isCompleted) "✓" else "○")
                views.setTextViewText(titleIds[idx], task.title)
                val metaText = when {
                    task.dueMinuteOfDay != null -> PlannerDateTime.formatTime(task.dueMinuteOfDay)
                    task.dueEpochDay != null && task.dueEpochDay < todayEpochDay -> "Overdue"
                    else -> ""
                }
                views.setTextViewText(metaIds[idx], metaText)

                val toggleIntent = Intent(context, WidgetActionReceiver::class.java).apply {
                    action = ACTION_WIDGET_TOGGLE_TASK
                    putExtra(EXTRA_TASK_ID, task.id)
                    putExtra(EXTRA_APP_WIDGET_ID, appWidgetId)
                }
                val togglePi = PendingIntent.getBroadcast(
                    context,
                    basePiCode + 10 + idx,
                    toggleIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(checkIds[idx], togglePi)
                views.setOnClickPendingIntent(
                    titleIds[idx],
                    openPlanPendingIntent(context, basePiCode + 20 + idx, taskId = task.id, categoryId = categoryId)
                )
            }
        }

        return views
    }

    private fun buildDailySnapshotRemoteViews(
        context: Context,
        snapshot: SnapshotData
    ): RemoteViews = buildDailySnapshotRemoteViews(
        context = context,
        caloriesLeft = (snapshot.calorieTarget - snapshot.caloriesEaten).coerceAtLeast(0),
        calorieTarget = snapshot.calorieTarget,
        proteinLeftG = (snapshot.proteinTargetG - snapshot.proteinEatenG.roundToInt()).coerceAtLeast(0),
        proteinTargetG = snapshot.proteinTargetG,
        waterMl = snapshot.waterMl,
        waterTargetMl = snapshot.waterTargetMl,
        readinessScore = snapshot.readinessScore,
        readinessLabel = if (snapshot.hasReadinessData) snapshot.readinessTierLabel else "Log sleep/water",
        hasReadinessData = snapshot.hasReadinessData
    )

    fun buildDailySnapshotRemoteViews(
        context: Context,
        caloriesLeft: Int,
        calorieTarget: Int,
        proteinLeftG: Int,
        proteinTargetG: Int,
        waterMl: Int,
        waterTargetMl: Int,
        readinessScore: Int,
        readinessLabel: String,
        hasReadinessData: Boolean = true
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_daily_snapshot)
        views.setTextViewText(R.id.snap_cal_value, "$caloriesLeft kcal")
        views.setTextViewText(R.id.snap_cal_sub, "of $calorieTarget goal")
        views.setTextViewText(R.id.snap_protein_value, "${proteinLeftG}g")
        views.setTextViewText(R.id.snap_protein_sub, "of ${proteinTargetG}g goal")

        val safeWaterTarget = waterTargetMl.coerceAtLeast(500)
        val waterPct = ((waterMl * 100f) / safeWaterTarget.toFloat()).roundToInt().coerceIn(0, 100)
        views.setTextViewText(R.id.snap_water_value, "${formatLiters(waterMl)} / ${formatLiters(safeWaterTarget)}")
        views.setTextViewText(R.id.snap_water_sub, "$waterPct% of goal")

        views.setTextViewText(R.id.snap_readiness_value, if (hasReadinessData) "$readinessScore%" else "--%")
        views.setTextViewText(R.id.snap_readiness_sub, readinessLabel)

        val nutritionPi = launchActionActivityPendingIntent(context, 4601, ACTION_LAUNCH_NUTRITION)
        val wellnessPi = launchActionActivityPendingIntent(context, 4602, ACTION_LAUNCH_WELLNESS)
        views.setOnClickPendingIntent(R.id.snap_tile_cal, nutritionPi)
        views.setOnClickPendingIntent(R.id.snap_tile_protein, nutritionPi)
        views.setOnClickPendingIntent(R.id.snap_tile_water, nutritionPi)
        views.setOnClickPendingIntent(R.id.snap_tile_readiness, wellnessPi)
        return views
    }

    private fun addWaterBroadcastPendingIntent(
        context: Context,
        requestCode: Int,
        amountMl: Int,
        label: String
    ): PendingIntent {
        val intent = Intent(context, WidgetActionReceiver::class.java).apply {
            action = ACTION_WIDGET_ADD_WATER
            putExtra(EXTRA_WATER_ML, amountMl)
            putExtra(EXTRA_WATER_LABEL, label)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun launchActionActivityPendingIntent(
        context: Context,
        requestCode: Int,
        launchAction: String
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_LAUNCH_ACTION, launchAction)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun quickTaskOverlayPendingIntent(
        context: Context,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, QuickTaskOverlayActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun openPlanPendingIntent(
        context: Context,
        requestCode: Int,
        taskId: Long?,
        categoryId: Long?
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TaskReminderWorker.EXTRA_OPEN_TAB, "PLAN")
            putExtra(EXTRA_OPEN_PLAN_SECTION, "TASKS")
            if (taskId != null && taskId > 0L) putExtra(EXTRA_TASK_ID, taskId)
            if (categoryId != null && categoryId > 0L) putExtra(EXTRA_CATEGORY_ID, categoryId)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun formatLiters(ml: Int): String {
        val liters = ml / 1000.0
        return String.format(Locale.US, "%.1fL", liters)
    }
}
