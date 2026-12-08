package com.astra.app.ui.electric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ElectricRadialDial(
    value: Float,
    centerLabel: String,
    modifier: Modifier = Modifier,
    maxValue: Float = 100f,
    subtitle: String = "",
    dialSize: Dp = 132.dp,
    onValueChange: ((Float) -> Unit)? = null
) {
    val fraction = (value / maxValue.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "radialDialFraction"
    )

    val pointerMod = if (onValueChange != null) {
        Modifier.pointerInput(maxValue) {
            detectDragGestures { change, _ ->
                val cx = size.width / 2f
                val cy = size.height / 2f
                var deg = Math.toDegrees(atan2((change.position.y - cy).toDouble(), (change.position.x - cx).toDouble())) + 90.0
                if (deg < 0) deg += 360.0
                val mapped = ((deg / 360.0).toFloat() * maxValue).coerceIn(0f, maxValue)
                onValueChange(mapped)
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(dialSize)
            .then(pointerMod),
        contentAlignment = Alignment.Center
    ) {
        val tickInactive = AstraTheme.colors.recessedBorder
        Canvas(modifier = Modifier.fillMaxSize()) {
            val totalTicks = 30
            val activeTicks = (animatedFraction * totalTicks).roundToInt()
            val radius = size.minDimension / 2f - 12.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)
            for (i in 0 until totalTicks) {
                val angleRad = (-90.0 + (i.toDouble() / totalTicks) * 360.0) * PI / 180.0
                val inner = Offset(
                    center.x + cos(angleRad).toFloat() * (radius - 6.dp.toPx()),
                    center.y + sin(angleRad).toFloat() * (radius - 6.dp.toPx())
                )
                val outer = Offset(
                    center.x + cos(angleRad).toFloat() * radius,
                    center.y + sin(angleRad).toFloat() * radius
                )
                val lit = i < activeTicks
                drawLine(
                    color = if (lit) ElectricTokens.IceGlow else tickInactive,
                    start = inner,
                    end = outer,
                    strokeWidth = if (lit) 3.dp.toPx() else 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.titleLarge.tabular(),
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

@Composable
fun ElectricStatCard(
    title: String,
    value: String,
    deltaText: String,
    sparklinePoints: List<Float>,
    modifier: Modifier = Modifier,
    positiveDelta: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val surfaceMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(
        modifier = surfaceMod.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, AstraTheme.colors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (deltaText.isNotBlank()) {
                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = if (positiveDelta) AstraTheme.colors.electricIceBlue else AstraTheme.colors.prAccent
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (sparklinePoints.size >= 2) {
                    Canvas(
                        modifier = Modifier
                            .width(86.dp)
                            .height(28.dp)
                    ) {
                        val minV = sparklinePoints.minOrNull() ?: 0f
                        val maxV = sparklinePoints.maxOrNull() ?: 1f
                        val span = max(maxV - minV, 0.001f)
                        val stepX = size.width / (sparklinePoints.size - 1).coerceAtLeast(1)
                        val path = Path()
                        sparklinePoints.forEachIndexed { idx, pt ->
                            val x = idx * stepX
                            val y = size.height - ((pt - minV) / span) * (size.height - 6.dp.toPx()) - 3.dp.toPx()
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(listOf(ElectricTokens.Blue, ElectricTokens.IceGlow)),
                            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ElectricMeterBar(
    label: String,
    valueText: String,
    progress: Float,
    modifier: Modifier = Modifier,
    barColor: Color = ElectricTokens.Blue
) {
    val clamped = progress.coerceIn(0f, 1f)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = AstraTheme.colors.electricIceBlue
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .electricWell(cornerRadius = 5.dp)
                .padding(2.dp)
        ) {
            if (clamped > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(Brush.horizontalGradient(listOf(barColor, ElectricTokens.IceGlow)))
                )
            }
        }
    }
}

@Composable
fun ElectricCountdownFlip(
    targetEpochMillis: Long,
    label: String,
    modifier: Modifier = Modifier,
    nowEpochMillis: Long = System.currentTimeMillis()
) {
    val remainingSec = ((targetEpochMillis - nowEpochMillis).coerceAtLeast(0L)) / 1000L
    val days = (remainingSec / 86_400L).toInt()
    val hours = ((remainingSec % 86_400L) / 3_600L).toInt()
    val mins = ((remainingSec % 3_600L) / 60L).toInt()
    val secs = (remainingSec % 60L).toInt()

    val tiles = listOf(
        days to "DAYS",
        hours to "HRS",
        mins to "MIN",
        secs to "SEC"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 16.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tiles.forEach { (num, unit) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .electricKeycap(cornerRadius = 10.dp)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = num.toString().padStart(2, '0'),
                        style = MaterialTheme.typography.titleLarge.tabular(),
                        fontWeight = FontWeight.Bold,
                        color = AstraTheme.colors.electricIceBlue
                    )
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ElectricWeeklyBarChart(
    days: List<Pair<String, Float>>,
    modifier: Modifier = Modifier,
    barColor: Color = ElectricTokens.Blue
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 16.dp)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { (dayLabel, frac) ->
            val clamped = frac.coerceIn(0f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(16.dp)
                        .height(84.dp)
                        .electricWell(cornerRadius = 6.dp)
                        .padding(2.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (clamped > 0.02f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(clamped)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Brush.verticalGradient(listOf(ElectricTokens.IceGlow, barColor)))
                        )
                    }
                }
                Text(
                    text = dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ElectricSwipeRow(
    onSwipeComplete: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String = "Done",
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ElectricTokens.Blue.copy(alpha = 0.22f)),
        contentAlignment = Alignment.CenterEnd
    ) {
        Row(
            modifier = Modifier.padding(end = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = AstraTheme.colors.electricIceBlue, modifier = Modifier.size(16.dp))
            Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = AstraTheme.colors.electricIceBlue)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val next = (offsetX.value + dragAmount).coerceIn(-180f, 0f)
                                offsetX.snapTo(next)
                            }
                        },
                        onDragEnd = {
                            scope.launch {
                                if (offsetX.value <= -100f) {
                                    haptics.confirm(view)
                                    onSwipeComplete()
                                }
                                offsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                            }
                        },
                        onDragCancel = {
                            scope.launch { offsetX.animateTo(0f, spring()) }
                        }
                    )
                }
        ) {
            content()
        }
    }
}

@Composable
fun ElectricAccordion(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    initiallyExpanded: Boolean = false,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(initiallyExpanded) }
    val chevronRot by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "accordionRot")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .electricKeycap(cornerRadius = 16.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                tint = AstraTheme.colors.electricIceBlue,
                modifier = Modifier.rotate(chevronRot)
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                content()
            }
        }
    }
}

@Composable
fun <T> ElectricReorderList(
    items: List<T>,
    key: (T) -> Any,
    onMove: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    itemContent: @Composable (Int, T) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEachIndexed { index, item ->
            key.let { keySelector ->
                androidx.compose.runtime.key(keySelector(item)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .electricWell(cornerRadius = 14.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragHandle,
                            contentDescription = "Reorder handle",
                            tint = AstraTheme.colors.textTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            itemContent(index, item)
                        }
                        IconButton(
                            onClick = {
                                if (index > 0) {
                                    haptics.tick(view)
                                    onMove(index, index - 1)
                                }
                            },
                            enabled = index > 0,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = {
                                if (index < items.lastIndex) {
                                    haptics.tick(view)
                                    onMove(index, index + 1)
                                }
                            },
                            enabled = index < items.lastIndex,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun <T> ElectricIndexList(
    sections: List<Pair<Char, List<T>>>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val sectionPositions = remember(sections) {
        var offset = 0
        sections.map { (letter, list) ->
            val pos = offset
            offset += 1 + list.size
            letter to pos
        }
    }

    Row(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .heightIn(max = 420.dp),
            contentPadding = PaddingValues(end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sections.forEach { (letter, list) ->
                item(key = "hdr_$letter") {
                    Text(
                        text = letter.toString(),
                        style = MaterialTheme.typography.labelLarge,
                        color = AstraTheme.colors.electricIceBlue,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(list, key = key) { item ->
                    itemContent(item)
                }
            }
        }
        Column(
            modifier = Modifier
                .electricWell(cornerRadius = 10.dp)
                .padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            sectionPositions.forEach { (letter, index) ->
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = AstraTheme.colors.electricIceBlue,
                    modifier = Modifier
                        .clickable {
                            scope.launch { listState.animateScrollToItem(index) }
                        }
                        .padding(horizontal = 3.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun ElectricCalendarGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    highlightedDays: Set<LocalDate>,
    onSelectDate: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val firstDay = month.atDay(1)
    val startOffset = firstDay.dayOfWeek.value % 7
    val daysInMonth = month.lengthOfMonth()
    val totalCells = ((startOffset + daysInMonth + 6) / 7) * 7
    val headers = listOf("S", "M", "T", "W", "T", "F", "S")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 16.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            headers.forEach { h ->
                Text(
                    text = h,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
        for (rowIdx in 0 until (totalCells / 7)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (colIdx in 0 until 7) {
                    val cell = rowIdx * 7 + colIdx - startOffset + 1
                    if (cell in 1..daysInMonth) {
                        val date = month.atDay(cell)
                        val isSelected = date == selectedDate
                        val hasDot = date in highlightedDays
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSelected) Modifier.electricKeycap(cornerRadius = 9.dp, accentGlow = ElectricTokens.Blue)
                                    else Modifier
                                )
                                .clickable {
                                    onSelectDate(date)
                                }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = cell.toString(),
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = if (isSelected) AstraTheme.colors.electricIceBlue else MaterialTheme.colorScheme.onSurface
                            )
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(if (hasDot) AstraTheme.colors.electricBlue else Color.Transparent)
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ElectricBanner(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val clickableMod = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Row(
        modifier = clickableMod
            .fillMaxWidth()
            .electricGlow(enabled = true, animated = false, cornerRadius = 14.dp, blurRadius = 8.dp)
            .electricKeycap(cornerRadius = 14.dp, accentGlow = ElectricTokens.Blue.copy(alpha = 0.65f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(AstraTheme.colors.electricBlue)
            )
            Column {
                Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (subtitle.isNotBlank()) {
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = AstraTheme.colors.electricIceBlue,
                modifier = Modifier
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun ElectricToast(
    message: String,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(visible = visible, enter = fadeIn(), exit = fadeOut(), modifier = modifier) {
        val isDark = AstraTheme.colors.isDark
        Row(
            modifier = Modifier
                .electricGlow(enabled = true, animated = false, cornerRadius = 999.dp, blurRadius = 8.dp)
                .electricKeycap(cornerRadius = 999.dp, accentGlow = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(if (isDark) ElectricTokens.IceGlow else Color(0xFF2563EB)))
            Text(
                message,
                style = MaterialTheme.typography.labelMedium,
                color = if (isDark) ElectricTokens.TextPrimary else Color(0xFF1D4ED8)
            )
        }
    }
}

@Composable
fun ElectricStatusBadge(
    label: String,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    onClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissDescription: String = "Dismiss $label"
) {
    val isDark = AstraTheme.colors.isDark
    val activeAccent = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val activeText = if (isDark) ElectricTokens.TextPrimary else Color(0xFF1D4ED8)
    val base = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Row(
        modifier = base
            .electricKeycap(
                cornerRadius = 999.dp,
                accentGlow = if (active) activeAccent.copy(alpha = if (isDark) 0.55f else 1f) else null
            )
            .padding(start = 10.dp, end = if (onDismiss != null) 4.dp else 10.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (active) activeAccent else AstraTheme.colors.textTertiary)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) activeText else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (onDismiss != null) {
            IconButton(onClick = onDismiss, modifier = Modifier.size(20.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = dismissDescription,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
fun ElectricFloatingDock(
    items: List<Triple<String, ImageVector, Boolean>>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val isDark = AstraTheme.colors.isDark
    val dockWellBg = if (isDark) AstraTheme.colors.navBarBackground else AstraTheme.colors.recessedTrack
    val dockWellBorder = if (isDark) AstraTheme.colors.cardBorder else AstraTheme.colors.recessedBorder
    val activeBorder = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val activeIconColor = if (isDark) ElectricTokens.IceGlow else Color(0xFF1D4ED8)
    val activeTextColor = if (isDark) ElectricTokens.TextPrimary else Color(0xFF1D4ED8)
    val inactiveColor = AstraTheme.colors.navInactive

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = RoundedCornerShape(24.dp),
        color = dockWellBg,
        border = androidx.compose.foundation.BorderStroke(1.dp, dockWellBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, (label, icon, selected) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .electricLightningBurst(
                            triggerKey = selected,
                            cornerRadius = 16.dp,
                            sparkCount = 10
                        )
                        .then(
                            if (selected) {
                                Modifier
                                    .electricGlow(
                                        enabled = true,
                                        animated = false,
                                        color = activeBorder,
                                        glowColor = activeBorder,
                                        cornerRadius = 16.dp,
                                        blurRadius = 8.dp
                                    )
                                    .electricKeycap(cornerRadius = 16.dp, accentGlow = activeBorder)
                            } else {
                                Modifier
                            }
                        )
                        .clickable {
                            haptics.tick(view)
                            onSelect(index)
                        }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (selected) activeIconColor else inactiveColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) activeTextColor else inactiveColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ElectricSpinner(
    modifier: Modifier = Modifier,
    label: String? = null,
    spinnerSize: Dp = 26.dp
) {
    val transition = rememberInfiniteTransition(label = "electric_spinner")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "electric_spinner_angle"
    )
    Row(
        modifier = modifier.semantics {
            if (label != null) contentDescription = label
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .size(spinnerSize)
                .rotate(angle)
        ) {
            val strokePx = 3.dp.toPx()
            drawArc(
                color = ElectricTokens.Blue.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(ElectricTokens.Blue, ElectricTokens.IceGlow, Color.Transparent)),
                startAngle = 0f,
                sweepAngle = 220f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
