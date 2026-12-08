package com.astra.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSlider
import com.astra.app.ui.electric.ElectricSoundEngine
import com.astra.app.ui.electric.ElectricSoundProfile
import com.astra.app.ui.electric.HapticStrength
import com.astra.app.ui.electric.electricPress
import com.astra.app.ui.electric.electricSparkBurst
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: AstraUiState,
    onEditProfile: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onToggleHydrationReminders: (Boolean) -> Unit,
    onToggleWindDownReminders: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onExportCsv: suspend () -> String,
    onSaveGeminiKey: (String) -> Unit,
    onSaveUsdaKey: (String) -> Unit,
    onToggleMiniPlayer: (Boolean) -> Unit,
    onOpenChangelog: () -> Unit,
    onWipeAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showWipeConfirm by remember { mutableStateOf(false) }
    var showGeminiKeyDialog by remember { mutableStateOf(false) }
    var showUsdaKeyDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleHydrationReminders(true)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Settings & Privacy", style = MaterialTheme.typography.headlineMedium)
            Text(
                text = "Local-first storage • No data leaves your device unless you export it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Profile Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(profile.name, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${profile.goal.label} • ${profile.currentWeightKg} kg",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(onClick = onEditProfile) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Text(" Edit Stats")
                    }
                }
            }
        }

        // Appearance & Reminders
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = profile.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hydration Reminders", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Periodic WorkManager check-ins (8 AM – 9 PM)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.hydrationRemindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onToggleHydrationReminders(true)
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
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
                            Text("Evening Wind-Down Reminder", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Daily 10:00 PM reminder to wind down for sleep",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = profile.windDownRemindersEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        onToggleWindDownReminders(true)
                                    } else {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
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
                            Text("In-App Music Mini-Player", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Show Spotify / YT Music controls above bottom bar",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.miniPlayerEnabled,
                            onCheckedChange = onToggleMiniPlayer
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenChangelog,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("What's New / Changelog (v0.5.0)")
                    }
                }
            }
        }

        // Electric Experience & Feedback Section
        item {
            ElectricExperienceCard()
        }

        // Data Ownership: Export & Delete Everything (PDF Privacy & Data Notes)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your Data", style = MaterialTheme.typography.titleMedium)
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
                        Text(" Export Full Backup (JSON)")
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
                        Text(" Export Weekly Report (CSV)")
                    }

                    OutlinedButton(
                        onClick = { showGeminiKeyDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.hasGeminiKey) {
                                "Gemini AI Key (${state.geminiApiKeyMasked}) — Change / Clear"
                            } else {
                                "Configure Gemini AI Key (Optional)"
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = { showUsdaKeyDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (state.hasUsdaKey) {
                                "USDA Food API Key (${state.usdaApiKeyMasked}) — Change / Clear"
                            } else {
                                "Configure USDA Food API Key (Optional)"
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = { showWipeConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeleteForever, contentDescription = null)
                        Text(" Delete All Personal Data")
                    }
                }
            }
        }

        // Build Roadmap Status (from PDF Build Phases)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ASTRA Build Roadmap", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("• Phase 1 (Active): Body metrics, Indian-priority food diary, custom recipes, workout logger + PRs + rest timer, hydration tracker, unified dashboard", style = MaterialTheme.typography.bodyMedium)
                    Text("• Phase 2 (Active): Mood & stress check-ins, guided breathing & calm timer, journaling & gratitude, sleep debt + wind-down reminders, forgiving habit streaks, weekly reports + CSV export", style = MaterialTheme.typography.bodyMedium)
                    Text("• Phase 3 (Active): Tasks & priorities, goals with sub-tasks, Pomodoro focus timer + history, weekly planner, quick notes, XP/levels & milestone badges, home-screen widget", style = MaterialTheme.typography.bodyMedium)
                    Text("• Phase 4 (Active): Gemini AI coach chat, natural-language & voice meal logging, photo food estimate, weekly AI deep-dive insights", style = MaterialTheme.typography.bodyMedium)
                    Text("• Phases 5–10 (Active): Open Food Facts barcode + USDA search with Room cache, 898-exercise library + demos + offline cache, scrollable hub + empty states, +100ml water + undo log, universal music mini-player, recipe & food visuals, changelog", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            title = { Text("Delete All Data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("This permanently deletes your profile, weight history, food logs, custom recipes, water logs, and workout history from this device.")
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

    if (showGeminiKeyDialog) {
        GeminiKeyDialog(
            hasExistingKey = state.hasGeminiKey,
            onDismiss = { showGeminiKeyDialog = false },
            onSave = { key ->
                onSaveGeminiKey(key)
                showGeminiKeyDialog = false
            }
        )
    }

    if (showUsdaKeyDialog) {
        UsdaKeyDialog(
            hasExistingKey = state.hasUsdaKey,
            onDismiss = { showUsdaKeyDialog = false },
            onSave = { key ->
                onSaveUsdaKey(key)
                showUsdaKeyDialog = false
            }
        )
    }
}

@Composable
fun UsdaKeyDialog(
    hasExistingKey: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var keyText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("USDA FoodData Central Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Optional: enter a free api.nal.usda.gov key for higher rate limits on whole-food searches (DEMO_KEY is used automatically if blank).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text(if (hasExistingKey) "Enter new key (or leave blank to clear)" else "USDA API key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(keyText) }) {
                Text(if (keyText.isBlank() && hasExistingKey) "Clear Key" else "Save Key")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ElectricExperienceScreen(
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElectricExperienceCard()
        }
    }
}

@Composable
fun ElectricExperienceCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val prefs = remember(context) { ElectricPreferences.getInstance(context) }
    val soundEngine = remember(context) { ElectricSoundEngine.getInstance(context) }
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }
    val config by prefs.config.collectAsStateWithLifecycle()
    var testBurstCount by remember { mutableIntStateOf(0) }

    BentoCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        contentPadding = 16.dp
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Electric Experience",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Electric UI, Sound & Haptics — tactile spring physics & synth audio",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = config.masterEnabled,
                    onCheckedChange = { enabled ->
                        prefs.setMasterEnabled(enabled)
                        if (enabled) {
                            soundEngine.playSnap()
                            haptics.confirm(view)
                        }
                    }
                )
            }

            HorizontalDivider(color = AstraTheme.colors.divider)

            ElectricToggleRow(
                title = "Sound Effects",
                subtitle = "Low-latency synthesized ticks, snaps & PR chimes",
                checked = config.soundEffectsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { enabled ->
                    prefs.setSoundEffectsEnabled(enabled)
                    if (enabled) soundEngine.playSnap()
                }
            )

            // Sound Volume ElectricSlider
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Sound Effects Volume",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${(config.soundVolume * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                ElectricSlider(
                    value = config.soundVolume,
                    onValueChange = { prefs.setSoundVolume(it) },
                    enabled = config.masterEnabled && config.soundEffectsEnabled,
                    playTickOnStep = true,
                    accessibilityLabel = "Sound Effects Volume"
                )
            }

            // Sound Profile Segmented Control
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Sound Profile",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                ElectricSegmentedControl(
                    options = ElectricSoundProfile.entries,
                    selectedOption = config.soundProfile,
                    optionLabel = { it.label },
                    enabled = config.masterEnabled && config.soundEffectsEnabled,
                    playFeedbackOnSelect = false,
                    onSelect = { profile ->
                        prefs.setSoundProfile(profile)
                        soundEngine.playSnap()
                        haptics.tick(view)
                    }
                )
            }

            HorizontalDivider(color = AstraTheme.colors.divider)

            ElectricToggleRow(
                title = "Tactile Haptics",
                subtitle = "Precision vibration feedback on sets, steppers & confirms",
                checked = config.hapticsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { enabled ->
                    prefs.setHapticsEnabled(enabled)
                    if (enabled) haptics.confirm(view)
                }
            )

            // Haptic Strength Segmented Control
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Vibration,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Haptic Strength",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                ElectricSegmentedControl(
                    options = HapticStrength.entries,
                    selectedOption = config.hapticIntensity,
                    optionLabel = { it.label },
                    enabled = config.masterEnabled && config.hapticsEnabled,
                    playFeedbackOnSelect = false,
                    onSelect = { strength ->
                        prefs.setHapticIntensity(strength)
                        haptics.confirm(view)
                        soundEngine.playTick()
                    }
                )
            }

            HorizontalDivider(color = AstraTheme.colors.divider)

            ElectricToggleRow(
                title = "Electric Spark Particles",
                subtitle = "Canvas spark bursts on set check, habits & PRs",
                checked = config.sparkParticlesEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setSparkParticlesEnabled(it) }
            )

            ElectricToggleRow(
                title = "Spring & Glow Animations",
                subtitle = "Bouncy scale physics and electric outer glow on press",
                checked = config.glowAndSpringPhysicsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setGlowAndSpringPhysicsEnabled(it) }
            )

            ElectricToggleRow(
                title = "PR Trophy Celebrations",
                subtitle = "Gold spark burst + achievement chime on new Personal Records",
                checked = config.prCelebrationEffectsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setPrCelebrationEffectsEnabled(it) }
            )

            HorizontalDivider(color = AstraTheme.colors.divider)

            // Interactive Preview Button with Spark Burst, Haptic Pulse & Achievement Chime
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .electricSparkBurst(
                        burstKey = testBurstCount,
                        primaryColor = AstraTheme.colors.prAccent,
                        secondaryColor = MaterialTheme.colorScheme.primary,
                        sparkCount = 12
                    )
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primary,
                    border = BorderStroke(1.dp, AstraTheme.colors.prAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .electricGlow(
                            enabled = config.effectiveGlowEnabled,
                            animated = true,
                            cornerRadius = 14.dp
                        )
                        .electricPress(
                            enabled = true,
                            glowColor = MaterialTheme.colorScheme.primary,
                            playSoundOnClick = false,
                            triggerHapticOnClick = false,
                            onClick = {
                                testBurstCount += 1
                                if (config.effectivePrCelebrationsEnabled) {
                                    haptics.prCelebration(view)
                                    soundEngine.playChime()
                                } else {
                                    haptics.confirm(view)
                                    soundEngine.playSnap()
                                }
                            }
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Test Electric Feedback",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        prefs.resetToDefaults()
                        soundEngine.playTick()
                        haptics.tick(view)
                    }
                ) {
                    Text("Reset Electric Defaults")
                }
            }
        }
    }
}

@Composable
private fun ElectricToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}
