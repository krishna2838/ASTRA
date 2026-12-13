package com.astra.app.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cast
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shop
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.astra.app.media.InAppMusicPlayer
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.MusicLaunchOutcome
import com.astra.app.media.MusicPreferences
import com.astra.app.media.MusicProvider
import com.astra.app.media.MusicSearchClient
import com.astra.app.media.MusicTrackResult
import com.astra.app.media.NowPlayingState
import com.astra.app.media.ProviderLauncher
import com.astra.app.ui.electric.ElectricBottomSheet
import com.astra.app.ui.electric.ElectricButton
import com.astra.app.ui.electric.ElectricChip
import com.astra.app.ui.electric.ElectricIconButton
import com.astra.app.ui.electric.ElectricSegmentedControl
import com.astra.app.ui.electric.ElectricSpinner
import com.astra.app.ui.electric.ElectricStatusBadge
import com.astra.app.ui.electric.ElectricTextField
import com.astra.app.ui.electric.ElectricToast
import com.astra.app.ui.electric.electricWell
import com.astra.app.ui.theme.AstraTheme
import com.astra.app.ui.theme.tabular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Clean 2-section workout music sheet:
 * 1. Dynamic Album-Art Fire-Wave Player Card (in-app ExoPlayer or external session mirror)
 * 2. Clean Search & Play Track (plays directly inside ASTRA via ExoPlayer without leaving the app)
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
    onDismiss: () -> Unit,
    onSeekTo: (Long) -> Unit = { pos ->
        if (InAppMusicPlayer.state.value.currentTrack != null) {
            InAppMusicPlayer.seekTo(pos)
        } else {
            MediaPlaybackController.seekTo(pos)
        }
    },
    onSkipBySeconds: (Int) -> Unit = { delta ->
        if (InAppMusicPlayer.state.value.currentTrack != null) {
            if (delta >= 0) InAppMusicPlayer.skipForward(delta * 1000L)
            else InAppMusicPlayer.skipBackward(-delta * 1000L)
        } else {
            MediaPlaybackController.skipBySeconds(delta)
        }
    },
    onTrackSearchRequested: (suspend (String) -> List<MusicTrackResult>)? = null,
    onPlayTrackResult: ((MusicProvider, MusicTrackResult) -> Boolean)? = null
) {
    val context = LocalContext.current
    val launcher = remember(context) { ProviderLauncher(context) }
    val musicPrefs = remember(context) { MusicPreferences.getInstance(context) }
    val persistedProvider by musicPrefs.preferredProvider.collectAsStateWithLifecycle()
    val inAppState by InAppMusicPlayer.state.collectAsStateWithLifecycle()
    val activeProvider = preferredProvider ?: persistedProvider
    val scope = rememberCoroutineScope()

    var launchFeedback by remember { mutableStateOf<String?>(null) }
    var sheetToastMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchingTracks by remember { mutableStateOf(false) }
    var searchResults by remember { mutableStateOf<List<MusicTrackResult>>(emptyList()) }
    var inAppPlayingPill by remember { mutableStateOf<String?>(null) }

    val mergedNowPlaying = remember(inAppState, nowPlaying) {
        InAppMusicPlayer.resolveMergedNowPlaying(inAppState, nowPlaying)
    }

    LaunchedEffect(sheetToastMessage) {
        if (sheetToastMessage != null) {
            delay(2_200L)
            sheetToastMessage = null
        }
    }

    LaunchedEffect(inAppState.statusMessage) {
        inAppState.statusMessage?.let { msg ->
            launchFeedback = msg
            sheetToastMessage = msg
        }
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun runTrackSearch(rawQuery: String) {
        val clean = rawQuery.trim()
        if (clean.isEmpty()) {
            searchResults = emptyList()
            isSearchingTracks = false
            return
        }
        launchFeedback = null
        isSearchingTracks = true
        scope.launch {
            val found = runCatching {
                onTrackSearchRequested?.invoke(clean) ?: MusicSearchClient.searchTracks(clean)
            }.getOrElse {
                MusicSearchClient.searchCuratedWorkoutTracks(clean)
            }
            searchResults = found
            isSearchingTracks = false
        }
    }

    fun handlePlayTrackInApp(track: MusicTrackResult) {
        launchFeedback = null
        inAppPlayingPill = "Playing ${track.title}..."

        if (onPlayTrackResult?.invoke(activeProvider, track) == true) {
            sheetToastMessage = "Playing ${track.title}"
            return
        }

        // Play directly inside ASTRA via native ExoPlayer + MediaSession without launching external apps
        InAppMusicPlayer.playTrack(
            context = context,
            track = track,
            queue = searchResults.ifEmpty { listOf(track) }
        )
        sheetToastMessage = "Playing ${track.title}"
    }

    fun handleOpenExternal(provider: MusicProvider) {
        when (val res = launcher.launchProvider(provider)) {
            is MusicLaunchOutcome.LaunchedApp -> onDismiss()
            is MusicLaunchOutcome.NotInstalled -> {
                sheetToastMessage = "${provider.displayName} is not installed"
                launchFeedback = "${provider.displayName} is not installed on this device."
            }
            is MusicLaunchOutcome.NoHandler -> {
                launchFeedback = res.reason
                sheetToastMessage = res.reason
            }
            else -> Unit
        }
    }

    ElectricBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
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
                            text = if (inAppState.currentTrack != null) {
                                "Playing inside ASTRA"
                            } else {
                                "Preferred external player: ${activeProvider.displayName}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (mergedNowPlaying.hasPermission && mergedNowPlaying.hasActiveSession && mergedNowPlaying.providerLabel.isNotBlank()) {
                        ElectricStatusBadge(
                            label = mergedNowPlaying.providerLabel,
                            active = mergedNowPlaying.isPlaying
                        )
                    }
                }

                // SECTION 1: Full-Bleed Dynamic Fire-Wave Album Art Player Card
                val hasAnyActivePlayback = inAppState.currentTrack != null ||
                    (mergedNowPlaying.hasPermission && mergedNowPlaying.hasActiveSession)

                if (hasAnyActivePlayback) {
                    val isUsingInApp = inAppState.currentTrack != null
                    val effectiveTitle = if (isUsingInApp) {
                        inAppState.currentTrack?.title.orEmpty()
                    } else {
                        mergedNowPlaying.title
                    }
                    val effectiveArtist = if (isUsingInApp) {
                        inAppState.currentTrack?.artist.orEmpty()
                    } else {
                        mergedNowPlaying.artist
                    }
                    val effectiveDurationMs = if (isUsingInApp) {
                        inAppState.durationMs
                    } else {
                        mergedNowPlaying.durationMs
                    }
                    val effectivePositionMs = if (isUsingInApp) {
                        inAppState.currentPositionMs
                    } else {
                        mergedNowPlaying.positionMs
                    }
                    val effectiveIsPlaying = if (isUsingInApp) {
                        inAppState.isPlaying
                    } else {
                        mergedNowPlaying.isPlaying
                    }
                    val effectiveArtworkBitmap = if (isUsingInApp) {
                        inAppState.artworkBitmap
                    } else {
                        mergedNowPlaying.albumArt
                    }
                    val effectiveArtworkUrl = if (isUsingInApp) {
                        inAppState.currentTrack?.artworkUrl.orEmpty()
                    } else {
                        ""
                    }
                    val vibrantColor = Color(inAppState.vibrantColorArgb)
                    val coreHighlight = Color(inAppState.coreHighlightArgb)

                    FireWaveMusicPlayerCard(
                        title = effectiveTitle,
                        artist = effectiveArtist,
                        sourceLabel = if (isUsingInApp) "This phone" else (mergedNowPlaying.providerLabel.ifBlank { "This phone" }),
                        isPlaying = effectiveIsPlaying,
                        positionMs = effectivePositionMs,
                        durationMs = effectiveDurationMs,
                        artworkBitmap = effectiveArtworkBitmap,
                        artworkUrl = effectiveArtworkUrl,
                        vibrantColor = vibrantColor,
                        coreHighlightColor = coreHighlight,
                        isSaved = inAppState.isCurrentSaved,
                        shuffleEnabled = inAppState.shuffleEnabled,
                        onSaveToggle = {
                            if (isUsingInApp) {
                                InAppMusicPlayer.toggleSaveCurrentTrack()
                                sheetToastMessage = if (inAppState.isCurrentSaved) "Removed from saved" else "Saved track"
                            } else {
                                onSkipBySeconds(-15)
                            }
                        },
                        onPrevious = {
                            if (isUsingInApp) InAppMusicPlayer.previous() else onPrevious()
                        },
                        onTogglePlayPause = {
                            if (isUsingInApp) InAppMusicPlayer.togglePlayPause() else onTogglePlayPause()
                        },
                        onNext = {
                            if (isUsingInApp) InAppMusicPlayer.next() else onNext()
                        },
                        onShuffleToggle = {
                            if (isUsingInApp) {
                                InAppMusicPlayer.toggleShuffle()
                            } else {
                                onSkipBySeconds(15)
                            }
                        },
                        onSeekTo = { targetMs ->
                            onSeekTo(targetMs)
                        }
                    )

                    if (!isUsingInApp && mergedNowPlaying.competingSessions.size > 1) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mergedNowPlaying.competingSessions.forEach { session ->
                                val stateBadge = if (session.isPlaying) "Playing" else "Paused"
                                ElectricChip(
                                    label = "${session.displayName} ($stateBadge)",
                                    selected = session.packageName == mergedNowPlaying.packageName,
                                    onClick = { onSwitchActiveSessionPackage(session.packageName) }
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AstraTheme.colors.recessedTrack,
                        border = BorderStroke(1.dp, AstraTheme.colors.recessedBorder),
                        modifier = Modifier.fillMaxWidth()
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
                                    text = "Ready for In-App Playback",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Search any song below to play inside ASTRA.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!nowPlaying.hasPermission) {
                                Spacer(Modifier.width(8.dp))
                                ElectricButton(
                                    text = "Sync",
                                    onClick = onGrantNotificationAccess
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = AstraTheme.colors.divider)

                // SECTION 2: Clean Search & Play Track (In-App Playback Only)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Search & Play Track",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        val activeStatus = inAppState.currentTrack?.title?.let { "Playing $it..." } ?: inAppPlayingPill
                        if (activeStatus != null) {
                            ElectricStatusBadge(
                                label = activeStatus,
                                active = true
                            )
                        }
                    }

                    ElectricTextField(
                        value = searchQuery,
                        onValueChange = { next ->
                            searchQuery = next
                            if (next.isBlank()) searchResults = emptyList()
                        },
                        placeholder = { Text("Search any song or artist...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { runTrackSearch(searchQuery) }),
                        trailingIcon = {
                            ElectricIconButton(
                                icon = Icons.Default.Search,
                                contentDescription = "Search tracks in ASTRA",
                                onClick = { runTrackSearch(searchQuery) },
                                active = searchQuery.isNotBlank(),
                                sizeDp = 32.dp
                            )
                        },
                        showClearButton = false,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isSearchingTracks) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ElectricSpinner(label = "Searching tracks...", spinnerSize = 24.dp)
                        }
                    } else if (searchResults.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            searchResults.take(8).forEach { track ->
                                InAppTrackResultRow(
                                    track = track,
                                    isActive = inAppState.currentTrack?.id == track.id,
                                    onPlay = { handlePlayTrackInApp(track) }
                                )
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

                // Small secondary external-app menu row — never triggered on song tap
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { handleOpenExternal(MusicProvider.SPOTIFY) }) {
                        Text(
                            text = "Open in Spotify ↗",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("·", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton(onClick = { handleOpenExternal(MusicProvider.YOUTUBE_MUSIC) }) {
                        Text(
                            text = "Open in YT Music ↗",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            ElectricToast(
                message = sheetToastMessage.orEmpty(),
                visible = sheetToastMessage != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            )
        }
    }
}

private fun formatFireWaveTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
}

/**
 * Full-bleed `24.dp`-rounded `190.dp`-tall album-art player card with Palette dynamic color extraction,
 * "This phone" / Cast top row, centered title • artist, continuous flowing flame-wave Canvas scrubber
 * with glowing 18.dp thumb, and 5 balanced circular controls.
 */
@Composable
fun FireWaveMusicPlayerCard(
    title: String,
    artist: String,
    sourceLabel: String,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    artworkBitmap: Bitmap?,
    artworkUrl: String,
    vibrantColor: Color,
    coreHighlightColor: Color,
    isSaved: Boolean,
    shuffleEnabled: Boolean,
    onSaveToggle: () -> Unit,
    onPrevious: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onShuffleToggle: () -> Unit,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var dragFraction by remember { mutableStateOf<Float?>(null) }
    val rawProgress = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val displayProgress = (dragFraction ?: rawProgress).coerceIn(0f, 1f)

    val phaseTransition = rememberInfiniteTransition(label = "fireWaveFlow")
    val animatedPhase by phaseTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fireWavePhase"
    )
    val activePhase = if (isPlaying) animatedPhase else 0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xFF121216))
            .border(1.dp, vibrantColor.copy(alpha = 0.78f), RoundedCornerShape(24.dp))
    ) {
        // Crisp vivid high-res full-bleed artwork (zero blur) + directional dark-bottom & radial vignette scrim
        if (artworkBitmap != null) {
            Image(
                bitmap = artworkBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (artworkUrl.isNotBlank()) {
            AsyncImage(
                model = artworkUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.28f),
                            Color.Black.copy(alpha = 0.45f),
                            Color.Black.copy(alpha = 0.78f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.34f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: "This phone" pill on left + Cast / output icon on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = sourceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.Cast,
                    contentDescription = "Audio output",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }

            // Center Title: Source Icon + Bold Track • Artist
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = coreHighlightColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = buildString {
                        append(title.ifBlank { "No track active" })
                        if (artist.isNotBlank()) append(" • $artist")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Animated Fire-Wave Canvas Scrubber + Tabular Timestamps
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .pointerInput(durationMs) {
                            detectTapGestures { offset ->
                                if (durationMs > 0L && size.width > 0) {
                                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    onSeekTo((durationMs * frac).toLong())
                                }
                            }
                        }
                        .pointerInput(durationMs) {
                            detectHorizontalDragGestures(
                                onDragStart = { offset ->
                                    if (size.width > 0) {
                                        dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    }
                                },
                                onDragEnd = {
                                    val f = dragFraction
                                    dragFraction = null
                                    if (f != null && durationMs > 0L) {
                                        onSeekTo((durationMs * f).toLong())
                                    }
                                },
                                onDragCancel = { dragFraction = null },
                                onHorizontalDrag = { change, _ ->
                                    change.consume()
                                    if (size.width > 0) {
                                        dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cy = size.height / 2f
                        val playedX = (size.width * displayProgress).coerceIn(0f, size.width)

                        // Unplayed right-side rail
                        drawLine(
                            color = Color.White.copy(alpha = 0.30f),
                            start = Offset(playedX, cy),
                            end = Offset(size.width, cy),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        if (playedX > 4f) {
                            val waveAmp1 = if (isPlaying) 5.2.dp.toPx() else 1.4.dp.toPx()
                            val waveAmp2 = if (isPlaying) 3.4.dp.toPx() else 0.9.dp.toPx()
                            val steps = 48
                            val dx = playedX / steps

                            val primaryPath = Path()
                            val flameHarmonicPath = Path()
                            for (i in 0..steps) {
                                val x = i * dx
                                val env = kotlin.math.sin((i.toFloat() / steps) * PI).toFloat()
                                val y1 = cy + sin((x * 0.090f) - activePhase) * waveAmp1 * env
                                val y2 = cy + sin((x * 0.155f) + (activePhase * 1.45f)) * waveAmp2 * env
                                if (i == 0) {
                                    primaryPath.moveTo(x, y1)
                                    flameHarmonicPath.moveTo(x, y2)
                                } else {
                                    primaryPath.lineTo(x, y1)
                                    flameHarmonicPath.lineTo(x, y2)
                                }
                            }

                            val flameBrush = Brush.horizontalGradient(
                                colors = listOf(vibrantColor, coreHighlightColor, Color.White),
                                startX = 0f,
                                endX = playedX
                            )
                            // Outer flame glow halo
                            drawPath(
                                path = primaryPath,
                                brush = flameBrush,
                                alpha = 0.28f,
                                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            // Harmonic secondary flame ripple
                            drawPath(
                                path = flameHarmonicPath,
                                brush = flameBrush,
                                alpha = 0.68f,
                                style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            // Main bold 4.8.dp flame wave curve
                            drawPath(
                                path = primaryPath,
                                brush = flameBrush,
                                style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }

                        // Glowing circular thumb (20.dp halo + colored ring + bright white core)
                        drawCircle(
                            color = vibrantColor.copy(alpha = 0.55f),
                            radius = 10.dp.toPx(),
                            center = Offset(playedX, cy)
                        )
                        drawCircle(
                            color = coreHighlightColor,
                            radius = 6.5.dp.toPx(),
                            center = Offset(playedX, cy)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 4.4.dp.toPx(),
                            center = Offset(playedX, cy)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val displayedPosMs = if (dragFraction != null && durationMs > 0L) {
                        (durationMs * dragFraction!!).toLong()
                    } else positionMs
                    Text(
                        text = formatFireWaveTime(displayedPosMs),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = Color.White.copy(alpha = 0.86f)
                    )
                    Text(
                        text = formatFireWaveTime(durationMs),
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }

            // Bottom Row: 5 balanced circular controls (+, Previous, Play/Pause, Next, Shuffle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FireWaveControlCircle(
                    icon = if (isSaved) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = if (isSaved) "Saved track" else "Save track",
                    highlighted = isSaved,
                    highlightColor = coreHighlightColor,
                    onClick = onSaveToggle
                )
                FireWaveControlCircle(
                    icon = Icons.Default.SkipPrevious,
                    contentDescription = "Previous track",
                    onClick = onPrevious
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(1.dp, Color.White.copy(alpha = 0.36f), CircleShape)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                FireWaveControlCircle(
                    icon = Icons.Default.SkipNext,
                    contentDescription = "Next track",
                    onClick = onNext
                )
                FireWaveControlCircle(
                    icon = if (shuffleEnabled) Icons.Default.Shuffle else Icons.Default.Radio,
                    contentDescription = "Shuffle or radio",
                    highlighted = shuffleEnabled,
                    highlightColor = coreHighlightColor,
                    onClick = onShuffleToggle
                )
            }
        }
    }
}

@Composable
private fun FireWaveControlCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
    highlightColor: Color = Color.White
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(
                if (highlighted) highlightColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (highlighted) highlightColor else Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun InAppTrackResultRow(
    track: MusicTrackResult,
    isActive: Boolean,
    onPlay: () -> Unit
) {
    val durText = if (track.durationMs > 0L) {
        val sec = track.durationMs / 1000L
        "${sec / 60L}:${(sec % 60L).toString().padStart(2, '0')}"
    } else ""

    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(14.dp),
        color = AstraTheme.colors.recessedTrack,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) AstraTheme.colors.electricBlue else AstraTheme.colors.recessedBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (track.artworkUrl.isNotBlank()) {
                AsyncImage(
                    model = track.artworkUrl,
                    contentDescription = "${track.title} cover art",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .electricWell(cornerRadius = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = AstraTheme.colors.electricBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isActive) AstraTheme.colors.electricBlue else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaLine = buildString {
                    if (track.artist.isNotBlank()) append(track.artist)
                    if (durText.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(durText)
                    }
                }
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            ElectricIconButton(
                icon = if (isActive) Icons.Default.GraphicEq else Icons.Default.PlayArrow,
                contentDescription = "Play ${track.title}",
                onClick = onPlay,
                active = true,
                sizeDp = 34.dp
            )
        }
    }
}

/**
 * Shared settings card rendered inside ProfileScreen and SettingsScreen to configure the
 * default music app, notification listener status, and 1-tap Spotify / YT Music launch buttons.
 */
@Composable
fun WorkoutMusicPlayerSettingsCard(
    preferredProvider: MusicProvider,
    onSelectProvider: (MusicProvider) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val launcher = remember(context) { ProviderLauncher(context) }

    var hasNotificationAccess by remember {
        mutableStateOf(MediaPlaybackController.isNotificationAccessEnabled(context))
    }
    var launchNote by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationAccess = MediaPlaybackController.isNotificationAccessEnabled(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BentoCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Workout Music & Player",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Default Music App",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ElectricSegmentedControl(
                    options = MusicProvider.entries,
                    selectedOption = preferredProvider,
                    optionLabel = { provider ->
                        if (provider == MusicProvider.YOUTUBE_MUSIC) "YouTube Music" else provider.displayName
                    },
                    onSelect = onSelectProvider
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .electricWell(cornerRadius = 12.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(
                                if (hasNotificationAccess) Color(0xFF22C55E) else AstraTheme.colors.textTertiary
                            )
                    )
                    Column {
                        Text(
                            text = "Notification Listener",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (hasNotificationAccess) "Connected" else "Permission needed for live controls",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasNotificationAccess) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (!hasNotificationAccess) {
                    ElectricButton(
                        text = "Grant Access",
                        onClick = { MediaPlaybackController.openNotificationAccessSettings(context) },
                        primaryAccent = true
                    )
                } else {
                    ElectricStatusBadge(label = "Connected", active = true)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElectricButton(
                    text = "Open Spotify",
                    onClick = {
                        when (val res = launcher.launchProvider(MusicProvider.SPOTIFY)) {
                            is MusicLaunchOutcome.NotInstalled -> launchNote = "Spotify is not installed on this device."
                            is MusicLaunchOutcome.NoHandler -> launchNote = res.reason
                            else -> launchNote = null
                        }
                    },
                    modifier = Modifier.weight(1f),
                    primaryAccent = preferredProvider == MusicProvider.SPOTIFY
                )
                ElectricButton(
                    text = "Open YT Music",
                    onClick = {
                        when (val res = launcher.launchProvider(MusicProvider.YOUTUBE_MUSIC)) {
                            is MusicLaunchOutcome.NotInstalled -> launchNote = "YouTube Music is not installed on this device."
                            is MusicLaunchOutcome.NoHandler -> launchNote = res.reason
                            else -> launchNote = null
                        }
                    },
                    modifier = Modifier.weight(1f),
                    primaryAccent = preferredProvider == MusicProvider.YOUTUBE_MUSIC
                )
            }

            if (launchNote != null) {
                Text(
                    text = launchNote!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
