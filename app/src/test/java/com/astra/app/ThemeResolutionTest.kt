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
import com.astra.app.ui.theme.AstraThemeRegistry
import com.astra.app.ui.theme.AstraTypography
import com.astra.app.ui.theme.ThemeCategory
import com.astra.app.ui.theme.CardBorderDark
import com.astra.app.ui.theme.ElectricBlueCore
import com.astra.app.ui.theme.ElectricHeroPink
import com.astra.app.ui.theme.ElectricHeroViolet
import com.astra.app.ui.theme.ElectricIceBlue
import com.astra.app.ui.theme.ElectricIceGlow
import com.astra.app.ui.theme.GoldPR
import com.astra.app.ui.theme.KeycapBottomDark
import com.astra.app.ui.theme.KeycapSpecularDark
import com.astra.app.ui.theme.KeycapTopDark
import com.astra.app.ui.theme.RecessedBorderDark
import com.astra.app.ui.theme.RecessedTrackDark
import com.astra.app.ui.theme.TextPrimary
import com.astra.app.ui.theme.TextSecondary
import com.astra.app.ui.theme.tabular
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
        // Bold/SemiBold CTA text & active UI accents on Signal Vermilion (#FF4522) meet WCAG Large Text / UI >= 3.0
        assertTrue(contrastRatio(AstraLightOnPrimary, AstraLightPrimary) >= 3.0)
        assertTrue(contrastRatio(AstraLightPrimary, AstraLightSurface) >= 3.0)

        assertTrue(contrastRatio(AstraDarkOnSurface, AstraDarkSurface) >= 4.5)
        assertTrue(contrastRatio(AstraDarkOnSurfaceVariant, AstraDarkSurface) >= 4.5)
        assertTrue(contrastRatio(AstraDarkOnSurface, AstraDarkBackground) >= 4.5)
        // Bold/SemiBold 15sp #F5F5F7 CTA text on UI8 Electric blue (#3E8EF7) meets WCAG Large Text >= 3.0
        assertTrue(contrastRatio(AstraDarkOnPrimary, AstraDarkPrimary) >= 3.0)
        assertTrue(contrastRatio(AstraDarkPrimary, AstraDarkSurface) >= 4.5)
    }

    @Test
    fun ui8ElectricTokensAndTabularTypographyMatchSpecification() {
        assertEquals(Color(0xFF0A0A0B), AstraDarkBackground)
        assertEquals(Color(0xFF141416), AstraDarkSurface)
        assertEquals(Color(0xFF232327), CardBorderDark)
        assertEquals(Color(0xFF0E0E10), RecessedTrackDark)
        assertEquals(Color(0xFF1F1F23), RecessedBorderDark)
        assertEquals(Color(0xFF222226), KeycapBottomDark)
        assertEquals(Color(0xFF2C2C32), KeycapTopDark)
        assertEquals(Color(0xFF45454D), KeycapSpecularDark)
        assertEquals(Color(0xFF3E8EF7), ElectricBlueCore)
        assertEquals(Color(0xFF6FB2FF), ElectricIceBlue)
        assertEquals(Color(0xFF7AC9FF), ElectricIceGlow)
        assertEquals(Color(0xFFF59E0B), GoldPR)
        assertEquals(Color(0xFFF15BB5), ElectricHeroPink)
        assertEquals(Color(0xFFA06CF2), ElectricHeroViolet)
        assertEquals(Color(0xFFF5F5F7), TextPrimary)
        assertEquals(Color(0xFF8E8E98), TextSecondary)

        assertEquals("tnum", AstraTypography.displaySmall.fontFeatureSettings)
        assertEquals("tnum", AstraTypography.headlineLarge.fontFeatureSettings)
        assertEquals("tnum", AstraTypography.labelLarge.fontFeatureSettings)
        assertEquals("tnum", AstraTypography.bodyMedium.tabular().fontFeatureSettings)
    }

    @Test
    fun themeRegistryResolvesObsidianBentoNebulaAndUnknownFallbacksCleanly() {
        val obsidian = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = AstraThemeRegistry.ID_OBSIDIAN_DARK,
            themeMode = ThemeMode.LIGHT,
            isSystemDark = false
        )
        assertEquals(AstraThemeRegistry.ID_OBSIDIAN_DARK, obsidian.id)
        assertTrue(obsidian.isDarkSurface)
        assertEquals(ThemeCategory.STANDARD, obsidian.category)

        val bento = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = AstraThemeRegistry.ID_BENTO_LIGHT,
            themeMode = ThemeMode.DARK,
            isSystemDark = true
        )
        assertEquals(AstraThemeRegistry.ID_BENTO_LIGHT, bento.id)
        assertTrue(!bento.isDarkSurface)
        assertEquals(Color(0xFFF3F2EF), bento.colorScheme.background)
        assertEquals(Color(0xFFFF4522), bento.accentPrimary)
        assertEquals(Color(0xFF0E0E10), bento.contrastHeroCardFill)

        val nebula = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = AstraThemeRegistry.ID_NEBULA_GLASS,
            themeMode = ThemeMode.LIGHT,
            isSystemDark = false
        )
        assertEquals(AstraThemeRegistry.ID_NEBULA_GLASS, nebula.id)
        assertTrue(nebula.isDarkSurface)
        assertEquals(ThemeCategory.CUSTOMIZED, nebula.category)
        assertEquals(Color(0xFFF472B6), nebula.accentPrimary)
        assertEquals(Color(0xFF38BDF8), nebula.accentSecondary)
        assertTrue(nebula.extendedColors.hasCustomBackdrop)
        assertTrue(nebula.backdropRenderer != null)

        val unknownLight = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = "missing_future_theme",
            themeMode = ThemeMode.LIGHT,
            isSystemDark = false
        )
        assertEquals(AstraThemeRegistry.ID_BENTO_LIGHT, unknownLight.id)

        val unknownDark = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = "missing_future_theme",
            themeMode = ThemeMode.DARK,
            isSystemDark = false
        )
        assertEquals(AstraThemeRegistry.ID_OBSIDIAN_DARK, unknownDark.id)

        val nullSystemDark = AstraThemeRegistry.resolveThemeSpec(
            selectedThemeId = null,
            themeMode = ThemeMode.SYSTEM,
            isSystemDark = true
        )
        assertEquals(AstraThemeRegistry.ID_OBSIDIAN_DARK, nullSystemDark.id)
    }
}
