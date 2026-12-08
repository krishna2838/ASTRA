package com.astra.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.data.model.AchievementBadge
import com.astra.app.data.model.ExerciseRecordSummary
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.ExerciseRecordsSheet
import com.astra.app.ui.components.PillChip
import com.astra.app.ui.components.SecondaryIconButton
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.components.SettingsListRow
import com.astra.app.ui.components.WorkoutHistoryCard
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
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
 * Consolidated Profile screen combining Body stats, This Week snapshot, Badges preview,
 * and Settings rows into one scrollable Bento layout (matching Profile-redesigned mockup).
 */
@Composable
fun ProfileScreen(
    state: AstraUiState,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenBodyMetrics: () -> Unit,
    onOpenWeeklyReport: () -> Unit,
    onOpenBadges: () -> Unit,
    onOpenChangelog: () -> Unit,
    onOpenElectricExperience: () -> Unit = {},
    onOpenWorkouts: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit,
    onToggleHydrationReminders: (Boolean) -> Unit,
    onToggleWindDownReminders: (Boolean) -> Unit,
    onToggleMiniPlayer: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onExportCsv: suspend () -> String,
    onSaveGeminiKey: (String) -> Unit,
    onSaveUsdaKey: (String) -> Unit,
    onWipeAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val targets = state.targets
    val report = state.weeklyReport
    val gamification = state.gamification
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val electricPrefs = remember(context) { ElectricPreferences.getInstance(context) }
    val electricConfig by electricPrefs.config.collectAsStateWithLifecycle()

    var showAppearanceDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showApiKeysDialog by remember { mutableStateOf(false) }
    var showGeminiDialog by remember { mutableStateOf(false) }
    var showUsdaDialog by remember { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var selectedExerciseRecord by remember { mutableStateOf<ExerciseRecordSummary?>(null) }
    val completedSessions = remember(state.workoutSessions) {
        state.workoutSessions.filter { it.completedAt != null }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onToggleHydrationReminders(true)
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
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SecondaryIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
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
                                text = "${profile.goal.label}\n· ${profile.currentWeightKg} kg",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(2.dp))
                            PillChip(
                                text = "Level ${gamification?.level ?: 1}",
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
                            .defaultMinSize(minHeight = 44.dp)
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
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    color = if (badge.unlocked) AstraTheme.colors.prAccent else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Settings Grouped List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Settings")
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 0.dp
                ) {
                    val electricSubtitle = if (electricConfig.masterEnabled) {
                        "${electricConfig.soundProfile.label} sound · ${electricConfig.hapticIntensity.label} haptics"
                    } else {
                        "Off"
                    }
                    SettingsListRow(
                        icon = Icons.Default.Bolt,
                        label = "Electric Experience",
                        subtitle = electricSubtitle,
                        onClick = onOpenElectricExperience
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.Palette,
                        label = "Appearance",
                        subtitle = profile.themeMode.label,
                        onClick = { showAppearanceDialog = true }
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.NotificationsNone,
                        label = "Notifications & reminders",
                        onClick = { showNotificationsDialog = true }
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.Shield,
                        label = "Data, backup & privacy",
                        onClick = { showPrivacyDialog = true }
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.Key,
                        label = "AI & API keys",
                        onClick = { showApiKeysDialog = true }
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.MonitorWeight,
                        label = "Body stats & weight history",
                        onClick = onOpenBodyMetrics
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
                    SettingsListRow(
                        icon = Icons.Default.NewReleases,
                        label = "What's new (Changelog)",
                        subtitle = "v0.5.0",
                        onClick = onOpenChangelog
                    )
                }
            }
        }
    }

    // Appearance Dialog
    if (showAppearanceDialog) {
        AlertDialog(
            onDismissRequest = { showAppearanceDialog = false },
            title = { Text("Appearance") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = profile.themeMode == mode,
                            onClick = {
                                onThemeModeChange(mode)
                                showAppearanceDialog = false
                            },
                            label = { Text(mode.label) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppearanceDialog = false }) { Text("Done") }
            }
        )
    }

    // Notifications & Reminders Dialog
    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Notifications & Reminders") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hydration Reminders", style = MaterialTheme.typography.titleMedium)
                            Text("Every 2 hrs (8 AM – 9 PM)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = profile.hydrationRemindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onToggleHydrationReminders(true)
                                    else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleHydrationReminders(enable)
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Evening Wind-Down", style = MaterialTheme.typography.titleMedium)
                            Text("Daily 10:00 PM nudge", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = profile.windDownRemindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onToggleWindDownReminders(true)
                                    else notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleWindDownReminders(enable)
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Music Mini-Player", style = MaterialTheme.typography.titleMedium)
                            Text("Spotify / YT Music bar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = state.miniPlayerEnabled,
                            onCheckedChange = onToggleMiniPlayer
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotificationsDialog = false }) { Text("Done") }
            }
        )
    }

    // Data, Backup & Privacy Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Data, Backup & Privacy") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Local-first storage. Nothing leaves your device unless you export a backup or call Gemini/Nutrition APIs.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val json = onExportJson()
                                val file = withContext(Dispatchers.IO) {
                                    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                    File(dir, "astra_backup.json").apply { writeText(json) }
                                }
                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(share, "Export ASTRA Backup"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export Full Backup (JSON)")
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
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export Weekly Report (CSV)")
                    }
                    OutlinedButton(
                        onClick = {
                            showPrivacyDialog = false
                            showWipeConfirm = true
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Delete All Personal Data")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }

    // AI & API Keys Dialog
    if (showApiKeysDialog) {
        AlertDialog(
            onDismissRequest = { showApiKeysDialog = false },
            title = { Text("AI & API Keys") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            showApiKeysDialog = false
                            showGeminiDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.hasGeminiKey) "Gemini Key (${state.geminiApiKeyMasked}) — Edit"
                            else "Configure Gemini AI Key"
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            showApiKeysDialog = false
                            showUsdaDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.hasUsdaKey) "USDA Food Key (${state.usdaApiKeyMasked}) — Edit"
                            else "Configure USDA Food Key"
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showApiKeysDialog = false }) { Text("Done") }
            }
        )
    }

    if (showGeminiDialog) {
        GeminiKeyDialog(
            hasExistingKey = state.hasGeminiKey,
            onDismiss = { showGeminiDialog = false },
            onSave = { key ->
                onSaveGeminiKey(key)
                showGeminiDialog = false
            }
        )
    }

    if (showUsdaDialog) {
        UsdaKeyDialog(
            hasExistingKey = state.hasUsdaKey,
            onDismiss = { showUsdaDialog = false },
            onSave = { key ->
                onSaveUsdaKey(key)
                showUsdaDialog = false
            }
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Delete All Data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This permanently deletes your profile, weight history, food logs, custom recipes, water logs, workouts, habits, tasks, and keys from this device.")
                    ElectricHoldButton(
                        label = "Hold to Delete Everything",
                        onConfirmed = {
                            onWipeAllData()
                            showWipeConfirm = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showWipeConfirm = false }) { Text("Cancel") }
            }
        )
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
    BentoCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        contentPadding = 14.dp,
        onClick = onClick
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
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
            style = MaterialTheme.typography.titleMedium,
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
