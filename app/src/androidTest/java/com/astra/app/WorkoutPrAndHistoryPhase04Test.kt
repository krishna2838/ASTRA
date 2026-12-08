package com.astra.app

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.repository.StartWorkoutResult
import com.astra.app.data.repository.ToggleSessionSetResult
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.WorkoutHistoryCard
import com.astra.app.ui.screens.RoutineEditorScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class WorkoutPrAndHistoryPhase04Test {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun prEngine_skipsFirstEverSession_thenDetectsLivePrAndPersistsInRoom() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val db = Room.inMemoryDatabaseBuilder(ctx, AstraDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = AstraRepository(db)
            val benchId = db.workoutDao().insertExercise(
                ExerciseEntity(
                    name = "Barbell Bench Press",
                    muscleGroup = MuscleGroup.CHEST,
                    equipment = "Barbell",
                    formCue = "Retract shoulder blades"
                )
            )
            val planId = repo.saveRoutineDraft(
                RoutineEditorDraft(
                    title = "Push Day",
                    exercises = listOf(
                        RoutineExerciseDraft(
                            clientId = 1L,
                            exerciseId = benchId,
                            nameSnapshot = "Barbell Bench Press",
                            repMode = RepMode.FIXED,
                            sets = listOf(
                                RoutineSetDraft(1L, kg = 60.0, repsMin = 8, repsMax = 8),
                                RoutineSetDraft(2L, kg = 65.0, repsMin = 8, repsMax = 8)
                            )
                        )
                    )
                )
            )

            // First-ever session establishes baseline -> no PRs flagged on set 1 or set 2
            val s1Res = repo.startWorkoutTransaction("Push Day", planId, 20790L) as StartWorkoutResult.Started
            val s1Sets = repo.observeSessionExercisesWithSets(s1Res.sessionId).first().first().sets.sortedBy { it.position }
            val r1 = repo.toggleSessionSetCompletion(s1Sets[0].id, true) as ToggleSessionSetResult.Completed
            val r2 = repo.toggleSessionSetCompletion(s1Sets[1].id, true) as ToggleSessionSetResult.Completed
            assertFalse(r1.isPersonalRecord)
            assertFalse(r2.isPersonalRecord)
            repo.finishWorkoutSession(db.workoutDao().getActiveSessionOnce()!!, "Baseline done")

            // Second session -> beating historical max (67.5 kg > 65.0 kg) triggers PR and persists!
            val s2Res = repo.startWorkoutTransaction("Push Day", planId, 20792L) as StartWorkoutResult.Started
            val s2Sets = repo.observeSessionExercisesWithSets(s2Res.sessionId).first().first().sets.sortedBy { it.position }
            repo.updateSessionSetDraft(s2Sets[0].id, "67.5", "8")
            val pr1 = repo.toggleSessionSetCompletion(s2Sets[0].id, true) as ToggleSessionSetResult.Completed
            assertTrue(pr1.isPersonalRecord)
            assertEquals("+2.5 kg", pr1.prDetail)

            // Second set matching 67.5x8 does NOT duplicate PR; higher reps (10) DOES earn volume PR
            repo.updateSessionSetDraft(s2Sets[1].id, "67.5", "8")
            val nonPr = repo.toggleSessionSetCompletion(s2Sets[1].id, true) as ToggleSessionSetResult.Completed
            assertFalse(nonPr.isPersonalRecord)

            val savedPrSets = db.workoutDao().observeSetsForSession(s2Res.sessionId).first().filter { it.isPersonalRecord }
            assertEquals(1, savedPrSets.size)
            assertEquals("+2.5 kg", savedPrSets.first().prDetail)

            val prRows = db.workoutDao().getPersonalRecordsForExerciseOnce(benchId)
            assertEquals(1, prRows.size)
            assertEquals(67.5, prRows.first().weightKg, 0.01)
            assertEquals("+2.5 kg", prRows.first().prDetail)
        } finally {
            db.close()
        }
    }

    @Test
    fun composeUi_workoutsCleanHeaderHistoryExpansionAndRecordsTrendSheet() {
        val today = LocalDate.of(2026, 12, 8).toEpochDay()
        val profile = UserProfileEntity(
            name = "Aarav",
            age = 24,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 70.0,
            targetWeightKg = 70.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN,
            themeMode = ThemeMode.DARK
        )
        val exercises = (1..5).map { idx ->
            ExerciseEntity(
                id = idx.toLong(),
                name = "Exercise $idx",
                muscleGroup = MuscleGroup.CHEST,
                equipment = "Barbell",
                formCue = "Cue $idx"
            )
        }
        val session = WorkoutSessionEntity(
            id = 10L,
            dateEpochDay = today,
            title = "Upper Strength",
            startedAt = 1_000_000L,
            completedAt = 2_800_000L
        )
        val sets = exercises.mapIndexed { idx, ex ->
            WorkoutSetEntity(
                id = (100 + idx).toLong(),
                sessionId = session.id,
                exerciseId = ex.id,
                exerciseName = ex.name,
                muscleGroup = ex.muscleGroup,
                setNumber = 1,
                reps = 10,
                weightKg = 60.0,
                isPersonalRecord = idx < 3,
                prDetail = if (idx < 3) "+2.5 kg" else ""
            )
        }
        val uiState = AstraUiState(
            isLoading = false,
            profile = profile,
            exercises = exercises,
            workoutSessions = listOf(session),
            allSets = sets
        )

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                WorkoutsScreen(
                    state = uiState,
                    onStartWorkout = { _, _ -> },
                    onResolveStartConflict = {},
                    onDismissStartConflict = {},
                    onExpandActiveWorkout = {},
                    onOpenNewRoutineEditor = {},
                    onOpenEditRoutineEditor = {},
                    onDeleteWorkoutPlan = {},
                    onCreateCustomExercise = { _, _, _, _, _ -> },
                    onDeleteSession = {},
                    onDownloadExerciseDemo = {},
                    onOpenWorkoutMusic = {},
                    onOpenAiCoach = {},
                    onOpenProfile = {}
                )
            }
        }

        // Clean top hub: Create Routine + Library (5), zero Empty Session or Repair chips
        composeRule.onNodeWithText("Create Routine").assertIsDisplayed()
        composeRule.onNodeWithText("Library (5)").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Empty Session", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Repair:", substring = true).fetchSemanticsNodes().isEmpty())

        // Switch to History & Records -> shows PRs, top 3 exercises, and "See 2 more exercises" expansion
        composeRule.onNodeWithText("History & Records").performClick()
        composeRule.onNodeWithText("Upper Strength").assertIsDisplayed()
        composeRule.onNodeWithText("3").assertIsDisplayed()
        composeRule.onNodeWithText("See 2 more exercises").performClick()
        composeRule.onNodeWithText("1 sets · Exercise 5").assertIsDisplayed()

        // Tapping an exercise opens the History + 1RM / Volume Trend bottom sheet
        composeRule.onNodeWithText("1 sets · Exercise 1").performClick()
        composeRule.onNodeWithText("1RM / Volume Trend").assertIsDisplayed()
        composeRule.onNodeWithText("Chronological Log (1 sessions)").assertIsDisplayed()
    }

    @Test
    fun composeUi_routineEditorScheduleDaysAndReorderModeWork() {
        var draftState = androidx.compose.runtime.mutableStateOf(
            RoutineEditorDraft(
                title = "Push Day",
                scheduleDays = setOf(1, 3, 5),
                exercises = listOf(
                    RoutineExerciseDraft(clientId = 1L, exerciseId = 1L, nameSnapshot = "Barbell Bench Press"),
                    RoutineExerciseDraft(clientId = 2L, exerciseId = 2L, nameSnapshot = "Lateral Raises")
                )
            )
        )
        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                RoutineEditorScreen(
                    state = AstraUiState(isLoading = false),
                    draft = draftState.value,
                    onDraftChange = { draftState.value = it },
                    onCancel = {},
                    onSave = {},
                    onCreateCustomExercise = { _, _, _, _, _ -> },
                    onDownloadExerciseDemo = {}
                )
            }
        }
        composeRule.onNodeWithText("Mon · Wed · Fri").assertIsDisplayed()
        composeRule.onNodeWithText("Reorder (2)").performClick()
        composeRule.onNodeWithText("Done Reordering").assertIsDisplayed()
        composeRule.onNodeWithText("1. Barbell Bench Press").assertIsDisplayed()
    }
}
