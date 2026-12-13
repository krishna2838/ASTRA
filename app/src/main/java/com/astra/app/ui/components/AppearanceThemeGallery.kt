package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.electricWell
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.AstraThemeRegistry
import com.astra.app.ui.theme.AstraThemeSpec

/**
 * Reusable "Appearance & Customized Themes" gallery displaying Standard Mode (Dark | Light | System)
 * alongside the extensible horizontal Customized Themes swatch preview strip.
 */
@Composable
fun AppearanceThemeGallery(
    currentThemeMode: ThemeMode,
    currentCustomThemeId: String?,
    onSelectStandardMode: (ThemeMode) -> Unit,
    onSelectCustomTheme: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCustomSelected = AstraThemeRegistry.findById(currentCustomThemeId) != null

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Standard Mode",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(ThemeMode.DARK, ThemeMode.LIGHT, ThemeMode.SYSTEM).forEach { mode ->
                val isSelected = !hasCustomSelected && currentThemeMode == mode
                ElectricChip(
                    label = mode.label,
                    selected = isSelected,
                    onClick = { onSelectStandardMode(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Customized Themes",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ElectricStatusBadge(
                label = "${AstraThemeRegistry.customizedThemes.size} Installed",
                active = hasCustomSelected
            )
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(AstraThemeRegistry.customizedThemes, key = { it.id }) { spec ->
                val selected = currentCustomThemeId == spec.id
                CustomThemePreviewCard(
                    spec = spec,
                    selected = selected,
                    onClick = { onSelectCustomTheme(spec.id) }
                )
            }

            item(key = "more_custom_themes_slot") {
                Box(
                    modifier = Modifier
                        .width(156.dp)
                        .height(142.dp)
                        .electricWell(cornerRadius = 18.dp)
                        .padding(14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = AstraTheme.colors.accentSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = AstraThemeRegistry.CUSTOM_THEMES_COMING_SOON_TITLE,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = AstraThemeRegistry.CUSTOM_THEMES_COMING_SOON_SUBTITLE,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomThemePreviewCard(
    spec: AstraThemeSpec,
    selected: Boolean,
    onClick: () -> Unit
) {
    val activeBorder = if (selected) spec.accentPrimary else AstraTheme.colors.cardBorder
    Surface(
        modifier = Modifier
            .width(178.dp)
            .height(142.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = if (selected) {
            BorderStroke(1.5.dp, spec.cardBorderBrush)
        } else {
            BorderStroke(1.dp, SolidColor(activeBorder))
        }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Live mini artwork / swatch preview banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val c0 = spec.previewSwatches.getOrElse(0) { Color(0xFF121326) }
                    val c1 = spec.previewSwatches.getOrElse(1) { Color(0xFF4A2545) }
                    val accent = spec.previewSwatches.getOrElse(2) { spec.accentPrimary }
                    val accent2 = spec.previewSwatches.getOrElse(3) { spec.accentSecondary }

                    drawRect(
                        brush = Brush.verticalGradient(listOf(c0, c1))
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(accent.copy(alpha = 0.36f), Color.Transparent),
                            center = Offset(w * 0.72f, h * 0.45f),
                            radius = w * 0.48f
                        ),
                        radius = w * 0.48f,
                        center = Offset(w * 0.72f, h * 0.45f)
                    )
                    val mtn = Path().apply {
                        moveTo(0f, h * 0.78f)
                        lineTo(w * 0.25f, h * 0.56f)
                        lineTo(w * 0.48f, h * 0.72f)
                        lineTo(w * 0.72f, h * 0.48f)
                        lineTo(w, h * 0.68f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(mtn, color = Color(0xFF150E24))
                    drawCircle(color = accent2, radius = 3.dp.toPx(), center = Offset(w * 0.16f, h * 0.26f))
                }

                // Mini frosted glass pill inside swatch preview
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(spec.cardFill)
                        .border(0.8.dp, spec.cardBorderBrush, RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = spec.accentPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = if (selected) "Active" else "Glass",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF8FAFC),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected theme",
                        tint = spec.accentPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(spec.accentPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(spec.accentSecondary)
                    )
                }
                Text(
                    text = spec.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
