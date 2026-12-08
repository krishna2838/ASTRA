package com.astra.app

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.model.TaskDraftInput
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.repository.AstraRepository
import com.astra.app.worker.TaskReminderScheduler
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class Migration6To7AndPlannerTest {

    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AstraDatabase::class.java,
        emptyList(),
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    fun migration6To7PreservesExistingTasksAndSeedsCategories() = runBlocking {
        val dbName = "migration_6_to_7_test.db"
        val pendingDue = LocalDate.of(2026, 12, 4).toEpochDay()
        val doneAt = 1_765_000_000_000L

        migrationHelper.createDatabase(dbName, 6).apply {
            execSQL(
                """
                INSERT INTO tasks (id, title, priority, dueEpochDay, isCompleted, completedAt, createdAt)
                VALUES
                    (101, 'Legacy Pending Task', 'HIGH', $pendingDue, 0, NULL, 1764000000000),
                    (102, 'Legacy Completed Task', 'LOW', $pendingDue, 1, $doneAt, 1764000100000)
                """.trimIndent()
            )
            close()
        }

        val migratedDb = migrationHelper.runMigrationsAndValidate(
            dbName,
            7,
            true,
            AstraDatabase.MIGRATION_6_7
        )
        migratedDb.close()

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val roomDb = Room.databaseBuilder(context, AstraDatabase::class.java, dbName)
            .addMigrations(
                AstraDatabase.MIGRATION_6_7,
                AstraDatabase.MIGRATION_7_8,
                AstraDatabase.MIGRATION_8_9,
                AstraDatabase.MIGRATION_9_10
            )
            .allowMainThreadQueries()
            .build()
        try {
            val cats = roomDb.productivityDao().getAllTaskCategoriesOnce()
            assertEquals(listOf("Work", "Personal", "Wishlist", "Birthday"), cats.map { it.name })

            val tasks = roomDb.productivityDao().getAllTasksOnce().sortedBy { it.id }
            assertEquals(2, tasks.size)

            val pending = tasks[0]
            assertEquals(101L, pending.id)
            assertEquals("Legacy Pending Task", pending.title)
            assertEquals(TaskPriority.HIGH, pending.priority)
            assertEquals(pendingDue, pending.dueEpochDay)
            assertNull(pending.categoryId)
            assertNull(pending.completedAt)
            assertFalse(pending.isFlagged)

            val done = tasks[1]
            assertEquals(102L, done.id)
            assertEquals(doneAt, done.completedAt)
            assertTrue(done.isCompleted)
            assertNull(done.categoryId)
        } finally {
            roomDb.close()
            context.deleteDatabase(dbName)
        }
    }

    @Test
    fun plannerLifecycleRemindersRescheduleCompleteReopenAndCategoryReassign() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AstraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AstraRepository(db)
            repo.ensureSeeded(context)

            val categories = db.productivityDao().getAllTaskCategoriesOnce()
            val work = categories.first { it.name == "Work" }
            val personal = categories.first { it.name == "Personal" }

            val futureDay = LocalDate.now().plusDays(10).toEpochDay()
            val movedDay = LocalDate.now().plusDays(11).toEpochDay()

            // Create Yoga class in Work with checklist and reminder
            val created = repo.saveTaskDraft(
                TaskDraftInput(
                    title = "Yoga class at 6pm",
                    priority = TaskPriority.HIGH,
                    categoryId = work.id,
                    dueEpochDay = futureDay,
                    dueMinuteOfDay = 18 * 60,
                    isFlagged = false,
                    reminderOffsetMinutes = 10,
                    subtasks = listOf("Bring mat", "Arrive 5m early")
                )
            )!!
            TaskReminderScheduler.scheduleOrCancelForTask(context, created)
            val wm = WorkManager.getInstance(context)
            val infosAfterCreate = wm.getWorkInfosForUniqueWork(TaskReminderScheduler.uniqueWorkName(created.id)).get()
            assertTrue(infosAfterCreate.any { it.state == WorkInfo.State.ENQUEUED })

            // Edit date & flag -> replaces reminder without duplicate task row
            val edited = repo.saveTaskDraft(
                TaskDraftInput(
                    editingTaskId = created.id,
                    title = "Yoga class at 6pm",
                    priority = TaskPriority.HIGH,
                    categoryId = work.id,
                    dueEpochDay = movedDay,
                    dueMinuteOfDay = 18 * 60,
                    isFlagged = true,
                    reminderOffsetMinutes = 0,
                    subtasks = listOf("Bring mat", "Arrive 5m early")
                )
            )!!
            TaskReminderScheduler.scheduleOrCancelForTask(context, edited)
            assertEquals(1, db.productivityDao().getAllTasksOnce().size)
            assertEquals(movedDay, edited.dueEpochDay)
            assertTrue(edited.isFlagged)

            // Toggle complete -> completedAt recorded and WorkManager reminder cancelled
            val completed = repo.toggleTask(edited)
            TaskReminderScheduler.scheduleOrCancelForTask(context, completed)
            assertNotNull(completed.completedAt)
            val infosAfterComplete = wm.getWorkInfosForUniqueWork(TaskReminderScheduler.uniqueWorkName(created.id)).get()
            assertTrue(infosAfterComplete.none { it.state == WorkInfo.State.ENQUEUED })

            // Reopen -> completedAt cleared and reminder re-enqueued
            val reopened = repo.toggleTask(completed)
            TaskReminderScheduler.scheduleOrCancelForTask(context, reopened)
            assertNull(reopened.completedAt)
            val infosAfterReopen = wm.getWorkInfosForUniqueWork(TaskReminderScheduler.uniqueWorkName(created.id)).get()
            assertTrue(infosAfterReopen.any { it.state == WorkInfo.State.ENQUEUED })

            // Category delete reassigns task atomically
            val customCat = repo.createTaskCategory("Fitness Custom")!!
            repo.bulkMoveTasksCategory(listOf(reopened.id), customCat.id)
            assertEquals(customCat.id, db.productivityDao().getTaskByIdOnce(reopened.id)?.categoryId)

            repo.deleteTaskCategory(customCat.id, personal.id)
            assertEquals(personal.id, db.productivityDao().getTaskByIdOnce(reopened.id)?.categoryId)

            // Cleanup WorkManager & delete task
            TaskReminderScheduler.cancelForTask(context, reopened.id)
            repo.deleteTask(reopened)
            assertNull(db.productivityDao().getTaskByIdOnce(reopened.id))
        } finally {
            db.close()
        }
    }
}
