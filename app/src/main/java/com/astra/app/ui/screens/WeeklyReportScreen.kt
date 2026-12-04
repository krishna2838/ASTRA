package com.astra.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import com.astra.app.ui.components.BentoCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.core.content.FileProvider
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.ui.AstraUiState
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun WeeklyReportScreen(
    state: AstraUiState,
    onExportCsv: suspend () -> String,
    onGenerateAiInsights: () -> Unit,
    modifier: Modifier = Modifier
) {
    val report = state.weeklyReport ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fmt = DateTimeFormatter.ofPattern("d MMM")
    val rangeLabel = "${LocalDate.ofEpochDay(report.startEpochDay).format(fmt)} – ${LocalDate.ofEpochDay(report.endEpochDay).format(fmt)}"

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Weekly Report", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "Last 7 days ($rangeLabel)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val csv = onExportCsv()
                            val file = withContext(Dispatchers.IO) {
                                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                File(dir, "astra_weekly_report.csv").apply { writeText(csv) }
                            }
                            val uri = FileProvider.getUriForFile(
                                context,
                                "${context.packageName}.fileprovider",
                                file
                            )
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_STREAM, uri)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(Intent.createChooser(share, "Export Weekly CSV"))
                        }
                    }
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Text(" CSV")
                }
            }
        }

        // Cross-Module KPI Grid
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("7-Day Snapshot", style = MaterialTheme.typography.titleLarge)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ReportMetricTile(
                            title = "Training",
                            value = "${report.workoutSessionsCount} sessions",
                            sub = "${report.totalTrainingVolumeKg} kg volume",
                            modifier = Modifier.weight(1f)
                        )
                        ReportMetricTile(
                            title = "Nutrition Avg",
                            value = if (report.loggedNutritionDays > 0) "${report.avgDailyCalories} kcal" else "--",
                            sub = "${report.avgDailyProteinG}g protein/day",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ReportMetricTile(
                            title = "Sleep Avg",
                            value = if (report.sleepSummary.loggedNightsLast7Days > 0) "${report.sleepSummary.avgHoursLast7Days}h" else "--",
                            sub = "Debt: ${report.sleepSummary.sleepDebtHours}h",
                            modifier = Modifier.weight(1f)
                        )
                        ReportMetricTile(
                            title = "Mood Trend",
                            value = if (report.avgMoodScore > 0.0) "${report.avgMoodScore} / 5" else "--",
                            sub = report.moodTrendLabel,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ReportMetricTile(
                        title = "Habit Consistency",
                        value = "${report.habitConsistencyPercent}%",
                        sub = "Completed across ${state.habitStats.size} tracked habits",
                        modifier = Modifier.fillMaxWidth()
                    )

                    state.nutritionPeriodReport?.let { periodReport ->
                        val pFmt = DateTimeFormatter.ofPattern("d MMM")
                        val pStart = LocalDate.ofEpochDay(periodReport.startEpochDay).format(pFmt)
                        val pEnd = LocalDate.ofEpochDay(periodReport.endEpochDay).format(pFmt)
                        val wSum = NutritionCalculations.computeWeightSummary(state.rawWeights, periodReport.startEpochDay, periodReport.endEpochDay)
                        val stepsInRange = state.stepsLogs.filter { it.dateEpochDay in periodReport.startEpochDay..periodReport.endEpochDay }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        Text("Selected Nutrition Range ($pStart – $pEnd)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            ReportMetricTile(
                                title = "Selected Period Avg",
                                value = "${((periodReport.avgIntakeKcal * 10.0).roundToInt() / 10.0)} kcal",
                                sub = "Net: ${((periodReport.avgNetKcal * 10.0).roundToInt() / 10.0)} kcal • Under goal: ${periodReport.netUnderGoalKcal} kcal",
                                modifier = Modifier.weight(1f)
                            )
                            ReportMetricTile(
                                title = "Period Weight & Steps",
                                value = wSum.changeKg?.let { "${if (it > 0) "+" else ""}$it kg" } ?: "-- kg",
                                sub = "${stepsInRange.size} step day(s) recorded",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Cross-Module Correlation Insights
        item {
            BentoCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Cross-Module Correlations",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    report.insights.forEach { insight ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = insight,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Weekly AI-Generated Insights (Module 10)
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("AI Weekly Deep-Dive", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (state.hasGeminiKey) "Powered by Gemini AI" else "Smart local analysis",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(
                            onClick = onGenerateAiInsights,
                            enabled = !state.aiBusy
                        ) {
                            if (state.aiBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Generate")
                            }
                        }
                    }

                    if (state.aiWeeklyInsights.isEmpty()) {
                        Text(
                            text = "Tap Generate for personalized weekly nutrition, training, and recovery takeaways.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        state.aiWeeklyInsights.forEach { line ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "• $line",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportMetricTile(
    title: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(sub, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
