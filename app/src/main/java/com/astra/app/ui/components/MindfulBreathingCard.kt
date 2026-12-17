package com.astra.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class MindfulPattern(val label: String) {
    BOX_4_4_4_4("Box 4-4-4-4"),
    CALM_4_6("Calm 4-6")
}

private data class BreathPhase(
    val title: String,
    val durationSec: Int,
    val startScale: Float,
    val targetScale: Float
)

/**
 * Calm, minimalist 1-minute meditative breathing orb adapting cleanly across ASTRA's
 * Obsidian Electric and Editorial Bento Light themes.
 */
@Composable
fun MindfulBreathingCard(
    autoStartTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    var pattern by rememberSaveable { mutableStateOf(MindfulPattern.BOX_4_4_4_4) }
    var isRunning by remember { mutableStateOf(false) }
    var totalRemainingSec by remember { mutableIntStateOf(60) }
    var phaseTitle by remember { mutableStateOf("Ready for a calm minute") }
    var phaseSecLeft by remember { mutableIntStateOf(4) }

    val orbScale = remember { Animatable(0.45f) }

    LaunchedEffect(autoStartTrigger) {
        if (autoStartTrigger > 0) {
            totalRemainingSec = 60
            isRunning = true
        }
    }

    val rotationTransition = rememberInfiniteTransition(label = "mindfulOrbSpin")
    val slowAngle by rotationTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mindfulOrbAngle"
    )

    LaunchedEffect(isRunning, pattern) {
        if (!isRunning) {
            if (totalRemainingSec == 60 || totalRemainingSec == 0) {
                phaseTitle = if (totalRemainingSec == 0) "Session complete" else "Ready for a calm minute"
                phaseSecLeft = 4
                orbScale.animateTo(0.45f, tween(450, easing = FastOutSlowInEasing))
            }
            return@LaunchedEffect
        }

        if (totalRemainingSec <= 0) {
            totalRemainingSec = 60
        }

        val phases = when (pattern) {
            MindfulPattern.BOX_4_4_4_4 -> listOf(
                BreathPhase("Inhale deeply", 4, 0.42f, 1.0f),
                BreathPhase("Hold gently", 4, 1.0f, 1.0f),
                BreathPhase("Exhale slowly", 4, 1.0f, 0.42f),
                BreathPhase("Rest", 4, 0.42f, 0.42f)
            )
            MindfulPattern.CALM_4_6 -> listOf(
                BreathPhase("Inhale deeply", 4, 0.42f, 1.0f),
                BreathPhase("Exhale slowly", 6, 1.0f, 0.42f)
            )
        }

        while (isRunning && totalRemainingSec > 0) {
            for (phase in phases) {
                if (!isRunning || totalRemainingSec <= 0) break
                phaseTitle = phase.title
                haptics.tick(view)

                val animJob = launch {
                    orbScale.animateTo(
                        targetValue = phase.targetScale,
                        animationSpec = tween(
                            durationMillis = phase.durationSec * 1000,
                            easing = FastOutSlowInEasing
                        )
                    )
                }

                for (sec in phase.durationSec downTo 1) {
                    if (!isRunning || totalRemainingSec <= 0) break
                    phaseSecLeft = sec
                    delay(1_000L)
                    totalRemainingSec = (totalRemainingSec - 1).coerceAtLeast(0)
                }
                animJob.cancel()
            }
        }

        if (isRunning && totalRemainingSec == 0) {
            haptics.confirm(view)
            isRunning = false
            phaseTitle = "Session complete"
            orbScale.animateTo(0.48f, tween(600, easing = FastOutSlowInEasing))
        }
    }

    val accentPrimary = AstraTheme.colors.accentPrimary
    val accentSecondary = AstraTheme.colors.accentSecondary
    val timerText = remember(totalRemainingSec) {
        val m = totalRemainingSec / 60
        val s = totalRemainingSec % 60
        String.format(Locale.US, "%d:%02d", m, s)
    }

    BentoCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        contentPadding = 16.dp
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header row: title + countdown timer pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Mindful Breathing",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1-Minute Calm",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = AstraTheme.colors.recessedTrack
                ) {
                    Text(
                        text = timerText,
                        style = MaterialTheme.typography.labelLarge.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = accentPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            // Pattern selector
            AstraSegmentedPicker(
                options = MindfulPattern.entries,
                selectedOption = pattern,
                optionLabel = { it.label },
                onSelect = { mode ->
                    pattern = mode
                    if (isRunning) {
                        isRunning = false
                    }
                    totalRemainingSec = 60
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Layered Breathing Petal Orb
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                val scale = orbScale.value
                val angleRad = (if (isRunning) slowAngle else 0f) * (PI / 180.0)

                Canvas(modifier = Modifier.size(172.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension / 2f

                    // Soft radial aura behind petals
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentPrimary.copy(alpha = 0.24f * scale),
                                Color.Transparent
                            ),
                            center = center,
                            radius = maxRadius
                        ),
                        radius = maxRadius,
                        center = center
                    )

                    // 6 rotating overlapping breathing petals
                    val petalCount = 6
                    val petalRadius = maxRadius * 0.38f * (0.45f + 0.55f * scale)
                    val orbitDist = maxRadius * 0.26f * scale

                    for (i in 0 until petalCount) {
                        val theta = angleRad + (i * (2.0 * PI / petalCount))
                        val cx = center.x + (cos(theta) * orbitDist).toFloat()
                        val cy = center.y + (sin(theta) * orbitDist).toFloat()
                        val tint = if (i % 2 == 0) accentPrimary else accentSecondary
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    tint.copy(alpha = 0.42f),
                                    tint.copy(alpha = 0.14f)
                                ),
                                center = Offset(cx, cy),
                                radius = petalRadius
                            ),
                            radius = petalRadius,
                            center = Offset(cx, cy)
                        )
                    }

                    // Crisp luminous center focal disc
                    val coreRadius = maxRadius * 0.24f * (0.65f + 0.35f * scale)
                    drawCircle(
                        color = accentPrimary.copy(alpha = 0.85f),
                        radius = coreRadius,
                        center = center
                    )
                }

                Text(
                    text = if (isRunning) "${phaseSecLeft}s" else "1:00",
                    style = MaterialTheme.typography.titleMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // Phase Guidance
            Text(
                text = phaseTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isRunning) accentPrimary else MaterialTheme.colorScheme.onSurface
            )

            // Start / Pause / Reset controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val primaryText = when {
                    isRunning -> "Pause"
                    totalRemainingSec in 1..59 -> "Resume"
                    totalRemainingSec == 0 -> "Restart"
                    else -> "Start"
                }
                ElectricButton(
                    text = primaryText,
                    icon = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    onClick = {
                        if (!isRunning && totalRemainingSec == 0) {
                            totalRemainingSec = 60
                        }
                        isRunning = !isRunning
                    },
                    primaryAccent = true,
                    animatedGlow = isRunning,
                    modifier = Modifier.weight(1f)
                )

                if (totalRemainingSec < 60 || isRunning) {
                    ElectricButton(
                        text = "Reset",
                        icon = Icons.Default.Refresh,
                        onClick = {
                            isRunning = false
                            totalRemainingSec = 60
                            phaseTitle = "Ready for a calm minute"
                        },
                        modifier = Modifier.weight(0.65f)
                    )
                }
            }
        }
    }
}
