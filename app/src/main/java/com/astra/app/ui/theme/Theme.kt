package com.astra.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

private val DarkColors = darkColorScheme(
    primary = AstraPrimary,
    onPrimary = AstraOnPrimary,
    primaryContainer = AstraPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = AstraSecondary,
    onSecondary = Color(0xFF281800),
    secondaryContainer = Color(0xFF2B2112),
    onSecondaryContainer = Color(0xFFFFDDA8),
    tertiary = AstraTertiary,
    onTertiary = Color(0xFF1F1638),
    tertiaryContainer = Color(0xFF211C33),
    onTertiaryContainer = Color(0xFFE3DCFF),
    background = AstraBackground,
    onBackground = AstraOnBackground,
    surface = AstraSurface,
    onSurface = AstraOnBackground,
    surfaceVariant = AstraSurfaceVariant,
    onSurfaceVariant = AstraOnSurfaceVariant,
    outline = AstraOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF2C0B0B)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0E9F75),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFFD97706),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    tertiary = Color(0xFF6D28D9),
    background = Color(0xFFF4F6F9),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFE8ECF2),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFD0D7E2),
    error = Color(0xFFDC2626)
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
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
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

@Composable
fun AstraTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> true // Dark-mode-first default matching the ASTRA design system
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkColors else LightColors,
        typography = AstraTypography,
        content = content
    )
}
