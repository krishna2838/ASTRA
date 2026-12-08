package com.astra.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSoundProfile
import com.astra.app.ui.electric.HapticStrength
import com.astra.app.ui.screens.SettingsScreen
import com.astra.app.ui.theme.AstraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ElectricExperiencePhase02Test {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun electricSettingsSection_interactsAndPersistsToPreferences() {
        val ctx = ApplicationProvider.getApplicationContext<AstraApplication>()
        val prefs = ElectricPreferences.getInstance(ctx)
        prefs.resetToDefaults()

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
        val state = AstraUiState(isLoading = false, profile = profile)

        try {
            composeRule.setContent {
                AstraTheme(themeMode = ThemeMode.DARK) {
                    SettingsScreen(
                        state = state,
                        onEditProfile = {},
                        onThemeModeChange = {},
                        onToggleHydrationReminders = {},
                        onToggleWindDownReminders = {},
                        onExportJson = { "{}" },
                        onExportCsv = { "" },
                        onSaveGeminiKey = {},
                        onSaveUsdaKey = {},
                        onToggleMiniPlayer = {},
                        onOpenChangelog = {},
                        onWipeAllData = {}
                    )
                }
            }

            composeRule.onNodeWithText("Electric Experience").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Sound Effects Volume").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Synth").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(ElectricSoundProfile.SYNTH_PULSE, prefs.config.value.soundProfile)

            composeRule.onNodeWithText("Strong").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(HapticStrength.STRONG, prefs.config.value.hapticIntensity)

            composeRule.onNodeWithText("Electric Spark Particles").performScrollTo().performClick()
            composeRule.onNodeWithText("Test Electric Feedback").performScrollTo().performClick()
            composeRule.waitForIdle()

            // Verify preference still reads persisted value properly
            assertTrue(prefs.config.value.masterEnabled)
            assertEquals(ElectricSoundProfile.SYNTH_PULSE, prefs.config.value.soundProfile)
            assertEquals(HapticStrength.STRONG, prefs.config.value.hapticIntensity)

            composeRule.onNodeWithText("Reset Electric Defaults").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(ElectricSoundProfile.CRISP_MECHANICAL, prefs.config.value.soundProfile)
            assertEquals(HapticStrength.MEDIUM, prefs.config.value.hapticIntensity)
            assertFalse(prefs.config.value.soundVolume < 0.7f)
        } finally {
            prefs.resetToDefaults()
        }
    }
}
