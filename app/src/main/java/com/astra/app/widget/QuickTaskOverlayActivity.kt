package com.astra.app.widget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.remote.CloudSyncManager
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.model.TaskNaturalParser
import com.astra.app.data.model.TaskPriority
import com.astra.app.data.model.ThemeMode
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.ui.electric.AstraSegmentedPicker
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.worker.TaskReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class QuickTaskOverlayActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserSessionManager.ensureInitialized(applicationContext)
        val prefs = UserSessionManager.scopedPrefs(applicationContext, "astra_prefs")
        val mode = runCatching {
            ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.LIGHT.name) ?: ThemeMode.LIGHT.name)
        }.getOrDefault(ThemeMode.LIGHT)
        val customThemeId = prefs.getString("custom_theme_id", null)

        setContent {
            AstraTheme(
                themeMode = mode,
                customThemeId = customThemeId
            ) {
                QuickTaskOverlayCard(
                    onSave = { title, priority, dueEpochDay, dueMinuteOfDay ->
                        val appContext = applicationContext
                        UserSessionManager.ensureInitialized(appContext)
                        val userId = UserSessionManager.getActiveUserId(appContext)
                        val db = AstraDatabase.getInstance(appContext, userId)
                        val now = System.currentTimeMillis()
                        val reminderAt = com.astra.app.data.model.PlannerDateTime.computeReminderAtMillis(
                            dueEpochDay = dueEpochDay,
                            dueMinuteOfDay = dueMinuteOfDay,
                            offsetMinutes = 0
                        )
                        val insertedId = db.productivityDao().insertTask(
                            TaskEntity(
                                title = title.trim(),
                                priority = priority,
                                dueEpochDay = dueEpochDay,
                                dueMinuteOfDay = dueMinuteOfDay,
                                reminderOffsetMinutes = if (reminderAt != null) 0 else null,
                                reminderAtMillis = reminderAt,
                                createdAt = now
                            )
                        )
                        val saved = db.productivityDao().getTaskByIdOnce(insertedId)
                        if (saved != null) {
                            TaskReminderScheduler.scheduleOrCancelForTask(appContext, saved)
                        }
                        CloudSyncManager.scheduleDebouncedPush(appContext, userId, AstraRepository(db))
                        PlannerWidgetUpdater.refreshAll(appContext)
                        finish()
                    },
                    onDismiss = { finish() }
                )
            }
        }
    }
}

@Composable
private fun QuickTaskOverlayCard(
    onSave: suspend (String, TaskPriority, Long?, Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val today = LocalDate.now()
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    var title by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var dayChoice by remember { mutableStateOf<Long?>(today.toEpochDay()) }
    var saving by remember { mutableStateOf(false) }

    val parsed = remember(title) { TaskNaturalParser.parse(title, referenceDate = today) }
    LaunchedEffect(parsed.inferredEpochDay) {
        if (parsed.inferredEpochDay != null) {
            dayChoice = parsed.inferredEpochDay
        }
    }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, AstraTheme.colors.cardBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Quick Task",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    if (title.isEmpty()) {
                        Text(
                            text = "What needs to get done?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(AstraTheme.colors.accentPrimary),
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }

                if (parsed.summaryLabel.isNotBlank()) {
                    Text(
                        text = "Detected: ${parsed.summaryLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstraTheme.colors.accentPrimary
                    )
                }

                val dayIdx = when (dayChoice) {
                    today.toEpochDay() -> 0
                    today.plusDays(1).toEpochDay() -> 1
                    null -> 2
                    else -> null
                }
                AstraSegmentedPicker(
                    options = listOf(0, 1, 2),
                    selectedOption = dayIdx,
                    optionLabel = { idx ->
                        when (idx) {
                            0 -> "Today"
                            1 -> "Tomorrow"
                            else -> "No Date"
                        }
                    },
                    onSelect = { idx ->
                        dayChoice = when (idx) {
                            0 -> today.toEpochDay()
                            1 -> today.plusDays(1).toEpochDay()
                            else -> null
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                AstraSegmentedPicker(
                    options = TaskPriority.entries,
                    selectedOption = priority,
                    optionLabel = { it.label },
                    optionTint = { prio ->
                        when (prio) {
                            TaskPriority.HIGH -> Color(0xFFEF4444)
                            TaskPriority.MEDIUM -> Color(0xFFF59E0B)
                            TaskPriority.LOW -> null
                        }
                    },
                    onSelect = { priority = it },
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = AstraTheme.colors.divider)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, enabled = !saving) {
                        Text("Cancel")
                    }
                    ElectricButton(
                        text = if (saving) "Saving..." else "Add Task",
                        primaryAccent = true,
                        enabled = !saving && title.trim().isNotEmpty(),
                        onClick = {
                            if (!saving && title.trim().isNotEmpty()) {
                                saving = true
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        onSave(title, priority, dayChoice, parsed.inferredMinuteOfDay)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
