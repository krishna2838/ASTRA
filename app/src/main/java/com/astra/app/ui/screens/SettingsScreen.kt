package com.astra.app.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.data.ai.AiPreferences
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.remote.AuthState
import com.astra.app.data.remote.CloudSyncManager
import com.astra.app.media.MusicPreferences
import com.astra.app.media.MusicProvider
import com.astra.app.data.wellness.HealthConnectAvailability
import com.astra.app.data.wellness.HealthConnectSyncState
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AccountSessionCard
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.SectionHeader
import com.astra.app.ui.components.SettingsListRow
import com.astra.app.ui.effects.electricGlow
import com.astra.app.ui.effects.electricLightningBurst
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricDialog
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricHoldButton
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.electric.HapticStrength
import com.astra.app.ui.electric.electricPress
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.AstraThemeRegistry
import com.astra.app.ui.theme.LocalBottomDockClearance

/**
 * Compact modular Settings hub routing to dedicated Appearance, Music, AI Coach, Notifications,
 * and Units & Data sub-screens.
 */
@Suppress("UNUSED_PARAMETER")
@Composable
fun SettingsScreen(
    state: AstraUiState,
    authState: AuthState = AuthState.Guest,
    onSignInWithGoogle: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onCustomThemeChange: (String?) -> Unit = {},
    onToggleHydrationReminders: (Boolean) -> Unit = {},
    onToggleWindDownReminders: (Boolean) -> Unit = {},
    onExportJson: suspend () -> String = { "{}" },
    onImportJson: (suspend (String) -> Result<String>)? = null,
    onExportCsv: suspend () -> String = { "" },
    onSaveGeminiKey: (String) -> Unit = {},
    onSaveUsdaKey: (String) -> Unit = {},
    onToggleMiniPlayer: (Boolean) -> Unit = {},
    onSelectMusicProvider: (MusicProvider) -> Unit = {},
    onAiServerStatusUpdated: (Boolean, String) -> Unit = { _, _ -> },
    onOpenChangelog: () -> Unit = {},
    onWipeAllData: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenMusic: () -> Unit = {},
    onOpenAiCoach: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenDataAndUnits: () -> Unit = {},
    onOpenPdfReports: () -> Unit = {},
    healthConnectState: HealthConnectSyncState = HealthConnectSyncState(),
    onConnectHealthConnect: () -> Unit = {},
    onSyncHealthConnect: () -> Unit = {},
    onDeleteAccountAndData: ((onComplete: (Result<String>) -> Unit) -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val context = LocalContext.current
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    val aiPrefs = remember(context, state.activeUserId) { AiPreferences(context, state.activeUserId) }
    val musicPrefs = remember(context, state.activeUserId) { MusicPreferences.getInstance(context) }
    val aiServerConfig = remember(context, state.activeUserId) { AstraAiServerConfig.getInstance(context) }

    val persistedProvider by musicPrefs.preferredProvider.collectAsStateWithLifecycle()
    val aiServerSettings by aiServerConfig.settings.collectAsStateWithLifecycle()
    val cloudSyncStatus by CloudSyncManager.syncState.collectAsStateWithLifecycle()

    val activeMusicProvider = MusicProvider.fromPackageName(state.preferredMusicPackage)
        ?: persistedProvider

    val activeThemeName = remember(state.customThemeId, profile.themeMode) {
        AstraThemeRegistry.findById(state.customThemeId)?.name
            ?: when (profile.themeMode) {
                ThemeMode.DARK -> "Obsidian Electric"
                ThemeMode.LIGHT -> "Editorial Bento"
                ThemeMode.SYSTEM -> "System"
            }
    }

    val activeReminderCount = remember(
        profile.hydrationRemindersEnabled,
        profile.windDownRemindersEnabled,
        state.activeUserId,
        cloudSyncStatus
    ) {
        var count = 0
        if (profile.hydrationRemindersEnabled) count++
        if (aiPrefs.isMealRemindersEnabled()) count++
        if (aiPrefs.isWorkoutRemindersEnabled()) count++
        if (profile.windDownRemindersEnabled) count++
        count
    }

    val aiStatusSubtitle = when {
        state.aiConnectionOnline == true && aiServerSettings.useSelfHostedAi ->
            state.aiActiveModel.ifBlank { "Server Online" }
        aiServerSettings.useSelfHostedAi -> "Offline Local Mode"
        else -> "Offline Local Mode"
    }

    val listBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = listBottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElectricTopBar(
                title = "Settings",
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

        item {
            SectionHeader(title = "Account")
        }

        item {
            AccountSessionCard(
                authState = authState,
                activeUserId = state.activeUserId,
                onSignInWithGoogle = onSignInWithGoogle,
                onSignOut = onSignOut,
                cloudSyncStatus = cloudSyncStatus
            )
        }

        if (onDeleteAccountAndData != null) {
            item {
                BentoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = 0.dp
                ) {
                    SettingsListRow(
                        icon = Icons.Default.DeleteForever,
                        label = "Delete Account & Data",
                        subtitle = if (authState is AuthState.Authenticated) {
                            "Permanently delete cloud & local account data"
                        } else {
                            "Erase all local data and start fresh"
                        },
                        onClick = { showDeleteAccountConfirm = true }
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Preferences")
        }

        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 0.dp
            ) {
                SettingsListRow(
                    icon = Icons.Default.Palette,
                    label = "Appearance & Electric",
                    subtitle = activeThemeName,
                    onClick = onOpenAppearance
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                SettingsListRow(
                    icon = Icons.Default.MusicNote,
                    label = "Workout Music",
                    subtitle = if (activeMusicProvider == MusicProvider.YOUTUBE_MUSIC) {
                        "YouTube Music"
                    } else {
                        activeMusicProvider.displayName
                    },
                    onClick = onOpenMusic
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                val hcSubtitle = when {
                    healthConnectState.hasPermissions && healthConnectState.lastSyncedAtMillis > 0L -> {
                        val timeStr = java.time.Instant.ofEpochMilli(healthConnectState.lastSyncedAtMillis)
                            .atZone(java.time.ZoneId.systemDefault())
                            .format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a", java.util.Locale.US))
                        "Connected · Synced $timeStr"
                    }
                    healthConnectState.hasPermissions -> "Connected · Sync Now"
                    healthConnectState.availability == HealthConnectAvailability.UPDATE_REQUIRED -> "Update Health Connect"
                    healthConnectState.availability == HealthConnectAvailability.UNAVAILABLE -> "Not available on this device"
                    else -> "Connect Health Connect"
                }
                SettingsListRow(
                    icon = Icons.Default.FavoriteBorder,
                    label = "Health Connect",
                    subtitle = hcSubtitle,
                    onClick = {
                        if (healthConnectState.hasPermissions) {
                            onSyncHealthConnect()
                        } else {
                            onConnectHealthConnect()
                        }
                    }
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                SettingsListRow(
                    leadingContent = { AstraLogoMark(size = 20.dp) },
                    label = "ASTRA AI",
                    subtitle = aiStatusSubtitle,
                    onClick = onOpenAiCoach
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                SettingsListRow(
                    icon = Icons.Default.Notifications,
                    label = "Notifications & Reminders",
                    subtitle = if (activeReminderCount == 0) "Off" else "$activeReminderCount active",
                    onClick = onOpenNotifications
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                SettingsListRow(
                    icon = Icons.Default.PictureAsPdf,
                    label = "PDF Reports",
                    onClick = onOpenPdfReports
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                SettingsListRow(
                    icon = Icons.Default.Storage,
                    label = "Units, Backup & Data",
                    subtitle = "${state.weightUnit.label} · ${state.heightUnit.label}",
                    onClick = onOpenDataAndUnits
                )
            }
        }

        item {
            SectionHeader(title = "About & Legal")
        }

        item {
            BentoCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 0.dp
            ) {
                SettingsListRow(
                    icon = Icons.Default.Policy,
                    label = "Privacy Policy",
                    subtitle = "How ASTRA handles fitness and sync data",
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://astra-web-mu-three.vercel.app/privacy"))
                            )
                        }.onFailure {
                            Toast.makeText(context, "No browser app available.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                SettingsListRow(
                    icon = Icons.Default.DeleteOutline,
                    label = "Request Account Deletion Online",
                    subtitle = "Open web account deletion page",
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse("https://astra-web-mu-three.vercel.app/delete-account"))
                            )
                        }.onFailure {
                            Toast.makeText(context, "No browser app available.", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                HorizontalDivider(color = AstraTheme.colors.divider)
                Text(
                    text = "ASTRA is for general fitness and wellness tracking only and is not a medical device. It does not diagnose, treat, cure, or prevent any medical condition.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }

    if (showDeleteAccountConfirm && onDeleteAccountAndData != null) {
        ElectricDialog(
            onDismissRequest = { if (!isDeletingAccount) showDeleteAccountConfirm = false },
            title = { Text("Delete Account & Data?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (authState is AuthState.Authenticated) {
                            "This permanently deletes your cloud backup, live playback state, uploaded workout photos, and all local workouts, nutrition logs, wellness history, tasks, and preferences on this device."
                        } else {
                            "This permanently erases your local Guest profile, workouts, nutrition logs, wellness history, tasks, and preferences on this device."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    ElectricHoldButton(
                        label = if (isDeletingAccount) "Deleting..." else "Hold to Delete Account & Data",
                        enabled = !isDeletingAccount,
                        onConfirmed = {
                            if (isDeletingAccount) return@ElectricHoldButton
                            isDeletingAccount = true
                            onDeleteAccountAndData { res ->
                                isDeletingAccount = false
                                showDeleteAccountConfirm = false
                                val msg = res.getOrElse { it.message ?: "Could not finish account deletion." }
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { showDeleteAccountConfirm = false }
                ) {
                    Text("Cancel")
                }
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
                    text = "Optional api.nal.usda.gov key for higher search rate limits.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ElectricTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text(if (hasExistingKey) "New key (blank to clear)" else "USDA API key") },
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
    val expBottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = expBottomPadding),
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
                    Text(
                        text = "Electric Experience",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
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
                checked = config.hapticsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { enabled ->
                    prefs.setHapticsEnabled(enabled)
                    if (enabled) haptics.confirm(view)
                }
            )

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
                checked = config.sparkParticlesEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setSparkParticlesEnabled(it) }
            )

            ElectricToggleRow(
                title = "Visual Electric Glow & Spring Physics",
                checked = config.glowAndSpringPhysicsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setGlowAndSpringPhysicsEnabled(it) }
            )

            ElectricToggleRow(
                title = "PR Trophy Celebrations",
                checked = config.prCelebrationEffectsEnabled,
                enabled = config.masterEnabled,
                onCheckedChange = { prefs.setPrCelebrationEffectsEnabled(it) }
            )

            HorizontalDivider(color = AstraTheme.colors.divider)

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
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(8.dp))
        ElectricToggle(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            accessibilityLabel = title
        )
    }
}
