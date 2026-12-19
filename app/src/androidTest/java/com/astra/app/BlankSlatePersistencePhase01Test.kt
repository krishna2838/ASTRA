package com.astra.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.data.model.RoutineTime
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.model.WellnessCalculations
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.repository.AstraRepository
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.screens.DashboardScreen
import com.astra.app.ui.screens.NutritionScreen
import com.astra.app.ui.screens.PlanScreen
import com.astra.app.ui.screens.ProfileScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class BlankSlatePersistencePhase01Test {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun blankSlate_initialSeedLeavesUserTablesEmptyWhileKeepingReferenceCatalogs() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val dbName = "phase01_blank_slate_initial.db"
        ctx.deleteDatabase(dbName)
        ctx.getSharedPreferences("astra_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        UserSessionManager.scopedPrefs(ctx, "astra_prefs").edit().clear().commit()

        val db = Room.databaseBuilder(ctx, AstraDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            assertFalse(AstraRepository.hasCompletedInitialSeed(ctx, dbName))
            val repo = AstraRepository(db)
            repo.ensureSeeded(ctx)

            assertTrue(AstraRepository.hasCompletedInitialSeed(ctx, dbName))
            assertTrue(
                UserSessionManager.scopedPrefs(ctx, "astra_prefs")
                    .getBoolean("initial_setup_completed_$dbName", false)
            )
            // Reference catalogs intact
            assertTrue(db.workoutDao().countExercises() >= 50)
            assertTrue(db.nutritionDao().countFoodItems() >= 30)

            // User-owned tables strictly start blank (0 items)
            assertEquals(0, db.wellnessDao().countHabits())
            assertEquals(0, db.workoutDao().countWorkoutPlans())
            assertTrue(db.workoutDao().getAllSessionsOnce().isEmpty())
            assertTrue(db.workoutDao().getAllSetsOnce().isEmpty())
            assertTrue(db.nutritionDao().getAllFoodLogsOnce().isEmpty())
            assertTrue(db.productivityDao().getAllTasksOnce().isEmpty())
            assertTrue(db.wellnessDao().getAllSleepLogsOnce().isEmpty())
            assertTrue(db.wellnessDao().getAllMoodLogsOnce().isEmpty())
            assertTrue(db.hydrationDao().getAllWaterLogsOnce().isEmpty())
        } finally {
            db.close()
            ctx.deleteDatabase(dbName)
        }
    }

    @Test
    fun creatingAndDeletingHabitAndRoutine_thenReinitializingDbAndRepo_staysEmpty() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val dbName = "phase01_persistent_deletion.db"
        ctx.deleteDatabase(dbName)
        ctx.getSharedPreferences("astra_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        UserSessionManager.scopedPrefs(ctx, "astra_prefs").edit().clear().commit()

        // Session 1: initialize, create a habit + routine, then delete both
        val db1 = Room.databaseBuilder(ctx, AstraDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            val repo1 = AstraRepository(db1)
            repo1.ensureSeeded(ctx)

            val firstExercise = db1.workoutDao().getAllExercisesOnce().first()
            repo1.addHabit("Morning mobility", RoutineTime.MORNING, "After waking up")
            repo1.saveRoutineDraft(
                RoutineEditorDraft(
                    title = "Upper Push",
                    exercises = listOf(
                        RoutineExerciseDraft(
                            clientId = 1L,
                            exerciseId = firstExercise.id,
                            nameSnapshot = firstExercise.name,
                            sets = listOf(RoutineSetDraft(clientId = 1L, kg = 40.0, repsMin = 10, repsMax = 10))
                        )
                    )
                )
            )
            assertEquals(1, db1.wellnessDao().countHabits())
            assertEquals(1, db1.workoutDao().countWorkoutPlans())

            val firstFood = db1.nutritionDao().getAllFoodItemsOnce().first()
            val today = LocalDate.now().toEpochDay()
            repo1.addTask("Evening prep", TaskPriority.MEDIUM, today)
            repo1.logFoodItem(firstFood, MealType.LUNCH, 1.0, today)
            assertEquals(1, db1.productivityDao().getAllTasksOnce().size)
            assertEquals(1, db1.nutritionDao().getAllFoodLogsOnce().size)

            val habit = db1.wellnessDao().getAllHabitsOnce().first()
            val plan = db1.workoutDao().getAllWorkoutPlansOnce().first()
            val task = db1.productivityDao().getAllTasksOnce().first()
            val foodLog = db1.nutritionDao().getAllFoodLogsOnce().first()
            repo1.deleteHabit(habit)
            repo1.deleteWorkoutPlan(plan)
            repo1.deleteTask(task)
            repo1.deleteFoodLog(foodLog)

            // Also delete one system task category to verify it does not resurrect
            val workCat = db1.productivityDao().getAllTaskCategoriesOnce().first { it.name == "Work" }
            repo1.deleteTaskCategory(workCat.id, null)

            assertEquals(0, db1.wellnessDao().countHabits())
            assertEquals(0, db1.workoutDao().countWorkoutPlans())
            assertEquals(0, db1.productivityDao().getAllTasksOnce().size)
            assertEquals(0, db1.nutritionDao().getAllFoodLogsOnce().size)
        } finally {
            db1.close()
        }

        // Session 2: reopen brand-new Room instance + AstraRepository and run ensureSeeded again
        val db2 = Room.databaseBuilder(ctx, AstraDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            val repo2 = AstraRepository(db2)
            repo2.ensureSeeded(ctx)

            assertTrue(AstraRepository.hasCompletedInitialSeed(ctx, dbName))
            assertTrue(
                UserSessionManager.scopedPrefs(ctx, "astra_prefs")
                    .getBoolean("initial_setup_completed_$dbName", false)
            )
            assertTrue(db2.wellnessDao().getAllHabitsOnce().isEmpty())
            assertTrue(db2.workoutDao().getAllWorkoutPlansOnce().isEmpty())
            assertTrue(db2.productivityDao().getAllTasksOnce().isEmpty())
            assertTrue(db2.nutritionDao().getAllFoodLogsOnce().isEmpty())
            assertFalse(db2.productivityDao().getAllTaskCategoriesOnce().any { it.name == "Work" })
        } finally {
            db2.close()
            ctx.deleteDatabase(dbName)
        }
    }

    @Test
    fun composeUi_blankSlateEmptyStatesRenderAcrossDashboardProfileWellnessAndNutrition() {
        val today = LocalDate.now().toEpochDay()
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
        val targets = HealthCalculations.computePersonalizedTargets(
            70.0, 175.0, 24, Gender.MALE, ActivityLevel.MODERATE, FitnessGoal.MAINTAIN
        )
        val weeklyReport = WellnessCalculations.computeWeeklyReport(
            todayEpochDay = today,
            sleepTargetHours = 8.0,
            foodLogs = emptyList(),
            sessions = emptyList(),
            sets = emptyList(),
            sleepLogs = emptyList(),
            moodLogs = emptyList(),
            habits = emptyList(),
            habitLogs = emptyList()
        )
        val state = AstraUiState(
            isLoading = false,
            profile = profile,
            targets = targets,
            selectedEpochDay = today,
            weeklyReport = weeklyReport
        )

        var screenIdx by mutableIntStateOf(0)
        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                when (screenIdx) {
                    0 -> DashboardScreen(
                        state = state,
                        onShiftDay = {},
                        onSelectToday = {},
                        onQuickAddWater = { _, _ -> },
                        onDeleteWaterLog = {},
                        onQuickLogMood = {},
                        onToggleHabit = {},
                        onToggleTask = {},
                        onNavigateToNutrition = {},
                        onNavigateToWorkouts = {},
                        onOpenWorkoutMusic = {},
                        onNavigateToWellness = {},
                        onNavigateToPlan = {},
                        onNavigateToAiCoach = {},
                        onOpenProfile = {}
                    )
                    1 -> ProfileScreen(
                        state = state,
                        onBack = {},
                        onEditProfile = {},
                        onOpenBodyMetrics = {},
                        onOpenWeeklyReport = {},
                        onOpenBadges = {},
                        onOpenChangelog = {},
                        onThemeModeChange = {},
                        onToggleHydrationReminders = {},
                        onToggleWindDownReminders = {},
                        onToggleMiniPlayer = {},
                        onExportJson = { "{}" },
                        onExportCsv = { "" },
                        onSaveGeminiKey = {},
                        onSaveUsdaKey = {},
                        onWipeAllData = {}
                    )
                    2 -> WellnessScreen(
                        state = state,
                        onLogMood = { _, _, _, _ -> },
                        onDeleteMoodLog = {},
                        onSaveJournal = { _, _, _ -> },
                        onDeleteJournal = {},
                        onLogSleep = { _, _, _, _, _, _ -> },
                        onDeleteSleepLog = {},
                        onUpdateSleepSettings = { _, _ -> },
                        onAddHabit = { _, _, _ -> },
                        onDeleteHabit = {},
                        onToggleHabit = {}
                    )
                    3 -> PlanScreen(
                        state = state,
                        onSaveTaskDraft = {},
                        onToggleTask = {},
                        onToggleTaskFlag = {},
                        onDeleteTask = {},
                        onToggleTaskSubTask = {},
                        onBulkCompleteTasks = { _, _ -> },
                        onBulkFlagTasks = { _, _ -> },
                        onBulkMoveTasksCategory = { _, _ -> },
                        onBulkDeleteTasks = {},
                        onCreateTaskCategory = { _, _ -> },
                        onRenameTaskCategory = { _, _ -> },
                        onDeleteTaskCategory = { _, _ -> },
                        onSetTaskSortOption = {},
                        onSetShowTaskSubtasks = {},
                        onDismissTaskReminderBanner = {},
                        onStartFocus = { _, _, _ -> },
                        onStopFocus = {},
                        onDeleteFocusSession = {},
                        onAddGoal = { _, _, _, _, _ -> },
                        onDeleteGoal = {},
                        onAddGoalSubTask = { _, _ -> },
                        onToggleGoalSubTask = {},
                        onDeleteGoalSubTask = {},
                        onAddQuickNote = {},
                        onTogglePinNote = {},
                        onDeleteQuickNote = {},
                        onAddHabit = { _, _, _ -> },
                        onDeleteHabit = {},
                        onToggleHabit = {}
                    )
                    else -> NutritionScreen(
                        state = state,
                        onSelectEpochDay = {},
                        onShiftDay = {},
                        onLogFoodItem = { _, _, _, _ -> },
                        onUpdateFoodLogPortion = { _, _, _ -> },
                        onLogQuickFood = { _, _, _, _, _, _, _ -> },
                        onDeleteFoodLog = {},
                        onRestoreFoodLog = {},
                        onCopyMeal = { _, _, _, _ -> },
                        onClearMeal = { _, _ -> },
                        onSaveSavedMeal = {},
                        onLogSavedMeal = { _, _, _, _ -> },
                        onDeleteSavedMeal = {},
                        onSaveAuthoredRecipe = { _, _, _ -> },
                        onDeleteAuthoredRecipe = {},
                        onSaveCustomFood = { _, _, _ -> },
                        onDeleteCustomFood = {},
                        onSearchOnlineFoods = {},
                        onClearOnlineSearch = {},
                        onLookupBarcode = { _, _, _ -> },
                        onClearScannedFood = {},
                        onParseNaturalLanguageMeal = { _, _, _, _ -> },
                        onConfirmParsedMeal = { _, _ -> },
                        onDismissParsedMeal = {},
                        onAnalyzeFoodPhoto = { _, _, _, _ -> },
                        onConfirmPhotoEstimate = { _, _, _, _, _, _ -> },
                        onDismissPhotoEstimate = {},
                        onLogWater = { _, _, _ -> },
                        onLogWeight = { _, _, _ -> },
                        onLogExerciseEnergy = { _, _, _, _ -> },
                        onDeleteExerciseEnergy = {},
                        onNavigateToWorkouts = {},
                        onOpenWeeklyReport = {},
                        onOpenBodyMetrics = {},
                        onShiftProgressPeriod = {},
                        onSelectProgressRangeOption = {},
                        onSetCaloriesChartMode = {},
                        onSaveNutritionGoalForDay = { _, _, _, _, _, _, _, _, _, _ -> },
                        onExportProgressCsv = { "" },
                        onOpenProfile = {}
                    )
                }
            }
        }

        // Dashboard empty states
        composeRule.onNodeWithText("No workouts logged yet").assertIsDisplayed()
        composeRule.onNodeWithText("Create Routine").assertIsDisplayed()
        composeRule.onNodeWithText("No sleep logged").assertIsDisplayed()

        // Profile blank slate metrics
        composeRule.runOnUiThread { screenIdx = 1 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("0 kcal").assertIsDisplayed()
        composeRule.onNodeWithText("Workouts").assertIsDisplayed()
        composeRule.onNodeWithText("No workouts logged yet").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("/5", substring = true).fetchSemanticsNodes().isEmpty())

        // Wellness Automated Sleep & Impact placeholder empty states
        composeRule.runOnUiThread { screenIdx = 2 }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Sleep")[0].performClick()
        composeRule.onNodeWithText("No sleep detected").assertIsDisplayed()
        composeRule.onNodeWithText("Impact").performClick()
        composeRule.onNodeWithText("Start Logging").assertIsDisplayed()
        composeRule.onNodeWithText("Goal Drivers").assertIsDisplayed()

        // Plan Habits empty state
        composeRule.runOnUiThread { screenIdx = 3 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Habits").performClick()
        composeRule.onNodeWithText("0/0 completed").assertIsDisplayed()
        composeRule.onNodeWithText("Type a habit above and tap + Add to start your daily streak.").assertIsDisplayed()

        // Nutrition Today empty state
        composeRule.runOnUiThread { screenIdx = 4 }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("No meals logged for Today").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Log First Meal").performScrollTo().assertIsDisplayed()
    }
}
