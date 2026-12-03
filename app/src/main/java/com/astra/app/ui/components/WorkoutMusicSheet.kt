package com.astra.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.media.MusicLaunchOutcome
import com.astra.app.media.MusicProvider
import com.astra.app.media.NowPlayingState
import com.astra.app.media.ProviderLauncher
import com.astra.app.ui.theme.AstraTheme

/**
 * Bottom sheet for opening Spotify or YouTube Music during (or right before) a workout,
 * independent of notification access or mini-player visibility.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutMusicSheet(
    nowPlaying: NowPlayingState,
    preferredProvider: MusicProvider?,
    rememberProviderChoice: Boolean,
    onSelectProvider: (MusicProvider) -> Unit,
    onToggleRememberChoice: (Boolean) -> Unit,
    onClearRememberedProvider: () -> Unit,
    onSwitchActiveSessionPackage: (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onGrantNotificationAccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val launcher = remember(context) { ProviderLauncher(context) }
    val spotifyInstalled = remember(context) { launcher.isInstalled(MusicProvider.SPOTIFY) }
    val ytMusicInstalled = remember(context) { launcher.isInstalled(MusicProvider.YOUTUBE_MUSIC) }

    var missingProvider by remember { mutableStateOf<MusicProvider?>(null) }
    var launchFeedback by remember { mutableStateOf<String?>(null) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun handleProviderTap(provider: MusicProvider) {
        onSelectProvider(provider)
        launchFeedback = null
        when (val result = launcher.launchProvider(provider)) {
            is MusicLaunchOutcome.LaunchedApp -> {
                missingProvider = null
                onDismiss()
            }
            is MusicLaunchOutcome.NotInstalled -> {
                missingProvider = provider
            }
            is MusicLaunchOutcome.NoHandler -> {
                launchFeedback = result.reason
            }
            else -> Unit
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Workout Music",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Open your player and return anytime without losing your session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Optional remembered provider quick launch
            if (rememberProviderChoice && preferredProvider != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Remembered: ${preferredProvider.displayName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            TextButton(
                                onClick = onClearRememberedProvider,
                                modifier = Modifier.padding(0.dp)
                            ) {
                                Text("Reset preference")
                            }
                        }
                        Button(onClick = { handleProviderTap(preferredProvider) }) {
                            Text("Quick Open")
                        }
                    }
                }
            }

            // Primary Provider Launch Actions
            MusicProviderRow(
                provider = MusicProvider.SPOTIFY,
                isInstalled = spotifyInstalled,
                isPreferred = preferredProvider == MusicProvider.SPOTIFY,
                onClick = { handleProviderTap(MusicProvider.SPOTIFY) }
            )
            MusicProviderRow(
                provider = MusicProvider.YOUTUBE_MUSIC,
                isInstalled = ytMusicInstalled,
                isPreferred = preferredProvider == MusicProvider.YOUTUBE_MUSIC,
                onClick = { handleProviderTap(MusicProvider.YOUTUBE_MUSIC) }
            )

            // Store / Web fallback when selected app is not installed
            val missing = missingProvider
            if (missing != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, AstraTheme.colors.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "${missing.displayName} is not installed",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    when (val res = launcher.openStore(missing)) {
                                        is MusicLaunchOutcome.OpenedStore -> onDismiss()
                                        is MusicLaunchOutcome.NoHandler -> launchFeedback = res.reason
                                        else -> Unit
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Shop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Play Store", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = {
                                    when (val res = launcher.openWeb(missing)) {
                                        is MusicLaunchOutcome.OpenedWeb -> onDismiss()
                                        is MusicLaunchOutcome.NoHandler -> launchFeedback = res.reason
                                        else -> Unit
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open Web", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            if (launchFeedback != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = launchFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { launchFeedback = null }) {
                            Text("Dismiss")
                        }
                    }
                }
            }

            // Remember provider choice toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Remember last selected player",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Prefer your chosen player for quick launch and mini-player controls",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = rememberProviderChoice,
                    onCheckedChange = onToggleRememberChoice
                )
            }

            HorizontalDivider(color = AstraTheme.colors.divider)

            // Playback controls & competing active sessions selector
            when {
                !nowPlaying.hasPermission -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Mini-player controls need notification access (optional for launch).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = onGrantNotificationAccess) {
                            Text("Enable")
                        }
                    }
                }
                !nowPlaying.hasActiveSession -> {
                    Text(
                        text = "No active track detected right now. Start playback in Spotify or YouTube Music.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = nowPlaying.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val metaSub = buildString {
                                        if (nowPlaying.artist.isNotBlank()) append(nowPlaying.artist)
                                        if (nowPlaying.providerLabel.isNotBlank() &&
                                            !nowPlaying.artist.equals(nowPlaying.providerLabel, ignoreCase = true)
                                        ) {
                                            if (isNotEmpty()) append(" · ")
                                            append(nowPlaying.providerLabel)
                                        }
                                    }
                                    if (metaSub.isNotBlank()) {
                                        Text(
                                            text = metaSub,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (nowPlaying.canSkipPrevious) {
                                    IconButton(onClick = onPrevious) {
                                        Icon(Icons.Default.SkipPrevious, contentDescription = "Previous track")
                                    }
                                }
                                if (nowPlaying.canPlayPause) {
                                    IconButton(onClick = onTogglePlayPause) {
                                        Icon(
                                            imageVector = if (nowPlaying.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play"
                                        )
                                    }
                                }
                                if (nowPlaying.canSkipNext) {
                                    IconButton(onClick = onNext) {
                                        Icon(Icons.Default.SkipNext, contentDescription = "Next track")
                                    }
                                }
                            }

                            if (nowPlaying.competingSessions.size > 1) {
                                Text(
                                    text = "Active players",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    nowPlaying.competingSessions.forEach { session ->
                                        FilterChip(
                                            selected = session.packageName == nowPlaying.packageName,
                                            onClick = { onSwitchActiveSessionPackage(session.packageName) },
                                            label = {
                                                val stateBadge = if (session.isPlaying) "Playing" else "Paused"
                                                Text("${session.displayName} ($stateBadge)")
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
        }
    }
}

@Composable
private fun MusicProviderRow(
    provider: MusicProvider,
    isInstalled: Boolean,
    isPreferred: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (isPreferred) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else AstraTheme.colors.divider
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Open ${provider.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = when {
                        isInstalled && isPreferred -> "Installed · Preferred"
                        isInstalled -> "Installed on device"
                        else -> "Not installed · Install or use Web"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isInstalled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open ${provider.displayName}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}
