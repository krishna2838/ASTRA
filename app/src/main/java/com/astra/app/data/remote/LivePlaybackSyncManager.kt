package com.astra.app.data.remote

import android.content.Context
import android.os.Build
import android.util.Log
import com.astra.app.AstraApplication
import com.astra.app.media.InAppMusicPlayer
import com.astra.app.media.InAppPlayerState
import com.astra.app.media.MediaPlaybackController
import com.astra.app.media.NowPlayingState
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.decodeRecordOrNull
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import kotlin.math.abs

@Serializable
data class UserLivePlaybackRow(
    @SerialName("user_id") val userId: String,
    @SerialName("source_device_id") val sourceDeviceId: String = "",
    @SerialName("source_device_name") val sourceDeviceName: String = "",
    @SerialName("title") val title: String? = null,
    @SerialName("artist") val artist: String? = null,
    @SerialName("artwork_url") val artworkUrl: String? = null,
    @SerialName("is_playing") val isPlaying: Boolean = false,
    @SerialName("position_ms") val positionMs: Long = 0L,
    @SerialName("duration_ms") val durationMs: Long = 0L,
    @SerialName("remote_command") val remoteCommand: String? = null,
    @SerialName("command_id") val commandId: Long = 0L,
    @SerialName("handled_command_id") val handledCommandId: Long = 0L,
    @SerialName("updated_at") val updatedAt: String = ""
)

@Serializable
private data class SourcePlaybackPatch(
    @SerialName("source_device_id") val sourceDeviceId: String,
    @SerialName("source_device_name") val sourceDeviceName: String,
    @SerialName("title") val title: String?,
    @SerialName("artist") val artist: String?,
    @SerialName("artwork_url") val artworkUrl: String?,
    @SerialName("is_playing") val isPlaying: Boolean,
    @SerialName("position_ms") val positionMs: Long,
    @SerialName("duration_ms") val durationMs: Long,
    @SerialName("handled_command_id") val handledCommandId: Long,
    @SerialName("updated_at") val updatedAt: String
)

@Serializable
private data class RemoteCommandPatch(
    @SerialName("remote_command") val remoteCommand: String,
    @SerialName("command_id") val commandId: Long
)

data class RemotePlaybackState(
    val sourceDeviceId: String,
    val sourceDeviceName: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val isPlaying: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMillis: Long
) {
    fun toNowPlayingState(): NowPlayingState = NowPlayingState(
        hasPermission = true,
        hasActiveSession = true,
        title = title,
        artist = artist,
        packageName = "com.astra.app.remote",
        providerLabel = sourceDeviceName.ifBlank { "Other Device" },
        isPlaying = isPlaying,
        isMetadataMissing = false,
        canPlayPause = true,
        canSkipPrevious = true,
        canSkipNext = true,
        artworkUrl = artworkUrl,
        positionMs = positionMs,
        durationMs = durationMs
    )
}

internal const val LIVE_PLAYBACK_STALE_WINDOW_MS: Long = 10L * 60_000L
internal const val PENDING_COMMAND_EXPIRY_MS: Long = 2_500L
internal const val REMOTE_CMD_PLAY = "PLAY"
internal const val REMOTE_CMD_PAUSE = "PAUSE"
internal const val REMOTE_CMD_NEXT = "NEXT"
internal const val REMOTE_CMD_PREVIOUS = "PREVIOUS"
internal const val REMOTE_CMD_STOP = "STOP"

internal enum class PlaybackActionOp {
    PLAY,
    PAUSE,
    NO_OP
}

internal data class PendingCommandLock(
    val commandId: Long = 0L,
    val command: String = "",
    val optimisticIsPlaying: Boolean? = null,
    val issuedAtMillis: Long = 0L
)

internal fun resolveIdempotentPlaybackOp(
    command: String,
    currentlyPlaying: Boolean
): PlaybackActionOp = when (command.trim().uppercase()) {
    REMOTE_CMD_PLAY -> if (!currentlyPlaying) PlaybackActionOp.PLAY else PlaybackActionOp.NO_OP
    REMOTE_CMD_PAUSE -> if (currentlyPlaying) PlaybackActionOp.PAUSE else PlaybackActionOp.NO_OP
    else -> PlaybackActionOp.NO_OP
}

internal fun shouldIgnoreStaleRemoteRow(
    row: UserLivePlaybackRow,
    pendingLock: PendingCommandLock?,
    nowMillis: Long = System.currentTimeMillis()
): Boolean {
    val lock = pendingLock ?: return false
    if (lock.commandId <= 0L) return false
    if ((nowMillis - lock.issuedAtMillis) > PENDING_COMMAND_EXPIRY_MS) return false
    if (row.title.isNullOrBlank()) return false
    return row.handledCommandId < lock.commandId
}

internal fun resolveRemotePlaybackState(
    row: UserLivePlaybackRow?,
    currentDeviceId: String,
    nowMillis: Long = System.currentTimeMillis(),
    expectedUserId: String? = null
): RemotePlaybackState? {
    if (row == null) return null
    if (!expectedUserId.isNullOrBlank() && row.userId != expectedUserId) return null
    if (row.sourceDeviceId.isBlank() || row.sourceDeviceId == currentDeviceId) return null
    val title = row.title?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val updatedAtMillis = parseIsoTimestampMillis(row.updatedAt)
    if (updatedAtMillis <= 0L) return null
    val ageMs = nowMillis - updatedAtMillis
    if (ageMs > LIVE_PLAYBACK_STALE_WINDOW_MS) return null
    return RemotePlaybackState(
        sourceDeviceId = row.sourceDeviceId,
        sourceDeviceName = row.sourceDeviceName.ifBlank { "Other Device" },
        title = title,
        artist = row.artist?.trim().orEmpty(),
        artworkUrl = row.artworkUrl?.trim()?.takeIf { it.isNotEmpty() },
        isPlaying = row.isPlaying,
        positionMs = row.positionMs.coerceAtLeast(0L),
        durationMs = row.durationMs.coerceAtLeast(0L),
        updatedAtMillis = updatedAtMillis
    )
}

internal fun extractPendingRemoteCommand(
    row: UserLivePlaybackRow?,
    currentDeviceId: String,
    lastHandledCommandId: Long,
    expectedUserId: String? = null
): Pair<String, Long>? {
    if (row == null) return null
    if (!expectedUserId.isNullOrBlank() && row.userId != expectedUserId) return null
    if (row.sourceDeviceId.isBlank() || row.sourceDeviceId != currentDeviceId) return null
    if (row.commandId <= lastHandledCommandId) return null
    val cmd = row.remoteCommand?.trim()?.uppercase()?.takeIf { it.isNotEmpty() } ?: return null
    return cmd to row.commandId
}

private data class LocalPlaybackPublishCandidate(
    val active: Boolean = false,
    val title: String? = null,
    val artist: String? = null,
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
) {
    fun stateSignatureMatches(other: LocalPlaybackPublishCandidate): Boolean =
        active == other.active &&
            title == other.title &&
            artist == other.artist &&
            artworkUrl == other.artworkUrl &&
            isPlaying == other.isPlaying &&
            durationMs == other.durationMs
}

/**
 * Real-time Supabase WebSocket + PostgREST playback continuity engine for signed-in users.
 *
 * - Source devices publish state transitions (play/pause/track/stop) with 0ms delay and debounce
 *   only position progress ticks, updating playback columns without overwriting `remote_command`.
 * - Receiver devices subscribe via Supabase Realtime (`live_playback:$authUid`) with a 10s fallback
 *   check only when disconnected, and send explicit idempotent commands (`PLAY`, `PAUSE`, `NEXT`,
 *   `PREVIOUS`, `STOP`) protected by an optimistic `pendingCommandId` lock.
 */
object LivePlaybackSyncManager {

    private const val TAG = "LivePlaybackSync"
    private const val TABLE_NAME = "user_live_playback"
    private const val POSITION_DEBOUNCE_MS = 400L
    private const val POSITION_DELTA_THRESHOLD_MS = 3_000L
    const val FALLBACK_POLL_INTERVAL_MS = 10_000L

    private val fallbackScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()

    private val _remotePlaybackState = MutableStateFlow<RemotePlaybackState?>(null)
    val remotePlaybackState: StateFlow<RemotePlaybackState?> = _remotePlaybackState.asStateFlow()

    private val localExternalDismissedFlow = MutableStateFlow(false)

    @Volatile
    private var activeUserId: String? = null

    @Volatile
    private var publisherJob: Job? = null

    @Volatile
    private var positionDebounceJob: Job? = null

    @Volatile
    private var activeChannel: RealtimeChannel? = null

    @Volatile
    private var subscribedChannelUserId: String? = null

    @Volatile
    private var hasPublishedAsSource: Boolean = false

    @Volatile
    private var lastHandledCommandId: Long = 0L

    @Volatile
    private var highestSeenCommandId: Long = 0L

    @Volatile
    private var pendingCommandLock: PendingCommandLock? = null

    @Volatile
    private var lastObservedRow: UserLivePlaybackRow? = null

    @Volatile
    private var suppressedRemoteUpdatedAt: String? = null

    @Volatile
    private var lastPushedPositionMs: Long = 0L

    private fun appScopeFor(context: Context): CoroutineScope =
        (context.applicationContext as? AstraApplication)?.applicationScope ?: fallbackScope

    private fun sourceDeviceName(): String =
        Build.MODEL?.trim()?.takeIf { it.isNotEmpty() } ?: "Android Device"

    private suspend fun resolveAuthenticatedUid(expectedSanitizedUserId: String): String? {
        val sanitized = UserSessionManager.sanitizeUserId(expectedSanitizedUserId)
        if (sanitized == UserSessionManager.GUEST_USER_ID || sanitized.isBlank()) return null
        val client = SupabaseManager.clientOrNull() ?: return null
        runCatching { client.auth.awaitInitialization() }
        val authUid = client.auth.currentUserOrNull()?.id ?: return null
        if (UserSessionManager.sanitizeUserId(authUid) != sanitized) return null
        return authUid
    }

    fun notifyLocalExternalDismissed(dismissed: Boolean) {
        localExternalDismissedFlow.value = dismissed
    }

    fun startPublishingForUser(context: Context, userId: String) {
        val appContext = context.applicationContext
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        if (sanitized == UserSessionManager.GUEST_USER_ID || sanitized.isBlank() || !SupabaseManager.hasValidConfig()) {
            stopAndClearSession()
            return
        }
        if (activeUserId == sanitized && publisherJob?.isActive == true) {
            return
        }
        stopAndClearSession()
        activeUserId = sanitized

        val scope = appScopeFor(appContext)
        publisherJob = scope.launch {
            var previousCandidate: LocalPlaybackPublishCandidate? = null
            combine(
                InAppMusicPlayer.state,
                MediaPlaybackController.state,
                localExternalDismissedFlow
            ) { inApp, external, externalDismissed ->
                buildLocalCandidate(inApp, external, externalDismissed)
            }.collect { candidate ->
                if (activeUserId != sanitized) return@collect

                val prev = previousCandidate
                val stateChanged = prev == null || !candidate.stateSignatureMatches(prev)
                if (stateChanged) {
                    previousCandidate = candidate
                    positionDebounceJob?.cancel()

                    if (!candidate.active && !hasPublishedAsSource) {
                        return@collect
                    }
                    if (candidate.active && !candidate.isPlaying && !hasPublishedAsSource) {
                        // Do not clobber another device's active playback row if this device started idle/paused
                        return@collect
                    }
                    // 0ms immediate push on play, pause, track switch, or stop/dismiss
                    publishCandidate(
                        appContext = appContext,
                        expectedSanitizedUserId = sanitized,
                        candidate = candidate
                    )
                } else if (candidate.active &&
                    candidate.isPlaying &&
                    hasPublishedAsSource &&
                    abs(candidate.positionMs - lastPushedPositionMs) >= POSITION_DELTA_THRESHOLD_MS
                ) {
                    previousCandidate = candidate
                    positionDebounceJob?.cancel()
                    positionDebounceJob = scope.launch {
                        delay(POSITION_DEBOUNCE_MS)
                        publishCandidate(
                            appContext = appContext,
                            expectedSanitizedUserId = sanitized,
                            candidate = candidate
                        )
                    }
                }
            }
        }
    }

    /**
     * Subscribes to Supabase Realtime `user_live_playback` changes while `MainActivity` is STARTED,
     * falling back to a 10s poll ONLY when WebSocket status is disconnected.
     */
    suspend fun runForegroundRealtimeSession(
        context: Context,
        userId: String
    ) {
        val appContext = context.applicationContext
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        if (sanitized == UserSessionManager.GUEST_USER_ID || sanitized.isBlank() || !SupabaseManager.hasValidConfig()) {
            stopAndClearSession()
            return
        }
        startPublishingForUser(appContext, sanitized)

        val authUid = resolveAuthenticatedUid(sanitized) ?: return
        val client = SupabaseManager.clientOrNull() ?: return
        val deviceId = UserSessionManager.getOrCreateDeviceId(appContext)

        if (subscribedChannelUserId != null && subscribedChannelUserId != authUid) {
            unsubscribeCurrentChannel()
        }

        // Initial fetch immediately when entering foreground
        pollOnce(appContext, sanitized)

        val channel = client.channel("live_playback:$authUid")
        val changeFlow = channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = TABLE_NAME
            filter("user_id", FilterOperator.EQ, authUid)
        }
        activeChannel = channel
        subscribedChannelUserId = authUid

        try {
            coroutineScope {
                val collectorJob = launch {
                    changeFlow.collect { action ->
                        if (activeUserId != sanitized) return@collect
                        val row = when (action) {
                            is PostgresAction.Insert -> action.decodeRecordOrNull<UserLivePlaybackRow>()
                            is PostgresAction.Update -> action.decodeRecordOrNull<UserLivePlaybackRow>()
                            else -> null
                        } ?: return@collect
                        handleIncomingRow(
                            appContext = appContext,
                            expectedSanitizedUserId = sanitized,
                            expectedAuthUid = authUid,
                            deviceId = deviceId,
                            row = row
                        )
                    }
                }

                runCatching {
                    client.realtime.connect()
                    channel.subscribe()
                }.onFailure { err ->
                    if (err is CancellationException) throw err
                    Log.w(TAG, "Realtime subscription connect error; 10s fallback active", err)
                }

                val fallbackJob = launch {
                    while (isActive && activeUserId == sanitized) {
                        delay(FALLBACK_POLL_INTERVAL_MS)
                        val realtimeConnected = client.realtime.status.value == Realtime.Status.CONNECTED &&
                            channel.status.value == RealtimeChannel.Status.SUBSCRIBED
                        if (!realtimeConnected) {
                            pollOnce(appContext, sanitized)
                        }
                    }
                }

                try {
                    collectorJob.join()
                } finally {
                    fallbackJob.cancel()
                    collectorJob.cancel()
                }
            }
        } finally {
            unsubscribeChannelInstance(channel)
        }
    }

    private fun buildLocalCandidate(
        inApp: InAppPlayerState,
        external: NowPlayingState,
        externalDismissed: Boolean
    ): LocalPlaybackPublishCandidate {
        val track = inApp.currentTrack
        if (track != null && !inApp.isDismissed) {
            return LocalPlaybackPublishCandidate(
                active = true,
                title = track.title.trim().takeIf { it.isNotEmpty() },
                artist = track.artist.trim().takeIf { it.isNotEmpty() },
                artworkUrl = track.artworkUrl.trim().takeIf { it.isNotEmpty() },
                isPlaying = inApp.isPlaying,
                positionMs = inApp.currentPositionMs.coerceAtLeast(0L),
                durationMs = inApp.durationMs.coerceAtLeast(0L)
            )
        }
        if (!externalDismissed &&
            external.hasPermission &&
            external.hasActiveSession &&
            external.title.isNotBlank() &&
            !external.isMetadataMissing
        ) {
            return LocalPlaybackPublishCandidate(
                active = true,
                title = external.title.trim(),
                artist = external.artist.trim().takeIf { it.isNotEmpty() },
                artworkUrl = null,
                isPlaying = external.isPlaying,
                positionMs = external.positionMs.coerceAtLeast(0L),
                durationMs = external.durationMs.coerceAtLeast(0L)
            )
        }
        return LocalPlaybackPublishCandidate(active = false)
    }

    private suspend fun publishCandidate(
        appContext: Context,
        expectedSanitizedUserId: String,
        candidate: LocalPlaybackPublishCandidate,
        handledCommandIdOverride: Long? = null,
        isPlayingOverride: Boolean? = null
    ) {
        if (activeUserId != expectedSanitizedUserId) return
        val authUid = resolveAuthenticatedUid(expectedSanitizedUserId) ?: return
        val client = SupabaseManager.clientOrNull() ?: return
        val deviceId = UserSessionManager.getOrCreateDeviceId(appContext)
        val deviceName = sourceDeviceName()

        syncMutex.withLock {
            if (activeUserId != expectedSanitizedUserId) return@withLock
            val currentSessionUid = client.auth.currentUserOrNull()?.id ?: return@withLock
            if (currentSessionUid != authUid) return@withLock

            runCatching {
                val liveCandidate = buildLocalCandidate(
                    InAppMusicPlayer.state.value,
                    MediaPlaybackController.state.value,
                    localExternalDismissedFlow.value
                )
                val effective = if (candidate.active && liveCandidate.active && isPlayingOverride == null) {
                    liveCandidate
                } else {
                    candidate
                }
                val finalActive = effective.active && isPlayingOverride != false || effective.active && effective.title != null
                val finalTitle = if (effective.active) effective.title else null
                val finalIsPlaying = when {
                    isPlayingOverride != null -> isPlayingOverride
                    finalTitle != null -> effective.isPlaying
                    else -> false
                }
                val finalHandledId = maxOf(lastHandledCommandId, handledCommandIdOverride ?: 0L)
                lastHandledCommandId = finalHandledId
                val nowIso = Instant.now().toString()

                val patch = SourcePlaybackPatch(
                    sourceDeviceId = deviceId,
                    sourceDeviceName = deviceName,
                    title = finalTitle,
                    artist = if (finalTitle != null) effective.artist else null,
                    artworkUrl = if (finalTitle != null) effective.artworkUrl else null,
                    isPlaying = finalIsPlaying,
                    positionMs = if (finalTitle != null) effective.positionMs else 0L,
                    durationMs = if (finalTitle != null) effective.durationMs else 0L,
                    handledCommandId = finalHandledId,
                    updatedAt = nowIso
                )

                // Update ONLY playback + handled_command_id columns so concurrent remote_command writes are never clobbered
                val updatedRows = client.postgrest
                    .from(TABLE_NAME)
                    .update(patch) {
                        filter { eq("user_id", authUid) }
                        select()
                    }
                    .decodeList<UserLivePlaybackRow>()

                val savedRow = if (updatedRows.isNotEmpty()) {
                    updatedRows.first()
                } else {
                    val insertedRow = UserLivePlaybackRow(
                        userId = authUid,
                        sourceDeviceId = patch.sourceDeviceId,
                        sourceDeviceName = patch.sourceDeviceName,
                        title = patch.title,
                        artist = patch.artist,
                        artworkUrl = patch.artworkUrl,
                        isPlaying = patch.isPlaying,
                        positionMs = patch.positionMs,
                        durationMs = patch.durationMs,
                        remoteCommand = null,
                        commandId = highestSeenCommandId,
                        handledCommandId = patch.handledCommandId,
                        updatedAt = nowIso
                    )
                    client.postgrest
                        .from(TABLE_NAME)
                        .upsert(insertedRow) {
                            onConflict = "user_id"
                        }
                    insertedRow
                }

                lastObservedRow = savedRow
                lastPushedPositionMs = savedRow.positionMs
                hasPublishedAsSource = finalTitle != null
                if (hasPublishedAsSource) {
                    _remotePlaybackState.value = null
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                Log.w(TAG, "publishCandidate failed", err)
            }
        }
    }

    suspend fun pollOnce(
        context: Context,
        userId: String
    ) {
        val appContext = context.applicationContext
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        if (sanitized == UserSessionManager.GUEST_USER_ID || sanitized.isBlank()) {
            _remotePlaybackState.value = null
            return
        }
        val authUid = resolveAuthenticatedUid(sanitized) ?: return
        val client = SupabaseManager.clientOrNull() ?: return
        val deviceId = UserSessionManager.getOrCreateDeviceId(appContext)

        val row = runCatching {
            client.postgrest
                .from(TABLE_NAME)
                .select {
                    filter { eq("user_id", authUid) }
                }
                .decodeSingleOrNull<UserLivePlaybackRow>()
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "pollOnce select failed", err)
        }.getOrNull()

        if (row == null) {
            syncMutex.withLock {
                if (activeUserId == sanitized) {
                    _remotePlaybackState.value = null
                }
            }
            return
        }
        handleIncomingRow(appContext, sanitized, authUid, deviceId, row)
    }

    private suspend fun handleIncomingRow(
        appContext: Context,
        expectedSanitizedUserId: String,
        expectedAuthUid: String,
        deviceId: String,
        row: UserLivePlaybackRow
    ) {
        if (row.userId != expectedAuthUid) return
        var pendingCommand: Pair<String, Long>? = null

        syncMutex.withLock {
            if (activeUserId != expectedSanitizedUserId) return@withLock
            val currentSessionUid = SupabaseManager.clientOrNull()?.auth?.currentUserOrNull()?.id ?: return@withLock
            if (currentSessionUid != expectedAuthUid) return@withLock

            lastObservedRow = row
            highestSeenCommandId = maxOf(highestSeenCommandId, row.commandId, row.handledCommandId)

            if (row.sourceDeviceId == deviceId) {
                _remotePlaybackState.value = null
                val cmd = extractPendingRemoteCommand(
                    row = row,
                    currentDeviceId = deviceId,
                    lastHandledCommandId = lastHandledCommandId,
                    expectedUserId = expectedAuthUid
                )
                if (cmd != null) {
                    lastHandledCommandId = cmd.second
                    pendingCommand = cmd
                }
            } else {
                val now = System.currentTimeMillis()
                if (shouldIgnoreStaleRemoteRow(row, pendingCommandLock, now)) {
                    return@withLock
                }
                pendingCommandLock?.let { lock ->
                    if (row.handledCommandId >= lock.commandId || (now - lock.issuedAtMillis) > PENDING_COMMAND_EXPIRY_MS) {
                        pendingCommandLock = null
                    }
                }

                val resolved = resolveRemotePlaybackState(
                    row = row,
                    currentDeviceId = deviceId,
                    nowMillis = now,
                    expectedUserId = expectedAuthUid
                )
                if (resolved == null) {
                    suppressedRemoteUpdatedAt = null
                    _remotePlaybackState.value = null
                } else {
                    if (suppressedRemoteUpdatedAt != null &&
                        (row.updatedAt != suppressedRemoteUpdatedAt && row.isPlaying)
                    ) {
                        suppressedRemoteUpdatedAt = null
                    }
                    _remotePlaybackState.value = if (suppressedRemoteUpdatedAt == row.updatedAt) {
                        null
                    } else {
                        resolved
                    }
                }
            }
        }

        pendingCommand?.let { (cmd, cmdId) ->
            executeCommandOnLocalSource(appContext, expectedSanitizedUserId, cmd, cmdId)
        }
    }

    private suspend fun executeCommandOnLocalSource(
        appContext: Context,
        expectedSanitizedUserId: String,
        command: String,
        commandId: Long
    ) {
        val useInApp = InAppMusicPlayer.state.value.currentTrack != null
        val currentlyPlaying = if (useInApp) {
            InAppMusicPlayer.state.value.isPlaying
        } else {
            MediaPlaybackController.state.value.isPlaying
        }

        var overrideIsPlaying: Boolean? = null
        var stopped = false

        withContext(Dispatchers.Main.immediate) {
            when (command) {
                REMOTE_CMD_PLAY -> {
                    if (resolveIdempotentPlaybackOp(command, currentlyPlaying) == PlaybackActionOp.PLAY) {
                        if (useInApp) InAppMusicPlayer.play()
                        else MediaPlaybackController.playPlayback()
                    }
                    overrideIsPlaying = true
                }
                REMOTE_CMD_PAUSE -> {
                    if (resolveIdempotentPlaybackOp(command, currentlyPlaying) == PlaybackActionOp.PAUSE) {
                        if (useInApp) InAppMusicPlayer.pause()
                        else MediaPlaybackController.pausePlayback()
                    }
                    overrideIsPlaying = false
                }
                REMOTE_CMD_NEXT -> {
                    if (useInApp) InAppMusicPlayer.next()
                    else MediaPlaybackController.skipNext()
                }
                REMOTE_CMD_PREVIOUS -> {
                    if (useInApp) InAppMusicPlayer.previous()
                    else MediaPlaybackController.skipPrevious()
                }
                REMOTE_CMD_STOP -> {
                    stopped = true
                    overrideIsPlaying = false
                    if (useInApp) {
                        InAppMusicPlayer.stopAndClear(dismissed = true)
                    } else {
                        MediaPlaybackController.pausePlayback()
                        localExternalDismissedFlow.value = true
                    }
                }
            }
        }

        if (command == REMOTE_CMD_NEXT || command == REMOTE_CMD_PREVIOUS) {
            delay(250L)
        }
        val candidate = if (stopped) {
            LocalPlaybackPublishCandidate(active = false)
        } else {
            buildLocalCandidate(
                InAppMusicPlayer.state.value,
                MediaPlaybackController.state.value,
                localExternalDismissedFlow.value
            )
        }
        publishCandidate(
            appContext = appContext,
            expectedSanitizedUserId = expectedSanitizedUserId,
            candidate = candidate,
            handledCommandIdOverride = commandId,
            isPlayingOverride = overrideIsPlaying
        )
    }

    fun sendRemoteCommand(
        context: Context,
        userId: String,
        command: String
    ) {
        val appContext = context.applicationContext
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        if (sanitized == UserSessionManager.GUEST_USER_ID || sanitized.isBlank()) return
        val normalizedCmd = command.trim().uppercase()
        if (normalizedCmd.isEmpty()) return

        val now = System.currentTimeMillis()
        val optimisticPlaying = when (normalizedCmd) {
            REMOTE_CMD_PLAY -> true
            REMOTE_CMD_PAUSE, REMOTE_CMD_STOP -> false
            else -> null
        }
        val predictedCmdId = maxOf(highestSeenCommandId, lastObservedRow?.commandId ?: 0L) + 1L
        highestSeenCommandId = predictedCmdId
        pendingCommandLock = PendingCommandLock(
            commandId = predictedCmdId,
            command = normalizedCmd,
            optimisticIsPlaying = optimisticPlaying,
            issuedAtMillis = now
        )

        when (normalizedCmd) {
            REMOTE_CMD_PLAY -> {
                _remotePlaybackState.value = _remotePlaybackState.value?.copy(isPlaying = true)
            }
            REMOTE_CMD_PAUSE -> {
                _remotePlaybackState.value = _remotePlaybackState.value?.copy(isPlaying = false)
            }
            REMOTE_CMD_STOP -> {
                suppressedRemoteUpdatedAt = lastObservedRow?.updatedAt
                _remotePlaybackState.value = null
            }
        }

        appScopeFor(appContext).launch {
            val authUid = resolveAuthenticatedUid(sanitized) ?: return@launch
            val client = SupabaseManager.clientOrNull() ?: return@launch
            syncMutex.withLock {
                if (activeUserId != sanitized) return@withLock
                val currentSessionUid = client.auth.currentUserOrNull()?.id ?: return@withLock
                if (currentSessionUid != authUid) return@withLock

                runCatching {
                    val freshRow = runCatching {
                        client.postgrest
                            .from(TABLE_NAME)
                            .select { filter { eq("user_id", authUid) } }
                            .decodeSingleOrNull<UserLivePlaybackRow>()
                    }.getOrNull() ?: lastObservedRow

                    val serverMaxId = maxOf(freshRow?.commandId ?: 0L, freshRow?.handledCommandId ?: 0L)
                    val nextCmdId = maxOf(predictedCmdId, serverMaxId + 1L)
                    highestSeenCommandId = nextCmdId
                    pendingCommandLock = PendingCommandLock(
                        commandId = nextCmdId,
                        command = normalizedCmd,
                        optimisticIsPlaying = optimisticPlaying,
                        issuedAtMillis = System.currentTimeMillis()
                    )

                    client.postgrest
                        .from(TABLE_NAME)
                        .update(
                            RemoteCommandPatch(
                                remoteCommand = normalizedCmd,
                                commandId = nextCmdId
                            )
                        ) {
                            filter { eq("user_id", authUid) }
                        }
                }.onFailure { err ->
                    if (err is CancellationException) throw err
                    Log.w(TAG, "sendRemoteCommand($normalizedCmd) failed", err)
                }
            }
        }
    }

    private fun unsubscribeCurrentChannel() {
        val ch = activeChannel
        activeChannel = null
        subscribedChannelUserId = null
        if (ch != null) {
            fallbackScope.launch {
                unsubscribeChannelInstance(ch)
            }
        }
    }

    private suspend fun unsubscribeChannelInstance(channel: RealtimeChannel) {
        if (activeChannel === channel) {
            activeChannel = null
            subscribedChannelUserId = null
        }
        runCatching { channel.unsubscribe() }
        runCatching {
            SupabaseManager.clientOrNull()?.realtime?.removeChannel(channel)
        }
    }

    fun stopAndClearSession() {
        activeUserId = null
        publisherJob?.cancel()
        publisherJob = null
        positionDebounceJob?.cancel()
        positionDebounceJob = null
        unsubscribeCurrentChannel()
        hasPublishedAsSource = false
        lastHandledCommandId = 0L
        highestSeenCommandId = 0L
        pendingCommandLock = null
        lastObservedRow = null
        suppressedRemoteUpdatedAt = null
        lastPushedPositionMs = 0L
        localExternalDismissedFlow.value = false
        _remotePlaybackState.value = null
    }
}
