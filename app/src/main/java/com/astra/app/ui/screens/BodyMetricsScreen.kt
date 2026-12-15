package com.astra.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import com.astra.app.ui.components.BentoCard
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.model.MeasurementsMetric
import com.astra.app.data.model.MeasurementsRange
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.MeasurementsScreen
import com.astra.app.ui.components.WeightTrendChart
import com.astra.app.ui.theme.LocalBottomDockClearance
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun BodyMetricsScreen(
    state: AstraUiState,
    onSelectMetric: (MeasurementsMetric) -> Unit,
    onSelectRange: (MeasurementsRange) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onLogWeight: (Double, String, Long, ByteArray?) -> Unit,
    onUpdateWeight: (WeightLogEntity, Double, Long, String, ByteArray?, Boolean) -> Unit,
    onDeleteWeight: (WeightLogEntity) -> Unit,
    onLogSteps: (Long, Int) -> Unit,
    onClearSteps: (Long) -> Unit,
    onExportCsv: () -> String,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    MeasurementsScreen(
        state = state,
        onSelectMetric = onSelectMetric,
        onSelectRange = onSelectRange,
        onShiftPeriod = onShiftPeriod,
        onLogWeight = onLogWeight,
        onUpdateWeight = onUpdateWeight,
        onDeleteWeight = onDeleteWeight,
        onLogSteps = onLogSteps,
        onClearSteps = onClearSteps,
        onExportCsv = onExportCsv,
        onEditProfile = onEditProfile,
        modifier = modifier
    )
}

@Composable
@Suppress("unused")
private fun LegacyBodyMetricsScreen(
    state: AstraUiState,
    onLogWeight: (Double, String) -> Unit,
    onDeleteWeight: (WeightLogEntity) -> Unit,
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets ?: return
    var showWeightDialog by remember { mutableStateOf(false) }

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Body & Targets", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = "${profile.heightCm} cm • ${profile.age} yrs • ${profile.activityLevel.shortLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onEditProfile) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Text(" Edit")
                }
            }
        }

        // Personalized Metrics Grid
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Personalized Calculations", style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricTile("BMR", "${targets.bmr} kcal", "Basal burn", Modifier.weight(1f))
                        MetricTile("TDEE", "${targets.tdee} kcal", "Maintenance", Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricTile("BMI", "${targets.bmi}", targets.bmiCategory, Modifier.weight(1f))
                        MetricTile(
                            "Ideal Range",
                            "${targets.idealWeightMinKg}–${targets.idealWeightMaxKg} kg",
                            "Healthy BMI",
                            Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MetricTile("Daily Goal", "${targets.calorieTarget} kcal", profile.goal.label, Modifier.weight(1f))
                        MetricTile("Water Goal", "${targets.waterTargetMl} ml", "Weight + activity", Modifier.weight(1f))
                    }
                }
            }
        }

        // Smoothed Weight Trend Graph
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weight Trend (Smoothed)", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Current ${profile.currentWeightKg} kg → Target ${profile.targetWeightKg} kg",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { showWeightDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text(" Weigh-in")
                        }
                    }

                    WeightTrendChart(
                        points = state.smoothedWeights,
                        targetWeightKg = profile.targetWeightKg
                    )
                }
            }
        }

        // Weight Log History
        item {
            Text("Weigh-In History (${state.rawWeights.size})", style = MaterialTheme.typography.titleLarge)
        }

        val reversed = state.rawWeights.reversed()
        items(reversed, key = { it.id }) { entry ->
            val dateStr = LocalDate.ofEpochDay(entry.dateEpochDay)
                .format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
            BentoCard(
                cornerRadius = 18.dp,
                contentPadding = 14.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${entry.weightKg} kg", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (entry.note.isBlank()) dateStr else "$dateStr • ${entry.note}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteWeight(entry) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete weigh-in")
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        QuickWeightDialog(
            initialWeight = profile.currentWeightKg,
            onDismiss = { showWeightDialog = false },
            onConfirm = { weight, note ->
                onLogWeight(weight, note)
                showWeightDialog = false
            }
        )
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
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
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}
