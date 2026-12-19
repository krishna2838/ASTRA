package com.astra.app.ui.electric

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Animated sliding pill selector with dark recessed track (#111114), elevated thumb (#222228 with
 * subtle top highlight border), spring animation, and tick sound/haptic feedback on tab change.
 */
@Composable
fun <T> ElectricSegmentedControl(
    options: List<T>,
    selectedOption: T,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    playFeedbackOnSelect: Boolean = true
) {
    if (options.isEmpty()) return
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val selectedIndex = options.indexOf(selectedOption).coerceAtLeast(0)
    val isDark = AstraTheme.colors.isDark
    val trackColor = AstraTheme.colors.recessedTrack
    val trackBorder = AstraTheme.colors.recessedBorder
    val thumbColor = if (isDark) Color(0xFF242429) else AstraTheme.colors.keycapTop
    val thumbBorder = if (isDark) AstraTheme.colors.keycapSpecular else AstraTheme.colors.cardBorder
    val topHighlightColor = if (isDark) AstraTheme.colors.keycapSpecular.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.9f)
    val activeTextColor = if (isDark) AstraTheme.colors.accentSecondary else AstraTheme.colors.accentPrimary
    val inactiveTextColor = AstraTheme.colors.navInactive

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .electricLightningBurst(
                triggerKey = selectedOption as Any,
                enabled = enabled,
                cornerRadius = 12.dp,
                sparkCount = 12
            )
            .clip(RoundedCornerShape(12.dp))
            .background(trackColor)
            .border(1.dp, trackBorder, RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val targetOffset = segmentWidth * selectedIndex
        val animatedOffset by animateDpAsState(
            targetValue = targetOffset,
            animationSpec = if (config.effectivePhysicsEnabled) {
                spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            } else {
                snap()
            },
            label = "electricSegmentThumb"
        )

        Surface(
            modifier = Modifier
                .offset(x = animatedOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .drawBehind {
                    drawLine(
                        color = topHighlightColor,
                        start = Offset(6.dp.toPx(), 1.dp.toPx()),
                        end = Offset(size.width - 6.dp.toPx(), 1.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                },
            shape = RoundedCornerShape(9.dp),
            color = thumbColor,
            border = BorderStroke(1.dp, thumbBorder)
        ) {}

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { idx, option ->
                val isSelected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            enabled = enabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (option != selectedOption) {
                                if (playFeedbackOnSelect) {
                                    haptics.tick(view)
                                }
                                onSelect(option)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = optionLabel(option),
                        style = if (options.size >= 4) {
                            MaterialTheme.typography.labelMedium
                        } else {
                            MaterialTheme.typography.labelLarge
                        },
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            !enabled -> inactiveTextColor.copy(alpha = 0.5f)
                            isSelected -> activeTextColor
                            else -> inactiveTextColor
                        },
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Tactile `- [value] +` stepper with continuous press-and-hold acceleration,
 * spark micro-burst on increment, and mechanical tick per step.
 */
@Composable
fun ElectricStepper(
    valueLabel: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    decrementDescription: String = "Decrease",
    incrementDescription: String = "Increase",
    buttonSize: Dp = 36.dp
) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val currentOnDecrement by rememberUpdatedState(onDecrement)
    val currentOnIncrement by rememberUpdatedState(onIncrement)
    val currentCanDecrement by rememberUpdatedState(canDecrement)
    val currentCanIncrement by rememberUpdatedState(canIncrement)
    var incrementBurstCount by remember { mutableIntStateOf(0) }

    val trackBg = if (AstraTheme.colors.isDark) Color(0xFF111114) else MaterialTheme.colorScheme.surfaceVariant
    val btnBg = if (AstraTheme.colors.isDark) Color(0xFF1E1E24) else MaterialTheme.colorScheme.surface
    val borderCol = AstraTheme.colors.cardBorder

    Surface(
        modifier = modifier
            .height(buttonSize + 8.dp)
            .electricLightningBurst(
                triggerKey = incrementBurstCount,
                enabled = canIncrement || canDecrement,
                cornerRadius = 12.dp,
                sparkCount = 10
            ),
        shape = RoundedCornerShape(12.dp),
        color = trackBg,
        border = BorderStroke(1.dp, borderCol)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StepperRepeatButton(
                icon = Icons.Default.Remove,
                contentDescription = decrementDescription,
                enabled = canDecrement,
                size = buttonSize,
                containerColor = btnBg,
                borderColor = borderCol,
                physicsEnabled = config.effectivePhysicsEnabled,
                onStep = {
                    if (currentCanDecrement) {
                        incrementBurstCount += 1
                        haptics.tick(view)
                        currentOnDecrement()
                    }
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StepperRepeatButton(
                icon = Icons.Default.Add,
                contentDescription = incrementDescription,
                enabled = canIncrement,
                size = buttonSize,
                containerColor = btnBg,
                borderColor = borderCol,
                physicsEnabled = config.effectivePhysicsEnabled,
                modifier = Modifier.electricSparkBurst(
                    burstKey = incrementBurstCount,
                    primaryColor = MaterialTheme.colorScheme.primary,
                    secondaryColor = AstraTheme.colors.prAccent,
                    sparkCount = 8
                ),
                onStep = {
                    if (currentCanIncrement) {
                        incrementBurstCount += 1
                        haptics.tick(view)
                        currentOnIncrement()
                    }
                }
            )
        }
    }
}

@Composable
private fun StepperRepeatButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    enabled: Boolean,
    size: Dp,
    containerColor: Color,
    borderColor: Color,
    physicsEnabled: Boolean,
    onStep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val currentOnStep by rememberUpdatedState(onStep)
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed && physicsEnabled) 0.92f else 1f,
        animationSpec = if (physicsEnabled) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            snap()
        },
        label = "stepperBtnScale"
    )

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .semantics { this.contentDescription = contentDescription }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        currentOnStep()
                        val job = scope.launch {
                            delay(290L)
                            var intervalMs = 145L
                            while (true) {
                                currentOnStep()
                                delay(intervalMs)
                                intervalMs = (intervalMs - 18L).coerceAtLeast(65L)
                            }
                        }
                        try {
                            awaitRelease()
                        } finally {
                            job.cancel()
                            isPressed = false
                        }
                    }
                )
            },
        shape = RoundedCornerShape(9.dp),
        color = if (enabled) containerColor else containerColor.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Circular or rounded-square tactile checkbox emitting tick/snap audio, CONFIRM haptic,
 * spring pop, electric border glow, and spark particle burst on check.
 */
@Composable
fun ElectricCheckButton(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    ready: Boolean = true,
    isCircle: Boolean = true,
    buttonSize: Dp = 32.dp,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    sparkColor: Color = accentColor,
    useSnapSound: Boolean = false
) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    var burstCount by remember { mutableIntStateOf(0) }
    val shape = if (isCircle) CircleShape else RoundedCornerShape(10.dp)
    val cornerRadius = if (isCircle) buttonSize / 2 else 10.dp
    val physicsOn = config.effectivePhysicsEnabled

    val scale by animateFloatAsState(
        targetValue = if (checked && physicsOn) 1.0f else 1.0f,
        animationSpec = if (physicsOn) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            snap()
        },
        label = "electricCheckScale"
    )

    val fillColor = when {
        checked -> accentColor
        AstraTheme.colors.isDark -> Color(0xFF1E1E24)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val borderColor = when {
        checked -> accentColor
        ready -> accentColor.copy(alpha = 0.72f)
        else -> AstraTheme.colors.divider
    }

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .electricSparkBurst(
                burstKey = burstCount,
                primaryColor = sparkColor,
                secondaryColor = AstraTheme.colors.prAccent,
                sparkCount = 10
            )
            .semantics { this.contentDescription = contentDescription }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                val next = !checked
                if (next) {
                    burstCount += 1
                    haptics.confirm(view)
                } else {
                    haptics.tick(view)
                }
                onCheckedChange(next)
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(buttonSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .drawBehind {
                    if (checked && physicsOn) {
                        val spread = 3.dp.toPx()
                        val r = cornerRadius.toPx() + spread
                        drawRoundRect(
                            color = accentColor.copy(alpha = 0.28f),
                            topLeft = Offset(-spread, -spread),
                            size = Size(size.width + spread * 2f, size.height + spread * 2f),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                .clip(shape)
                .background(fillColor)
                .border(1.5.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = when {
                    checked -> MaterialTheme.colorScheme.onPrimary
                    ready -> accentColor
                    else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                },
                modifier = Modifier.size((buttonSize.value * 0.54f).dp)
            )
        }
    }
}

/**
 * Tactile horizontal slide-to-confirm track preventing accidental workout completion.
 */
@Composable
fun ElectricSlideToConfirm(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val density = LocalDensity.current
    val thumbSizeDp = 44.dp
    val paddingPx = with(density) { 4.dp.toPx() }
    val thumbSizePx = with(density) { thumbSizeDp.toPx() }

    var widthPx by remember { mutableFloatStateOf(0f) }
    val dragOffset = remember { Animatable(0f) }
    var triggered by remember { mutableStateOf(false) }
    var burstKey by remember { mutableIntStateOf(0) }
    val currentOnConfirmed by rememberUpdatedState(onConfirmed)

    val maxDragPx = (widthPx - thumbSizePx - paddingPx * 2f).coerceAtLeast(1f)
    val progress = (dragOffset.value / maxDragPx).coerceIn(0f, 1f)

    val trackColor = AstraTheme.colors.recessedTrack

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .electricSparkBurst(
                burstKey = burstKey,
                primaryColor = accentColor,
                secondaryColor = AstraTheme.colors.prAccent,
                sparkCount = 12
            )
            .onSizeChanged { widthPx = it.width.toFloat() }
            .clip(RoundedCornerShape(16.dp))
            .background(trackColor)
            .border(1.dp, AstraTheme.colors.recessedBorder, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        // Active electric fill bar behind thumb
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = ((dragOffset.value + thumbSizePx + paddingPx) / widthPx.coerceAtLeast(1f)).coerceIn(0f, 1f))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.22f),
                            accentColor.copy(alpha = 0.45f)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = (1f - progress * 1.15f).coerceIn(0.15f, 1f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Surface(
            modifier = Modifier
                .padding(4.dp)
                .offset { IntOffset(dragOffset.value.roundToInt(), 0) }
                .size(thumbSizeDp)
                .pointerInput(widthPx) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            if (!triggered) {
                                haptics.tick(view)
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (triggered) return@detectHorizontalDragGestures
                            val target = (dragOffset.value + dragAmount).coerceIn(0f, maxDragPx)
                            scope.launch { dragOffset.snapTo(target) }
                        },
                        onDragEnd = {
                            if (triggered) return@detectHorizontalDragGestures
                            val currentFrac = dragOffset.value / maxDragPx
                            if (currentFrac >= 0.80f) {
                                triggered = true
                                burstKey += 1
                                haptics.confirm(view)
                                scope.launch {
                                    dragOffset.animateTo(maxDragPx, tween(90))
                                    currentOnConfirmed()
                                    delay(400L)
                                    triggered = false
                                    dragOffset.animateTo(0f, tween(220))
                                }
                            } else {
                                scope.launch {
                                    val spec = if (config.effectivePhysicsEnabled) {
                                        spring<Float>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                                    } else {
                                        snap()
                                    }
                                    dragOffset.animateTo(0f, spec)
                                }
                            }
                        },
                        onDragCancel = {
                            if (!triggered) {
                                scope.launch { dragOffset.animateTo(0f, tween(180)) }
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(12.dp),
            color = accentColor,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Press-and-hold destructive action button with radial/linear electric charge fill over 700ms,
 * rising harmonic sound (`playElectricCharge`), and `heavyImpact` completion pulse.
 */
@Composable
fun ElectricHoldButton(
    label: String,
    onConfirmed: () -> Unit,
    modifier: Modifier = Modifier,
    holdDurationMs: Long = 700L,
    containerColor: Color = MaterialTheme.colorScheme.error,
    contentColor: Color = MaterialTheme.colorScheme.onError,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    val progress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var burstKey by remember { mutableIntStateOf(0) }
    val currentOnConfirmed by rememberUpdatedState(onConfirmed)

    val chargeFill = progress.value
    val baseBg = containerColor.copy(alpha = 0.16f)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics { contentDescription = label }
            .electricSparkBurst(
                burstKey = burstKey,
                primaryColor = containerColor,
                secondaryColor = AstraTheme.colors.prAccent,
                sparkCount = 10
            )
            .clip(RoundedCornerShape(12.dp))
            .background(baseBg)
            .border(
                width = if (isHolding) 2.dp else 1.dp,
                color = containerColor.copy(alpha = 0.45f + chargeFill * 0.55f),
                shape = RoundedCornerShape(12.dp)
            )
            .pointerInput(enabled, holdDurationMs) {
                if (!enabled) return@pointerInput
                detectTapGestures(
                    onPress = {
                        isHolding = true
                        haptics.tick(view)
                        var completed = false
                        val chargeJob = scope.launch {
                            val startMs = android.os.SystemClock.elapsedRealtime()
                            var midTicked = false
                            while (true) {
                                val elapsed = android.os.SystemClock.elapsedRealtime() - startMs
                                val p = (elapsed.toFloat() / holdDurationMs.toFloat()).coerceIn(0f, 1f)
                                progress.snapTo(p)
                                if (p >= 0.5f && !midTicked) {
                                    midTicked = true
                                    haptics.tick(view)
                                }
                                if (p >= 1f) {
                                    completed = true
                                    burstKey += 1
                                    haptics.heavyImpact(view)
                                    currentOnConfirmed()
                                    break
                                }
                                delay(16L)
                            }
                        }
                        try {
                            awaitRelease()
                        } finally {
                            chargeJob.cancel()
                            isHolding = false
                            if (!completed) {
                                scope.launch { progress.animateTo(0f, tween(160)) }
                            } else {
                                scope.launch { progress.snapTo(0f) }
                            }
                        }
                    }
                )
            }
            .drawBehind {
                if (chargeFill > 0.001f) {
                    drawRoundRect(
                        color = containerColor.copy(alpha = 0.85f),
                        topLeft = Offset.Zero,
                        size = Size(size.width * chargeFill, size.height),
                        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isHolding) "Hold… ${(chargeFill * 100f).roundToInt()}%" else label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (chargeFill > 0.48f) contentColor else containerColor,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Custom Electric circular/arc gauge with glowing sweep arc, dark recessed track,
 * spring-animated progress, and crisp center value.
 */
@Composable
fun ElectricArcGauge(
    progress: Float,
    centerText: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    arcColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    gaugeSize: Dp = 88.dp,
    strokeWidth: Dp = 9.dp
) {
    val context = LocalContext.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = if (config.effectivePhysicsEnabled) {
            spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
        } else {
            snap()
        },
        label = "electricArcProgress"
    )
    val glowOn = config.effectivePhysicsEnabled

    Box(
        modifier = modifier.size(gaugeSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(gaugeSize)) {
            val strokePx = strokeWidth.toPx()
            val diameter = size.minDimension - strokePx
            val topLeft = Offset(strokePx / 2f, strokePx / 2f)
            val arcSize = Size(diameter, diameter)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (glowOn && animatedProgress > 0.01f) {
                drawArc(
                    color = arcColor.copy(alpha = 0.24f),
                    startAngle = -90f,
                    sweepAngle = 360f * min(animatedProgress, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx + 5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = arcColor,
                    startAngle = -90f,
                    sweepAngle = 360f * min(animatedProgress, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Custom dark recessed slider with glowing Electric Blue fill track, tactile drag/tap support,
 * and optional discrete tick audio/haptic preview feedback while adjusting.
 */
@Composable
fun ElectricSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    playTickOnStep: Boolean = true,
    tickSteps: Int = 20,
    accessibilityLabel: String = "Electric slider"
) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val clampedFraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    var lastNotifiedBucket by remember {
        mutableIntStateOf((clampedFraction * tickSteps).roundToInt())
    }
    var dragFraction by remember(value) { mutableFloatStateOf(clampedFraction) }

    fun emitValueForFraction(rawFrac: Float) {
        val f = rawFrac.coerceIn(0f, 1f)
        dragFraction = f
        val nextVal = valueRange.start + (f * span)
        val bucket = (f * tickSteps).roundToInt()
        if (bucket != lastNotifiedBucket) {
            lastNotifiedBucket = bucket
            if (playTickOnStep) {
                haptics.tick(view)
            }
        }
        currentOnValueChange(nextVal)
    }

    val trackBg = AstraTheme.colors.recessedTrack
    val trackBorder = AstraTheme.colors.recessedBorder
    val thumbFill = if (enabled) {
        if (AstraTheme.colors.isDark) Color.White else AstraTheme.colors.accentPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val activeFill = if (enabled) accentColor else accentColor.copy(alpha = 0.45f)
    val glowEnabled = config.effectivePhysicsEnabled && enabled

    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 36.dp)
            .electricLightningBurst(
                triggerKey = lastNotifiedBucket,
                enabled = enabled,
                cornerRadius = 12.dp,
                sparkCount = 10,
                playZapSound = false
            )
            .semantics { contentDescription = accessibilityLabel }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectTapGestures { offset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    emitValueForFraction(offset.x / w)
                }
            }
            .pointerInput(enabled, valueRange) {
                if (!enabled) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        emitValueForFraction(offset.x / w)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        emitValueForFraction(change.position.x / w)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
        ) {
            val thumbRadius = 10.dp.toPx()
            val trackHeight = 8.dp.toPx()
            val startX = thumbRadius
            val endX = (size.width - thumbRadius).coerceAtLeast(startX + 1f)
            val trackWidth = endX - startX
            val centerY = size.height / 2f
            val activeWidth = (trackWidth * dragFraction).coerceIn(0f, trackWidth)

            drawRoundRect(
                color = trackBg,
                topLeft = Offset(startX, centerY - trackHeight / 2f),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
            )
            drawRoundRect(
                color = trackBorder,
                topLeft = Offset(startX, centerY - trackHeight / 2f),
                size = Size(trackWidth, trackHeight),
                cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                style = Stroke(width = 1.dp.toPx())
            )

            if (glowEnabled && activeWidth > 1f) {
                drawRoundRect(
                    color = activeFill.copy(alpha = 0.28f),
                    topLeft = Offset(startX, centerY - trackHeight),
                    size = Size(activeWidth, trackHeight * 2f),
                    cornerRadius = CornerRadius(trackHeight, trackHeight)
                )
            }

            if (activeWidth > 0f) {
                drawRoundRect(
                    color = activeFill,
                    topLeft = Offset(startX, centerY - trackHeight / 2f),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f)
                )
            }

            val thumbCenter = Offset(startX + activeWidth, centerY)
            if (glowEnabled) {
                drawCircle(
                    color = activeFill.copy(alpha = 0.32f),
                    radius = thumbRadius + 4.dp.toPx(),
                    center = thumbCenter
                )
            }
            drawCircle(
                color = activeFill,
                radius = thumbRadius,
                center = thumbCenter
            )
            drawCircle(
                color = thumbFill,
                radius = thumbRadius - 2.5.dp.toPx(),
                center = thumbCenter
            )
        }
    }
}
