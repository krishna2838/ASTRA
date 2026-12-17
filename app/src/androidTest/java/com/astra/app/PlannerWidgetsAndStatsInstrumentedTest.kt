package com.astra.app

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.TaskPriority
import com.astra.app.widget.AstraWidgetConfig
import com.astra.app.widget.AstraWidgetKind
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.widget.WidgetActionReceiver
import com.astra.app.widget.WidgetPrefs
import com.astra.app.worker.TaskReminderWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class PlannerWidgetsAndStatsInstrumentedTest {

    private val context = ApplicationProvider.getApplicationContext<AstraApplication>()
    private lateinit var db: AstraDatabase
    private val insertedTaskIds = mutableListOf<Long>()

    @Before
    fun setup() {
        db = AstraDatabase.getInstance(context)
        WidgetPrefs.clearAll(context)
    }

    @After
    fun tearDown() = runBlocking {
        insertedTaskIds.forEach { id ->
            db.productivityDao().getTaskByIdOnce(id)?.let { db.productivityDao().deleteTask(it) }
        }
        insertedTaskIds.clear()
        WidgetPrefs.clearAll(context)
    }

    @Test
    fun widgetPrefsPersistAndConsumePendingPinPerWidgetId() {
        val cfg = AstraWidgetConfig(
            kind = AstraWidgetKind.TODAY_TASKS,
            categoryId = 2L
        )
        WidgetPrefs.saveConfig(context, appWidgetId = 777, config = cfg)
        val loaded = WidgetPrefs.loadConfig(context, appWidgetId = 777, defaultKind = AstraWidgetKind.TODAY_TASKS)
        assertEquals(AstraWidgetKind.TODAY_TASKS, loaded.kind)
        assertEquals(2L, loaded.categoryId)

        WidgetPrefs.removeConfig(context, 777)
        val reset = WidgetPrefs.loadConfig(context, appWidgetId = 777, defaultKind = AstraWidgetKind.TODAY_TASKS)
        assertEquals(AstraWidgetKind.TODAY_TASKS, reset.kind)
        assertNull(reset.categoryId)

        WidgetPrefs.savePendingPinConfig(context, AstraWidgetKind.TODAY_TASKS, categoryId = 3L)
        val consumed = WidgetPrefs.consumePendingPinConfig(context, AstraWidgetKind.TODAY_TASKS)
        assertEquals(AstraWidgetKind.TODAY_TASKS, consumed.kind)
        assertEquals(3L, consumed.categoryId)
    }

    @Test
    fun allFourAstraWidgetsBuildRemoteViewsAndActionsUpdateRoom() = runBlocking {
        val today = LocalDate.now()
        val taskId = db.productivityDao().insertTask(
            TaskEntity(
                title = "Widget Instrumented Task",
                priority = TaskPriority.HIGH,
                dueEpochDay = today.toEpochDay(),
                dueMinuteOfDay = 18 * 60,
                isCompleted = false
            )
        )
        insertedTaskIds += taskId

        val tasks = db.productivityDao().getAllTasksOnce()
        val categories = listOf(TaskCategoryEntity(id = 1L, name = "Work"))

        assertNotNull(PlannerWidgetUpdater.buildQuickActionsRemoteViews(context))
        assertNotNull(PlannerWidgetUpdater.buildWaterRemoteViews(context, waterMl = 1250, waterTargetMl = 3000))
        assertNotNull(
            PlannerWidgetUpdater.buildTodayTasksRemoteViews(
                context = context,
                appWidgetId = 901,
                tasks = tasks,
                categories = categories,
                todayEpochDay = today.toEpochDay()
            )
        )
        assertNotNull(
            PlannerWidgetUpdater.buildDailySnapshotRemoteViews(
                context = context,
                caloriesLeft = 1400,
                calorieTarget = 2200,
                proteinLeftG = 85,
                proteinTargetG = 160,
                waterMl = 1500,
                waterTargetMl = 3000,
                readinessScore = 88,
                readinessLabel = "Ready"
            )
        )

        val beforeWater = db.hydrationDao().observeWaterLogsForDay(today.toEpochDay()).first().sumOf { it.amountMl }
        val waterIntent = Intent(PlannerWidgetUpdater.ACTION_WIDGET_ADD_WATER).apply {
            putExtra(PlannerWidgetUpdater.EXTRA_WATER_ML, 250)
            putExtra(PlannerWidgetUpdater.EXTRA_WATER_LABEL, "Test Widget")
        }
        WidgetActionReceiver.handleIntent(context, waterIntent)
        val afterWater = db.hydrationDao().observeWaterLogsForDay(today.toEpochDay()).first().sumOf { it.amountMl }
        assertEquals(beforeWater + 250, afterWater)

        val toggleIntent = Intent(PlannerWidgetUpdater.ACTION_WIDGET_TOGGLE_TASK).apply {
            putExtra(PlannerWidgetUpdater.EXTRA_APP_WIDGET_ID, 901)
            putExtra(PlannerWidgetUpdater.EXTRA_TASK_ID, taskId)
        }
        WidgetActionReceiver.handleIntent(context, toggleIntent)
        val refreshed = db.productivityDao().getTaskByIdOnce(taskId)
        assertNotNull(refreshed)
        assertTrue(refreshed!!.isCompleted)
        assertNotNull(refreshed.completedAt)
    }

    @Test
    fun extractDeepLinkAndLaunchActionParseExtras() {
        val day = LocalDate.of(2026, 12, 4).toEpochDay()
        val composerIntent = Intent().apply {
            putExtra(TaskReminderWorker.EXTRA_OPEN_TAB, "PLAN")
            putExtra(PlannerWidgetUpdater.EXTRA_OPEN_PLAN_SECTION, "TASKS")
            putExtra(PlannerWidgetUpdater.EXTRA_OPEN_TASK_COMPOSER, true)
            putExtra(PlannerWidgetUpdater.EXTRA_COMPOSER_EPOCH_DAY, day)
            putExtra(PlannerWidgetUpdater.EXTRA_CATEGORY_ID, 4L)
        }
        val req = PlannerWidgetUpdater.extractDeepLink(composerIntent)
        assertNotNull(req)
        assertEquals("TASKS", req!!.section)
        assertTrue(req.openComposer)
        assertEquals(day, req.composerEpochDay)
        assertEquals(4L, req.categoryId)
        assertNull(req.taskId)

        val scanIntent = Intent().apply {
            putExtra(PlannerWidgetUpdater.EXTRA_LAUNCH_ACTION, PlannerWidgetUpdater.ACTION_LAUNCH_BARCODE_SCANNER)
        }
        assertEquals(PlannerWidgetUpdater.ACTION_LAUNCH_BARCODE_SCANNER, PlannerWidgetUpdater.extractLaunchAction(scanIntent))

        val nonPlan = PlannerWidgetUpdater.extractDeepLink(Intent())
        assertNull(nonPlan)
        assertFalse(req.openComposer.not())
    }
}
