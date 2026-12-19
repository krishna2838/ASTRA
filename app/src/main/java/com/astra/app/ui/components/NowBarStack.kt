package com.astra.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.media.NowPlayingState
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class NowBarCardKind {
    WORKOUT,
    MUSIC
}

/**
 * Samsung One UI-style overlapping 2-card deck "Now Bar" placed 8.dp above ElectricFloatingDock.
 *
 * When both Workout and Music are active, renders inside a `68.dp` container:
 * - Front Card (`zIndex = 2f`): `58.dp` height, `CircleShape`, `scale = 1.0f`, `offsetY = 0.dp`, `alpha = 1.0f`
 * - Back Card (`zIndex = 1f`): `58.dp` height, `CircleShape`, `scaleX = 0.94f`, `offsetY = 8.dp`, `alpha = 0.85f`
 *
 * Swiping vertically (`dragY < -24.dp` or `dragY > 24.dp`) slides the front card and promotes
 * the peeking back card smoothly to the front with a `TextHandleMove` haptic tick.
 * When only one card is active, renders a single `58.dp` pill with zero peek offset.
 */
@Composable
fun NowBarStack(
    activeSession: WorkoutSessionEntity?,
    currentExerciseName: String,
    setsCount: Int,
    onExpandWorkout: () -> Unit,
    onDiscardWorkout: () -> Unit,
    nowPlaying: NowPlayingState,
    showMusicBar: Boolean,
    onTogglePlayPause: () -> Unit,
    onPlay: (() -> Unit)? = null,
    onPause: (() -> Unit)? = null,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onGrantMusicAccess: () -> Unit = {},
    onOpenMusicSheet: () -> Unit,
    onDismissMusic: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cards = remember(activeSession?.id, showMusicBar, nowPlaying.hasPermission, nowPlaying.hasActiveSession) {
        buildList {
            if (activeSession != null) add(NowBarCardKind.WORKOUT)
            if (showMusicBar && nowPlaying.hasPermission && nowPlaying.hasActiveSession) {
                add(NowBarCardKind.MUSIC)
            }
        }
    }
    if (cards.isEmpty()) return

    var frontIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(cards.size) {
        if (frontIndex >= cards.size) frontIndex = 0
    }

    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val thresholdPx = with(density) { 24.dp.toPx() }
    val maxDragPx = with(density) { 52.dp.toPx() }
    val dragOffsetPx = remember { Animatable(0f) }

    val hasDeck = cards.size == 2
    val dragProgress = (abs(dragOffsetPx.value) / with(density) { 48.dp.toPx() }).coerceIn(0f, 1f)

    fun swapDeckCards() {
        if (!hasDeck) return
        frontIndex = (frontIndex + 1) % cards.size
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    if (!hasDeck) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(58.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            RenderNowBarCard(
                kind = cards.first(),
                activeSession = activeSession,
                currentExerciseName = currentExerciseName,
                setsCount = setsCount,
                onExpandWorkout = onExpandWorkout,
                onDiscardWorkout = onDiscardWorkout,
                nowPlaying = nowPlaying,
                onTogglePlayPause = onTogglePlayPause,
                onPlay = onPlay,
                onPause = onPause,
                onNextTrack = onNextTrack,
                onPreviousTrack = onPreviousTrack,
                onGrantMusicAccess = onGrantMusicAccess,
                onOpenMusicSheet = onOpenMusicSheet,
                onDismissMusic = onDismissMusic,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(elevation = 6.dp, shape = CircleShape, clip = false)
            )
        }
        return
    }

    val frontKind = cards[frontIndex.coerceIn(0, cards.lastIndex)]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(68.dp)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction("Switch Now Bar card") {
                        swapDeckCards()
                        true
                    }
                )
            }
            .pointerInput(cards.size) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        scope.launch {
                            val currentDrag = dragOffsetPx.value
                            if (abs(currentDrag) >= thresholdPx) {
                                val exitTarget = if (currentDrag < 0f) -maxDragPx else maxDragPx
                                dragOffsetPx.animateTo(
                                    targetValue = exitTarget,
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                )
                                dragOffsetPx.snapTo(0f)
                                swapDeckCards()
                            } else {
                                dragOffsetPx.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        scope.launch {
                            dragOffsetPx.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                            )
                        }
                    },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            val clamped = (dragOffsetPx.value + dragAmount).coerceIn(-maxDragPx, maxDragPx)
                            dragOffsetPx.snapTo(clamped)
                        }
                    }
                )
            },
        contentAlignment = Alignment.TopCenter
    ) {
        // Render in fixed slot wrappers keyed by card kind so swapping frontIndex smoothly
        // transitions scale, offsetY, alpha, and zIndex between the two overlapping pills.
        cards.forEach { cardKind ->
            val isFront = cardKind == frontKind
            val targetOffsetY = if (isFront) 0.dp else 8.dp
            val targetScaleX = if (isFront) 1.0f else 0.94f
            val targetAlpha = if (isFront) 1.0f else 0.85f

            val animatedOffsetY by animateDpAsState(
                targetValue = if (isFront) targetOffsetY else (targetOffsetY - (8.dp * dragProgress)),
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "nowBarOffsetY_${cardKind.name}"
            )
            val animatedScaleX by animateFloatAsState(
                targetValue = if (isFront) {
                    1.0f - (0.04f * dragProgress)
                } else {
                    targetScaleX + (0.06f * dragProgress)
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "nowBarScaleX_${cardKind.name}"
            )
            val animatedAlpha by animateFloatAsState(
                targetValue = if (isFront) {
                    1.0f - (0.15f * dragProgress)
                } else {
                    targetAlpha + (0.15f * dragProgress)
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "nowBarAlpha_${cardKind.name}"
            )

            val interactiveOffsetPx = if (isFront) dragOffsetPx.value else 0f

            RenderNowBarCard(
                kind = cardKind,
                activeSession = activeSession,
                currentExerciseName = currentExerciseName,
                setsCount = setsCount,
                onExpandWorkout = if (isFront) onExpandWorkout else ({ swapDeckCards() }),
                onDiscardWorkout = if (isFront) onDiscardWorkout else ({}),
                nowPlaying = nowPlaying,
                onTogglePlayPause = if (isFront) onTogglePlayPause else ({ swapDeckCards() }),
                onPlay = if (isFront) onPlay else null,
                onPause = if (isFront) onPause else null,
                onNextTrack = if (isFront) onNextTrack else ({}),
                onPreviousTrack = if (isFront) onPreviousTrack else ({}),
                onGrantMusicAccess = if (isFront) onGrantMusicAccess else ({ swapDeckCards() }),
                onOpenMusicSheet = if (isFront) onOpenMusicSheet else ({ swapDeckCards() }),
                onDismissMusic = if (isFront) onDismissMusic else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .zIndex(if (isFront) 2f else 1f)
                    .semantics { stateDescription = if (isFront) "Front" else "Back" }
                    .offset {
                        IntOffset(
                            x = 0,
                            y = (animatedOffsetY.toPx() + interactiveOffsetPx).roundToInt()
                        )
                    }
                    .graphicsLayer {
                        scaleX = animatedScaleX
                        alpha = animatedAlpha
                    }
                    .shadow(
                        elevation = if (isFront) 8.dp else 2.dp,
                        shape = CircleShape,
                        clip = false
                    )
            )
        }
    }
}

@Composable
private fun RenderNowBarCard(
    kind: NowBarCardKind,
    activeSession: WorkoutSessionEntity?,
    currentExerciseName: String,
    setsCount: Int,
    onExpandWorkout: () -> Unit,
    onDiscardWorkout: () -> Unit,
    nowPlaying: NowPlayingState,
    onTogglePlayPause: () -> Unit,
    onPlay: (() -> Unit)? = null,
    onPause: (() -> Unit)? = null,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit,
    onGrantMusicAccess: () -> Unit,
    onOpenMusicSheet: () -> Unit,
    onDismissMusic: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    when (kind) {
        NowBarCardKind.WORKOUT -> {
            if (activeSession != null) {
                ActiveWorkoutMiniBar(
                    session = activeSession,
                    currentExerciseName = currentExerciseName,
                    setsCount = setsCount,
                    onExpand = onExpandWorkout,
                    onDiscard = onDiscardWorkout,
                    applyHorizontalMargin = false,
                    modifier = modifier
                )
            }
        }
        NowBarCardKind.MUSIC -> {
            NowPlayingMiniBar(
                nowPlaying = nowPlaying,
                onTogglePlayPause = onTogglePlayPause,
                onPlay = onPlay,
                onPause = onPause,
                onNext = onNextTrack,
                onPrevious = onPreviousTrack,
                onGrantAccess = onGrantMusicAccess,
                onOpenMusicSheet = onOpenMusicSheet,
                onDismiss = onDismissMusic,
                applyHorizontalMargin = false,
                modifier = modifier
            )
        }
    }
}
