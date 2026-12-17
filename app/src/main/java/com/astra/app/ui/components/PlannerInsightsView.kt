package com.astra.app.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.FocusSessionEntity
import com.astra.app.data.local.entity.TaskCategoryEntity
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.DailyCompletionBar
import com.astra.app.data.model.PlannerStatistics
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import java.time.LocalDate

@Composable
fun PlannerInsightsView(
    tasks: List<TaskEntity>,
    categories: List<TaskCategoryEntity> = emptyList(),
    focusSessions: List<FocusSessionEntity> = emptyList(),
    onOpenWidgetGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val insights = remember(tasks, categories, today) {
        PlannerStatistics.computeCompactInsights(
            tasks = tasks,
            categories = categories,
            today = today
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card 1: Compact Overview Strip (Done Today · Pending · 7-Day Rate %)
        BentoHeroCard(cornerRadius = 18.dp, contentPadding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OverviewMetricCell(
                    label = "Done Today",
                    value = insights.doneToday.toString(),
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCell(
                    label = "Pending",
                    value = insights.pendingTotal.toString(),
                    modifier = Modifier.weight(1f)
                )
                OverviewMetricCell(
                    label = "7-Day Rate",
                    value = "${insights.sevenDayRatePct}%",
                    accentHighlight = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Card 2: Compact Last 7 Days Bar Chart (130.dp)
        BentoCard(cornerRadius = 18.dp, contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val weeklyTotal = remember(insights.dailyBarsLast7Days) {
                    insights.dailyBarsLast7Days.sumOf { it.count }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Last 7 Days",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$weeklyTotal completed",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Compact7DayBarChart(
                    bars = insights.dailyBarsLast7Days,
                    today = today,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                )

                if (weeklyTotal == 0) {
                    Text(
                        text = "Complete a task to see your 7-day completion trend.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Card 3: Category & On-Time Breakdown + Streak
        BentoCard(cornerRadius = 18.dp, contentPadding = 16.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Category Breakdown",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        val onTimeLabel = insights.onTimePct?.let { "$it% on-time" } ?: "No due-date completions yet"
                        Text(
                            text = onTimeLabel,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AstraTheme.colors.accentPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "🔥 ${insights.streakDays}d",
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTheme.colors.accentPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (insights.categoryBreakdowns.isEmpty()) {
                    Text(
                        text = "No tasks logged yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    insights.categoryBreakdowns.forEachIndexed { idx, summary ->
                        val catColor = parseCategoryColor(summary.colorHex, AstraTheme.colors.accentPrimary)
                        val frac = if (summary.totalCount > 0) {
                            (summary.completedCount.toFloat() / summary.totalCount.toFloat()).coerceIn(0f, 1f)
                        } else 0f
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(catColor)
                                    )
                                    Text(
                                        text = summary.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${summary.completedCount}/${summary.totalCount}",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ElectricMeterBar(
                                label = "",
                                valueText = "",
                                progress = frac,
                                barColor = catColor
                            )
                        }
                        if (idx < insights.categoryBreakdowns.lastIndex) {
                            HorizontalDivider(color = AstraTheme.colors.divider.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        // Bottom entry row for Home Screen Widgets
        BentoCard(
            onClick = onOpenWidgetGallery,
            cornerRadius = 16.dp,
            contentPadding = 14.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Widgets,
                        contentDescription = null,
                        tint = AstraTheme.colors.accentPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Home Screen Widgets",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open Home Screen Widgets",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun OverviewMetricCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accentHighlight: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.tabular(),
            fontWeight = FontWeight.Bold,
            color = if (accentHighlight) AstraTheme.colors.accentPrimary else AstraTheme.colors.contrastHeroContent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = AstraTheme.colors.contrastHeroMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Compact7DayBarChart(
    bars: List<DailyCompletionBar>,
    today: LocalDate,
    modifier: Modifier = Modifier
) {
    val maxCount = remember(bars) { (bars.maxOfOrNull { it.count } ?: 0).coerceAtLeast(1) }
    val barAreaHeight = 82.dp
    val accent = AstraTheme.colors.accentPrimary
    val track = AstraTheme.colors.recessedTrack

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        bars.forEach { bar ->
            val isToday = bar.date == today
            val ratio = (bar.count.toFloat() / maxCount.toFloat()).coerceIn(0f, 1f)
            val fillHeight = (barAreaHeight * ratio).coerceAtLeast(if (bar.count > 0) 8.dp else 4.dp)

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = if (bar.count > 0) bar.count.toString() else "",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = if (isToday) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.height(16.dp)
                )
                Box(
                    modifier = Modifier
                        .height(barAreaHeight)
                        .width(22.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(track.copy(alpha = 0.65f)),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(fillHeight)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (bar.count == 0) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)
                                else if (isToday) accent
                                else accent.copy(alpha = 0.72f)
                            )
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = bar.dayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isToday) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
