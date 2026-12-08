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
class Migration9To10Test {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AstraDatabase::class.java
    )

    @Test
    fun migrate9To10_addsScheduleDaysAndPersonalRecordsTable() {
        val dbName = "migration-test-9-to-10"
        helper.createDatabase(dbName, 9).apply {
            execSQL(
                "INSERT INTO workout_plans (id, name, subtitle, exerciseNamesCsv, isHomeFriendly) VALUES " +
                    "(5, 'Push A', 'Chest & Shoulders', 'Barbell Bench Press', 0)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(dbName, 10, true, AstraDatabase.MIGRATION_9_10)
        migrated.query("SELECT name, scheduleDaysCsv FROM workout_plans WHERE id = 5").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Push A", c.getString(0))
            assertEquals("", c.getString(1))
        }
        migrated.execSQL(
            "INSERT INTO personal_records (exerciseId, exerciseName, sessionId, weightKg, reps, estimatedOneRmKg, volumeKg, prDetail, achievedAt, sessionSetId) " +
                "VALUES (1, 'Barbell Bench Press', 10, 80.0, 5, 93.33, 400.0, '+5.0 kg', 123456, 20)"
        )
        migrated.query("SELECT exerciseName, weightKg, prDetail FROM personal_records WHERE exerciseId = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Barbell Bench Press", c.getString(0))
            assertEquals(80.0, c.getDouble(1), 0.01)
            assertEquals("+5.0 kg", c.getString(2))
        }
        migrated.close()
    }
}
