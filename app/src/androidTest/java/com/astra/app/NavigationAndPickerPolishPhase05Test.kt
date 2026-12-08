package com.astra.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.local.entity.GoalEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.GoalCategory
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.ThemeMode
import com.astra.app.media.NowPlayingState
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.MealFoodPickerSheet
import com.astra.app.ui.components.NowPlayingMiniBar
import com.astra.app.ui.screens.DashboardScreen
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
        composeRule.onNodeWithText("Save Check-In").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Daily Readiness Equalizer").performScrollTo().assertIsDisplayed()
    }
}
