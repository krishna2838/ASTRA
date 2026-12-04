package com.astra.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import com.astra.app.ui.components.BentoCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.astra.app.data.ai.SmartCoachEngine
import com.astra.app.data.local.entity.FoodItemEntity
import com.astra.app.data.model.MealType
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.PrimaryActionButton
import com.astra.app.ui.theme.AstraTheme
import kotlin.math.max
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiCoachScreen(
    state: AstraUiState,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onSaveApiKey: (String) -> Unit,
    onQuickLogSuggestedFood: (FoodItemEntity, MealType) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    var showKeyDialog by remember { mutableStateOf(false) }

    val targets = state.targets
    val remCal = max(0, (targets?.calorieTarget ?: 2000) - state.totalCalories)
    val remProtein = max(0.0, (targets?.proteinTargetG ?: 120) - state.totalProteinG)
    val smartSuggestions = remember(remCal, remProtein, state.foodCatalog) {
        SmartCoachEngine.suggestSmartMeals(remCal, remProtein, state.foodCatalog)
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Coach Header & Mode Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("ASTRA AI Coach", style = MaterialTheme.typography.headlineMedium)
                        }
                        Text(
                            text = if (state.hasGeminiKey) {
                                "Gemini 2.5 Flash connected (${state.geminiApiKeyMasked})"
                            } else {
                                "Offline Smart Mode • Add Gemini key for cloud AI"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row {
                        IconButton(onClick = { showKeyDialog = true }) {
                            Icon(Icons.Default.Key, contentDescription = "Configure Gemini API key")
                        }
                        if (state.aiMessages.isNotEmpty()) {
                            IconButton(onClick = onClearChat) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear chat")
                            }
                        }
                    }
                }
            }

            // Actionable 1-Tap Setup Banner when Gemini API key is not configured
            if (!state.hasGeminiKey) {
                item {
                    BentoCard(
                        containerColor = AstraTheme.colors.aiNudgeBackground,
                        borderColor = AstraTheme.colors.aiNudgeBorder,
                        cornerRadius = 16.dp,
                        contentPadding = 16.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Gemini AI Key Not Set — Local Smart Coach Active",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AstraTheme.colors.aiNudgeContent
                            )
                            Text(
                                text = "You already get deterministic offline recommendations from SmartCoachEngine. Add your Gemini API key in 1 tap to unlock Gemini 2.5 Flash cloud coaching.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PrimaryActionButton(
                                text = "Add Gemini Key",
                                leadingIcon = Icons.Default.Key,
                                onClick = { showKeyDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // Smart Macro-Budget Meal Suggestions
            item {
                BentoCard(
                    cornerRadius = 20.dp,
                    contentPadding = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Smart Picks for Today ($remCal kcal & ${remProtein.roundToInt()}g protein left)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        smartSuggestions.forEach { food ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(food.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${food.servingLabel} • ${food.calories} kcal • ${food.proteinG}g protein",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { onQuickLogSuggestedFood(food, MealType.SNACK) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("+ Log")
                                }
                            }
                        }
                    }
                }
            }

            // Quick Prompt Chips
            item {
                val quickPrompts = listOf(
                    "What should I eat to hit today's protein goal?",
                    "20-min home workout when sore from leg day",
                    "How is my sleep and recovery trending?"
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    quickPrompts.forEach { prompt ->
                        AssistChip(
                            onClick = { onSendPrompt(prompt) },
                            label = { Text(prompt) }
                        )
                    }
                }
            }

            // Chat History
            items(state.aiMessages, key = { it.id }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (!isUser && msg.sourceLabel.isNotBlank()) {
                                Text(
                                    text = msg.sourceLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            if (state.aiBusy) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Thinking...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Bottom Chat Input Bar
        Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask about meals, workouts, recovery...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (input.isNotBlank()) {
                            onSendPrompt(input)
                            input = ""
                        }
                    },
                    enabled = !state.aiBusy && input.isNotBlank()
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                }
            }
        }
    }

    if (showKeyDialog) {
        GeminiKeyDialog(
            hasExistingKey = state.hasGeminiKey,
            onDismiss = { showKeyDialog = false },
            onSave = { key ->
                onSaveApiKey(key)
                showKeyDialog = false
            }
        )
    }
}

@Composable
fun GeminiKeyDialog(
    hasExistingKey: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var keyText by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gemini API Key") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Optional: add your Gemini API key to enable live AI coaching, Gemini food-photo recognition, and LLM meal parsing. Stored privately on-device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = keyText,
                    onValueChange = { keyText = it },
                    label = { Text(if (hasExistingKey) "Enter new key (or leave blank to clear)" else "AIza...") },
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
