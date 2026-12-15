package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Widgets
import com.astra.app.ui.electric.ElectricDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.AnnualHeatmapData
import com.astra.app.data.model.DonutMode
import com.astra.app.data.model.DonutPeriod
import com.astra.app.data.model.PlannerStatistics
import com.astra.app.ui.theme.AstraTheme
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

@Composable
fun PlannerInsightsView(
    tasks: List<TaskEntity>,
    focusSessions: List<FocusSessionEntity>,
    onOpenWidgetGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val (overallCompleted, overallPending) = remember(tasks) {
        PlannerStatistics.computeOverallCounts(tasks)
    }

    var selectedYear by rememberSaveable { mutableIntStateOf(today.year) }
    var showYearMenu by remember { mutableStateOf(false) }
    var showOverviewHelp by remember { mutableStateOf(false) }

    var selectedDonutMode by remember { mutableStateOf(DonutMode.COMPLETED_VS_PENDING) }
    var showDonutModeMenu by remember { mutableStateOf(false) }
    var selectedDonutPeriod by remember { mutableStateOf(DonutPeriod.SEVEN_DAYS) }
    var showDonutPeriodMenu by remember { mutableStateOf(false) }

    var completedWeekEpochDay by rememberSaveable {
        mutableStateOf(PlannerStatistics.sundayOfWeek(today).toEpochDay())
    }
    var focusWeekEpochDay by rememberSaveable {
        mutableStateOf(PlannerStatistics.sundayOfWeek(today).toEpochDay())
    }

    val availableYears = remember(tasks, today) {
        val taskYears = tasks.mapNotNull { PlannerStatistics.completedLocalDate(it)?.year }
        (((today.year - 2)..(today.year + 1)).toList() + taskYears).distinct().sortedDescending()
    }
    val heatmap = remember(tasks, selectedYear) {
        PlannerStatistics.computeAnnualHeatmap(tasks, selectedYear)
    }
    val donutBreakdown = remember(tasks, selectedDonutPeriod, today) {
        PlannerStatistics.computeDonutBreakdown(tasks, selectedDonutPeriod, today)
    }
    val completedWeekMetrics = remember(tasks, focusSessions, completedWeekEpochDay) {
        PlannerStatistics.computeWeekMetrics(
            tasks = tasks,
            focusSessions = focusSessions,
            weekStartSunday = LocalDate.ofEpochDay(completedWeekEpochDay)
        )
    }
    val focusWeekMetrics = remember(tasks, focusSessions, focusWeekEpochDay) {
        PlannerStatistics.computeWeekMetrics(
            tasks = tasks,
            focusSessions = focusSessions,
            weekStartSunday = LocalDate.ofEpochDay(focusWeekEpochDay)
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Widget Gallery Discovery Banner (replaces P04 template card without fake paywall)
        BentoCard(
            onClick = onOpenWidgetGallery,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
            contentPadding = 16.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Home Widgets",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Home Screen Widgets",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "ASTRA",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Preview & pin Quick Task, List, Schedule or Monthly widgets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Widget Gallery",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Tasks Overview + Overall Completed/Pending Cards (P04)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Tasks Overview",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = { showOverviewHelp = true },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = "Tasks overview help",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OverviewCountCard(
                label = "Completed Tasks",
                count = overallCompleted,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            OverviewCountCard(
                label = "Pending Tasks",
                count = overallPending,
                accentColor = AstraTheme.colors.carbs,
                modifier = Modifier.weight(1f)
            )
        }

        // Annual Heatmap Card (P04)
        BentoHeroCard(cornerRadius = 22.dp, contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Annual Heatmap",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AstraTheme.colors.contrastHeroContent
                )
                Box {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = AstraTheme.colors.recessedTrack,
                        contentColor = AstraTheme.colors.contrastHeroContent,
                        modifier = Modifier.clickable { showYearMenu = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = selectedYear.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = AstraTheme.colors.contrastHeroContent
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Select year",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showYearMenu,
                        onDismissRequest = { showYearMenu = false }
                    ) {
                        availableYears.forEach { yr ->
                            DropdownMenuItem(
                                text = { Text(yr.toString()) },
                                onClick = {
                                    selectedYear = yr
                                    showYearMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            AnnualHeatmapGrid(heatmap = heatmap)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${heatmap.totalCompletions} tasks completed in $selectedYear",
                style = MaterialTheme.typography.labelSmall,
                color = AstraTheme.colors.contrastHeroMuted
            )
        }

        // Pending / Completed Donut Card (P04)
        BentoCard(contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.clickable { showDonutModeMenu = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = selectedDonutMode.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showDonutModeMenu,
                        onDismissRequest = { showDonutModeMenu = false }
                    ) {
                        DonutMode.entries.forEach { mode ->
                            DropdownMenuItem(
                                text = { Text(mode.label) },
                                onClick = {
                                    selectedDonutMode = mode
                                    showDonutModeMenu = false
                                }
                            )
                        }
                    }
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.clickable { showDonutPeriodMenu = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = selectedDonutPeriod.label,
                                style = MaterialTheme.typography.labelMedium
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showDonutPeriodMenu,
                        onDismissRequest = { showDonutPeriodMenu = false }
                    ) {
                        DonutPeriod.entries.forEach { period ->
                            DropdownMenuItem(
                                text = { Text(period.label) },
                                onClick = {
                                    selectedDonutPeriod = period
                                    showDonutPeriodMenu = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            val doneColor = MaterialTheme.colorScheme.primary
            val pendingColor = AstraTheme.colors.carbs
            val emptyRingColor = MaterialTheme.colorScheme.surfaceContainerHighest

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(116.dp)
                ) {
                    Canvas(modifier = Modifier.size(104.dp)) {
                        val strokePx = 16.dp.toPx()
                        val total = donutBreakdown.totalCount
                        if (total <= 0) {
                            drawArc(
                                color = emptyRingColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                            )
                        } else {
                            val doneSweep = (donutBreakdown.completedCount.toFloat() / total) * 360f
                            val pendingSweep = 360f - doneSweep
                            if (doneSweep > 0f) {
                                drawArc(
                                    color = doneColor,
                                    startAngle = -90f,
                                    sweepAngle = doneSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                            }
                            if (pendingSweep > 0f) {
                                drawArc(
                                    color = pendingColor,
                                    startAngle = -90f + doneSweep,
                                    sweepAngle = pendingSweep,
                                    useCenter = false,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                                )
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = donutBreakdown.totalCount.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "tasks",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    LegendRow(
                        color = doneColor,
                        label = "Completed",
                        value = donutBreakdown.completedCount.toString()
                    )
                    LegendRow(
                        color = pendingColor,
                        label = "Pending",
                        value = donutBreakdown.pendingCount.toString()
                    )
                    if (donutBreakdown.pendingCount == 0) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "No Pending Tasks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        // Daily Completed Weekly Chart + Rate + Most Productive Day (P05)
        BentoCard(contentPadding = 16.dp) {
            WeekRangeHeader(
                title = "Daily Completed",
                weekRangeLabel = completedWeekMetrics.weekRangeLabel,
                onPrevWeek = { completedWeekEpochDay -= 7L },
                onNextWeek = { completedWeekEpochDay += 7L }
            )
            Spacer(modifier = Modifier.height(12.dp))
            WeeklyColumnBars(
                labels = completedWeekMetrics.dailyCompletedBars.map { it.dayLabel },
                values = completedWeekMetrics.dailyCompletedBars.map { it.count },
                valueSuffix = "",
                barColor = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(14.dp))
            MetricSummaryRow(
                label = "Tasks Completion Rate",
                value = "${completedWeekMetrics.completionRatePct}%"
            )
            Spacer(modifier = Modifier.height(8.dp))
            MetricSummaryRow(
                label = "Most Productive Day",
                value = completedWeekMetrics.mostProductiveLabel
            )
        }

        // Weekly Focus Chart Card (P05)
        BentoCard(contentPadding = 16.dp) {
            WeekRangeHeader(
                title = "Focus",
                weekRangeLabel = focusWeekMetrics.weekRangeLabel,
                onPrevWeek = { focusWeekEpochDay -= 7L },
                onNextWeek = { focusWeekEpochDay += 7L }
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Total focus time this week: ${focusWeekMetrics.totalFocusMinutes} min",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(contentAlignment = Alignment.Center) {
                WeeklyColumnBars(
                    labels = focusWeekMetrics.dailyFocusBars.map { it.dayLabel },
                    values = focusWeekMetrics.dailyFocusBars.map { it.minutes },
                    valueSuffix = "m",
                    barColor = MaterialTheme.colorScheme.tertiary
                )
                if (focusWeekMetrics.totalFocusMinutes == 0) {
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, AstraTheme.colors.divider)
                    ) {
                        Text(
                            text = "No Focus Data",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }

    if (showOverviewHelp) {
        ElectricDialog(
            onDismissRequest = { showOverviewHelp = false },
            title = { Text("Tasks Overview") },
            text = {
                Text(
                    "Completed Tasks and Pending Tasks reflect every task in ASTRA, including undated backlog items. " +
                        "Annual Heatmap tracks completions by their completion date, while Weekly Completion Rate " +
                        "compares completed tasks due in that Sunday–Saturday week against all tasks scheduled for that week."
                )
            },
            confirmButton = {
                TextButton(onClick = { showOverviewHelp = false }) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun OverviewCountCard(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    BentoCard(
        modifier = modifier,
        contentPadding = 16.dp
    ) {
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = accentColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AnnualHeatmapGrid(heatmap: AnnualHeatmapData) {
    val totalDays = ChronoUnit.DAYS.between(heatmap.startSunday, heatmap.endSaturday).toInt() + 1
    val weekCount = (totalDays / 7).coerceAtLeast(1)
    val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")
    val scrollState = rememberScrollState()
    val emptyColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val baseAccent = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = " ",
                    style = MaterialTheme.typography.labelSmall
                )
                dayLetters.forEach { letter ->
                    Box(
                        modifier = Modifier.size(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                for (weekIdx in 0 until weekCount) {
                    val colStart = heatmap.startSunday.plusWeeks(weekIdx.toLong())
                    val showMonth = colStart.dayOfMonth <= 7 && colStart.year == heatmap.year
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = if (showMonth) {
                                colStart.month.getDisplayName(TextStyle.SHORT, Locale.US)
                            } else {
                                ""
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        for (rowIdx in 0..6) {
                            val cellDate = colStart.plusDays(rowIdx.toLong())
                            val inYear = cellDate.year == heatmap.year
                            val count = if (inYear) (heatmap.cellsByDate[cellDate] ?: 0) else 0
                            val cellColor = when {
                                !inYear -> Color.Transparent
                                count <= 0 -> emptyColor
                                heatmap.maxDayCount <= 1 -> baseAccent.copy(alpha = 0.85f)
                                else -> {
                                    val ratio = count.toFloat() / heatmap.maxDayCount.toFloat()
                                    baseAccent.copy(alpha = 0.30f + (ratio * 0.70f))
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(cellColor)
                            )
                        }
                    }
                }
            }
        }

        if (heatmap.totalCompletions == 0) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, AstraTheme.colors.divider)
            ) {
                Text(
                    text = "No Task Data",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun LegendRow(
    color: Color,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun WeekRangeHeader(
    title: String,
    weekRangeLabel: String,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onPrevWeek,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous week",
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = weekRangeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(
                onClick = onNextWeek,
                modifier = Modifier.size(30.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next week",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyColumnBars(
    labels: List<String>,
    values: List<Int>,
    valueSuffix: String,
    barColor: Color
) {
    val maxVal = (values.maxOrNull() ?: 0).coerceAtLeast(1)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(112.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        labels.forEachIndexed { idx, dayLabel ->
            val v = values.getOrElse(idx) { 0 }
            val frac = (v.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = if (v > 0) "$v$valueSuffix" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(64.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset.Zero,
                            size = size,
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        if (v > 0) {
                            val h = (size.height * frac).coerceAtLeast(10f)
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(0f, size.height - h),
                                size = Size(size.width, h),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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
private fun MetricSummaryRow(
    label: String,
    value: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
