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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.PlannerDateTime
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.widget.MonthlyOverviewWidgetProvider
import com.astra.app.widget.PlannerWidgetFamily
import com.astra.app.widget.PlannerWidgetUpdater
import com.astra.app.widget.PlannerWidgetVariant
import com.astra.app.widget.QuickTaskWidgetProvider
import com.astra.app.widget.ScheduleWidgetProvider
import com.astra.app.widget.TaskListWidgetProvider
import com.astra.app.widget.WidgetPinSuccessReceiver
import com.astra.app.widget.WidgetPrefs
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@Composable
fun WidgetGalleryScreen(
    tasks: List<TaskEntity>,
    categories: List<TaskCategoryEntity>,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showHelpDialog by remember { mutableStateOf(false) }
    var configuringVariant by remember { mutableStateOf<PlannerWidgetVariant?>(null) }
    var fallbackInstructionsFamily by remember { mutableStateOf<PlannerWidgetFamily?>(null) }

    val pendingSample = remember(tasks) {
        tasks.filter { !it.isCompleted }.take(3).ifEmpty { tasks.take(3) }
    }
    val today = remember { LocalDate.now() }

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
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "Widget",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(onClick = { showHelpDialog = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "Widget help"
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(PlannerWidgetFamily.entries) { family ->
                val variants = PlannerWidgetVariant.forFamily(family)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = family.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(variants) { variant ->
                            WidgetGalleryPreviewCard(
                                variant = variant,
                                sampleTasks = pendingSample,
                                today = today,
                                onClick = { configuringVariant = variant }
                            )
                        }
                    }
                }
            }
        }
    }

    configuringVariant?.let { variant ->
        WidgetConfigureAndPinDialog(
            variant = variant,
            categories = categories,
            onDismiss = { configuringVariant = null },
            onPinRequested = { chosenCategoryId, chosenTheme ->
                configuringVariant = null
                val supported = requestPinPlannerWidget(
                    context = context,
                    variant = variant,
                    categoryId = chosenCategoryId,
                    themeMode = chosenTheme
                )
                if (supported) {
                    onShowMessage("Confirm adding ${variant.label} on your Home screen")
                } else {
                    fallbackInstructionsFamily = variant.family
                }
            }
        )
    }

    fallbackInstructionsFamily?.let { family ->
        AlertDialog(
            onDismissRequest = { fallbackInstructionsFamily = null },
            title = { Text("Add Widget Manually") },
            text = {
                Text(
                    "Your current launcher doesn't support in-app pinning. " +
                        "Long-press an empty area of your Home screen, tap Widgets, select ASTRA, and drag ${family.title} onto your Home screen."
                )
            },
            confirmButton = {
                TextButton(onClick = { fallbackInstructionsFamily = null }) {
                    Text("Got it")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("How to Add ASTRA Widgets") },
            text = {
                Text(
                    "1. Tap any widget style below to choose a Category filter and Light/Dark/System theme.\n" +
                        "2. Tap Add to Home Screen to pin it directly.\n" +
                        "3. If your launcher restricts direct pinning, long-press your Home screen -> Widgets -> ASTRA -> pick a widget."
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun WidgetGalleryPreviewCard(
    variant: PlannerWidgetVariant,
    sampleTasks: List<TaskEntity>,
    today: LocalDate,
    onClick: () -> Unit
) {
    val isDark = variant == PlannerWidgetVariant.MONTHLY_DARK
    val cardBg = if (isDark) Color(0xFF141416) else MaterialTheme.colorScheme.surface
    val titleColor = if (isDark) Color(0xFF0A84FF) else MaterialTheme.colorScheme.primary
    val primaryText = if (isDark) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.onSurface
    val secondaryText = if (isDark) Color(0xFF8E8E93) else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BentoCard(
            onClick = onClick,
            containerColor = cardBg,
            borderColor = if (isDark) Color(0xFF242428) else AstraTheme.colors.cardBorder,
            cornerRadius = 16.dp,
            contentPadding = 12.dp,
            modifier = Modifier
                .width(210.dp)
                .height(152.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (variant) {
                        PlannerWidgetVariant.LITE -> "Quick Tasks"
                        PlannerWidgetVariant.TODAY_TASK -> "Today · ${today.format(DateTimeFormatter.ofPattern("d MMM"))}"
                        PlannerWidgetVariant.TODAY_NEXT -> "Next Focus"
                        PlannerWidgetVariant.STANDARD -> "Task List"
                        PlannerWidgetVariant.WEEK -> "Week"
                        PlannerWidgetVariant.MONTH_LIST -> today.format(DateTimeFormatter.ofPattern("MMM yyyy"))
                        PlannerWidgetVariant.WEEK_GRID -> "Week Schedule"
                        PlannerWidgetVariant.MONTHLY_DARK,
                        PlannerWidgetVariant.MONTHLY_LIGHT -> YearMonth.now().format(DateTimeFormatter.ofPattern("MMM yyyy")).uppercase()
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = CircleShape,
                    color = titleColor.copy(alpha = 0.16f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = titleColor,
                        modifier = Modifier
                            .padding(3.dp)
                            .size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            when (variant) {
                PlannerWidgetVariant.WEEK,
                PlannerWidgetVariant.WEEK_GRID -> {
                    val sunday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEachIndexed { idx, l ->
                            val d = sunday.plusDays(idx.toLong())
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(l, style = MaterialTheme.typography.labelSmall, color = secondaryText)
                                Text(
                                    d.dayOfMonth.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
                                    color = if (d == today) titleColor else primaryText
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    PreviewTaskLines(sampleTasks.take(2), primaryText, secondaryText)
                }

                PlannerWidgetVariant.MONTHLY_DARK,
                PlannerWidgetVariant.MONTHLY_LIGHT -> {
                    val ym = YearMonth.now()
                    val dates = PlannerDateTime.monthGridDates(ym).take(21)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        dates.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                week.forEach { d ->
                                    Text(
                                        text = if (d.month == ym.month) d.dayOfMonth.toString() else " ",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal,
                                        color = if (d == today) titleColor else primaryText
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${sampleTasks.size} upcoming items",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryText
                    )
                }

                else -> {
                    PreviewTaskLines(
                        tasks = if (variant == PlannerWidgetVariant.TODAY_NEXT) sampleTasks.take(1) else sampleTasks.take(3),
                        primaryText = primaryText,
                        secondaryText = secondaryText
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = variant.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium
            )
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "PIN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun PreviewTaskLines(
    tasks: List<TaskEntity>,
    primaryText: Color,
    secondaryText: Color
) {
    if (tasks.isEmpty()) {
        Text(
            text = "All tasks completed",
            style = MaterialTheme.typography.bodySmall,
            color = secondaryText
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            tasks.forEach { task ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(primaryText.copy(alpha = 0.55f))
                    )
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodySmall,
                        color = primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidgetConfigureAndPinDialog(
    variant: PlannerWidgetVariant,
    categories: List<TaskCategoryEntity>,
    onDismiss: () -> Unit,
    onPinRequested: (Long?, String) -> Unit
) {
    var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
    var selectedTheme by remember { mutableStateOf(variant.defaultThemeMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${variant.family.title} · ${variant.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = variant.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Task Category",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { selectedCategoryId = null },
                        label = { Text("All Tasks") }
                    )
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategoryId == cat.id,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(cat.name) }
                        )
                    }
                }
                Text(
                    text = "Widget Theme",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (key, label) ->
                        FilterChip(
                            selected = selectedTheme == key,
                            onClick = { selectedTheme = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(onClick = { onPinRequested(selectedCategoryId, selectedTheme) }) {
                Icon(
                    imageVector = Icons.Default.PushPin,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add to Home Screen")
            }
        }
    )
}

private fun requestPinPlannerWidget(
    context: Context,
    variant: PlannerWidgetVariant,
    categoryId: Long?,
    themeMode: String
): Boolean {
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false

    val providerClass = when (variant.family) {
        PlannerWidgetFamily.QUICK_TASK -> QuickTaskWidgetProvider::class.java
        PlannerWidgetFamily.TASK_LIST -> TaskListWidgetProvider::class.java
        PlannerWidgetFamily.SCHEDULE_PLANNING -> ScheduleWidgetProvider::class.java
        PlannerWidgetFamily.MONTHLY_OVERVIEW -> MonthlyOverviewWidgetProvider::class.java
    }
    WidgetPrefs.savePendingPinConfig(context, variant, categoryId, themeMode)
    val callbackIntent = Intent(context, WidgetPinSuccessReceiver::class.java).apply {
        action = PlannerWidgetUpdater.ACTION_PIN_SUCCESS
        putExtra(PlannerWidgetUpdater.EXTRA_WIDGET_FAMILY, variant.family.name)
    }
    val successCallback = PendingIntent.getBroadcast(
        context,
        variant.ordinal + 500,
        callbackIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
    )
    return manager.requestPinAppWidget(ComponentName(context, providerClass), null, successCallback)
}
