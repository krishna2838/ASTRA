package com.astra.app.media

import android.content.Context
import android.graphics.Bitmap
import androidx.palette.graphics.Palette
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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
 * Lightweight audio state holder & Palette color extractor for active MediaSession playback.
 * Remote third-party streaming has been removed; playback launches into Spotify or YouTube Music
 * and is controlled via [AstraMediaListenerService] / [MediaPlaybackController].
 */
object InAppMusicPlayer {

    private val _state = MutableStateFlow(InAppPlayerState())
    val state: StateFlow<InAppPlayerState> = _state.asStateFlow()

    @Volatile
    private var appContext: Context? = null

    fun ensureInitialized(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun playTrack(
        context: Context,
        track: MusicTrackResult,
        queue: List<MusicTrackResult> = _state.value.queue
    ) {
        ensureInitialized(context)
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            currentTrack = null,
            statusMessage = "Open \"${track.title}\" in Spotify or YouTube Music."
        )
    }

    fun togglePlayPause() {
        val current = _state.value
        if (current.currentTrack == null) return
        _state.value = current.copy(isPlaying = !current.isPlaying)
    }

    fun play() {
        val current = _state.value
        if (current.currentTrack == null) return
        _state.value = current.copy(isPlaying = true)
    }

    fun pause() {
        val current = _state.value
        if (current.currentTrack == null) return
        _state.value = current.copy(isPlaying = false)
    }

    fun seekTo(positionMs: Long) {
        val current = _state.value
        if (current.currentTrack == null) return
        val dur = current.durationMs
        val target = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        _state.value = current.copy(currentPositionMs = target)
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
        // External active sessions advance via MediaPlaybackController.skipNext()
    }

    fun previous() {
        // External active sessions navigate via MediaPlaybackController.skipPrevious()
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
        stopAndClear(dismissed = false)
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
     * Merges active [InAppPlayerState] (if explicitly set in tests/state) with external
     * NotificationListener [NowPlayingState] so MediaSession mirroring stays seamless.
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
                artworkUrl = null,
                positionMs = inApp.currentPositionMs,
                durationMs = inApp.durationMs
            )
        } else {
            external
        }
    }
}
