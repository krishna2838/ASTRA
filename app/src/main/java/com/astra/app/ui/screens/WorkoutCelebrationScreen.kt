package com.astra.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.astra.app.R
import com.astra.app.data.model.VolumeIllustrationTier
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.model.WorkoutCelebrationFormatter
import com.astra.app.data.model.WorkoutCelebrationSummary
import com.astra.app.ui.components.AstraBrandLockup
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

enum class ShareCardBackgroundStyle(val label: String) {
    LIGHT("Light"),
    OBSIDIAN("Obsidian"),
    NEBULA("Nebula"),
    TRANSPARENT("Glass")
}

private enum class CelebrationCardKind {
    VOLUME_COMPARISON,
    PHOTO_OVERLAY,
    BREAKDOWN_PRS
}

@Composable
fun WorkoutCelebrationScreen(
    summary: WorkoutCelebrationSummary,
    onDone: () -> Unit,
    onShowMessage: (String) -> Unit,
    weightUnit: WeightUnit = WeightUnit.KG,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val hasPhoto = !summary.photoLocalPath.isNullOrBlank() || !summary.photoUriString.isNullOrBlank()
    val cards = remember(hasPhoto) {
        buildList {
            add(CelebrationCardKind.VOLUME_COMPARISON)
            if (hasPhoto) add(CelebrationCardKind.PHOTO_OVERLAY)
            add(CelebrationCardKind.BREAKDOWN_PRS)
        }
    }
    val pagerState = rememberPagerState(pageCount = { cards.size })
    val isDarkTheme = AstraTheme.colors.isDark
    var bgStyleIndex by remember(summary.sessionId) {
        mutableIntStateOf(if (isDarkTheme) 1 else 0)
    }
    val cardBgStyle = ShareCardBackgroundStyle.entries[bgStyleIndex % ShareCardBackgroundStyle.entries.size]

    val confettiAnim = remember { Animatable(0f) }
    LaunchedEffect(summary.sessionId) {
        confettiAnim.snapTo(0f)
        confettiAnim.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    val accent = AstraTheme.colors.accentPrimary

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header: "Nice work!" + ordinal subtitle + animated confetti badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Nice work!",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "This is your ${WorkoutCelebrationFormatter.ordinal(summary.completedWorkoutsCount)} workout",
                    style = MaterialTheme.typography.bodyLarge.tabular(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .graphicsLayer {
                        val pop = 0.85f + 0.15f * confettiAnim.value
                        scaleX = pop
                        scaleY = pop
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val palette = listOf(
                        Color(0xFF3E8EF7),
                        Color(0xFFF59E0B),
                        Color(0xFFF15BB5),
                        Color(0xFF22C55E),
                        Color(0xFF7AC9FF)
                    )
                    val radiusBase = size.minDimension * 0.42f * confettiAnim.value
                    for (i in 0 until 8) {
                        val angle = (i * 45.0) * Math.PI / 180.0
                        val x = cx + cos(angle).toFloat() * radiusBase
                        val y = cy + sin(angle).toFloat() * radiusBase
                        drawCircle(
                            color = palette[i % palette.size].copy(alpha = 0.85f),
                            radius = 2.6.dp.toPx(),
                            center = Offset(x, y)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = AstraTheme.colors.accentPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AstraTheme.colors.accentPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AstraLogoMark(
                            size = 19.dp,
                            tint = AstraTheme.colors.accentPrimary,
                            contentDescription = "Workout celebration"
                        )
                    }
                }
            }
        }

        // Swipeable Shareable Card Carousel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 4.dp),
                pageSpacing = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) { page ->
                when (cards[page]) {
                    CelebrationCardKind.VOLUME_COMPARISON -> VolumeComparisonShareCard(
                        summary = summary,
                        style = cardBgStyle,
                        weightUnit = weightUnit
                    )
                    CelebrationCardKind.PHOTO_OVERLAY -> PhotoOverlayShareCard(
                        summary = summary,
                        style = cardBgStyle,
                        weightUnit = weightUnit
                    )
                    CelebrationCardKind.BREAKDOWN_PRS -> BreakdownPrShareCard(
                        summary = summary,
                        style = cardBgStyle,
                        weightUnit = weightUnit
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Pager dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(cards.size) { index ->
                    val active = index == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 22.dp else 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Share Action Strip: Background | Stories | More | Copy Text | Download
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ShareActionItem(
                    icon = Icons.Default.Palette,
                    label = cardBgStyle.label,
                    onClick = { bgStyleIndex = (bgStyleIndex + 1) % ShareCardBackgroundStyle.entries.size }
                )
                ShareActionItem(
                    icon = Icons.Default.CameraAlt,
                    label = "Stories",
                    onClick = {
                        val kind = cards[pagerState.currentPage]
                        scope.launch {
                            val uri = exportShareCardPngUri(context, summary, kind, cardBgStyle, weightUnit)
                            if (uri != null) {
                                launchInstagramStoryOrChooser(context, uri)
                            } else {
                                onShowMessage("Could not render share card")
                            }
                        }
                    }
                )
                ShareActionItem(
                    icon = Icons.Default.Share,
                    label = "More",
                    onClick = {
                        val kind = cards[pagerState.currentPage]
                        scope.launch {
                            val uri = exportShareCardPngUri(context, summary, kind, cardBgStyle, weightUnit)
                            if (uri != null) {
                                launchGenericShareSheet(context, uri, summary, weightUnit)
                            } else {
                                onShowMessage("Could not render share card")
                            }
                        }
                    }
                )
                ShareActionItem(
                    icon = Icons.Default.ContentCopy,
                    label = "Copy Text",
                    onClick = {
                        val text = WorkoutCelebrationFormatter.buildShareSummaryText(summary, weightUnit)
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("ASTRA Workout Summary", text))
                        onShowMessage("Copied workout summary")
                    }
                )
                ShareActionItem(
                    icon = Icons.Default.Download,
                    label = "Download",
                    onClick = {
                        val kind = cards[pagerState.currentPage]
                        scope.launch {
                            val saved = saveShareCardToGallery(context, summary, kind, cardBgStyle, weightUnit)
                            onShowMessage(
                                if (saved) "Saved card to Gallery" else "Could not save card"
                            )
                        }
                    }
                )
            }
        }

        // Bottom CTA: Full-width primary pill "Done"
        Button(
            onClick = onDone,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Color.White
            ),
            contentPadding = PaddingValues(vertical = 15.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Done",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

private data class ShareCardPalette(
    val container: Color,
    val border: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val accent: Color,
    val illustrationSurface: Color
)

@Composable
private fun resolveShareCardPalette(style: ShareCardBackgroundStyle): ShareCardPalette {
    return when (style) {
        ShareCardBackgroundStyle.LIGHT -> ShareCardPalette(
            container = Color(0xFFFFFFFF),
            border = Color(0xFFE5E4E0),
            primaryText = Color(0xFF111113),
            secondaryText = Color(0xFF6E6E77),
            accent = Color(0xFFFF4522),
            illustrationSurface = Color(0xFFF3F2EF)
        )
        ShareCardBackgroundStyle.OBSIDIAN -> ShareCardPalette(
            container = Color(0xFF141416),
            border = Color(0xFF26262E),
            primaryText = Color(0xFFF5F5F7),
            secondaryText = Color(0xFF8E8E98),
            accent = Color(0xFF3E8EF7),
            illustrationSurface = Color(0xFF0E0E10)
        )
        ShareCardBackgroundStyle.NEBULA -> ShareCardPalette(
            container = Color(0xFF1F1630),
            border = Color(0xFF533978),
            primaryText = Color(0xFFF8FAFC),
            secondaryText = Color(0xFFC8BBE0),
            accent = Color(0xFFF472B6),
            illustrationSurface = Color(0xFF161026)
        )
        ShareCardBackgroundStyle.TRANSPARENT -> ShareCardPalette(
            container = MaterialTheme.colorScheme.surface.copy(alpha = 0.42f),
            border = AstraTheme.colors.cardBorder,
            primaryText = MaterialTheme.colorScheme.onSurface,
            secondaryText = MaterialTheme.colorScheme.onSurfaceVariant,
            accent = AstraTheme.colors.accentPrimary,
            illustrationSurface = AstraTheme.colors.recessedTrack.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun VolumeComparisonShareCard(
    summary: WorkoutCelebrationSummary,
    style: ShareCardBackgroundStyle,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val palette = resolveShareCardPalette(style)
    val comparison = remember(summary.totalVolumeKg) {
        WorkoutCelebrationFormatter.volumeComparisonForKg(summary.totalVolumeKg)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.container,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = if (style == ShareCardBackgroundStyle.TRANSPARENT) 0.dp else 6.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "You lifted a total of",
                    fontSize = 15.sp,
                    color = palette.secondaryText
                )
                Text(
                    text = WorkoutCelebrationFormatter.formatVolumeKg(
                        summary.totalVolumeKg,
                        roundWhole = true,
                        weightUnit = weightUnit
                    ),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.primaryText,
                    style = MaterialTheme.typography.displaySmall.tabular()
                )
                Text(
                    text = "That's like lifting ${comparison.articlePhrase}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.accent,
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.illustrationSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                VolumeTierCanvasIllustration(
                    tier = comparison.tier,
                    tint = palette.accent,
                    secondaryTint = palette.primaryText.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                )
            }

            ShareCardFooter(
                handle = summary.handle,
                primaryText = palette.primaryText,
                secondaryText = palette.secondaryText,
                accent = palette.accent
            )
        }
    }
}

@Composable
private fun PhotoOverlayShareCard(
    summary: WorkoutCelebrationSummary,
    style: ShareCardBackgroundStyle,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val palette = resolveShareCardPalette(style)
    val photoModel: Any? = summary.photoLocalPath
        ?.takeIf { it.isNotBlank() }
        ?.let { File(it) }
        ?: summary.photoUriString?.let { runCatching { Uri.parse(it) }.getOrNull() }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF0E0E10),
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (photoModel != null) {
                AsyncImage(
                    model = photoModel,
                    contentDescription = "Workout photo card",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.16f),
                                Color.Black.copy(alpha = 0.18f),
                                Color.Black.copy(alpha = 0.84f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AstraBrandLockup(
                                markSize = 14.dp,
                                wordmarkWidth = 54.dp,
                                spacing = 6.dp,
                                tint = Color.White
                            )
                        }
                    }
                    if (!summary.gymName.isNullOrBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.45f)
                        ) {
                            Text(
                                text = summary.gymName,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = summary.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverlayMetric("Duration", WorkoutCelebrationFormatter.formatDurationLabel(summary.durationMinutes))
                        OverlayMetric("Volume", WorkoutCelebrationFormatter.formatVolumeKg(summary.totalVolumeKg, weightUnit = weightUnit))
                        OverlayMetric("Sets", "${summary.totalSets}")
                    }
                    Text(
                        text = summary.handle,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun OverlayMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium.tabular()
        )
    }
}

@Composable
private fun BreakdownPrShareCard(
    summary: WorkoutCelebrationSummary,
    style: ShareCardBackgroundStyle,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val palette = resolveShareCardPalette(style)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.container,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = if (style == ShareCardBackgroundStyle.TRANSPARENT) 0.dp else 6.dp,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = summary.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        WorkoutCelebrationFormatter.formatDurationLabel(summary.durationMinutes),
                        summary.gymName
                    ).joinToString(" · "),
                    fontSize = 13.sp,
                    color = palette.secondaryText
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.illustrationSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Sets", fontSize = 11.sp, color = palette.secondaryText)
                            Text(
                                text = summary.totalSets.toString(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primaryText,
                                style = MaterialTheme.typography.titleLarge.tabular()
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Volume", fontSize = 11.sp, color = palette.secondaryText)
                            Text(
                                text = WorkoutCelebrationFormatter.formatVolumeKg(summary.totalVolumeKg, weightUnit = weightUnit),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                                style = MaterialTheme.typography.titleLarge.tabular()
                            )
                        }
                    }
                }

                if (!summary.topExerciseLabel.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.illustrationSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text("Top Exercise", fontSize = 11.sp, color = palette.secondaryText)
                            Text(
                                text = summary.topExerciseLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (summary.prCount > 0) Color(0xFFF59E0B).copy(alpha = 0.14f) else palette.illustrationSurface,
                    border = if (summary.prCount > 0) BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = if (summary.prCount > 0) Color(0xFFF59E0B) else palette.secondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (summary.prCount > 0) {
                                    "${summary.prCount} New Personal Record${if (summary.prCount == 1) "" else "s"}"
                                } else {
                                    "Solid Consistency Session"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.primaryText
                            )
                            val highlight = summary.prHighlights.firstOrNull()
                            if (!highlight.isNullOrBlank()) {
                                Text(
                                    text = highlight,
                                    fontSize = 12.sp,
                                    color = palette.secondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            ShareCardFooter(
                handle = summary.handle,
                primaryText = palette.primaryText,
                secondaryText = palette.secondaryText,
                accent = palette.accent
            )
        }
    }
}

@Composable
private fun ShareCardFooter(
    handle: String,
    primaryText: Color,
    secondaryText: Color,
    accent: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AstraBrandLockup(
            markSize = 16.dp,
            wordmarkWidth = 62.dp,
            spacing = 6.dp,
            tint = primaryText
        )
        Text(
            text = handle,
            color = secondaryText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ShareActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun VolumeTierCanvasIllustration(
    tier: VolumeIllustrationTier,
    tint: Color,
    secondaryTint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (tier) {
            VolumeIllustrationTier.GRAND_PIANO -> {
                val body = Path().apply {
                    moveTo(cx - w * 0.25f, cy + h * 0.14f)
                    lineTo(cx - w * 0.25f, cy - h * 0.25f)
                    cubicTo(cx, cy - h * 0.36f, cx + w * 0.22f, cy - h * 0.14f, cx + w * 0.28f, cy + h * 0.14f)
                    close()
                }
                drawPath(body, color = tint.copy(alpha = 0.18f))
                drawPath(body, color = tint, style = stroke)
                drawLine(secondaryTint, Offset(cx - w * 0.22f, cy + h * 0.14f), Offset(cx - w * 0.22f, cy + h * 0.36f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(secondaryTint, Offset(cx + w * 0.22f, cy + h * 0.14f), Offset(cx + w * 0.22f, cy + h * 0.36f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }

            VolumeIllustrationTier.GRIZZLY_BEAR -> {
                drawRoundRect(
                    color = tint.copy(alpha = 0.18f),
                    topLeft = Offset(cx - w * 0.26f, cy - h * 0.18f),
                    size = Size(w * 0.50f, h * 0.36f),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - w * 0.26f, cy - h * 0.18f),
                    size = Size(w * 0.50f, h * 0.36f),
                    cornerRadius = CornerRadius(24.dp.toPx()),
                    style = stroke
                )
                drawCircle(color = tint, radius = h * 0.15f, center = Offset(cx + w * 0.25f, cy - h * 0.08f), style = stroke)
                drawCircle(color = tint, radius = h * 0.055f, center = Offset(cx + w * 0.20f, cy - h * 0.23f), style = stroke)
                drawLine(secondaryTint, Offset(cx - w * 0.16f, cy + h * 0.18f), Offset(cx - w * 0.16f, cy + h * 0.35f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(secondaryTint, Offset(cx + w * 0.12f, cy + h * 0.18f), Offset(cx + w * 0.12f, cy + h * 0.35f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }

            VolumeIllustrationTier.PICKUP_TRUCK -> {
                val cab = Path().apply {
                    moveTo(cx - w * 0.34f, cy + h * 0.16f)
                    lineTo(cx - w * 0.34f, cy - h * 0.02f)
                    lineTo(cx - w * 0.02f, cy - h * 0.02f)
                    lineTo(cx + w * 0.04f, cy - h * 0.22f)
                    lineTo(cx + w * 0.26f, cy - h * 0.22f)
                    lineTo(cx + w * 0.34f, cy + h * 0.02f)
                    lineTo(cx + w * 0.34f, cy + h * 0.16f)
                    close()
                }
                drawPath(cab, color = tint.copy(alpha = 0.18f))
                drawPath(cab, color = tint, style = stroke)
                drawCircle(color = secondaryTint, radius = h * 0.11f, center = Offset(cx - w * 0.20f, cy + h * 0.20f), style = stroke)
                drawCircle(color = secondaryTint, radius = h * 0.11f, center = Offset(cx + w * 0.20f, cy + h * 0.20f), style = stroke)
            }

            VolumeIllustrationTier.AFRICAN_ELEPHANT -> {
                drawRoundRect(
                    color = tint.copy(alpha = 0.18f),
                    topLeft = Offset(cx - w * 0.26f, cy - h * 0.22f),
                    size = Size(w * 0.44f, h * 0.38f),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - w * 0.26f, cy - h * 0.22f),
                    size = Size(w * 0.44f, h * 0.38f),
                    cornerRadius = CornerRadius(24.dp.toPx()),
                    style = stroke
                )
                val trunk = Path().apply {
                    moveTo(cx + w * 0.18f, cy - h * 0.10f)
                    cubicTo(cx + w * 0.32f, cy - h * 0.06f, cx + w * 0.34f, cy + h * 0.22f, cx + w * 0.26f, cy + h * 0.30f)
                }
                drawPath(trunk, color = tint, style = stroke)
                drawLine(secondaryTint, Offset(cx - w * 0.16f, cy + h * 0.16f), Offset(cx - w * 0.16f, cy + h * 0.34f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(secondaryTint, Offset(cx + w * 0.06f, cy + h * 0.16f), Offset(cx + w * 0.06f, cy + h * 0.34f), strokeWidth = 4.dp.toPx(), cap = StrokeCap.Round)
            }

            VolumeIllustrationTier.CITY_BUS -> {
                drawRoundRect(
                    color = tint.copy(alpha = 0.18f),
                    topLeft = Offset(cx - w * 0.36f, cy - h * 0.22f),
                    size = Size(w * 0.72f, h * 0.38f),
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(cx - w * 0.36f, cy - h * 0.22f),
                    size = Size(w * 0.72f, h * 0.38f),
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = stroke
                )
                for (i in 0..3) {
                    val wx = cx - w * 0.28f + i * (w * 0.15f)
                    drawRoundRect(
                        color = secondaryTint,
                        topLeft = Offset(wx, cy - h * 0.14f),
                        size = Size(w * 0.11f, h * 0.12f),
                        cornerRadius = CornerRadius(3.dp.toPx())
                    )
                }
                drawCircle(color = secondaryTint, radius = h * 0.10f, center = Offset(cx - w * 0.22f, cy + h * 0.20f), style = stroke)
                drawCircle(color = secondaryTint, radius = h * 0.10f, center = Offset(cx + w * 0.22f, cy + h * 0.20f), style = stroke)
            }
        }
    }
}

private suspend fun exportShareCardPngUri(
    context: Context,
    summary: WorkoutCelebrationSummary,
    kind: CelebrationCardKind,
    style: ShareCardBackgroundStyle,
    weightUnit: WeightUnit = WeightUnit.KG
): Uri? = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = renderShareCardBitmap(context, summary, kind, style, weightUnit)
        val dir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        val file = File(dir, "astra_workout_${summary.sessionId}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }.getOrNull()
}

private suspend fun saveShareCardToGallery(
    context: Context,
    summary: WorkoutCelebrationSummary,
    kind: CelebrationCardKind,
    style: ShareCardBackgroundStyle,
    weightUnit: WeightUnit = WeightUnit.KG
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = renderShareCardBitmap(context, summary, kind, style, weightUnit)
        val filename = "ASTRA_${summary.sessionId}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ASTRA")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@runCatching false
        resolver.openOutputStream(uri)?.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        bitmap.recycle()
        true
    }.getOrDefault(false)
}

private fun launchInstagramStoryOrChooser(context: Context, imageUri: Uri) {
    val storyIntent = Intent("com.instagram.share.ADD_TO_STORY").apply {
        setDataAndType(imageUri, "image/png")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        putExtra("source_application", context.packageName)
    }
    if (storyIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(storyIntent)
    } else {
        launchGenericShareSheet(context, imageUri, null)
    }
}

private fun launchGenericShareSheet(
    context: Context,
    imageUri: Uri,
    summary: WorkoutCelebrationSummary?,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, imageUri)
        if (summary != null) {
            putExtra(Intent.EXTRA_TEXT, WorkoutCelebrationFormatter.buildShareSummaryText(summary, weightUnit))
        }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Workout"))
}

private fun renderShareCardBitmap(
    context: Context,
    summary: WorkoutCelebrationSummary,
    kind: CelebrationCardKind,
    style: ShareCardBackgroundStyle,
    weightUnit: WeightUnit = WeightUnit.KG
): Bitmap {
    val width = 1080
    val height = 1350
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val (bgColor, borderColor, primaryColor, mutedColor, accentColor) = when (style) {
        ShareCardBackgroundStyle.LIGHT -> listOf(
            Color(0xFFFFFFFF).toArgb(),
            Color(0xFFE5E4E0).toArgb(),
            Color(0xFF111113).toArgb(),
            Color(0xFF6E6E77).toArgb(),
            Color(0xFFFF4522).toArgb()
        )
        ShareCardBackgroundStyle.OBSIDIAN -> listOf(
            Color(0xFF141416).toArgb(),
            Color(0xFF26262E).toArgb(),
            Color(0xFFF5F5F7).toArgb(),
            Color(0xFF8E8E98).toArgb(),
            Color(0xFF3E8EF7).toArgb()
        )
        ShareCardBackgroundStyle.NEBULA -> listOf(
            Color(0xFF1F1630).toArgb(),
            Color(0xFF533978).toArgb(),
            Color(0xFFF8FAFC).toArgb(),
            Color(0xFFC8BBE0).toArgb(),
            Color(0xFFF472B6).toArgb()
        )
        ShareCardBackgroundStyle.TRANSPARENT -> listOf(
            Color(0xFF0A0A0B).toArgb(),
            Color(0xFF26262E).toArgb(),
            Color(0xFFF5F5F7).toArgb(),
            Color(0xFF8E8E98).toArgb(),
            Color(0xFF3E8EF7).toArgb()
        )
    }

    val rect = RectF(0f, 0f, width.toFloat(), height.toFloat())
    val corner = 64f
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgColor }
    canvas.drawRoundRect(rect, corner, corner, bgPaint)

    if (kind == CelebrationCardKind.PHOTO_OVERLAY) {
        val photoBmp = loadPhotoBitmapForCard(context, summary)
        if (photoBmp != null) {
            val path = android.graphics.Path().apply {
                addRoundRect(rect, corner, corner, android.graphics.Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(path)
            val src = Rect(0, 0, photoBmp.width, photoBmp.height)
            canvas.drawBitmap(photoBmp, src, rect, null)
            val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    intArrayOf(
                        android.graphics.Color.argb(40, 0, 0, 0),
                        android.graphics.Color.argb(40, 0, 0, 0),
                        android.graphics.Color.argb(220, 0, 0, 0)
                    ),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, scrim)
            canvas.restore()
            photoBmp.recycle()
        }
    }

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = borderColor
        this.style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    canvas.drawRoundRect(rect, corner, corner, borderPaint)

    val textPrimary = if (kind == CelebrationCardKind.PHOTO_OVERLAY) android.graphics.Color.WHITE else primaryColor
    val textMuted = if (kind == CelebrationCardKind.PHOTO_OVERLAY) android.graphics.Color.argb(200, 255, 255, 255) else mutedColor

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textPrimary
        textSize = 72f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textMuted
        textSize = 40f
    }
    val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        textSize = 42f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    when (kind) {
        CelebrationCardKind.VOLUME_COMPARISON -> {
            val cmp = WorkoutCelebrationFormatter.volumeComparisonForKg(summary.totalVolumeKg)
            subPaint.textAlign = Paint.Align.CENTER
            titlePaint.textAlign = Paint.Align.CENTER
            titlePaint.textSize = 112f
            accentPaint.textAlign = Paint.Align.CENTER

            canvas.drawText("You lifted a total of", width / 2f, 340f, subPaint)
            canvas.drawText(
                WorkoutCelebrationFormatter.formatVolumeKg(summary.totalVolumeKg, roundWhole = true, weightUnit = weightUnit),
                width / 2f,
                480f,
                titlePaint
            )
            canvas.drawText("That's like lifting ${cmp.articlePhrase}", width / 2f, 570f, accentPaint)
        }

        CelebrationCardKind.PHOTO_OVERLAY -> {
            titlePaint.textAlign = Paint.Align.LEFT
            subPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(summary.title, 76f, height - 300f, titlePaint)
            canvas.drawText(
                "${WorkoutCelebrationFormatter.formatDurationLabel(summary.durationMinutes)}  •  " +
                    "${WorkoutCelebrationFormatter.formatVolumeKg(summary.totalVolumeKg, weightUnit = weightUnit)}  •  ${summary.totalSets} sets",
                76f,
                height - 210f,
                subPaint
            )
        }

        CelebrationCardKind.BREAKDOWN_PRS -> {
            titlePaint.textAlign = Paint.Align.LEFT
            subPaint.textAlign = Paint.Align.LEFT
            accentPaint.textAlign = Paint.Align.LEFT
            canvas.drawText(summary.title, 76f, 220f, titlePaint)
            canvas.drawText(
                "${WorkoutCelebrationFormatter.formatDurationLabel(summary.durationMinutes)}  •  ${summary.totalSets} sets",
                76f,
                290f,
                subPaint
            )
            canvas.drawText(
                "Volume: ${WorkoutCelebrationFormatter.formatVolumeKg(summary.totalVolumeKg, weightUnit = weightUnit)}",
                76f,
                460f,
                accentPaint
            )
            summary.topExerciseLabel?.let { topEx ->
                canvas.drawText("Top: $topEx", 76f, 550f, subPaint)
            }
            if (summary.prCount > 0) {
                canvas.drawText("${summary.prCount} New PR(s)", 76f, 640f, accentPaint)
            }
        }
    }

    // Footer branding left & @handle right
    val brandTint = if (kind == CelebrationCardKind.PHOTO_OVERLAY || style != ShareCardBackgroundStyle.LIGHT) {
        android.graphics.Color.WHITE
    } else {
        android.graphics.Color.parseColor("#0E0E10")
    }
    val markSizePx = 42
    val markLeft = 76
    val markTop = height - 116
    ContextCompat.getDrawable(context, R.drawable.ic_astra_logo_mark)?.mutate()?.apply {
        setTint(brandTint)
        setBounds(markLeft, markTop, markLeft + markSizePx, markTop + markSizePx)
        draw(canvas)
    }
    val wordmarkHeight = 32
    val wordmarkWidth = (wordmarkHeight * (525f / 100f)).toInt()
    val wmLeft = markLeft + markSizePx + 14
    val wmTop = markTop + (markSizePx - wordmarkHeight) / 2
    ContextCompat.getDrawable(context, R.drawable.ic_astra_wordmark)?.mutate()?.apply {
        setTint(brandTint)
        setBounds(wmLeft, wmTop, wmLeft + wordmarkWidth, wmTop + wordmarkHeight)
        draw(canvas)
    }
    val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textMuted
        textSize = 34f
        textAlign = Paint.Align.RIGHT
    }
    canvas.drawText(summary.handle, width - 76f, height - 86f, handlePaint)
    return bitmap
}

private fun loadPhotoBitmapForCard(context: Context, summary: WorkoutCelebrationSummary): Bitmap? {
    val localPath = summary.photoLocalPath?.takeIf { it.isNotBlank() }
    if (localPath != null && File(localPath).exists()) {
        return BitmapFactory.decodeFile(localPath)
    }
    val uriStr = summary.photoUriString?.takeIf { it.isNotBlank() } ?: return null
    return runCatching {
        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }.getOrNull()
}
