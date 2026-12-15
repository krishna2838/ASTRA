package com.astra.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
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
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.ai.AstraDailyBriefingBuilder
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.entity.SavedMealWithItems
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.model.DailyAdherenceDay
import com.astra.app.data.model.HealthCalculations
import com.astra.app.data.model.MealType
import com.astra.app.data.model.TaskPriority
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AiCoachHeaderPill
import com.astra.app.ui.components.AstraAiEmblem
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.components.ProfileAvatarButton
import com.astra.app.ui.electric.ElectricArcGauge
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricCheckButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricCountdownFlip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricStatCard
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricStepper
import com.astra.app.ui.electric.ElectricSwipeRow
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricTopBar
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
    onQuickLogMood: (Int) -> Unit,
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
    var showQuickMealSheet by remember { mutableStateOf(false) }
    var showQuickTaskSheet by remember { mutableStateOf(false) }
    var pendingUndoWaterMl by remember { mutableStateOf<Int?>(null) }
    var insightDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(pendingUndoWaterMl, state.waterLogs.size) {
        if (pendingUndoWaterMl != null) {
            delay(5_000L)
            pendingUndoWaterMl = null
        }
    }

    val selectedDate = LocalDate.ofEpochDay(state.selectedEpochDay)
    val isToday = state.selectedEpochDay == LocalDate.now().toEpochDay()
    val firstName = profile.name.trim().split(Regex("\\s+")).firstOrNull().orEmpty().ifEmpty { "there" }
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
    val remainingCals = (targets.calorieTarget - state.totalCalories).coerceAtLeast(0)
    val calPercent = if (targets.calorieTarget > 0) {
        ((remainingCals.toFloat() / targets.calorieTarget.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else 0
    val calProgress = if (targets.calorieTarget > 0) {
        (remainingCals.toFloat() / targets.calorieTarget.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val remProtein = (targets.proteinTargetG - state.totalProteinG.roundToInt()).coerceAtLeast(0)
    val remCarbs = (targets.carbsTargetG - state.totalCarbsG.roundToInt()).coerceAtLeast(0)
    val remFat = (targets.fatTargetG - state.totalFatG.roundToInt()).coerceAtLeast(0)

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

    val briefing = remember(
        state.foodLogs,
        state.totalCalories,
        state.totalProteinG,
        state.totalWaterMl,
        targets.calorieTarget,
        targets.proteinTargetG,
        targets.waterTargetMl,
        state.workoutSessions,
        state.allSets,
        state.sleepLogs,
        state.readiness
    ) {
        AstraDailyBriefingBuilder.build(state)
    }

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: ElectricTopBar with full "Hey <Name>" + Date/streak subtitle on left, icon-only AI + Avatar on right
        item {
            ElectricTopBar(
                title = "Hey $firstName",
                subtitleContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${selectedDate.format(dateFmt)} · ${maxStreak}d streak",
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
                },
                actions = {
                    AiCoachHeaderPill(onClick = onNavigateToAiCoach)
                    ProfileAvatarButton(
                        name = profile.name,
                        onClick = onOpenProfile
                    )
                }
            )
        }

        // One-Tap Quick-Log Strip (+250 ml, +500 ml, +Quick Meal, +Quick Task)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        QuickLogActionPill(
                            label = "+250 ml Water",
                            icon = Icons.Default.WaterDrop,
                            accent = AstraTheme.colors.water,
                            onClick = {
                                haptics.tick(view)
                                onQuickAddWater(250, "Glass")
                                pendingUndoWaterMl = 250
                            }
                        )
                    }
                    item {
                        QuickLogActionPill(
                            label = "+500 ml Water",
                            icon = Icons.Default.WaterDrop,
                            accent = AstraTheme.colors.water,
                            onClick = {
                                haptics.tick(view)
                                onQuickAddWater(500, "Bottle")
                                pendingUndoWaterMl = 500
                            }
                        )
                    }
                    item {
                        QuickLogActionPill(
                            label = "+Quick Meal",
                            icon = Icons.Default.Restaurant,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = {
                                haptics.tick(view)
                                showQuickMealSheet = true
                            }
                        )
                    }
                    item {
                        QuickLogActionPill(
                            label = "+Quick Task",
                            icon = Icons.Default.TaskAlt,
                            accent = MaterialTheme.colorScheme.secondary,
                            onClick = {
                                haptics.tick(view)
                                showQuickTaskSheet = true
                            }
                        )
                    }
                }

                AnimatedVisibility(visible = pendingUndoWaterMl != null) {
                    val loggedMl = pendingUndoWaterMl ?: 0
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        contentPadding = 12.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Logged +${loggedMl} ml water",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            TextButton(
                                onClick = {
                                    val matching = state.waterLogs
                                        .filter { it.amountMl == loggedMl }
                                        .maxByOrNull { it.loggedAt }
                                        ?: state.waterLogs.maxByOrNull { it.loggedAt }
                                    if (matching != null) {
                                        onDeleteWaterLog(matching)
                                    }
                                    pendingUndoWaterMl = null
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.defaultMinSize(minHeight = 34.dp)
                            ) {
                                Text("Undo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Daily Readiness & Macro Summary Hero Card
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
                state.readiness.score >= 80 -> "Optimal"
                state.readiness.score >= 60 -> "Steady"
                else -> "Recover"
            }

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
                                    text = "Readiness ${if (state.readiness.hasAnyRealData) "${state.readiness.score}%" else "—"} · $readinessLabel",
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
                                    text = "/ ${numberFmt.format(targets.calorieTarget)} kcal",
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

                // Mood BentoCard
                val dayMood = state.moodForSelectedDay
                BentoCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    cornerRadius = 22.dp,
                    contentPadding = 16.dp,
                    onClick = onNavigateToWellness
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "How's today?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MoodCircleButton(
                                icon = Icons.Default.SentimentSatisfiedAlt,
                                contentDescription = "Feeling good",
                                tint = AstraTheme.colors.success,
                                selected = dayMood?.moodScore == 5 || dayMood?.moodScore == 4,
                                onClick = { onQuickLogMood(5) }
                            )
                            MoodCircleButton(
                                icon = Icons.Default.SentimentNeutral,
                                contentDescription = "Feeling okay",
                                tint = MaterialTheme.colorScheme.secondary,
                                selected = dayMood?.moodScore == 3,
                                onClick = { onQuickLogMood(3) }
                            )
                            MoodCircleButton(
                                icon = Icons.Default.SentimentDissatisfied,
                                contentDescription = "Feeling low",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                selected = dayMood?.moodScore == 1 || dayMood?.moodScore == 2,
                                onClick = { onQuickLogMood(1) }
                            )
                        }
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
            val adherencePercent = ((totalHits / 28.0) * 100.0).roundToInt().coerceIn(0, 100)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    contentPadding = 16.dp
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
                                text = "$adherencePercent% · $totalHits/28 goals",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AdherenceLegendDot("Protein", MaterialTheme.colorScheme.primary)
                            AdherenceLegendDot("Water", AstraTheme.colors.water)
                            AdherenceLegendDot("Workout", AstraTheme.colors.success)
                            AdherenceLegendDot("Sleep", MaterialTheme.colorScheme.tertiary)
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

        // Compact Local Smart Coach Tip Card
        if (!insightDismissed) {
            item {
                val (ctaLabel, ctaAction) = when {
                    state.foodLogs.isEmpty() || remProtein >= 35 -> "Log Protein" to onNavigateToNutrition
                    state.readiness.hasAnyRealData && state.readiness.score < 60 -> "Check Recovery" to onNavigateToWellness
                    else -> "Ask Coach" to { onAskAstraWithContext(briefing.suggestedPrompt) }
                }
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = AstraTheme.colors.aiNudgeBackground,
                    borderColor = AstraTheme.colors.aiNudgeBorder,
                    cornerRadius = 16.dp,
                    contentPadding = 14.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AstraAiEmblem(
                                    sizeDp = 18.dp,
                                    emblemTint = AstraTheme.colors.accentPrimary
                                )
                                Text(
                                    text = "Smart Coach · ${briefing.headline}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AstraTheme.colors.aiNudgeContent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { insightDismissed = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss Coach Tip",
                                    tint = AstraTheme.colors.aiNudgeContent.copy(alpha = 0.7f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Text(
                            text = briefing.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                        ) {
                            if (ctaLabel != "Ask Coach") {
                                TextButton(
                                    onClick = { onAskAstraWithContext(briefing.suggestedPrompt) }
                                ) {
                                    Text("Ask Coach")
                                }
                            }
                            ElectricButton(
                                text = ctaLabel,
                                primaryAccent = true,
                                onClick = ctaAction
                            )
                        }
                    }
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

    if (showQuickMealSheet) {
        var targetMeal by remember { mutableStateOf(MealType.SNACK) }
        val recentFoods = remember(state.allFoodLogs) {
            state.allFoodLogs
                .sortedByDescending { it.loggedAt }
                .distinctBy { it.foodName.lowercase() }
                .take(8)
        }
        ElectricBottomSheet(
            onDismissRequest = { showQuickMealSheet = false },
            title = "Quick Meal Log"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MealType.entries) { meal ->
                        ElectricChip(
                            label = meal.label,
                            selected = targetMeal == meal,
                            onClick = { targetMeal = meal }
                        )
                    }
                }

                if (state.savedMealsWithItems.isNotEmpty()) {
                    Text("Saved Meals", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    state.savedMealsWithItems.take(4).forEach { saved ->
                        val kcal = saved.items.sumOf { (it.baseCalories * it.servings).roundToInt() }
                        val protein = saved.items.sumOf { it.baseProteinG * it.servings }.roundToInt()
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = 12.dp,
                            onClick = {
                                onLogSavedMeal(saved, targetMeal, 1.0)
                                showQuickMealSheet = false
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(saved.meal.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("$kcal kcal · ${protein}g P", style = MaterialTheme.typography.labelMedium.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("Log", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                if (recentFoods.isNotEmpty()) {
                    Text("Recent Foods", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    recentFoods.take(5).forEach { food ->
                        BentoCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = 12.dp,
                            onClick = {
                                onQuickLogFood(
                                    food.foodName,
                                    targetMeal,
                                    food.calories,
                                    food.proteinG,
                                    food.carbsG,
                                    food.fatG
                                )
                                showQuickMealSheet = false
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.foodName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${food.calories} kcal · ${food.proteinG.roundToInt()}g P", style = MaterialTheme.typography.labelSmall.tabular(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("+1x", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                } else if (state.savedMealsWithItems.isEmpty()) {
                    Text(
                        text = "No saved or recent meals yet — search or log a meal in Nutrition to unlock 1-tap quick logging.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                ElectricButton(
                    text = "Open Full Nutrition Diary",
                    primaryAccent = true,
                    onClick = {
                        showQuickMealSheet = false
                        onNavigateToNutrition()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (showQuickTaskSheet) {
        var taskTitle by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
        ElectricBottomSheet(
            onDismissRequest = { showQuickTaskSheet = false },
            title = "Quick Add Task"
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ElectricTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("Task title") },
                    placeholder = { Text("e.g., Pack gym bag & creatine") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { prio ->
                        ElectricChip(
                            label = prio.label,
                            selected = priority == prio,
                            onClick = { priority = prio }
                        )
                    }
                }
                ElectricButton(
                    text = "Add Task for Today",
                    primaryAccent = true,
                    enabled = taskTitle.isNotBlank(),
                    onClick = {
                        onQuickAddTask(taskTitle.trim(), priority, selectedDate.toEpochDay())
                        showQuickTaskSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QuickLogActionPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .semantics { contentDescription = label }
            .electricPress(cornerRadius = 24.dp, onClick = onClick),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AstraTheme.colors.cardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdherenceDayColumn(
    day: DailyAdherenceDay,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val mutedDot = AstraTheme.colors.divider
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = day.shortLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (day.proteinHit) MaterialTheme.colorScheme.primary else mutedDot)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (day.waterHit) AstraTheme.colors.water else mutedDot)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (day.workoutHit) AstraTheme.colors.success else mutedDot)
        )
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (day.sleepHit) MaterialTheme.colorScheme.tertiary else mutedDot)
        )
    }
}

@Composable
private fun AdherenceLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun MoodCircleButton(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(44.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = if (selected) AstraTheme.colors.aiNudgeBackground else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) tint else AstraTheme.colors.divider
        )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp)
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
