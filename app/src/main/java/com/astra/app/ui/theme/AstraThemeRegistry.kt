package com.astra.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import com.astra.app.data.model.ThemeMode

enum class ThemeCategory {
    STANDARD,
    CUSTOMIZED
}

@Immutable
data class AstraThemeSpec(
    val id: String,
    val name: String,
    val tagline: String,
    val category: ThemeCategory,
    val isDarkSurface: Boolean,
    val colorScheme: ColorScheme,
    val extendedColors: AstraExtendedColors,
    val cardFill: Color,
    val cardBorderBrush: Brush,
    val contrastHeroCardFill: Color,
    val recessedWellFill: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val dockFill: Color,
    val windowBackgroundArgb: Int,
    val previewSwatches: List<Color>,
    val backdropRenderer: (@Composable () -> Unit)? = null
)

object AstraThemeRegistry {

    const val ID_OBSIDIAN_DARK = "obsidian_dark"
    const val ID_BENTO_LIGHT = "bento_light"

    val obsidianDarkSpec: AstraThemeSpec = AstraThemeSpec(
        id = ID_OBSIDIAN_DARK,
        name = "Obsidian Electric",
        tagline = "Obsidian #0A0A0B & electric ice blue",
        category = ThemeCategory.STANDARD,
        isDarkSurface = true,
        colorScheme = DarkColors,
        extendedColors = DarkExtendedColors,
        cardFill = AstraDarkSurface,
        cardBorderBrush = SolidColor(CardBorderDark),
        contrastHeroCardFill = AstraDarkSurface,
        recessedWellFill = RecessedTrackDark,
        accentPrimary = ElectricBlueCore,
        accentSecondary = ElectricIceGlow,
        dockFill = Color(0xFF18181D),
        windowBackgroundArgb = 0xFF0A0A0B.toInt(),
        previewSwatches = listOf(Color(0xFF0A0A0B), Color(0xFF141416), ElectricBlueCore, ElectricIceGlow),
        backdropRenderer = null
    )

    val bentoLightSpec: AstraThemeSpec = AstraThemeSpec(
        id = ID_BENTO_LIGHT,
        name = "Editorial Bento",
        tagline = "Warm stone, matte jet & vermilion",
        category = ThemeCategory.STANDARD,
        isDarkSurface = false,
        colorScheme = LightColors,
        extendedColors = LightExtendedColors,
        cardFill = AstraLightSurface,
        cardBorderBrush = SolidColor(AstraLightDivider),
        contrastHeroCardFill = AstraLightContrastHero,
        recessedWellFill = AstraLightWell,
        accentPrimary = AstraLightVermilion,
        accentSecondary = AstraLightVermilionSoft,
        dockFill = AstraLightSurface,
        windowBackgroundArgb = 0xFFF3F2EF.toInt(),
        previewSwatches = listOf(AstraLightBackground, AstraLightSurface, AstraLightContrastHero, AstraLightVermilion),
        backdropRenderer = null
    )

    val allThemes: List<AstraThemeSpec> = listOf(
        obsidianDarkSpec,
        bentoLightSpec
    )

    val standardThemes: List<AstraThemeSpec> = allThemes.filter { it.category == ThemeCategory.STANDARD }

    val customizedThemes: List<AstraThemeSpec> = allThemes.filter { it.category == ThemeCategory.CUSTOMIZED }

    fun findById(id: String?): AstraThemeSpec? {
        if (id.isNullOrBlank()) return null
        return allThemes.firstOrNull { it.id == id }
    }

    fun resolveThemeSpec(
        selectedThemeId: String?,
        themeMode: ThemeMode = ThemeMode.LIGHT,
        isSystemDark: Boolean = false
    ): AstraThemeSpec {
        val exact = findById(selectedThemeId)
        if (exact != null) return exact
        if (selectedThemeId.equals("nebula_glass", ignoreCase = true)) {
            return obsidianDarkSpec
        }
        val useDark = when (themeMode) {
            ThemeMode.SYSTEM -> isSystemDark
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        return if (useDark) obsidianDarkSpec else bentoLightSpec
    }
}
