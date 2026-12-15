package com.astra.app

import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.StarterWorkoutSplit
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.model.WorkoutCelebrationFormatter
import com.astra.app.ui.electric.ElectricHapticEvent
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.HapticStrength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UnitConversionAndSetupTest {

    @Test
    fun `weight conversion round trips cleanly between kg and lbs`() {
        val lbs = UnitConverters.kgToLbs(70.0)
        assertEquals(154.32, lbs, 0.1)
        val roundTripKg = UnitConverters.lbsToKg(lbs)
        assertEquals(70.0, roundTripKg, 0.01)

        assertEquals("70 kg", UnitConverters.formatWeight(70.0, WeightUnit.KG))
        assertEquals("154.3 lbs", UnitConverters.formatWeight(70.0, WeightUnit.LBS))
        assertEquals("2,204.6 lbs", UnitConverters.formatVolume(1000.0, WeightUnit.LBS))
        assertEquals(
            "2,205 lbs",
            WorkoutCelebrationFormatter.formatVolumeKg(1000.0, roundWhole = true, weightUnit = WeightUnit.LBS)
        )
    }

    @Test
    fun `height conversion handles cm and feet inches accurately`() {
        val (feet, inches) = UnitConverters.cmToFeetInches(178.0)
        assertEquals(5, feet)
        assertEquals(10, inches)
        assertEquals("5'10\"", UnitConverters.formatHeight(178.0, HeightUnit.FT))
        assertEquals("178 cm", UnitConverters.formatHeight(178.0, HeightUnit.CM))
        assertEquals(177.8, UnitConverters.feetInchesToCm(5, 10), 0.1)
    }

    @Test
    fun `recomp goal calculates higher protein and slight deficit`() {
        val maint = HealthCalculations.computePersonalizedTargets(
            weightKg = 75.0,
            heightCm = 175.0,
            age = 25,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )
        val recomp = HealthCalculations.computePersonalizedTargets(
            weightKg = 75.0,
            heightCm = 175.0,
            age = 25,
            gender = Gender.MALE,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.RECOMP
        )
        assertTrue(recomp.calorieTarget < maint.calorieTarget)
        assertTrue(recomp.proteinTargetG >= maint.proteinTargetG)
        assertEquals(4, StarterWorkoutSplit.entries.size)
    }

    @Test
    fun `haptic strength differentiates feedback intensity levels`() {
        assertEquals(
            HapticFeedbackType.TextHandleMove,
            ElectricHaptics.composeTypeFor(ElectricHapticEvent.CONFIRM, HapticStrength.LIGHT)
        )
        assertEquals(
            HapticFeedbackType.LongPress,
            ElectricHaptics.composeTypeFor(ElectricHapticEvent.CONFIRM, HapticStrength.MEDIUM)
        )
        assertEquals(
            HapticFeedbackType.LongPress,
            ElectricHaptics.composeTypeFor(ElectricHapticEvent.TICK, HapticStrength.STRONG)
        )
    }
}
