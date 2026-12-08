package com.astra.app.ui.electric

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.ui.effects.ElectricTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val DefaultElectricBlue = ElectricTokens.Blue
private val DefaultElectricLightBlue = ElectricTokens.BlueBright

/**
 * Applies tactile spring scale bounce (0.96f on press), subtle electric outer glow border,
 * and automatic tick sound + haptic feedback on click when enabled in [ElectricPreferences].
 */
fun Modifier.electricPress(
    enabled: Boolean = true,
    glowColor: Color = DefaultElectricBlue,
    cornerRadius: Dp = 14.dp,
    playSoundOnClick: Boolean = true,
    triggerHapticOnClick: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val soundEngine = remember(context) { ElectricSoundEngine.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val physicsOn = config.effectivePhysicsEnabled

    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed && physicsOn) 0.96f else 1f,
        animationSpec = if (physicsOn) {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        } else {
            snap()
        },
        label = "electricPressScale"
    )

    val glowAlpha by animateFloatAsState(
        targetValue = if (enabled && isPressed && physicsOn) 0.65f else 0f,
        animationSpec = if (physicsOn) tween(durationMillis = 120) else snap(),
        label = "electricPressGlow"
    )

    val base = this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .drawBehind {
            if (glowAlpha > 0.01f) {
                val radiusPx = cornerRadius.toPx()
                val spreadPx = 2.dp.toPx()
                drawRoundRect(
                    color = glowColor.copy(alpha = glowAlpha * 0.25f),
                    topLeft = Offset(-spreadPx, -spreadPx),
                    size = androidx.compose.ui.geometry.Size(
                        size.width + spreadPx * 2f,
                        size.height + spreadPx * 2f
                    ),
                    cornerRadius = CornerRadius(radiusPx + spreadPx, radiusPx + spreadPx),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

    if (onClick != null) {
        base.clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = null
        ) {
            if (playSoundOnClick) soundEngine.playTick()
            if (triggerHapticOnClick) haptics.tick(view)
            onClick()
        }
    } else {
        base
    }
}

private data class SparkVector(
    val angleRad: Float,
    val distanceFactor: Float,
    val radiusDp: Float,
    val useSecondaryColor: Boolean
)

/**
 * Lightweight Compose Canvas particle emitter that spawns 8–12 tiny electric-blue or gold
 * sparks fading out over 350ms whenever [burstKey] triggers and sparks are enabled.
 */
fun Modifier.electricSparkBurst(
    burstKey: Int,
    primaryColor: Color = DefaultElectricBlue,
    secondaryColor: Color = DefaultElectricLightBlue,
    sparkCount: Int = 10
): Modifier = composed {
    val context = LocalContext.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val count = sparkCount.coerceIn(8, 12)
    val progress = remember { Animatable(0f) }
    var lastBurstKey by remember { mutableStateOf(burstKey) }
    val vectors = remember(count) {
        List(count) { idx ->
            val angle = ((2.0 * PI * idx) / count) + if (idx % 2 == 0) 0.14 else -0.11
            SparkVector(
                angleRad = angle.toFloat(),
                distanceFactor = 0.72f + ((idx % 3) * 0.18f),
                radiusDp = if (idx % 2 == 0) 2.8f else 2.1f,
                useSecondaryColor = idx % 2 == 1
            )
        }
    }

    LaunchedEffect(burstKey, config.effectiveSparksEnabled) {
        if (burstKey > 0 && burstKey != lastBurstKey && config.effectiveSparksEnabled) {
            lastBurstKey = burstKey
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        } else {
            lastBurstKey = burstKey
        }
    }

    drawWithContent {
        drawContent()
        val p = progress.value
        if (p > 0.001f && p < 0.999f && config.effectiveSparksEnabled) {
            val alpha = (1f - p).coerceIn(0f, 1f)
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxTravel = (size.minDimension * 0.52f).coerceAtLeast(24.dp.toPx())
            for (v in vectors) {
                val dist = maxTravel * v.distanceFactor * p
                val x = center.x + cos(v.angleRad) * dist
                val y = center.y + sin(v.angleRad) * dist
                val radius = v.radiusDp.dp.toPx() * (1f - p * 0.45f)
                val color = (if (v.useSecondaryColor) secondaryColor else primaryColor).copy(alpha = alpha)
                drawCircle(
                    color = color,
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }
    }
}
