package com.astra.app.media

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlayingState(
    val hasPermission: Boolean = false,
    val hasActiveSession: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val packageName: String = "",
    val isPlaying: Boolean = false,
    val albumArt: Bitmap? = null
)

/**
 * Universal NotificationListenerService + MediaSessionManager bridge (Phase 9)
 * supporting Spotify, YouTube Music, and any active Android media session.
 */
class AstraMediaListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var activeController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            MediaPlaybackController.publishFromController(activeController, hasPermission = true)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            MediaPlaybackController.publishFromController(activeController, hasPermission = true)
        }
    }

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindController(controllers)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaPlaybackController.attachService(this)
        val manager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
        sessionManager = manager
        val component = ComponentName(this, AstraMediaListenerService::class.java)
        runCatching {
            manager.addOnActiveSessionsChangedListener(sessionsListener, component)
            bindController(manager.getActiveSessions(component))
        }
    }

    override fun onListenerDisconnected() {
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsListener) }
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        MediaPlaybackController.detachService()
        super.onListenerDisconnected()
    }

    fun refreshNow() {
        val manager = sessionManager ?: return
        val component = ComponentName(this, AstraMediaListenerService::class.java)
        runCatching { bindController(manager.getActiveSessions(component)) }
    }

    private fun bindController(controllers: List<MediaController>?) {
        activeController?.unregisterCallback(controllerCallback)
        val preferred = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        activeController = preferred
        MediaPlaybackController.setActiveController(preferred)
        preferred?.registerCallback(controllerCallback)
        MediaPlaybackController.publishFromController(preferred, hasPermission = true)
    }
}

object MediaPlaybackController {

    private val _state = MutableStateFlow(NowPlayingState())
    val state: StateFlow<NowPlayingState> = _state.asStateFlow()

    @Volatile
    private var serviceRef: AstraMediaListenerService? = null

    @Volatile
    private var currentController: MediaController? = null

    fun attachService(service: AstraMediaListenerService) {
        serviceRef = service
    }

    fun detachService() {
        serviceRef = null
        currentController = null
    }

    fun setActiveController(controller: MediaController?) {
        currentController = controller
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?: return false
        return flat.contains(context.packageName)
    }

    fun syncPermissionAndRefresh(context: Context) {
        val granted = isNotificationAccessEnabled(context)
        if (!granted) {
            _state.value = NowPlayingState(hasPermission = false)
            return
        }
        val service = serviceRef
        if (service != null) {
            service.refreshNow()
        } else {
            val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            val component = ComponentName(context, AstraMediaListenerService::class.java)
            val controllers = runCatching { manager?.getActiveSessions(component) }.getOrNull()
            val chosen = controllers?.firstOrNull {
                it.playbackState?.state == PlaybackState.STATE_PLAYING
            } ?: controllers?.firstOrNull()
            currentController = chosen
            publishFromController(chosen, hasPermission = true)
        }
    }

    fun publishFromController(controller: MediaController?, hasPermission: Boolean) {
        if (controller == null) {
            _state.value = NowPlayingState(hasPermission = hasPermission, hasActiveSession = false)
            return
        }
        val meta = controller.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING

        _state.value = NowPlayingState(
            hasPermission = hasPermission,
            hasActiveSession = title.isNotBlank(),
            title = title,
            artist = artist,
            packageName = controller.packageName,
            isPlaying = playing,
            albumArt = art
        )
    }

    fun togglePlayPause() {
        val c = currentController ?: return
        val controls = c.transportControls
        if (c.playbackState?.state == PlaybackState.STATE_PLAYING) {
            controls.pause()
        } else {
            controls.play()
        }
    }

    fun skipNext() {
        currentController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        currentController?.transportControls?.skipToPrevious()
    }

    fun openNotificationAccessSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
