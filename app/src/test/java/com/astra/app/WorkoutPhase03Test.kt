package com.astra.app

import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ExerciseFuzzyMatcher
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.PersonalRecordEngine
import com.astra.app.data.model.WorkoutHistoryCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutPhase03Test {

    private val catalog = listOf(
        ExerciseEntity(
            id = 1L,
            name = "Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Barbell",
            formCue = "Retract shoulder blades"
        ),
        ExerciseEntity(
            id = 2L,
            name = "Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Barbell",
            formCue = "Duplicate with gif",
            gifUrl = "https://example.com/bench.gif"
        ),
        ExerciseEntity(
            id = 3L,
            name = "Pullups",
            muscleGroup = MuscleGroup.BACK,
            equipment = "Bodyweight",
            formCue = "Pull chest to bar",
            isBodyweight = true
        ),
        ExerciseEntity(
            id = 4L,
            name = "Triceps Pushdown - Rope Attachment",
            muscleGroup = MuscleGroup.ARMS,
            equipment = "Cable",
            formCue = "Lock elbows"
        )
    )

    @Test
    fun fuzzyMatcher_resolvesDuplicateExactNamesAliasesAndUnknownsCleanly() {
        val exact = ExerciseFuzzyMatcher.resolve("Barbell Bench Press", catalog)
        assertNotNull(exact)
        assertEquals(2L, exact!!.id)

        val alias = ExerciseFuzzyMatcher.resolve("Pull-Ups / Assisted Pull-Ups", catalog)
        assertNotNull(alias)
        assertEquals(3L, alias!!.id)

        val fuzzy = ExerciseFuzzyMatcher.resolve("Tricep Rope Pushdown", catalog)
        assertNotNull(fuzzy)
        assertEquals(4L, fuzzy!!.id)

        val unknown = ExerciseFuzzyMatcher.resolve("Completely Custom Unlisted Movement X99", catalog)
        assertNull(unknown)
    }

    @Test
    fun personalRecordEngine_detectsWeightVolumeEpleyAndBodyweightPrs() {
        val firstBaseline = PersonalRecordEngine.evaluateSet(
            weightKg = 60.0,
            reps = 8,
            isBodyweight = false,
            priorSets = emptyList()
        )
        assertFalse(firstBaseline.isPersonalRecord)
        assertEquals("", firstBaseline.detailLabel)

        val prior = listOf(
            WorkoutSetEntity(
                id = 10L,
                sessionId = 1L,
                exerciseId = 1L,
                exerciseName = "Barbell Bench Press",
                muscleGroup = MuscleGroup.CHEST,
                setNumber = 1,
                reps = 8,
                weightKg = 60.0
            )
        )

        val weightPr = PersonalRecordEngine.evaluateSet(
            weightKg = 62.5,
            reps = 8,
            isBodyweight = false,
            priorSets = prior
        )
        assertTrue(weightPr.isPersonalRecord)
        assertEquals("+2.5 kg", weightPr.detailLabel)

        val volPr = PersonalRecordEngine.evaluateSet(
            weightKg = 60.0,
            reps = 10,
            isBodyweight = false,
            priorSets = prior
        )
        assertTrue(volPr.isPersonalRecord)
        assertEquals("Best Vol", volPr.detailLabel)

        val noPr = PersonalRecordEngine.evaluateSet(
            weightKg = 60.0,
            reps = 6,
            isBodyweight = false,
            priorSets = prior
        )
        assertFalse(noPr.isPersonalRecord)

        val bwPrior = listOf(
            WorkoutSetEntity(
                id = 11L,
                sessionId = 1L,
                exerciseId = 3L,
                exerciseName = "Pullups",
                muscleGroup = MuscleGroup.BACK,
                setNumber = 1,
                reps = 10,
                weightKg = 0.0
            )
        )
        val bwPr = PersonalRecordEngine.evaluateSet(
            weightKg = 0.0,
            reps = 14,
            isBodyweight = true,
            priorSets = bwPrior
        )
        assertTrue(bwPr.isPersonalRecord)
        assertEquals("14 reps", bwPr.detailLabel)
    }

    @Test
    fun workoutHistoryCalculator_computesAllTimeRecordsAndChronologicalSessions() {
        val sessions = listOf(
            WorkoutSessionEntity(id = 1L, dateEpochDay = 20780L, title = "Push A", startedAt = 1000L, completedAt = 2000L),
            WorkoutSessionEntity(id = 2L, dateEpochDay = 20784L, title = "Push B", startedAt = 3000L, completedAt = 5000L),
            WorkoutSessionEntity(id = 3L, dateEpochDay = 20785L, title = "Active Unfinished", startedAt = 6000L, completedAt = null)
        )
        val sets = listOf(
            WorkoutSetEntity(id = 1L, sessionId = 1L, exerciseId = 1L, exerciseName = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST, setNumber = 1, reps = 8, weightKg = 60.0, isPersonalRecord = false),
            WorkoutSetEntity(id = 2L, sessionId = 2L, exerciseId = 1L, exerciseName = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST, setNumber = 1, reps = 8, weightKg = 65.0, isPersonalRecord = true, prDetail = "+5 kg"),
            WorkoutSetEntity(id = 3L, sessionId = 3L, exerciseId = 1L, exerciseName = "Barbell Bench Press", muscleGroup = MuscleGroup.CHEST, setNumber = 1, reps = 8, weightKg = 90.0, isPersonalRecord = true)
        )

        val summary = WorkoutHistoryCalculator.buildExerciseRecords(
            exerciseId = 1L,
            exerciseName = "Barbell Bench Press",
            allSets = sets,
            sessions = sessions
        )!!
        assertEquals(65.0, summary.heaviestWeightKg, 0.01)
        assertEquals("65 kg × 8", summary.bestSetLabel)
        assertEquals(2, summary.totalSets)
        assertEquals(1, summary.totalPrs)
        assertEquals(2, summary.sessions.size)
        assertEquals("Push B", summary.sessions.first().sessionTitle)
    }
}
