package com.astra.app.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.palette.graphics.Palette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class InAppPlayerState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val currentTrack: MusicTrackResult? = null,
    val queue: List<MusicTrackResult> = emptyList(),
    val currentIndex: Int = -1,
    val shuffleEnabled: Boolean = false,
    val savedTrackIds: Set<String> = emptySet(),
    val artworkBitmap: Bitmap? = null,
    val vibrantColorArgb: Long = 0xFFF97316L,
    val coreHighlightArgb: Long = 0xFFFFD166L,
    val statusMessage: String? = null,
    val isDismissed: Boolean = false
) {
    val isCurrentSaved: Boolean
        get() = currentTrack != null && savedTrackIds.contains(currentTrack.id)
}

/**
 * Native ExoPlayer + MediaSession in-app audio engine so searched tracks play inside ASTRA
 * immediately without launching external Spotify or YouTube Music apps.
 */
object InAppMusicPlayer {

    private val scope: CoroutineScope by lazy {
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    }
    private val artHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .build()
    }

    private val _state = MutableStateFlow(InAppPlayerState())
    val state: StateFlow<InAppPlayerState> = _state.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var exoPlayer: ExoPlayer? = null

    @Volatile
    private var mediaSession: MediaSession? = null

    @Volatile
    private var loudnessEnhancer: LoudnessEnhancer? = null

    @Volatile
    private var dynamicsProcessing: DynamicsProcessing? = null

    @Volatile
    private var bassBoost: BassBoost? = null

    private var positionTickerJob: Job? = null
    private var artworkLoadJob: Job? = null

    fun ensureInitialized(context: Context) {
        val ctx = context.applicationContext
        if (appContext == null) {
            appContext = ctx
        }
    }

    @OptIn(UnstableApi::class)
    private fun getOrCreatePlayer(): ExoPlayer? {
        val ctx = appContext ?: return null
        exoPlayer?.let { return it }

        val audioAttrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 14; ASTRA) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(6_000)
            .setReadTimeoutMs(10_000)

        val player = ExoPlayer.Builder(ctx)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpDataSourceFactory))
            .setAudioAttributes(audioAttrs, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        player.addListener(object : Player.Listener {
            @OptIn(UnstableApi::class)
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                attachAudioEffects(audioSessionId)
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
                    ?: _state.value.durationMs
                _state.value = _state.value.copy(
                    isPlaying = isPlaying,
                    currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                    durationMs = dur
                )
                syncPositionTicker()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
                    ?: _state.value.durationMs
                _state.value = _state.value.copy(
                    isBuffering = buffering,
                    durationMs = dur,
                    currentPositionMs = player.currentPosition.coerceAtLeast(0L)
                )
                if (playbackState == Player.STATE_ENDED) {
                    if (_state.value.queue.size > 1) {
                        next()
                    } else {
                        player.seekTo(0L)
                        player.pause()
                        _state.value = _state.value.copy(isPlaying = false, currentPositionMs = 0L)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    statusMessage = "Stream error: ${error.localizedMessage ?: "unable to play track"}"
                )
                stopPositionTicker()
            }
        })

        exoPlayer = player
        attachAudioEffects(player.audioSessionId)
        runCatching {
            mediaSession?.release()
            mediaSession = MediaSession.Builder(ctx, player)
                .setId("astra_in_app_audio_session")
                .build()
        }
        return player
    }

    @OptIn(UnstableApi::class)
    private fun attachAudioEffects(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        releaseAudioEffects()

        // +350 mB clarity & loudness boost for crisp workout speaker / headphone playback
        runCatching {
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                setTargetGain(350)
                enabled = true
            }
        }

        // Subtle warm bass + vocal clarity EQ via DynamicsProcessing (API 28+) with BassBoost fallback
        var appliedDynamics = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            runCatching {
                val cfg = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    1,
                    true,
                    5,
                    false,
                    0,
                    false,
                    0,
                    true
                ).build()
                val dp = DynamicsProcessing(0, audioSessionId, cfg).apply {
                    setPreEqBandAllChannelsTo(0, DynamicsProcessing.EqBand(true, 85f, 2.4f))
                    setPreEqBandAllChannelsTo(1, DynamicsProcessing.EqBand(true, 250f, 1.0f))
                    setPreEqBandAllChannelsTo(2, DynamicsProcessing.EqBand(true, 1000f, 0.2f))
                    setPreEqBandAllChannelsTo(3, DynamicsProcessing.EqBand(true, 3500f, 1.6f))
                    setPreEqBandAllChannelsTo(4, DynamicsProcessing.EqBand(true, 10000f, 1.4f))
                    setLimiterAllChannelsTo(
                        DynamicsProcessing.Limiter(true, true, 0, 2.0f, 60.0f, 2.5f, -2.0f, 1.0f)
                    )
                    enabled = true
                }
                dynamicsProcessing = dp
                appliedDynamics = true
            }
        }
        if (!appliedDynamics) {
            runCatching {
                bassBoost = BassBoost(0, audioSessionId).apply {
                    if (strengthSupported) {
                        setStrength(240.toShort())
                    }
                    enabled = true
                }
            }
        }
    }

    private fun releaseAudioEffects() {
        runCatching { loudnessEnhancer?.release() }
        runCatching { dynamicsProcessing?.release() }
        runCatching { bassBoost?.release() }
        loudnessEnhancer = null
        dynamicsProcessing = null
        bassBoost = null
    }

    fun playTrack(
        context: Context,
        track: MusicTrackResult,
        queue: List<MusicTrackResult> = _state.value.queue
    ) {
        ensureInitialized(context)
        val effectiveQueue = when {
            queue.isNotEmpty() -> queue
            else -> listOf(track)
        }
        val idx = effectiveQueue.indexOfFirst { it.id == track.id }.let { if (it >= 0) it else 0 }

        _state.value = _state.value.copy(
            currentTrack = track,
            queue = effectiveQueue,
            currentIndex = idx,
            currentPositionMs = 0L,
            durationMs = track.durationMs.coerceAtLeast(0L),
            isBuffering = true,
            statusMessage = null,
            isDismissed = false
        )

        loadArtworkAndPalette(track.artworkUrl)

        scope.launch {
            val resolvedStream = MusicSearchClient.resolvePlayableStreamUrl(track)
            if (resolvedStream == null || resolvedStream.streamUrl.isBlank()) {
                _state.value = _state.value.copy(
                    isPlaying = false,
                    isBuffering = false,
                    statusMessage = "Unable to stream ${track.title} right now."
                )
                return@launch
            }

            val finalArt = resolvedStream.artworkUrl.ifBlank { track.artworkUrl }
            val finalDuration = resolvedStream.durationMs.takeIf { it > 0L } ?: track.durationMs
            val resolvedTrack = track.copy(
                previewUrl = resolvedStream.streamUrl,
                artworkUrl = finalArt,
                durationMs = finalDuration,
                isFullLength = resolvedStream.isFullLength
            )

            if (finalArt.isNotBlank() && finalArt != track.artworkUrl) {
                loadArtworkAndPalette(finalArt)
            }

            val updatedQueue = _state.value.queue.map {
                if (it.id == track.id) resolvedTrack else it
            }
            _state.value = _state.value.copy(
                currentTrack = resolvedTrack,
                queue = updatedQueue,
                durationMs = finalDuration.coerceAtLeast(0L)
            )

            val player = getOrCreatePlayer() ?: return@launch
            val metadata = MediaMetadata.Builder()
                .setTitle(resolvedTrack.title)
                .setArtist(resolvedTrack.artist)
                .setAlbumTitle(resolvedTrack.album)
                .apply {
                    if (finalArt.isNotBlank()) {
                        setArtworkUri(Uri.parse(finalArt))
                    }
                }
                .build()

            val mediaItem = MediaItem.Builder()
                .setMediaId(resolvedTrack.id)
                .setUri(resolvedStream.streamUrl)
                .setMediaMetadata(metadata)
                .build()

            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()
        }
    }

    fun togglePlayPause() {
        if (_state.value.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        scope.launch {
            val player = exoPlayer ?: return@launch
            if (!player.isPlaying) {
                if (player.playbackState == Player.STATE_ENDED) {
                    player.seekTo(0L)
                }
                player.play()
            }
        }
    }

    fun pause() {
        scope.launch {
            val player = exoPlayer ?: return@launch
            if (player.isPlaying || _state.value.isBuffering) {
                player.pause()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        scope.launch {
            val dur = _state.value.durationMs
            val target = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
            exoPlayer?.seekTo(target)
            _state.value = _state.value.copy(currentPositionMs = target)
        }
    }

    fun skipForward(deltaMs: Long = 15_000L) {
        val current = _state.value
        seekTo(computeSeekTargetMs(current.currentPositionMs, current.durationMs, deltaMs))
    }

    fun skipBackward(deltaMs: Long = 15_000L) {
        val current = _state.value
        seekTo(computeSeekTargetMs(current.currentPositionMs, current.durationMs, -deltaMs))
    }

    fun next() {
        val current = _state.value
        val q = current.queue
        if (q.isEmpty()) return
        val nextIdx = if (current.shuffleEnabled && q.size > 1) {
            val candidates = q.indices.filter { it != current.currentIndex }
            candidates.randomOrNull() ?: 0
        } else {
            (current.currentIndex + 1) % q.size
        }
        val ctx = appContext ?: return
        playTrack(ctx, q[nextIdx], q)
    }

    fun previous() {
        val current = _state.value
        if (current.currentPositionMs > 3_000L) {
            seekTo(0L)
            return
        }
        val q = current.queue
        if (q.isEmpty()) return
        val prevIdx = if (current.currentIndex <= 0) q.lastIndex else current.currentIndex - 1
        val ctx = appContext ?: return
        playTrack(ctx, q[prevIdx], q)
    }

    fun toggleShuffle() {
        _state.value = _state.value.copy(shuffleEnabled = !_state.value.shuffleEnabled)
    }

    fun toggleSaveCurrentTrack() {
        val id = _state.value.currentTrack?.id ?: return
        val existing = _state.value.savedTrackIds
        val updated = if (id in existing) existing - id else existing + id
        _state.value = _state.value.copy(savedTrackIds = updated)
    }

    fun stopAndClear(dismissed: Boolean = true) {
        stopPositionTicker()
        artworkLoadJob?.cancel()
        if (exoPlayer != null) {
            scope.launch {
                runCatching { exoPlayer?.stop() }
                runCatching { exoPlayer?.clearMediaItems() }
            }
        }
        _state.value = InAppPlayerState(
            savedTrackIds = _state.value.savedTrackIds,
            isDismissed = dismissed
        )
    }

    fun clearDismissed() {
        if (_state.value.isDismissed) {
            _state.value = _state.value.copy(isDismissed = false)
        }
    }

    fun release() {
        stopPositionTicker()
        artworkLoadJob?.cancel()
        releaseAudioEffects()
        runCatching { mediaSession?.release() }
        runCatching { exoPlayer?.release() }
        mediaSession = null
        exoPlayer = null
    }

    private fun syncPositionTicker() {
        if (!_state.value.isPlaying) {
            stopPositionTicker()
            return
        }
        if (positionTickerJob?.isActive == true) return
        positionTickerJob = scope.launch {
            while (isActive && _state.value.isPlaying) {
                val player = exoPlayer
                if (player != null) {
                    val dur = player.duration.takeIf { it > 0L && it != C.TIME_UNSET }
                        ?: _state.value.durationMs
                    _state.value = _state.value.copy(
                        currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                        durationMs = dur
                    )
                }
                delay(250L)
            }
        }
    }

    private fun stopPositionTicker() {
        positionTickerJob?.cancel()
        positionTickerJob = null
    }

    private fun loadArtworkAndPalette(artworkUrl: String) {
        artworkLoadJob?.cancel()
        if (artworkUrl.isBlank()) {
            _state.value = _state.value.copy(
                artworkBitmap = null,
                vibrantColorArgb = 0xFF3E8EF7L,
                coreHighlightArgb = 0xFF7AC9FFL
            )
            return
        }
        artworkLoadJob = scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                runCatching {
                    val req = Request.Builder().url(artworkUrl).get().build()
                    artHttpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) null
                        else resp.body?.bytes()?.let { bytes ->
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        }
                    }
                }.getOrNull()
            }
            if (bitmap != null) {
                val (vibrant, core) = extractPaletteColors(bitmap)
                _state.value = _state.value.copy(
                    artworkBitmap = bitmap,
                    vibrantColorArgb = vibrant,
                    coreHighlightArgb = core
                )
            }
        }
    }

    internal fun extractPaletteColors(bitmap: Bitmap): Pair<Long, Long> {
        val palette = Palette.from(bitmap).generate()
        val primaryRgb = palette.vibrantSwatch?.rgb
            ?: palette.lightVibrantSwatch?.rgb
            ?: palette.dominantSwatch?.rgb
            ?: 0xFFF97316.toInt()
        val coreRgb = palette.lightVibrantSwatch?.rgb
            ?: palette.vibrantSwatch?.rgb
            ?: 0xFFFFD166.toInt()
        val primaryArgb = (0xFF000000L or (primaryRgb.toLong() and 0x00FFFFFFL))
        val coreArgb = (0xFF000000L or (coreRgb.toLong() and 0x00FFFFFFL))
        return primaryArgb to coreArgb
    }

    /**
     * Merges live in-app ExoPlayer state with external NotificationListener NowPlayingState
     * so NowBarStack and WorkoutMusicSheet prioritize ASTRA's active in-app playback while
     * preserving external Spotify/YT Music mirroring when playing outside ASTRA.
     */
    fun resolveMergedNowPlaying(
        inApp: InAppPlayerState,
        external: NowPlayingState
    ): NowPlayingState {
        val track = inApp.currentTrack
        return if (track != null) {
            NowPlayingState(
                hasPermission = true,
                hasActiveSession = true,
                title = track.title,
                artist = track.artist,
                packageName = "com.astra.app",
                providerLabel = "ASTRA Audio",
                isPlaying = inApp.isPlaying,
                isMetadataMissing = false,
                canPlayPause = true,
                canSkipPrevious = true,
                canSkipNext = true,
                competingSessions = external.competingSessions,
                albumArt = inApp.artworkBitmap,
                artworkUrl = track.artworkUrl.takeIf { it.isNotBlank() },
                positionMs = inApp.currentPositionMs,
                durationMs = inApp.durationMs
            )
        } else {
            external
        }
    }
}
