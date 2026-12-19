package com.astra.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.astra.app.media.MusicPreferences
import com.astra.app.media.MusicProvider
import com.astra.app.ui.AstraUiState
import com.astra.app.ui.components.BentoCard
import com.astra.app.ui.components.WorkoutMusicPlayerSettingsCard
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricToggle
import com.astra.app.ui.electric.ElectricTopBar
import com.astra.app.ui.theme.LocalBottomDockClearance

@Composable
fun MusicSettingsScreen(
    state: AstraUiState,
    onToggleMiniPlayer: (Boolean) -> Unit,
    onSelectMusicProvider: (MusicProvider) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val musicPrefs = remember(context, state.activeUserId) { MusicPreferences.getInstance(context) }
    val persistedProvider by musicPrefs.preferredProvider.collectAsStateWithLifecycle()
    val activeMusicProvider = MusicProvider.fromPackageName(state.preferredMusicPackage)
        ?: persistedProvider
    val bottomPadding = (LocalBottomDockClearance.current + 12.dp).coerceAtLeast(96.dp)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElectricTopBar(
                title = "Workout Music",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Workout Music Mini-Player",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (state.miniPlayerEnabled) "On" else "Off",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    ElectricToggle(
                        checked = state.miniPlayerEnabled,
                        onCheckedChange = onToggleMiniPlayer,
                        accessibilityLabel = "Workout Music Mini-Player"
                    )
                }
            }
        }

        item {
            WorkoutMusicPlayerSettingsCard(
                preferredProvider = activeMusicProvider,
                onSelectProvider = { provider ->
                    musicPrefs.setPreferredProvider(provider)
                    onSelectMusicProvider(provider)
                }
            )
        }
    }
}
