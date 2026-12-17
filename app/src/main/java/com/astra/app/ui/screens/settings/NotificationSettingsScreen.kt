package com.astra.app.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.astra.app.data.ai.AiPreferences
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.LocalBottomDockClearance
import com.astra.app.ui.theme.tabular
import java.util.Locale

private enum class PendingReminderToggle {
    WATER,
    MEAL,
    WORKOUT,
    BEDTIME
}

@Composable
fun NotificationSettingsScreen(
    state: AstraUiState,
    onToggleHydrationReminders: (Boolean) -> Unit,
    onToggleMealReminders: (Boolean) -> Unit,
    onToggleWorkoutReminders: (Boolean) -> Unit,
    onToggleWindDownReminders: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = state.profile ?: return
    val context = LocalContext.current
    val aiPrefs = remember(context, state.activeUserId) { AiPreferences(context, state.activeUserId) }

    var mealRemindersEnabled by remember(state.activeUserId) {
        mutableStateOf(aiPrefs.isMealRemindersEnabled())
    }
    var workoutRemindersEnabled by remember(state.activeUserId) {
        mutableStateOf(aiPrefs.isWorkoutRemindersEnabled())
    }
    var pendingToggle by remember { mutableStateOf<PendingReminderToggle?>(null) }
    var permissionDeniedError by remember { mutableStateOf<String?>(null) }

    val applyReminderEnable: (PendingReminderToggle) -> Unit = { target ->
        permissionDeniedError = null
        when (target) {
            PendingReminderToggle.WATER -> onToggleHydrationReminders(true)
            PendingReminderToggle.MEAL -> {
                mealRemindersEnabled = true
                onToggleMealReminders(true)
            }
            PendingReminderToggle.WORKOUT -> {
                workoutRemindersEnabled = true
                onToggleWorkoutReminders(true)
            }
            PendingReminderToggle.BEDTIME -> onToggleWindDownReminders(true)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val pending = pendingToggle
        pendingToggle = null
        if (granted && pending != null) {
            applyReminderEnable(pending)
        } else if (!granted) {
            permissionDeniedError = "Notification permission is required to enable reminders."
        }
    }

    fun requestOrEnable(target: PendingReminderToggle, enable: Boolean, onDisable: () -> Unit) {
        if (!enable) {
            onDisable()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                applyReminderEnable(target)
            } else {
                pendingToggle = target
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            applyReminderEnable(target)
        }
    }

    val bedtimeLabel = remember(profile.windDownHour, profile.windDownMinute) {
        val h24 = profile.windDownHour.coerceIn(0, 23)
        val m = profile.windDownMinute.coerceIn(0, 59)
        val amPm = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        String.format(Locale.US, "%d:%02d %s", h12, m, amPm)
    }

    val bottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElectricTopBar(
                title = "Notifications",
                navigationIcon = {
                    ElectricIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        onClick = onBack
                    )
                }
            )
        }

        item {
            BentoCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    ReminderToggleRow(
                        title = "Water Reminders",
                        scheduleBadge = "Every 2h · 8 AM–9 PM",
                        checked = profile.hydrationRemindersEnabled,
                        onCheckedChange = { enable ->
                            requestOrEnable(PendingReminderToggle.WATER, enable) {
                                onToggleHydrationReminders(false)
                            }
                        }
                    )

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    ReminderToggleRow(
                        title = "Meal Reminders",
                        scheduleBadge = "Breakfast · Lunch · Dinner",
                        checked = mealRemindersEnabled,
                        onCheckedChange = { enable ->
                            requestOrEnable(PendingReminderToggle.MEAL, enable) {
                                mealRemindersEnabled = false
                                onToggleMealReminders(false)
                            }
                        }
                    )

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    ReminderToggleRow(
                        title = "Workout Reminders",
                        scheduleBadge = "6:00 PM daily",
                        checked = workoutRemindersEnabled,
                        onCheckedChange = { enable ->
                            requestOrEnable(PendingReminderToggle.WORKOUT, enable) {
                                workoutRemindersEnabled = false
                                onToggleWorkoutReminders(false)
                            }
                        }
                    )

                    HorizontalDivider(color = AstraTheme.colors.divider)

                    ReminderToggleRow(
                        title = "Bedtime & Wind-Down",
                        scheduleBadge = bedtimeLabel,
                        checked = profile.windDownRemindersEnabled,
                        onCheckedChange = { enable ->
                            requestOrEnable(PendingReminderToggle.BEDTIME, enable) {
                                onToggleWindDownReminders(false)
                            }
                        }
                    )
                    if (!permissionDeniedError.isNullOrBlank()) {
                        Text(
                            text = permissionDeniedError.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(
    title: String,
    scheduleBadge: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = AstraTheme.colors.recessedTrack
            ) {
                Text(
                    text = scheduleBadge,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        ElectricToggle(
            checked = checked,
            onCheckedChange = onCheckedChange,
            accessibilityLabel = title
        )
    }
}
