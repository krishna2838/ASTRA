package com.astra.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    val aiNudgeContent: Color
)

private val LightExtendedColors = AstraExtendedColors(
    isDark = false,
    divider = AstraLightDivider,
    cardBorder = AstraLightDivider,
    navDivider = AstraLightDivider,
    secondaryButtonContainer = AstraLightSurfaceVariant,
    secondaryButtonBorder = AstraLightDivider,
    textTertiary = AstraLightOutline,
    success = AstraLightSuccess,
    carbs = AstraLightCarbs,
    fat = AstraLightFat,
    protein = AstraLightProtein,
    water = AstraLightPrimary,
    workout = AstraLightSuccess,
    prAccent = AstraLightProtein,
    myMeals = AstraLightMyMeals,
    myRecipes = AstraLightMyRecipes,
    myFoods = AstraLightMyFoods,
    navBarBackground = AstraLightSurface,
    navInactive = AstraLightOnSurfaceVariant,
    aiNudgeBackground = AstraLightPrimaryContainer,
    aiNudgeBorder = Color(0xFF9EC9F0),
    aiNudgeContent = AstraLightOnPrimaryContainer
)

private val DarkExtendedColors = AstraExtendedColors(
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
    aiNudgeContent = AstraDarkOnPrimaryContainer
)

val LocalAstraColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColors = lightColorScheme(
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

private val DarkColors = darkColorScheme(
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

private val AstraTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 10.sp,
        fontWeight = FontWeight.Medium
    )
)

object AstraTheme {
    val colors: AstraExtendedColors
        @Composable get() = LocalAstraColors.current
}

@Composable
fun AstraTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    applySystemBars: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (useDark) DarkColors else LightColors
    val extended = if (useDark) DarkExtendedColors else LightExtendedColors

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

    CompositionLocalProvider(LocalAstraColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AstraTypography,
            content = content
        )
    }
}
