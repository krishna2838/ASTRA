package com.astra.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AiCoachHeaderPill
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricBorder
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.effects.rememberElectricPressState
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDockBadge
import com.astra.app.ui.electric.ElectricDockTab
import com.astra.app.ui.electric.ElectricFloatingDock
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricToggle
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
            composeRule.onNodeWithText("Tactile Haptics").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithText("Sound Effects Volume").assertDoesNotExist()
            composeRule.onNodeWithText("Sound Profile").assertDoesNotExist()

            composeRule.onNodeWithText("Strong").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertEquals(HapticStrength.STRONG, prefs.config.value.hapticIntensity)

            composeRule.onNodeWithText("Visual Electric Lightning & Spark Particles").performScrollTo().performClick()
            composeRule.onNodeWithText("Test Electric Feedback").performScrollTo().performClick()
            composeRule.waitForIdle()

            // Verify preference still reads persisted value properly
            assertTrue(prefs.config.value.masterEnabled)
            assertFalse(prefs.config.value.sparkParticlesEnabled)
            assertEquals(HapticStrength.STRONG, prefs.config.value.hapticIntensity)

            composeRule.onNodeWithText("Reset Electric Defaults").performScrollTo().performClick()
            composeRule.waitForIdle()
            assertTrue(prefs.config.value.sparkParticlesEnabled)
            assertEquals(HapticStrength.MEDIUM, prefs.config.value.hapticIntensity)
        } finally {
            prefs.resetToDefaults()
        }
    }

    @Test
    fun electricKitAndFloatingDock_renderCleanlyInLightMode() {
        var selectedTab by mutableIntStateOf(1)
        var segment by mutableStateOf("Today")
        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.LIGHT) {
                Column {
                    AiCoachHeaderPill(onClick = {})
                    ElectricSegmentedControl(
                        options = listOf("Today", "Progress", "More"),
                        selectedOption = segment,
                        optionLabel = { it },
                        onSelect = { segment = it }
                    )
                    ElectricChip(label = "High Protein", selected = true, onClick = {})
                    ElectricFloatingDock(
                        items = listOf(
                            ElectricDockTab("Dashboard", Icons.Default.Home, selectedTab == 0, ElectricDockBadge.EventDot),
                            ElectricDockTab("Nutrition", Icons.Default.Restaurant, selectedTab == 1, ElectricDockBadge.Counter(2))
                        ),
                        onSelect = { selectedTab = it }
                    )
                }
            }
        }

        composeRule.onNodeWithContentDescription("Open AI Coach").assertIsDisplayed()
        composeRule.onNodeWithText("Coach").assertDoesNotExist()
        composeRule.onNodeWithText("Progress").performClick()
        composeRule.onNodeWithText("High Protein").assertIsDisplayed()
        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Nutrition").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Dashboard").performClick()
        composeRule.waitForIdle()
        assertEquals(0, selectedTab)
        assertEquals("Progress", segment)
    }

    @Test
    fun electricLightningBurst_triggersCleanlyAcrossElectricKitControls() {
        var buttonClicks = 0
        var toggleState = false
        var chipSelected = false

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                var burstCount by remember { mutableIntStateOf(0) }
                var checked by remember { mutableStateOf(false) }
                var selected by remember { mutableStateOf(false) }
                Column {
                    Box(
                        modifier = Modifier
                            .size(140.dp, 40.dp)
                            .electricLightningBurst(triggerKey = burstCount)
                    )
                    ElectricButton(
                        text = "Trigger Burst",
                        onClick = {
                            burstCount += 1
                            buttonClicks += 1
                        },
                        primaryAccent = true
                    )
                    ElectricToggle(
                        checked = checked,
                        onCheckedChange = {
                            checked = it
                            toggleState = it
                        },
                        accessibilityLabel = "Burst Toggle"
                    )
                    ElectricChip(
                        label = "Burst Chip",
                        selected = selected,
                        onClick = {
                            selected = !selected
                            chipSelected = selected
                        }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Trigger Burst").assertIsDisplayed().performClick()
        composeRule.onNodeWithContentDescription("Burst Toggle").assertIsDisplayed().performClick()
        composeRule.onNodeWithText("Burst Chip").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        assertEquals(1, buttonClicks)
        assertTrue(toggleState)
        assertTrue(chipSelected)
    }

    @Test
    fun electricEffects_glowBorderAndPressStateComposeCleanlyOnHeroTrigger() {
        var coachTapped = false
        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                val press = rememberElectricPressState()
                Column {
                    AiCoachHeaderPill(onClick = { coachTapped = true })
                    Box(
                        modifier = Modifier
                            .size(120.dp, 40.dp)
                            .electricGlow(animated = true, color = ElectricTokens.Blue)
                            .electricBorder(animated = false)
                    ) {
                        Text("Press Scale ${press.scale}")
                    }
                }
            }
        }

        composeRule.onNodeWithContentDescription("Open AI Coach").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        assertTrue(coachTapped)
        composeRule.onNodeWithText("Press Scale", substring = true).assertIsDisplayed()
    }
}
