package com.astra.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.data.ai.AstraAiClient
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.ai.AstraServerHealth
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.theme.AstraTheme
import kotlinx.coroutines.launch

/**
 * Shared Electric setup card for the self-hosted ASTRA AI Brain Server URL.
 * Collapsed by default with Offline Local Mode active so no unfinished server errors appear
 * during normal offline use.
 */
@Composable
fun AstraAiServerSetupCard(
    onServerStatusUpdated: (Boolean, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val config = remember(context) { AstraAiServerConfig.getInstance(context) }
    val settings by config.settings.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var expanded by rememberSaveable { mutableStateOf(false) }
    var urlDraft by remember(settings.serverBaseUrl) { mutableStateOf(settings.serverBaseUrl) }
    var testing by remember { mutableStateOf(false) }
    var lastHealth by remember { mutableStateOf<AstraServerHealth?>(null) }

    val statusDotColor: Color
    val statusLabel: String
    when {
        !settings.useSelfHostedAi || lastHealth == null -> {
            statusDotColor = AstraTheme.colors.accentPrimary
            statusLabel = "Offline Local Mode"
        }
        lastHealth?.reachable == true && lastHealth?.ollamaReachable == true -> {
            statusDotColor = Color(0xFF22C55E)
            val model = lastHealth?.activeModel.orEmpty().ifBlank { "Ollama" }
            statusLabel = "Online · $model"
        }
        lastHealth?.reachable == true -> {
            statusDotColor = Color(0xFFF59E0B)
            statusLabel = "Server Up (Ollama Off)"
        }
        else -> {
            statusDotColor = AstraTheme.colors.textTertiary
            statusLabel = "Offline Local Mode"
        }
    }

    BentoCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable { expanded = !expanded }
                    .semantics {
                        contentDescription = if (expanded) "Collapse AI Coach server settings" else "Expand AI Coach server settings"
                    },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Dns,
                        contentDescription = null,
                        tint = AstraTheme.colors.accentPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "ASTRA AI Coach",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "On-device SmartCoachEngine · Optional server",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AstraTheme.colors.recessedTrack,
                        border = BorderStroke(1.dp, statusDotColor.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(statusDotColor)
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Use Self-Hosted ASTRA AI",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Falls back to Offline Local Mode automatically",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        ElectricToggle(
                            checked = settings.useSelfHostedAi,
                            onCheckedChange = { config.setUseSelfHostedAi(it) },
                            accessibilityLabel = "Use Self-Hosted ASTRA AI"
                        )
                    }

                    ElectricTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it },
                        label = { Text("Server URL") },
                        placeholder = { Text("https://tunnel.trycloudflare.com or http://192.168.1.x:8000") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ElectricButton(
                            text = "Save URL",
                            onClick = { config.setServerBaseUrl(urlDraft) },
                            enabled = urlDraft.isNotBlank() && !testing,
                            modifier = Modifier.weight(1f)
                        )
                        ElectricButton(
                            text = if (testing) "Testing..." else "Test Connection",
                            icon = Icons.Default.CloudDone,
                            primaryAccent = true,
                            enabled = urlDraft.isNotBlank() && !testing,
                            onClick = {
                                config.setServerBaseUrl(urlDraft)
                                testing = true
                                scope.launch {
                                    val res = AstraAiClient.checkHealth(urlDraft)
                                    if (res.reachable && res.ollamaReachable) {
                                        config.setServerBaseUrl(urlDraft)
                                    }
                                    lastHealth = res
                                    testing = false
                                    onServerStatusUpdated(
                                        res.reachable && res.ollamaReachable,
                                        res.activeModel
                                    )
                                }
                            },
                            modifier = Modifier.weight(1.3f)
                        )
                    }

                    if (testing) {
                        ElectricSpinner(label = "Checking /health...")
                    } else if (lastHealth != null) {
                        val h = lastHealth!!
                        val detail = when {
                            h.reachable && h.ollamaReachable ->
                                "Connected to ${h.activeModel} (${h.memoryCount} memories stored)"
                            h.reachable ->
                                "FastAPI server reachable, but Ollama is not responding"
                            else ->
                                "Server unreachable — Offline Local Mode remains active"
                        }
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (h.reachable && h.ollamaReachable) {
                                AstraTheme.colors.success
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}
