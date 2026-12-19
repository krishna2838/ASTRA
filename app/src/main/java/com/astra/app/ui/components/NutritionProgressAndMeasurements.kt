package com.astra.app.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.astra.app.data.local.entity.NutritionGoalHistoryEntity
import com.astra.app.data.local.entity.UserProfileEntity
import com.astra.app.data.local.entity.WeightLogEntity
import com.astra.app.data.model.CaloriesChartMode
import com.astra.app.data.model.EffectiveNutritionGoals
import com.astra.app.data.model.GoalRoadmapCalculator
import com.astra.app.data.model.GoalRoadmapPlan
import com.astra.app.data.model.MacroFocus
import com.astra.app.data.model.MeasurementsMetric
import com.astra.app.data.model.MeasurementsRange
import com.astra.app.data.model.NutrientCoverage
import com.astra.app.data.model.NutrientReportRow
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.NutritionPeriodReport
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.ReportRangeOption
import com.astra.app.data.model.RoadmapTrack
import com.astra.app.data.model.StepDayStatus
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.model.WeightSummary
import com.astra.app.data.model.WeightUnit
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDatePickerDialog
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSlider
import com.astra.app.ui.electric.ElectricStatCard
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private fun fmtNum(v: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(v)

private fun fmtOneDec(v: Double): String {
    val r = (v * 10.0).roundToInt() / 10.0
    return if (abs(r - r.roundToInt()) < 0.05) r.roundToInt().toString() else String.format(Locale.US, "%.1f", r)
}

private fun formatRangeTitle(startEpochDay: Long, endEpochDay: Long): String {
    val fmt = DateTimeFormatter.ofPattern("MMM dd")
    val s = LocalDate.ofEpochDay(startEpochDay).format(fmt)
    val e = LocalDate.ofEpochDay(endEpochDay).format(fmt)
    return if (startEpochDay == endEpochDay) s else "$s - $e"
}

private fun shareSingleWeightEntry(context: Context, entry: WeightLogEntity) {
    val summary = NutritionCalculations.buildWeightEntryShareText(entry)
    val photoFile = entry.photoPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        putExtra(Intent.EXTRA_TEXT, summary)
        if (photoFile != null) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            type = "text/plain"
        }
    }
    context.startActivity(Intent.createChooser(shareIntent, "Share Weight Entry"))
}

private fun detectStepsProviderStatus(context: Context): Pair<Boolean, String> {
    if (Build.VERSION.SDK_INT < 34) {
        return false to "Health Connect requires Android 14+ on this device — manual daily step entry is active."
    }
    val hasHcApp = runCatching {
        context.packageManager.getPackageInfo("com.google.android.apps.healthdata", 0)
        true
    }.getOrDefault(false) || runCatching {
        context.getSystemService("healthconnect") != null
    }.getOrDefault(false)
    val granted = runCatching {
        ContextCompat.checkSelfPermission(context, "android.permission.health.READ_STEPS") == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)
    return when {
        !hasHcApp -> false to "Health Connect provider unavailable — manual daily step entry is active."
        !granted -> false to "Health Connect permission not granted — no sensor steps synced; manual daily entry is ready."
        else -> true to "Health Connect ready (manual entries override per date cleanly)."
    }
}

@Composable
fun NutritionProgressSection(
    state: AstraUiState,
    activeTab: ProgressSubTab,
    onSelectTab: (ProgressSubTab) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onSelectRangeOption: (ReportRangeOption) -> Unit,
    onSetCaloriesChartMode: (CaloriesChartMode) -> Unit,
    onSaveGoalForDay: (
        effectiveEpochDay: Long,
        calorieTarget: Int,
        carbsPct: Int,
        fatPct: Int,
        proteinPct: Int,
        fiberG: Double?,
        sugarG: Double?,
        sodiumMg: Int?,
        satFatG: Double?,
        cholesterolMg: Double?
    ) -> Unit,
    onOpenMeasurements: (MeasurementsMetric) -> Unit,
    onOpenWeeklyDigest: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenNutritionPdf: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onExportCsv: () -> String = { "" },
    modifier: Modifier = Modifier
) {
    var selectedMacroName by rememberSaveable { mutableStateOf(MacroFocus.CARBS.name) }
    val selectedMacro = MacroFocus.valueOf(selectedMacroName)
    var showManageGoalsSheet by remember { mutableStateOf(false) }

    val report = state.nutritionPeriodReport
    val weightSummary = remember(state.rawWeights) {
        NutritionCalculations.computeWeightSummary(state.rawWeights)
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header Bar (Progress vs Nutrition detail drill-down matching N06 vs N08-N10)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (activeTab != ProgressSubTab.OVERVIEW) {
                    IconButton(onClick = { onSelectTab(ProgressSubTab.OVERVIEW) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Progress Overview")
                    }
                    Text(
                        text = "Nutrition",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 4 Sub-tabs: Overview / Calories / Nutrients / Macros
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            ProgressSubTab.entries.forEach { tab ->
                val isSelected = tab == activeTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(2.5.dp)
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                RoundedCornerShape(99.dp)
                            )
                    )
                }
            }
        }
        HorizontalDivider(color = AstraTheme.colors.divider.copy(alpha = 0.45f))

        if (report == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Loading report data...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            when (activeTab) {
                ProgressSubTab.OVERVIEW -> {
                    ProgressOverviewContent(
                        profile = state.profile,
                        effectiveGoals = state.effectiveDayGoals,
                        report = report,
                        weightLogs = state.rawWeights,
                        weightSummary = weightSummary,
                        weightUnit = state.weightUnit,
                        onOpenCalories = { onSelectTab(ProgressSubTab.CALORIES) },
                        onOpenWeight = { onOpenMeasurements(MeasurementsMetric.WEIGHT) },
                        onOpenMacros = { onSelectTab(ProgressSubTab.MACROS) },
                        onOpenManageGoals = { showManageGoalsSheet = true },
                        onOpenWeeklyDigest = onOpenWeeklyDigest,
                        onApplyRoadmapTargets = { roadmap ->
                            val totalCal = (roadmap.proteinG * 4 + roadmap.carbsG * 4 + roadmap.fatG * 9).coerceAtLeast(1)
                            val pPct = ((roadmap.proteinG * 400.0) / totalCal).roundToInt().coerceIn(10, 60)
                            val fPct = ((roadmap.fatG * 900.0) / totalCal).roundToInt().coerceIn(15, 50)
                            val cPct = (100 - pPct - fPct).coerceAtLeast(10)
                            onSaveGoalForDay(
                                LocalDate.now().toEpochDay(),
                                roadmap.dailyCalories,
                                cPct,
                                fPct,
                                pPct,
                                roadmap.fiberG.toDouble(),
                                null,
                                null,
                                null,
                                null
                            )
                        }
                    )
                }

                ProgressSubTab.CALORIES -> {
                    CaloriesDetailContent(
                        report = report,
                        rangeOption = state.progressRangeOption,
                        mode = state.caloriesChartMode,
                        onShiftPeriod = onShiftPeriod,
                        onSelectRangeOption = onSelectRangeOption,
                        onSetMode = onSetCaloriesChartMode
                    )
                }

                ProgressSubTab.NUTRIENTS -> {
                    NutrientsDetailContent(
                        report = report,
                        rangeOption = state.progressRangeOption,
                        onShiftPeriod = onShiftPeriod,
                        onSelectRangeOption = onSelectRangeOption
                    )
                }

                ProgressSubTab.MACROS -> {
                    MacrosDetailContent(
                        report = report,
                        rangeOption = state.progressRangeOption,
                        selectedMacro = selectedMacro,
                        onSelectMacro = { selectedMacroName = it.name },
                        onShiftPeriod = onShiftPeriod,
                        onSelectRangeOption = onSelectRangeOption
                    )
                }
            }
        }
    }

    if (showManageGoalsSheet) {
        val currentEff = NutritionCalculations.effectiveGoalsForDay(
            epochDay = state.progressEndEpochDay,
            goalHistory = state.nutritionGoalHistory,
            fallbackTargets = state.targets
        )
        ManageNutritionGoalsDialog(
            initialEffectiveEpochDay = state.selectedEpochDay,
            initialGoals = currentEff,
            goalHistory = state.nutritionGoalHistory,
            onDismiss = { showManageGoalsSheet = false },
            onSave = { effDay, kcal, cPct, fPct, pPct, fib, sug, na, sat, chol ->
                onSaveGoalForDay(effDay, kcal, cPct, fPct, pPct, fib, sug, na, sat, chol)
                showManageGoalsSheet = false
            }
        )
    }
}

@Composable
private fun ProgressOverviewContent(
    profile: UserProfileEntity?,
    effectiveGoals: EffectiveNutritionGoals,
    report: NutritionPeriodReport,
    weightLogs: List<WeightLogEntity>,
    weightSummary: WeightSummary,
    weightUnit: WeightUnit = WeightUnit.KG,
    onOpenCalories: () -> Unit,
    onOpenWeight: () -> Unit,
    onOpenMacros: () -> Unit,
    onOpenManageGoals: () -> Unit,
    onOpenWeeklyDigest: () -> Unit,
    onApplyRoadmapTargets: (GoalRoadmapPlan) -> Unit
) {
    val bottomClearance = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomClearance),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (profile != null) {
            GoalRoadmapCard(
                profile = profile,
                effectiveGoals = effectiveGoals,
                weightLogs = weightLogs,
                weightUnit = weightUnit,
                onApplyRoadmapTargets = onApplyRoadmapTargets
            )
        }

        // N06: Calories Overview Card
        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenCalories)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = "Open Calories report")
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(0.9f)) {
                    Text(
                        text = if (report.isPartialThroughToday) "${report.dayCount}-day avg (to date)" else "${report.dayCount}-day avg",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${fmtOneDec(report.avgIntakeKcal)} cal",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatRangeTitle(report.startEpochDay, report.endEpochDay),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                MiniWeekBarStrip(
                    days = report.days.takeLast(7).map {
                        val dLabel = LocalDate.ofEpochDay(it.epochDay).dayOfWeek.name.take(1)
                        Triple(dLabel, it.intakeKcal.toFloat(), maxOf(it.goalKcal.toFloat(), 1f))
                    },
                    barColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1.4f)
                )
            }
        }

        // N06: Weight Overview Card (opens N12)
        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenWeight)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Weight", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = "Open Weight measurements")
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(0.95f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Start", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = weightSummary.startKg?.let { UnitConverters.formatWeight(it, weightUnit) } ?: "--",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    val curDate = weightSummary.currentEpochDay?.let {
                        LocalDate.ofEpochDay(it).format(DateTimeFormatter.ofPattern("dd/MM"))
                    }
                    Text(
                        text = if (curDate != null) "Current ($curDate)" else "Current",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = weightSummary.currentKg?.let { UnitConverters.formatWeight(it, weightUnit) } ?: "--",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text("Change", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val ch = weightSummary.changeKg
                    val chText = when {
                        ch == null -> "--"
                        ch > 0.0 -> "↗ +${UnitConverters.formatWeight(ch, weightUnit)}"
                        ch < 0.0 -> "↘ ${UnitConverters.formatWeight(ch, weightUnit)}"
                        else -> "→ 0 ${weightUnit.label}"
                    }
                    Text(chText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }

                ObservedWeightMiniChart(
                    weights = weightLogs,
                    weightUnit = weightUnit,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(132.dp)
                )
            }
        }

        // N06 / N07: Macros Overview Card
        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenMacros)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Macros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.ChevronRight, contentDescription = "Open Macros report")
            }
            Spacer(Modifier.height(10.dp))
            MacroOverviewMiniRow(
                label = "Carbs",
                avgGrams = report.avgCarbsG,
                color = AstraTheme.colors.carbs,
                days = report.days.takeLast(7).map {
                    LocalDate.ofEpochDay(it.epochDay).dayOfWeek.name.take(1) to it.carbsG.toFloat()
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = AstraTheme.colors.divider.copy(alpha = 0.3f))
            MacroOverviewMiniRow(
                label = "Fat",
                avgGrams = report.avgFatG,
                color = AstraTheme.colors.fat,
                days = report.days.takeLast(7).map {
                    LocalDate.ofEpochDay(it.epochDay).dayOfWeek.name.take(1) to it.fatG.toFloat()
                }
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = AstraTheme.colors.divider.copy(alpha = 0.3f))
            MacroOverviewMiniRow(
                label = "Protein",
                avgGrams = report.avgProteinG,
                color = AstraTheme.colors.protein,
                days = report.days.takeLast(7).map {
                    LocalDate.ofEpochDay(it.epochDay).dayOfWeek.name.take(1) to it.proteinG.toFloat()
                }
            )
        }

        // N07: Manage my goals
        TextButton(
            onClick = onOpenManageGoals,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Manage my goals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }

        // N07: Reports -> Weekly Digest
        BentoCard(contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
            Text("Reports", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenWeeklyDigest)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text("Weekly Digest", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(
                            text = formatRangeTitle(report.startEpochDay, report.endEpochDay),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "Open Weekly Digest")
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun MiniWeekBarStrip(
    days: List<Triple<String, Float, Float>>,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(days.maxOfOrNull { maxOf(it.second, it.third) } ?: 1f, 1f)
    val trackBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    Row(
        modifier = modifier.height(104.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        days.forEach { (label, value, _) ->
            val frac = (value / maxVal).coerceIn(0f, 1f)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "$label: ${value.roundToInt()}" },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(78.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(trackBg),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    if (frac > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(frac.coerceAtLeast(0.06f))
                                .background(barColor, RoundedCornerShape(99.dp))
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ObservedWeightMiniChart(
    weights: List<WeightLogEntity>,
    modifier: Modifier = Modifier,
    weightUnit: WeightUnit = WeightUnit.KG
) {
    val sorted = remember(weights) {
        weights.sortedWith(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }.thenBy { it.id })
    }
    val pointColor = MaterialTheme.colorScheme.primary
    val gridColor = AstraTheme.colors.divider.copy(alpha = 0.5f)
    val textColor = MaterialTheme.colorScheme.onSurfaceVariant

    if (sorted.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text("No weight entries", style = MaterialTheme.typography.labelSmall, color = textColor)
        }
        return
    }

    val minW = (sorted.minOf { it.weightKg } - 1.5).coerceAtLeast(20.0)
    val maxW = sorted.maxOf { it.weightKg } + 1.5
    val span = (maxW - minW).coerceAtLeast(2.0)

    Column(modifier = modifier) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxHeight().padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(fmtOneDec(UnitConverters.displayWeight(maxW, weightUnit)), style = MaterialTheme.typography.labelSmall, color = textColor)
                Text(fmtOneDec(UnitConverters.displayWeight(minW + span / 2.0, weightUnit)), style = MaterialTheme.typography.labelSmall, color = textColor)
                Text(fmtOneDec(UnitConverters.displayWeight(minW, weightUnit)), style = MaterialTheme.typography.labelSmall, color = textColor)
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics {
                        contentDescription = "Weight trend from ${UnitConverters.formatWeight(sorted.first().weightKg, weightUnit)} to ${UnitConverters.formatWeight(sorted.last().weightKg, weightUnit)}"
                    }
            ) {
                val w = size.width
                val h = size.height
                val padY = 10f
                val plotH = (h - padY * 2).coerceAtLeast(10f)
                listOf(padY, padY + plotH / 2f, padY + plotH).forEach { y ->
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }
                val coords = if (sorted.size == 1) {
                    val normY = ((sorted[0].weightKg - minW) / span).toFloat().coerceIn(0f, 1f)
                    listOf(Offset(w * 0.5f, padY + plotH * (1f - normY)))
                } else {
                    val minDay = sorted.first().dateEpochDay
                    val daySpan = (sorted.last().dateEpochDay - minDay).coerceAtLeast(1L).toFloat()
                    sorted.map { entry ->
                        val nx = ((entry.dateEpochDay - minDay).toFloat() / daySpan).coerceIn(0f, 1f)
                        val ny = ((entry.weightKg - minW) / span).toFloat().coerceIn(0f, 1f)
                        Offset(w * (0.06f + 0.88f * nx), padY + plotH * (1f - ny))
                    }
                }
                if (coords.size >= 2) {
                    val path = Path().apply {
                        moveTo(coords[0].x, coords[0].y)
                        for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                    }
                    drawPath(path, color = pointColor, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
                }
                coords.forEach { pt ->
                    drawCircle(color = pointColor, radius = 9f, center = pt)
                    drawCircle(color = Color.White, radius = 4f, center = pt)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        val firstDate = LocalDate.ofEpochDay(sorted.first().dateEpochDay).format(DateTimeFormatter.ofPattern("dd/MM"))
        val lastDate = LocalDate.ofEpochDay(sorted.last().dateEpochDay).format(DateTimeFormatter.ofPattern("dd/MM"))
        Row(modifier = Modifier.fillMaxWidth().padding(start = 32.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(firstDate, style = MaterialTheme.typography.labelSmall, color = textColor)
            if (sorted.size > 1 && lastDate != firstDate) {
                Text(lastDate, style = MaterialTheme.typography.labelSmall, color = textColor)
            }
        }
    }
}

@Composable
private fun MacroOverviewMiniRow(
    label: String,
    avgGrams: Double,
    color: Color,
    days: List<Pair<String, Float>>
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(0.9f)) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = color)
            Spacer(Modifier.height(2.dp))
            Text("7-day avg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${fmtOneDec(avgGrams)} g", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        MiniWeekBarStrip(
            days = days.map { Triple(it.first, it.second, 1f) },
            barColor = color,
            modifier = Modifier.weight(1.4f)
        )
    }
}

@Composable
private fun SharedIntervalPickerBar(
    rangeOption: ReportRangeOption,
    startEpochDay: Long,
    endEpochDay: Long,
    isPartialThroughToday: Boolean,
    onShiftPeriod: (Int) -> Unit,
    onSelectRangeOption: (ReportRangeOption) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { onShiftPeriod(-1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous period")
            }
            Box {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { expanded = true }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = rangeOption.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Select period range",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatRangeTitle(startEpochDay, endEpochDay),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (isPartialThroughToday && rangeOption != ReportRangeOption.DAY) {
                        Text(
                            text = "Through today (full ${rangeOption.days}d window)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    ReportRangeOption.entries.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(opt.label) },
                            onClick = {
                                onSelectRangeOption(opt)
                                expanded = false
                            }
                        )
                    }
                }
            }
            IconButton(onClick = { onShiftPeriod(1) }) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next period")
            }
        }
        ElectricSegmentedControl(
            options = ReportRangeOption.entries,
            selectedOption = rangeOption,
            optionLabel = {
                when (it) {
                    ReportRangeOption.DAY -> "1D"
                    ReportRangeOption.WEEK -> "1W"
                    ReportRangeOption.TWO_WEEKS -> "2W"
                    ReportRangeOption.MONTH -> "1M"
                }
            },
            onSelect = onSelectRangeOption,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun CaloriesDetailContent(
    report: NutritionPeriodReport,
    rangeOption: ReportRangeOption,
    mode: CaloriesChartMode,
    onShiftPeriod: (Int) -> Unit,
    onSelectRangeOption: (ReportRangeOption) -> Unit,
    onSetMode: (CaloriesChartMode) -> Unit
) {
    val bottomClearance = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SharedIntervalPickerBar(
            rangeOption = rangeOption,
            startEpochDay = report.startEpochDay,
            endEpochDay = report.endEpochDay,
            isPartialThroughToday = report.isPartialThroughToday,
            onShiftPeriod = onShiftPeriod,
            onSelectRangeOption = onSelectRangeOption
        )

        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Segmented Total | Net toggle
            ElectricSegmentedControl(
                options = CaloriesChartMode.entries,
                selectedOption = mode,
                optionLabel = { it.label },
                onSelect = onSetMode
            )
            Spacer(Modifier.height(10.dp))

            val avgVal = if (mode == CaloriesChartMode.NET) report.avgNetKcal else report.avgIntakeKcal
            val valuesForBars = report.days.map { d ->
                val v = if (mode == CaloriesChartMode.NET) d.netKcal else d.intakeKcal
                val lbl = LocalDate.ofEpochDay(d.epochDay).dayOfWeek.name.take(3)
                lbl to v.toDouble()
            }
            val goalLine = report.avgGoalKcal.coerceAtLeast(100.0)
            val maxY = maxOf(
                valuesForBars.maxOfOrNull { it.second } ?: 0.0,
                goalLine * 1.15,
                2500.0
            )
            val barColor = MaterialTheme.colorScheme.primary
            val lineColor = AstraTheme.colors.protein
            val gridColor = AstraTheme.colors.divider.copy(alpha = 0.45f)
            val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

            Row(modifier = Modifier.fillMaxWidth().height(170.dp)) {
                Column(
                    modifier = Modifier.fillMaxHeight().padding(end = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(fmtNum(maxY.roundToInt()), style = MaterialTheme.typography.labelSmall, color = labelColor)
                    Text(fmtNum((maxY * 0.5).roundToInt()), style = MaterialTheme.typography.labelSmall, color = labelColor)
                    Text("0", style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics {
                                contentDescription = "${mode.label} calories average ${fmtOneDec(avgVal)} kcal vs goal ${fmtOneDec(goalLine)} kcal"
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        listOf(0f, h * 0.5f, h).forEach { y ->
                            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                        }
                        val slots = valuesForBars + ("Avg" to avgVal)
                        val slotW = w / maxOf(slots.size, 1)
                        slots.forEachIndexed { idx, (_, rawVal) ->
                            val barH = ((maxOf(rawVal, 0.0) / maxY).toFloat().coerceIn(0f, 1f)) * h
                            if (barH > 0f) {
                                val bw = (slotW * 0.46f).coerceIn(8f, 34f)
                                val leftX = idx * slotW + (slotW - bw) * 0.5f
                                drawRect(
                                    color = if (idx == slots.lastIndex) barColor.copy(alpha = 0.72f) else barColor,
                                    topLeft = Offset(leftX, h - barH),
                                    size = androidx.compose.ui.geometry.Size(bw, barH)
                                )
                            }
                        }
                        val goalY = h - ((goalLine / maxY).toFloat().coerceIn(0f, 1f)) * h
                        drawLine(
                            color = lineColor,
                            start = Offset(0f, goalY),
                            end = Offset(w, goalY),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                        )
                    }
                }
            }
            val barLabels = (if (valuesForBars.size <= 7) valuesForBars.map { it.first } else listOf(valuesForBars.first().first, "…", valuesForBars.last().first)) + listOf("Avg")
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 36.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                barLabels.forEach { lbl ->
                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = AstraTheme.colors.divider.copy(alpha = 0.35f))

            val underGoal = if (mode == CaloriesChartMode.NET) report.netUnderGoalKcal else report.totalUnderGoalKcal
            val balanceLabel = when {
                mode == CaloriesChartMode.NET && underGoal >= 0 -> "Net Calories Under Period Goal"
                mode == CaloriesChartMode.NET -> "Net Calories Over Period Goal"
                underGoal >= 0 -> "Total Calories Under Period Goal"
                else -> "Total Calories Over Period Goal"
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(balanceLabel, style = MaterialTheme.typography.bodyMedium)
                Text("${fmtNum(abs(underGoal))} kcal", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(if (mode == CaloriesChartMode.NET) "Net Average" else "Total Average", style = MaterialTheme.typography.bodyMedium)
                Text("${fmtOneDec(avgVal)} kcal", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (report.hasEstimateGoalDays) "Goal (profile est. on unconfigured days)" else "Goal",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("${fmtNum(report.avgGoalKcal.roundToInt())} kcal", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            }
        }

        // Ranked Foods Highest in Calories
        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Foods Highest in Calories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AstraTheme.colors.protein)
            }
            Spacer(Modifier.height(10.dp))
            if (report.rankedFoodsByKcal.isEmpty()) {
                Text(
                    text = "No foods logged in this period.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                report.rankedFoodsByKcal.take(8).forEachIndexed { idx, entry ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.foodName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("${fmtNum(entry.totalCalories)} kcal", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun NutrientsDetailContent(
    report: NutritionPeriodReport,
    rangeOption: ReportRangeOption,
    onShiftPeriod: (Int) -> Unit,
    onSelectRangeOption: (ReportRangeOption) -> Unit
) {
    val bottomClearance = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomClearance),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SharedIntervalPickerBar(
            rangeOption = rangeOption,
            startEpochDay = report.startEpochDay,
            endEpochDay = report.endEpochDay,
            isPartialThroughToday = report.isPartialThroughToday,
            onShiftPeriod = onShiftPeriod,
            onSelectRangeOption = onSelectRangeOption
        )

        BentoCard(
            contentPadding = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Nutrient", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.9f))
                Text("Avg", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.8f))
                Text("Goal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.8f))
                Text("Left", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1.0f))
            }
            HorizontalDivider(color = AstraTheme.colors.divider.copy(alpha = 0.4f))

            report.nutrientRows.forEach { row ->
                NutrientTableRowItem(row)
                HorizontalDivider(color = AstraTheme.colors.divider.copy(alpha = 0.2f))
            }

            if (report.nutrientRows.any { it.coverage != NutrientCoverage.KNOWN || it.goalPerDay == null }) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "\"--\" distinguishes nutrients not reported by logged foods or unconfigured goals (zero is never fabricated for unknown fields). * marks partial coverage across logged items.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun NutrientTableRowItem(row: NutrientReportRow) {
    val avgLabel = when {
        row.avgPerDay == null -> "--"
        row.coverage == NutrientCoverage.PARTIAL -> "${fmtOneDec(row.avgPerDay)}*"
        else -> fmtOneDec(row.avgPerDay)
    }
    val goalLabel = row.goalPerDay?.let { fmtOneDec(it) } ?: "--"
    val leftLabel = when {
        row.leftPerDay == null -> "--"
        row.leftPerDay < 0.0 -> "${fmtOneDec(abs(row.leftPerDay))} ${row.unit} over"
        else -> "${fmtOneDec(row.leftPerDay)} ${row.unit}"
    }
    val progress = if (row.avgPerDay != null && row.goalPerDay != null && row.goalPerDay > 0.0) {
        (row.avgPerDay / row.goalPerDay).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(row.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1.9f))
            Text(avgLabel, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.8f))
            Text(goalLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.8f))
            Text(
                text = leftLabel,
                style = MaterialTheme.typography.bodySmall,
                color = if ((row.leftPerDay ?: 0.0) < 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.weight(1.0f)
            )
        }
        Spacer(Modifier.height(5.dp))
        ElectricMeterBar(
            label = "",
            valueText = "",
            progress = progress,
            barColor = if ((row.leftPerDay ?: 0.0) < 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MacrosDetailContent(
    report: NutritionPeriodReport,
    rangeOption: ReportRangeOption,
    selectedMacro: MacroFocus,
    onSelectMacro: (MacroFocus) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onSelectRangeOption: (ReportRangeOption) -> Unit
) {
    val bottomClearance = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = bottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SharedIntervalPickerBar(
            rangeOption = rangeOption,
            startEpochDay = report.startEpochDay,
            endEpochDay = report.endEpochDay,
            isPartialThroughToday = report.isPartialThroughToday,
            onShiftPeriod = onShiftPeriod,
            onSelectRangeOption = onSelectRangeOption
        )

        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            val cColor = AstraTheme.colors.carbs
            val fColor = AstraTheme.colors.fat
            val pColor = AstraTheme.colors.protein
            val gridColor = AstraTheme.colors.divider.copy(alpha = 0.45f)
            val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

            val maxDailyMacroEnergy = maxOf(
                report.days.maxOfOrNull { (4.0 * it.carbsG) + (9.0 * it.fatG) + (4.0 * it.proteinG) } ?: 0.0,
                100.0
            )
            val avgEnergy = (4.0 * report.avgCarbsG) + (9.0 * report.avgFatG) + (4.0 * report.avgProteinG)

            Row(modifier = Modifier.fillMaxWidth().height(148.dp)) {
                Column(
                    modifier = Modifier.fillMaxHeight().padding(end = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(fmtNum(maxDailyMacroEnergy.roundToInt()), style = MaterialTheme.typography.labelSmall, color = labelColor)
                    Text(fmtNum((maxDailyMacroEnergy * 0.5).roundToInt()), style = MaterialTheme.typography.labelSmall, color = labelColor)
                    Text("0", style = MaterialTheme.typography.labelSmall, color = labelColor)
                }
                Canvas(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val w = size.width
                    val h = size.height
                    listOf(0f, h * 0.5f, h).forEach { y ->
                        drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                    }
                    val slots = report.days.map { Triple(4.0 * it.carbsG, 9.0 * it.fatG, 4.0 * it.proteinG) } +
                        Triple(4.0 * report.avgCarbsG, 9.0 * report.avgFatG, 4.0 * report.avgProteinG)
                    val slotW = w / maxOf(slots.size, 1)
                    slots.forEachIndexed { idx, (ce, fe, pe) ->
                        val bw = (slotW * 0.46f).coerceIn(8f, 32f)
                        val x = idx * slotW + (slotW - bw) * 0.5f
                        val cH = ((ce / maxDailyMacroEnergy).toFloat().coerceIn(0f, 1f)) * h
                        val fH = ((fe / maxDailyMacroEnergy).toFloat().coerceIn(0f, 1f)) * h
                        val pH = ((pe / maxDailyMacroEnergy).toFloat().coerceIn(0f, 1f)) * h
                        var bottomY = h
                        if (cH > 0f) {
                            drawRect(cColor, Offset(x, bottomY - cH), androidx.compose.ui.geometry.Size(bw, cH))
                            bottomY -= cH
                        }
                        if (fH > 0f) {
                            drawRect(fColor, Offset(x, bottomY - fH), androidx.compose.ui.geometry.Size(bw, fH))
                            bottomY -= fH
                        }
                        if (pH > 0f) {
                            drawRect(pColor, Offset(x, bottomY - pH), androidx.compose.ui.geometry.Size(bw, pH))
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                Text("Macro (tap to rank)", style = MaterialTheme.typography.labelSmall, color = labelColor, modifier = Modifier.weight(2f))
                Text("Avg %", style = MaterialTheme.typography.labelSmall, color = labelColor, modifier = Modifier.weight(0.7f))
                Text("Goal", style = MaterialTheme.typography.labelSmall, color = labelColor, modifier = Modifier.weight(0.7f))
            }

            MacroKeyRow(
                label = "Carbohydrates",
                grams = report.totalCarbsG,
                avgPct = report.macroCarbsPct,
                goalPct = report.goalCarbsPct,
                color = cColor,
                selected = selectedMacro == MacroFocus.CARBS,
                onClick = { onSelectMacro(MacroFocus.CARBS) }
            )
            MacroKeyRow(
                label = "Fat",
                grams = report.totalFatG,
                avgPct = report.macroFatPct,
                goalPct = report.goalFatPct,
                color = fColor,
                selected = selectedMacro == MacroFocus.FAT,
                onClick = { onSelectMacro(MacroFocus.FAT) }
            )
            MacroKeyRow(
                label = "Protein",
                grams = report.totalProteinG,
                avgPct = report.macroProteinPct,
                goalPct = report.goalProteinPct,
                color = pColor,
                selected = selectedMacro == MacroFocus.PROTEIN,
                onClick = { onSelectMacro(MacroFocus.PROTEIN) }
            )
            if (avgEnergy <= 0.0) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "No macro energy logged in this period (0% shares).",
                    style = MaterialTheme.typography.labelSmall,
                    color = labelColor
                )
            }
        }

        // Ranked Foods by Selected Macro
        val rankedList = when (selectedMacro) {
            MacroFocus.CARBS -> report.rankedFoodsByCarbs
            MacroFocus.FAT -> report.rankedFoodsByFat
            MacroFocus.PROTEIN -> report.rankedFoodsByProtein
        }
        BentoCard(
            contentPadding = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Foods Highest in ${selectedMacro.label}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = AstraTheme.colors.protein)
            }
            Spacer(Modifier.height(10.dp))
            if (rankedList.isEmpty()) {
                Text("No foods logged in this period.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                rankedList.take(8).forEachIndexed { idx, f ->
                    if (idx > 0) Spacer(Modifier.height(8.dp))
                    val grams = when (selectedMacro) {
                        MacroFocus.CARBS -> f.carbsG
                        MacroFocus.FAT -> f.fatG
                        MacroFocus.PROTEIN -> f.proteinG
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(f.foodName, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Text("${fmtOneDec(grams)} g", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun MacroKeyRow(
    label: String,
    grams: Double,
    avgPct: Double,
    goalPct: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) color.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(14.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$label (${fmtOneDec(grams)} g)",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.weight(1.9f)
        )
        Text("${fmtOneDec(avgPct)}%", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.7f))
        Text("$goalPct%", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.7f))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ManageNutritionGoalsDialog(
    initialEffectiveEpochDay: Long,
    initialGoals: com.astra.app.data.model.EffectiveNutritionGoals,
    goalHistory: List<NutritionGoalHistoryEntity>,
    onDismiss: () -> Unit,
    onSave: (
        effectiveEpochDay: Long,
        calorieTarget: Int,
        carbsPct: Int,
        fatPct: Int,
        proteinPct: Int,
        fiberG: Double?,
        sugarG: Double?,
        sodiumMg: Int?,
        satFatG: Double?,
        cholesterolMg: Double?
    ) -> Unit
) {
    var effectiveDay by remember { mutableStateOf(initialEffectiveEpochDay) }
    var showDatePicker by remember { mutableStateOf(false) }
    var kcalText by remember { mutableStateOf(initialGoals.calorieTarget.toString()) }
    var carbsPctText by remember { mutableStateOf(initialGoals.carbsPct.toString()) }
    var fatPctText by remember { mutableStateOf(initialGoals.fatPct.toString()) }
    var proteinPctText by remember { mutableStateOf(initialGoals.proteinPct.toString()) }
    var fiberText by remember { mutableStateOf(initialGoals.fiberTargetG.roundToInt().toString()) }
    var sugarText by remember { mutableStateOf(initialGoals.sugarTargetG.roundToInt().toString()) }
    var sodiumText by remember { mutableStateOf(initialGoals.sodiumTargetMg.toString()) }

    val kcalVal = kcalText.toIntOrNull()
    val cVal = carbsPctText.toIntOrNull() ?: 50
    val fVal = fatPctText.toIntOrNull() ?: 30
    val pVal = proteinPctText.toIntOrNull() ?: 20

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage Nutrition Goals") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Goals apply forward from their effective date without altering earlier weeks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Effective From: ${LocalDate.ofEpochDay(effectiveDay)}")
                }
                ElectricTextField(
                    value = kcalText,
                    onValueChange = { kcalText = it.filter(Char::isDigit) },
                    label = { Text("Daily Calories (kcal)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricSlider(
                    value = (kcalVal ?: initialGoals.calorieTarget).toFloat().coerceIn(1200f, 4500f),
                    onValueChange = { kcalText = ((it / 50f).roundToInt() * 50).toString() },
                    valueRange = 1200f..4500f,
                    tickSteps = 33,
                    accessibilityLabel = "Daily Calories Target"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = carbsPctText,
                        onValueChange = { carbsPctText = it.filter(Char::isDigit) },
                        label = { Text("Carbs %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = fatPctText,
                        onValueChange = { fatPctText = it.filter(Char::isDigit) },
                        label = { Text("Fat %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = proteinPctText,
                        onValueChange = { proteinPctText = it.filter(Char::isDigit) },
                        label = { Text("Prot %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Protein % Target (${pVal}%)", style = MaterialTheme.typography.labelMedium)
                ElectricSlider(
                    value = pVal.toFloat().coerceIn(10f, 50f),
                    onValueChange = { nextP ->
                        val p = nextP.roundToInt().coerceIn(10, 50)
                        val remaining = (100 - p).coerceAtLeast(10)
                        val f = fVal.coerceIn(10, remaining - 10)
                        val c = (remaining - f).coerceAtLeast(0)
                        proteinPctText = p.toString()
                        fatPctText = f.toString()
                        carbsPctText = c.toString()
                    },
                    valueRange = 10f..50f,
                    tickSteps = 16,
                    accentColor = AstraTheme.colors.protein,
                    accessibilityLabel = "Protein Percent Target"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(
                        value = fiberText,
                        onValueChange = { fiberText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Fiber (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = sugarText,
                        onValueChange = { sugarText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Sugar (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    ElectricTextField(
                        value = sodiumText,
                        onValueChange = { sodiumText = it.filter(Char::isDigit) },
                        label = { Text("Sodium (mg)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (goalHistory.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Saved Goal History", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    goalHistory.take(5).forEach { gh ->
                        Text(
                            text = "${LocalDate.ofEpochDay(gh.effectiveEpochDay)} → ${gh.calorieTarget} kcal (C ${gh.carbsPct}% · F ${gh.fatPct}% · P ${gh.proteinPct}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = "Currently falling back to personalized profile estimate.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save Goal",
                enabled = kcalVal != null && kcalVal in 800..10_000,
                onClick = {
                    if (kcalVal != null) {
                        onSave(
                            effectiveDay,
                            kcalVal,
                            cVal,
                            fVal,
                            pVal,
                            fiberText.toDoubleOrNull(),
                            sugarText.toDoubleOrNull(),
                            sodiumText.toIntOrNull(),
                            null,
                            null
                        )
                    }
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        ElectricDatePickerDialog(
            selectedDate = LocalDate.ofEpochDay(effectiveDay),
            onSelectDate = { effectiveDay = it.toEpochDay() },
            onDismiss = { showDatePicker = false },
            title = "Effective Date"
        )
    }
}

@Composable
fun MeasurementsScreen(
    state: AstraUiState,
    onSelectMetric: (MeasurementsMetric) -> Unit,
    onSelectRange: (MeasurementsRange) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onLogWeight: (Double, String, Long, ByteArray?) -> Unit,
    onUpdateWeight: (WeightLogEntity, Double, Long, String, ByteArray?, Boolean) -> Unit,
    onDeleteWeight: (WeightLogEntity) -> Unit,
    onLogSteps: (Long, Int) -> Unit,
    onClearSteps: (Long) -> Unit,
    @Suppress("UNUSED_PARAMETER") onExportCsv: () -> String = { "" },
    onEditProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val metric = state.measurementsMetric
    val range = state.measurementsRange
    val endDay = state.measurementsAnchorEpochDay
    val startDay = when (val days = range.days) {
        null -> {
            val minW = state.rawWeights.minOfOrNull { it.dateEpochDay }
            val minS = state.stepsLogs.minOfOrNull { it.dateEpochDay }
            listOfNotNull(minW, minS, endDay - 29L).minOrNull() ?: (endDay - 29L)
        }
        else -> endDay - (days.toLong() - 1L)
    }

    var showMetricMenu by remember { mutableStateOf(false) }
    var showRangeMenu by remember { mutableStateOf(false) }
    var showWeightEditorFor by remember { mutableStateOf<WeightLogEntity?>(null) }
    var showAddWeightDialog by remember { mutableStateOf(false) }
    var viewingPhotoEntry by remember { mutableStateOf<WeightLogEntity?>(null) }
    var showStepsDialogForDay by remember { mutableStateOf<Pair<Long, Int?>?>(null) }

    val (hcReady, hcStatusMessage) = remember(metric) { detectStepsProviderStatus(context) }

    val weightsInRange = remember(state.rawWeights, startDay, endDay, range) {
        if (range == MeasurementsRange.ALL) {
            state.rawWeights.sortedWith(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }.thenBy { it.id })
        } else {
            state.rawWeights
                .filter { it.dateEpochDay in startDay..endDay }
                .sortedWith(compareBy<WeightLogEntity> { it.dateEpochDay }.thenBy { it.loggedAt }.thenBy { it.id })
        }
    }
    val stepStatuses = remember(state.stepsLogs, startDay, endDay) {
        NutritionCalculations.buildStepStatusesForRange(startDay, endDay, state.stepsLogs)
    }

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // N11 / N12 Action Bar: Metric selector + Range selector + Export + Add
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        OutlinedButton(onClick = { showMetricMenu = true }) {
                            Icon(
                                if (metric == MeasurementsMetric.WEIGHT) Icons.Default.MonitorWeight else Icons.Default.DirectionsWalk,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(metric.label, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = showMetricMenu, onDismissRequest = { showMetricMenu = false }) {
                            MeasurementsMetric.entries.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m.label) },
                                    onClick = {
                                        onSelectMetric(m)
                                        showMetricMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box {
                        OutlinedButton(onClick = { showRangeMenu = true }) {
                            Text(range.label, fontWeight = FontWeight.SemiBold)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(expanded = showRangeMenu, onDismissRequest = { showRangeMenu = false }) {
                            MeasurementsRange.entries.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r.label) },
                                    onClick = {
                                        onSelectRange(r)
                                        showRangeMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            if (metric == MeasurementsMetric.WEIGHT) {
                                showAddWeightDialog = true
                            } else {
                                val existingSteps = state.stepsLogs.firstOrNull { it.dateEpochDay == state.selectedEpochDay }?.steps
                                showStepsDialogForDay = state.selectedEpochDay to existingSteps
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = if (metric == MeasurementsMetric.WEIGHT) "Add weight" else "Log steps")
                    }
                }
            }
        }

        // Date Range Navigator
        if (range != MeasurementsRange.ALL) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onShiftPeriod(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous range")
                    }
                    Text(
                        text = formatRangeTitle(startDay, endDay),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = { onShiftPeriod(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next range")
                    }
                }
            }
        }

        if (metric == MeasurementsMetric.WEIGHT) {
            // N12 Weight Trend ElectricStatCard + Observed Chart
            item {
                val summary = remember(weightsInRange) { NutritionCalculations.computeWeightSummary(weightsInRange) }
                val sparkline = remember(weightsInRange) {
                    val pts = weightsInRange.map { it.weightKg.toFloat() }
                    if (pts.size >= 2) pts else if (pts.size == 1) listOf(pts.first(), pts.first()) else listOf(0f, 0f)
                }
                val chStr = summary.changeKg?.let {
                    val disp = UnitConverters.displayWeight(it, state.weightUnit)
                    if (disp > 0.0) "+${fmtOneDec(disp)} ${state.weightUnit.label}" else "${fmtOneDec(disp)} ${state.weightUnit.label}"
                } ?: "0.0 ${state.weightUnit.label}"
                ElectricStatCard(
                    title = "Weight Trend (${summary.observedCount} entries)",
                    value = summary.currentKg?.let { UnitConverters.formatWeight(it, state.weightUnit) } ?: "--",
                    deltaText = chStr,
                    sparklinePoints = sparkline,
                    positiveDelta = (summary.changeKg ?: 0.0) <= 0.0
                )
            }
            item {
                val summary = remember(weightsInRange) { NutritionCalculations.computeWeightSummary(weightsInRange) }
                BentoCard(contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("Weight Trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            val chStr = summary.changeKg?.let {
                                val disp = UnitConverters.displayWeight(it, state.weightUnit)
                                if (disp > 0.0) "+${fmtOneDec(disp)} ${state.weightUnit.label}" else "${fmtOneDec(disp)} ${state.weightUnit.label}"
                            } ?: "--"
                            Text(
                                text = "Current: ${summary.currentKg?.let { UnitConverters.formatWeight(it, state.weightUnit) } ?: "--"} • Change: $chStr (${summary.observedCount} entries)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricButton(
                            text = "Add",
                            icon = Icons.Default.Add,
                            onClick = { showAddWeightDialog = true },
                            primaryAccent = true
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ObservedWeightMiniChart(
                        weights = weightsInRange,
                        weightUnit = state.weightUnit,
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    )
                }
            }

            // Entries Header + Share Filtered
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Entries (${weightsInRange.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (weightsInRange.isEmpty()) {
                item {
                    BentoCard(contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No weight entries recorded in this range.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                val newestFirst = weightsInRange.reversed()
                items(newestFirst, key = { it.id }) { entry ->
                    val dateStr = LocalDate.ofEpochDay(entry.dateEpochDay)
                        .format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"))
                    val photoFile = remember(entry.photoPath) {
                        entry.photoPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
                    }
                    BentoCard(
                        cornerRadius = 16.dp,
                        contentPadding = 14.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showWeightEditorFor = entry }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dateStr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = UnitConverters.formatWeight(entry.weightKg, state.weightUnit) + if (entry.note.isNotBlank()) " • ${entry.note}" else "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (photoFile != null) {
                                    val bmp = remember(photoFile.absolutePath, photoFile.lastModified()) {
                                        BitmapFactory.decodeFile(photoFile.absolutePath)
                                    }
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "View weight photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                                                .clickable { viewingPhotoEntry = entry }
                                        )
                                    }
                                } else {
                                    IconButton(onClick = { showWeightEditorFor = entry }) {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = "Attach photo to entry")
                                    }
                                }
                                IconButton(onClick = { shareSingleWeightEntry(context, entry) }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share weight entry")
                                }
                                IconButton(onClick = { onDeleteWeight(entry) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete weight entry")
                                }
                            }
                        }
                    }
                }
            }

            // Personalized Body & Targets Card (shared parity with BodyMetrics)
            state.targets?.let { t ->
                val p = state.profile
                item {
                    BentoCard(contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Body & Targets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (p != null) {
                                TextButton(onClick = onEditProfile) { Text("Edit Profile") }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "BMI ${t.bmi} (${t.bmiCategory}) · BMR ${t.bmr} kcal · TDEE ${t.tdee} kcal · Ideal ${UnitConverters.formatWeightNumber(t.idealWeightMinKg, state.weightUnit)}–${UnitConverters.formatWeight(t.idealWeightMaxKg, state.weightUnit)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // N11 Steps View
            item {
                BentoCard(
                    contentPadding = 14.dp,
                    containerColor = if (hcReady) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Steps Source", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(hcStatusMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = {
                            val existing = state.stepsLogs.firstOrNull { it.dateEpochDay == state.selectedEpochDay }?.steps
                            showStepsDialogForDay = state.selectedEpochDay to existing
                        }) {
                            Text("Log Steps")
                        }
                    }
                }
            }

            item {
                val recorded = stepStatuses.filter { !it.isMissing }
                val missingCount = stepStatuses.count { it.isMissing }
                val avgRecorded = if (recorded.isNotEmpty()) (recorded.sumOf { it.steps ?: 0 }.toDouble() / recorded.size) else null
                BentoCard(contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Text("Steps Chart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (recorded.isEmpty()) {
                            "No step records in this period ($missingCount days missing — not fabricated as 0)."
                        } else {
                            "Avg across ${recorded.size} recorded day(s): ${fmtNum(avgRecorded!!.roundToInt())} steps · Missing days: $missingCount"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    StepsObservedBarChart(
                        statuses = stepStatuses,
                        modifier = Modifier.fillMaxWidth().height(175.dp)
                    )
                }
            }

            item {
                Text("Daily Step Records (${stepStatuses.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }

            items(stepStatuses.reversed(), key = { it.epochDay }) { status ->
                val dStr = LocalDate.ofEpochDay(status.epochDay).format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"))
                BentoCard(
                    cornerRadius = 16.dp,
                    contentPadding = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showStepsDialogForDay = status.epochDay to status.steps }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dStr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = when (val s = status.steps) {
                                    null -> "No record (missing)"
                                    else -> "${fmtNum(s)} steps • Source: ${if (status.source == "HEALTH_CONNECT") "Health Connect" else "Manual entry"}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (status.isMissing) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                            )
                        }
                        Row {
                            IconButton(onClick = { showStepsDialogForDay = status.epochDay to status.steps }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit steps for $dStr")
                            }
                            if (!status.isMissing) {
                                IconButton(onClick = { onClearSteps(status.epochDay) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Clear steps for $dStr")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWeightDialog) {
        WeightEntryEditorDialog(
            initialEpochDay = state.selectedEpochDay,
            initialWeightKg = state.profile?.currentWeightKg ?: 70.0,
            initialNote = "",
            existingPhotoPath = null,
            isEditing = false,
            weightUnit = state.weightUnit,
            onDismiss = { showAddWeightDialog = false },
            onSave = { weightKg, day, note, photoBytes, _ ->
                onLogWeight(weightKg, note, day, photoBytes)
                showAddWeightDialog = false
            }
        )
    }

    showWeightEditorFor?.let { editing ->
        WeightEntryEditorDialog(
            initialEpochDay = editing.dateEpochDay,
            initialWeightKg = editing.weightKg,
            initialNote = editing.note,
            existingPhotoPath = editing.photoPath,
            isEditing = true,
            weightUnit = state.weightUnit,
            onDismiss = { showWeightEditorFor = null },
            onSave = { weightKg, day, note, newPhotoBytes, clearPhoto ->
                onUpdateWeight(editing, weightKg, day, note, newPhotoBytes, clearPhoto)
                showWeightEditorFor = null
            }
        )
    }

    viewingPhotoEntry?.let { entry ->
        val photoFile = entry.photoPath?.let(::File)?.takeIf { it.exists() }
        val bmp = remember(photoFile?.absolutePath, photoFile?.lastModified()) {
            photoFile?.let { BitmapFactory.decodeFile(it.absolutePath) }
        }
        ElectricDialog(
            onDismissRequest = { viewingPhotoEntry = null },
            title = {
                val d = LocalDate.ofEpochDay(entry.dateEpochDay).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                Text("${UnitConverters.formatWeight(entry.weightKg, state.weightUnit)} · $d")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Weight progress photo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 320.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Text("Photo file not found.")
                    }
                    if (entry.note.isNotBlank()) {
                        Text(entry.note, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = {
                        shareSingleWeightEntry(context, entry)
                    }) { Text("Share") }
                    TextButton(onClick = {
                        val target = entry
                        viewingPhotoEntry = null
                        showWeightEditorFor = target
                    }) { Text("Edit / Photo") }
                    ElectricButton(text = "Close", onClick = { viewingPhotoEntry = null })
                }
            }
        )
    }

    showStepsDialogForDay?.let { (epochDay, currentSteps) ->
        StepsEntryDialog(
            epochDay = epochDay,
            initialSteps = currentSteps,
            onDismiss = { showStepsDialogForDay = null },
            onSave = { day, steps ->
                onLogSteps(day, steps)
                showStepsDialogForDay = null
            }
        )
    }
}

@Composable
private fun StepsObservedBarChart(
    statuses: List<StepDayStatus>,
    modifier: Modifier = Modifier
) {
    val maxSteps = maxOf(statuses.mapNotNull { it.steps }.maxOrNull() ?: 0, 1000)
    val barColor = MaterialTheme.colorScheme.primary
    val gridColor = AstraTheme.colors.divider.copy(alpha = 0.45f)
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier = modifier) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxHeight().padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(fmtNum(maxSteps), style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text(fmtNum(maxSteps / 2), style = MaterialTheme.typography.labelSmall, color = labelColor)
                Text("0", style = MaterialTheme.typography.labelSmall, color = labelColor)
            }
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics {
                        val countRec = statuses.count { !it.isMissing }
                        contentDescription = "Steps chart with $countRec recorded days out of ${statuses.size}"
                    }
            ) {
                val w = size.width
                val h = size.height
                listOf(0f, h * 0.5f, h).forEach { y ->
                    drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
                }
                val slotW = w / maxOf(statuses.size, 1)
                statuses.forEachIndexed { idx, st ->
                    val s = st.steps
                    if (s != null) {
                        val barH = ((s.toFloat() / maxSteps.toFloat()).coerceIn(0f, 1f)) * h
                        val bw = (slotW * 0.48f).coerceIn(6f, 28f)
                        val x = idx * slotW + (slotW - bw) * 0.5f
                        if (barH > 0f) {
                            drawRect(barColor, Offset(x, h - barH), androidx.compose.ui.geometry.Size(bw, barH))
                        } else {
                            // Explicitly distinguish recorded 0 steps from missing (subtle baseline tick)
                            drawLine(
                                color = barColor,
                                start = Offset(x, h - 2f),
                                end = Offset(x + bw, h - 2f),
                                strokeWidth = 4f
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        val labels = if (statuses.size <= 7) {
            statuses.map {
                val d = LocalDate.ofEpochDay(it.epochDay).format(DateTimeFormatter.ofPattern("dd"))
                if (it.isMissing) "$d(—)" else d
            }
        } else {
            listOf(
                LocalDate.ofEpochDay(statuses.first().epochDay).format(DateTimeFormatter.ofPattern("dd/MM")),
                LocalDate.ofEpochDay(statuses[statuses.size / 2].epochDay).format(DateTimeFormatter.ofPattern("dd/MM")),
                LocalDate.ofEpochDay(statuses.last().epochDay).format(DateTimeFormatter.ofPattern("dd/MM"))
            )
        }
        Row(modifier = Modifier.fillMaxWidth().padding(start = 42.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            labels.forEach { lbl ->
                Text(lbl, style = MaterialTheme.typography.labelSmall, color = labelColor)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WeightEntryEditorDialog(
    initialEpochDay: Long,
    initialWeightKg: Double,
    initialNote: String,
    existingPhotoPath: String?,
    isEditing: Boolean,
    weightUnit: WeightUnit = WeightUnit.KG,
    onDismiss: () -> Unit,
    onSave: (weightKg: Double, epochDay: Long, note: String, newPhotoBytes: ByteArray?, clearPhoto: Boolean) -> Unit
) {
    val context = LocalContext.current
    var weightText by remember(initialWeightKg, weightUnit) {
        mutableStateOf(UnitConverters.formatWeightNumber(initialWeightKg, weightUnit))
    }
    var noteText by remember { mutableStateOf(initialNote) }
    var selectedDay by remember { mutableStateOf(initialEpochDay) }
    var showDatePicker by remember { mutableStateOf(false) }
    var pendingPhotoBytes by remember { mutableStateOf<ByteArray?>(null) }
    var clearExistingPhoto by remember { mutableStateOf(false) }
    var cameraErrorMessage by remember { mutableStateOf<String?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) {
            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            pendingPhotoBytes = baos.toByteArray()
            clearExistingPhoto = false
            cameraErrorMessage = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraErrorMessage = null
            runCatching { cameraLauncher.launch(null) }
                .onFailure { cameraErrorMessage = "No camera app available — use Gallery." }
        } else {
            cameraErrorMessage = "Camera permission denied — choose Gallery or grant camera access."
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    val baos = ByteArrayOutputStream()
                    bmp?.compress(Bitmap.CompressFormat.JPEG, 85, baos)
                    baos.toByteArray()
                }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                pendingPhotoBytes = bytes
                clearExistingPhoto = false
            }
        }
    }

    val previewBitmap = remember(pendingPhotoBytes, existingPhotoPath, clearExistingPhoto) {
        when {
            pendingPhotoBytes != null -> BitmapFactory.decodeByteArray(pendingPhotoBytes, 0, pendingPhotoBytes!!.size)
            !clearExistingPhoto && !existingPhotoPath.isNullOrBlank() -> {
                File(existingPhotoPath).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) }
            }
            else -> null
        }
    }

    val validWeight = weightText.toDoubleOrNull()
        ?.takeIf { it.isFinite() }
        ?.let { UnitConverters.toStorageKg(it, weightUnit) }
        ?.takeIf { it.isFinite() && it in 20.0..300.0 }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "Edit Weight Entry" else "Add Weight Entry") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Date: ${LocalDate.ofEpochDay(selectedDay)}")
                }
                ElectricTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (${weightUnit.label})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Attached weight photo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                if (!cameraErrorMessage.isNullOrBlank()) {
                    Text(
                        text = cameraErrorMessage!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                runCatching { cameraLauncher.launch(null) }
                                    .onFailure { cameraErrorMessage = "No camera app available — use Gallery." }
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Camera")
                    }
                    OutlinedButton(
                        onClick = {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Gallery")
                    }
                }
                if (previewBitmap != null) {
                    TextButton(
                        onClick = {
                            pendingPhotoBytes = null
                            clearExistingPhoto = true
                        }
                    ) {
                        Text("Remove Photo", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save",
                enabled = validWeight != null,
                onClick = {
                    if (validWeight != null) {
                        onSave(validWeight, selectedDay, noteText, pendingPhotoBytes, clearExistingPhoto)
                    }
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        ElectricDatePickerDialog(
            selectedDate = LocalDate.ofEpochDay(selectedDay),
            onSelectDate = { selectedDay = it.toEpochDay() },
            onDismiss = { showDatePicker = false },
            title = "Select Weight Date"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StepsEntryDialog(
    epochDay: Long,
    initialSteps: Int?,
    onDismiss: () -> Unit,
    onSave: (Long, Int) -> Unit
) {
    var selectedDay by remember { mutableStateOf(epochDay) }
    var stepsText by remember { mutableStateOf(initialSteps?.toString() ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedSteps = stepsText.toIntOrNull()?.takeIf { it in 0..200_000 }

    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manual Steps Entry") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Source: Manual daily step total (saved once per date).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Date: ${LocalDate.ofEpochDay(selectedDay)}")
                }
                ElectricTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it.filter(Char::isDigit) },
                    label = { Text("Steps (0 to mark explicit zero)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save Steps",
                enabled = parsedSteps != null,
                onClick = {
                    if (parsedSteps != null) onSave(selectedDay, parsedSteps)
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showDatePicker) {
        ElectricDatePickerDialog(
            selectedDate = LocalDate.ofEpochDay(selectedDay),
            onSelectDate = { selectedDay = it.toEpochDay() },
            onDismiss = { showDatePicker = false },
            title = "Select Steps Date"
        )
    }
}

@Composable
private fun GoalRoadmapCard(
    profile: UserProfileEntity,
    effectiveGoals: EffectiveNutritionGoals,
    weightLogs: List<WeightLogEntity>,
    weightUnit: WeightUnit = WeightUnit.KG,
    onApplyRoadmapTargets: (GoalRoadmapPlan) -> Unit
) {
    val roadmap = remember(profile, weightLogs) {
        GoalRoadmapCalculator.buildRoadmap(
            profile = profile,
            currentWeightKg = profile.currentWeightKg,
            recentWeightLogs = weightLogs
        )
    }
    var expanded by rememberSaveable(roadmap.steps.size) { mutableStateOf(roadmap.steps.size <= 1) }
    var showMetabolicDetails by rememberSaveable { mutableStateOf(false) }
    val needsRecalibration = abs(effectiveGoals.calorieTarget - roadmap.dailyCalories) >= 50
    val dateFmt = remember { DateTimeFormatter.ofPattern("MMM yyyy", Locale.US) }

    BentoHeroCard(cornerRadius = 18.dp, contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Header row: Bold "Goal Roadmap" + subtle track pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Goal Roadmap",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AstraTheme.colors.contrastHeroContent
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = AstraTheme.colors.accentPrimary.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = roadmap.track.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTheme.colors.accentSecondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 3-Column Clean Weight Strip + Progress Bar + Pace Caption
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Start",
                            style = MaterialTheme.typography.labelSmall,
                            color = AstraTheme.colors.contrastHeroMuted
                        )
                        Text(
                            text = UnitConverters.formatWeight(roadmap.startWeightKg, weightUnit),
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTheme.colors.contrastHeroContent
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Current",
                            style = MaterialTheme.typography.labelSmall,
                            color = AstraTheme.colors.contrastHeroMuted
                        )
                        Text(
                            text = UnitConverters.formatWeight(roadmap.currentWeightKg, weightUnit),
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            fontWeight = FontWeight.Bold,
                            color = AstraTheme.colors.accentSecondary
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Target",
                            style = MaterialTheme.typography.labelSmall,
                            color = AstraTheme.colors.contrastHeroMuted
                        )
                        Text(
                            text = UnitConverters.formatWeight(roadmap.targetWeightKg, weightUnit),
                            style = MaterialTheme.typography.titleSmall.tabular(),
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTheme.colors.contrastHeroContent
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(AstraTheme.colors.contrastHeroContent.copy(alpha = 0.14f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(roadmap.overallProgressFraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(AstraTheme.colors.accentPrimary)
                    )
                }

                val paceVal = UnitConverters.displayWeight(roadmap.weeklyPaceKg, weightUnit)
                val paceText = when {
                    roadmap.weeklyPaceKg > 0.0 -> "+${fmtOneDec(paceVal)} ${weightUnit.label}/wk"
                    roadmap.weeklyPaceKg < 0.0 -> "${fmtOneDec(paceVal)} ${weightUnit.label}/wk"
                    else -> "Maintenance pace"
                }
                Text(
                    text = "$paceText · Est. ${roadmap.projectedCompletionDate.format(dateFmt)}",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = AstraTheme.colors.contrastHeroMuted
                )
            }

            // 4 Crisp Daily Target Mini Stat Cells
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "${fmtNum(roadmap.dailyCalories)} kcal",
                    "${roadmap.proteinG}g P",
                    "${roadmap.carbsG}g C",
                    "${roadmap.fatG}g F"
                ).forEach { chipText ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AstraTheme.colors.contrastHeroContent.copy(alpha = 0.08f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = chipText,
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            fontWeight = FontWeight.SemiBold,
                            color = AstraTheme.colors.contrastHeroContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .padding(horizontal = 6.dp, vertical = 7.dp)
                                .fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Subtle Inline Recalibrate Action Pill (only when target differs by >= 50 kcal)
            if (needsRecalibration) {
                Surface(
                    onClick = { onApplyRoadmapTargets(roadmap) },
                    shape = RoundedCornerShape(999.dp),
                    color = AstraTheme.colors.accentPrimary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, AstraTheme.colors.accentPrimary.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Apply ${fmtNum(roadmap.dailyCalories)} kcal target",
                        style = MaterialTheme.typography.labelMedium.tabular(),
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTheme.colors.accentSecondary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            // Simplified Milestones Section (collapsed by default when > 1 step)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Milestones (${roadmap.steps.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = AstraTheme.colors.contrastHeroContent
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Collapse milestones" else "Expand milestones",
                        tint = AstraTheme.colors.contrastHeroMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (expanded) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        roadmap.steps.forEach { step ->
                            val stepBg = if (step.isCurrent) {
                                AstraTheme.colors.accentPrimary.copy(alpha = 0.16f)
                            } else {
                                AstraTheme.colors.contrastHeroContent.copy(alpha = 0.06f)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = stepBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (step.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Completed step",
                                            tint = AstraTheme.colors.success,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (step.isCurrent) AstraTheme.colors.accentPrimary
                                                    else AstraTheme.colors.contrastHeroContent.copy(alpha = 0.22f)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = step.stepNumber.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = step.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (step.isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                color = AstraTheme.colors.contrastHeroContent,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = step.weekRangeLabel,
                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                color = AstraTheme.colors.contrastHeroMuted
                                            )
                                        }
                                        val stepSubtitle = when {
                                            step.isDietBreak -> "Maintenance refeed · ${fmtNum(step.dailyCalories)} kcal"
                                            roadmap.track == RoadmapTrack.RECOMP || roadmap.track == RoadmapTrack.MAINTENANCE ->
                                                step.focusSummary
                                            else -> "${UnitConverters.formatWeightNumber(step.startWeightKg, weightUnit)} → ${UnitConverters.formatWeight(step.targetWeightKg, weightUnit)}"
                                        }
                                        Text(
                                            text = stepSubtitle,
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = AstraTheme.colors.contrastHeroMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Expandable Metabolic Details Footer (BMR / TDEE / Fiber / Water)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showMetabolicDetails = !showMetabolicDetails }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Metabolic Details",
                        style = MaterialTheme.typography.labelMedium,
                        color = AstraTheme.colors.contrastHeroMuted
                    )
                    Icon(
                        imageVector = if (showMetabolicDetails) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (showMetabolicDetails) "Hide metabolic details" else "Show metabolic details",
                        tint = AstraTheme.colors.contrastHeroMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
                if (showMetabolicDetails) {
                    Text(
                        text = "BMR ${fmtNum(roadmap.bmr)} kcal · TDEE ${fmtNum(roadmap.tdee)} kcal · Fiber ${roadmap.fiberG}g · Water ${fmtNum(roadmap.waterMl)} ml",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = AstraTheme.colors.contrastHeroMuted
                    )
                }
            }
        }
    }
}
