package com.astra.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WaterLogEntity
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.CalorieProgressRing
import com.astra.app.ui.components.MacroProgressBar
import com.astra.app.ui.components.WeightTrendChart
import com.astra.app.ui.theme.CarbsColor
import com.astra.app.ui.theme.FatColor
import com.astra.app.ui.theme.ProteinColor
import com.astra.app.ui.theme.WaterColor
import com.astra.app.ui.theme.WorkoutColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
    onLogWeight: (Double, String) -> Unit,
    onNavigateToNutrition: () -> Unit,
    onNavigateToWorkouts: () -> Unit,
    onNavigateToWellness: () -> Unit,
    onNavigateToPlan: () -> Unit,
    onNavigateToBody: () -> Unit,
    onNavigateToWeeklyReport: () -> Unit,
    onNavigateToBadges: () -> Unit,
    onNavigateToAiCoach: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets ?: return

    var showCustomWaterDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }

    val selectedDate = LocalDate.ofEpochDay(state.selectedEpochDay)
    val isToday = state.selectedEpochDay == LocalDate.now().toEpochDay()
    val dateLabel = if (isToday) {
        "Today • ${selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM"))}"
    } else {
        selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))
    }

    val workoutsForSelectedDay = remember(state.workoutSessions, state.selectedEpochDay) {
        state.workoutSessions.filter { it.dateEpochDay == state.selectedEpochDay }
    }

    val topTasks = remember(state.tasks) {
        state.tasks.filter { !it.isCompleted }
            .sortedWith(compareBy<TaskEntity> { it.priority.sortOrder }.thenBy { it.dueEpochDay ?: Long.MAX_VALUE })
            .take(3)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Day Switcher
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Hi, ${profile.name}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "${profile.goal.label} • Target ${targets.calorieTarget} kcal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!isToday) {
                        TextButton(onClick = onSelectToday) {
                            Text("Today")
                        }
                    }
                    state.gamification?.let { g ->
                        AssistChip(
                            onClick = onNavigateToBadges,
                            label = { Text("Lv.${g.level}") },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = "XP and Badges",
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                    IconButton(onClick = onNavigateToAiCoach) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = "AI Coach")
                    }
                    IconButton(onClick = onNavigateToWeeklyReport) {
                        Icon(Icons.Default.Insights, contentDescription = "Weekly report")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onShiftDay(-1) }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous day")
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { onShiftDay(1) }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next day")
                }
            }
        }

        // Nutrition & Macro Snapshot Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Nutrition", style = MaterialTheme.typography.titleLarge)
                        }
                        TextButton(onClick = onNavigateToNutrition) {
                            Text("+ Log Meal")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        CalorieProgressRing(
                            consumed = state.totalCalories,
                            target = targets.calorieTarget,
                            ringSize = 120.dp
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${state.totalCalories} / ${targets.calorieTarget} kcal eaten",
                                style = MaterialTheme.typography.labelLarge
                            )
                            MacroProgressBar(
                                label = "Protein",
                                consumedG = state.totalProteinG,
                                targetG = targets.proteinTargetG,
                                color = ProteinColor
                            )
                            MacroProgressBar(
                                label = "Carbs",
                                consumedG = state.totalCarbsG,
                                targetG = targets.carbsTargetG,
                                color = CarbsColor
                            )
                            MacroProgressBar(
                                label = "Fat",
                                consumedG = state.totalFatG,
                                targetG = targets.fatTargetG,
                                color = FatColor
                            )
                        }
                    }
                }
            }
        }

        // Hydration Quick-Add Card (Module 6)
        item {
            val waterProgress = if (targets.waterTargetMl > 0) {
                (state.totalWaterMl.toFloat() / targets.waterTargetMl.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = WaterColor)
                            Spacer(Modifier.width(8.dp))
                            Text("Hydration", style = MaterialTheme.typography.titleLarge)
                        }
                        Text(
                            text = "${state.totalWaterMl} / ${targets.waterTargetMl} ml",
                            style = MaterialTheme.typography.titleMedium,
                            color = WaterColor
                        )
                    }

                    LinearProgressIndicator(
                        progress = { waterProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50)),
                        color = WaterColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { onQuickAddWater(100, "Sip") },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("+100", style = MaterialTheme.typography.labelLarge)
                        }
                        FilledTonalButton(
                            onClick = { onQuickAddWater(250, "Glass") },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("+250", style = MaterialTheme.typography.labelLarge)
                        }
                        FilledTonalButton(
                            onClick = { onQuickAddWater(500, "Bottle") },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("+500", style = MaterialTheme.typography.labelLarge)
                        }
                        FilledTonalButton(
                            onClick = { onQuickAddWater(750, "Flask") },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text("+750", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { showCustomWaterDialog = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Custom water", modifier = Modifier.size(18.dp))
                        }
                    }

                    if (state.waterLogs.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        val timeFmt = remember { DateTimeFormatter.ofPattern("h:mm a") }
                        state.waterLogs.take(6).forEach { log ->
                            val timeStr = remember(log.loggedAt) {
                                java.time.Instant.ofEpochMilli(log.loggedAt)
                                    .atZone(java.time.ZoneId.systemDefault())
                                    .toLocalTime()
                                    .format(timeFmt)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$timeStr • ${log.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${log.amountMl} ml",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WaterColor
                                    )
                                    IconButton(onClick = { onDeleteWaterLog(log) }) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete water entry",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Workout Snapshot Card (Module 1)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = WorkoutColor)
                            Spacer(Modifier.width(8.dp))
                            Text("Workouts", style = MaterialTheme.typography.titleLarge)
                        }
                        Button(onClick = onNavigateToWorkouts) {
                            Text(if (state.activeSession != null) "Resume" else "Start Workout")
                        }
                    }

                    when {
                        state.activeSession != null -> {
                            Text(
                                text = "Active: ${state.activeSession.title} (${state.activeSessionSets.size} sets logged)",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        workoutsForSelectedDay.isNotEmpty() -> {
                            val latest = workoutsForSelectedDay.first()
                            Text(
                                text = "Completed: ${latest.title}",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        else -> {
                            Text(
                                text = "No workout logged for this day yet. Pick Push/Pull/Legs, Full Body, or Home No-Equipment.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Mood & Sleep Quick Check-In Card (Modules 4 & 5)
        item {
            val dayMood = state.moodForSelectedDay
            val daySleep = state.sleepForSelectedDay
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Mind & Sleep", style = MaterialTheme.typography.titleLarge)
                        }
                        TextButton(onClick = onNavigateToWellness) {
                            Text("Open Wellness")
                        }
                    }

                    if (dayMood != null) {
                        val emoji = when (dayMood.moodScore) {
                            1 -> "😞"
                            2 -> "😕"
                            3 -> "😐"
                            4 -> "🙂"
                            else -> "😄"
                        }
                        Text(
                            text = "Mood check-in: $emoji ${dayMood.moodScore}/5 • Stress ${dayMood.stressLevel}/5",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text(
                            text = "How are you feeling today? Quick tap:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(1 to "😞", 2 to "😕", 3 to "😐", 4 to "🙂", 5 to "😄").forEach { (score, emoji) ->
                                FilledTonalButton(
                                    onClick = { onQuickLogMood(score) },
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(vertical = 6.dp)
                                ) {
                                    Text(emoji)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Bedtime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (daySleep != null) {
                                    "Slept ${daySleep.durationHours}h (${daySleep.qualityRating}/5)"
                                } else {
                                    "Sleep not logged • 7d debt ${state.sleepSummary.sleepDebtHours}h"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Today's Habits Quick Checklist (Module 7)
        if (state.habitStats.isNotEmpty()) {
            item {
                val doneCount = state.habitStats.count { it.completedToday }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("Habits ($doneCount/${state.habitStats.size})", style = MaterialTheme.typography.titleLarge)
                            }
                            TextButton(onClick = onNavigateToWellness) {
                                Text("Manage")
                            }
                        }
                        state.habitStats.take(4).forEach { hs ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleHabit(hs.habit.id) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = if (hs.completedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (hs.completedToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(hs.habit.title, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = "${hs.forgivingStreakDays}d • ${hs.resiliencePercent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top 3 Tasks Snapshot (Module 8 + Module 9)
        if (topTasks.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Top Focus Tasks", style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = onNavigateToPlan) {
                                Text("Open Plan")
                            }
                        }
                        topTasks.forEach { task ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleTask(task) }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(task.title, style = MaterialTheme.typography.bodyMedium)
                                }
                                Text(
                                    text = task.priority.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body Weight & Trend Preview Card (Module 3)
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.MonitorWeight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("Weight Trend", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "Current ${profile.currentWeightKg} kg • Goal ${profile.targetWeightKg} kg",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row {
                            TextButton(onClick = { showWeightDialog = true }) {
                                Text("+ Weigh-in")
                            }
                            TextButton(onClick = onNavigateToBody) {
                                Text("Details")
                            }
                        }
                    }

                    WeightTrendChart(
                        points = state.smoothedWeights.takeLast(14),
                        targetWeightKg = profile.targetWeightKg
                    )
                }
            }
        }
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
fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var mlText by remember { mutableStateOf("350") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Water") },
        text = {
            OutlinedTextField(
                value = mlText,
                onValueChange = { mlText = it },
                label = { Text("Amount (ml)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = {
                val ml = mlText.toIntOrNull()
                if (ml != null && ml > 0) onConfirm(ml)
            }) {
                Text("Add")
            }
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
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
            Button(onClick = {
                val w = weightText.toDoubleOrNull()
                if (w != null && w in 25.0..300.0) onConfirm(w, noteText)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
