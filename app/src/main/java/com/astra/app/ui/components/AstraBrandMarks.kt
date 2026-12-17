package com.astra.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.astra.app.R
import com.astra.app.ui.theme.AstraTheme

private const val ASTRA_WORDMARK_ASPECT_RATIO = 525f / 100f

object AstraBrandDefaults {
    @Composable
    fun logoTint(): Color = if (AstraTheme.colors.isDark) {
        Color(0xFFFFFFFF)
    } else {
        Color(0xFF0E0E10)
    }

    @Composable
    fun wordmarkTint(): Color = logoTint()
}

/**
 * Official transparent ASTRA geometric chevron-A + 4-point star logo mark.
 * Automatically adapts tinting across Obsidian Electric (Dark) and Editorial Bento (Light).
 */
@Composable
fun AstraLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = AstraBrandDefaults.logoTint(),
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(id = R.drawable.ic_astra_logo_mark),
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(tint),
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}

/**
 * Official transparent ASTRA geometric wordmark preserving its 525:100 horizontal aspect ratio.
 */
@Composable
fun AstraWordmark(
    modifier: Modifier = Modifier,
    tint: Color = AstraBrandDefaults.wordmarkTint(),
    contentScale: ContentScale = ContentScale.Fit,
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(id = R.drawable.ic_astra_wordmark),
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(tint),
        contentScale = contentScale,
        modifier = modifier.aspectRatio(ASTRA_WORDMARK_ASPECT_RATIO)
    )
}

/**
 * Paired official ASTRA mark + geometric wordmark lockup for splash, onboarding, and share footers.
 */
@Composable
fun AstraBrandLockup(
    modifier: Modifier = Modifier,
    markSize: Dp = 24.dp,
    wordmarkWidth: Dp = 96.dp,
    spacing: Dp = 10.dp,
    vertical: Boolean = false,
    tint: Color = AstraBrandDefaults.logoTint()
) {
    if (vertical) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            AstraLogoMark(size = markSize, tint = tint)
            AstraWordmark(modifier = Modifier.size(width = wordmarkWidth, height = wordmarkWidth / ASTRA_WORDMARK_ASPECT_RATIO), tint = tint)
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            AstraLogoMark(size = markSize, tint = tint)
            AstraWordmark(modifier = Modifier.size(width = wordmarkWidth, height = wordmarkWidth / ASTRA_WORDMARK_ASPECT_RATIO), tint = tint)
        }
    }
}

/**
 * Clean, borderless 40.dp ASTRA AI top-bar trigger rendering only the transparent official
 * AstraLogoMark (26.dp) in native brand ink (#FFFFFF dark, #0E0E10 light) with press feedback.
 */
@Composable
fun AstraAiLogoButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    contentDescription: String = "Open ASTRA AI"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "astraAiLogoBtnScale"
    )
    val markTint = AstraBrandDefaults.logoTint().let { base ->
        if (active) base.copy(alpha = 0.85f) else base
    }

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .semantics {
                this.contentDescription = contentDescription
                this.role = Role.Button
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = false, radius = 20.dp),
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center
    ) {
        AstraLogoMark(
            size = 26.dp,
            tint = markTint
        )
    }
}

/**
 * Official ASTRA AI avatar used in chat headers, reply badges, and pulsing "Thinking..." states.
 */
@Composable
fun AstraAiAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    pulsing: Boolean = false,
    showBackdropGlow: Boolean = false,
    tint: Color = AstraBrandDefaults.logoTint()
) {
    val scale: Float
    val pulseAlpha: Float
    if (pulsing) {
        val transition = rememberInfiniteTransition(label = "astraAiAvatarPulse")
        val animScale by transition.animateFloat(
            initialValue = 0.90f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "avatarScale"
        )
        val animAlpha by transition.animateFloat(
            initialValue = 0.68f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "avatarAlpha"
        )
        scale = animScale
        pulseAlpha = animAlpha
    } else {
        scale = 1f
        pulseAlpha = 1f
    }

    if (showBackdropGlow) {
        Box(
            modifier = modifier.size(size * 1.45f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                tint.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )
            AstraLogoMark(
                size = size,
                tint = tint,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = pulseAlpha
                }
            )
        }
    } else {
        AstraLogoMark(
            size = size,
            tint = tint,
            modifier = modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = pulseAlpha
            }
        )
    }
}
