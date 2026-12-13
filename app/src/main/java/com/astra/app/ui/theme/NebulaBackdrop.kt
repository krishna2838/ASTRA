package com.astra.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * Full-screen procedural twilight dusk mountain horizon & magenta-rose aurora canvas rendered
 * behind MainActivity's Scaffold when Nebula Fantasy Glass is selected.
 */
@Composable
fun NebulaBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Deep dusk indigo-plum sky gradient (#121326 -> #2B193D -> #4A2545 -> #171329)
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color(0xFF121326),
                    0.38f to Color(0xFF2B193D),
                    0.68f to Color(0xFF4A2545),
                    1.00f to Color(0xFF171329)
                )
            )
        )

        // 2. Soft magenta-rose aurora horizon light (#F472B6 at 22% alpha) + cool cyan glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF472B6).copy(alpha = 0.22f),
                    Color(0xFFA855F7).copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * 0.62f, h * 0.52f),
                radius = w.coerceAtLeast(h) * 0.62f
            ),
            radius = w.coerceAtLeast(h) * 0.62f,
            center = Offset(w * 0.62f, h * 0.52f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.11f),
                    Color.Transparent
                ),
                center = Offset(w * 0.18f, h * 0.28f),
                radius = w.coerceAtLeast(h) * 0.42f
            ),
            radius = w.coerceAtLeast(h) * 0.42f,
            center = Offset(w * 0.18f, h * 0.28f)
        )

        // 3. Faint architectural perspective grid lines (#FFFFFF at 4% alpha)
        val gridPaintColor = Color.White.copy(alpha = 0.04f)
        val gridSpacing = 44.dp.toPx().coerceAtLeast(24f)
        var gx = gridSpacing
        while (gx < w) {
            drawLine(
                color = gridPaintColor,
                start = Offset(gx, 0f),
                end = Offset(gx, h * 0.78f),
                strokeWidth = 1.dp.toPx()
            )
            gx += gridSpacing
        }
        var gy = gridSpacing
        while (gy < h * 0.75f) {
            drawLine(
                color = gridPaintColor,
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1.dp.toPx()
            )
            gy += gridSpacing
        }

        // 4. Layered stylized twilight mountain silhouettes along lower horizon
        val farRidge = Path().apply {
            moveTo(0f, h * 0.68f)
            lineTo(w * 0.14f, h * 0.61f)
            lineTo(w * 0.29f, h * 0.66f)
            lineTo(w * 0.48f, h * 0.57f)
            lineTo(w * 0.68f, h * 0.65f)
            lineTo(w * 0.85f, h * 0.59f)
            lineTo(w, h * 0.64f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = farRidge, color = Color(0xFF28193E))

        val farRim = Path().apply {
            moveTo(0f, h * 0.68f)
            lineTo(w * 0.14f, h * 0.61f)
            lineTo(w * 0.29f, h * 0.66f)
            lineTo(w * 0.48f, h * 0.57f)
            lineTo(w * 0.68f, h * 0.65f)
            lineTo(w * 0.85f, h * 0.59f)
            lineTo(w, h * 0.64f)
        }
        drawPath(
            path = farRim,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0xFF38BDF8).copy(alpha = 0.22f),
                    Color(0xFFF472B6).copy(alpha = 0.32f),
                    Color(0xFF818CF8).copy(alpha = 0.20f)
                )
            ),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
        )

        val midRidge = Path().apply {
            moveTo(0f, h * 0.74f)
            lineTo(w * 0.20f, h * 0.69f)
            lineTo(w * 0.38f, h * 0.75f)
            lineTo(w * 0.59f, h * 0.66f)
            lineTo(w * 0.79f, h * 0.73f)
            lineTo(w, h * 0.69f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = midRidge, color = Color(0xFF1B112B))

        val nearRidge = Path().apply {
            moveTo(0f, h * 0.82f)
            lineTo(w * 0.24f, h * 0.77f)
            lineTo(w * 0.47f, h * 0.83f)
            lineTo(w * 0.73f, h * 0.76f)
            lineTo(w, h * 0.82f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = nearRidge, color = Color(0xFF110B1C))
    }
}
