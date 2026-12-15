package com.astra.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.astra.app.data.model.ThemeMode

object AstraSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val mdSm = 10.dp
    val md = 14.dp
    val lg = 16.dp
    val xl = 18.dp
    val xxl = 20.dp
    val section = 28.dp
}

@Immutable
data class AstraExtendedColors(
    val isDark: Boolean,
    val divider: Color,
    val cardBorder: Color,
    val navDivider: Color,
    val secondaryButtonContainer: Color,
    val secondaryButtonBorder: Color,
    val textTertiary: Color,
    val success: Color,
    val carbs: Color,
    val fat: Color,
    val protein: Color,
    val water: Color,
    val workout: Color,
    val prAccent: Color,
    val myMeals: Color,
    val myRecipes: Color,
    val myFoods: Color,
    val navBarBackground: Color,
    val navInactive: Color,
    val aiNudgeBackground: Color,
    val aiNudgeBorder: Color,
    val aiNudgeContent: Color,
    val recessedTrack: Color,
    val recessedBorder: Color,
    val keycapTop: Color,
    val keycapBottom: Color,
    val keycapSpecular: Color,
    val electricBlue: Color,
    val electricIceBlue: Color,
    val electricIceGlow: Color,
    val heroCoachViolet: Color,
    val heroCoachPink: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val accentInk: Color,
    val primaryButtonTop: Color,
    val primaryButtonBottom: Color,
    val primaryButtonBorder: Color,
    val contrastHeroCard: Color,
    val contrastHeroContent: Color,
    val contrastHeroMuted: Color,
    val contrastHeroBorder: Color,
    val contrastHeroAccent: Color,
    val dockContainer: Color,
    val dockBorder: Color,
    val dockActivePill: Color,
    val dockActivePillBorder: Color,
    val dockActiveIcon: Color,
    val dockInactiveIcon: Color,
    val bentoHeroDarkMode: Boolean,
    val hasCustomBackdrop: Boolean = false,
    val cardBorderBrush: Brush? = null
)

internal val LightExtendedColors = AstraExtendedColors(
    isDark = false,
    divider = AstraLightDivider,
    cardBorder = AstraLightDivider,
    navDivider = Color(0xFFE2E1DC),
    secondaryButtonContainer = AstraLightSurface,
    secondaryButtonBorder = AstraLightDivider,
    textTertiary = Color(0xFF6E6E77),
    success = AstraLightSuccess,
    carbs = AstraLightCarbs,
    fat = AstraLightFat,
    protein = AstraLightProtein,
    water = Color(0xFF0284C7),
    workout = AstraLightSuccess,
    prAccent = Color(0xFFD97706),
    myMeals = AstraLightMyMeals,
    myRecipes = AstraLightMyRecipes,
    myFoods = AstraLightMyFoods,
    navBarBackground = AstraLightSurface,
    navInactive = AstraLightOnSurfaceVariant,
    aiNudgeBackground = AstraLightPrimaryContainer,
    aiNudgeBorder = Color(0xFFFED3C8),
    aiNudgeContent = AstraLightOnPrimaryContainer,
    recessedTrack = AstraLightWell,
    recessedBorder = AstraLightDivider,
    keycapTop = AstraLightSurface,
    keycapBottom = Color(0xFFF6F5F2),
    keycapSpecular = Color(0xFFFFFFFF),
    electricBlue = AstraLightVermilion,
    electricIceBlue = AstraLightVermilion,
    electricIceGlow = AstraLightVermilionSoft,
    heroCoachViolet = Color(0xFF8B5CF6),
    heroCoachPink = AstraLightVermilion,
    accentPrimary = AstraLightVermilion,
    accentSecondary = AstraLightVermilionSoft,
    accentInk = AstraLightInk,
    primaryButtonTop = AstraLightVermilionSoft,
    primaryButtonBottom = AstraLightVermilion,
    primaryButtonBorder = AstraLightVermilionBorder,
    contrastHeroCard = AstraLightContrastHero,
    contrastHeroContent = AstraLightContrastHeroContent,
    contrastHeroMuted = AstraLightContrastHeroMuted,
    contrastHeroBorder = AstraLightContrastHeroBorder,
    contrastHeroAccent = AstraLightVermilion,
    dockContainer = AstraLightSurface,
    dockBorder = Color(0xFFE2E1DC),
    dockActivePill = AstraLightInk,
    dockActivePillBorder = AstraLightInk,
    dockActiveIcon = Color(0xFFFFFFFF),
    dockInactiveIcon = AstraLightOnSurfaceVariant,
    bentoHeroDarkMode = true,
    hasCustomBackdrop = false
)

internal val DarkExtendedColors = AstraExtendedColors(
    isDark = true,
    divider = AstraDarkDivider,
    cardBorder = CardBorderDark,
    navDivider = NavDividerDark,
    secondaryButtonContainer = SecondaryButtonContainerDark,
    secondaryButtonBorder = SecondaryButtonBorderDark,
    textTertiary = TextTertiary,
    success = AstraDarkSuccess,
    carbs = AstraDarkCarbs,
    fat = AstraDarkFat,
    protein = AstraDarkProtein,
    water = AstraDarkPrimary,
    workout = AstraDarkSuccess,
    prAccent = GoldPR,
    myMeals = AstraDarkMyMeals,
    myRecipes = AstraDarkMyRecipes,
    myFoods = AstraDarkMyFoods,
    navBarBackground = BackgroundPrimary,
    navInactive = TextSecondary,
    aiNudgeBackground = Color(0xFF0C1D30),
    aiNudgeBorder = Color(0xFF1A3A5C),
    aiNudgeContent = AstraDarkOnPrimaryContainer,
    recessedTrack = RecessedTrackDark,
    recessedBorder = RecessedBorderDark,
    keycapTop = KeycapTopDark,
    keycapBottom = KeycapBottomDark,
    keycapSpecular = KeycapSpecularDark,
    electricBlue = ElectricBlueCore,
    electricIceBlue = ElectricIceBlue,
    electricIceGlow = ElectricIceGlow,
    heroCoachViolet = ElectricHeroViolet,
    heroCoachPink = ElectricHeroPink,
    accentPrimary = ElectricBlueCore,
    accentSecondary = ElectricIceGlow,
    accentInk = ElectricBlueCore,
    primaryButtonTop = ElectricIceBlue,
    primaryButtonBottom = ElectricBlueCore,
    primaryButtonBorder = ElectricIceGlow,
    contrastHeroCard = SurfaceCard,
    contrastHeroContent = TextPrimary,
    contrastHeroMuted = TextSecondary,
    contrastHeroBorder = CardBorderDark,
    contrastHeroAccent = ElectricBlueCore,
    dockContainer = Color(0xFF18181D),
    dockBorder = Color(0xFF26262E),
    dockActivePill = Color(0xFF282830),
    dockActivePillBorder = Color(0xFF34343F),
    dockActiveIcon = Color(0xFFF5F5F7),
    dockInactiveIcon = Color(0xFF8E8E98),
    bentoHeroDarkMode = false,
    hasCustomBackdrop = false
)

internal fun bentoHeroExtendedColors(base: AstraExtendedColors): AstraExtendedColors {
    if (!base.bentoHeroDarkMode) return base
    return base.copy(
        isDark = true,
        divider = base.contrastHeroBorder,
        cardBorder = base.contrastHeroBorder,
        secondaryButtonContainer = Color(0xFF1C1C21),
        secondaryButtonBorder = Color(0xFF2E2E36),
        textTertiary = base.contrastHeroMuted,
        navInactive = base.contrastHeroMuted,
        recessedTrack = Color(0xFF18181D),
        recessedBorder = Color(0xFF26262E),
        keycapTop = Color(0xFF28282E),
        keycapBottom = Color(0xFF1C1C22),
        keycapSpecular = Color(0xFF3E3E48),
        electricBlue = base.contrastHeroAccent,
        electricIceBlue = Color(0xFFFF7A5C),
        electricIceGlow = base.contrastHeroAccent,
        accentPrimary = base.contrastHeroAccent,
        accentSecondary = Color(0xFFFF7A5C)
    )
}

val LocalAstraColors = staticCompositionLocalOf { LightExtendedColors }
val LocalAstraThemeSpec = staticCompositionLocalOf { AstraThemeRegistry.bentoLightSpec }
val LocalBottomDockClearance = staticCompositionLocalOf { 0.dp }

internal val LightColors = lightColorScheme(
    primary = AstraLightPrimary,
    onPrimary = AstraLightOnPrimary,
    primaryContainer = AstraLightPrimaryContainer,
    onPrimaryContainer = AstraLightOnPrimaryContainer,
    secondary = AstraLightProtein,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFEED6),
    onSecondaryContainer = Color(0xFF4F2B00),
    tertiary = AstraLightFat,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF1E5FA),
    onTertiaryContainer = Color(0xFF3E1959),
    background = AstraLightBackground,
    onBackground = AstraLightOnSurface,
    surface = AstraLightSurface,
    onSurface = AstraLightOnSurface,
    surfaceVariant = AstraLightSurfaceVariant,
    onSurfaceVariant = AstraLightOnSurfaceVariant,
    outline = AstraLightOutline,
    outlineVariant = AstraLightDivider,
    error = AstraLightError,
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

internal val DarkColors = darkColorScheme(
    primary = AstraDarkPrimary,
    onPrimary = AstraDarkOnPrimary,
    primaryContainer = AstraDarkPrimaryContainer,
    onPrimaryContainer = AstraDarkOnPrimaryContainer,
    secondary = AstraDarkProtein,
    onSecondary = Color(0xFF382000),
    secondaryContainer = Color(0xFF3D2A10),
    onSecondaryContainer = Color(0xFFFFE4BE),
    tertiary = AstraDarkFat,
    onTertiary = Color(0xFF30164B),
    tertiaryContainer = Color(0xFF37224C),
    onTertiaryContainer = Color(0xFFF0DBFF),
    background = AstraDarkBackground,
    onBackground = AstraDarkOnSurface,
    surface = AstraDarkSurface,
    onSurface = AstraDarkOnSurface,
    surfaceVariant = AstraDarkSurfaceVariant,
    onSurfaceVariant = AstraDarkOnSurfaceVariant,
    outline = AstraDarkOutline,
    outlineVariant = AstraDarkDivider,
    error = AstraDarkError,
    onError = Color.White,
    errorContainer = Color(0xFF3A1012),
    onErrorContainer = Color(0xFFFFB4AB)
)

object AstraTheme {
    val colors: AstraExtendedColors
        @Composable get() = LocalAstraColors.current

    val spec: AstraThemeSpec
        @Composable get() = LocalAstraThemeSpec.current
}

@Composable
fun AstraTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    customThemeId: String? = null,
    applySystemBars: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val resolvedSpec = AstraThemeRegistry.resolveThemeSpec(
        selectedThemeId = customThemeId,
        themeMode = themeMode,
        isSystemDark = systemDark
    )
    val useDark = resolvedSpec.isDarkSurface
    val colorScheme = resolvedSpec.colorScheme
    val extended = resolvedSpec.extendedColors

    val view = LocalView.current
    if (applySystemBars && !view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
    }

    CompositionLocalProvider(
        LocalAstraColors provides extended,
        LocalAstraThemeSpec provides resolvedSpec
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AstraTypography,
            content = content
        )
    }
}
