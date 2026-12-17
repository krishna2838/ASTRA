package com.astra.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.astra.app.data.model.AchievementBadge
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.model.UnitConverters
import com.astra.app.data.remote.AuthState
import com.astra.app.media.MusicProvider
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.BentoHeroCard
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.components.SettingsListRow
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricMeterBar
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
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

private fun compactBadgeTitle(badge: AchievementBadge): String = when (badge.id) {
    "first_workout" -> "First Rep"
    "seven_day_streak" -> "7-Day Streak"
    "hydration_hero" -> "Hydration"
    "pr_breaker" -> "PR Breaker"
    "deep_focus" -> "Deep Focus"
    "mindful_checkin" -> "Mindful"
    "sleep_guardian" -> "Sleep"
    "goal_crusher" -> "Goal Done"
    else -> badge.title
}

/**
 * Athlete Profile screen unified around a single Profile Hero card, combined Body & Daily Targets
 * summary, weekly consistency cards, workout history, compact badges, and single Settings entry.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun ProfileScreen(
    state: AstraUiState,
    authState: AuthState = AuthState.Guest,
    onSignInWithGoogle: () -> Unit = {},
    onSignOut: () -> Unit = {},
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
    var showSignOutConfirm by remember { mutableStateOf(false) }

    val completedSessions = remember(state.workoutSessions) {
        state.workoutSessions
            .filter { it.completedAt != null }
            .sortedByDescending { it.completedAt ?: it.startedAt }
    }
    val trainingStats = remember(completedSessions, state.allSets) {
        val completedIds = completedSessions.map { it.id }.toSet()
        val completedSets = state.allSets.filter { it.sessionId in completedIds }
        val totalVolKg = completedSets.sumOf { it.weightKg * it.reps }
        val prCount = completedSets.count { it.isPersonalRecord }
        val latest = completedSessions.firstOrNull()
        val latestVolKg = latest?.let { s ->
            completedSets.filter { it.sessionId == s.id }.sumOf { it.weightKg * it.reps }
        } ?: 0.0
        Triple(totalVolKg, prCount, latest to latestVolKg)
    }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("MMM d", Locale.US) }

    val initials = profile.name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifEmpty { "A" }

    val numberFmt = remember { NumberFormat.getIntegerInstance() }
    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                actions = {
                    ElectricIconButton(
                        icon = Icons.Default.Settings,
                        contentDescription = "Open Settings",
                        onClick = onOpenSettings
                    )
                }
            )
        }

        // Unified Profile Hero Card (replaces old separate Account + Profile Hero cards)
        item {
            val isGoogleUser = authState is AuthState.Authenticated
            val avatarUrl = (authState as? AuthState.Authenticated)?.avatarUrl
            val emailText = (authState as? AuthState.Authenticated)?.email.orEmpty()
            val bestStreak = state.habitStats.maxOfOrNull { it.forgivingStreakDays } ?: 0

            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
                            modifier = Modifier.size(58.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (!avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = avatarUrl,
                                        contentDescription = profile.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isGoogleUser && emailText.isNotBlank()) {
                                Text(
                                    text = emailText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            PillChip(
                                text = "Lvl ${gamification?.level ?: 1} · ${bestStreak}d streak · ${profile.goal.label}",
                                leadingIcon = Icons.Default.EmojiEvents,
                                leadingTint = AstraTheme.colors.prAccent
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileHeroActionPill(
                            label = "Edit Stats",
                            onClick = onEditProfile,
                            modifier = Modifier.weight(1f)
                        )
                        ProfileHeroActionPill(
                            label = if (isGoogleUser) "Switch / Sign Out" else "Sign in with Google",
                            onClick = {
                                if (isGoogleUser) {
                                    showSignOutConfirm = true
                                } else {
                                    onSignInWithGoogle()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Unified Body & Daily Targets Card
        if (targets != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Body & Daily Targets",
                        actionLabel = "Weight trend ›",
                        onActionClick = onOpenBodyMetrics
                    )
                    BentoCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 14.dp,
                        onClick = onOpenBodyMetrics
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                BodyQuickCol(
                                    label = "Weight",
                                    value = UnitConverters.formatWeight(profile.currentWeightKg, state.weightUnit),
                                    modifier = Modifier.weight(1f)
                                )
                                BodyQuickCol(
                                    label = "Target",
                                    value = UnitConverters.formatWeight(profile.targetWeightKg, state.weightUnit),
                                    modifier = Modifier.weight(1f)
                                )
                                BodyQuickCol(
                                    label = "Height",
                                    value = UnitConverters.formatHeight(profile.heightCm, state.heightUnit),
                                    modifier = Modifier.weight(1f)
                                )
                                BodyQuickCol(
                                    label = "BMI",
                                    value = "${targets.bmi}",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            HorizontalDivider(color = AstraTheme.colors.divider)

                            Row(modifier = Modifier.fillMaxWidth()) {
                                BodyQuickCol(
                                    label = "Calories",
                                    value = "${targets.calorieTarget}",
                                    modifier = Modifier.weight(1f)
                                )
                                BodyQuickCol(
                                    label = "Protein",
                                    value = "${targets.proteinTargetG}g",
                                    modifier = Modifier.weight(1f)
                                )
                                BodyQuickCol(
                                    label = "TDEE",
                                    value = "${targets.tdee}",
                                    modifier = Modifier.weight(1f)
                                )
                                BodyQuickCol(
                                    label = "Water",
                                    value = "${targets.waterTargetMl}ml",
                                    modifier = Modifier.weight(1f)
                                )
                            }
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
                    val sleepStr = if (report != null && report.sleepSummary.loggedNightsLast7Days > 0) {
                        val totalMins = (report.sleepSummary.avgHoursLast7Days * 60.0).roundToInt().coerceAtLeast(0)
                        "${totalMins / 60}h ${totalMins % 60}m"
                    } else {
                        "0h 0m"
                    }

                    WeeklyStatMiniCard(
                        value = avgCalStr,
                        label = "Avg kcal",
                        onClick = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatMiniCard(
                        value = "$workoutCount",
                        label = "Workouts",
                        onClick = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyStatMiniCard(
                        value = sleepStr,
                        label = "Avg sleep",
                        onClick = onOpenWeeklyReport,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Fixed-Height Training Summary Card (navigates to Workouts -> History & Records)
        item {
            val (totalVolKg, totalPrs, latestPair) = trainingStats
            val (latestSession, latestVolKg) = latestPair

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Training",
                    actionLabel = "History ›",
                    onActionClick = onOpenWorkouts
                )
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 14.dp,
                    onClick = onOpenWorkouts
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            BodyQuickCol(
                                label = "Total Workouts",
                                value = numberFmt.format(completedSessions.size),
                                modifier = Modifier.weight(1f)
                            )
                            BodyQuickCol(
                                label = "Total Volume",
                                value = UnitConverters.formatVolume(totalVolKg, state.weightUnit, roundWhole = true),
                                modifier = Modifier.weight(1f)
                            )
                            BodyQuickCol(
                                label = "PRs",
                                value = numberFmt.format(totalPrs),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = AstraTheme.colors.divider)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val summaryLine = if (latestSession != null) {
                                val dateStr = LocalDate.ofEpochDay(latestSession.dateEpochDay).format(shortDateFmt)
                                val volStr = UnitConverters.formatVolume(latestVolKg, state.weightUnit, roundWhole = true)
                                "Last: ${latestSession.title} · $dateStr · $volStr"
                            } else {
                                "No workouts logged yet"
                            }
                            Text(
                                text = summaryLine,
                                style = MaterialTheme.typography.bodyMedium.tabular(),
                                fontWeight = if (latestSession != null) FontWeight.Medium else FontWeight.Normal,
                                color = if (latestSession != null) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Open Workout History",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Badges Preview 2x2 Grid (crisp short titles, zero truncation)
        item {
            val previewBadges = (gamification?.badges ?: emptyList()).take(4)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Badges",
                    actionLabel = "View all ›",
                    onActionClick = onOpenBadges
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    previewBadges.chunked(2).forEach { rowBadges ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowBadges.forEach { badge ->
                                val isFirst = badge.id == "first_workout"
                                val bg = if (badge.unlocked) AstraTheme.colors.aiNudgeBackground else MaterialTheme.colorScheme.surface
                                val border = if (badge.unlocked) AstraTheme.colors.aiNudgeBorder else AstraTheme.colors.cardBorder
                                val icon = when {
                                    !badge.unlocked -> Icons.Default.Lock
                                    isFirst -> Icons.Default.AutoAwesome
                                    else -> Icons.Default.EmojiEvents
                                }
                                val tint = when {
                                    !badge.unlocked -> MaterialTheme.colorScheme.onSurfaceVariant
                                    isFirst -> AstraTheme.colors.aiNudgeContent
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
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = badge.title,
                                                tint = tint,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = compactBadgeTitle(badge),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (badge.unlocked) FontWeight.Bold else FontWeight.Medium,
                                                color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                        }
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
            }
        }

        // Single Settings Row
        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 0.dp
            ) {
                SettingsListRow(
                    icon = Icons.Default.Tune,
                    label = "Settings",
                    onClick = onOpenSettings
                )
            }
        }
    }

    if (showSignOutConfirm && authState is AuthState.Authenticated) {
        ElectricDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("Switch Account?") },
            text = {
                Text(
                    text = "Sign out of ${authState.email.ifBlank { authState.name }}? Your local logs stay saved."
                )
            },
            confirmButton = {
                ElectricButton(
                    text = "Sign Out",
                    icon = Icons.AutoMirrored.Filled.Logout,
                    primaryAccent = true,
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProfileHeroActionPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, AstraTheme.colors.divider),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
                color = AstraTheme.colors.contrastHeroContent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = AstraTheme.colors.contrastHeroMuted
            )
        }
    }
}

@Composable
private fun BodyQuickCol(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabular(),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}
