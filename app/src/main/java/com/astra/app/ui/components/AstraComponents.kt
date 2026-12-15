package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.electricKeycap
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalAstraColors
import com.astra.app.ui.theme.bentoHeroExtendedColors
import kotlin.math.min

/**
 * Shared rounded bento container used across all ASTRA screens.
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = AstraTheme.colors.cardBorder,
    borderBrush: androidx.compose.ui.graphics.Brush? = null,
    contentColor: Color = contentColorFor(containerColor),
    cornerRadius: Dp = 16.dp,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }
    val effectiveBrush = borderBrush ?: AstraTheme.colors.cardBorderBrush?.takeIf {
        containerColor == MaterialTheme.colorScheme.surface && borderColor == AstraTheme.colors.cardBorder
    }

    Surface(
        modifier = baseModifier,
        shape = shape,
        color = containerColor,
        contentColor = contentColor,
        border = if (effectiveBrush != null) BorderStroke(1.dp, effectiveBrush) else BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * High-contrast Bento hero container: renders as Matte Jet Black (#0E0E10) with #FFFFFF text and
 * #FF4522 Signal Vermilion accents in Light Mode, while matching the active theme surface in Dark
 * and Customized themes.
 */
@Composable
fun BentoHeroCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    contentPadding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = AstraTheme.colors
    if (!colors.bentoHeroDarkMode) {
        BentoCard(
            modifier = modifier,
            containerColor = colors.contrastHeroCard,
            borderColor = colors.contrastHeroBorder,
            contentColor = colors.contrastHeroContent,
            cornerRadius = cornerRadius,
            contentPadding = contentPadding,
            onClick = onClick
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.contrastHeroContent) {
                content()
            }
        }
        return
    }
    val heroExtended = remember(colors) { bentoHeroExtendedColors(colors) }
    val heroScheme = MaterialTheme.colorScheme.copy(
        primary = colors.contrastHeroAccent,
        onPrimary = Color.White,
        surface = colors.contrastHeroCard,
        onSurface = colors.contrastHeroContent,
        onSurfaceVariant = colors.contrastHeroMuted,
        surfaceVariant = Color(0xFF18181D),
        outline = colors.contrastHeroBorder,
        outlineVariant = colors.contrastHeroBorder
    )
    BentoCard(
        modifier = modifier,
        containerColor = colors.contrastHeroCard,
        borderColor = colors.contrastHeroBorder,
        contentColor = colors.contrastHeroContent,
        cornerRadius = cornerRadius,
        contentPadding = contentPadding,
        onClick = onClick
    ) {
        CompositionLocalProvider(
            LocalAstraColors provides heroExtended,
            LocalContentColor provides colors.contrastHeroContent
        ) {
            MaterialTheme(colorScheme = heroScheme) {
                content()
            }
        }
    }
}

/**
 * Reusable circular percentage ring (used for calorie budget and weekly progress).
 */
@Composable
fun StatRing(
    progress: Float,
    centerText: String,
    modifier: Modifier = Modifier,
    ringColor: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    ringSize: Dp = 88.dp,
    strokeWidth: Dp = 9.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(ringSize)) {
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
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * min(clamped, 1f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Text(
            text = centerText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Small rounded pill label for macros, level badges, and streaks.
 */
@Composable
fun PillChip(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    leadingTint: Color = MaterialTheme.colorScheme.secondary,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = AstraTheme.colors.divider,
    onClick: (() -> Unit)? = null
) {
    val clickMod = if (onClick != null) {
        modifier
            .defaultMinSize(minHeight = 36.dp)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Surface(
        modifier = clickMod,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = leadingTint,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Primary filled teal button with 44dp minimum touch target.
 */
@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    animatedGlow: Boolean = true
) {
    var burstKey by remember { mutableIntStateOf(0) }
    val glowColor = AstraTheme.colors.accentInk
    val glowBright = AstraTheme.colors.accentPrimary
    Button(
        onClick = {
            burstKey += 1
            onClick()
        },
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (AstraTheme.colors.bentoHeroDarkMode) AstraTheme.colors.accentInk else MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .electricLightningBurst(
                triggerKey = burstKey,
                enabled = enabled,
                cornerRadius = 12.dp
            )
            .electricGlow(
                enabled = enabled,
                animated = animatedGlow,
                color = glowColor,
                glowColor = glowBright,
                cornerRadius = 12.dp,
                blurRadius = 14.dp
            )
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Secondary pill/rectangle CTA matching elevated dark charcoal styling (#1C1C1E + #2C2C2E border).
 */
@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AstraTheme.colors.secondaryButtonContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, AstraTheme.colors.secondaryButtonBorder),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 11.dp),
        modifier = modifier.defaultMinSize(minHeight = 46.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 38dp beveled keycap icon button.
 */
@Composable
fun SecondaryIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    ElectricIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        modifier = modifier,
        tint = tint
    )
}

/**
 * 38dp beveled keycap user initials avatar button placed top-right on main screens.
 */
@Composable
fun ProfileAvatarButton(
    name: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "A" }
    var burstKey by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .electricKeycap(cornerRadius = 20.dp)
            .electricLightningBurst(burstKey)
            .clickable(onClick = {
                burstKey += 1
                onClick()
            })
            .semantics { contentDescription = "Open profile ($initials)" },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Settings row with leading icon, label, optional subtitle, and trailing chevron.
 */
@Composable
fun SettingsListRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Section title with optional trailing action like "View all >" or "Full report >".
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 34.dp)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Icon-only 40.dp circular ASTRA AI obsidian trigger button (#18181D surface,
 * 1.dp #3E8EF7 luminous border, subtle blue glow, 20.dp custom vector prism/spark emblem).
 */
@Composable
fun AiCoachHeaderPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fill = if (AstraTheme.colors.isDark) Color(0xFF18181D) else Color(0xFFFFFFFF)
    val emblemTint = AstraTheme.colors.accentPrimary
    val rimColor = AstraTheme.colors.accentPrimary
    var burstKey by remember { mutableIntStateOf(0) }

    Surface(
        modifier = modifier
            .size(40.dp)
            .semantics { contentDescription = "Open AI Coach" }
            .electricGlow(
                enabled = true,
                animated = false,
                color = AstraTheme.colors.accentPrimary,
                glowColor = AstraTheme.colors.accentSecondary,
                cornerRadius = 20.dp,
                blurRadius = 10.dp,
                borderWidth = 1.dp
            )
            .electricLightningBurst(burstKey)
            .clip(CircleShape)
            .clickable {
                burstKey += 1
                onClick()
            },
        shape = CircleShape,
        color = fill,
        border = BorderStroke(1.dp, rimColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            AstraAiEmblem(emblemTint = emblemTint)
        }
    }
}

@Composable
fun AstraAiEmblem(
    modifier: Modifier = Modifier,
    sizeDp: androidx.compose.ui.unit.Dp = 20.dp,
    emblemTint: Color = AstraTheme.colors.accentPrimary
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Outer orbital spark ring arc
        drawCircle(
            color = emblemTint.copy(alpha = 0.28f),
            radius = min(w, h) * 0.44f,
            style = Stroke(width = 1.3.dp.toPx())
        )

        // ASTRA 4-point geometric prism / star emblem
        val rOuter = min(w, h) * 0.45f
        val rInner = min(w, h) * 0.14f
        val prismPath = Path().apply {
            moveTo(cx, cy - rOuter)
            lineTo(cx + rInner, cy - rInner)
            lineTo(cx + rOuter, cy)
            lineTo(cx + rInner, cy + rInner)
            lineTo(cx, cy + rOuter)
            lineTo(cx - rInner, cy + rInner)
            lineTo(cx - rOuter, cy)
            lineTo(cx - rInner, cy - rInner)
            close()
        }
        drawPath(
            path = prismPath,
            brush = Brush.linearGradient(
                listOf(Color.White, emblemTint)
            ),
            style = Stroke(
                width = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
        drawPath(
            path = prismPath,
            color = emblemTint.copy(alpha = 0.45f)
        )
        // Inner core node
        drawCircle(
            color = Color.White,
            radius = rInner * 0.55f,
            center = Offset(cx, cy)
        )
    }
}
