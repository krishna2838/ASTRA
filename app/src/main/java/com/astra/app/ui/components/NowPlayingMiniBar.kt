package com.astra.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.astra.app.media.NowPlayingState
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.electricWell
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Persistent UI8 Electric "Now Playing" mini-player card docked 8.dp above ElectricFloatingDock
 * across all tabs whenever AstraMediaListenerService detects an active or paused session.
 */
@Composable
fun NowPlayingMiniBar(
    nowPlaying: NowPlayingState,
    onTogglePlayPause: () -> Unit,
    onPlay: (() -> Unit)? = null,
    onPause: (() -> Unit)? = null,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onGrantAccess: () -> Unit = {},
    onOpenMusicSheet: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    applyHorizontalMargin: Boolean = true
) {
    if (!nowPlaying.hasPermission || !nowPlaying.hasActiveSession) return

    var displayPosMs by remember(nowPlaying.title, nowPlaying.positionMs, nowPlaying.isPlaying) {
        mutableLongStateOf(nowPlaying.positionMs)
    }
    LaunchedEffect(nowPlaying.title, nowPlaying.isPlaying, nowPlaying.positionMs, nowPlaying.durationMs) {
        displayPosMs = nowPlaying.positionMs
        while (nowPlaying.isPlaying && nowPlaying.durationMs > 0L && displayPosMs < nowPlaying.durationMs) {
            delay(1_000L)
            displayPosMs = (displayPosMs + 1_000L).coerceAtMost(nowPlaying.durationMs)
        }
    }

    val progressFraction = when {
        nowPlaying.durationMs > 0L -> (displayPosMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0f, 1f)
        else -> nowPlaying.progressFraction
    }
    val containerColor = when {
        AstraTheme.colors.hasCustomBackdrop -> AstraTheme.colors.dockContainer
        AstraTheme.colors.isDark -> MaterialTheme.colorScheme.surface
        else -> Color(0xFFFFFFFF)
    }
    val borderColor = AstraTheme.colors.cardBorder
    val borderBrush = AstraTheme.colors.cardBorderBrush?.takeIf { AstraTheme.colors.hasCustomBackdrop }
    val glowBlue = AstraTheme.colors.accentPrimary
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dismissThresholdPx = with(density) { 80.dp.toPx() }
    val dragOffsetX = remember { Animatable(0f) }

    LaunchedEffect(nowPlaying.title, nowPlaying.artist, nowPlaying.packageName) {
        dragOffsetX.snapTo(0f)
    }

    val dragProgress = (abs(dragOffsetX.value) / (dismissThresholdPx * 1.4f)).coerceIn(0f, 1f)

    Surface(
        tonalElevation = 0.dp,
        shadowElevation = if (applyHorizontalMargin) 4.dp else 0.dp,
        shape = CircleShape,
        color = containerColor,
        border = if (borderBrush != null) BorderStroke(1.dp, borderBrush) else BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyHorizontalMargin) Modifier.padding(horizontal = 16.dp) else Modifier)
            .height(58.dp)
            .then(
                if (onDismiss != null) {
                    Modifier.pointerInput(nowPlaying.title, nowPlaying.artist) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    val dx = dragOffsetX.value
                                    if (abs(dx) >= dismissThresholdPx) {
                                        val exitX = if (dx >= 0f) dismissThresholdPx * 2.4f else -dismissThresholdPx * 2.4f
                                        dragOffsetX.animateTo(
                                            targetValue = exitX,
                                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                        )
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDismiss()
                                    } else {
                                        dragOffsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                        )
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch {
                                    dragOffsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                    )
                                }
                            }
                        ) { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                dragOffsetX.snapTo(dragOffsetX.value + dragAmount)
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
            .graphicsLayer {
                translationX = dragOffsetX.value
                alpha = 1f - (dragProgress * 0.75f)
            }
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(58.dp).clip(CircleShape)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onOpenMusicSheet != null) Modifier.clickable(onClick = onOpenMusicSheet)
                            else Modifier
                        )
                ) {
                    if (nowPlaying.albumArt != null) {
                        Image(
                            bitmap = nowPlaying.albumArt.asImageBitmap(),
                            contentDescription = "Album art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                    } else if (!nowPlaying.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = nowPlaying.artworkUrl,
                            contentDescription = "Album art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .electricWell(cornerRadius = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = "Now playing",
                                tint = glowBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    val subtitle = buildString {
                        if (nowPlaying.artist.isNotBlank()) append(nowPlaying.artist)
                        if (nowPlaying.providerLabel.isNotBlank() &&
                            !nowPlaying.artist.equals(nowPlaying.providerLabel, ignoreCase = true)
                        ) {
                            if (isNotEmpty()) append(" · ")
                            append(nowPlaying.providerLabel)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nowPlaying.title.ifBlank { "Active playback" },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.basicMarquee()
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (nowPlaying.canSkipPrevious) {
                        ElectricIconButton(
                            icon = Icons.Default.SkipPrevious,
                            contentDescription = "Previous track",
                            onClick = onPrevious,
                            sizeDp = 32.dp
                        )
                    }
                    if (nowPlaying.canPlayPause) {
                        ElectricIconButton(
                            icon = if (nowPlaying.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play",
                            onClick = {
                                if (nowPlaying.isPlaying) {
                                    (onPause ?: onTogglePlayPause)()
                                } else {
                                    (onPlay ?: onTogglePlayPause)()
                                }
                            },
                            active = nowPlaying.isPlaying,
                            sizeDp = 36.dp
                        )
                    }
                    if (nowPlaying.canSkipNext) {
                        ElectricIconButton(
                            icon = Icons.Default.SkipNext,
                            contentDescription = "Next track",
                            onClick = onNext,
                            sizeDp = 32.dp
                        )
                    }
                    if (onDismiss != null) {
                        ElectricIconButton(
                            icon = Icons.Rounded.Close,
                            contentDescription = "Close music bar",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                            sizeDp = 32.dp
                        )
                    }
                }
            }

            // Glowing #3E8EF7 playback progress track along bottom edge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(AstraTheme.colors.recessedTrack.copy(alpha = 0.7f))
            ) {
                if (progressFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progressFraction)
                            .height(2.5.dp)
                            .background(AstraTheme.colors.accentPrimary)
                            .electricGlow(
                                enabled = nowPlaying.isPlaying,
                                color = AstraTheme.colors.accentPrimary,
                                glowColor = AstraTheme.colors.accentSecondary,
                                cornerRadius = 2.dp,
                                blurRadius = 6.dp,
                                animated = false
                            )
                    )
                }
            }
        }
    }
}
