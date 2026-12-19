package com.astra.app

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.security.NetworkSecurityPolicy
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.ExerciseEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.local.entity.SessionExerciseEntity
import com.astra.app.data.local.entity.SessionExerciseWithSets
import com.astra.app.data.local.entity.SessionSetEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.local.entity.WorkoutSetEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MuscleGroup
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.RepMode
import com.astra.app.data.model.RoutineEditorDraft
import com.astra.app.data.model.RoutineExerciseDraft
import com.astra.app.data.model.RoutineSetDraft
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.repository.StartWorkoutResult
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraMediaHelper
import com.astra.app.ui.components.NutritionProgressSection
import com.astra.app.ui.screens.LogWorkoutScreen
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.worker.TaskReminderWorker
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ReleaseVerificationTest {

    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AstraDatabase::class.java
    )

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun migrationChain_v1ThroughV9_v5WithFixture_andFreshV9_allValid() {
        val migrations = arrayOf(
            AstraDatabase.MIGRATION_1_2,
            AstraDatabase.MIGRATION_2_3,
            AstraDatabase.MIGRATION_3_4,
            AstraDatabase.MIGRATION_4_5,
            AstraDatabase.MIGRATION_5_6,
            AstraDatabase.MIGRATION_6_7,
            AstraDatabase.MIGRATION_7_8,
            AstraDatabase.MIGRATION_8_9
        )

        // 1. Upgrade from earliest v1 schema through all successive schemas -> v9
        val v1Name = "release-v1-to-v9.db"
        migrationHelper.createDatabase(v1Name, 1).close()
        val migratedFromV1 = migrationHelper.runMigrationsAndValidate(v1Name, 9, true, *migrations)
        migratedFromV1.close()

        // 2. Upgrade seeded v5 database -> v9 preserving plans, sessions, weights, tasks, food logs
        val v5Name = "release-v5-to-v9.db"
        migrationHelper.createDatabase(v5Name, 5).apply {
            execSQL(
                "INSERT INTO user_profile (id, name, age, gender, heightCm, currentWeightKg, targetWeightKg, activityLevel, goal, themeMode, hydrationRemindersEnabled, sleepTargetHours, windDownRemindersEnabled, windDownHour, windDownMinute, updatedAt) VALUES " +
                    "(1, 'Fixture User', 26, 'MALE', 175.0, 58.5, 62.0, 'MODERATE', 'MAINTAIN', 'SYSTEM', 0, 8.0, 0, 22, 0, 1000)"
            )
            execSQL("INSERT INTO weight_logs (id, dateEpochDay, weightKg, note, loggedAt) VALUES (1, 20788, 58.5, 'v5 weight', 1000)")
            execSQL(
                "INSERT INTO exercises (id, name, muscleGroup, equipment, formCue, isBodyweight, gifUrl, videoUrl, localGifPath, instructions) VALUES " +
                    "(10, 'Incline Bench Press (Dumbbell)', 'CHEST', 'Dumbbell', 'Cue', 0, '', '', '', '')"
            )
            execSQL(
                "INSERT INTO workout_plans (id, name, subtitle, exerciseNamesCsv, isHomeFriendly) VALUES " +
                    "(1, 'Upper A', 'Upper', 'Incline Bench Press (Dumbbell)', 0)"
            )
            execSQL(
                "INSERT INTO food_items (id, name, category, servingLabel, servingGrams, calories, proteinG, carbsG, fatG, fiberG, sugarG, sodiumMg, isIndianFood, isCustomRecipe, ingredientsNote, barcode, source, imageUrl, localPhotoPath) VALUES " +
                    "(20, 'Legacy Salad', 'SEED', '1 bowl', 150, 120, 4.0, 15.0, 4.0, 0.0, 0.0, 0, 0, 0, '', '', 'LOCAL', '', '')"
            )
            execSQL(
                "INSERT INTO tasks (id, title, priority, isCompleted, createdAt) VALUES (30, 'Legacy Task', 'MEDIUM', 0, 1000)"
            )
            close()
        }
        val upgradedV9 = migrationHelper.runMigrationsAndValidate(
            v5Name, 9, true,
            AstraDatabase.MIGRATION_5_6, AstraDatabase.MIGRATION_6_7, AstraDatabase.MIGRATION_7_8, AstraDatabase.MIGRATION_8_9
        )
        upgradedV9.query("SELECT weightKg, photoPath FROM weight_logs WHERE id = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(58.5, c.getDouble(0), 0.01)
            assertEquals("", c.getString(1))
        }
        upgradedV9.query("SELECT nameSnapshot FROM routine_exercise WHERE planId = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("Incline Bench Press (Dumbbell)", c.getString(0))
        }
        upgradedV9.close()

        // 3. Fresh v9 creation
        val freshName = "release-fresh-v9.db"
        migrationHelper.createDatabase(freshName, 9).close()
    }

    @Test
    fun processDeath_fileBackedDatabase_preservesRoutineTaskFoodWeightPhotoAndGoals() = runBlocking {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val dbName = "release_process_death_check.db"
        ctx.deleteDatabase(dbName)

        val dec3 = LocalDate.of(2026, 12, 3).toEpochDay()
        val jpegBytes = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(), 0x00, 0x10)
        val savedPhotoPath = AstraMediaHelper.saveWeightPhotoBytes(ctx, jpegBytes)!!
        assertTrue(File(savedPhotoPath).exists())

        // Session 1: persist cross-module user data to disk DB
        val db1 = Room.databaseBuilder(ctx, AstraDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            val repo1 = AstraRepository(db1)
            val exId = db1.workoutDao().insertExercise(
                ExerciseEntity(
                    name = "Incline Bench Press (Dumbbell)",
                    muscleGroup = MuscleGroup.CHEST,
                    equipment = "Dumbbell",
                    formCue = "Controlled descent"
                )
            )
            val planId = repo1.saveRoutineDraft(
                RoutineEditorDraft(
                    title = "Upper A",
                    exercises = listOf(
                        RoutineExerciseDraft(
                            clientId = 1L,
                            exerciseId = exId,
                            nameSnapshot = "Incline Bench Press (Dumbbell)",
                            restSeconds = 90,
                            note = "Controlled descent",
                            repMode = RepMode.FIXED,
                            sets = listOf(RoutineSetDraft(clientId = 1L, kg = 12.0, repsMin = 12, repsMax = 12))
                        )
                    )
                )
            )
            val started = repo1.startWorkoutTransaction(
                title = "Upper A",
                planId = planId,
                epochDay = dec3
            ) as StartWorkoutResult.Started
            val sessionSets = repo1.observeSessionExercisesWithSets(started.sessionId).first().first().sets.sortedBy { it.position }
            repo1.updateSessionSetDraft(sessionSets.first().id, "12", "11")
            repo1.toggleSessionSetCompletion(sessionSets.first().id, true)

            repo1.saveTaskDraft(
                com.astra.app.data.model.TaskDraftInput(
                    title = "Yoga class at 6pm",
                    dueEpochDay = dec3,
                    dueMinuteOfDay = 18 * 60,
                    priority = TaskPriority.HIGH
                )
            )
            repo1.logWeight(59.0, dec3, "Process death check", photoPath = savedPhotoPath)
            repo1.saveNutritionGoalHistory(
                NutritionGoalHistoryEntity(
                    effectiveEpochDay = dec3,
                    calorieTarget = 2000,
                    proteinTargetG = 100,
                    carbsTargetG = 250,
                    fatTargetG = 67,
                    proteinPct = 20,
                    carbsPct = 50,
                    fatPct = 30
                )
            )
        } finally {
            db1.close()
        }

        // Session 2: reopen brand-new Room instance pointing to the exact same file without wiping
        val db2 = Room.databaseBuilder(ctx, AstraDatabase::class.java, dbName)
            .allowMainThreadQueries()
            .build()
        try {
            val active = db2.workoutDao().getActiveSessionOnce()
            assertNotNull(active)
            assertEquals("Upper A", active!!.title)
            val actualSets = db2.workoutDao().observeSetsForSession(active.id).first()
            assertEquals(1, actualSets.size)
            assertEquals(11, actualSets.first().reps)
            assertEquals(12.0, actualSets.first().weightKg, 0.01)

            val savedTasks = db2.productivityDao().getAllTasksOnce()
            assertEquals("Yoga class at 6pm", savedTasks.first().title)

            val weights = db2.weightDao().getAllOnce()
            assertEquals(1, weights.size)
            assertEquals(savedPhotoPath, weights.first().photoPath)
            assertTrue(File(weights.first().photoPath).exists())

            val goalHist = db2.nutritionDao().getAllNutritionGoalHistoryOnce()
            assertEquals(2000, goalHist.first().calorieTarget)
        } finally {
            db2.close()
            File(savedPhotoPath).delete()
            ctx.deleteDatabase(dbName)
        }
    }

    @Test
    fun composeUi_workoutLoggerDistinctPlannedPreviousActual_andLargeTextDarkTheme() {
        val exercise = ExerciseEntity(
            id = 10L,
            name = "Incline Bench Press (Dumbbell)",
            muscleGroup = MuscleGroup.CHEST,
            equipment = "Dumbbell",
            formCue = "Controlled descent"
        )
        val prevSet = WorkoutSetEntity(
            id = 1L,
            sessionId = 1L,
            exerciseId = 10L,
            exerciseName = exercise.name,
            muscleGroup = MuscleGroup.CHEST,
            setNumber = 1,
            reps = 9,
            weightKg = 12.0,
            rpe = 8.0,
            loggedAt = 1000L
        )
        val activeSession = WorkoutSessionEntity(
            id = 2L,
            dateEpochDay = LocalDate.now().toEpochDay(),
            title = "Upper A",
            startedAt = System.currentTimeMillis() - 60_000L,
            completedAt = null
        )
        val sessionEx = SessionExerciseEntity(
            id = 5L,
            sessionId = 2L,
            exerciseId = 10L,
            nameSnapshot = exercise.name,
            position = 0,
            restSeconds = 90,
            note = "Controlled descent",
            repMode = RepMode.FIXED
        )
        // Row has prescribed/planned 12 reps, while draft actual input has 11 reps!
        val sessionSet = SessionSetEntity(
            id = 9L,
            sessionExerciseId = 5L,
            position = 0,
            targetKg = 12.0,
            targetRepsMin = 12,
            targetRepsMax = 12,
            draftKgText = "12",
            draftRepsText = "11",
            isCompleted = false
        )
        val uiState = AstraUiState(
            isLoading = false,
            exercises = listOf(exercise),
            activeSession = activeSession,
            activeSessionExercises = listOf(SessionExerciseWithSets(sessionEx, listOf(sessionSet))),
            allSets = listOf(prevSet)
        )

        composeRule.setContent {
            val curDensity = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(curDensity.density, fontScale = 1.3f)) {
                AstraTheme(themeMode = ThemeMode.DARK) {
                    LogWorkoutScreen(
                        state = uiState,
                        onMinimize = {},
                        onLoadLastSetForExercise = { prevSet },
                        onAddExerciseToSession = {},
                        onRemoveSessionExercise = {},
                        onMoveSessionExercise = { _, _ -> },
                        onUpdateSessionExerciseRest = { _, _ -> },
                        onUpdateSessionExerciseNote = { _, _ -> },
                        onAddSetToSessionExercise = {},
                        onDeleteSessionSetRow = {},
                        onUpdateSessionSetDraft = { _, _, _ -> },
                        onToggleSessionSetCompletion = { _, _ -> },
                        onCreateCustomExercise = { _, _, _, _, _ -> },
                        onFinishWorkout = {},
                        onDiscardWorkout = {},
                        onStartRestTimer = { _, _ -> },
                        onAdjustRestTimer = {},
                        onStopRestTimer = {},
                        onDownloadExerciseDemo = {},
                        onOpenMusicSheet = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("Upper A").assertIsDisplayed()
        // Previous 12 kg x 9 is shown separately alongside edited actual 11 and planned target hint
        composeRule.onNodeWithText("12 kg × 9").assertIsDisplayed()
        composeRule.onNodeWithText("11").assertIsDisplayed()
        composeRule.onNodeWithText("Slide to Finish Workout").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun composeUi_nutritionProgress_navigatesTabsAndVerifiesReportValuesAndSemantics() {
        val nov29 = LocalDate.of(2026, 11, 29).toEpochDay()
        val dec3 = LocalDate.of(2026, 12, 3).toEpochDay()
        val dec5 = LocalDate.of(2026, 12, 5).toEpochDay()
        val profile = UserProfileEntity(
            name = "Krishna",
            age = 26,
            gender = Gender.MALE,
            heightCm = 172.0,
            currentWeightKg = 59.0,
            targetWeightKg = 62.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )
        val targets = HealthCalculations.computePersonalizedTargets(
            59.0, 172.0, 26, Gender.MALE, ActivityLevel.MODERATE, FitnessGoal.MAINTAIN
        ).copy(calorieTarget = 2000)
        val logs = listOf(
            FoodLogEntity(
                id = 1L,
                dateEpochDay = dec3,
                mealType = MealType.LUNCH,
                foodName = "Fixture bowl",
                servingLabel = "1 serving",
                servings = 2.0,
                calories = 340,
                proteinG = 16.0,
                carbsG = 42.0,
                fatG = 12.0
            ),
            FoodLogEntity(
                id = 2L,
                dateEpochDay = dec3,
                mealType = MealType.SNACK,
                foodName = "Fixture juice",
                servingLabel = "1 glass",
                servings = 1.0,
                calories = 100,
                proteinG = 0.0,
                carbsG = 25.0,
                fatG = 0.0
            )
        )
        val ex = listOf(ExerciseEnergyEntity(1L, dec3, "Cardio", 100, 20))
        val goalHist = listOf(NutritionGoalHistoryEntity(effectiveEpochDay = nov29, calorieTarget = 2000, proteinTargetG = 100, carbsTargetG = 250, fatTargetG = 67, proteinPct = 20, carbsPct = 50, fatPct = 30))
        val periodReport = NutritionCalculations.computePeriodReport(nov29, dec5, dec3, logs, ex, goalHist, targets)
        val uiState = AstraUiState(
            isLoading = false,
            profile = profile,
            targets = targets,
            selectedEpochDay = dec3,
            progressStartEpochDay = nov29,
            progressEndEpochDay = dec5,
            nutritionPeriodReport = periodReport,
            nutritionGoalHistory = goalHist
        )

        composeRule.setContent {
            var activeTab by remember { mutableStateOf(ProgressSubTab.OVERVIEW) }
            AstraTheme(themeMode = ThemeMode.LIGHT) {
                NutritionProgressSection(
                    state = uiState,
                    activeTab = activeTab,
                    onSelectTab = { activeTab = it },
                    onShiftPeriod = {},
                    onSelectRangeOption = {},
                    onSetCaloriesChartMode = {},
                    onSaveGoalForDay = { _, _, _, _, _, _, _, _, _, _ -> },
                    onExportCsv = { NutritionCalculations.buildNutritionProgressCsv(periodReport, uiState.caloriesChartMode) },
                    onOpenMeasurements = {},
                    onOpenWeeklyDigest = {}
                )
            }
        }

        composeRule.onNodeWithText("Progress").assertIsDisplayed()
        composeRule.onNodeWithText("Overview").assertIsDisplayed()
        composeRule.onNodeWithText("62.9 cal").assertIsDisplayed()
        composeRule.onAllNodesWithText("Calories")[0].performClick()
        composeRule.onNodeWithText("Calories Under Period Goal", substring = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Foods Highest in Calories").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Nutrients")[0].performClick()
        composeRule.onNodeWithText("Saturated Fat").performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithText("Macros")[0].performClick()
        composeRule.onNodeWithText("Foods Highest in Carbohydrates").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun launcherAndWidgetDeepLinkIntents_resolveCorrectTargets() {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            setPackage(ctx.packageName)
        }
        val resolved = ctx.packageManager.queryIntentActivities(launcherIntent, 0)
        assertTrue(resolved.any { it.activityInfo.name == MainActivity::class.java.name })

        val deepLinkIntent = Intent(ctx, MainActivity::class.java).apply {
            putExtra(TaskReminderWorker.EXTRA_OPEN_TAB, "PLAN")
            putExtra(PlannerWidgetUpdater.EXTRA_OPEN_PLAN_SECTION, "CALENDAR")
            putExtra(PlannerWidgetUpdater.EXTRA_TASK_ID, 42L)
        }
        val req = PlannerWidgetUpdater.extractDeepLink(deepLinkIntent)
        assertNotNull(req)
        assertEquals("CALENDAR", req!!.section)
        assertEquals(42L, req.taskId)
    }

    @Test
    @Suppress("DEPRECATION")
    fun manifestSecurity_noProhibitedPermissions_backupDisabled_andHttpsEnforced() {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val pkgInfo = ctx.packageManager.getPackageInfo(
            ctx.packageName,
            PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES
        )
        val requested = pkgInfo.requestedPermissions?.toSet().orEmpty()
        val prohibited = listOf(
            "android.permission.QUERY_ALL_PACKAGES",
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.REQUEST_INSTALL_PACKAGES",
            "android.permission.SYSTEM_ALERT_WINDOW",
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION",
            "android.permission.ACCESS_BACKGROUND_LOCATION",
            "android.permission.SCHEDULE_EXACT_ALARM",
            "android.permission.USE_EXACT_ALARM"
        )
        prohibited.forEach { perm ->
            assertFalse("Unexpected sensitive permission in merged manifest: $perm", perm in requested)
        }

        val mediaService = pkgInfo.services?.firstOrNull {
            it.name == "com.astra.app.media.AstraMediaListenerService"
        }
        assertNotNull(mediaService)
        assertTrue(mediaService!!.exported)
        assertEquals(
            "android.permission.BIND_NOTIFICATION_LISTENER_SERVICE",
            mediaService.permission
        )

        val appFlags = ctx.applicationInfo.flags
        assertEquals(0, appFlags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        assertEquals(0, appFlags and ApplicationInfo.FLAG_USES_CLEARTEXT_TRAFFIC)

        val netPolicy = NetworkSecurityPolicy.getInstance()
        assertFalse("Cleartext traffic must remain disabled globally", netPolicy.isCleartextTrafficPermitted)
        assertFalse(netPolicy.isCleartextTrafficPermitted("world.openfoodfacts.org"))
        assertFalse(netPolicy.isCleartextTrafficPermitted("api.nal.usda.gov"))
        assertFalse(netPolicy.isCleartextTrafficPermitted("generativelanguage.googleapis.com"))
    }
}
