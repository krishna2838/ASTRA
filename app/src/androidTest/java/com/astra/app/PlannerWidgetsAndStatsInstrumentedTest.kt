package com.astra.app

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.TaskPriority
import com.astra.app.widget.MonthlyOverviewWidgetProvider
import com.astra.app.widget.PlannerWidgetConfig
import com.astra.app.widget.PlannerWidgetFamily
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.widget.PlannerWidgetVariant
import com.astra.app.widget.QuickTaskWidgetProvider
import com.astra.app.widget.ScheduleWidgetProvider
import com.astra.app.widget.TaskListWidgetProvider
import com.astra.app.widget.WidgetPrefs
import com.astra.app.worker.TaskReminderWorker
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
        val cfg = PlannerWidgetConfig(
            variant = PlannerWidgetVariant.WEEK,
            categoryId = 2L,
            selectedEpochDay = LocalDate.of(2026, 12, 3).toEpochDay(),
            focusIndex = 1,
            themeMode = "DARK"
        )
        WidgetPrefs.saveConfig(context, appWidgetId = 777, config = cfg)
        val loaded = WidgetPrefs.loadConfig(context, appWidgetId = 777, defaultVariant = PlannerWidgetVariant.STANDARD)
        assertEquals(PlannerWidgetVariant.WEEK, loaded.variant)
        assertEquals(2L, loaded.categoryId)
        assertEquals("DARK", loaded.themeMode)

        WidgetPrefs.removeConfig(context, 777)
        val reset = WidgetPrefs.loadConfig(context, appWidgetId = 777, defaultVariant = PlannerWidgetVariant.STANDARD)
        assertEquals(PlannerWidgetVariant.STANDARD, reset.variant)
        assertNull(reset.categoryId)

        WidgetPrefs.savePendingPinConfig(context, PlannerWidgetVariant.MONTHLY_LIGHT, categoryId = 3L, themeMode = "LIGHT")
        val consumed = WidgetPrefs.consumePendingPinConfig(
            context,
            PlannerWidgetFamily.MONTHLY_OVERVIEW,
            PlannerWidgetVariant.MONTHLY_DARK
        )
        assertEquals(PlannerWidgetVariant.MONTHLY_LIGHT, consumed.variant)
        assertEquals(3L, consumed.categoryId)
        assertEquals("LIGHT", consumed.themeMode)
    }

    @Test
    fun allNineWidgetVariantsBuildRemoteViewsAndToggleActionUpdatesRoom() = runBlocking {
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

        PlannerWidgetVariant.entries.forEachIndexed { idx, variant ->
            val widgetId = 900 + idx
            WidgetPrefs.saveConfig(
                context,
                widgetId,
                PlannerWidgetConfig(variant = variant, themeMode = variant.defaultThemeMode)
            )
            val providerCls = when (variant.family) {
                PlannerWidgetFamily.QUICK_TASK -> QuickTaskWidgetProvider::class.java
                PlannerWidgetFamily.TASK_LIST -> TaskListWidgetProvider::class.java
                PlannerWidgetFamily.SCHEDULE_PLANNING -> ScheduleWidgetProvider::class.java
                PlannerWidgetFamily.MONTHLY_OVERVIEW -> MonthlyOverviewWidgetProvider::class.java
            }
            val rv = PlannerWidgetUpdater.buildRemoteViews(
                context = context,
                appWidgetId = widgetId,
                providerClass = providerCls,
                defaultVariant = variant,
                tasks = tasks,
                categories = categories,
                today = today
            )
            assertNotNull(rv)
        }

        // Toggle via widget action and verify persistence
        val toggleIntent = Intent(context, QuickTaskWidgetProvider::class.java).apply {
            action = PlannerWidgetUpdater.ACTION_TOGGLE_TASK
            putExtra(PlannerWidgetUpdater.EXTRA_APP_WIDGET_ID, 900)
            putExtra(PlannerWidgetUpdater.EXTRA_TASK_ID, taskId)
        }
        PlannerWidgetUpdater.handleBroadcast(
            context = context,
            intent = toggleIntent,
            providerClass = QuickTaskWidgetProvider::class.java,
            defaultVariant = PlannerWidgetVariant.TODAY_TASK
        )
        // Wait briefly for coroutine IO completion
        kotlinx.coroutines.delay(500)
        val refreshed = db.productivityDao().getTaskByIdOnce(taskId)
        assertNotNull(refreshed)
        assertTrue(refreshed!!.isCompleted)
        assertNotNull(refreshed.completedAt)
    }

    @Test
    fun extractDeepLinkParsesComposerCalendarAndTaskExtras() {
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

        val nonPlan = PlannerWidgetUpdater.extractDeepLink(Intent())
        assertNull(nonPlan)
        assertFalse(req.openComposer.not())
    }
}
