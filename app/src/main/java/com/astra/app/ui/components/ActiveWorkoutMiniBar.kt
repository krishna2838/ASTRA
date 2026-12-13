package com.astra.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.delay

/**
 * Samsung One UI-inspired live workout pill (`60.dp`, CircleShape) displaying a pulsing
 * live indicator, continuously ticking tabular workout duration, current active exercise,
 * upward chevron keycap to expand, and red trash keycap to confirm discard.
 */
@Composable
fun ActiveWorkoutMiniBar(
    session: WorkoutSessionEntity,
    currentExerciseName: String,
    setsCount: Int,
    onExpand: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier,
    applyHorizontalMargin: Boolean = true
) {
    var nowMillis by remember(session.id) { mutableLongStateOf(System.currentTimeMillis()) }
    var showDiscardConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(session.id) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val elapsedSec = ((nowMillis - session.startedAt) / 1000L).coerceAtLeast(0L)
    val mins = elapsedSec / 60L
    val secs = elapsedSec % 60L
    val elapsedText = if (mins > 0L) {
        "${mins}m ${secs.toString().padStart(2, '0')}s"
    } else {
        "${secs}s"
    }

    val pulseTransition = rememberInfiniteTransition(label = "liveWorkoutDot")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveWorkoutDotAlpha"
    )

    val isDark = AstraTheme.colors.isDark
    val containerColor = when {
        AstraTheme.colors.hasCustomBackdrop -> AstraTheme.colors.dockContainer
        isDark -> MaterialTheme.colorScheme.surface
        else -> Color(0xFFFFFFFF)
    }
    val borderColor = AstraTheme.colors.cardBorder
    val borderBrush = AstraTheme.colors.cardBorderBrush?.takeIf { AstraTheme.colors.hasCustomBackdrop }
    val keycapFill = Brush.verticalGradient(listOf(AstraTheme.colors.keycapTop, AstraTheme.colors.keycapBottom))
    val keycapBorder = if (isDark) Color(0xFF3E3E47) else AstraTheme.colors.cardBorder
    val liveGreen = Color(0xFF22C55E)
    val discardRed = Color(0xFFEF4444)

    Surface(
        tonalElevation = 0.dp,
        shadowElevation = if (applyHorizontalMargin) 4.dp else 0.dp,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderBrush ?: androidx.compose.ui.graphics.SolidColor(borderColor)),
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyHorizontalMargin) Modifier.padding(horizontal = 16.dp) else Modifier)
            .height(58.dp)
            .clickable(onClick = onExpand)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left circular keycap (36.dp) with upward chevron ^
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(keycapFill)
                    .border(1.dp, keycapBorder, CircleShape)
                    .clickable(onClick = onExpand),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Expand workout",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Center live status: green dot + bold Workout + ticking tabular timer + active exercise
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(liveGreen.copy(alpha = dotAlpha))
                    )
                    Text(
                        text = "Workout",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                    Text(
                        text = elapsedText,
                        style = MaterialTheme.typography.titleSmall.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = liveGreen,
                        maxLines = 1
                    )
                    if (setsCount > 0) {
                        Text(
                            text = "· ${setsCount}s",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Spacer(Modifier.height(1.dp))
                Text(
                    text = currentExerciseName.ifBlank { session.title },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right circular keycap (36.dp) with subtle red trash discard trigger
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(discardRed.copy(alpha = if (isDark) 0.14f else 0.10f))
                    .border(1.dp, discardRed.copy(alpha = 0.35f), CircleShape)
                    .clickable { showDiscardConfirm = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Discard workout",
                    tint = discardRed,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (showDiscardConfirm) {
        ElectricDialog(
            onDismissRequest = { showDiscardConfirm = false },
            title = { Text("Discard active workout?") },
            text = {
                Text("This will remove \"${session.title}\" and any sets logged in this session.")
            },
            confirmButton = {
                ElectricButton(
                    text = "Discard",
                    onClick = {
                        showDiscardConfirm = false
                        onDiscard()
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text("Keep Going")
                }
            }
        )
    }
}
