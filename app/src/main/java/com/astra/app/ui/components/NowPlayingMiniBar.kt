package com.astra.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.astra.app.media.NowPlayingState
import com.astra.app.ui.theme.AstraTheme

/**
 * Slim "Now Playing" mini-player bar pinned above the bottom navigation bar.
 * Exposes play/pause and previous/next transport buttons only when supported by the
 * targeted active controller.
 */
@Composable
fun NowPlayingMiniBar(
    nowPlaying: NowPlayingState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onGrantAccess: () -> Unit,
    onOpenMusicSheet: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (!nowPlaying.hasPermission) {
        Surface(
            tonalElevation = 0.dp,
            color = AstraTheme.colors.navBarBackground,
            modifier = modifier.fillMaxWidth()
        ) {
            Column {
                HorizontalDivider(color = AstraTheme.colors.divider, thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .then(
                                if (onOpenMusicSheet != null) Modifier.clickable(onClick = onOpenMusicSheet)
                                else Modifier
                            )
                    ) {
                        Icon(
                            Icons.Default.MusicNote,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Connect Spotify / YT Music mini-player",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    TextButton(onClick = onGrantAccess) {
                        Text("Enable")
                    }
                }
            }
        }
        return
    }

    if (!nowPlaying.hasActiveSession) return

    Surface(
        tonalElevation = 0.dp,
        color = AstraTheme.colors.navBarBackground,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = AstraTheme.colors.divider, thickness = 0.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (onOpenMusicSheet != null) Modifier.clickable(onClick = onOpenMusicSheet)
                            else Modifier
                        )
                ) {
                    if (nowPlaying.albumArt != null) {
                        Image(
                            bitmap = nowPlaying.albumArt.asImageBitmap(),
                            contentDescription = "Album art",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                Icons.Default.MusicNote,
                                contentDescription = "Now playing",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    val subtitle = buildString {
                        if (nowPlaying.artist.isNotBlank()) append(nowPlaying.artist)
                        if (nowPlaying.providerLabel.isNotBlank() &&
                            !nowPlaying.artist.equals(nowPlaying.providerLabel, ignoreCase = true)
                        ) {
                            if (isNotEmpty()) append(" · ")
                            append(nowPlaying.providerLabel)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nowPlaying.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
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
        }
    }
}
