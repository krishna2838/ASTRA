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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.astra.app.data.model.ActivityLevel
import com.astra.app.data.model.AuthoredRecipeDraft
import com.astra.app.data.model.CaloriesChartMode
import com.astra.app.data.model.CustomFoodDraft
import com.astra.app.data.model.FitnessGoal
import com.astra.app.data.model.FoodPickerTab
import com.astra.app.data.model.Gender
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.MeasurementsMetric
import com.astra.app.data.model.NutritionCalculations
import com.astra.app.data.model.PlannerStatistics
import com.astra.app.data.model.ProgressSubTab
import com.astra.app.data.model.ReportRangeOption
import com.astra.app.data.model.SavedMealDraft
import com.astra.app.data.model.SavedMealLineDraft
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AiCoachHeaderPill
import com.astra.app.ui.components.BarcodeScannerDialog
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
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
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.electric.ElectricSwipeRow
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToast
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

enum class NutritionSubSection(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    PROGRESS("Progress", Icons.Default.BarChart)
}

private enum class NutritionDrawerTool {
    NONE,
    BMR_CALCULATOR,
    HYDRATION
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    onUpdateWaterTarget: (Int) -> Unit = {},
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
    onOpenAiCoach: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets ?: return
    val context = LocalContext.current
    val subSection = selectedSubSection

    var macroPercentMode by rememberSaveable { mutableStateOf(false) }
    var showMenuDrawerSheet by remember { mutableStateOf(false) }
    var activeDrawerTool by rememberSaveable { mutableStateOf(NutritionDrawerTool.NONE) }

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
    var showEditWaterTargetDialog by remember { mutableStateOf(false) }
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
            ElectricTopBar(
                title = when (activeDrawerTool) {
                    NutritionDrawerTool.NONE -> "Nutrition"
                    NutritionDrawerTool.BMR_CALCULATOR -> "BMR & Macros"
                    NutritionDrawerTool.HYDRATION -> "Hydration"
                },
                subtitle = if (state.foodLoggingStreak > 0 && activeDrawerTool == NutritionDrawerTool.NONE) {
                    "${state.foodLoggingStreak}d logging streak"
                } else null,
                navigationIcon = {
                    ElectricIconButton(
                        icon = Icons.Rounded.Menu,
                        contentDescription = "Nutrition routes menu",
                        active = showMenuDrawerSheet || activeDrawerTool != NutritionDrawerTool.NONE,
                        onClick = { showMenuDrawerSheet = true }
                    )
                },
                actions = {
                    if (onOpenAiCoach != null) {
                        AiCoachHeaderPill(onClick = onOpenAiCoach)
                    }
                    ElectricIconButton(
                        icon = Icons.Default.BarChart,
                        contentDescription = "Weekly report",
                        onClick = onOpenWeeklyReport
                    )
                    ProfileAvatarButton(name = profile.name, onClick = onOpenProfile)
                },
                bottomContent = {
                    if (activeDrawerTool == NutritionDrawerTool.NONE) {
                        ElectricSegmentedControl(
                            options = NutritionSubSection.entries,
                            selectedOption = subSection,
                            optionLabel = { it.label },
                            onSelect = onSelectSubSection,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        ElectricStatusBadge(
                            label = "← Back to Daily Diary",
                            active = true,
                            onClick = { activeDrawerTool = NutritionDrawerTool.NONE }
                        )
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            when {
                activeDrawerTool == NutritionDrawerTool.BMR_CALCULATOR -> {
                    BmrTdeeCalculatorView(
                        state = state,
                        onApplyGoals = { kcal, cPct, fPct, pPct ->
                            onSaveNutritionGoalForDay(
                                state.selectedEpochDay,
                                kcal,
                                cPct,
                                fPct,
                                pPct,
                                null,
                                null,
                                null,
                                null,
                                null
                            )
                            electricToastMsg = "Applied ${kcal} kcal macro target"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                activeDrawerTool == NutritionDrawerTool.HYDRATION -> {
                    HydrationToolView(
                        state = state,
                        dateLabel = selectedDateLabel,
                        onLogWater = { ml, label ->
                            onLogWater(ml, label, state.selectedEpochDay)
                            electricToastMsg = if (ml > 0) "Logged +${ml} ml water" else "Adjusted ${ml} ml water"
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                subSection == NutritionSubSection.TODAY -> {
                    val sunday = remember(selectedDate) { PlannerStatistics.sundayOfWeek(selectedDate) }
                    val logsByDay = remember(state.allFoodLogs) {
                        state.allFoodLogs.groupBy { it.dateEpochDay }
                    }

                    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = listBottomPadding),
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
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 34.dp)
                                        ) {
                                            Text("Restore")
                                        }
                                        IconButton(
                                            onClick = { lastDeletedLog = null },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = "Dismiss", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            val calFrac = if (dailyTotals.goalKcal > 0) {
                                (dailyTotals.intakeKcal.toFloat() / dailyTotals.goalKcal.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            BentoHeroCard(cornerRadius = 16.dp, contentPadding = 16.dp) {
                                Text(
                                    text = "Calories",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AstraTheme.colors.contrastHeroContent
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
                                            style = MaterialTheme.typography.headlineSmall.tabular(),
                                            fontWeight = FontWeight.Bold,
                                            color = AstraTheme.colors.contrastHeroContent
                                        )
                                        Text(
                                            text = " / ${dailyTotals.goalKcal}",
                                            style = MaterialTheme.typography.bodyMedium.tabular(),
                                            color = AstraTheme.colors.contrastHeroMuted,
                                            modifier = Modifier.padding(bottom = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = if (dailyTotals.remainingKcal >= 0) {
                                            "${dailyTotals.remainingKcal} left"
                                        } else {
                                            "${-dailyTotals.remainingKcal} over"
                                        },
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (dailyTotals.remainingKcal >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                }
                                if (dailyTotals.exerciseKcal > 0) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Exercise burned: -${dailyTotals.exerciseKcal} kcal • Net: ${dailyTotals.netKcal} kcal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AstraTheme.colors.contrastHeroMuted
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
                            BentoHeroCard(cornerRadius = 16.dp, contentPadding = 16.dp) {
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
                            BentoCard(cornerRadius = 16.dp, contentPadding = 16.dp) {
                                val waterProgress = if (targets.waterTargetMl > 0) {
                                    (state.totalWaterMl.toFloat() / targets.waterTargetMl.toFloat()).coerceIn(0f, 1f)
                                } else 0f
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
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${state.totalWaterMl} / ${targets.waterTargetMl} ml",
                                                style = MaterialTheme.typography.labelLarge.tabular(),
                                                color = AstraTheme.colors.electricIceBlue,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            IconButton(
                                                onClick = { showEditWaterTargetDialog = true },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit daily water target",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                    }
                                    ElectricMeterBar(
                                        label = "",
                                        valueText = "${(waterProgress * 100f).roundToInt()}%",
                                        progress = waterProgress,
                                        barColor = AstraTheme.colors.water
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ElectricButton(
                                            text = "+250 ml",
                                            onClick = {
                                                onLogWater(250, "250 ml glass", state.selectedEpochDay)
                                                electricToastMsg = "Logged +250 ml water"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ElectricButton(
                                            text = "+500 ml",
                                            primaryAccent = true,
                                            onClick = {
                                                onLogWater(500, "500 ml bottle", state.selectedEpochDay)
                                                electricToastMsg = "Logged +500 ml water"
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ElectricChip(
                                            label = "-250",
                                            selected = false,
                                            enabled = state.totalWaterMl >= 250,
                                            onClick = {
                                                onLogWater(-250, "Adjust -250 ml", state.selectedEpochDay)
                                                electricToastMsg = "Adjusted -250 ml water"
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // One-Tap Meal Templates & Favorites
                        item {
                            var favoriteMultiplier by rememberSaveable { mutableStateOf(1.0) }
                            var favoriteTargetMeal by rememberSaveable { mutableStateOf(defaultMealNow()) }
                            val recentQuickFoods = remember(state.allFoodLogs) {
                                state.allFoodLogs
                                    .sortedByDescending { it.loggedAt }
                                    .distinctBy { it.foodName.lowercase() }
                                    .take(6)
                            }
                            BentoCard(cornerRadius = 16.dp, contentPadding = 16.dp) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Favorites / Quick Meals",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = favoriteTargetMeal.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(0.5, 1.0, 1.5, 2.0).forEach { mult ->
                                            val label = if (mult % 1.0 == 0.0) "${mult.roundToInt()}x" else "${mult}x"
                                            ElectricChip(
                                                label = label,
                                                selected = kotlin.math.abs(favoriteMultiplier - mult) < 0.01,
                                                onClick = { favoriteMultiplier = mult },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(MealType.entries) { meal ->
                                            ElectricChip(
                                                label = meal.label,
                                                selected = favoriteTargetMeal == meal,
                                                onClick = { favoriteTargetMeal = meal }
                                            )
                                        }
                                    }
                                    if (state.savedMealsWithItems.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(state.savedMealsWithItems, key = { "fav_meal_${it.meal.id}" }) { saved ->
                                                val totalKcal = saved.items.sumOf { (it.baseCalories * it.servings * favoriteMultiplier).roundToInt() }
                                                val totalProt = saved.items.sumOf { it.baseProteinG * it.servings * favoriteMultiplier }.roundToInt()
                                                BentoCard(
                                                    modifier = Modifier.width(176.dp),
                                                    cornerRadius = 14.dp,
                                                    contentPadding = 12.dp,
                                                    onClick = {
                                                        onLogSavedMeal(saved, favoriteTargetMeal, state.selectedEpochDay, favoriteMultiplier)
                                                        electricToastMsg = "Logged ${saved.meal.name} (${favoriteMultiplier}x)"
                                                    }
                                                ) {
                                                    Text(
                                                        text = saved.meal.name,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "$totalKcal kcal · ${totalProt}g P",
                                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "Tap to log ${favoriteMultiplier}x",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    } else if (recentQuickFoods.isNotEmpty()) {
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(recentQuickFoods, key = { "recent_${it.id}_${it.foodName}" }) { recent ->
                                                val scaledKcal = (recent.calories * favoriteMultiplier).roundToInt()
                                                val scaledProt = (recent.proteinG * favoriteMultiplier).roundToInt()
                                                BentoCard(
                                                    modifier = Modifier.width(168.dp),
                                                    cornerRadius = 14.dp,
                                                    contentPadding = 12.dp,
                                                    onClick = {
                                                        onLogQuickFood(
                                                            recent.foodName,
                                                            favoriteTargetMeal,
                                                            scaledKcal,
                                                            ((recent.proteinG * favoriteMultiplier) * 10.0).roundToInt() / 10.0,
                                                            ((recent.carbsG * favoriteMultiplier) * 10.0).roundToInt() / 10.0,
                                                            ((recent.fatG * favoriteMultiplier) * 10.0).roundToInt() / 10.0,
                                                            state.selectedEpochDay
                                                        )
                                                        electricToastMsg = "Logged ${recent.foodName} (${favoriteMultiplier}x)"
                                                    }
                                                ) {
                                                    Text(
                                                        text = recent.foodName,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "$scaledKcal kcal · ${scaledProt}g P",
                                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "Recent · ${favoriteMultiplier}x",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = "No favorite meal templates yet — log any meal below and save it as a 1-tap Favorite.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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
                                BentoHeroCard(cornerRadius = 16.dp, contentPadding = 16.dp) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "No meals logged for $selectedDateLabel",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AstraTheme.colors.contrastHeroContent
                                        )
                                        Text(
                                            text = "Search our Indian & whole-food catalog, scan a barcode, or log your first meal.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AstraTheme.colors.contrastHeroMuted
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
                            val mealProtein = mealLogs.sumOf { it.proteinG }.roundToInt()
                            val mealIcon = when (mealType) {
                                MealType.BREAKFAST -> Icons.Default.FreeBreakfast
                                MealType.LUNCH -> Icons.Default.LunchDining
                                MealType.DINNER -> Icons.Default.DinnerDining
                                MealType.SNACK -> Icons.Default.Cookie
                            }

                            BentoCard(cornerRadius = 16.dp, contentPadding = 16.dp) {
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
                                                    text = "$mealCalories kcal • ${mealProtein}g P • ${mealLogs.size} item${if (mealLogs.size > 1) "s" else ""}",
                                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box {
                                            IconButton(
                                                onClick = { mealOverflowOpen = mealType },
                                                modifier = Modifier.size(36.dp)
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
                                                if (mealLogs.isNotEmpty()) {
                                                    DropdownMenuItem(
                                                        text = { Text("Save as Favorite Template") },
                                                        onClick = {
                                                            mealOverflowOpen = null
                                                            onSaveSavedMeal(
                                                                SavedMealDraft(
                                                                    name = "${mealType.label} (${selectedDateLabel})",
                                                                    lines = mealLogs.map { item ->
                                                                        SavedMealLineDraft(
                                                                            foodItemId = item.foodItemId,
                                                                            foodName = item.foodName,
                                                                            servingLabel = item.servingLabel,
                                                                            servings = item.servings,
                                                                            baseCalories = (item.calories / item.servings.coerceAtLeast(0.1)).roundToInt(),
                                                                            baseProteinG = item.proteinG / item.servings.coerceAtLeast(0.1),
                                                                            baseCarbsG = item.carbsG / item.servings.coerceAtLeast(0.1),
                                                                            baseFatG = item.fatG / item.servings.coerceAtLeast(0.1)
                                                                        )
                                                                    }
                                                                )
                                                            )
                                                            electricToastMsg = "Saved ${mealType.label} as Favorite template"
                                                        }
                                                    )
                                                }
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
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        mealLogs.forEach { log ->
                                            ElectricSwipeRow(
                                                onSwipeComplete = {
                                                    lastDeletedLog = log
                                                    onDeleteFoodLog(log)
                                                },
                                                actionLabel = "Delete",
                                                actionIcon = Icons.Default.DeleteOutline,
                                                accentColor = MaterialTheme.colorScheme.error
                                            ) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.surface,
                                                    shape = RoundedCornerShape(10.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .defaultMinSize(minHeight = 48.dp)
                                                            .clickable { editingLog = log }
                                                            .padding(vertical = 6.dp, horizontal = 2.dp),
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
                                                                style = MaterialTheme.typography.labelSmall.tabular(),
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                        Text(
                                                            text = "${log.calories}",
                                                            style = MaterialTheme.typography.labelLarge.tabular(),
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        IconButton(
                                                            onClick = {
                                                                onSaveSavedMeal(
                                                                    SavedMealDraft(
                                                                        name = log.foodName,
                                                                        lines = listOf(
                                                                            SavedMealLineDraft(
                                                                                foodItemId = log.foodItemId,
                                                                                foodName = log.foodName,
                                                                                servingLabel = log.servingLabel,
                                                                                servings = log.servings,
                                                                                baseCalories = (log.calories / log.servings.coerceAtLeast(0.1)).roundToInt(),
                                                                                baseProteinG = log.proteinG / log.servings.coerceAtLeast(0.1),
                                                                                baseCarbsG = log.carbsG / log.servings.coerceAtLeast(0.1),
                                                                                baseFatG = log.fatG / log.servings.coerceAtLeast(0.1)
                                                                            )
                                                                        )
                                                                    )
                                                                )
                                                                electricToastMsg = "Saved ${log.foodName} to Favorites"
                                                            },
                                                            modifier = Modifier.size(34.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.BookmarkAdd,
                                                                contentDescription = "Save ${log.foodName} as Favorite",
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                lastDeletedLog = log
                                                                onDeleteFoodLog(log)
                                                            },
                                                            modifier = Modifier.size(34.dp)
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
                        }
                    }
                }

                subSection == NutritionSubSection.PROGRESS -> {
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
            }
        }

        if (activeDrawerTool == NutritionDrawerTool.NONE && subSection == NutritionSubSection.TODAY) {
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

    if (showMenuDrawerSheet) {
        ElectricBottomSheet(
            onDismissRequest = { showMenuDrawerSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Nutrition Modules",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                NutritionDrawerRow(
                    icon = Icons.Default.Home,
                    title = "Daily Diary & Macros",
                    subtitle = "Calories, macros & meals",
                    selected = activeDrawerTool == NutritionDrawerTool.NONE && subSection == NutritionSubSection.TODAY,
                    onClick = {
                        activeDrawerTool = NutritionDrawerTool.NONE
                        onSelectSubSection(NutritionSubSection.TODAY)
                        showMenuDrawerSheet = false
                    }
                )
                NutritionDrawerRow(
                    icon = Icons.Default.MonitorWeight,
                    title = "Body Measurements & Weight Trend",
                    subtitle = "Weight trend, photos & steps",
                    selected = false,
                    onClick = {
                        showMenuDrawerSheet = false
                        onOpenBodyMetrics(MeasurementsMetric.WEIGHT)
                    }
                )
                NutritionDrawerRow(
                    icon = Icons.Default.Calculate,
                    title = "BMR / TDEE & Macro Calculator",
                    subtitle = "Recalculate daily targets",
                    selected = activeDrawerTool == NutritionDrawerTool.BMR_CALCULATOR,
                    onClick = {
                        activeDrawerTool = NutritionDrawerTool.BMR_CALCULATOR
                        showMenuDrawerSheet = false
                    }
                )
                NutritionDrawerRow(
                    icon = Icons.Default.WaterDrop,
                    title = "Hydration & Water Log",
                    subtitle = "${state.totalWaterMl} / ${targets.waterTargetMl} ml today",
                    selected = activeDrawerTool == NutritionDrawerTool.HYDRATION,
                    onClick = {
                        activeDrawerTool = NutritionDrawerTool.HYDRATION
                        showMenuDrawerSheet = false
                    }
                )
                NutritionDrawerRow(
                    icon = Icons.Default.Restaurant,
                    title = "Saved Meals & Quick-Add Foods",
                    subtitle = "${state.savedMealsWithItems.size} saved meals & custom foods",
                    selected = false,
                    onClick = {
                        showMenuDrawerSheet = false
                        pickerLaunchSpec = Triple(state.selectedEpochDay, defaultMealNow(), FoodPickerTab.MY_MEALS)
                    }
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    ElectricChip(
                        label = "Custom Foods",
                        selected = false,
                        onClick = {
                            showMenuDrawerSheet = false
                            pickerLaunchSpec = Triple(state.selectedEpochDay, defaultMealNow(), FoodPickerTab.MY_FOODS)
                        }
                    )
                    ElectricChip(
                        label = "Recipes (${state.authoredRecipesWithIngredients.size})",
                        selected = false,
                        onClick = {
                            showMenuDrawerSheet = false
                            pickerLaunchSpec = Triple(state.selectedEpochDay, defaultMealNow(), FoodPickerTab.MY_RECIPES)
                        }
                    )
                    ElectricChip(
                        label = "Full Diary",
                        selected = false,
                        onClick = {
                            showMenuDrawerSheet = false
                            showFullDiarySheet = true
                        }
                    )
                    ElectricChip(
                        label = "Progress",
                        selected = activeDrawerTool == NutritionDrawerTool.NONE && subSection == NutritionSubSection.PROGRESS,
                        onClick = {
                            activeDrawerTool = NutritionDrawerTool.NONE
                            onSelectSubSection(NutritionSubSection.PROGRESS)
                            showMenuDrawerSheet = false
                        }
                    )
                }
            }
        }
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

        ElectricDialog(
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
                    ElectricTextField(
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
        ElectricDialog(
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
        ElectricDialog(
            onDismissRequest = { manualBarcodeFallbackItem = null },
            title = { Text("Manual Entry (${dest.second.label})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ElectricTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    ElectricTextField(
                        value = kcalText,
                        onValueChange = { kcalText = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ElectricTextField(value = pText, onValueChange = { pText = it }, label = { Text("P (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        ElectricTextField(value = cText, onValueChange = { cText = it }, label = { Text("C (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        ElectricTextField(value = fText, onValueChange = { fText = it }, label = { Text("F (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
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

        ElectricDialog(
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
                                ElectricTextField(
                                    value = item.name,
                                    onValueChange = { editableItems[idx] = item.copy(name = it) },
                                    label = { Text(if (item.isUnmatched) "Unmatched — enter food & kcal" else "Food Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ElectricTextField(
                                        value = if (item.calories > 0) item.calories.toString() else "",
                                        onValueChange = { editableItems[idx] = item.copy(calories = it.filter(Char::isDigit).toIntOrNull() ?: 0) },
                                        label = { Text("kcal") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ElectricTextField(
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
        ElectricDialog(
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

        ElectricDialog(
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
                    ElectricTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Food Name (required)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    ElectricTextField(
                        value = calText,
                        onValueChange = { calText = it.filter(Char::isDigit) },
                        label = { Text("Calories (kcal, required)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ElectricTextField(value = pText, onValueChange = { pText = it }, label = { Text("P (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        ElectricTextField(value = cText, onValueChange = { cText = it }, label = { Text("C (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        ElectricTextField(value = fText, onValueChange = { fText = it }, label = { Text("F (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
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
        ElectricDialog(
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

    if (showEditWaterTargetDialog) {
        var targetDraft by remember(targets.waterTargetMl) { mutableStateOf(targets.waterTargetMl.toString()) }
        ElectricDialog(
            onDismissRequest = { showEditWaterTargetDialog = false },
            title = { Text("Daily Water Target") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ElectricTextField(
                        value = targetDraft,
                        onValueChange = { targetDraft = it.filter(Char::isDigit) },
                        label = { Text("Target (ml)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(2000, 2500, 3000, 3500, 4000).forEach { preset ->
                            ElectricChip(
                                label = "${preset}ml",
                                selected = targetDraft.toIntOrNull() == preset,
                                onClick = { targetDraft = preset.toString() }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                ElectricButton(
                    text = "Save Target",
                    primaryAccent = true,
                    onClick = {
                        val parsed = targetDraft.toIntOrNull()
                        if (parsed != null && parsed >= 500) {
                            onUpdateWaterTarget(parsed)
                            showEditWaterTargetDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showEditWaterTargetDialog = false }) { Text("Cancel") }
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
            fontWeight = FontWeight.SemiBold,
            color = AstraTheme.colors.contrastHeroContent
        )
        Text(
            text = if (percentMode) {
                "${energyPct.roundToInt()}% (${actualG.roundToInt()}g)"
            } else {
                "${actualG.roundToInt()} g / $targetG"
            },
            style = MaterialTheme.typography.bodySmall,
            color = AstraTheme.colors.contrastHeroMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        ElectricMeterBar(
            label = "",
            valueText = "",
            progress = frac,
            barColor = color,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun NutritionDrawerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        } else {
            AstraTheme.colors.recessedTrack
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) AstraTheme.colors.electricBlue else AstraTheme.colors.recessedBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) AstraTheme.colors.electricBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BmrTdeeCalculatorView(
    state: AstraUiState,
    onApplyGoals: (kcal: Int, carbsPct: Int, fatPct: Int, proteinPct: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    var weightText by remember(profile.currentWeightKg) { mutableStateOf(profile.currentWeightKg.toString()) }
    var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var gender by remember(profile.gender) { mutableStateOf(profile.gender) }
    var activity by remember(profile.activityLevel) { mutableStateOf(profile.activityLevel) }
    var goal by remember(profile.goal) { mutableStateOf(profile.goal) }

    val w = (weightText.toDoubleOrNull() ?: profile.currentWeightKg).coerceIn(30.0, 250.0)
    val h = (heightText.toDoubleOrNull() ?: profile.heightCm).coerceIn(120.0, 230.0)
    val a = (ageText.toIntOrNull() ?: profile.age).coerceIn(14, 95)

    val computed = remember(w, h, a, gender, activity, goal) {
        HealthCalculations.computePersonalizedTargets(
            weightKg = w,
            heightCm = h,
            age = a,
            gender = gender,
            activityLevel = activity,
            goal = goal
        )
    }

    val pCal = computed.proteinTargetG * 4.0
    val fCal = computed.fatTargetG * 9.0
    val totalMacroCal = (pCal + fCal + computed.carbsTargetG * 4.0).coerceAtLeast(1.0)
    val proteinPct = ((pCal / totalMacroCal) * 100.0).roundToInt().coerceIn(10, 60)
    val fatPct = ((fCal / totalMacroCal) * 100.0).roundToInt().coerceIn(10, 50)
    val carbsPct = (100 - proteinPct - fatPct).coerceIn(10, 75)

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BentoCard(contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "BMR / TDEE & Macro Calculator",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ElectricTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        ElectricTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        ElectricTextField(
                            value = ageText,
                            onValueChange = { ageText = it.filter(Char::isDigit) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Text("Gender", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { g ->
                            ElectricChip(label = g.label, selected = gender == g, onClick = { gender = g })
                        }
                    }
                    Text("Activity Level", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActivityLevel.entries.forEach { lvl ->
                            ElectricChip(label = lvl.label, selected = activity == lvl, onClick = { activity = lvl })
                        }
                    }
                    Text("Fitness Goal", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FitnessGoal.entries.forEach { g ->
                            ElectricChip(label = g.label, selected = goal == g, onClick = { goal = g })
                        }
                    }
                }
            }
        }

        item {
            BentoCard(contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Recommended Daily Target", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                text = "${computed.calorieTarget} kcal",
                                style = MaterialTheme.typography.headlineMedium.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = AstraTheme.colors.electricBlue
                            )
                        }
                        ElectricStatusBadge(label = "BMR ${computed.bmr} · TDEE ${computed.tdee}", active = true)
                    }
                    ElectricMeterBar(
                        label = "Protein (${proteinPct}%)",
                        valueText = "${computed.proteinTargetG}g",
                        progress = proteinPct / 100f,
                        barColor = AstraTheme.colors.protein
                    )
                    ElectricMeterBar(
                        label = "Carbs (${carbsPct}%)",
                        valueText = "${computed.carbsTargetG}g",
                        progress = carbsPct / 100f,
                        barColor = AstraTheme.colors.carbs
                    )
                    ElectricMeterBar(
                        label = "Fat (${fatPct}%)",
                        valueText = "${computed.fatTargetG}g",
                        progress = fatPct / 100f,
                        barColor = AstraTheme.colors.fat
                    )
                    Text(
                        text = "BMI ${computed.bmi} (${computed.bmiCategory}) • Healthy Weight ${computed.idealWeightMinKg}–${computed.idealWeightMaxKg} kg • Hydration ${computed.waterTargetMl} ml",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ElectricButton(
                        text = "Apply Target (${computed.calorieTarget} kcal)",
                        onClick = { onApplyGoals(computed.calorieTarget, carbsPct, fatPct, proteinPct) },
                        modifier = Modifier.fillMaxWidth(),
                        primaryAccent = true,
                        animatedGlow = true
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HydrationToolView(
    state: AstraUiState,
    dateLabel: String,
    onLogWater: (Int, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val targetMl = (state.targets?.waterTargetMl ?: 2500).coerceAtLeast(500)
    val frac = (state.totalWaterMl.toFloat() / targetMl.toFloat()).coerceIn(0f, 1f)

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            BentoCard(contentPadding = 16.dp) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hydration · $dateLabel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${state.totalWaterMl} / $targetMl ml logged",
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                color = AstraTheme.colors.electricIceBlue
                            )
                        }
                        ElectricArcGauge(
                            progress = frac,
                            centerText = "${(frac * 100f).roundToInt()}%",
                            subtitle = "Water",
                            gaugeSize = 86.dp
                        )
                    }
                    ElectricStepper(
                        valueLabel = "+250 ml",
                        canDecrement = state.totalWaterMl >= 250,
                        decrementDescription = "Remove 250 ml water",
                        incrementDescription = "Add 250 ml water",
                        onDecrement = { onLogWater(-250, "Adjust -250 ml") },
                        onIncrement = { onLogWater(250, "Quick +250 ml") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100, 250, 500, 750).forEach { ml ->
                            ElectricChip(
                                label = "+${ml} ml",
                                selected = false,
                                onClick = { onLogWater(ml, "Quick +${ml} ml") }
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("Today's Water Entries (${state.waterLogs.size})", style = MaterialTheme.typography.titleMedium)
        }
        if (state.waterLogs.isEmpty()) {
            item {
                BentoCard(contentPadding = 16.dp, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No water logged for $dateLabel yet. Tap +250 ml above to log your first glass.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(state.waterLogs, key = { it.id }) { entry ->
                BentoCard(contentPadding = 14.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(entry.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text(
                            text = if (entry.amountMl >= 0) "+${entry.amountMl} ml" else "${entry.amountMl} ml",
                            style = MaterialTheme.typography.labelLarge.tabular(),
                            color = AstraTheme.colors.electricBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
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

    ElectricDialog(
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
                ElectricTextField(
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
