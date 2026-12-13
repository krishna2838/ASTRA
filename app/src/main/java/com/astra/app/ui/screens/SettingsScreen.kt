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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextOverflow
import com.astra.app.data.ai.AiPreferences
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.theme.tabular
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.astra.app.media.MusicPreferences
import com.astra.app.media.MusicProvider
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AppearanceThemeGallery
import com.astra.app.ui.components.AstraAiServerSetupCard
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.WorkoutMusicPlayerSettingsCard
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.electric.HapticStrength
import com.astra.app.ui.electric.electricPress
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
    onCustomThemeChange: (String?) -> Unit = {},
    onToggleHydrationReminders: (Boolean) -> Unit,
    onToggleWindDownReminders: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (suspend (String) -> Result<String>)? = null,
    onExportCsv: suspend () -> String,
    onSaveGeminiKey: (String) -> Unit,
    onSaveUsdaKey: (String) -> Unit,
    onToggleMiniPlayer: (Boolean) -> Unit,
    onSelectMusicProvider: (MusicProvider) -> Unit = {},
    onAiServerStatusUpdated: (Boolean, String) -> Unit = { _, _ -> },
    onOpenChangelog: () -> Unit,
    onWipeAllData: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val aiPrefs = remember(context) { AiPreferences(context) }
    var mealRemindersEnabled by remember { mutableStateOf(aiPrefs.isMealRemindersEnabled()) }
    var workoutRemindersEnabled by remember { mutableStateOf(aiPrefs.isWorkoutRemindersEnabled()) }
    var showApiKeysExpanded by rememberSaveable { mutableStateOf(false) }
    var importFeedback by remember { mutableStateOf<String?>(null) }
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

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && onImportJson != null) {
            scope.launch {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }
                if (raw.isNullOrBlank()) {
                    importFeedback = "Could not read selected backup file."
                } else {
                    val result = onImportJson(raw)
                    importFeedback = result.getOrElse { it.message ?: "Invalid backup JSON" }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElectricTopBar(
                title = "Settings",
                subtitle = "Local-first configuration • No data leaves your device without your consent",
                navigationIcon = if (onBack != null) {
                    {
                        ElectricIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            onClick = onBack
                        )
                    }
                } else null
            )
        }

        // Section 1: Appearance & Feel
        item {
            SectionHeader(title = "Appearance & Feel")
        }
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Theme", style = MaterialTheme.typography.titleMedium)
                    AppearanceThemeGallery(
                        currentThemeMode = profile.themeMode,
                        currentCustomThemeId = state.customThemeId,
                        onSelectStandardMode = { mode ->
                            onCustomThemeChange(null)
                            onThemeModeChange(mode)
                        },
                        onSelectCustomTheme = { id -> onCustomThemeChange(id) }
                    )
                    HorizontalDivider(color = AstraTheme.colors.divider)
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
                        ElectricToggle(
                            checked = state.miniPlayerEnabled,
                            onCheckedChange = onToggleMiniPlayer,
                            accessibilityLabel = "In-App Music Mini-Player"
                        )
                    }
                }
            }
        }
        item {
            ElectricExperienceCard()
        }

        // Section 2: Integrations
        item {
            SectionHeader(title = "Integrations")
        }
        item {
            val musicPrefs = remember(context) { MusicPreferences.getInstance(context) }
            val persistedProvider by musicPrefs.preferredProvider.collectAsStateWithLifecycle()
            val activeMusicProvider = MusicProvider.fromPackageName(state.preferredMusicPackage)
                ?: persistedProvider
            WorkoutMusicPlayerSettingsCard(
                preferredProvider = activeMusicProvider,
                onSelectProvider = { provider ->
                    musicPrefs.setPreferredProvider(provider)
                    onSelectMusicProvider(provider)
                }
            )
        }

        // Section 3: Notifications & Reminders
        item {
            SectionHeader(title = "Notifications & Reminders")
        }
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Water Reminders", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Every 2 hrs check-ins (8 AM – 9 PM)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricToggle(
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
                            },
                            accessibilityLabel = "Water Reminders"
                        )
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Meal Logging Reminders", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Gentle nudge if breakfast, lunch, or dinner is missed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricToggle(
                            checked = mealRemindersEnabled,
                            onCheckedChange = { enabled ->
                                mealRemindersEnabled = enabled
                                aiPrefs.setMealRemindersEnabled(enabled)
                            },
                            accessibilityLabel = "Meal Logging Reminders"
                        )
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Workout Reminders", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Daily training cue on scheduled routine days",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricToggle(
                            checked = workoutRemindersEnabled,
                            onCheckedChange = { enabled ->
                                workoutRemindersEnabled = enabled
                                aiPrefs.setWorkoutRemindersEnabled(enabled)
                            },
                            accessibilityLabel = "Workout Reminders"
                        )
                    }

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Bedtime & Wind-Down", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Daily 10:00 PM reminder to wind down for sleep",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricToggle(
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
                            },
                            accessibilityLabel = "Bedtime & Wind-Down"
                        )
                    }
                }
            }
        }

        // Section 4: AI Coach (Collapsed by default with Offline Local Mode active)
        item {
            SectionHeader(title = "AI Coach")
        }
        item {
            AstraAiServerSetupCard(onServerStatusUpdated = onAiServerStatusUpdated)
        }
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showApiKeysExpanded = !showApiKeysExpanded },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text("Optional Cloud API Keys", style = MaterialTheme.typography.titleMedium)
                        }
                        Icon(
                            imageVector = if (showApiKeysExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (showApiKeysExpanded) "Collapse API keys" else "Expand API keys",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (showApiKeysExpanded) {
                        OutlinedButton(
                            onClick = { showGeminiKeyDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (state.hasGeminiKey) {
                                    "Gemini AI Key (${state.geminiApiKeyMasked}) — Change / Clear"
                                } else {
                                    "Configure Gemini AI Key (Optional)"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = { showUsdaKeyDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (state.hasUsdaKey) {
                                    "USDA Food API Key (${state.usdaApiKeyMasked}) — Change / Clear"
                                } else {
                                    "Configure USDA Food API Key (Optional)"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Section 5: Data, Backup & Privacy
        item {
            SectionHeader(title = "Data, Backup & Privacy")
        }
        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                    if (onImportJson != null) {
                        OutlinedButton(
                            onClick = { importBackupLauncher.launch(arrayOf("application/json", "text/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null)
                            Text(" Import Backup (JSON)")
                        }
                    }

                    if (importFeedback != null) {
                        Text(
                            text = importFeedback!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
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
                        onClick = onOpenChangelog,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.NewReleases, contentDescription = null)
                        Text(" What's New / Changelog (v0.5.0)")
                    }

                    OutlinedButton(
                        onClick = { showWipeConfirm = true },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.DeleteForever,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                        Text(
                            " Delete All Personal Data",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    if (showWipeConfirm) {
        ElectricDialog(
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
    ElectricDialog(
        onDismissRequest = onDismiss,
        title = { Text("USDA FoodData Central Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Optional: enter a free api.nal.usda.gov key for higher rate limits on whole-food searches (DEMO_KEY is used automatically if blank).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ElectricTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text(if (hasExistingKey) "Enter new key (or leave blank to clear)" else "USDA API key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            ElectricButton(
                text = if (keyText.isBlank() && hasExistingKey) "Clear Key" else "Save Key",
                onClick = { onSave(keyText) },
                primaryAccent = true
            )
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
                            text = "Electric UI & Haptics — visual lightning sparks & tactile haptics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                ElectricToggle(
                    checked = config.masterEnabled,
                    onCheckedChange = { enabled ->
                        prefs.setMasterEnabled(enabled)
                        if (enabled) {
                            haptics.confirm(view)
                        }
                    },
                    accessibilityLabel = "Electric Experience"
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
                    }
                )
            }

            HorizontalDivider(color = AstraTheme.colors.divider)

            ElectricToggleRow(
                title = "Visual Electric Lightning & Spark Particles",
                subtitle = "Jagged perimeter lightning arcs and spark streaks on tap & PRs",
                checked = config.sparkParticlesEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setSparkParticlesEnabled(it) }
            )

            ElectricToggleRow(
                title = "Visual Electric Glow & Spring Physics",
                subtitle = "Keycap recoil physics and luminous electric border glow",
                checked = config.glowAndSpringPhysicsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setGlowAndSpringPhysicsEnabled(it) }
            )

            ElectricToggleRow(
                title = "PR Trophy Celebrations",
                subtitle = "Gold spark burst & heavy haptic pulse on new Personal Records",
                checked = config.prCelebrationEffectsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setPrCelebrationEffectsEnabled(it) }
            )

            HorizontalDivider(color = AstraTheme.colors.divider)

            // Interactive Preview Button with Jagged Lightning Burst, Spark Streaks & Haptic Pulse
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
                    .electricLightningBurst(
                        triggerKey = testBurstCount,
                        cornerRadius = 14.dp,
                        sparkCount = 12,
                        playZapSound = false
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
                            } else {
                                haptics.confirm(view)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        prefs.resetToDefaults()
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
    val context = LocalContext.current
    val view = LocalView.current
    val haptics = remember(context) { ElectricHaptics.getInstance(context) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                haptics.tick(view)
                onCheckedChange(!checked)
            },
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
        ElectricToggle(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            accessibilityLabel = title
        )
    }
}
