package com.astra.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FreeBreakfast
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.astra.app.data.ai.ParsedMealEntry
import com.astra.app.data.local.entity.AuthoredRecipeWithIngredients
import com.astra.app.data.local.entity.ExerciseEnergyEntity
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.local.entity.FoodLogEntity
import com.astra.app.data.local.entity.SavedMealEntity
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.model.AuthoredRecipeDraft
import com.astra.app.data.model.CaloriesChartMode
import com.astra.app.data.model.CustomFoodDraft
import com.astra.app.data.model.FoodPickerTab
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MeasurementsMetric
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.PlannerStatistics
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.ReportRangeOption
import com.astra.app.data.model.SavedMealDraft
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BarcodeScannerDialog
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.CopyPreviousMealDialog
import com.astra.app.ui.components.EditFoodLogDialog
import com.astra.app.ui.components.FoodVisualThumbnail
import com.astra.app.ui.components.FullFoodDiarySheet
import com.astra.app.ui.components.MealFoodPickerSheet
import com.astra.app.ui.components.NutritionDatePickerDialog
import com.astra.app.ui.components.NutritionProgressSection
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.components.QuickAddSheet
import com.astra.app.ui.components.QuickExerciseEnergyDialog
import com.astra.app.ui.components.QuickWaterLogDialog
import com.astra.app.ui.components.QuickWeightLogDialog
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.electric.ElectricToast
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

enum class NutritionSubSection(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    PROGRESS("Progress", Icons.Default.BarChart),
    MORE("More", Icons.Default.MoreHoriz)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NutritionScreen(
    state: AstraUiState,
    selectedSubSection: NutritionSubSection = NutritionSubSection.TODAY,
    onSelectSubSection: (NutritionSubSection) -> Unit = {},
    selectedProgressTab: ProgressSubTab = ProgressSubTab.OVERVIEW,
    onSelectProgressTab: (ProgressSubTab) -> Unit = {},
    onSelectEpochDay: (Long) -> Unit,
    onShiftDay: (Long) -> Unit,
    onLogFoodItem: (FoodItemEntity, MealType, Double, Long) -> Unit,
    onUpdateFoodLogPortion: (FoodLogEntity, Double, MealType) -> Unit,
    onLogQuickFood: (String, MealType, Int, Double, Double, Double, Long) -> Unit,
    onDeleteFoodLog: (FoodLogEntity) -> Unit,
    onRestoreFoodLog: (FoodLogEntity) -> Unit,
    onCopyMeal: (Long, MealType, Long, MealType) -> Unit,
    onClearMeal: (Long, MealType) -> Unit,
    onSaveSavedMeal: (SavedMealDraft) -> Unit,
    onLogSavedMeal: (SavedMealWithItems, MealType, Long, Double) -> Unit,
    onDeleteSavedMeal: (SavedMealEntity) -> Unit,
    onSaveAuthoredRecipe: (AuthoredRecipeDraft, MealType?, Long) -> Unit,
    onDeleteAuthoredRecipe: (AuthoredRecipeWithIngredients) -> Unit,
    onSaveCustomFood: (CustomFoodDraft, MealType?, Long) -> Unit,
    onDeleteCustomFood: (FoodItemEntity) -> Unit,
    onSearchOnlineFoods: (String) -> Unit,
    onClearOnlineSearch: () -> Unit,
    onLookupBarcode: (String, Long, MealType) -> Unit,
    onClearScannedFood: () -> Unit,
    onParseNaturalLanguageMeal: (String, Long, MealType?, String) -> Unit,
    onConfirmParsedMeal: (MealType, List<ParsedMealEntry>) -> Unit,
    onDismissParsedMeal: () -> Unit,
    onAnalyzeFoodPhoto: (ByteArray, String, Long, MealType) -> Unit,
    onConfirmPhotoEstimate: (String, MealType, Int, Double, Double, Double) -> Unit,
    onDismissPhotoEstimate: () -> Unit,
    onLogWater: (Int, String, Long) -> Unit,
    onLogWeight: (Double, String, Long) -> Unit,
    onLogExerciseEnergy: (String, Int, Int, Long) -> Unit,
    onDeleteExerciseEnergy: (ExerciseEnergyEntity) -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onOpenWeeklyReport: () -> Unit,
    onOpenBodyMetrics: (MeasurementsMetric) -> Unit,
    onShiftProgressPeriod: (Int) -> Unit,
    onSelectProgressRangeOption: (ReportRangeOption) -> Unit,
    onSetCaloriesChartMode: (CaloriesChartMode) -> Unit,
    onSaveNutritionGoalForDay: (Long, Int, Int, Int, Int, Double?, Double?, Int?, Double?, Double?) -> Unit,
    onExportProgressCsv: () -> String,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets ?: return
    val context = LocalContext.current
    val subSection = selectedSubSection

    var macroPercentMode by rememberSaveable { mutableStateOf(false) }

    var pickerLaunchSpec by remember { mutableStateOf<Triple<Long, MealType, FoodPickerTab>?>(null) }
    var showQuickAddSheet by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showFullDiarySheet by remember { mutableStateOf(false) }
    var editingLog by remember { mutableStateOf<FoodLogEntity?>(null) }
    var copyMealTarget by remember { mutableStateOf<MealType?>(null) }
    var mealOverflowOpen by remember { mutableStateOf<MealType?>(null) }
    var showFeatureIndexDialog by remember { mutableStateOf(false) }
    var lastDeletedLog by remember { mutableStateOf<FoodLogEntity?>(null) }

    var pendingBarcodeDest by remember { mutableStateOf<Pair<Long, MealType>?>(null) }
    var pendingVoiceDest by remember { mutableStateOf<Pair<Long, MealType>?>(null) }
    var pendingPhotoDest by remember { mutableStateOf<Pair<Long, MealType>?>(null) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var cameraDeniedBanner by remember { mutableStateOf(false) }
    var showWaterDialogForDay by remember { mutableStateOf<Long?>(null) }
    var showWeightDialogForDay by remember { mutableStateOf<Long?>(null) }
    var showExerciseDialogForDay by remember { mutableStateOf<Long?>(null) }
    var manualBarcodeFallbackItem by remember { mutableStateOf<Pair<String, Pair<Long, MealType>>?>(null) }
    var electricToastMsg by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(electricToastMsg) {
        if (electricToastMsg != null) {
            kotlinx.coroutines.delay(2_000L)
            electricToastMsg = null
        }
    }

    val selectedDate = remember(state.selectedEpochDay) { LocalDate.ofEpochDay(state.selectedEpochDay) }
    val todayDate = remember { LocalDate.now() }
    val selectedDateLabel = remember(selectedDate, todayDate) {
        when (selectedDate) {
            todayDate -> "Today"
            todayDate.minusDays(1) -> "Yesterday"
            else -> selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
        }
    }

    val goalKcal = state.effectiveDayCalorieGoal
    val dailyTotals = remember(state.foodLogs, state.exerciseEnergyForDay, goalKcal) {
        NutritionCalculations.computeDailyTotals(
            foodLogs = state.foodLogs,
            exerciseLogs = state.exerciseEnergyForDay,
            goalKcal = goalKcal
        )
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            cameraDeniedBanner = true
        }
    }

    val mealCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        val dest = pendingPhotoDest ?: (state.selectedEpochDay to MealType.LUNCH)
        if (bitmap != null) {
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos)
            onAnalyzeFoodPhoto(baos.toByteArray(), "", dest.first, dest.second)
        }
    }

    val mealGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val dest = pendingPhotoDest ?: (state.selectedEpochDay to MealType.LUNCH)
        if (uri != null) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    val baos = ByteArrayOutputStream()
                    bmp?.compress(Bitmap.CompressFormat.JPEG, 80, baos)
                    baos.toByteArray()
                }
            }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                onAnalyzeFoodPhoto(bytes, "", dest.first, dest.second)
            }
        }
    }

    fun defaultMealNow(): MealType = when (LocalTime.now().hour) {
        in 4..10 -> MealType.BREAKFAST
        in 11..15 -> MealType.LUNCH
        in 16..18 -> MealType.SNACK
        else -> MealType.DINNER
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, AstraTheme.colors.divider)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ElectricSegmentedControl(
                        options = NutritionSubSection.entries,
                        selectedOption = subSection,
                        optionLabel = { it.label },
                        onSelect = onSelectSubSection,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
                }
            }

            when (subSection) {
                NutritionSubSection.TODAY -> {
                    val sunday = remember(selectedDate) { PlannerStatistics.sundayOfWeek(selectedDate) }
                    val logsByDay = remember(state.allFoodLogs) {
                        state.allFoodLogs.groupBy { it.dateEpochDay }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { showDatePicker = true }
                                        .padding(vertical = 4.dp, horizontal = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedDateLabel,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Choose diary date"
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        onClick = { showFeatureIndexDialog = true },
                                        shape = RoundedCornerShape(99.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "ASTRA Tools",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = state.foodLoggingStreak.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Icon(
                                            imageVector = Icons.Default.LocalFireDepartment,
                                            contentDescription = "Logging streak",
                                            tint = AstraTheme.colors.carbs,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                for (offset in 0..6) {
                                    val dayDate = sunday.plusDays(offset.toLong())
                                    val epoch = dayDate.toEpochDay()
                                    val isSelected = epoch == state.selectedEpochDay
                                    val isToday = dayDate == todayDate
                                    val dayKcal = logsByDay[epoch].orEmpty().sumOf { it.calories }
                                    val frac = if (goalKcal > 0) (dayKcal.toFloat() / goalKcal.toFloat()).coerceIn(0f, 1f) else 0f

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectEpochDay(epoch) }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = dayLetters[offset],
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                        val ringColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                        val trackColor = AstraTheme.colors.divider
                                        Box(
                                            modifier = Modifier.size(34.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.size(32.dp)) {
                                                drawArc(
                                                    color = trackColor,
                                                    startAngle = 0f,
                                                    sweepAngle = 360f,
                                                    useCenter = false,
                                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                                )
                                                if (frac > 0f || isSelected) {
                                                    drawArc(
                                                        color = ringColor,
                                                        startAngle = -90f,
                                                        sweepAngle = max(if (isSelected) 360f else 0f, frac * 360f),
                                                        useCenter = false,
                                                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = dayDate.dayOfMonth.toString(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        lastDeletedLog?.let { deleted ->
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Removed \"${deleted.foodName}\"",
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(
                                            onClick = {
                                                onRestoreFoodLog(deleted)
                                                lastDeletedLog = null
                                            }
                                        ) {
                                            Text("Restore")
                                        }
                                        IconButton(onClick = { lastDeletedLog = null }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            val calFrac = if (dailyTotals.goalKcal > 0) {
                                (dailyTotals.intakeKcal.toFloat() / dailyTotals.goalKcal.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            BentoCard(contentPadding = 16.dp) {
                                Text(
                                    text = "Calories",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "${dailyTotals.intakeKcal} cal",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = " / ${dailyTotals.goalKcal}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = if (dailyTotals.remainingKcal >= 0) {
                                            "${dailyTotals.remainingKcal} left"
                                        } else {
                                            "${-dailyTotals.remainingKcal} over"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (dailyTotals.remainingKcal >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                }
                                if (dailyTotals.exerciseKcal > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Exercise burned: -${dailyTotals.exerciseKcal} kcal • Net: ${dailyTotals.netKcal} kcal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                ElectricMeterBar(
                                    label = "Calorie Target",
                                    valueText = "${dailyTotals.intakeKcal} / $goalKcal kcal",
                                    progress = calFrac
                                )
                                if (state.aiBusy || state.searchingOnlineFoods) {
                                    Spacer(Modifier.height(8.dp))
                                    ElectricSpinner(
                                        label = if (state.searchingOnlineFoods) "Searching foods / barcode..." else "Processing meal..."
                                    )
                                }
                            }
                        }

                        item {
                            BentoCard(contentPadding = 16.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        MacroMiniTrackColumn(
                                            label = "Carbs",
                                            actualG = dailyTotals.carbsG,
                                            targetG = state.effectiveDayGoals.carbsTargetG,
                                            energyPct = dailyTotals.macroEnergyCarbsPct,
                                            percentMode = macroPercentMode,
                                            color = AstraTheme.colors.carbs,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MacroMiniTrackColumn(
                                            label = "Fat",
                                            actualG = dailyTotals.fatG,
                                            targetG = state.effectiveDayGoals.fatTargetG,
                                            energyPct = dailyTotals.macroEnergyFatPct,
                                            percentMode = macroPercentMode,
                                            color = AstraTheme.colors.fat,
                                            modifier = Modifier.weight(1f)
                                        )
                                        MacroMiniTrackColumn(
                                            label = "Protein",
                                            actualG = dailyTotals.proteinG,
                                            targetG = state.effectiveDayGoals.proteinTargetG,
                                            energyPct = dailyTotals.macroEnergyProteinPct,
                                            percentMode = macroPercentMode,
                                            color = AstraTheme.colors.protein,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    IconButton(
                                        onClick = { macroPercentMode = !macroPercentMode },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = "Swap macro units grams and percent",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            BentoCard(contentPadding = 14.dp) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Hydration",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        Text(
                                            text = "${state.totalWaterMl} / ${targets.waterTargetMl} ml",
                                            style = MaterialTheme.typography.labelLarge.tabular(),
                                            color = AstraTheme.colors.electricIceBlue,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    ElectricStepper(
                                        valueLabel = "+250 ml",
                                        canDecrement = state.totalWaterMl >= 250,
                                        decrementDescription = "Remove 250 ml water",
                                        incrementDescription = "Add 250 ml water",
                                        modifier = Modifier.fillMaxWidth(),
                                        onDecrement = {
                                            onLogWater(-250, "Adjust -250 ml", state.selectedEpochDay)
                                            electricToastMsg = "Adjusted -250 ml water"
                                        },
                                        onIncrement = {
                                            onLogWater(250, "250 ml glass", state.selectedEpochDay)
                                            electricToastMsg = "Logged +250 ml water"
                                        }
                                    )
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Meals",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(onClick = { showFullDiarySheet = true }) {
                                    Text("View diary", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        if (state.foodLogs.isEmpty()) {
                            item {
                                BentoCard(contentPadding = 16.dp) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "No meals logged for $selectedDateLabel",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "Search our Indian & whole-food catalog, scan a barcode, or log your first meal.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        PrimaryActionButton(
                                            text = "Log First Meal",
                                            leadingIcon = Icons.Default.Add,
                                            onClick = {
                                                pickerLaunchSpec = Triple(
                                                    state.selectedEpochDay,
                                                    defaultMealNow(),
                                                    FoodPickerTab.ALL
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        items(MealType.entries) { mealType ->
                            val mealLogs = state.foodLogs.filter { it.mealType == mealType }
                            val mealCalories = mealLogs.sumOf { it.calories }
                            val mealIcon = when (mealType) {
                                MealType.BREAKFAST -> Icons.Default.FreeBreakfast
                                MealType.LUNCH -> Icons.Default.LunchDining
                                MealType.DINNER -> Icons.Default.DinnerDining
                                MealType.SNACK -> Icons.Default.Cookie
                            }

                            BentoCard(contentPadding = 14.dp) {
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
                                            imageVector = mealIcon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column {
                                            Text(
                                                text = mealType.label,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (mealLogs.isNotEmpty()) {
                                                Text(
                                                    text = "$mealCalories kcal • ${mealLogs.size} item${if (mealLogs.size > 1) "s" else ""}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box {
                                            IconButton(
                                                onClick = { mealOverflowOpen = mealType },
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.MoreHoriz,
                                                    contentDescription = "${mealType.label} options",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            DropdownMenu(
                                                expanded = mealOverflowOpen == mealType,
                                                onDismissRequest = { mealOverflowOpen = null }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Copy Previous Meal") },
                                                    onClick = {
                                                        mealOverflowOpen = null
                                                        copyMealTarget = mealType
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Quick Add Macros") },
                                                    onClick = {
                                                        mealOverflowOpen = null
                                                        pickerLaunchSpec = Triple(state.selectedEpochDay, mealType, FoodPickerTab.MY_FOODS)
                                                    }
                                                )
                                                if (mealLogs.isNotEmpty()) {
                                                    DropdownMenuItem(
                                                        text = { Text("Clear ${mealType.label}") },
                                                        onClick = {
                                                            mealOverflowOpen = null
                                                            onClearMeal(state.selectedEpochDay, mealType)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        ElectricButton(
                                            text = "Log",
                                            onClick = {
                                                pickerLaunchSpec = Triple(state.selectedEpochDay, mealType, FoodPickerTab.ALL)
                                            },
                                            primaryAccent = true
                                        )
                                    }
                                }

                                if (mealLogs.isNotEmpty()) {
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = AstraTheme.colors.divider)
                                    mealLogs.forEach { log ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { editingLog = log }
                                                .padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FoodVisualThumbnail(
                                                name = log.foodName,
                                                category = log.servingLabel,
                                                imageUrl = log.imageUrl,
                                                localPhotoPath = log.localPhotoPath,
                                                size = 34.dp
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = log.foodName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${log.servings}x ${log.servingLabel} • P ${log.proteinG}g · C ${log.carbsG}g · F ${log.fatG}g",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Text(
                                                text = "${log.calories}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            IconButton(
                                                onClick = {
                                                    lastDeletedLog = log
                                                    onDeleteFoodLog(log)
                                                },
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = "Delete ${log.foodName}",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                NutritionSubSection.PROGRESS -> {
                    NutritionProgressSection(
                        state = state,
                        activeTab = selectedProgressTab,
                        onSelectTab = onSelectProgressTab,
                        onShiftPeriod = onShiftProgressPeriod,
                        onSelectRangeOption = onSelectProgressRangeOption,
                        onSetCaloriesChartMode = onSetCaloriesChartMode,
                        onSaveGoalForDay = onSaveNutritionGoalForDay,
                        onExportCsv = onExportProgressCsv,
                        onOpenMeasurements = onOpenBodyMetrics,
                        onOpenWeeklyDigest = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                }

                NutritionSubSection.MORE -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Nutrition Tools",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.MenuBook,
                            title = "Food Diary ($selectedDateLabel)",
                            subtitle = "View, edit portions, copy or delete all entries",
                            onClick = { showFullDiarySheet = true }
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.Restaurant,
                            title = "My Meals (${state.savedMealsWithItems.size})",
                            subtitle = "Saved meal combos & copy previous meal",
                            onClick = { pickerLaunchSpec = Triple(state.selectedEpochDay, defaultMealNow(), FoodPickerTab.MY_MEALS) }
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.BookmarkAdd,
                            title = "My Recipes (${state.authoredRecipesWithIngredients.size})",
                            subtitle = "Ingredient-based recipes, yields & Discover Recipes",
                            onClick = { pickerLaunchSpec = Triple(state.selectedEpochDay, defaultMealNow(), FoodPickerTab.MY_RECIPES) }
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.Fastfood,
                            title = "My Foods & Quick Add",
                            subtitle = "Custom foods & direct macro quick-add",
                            onClick = { pickerLaunchSpec = Triple(state.selectedEpochDay, defaultMealNow(), FoodPickerTab.MY_FOODS) }
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.MonitorWeight,
                            title = "Measurements · Weight & Photos",
                            subtitle = "Trend chart, dated entries, photos & body targets",
                            onClick = { onOpenBodyMetrics(MeasurementsMetric.WEIGHT) }
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.DirectionsWalk,
                            title = "Measurements · Steps",
                            subtitle = "Sourced daily steps & manual step logging",
                            onClick = { onOpenBodyMetrics(MeasurementsMetric.STEPS) }
                        )
                        MoreShortcutCard(
                            icon = Icons.Default.BarChart,
                            title = "Weekly Nutrition Digest",
                            subtitle = "Selected week averages, goals & health report",
                            onClick = onOpenWeeklyReport
                        )
                    }
                }
            }
        }

        if (subSection == NutritionSubSection.TODAY) {
            FloatingActionButton(
                onClick = { showQuickAddSheet = true },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick add nutrition entry")
            }
        }

        ElectricToast(
            message = electricToastMsg.orEmpty(),
            visible = electricToastMsg != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        )
    }

    if (showQuickAddSheet) {
        val capturedDay = state.selectedEpochDay
        val capturedMeal = defaultMealNow()
        QuickAddSheet(
            selectedDateLabel = selectedDateLabel,
            onDismiss = { showQuickAddSheet = false },
            onLogFood = {
                showQuickAddSheet = false
                pickerLaunchSpec = Triple(capturedDay, capturedMeal, FoodPickerTab.ALL)
            },
            onBarcodeScan = {
                showQuickAddSheet = false
                pendingBarcodeDest = capturedDay to capturedMeal
            },
            onVoiceLog = {
                showQuickAddSheet = false
                pendingVoiceDest = capturedDay to capturedMeal
            },
            onMealScan = {
                showQuickAddSheet = false
                pendingPhotoDest = capturedDay to capturedMeal
                showPhotoSourceDialog = true
            },
            onLogWater = {
                showQuickAddSheet = false
                showWaterDialogForDay = capturedDay
            },
            onLogWeight = {
                showQuickAddSheet = false
                showWeightDialogForDay = capturedDay
            },
            onLogExercise = {
                showQuickAddSheet = false
                showExerciseDialogForDay = capturedDay
            }
        )
    }

    pickerLaunchSpec?.let { (epochDay, mealType, initialTab) ->
        MealFoodPickerSheet(
            targetEpochDay = epochDay,
            initialMealType = mealType,
            initialTab = initialTab,
            foodCatalog = state.foodCatalog,
            onlineFoodResults = state.onlineFoodResults,
            searchingOnlineFoods = state.searchingOnlineFoods,
            onlineSearchError = state.onlineSearchError,
            allFoodLogs = state.allFoodLogs,
            savedMeals = state.savedMealsWithItems,
            authoredRecipes = state.authoredRecipesWithIngredients,
            onSearchOnlineFoods = onSearchOnlineFoods,
            onClearOnlineSearch = onClearOnlineSearch,
            onLogFoodItem = { item, meal, servings, day ->
                onLogFoodItem(item, meal, servings, day)
            },
            onLogQuickMacroFood = onLogQuickFood,
            onCopyMeal = onCopyMeal,
            onSaveSavedMeal = onSaveSavedMeal,
            onLogSavedMeal = { savedMeal, meal, day, scale ->
                onLogSavedMeal(savedMeal, meal, day, scale)
                pickerLaunchSpec = null
            },
            onDeleteSavedMeal = onDeleteSavedMeal,
            onSaveAuthoredRecipe = onSaveAuthoredRecipe,
            onDeleteAuthoredRecipe = onDeleteAuthoredRecipe,
            onSaveCustomFood = onSaveCustomFood,
            onDeleteCustomFood = onDeleteCustomFood,
            onOpenVoiceLog = { day, meal -> pendingVoiceDest = day to meal },
            onOpenBarcodeScan = { day, meal -> pendingBarcodeDest = day to meal },
            onDismiss = { pickerLaunchSpec = null }
        )
    }

    if (showDatePicker) {
        NutritionDatePickerDialog(
            selectedEpochDay = state.selectedEpochDay,
            onSelectEpochDay = onSelectEpochDay,
            onDismiss = { showDatePicker = false }
        )
    }

    if (showFullDiarySheet) {
        FullFoodDiarySheet(
            selectedEpochDay = state.selectedEpochDay,
            foodLogsForDay = state.foodLogs,
            exerciseForDay = state.exerciseEnergyForDay,
            onShiftDay = onShiftDay,
            onOpenDatePicker = { showDatePicker = true },
            onOpenMealPicker = { meal ->
                showFullDiarySheet = false
                pickerLaunchSpec = Triple(state.selectedEpochDay, meal, FoodPickerTab.ALL)
            },
            onEditFoodLog = { editingLog = it },
            onDeleteFoodLog = { log ->
                lastDeletedLog = log
                onDeleteFoodLog(log)
            },
            onDeleteExerciseEnergy = onDeleteExerciseEnergy,
            onCopyMeal = { copyMealTarget = it },
            onDismiss = { showFullDiarySheet = false }
        )
    }

    editingLog?.let { log ->
        EditFoodLogDialog(
            log = log,
            onSave = { newServings, newMeal ->
                onUpdateFoodLogPortion(log, newServings, newMeal)
                editingLog = null
            },
            onDelete = {
                lastDeletedLog = log
                onDeleteFoodLog(log)
                editingLog = null
            },
            onDismiss = { editingLog = null }
        )
    }

    copyMealTarget?.let { targetMeal ->
        CopyPreviousMealDialog(
            targetEpochDay = state.selectedEpochDay,
            targetMealType = targetMeal,
            allFoodLogs = state.allFoodLogs,
            onConfirmCopy = { srcDay, srcMeal ->
                onCopyMeal(srcDay, srcMeal, state.selectedEpochDay, targetMeal)
                copyMealTarget = null
            },
            onDismiss = { copyMealTarget = null }
        )
    }

    pendingBarcodeDest?.let { dest ->
        BarcodeScannerDialog(
            onDismiss = { pendingBarcodeDest = null },
            onBarcodeDetected = { code ->
                pendingBarcodeDest = null
                onLookupBarcode(code, dest.first, dest.second)
            }
        )
    }

    state.scannedFoodItem?.let { scanned ->
        val destDay = state.scannedFoodTargetEpochDay ?: state.selectedEpochDay
        var meal by remember(scanned) { mutableStateOf(state.scannedFoodTargetMeal) }
        var servingsText by remember(scanned) { mutableStateOf("1.0") }
        val servings = (servingsText.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.05)

        AlertDialog(
            onDismissRequest = onClearScannedFood,
            title = { Text(scanned.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${LocalDate.ofEpochDay(destDay)} · ${scanned.servingLabel} (${scanned.calories} kcal)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealType.entries.forEach { m ->
                            ElectricChip(label = m.label, selected = meal == m, onClick = { meal = m })
                        }
                    }
                    OutlinedTextField(
                        value = servingsText,
                        onValueChange = { servingsText = it },
                        label = { Text("Servings") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Log (${(scanned.calories * servings).roundToInt()} kcal)",
                    onClick = {
                        onLogFoodItem(scanned, meal, servings, destDay)
                        onClearScannedFood()
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = onClearScannedFood) { Text("Cancel") }
            }
        )
    }

    state.scannedFoodLookupError?.let { errorMsg ->
        val missingCode = state.scannedNotFoundBarcode.orEmpty()
        val destDay = state.scannedFoodTargetEpochDay ?: state.selectedEpochDay
        val destMeal = state.scannedFoodTargetMeal
        AlertDialog(
            onDismissRequest = onClearScannedFood,
            title = { Text("Barcode Lookup") },
            text = {
                Text(
                    text = "$errorMsg\n\nYou can retry lookup, create a manual entry for $destMeal, or cancel without logging.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                ElectricButton(
                    text = "Manual Entry",
                    onClick = {
                        onClearScannedFood()
                        manualBarcodeFallbackItem = missingCode to (destDay to destMeal)
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                Row {
                    if (missingCode.isNotBlank()) {
                        TextButton(onClick = { onLookupBarcode(missingCode, destDay, destMeal) }) {
                            Text("Retry")
                        }
                    }
                    TextButton(onClick = onClearScannedFood) { Text("Cancel") }
                }
            }
        )
    }

    manualBarcodeFallbackItem?.let { (code, dest) ->
        var name by remember { mutableStateOf(if (code.isNotBlank()) "Packaged Item ($code)" else "") }
        var kcalText by remember { mutableStateOf("") }
        var pText by remember { mutableStateOf("0") }
        var cText by remember { mutableStateOf("0") }
        var fText by remember { mutableStateOf("0") }
        val kcal = kcalText.toIntOrNull() ?: 0
        AlertDialog(
            onDismissRequest = { manualBarcodeFallbackItem = null },
            title = { Text("Manual Entry (${dest.second.label})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = kcalText,
                        onValueChange = { kcalText = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pText, onValueChange = { pText = it }, label = { Text("P (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cText, onValueChange = { cText = it }, label = { Text("C (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = fText, onValueChange = { fText = it }, label = { Text("F (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Log",
                    onClick = {
                        onLogQuickFood(
                            name.trim(),
                            dest.second,
                            kcal,
                            pText.toDoubleOrNull() ?: 0.0,
                            cText.toDoubleOrNull() ?: 0.0,
                            fText.toDoubleOrNull() ?: 0.0,
                            dest.first
                        )
                        manualBarcodeFallbackItem = null
                    },
                    enabled = name.isNotBlank() && kcal > 0,
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = { manualBarcodeFallbackItem = null }) { Text("Cancel") }
            }
        )
    }

    pendingVoiceDest?.let { dest ->
        VoiceOrTextMealDialog(
            destinationMeal = dest.second,
            destinationDate = LocalDate.ofEpochDay(dest.first),
            onDismiss = { pendingVoiceDest = null },
            onParse = { text ->
                pendingVoiceDest = null
                onParseNaturalLanguageMeal(text, dest.first, dest.second, "VOICE")
            }
        )
    }

    state.pendingParsedMeal?.let { parsed ->
        val destDay = parsed.targetEpochDay ?: state.selectedEpochDay
        var selectedMeal by remember(parsed) { mutableStateOf(parsed.mealType) }
        val editableItems = remember(parsed) { mutableStateListOf<ParsedMealEntry>().apply { addAll(parsed.items) } }
        val hasValidItem = editableItems.any { it.name.isNotBlank() && it.calories > 0 }

        AlertDialog(
            onDismissRequest = onDismissParsedMeal,
            title = { Text("Confirm Meal (${parsed.sourceLabel})") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Destination: ${LocalDate.ofEpochDay(destDay)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealType.entries.forEach { m ->
                            ElectricChip(label = m.label, selected = selectedMeal == m, onClick = { selectedMeal = m })
                        }
                    }
                    if (editableItems.isEmpty()) {
                        Text(
                            text = "No recognizable food items parsed. Cancel and enter manually in My Foods -> Quick add.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    editableItems.forEachIndexed { idx, item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(
                                    value = item.name,
                                    onValueChange = { editableItems[idx] = item.copy(name = it) },
                                    label = { Text(if (item.isUnmatched) "Unmatched — enter food & kcal" else "Food Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = if (item.calories > 0) item.calories.toString() else "",
                                        onValueChange = { editableItems[idx] = item.copy(calories = it.filter(Char::isDigit).toIntOrNull() ?: 0) },
                                        label = { Text("kcal") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = item.proteinG.toString(),
                                        onValueChange = { editableItems[idx] = item.copy(proteinG = it.toDoubleOrNull() ?: 0.0) },
                                        label = { Text("P(g)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Log (${editableItems.filter { it.calories > 0 }.sumOf { it.calories }} kcal)",
                    onClick = { onConfirmParsedMeal(selectedMeal, editableItems.toList()) },
                    enabled = hasValidItem,
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = onDismissParsedMeal) { Text("Cancel") }
            }
        )
    }

    if (showPhotoSourceDialog) {
        val dest = pendingPhotoDest ?: (state.selectedEpochDay to defaultMealNow())
        val hasCamPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        AlertDialog(
            onDismissRequest = {
                showPhotoSourceDialog = false
                cameraDeniedBanner = false
            },
            title = { Text("Meal Scan · ${dest.second.label}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (state.hasGeminiKey) {
                            "Take a photo or choose an image to analyze nutrition with Gemini."
                        } else {
                            "No Gemini AI key configured — choose Camera/Gallery to attach a photo for manual entry, or enter meal details directly."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (cameraDeniedBanner) {
                        Text(
                            text = "Camera permission denied — choose Gallery or Manual Meal Entry below.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoSourceDialog = false
                            cameraDeniedBanner = false
                            onAnalyzeFoodPhoto(ByteArray(0), "", dest.first, dest.second)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Manual Meal Entry (${dest.second.label})")
                    }
                }
            },
            confirmButton = {
                ElectricButton(
                    text = if (hasCamPerm) "Camera" else "Grant Camera",
                    icon = Icons.Default.CameraAlt,
                    onClick = {
                        if (hasCamPerm) {
                            showPhotoSourceDialog = false
                            mealCameraLauncher.launch(null)
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    primaryAccent = true
                )
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        showPhotoSourceDialog = false
                        mealGalleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Gallery")
                    }
                    TextButton(onClick = {
                        showPhotoSourceDialog = false
                        cameraDeniedBanner = false
                    }) { Text("Cancel") }
                }
            }
        )
    }

    state.pendingPhotoEstimate?.let { est ->
        val destDay = est.targetEpochDay ?: state.selectedEpochDay
        var name by remember(est) { mutableStateOf(est.name) }
        var calText by remember(est) { mutableStateOf(if (est.calories > 0) est.calories.toString() else "") }
        var pText by remember(est) { mutableStateOf(if (est.proteinG > 0.0) est.proteinG.toString() else "0") }
        var cText by remember(est) { mutableStateOf(if (est.carbsG > 0.0) est.carbsG.toString() else "0") }
        var fText by remember(est) { mutableStateOf(if (est.fatG > 0.0) est.fatG.toString() else "0") }
        var meal by remember(est) { mutableStateOf(est.targetMealType) }
        val kcal = calText.toIntOrNull() ?: 0

        AlertDialog(
            onDismissRequest = onDismissPhotoEstimate,
            title = { Text(if (est.isManualFallback) "Enter Meal Manually" else "Confirm Meal Scan") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${LocalDate.ofEpochDay(destDay)} · ${est.confidenceNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (est.isManualFallback) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MealType.entries.forEach { m ->
                            ElectricChip(label = m.label, selected = meal == m, onClick = { meal = m })
                        }
                    }
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Food Name (required)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = calText,
                        onValueChange = { calText = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal, required)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pText, onValueChange = { pText = it }, label = { Text("P (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = cText, onValueChange = { cText = it }, label = { Text("C (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = fText, onValueChange = { fText = it }, label = { Text("F (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Log Meal",
                    onClick = {
                        onConfirmPhotoEstimate(
                            name.trim(),
                            meal,
                            kcal,
                            pText.toDoubleOrNull() ?: 0.0,
                            cText.toDoubleOrNull() ?: 0.0,
                            fText.toDoubleOrNull() ?: 0.0
                        )
                    },
                    enabled = name.isNotBlank() && kcal > 0,
                    primaryAccent = true
                )
            },
            dismissButton = {
                TextButton(onClick = onDismissPhotoEstimate) { Text("Cancel") }
            }
        )
    }

    showWaterDialogForDay?.let { targetDay ->
        QuickWaterLogDialog(
            dateLabel = LocalDate.ofEpochDay(targetDay).toString(),
            onLogWater = { ml, label ->
                onLogWater(ml, label, targetDay)
                showWaterDialogForDay = null
            },
            onDismiss = { showWaterDialogForDay = null }
        )
    }

    showWeightDialogForDay?.let { targetDay ->
        QuickWeightLogDialog(
            dateLabel = LocalDate.ofEpochDay(targetDay).toString(),
            initialWeightKg = profile.currentWeightKg,
            onLogWeight = { kg, note ->
                onLogWeight(kg, note, targetDay)
                showWeightDialogForDay = null
            },
            onDismiss = { showWeightDialogForDay = null }
        )
    }

    showExerciseDialogForDay?.let { targetDay ->
        QuickExerciseEnergyDialog(
            dateLabel = LocalDate.ofEpochDay(targetDay).toString(),
            onLogExercise = { title, kcal, mins ->
                onLogExerciseEnergy(title, kcal, mins, targetDay)
                showExerciseDialogForDay = null
            },
            onOpenWorkouts = onNavigateToWorkouts,
            onDismiss = { showExerciseDialogForDay = null }
        )
    }

    if (showFeatureIndexDialog) {
        AlertDialog(
            onDismissRequest = { showFeatureIndexDialog = false },
            title = { Text("ASTRA Nutrition Features") },
            text = {
                Text(
                    "All nutrition tools in ASTRA are local-first and unlocked:\n" +
                        "• Multi-day Diary & Streak tracking\n" +
                        "• Offline Indian & Whole-food catalog + USDA/Open Food Facts search\n" +
                        "• Saved Meals & Copy Previous Meal\n" +
                        "• Ingredient-based Authored Recipes & Discover Recipes\n" +
                        "• Personal Custom Foods & Quick Add\n" +
                        "• Barcode, Voice, Photo & Manual Entry"
                )
            },
            confirmButton = {
                TextButton(onClick = { showFeatureIndexDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun MacroMiniTrackColumn(
    label: String,
    actualG: Double,
    targetG: Int,
    energyPct: Double,
    percentMode: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val frac = if (targetG > 0) (actualG.toFloat() / targetG.toFloat()).coerceIn(0f, 1f) else 0f
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = if (percentMode) {
                "${energyPct.roundToInt()}% (${actualG.roundToInt()}g)"
            } else {
                "${actualG.roundToInt()} g / $targetG"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        LinearProgressIndicator(
            progress = { frac },
            color = color,
            trackColor = AstraTheme.colors.divider,
            drawStopIndicator = {},
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
        )
    }
}

@Composable
private fun MoreShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    BentoCard(onClick = onClick, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun VoiceOrTextMealDialog(
    destinationMeal: MealType,
    destinationDate: LocalDate,
    onDismiss: () -> Unit,
    onParse: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                input = spoken
                voiceNotice = null
            } else {
                voiceNotice = "No speech captured — type your meal below."
            }
        } else {
            voiceNotice = "Voice input canceled or denied — type your meal manually below."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Voice / Meal Log (${destinationMeal.label})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Target: $destinationDate • Speak or type (e.g. \"2 rotis and dal for lunch\").",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                voiceNotice?.let { notice ->
                    Text(
                        text = notice,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("What did you eat?") },
                    trailingIcon = {
                        IconButton(onClick = {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_PROMPT, "Say what you ate")
                            }
                            val launched = runCatching { voiceLauncher.launch(intent) }
                            if (launched.isFailure) {
                                voiceNotice = "Speech recognizer unavailable on device — type your meal below."
                            }
                        }) {
                            Icon(Icons.Default.Mic, contentDescription = "Voice input")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Parse Meal",
                onClick = { if (input.isNotBlank()) onParse(input) },
                enabled = input.isNotBlank(),
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
