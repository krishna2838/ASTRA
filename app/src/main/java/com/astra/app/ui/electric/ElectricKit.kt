package com.astra.app.ui.electric

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.Backspace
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.effects.rememberElectricPressState
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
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
    val primaryBgTop = if (isDark) ElectricTokens.BlueBright else Color(0xFF3B82F6)
    val primaryBgBottom = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val primaryBorder = if (isDark) ElectricTokens.IceGlow else Color(0xFF1D4ED8)
    val activeGlow = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)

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
    val isDark = AstraTheme.colors.isDark
    val activeAccent = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val activeGlow = if (isDark) ElectricTokens.BlueBright else Color(0xFF2563EB)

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
                animated = false,
                color = activeAccent,
                glowColor = activeGlow,
                cornerRadius = 11.dp,
                blurRadius = 10.dp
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
                    accentGlow = if (checked) (if (isDark) ElectricTokens.IceGlow.copy(alpha = 0.75f) else Color(0xFF2563EB)) else null
                ),
            contentAlignment = Alignment.Center
        ) {
            val ringColor = if (checked) (if (isDark) ElectricTokens.IceGlow else Color(0xFF1D4ED8)) else AstraTheme.colors.textTertiary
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
    val isDark = AstraTheme.colors.isDark
    val activeAccent = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val activeDot = if (isDark) ElectricTokens.IceGlow else Color(0xFF1D4ED8)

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
    val press = rememberElectricPressState(enabled = enabled)
    val isDark = AstraTheme.colors.isDark
    val activeAccent = if (isDark) accentColor else Color(0xFF2563EB)
    val activeText = if (isDark) ElectricTokens.TextPrimary else Color(0xFF1D4ED8)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = press.scale
                scaleY = press.scale
            }
            .electricLightningBurst(
                triggerKey = selected,
                enabled = enabled,
                cornerRadius = 12.dp
            )
            .electricGlow(
                enabled = selected,
                animated = false,
                color = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB),
                glowColor = activeAccent,
                cornerRadius = 12.dp,
                blurRadius = 8.dp
            )
            .electricKeycap(
                cornerRadius = 12.dp,
                accentGlow = if (selected) activeAccent.copy(alpha = if (isDark) 0.7f else 1f) else null
            )
            .clickable(
                enabled = enabled,
                interactionSource = press.interactionSource,
                indication = null
            ) {
                haptics.tick(view)
                onClick()
            }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeText else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (selected) activeAccent else AstraTheme.colors.textTertiary.copy(alpha = 0.45f))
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
            OutlinedTextField(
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
    val activeBlue = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val activeBorder = if (isDark) ElectricTokens.IceGlow else Color(0xFF1D4ED8)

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
    val activeBorder = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)
    val activeDot = if (isDark) ElectricTokens.IceGlow else Color(0xFF1D4ED8)
    val activeText = if (isDark) ElectricTokens.TextPrimary else Color(0xFF1D4ED8)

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
    val activeBg = if (isDark) ElectricTokens.Blue else Color(0xFF2563EB)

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

@Composable
fun ElectricMediaPlayerCard(
    title: String,
    artistAndSource: String,
    isPlaying: Boolean,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float = 0.4f
) {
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .electricKeycap(cornerRadius = 12.dp)
                    .clickable {
                        onPrevious()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous track", tint = MaterialTheme.colorScheme.onSurface)
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .electricGlow(enabled = isPlaying, animated = isPlaying, cornerRadius = 14.dp)
                    .electricKeycap(cornerRadius = 14.dp, accentGlow = if (isPlaying) AstraTheme.colors.electricBlue else null)
                    .clickable {
                        onTogglePlayPause()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = AstraTheme.colors.electricIceBlue
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .electricKeycap(cornerRadius = 12.dp)
                    .clickable {
                        onNext()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SkipNext, contentDescription = "Next track", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}
