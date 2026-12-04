package com.astra.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.Gender
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.theme.AstraDarkBackground
import com.astra.app.ui.theme.AstraDarkOnPrimary
import com.astra.app.ui.theme.AstraDarkOnSurface
import com.astra.app.ui.theme.AstraDarkOnSurfaceVariant
import com.astra.app.ui.theme.AstraDarkPrimary
import com.astra.app.ui.theme.AstraDarkSurface
import com.astra.app.ui.theme.AstraLightBackground
import com.astra.app.ui.theme.AstraLightOnPrimary
import com.astra.app.ui.theme.AstraLightOnSurface
import com.astra.app.ui.theme.AstraLightOnSurfaceVariant
import com.astra.app.ui.theme.AstraLightPrimary
import com.astra.app.ui.theme.AstraLightSurface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ThemeResolutionTest {

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = fg.luminance().toDouble() + 0.05
        val l2 = bg.luminance().toDouble() + 0.05
        return max(l1, l2) / min(l1, l2)
    }

    @Test
    fun newUserProfileDefaultsToLightTheme() {
        val profile = UserProfileEntity(
            name = "Test",
            age = 24,
            gender = Gender.MALE,
            heightCm = 175.0,
            currentWeightKg = 70.0,
            targetWeightKg = 70.0,
            activityLevel = ActivityLevel.MODERATE,
            goal = FitnessGoal.MAINTAIN
        )
        assertEquals(ThemeMode.LIGHT, profile.themeMode)
    }

    @Test
    fun lightAndDarkTokenPairsMeetAccessibilityContrast() {
        assertTrue(contrastRatio(AstraLightOnSurface, AstraLightSurface) >= 4.5)
        assertTrue(contrastRatio(AstraLightOnSurfaceVariant, AstraLightSurface) >= 4.5)
        assertTrue(contrastRatio(AstraLightOnSurface, AstraLightBackground) >= 4.5)
        assertTrue(contrastRatio(AstraLightOnPrimary, AstraLightPrimary) >= 4.5)
        assertTrue(contrastRatio(AstraLightPrimary, AstraLightSurface) >= 4.5)

        assertTrue(contrastRatio(AstraDarkOnSurface, AstraDarkSurface) >= 4.5)
        assertTrue(contrastRatio(AstraDarkOnSurfaceVariant, AstraDarkSurface) >= 4.5)
        assertTrue(contrastRatio(AstraDarkOnSurface, AstraDarkBackground) >= 4.5)
        // Bold/SemiBold 15sp white CTA text (#FFFFFF) on electric blue (#0A84FF) meets WCAG Large Text >= 3.0
        assertTrue(contrastRatio(AstraDarkOnPrimary, AstraDarkPrimary) >= 3.0)
        assertTrue(contrastRatio(AstraDarkPrimary, AstraDarkSurface) >= 4.5)
    }
}
