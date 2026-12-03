package com.astra.app

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.repository.StartWorkoutResult
import com.astra.app.data.repository.ToggleSessionSetResult
import com.astra.app.data.repository.WorkoutReplaceMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Migration5To6AndRoutineFlowTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AstraDatabase::class.java
    )

    @Test
    fun migrate5To6BackfillsCsvDuplicatesUnmatchedAndActiveSession() {
        val dbName = "migration-5-6-test.db"
        helper.createDatabase(dbName, 5).apply {
            // Seed catalog exercises (ID 10 and 11)
            execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, formCue, isBodyweight, gifUrl, videoUrl, localGifPath, instructions) VALUES " +
                    "(10, 'Barbell Bench Press', 'CHEST', 'Barbell', 'Cue', 0, '', '', '', ''), " +
                    "(11, 'Push-up', 'CHEST', 'Bodyweight', 'Cue', 1, '', '', '', '')"
            )
            // Legacy plans: Plan 1 has duplicate + unmatched; Plan 2 has empty CSV
            execSQL(
                "INSERT INTO workout_plans (id, name, subtitle, exerciseNamesCsv, isHomeFriendly) VALUES " +
                    "(1, 'Legacy Split', '3 moves', 'barbell bench press, Mystery Lift, Barbell Bench Press', 0), " +
                    "(2, 'Empty Legacy', '', '', 1)"
            )
            // Historical completed session (id=100) + Active session (id=101)
            execSQL(
                "INSERT INTO workout_sessions (id, dateEpochDay, title, startedAt, completedAt, notes) VALUES " +
                    "(100, 20000, 'Completed History', 1000, 2000, 'done'), " +
                    "(101, 20001, 'In Progress', 3000, NULL, '')"
            )
            execSQL(
                "INSERT INTO workout_sets (id, sessionId, exerciseId, exerciseName, muscleGroup, setNumber, reps, weightKg, rpe, isPersonalRecord, loggedAt) VALUES " +
                    "(500, 100, 10, 'Barbell Bench Press', 'CHEST', 1, 10, 60.0, 8.0, 0, 1500), " +
                    "(501, 101, 11, 'Push-up', 'CHEST', 1, 15, 0.0, 8.0, 0, 3500)"
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            dbName,
            6,
            true,
            AstraDatabase.MIGRATION_5_6
        )

        // Verify Plan 1 kept 3 ordered occurrences including duplicate and NULL for unmatched
        val reNames = mutableListOf<Pair<Long?, String>>()
        migrated.query("SELECT exerciseId, nameSnapshot FROM routine_exercise WHERE planId = 1 ORDER BY position ASC").use { c ->
            while (c.moveToNext()) {
                val exId = if (c.isNull(0)) null else c.getLong(0)
                reNames.add(exId to c.getString(1))
            }
        }
        assertEquals(3, reNames.size)
        assertEquals(10L, reNames[0].first)
        assertNull(reNames[1].first)
        assertEquals("Mystery Lift", reNames[1].second)
        assertEquals(10L, reNames[2].first)

        // Verify empty CSV Plan 2 produced 0 rows
        migrated.query("SELECT COUNT(*) FROM routine_exercise WHERE planId = 2").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0, c.getInt(0))
        }

        // Verify active session 101 was reconstructed and set 501 linked via sessionSetId
        migrated.query("SELECT sessionSetId FROM workout_sets WHERE id = 501").use { c ->
            assertTrue(c.moveToFirst())
            assertTrue(!c.isNull(0))
        }
        migrated.close()
    }

    @Test
    fun upperAFixtureDoubleTapAndSnapshotIsolationWorkCleanly() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, AstraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val inclineId = db.workoutDao().insertExercise(
                ExerciseEntity(
                    name = "Incline Bench Press (Dumbbell)",
                    muscleGroup = MuscleGroup.CHEST,
                    equipment = "Dumbbells",
                    formCue = "Controlled descent",
                    isBodyweight = false
                )
            )
            val pushupId = db.workoutDao().insertExercise(
                ExerciseEntity(
                    name = "Push-up",
                    muscleGroup = MuscleGroup.CHEST,
                    equipment = "Bodyweight",
                    formCue = "Full ROM",
                    isBodyweight = true
                )
            )
            val repo = AstraRepository(db)

            val planId = repo.saveRoutineDraft(
                RoutineEditorDraft(
                    title = "Upper A",
                    exercises = listOf(
                        RoutineExerciseDraft(
                            clientId = 1L,
                            exerciseId = inclineId,
                            nameSnapshot = "Incline Bench Press (Dumbbell)",
                            restSeconds = 90,
                            note = "Controlled descent",
                            repMode = RepMode.FIXED,
                            sets = listOf(
                                RoutineSetDraft(10L, kg = 12.0, repsMin = 12, repsMax = 12),
                                RoutineSetDraft(11L, kg = 14.0, repsMin = 10, repsMax = 10),
                                RoutineSetDraft(12L, kg = 16.0, repsMin = 8, repsMax = 8)
                            )
                        ),
                        RoutineExerciseDraft(
                            clientId = 2L,
                            exerciseId = pushupId,
                            nameSnapshot = "Push-up",
                            restSeconds = null,
                            note = "Bodyweight",
                            repMode = RepMode.RANGE,
                            sets = listOf(
                                RoutineSetDraft(20L, kg = null, repsMin = 12, repsMax = 12),
                                RoutineSetDraft(21L, kg = null, repsMin = 8, repsMax = 12)
                            )
                        )
                    )
                )
            )

            // Competing start check & ROUTINE-1 snapshot verification
            val startRes = repo.startWorkoutTransaction("Upper A", planId, 20000L)
            assertTrue(startRes is StartWorkoutResult.Started)
            val sessionId = (startRes as StartWorkoutResult.Started).sessionId

            val sessionGroups = repo.observeSessionExercisesWithSets(sessionId).first()
            assertEquals(2, sessionGroups.size)
            assertEquals(5, sessionGroups.sumOf { it.sets.size })
            assertEquals(0, repo.observeSetsForSession(sessionId).first().size)

            // Repeated different start must report conflict instead of silently finishing active session
            val conflictRes = repo.startWorkoutTransaction("Empty", null, 20000L, WorkoutReplaceMode.NONE)
            assertTrue(conflictRes is StartWorkoutResult.ConflictActiveSession)

            // Edit first actual to 12 kg x 11 reps and tap check twice rapidly
            val firstSet = sessionGroups.first().sets.sortedBy { it.position }.first()
            repo.updateSessionSetDraft(firstSet.id, "12", "11")
            val r1 = async(Dispatchers.Default) { repo.toggleSessionSetCompletion(firstSet.id, targetCompleted = true) }
            val r2 = async(Dispatchers.Default) { repo.toggleSessionSetCompletion(firstSet.id, targetCompleted = true) }
            awaitAll(r1, r2)

            val actuals = repo.observeSetsForSession(sessionId).first()
            assertEquals(1, actuals.size)
            assertEquals(132, (actuals.first().weightKg * actuals.first().reps).toInt())

            // Unchecking works cleanly and re-checking keeps 132 kg
            repo.toggleSessionSetCompletion(firstSet.id, targetCompleted = false)
            assertEquals(0, repo.observeSetsForSession(sessionId).first().size)
            repo.toggleSessionSetCompletion(firstSet.id, targetCompleted = true)
            assertEquals(1, repo.observeSetsForSession(sessionId).first().size)

            // Range row (8..12) cannot complete without concrete reps; valid with concrete 10 reps
            val pushupGroup = sessionGroups[1]
            val rangeRow = pushupGroup.sets.sortedBy { it.position }[1]
            val blankRangeAttempt = repo.toggleSessionSetCompletion(rangeRow.id, targetCompleted = true)
            assertEquals(ToggleSessionSetResult.InvalidInput, blankRangeAttempt)

            repo.updateSessionSetDraft(rangeRow.id, "", "10")
            val validBw = repo.toggleSessionSetCompletion(rangeRow.id, targetCompleted = true)
            assertTrue(validBw is ToggleSessionSetResult.Completed)
            assertNull((validBw as ToggleSessionSetResult.Completed).restSeconds) // Rest OFF

            // Edit template while session is running -> active session keeps starting title & rows
            repo.saveRoutineDraft(
                RoutineEditorDraft(
                    editingPlanId = planId,
                    title = "Upper A Renamed",
                    exercises = listOf(
                        RoutineExerciseDraft(
                            clientId = 1L,
                            exerciseId = pushupId,
                            nameSnapshot = "Push-up",
                            sets = listOf(RoutineSetDraft(1L, kg = null, repsMin = 15, repsMax = 15))
                        )
                    )
                )
            )
            val activeSession = db.workoutDao().getActiveSessionOnce()!!
            assertEquals("Upper A", activeSession.title)

            // Partial finish commits only the 2 completed sets
            repo.finishWorkoutSession(activeSession, "partial")
            assertEquals(2, repo.observeSetsForSession(sessionId).first().size)
        } finally {
            db.close()
        }
    }
}
