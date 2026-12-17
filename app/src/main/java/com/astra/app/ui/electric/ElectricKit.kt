package com.astra.app.ui.electric

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.effects.rememberElectricPressState
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Shared UI8 Electric sunken container style (#0E0E10 with 1.dp #1F1F23 border).
 */
fun Modifier.electricWell(cornerRadius: Dp = 14.dp): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    this
        .clip(shape)
        .background(AstraTheme.colors.recessedTrack)
        .border(1.dp, AstraTheme.colors.recessedBorder, shape)
}

/**
 * Shared UI8 Electric keycap bevel gradient (#2C2C32 -> #222226) with top specular highlight.
 */
fun Modifier.electricKeycap(
    cornerRadius: Dp = 12.dp,
    accentGlow: Color? = null
): Modifier = composed {
    val shape = RoundedCornerShape(cornerRadius)
    val isDark = AstraTheme.colors.isDark
    val top = if (isDark) ElectricTokens.KeycapTop else AstraTheme.colors.keycapTop
    val bottom = if (isDark) ElectricTokens.KeycapBottom else AstraTheme.colors.keycapBottom
    val specular = AstraTheme.colors.keycapSpecular
    val borderColor = accentGlow ?: AstraTheme.colors.cardBorder

    this
        .clip(shape)
        .background(Brush.verticalGradient(listOf(top, bottom)))
        .border(1.dp, borderColor, shape)
        .drawBehind {
            drawLine(
                color = specular.copy(alpha = 0.85f),
                start = Offset(6.dp.toPx(), 1.dp.toPx()),
                end = Offset(size.width - 6.dp.toPx(), 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
}

@Composable
fun ElectricButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    primaryAccent: Boolean = false,
    animatedGlow: Boolean = false
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val press = rememberElectricPressState(enabled = enabled)
    var burstKey by remember { mutableIntStateOf(0) }
    val isDark = AstraTheme.colors.isDark
    val primaryBgTop = AstraTheme.colors.primaryButtonTop
    val primaryBgBottom = AstraTheme.colors.primaryButtonBottom
    val primaryBorder = AstraTheme.colors.primaryButtonBorder
    val activeGlow = AstraTheme.colors.accentPrimary

    val containerModifier = if (primaryAccent) {
        modifier
            .defaultMinSize(minHeight = 46.dp)
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
            }
            .electricLightningBurst(
                triggerKey = burstKey,
                enabled = enabled,
                cornerRadius = 14.dp
            )
            .electricGlow(
                enabled = enabled,
                animated = animatedGlow,
                color = activeGlow,
                glowColor = primaryBgTop,
                cornerRadius = 14.dp
            )
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        primaryBgTop.copy(alpha = if (enabled) 0.95f else 0.45f),
                        primaryBgBottom.copy(alpha = if (enabled) 1f else 0.45f)
                    )
                )
            )
            .border(1.dp, primaryBorder.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
    } else {
        modifier
            .defaultMinSize(minHeight = 46.dp)
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
            }
            .electricLightningBurst(
                triggerKey = burstKey,
                enabled = enabled,
                cornerRadius = 14.dp
            )
            .electricKeycap(cornerRadius = 14.dp)
    }

    Box(
        modifier = containerModifier.clickable(
            enabled = enabled,
            interactionSource = press.interactionSource,
            indication = null
        ) {
            burstKey += 1
            haptics.confirm(view)
            onClick()
        },
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (primaryAccent) Color.White else AstraTheme.colors.electricIceBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = FontWeight.SemiBold,
                color = if (primaryAccent) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ElectricSplitButton(
    text: String,
    onClick: () -> Unit,
    dropdownItems: List<String>,
    onSelectDropdownItem: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    var menuExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .defaultMinSize(minHeight = 46.dp)
                .electricKeycap(cornerRadius = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .clickable(enabled = enabled) {
                        haptics.confirm(view)
                        onClick()
                    }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(22.dp)
                    .background(AstraTheme.colors.cardBorder)
            )
            Box(
                modifier = Modifier
                    .clickable(enabled = enabled) {
                        haptics.tick(view)
                        menuExpanded = true
                    }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "More actions for $text",
                    tint = AstraTheme.colors.electricIceBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false }
        ) {
            dropdownItems.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        menuExpanded = false
                        haptics.tick(view)
                        onSelectDropdownItem(item)
                    }
                )
            }
        }
    }
}

@Composable
fun ElectricToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accessibilityLabel: String = "Toggle"
) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()
    val activeAccent = AstraTheme.colors.accentPrimary
    val activeGlow = AstraTheme.colors.accentSecondary

    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 0.dp,
        animationSpec = if (config.effectivePhysicsEnabled) {
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        } else {
            snap()
        },
        label = "electricToggleThumb"
    )

    Box(
        modifier = modifier
            .size(width = 56.dp, height = 32.dp)
            .semantics { contentDescription = accessibilityLabel }
            .electricLightningBurst(
                triggerKey = checked,
                enabled = enabled,
                cornerRadius = 11.dp
            )
            .electricGlow(
                enabled = checked && config.effectiveGlowEnabled,
                animated = checked,
                color = activeAccent,
                glowColor = activeGlow,
                cornerRadius = 11.dp,
                blurRadius = 12.dp
            )
            .electricWell(cornerRadius = 11.dp)
            .clickable(enabled = enabled) {
                haptics.tick(view)
                onCheckedChange(!checked)
            }
            .padding(3.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(26.dp)
                .electricKeycap(
                    cornerRadius = 8.dp,
                    accentGlow = if (checked) AstraTheme.colors.accentPrimary.copy(alpha = if (AstraTheme.colors.isDark) 0.75f else 1f) else null
                ),
            contentAlignment = Alignment.Center
        ) {
            val ringColor = if (checked) AstraTheme.colors.accentPrimary else AstraTheme.colors.textTertiary
            Canvas(modifier = Modifier.size(10.dp)) {
                drawCircle(
                    color = ringColor,
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun ElectricVerticalPullSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val handleY by animateDpAsState(targetValue = if (checked) 24.dp else 0.dp, label = "pullSwitchY")
    val activeAccent = AstraTheme.colors.accentPrimary
    val activeDot = AstraTheme.colors.accentSecondary

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .width(38.dp)
                .height(64.dp)
                .electricWell(cornerRadius = 12.dp)
                .clickable(enabled = enabled) {
                    haptics.confirm(view)
                    onCheckedChange(!checked)
                }
                .padding(4.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .offset(y = handleY)
                    .fillMaxWidth()
                    .height(30.dp)
                    .electricKeycap(
                        cornerRadius = 8.dp,
                        accentGlow = if (checked) activeAccent else null
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (checked) activeDot else AstraTheme.colors.textTertiary)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (checked) activeDot else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ElectricChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    accentColor: Color = ElectricTokens.IceGlow
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val isDark = AstraTheme.colors.isDark
    val resolvedAccent = if (isDark && accentColor == ElectricTokens.IceGlow) {
        AstraTheme.colors.accentSecondary
    } else {
        AstraTheme.colors.accentPrimary
    }
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            resolvedAccent.copy(alpha = if (isDark) 0.18f else 0.12f)
        } else {
            AstraTheme.colors.recessedTrack
        },
        animationSpec = tween(180),
        label = "chipContainerColor"
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) {
            if (isDark) Color.White else AstraTheme.colors.accentPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "chipTextColor"
    )

    Surface(
        onClick = {
            haptics.tick(view)
            onClick()
        },
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        border = if (selected) BorderStroke(1.dp, resolvedAccent.copy(alpha = 0.45f)) else null,
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

data class AstraFilterTabItem<T>(
    val value: T,
    val label: String,
    val count: Int? = null
)

/**
 * Clean borderless horizontal filter tabs with optional subtle count labels, soft spring-animated
 * active highlight + 2.dp bottom indicator, and a right fade-edge.
 */
@Composable
fun <T> AstraFilterTabs(
    items: List<AstraFilterTabItem<T>>,
    selectedValue: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    if (items.isEmpty()) return
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val isDark = AstraTheme.colors.isDark
    val activeAccent = AstraTheme.colors.accentPrimary
    val activeText = if (isDark) Color.White else AstraTheme.colors.accentPrimary
    val mutedText = MaterialTheme.colorScheme.onSurfaceVariant

    LazyRow(
        modifier = modifier
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val fadeWidth = 24.dp.toPx().coerceAtMost(size.width * 0.25f)
                if (fadeWidth > 0f) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Black, Color.Black, Color.Transparent),
                            startX = (size.width - fadeWidth).coerceAtLeast(0f),
                            endX = size.width
                        ),
                        blendMode = BlendMode.DstIn
                    )
                }
            },
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(items, key = { "${it.label}_${it.value.hashCode()}" }) { tab ->
            val selected = tab.value == selectedValue
            val bg by animateColorAsState(
                targetValue = if (selected) {
                    activeAccent.copy(alpha = if (isDark) 0.18f else 0.11f)
                } else {
                    Color.Transparent
                },
                animationSpec = tween(180),
                label = "astraFilterTabBg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) activeText else mutedText,
                animationSpec = tween(180),
                label = "astraFilterTabFg"
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg)
                    .clickable {
                        haptics.tick(view)
                        onSelect(tab.value)
                    }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = tab.label,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (tab.count != null && tab.count > 0) {
                            Text(
                                text = tab.count.toString(),
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                fontWeight = FontWeight.Medium,
                                color = if (selected) activeAccent else mutedText.copy(alpha = 0.72f)
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(if (selected) activeAccent else Color.Transparent)
                    )
                }
            }
        }
    }
}

/**
 * Unified sunken track with a smooth spring-animated sliding thumb behind the selected option,
 * supporting optional micro-icons and semantic accent tinting per choice.
 */
@Composable
fun <T> AstraSegmentedPicker(
    options: List<T>,
    selectedOption: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    optionIcon: ((T) -> ImageVector?)? = null,
    optionTint: ((T) -> Color?)? = null
) {
    if (options.isEmpty()) return
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    val selectedIndex = if (selectedOption == null) -1 else options.indexOf(selectedOption)
    val isDark = AstraTheme.colors.isDark
    val semanticTint = if (selectedIndex >= 0) optionTint?.invoke(options[selectedIndex]) else null
    val thumbColor = when {
        semanticTint != null -> semanticTint.copy(alpha = if (isDark) 0.24f else 0.14f)
        isDark -> Color(0xFF25252B)
        else -> MaterialTheme.colorScheme.surface
    }
    val thumbBorder = semanticTint?.copy(alpha = 0.55f) ?: AstraTheme.colors.cardBorder
    val activeText = semanticTint ?: if (isDark) Color.White else AstraTheme.colors.accentPrimary

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(AstraTheme.colors.recessedTrack)
            .border(1.dp, AstraTheme.colors.recessedBorder, RoundedCornerShape(12.dp))
            .padding(3.dp)
    ) {
        val segWidth = maxWidth / options.size
        val offset by animateDpAsState(
            targetValue = segWidth * selectedIndex.coerceAtLeast(0),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "astraSegPickerOffset"
        )

        if (selectedIndex >= 0) {
            Surface(
                modifier = Modifier
                    .offset(x = offset)
                    .width(segWidth)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(9.dp),
                color = thumbColor,
                border = BorderStroke(1.dp, thumbBorder)
            ) {}
        }

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { idx, opt ->
                val isSelected = idx == selectedIndex
                val icon = optionIcon?.invoke(opt)
                val fg = if (isSelected) activeText else MaterialTheme.colorScheme.onSurfaceVariant
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(9.dp))
                        .clickable(enabled = enabled) {
                            if (opt != selectedOption) {
                                haptics.tick(view)
                                onSelect(opt)
                            }
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = optionLabel(opt),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Compact inline property pill (32.dp height) for form/composer actions such as Date, Category,
 * Priority, or Subtask triggers, with zero trailing dots.
 */
@Composable
fun AstraActionTag(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isActive: Boolean = false,
    enabled: Boolean = true,
    accentColor: Color = AstraTheme.colors.accentPrimary
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val isDark = AstraTheme.colors.isDark
    val bg by animateColorAsState(
        targetValue = if (isActive) {
            accentColor.copy(alpha = if (isDark) 0.18f else 0.12f)
        } else {
            AstraTheme.colors.recessedTrack
        },
        animationSpec = tween(160),
        label = "astraActionTagBg"
    )
    val fg = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
        isActive -> accentColor
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = {
            haptics.tick(view)
            onClick()
        },
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = if (isActive) BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)) else null,
        modifier = modifier.height(32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium,
                color = if (!enabled) {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                } else if (isActive) {
                    if (isDark) Color.White else accentColor
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ElectricTagInput(
    tags: List<String>,
    onAddTag: (String) -> Unit,
    onRemoveTag: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Add tag"
) {
    var draft by remember { mutableStateOf("") }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ElectricTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(placeholder) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            ElectricButton(
                text = "Add",
                icon = Icons.Default.Add,
                enabled = draft.isNotBlank(),
                onClick = {
                    val cleaned = draft.trim()
                    if (cleaned.isNotEmpty()) {
                        onAddTag(cleaned)
                        draft = ""
                    }
                }
            )
        }
        if (tags.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tags.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .electricKeycap(cornerRadius = 10.dp)
                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(
                            onClick = {
                                onRemoveTag(tag)
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Remove $tag",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ElectricCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    indeterminate: Boolean = false,
    enabled: Boolean = true
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val active = checked || indeterminate
    val isDark = AstraTheme.colors.isDark
    val activeBlue = AstraTheme.colors.accentPrimary
    val activeBorder = AstraTheme.colors.accentSecondary

    Row(
        modifier = modifier
            .clickable(enabled = enabled) {
                haptics.tick(view)
                onCheckedChange(!checked)
            }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .electricLightningBurst(
                    triggerKey = active,
                    enabled = enabled,
                    cornerRadius = 7.dp,
                    sparkCount = 10
                )
                .electricGlow(
                    enabled = active,
                    animated = false,
                    color = activeBlue,
                    glowColor = if (isDark) ElectricTokens.BlueBright else activeBlue,
                    cornerRadius = 7.dp,
                    blurRadius = 8.dp
                )
                .then(
                    if (active) {
                        Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(activeBlue)
                            .border(1.dp, activeBorder, RoundedCornerShape(7.dp))
                    } else {
                        Modifier.electricKeycap(cornerRadius = 7.dp)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                indeterminate -> Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Indeterminate",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
                checked -> Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Checked",
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        if (label != null) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ElectricChecklistGroup(
    title: String,
    items: List<Pair<String, Boolean>>,
    onToggleItem: (Int) -> Unit,
    onToggleAll: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val checkedCount = items.count { it.second }
    val allChecked = items.isNotEmpty() && checkedCount == items.size
    val someChecked = checkedCount in 1 until items.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 16.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ElectricCheckbox(
                checked = allChecked,
                indeterminate = someChecked,
                onCheckedChange = { onToggleAll(!allChecked) },
                label = title
            )
            Text(
                text = "$checkedCount of ${items.size} on",
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = AstraTheme.colors.electricIceBlue
            )
        }
        items.forEachIndexed { index, (label, isOn) ->
            ElectricCheckbox(
                checked = isOn,
                onCheckedChange = { onToggleItem(index) },
                label = label,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp)
            )
        }
    }
}

@Composable
fun ElectricRadioGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val isDark = AstraTheme.colors.isDark
    val activeBorder = AstraTheme.colors.accentPrimary
    val activeDot = AstraTheme.colors.accentSecondary
    val activeText = if (isDark) ElectricTokens.TextPrimary else AstraTheme.colors.accentPrimary

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .electricLightningBurst(
                        triggerKey = selected,
                        cornerRadius = 12.dp
                    )
                    .electricKeycap(
                        cornerRadius = 12.dp,
                        accentGlow = if (selected) activeBorder else null
                    )
                    .clickable {
                        haptics.tick(view)
                        onSelect(idx)
                    }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(AstraTheme.colors.recessedTrack)
                        .border(
                            width = 1.5.dp,
                            color = if (selected) activeBorder else AstraTheme.colors.cardBorder,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(activeDot)
                        )
                    }
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) activeText else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ElectricDaySelector(
    selectedDays: Set<Int>,
    onToggleDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
    summaryOverride: String? = null
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val isDark = AstraTheme.colors.isDark
    val activeBg = AstraTheme.colors.accentPrimary

    val letters = listOf("S", "M", "T", "W", "T", "F", "S")
    val shortNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val summary = summaryOverride ?: when {
        selectedDays.isEmpty() -> "No schedule set"
        selectedDays == setOf(0, 1, 2, 3, 4, 5, 6) -> "Every day"
        selectedDays == setOf(1, 2, 3, 4, 5) -> "Weekdays"
        selectedDays == setOf(0, 6) -> "Weekends"
        else -> selectedDays.sorted().joinToString(" · ") { shortNames.getOrElse(it) { "" } }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .electricWell(cornerRadius = 14.dp)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            letters.forEachIndexed { dayIndex, letter ->
                val active = dayIndex in selectedDays
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .electricLightningBurst(
                            triggerKey = active,
                            cornerRadius = 9.dp,
                            sparkCount = 10
                        )
                        .electricGlow(
                            enabled = active,
                            animated = false,
                            color = activeBg,
                            glowColor = if (isDark) ElectricTokens.BlueBright else activeBg,
                            cornerRadius = 9.dp,
                            blurRadius = 6.dp
                        )
                        .then(
                            if (active) {
                                Modifier
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(activeBg)
                            } else {
                                Modifier.electricKeycap(cornerRadius = 9.dp)
                            }
                        )
                        .semantics { contentDescription = "Toggle ${shortNames[dayIndex]}" }
                        .clickable {
                            haptics.tick(view)
                            onToggleDay(dayIndex)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Text(
            text = summary,
            style = MaterialTheme.typography.labelMedium,
            color = AstraTheme.colors.electricIceBlue
        )
    }
}

@Composable
fun ElectricKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    allowDecimal: Boolean = true,
    submitLabel: String = "OK"
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(if (allowDecimal) "." else "C", "0", "DEL")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 18.dp)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .electricKeycap(cornerRadius = 12.dp)
                            .clickable {
                                haptics.tick(view)
                                when (key) {
                                    "DEL" -> onBackspace()
                                    "C" -> onBackspace()
                                    else -> onDigit(key[0])
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (key == "DEL") {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Backspace,
                                contentDescription = "Backspace",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.titleLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        ElectricButton(
            text = submitLabel,
            primaryAccent = true,
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ElectricCodeInput(
    code: String,
    modifier: Modifier = Modifier,
    length: Int = 4,
    mask: Boolean = false,
    onClickCell: () -> Unit = {}
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(length.coerceIn(3, 8)) { idx ->
            val ch = code.getOrNull(idx)
            val isCurrent = idx == code.length
            val filled = ch != null
            Box(
                modifier = Modifier
                    .size(width = 46.dp, height = 54.dp)
                    .electricGlow(
                        enabled = isCurrent || filled,
                        animated = isCurrent,
                        color = ElectricTokens.Blue,
                        glowColor = ElectricTokens.IceGlow,
                        cornerRadius = 12.dp,
                        blurRadius = 8.dp
                    )
                    .electricWell(cornerRadius = 12.dp)
                    .clickable(onClick = onClickCell),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        ch == null -> "•"
                        mask -> "●"
                        else -> ch.toString()
                    },
                    style = MaterialTheme.typography.headlineMedium.tabular(),
                    color = if (filled) MaterialTheme.colorScheme.onSurface else AstraTheme.colors.textTertiary
                )
            }
        }
    }
}

@Composable
fun ElectricRangeSlider(
    values: ClosedFloatingPointRange<Float>,
    onValuesChange: (ClosedFloatingPointRange<Float>) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1f)
    val startFrac = ((values.start - valueRange.start) / span).coerceIn(0f, 1f)
    val endFrac = ((values.endInclusive - valueRange.start) / span).coerceIn(startFrac, 1f)
    var widthPx by remember { mutableFloatStateOf(1f) }
    var draggingStart by remember { mutableStateOf(true) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "${values.start.roundToInt()} – ${values.endInclusive.roundToInt()}",
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = AstraTheme.colors.electricIceBlue
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(values, valueRange) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            val frac = (offset.x / widthPx).coerceIn(0f, 1f)
                            draggingStart = abs(frac - startFrac) <= abs(frac - endFrac)
                        },
                        onHorizontalDrag = { change, _ ->
                            val frac = (change.position.x / widthPx).coerceIn(0f, 1f)
                            val mapped = valueRange.start + frac * span
                            val updated = if (draggingStart) {
                                mapped.coerceAtMost(values.endInclusive)..values.endInclusive
                            } else {
                                values.start..mapped.coerceAtLeast(values.start)
                            }
                            if (abs(updated.start - values.start) >= 1f || abs(updated.endInclusive - values.endInclusive) >= 1f) {
                                haptics.tick(view)
                            }
                            onValuesChange(updated)
                        }
                    )
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .electricWell(cornerRadius = 5.dp)
            )
            val usableWidth = (maxWidth - 24.dp).coerceAtLeast(1.dp)
            val startOffset = usableWidth * startFrac
            val fillWidth = (usableWidth * (endFrac - startFrac) + 12.dp).coerceAtLeast(12.dp)
            Box(
                modifier = Modifier
                    .offset(x = startOffset + 6.dp)
                    .width(fillWidth)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Brush.horizontalGradient(listOf(ElectricTokens.Blue, ElectricTokens.IceGlow)))
            )
            Box(
                modifier = Modifier
                    .offset(x = usableWidth * startFrac)
                    .size(24.dp)
                    .electricKeycap(cornerRadius = 7.dp, accentGlow = ElectricTokens.BlueBright)
            )
            Box(
                modifier = Modifier
                    .offset(x = usableWidth * endFrac)
                    .size(24.dp)
                    .electricKeycap(cornerRadius = 7.dp, accentGlow = ElectricTokens.IceGlow)
            )
        }
    }
}

@Composable
fun ElectricBalanceSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = -50f..50f
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1f)
    val frac = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val rounded = value.roundToInt()
    val signText = if (rounded > 0) "+$rounded" else rounded.toString()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text(
                text = signText,
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = AstraTheme.colors.electricIceBlue
            )
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .pointerInput(valueRange) {
                    detectTapGestures { offset ->
                        val nextFrac = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + nextFrac * span)
                    }
                }
                .pointerInput(valueRange) {
                    detectHorizontalDragGestures { change, _ ->
                        val nextFrac = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        onValueChange(valueRange.start + nextFrac * span)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .electricWell(cornerRadius = 5.dp)
            )
            val half = maxWidth / 2f
            val posX = maxWidth * frac
            val startX = if (posX < half) posX else half
            val widthBar = (if (posX < half) half - posX else posX - half).coerceAtLeast(2.dp)
            Box(
                modifier = Modifier
                    .offset(x = startX)
                    .width(widthBar)
                    .height(6.dp)
                    .background(ElectricTokens.BlueBright)
            )
            val thumbOffset = ((maxWidth - 24.dp) * frac).coerceIn(0.dp, maxWidth - 24.dp)
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(24.dp)
                    .electricKeycap(cornerRadius = 7.dp, accentGlow = ElectricTokens.IceGlow)
            )
        }
    }
}

@Composable
fun ElectricVerticalDimmer(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "",
    height: Dp = 156.dp
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val clamped = value.coerceIn(0f, 1f)
    var lastBucket by remember { mutableIntStateOf((clamped * 10f).roundToInt()) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "${(clamped * 100f).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium.tabular(),
            color = AstraTheme.colors.electricIceBlue
        )
        BoxWithConstraints(
            modifier = Modifier
                .width(42.dp)
                .height(height)
                .electricWell(cornerRadius = 14.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val next = (1f - offset.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        haptics.tick(view)
                        onValueChange(next)
                    }
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures { change, _ ->
                        val next = (1f - change.position.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        val bucket = (next * 10f).roundToInt()
                        if (bucket != lastBucket) {
                            lastBucket = bucket
                            haptics.tick(view)
                        }
                        onValueChange(next)
                    }
                }
                .padding(4.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val fillH = (maxHeight * clamped).coerceAtLeast(6.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(fillH)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(ElectricTokens.IceGlow, ElectricTokens.Blue.copy(alpha = 0.72f))
                        )
                    )
            )
            val knobY = -((maxHeight - 20.dp) * clamped).coerceIn(0.dp, (maxHeight - 20.dp).coerceAtLeast(0.dp))
            Box(
                modifier = Modifier
                    .offset(y = knobY)
                    .fillMaxWidth()
                    .height(20.dp)
                    .electricKeycap(cornerRadius = 7.dp, accentGlow = ElectricTokens.IceGlow)
            )
        }
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ElectricEqualizer(
    bands: List<Pair<String, Float>>,
    onBandChange: (Int, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 18.dp)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        bands.forEachIndexed { idx, (label, level) ->
            ElectricVerticalDimmer(
                value = level,
                onValueChange = { onBandChange(idx, it) },
                label = label,
                height = 132.dp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ElectricXYPad(
    xValue: Float,
    yValue: Float,
    onValueChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    xLabel: String = "Stress",
    yLabel: String = "Energy"
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val x = xValue.coerceIn(0f, 1f)
    val y = yValue.coerceIn(0f, 1f)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "$xLabel ${(x * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = AstraTheme.colors.electricIceBlue
            )
            Text(
                text = "$yLabel ${(y * 100f).roundToInt()}%",
                style = MaterialTheme.typography.labelMedium.tabular(),
                color = AstraTheme.colors.electricIceBlue
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .electricWell(cornerRadius = 18.dp)
                .pointerInput(Unit) {
                    detectTapGestures { pos ->
                        val nx = (pos.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        val ny = (1f - pos.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        haptics.tick(view)
                        onValueChange(nx, ny)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val nx = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        val ny = (1f - change.position.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                        onValueChange(nx, ny)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val px = size.width * x
                val py = size.height * (1f - y)
                drawLine(
                    color = ElectricTokens.Blue.copy(alpha = 0.45f),
                    start = Offset(px, 0f),
                    end = Offset(px, size.height),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = ElectricTokens.Blue.copy(alpha = 0.45f),
                    start = Offset(0f, py),
                    end = Offset(size.width, py),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawCircle(
                    color = ElectricTokens.BlueBright.copy(alpha = 0.25f),
                    radius = 20.dp.toPx(),
                    center = Offset(px, py)
                )
                drawCircle(
                    color = ElectricTokens.IceGlow,
                    radius = 9.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }
    }
}

@Composable
fun ElectricScrubNumber(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    step: Float = 2.5f,
    unit: String = "kg",
    valueRange: ClosedFloatingPointRange<Float> = 0f..500f
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val formatted = if (value % 1f == 0f) value.roundToInt().toString() else String.format("%.1f", value)

    Row(
        modifier = modifier
            .electricWell(cornerRadius = 12.dp)
            .pointerInput(value, step, valueRange) {
                detectHorizontalDragGestures { _, dragAmount ->
                    dragAccum += dragAmount
                    val threshold = 18f
                    if (abs(dragAccum) >= threshold) {
                        val steps = (dragAccum / threshold).toInt()
                        dragAccum -= steps * threshold
                        val next = (value + steps * step).coerceIn(valueRange.start, valueRange.endInclusive)
                        if (next != value) {
                            haptics.tick(view)
                            onValueChange(next)
                        }
                    }
                }
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "‹",
            style = MaterialTheme.typography.titleMedium,
            color = AstraTheme.colors.electricIceBlue
        )
        Text(
            text = "$formatted $unit",
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = "›",
            style = MaterialTheme.typography.titleMedium,
            color = AstraTheme.colors.electricIceBlue
        )
    }
}

@Composable
fun ElectricTimerPill(
    timeText: String,
    progress: Float,
    isRunning: Boolean,
    onTogglePlayPause: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    Column(
        modifier = modifier
            .electricGlow(
                enabled = isRunning,
                animated = isRunning,
                color = ElectricTokens.Blue,
                glowColor = ElectricTokens.BlueBright,
                cornerRadius = 18.dp,
                blurRadius = 10.dp
            )
            .electricKeycap(cornerRadius = 18.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    haptics.tick(view)
                    onTogglePlayPause()
                },
                modifier = Modifier
                    .size(34.dp)
                    .electricWell(cornerRadius = 10.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pause timer" else "Start timer",
                    tint = AstraTheme.colors.electricIceBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = timeText,
                style = MaterialTheme.typography.titleLarge.tabular(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            IconButton(
                onClick = {
                    haptics.tick(view)
                    onReset()
                },
                modifier = Modifier
                    .size(34.dp)
                    .electricWell(cornerRadius = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Replay,
                    contentDescription = "Reset timer",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .electricWell(cornerRadius = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(listOf(ElectricTokens.Blue, ElectricTokens.IceGlow)))
            )
        }
    }
}

private fun formatTrackDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "$mins:${secs.toString().padStart(2, '0')}"
}

@Composable
fun ElectricMediaPlayerCard(
    title: String,
    artistAndSource: String,
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float = 0.4f,
    positionMs: Long = 0L,
    durationMs: Long = 0L,
    onSeekProgress: ((Float) -> Unit)? = null,
    onSkipBackward15s: (() -> Unit)? = null,
    onSkipForward15s: (() -> Unit)? = null
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .electricKeycap(cornerRadius = 18.dp)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title.ifBlank { "No track active" },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = artistAndSource,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (onSeekProgress != null && durationMs > 0L) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ElectricSlider(
                    value = clampedProgress,
                    onValueChange = { nextFrac -> onSeekProgress(nextFrac.coerceIn(0f, 1f)) },
                    valueRange = 0f..1f,
                    playTickOnStep = false,
                    accessibilityLabel = "Seek playback position",
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatTrackDurationMs(positionMs),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTrackDurationMs(durationMs),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .electricWell(cornerRadius = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = clampedProgress)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(ElectricTokens.Blue, ElectricTokens.IceGlow)))
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .electricKeycap(cornerRadius = 12.dp)
                    .clickable { onPrevious() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous track", tint = MaterialTheme.colorScheme.onSurface)
            }
            if (onSkipBackward15s != null) {
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .electricKeycap(cornerRadius = 12.dp)
                        .clickable { onSkipBackward15s() }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "-15s",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .electricGlow(enabled = isPlaying, animated = isPlaying, cornerRadius = 14.dp)
                    .electricKeycap(cornerRadius = 14.dp, accentGlow = if (isPlaying) AstraTheme.colors.electricBlue else null)
                    .clickable { onTogglePlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = AstraTheme.colors.electricIceBlue
                )
            }
            if (onSkipForward15s != null) {
                Box(
                    modifier = Modifier
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .electricKeycap(cornerRadius = 12.dp)
                        .clickable { onSkipForward15s() }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+15s",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .electricKeycap(cornerRadius = 12.dp)
                    .clickable { onNext() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = "Next track", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

sealed interface ElectricDockBadge {
    data class Counter(val count: Int) : ElectricDockBadge
    data object EventDot : ElectricDockBadge
}

data class ElectricDockTab(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val badge: ElectricDockBadge? = null
)

@Composable
fun ElectricFloatingDock(
    items: List<ElectricDockTab>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val capsuleBg = AstraTheme.colors.dockContainer
    val capsuleBorder = AstraTheme.colors.dockBorder
    val capsuleBorderBrush = AstraTheme.colors.cardBorderBrush?.takeIf { AstraTheme.colors.hasCustomBackdrop }
    val activePillBg = AstraTheme.colors.dockActivePill
    val activePillBorder = AstraTheme.colors.dockActivePillBorder
    val activeIconTint = AstraTheme.colors.dockActiveIcon
    val inactiveIconTint = AstraTheme.colors.dockInactiveIcon
    val eventRed = Color(0xFFFF3B30)

    val selectedIndex = items.indexOfFirst { it.selected }

    Surface(
        tonalElevation = 0.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
            .height(64.dp),
        shape = RoundedCornerShape(32.dp),
        color = capsuleBg,
        border = if (capsuleBorderBrush != null) BorderStroke(1.dp, capsuleBorderBrush) else BorderStroke(1.dp, capsuleBorder)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            if (selectedIndex >= 0) {
                val slotWidth = maxWidth / items.size
                val pillOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "electricDockPillOffset"
                )
                Box(
                    modifier = Modifier
                        .offset(x = pillOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .background(activePillBg)
                        .border(1.dp, activePillBorder, RoundedCornerShape(26.dp))
                )
            }

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, item ->
                    val cutoutColor = if (item.selected) activePillBg else capsuleBg
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .electricLightningBurst(
                                triggerKey = item.selected,
                                cornerRadius = 26.dp,
                                sparkCount = 10
                            )
                            .semantics { contentDescription = item.label }
                            .clickable {
                                haptics.tick(view)
                                onSelect(index)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier.size(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = if (item.selected) activeIconTint else inactiveIconTint,
                                    modifier = Modifier.size(21.dp)
                                )
                                when (val badge = item.badge) {
                                    is ElectricDockBadge.Counter -> if (badge.count > 0) {
                                        val countText = if (badge.count > 99) "99+" else badge.count.toString()
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .defaultMinSize(minWidth = 15.dp, minHeight = 15.dp)
                                                .clip(CircleShape)
                                                .background(eventRed)
                                                .border(1.5.dp, cutoutColor, CircleShape)
                                                .padding(horizontal = 3.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = countText,
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                lineHeight = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    ElectricDockBadge.EventDot -> {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(cutoutColor)
                                                .padding(1.5.dp)
                                                .clip(CircleShape)
                                                .background(eventRed)
                                        )
                                    }
                                    null -> Unit
                                }
                            }
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp
                                ),
                                fontWeight = if (item.selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (item.selected) activeIconTint else inactiveIconTint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@JvmName("ElectricFloatingDockLegacy")
@Composable
fun ElectricFloatingDock(
    items: List<Triple<String, ImageVector, Boolean>>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    ElectricFloatingDock(
        items = items.map { (label, icon, selected) ->
            ElectricDockTab(
                label = label,
                icon = icon,
                selected = selected
            )
        },
        onSelect = onSelect,
        modifier = modifier
    )
}

@Composable
fun ElectricDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null
) {
    val isDark = AstraTheme.colors.isDark
    val surfaceBg = if (AstraTheme.colors.hasCustomBackdrop) {
        Color(0xFF1C142B).copy(alpha = 0.92f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderCol = AstraTheme.colors.cardBorder
    val borderBrush = AstraTheme.colors.cardBorderBrush
    val specularCol = if (isDark) Color(0xFF3E3E4A) else Color.White

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(24.dp),
            color = surfaceBg,
            border = if (borderBrush != null) BorderStroke(1.dp, borderBrush) else BorderStroke(1.dp, borderCol)
        ) {
            Column(
                modifier = Modifier
                    .drawBehind {
                        drawLine(
                            color = specularCol.copy(alpha = 0.7f),
                            start = Offset(20.dp.toPx(), 1.dp.toPx()),
                            end = Offset(size.width - 20.dp.toPx(), 1.dp.toPx()),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (title != null) {
                    ProvideTextStyle(
                        value = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        title()
                    }
                }
                if (text != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 460.dp)
                    ) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            text()
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (dismissButton != null) {
                        dismissButton()
                    }
                    confirmButton()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ElectricBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = AstraTheme.colors.isDark
    val surfaceBg = if (AstraTheme.colors.hasCustomBackdrop) {
        Color(0xFF1C142B).copy(alpha = 0.94f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val topSpecular = if (AstraTheme.colors.hasCustomBackdrop) AstraTheme.colors.accentPrimary.copy(alpha = 0.45f) else AstraTheme.colors.cardBorder
    val handleCol = if (isDark) Color(0xFF3E3E48) else Color(0xFFD6D5D0)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = surfaceBg,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(topSpecular)
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(handleCol)
                )
                Spacer(Modifier.height(8.dp))
            }
        }
    ) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(6.dp))
        }
        content()
    }
}

@Composable
fun ElectricTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    supportingText: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    shape: Shape = RoundedCornerShape(14.dp),
    showClearButton: Boolean = true
) {
    val isDark = AstraTheme.colors.isDark
    var isFocused by remember { mutableStateOf(false) }

    val wellBg = AstraTheme.colors.recessedTrack
    val idleBorder = AstraTheme.colors.recessedBorder
    val focusAccent = AstraTheme.colors.accentPrimary
    val activeBorder = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> focusAccent
        else -> idleBorder
    }
    val resolvedTextStyle = textStyle.copy(
        color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    )

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (label != null) {
            ProvideTextStyle(
                value = MaterialTheme.typography.labelMedium.copy(
                    color = when {
                        isError -> MaterialTheme.colorScheme.error
                        isFocused -> AstraTheme.colors.accentPrimary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Medium
                )
            ) {
                label()
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .electricGlow(
                    enabled = isFocused && enabled && !isError,
                    animated = false,
                    color = focusAccent,
                    glowColor = if (isDark) ElectricTokens.BlueBright else focusAccent,
                    cornerRadius = 14.dp,
                    blurRadius = 10.dp
                )
                .clip(shape)
                .background(wellBg)
                .border(width = if (isFocused) 1.5.dp else 1.dp, color = activeBorder, shape = shape)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (leadingIcon != null) {
                    CompositionLocalProvider(
                        LocalContentColor provides if (isFocused) focusAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        leadingIcon()
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && placeholder != null) {
                        ProvideTextStyle(
                            value = resolvedTextStyle.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            )
                        ) {
                            placeholder()
                        }
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        textStyle = resolvedTextStyle,
                        cursorBrush = SolidColor(focusAccent),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        visualTransformation = visualTransformation,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }

                if (showClearButton && enabled && !readOnly && value.isNotEmpty()) {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear text",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (trailingIcon != null) {
                    CompositionLocalProvider(
                        LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant
                    ) {
                        trailingIcon()
                    }
                }
            }
        }

        if (supportingText != null) {
            ProvideTextStyle(
                value = MaterialTheme.typography.labelSmall.copy(
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                supportingText()
            }
        }
    }
}

@Composable
fun ElectricWheelTimePicker(
    hour: Int,
    minute: Int,
    onTimeChanged: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val safeHour = hour.coerceIn(0, 23)
    val safeMinute = minute.coerceIn(0, 59)

    val hours = remember { (0..23).toList() }
    val minutes = remember { (0..59).toList() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .electricWell(cornerRadius = 18.dp)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ElectricTimeWheelColumn(
            values = hours,
            selectedValue = safeHour,
            label = "HOUR",
            onSelect = { nextH ->
                if (nextH != safeHour) {
                    haptics.tick(view)
                    onTimeChanged(nextH, safeMinute)
                }
            },
            modifier = Modifier.weight(1f)
        )
        Text(
            text = ":",
            style = MaterialTheme.typography.headlineMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = AstraTheme.colors.electricIceBlue
        )
        ElectricTimeWheelColumn(
            values = minutes,
            selectedValue = safeMinute,
            label = "MIN",
            onSelect = { nextM ->
                if (nextM != safeMinute) {
                    haptics.tick(view)
                    onTimeChanged(safeHour, nextM)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ElectricTimeWheelColumn(
    values: List<Int>,
    selectedValue: Int,
    label: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = AstraTheme.colors.isDark
    val selectedIdx = values.indexOf(selectedValue).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selectedIdx)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()

    LaunchedEffect(selectedIdx) {
        if (listState.firstVisibleItemIndex != selectedIdx) {
            listState.scrollToItem(selectedIdx)
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { idx ->
                values.getOrNull(idx)?.let { item ->
                    if (item != selectedValue && !listState.isScrollInProgress) {
                        onSelect(item)
                    }
                }
            }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .electricKeycap(
                        cornerRadius = 10.dp,
                        accentGlow = AstraTheme.colors.accentPrimary
                    )
            )
            LazyColumn(
                state = listState,
                flingBehavior = flingBehavior,
                contentPadding = PaddingValues(vertical = 36.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(values) { idx, item ->
                    val isCenter = item == selectedValue
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .clickable {
                                scope.launch { listState.animateScrollToItem(idx) }
                                onSelect(item)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCenter) {
                                if (isDark) ElectricTokens.TextPrimary else AstraTheme.colors.accentPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ElectricDatePickerDialog(
    selectedDate: LocalDate,
    onSelectDate: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Select Date",
    highlightedDays: Set<LocalDate> = emptySet(),
    showTodayShortcut: Boolean = true
) {
    var pendingDate by remember(selectedDate) { mutableStateOf(selectedDate) }
    var displayMonth by remember(selectedDate) { mutableStateOf(YearMonth.from(selectedDate)) }
    val monthFmt = remember { DateTimeFormatter.ofPattern("MMMM yyyy") }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { displayMonth = displayMonth.minusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(
                        text = displayMonth.format(monthFmt),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { displayMonth = displayMonth.plusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
                ElectricCalendarGrid(
                    month = displayMonth,
                    selectedDate = pendingDate,
                    highlightedDays = highlightedDays,
                    onSelectDate = { d ->
                        pendingDate = d
                        displayMonth = YearMonth.from(d)
                    }
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Select",
                onClick = {
                    onSelectDate(pendingDate)
                    onDismiss()
                },
                primaryAccent = true
            )
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (showTodayShortcut) {
                    ElectricButton(
                        text = "Today",
                        onClick = {
                            onSelectDate(LocalDate.now())
                            onDismiss()
                        }
                    )
                }
                ElectricButton(
                    text = "Cancel",
                    onClick = onDismiss
                )
            }
        }
    )
}

/**
 * Beveled 38.dp square keycap icon button with top specular highlight and optional alert dot.
 */
@Composable
fun ElectricIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    active: Boolean = false,
    badgeDot: Boolean = false,
    sizeDp: Dp = 38.dp
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    var burstKey by remember { mutableIntStateOf(0) }
    val activeAccent = if (active) AstraTheme.colors.electricBlue else null
    val resolvedTint = if (active) AstraTheme.colors.electricIceBlue else tint
    val badgeCutout = AstraTheme.colors.recessedTrack

    val cornerDp = if (sizeDp <= 34.dp) 10.dp else 11.dp
    val iconSize = if (sizeDp <= 34.dp) 17.dp else 19.dp

    Box(
        modifier = modifier
            .size(sizeDp)
            .electricKeycap(cornerRadius = cornerDp, accentGlow = activeAccent)
            .electricLightningBurst(
                triggerKey = burstKey,
                cornerRadius = cornerDp,
                primaryColor = activeAccent ?: ElectricTokens.BlueBright
            )
            .clickable {
                haptics.tick(view)
                burstKey += 1
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = resolvedTint,
            modifier = Modifier.size(iconSize)
        )
        if (badgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 5.dp, end = 5.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeCutout)
                    .padding(1.5.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3B30))
            )
        }
    }
}

/**
 * Borderless Electric screen header with bold title, optional status badge,
 * optional navigation keycap, beveled action keycaps, and optional segmented bar below.
 */
@Composable
fun ElectricTopBar(
    title: String,
    modifier: Modifier = Modifier,
    titleContent: (@Composable () -> Unit)? = null,
    subtitle: String? = null,
    subtitleContent: (@Composable () -> Unit)? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    statusBadge: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (navigationIcon != null) {
                navigationIcon()
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (titleContent != null) {
                        titleContent()
                    } else {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    if (statusBadge != null) {
                        statusBadge()
                    }
                }
                if (subtitleContent != null) {
                    subtitleContent()
                } else if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }
        if (bottomContent != null) {
            bottomContent()
        }
    }
}
