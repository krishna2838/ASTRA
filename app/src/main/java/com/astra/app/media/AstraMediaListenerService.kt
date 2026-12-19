package com.astra.app.media

import android.app.SearchManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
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

data class ActiveMediaSessionSummary(
    val packageName: String,
    val displayName: String,
    val title: String,
    val isPlaying: Boolean
)

data class NowPlayingState(
    val hasPermission: Boolean = false,
    val hasActiveSession: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val packageName: String = "",
    val providerLabel: String = "",
    val isPlaying: Boolean = false,
    val isMetadataMissing: Boolean = false,
    val canPlayPause: Boolean = false,
    val canSkipPrevious: Boolean = false,
    val canSkipNext: Boolean = false,
    val competingSessions: List<ActiveMediaSessionSummary> = emptyList(),
    val albumArt: Bitmap? = null,
    val artworkUrl: String? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
) {
    val progressFraction: Float
        get() = when {
            durationMs > 0L -> (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            hasActiveSession && isPlaying -> 0.35f
            else -> 0f
        }
}

data class MediaSessionCandidate(
    val packageName: String,
    val isPlaying: Boolean,
    val hasActiveState: Boolean,
    val title: String,
    val artist: String,
    val actions: Long,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

data class MediaCapabilities(
    val canPlayPause: Boolean,
    val canSkipPrevious: Boolean,
    val canSkipNext: Boolean
)

internal const val MEDIA_ACTION_PAUSE = 2L
internal const val MEDIA_ACTION_PLAY = 4L
internal const val MEDIA_ACTION_SKIP_PREVIOUS = 16L
internal const val MEDIA_ACTION_SKIP_NEXT = 32L
internal const val MEDIA_ACTION_PLAY_PAUSE = 512L

internal fun computeSeekTargetMs(
    currentPositionMs: Long,
    durationMs: Long,
    deltaMs: Long
): Long {
    val raw = currentPositionMs + deltaMs
    return if (durationMs > 0L) raw.coerceIn(0L, durationMs) else raw.coerceAtLeast(0L)
}

internal fun providerDisplayName(packageName: String): String =
    MusicProvider.fromPackageName(packageName)?.displayName
        ?: packageName.substringAfterLast('.').replaceFirstChar { it.uppercaseChar() }.ifBlank { "Media Player" }

internal fun isActivePlaybackStateCode(stateCode: Int?): Boolean =
    when (stateCode) {
        PlaybackState.STATE_PLAYING,
        PlaybackState.STATE_PAUSED,
        PlaybackState.STATE_BUFFERING,
        PlaybackState.STATE_FAST_FORWARDING,
        PlaybackState.STATE_REWINDING -> true
        else -> false
    }

internal fun computeMediaCapabilities(
    isPlaying: Boolean,
    actions: Long,
    hasController: Boolean
): MediaCapabilities {
    if (!hasController) {
        return MediaCapabilities(canPlayPause = false, canSkipPrevious = false, canSkipNext = false)
    }
    val playPauseMask = if (isPlaying) {
        MEDIA_ACTION_PAUSE or MEDIA_ACTION_PLAY_PAUSE
    } else {
        MEDIA_ACTION_PLAY or MEDIA_ACTION_PLAY_PAUSE
    }
    return MediaCapabilities(
        canPlayPause = (actions and playPauseMask) != 0L,
        canSkipPrevious = (actions and MEDIA_ACTION_SKIP_PREVIOUS) != 0L,
        canSkipNext = (actions and MEDIA_ACTION_SKIP_NEXT) != 0L
    )
}

internal fun selectPreferredCandidateIndex(
    candidates: List<MediaSessionCandidate>,
    preferredPackage: String?
): Int {
    if (candidates.isEmpty()) return -1
    if (!preferredPackage.isNullOrBlank()) {
        val preferredPlaying = candidates.indexOfFirst {
            it.packageName == preferredPackage && it.isPlaying
        }
        if (preferredPlaying >= 0) return preferredPlaying

        val preferredActive = candidates.indexOfFirst {
            it.packageName == preferredPackage && (it.hasActiveState || it.title.isNotBlank())
        }
        if (preferredActive >= 0) return preferredActive
    }
    val anyPlaying = candidates.indexOfFirst { it.isPlaying }
    if (anyPlaying >= 0) return anyPlaying

    val anyActive = candidates.indexOfFirst { it.hasActiveState || it.title.isNotBlank() }
    if (anyActive >= 0) return anyActive

    return 0
}

internal fun resolveNowPlayingSnapshot(
    hasPermission: Boolean,
    preferredPackage: String?,
    candidates: List<MediaSessionCandidate>,
    albumArt: Bitmap? = null
): NowPlayingState {
    if (!hasPermission) {
        return NowPlayingState(hasPermission = false)
    }
    val chosenIdx = selectPreferredCandidateIndex(candidates, preferredPackage)
    if (chosenIdx < 0) {
        return NowPlayingState(hasPermission = true, hasActiveSession = false)
    }
    val chosen = candidates[chosenIdx]
    val providerLabel = providerDisplayName(chosen.packageName)
    val metadataPresent = chosen.title.isNotBlank()
    val sessionActive = metadataPresent || chosen.hasActiveState
    if (!sessionActive) {
        return NowPlayingState(
            hasPermission = true,
            hasActiveSession = false,
            packageName = chosen.packageName,
            providerLabel = providerLabel
        )
    }
    val resolvedTitle = if (metadataPresent) chosen.title else "Active playback"
    val resolvedArtist = when {
        chosen.artist.isNotBlank() -> chosen.artist
        !metadataPresent -> providerLabel
        else -> ""
    }
    val caps = computeMediaCapabilities(
        isPlaying = chosen.isPlaying,
        actions = chosen.actions,
        hasController = true
    )
    val summaries = candidates.filter { it.hasActiveState || it.title.isNotBlank() }.map { c ->
        ActiveMediaSessionSummary(
            packageName = c.packageName,
            displayName = providerDisplayName(c.packageName),
            title = c.title.ifBlank { "Active playback" },
            isPlaying = c.isPlaying
        )
    }
    return NowPlayingState(
        hasPermission = true,
        hasActiveSession = true,
        title = resolvedTitle,
        artist = resolvedArtist,
        packageName = chosen.packageName,
        providerLabel = providerLabel,
        isPlaying = chosen.isPlaying,
        isMetadataMissing = !metadataPresent,
        canPlayPause = caps.canPlayPause,
        canSkipPrevious = caps.canSkipPrevious,
        canSkipNext = caps.canSkipNext,
        competingSessions = summaries,
        albumArt = albumArt,
        positionMs = chosen.positionMs,
        durationMs = chosen.durationMs
    )
}

/**
 * Universal NotificationListenerService + MediaSessionManager bridge supporting Spotify,
 * YouTube Music, and any active Android media session while cleaning up stale references
 * on permission loss or disconnect.
 */
class AstraMediaListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private val registeredControllers = mutableListOf<MediaController>()
    private var trackedControllers: List<MediaController> = emptyList()

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            MediaPlaybackController.publishControllers(trackedControllers, hasPermission = true)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            MediaPlaybackController.publishControllers(trackedControllers, hasPermission = true)
        }

        override fun onSessionDestroyed() {
            refreshNow()
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindControllers(controllers.orEmpty())
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaPlaybackController.attachService(this)
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        sessionManager = manager
        val component = ComponentName(this, AstraMediaListenerService::class.java)
        runCatching {
            manager.addOnActiveSessionsChangedListener(sessionsListener, component)
            bindControllers(manager.getActiveSessions(component))
        }.onFailure {
            MediaPlaybackController.clearControllerAndMetadata(hasPermission = false)
        }
    }

    override fun onListenerDisconnected() {
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener) }
        registeredControllers.forEach { controller ->
            runCatching { controller.unregisterCallback(controllerCallback) }
        }
        registeredControllers.clear()
        trackedControllers = emptyList()
        sessionManager = null
        MediaPlaybackController.detachService()
        super.onListenerDisconnected()
    }

    fun refreshNow() {
        val manager = sessionManager ?: run {
            MediaPlaybackController.clearControllerAndMetadata(hasPermission = false)
            return
        }
        val component = ComponentName(this, AstraMediaListenerService::class.java)
        val controllers = runCatching { manager.getActiveSessions(component) }.getOrNull()
        if (controllers == null) {
            MediaPlaybackController.clearControllerAndMetadata(hasPermission = false)
            return
        }
        bindControllers(controllers)
    }

    private fun bindControllers(controllers: List<MediaController>) {
        registeredControllers.forEach { prev ->
            runCatching { prev.unregisterCallback(controllerCallback) }
        }
        registeredControllers.clear()
        trackedControllers = controllers
        val preferred = MediaPlaybackController.pickController(controllers)
        MediaPlaybackController.setActiveController(preferred)
        controllers.forEach { controller ->
            runCatching {
                controller.registerCallback(controllerCallback)
                registeredControllers.add(controller)
            }
        }
        MediaPlaybackController.publishControllers(controllers, hasPermission = true)
    }
}

object MediaPlaybackController {

    private val _state = MutableStateFlow(NowPlayingState())
    val state: StateFlow<NowPlayingState> = _state.asStateFlow()

    private val tickerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var tickerJob: Job? = null

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var serviceRef: AstraMediaListenerService? = null

    @Volatile
    private var currentController: MediaController? = null

    @Volatile
    private var fallbackCallbackController: MediaController? = null

    @Volatile
    private var lastKnownControllers: List<MediaController> = emptyList()

    @Volatile
    private var preferredPackage: String? = null

    private val fallbackCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishControllers(lastKnownControllers, hasPermission = _state.value.hasPermission)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishControllers(lastKnownControllers, hasPermission = _state.value.hasPermission)
        }

        override fun onSessionDestroyed() {
            val ctx = appContext
            if (ctx != null) {
                syncPermissionAndRefresh(ctx)
            } else {
                val remaining = lastKnownControllers.filterNot { it == fallbackCallbackController }
                if (remaining.isEmpty()) {
                    clearControllerAndMetadata(hasPermission = _state.value.hasPermission)
                } else {
                    publishControllers(remaining, hasPermission = _state.value.hasPermission)
                }
            }
        }
    }

    fun attachService(service: AstraMediaListenerService) {
        unregisterFallbackCallback()
        appContext = service.applicationContext
        serviceRef = service
    }

    fun detachService() {
        serviceRef = null
        clearControllerAndMetadata(hasPermission = false)
    }

    fun setActiveController(controller: MediaController?) {
        currentController = controller
    }

    fun setPreferredPackage(packageName: String?, context: Context? = null) {
        preferredPackage = packageName?.takeIf { it.isNotBlank() }
        val resolvedContext = context?.applicationContext ?: appContext
        if (resolvedContext != null) {
            syncPermissionAndRefresh(resolvedContext)
        } else {
            val service = serviceRef
            if (service != null) {
                service.refreshNow()
            } else if (lastKnownControllers.isNotEmpty() && _state.value.hasPermission) {
                publishControllers(lastKnownControllers, hasPermission = true)
            }
        }
    }

    fun getPreferredPackage(): String? = preferredPackage

    fun clearControllerAndMetadata(hasPermission: Boolean = false) {
        stopPositionTicker()
        unregisterFallbackCallback()
        currentController = null
        lastKnownControllers = emptyList()
        _state.value = NowPlayingState(hasPermission = hasPermission, hasActiveSession = false)
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?: return false
        return flat.contains(context.packageName)
    }

    fun syncPermissionAndRefresh(context: Context) {
        appContext = context.applicationContext
        val granted = isNotificationAccessEnabled(context)
        if (!granted) {
            clearControllerAndMetadata(hasPermission = false)
            return
        }
        val service = serviceRef
        if (service != null) {
            unregisterFallbackCallback()
            service.refreshNow()
        } else {
            val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            val component = ComponentName(context, AstraMediaListenerService::class.java)
            val controllers = runCatching { manager?.getActiveSessions(component) }.getOrNull()
            if (controllers == null) {
                clearControllerAndMetadata(hasPermission = true)
                return
            }
            unregisterFallbackCallback()
            val chosen = pickController(controllers)
            currentController = chosen
            if (chosen != null) {
                runCatching { chosen.registerCallback(fallbackCallback) }
                fallbackCallbackController = chosen
            }
            publishControllers(controllers, hasPermission = true)
        }
    }

    internal fun pickController(controllers: List<MediaController>): MediaController? {
        if (controllers.isEmpty()) return null
        val candidates = controllers.map { it.toCandidate() }
        val idx = selectPreferredCandidateIndex(candidates, preferredPackage)
        return controllers.getOrNull(idx)
    }

    internal fun publishControllers(controllers: List<MediaController>, hasPermission: Boolean) {
        lastKnownControllers = controllers
        if (!hasPermission) {
            clearControllerAndMetadata(hasPermission = false)
            return
        }
        val candidates = controllers.map { it.toCandidate() }
        val chosenIdx = selectPreferredCandidateIndex(candidates, preferredPackage)
        val chosenController = controllers.getOrNull(chosenIdx)
        currentController = chosenController
        val meta = chosenController?.metadata
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        _state.value = resolveNowPlayingSnapshot(
            hasPermission = true,
            preferredPackage = preferredPackage,
            candidates = candidates,
            albumArt = art
        )
        syncPositionTicker()
    }

    fun seekTo(positionMs: Long) {
        val c = currentController ?: return
        val dur = _state.value.durationMs
        val target = if (dur > 0L) positionMs.coerceIn(0L, dur) else positionMs.coerceAtLeast(0L)
        runCatching { c.transportControls.seekTo(target) }
        _state.value = _state.value.copy(positionMs = target)
    }

    fun skipBySeconds(deltaSec: Int) {
        val current = _state.value
        val target = computeSeekTargetMs(
            currentPositionMs = current.positionMs,
            durationMs = current.durationMs,
            deltaMs = deltaSec * 1000L
        )
        seekTo(target)
    }

    /**
     * Triggers background search playback directly via an active MediaSession TransportControls
     * without bringing Spotify/YT Music to the foreground. Returns true if dispatched.
     */
    fun playFromSearch(
        query: String,
        targetPackage: String? = null,
        requireTargetMatch: Boolean = false
    ): Boolean {
        val clean = query.trim()
        if (clean.isEmpty()) return false
        val targetController = if (!targetPackage.isNullOrBlank()) {
            lastKnownControllers.firstOrNull { it.packageName == targetPackage }
                ?: if (requireTargetMatch) null else currentController
        } else {
            currentController
        } ?: return false
        val extras = Bundle().apply { putString(SearchManager.QUERY, clean) }
        return runCatching {
            targetController.transportControls.playFromSearch(clean, extras)
            true
        }.getOrDefault(false)
    }

    private fun syncPositionTicker() {
        val current = _state.value
        if (!current.hasActiveSession || !current.isPlaying) {
            stopPositionTicker()
            return
        }
        if (tickerJob?.isActive == true) return
        tickerJob = tickerScope.launch {
            while (isActive) {
                delay(500L)
                val snapshot = _state.value
                if (!snapshot.hasActiveSession || !snapshot.isPlaying) break
                val pb = currentController?.playbackState
                val computedPos = if (pb != null) {
                    val basePos = pb.position.coerceAtLeast(0L)
                    val lastUpdate = pb.lastPositionUpdateTime
                    val elapsedSinceUpdate = if (lastUpdate > 0L) {
                        ((SystemClock.elapsedRealtime() - lastUpdate) * pb.playbackSpeed).toLong().coerceAtLeast(0L)
                    } else 0L
                    val raw = basePos + elapsedSinceUpdate
                    if (snapshot.durationMs > 0L) raw.coerceIn(0L, snapshot.durationMs) else raw
                } else {
                    val next = snapshot.positionMs + 500L
                    if (snapshot.durationMs > 0L) next.coerceAtMost(snapshot.durationMs) else next
                }
                _state.value = _state.value.copy(positionMs = computedPos)
            }
        }
    }

    private fun stopPositionTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    fun pausePlayback() {
        val c = currentController ?: return
        val s = _state.value
        if (!s.canPlayPause) return
        val pbState = c.playbackState?.state
        if (pbState == PlaybackState.STATE_PLAYING || pbState == PlaybackState.STATE_BUFFERING || s.isPlaying) {
            c.transportControls.pause()
        }
        stopPositionTicker()
    }

    fun playPlayback() {
        val c = currentController ?: return
        val s = _state.value
        if (!s.canPlayPause) return
        val pbState = c.playbackState?.state
        if (pbState != PlaybackState.STATE_PLAYING && !s.isPlaying) {
            c.transportControls.play()
        }
        syncPositionTicker()
    }

    fun togglePlayPause() {
        val c = currentController ?: return
        val s = _state.value
        if (!s.canPlayPause) return
        val controls = c.transportControls
        if (c.playbackState?.state == PlaybackState.STATE_PLAYING) {
            controls.pause()
        } else {
            controls.play()
        }
    }

    fun skipNext() {
        val c = currentController ?: return
        if (!_state.value.canSkipNext) return
        c.transportControls.skipToNext()
    }

    fun skipPrevious() {
        val c = currentController ?: return
        if (!_state.value.canSkipPrevious) return
        c.transportControls.skipToPrevious()
    }

    fun openNotificationAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    private fun unregisterFallbackCallback() {
        fallbackCallbackController?.let { c ->
            runCatching { c.unregisterCallback(fallbackCallback) }
        }
        fallbackCallbackController = null
    }

    private fun MediaController.toCandidate(): MediaSessionCandidate {
        val pb = playbackState
        val stateCode = pb?.state
        val meta = metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val positionMs = pb?.position?.coerceAtLeast(0L) ?: 0L
        return MediaSessionCandidate(
            packageName = packageName,
            isPlaying = stateCode == PlaybackState.STATE_PLAYING,
            hasActiveState = isActivePlaybackStateCode(stateCode),
            title = title,
            artist = artist,
            actions = pb?.actions ?: 0L,
            positionMs = positionMs,
            durationMs = durationMs
        )
    }
}
