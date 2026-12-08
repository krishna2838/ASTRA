package com.astra.app.ui.effects

import android.graphics.BlurMaskFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSoundEngine
import kotlin.math.hypot

/**
 * UI8 Electric visual constants shared across effects, controls, and hero triggers.
 */
object ElectricTokens {
    val Blue = Color(0xFF3E8EF7)
    val BlueBright = Color(0xFF6FB2FF)
    val IceGlow = Color(0xFF7AC9FF)
    val Violet = Color(0xFFA06CF2)
    val Pink = Color(0xFFF15BB5)
    val Gold = Color(0xFFF59E0B)

    val Background = Color(0xFF0A0A0B)
    val CardSurface = Color(0xFF141416)
    val CardBorder = Color(0xFF232327)
    val RecessedTrack = Color(0xFF0E0E10)
    val RecessedBorder = Color(0xFF1F1F23)
    val KeycapTop = Color(0xFF2C2C32)
    val KeycapBottom = Color(0xFF222226)
    val KeycapSpecular = Color(0xFF45454D)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFF8E8E98)

    val HeroCoachGradient = listOf(Blue, Violet, Pink, BlueBright, Blue)
}

@Stable
data class ElectricPressState(
    val interactionSource: MutableInteractionSource,
    val isPressed: Boolean,
    val scale: Float
)

/**
 * Remembers spring-physics press state with optional tactile tick sound and haptic impulse.
 */
@Composable
fun rememberElectricPressState(
    enabled: Boolean = true,
    playSoundOnPress: Boolean = false,
    triggerHapticOnPress: Boolean = false,
    pressedScale: Float = 0.96f
): ElectricPressState {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val soundEngine = remember(context) { ElectricSoundEngine.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val physicsEnabled = config.effectivePhysicsEnabled

    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed && physicsEnabled) pressedScale else 1f,
        animationSpec = if (physicsEnabled) {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        } else {
            snap()
        },
        label = "electricPressStateScale"
    )

    LaunchedEffect(isPressed, enabled, playSoundOnPress, triggerHapticOnPress) {
        if (enabled && isPressed) {
            if (playSoundOnPress) soundEngine.playTick()
            if (triggerHapticOnPress) haptics.tick(view)
        }
    }

    return remember(interactionSource, isPressed, scale) {
        ElectricPressState(
            interactionSource = interactionSource,
            isPressed = isPressed,
            scale = scale
        )
    }
}

/**
 * Optional RenderEffect blur helper on Android 12+ (API 31+) for isolated glow layers.
 */
fun electricBlurRenderEffect(radiusPx: Float): RenderEffect? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || radiusPx <= 0.5f) return null
    return AndroidRenderEffect
        .createBlurEffect(radiusPx, radiusPx, Shader.TileMode.CLAMP)
        .asComposeRenderEffect()
}

/**
 * UI8 Electric glow halo and crisp perimeter stroke.
 * Keep [animated] = true for primary focal CTAs and false for repeated list cards.
 */
fun Modifier.electricGlow(
    enabled: Boolean = true,
    animated: Boolean = false,
    color: Color = ElectricTokens.Blue,
    glowColor: Color = ElectricTokens.BlueBright,
    cornerRadius: Dp = 14.dp,
    blurRadius: Dp = 12.dp,
    borderWidth: Dp = 1.dp
): Modifier = composed {
    if (!enabled) return@composed this

    val context = LocalContext.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()
    if (!config.effectiveGlowEnabled) return@composed this

    val pulseAlpha = if (animated && config.effectivePhysicsEnabled) {
        val transition = rememberInfiniteTransition(label = "electric_glow_pulse")
        val alpha by transition.animateFloat(
            initialValue = 0.42f,
            targetValue = 0.90f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1550, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "electric_glow_alpha"
        )
        alpha
    } else {
        0.62f
    }

    this.drawBehind {
        val radiusPx = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val blurPx = blurRadius.toPx().coerceAtLeast(1f)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val haloArgb = glowColor.copy(alpha = 0.34f * pulseAlpha).toArgb()
            drawIntoCanvas { canvas ->
                val frameworkPaint = Paint().asFrameworkPaint()
                frameworkPaint.isAntiAlias = true
                frameworkPaint.color = haloArgb
                frameworkPaint.maskFilter = BlurMaskFilter(blurPx, BlurMaskFilter.Blur.NORMAL)
                canvas.nativeCanvas.drawRoundRect(
                    0f,
                    0f,
                    size.width,
                    size.height,
                    radiusPx,
                    radiusPx,
                    frameworkPaint
                )
            }
        } else {
            // Lightweight concentric alpha fallback on API 26–27
            for (step in 1..3) {
                val spread = (blurPx * 0.25f) * step
                val stepAlpha = (0.14f / step) * pulseAlpha
                drawRoundRect(
                    color = glowColor.copy(alpha = stepAlpha),
                    topLeft = Offset(-spread, -spread),
                    size = Size(size.width + spread * 2f, size.height + spread * 2f),
                    cornerRadius = CornerRadius(radiusPx + spread, radiusPx + spread)
                )
            }
        }
        drawRoundRect(
            color = color.copy(alpha = 0.65f * pulseAlpha),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = borderWidth.toPx())
        )
    }
}

/**
 * Rotating sweep-gradient border reserved strictly for 1–2 hero elements
 * (AI Coach trigger and PR Trophy celebrations).
 */
fun Modifier.electricBorder(
    enabled: Boolean = true,
    animated: Boolean = true,
    colors: List<Color> = ElectricTokens.HeroCoachGradient,
    borderWidth: Dp = 1.5.dp,
    cornerRadius: Dp = 20.dp,
    durationMillis: Int = 3600
): Modifier = composed {
    if (!enabled) return@composed this

    val context = LocalContext.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()
    if (!config.effectiveGlowEnabled) return@composed this

    val angle = if (animated && config.effectivePhysicsEnabled) {
        val transition = rememberInfiniteTransition(label = "electric_border_sweep")
        val degrees by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMillis, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "electric_border_angle"
        )
        degrees
    } else {
        25f
    }

    this.drawWithContent {
        drawContent()
        val strokePx = borderWidth.toPx()
        val halfStroke = strokePx / 2f
        val radiusPx = cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
        val borderPath = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(
                        left = halfStroke,
                        top = halfStroke,
                        right = size.width - halfStroke,
                        bottom = size.height - halfStroke
                    ),
                    cornerRadius = CornerRadius(
                        (radiusPx - halfStroke).coerceAtLeast(0f),
                        (radiusPx - halfStroke).coerceAtLeast(0f)
                    )
                )
            )
        }
        val ringCutout = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, size.width, size.height),
                    cornerRadius = CornerRadius(radiusPx, radiusPx)
                )
            )
        }
        val sweepRadius = hypot(size.width, size.height)
        clipPath(ringCutout) {
            rotate(degrees = angle, pivot = Offset(size.width / 2f, size.height / 2f)) {
                drawPath(
                    path = borderPath,
                    brush = Brush.sweepGradient(
                        colors = colors,
                        center = Offset(size.width / 2f, size.height / 2f)
                    ),
                    style = Stroke(width = strokePx)
                )
            }
            if (sweepRadius > 0f) {
                drawPath(
                    path = borderPath,
                    color = ElectricTokens.IceGlow.copy(alpha = 0.16f),
                    style = Stroke(width = strokePx * 0.5f)
                )
            }
        }
    }
}
