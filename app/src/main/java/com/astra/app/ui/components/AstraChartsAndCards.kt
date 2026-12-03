package com.astra.app.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.astra.app.data.model.WeightPoint
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min

@Composable
fun CalorieProgressRing(
    consumed: Int,
    target: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 128.dp
) {
    val progress = if (target > 0) (consumed.toFloat() / target.toFloat()).coerceIn(0f, 1.2f) else 0f
    val remaining = target - consumed
    val ringColor = if (remaining >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
            val strokePx = 12.dp.toPx()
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
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * min(progress, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (remaining >= 0) "$remaining" else "+${-remaining}",
                style = MaterialTheme.typography.headlineMedium,
                color = if (remaining >= 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
            )
            Text(
                text = if (remaining >= 0) "kcal left" else "kcal over",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun MacroProgressBar(
    label: String,
    consumedG: Double,
    targetG: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (targetG > 0) (consumedG.toFloat() / targetG.toFloat()).coerceIn(0f, 1f) else 0f
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${consumedG.toInt()} / ${targetG}g",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

/**
 * Weight Trend Graph with exponential smoothing (PDF Module 3):
 * plots noisy raw daily weigh-ins as subtle dots and the smoothed EMA curve on top.
 */
@Composable
fun WeightTrendChart(
    points: List<WeightPoint>,
    targetWeightKg: Double?,
    modifier: Modifier = Modifier
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val rawDotColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val goalLineColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.65f)

    if (points.isEmpty()) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "Log your weight across days to see your smoothed trend",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val allValues = buildList {
        points.forEach {
            add(it.rawWeightKg)
            add(it.smoothedWeightKg)
        }
        if (targetWeightKg != null) add(targetWeightKg)
    }
    val minVal = (allValues.minOrNull() ?: 60.0) - 1.0
    val maxVal = (allValues.maxOrNull() ?: 80.0) + 1.0
    val span = max(1.0, maxVal - minVal)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .padding(vertical = 8.dp)
        ) {
            val w = size.width
            val h = size.height
            val padX = 16.dp.toPx()
            val usableW = max(1f, w - padX * 2)

            // Horizontal reference lines
            for (i in 0..2) {
                val y = h * (i / 2f)
                drawLine(
                    color = gridColor,
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            fun yFor(weight: Double): Float {
                val norm = ((weight - minVal) / span).toFloat().coerceIn(0f, 1f)
                return h - (norm * h)
            }

            fun xFor(index: Int): Float {
                if (points.size == 1) return w / 2f
                return padX + (index.toFloat() / (points.size - 1).toFloat()) * usableW
            }

            // Target weight dashed-style subtle line
            if (targetWeightKg != null) {
                val targetY = yFor(targetWeightKg)
                drawLine(
                    color = goalLineColor,
                    start = Offset(padX, targetY),
                    end = Offset(w - padX, targetY),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // Smoothed EMA path
            if (points.size > 1) {
                val path = Path()
                points.forEachIndexed { idx, pt ->
                    val x = xFor(idx)
                    val y = yFor(pt.smoothedWeightKg)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = primaryColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Raw points and smoothed markers
            points.forEachIndexed { idx, pt ->
                val x = xFor(idx)
                drawCircle(
                    color = rawDotColor,
                    radius = 3.5.dp.toPx(),
                    center = Offset(x, yFor(pt.rawWeightKg))
                )
                drawCircle(
                    color = primaryColor,
                    radius = 4.dp.toPx(),
                    center = Offset(x, yFor(pt.smoothedWeightKg))
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val fmt = DateTimeFormatter.ofPattern("d MMM")
            Text(
                text = LocalDate.ofEpochDay(points.first().dateEpochDay).format(fmt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "• Raw",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "— Smoothed Trend",
                    style = MaterialTheme.typography.labelMedium,
                    color = primaryColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = LocalDate.ofEpochDay(points.last().dateEpochDay).format(fmt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
