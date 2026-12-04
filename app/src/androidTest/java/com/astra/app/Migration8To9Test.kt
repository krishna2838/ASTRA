package com.astra.app

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.local.AstraDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration8To9Test {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AstraDatabase::class.java
    )

    @Test
    fun migrate8To9_addsPrDetailColumnAndPreservesWorkoutSets() {
        val dbName = "migration-test-8-to-9"
        helper.createDatabase(dbName, 8).apply {
            execSQL(
                "INSERT INTO workout_sessions (id, dateEpochDay, title, startedAt, completedAt, notes) VALUES " +
                    "(10, 20780, 'Push Day', 1000, 5000, '')"
            )
            execSQL(
                "INSERT INTO workout_sets (id, sessionId, exerciseId, exerciseName, muscleGroup, setNumber, reps, weightKg, rpe, isPersonalRecord, loggedAt, sessionSetId) VALUES " +
                    "(100, 10, 1, 'Barbell Bench Press', 'CHEST', 1, 8, 60.0, 8.0, 1, 2000, NULL)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(dbName, 9, true, AstraDatabase.MIGRATION_8_9)
        migrated.query("SELECT exerciseName, weightKg, isPersonalRecord, prDetail FROM workout_sets WHERE id = 100").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Barbell Bench Press", c.getString(0))
            assertEquals(60.0, c.getDouble(1), 0.01)
            assertEquals(1, c.getInt(2))
            assertEquals("", c.getString(3))
        }
        migrated.close()
    }
}
