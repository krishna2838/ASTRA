package com.astra.app.ui.components

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.ui.electric.AstraFilterTabItem
import com.astra.app.ui.electric.AstraFilterTabs
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import com.astra.app.widget.AstraWidgetKind
import com.astra.app.widget.DailySnapshotWidgetProvider
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.widget.QuickActionsWidgetProvider
import com.astra.app.widget.TodayTasksWidgetProvider
import com.astra.app.widget.WaterWidgetProvider
import com.astra.app.widget.WidgetPinSuccessReceiver
import com.astra.app.widget.WidgetPrefs
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WidgetGalleryScreen(
    tasks: List<TaskEntity>,
    categories: List<TaskCategoryEntity>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    waterMl: Int = 0,
    waterTargetMl: Int = 3000,
    caloriesLeft: Int = 2000,
    proteinLeftG: Int = 150,
    readinessScore: Int = 0,
    readinessLabel: String = "Daily Score",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }
    var configuringTasksWidget by remember { mutableStateOf(false) }
    var fallbackInstructionsKind by remember { mutableStateOf<AstraWidgetKind?>(null) }

    val pendingSample = remember(tasks) {
        tasks.filter { !it.isCompleted }.take(3)
    }

    val bottomClearance = (LocalBottomDockClearance.current + 16.dp).coerceAtLeast(96.dp)

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Plan")
                }
                Text(
                    text = "Home Screen Widgets",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = { showHelpDialog = true }) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = "Widget instructions")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomClearance),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Quick Actions (4x1)
            item(key = "widget_quick_actions") {
                WidgetGalleryCard(
                    kind = AstraWidgetKind.QUICK_ACTIONS,
                    onPin = {
                        requestPinAstraWidget(
                            context = context,
                            kind = AstraWidgetKind.QUICK_ACTIONS,
                            categoryId = null,
                            onPinned = { onShowMessage("Add Quick Actions widget via launcher prompt.") },
                            onUnsupported = { fallbackInstructionsKind = AstraWidgetKind.QUICK_ACTIONS }
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QuickActionPreviewPill(
                            label = "+250 ml",
                            icon = Icons.Default.WaterDrop,
                            primary = false,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionPreviewPill(
                            label = "Scan",
                            icon = Icons.Default.CameraAlt,
                            primary = false,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionPreviewPill(
                            label = "+ Task",
                            icon = Icons.Default.Add,
                            primary = true,
                            modifier = Modifier.weight(1f)
                        )
                        QuickActionPreviewPill(
                            label = "Workout",
                            icon = Icons.Default.FitnessCenter,
                            primary = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Hydration (2x2)
            item(key = "widget_water") {
                WidgetGalleryCard(
                    kind = AstraWidgetKind.WATER,
                    onPin = {
                        requestPinAstraWidget(
                            context = context,
                            kind = AstraWidgetKind.WATER,
                            categoryId = null,
                            onPinned = { onShowMessage("Add Hydration widget via launcher prompt.") },
                            onUnsupported = { fallbackInstructionsKind = AstraWidgetKind.WATER }
                        )
                    }
                ) {
                    val safeTarget = waterTargetMl.coerceAtLeast(500)
                    val pct = ((waterMl * 100f) / safeTarget.toFloat()).roundToInt().coerceIn(0, 100)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hydration",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTheme.colors.accentPrimary
                            )
                        }
                        Text(
                            text = "${formatLitersPreview(waterMl)} / ${formatLitersPreview(safeTarget)}",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            fontWeight = FontWeight.Bold
                        )
                        ElectricMeterBar(
                            label = "",
                            valueText = "",
                            progress = pct / 100f
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickActionPreviewPill(
                                label = "+250 ml",
                                icon = null,
                                primary = false,
                                modifier = Modifier.weight(1f)
                            )
                            QuickActionPreviewPill(
                                label = "+500 ml",
                                icon = null,
                                primary = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Today's Tasks (4x2)
            item(key = "widget_today_tasks") {
                WidgetGalleryCard(
                    kind = AstraWidgetKind.TODAY_TASKS,
                    onPin = { configuringTasksWidget = true }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Today's Tasks (${pendingSample.size})",
                                style = MaterialTheme.typography.titleSmall.tabular(),
                                fontWeight = FontWeight.SemiBold
                            )
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AstraTheme.colors.accentPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        if (pendingSample.isEmpty()) {
                            Text(
                                text = "All clear for today",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            pendingSample.forEach { t ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(AstraTheme.colors.accentPrimary.copy(alpha = 0.16f))
                                    )
                                    Text(
                                        text = t.title,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (t.dueMinuteOfDay != null) {
                                        Text(
                                            text = PlannerDateTime.formatTime(t.dueMinuteOfDay),
                                            style = MaterialTheme.typography.labelSmall.tabular(),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Daily Snapshot (4x2)
            item(key = "widget_daily_snapshot") {
                WidgetGalleryCard(
                    kind = AstraWidgetKind.DAILY_SNAPSHOT,
                    onPin = {
                        requestPinAstraWidget(
                            context = context,
                            kind = AstraWidgetKind.DAILY_SNAPSHOT,
                            categoryId = null,
                            onPinned = { onShowMessage("Add Daily Snapshot widget via launcher prompt.") },
                            onUnsupported = { fallbackInstructionsKind = AstraWidgetKind.DAILY_SNAPSHOT }
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SnapshotPreviewTile(
                                label = "CALORIES LEFT",
                                value = "$caloriesLeft kcal",
                                modifier = Modifier.weight(1f)
                            )
                            SnapshotPreviewTile(
                                label = "PROTEIN LEFT",
                                value = "${proteinLeftG}g",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SnapshotPreviewTile(
                                label = "WATER",
                                value = "${formatLitersPreview(waterMl)} / ${formatLitersPreview(waterTargetMl.coerceAtLeast(500))}",
                                modifier = Modifier.weight(1f)
                            )
                            SnapshotPreviewTile(
                                label = "READINESS",
                                value = "$readinessScore% · $readinessLabel",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    if (configuringTasksWidget) {
        var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
        ElectricDialog(
            onDismissRequest = { configuringTasksWidget = false },
            title = { Text("Pin Today's Tasks Widget") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Filter tasks shown in this widget by category:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AstraFilterTabs(
                        items = listOf(AstraFilterTabItem<Long?>(null, "All Tasks")) +
                            categories.map { cat -> AstraFilterTabItem<Long?>(cat.id, cat.name) },
                        selectedValue = selectedCategoryId,
                        onSelect = { selectedCategoryId = it },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { configuringTasksWidget = false }) { Text("Cancel") }
            },
            confirmButton = {
                ElectricButton(
                    text = "Pin Widget",
                    primaryAccent = true,
                    onClick = {
                        configuringTasksWidget = false
                        requestPinAstraWidget(
                            context = context,
                            kind = AstraWidgetKind.TODAY_TASKS,
                            categoryId = selectedCategoryId,
                            onPinned = { onShowMessage("Add Today's Tasks widget via launcher prompt.") },
                            onUnsupported = { fallbackInstructionsKind = AstraWidgetKind.TODAY_TASKS }
                        )
                    }
                )
            }
        )
    }

    fallbackInstructionsKind?.let { kind ->
        ElectricDialog(
            onDismissRequest = { fallbackInstructionsKind = null },
            title = { Text("Pin ${kind.title}") },
            text = {
                Text(
                    "Your launcher does not support in-app widget pinning.\n\n" +
                        "Long-press an empty area of your Home Screen → Widgets → ASTRA → drag \"ASTRA ${kind.title}\" onto your screen."
                )
            },
            confirmButton = {
                ElectricButton(
                    text = "Got it",
                    primaryAccent = true,
                    onClick = { fallbackInstructionsKind = null }
                )
            }
        )
    }

    if (showHelpDialog) {
        ElectricDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("About ASTRA Widgets") },
            text = {
                Text(
                    "ASTRA provides 4 high-utility Home Screen widgets:\n" +
                        "• Quick Actions (4×1): +250 ml water, Scan barcode, + Task overlay, and Workout.\n" +
                        "• Hydration (2×2): Log +250 ml or +500 ml without opening ASTRA.\n" +
                        "• Today's Tasks (4×2): Check off tasks directly or tap + for quick capture.\n" +
                        "• Daily Snapshot (4×2): Calories left, Protein left, Water, and Readiness score."
                )
            },
            confirmButton = {
                ElectricButton(
                    text = "Close",
                    primaryAccent = true,
                    onClick = { showHelpDialog = false }
                )
            }
        )
    }
}

@Composable
private fun WidgetGalleryCard(
    kind: AstraWidgetKind,
    onPin: () -> Unit,
    previewContent: @Composable () -> Unit
) {
    BentoCard(cornerRadius = 18.dp, contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = kind.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = AstraTheme.colors.recessedTrack,
                            border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder)
                        ) {
                            Text(
                                text = kind.sizeLabel,
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = kind.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                ElectricButton(
                    text = "Pin",
                    icon = Icons.Default.PushPin,
                    primaryAccent = true,
                    onClick = onPin
                )
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AstraTheme.colors.recessedTrack,
                border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(12.dp)) {
                    previewContent()
                }
            }
        }
    }
}

@Composable
private fun QuickActionPreviewPill(
    label: String,
    icon: ImageVector?,
    primary: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (primary) AstraTheme.colors.accentPrimary else MaterialTheme.colorScheme.surface,
        border = if (primary) null else BorderStroke(1.dp, AstraTheme.colors.cardBorder),
        modifier = modifier.height(36.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (primary) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.tabular(),
                fontWeight = FontWeight.SemiBold,
                color = if (primary) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SnapshotPreviewTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.tabular(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatLitersPreview(ml: Int): String =
    String.format(Locale.US, "%.1fL", ml / 1000.0)

private fun requestPinAstraWidget(
    context: Context,
    kind: AstraWidgetKind,
    categoryId: Long?,
    onPinned: () -> Unit,
    onUnsupported: () -> Unit
) {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) {
        onUnsupported()
        return
    }
    WidgetPrefs.savePendingPinConfig(context, kind, categoryId)
    val provider = when (kind) {
        AstraWidgetKind.QUICK_ACTIONS -> ComponentName(context, QuickActionsWidgetProvider::class.java)
        AstraWidgetKind.WATER -> ComponentName(context, WaterWidgetProvider::class.java)
        AstraWidgetKind.TODAY_TASKS -> ComponentName(context, TodayTasksWidgetProvider::class.java)
        AstraWidgetKind.DAILY_SNAPSHOT -> ComponentName(context, DailySnapshotWidgetProvider::class.java)
    }
    val callbackIntent = Intent(context, WidgetPinSuccessReceiver::class.java).apply {
        action = PlannerWidgetUpdater.ACTION_PIN_SUCCESS
        putExtra(PlannerWidgetUpdater.EXTRA_WIDGET_KIND, kind.name)
    }
    val callbackPi = PendingIntent.getBroadcast(
        context,
        kind.ordinal + 5100,
        callbackIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
    )
    val accepted = manager.requestPinAppWidget(provider, null, callbackPi)
    if (accepted) onPinned() else onUnsupported()
}
