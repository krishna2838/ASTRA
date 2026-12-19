package com.astra.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.model.DailyAdherenceDay
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.wellness.HealthConnectSyncState
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraAiLogoButton
import com.astra.app.ui.components.AstraBrandDefaults
import com.astra.app.ui.components.AstraWordmark
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckButton
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricCountdownFlip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricStatCard
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.electric.ElectricSwipeRow
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.electricPress
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: AstraUiState,
    onShiftDay: (Long) -> Unit,
    onSelectToday: () -> Unit,
    onQuickAddWater: (Int, String) -> Unit,
    onDeleteWaterLog: (WaterLogEntity) -> Unit,
    onQuickLogMood: (Int) -> Unit = {},
    onToggleHabit: (Long) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onCreateRoutine: () -> Unit = onNavigateToWorkouts,
    onOpenWorkoutMusic: () -> Unit,
    onNavigateToWellness: () -> Unit,
    onNavigateToPlan: () -> Unit,
    onNavigateToAiCoach: () -> Unit,
    onAskAstraWithContext: (String) -> Unit = { onNavigateToAiCoach() },
    onLogSavedMeal: (SavedMealWithItems, MealType, Double) -> Unit = { _, _, _ -> },
    onQuickLogFood: (String, MealType, Int, Double, Double, Double) -> Unit = { _, _, _, _, _, _ -> },
    onQuickAddTask: (String, TaskPriority, Long?) -> Unit = { _, _, _ -> },
    healthConnectState: HealthConnectSyncState = HealthConnectSyncState(),
    onConnectHealthConnect: () -> Unit = {},
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets ?: return
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    var showWaterSheetDialog by remember { mutableStateOf(false) }
    var showCustomWaterDialog by remember { mutableStateOf(false) }

    val selectedDate = LocalDate.ofEpochDay(state.selectedEpochDay)
    val isToday = state.selectedEpochDay == LocalDate.now().toEpochDay()
    val dateFmt = remember { DateTimeFormatter.ofPattern("EEE, d MMM") }
    val loggedDaysCount = remember(
        state.allFoodLogs,
        state.workoutSessions,
        state.sleepLogs,
        state.moodLogs,
        state.waterLogs
    ) {
        buildSet {
            state.allFoodLogs.forEach { add(it.dateEpochDay) }
            state.workoutSessions.filter { it.completedAt != null }.forEach { add(it.dateEpochDay) }
            state.sleepLogs.forEach { add(it.dateEpochDay) }
            state.moodLogs.forEach { add(it.dateEpochDay) }
            state.waterLogs.forEach { add(it.dateEpochDay) }
        }.size
    }
    val dayStatusLabel = if (loggedDaysCount > 0) {
        "$loggedDaysCount logged day${if (loggedDaysCount == 1) "" else "s"}"
    } else {
        "Blank slate"
    }

    val numberFmt = remember { NumberFormat.getIntegerInstance() }
    val effectiveGoals = state.effectiveDayGoals
    val remainingCals = (effectiveGoals.calorieTarget - state.totalCalories).coerceAtLeast(0)
    val calPercent = if (effectiveGoals.calorieTarget > 0) {
        ((remainingCals.toFloat() / effectiveGoals.calorieTarget.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else 0
    val calProgress = if (effectiveGoals.calorieTarget > 0) {
        (remainingCals.toFloat() / effectiveGoals.calorieTarget.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val remProtein = (effectiveGoals.proteinTargetG - state.totalProteinG.roundToInt()).coerceAtLeast(0)
    val remCarbs = (effectiveGoals.carbsTargetG - state.totalCarbsG.roundToInt()).coerceAtLeast(0)
    val remFat = (effectiveGoals.fatTargetG - state.totalFatG.roundToInt()).coerceAtLeast(0)

    val maxStreak = remember(state.habitStats) {
        state.habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0
    }

    val topTasks = remember(state.tasks) {
        state.tasks.filter { !it.isCompleted }
            .sortedWith(compareBy<TaskEntity> { it.priority.sortOrder }.thenBy { it.dueEpochDay ?: Long.MAX_VALUE })
            .take(3)
    }

    val plannedWorkout = remember(state.workoutPlans, state.activeSession) {
        state.workoutPlans.firstOrNull()
    }

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Brand Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AstraWordmark(
                    modifier = Modifier.height(22.dp),
                    tint = AstraBrandDefaults.wordmarkTint(),
                    contentScale = ContentScale.Fit,
                    contentDescription = "ASTRA"
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AstraAiLogoButton(onClick = onNavigateToAiCoach)
                    ProfileAvatarButton(
                        name = profile.name,
                        onClick = onOpenProfile
                    )
                }
            }
        }

        // Date Switcher tightly grouped above Daily Readiness & Macro Summary Hero Card
        item {
            val waterL = String.format("%.1f", state.totalWaterMl / 1000.0)
            val targetL = String.format("%.1f", targets.waterTargetMl / 1000.0)
            val waterProgress = if (targets.waterTargetMl > 0) {
                (state.totalWaterMl.toFloat() / targets.waterTargetMl.toFloat()).coerceIn(0f, 1f)
            } else 0f
            val pendingDueCount = remember(state.tasks, selectedDate) {
                val dayEpoch = selectedDate.toEpochDay()
                state.tasks.count { !it.isCompleted && (it.dueEpochDay == null || it.dueEpochDay <= dayEpoch) }
            }
            val readinessLabel = when {
                !state.readiness.hasAnyRealData -> "Ready"
                else -> state.readiness.tier.label
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = selectedDate.format(dateFmt),
                        style = MaterialTheme.typography.bodyMedium.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(onClick = onOpenProfile)
                    )
                    IconButton(
                        onClick = { onShiftDay(-1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ChevronLeft,
                            contentDescription = "Previous day",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = { onShiftDay(1) },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Next day",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!isToday) {
                        TextButton(
                            onClick = onSelectToday,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text("Today", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))

                BentoHeroCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    contentPadding = 16.dp,
                    onClick = onNavigateToNutrition
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Recovered ${if (state.readiness.hasAnyRealData) "${state.readiness.score}%" else "—"} · $readinessLabel",
                                        style = MaterialTheme.typography.labelLarge.tabular(),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Calories left today",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AstraTheme.colors.contrastHeroMuted
                                )
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = numberFmt.format(remainingCals),
                                        style = MaterialTheme.typography.displaySmall.tabular(),
                                        color = AstraTheme.colors.contrastHeroContent
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "/ ${numberFmt.format(effectiveGoals.calorieTarget)} kcal",
                                        style = MaterialTheme.typography.bodyMedium.tabular(),
                                        color = AstraTheme.colors.contrastHeroMuted,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PillChip(text = "P ${remProtein}g left")
                                    PillChip(text = "C ${remCarbs}g")
                                    PillChip(text = "F ${remFat}g")
                                }
                                if (state.foodLogs.isEmpty()) {
                                    Text(
                                        text = "Log your first meal to start macro tracking",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            ElectricArcGauge(
                                progress = calProgress,
                                centerText = "$calPercent%",
                                arcColor = MaterialTheme.colorScheme.primary,
                                gaugeSize = 84.dp,
                                strokeWidth = 9.dp
                            )
                        }

                        ElectricMeterBar(
                            label = "Water",
                            valueText = "${waterL}L / ${targetL}L",
                            progress = waterProgress,
                            barColor = AstraTheme.colors.water
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val workoutPill = when {
                                state.activeSession != null -> "Active: ${state.activeSession.title}"
                                plannedWorkout != null -> "Planned: ${plannedWorkout.name.substringBefore(" (")}"
                                else -> "No routine scheduled"
                            }
                            PillChip(
                                text = workoutPill,
                                leadingIcon = Icons.Default.FitnessCenter,
                                onClick = onNavigateToWorkouts,
                                modifier = Modifier.weight(1f)
                            )
                            PillChip(
                                text = "$pendingDueCount tasks due",
                                leadingIcon = Icons.Default.TaskAlt,
                                onClick = onNavigateToPlan
                            )
                        }
                    }
                }
            }
        }

        // 2x2 Bento Grid Row 1: Water + Workout
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Water BentoCard
                val waterL = String.format("%.1f", state.totalWaterMl / 1000.0)
                val targetL = String.format("%.1f", targets.waterTargetMl / 1000.0)
                val waterProgress = if (targets.waterTargetMl > 0) {
                    (state.totalWaterMl.toFloat() / targets.waterTargetMl.toFloat()).coerceIn(0f, 1f)
                } else 0f

                BentoCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp,
                    onClick = { showWaterSheetDialog = true }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(
                                Icons.Default.WaterDrop,
                                contentDescription = "Water",
                                tint = AstraTheme.colors.water,
                                modifier = Modifier.size(20.dp)
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${waterL}L",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "/ ${targetL}L",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ElectricMeterBar(
                                label = "Daily Water",
                                valueText = "${(waterProgress * 100f).roundToInt()}%",
                                progress = waterProgress,
                                barColor = AstraTheme.colors.water
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WaterQuickTile(
                                label = "+100",
                                onClick = { onQuickAddWater(100, "Sip") },
                                modifier = Modifier.weight(1f)
                            )
                            WaterQuickTile(
                                label = "+250",
                                onClick = { onQuickAddWater(250, "Glass") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Workout BentoCard
                val completedWorkoutsCount = remember(state.workoutSessions) {
                    state.workoutSessions.count { it.completedAt != null }
                }
                val workoutTitle = state.activeSession?.title
                    ?: plannedWorkout?.name?.substringBefore(" (")
                    ?: if (completedWorkoutsCount > 0) "No routines yet" else "No workouts logged yet"
                val workoutSub = when {
                    state.activeSession != null -> "${state.activeSessionSets.size} sets logged"
                    plannedWorkout != null -> plannedWorkout.subtitle.substringBefore(" •")
                    completedWorkoutsCount > 0 -> "$completedWorkoutsCount workout${if (completedWorkoutsCount == 1) "" else "s"} logged"
                    else -> "Create your first routine"
                }

                BentoCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp,
                    onClick = if (state.activeSession != null || plannedWorkout != null) onNavigateToWorkouts else onCreateRoutine
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.FitnessCenter,
                                    contentDescription = "Workout",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                PillChip(
                                    text = "Music",
                                    leadingIcon = Icons.Default.MusicNote,
                                    onClick = onOpenWorkoutMusic
                                )
                            }
                            Text(
                                text = workoutTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = workoutSub,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        PrimaryActionButton(
                            text = when {
                                state.activeSession != null -> "Resume"
                                plannedWorkout != null -> "Start"
                                else -> "Create Routine"
                            },
                            onClick = if (state.activeSession != null || plannedWorkout != null) onNavigateToWorkouts else onCreateRoutine,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // 2x2 Bento Grid Row 2: Sleep + Mood
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sleep BentoCard
                val daySleep = state.sleepForSelectedDay
                val sleepMain = when {
                    daySleep != null -> {
                        val hrs = daySleep.durationHours.toInt()
                        val mins = ((daySleep.durationHours - hrs) * 60).roundToInt()
                        if (mins > 0) "${hrs}h ${mins}m" else "${hrs}h"
                    }
                    state.sleepSummary.loggedNightsLast7Days > 0 -> "Log sleep"
                    else -> "No sleep logged"
                }
                val sleepSub = when {
                    daySleep != null -> when {
                        daySleep.qualityRating >= 4 -> "Good quality"
                        daySleep.qualityRating == 3 -> "Fair quality"
                        else -> "Light / Restless"
                    }
                    state.sleepSummary.loggedNightsLast7Days > 0 -> "7d debt ${state.sleepSummary.sleepDebtHours}h"
                    else -> "Tap to log night"
                }

                BentoCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp,
                    onClick = onNavigateToWellness
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            Icons.Default.Bedtime,
                            contentDescription = "Sleep",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = sleepMain,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = sleepSub,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Readiness Directive Card (mirrors WellnessScreen DailyReadinessSummary)
                BentoCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp,
                    onClick = onNavigateToWellness
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Recovery",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (state.readiness.hasAnyRealData) {
                                    "${state.readiness.score}%"
                                } else {
                                    "—"
                                },
                                style = MaterialTheme.typography.titleLarge.tabular(),
                                fontWeight = FontWeight.Bold,
                                color = if (state.readiness.hasAnyRealData) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            Text(
                                text = if (state.readiness.hasAnyRealData) {
                                    state.readiness.tier.directive
                                } else {
                                    "Auto-sleep & water calibrate score"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Health Connect Activity Strip (real Steps & Active Burn when connected; compact CTA otherwise)
        item {
            if (healthConnectState.hasPermissions &&
                (healthConnectState.stepsToday != null || healthConnectState.activeCaloriesToday != null)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    healthConnectState.stepsToday?.let { steps ->
                        BentoCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 18.dp,
                            contentPadding = 14.dp,
                            onClick = onNavigateToWellness
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Steps",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${NumberFormat.getIntegerInstance().format(steps)} steps",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    healthConnectState.activeCaloriesToday?.let { kcal ->
                        BentoCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 18.dp,
                            contentPadding = 14.dp,
                            onClick = onNavigateToWellness
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Active Burn",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${NumberFormat.getIntegerInstance().format(kcal)} kcal",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else if (!healthConnectState.hasPermissions) {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    contentPadding = 14.dp,
                    onClick = onConnectHealthConnect
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Connect Health Connect",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Sync steps, active burn & wearable sleep",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "Connect",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 7-Day Consistency & Adherence Strip + Volume Summary
        item {
            val todayEpoch = selectedDate.toEpochDay()
            val setsBySessionId = remember(state.allSets) { state.allSets.groupBy { it.sessionId } }
            val volume7dPoints = remember(state.workoutSessions, setsBySessionId, todayEpoch) {
                (6 downTo 0).map { offset ->
                    val d = todayEpoch - offset
                    val sIds = state.workoutSessions
                        .filter { it.completedAt != null && it.dateEpochDay == d }
                        .map { it.id }
                        .toSet()
                    sIds.sumOf { sid ->
                        setsBySessionId[sid].orEmpty().sumOf { it.weightKg * it.reps }
                    }.toFloat()
                }
            }
            val totalWeekVolKg = volume7dPoints.sum().roundToInt()
            val adherenceDays = remember(
                todayEpoch,
                state.allFoodLogs,
                state.allWaterLogs,
                state.workoutSessions,
                state.sleepLogs,
                targets.proteinTargetG,
                targets.waterTargetMl,
                profile.sleepTargetHours
            ) {
                val proteinByDay = state.allFoodLogs.groupBy { it.dateEpochDay }
                    .mapValues { (_, list) -> list.sumOf { it.proteinG } }
                val waterByDay = state.allWaterLogs.groupBy { it.dateEpochDay }
                    .mapValues { (_, list) -> list.sumOf { it.amountMl } }
                val workoutDays = state.workoutSessions
                    .filter { it.completedAt != null }
                    .map { it.dateEpochDay }
                    .toSet()
                val sleepByDay = state.sleepLogs
                    .groupBy { it.dateEpochDay }
                    .mapValues { (_, list) -> list.maxOfOrNull { it.durationHours } ?: 0.0 }

                HealthCalculations.computeWeeklyAdherence(
                    endEpochDay = todayEpoch,
                    proteinByDay = proteinByDay,
                    proteinTargetG = targets.proteinTargetG,
                    waterByDay = waterByDay,
                    waterTargetMl = targets.waterTargetMl,
                    workoutDays = workoutDays,
                    sleepHoursByDay = sleepByDay,
                    sleepTargetHours = profile.sleepTargetHours
                )
            }
            val totalHits = adherenceDays.sumOf { it.hitCount }
            val todayHits = adherenceDays.lastOrNull()?.hitCount ?: 0
            val adherencePercent = ((totalHits / 28.0) * 100.0).roundToInt().coerceIn(0, 100)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    contentPadding = 14.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "7-Day Consistency",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$todayHits/4 today · $adherencePercent% · 7d",
                                style = MaterialTheme.typography.labelMedium.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            adherenceDays.forEach { day ->
                                val isSelectedDay = day.epochDay == todayEpoch
                                AdherenceDayColumn(
                                    day = day,
                                    isSelected = isSelectedDay,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                ElectricStatCard(
                    title = "7-Day Training Volume",
                    value = com.astra.app.data.model.UnitConverters.formatVolume(
                        volumeKg = totalWeekVolKg.toDouble(),
                        unit = state.weightUnit,
                        roundWhole = true
                    ),
                    deltaText = if (totalWeekVolKg > 0) "7-day total" else "No workouts yet",
                    positiveDelta = totalWeekVolKg > 0,
                    contrastHero = true,
                    sparklinePoints = volume7dPoints,
                    onClick = onNavigateToWorkouts
                )
                val nextTargetGoal = remember(state.goals, todayEpoch) {
                    state.goals
                        .filter { it.targetEpochDay != null && it.targetEpochDay >= todayEpoch }
                        .minByOrNull { it.targetEpochDay!! }
                        ?: state.goals.filter { it.targetEpochDay != null }.maxByOrNull { it.targetEpochDay!! }
                }
                if (nextTargetGoal?.targetEpochDay != null) {
                    val targetMillis = LocalDate.ofEpochDay(nextTargetGoal.targetEpochDay)
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()
                    ElectricCountdownFlip(
                        targetEpochMillis = targetMillis,
                        label = "Goal Target · ${nextTargetGoal.title}"
                    )
                }
            }
        }

        // Compact Habits & Top Tasks below the fold (shows clean empty-state prompts when 0 items)
        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (state.habitStats.isNotEmpty()) {
                            "Today's habits (${state.habitStats.count { it.completedToday }}/${state.habitStats.size})"
                        } else {
                            "Today's habits"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = if (state.habitStats.isNotEmpty()) "Manage ›" else "+ Add habit ›",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clickable(onClick = onNavigateToWellness)
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                    )
                }
                if (state.habitStats.isEmpty()) {
                    Text(
                        text = "No habits yet — add your first daily habit to build a streak.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    state.habitStats.take(3).forEach { hs ->
                        ElectricSwipeRow(
                            onSwipeComplete = { onToggleHabit(hs.habit.id) },
                            actionLabel = if (hs.completedToday) "Undo" else "Done"
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clickable { onToggleHabit(hs.habit.id) }
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    ElectricCheckButton(
                                        checked = hs.completedToday,
                                        onCheckedChange = { onToggleHabit(hs.habit.id) },
                                        contentDescription = "Toggle ${hs.habit.title}",
                                        isCircle = true,
                                        buttonSize = 24.dp,
                                        useSnapSound = true
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(hs.habit.title, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "${hs.forgivingStreakDays}d",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                HorizontalDivider(color = AstraTheme.colors.divider)
                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Top tasks", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (topTasks.isNotEmpty()) "Plan ›" else "+ Add task ›",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 44.dp)
                            .clickable(onClick = onNavigateToPlan)
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                    )
                }
                if (topTasks.isEmpty()) {
                    Text(
                        text = "No pending tasks — capture your top priorities in Plan.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    topTasks.forEach { task ->
                        ElectricSwipeRow(
                            onSwipeComplete = { onToggleTask(task) },
                            actionLabel = "Done"
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 44.dp)
                                    .clickable { onToggleTask(task) }
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Default.RadioButtonUnchecked,
                                        contentDescription = "Complete ${task.title}",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(task.title, style = MaterialTheme.typography.bodyMedium)
                                }
                                PillChip(text = task.priority.label)
                            }
                        }
                    }
                }
            }
        }
    }

    // Full Hydration Modal (quick-add +500 / +750 / Stepper + Custom + Water Log list with Delete)
    if (showWaterSheetDialog) {
        val timeFmt = remember { DateTimeFormatter.ofPattern("h:mm a") }
        var stepMl by remember { mutableIntStateOf(250) }
        ElectricDialog(
            onDismissRequest = { showWaterSheetDialog = false },
            title = { Text("Hydration (${state.totalWaterMl} / ${targets.waterTargetMl} ml)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        WaterQuickTile("+100", { onQuickAddWater(100, "Sip") }, Modifier.weight(1f))
                        WaterQuickTile("+250", { onQuickAddWater(250, "Glass") }, Modifier.weight(1f))
                        WaterQuickTile("+500", { onQuickAddWater(500, "Bottle") }, Modifier.weight(1f))
                        WaterQuickTile("+750", { onQuickAddWater(750, "Flask") }, Modifier.weight(1f))
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ElectricStepper(
                            valueLabel = "$stepMl ml",
                            canDecrement = stepMl > 50,
                            onDecrement = { stepMl = (stepMl - 50).coerceAtLeast(50) },
                            onIncrement = { stepMl = (stepMl + 50).coerceAtMost(2000) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        ElectricButton(
                            text = "Add",
                            onClick = { onQuickAddWater(stepMl, "Custom Step") },
                            modifier = Modifier.fillMaxWidth(),
                            primaryAccent = true
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showWaterSheetDialog = false
                            showCustomWaterDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 44.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Custom Amount")
                    }
                    if (state.waterLogs.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        state.waterLogs.take(6).forEach { log ->
                            val timeStr = Instant.ofEpochMilli(log.loggedAt)
                                .atZone(ZoneId.systemDefault())
                                .toLocalTime()
                                .format(timeFmt)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$timeStr · ${log.label} (${log.amountMl} ml)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                IconButton(onClick = { onDeleteWaterLog(log) }) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Delete water entry",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showWaterSheetDialog = false }) { Text("Done") }
            }
        )
    }

    if (showCustomWaterDialog) {
        CustomWaterDialog(
            onDismiss = { showCustomWaterDialog = false },
            onConfirm = { ml ->
                onQuickAddWater(ml, "Custom")
                showCustomWaterDialog = false
            }
        )
    }
}

@Composable
private fun AdherenceDayColumn(
    day: DailyAdherenceDay,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val ratio = (day.hitCount.coerceIn(0, 4)) / 4f
    val trackColor = AstraTheme.colors.recessedBorder
    val progressColor = when {
        day.hitCount >= 4 -> AstraTheme.colors.success
        day.hitCount > 0 -> AstraTheme.colors.accentPrimary
        else -> Color.Transparent
    }
    val todayHighlightBg = if (isSelected) {
        AstraTheme.colors.accentPrimary.copy(alpha = 0.12f)
    } else {
        Color.Transparent
    }
    val labelText = day.shortLabel.trim().take(1)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(todayHighlightBg)
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val strokePx = 2.6.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (ratio > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                drawCircle(
                    color = progressColor,
                    radius = if (day.hitCount >= 4) 3.2.dp.toPx() else 2.2.dp.toPx()
                )
            }
        }
        Text(
            text = labelText,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
    }
}

@Composable
private fun WaterQuickTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .electricPress(cornerRadius = 10.dp, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var mlText by remember { mutableStateOf("350") }
    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Water") },
        text = {
            ElectricTextField(
                value = mlText,
                onValueChange = { mlText = it },
                label = { Text("Amount (ml)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            ElectricButton(
                text = "Add",
                onClick = {
                    val ml = mlText.toIntOrNull()
                    if (ml != null && ml > 0) onConfirm(ml)
                },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun QuickWeightDialog(
    initialWeight: Double,
    onDismiss: () -> Unit,
    onConfirm: (Double, String) -> Unit
) {
    var weightText by remember { mutableStateOf(initialWeight.toString()) }
    var noteText by remember { mutableStateOf("") }
    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ElectricTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ElectricTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("Morning fasted") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = "Save",
                onClick = {
                    val w = weightText.toDoubleOrNull()
                    if (w != null && w in 25.0..300.0) onConfirm(w, noteText)
                },
                primaryAccent = true
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
