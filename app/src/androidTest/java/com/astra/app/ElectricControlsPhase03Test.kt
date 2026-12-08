package com.astra.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricCheckButton
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSlideToConfirm
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.data.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ElectricControlsPhase03Test {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun electricControls_allInteractiveBehaviorsVerifyCleanly() {
        var selectedTab by mutableStateOf("Mind")
        var stepValue by mutableIntStateOf(5)
        var checked by mutableStateOf(false)
        var holdConfirmed by mutableStateOf(false)
        var slideConfirmed by mutableStateOf(false)

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElectricSegmentedControl(
                        options = listOf("Mind", "Sleep", "Habits"),
                        selectedOption = selectedTab,
                        optionLabel = { it },
                        onSelect = { selectedTab = it }
                    )
                    ElectricStepper(
                        valueLabel = "$stepValue reps",
                        onDecrement = { stepValue = (stepValue - 1).coerceAtLeast(0) },
                        onIncrement = { stepValue += 1 },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ElectricCheckButton(
                        checked = checked,
                        onCheckedChange = { checked = it },
                        contentDescription = "Complete set check"
                    )
                    ElectricHoldButton(
                        label = "Hold to Delete",
                        holdDurationMs = 700L,
                        onConfirmed = { holdConfirmed = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ElectricSlideToConfirm(
                        label = "Slide to Finish Workout",
                        onConfirmed = { slideConfirmed = true },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ElectricArcGauge(
                        progress = 0.72f,
                        centerText = "72%",
                        subtitle = "kcal"
                    )
                }
            }
        }

        // Segmented control
        composeRule.onNodeWithText("Habits").performClick()
        assertEquals("Habits", selectedTab)

        // Stepper
        composeRule.onNodeWithContentDescription("Increase").performClick()
        assertEquals(6, stepValue)
        composeRule.onNodeWithContentDescription("Decrease").performClick()
        assertEquals(5, stepValue)

        // Check button
        composeRule.onNodeWithContentDescription("Complete set check").performClick()
        assertTrue(checked)

        // Arc gauge
        composeRule.onNodeWithText("72%").assertIsDisplayed()

        // Quick tap on HoldButton must NOT confirm destructive action
        composeRule.onNodeWithText("Hold to Delete").performClick()
        composeRule.waitForIdle()
        assertFalse(holdConfirmed)

        // Sustained hold >= 700ms on HoldButton DOES confirm
        composeRule.onNodeWithContentDescription("Hold to Delete").performTouchInput {
            down(center)
        }
        Thread.sleep(820L)
        composeRule.onNodeWithContentDescription("Hold to Delete").performTouchInput {
            up()
        }
        composeRule.waitForIdle()
        assertTrue(holdConfirmed)

        // Slide to confirm across track DOES confirm
        composeRule.onNodeWithContentDescription("Slide to Finish Workout").performTouchInput {
            swipeRight(startX = center.x, endX = center.x + 900f, durationMillis = 250L)
        }
        composeRule.waitForIdle()
        assertTrue(slideConfirmed)
    }
}
