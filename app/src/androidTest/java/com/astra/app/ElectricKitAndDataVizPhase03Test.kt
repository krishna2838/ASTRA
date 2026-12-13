package com.astra.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.electric.ElectricAccordion
import com.astra.app.ui.electric.ElectricBalanceSlider
import com.astra.app.ui.electric.ElectricBanner
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCalendarGrid
import com.astra.app.ui.electric.ElectricCheckbox
import com.astra.app.ui.electric.ElectricChecklistGroup
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricCodeInput
import com.astra.app.ui.electric.ElectricCountdownFlip
import com.astra.app.ui.electric.ElectricDaySelector
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricEqualizer
import com.astra.app.ui.electric.ElectricFloatingDock
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricIndexList
import com.astra.app.ui.electric.ElectricKeypad
import com.astra.app.ui.electric.ElectricMediaPlayerCard
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricRadialDial
import com.astra.app.ui.electric.ElectricRadioGroup
import com.astra.app.ui.electric.ElectricRangeSlider
import com.astra.app.ui.electric.ElectricReorderList
import com.astra.app.ui.electric.ElectricScrubNumber
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricSplitButton
import com.astra.app.ui.electric.ElectricStatCard
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricSwipeRow
import com.astra.app.ui.electric.ElectricTagInput
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricTimerPill
import com.astra.app.ui.electric.ElectricToast
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.electric.ElectricVerticalDimmer
import com.astra.app.ui.electric.ElectricVerticalPullSwitch
import com.astra.app.ui.electric.ElectricWeeklyBarChart
import com.astra.app.ui.electric.ElectricWheelTimePicker
import com.astra.app.ui.electric.ElectricXYPad
import com.astra.app.ui.theme.AstraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
class ElectricKitAndDataVizPhase03Test {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun electricKit_interactiveControlsRespondCleanly() {
        var btnClicks by mutableIntStateOf(0)
        var toggleOn by mutableStateOf(false)
        var pullOn by mutableStateOf(false)
        var chipSelected by mutableStateOf(false)
        var radioIdx by mutableIntStateOf(0)
        var selectedDays by mutableStateOf(setOf(1, 3, 5))
        var code by mutableStateOf("")
        var checklist by mutableStateOf(listOf("Warmup" to true, "Squat" to false, "Mobility" to false))
        var tags by mutableStateOf(listOf("Push"))
        var xyX by mutableFloatStateOf(0.5f)
        var xyY by mutableFloatStateOf(0.5f)
        var scrubKg by mutableFloatStateOf(60f)

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElectricButton(
                        text = "Primary Launch",
                        icon = Icons.Default.Bolt,
                        primaryAccent = true,
                        animatedGlow = true,
                        onClick = { btnClicks += 1 }
                    )
                    ElectricSplitButton(
                        text = "Save Routine",
                        onClick = {},
                        dropdownItems = listOf("Duplicate"),
                        onSelectDropdownItem = {}
                    )
                    ElectricToggle(
                        checked = toggleOn,
                        onCheckedChange = { toggleOn = it },
                        accessibilityLabel = "Electric Main Toggle"
                    )
                    ElectricVerticalPullSwitch(
                        checked = pullOn,
                        onCheckedChange = { pullOn = it },
                        label = "Boost"
                    )
                    ElectricChip(
                        label = "Strength",
                        selected = chipSelected,
                        onClick = { chipSelected = !chipSelected }
                    )
                    ElectricTagInput(
                        tags = tags,
                        onAddTag = { tags = tags + it },
                        onRemoveTag = { tags = tags - it }
                    )
                    ElectricCheckbox(checked = true, onCheckedChange = {}, label = "Hydrated")
                    ElectricChecklistGroup(
                        title = "Session Steps",
                        items = checklist,
                        onToggleItem = { i ->
                            checklist = checklist.mapIndexed { idx, pair ->
                                if (idx == i) pair.copy(second = !pair.second) else pair
                            }
                        },
                        onToggleAll = { all -> checklist = checklist.map { it.copy(second = all) } }
                    )
                    ElectricRadioGroup(
                        options = listOf("Kg", "Lbs"),
                        selectedIndex = radioIdx,
                        onSelect = { radioIdx = it }
                    )
                    ElectricDaySelector(
                        selectedDays = selectedDays,
                        onToggleDay = { day ->
                            selectedDays = if (day in selectedDays) selectedDays - day else selectedDays + day
                        }
                    )
                    ElectricCodeInput(code = code)
                    ElectricKeypad(
                        onDigit = { if (code.length < 4) code += it },
                        onBackspace = { if (code.isNotEmpty()) code = code.dropLast(1) },
                        onSubmit = {}
                    )
                    ElectricRangeSlider(values = 20f..70f, onValuesChange = {})
                    ElectricBalanceSlider(value = 20f, onValueChange = {})
                    ElectricVerticalDimmer(value = 0.6f, onValueChange = {}, label = "Dimmer")
                    ElectricEqualizer(
                        bands = listOf("Sleep" to 0.8f, "Water" to 0.6f, "Food" to 0.7f, "Rec" to 0.5f, "Focus" to 0.9f),
                        onBandChange = { _, _ -> }
                    )
                    ElectricXYPad(xValue = xyX, yValue = xyY, onValueChange = { nx, ny -> xyX = nx; xyY = ny })
                    ElectricScrubNumber(value = scrubKg, onValueChange = { scrubKg = it })
                    ElectricTimerPill(timeText = "00:20", progress = 0.6f, isRunning = false, onTogglePlayPause = {}, onReset = {})
                    ElectricMediaPlayerCard(
                        title = "Synthwave Focus",
                        artistAndSource = "Spotify",
                        isPlaying = true,
                        onPrevious = {},
                        onTogglePlayPause = {},
                        onNext = {}
                    )
                }
            }
        }

        composeRule.onNodeWithText("Primary Launch").performClick()
        assertEquals(1, btnClicks)

        composeRule.onNodeWithContentDescription("Electric Main Toggle").performClick()
        assertTrue(toggleOn)

        composeRule.onNodeWithText("Strength").performClick()
        assertTrue(chipSelected)

        composeRule.onNodeWithText("1 of 3 on").assertIsDisplayed()
        composeRule.onNodeWithText("Squat").performClick()
        composeRule.onNodeWithText("2 of 3 on").assertIsDisplayed()

        composeRule.onNodeWithText("Lbs").performClick()
        assertEquals(1, radioIdx)

        composeRule.onNodeWithContentDescription("Toggle Tue").performScrollTo().performClick()
        assertTrue(2 in selectedDays)

        composeRule.onAllNodesWithText("7")[0].performScrollTo().performClick()
        assertEquals("7", code)
    }

    @Test
    fun electricDataViz_allWidgetsAndDockRenderAndInteract() {
        var moved by mutableStateOf(false)
        var selectedTab by mutableIntStateOf(0)
        var selectedDay by mutableStateOf(LocalDate.now())
        val itemsList = listOf("Bench Press", "Incline Dumbbell")

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.DARK) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElectricRadialDial(value = 75f, centerLabel = "75%", subtitle = "Goal")
                    ElectricStatCard(
                        title = "Volume",
                        value = "4,820 kg",
                        deltaText = "+12%",
                        sparklinePoints = listOf(10f, 14f, 12f, 18f, 22f)
                    )
                    ElectricMeterBar(label = "Protein", valueText = "110/140g", progress = 0.78f)
                    ElectricCountdownFlip(
                        targetEpochMillis = System.currentTimeMillis() + 90_000_000L,
                        label = "Meet Day"
                    )
                    ElectricWeeklyBarChart(
                        days = listOf("M" to 0.7f, "T" to 0.9f, "W" to 0.5f, "T" to 0.8f, "F" to 0.6f, "S" to 0.3f, "S" to 0.4f)
                    )
                    ElectricSwipeRow(onSwipeComplete = {}) { Text("Swipe Task") }
                    ElectricAccordion(title = "Form Guide") { Text("Keep elbows 45 degrees") }
                    ElectricReorderList(
                        items = itemsList,
                        key = { it },
                        onMove = { _, _ -> moved = true }
                    ) { _, name -> Text(name) }
                    ElectricIndexList(
                        sections = listOf('B' to listOf("Bench Press"), 'S' to listOf("Squat")),
                        key = { it }
                    ) { Text(it) }
                    ElectricCalendarGrid(
                        month = YearMonth.now(),
                        selectedDate = selectedDay,
                        highlightedDays = setOf(LocalDate.now()),
                        onSelectDate = { selectedDay = it }
                    )
                    ElectricBanner(title = "Upper Push active", subtitle = "1 set logged")
                    ElectricToast(message = "Saved", visible = true)
                    ElectricStatusBadge(label = "Online")
                    ElectricSpinner(label = "Loading")
                    ElectricFloatingDock(
                        items = listOf(
                            Triple("Today", Icons.Default.Home, selectedTab == 0),
                            Triple("Nutrition", Icons.Default.Restaurant, selectedTab == 1),
                            Triple("Workouts", Icons.Default.FitnessCenter, selectedTab == 2)
                        ),
                        onSelect = { selectedTab = it }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Form Guide").performScrollTo().performClick()
        composeRule.onNodeWithText("Keep elbows 45 degrees").performScrollTo().assertIsDisplayed()

        composeRule.onAllNodesWithText("Bench Press")[0].performScrollTo().assertIsDisplayed()
        composeRule.onAllNodesWithContentDescription("Move down")[0].performScrollTo().performClick()
        assertTrue(moved)

        composeRule.onNodeWithContentDescription("Workouts").performScrollTo().performClick()
        assertEquals(2, selectedTab)
    }

    @Test
    fun electricTopBar_textField_dialog_timePicker_andLightPaletteRenderCleanly() {
        var iconClicks by mutableIntStateOf(0)
        var textValue by mutableStateOf("Upper Push")
        var showDialog by mutableStateOf(true)
        var pickedHour by mutableIntStateOf(18)
        var pickedMinute by mutableIntStateOf(30)
        var observedBg = Color.Unspecified
        var observedSurface = Color.Unspecified
        var observedBorder = Color.Unspecified
        var observedOnSurface = Color.Unspecified
        var observedPrimary = Color.Unspecified

        composeRule.setContent {
            AstraTheme(themeMode = ThemeMode.LIGHT) {
                observedBg = MaterialTheme.colorScheme.background
                observedSurface = MaterialTheme.colorScheme.surface
                observedBorder = AstraTheme.colors.cardBorder
                observedOnSurface = MaterialTheme.colorScheme.onSurface
                observedPrimary = MaterialTheme.colorScheme.primary

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ElectricTopBar(
                        title = "Workouts",
                        subtitle = "Routines & history",
                        statusBadge = { ElectricStatusBadge(label = "2d streak", active = true) },
                        actions = {
                            ElectricIconButton(
                                icon = Icons.Default.MusicNote,
                                contentDescription = "Music Keycap",
                                badgeDot = true,
                                onClick = { iconClicks += 1 }
                            )
                        }
                    )
                    ElectricTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        label = { Text("Routine Name") }
                    )
                    if (showDialog) {
                        ElectricDialog(
                            onDismissRequest = { showDialog = false },
                            title = { Text("Reminder Time") },
                            text = {
                                ElectricWheelTimePicker(
                                    hour = pickedHour,
                                    minute = pickedMinute,
                                    onTimeChanged = { h, m ->
                                        pickedHour = h
                                        pickedMinute = m
                                    }
                                )
                            },
                            confirmButton = {
                                ElectricButton(
                                    text = "Save Time",
                                    primaryAccent = true,
                                    onClick = { showDialog = false }
                                )
                            }
                        )
                    }
                }
            }
        }

        assertEquals(Color(0xFFF6F7F9), observedBg)
        assertEquals(Color(0xFFFFFFFF), observedSurface)
        assertEquals(Color(0xFFE2E8F0), observedBorder)
        assertEquals(Color(0xFF0F172A), observedOnSurface)
        assertEquals(Color(0xFF1D4ED8), observedPrimary)

        composeRule.onNodeWithText("Reminder Time").assertIsDisplayed()
        composeRule.onNodeWithText("Save Time").performClick()
        composeRule.onAllNodesWithText("Reminder Time").let { nodes ->
            assertEquals(0, nodes.fetchSemanticsNodes().size)
        }

        composeRule.onNodeWithText("Workouts").assertIsDisplayed()
        composeRule.onNodeWithText("2d streak").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Music Keycap").performClick()
        assertEquals(1, iconClicks)

        composeRule.onNodeWithContentDescription("Clear text").performClick()
        assertEquals("", textValue)
    }
}
