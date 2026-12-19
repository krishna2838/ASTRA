package com.astra.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.ThemeMode
import com.astra.app.media.MusicProvider
import com.astra.app.media.NowPlayingState
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.MealFoodPickerSheet
import com.astra.app.ui.components.NowBarStack
import com.astra.app.ui.components.NowPlayingMiniBar
import com.astra.app.ui.components.WorkoutMusicSheet
import com.astra.app.ui.screens.DashboardScreen
import com.astra.app.ui.screens.NutritionScreen
import com.astra.app.ui.screens.WellnessScreen
import com.astra.app.ui.screens.WorkoutsScreen
import com.astra.app.ui.theme.AstraTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class NavigationAndPickerPolishPhase05Test {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun nowPlayingMiniBar_hidesBannerWhenNotificationAccessNotGranted() {
        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                NowPlayingMiniBar(
                    nowPlaying = NowPlayingState(hasPermission = false, hasActiveSession = false),
                    onTogglePlayPause = {},
                    onNext = {},
                    onPrevious = {},
                    onGrantAccess = {}
                )
            }
        }
        composeRule.waitForIdle()
        assertTrue(
            composeRule.onAllNodesWithText("Connect Spotify / YT Music mini-player", substring = true)
                .fetchSemanticsNodes()
                .isEmpty()
        )
    }

    @Test
    fun workoutsScreen_showsDismissibleMusicChipAndPersistsPreference() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = AiPreferences(ctx)
        prefs.clear()
        assertFalse(prefs.isMusicPromptDismissed())

        val profile = UserProfileEntity(
            name = "Krishna",
            age = 25,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 70.0,
            targetWeightKg = 68.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )

        composeRule.setContent {
            var dismissed by remember { mutableStateOf(false) }
            AstraTheme(themeMode = ThemeMode.DARK) {
                WorkoutsScreen(
                    state = AstraUiState(
                        isLoading = false,
                        profile = profile,
                        miniPlayerEnabled = true,
                        musicPromptDismissed = dismissed
                    ),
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
                    musicNotificationAccessGranted = false,
                    onConnectMusicAccess = {},
                    onDismissMusicPrompt = {
                        prefs.setMusicPromptDismissed(true)
                        dismissed = true
                    },
                    onOpenAiCoach = {},
                    onOpenProfile = {}
                )
            }
        }

        composeRule.onNodeWithText("Connect Spotify / YT Music").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Dismiss music prompt").performClick()
        composeRule.waitForIdle()
        assertTrue(prefs.isMusicPromptDismissed())
        assertTrue(
            composeRule.onAllNodesWithText("Connect Spotify / YT Music")
                .fetchSemanticsNodes()
                .isEmpty()
        )
        prefs.clear()
    }

    @Test
    fun mealFoodPickerSheet_displaysLoadingSkeletonAndOfflineCustomFoodCta() {
        val today = LocalDate.now().toEpochDay()
        val searching = mutableStateOf(true)
        val errorMsg = mutableStateOf<String?>(null)

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                MealFoodPickerSheet(
                    targetEpochDay = today,
                    initialMealType = MealType.LUNCH,
                    foodCatalog = emptyList(),
                    onlineFoodResults = emptyList(),
                    searchingOnlineFoods = searching.value,
                    onlineSearchError = errorMsg.value,
                    allFoodLogs = emptyList(),
                    savedMeals = emptyList(),
                    authoredRecipes = emptyList(),
                    onSearchOnlineFoods = {},
                    onClearOnlineSearch = {},
                    onLogFoodItem = { _, _, _, _ -> },
                    onLogQuickMacroFood = { _, _, _, _, _, _, _ -> },
                    onCopyMeal = { _, _, _, _ -> },
                    onSaveSavedMeal = {},
                    onLogSavedMeal = { _, _, _, _ -> },
                    onDeleteSavedMeal = {},
                    onSaveAuthoredRecipe = { _, _, _ -> },
                    onDeleteAuthoredRecipe = {},
                    onSaveCustomFood = { _, _, _ -> },
                    onDeleteCustomFood = {},
                    onOpenVoiceLog = { _, _ -> },
                    onOpenBarcodeScan = { _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithContentDescription("Loading online food search results").assertIsDisplayed()
        composeRule.onNodeWithText("Searching USDA & Open Food Facts...").assertIsDisplayed()

        composeRule.runOnIdle {
            searching.value = false
            errorMsg.value = "No network connection — check connection or add custom food below"
        }
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText("Create Custom Food")[0].performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Food Name").assertIsDisplayed()
    }

    @Test
    fun ui8ElectricModules_dashboardAndWellnessRenderStatCardsEqualizerAndXyPad() {
        val today = LocalDate.now().toEpochDay()
        val profile = UserProfileEntity(
            name = "Krishna",
            age = 25,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 70.0,
            targetWeightKg = 68.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN,
            themeMode = ThemeMode.DARK
        )
        val targets = HealthCalculations.computePersonalizedTargets(
            70.0, 175.0, 25, Gender.MALE, ActivityLevel.MODERATE, FitnessGoal.MAINTAIN
        )
        val state = AstraUiState(
            isLoading = false,
            profile = profile,
            targets = targets,
            selectedEpochDay = today,
            goals = listOf(
                GoalEntity(
                    id = 1L,
                    title = "Half Marathon",
                    category = GoalCategory.FITNESS,
                    targetEpochDay = today + 14L
                )
            )
        )

        var screenMode by mutableStateOf(0)
        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                if (screenMode == 0) {
                    DashboardScreen(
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
                } else {
                    WellnessScreen(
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
                        onToggleHabit = {},
                        onOpenProfile = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("7-Day Training Volume").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Goal Target · Half Marathon").performScrollTo().assertIsDisplayed()

        screenMode = 1
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Readiness").assertIsDisplayed()
        composeRule.onNodeWithText("Calibrating Readiness").assertIsDisplayed()
        composeRule.onNodeWithText("Recovery Protocol").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("All muscle groups fresh — ready for any routine").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Mindful Breathing").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("1-Minute Calm").assertIsDisplayed()
    }

    @Test
    fun nowPlayingMiniBar_andWorkoutMusicSheet_renderControlsAndSearch() {
        var openedSheet by mutableStateOf(false)
        var toggledPlay by mutableStateOf(false)
        var skippedDelta by mutableStateOf(0)
        val activePlayback = NowPlayingState(
            hasPermission = true,
            hasActiveSession = true,
            title = "Till I Collapse",
            artist = "Eminem",
            packageName = MusicProvider.SPOTIFY.packageName,
            providerLabel = "Spotify",
            isPlaying = true,
            canPlayPause = true,
            canSkipPrevious = true,
            canSkipNext = true,
            positionMs = 30_000L,
            durationMs = 240_000L
        )

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                NowPlayingMiniBar(
                    nowPlaying = activePlayback,
                    onTogglePlayPause = { toggledPlay = true },
                    onNext = {},
                    onPrevious = {},
                    onOpenMusicSheet = { openedSheet = true }
                )
                if (openedSheet) {
                    WorkoutMusicSheet(
                        nowPlaying = activePlayback,
                        preferredProvider = MusicProvider.SPOTIFY,
                        rememberProviderChoice = false,
                        onSelectProvider = {},
                        onToggleRememberChoice = {},
                        onClearRememberedProvider = {},
                        onSwitchActiveSessionPackage = {},
                        onTogglePlayPause = {},
                        onNext = {},
                        onPrevious = {},
                        onGrantNotificationAccess = {},
                        onDismiss = { openedSheet = false },
                        onSkipBySeconds = { delta -> skippedDelta = delta }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Till I Collapse").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Pause").performClick()
        assertTrue(toggledPlay)

        composeRule.onNodeWithText("Till I Collapse").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Default player: Spotify").assertIsDisplayed()
        composeRule.onNodeWithText("Find Workout Music").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Open in Spotify ↗").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Open in YT Music ↗").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("High Energy Workout").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Heavy Lifting").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Cardio 140 BPM").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Warm-Up Lo-Fi").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Cooldown Stretch").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("HIIT Intervals").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Phonk Gym").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Heavy Metal Lift").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Deep Focus").fetchSemanticsNodes().isEmpty())

        composeRule.onNode(hasSetTextAction()).performScrollTo().performTextClearance()
        composeRule.onNode(hasSetTextAction()).performTextInput("Deadlift Mix")
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Search in Spotify").assertIsDisplayed()
    }

    @Test
    fun nutritionScreen_drawerMenuOpensSubModules() {
        val profile = UserProfileEntity(
            name = "Krishna",
            age = 25,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 70.0,
            targetWeightKg = 68.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.CUT
        )
        val targets = HealthCalculations.computePersonalizedTargets(
            weightKg = profile.currentWeightKg,
            heightCm = profile.heightCm,
            age = profile.age,
            gender = profile.gender,
            activityLevel = profile.activityLevel,
            goal = profile.goal
        )
        val state = AstraUiState(isLoading = false, profile = profile, targets = targets)

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                NutritionScreen(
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

        assertTrue(composeRule.onAllNodesWithText("More").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithContentDescription("Nutrition routes menu").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BMR & Macro Calculator").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("BMR / TDEE & Macro Calculator").assertIsDisplayed()
    }

    @Test
    fun nowBarStack_switchesBetweenLiveWorkoutAndMusicWithoutPausedLabel() {
        var expanded by mutableStateOf(false)
        val liveSession = WorkoutSessionEntity(
            id = 77L,
            dateEpochDay = LocalDate.now().toEpochDay(),
            title = "Upper Strength",
            startedAt = System.currentTimeMillis() - 15_000L
        )
        val activePlayback = NowPlayingState(
            hasPermission = true,
            hasActiveSession = true,
            title = "Numb",
            artist = "Linkin Park",
            packageName = MusicProvider.SPOTIFY.packageName,
            providerLabel = "Spotify",
            isPlaying = true,
            canPlayPause = true,
            canSkipPrevious = true,
            canSkipNext = true
        )

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                NowBarStack(
                    activeSession = liveSession,
                    currentExerciseName = "Incline Bench Press (Dumbbell)",
                    setsCount = 2,
                    onExpandWorkout = { expanded = true },
                    onDiscardWorkout = {},
                    nowPlaying = activePlayback,
                    showMusicBar = true,
                    onTogglePlayPause = {},
                    onNextTrack = {},
                    onPreviousTrack = {},
                    onOpenMusicSheet = {}
                )
            }
        }

        composeRule.onNodeWithText("Workout").assertIsDisplayed()
        composeRule.onNodeWithText("Incline Bench Press (Dumbbell)").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Paused", substring = true).fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("Resume", substring = true).fetchSemanticsNodes().isEmpty())

        // Both cards render cleanly in the overlapping deck; Workout starts in Front ("Front"),
        // Music peeks underneath ("Back"), and swiping vertically promotes Music to Front.
        composeRule.onNode(hasStateDescription("Front"), useUnmergedTree = true).assertExists()
        composeRule.onNode(hasStateDescription("Back"), useUnmergedTree = true).assertExists()

        composeRule.onNodeWithContentDescription("Expand workout").performClick()
        assertTrue(expanded)

        composeRule.onNodeWithText("Workout").performTouchInput { swipeUp() }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Numb").assertIsDisplayed()
    }

    @Test
    fun nowPlayingMiniBarCloseButtonTriggersDismissCallback() {
        var dismissed = false
        val activePlayback = NowPlayingState(
            hasPermission = true,
            hasActiveSession = true,
            title = "Hanuman Chalisa",
            artist = "Hariharan",
            packageName = "com.astra.app",
            providerLabel = "ASTRA Audio",
            isPlaying = true,
            canPlayPause = true,
            canSkipPrevious = true,
            canSkipNext = true
        )

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                NowPlayingMiniBar(
                    nowPlaying = activePlayback,
                    onTogglePlayPause = {},
                    onNext = {},
                    onPrevious = {},
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithContentDescription("Close music bar").performClick()
        assertTrue(dismissed)
    }
}
