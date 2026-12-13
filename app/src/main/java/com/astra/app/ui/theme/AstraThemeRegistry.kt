package com.astra.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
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
    const val ID_NEBULA_GLASS = "nebula_glass"

    const val CUSTOM_THEMES_COMING_SOON_TITLE = "More Customized Themes Coming Soon"
    const val CUSTOM_THEMES_COMING_SOON_SUBTITLE = "Plug-and-play slots ready for future drops"

    private val nebulaRose = Color(0xFFF472B6)
    private val nebulaCyan = Color(0xFF38BDF8)
    private val nebulaViolet = Color(0xFF818CF8)
    private val nebulaCardFill = Color(0xFF1F1630).copy(alpha = 0.68f)
    private val nebulaWellFill = Color(0xFF140D22).copy(alpha = 0.76f)
    private val nebulaHeroFill = Color(0xFF1A122B).copy(alpha = 0.78f)
    private val nebulaDockFill = Color(0xFF1A122B).copy(alpha = 0.86f)
    private val nebulaBorderBrush = Brush.linearGradient(
        listOf(
            nebulaRose.copy(alpha = 0.45f),
            nebulaViolet.copy(alpha = 0.25f)
        )
    )

    private val NebulaColorScheme = darkColorScheme(
        primary = nebulaRose,
        onPrimary = Color(0xFF190A1A),
        primaryContainer = Color(0xFF3D1D48),
        onPrimaryContainer = Color(0xFFFCE7F3),
        secondary = nebulaCyan,
        onSecondary = Color(0xFF072334),
        secondaryContainer = Color(0xFF16324B),
        onSecondaryContainer = Color(0xFFE0F2FE),
        tertiary = Color(0xFFA78BFA),
        onTertiary = Color(0xFF1D1038),
        tertiaryContainer = Color(0xFF2D1E4F),
        onTertiaryContainer = Color(0xFFEDE9FE),
        background = Color(0xFF121326),
        onBackground = Color(0xFFF8FAFC),
        surface = nebulaCardFill,
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = Color(0xFF281C3E).copy(alpha = 0.75f),
        onSurfaceVariant = Color(0xFFC8BBE0),
        outline = Color(0xFF9F8FC0),
        outlineVariant = Color(0xFF3B2B57),
        error = Color(0xFFFF6B8A),
        onError = Color(0xFF2B0712),
        errorContainer = Color(0xFF4A1324),
        onErrorContainer = Color(0xFFFFD6DF)
    )

    private val NebulaExtendedColors = AstraExtendedColors(
        isDark = true,
        divider = Color(0xFF3A2954),
        cardBorder = Color(0xFF4C336E),
        navDivider = Color(0xFF3A2954),
        secondaryButtonContainer = Color(0xFF281B3E).copy(alpha = 0.85f),
        secondaryButtonBorder = Color(0xFF533978),
        textTertiary = Color(0xFFA997C6),
        success = Color(0xFF34D399),
        carbs = nebulaCyan,
        fat = Color(0xFFC084FC),
        protein = Color(0xFFFBBF24),
        water = nebulaCyan,
        workout = Color(0xFF34D399),
        prAccent = GoldPR,
        myMeals = nebulaCyan,
        myRecipes = Color(0xFFC084FC),
        myFoods = nebulaRose,
        navBarBackground = nebulaDockFill,
        navInactive = Color(0xFFC8BBE0),
        aiNudgeBackground = Color(0xFF281942).copy(alpha = 0.78f),
        aiNudgeBorder = Color(0xFFF472B6).copy(alpha = 0.42f),
        aiNudgeContent = Color(0xFFFCE7F3),
        recessedTrack = nebulaWellFill,
        recessedBorder = Color(0xFF3A2954),
        keycapTop = Color(0xFF30214A),
        keycapBottom = Color(0xFF211636),
        keycapSpecular = nebulaRose.copy(alpha = 0.45f),
        electricBlue = nebulaRose,
        electricIceBlue = nebulaCyan,
        electricIceGlow = nebulaRose,
        heroCoachViolet = nebulaViolet,
        heroCoachPink = nebulaRose,
        accentPrimary = nebulaRose,
        accentSecondary = nebulaCyan,
        accentInk = nebulaRose,
        primaryButtonTop = Color(0xFFF472B6),
        primaryButtonBottom = Color(0xFFDB2777),
        primaryButtonBorder = Color(0xFFF9A8D4),
        contrastHeroCard = nebulaHeroFill,
        contrastHeroContent = Color(0xFFF8FAFC),
        contrastHeroMuted = Color(0xFFC8BBE0),
        contrastHeroBorder = Color(0xFF533978),
        contrastHeroAccent = nebulaRose,
        dockContainer = nebulaDockFill,
        dockBorder = nebulaRose.copy(alpha = 0.35f),
        dockActivePill = Color(0xFF362454),
        dockActivePillBorder = nebulaRose.copy(alpha = 0.55f),
        dockActiveIcon = Color(0xFFF8FAFC),
        dockInactiveIcon = Color(0xFFC8BBE0),
        bentoHeroDarkMode = false,
        hasCustomBackdrop = true,
        cardBorderBrush = nebulaBorderBrush
    )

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

    val nebulaGlassSpec: AstraThemeSpec = AstraThemeSpec(
        id = ID_NEBULA_GLASS,
        name = "Nebula Fantasy Glass",
        tagline = "Twilight mountain dusk & frosted glass",
        category = ThemeCategory.CUSTOMIZED,
        isDarkSurface = true,
        colorScheme = NebulaColorScheme,
        extendedColors = NebulaExtendedColors,
        cardFill = nebulaCardFill,
        cardBorderBrush = nebulaBorderBrush,
        contrastHeroCardFill = nebulaHeroFill,
        recessedWellFill = nebulaWellFill,
        accentPrimary = nebulaRose,
        accentSecondary = nebulaCyan,
        dockFill = nebulaDockFill,
        windowBackgroundArgb = 0xFF121326.toInt(),
        previewSwatches = listOf(Color(0xFF121326), Color(0xFF4A2545), nebulaRose, nebulaCyan),
        backdropRenderer = { NebulaBackdrop() }
    )

    val allThemes: List<AstraThemeSpec> = listOf(
        obsidianDarkSpec,
        bentoLightSpec,
        nebulaGlassSpec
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
        val useDark = when (themeMode) {
            ThemeMode.SYSTEM -> isSystemDark
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
        }
        return if (useDark) obsidianDarkSpec else bentoLightSpec
    }
}
