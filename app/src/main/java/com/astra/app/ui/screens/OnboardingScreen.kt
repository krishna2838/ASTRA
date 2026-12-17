package com.astra.app.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import androidx.annotation.RawRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.astra.app.R
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.AstraWordmark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val CobaltStageTop = Color(0xFF004CC7)
private val CobaltStageBottom = Color(0xFF0047B3)
private val OctagonSurfaceBlack = Color(0xFF000000)
private val OctagonEdgeHighlight = Color(0xFFE8EEF8)
private val OctagonInnerGlowBlue = Color(0xFF3E8EF7)
private val OctagonEyebrowInk = Color(0xFF9DA3B2)
private val OctagonCopySecondary = Color(0xFFB8BDC8)
private val OctagonDotInactive = Color(0xFF34353E)

private const val VIDEO_CROSSFADE_MS = 600
private const val OCTAGON_TURN_MS = 700
private const val REGULAR_OCTAGON_CHAMFER_RATIO = 0.29289322f // 1 / (2 + sqrt(2))

private data class OnboardingVideoStep(
    @param:RawRes val videoResId: Int,
    val headlineLead: String,
    val headlineAccent: String,
    val singleLineHeadline: Boolean,
    val subtitle: String
)

private val onboardingSteps = listOf(
    OnboardingVideoStep(
        videoResId = R.raw.onboarding_a1,
        headlineLead = "WELCOME TO THE",
        headlineAccent = "ULTIMATE SHIFT",
        singleLineHeadline = false,
        subtitle = "Comfort won't build who you're meant to be"
    ),
    OnboardingVideoStep(
        videoResId = R.raw.onboarding_a2,
        headlineLead = "DO IT",
        headlineAccent = "ANYWAY",
        singleLineHeadline = true,
        subtitle = "Zero excuses, zero waiting — outwork yesterday"
    ),
    OnboardingVideoStep(
        videoResId = R.raw.onboarding_a3,
        headlineLead = "BECOME YOUR",
        headlineAccent = "BEST VERSION",
        singleLineHeadline = false,
        subtitle = "Every rep compounds — sync your progress everywhere"
    )
)

/**
 * True square regular octagon (W == H, chamfer = W * 0.29289322).
 * Rotating around TransformOrigin.Center by -90f per step (0 -> -90 -> -180)
 * brings an identical flat top edge and 45-degree angled bevel shoulders back into place.
 */
private fun createRegularOctagonShape(): Shape = GenericShape { size, _ ->
    val s = minOf(size.width, size.height)
    val c = s * REGULAR_OCTAGON_CHAMFER_RATIO
    moveTo(0f, c)
    lineTo(c, 0f)
    lineTo(s - c, 0f)
    lineTo(s, c)
    lineTo(s, s - c)
    lineTo(s - c, s)
    lineTo(c, s)
    lineTo(0f, s - c)
    close()
}

@Composable
fun OnboardingScreen(
    initialPage: Int = 0,
    isSigningIn: Boolean = false,
    authError: String? = null,
    onContinueWithGoogle: () -> Unit,
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val stepCount = onboardingSteps.size
    val initialClamped = initialPage.coerceIn(0, stepCount - 1)

    var currentStep by rememberSaveable { mutableIntStateOf(initialClamped) }
    var outgoingVideoStep by remember { mutableIntStateOf(-1) }
    var transitionDirection by remember { mutableIntStateOf(1) } // +1 forward, -1 backward
    var isTransitioning by remember { mutableStateOf(false) }
    var liveDragOffsetPx by remember { mutableFloatStateOf(0f) }

    // Rotate the half-octagon wheel by -90f on each forward step (0f -> -90f -> -180f)
    val octagonRotationZ = remember { Animatable(initialClamped * -90f) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isInspection = LocalInspectionMode.current
    val density = LocalDensity.current

    val latestStep by rememberUpdatedState(currentStep)
    val latestOutgoingVideoStep by rememberUpdatedState(outgoingVideoStep)
    val latestIsSigningIn by rememberUpdatedState(isSigningIn)
    val latestIsTransitioning by rememberUpdatedState(isTransitioning)

    val firstFrameRendered = remember {
        mutableStateListOf<Boolean>().apply {
            repeat(stepCount) { add(false) }
        }
    }
    var isResumed by remember { mutableStateOf(true) }

    // Start preparing R.raw.onboarding_a1 immediately with exclusive decoder priority (zero blue flash)
    val players = remember(context, isInspection) {
        if (isInspection) {
            emptyList()
        } else {
            onboardingSteps.mapIndexed { index, step ->
                createMutedLoopingPlayer(
                    context = context,
                    rawResId = step.videoResId,
                    autoPlay = index == initialClamped
                ).also { player ->
                    player.addListener(object : Player.Listener {
                        override fun onRenderedFirstFrame() {
                            if (index in firstFrameRendered.indices) {
                                firstFrameRendered[index] = true
                            }
                            if (index != latestStep && index != latestOutgoingVideoStep) {
                                player.playWhenReady = false
                                player.pause()
                            }
                        }
                    })
                }
            }
        }
    }

    // Pre-buffer steps 2 & 3 once primary video has rendered its first frame
    LaunchedEffect(players, firstFrameRendered[initialClamped]) {
        if (players.isNotEmpty() && firstFrameRendered[initialClamped]) {
            players.forEachIndexed { index, player ->
                if (index != currentStep && !firstFrameRendered[index]) {
                    player.playWhenReady = true
                    player.play()
                }
            }
        }
    }

    LaunchedEffect(players, currentStep, outgoingVideoStep, isResumed) {
        players.forEachIndexed { index, player ->
            val prewarmAfterPrimary = index != currentStep &&
                firstFrameRendered[initialClamped] &&
                !firstFrameRendered[index]
            val shouldPlay = isResumed && (index == currentStep || index == outgoingVideoStep || prewarmAfterPrimary)
            player.volume = 0f
            player.playWhenReady = shouldPlay
            if (shouldPlay && !player.isPlaying) {
                player.play()
            } else if (!shouldPlay && player.isPlaying) {
                player.pause()
            }
        }
    }

    LaunchedEffect(currentStep) {
        if (outgoingVideoStep >= 0 && outgoingVideoStep != currentStep) {
            delay(VIDEO_CROSSFADE_MS + 60L)
            outgoingVideoStep = -1
        }
    }

    DisposableEffect(lifecycleOwner, players) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isResumed = false
                    players.forEach { player ->
                        player.playWhenReady = false
                        player.pause()
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    isResumed = true
                    players.forEachIndexed { index, player ->
                        val active = index == latestStep
                        player.playWhenReady = active
                        if (active) {
                            player.play()
                        } else {
                            player.pause()
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            players.forEach { player ->
                runCatching { player.release() }
            }
        }
    }

    val cobaltBrush = remember {
        Brush.verticalGradient(
            colors = listOf(CobaltStageTop, CobaltStageBottom)
        )
    }
    val swipeThresholdPx = with(density) { 48.dp.toPx() }
    val settledDragOffsetPx by animateFloatAsState(
        targetValue = liveDragOffsetPx,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 300f),
        label = "onboardingLiveDragSpring"
    )
    val navBarBottomDp = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(cobaltBrush)
    ) {
        val stageWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageWidthDp = maxWidth

        // Smoothly size the visible upper half of the octagon to match each step's exact copy height
        val targetUpperHalfDp = when (currentStep) {
            1 -> maxOf(stageWidthDp * 0.56f, 224.dp + navBarBottomDp)
            2 -> maxOf(
                stageWidthDp * 0.62f,
                (if (authError.isNullOrBlank()) 282.dp else 324.dp) + navBarBottomDp
            )
            else -> maxOf(stageWidthDp * 0.58f, 238.dp + navBarBottomDp)
        }
        val visibleUpperHalfDp by animateDpAsState(
            targetValue = targetUpperHalfDp,
            animationSpec = tween(durationMillis = OCTAGON_TURN_MS, easing = FastOutSlowInEasing),
            label = "octagonHalfHeight"
        )
        val octagonSideDp = visibleUpperHalfDp * 2f
        val halfSidePx = with(density) { visibleUpperHalfDp.toPx() }

        val navigateToStep: (Int) -> Unit = { rawTarget ->
            val target = rawTarget.coerceIn(0, stepCount - 1)
            if (target != latestStep && !latestIsTransitioning && !latestIsSigningIn) {
                val startStep = latestStep
                val dir = if (target > startStep) 1 else -1
                transitionDirection = dir
                outgoingVideoStep = startStep
                currentStep = target

                players.getOrNull(target)?.let { incoming ->
                    incoming.seekTo(0L)
                    incoming.volume = 0f
                    incoming.playWhenReady = true
                    incoming.play()
                }

                isTransitioning = true
                scope.launch {
                    try {
                        octagonRotationZ.animateTo(
                            targetValue = target * -90f,
                            animationSpec = tween(
                                durationMillis = OCTAGON_TURN_MS,
                                easing = FastOutSlowInEasing
                            )
                        )
                    } finally {
                        isTransitioning = false
                    }
                }
            }
        }

        // Sync initialPage if caller jumps to final page after sign-out
        LaunchedEffect(initialPage) {
            val target = initialPage.coerceIn(0, stepCount - 1)
            if (target != currentStep && !isTransitioning) {
                outgoingVideoStep = -1
                currentStep = target
                octagonRotationZ.snapTo(target * -90f)
            }
        }

        val gestureModifier = Modifier.pointerInput(stepCount) {
            detectHorizontalDragGestures(
                onDragStart = {
                    liveDragOffsetPx = 0f
                },
                onHorizontalDrag = { change, dragAmount ->
                    if (!latestIsSigningIn && !latestIsTransitioning) {
                        change.consume()
                        val nextDrag = liveDragOffsetPx + dragAmount
                        liveDragOffsetPx = when {
                            nextDrag < 0f && latestStep >= stepCount - 1 -> nextDrag * 0.16f
                            nextDrag > 0f && latestStep <= 0 -> nextDrag * 0.16f
                            else -> nextDrag
                        }
                    }
                },
                onDragEnd = {
                    val dx = liveDragOffsetPx
                    liveDragOffsetPx = 0f
                    if (!latestIsSigningIn && !latestIsTransitioning) {
                        when {
                            dx <= -swipeThresholdPx && latestStep < stepCount - 1 -> {
                                navigateToStep(latestStep + 1)
                            }
                            dx >= swipeThresholdPx && latestStep > 0 -> {
                                navigateToStep(latestStep - 1)
                            }
                        }
                    }
                },
                onDragCancel = {
                    liveDragOffsetPx = 0f
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(gestureModifier)
        ) {
            // 1. Blue Video Stage: immediate Step 0 rendering & 600ms smooth crossfades across all 3 videos
            val activeDisplayStep = when {
                firstFrameRendered[currentStep] -> currentStep
                outgoingVideoStep in 0 until stepCount && firstFrameRendered[outgoingVideoStep] -> outgoingVideoStep
                else -> currentStep
            }

            Box(modifier = Modifier.fillMaxSize()) {
                onboardingSteps.forEachIndexed { index, _ ->
                    val isActive = index == activeDisplayStep
                    val isOutgoing = index == outgoingVideoStep
                    val zOrder = when {
                        isActive -> 3f
                        isOutgoing -> 2f
                        else -> 0f
                    }

                    val layerAlpha by animateFloatAsState(
                        targetValue = if (isActive) 1f else 0f,
                        animationSpec = tween(
                            durationMillis = VIDEO_CROSSFADE_MS,
                            easing = FastOutSlowInEasing
                        ),
                        label = "videoCrossfadeAlpha_$index"
                    )
                    val layerScale by animateFloatAsState(
                        targetValue = when {
                            isActive -> 1f
                            index < activeDisplayStep -> 0.97f
                            else -> 1.05f
                        },
                        animationSpec = tween(
                            durationMillis = VIDEO_CROSSFADE_MS,
                            easing = FastOutSlowInEasing
                        ),
                        label = "videoCrossfadeScale_$index"
                    )
                    val layerDriftX by animateFloatAsState(
                        targetValue = when {
                            isActive -> 0f
                            index < activeDisplayStep -> -stageWidthPx * 0.05f * transitionDirection
                            else -> stageWidthPx * 0.05f * transitionDirection
                        },
                        animationSpec = tween(
                            durationMillis = VIDEO_CROSSFADE_MS,
                            easing = FastOutSlowInEasing
                        ),
                        label = "videoCrossfadeDrift_$index"
                    )

                    val effectiveAlpha = if (index == initialClamped && outgoingVideoStep < 0 && isActive) {
                        1f
                    } else if (!firstFrameRendered[index] && index != activeDisplayStep) {
                        0.005f
                    } else {
                        layerAlpha
                    }

                    val player = players.getOrNull(index)
                    if (player != null) {
                        OnboardingTextureVideoLayer(
                            player = player,
                            modifier = Modifier
                                .fillMaxSize()
                                .zIndex(zOrder)
                                .graphicsLayer {
                                    alpha = effectiveAlpha
                                    scaleX = layerScale
                                    scaleY = layerScale
                                    translationX = layerDriftX + if (isActive) settledDragOffsetPx * 0.05f else 0f
                                }
                        )
                    }
                }

                // Subtle cobalt atmospheric scrim keeping the white brand lockup sharp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(4f)
                        .background(
                            Brush.verticalGradient(
                                0.0f to CobaltStageTop.copy(alpha = 0.42f),
                                0.30f to CobaltStageBottom.copy(alpha = 0.12f),
                                0.72f to CobaltStageBottom.copy(alpha = 0.22f),
                                1.0f to CobaltStageBottom.copy(alpha = 0.48f)
                            )
                        )
                )
            }

            // 2. Centered Transparent Official Brand Lockup in Upper Blue Stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AstraLogoMark(
                    size = 44.dp,
                    tint = Color.White,
                    contentDescription = "ASTRA"
                )
                AstraWordmark(
                    modifier = Modifier.width(148.dp),
                    tint = Color.White,
                    contentScale = ContentScale.Fit,
                    contentDescription = "ASTRA"
                )
            }

            // 3. Lower Rotating Half-Octagon Wheel (Pivot at bottom-center edge, -90f per step: 0 -> -90 -> -180)
            val dragTilt = if (!isTransitioning) {
                ((settledDragOffsetPx / stageWidthPx).coerceIn(-0.35f, 0.35f)) * 18f
            } else {
                0f
            }
            val octagonShape = remember { createRegularOctagonShape() }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset { IntOffset(0, halfSidePx.roundToInt()) }
                    .requiredSize(octagonSideDp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin.Center
                        rotationZ = octagonRotationZ.value + dragTilt
                    }
                    .clip(octagonShape)
                    .background(OctagonSurfaceBlack)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val s = minOf(size.width, size.height)
                    val c = s * REGULAR_OCTAGON_CHAMFER_RATIO

                    // Subtle blue ambient glow along the outer ring of the octagon wheel
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                OctagonInnerGlowBlue.copy(alpha = 0.10f)
                            ),
                            center = center,
                            radius = s * 0.5f
                        )
                    )

                    val strokePx = 1.5.dp.toPx()
                    val inset = strokePx * 0.5f
                    val perimeterPath = Path().apply {
                        moveTo(inset, c)
                        lineTo(c, inset)
                        lineTo(s - c, inset)
                        lineTo(s - inset, c)
                        lineTo(s - inset, s - c)
                        lineTo(s - c, s - inset)
                        lineTo(c, s - inset)
                        lineTo(inset, s - c)
                        close()
                    }
                    drawPath(
                        path = perimeterPath,
                        color = OctagonEdgeHighlight.copy(alpha = 0.90f),
                        style = Stroke(
                            width = strokePx,
                            cap = StrokeCap.Butt,
                            join = StrokeJoin.Miter
                        )
                    )
                }
            }

            // 4. Upright Step Content & Controls Safely Inside the Visible Upper Half of the Octagon
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(visibleUpperHalfDp)
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val dir = if (targetState >= initialState) 1 else -1
                        val enterSpec = tween<Float>(
                            durationMillis = 360,
                            delayMillis = 220,
                            easing = FastOutSlowInEasing
                        )
                        val enterSlideSpec = tween<IntOffset>(
                            durationMillis = 400,
                            delayMillis = 200,
                            easing = FastOutSlowInEasing
                        )
                        val exitSpec = tween<Float>(
                            durationMillis = 240,
                            easing = FastOutSlowInEasing
                        )
                        val exitSlideSpec = tween<IntOffset>(
                            durationMillis = 260,
                            easing = FastOutSlowInEasing
                        )

                        val enter = fadeIn(animationSpec = enterSpec) +
                            slideInHorizontally(animationSpec = enterSlideSpec) { width ->
                                (dir * width * 0.14f).roundToInt()
                            } +
                            scaleIn(initialScale = 0.96f, animationSpec = enterSpec)

                        val exit = fadeOut(animationSpec = exitSpec) +
                            slideOutHorizontally(animationSpec = exitSlideSpec) { width ->
                                (-dir * width * 0.14f).roundToInt()
                            } +
                            scaleOut(targetScale = 0.96f, animationSpec = exitSpec)

                        (enter togetherWith exit).using(SizeTransform(clip = false))
                    },
                    label = "onboardingUprightContentReveal"
                ) { stepIndex ->
                    val step = onboardingSteps[stepIndex.coerceIn(0, stepCount - 1)]
                    val isFinalStep = stepIndex == stepCount - 1

                    OnboardingStepContent(
                        stepIndex = stepIndex,
                        stepCount = stepCount,
                        headlineLead = step.headlineLead,
                        headlineAccent = step.headlineAccent,
                        singleLineHeadline = step.singleLineHeadline,
                        subtitle = step.subtitle,
                        isFinalStep = isFinalStep,
                        isSigningIn = isSigningIn,
                        isTransitioning = isTransitioning,
                        authError = authError,
                        onNext = { navigateToStep(currentStep + 1) },
                        onContinueWithGoogle = onContinueWithGoogle,
                        onContinueAsGuest = onContinueAsGuest
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingStepContent(
    stepIndex: Int,
    stepCount: Int,
    headlineLead: String,
    headlineAccent: String,
    singleLineHeadline: Boolean,
    subtitle: String,
    isFinalStep: Boolean,
    isSigningIn: Boolean,
    isTransitioning: Boolean,
    authError: String?,
    onNext: () -> Unit,
    onContinueWithGoogle: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(stepCount) { idx ->
                val active = idx == stepIndex
                val pillWidth by animateDpAsState(
                    targetValue = if (active) 24.dp else 6.dp,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "onboardingStepDot_$idx"
                )
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(pillWidth)
                        .clip(CircleShape)
                        .background(if (active) Color.White else OctagonDotInactive)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (singleLineHeadline) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = headlineLead,
                    color = OctagonCopySecondary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline()
                )
                Text(
                    text = headlineAccent,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.6).sp,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline()
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = headlineLead,
                    color = OctagonEyebrowInk,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.2.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = headlineAccent,
                    color = Color.White,
                    fontSize = 33.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.4).sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            text = subtitle,
            color = OctagonCopySecondary,
            fontSize = 13.5.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center,
            maxLines = 2,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(Modifier.height(20.dp))

        if (!isFinalStep) {
            Button(
                onClick = onNext,
                enabled = !isTransitioning,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                    disabledContainerColor = Color.White,
                    disabledContentColor = Color.Black
                ),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "NEXT",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = Color.Black
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!authError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF2B1215),
                        border = BorderStroke(1.dp, Color(0xFF7F1D1D)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = authError,
                            color = Color(0xFFFCA5A5),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                Button(
                    onClick = onContinueWithGoogle,
                    enabled = !isSigningIn && !isTransitioning,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black,
                        disabledContainerColor = Color.White.copy(alpha = 0.85f),
                        disabledContentColor = Color.Black
                    ),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Signing in...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    } else {
                        GoogleMarkBadge()
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Continue with Google",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }

                TextButton(
                    onClick = onContinueAsGuest,
                    enabled = !isSigningIn && !isTransitioning,
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = "Continue as Guest",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = OctagonCopySecondary
                    )
                }
            }
        }
    }
}

@SuppressLint("InflateParams")
@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun OnboardingTextureVideoLayer(
    player: ExoPlayer,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { ctx ->
            val inflated = LayoutInflater.from(ctx)
                .inflate(R.layout.view_onboarding_player, null, false) as PlayerView
            inflated.apply {
                keepScreenOn = false
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                setKeepContentOnPlayerReset(true)
                this.player = player
            }
        },
        update = { playerView ->
            playerView.keepScreenOn = false
            if (playerView.player !== player) {
                playerView.player = player
            }
        },
        onRelease = { playerView ->
            playerView.player = null
        },
        modifier = modifier
    )
}

private fun createMutedLoopingPlayer(
    context: Context,
    @RawRes rawResId: Int,
    autoPlay: Boolean
): ExoPlayer {
    val appContext = context.applicationContext
    val videoUri = Uri.parse("android.resource://${appContext.packageName}/$rawResId")
    return ExoPlayer.Builder(appContext).build().apply {
        repeatMode = Player.REPEAT_MODE_ONE
        volume = 0f
        playWhenReady = autoPlay
        setMediaItem(MediaItem.fromUri(videoUri))
        prepare()
    }
}

@Composable
private fun GoogleMarkBadge() {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color(0xFFF3F4F6)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "G",
            color = Color(0xFF1D4ED8),
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
