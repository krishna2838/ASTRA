package com.astra.app.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.AstraAiServerSetupCard
import com.astra.app.ui.components.AstraLogoMark
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.screens.GeminiKeyDialog
import com.astra.app.ui.screens.UsdaKeyDialog
import com.astra.app.ui.theme.LocalBottomDockClearance

private enum class AiCoachModeOption(val label: String, val useServer: Boolean) {
    LOCAL("Offline Local", false),
    SERVER("Custom Server", true)
}

@Composable
fun AiCoachSettingsScreen(
    state: AstraUiState,
    onAiServerStatusUpdated: (Boolean, String) -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onSaveUsdaKey: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config = remember(context, state.activeUserId) { AstraAiServerConfig.getInstance(context) }
    val settings by config.settings.collectAsStateWithLifecycle()

    var showApiKeysExpanded by rememberSaveable { mutableStateOf(false) }
    var showGeminiKeyDialog by remember { mutableStateOf(false) }
    var showUsdaKeyDialog by remember { mutableStateOf(false) }

    val selectedMode = if (settings.useSelfHostedAi) {
        AiCoachModeOption.SERVER
    } else {
        AiCoachModeOption.LOCAL
    }
    val bottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElectricTopBar(
                title = "AI Coach",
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
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AstraLogoMark(size = 20.dp)
                        Text(
                            text = "Coach Mode",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    ElectricSegmentedControl(
                        options = AiCoachModeOption.entries,
                        selectedOption = selectedMode,
                        optionLabel = { it.label },
                        onSelect = { mode ->
                            config.setUseSelfHostedAi(mode.useServer)
                        }
                    )
                }
            }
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
                            Text("Optional API Keys", style = MaterialTheme.typography.titleMedium)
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
                                    "Gemini Key (${state.geminiApiKeyMasked})"
                                } else {
                                    "Add Gemini Key"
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
                                    "USDA Food Key (${state.usdaApiKeyMasked})"
                                } else {
                                    "Add USDA Food Key"
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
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
