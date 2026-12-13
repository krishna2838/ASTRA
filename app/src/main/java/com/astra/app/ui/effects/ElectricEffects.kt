package com.astra.app.ui.effects

import android.graphics.BlurMaskFilter
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricPreferences
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * UI8 Electric visual constants shared across effects, controls, and hero triggers.
 */
object ElectricTokens {
    val Blue = Color(0xFF3E8EF7)
    val BlueBright = Color(0xFF6FB2FF)
    val IceGlow = Color(0xFF7AC9FF)
    val IceWhite = Color(0xFFE8F4FF)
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

    LaunchedEffect(isPressed, enabled, triggerHapticOnPress) {
        if (enabled && isPressed && triggerHapticOnPress) {
            haptics.tick(view)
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
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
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
        val blurPx = (blurRadius.toPx() * if (animated) pulseAlpha else 1f).coerceAtLeast(1f)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val haloArgb = glowColor.copy(alpha = 0.42f * pulseAlpha).toArgb()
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
 * Static 1.dp luminous electric border paired with a subtle static outer glow.
 * Rotating sweep paths have been removed so pill and button outlines never clip or slice diagonally.
 */
fun Modifier.electricBorder(
    enabled: Boolean = true,
    animated: Boolean = false,
    colors: List<Color> = ElectricTokens.HeroCoachGradient,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 20.dp,
    durationMillis: Int = 3600
): Modifier = composed {
    if (!enabled) return@composed this

    val context = LocalContext.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()
    if (!config.effectiveGlowEnabled) return@composed this

    val primaryCol = colors.firstOrNull() ?: ElectricTokens.Blue
    val glowCol = colors.getOrNull(1) ?: ElectricTokens.BlueBright
    this
        .electricGlow(
            enabled = true,
            animated = false,
            color = primaryCol,
            glowColor = glowCol,
            cornerRadius = cornerRadius,
            blurRadius = 10.dp,
            borderWidth = borderWidth
        )
        .drawWithContent {
            drawContent()
            val strokePx = borderWidth.toPx()
            val halfStroke = strokePx / 2f
            val radiusPx = (cornerRadius.toPx() - halfStroke).coerceAtLeast(0f)
            val borderColors = if (colors.size >= 2) colors else listOf(primaryCol, glowCol)
            drawRoundRect(
                brush = Brush.horizontalGradient(borderColors),
                topLeft = Offset(halfStroke, halfStroke),
                size = Size(size.width - strokePx, size.height - strokePx),
                cornerRadius = CornerRadius(radiusPx, radiusPx),
                style = Stroke(width = strokePx)
            )
        }
}

private data class LightningSparkStreak(
    val startNormX: Float,
    val startNormY: Float,
    val angleRad: Float,
    val lengthDp: Float,
    val travelFactor: Float,
    val useIceWhite: Boolean
)

/**
 * Fires a 300ms non-infinite electric discharge whenever [triggerKey] changes:
 * - 2–3 procedural midpoint-displacement jagged lightning arcs along the perimeter
 *   re-jittering every 40ms with a 4.dp BlueBright halo and 1.5.dp IceWhite core
 * - 12 outward velocity-aligned spark line streaks (3.dp–6.dp long) fading cleanly to 0f
 * - Keycap recoil spring bounce (0.96f -> 1.02f -> 1.0f)
 */
fun Modifier.electricLightningBurst(
    triggerKey: Any,
    enabled: Boolean = true,
    cornerRadius: Dp = 14.dp,
    sparkCount: Int = 12,
    primaryColor: Color = ElectricTokens.BlueBright,
    secondaryColor: Color = ElectricTokens.IceWhite,
    playZapSound: Boolean = false
): Modifier = composed {
    val context = LocalContext.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val count = sparkCount.coerceIn(10, 14)
    val burstProgress = remember { Animatable(0f) }
    val recoilScale = remember { Animatable(1f) }
    var previousKey by remember { mutableStateOf(triggerKey) }

    val streaks = remember(count) {
        List(count) { idx ->
            val t = idx.toFloat() / count.toFloat()
            val angle = (2.0 * PI * t) + if (idx % 2 == 0) 0.12 else -0.09
            // Distribute perimeter launch points smoothly around component edges
            val pNormX = 0.5f + 0.48f * cos(angle).toFloat()
            val pNormY = 0.5f + 0.48f * sin(angle).toFloat()
            LightningSparkStreak(
                startNormX = pNormX.coerceIn(0.04f, 0.96f),
                startNormY = pNormY.coerceIn(0.06f, 0.94f),
                angleRad = angle.toFloat(),
                lengthDp = 3f + (idx % 4).toFloat(), // 3.dp to 6.dp streaks
                travelFactor = 0.72f + (idx % 3) * 0.18f,
                useIceWhite = idx % 2 == 0
            )
        }
    }

    LaunchedEffect(triggerKey) {
        if (enabled && triggerKey != previousKey) {
            previousKey = triggerKey
            if (config.effectiveGlowEnabled) {
                launch {
                    recoilScale.snapTo(0.96f)
                    recoilScale.animateTo(1.02f, tween(durationMillis = 75, easing = FastOutSlowInEasing))
                    recoilScale.animateTo(
                        targetValue = 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
            if (config.effectiveSparksEnabled) {
                launch {
                    burstProgress.snapTo(0f)
                    burstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
                    )
                }
            }
        } else {
            previousKey = triggerKey
        }
    }

    val appliedScale = if (config.effectiveGlowEnabled) recoilScale.value else 1f
    this
        .graphicsLayer {
            scaleX = appliedScale
            scaleY = appliedScale
        }
        .drawWithContent {
            drawContent()
            val p = burstProgress.value
            if (p > 0.001f && p < 0.999f && config.effectiveSparksEnabled) {
                val fadeAlpha = (1f - p).coerceIn(0f, 1f)
                val jitterStep = (p * 7.5f).toInt() // ~40ms jitter buckets across 300ms
                drawPerimeterLightningArcs(
                    progress = p,
                    fadeAlpha = fadeAlpha,
                    jitterStep = jitterStep,
                    cornerRadiusPx = cornerRadius.toPx(),
                    outerColor = primaryColor,
                    coreColor = secondaryColor
                )
                drawFlyingSparkStreaks(
                    progress = p,
                    fadeAlpha = fadeAlpha,
                    streaks = streaks,
                    iceWhite = ElectricTokens.IceWhite,
                    iceBlue = primaryColor
                )
            }
        }
}

private fun DrawScope.drawPerimeterLightningArcs(
    progress: Float,
    fadeAlpha: Float,
    jitterStep: Int,
    cornerRadiusPx: Float,
    outerColor: Color,
    coreColor: Color
) {
    val inset = 1.5.dp.toPx()
    val maxDisplacement = 4.2.dp.toPx() * (1f - progress * 0.35f)
    val segments = 8
    val arcCount = 3

    for (arcIdx in 0 until arcCount) {
        val path = Path()
        val side = (arcIdx + jitterStep) % 4
        val (startPt, endPt, normal) = when (side) {
            0 -> Triple(
                Offset(cornerRadiusPx.coerceAtLeast(inset), inset),
                Offset((size.width - cornerRadiusPx).coerceAtLeast(inset + 8f), inset),
                Offset(0f, -1f)
            )
            1 -> Triple(
                Offset(size.width - inset, cornerRadiusPx.coerceAtLeast(inset)),
                Offset(size.width - inset, (size.height - cornerRadiusPx).coerceAtLeast(inset + 8f)),
                Offset(1f, 0f)
            )
            2 -> Triple(
                Offset((size.width - cornerRadiusPx).coerceAtLeast(inset + 8f), size.height - inset),
                Offset(cornerRadiusPx.coerceAtLeast(inset), size.height - inset),
                Offset(0f, 1f)
            )
            else -> Triple(
                Offset(inset, (size.height - cornerRadiusPx).coerceAtLeast(inset + 8f)),
                Offset(inset, cornerRadiusPx.coerceAtLeast(inset)),
                Offset(-1f, 0f)
            )
        }

        path.moveTo(startPt.x, startPt.y)
        for (seg in 1 until segments) {
            val t = seg.toFloat() / segments.toFloat()
            val baseX = startPt.x + (endPt.x - startPt.x) * t
            val baseY = startPt.y + (endPt.y - startPt.y) * t
            val hash = ((jitterStep * 31 + arcIdx * 17 + seg * 13) * 2654435761L)
            val signed = ((hash and 0xFFL).toFloat() / 127.5f) - 1f
            val disp = signed * maxDisplacement
            val perpX = baseX + normal.x * disp
            val perpY = baseY + normal.y * disp
            path.lineTo(perpX, perpY)
        }
        path.lineTo(endPt.x, endPt.y)

        drawPath(
            path = path,
            color = outerColor.copy(alpha = 0.45f * fadeAlpha),
            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = coreColor.copy(alpha = 0.95f * fadeAlpha),
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.drawFlyingSparkStreaks(
    progress: Float,
    fadeAlpha: Float,
    streaks: List<LightningSparkStreak>,
    iceWhite: Color,
    iceBlue: Color
) {
    val travelDist = (size.minDimension * 0.42f).coerceIn(14.dp.toPx(), 28.dp.toPx())
    for (s in streaks) {
        val dirX = cos(s.angleRad)
        val dirY = sin(s.angleRad)
        val startX = size.width * s.startNormX
        val startY = size.height * s.startNormY
        val dist = travelDist * s.travelFactor * progress
        val headX = startX + dirX * dist
        val headY = startY + dirY * dist
        val streakLenPx = s.lengthDp.dp.toPx() * (1f - progress * 0.3f)
        val tailX = headX - dirX * streakLenPx
        val tailY = headY - dirY * streakLenPx
        val color = (if (s.useIceWhite) iceWhite else iceBlue).copy(alpha = fadeAlpha)

        drawLine(
            color = color,
            start = Offset(tailX, tailY),
            end = Offset(headX, headY),
            strokeWidth = 1.6.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}
