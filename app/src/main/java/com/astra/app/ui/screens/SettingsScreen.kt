package com.astra.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.astra.app.data.model.ThemeMode
import com.astra.app.ui.AstraUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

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
            text = { Text("This permanently deletes your profile, weight history, food logs, custom recipes, water logs, and workout history from this device.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onWipeAllData()
                        showWipeConfirm = false
                    }
                ) { Text("Delete Everything") }
            },
            dismissButton = {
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
private fun UsdaKeyDialog(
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
