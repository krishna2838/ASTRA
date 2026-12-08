package com.astra.app.ui.electric

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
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
import com.astra.app.ui.effects.electricLightningBurst

private val DefaultElectricBlue = ElectricTokens.Blue
private val DefaultElectricLightBlue = ElectricTokens.BlueBright

/**
 * Applies tactile spring recoil (0.96f -> 1.02f -> 1.0f), jagged lightning burst on release,
 * subtle electric outer glow border, and automatic tick sound + haptic feedback on click.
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
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var releaseBurstKey by remember { mutableIntStateOf(0) }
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
        .electricLightningBurst(
            triggerKey = releaseBurstKey,
            enabled = enabled,
            cornerRadius = cornerRadius,
            primaryColor = DefaultElectricLightBlue,
            secondaryColor = ElectricTokens.IceWhite,
            playZapSound = false
        )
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
            releaseBurstKey += 1
            if (triggerHapticOnClick) haptics.tick(view)
            onClick()
        }
    } else {
        base
    }
}

/**
 * Fires procedural jagged perimeter lightning arcs and outward ice-white/blue spark streaks
 * over 300ms whenever [burstKey] triggers and sparks are enabled.
 */
fun Modifier.electricSparkBurst(
    burstKey: Int,
    primaryColor: Color = DefaultElectricBlue,
    secondaryColor: Color = DefaultElectricLightBlue,
    sparkCount: Int = 12
): Modifier = electricLightningBurst(
    triggerKey = burstKey,
    enabled = true,
    primaryColor = primaryColor,
    secondaryColor = secondaryColor,
    sparkCount = sparkCount
)
