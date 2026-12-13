package com.astra.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.data.model.AchievementBadge
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.ThemeMode
import com.astra.app.media.MusicProvider
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.ExerciseRecordsSheet
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.components.SettingsListRow
import com.astra.app.ui.components.WorkoutHistoryCard
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import java.text.NumberFormat
import kotlin.math.roundToInt

private fun parseBadgeProgressFraction(badge: AchievementBadge): Float {
    if (badge.unlocked) return 1f
    val parts = Regex("(\\d+)\\s*/\\s*(\\d+)").find(badge.progressLabel)?.groupValues
    if (parts != null && parts.size == 3) {
        val cur = parts[1].toFloatOrNull() ?: 0f
        val target = (parts[2].toFloatOrNull() ?: 1f).coerceAtLeast(1f)
        return (cur / target).coerceIn(0f, 1f)
    }
    return 0f
}

/**
 * Athlete Profile screen focused cleanly on user identity, body metrics & nutrition targets,
 * weekly consistency snapshot, workout history, and milestone badges, with a top-right Settings gear.
 */
@Composable
fun ProfileScreen(
    state: AstraUiState,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenBodyMetrics: () -> Unit,
    onOpenWeeklyReport: () -> Unit,
    onOpenBadges: () -> Unit,
    onOpenChangelog: () -> Unit = {},
    onOpenElectricExperience: () -> Unit = {},
    onOpenWorkouts: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onCustomThemeChange: (String?) -> Unit = {},
    onToggleHydrationReminders: (Boolean) -> Unit = {},
    onToggleWindDownReminders: (Boolean) -> Unit = {},
    onToggleMiniPlayer: (Boolean) -> Unit = {},
    onSelectMusicProvider: (MusicProvider) -> Unit = {},
    onAiServerStatusUpdated: (Boolean, String) -> Unit = { _, _ -> },
    onExportJson: suspend () -> String = { "{}" },
    onExportCsv: suspend () -> String = { "" },
    onSaveGeminiKey: (String) -> Unit = {},
    onSaveUsdaKey: (String) -> Unit = {},
    onWipeAllData: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets
    val report = state.weeklyReport
    val gamification = state.gamification
    var selectedExerciseRecord by remember { mutableStateOf<ExerciseRecordSummary?>(null) }
    val completedSessions = remember(state.workoutSessions) {
        state.workoutSessions.filter { it.completedAt != null }
    }

    val initials = profile.name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "A" }

    val numberFmt = remember { NumberFormat.getIntegerInstance() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Header with Settings Gear Icon
        item {
            ElectricTopBar(
                title = "Profile",
                navigationIcon = {
                    ElectricIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                },
                statusBadge = if (completedSessions.isNotEmpty()) {
                    {
                        ElectricStatusBadge(
                            label = "${completedSessions.size} workouts",
                            active = true
                        )
                    }
                } else null,
                actions = {
                    ElectricIconButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Open Settings",
                        onClick = onOpenSettings
                    )
                }
            )
        }

        // Profile Header BentoCard
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${profile.goal.label} · ${profile.currentWeightKg} kg → ${profile.targetWeightKg} kg",
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (targets != null) {
                                Text(
                                    text = "${targets.calorieTarget} kcal · ${targets.proteinTargetG}g protein target",
                                    style = MaterialTheme.typography.labelMedium.tabular(),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(Modifier.height(2.dp))
                            val bestStreak = state.habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0
                            PillChip(
                                text = "Level ${gamification?.level ?: 1} · ${bestStreak}d best streak",
                                leadingIcon = Icons.Default.EmojiEvents,
                                leadingTint = AstraTheme.colors.prAccent
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, AstraTheme.colors.divider),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clickable(onClick = onEditProfile)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Edit Stats",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // This Week Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "This week",
                    actionLabel = "Full report ›",
                    onActionClick = onOpenWeeklyReport
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val avgCalStr = if (report != null && report.loggedNutritionDays > 0) {
                        "${numberFmt.format(report.avgDailyCalories)} kcal"
                    } else {
                        "0 kcal"
                    }
                    val workoutCount = report?.workoutSessionsCount ?: 0
                    val workoutsStr = "$workoutCount"
                    val sleepStr = if (report != null && report.sleepSummary.loggedNightsLast7Days > 0) {
                        val totalMins = (report.sleepSummary.avgHoursLast7Days * 60.0).roundToInt().coerceAtLeast(0)
                        "${totalMins / 60}h ${totalMins % 60}m"
                    } else {
                        "0h 0m"
                    }

                    WeeklyStatMiniCard(
                        value = avgCalStr,
                        label = "avg kcal",
                        onClick = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatMiniCard(
                        value = workoutsStr,
                        label = "workouts (7d)",
                        onClick = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatMiniCard(
                        value = sleepStr,
                        label = "avg sleep",
                        onClick = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                }
                val hasWeeklyLogs = (report?.loggedNutritionDays ?: 0) > 0 ||
                    (report?.workoutSessionsCount ?: 0) > 0 ||
                    (report?.sleepSummary?.loggedNightsLast7Days ?: 0) > 0
                if (!hasWeeklyLogs) {
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp,
                        contentPadding = 12.dp,
                        onClick = onOpenWeeklyReport
                    ) {
                        Text(
                            text = "No activity logged this week yet — log a meal, workout, or night of sleep to populate your 7-day report.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Recent Workouts History Feed
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Workout History (${completedSessions.size})",
                    actionLabel = "All workouts ›",
                    onActionClick = onOpenWorkouts
                )
                if (completedSessions.isEmpty()) {
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        contentPadding = 16.dp,
                        onClick = onOpenWorkouts
                    ) {
                        Text(
                            text = "No completed workouts yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Complete a workout session to display Date, Duration, Total Volume, PR count, and exercise breakdown here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        completedSessions.take(3).forEach { session ->
                            WorkoutHistoryCard(
                                session = session,
                                sessionSets = state.allSets.filter { it.sessionId == session.id },
                                allSets = state.allSets,
                                completedSessions = completedSessions,
                                catalog = state.exercises,
                                onDeleteSession = null,
                                onOpenExerciseRecord = { selectedExerciseRecord = it }
                            )
                        }
                    }
                }
            }
        }

        // Body Metrics Compact Row (opens full BodyMetricsScreen)
        if (targets != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Body metrics",
                        actionLabel = "Weight trend ›",
                        onActionClick = onOpenBodyMetrics
                    )
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 14.dp,
                        onClick = onOpenBodyMetrics
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            BodyQuickCol("BMR", "${targets.bmr}")
                            BodyQuickCol("TDEE", "${targets.tdee}")
                            BodyQuickCol("BMI", "${targets.bmi}")
                            BodyQuickCol("Water", "${targets.waterTargetMl}ml")
                        }
                    }
                }
            }
        }

        // Badges Preview 4-Column Grid with Previews & Progress Bars
        item {
            val previewBadges = (gamification?.badges ?: emptyList()).take(4)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Badges",
                    actionLabel = "View all ›",
                    onActionClick = onOpenBadges
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    previewBadges.forEachIndexed { idx, badge ->
                        val bg = if (badge.unlocked) AstraTheme.colors.aiNudgeBackground else MaterialTheme.colorScheme.surface
                        val border = if (badge.unlocked) AstraTheme.colors.aiNudgeBorder else AstraTheme.colors.cardBorder
                        val icon = when {
                            !badge.unlocked -> Icons.Default.Lock
                            idx == 0 -> Icons.Default.AutoAwesome
                            else -> Icons.Default.EmojiEvents
                        }
                        val tint = when {
                            !badge.unlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                            idx == 0 -> AstraTheme.colors.aiNudgeContent
                            else -> AstraTheme.colors.prAccent
                        }
                        val fraction = parseBadgeProgressFraction(badge)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bg,
                            border = BorderStroke(1.dp, border),
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenBadges)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = badge.title,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = badge.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (badge.unlocked) FontWeight.Bold else FontWeight.Medium,
                                    color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                ElectricMeterBar(
                                    label = "",
                                    valueText = "${(fraction * 100f).roundToInt()}%",
                                    progress = fraction,
                                    barColor = if (badge.unlocked) AstraTheme.colors.prAccent else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick Links to Body Trends & App Settings
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Preferences & Body Trends")
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 0.dp
                ) {
                    SettingsListRow(
                        icon = Icons.Default.MonitorWeight,
                        label = "Body stats & weight history",
                        subtitle = "${profile.heightCm.roundToInt()} cm · ${profile.currentWeightKg} kg",
                        onClick = onOpenBodyMetrics
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.Tune,
                        label = "App Settings",
                        subtitle = "Theme, haptics, music integrations, reminders & backup",
                        onClick = onOpenSettings
                    )
                }
            }
        }
    }

    selectedExerciseRecord?.let { summary ->
        ExerciseRecordsSheet(
            summary = summary,
            onDismiss = { selectedExerciseRecord = null },
            exercise = state.exercises.firstOrNull {
                (summary.exerciseId > 0L && it.id == summary.exerciseId) ||
                    it.name.equals(summary.exerciseName, ignoreCase = true)
            }
        )
    }
}

@Composable
private fun WeeklyStatMiniCard(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BentoHeroCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.tabular(),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BodyQuickCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
