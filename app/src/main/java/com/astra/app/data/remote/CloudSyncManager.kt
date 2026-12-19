package com.astra.app.data.remote

import android.content.Context
import android.util.Log
import com.astra.app.AstraApplication
import com.astra.app.data.repository.AstraRepository
import com.astra.app.widget.PlannerWidgetUpdater
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant
import java.time.OffsetDateTime
import java.util.concurrent.ConcurrentHashMap

internal enum class SignInSyncDecision {
    APPLY_CLOUD_ONLY,
    MERGE_AND_PUSH,
    PUSH_LOCAL_ONLY,
    NO_OP_EMPTY
}

internal fun resolveSignInSyncDecision(
    hasCloudVault: Boolean,
    hasMeaningfulLocal: Boolean
): SignInSyncDecision = when {
    hasCloudVault && !hasMeaningfulLocal -> SignInSyncDecision.APPLY_CLOUD_ONLY
    hasCloudVault && hasMeaningfulLocal -> SignInSyncDecision.MERGE_AND_PUSH
    !hasCloudVault && hasMeaningfulLocal -> SignInSyncDecision.PUSH_LOCAL_ONLY
    else -> SignInSyncDecision.NO_OP_EMPTY
}

internal interface SignInSyncAdapter {
    suspend fun fetchCloudVault(): UserCloudVaultRow?
    suspend fun hasMeaningfulLocalData(): Boolean
    suspend fun applyCloudSnapshot(snapshot: AstraCloudSnapshot, mergeWithLocal: Boolean)
    suspend fun exportLocalSnapshot(): AstraCloudSnapshot
    suspend fun pushCloudVault(snapshot: AstraCloudSnapshot, updatedAtIso: String)
    fun markProfileSetupCompleted(completed: Boolean)
    fun markSynced(timestampMillis: Long)
}

internal suspend fun executeSignInSyncPlan(
    adapter: SignInSyncAdapter,
    nowMillis: () -> Long = { System.currentTimeMillis() }
): Boolean {
    val cloudRow = adapter.fetchCloudVault()
    val localHasData = adapter.hasMeaningfulLocalData()
    return when (resolveSignInSyncDecision(cloudRow != null, localHasData)) {
        SignInSyncDecision.APPLY_CLOUD_ONLY -> {
            val cloud = cloudRow ?: return false
            // Case A: Cloud exists & local DB is empty -> apply cloud only, NEVER overwrite cloud
            adapter.applyCloudSnapshot(cloud.snapshot, mergeWithLocal = false)
            val setupDone = cloud.snapshot.preferences?.profileSetupCompleted
                ?: (cloud.snapshot.profile != null)
            adapter.markProfileSetupCompleted(setupDone)
            val cloudTs = parseIsoTimestampMillis(cloud.updatedAt).takeIf { it > 0L } ?: nowMillis()
            adapter.markSynced(cloudTs)
            true
        }

        SignInSyncDecision.MERGE_AND_PUSH -> {
            val cloud = cloudRow ?: return false
            // Case B: Both have data -> merge cleanly and push merged state
            adapter.applyCloudSnapshot(cloud.snapshot, mergeWithLocal = true)
            val mergedSnapshot = adapter.exportLocalSnapshot()
            val ts = nowMillis()
            adapter.pushCloudVault(mergedSnapshot, Instant.ofEpochMilli(ts).toString())
            adapter.markSynced(ts)
            true
        }

        SignInSyncDecision.PUSH_LOCAL_ONLY -> {
            // Case C: First backup from phone with existing local data
            val localSnapshot = adapter.exportLocalSnapshot()
            val ts = nowMillis()
            adapter.pushCloudVault(localSnapshot, Instant.ofEpochMilli(ts).toString())
            adapter.markSynced(ts)
            true
        }

        SignInSyncDecision.NO_OP_EMPTY -> false
    }
}

internal fun parseIsoTimestampMillis(raw: String?): Long {
    val cleaned = raw?.trim().orEmpty()
    if (cleaned.isEmpty()) return 0L
    return runCatching { OffsetDateTime.parse(cleaned).toInstant().toEpochMilli() }
        .getOrElse {
            runCatching { Instant.parse(cleaned).toEpochMilli() }.getOrDefault(0L)
        }
}

object CloudSyncManager {

    private const val TAG = "CloudSyncManager"
    private const val VAULT_TABLE = "user_cloud_vault"
    private const val DEBOUNCE_MS = 2_500L

    private val fallbackScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncMutex = Mutex()
    private val debounceJobs = ConcurrentHashMap<String, Job>()
    private val inFlightSignInSyncUsers = ConcurrentHashMap.newKeySet<String>()
    private val completedSignInSyncUsers = ConcurrentHashMap.newKeySet<String>()

    private val _syncState = MutableStateFlow<CloudSyncStatus>(CloudSyncStatus.Idle)
    val syncState: StateFlow<CloudSyncStatus> = _syncState.asStateFlow()

    @Volatile
    private var postSyncPhotoDownloader: (suspend (Context, String, AstraRepository) -> Unit)? = null

    internal fun registerPhotoDownloader(handler: suspend (Context, String, AstraRepository) -> Unit) {
        postSyncPhotoDownloader = handler
    }

    fun isInitialSignInSyncCompleted(userId: String): Boolean =
        UserSessionManager.sanitizeUserId(userId) in completedSignInSyncUsers

    private fun appScopeFor(context: Context): CoroutineScope =
        (context.applicationContext as? AstraApplication)?.applicationScope ?: fallbackScope

    private fun isAuthenticatedMatchingSession(
        appContext: Context,
        sanitizedUserId: String
    ): Boolean {
        if (sanitizedUserId == UserSessionManager.GUEST_USER_ID || sanitizedUserId.isBlank()) return false
        val auth = AuthRepository.authState.value as? AuthState.Authenticated ?: return false
        if (UserSessionManager.sanitizeUserId(auth.userId) != sanitizedUserId) return false
        val activeLocalUser = UserSessionManager.getActiveUserId(appContext)
        if (UserSessionManager.sanitizeUserId(activeLocalUser) != sanitizedUserId) return false
        val supaUid = SupabaseManager.clientOrNull()?.auth?.currentUserOrNull()?.id ?: return false
        return UserSessionManager.sanitizeUserId(supaUid) == sanitizedUserId
    }

    private suspend fun resolveAuthenticatedUid(userId: String): String? {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        if (sanitized == UserSessionManager.GUEST_USER_ID || sanitized.isBlank()) return null
        val auth = AuthRepository.authState.value as? AuthState.Authenticated ?: return null
        if (UserSessionManager.sanitizeUserId(auth.userId) != sanitized) return null
        val client = SupabaseManager.clientOrNull() ?: return null
        runCatching { client.auth.awaitInitialization() }
        val authUid = client.auth.currentUserOrNull()?.id ?: return null
        if (UserSessionManager.sanitizeUserId(authUid) != sanitized) return null
        return authUid
    }

    private fun isStillActiveAuthenticatedSession(
        appContext: Context,
        expectedSanitizedUserId: String,
        expectedAuthUid: String
    ): Boolean {
        val auth = AuthRepository.authState.value as? AuthState.Authenticated ?: return false
        if (UserSessionManager.sanitizeUserId(auth.userId) != expectedSanitizedUserId) return false
        val currentSessionUser = SupabaseManager.clientOrNull()?.auth?.currentUserOrNull()?.id ?: return false
        if (currentSessionUser != expectedAuthUid) return false
        val activeLocalUser = UserSessionManager.getActiveUserId(appContext)
        return UserSessionManager.sanitizeUserId(activeLocalUser) == expectedSanitizedUserId
    }

    fun cancelDebouncedPush(userId: String) {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        debounceJobs.remove(sanitized)?.cancel()
    }

    fun cancelPendingSyncForUser(userId: String) {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        cancelDebouncedPush(sanitized)
        completedSignInSyncUsers.remove(sanitized)
        inFlightSignInSyncUsers.remove(sanitized)
    }

    private fun buildSignInAdapter(
        appContext: Context,
        sanitizedUserId: String,
        authUid: String,
        client: io.github.jan.supabase.SupabaseClient,
        deviceId: String,
        repository: AstraRepository,
        onPulledCloudData: () -> Unit
    ): SignInSyncAdapter = object : SignInSyncAdapter {
        override suspend fun fetchCloudVault(): UserCloudVaultRow? {
            return client.postgrest
                .from(VAULT_TABLE)
                .select {
                    filter { eq("user_id", authUid) }
                }
                .decodeSingleOrNull<UserCloudVaultRow>()
        }

        override suspend fun hasMeaningfulLocalData(): Boolean =
            repository.hasMeaningfulLocalData()

        override suspend fun applyCloudSnapshot(
            snapshot: AstraCloudSnapshot,
            mergeWithLocal: Boolean
        ) {
            onPulledCloudData()
            repository.applyCloudSnapshot(
                context = appContext,
                userId = sanitizedUserId,
                snapshot = snapshot,
                mergeWithLocal = mergeWithLocal
            )
        }

        override suspend fun exportLocalSnapshot(): AstraCloudSnapshot =
            repository.exportFullUserSnapshot(appContext, sanitizedUserId, deviceId)

        override suspend fun pushCloudVault(
            snapshot: AstraCloudSnapshot,
            updatedAtIso: String
        ) {
            val row = UserCloudVaultRow(
                userId = authUid,
                schemaVersion = snapshot.schemaVersion,
                snapshot = snapshot,
                lastDeviceId = deviceId,
                updatedAt = updatedAtIso
            )
            client.postgrest
                .from(VAULT_TABLE)
                .upsert(row) {
                    onConflict = "user_id"
                }
        }

        override fun markProfileSetupCompleted(completed: Boolean) {
            if (completed) {
                UserSessionManager.setProfileSetupCompleted(appContext, sanitizedUserId, true)
                UserSessionManager.markOnboardingCompleted(appContext, sanitizedUserId)
            }
        }

        override fun markSynced(timestampMillis: Long) {
            UserSessionManager.setLastCloudSyncedAtMillis(appContext, sanitizedUserId, timestampMillis)
            UserSessionManager.setPendingLocalChanges(appContext, sanitizedUserId, false)
            _syncState.value = CloudSyncStatus.Synced(timestampMillis)
        }
    }

    suspend fun syncOnSignIn(
        context: Context,
        userId: String,
        repository: AstraRepository
    ): Boolean {
        val appContext = context.applicationContext
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val authUid = resolveAuthenticatedUid(sanitizedUserId) ?: return false
        val client = SupabaseManager.clientOrNull() ?: return false
        val deviceId = UserSessionManager.getOrCreateDeviceId(appContext)

        inFlightSignInSyncUsers.add(sanitizedUserId)
        return try {
            syncMutex.withLock {
                if (!isStillActiveAuthenticatedSession(appContext, sanitizedUserId, authUid)) {
                    return@withLock false
                }
                _syncState.value = CloudSyncStatus.Syncing
                try {
                    var pulledCloudData = false
                    val adapter = buildSignInAdapter(
                        appContext = appContext,
                        sanitizedUserId = sanitizedUserId,
                        authUid = authUid,
                        client = client,
                        deviceId = deviceId,
                        repository = repository,
                        onPulledCloudData = { pulledCloudData = true }
                    )

                    val synced = executeSignInSyncPlan(adapter)
                    completedSignInSyncUsers.add(sanitizedUserId)
                    if (!synced) {
                        val lastTs = UserSessionManager.getLastCloudSyncedAtMillis(appContext, sanitizedUserId)
                        _syncState.value = if (lastTs > 0L) CloudSyncStatus.Synced(lastTs) else CloudSyncStatus.Idle
                    }
                    if (pulledCloudData) {
                        triggerRemotePhotoDownloadAsync(appContext, sanitizedUserId, repository)
                        runCatching { PlannerWidgetUpdater.refreshAll(appContext) }
                    }
                    synced
                } catch (t: Throwable) {
                    if (t is CancellationException) throw t
                    Log.e(TAG, "syncOnSignIn failed (${t.javaClass.simpleName})")
                    _syncState.value = CloudSyncStatus.Error(t.message ?: "Cloud sync failed")
                    false
                }
            }
        } finally {
            inFlightSignInSyncUsers.remove(sanitizedUserId)
        }
    }

    fun scheduleDebouncedPush(
        context: Context,
        userId: String,
        repository: AstraRepository
    ) {
        val appContext = context.applicationContext
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        if (!SupabaseManager.hasValidConfig()) return
        if (!isAuthenticatedMatchingSession(appContext, sanitizedUserId)) return
        // Never queue blank/startup pushes while initial sign-in restore hasn't completed for a fresh device
        if (sanitizedUserId in inFlightSignInSyncUsers) return
        val prevSyncedAt = UserSessionManager.getLastCloudSyncedAtMillis(appContext, sanitizedUserId)
        if (prevSyncedAt <= 0L && sanitizedUserId !in completedSignInSyncUsers) return

        UserSessionManager.setPendingLocalChanges(appContext, sanitizedUserId, true)
        debounceJobs[sanitizedUserId]?.cancel()
        debounceJobs[sanitizedUserId] = appScopeFor(appContext).launch {
            delay(DEBOUNCE_MS)
            pushNow(appContext, sanitizedUserId, repository)
        }
    }

    suspend fun pushNow(
        context: Context,
        userId: String,
        repository: AstraRepository
    ): Boolean {
        val appContext = context.applicationContext
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val authUid = resolveAuthenticatedUid(sanitizedUserId) ?: return false
        val client = SupabaseManager.clientOrNull() ?: return false
        val deviceId = UserSessionManager.getOrCreateDeviceId(appContext)

        return syncMutex.withLock {
            if (!isStillActiveAuthenticatedSession(appContext, sanitizedUserId, authUid)) {
                return@withLock false
            }
            val hasData = repository.hasMeaningfulLocalData() ||
                UserSessionManager.getDeletedTombstones(appContext, sanitizedUserId).isNotEmpty()
            val prevSyncedAt = UserSessionManager.getLastCloudSyncedAtMillis(appContext, sanitizedUserId)
            if (!hasData && prevSyncedAt <= 0L) {
                Log.d(TAG, "Skipping pushNow: local DB is empty and never synced")
                UserSessionManager.setPendingLocalChanges(appContext, sanitizedUserId, false)
                return@withLock false
            }

            // Reconcile against any existing cloud vault first if this device has never synced this user yet
            if (prevSyncedAt <= 0L && sanitizedUserId !in completedSignInSyncUsers) {
                _syncState.value = CloudSyncStatus.Syncing
                return@withLock try {
                    var pulledCloudData = false
                    val adapter = buildSignInAdapter(
                        appContext = appContext,
                        sanitizedUserId = sanitizedUserId,
                        authUid = authUid,
                        client = client,
                        deviceId = deviceId,
                        repository = repository,
                        onPulledCloudData = { pulledCloudData = true }
                    )
                    val synced = executeSignInSyncPlan(adapter)
                    completedSignInSyncUsers.add(sanitizedUserId)
                    if (!synced) {
                        UserSessionManager.setPendingLocalChanges(appContext, sanitizedUserId, false)
                        _syncState.value = CloudSyncStatus.Idle
                    }
                    if (pulledCloudData) {
                        triggerRemotePhotoDownloadAsync(appContext, sanitizedUserId, repository)
                        runCatching { PlannerWidgetUpdater.refreshAll(appContext) }
                    }
                    synced
                } catch (t: Throwable) {
                    if (t is CancellationException) throw t
                    Log.e(TAG, "pushNow initial cloud reconciliation failed (${t.javaClass.simpleName})")
                    _syncState.value = CloudSyncStatus.Error(t.message ?: "Cloud sync failed")
                    false
                }
            }

            _syncState.value = CloudSyncStatus.Syncing
            try {
                val snapshot = repository.exportFullUserSnapshot(appContext, sanitizedUserId, deviceId)
                val nowMs = System.currentTimeMillis()
                val row = UserCloudVaultRow(
                    userId = authUid,
                    schemaVersion = snapshot.schemaVersion,
                    snapshot = snapshot,
                    lastDeviceId = deviceId,
                    updatedAt = Instant.ofEpochMilli(nowMs).toString()
                )
                client.postgrest
                    .from(VAULT_TABLE)
                    .upsert(row) {
                        onConflict = "user_id"
                    }

                UserSessionManager.setLastCloudSyncedAtMillis(appContext, sanitizedUserId, nowMs)
                UserSessionManager.setPendingLocalChanges(appContext, sanitizedUserId, false)
                _syncState.value = CloudSyncStatus.Synced(nowMs)
                Log.i(TAG, "Pushed cloud snapshot for user=$sanitizedUserId")
                true
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                Log.e(TAG, "pushNow failed (${t.javaClass.simpleName})")
                _syncState.value = CloudSyncStatus.Error(t.message ?: "Cloud upload failed")
                false
            }
        }
    }

    suspend fun pullIfNewer(
        context: Context,
        userId: String,
        repository: AstraRepository
    ): Boolean {
        val appContext = context.applicationContext
        val sanitizedUserId = UserSessionManager.sanitizeUserId(userId)
        val authUid = resolveAuthenticatedUid(sanitizedUserId) ?: return false
        val client = SupabaseManager.clientOrNull() ?: return false
        val deviceId = UserSessionManager.getOrCreateDeviceId(appContext)

        return syncMutex.withLock {
            if (!isStillActiveAuthenticatedSession(appContext, sanitizedUserId, authUid)) {
                return@withLock false
            }
            try {
                val meta = client.postgrest
                    .from(VAULT_TABLE)
                    .select(columns = Columns.list("user_id", "last_device_id", "updated_at")) {
                        filter { eq("user_id", authUid) }
                    }
                    .decodeSingleOrNull<UserCloudVaultMetaRow>() ?: return@withLock false

                val cloudMs = parseIsoTimestampMillis(meta.updatedAt)
                val localLastSyncedMs = UserSessionManager.getLastCloudSyncedAtMillis(appContext, sanitizedUserId)
                val fromOtherDevice = meta.lastDeviceId.isNotBlank() && meta.lastDeviceId != deviceId
                val shouldPull = cloudMs > localLastSyncedMs || localLastSyncedMs <= 0L
                if (!shouldPull) {
                    completedSignInSyncUsers.add(sanitizedUserId)
                    if (localLastSyncedMs > 0L && _syncState.value is CloudSyncStatus.Idle) {
                        _syncState.value = CloudSyncStatus.Synced(localLastSyncedMs)
                    }
                    return@withLock false
                }

                _syncState.value = CloudSyncStatus.Syncing
                val row = client.postgrest
                    .from(VAULT_TABLE)
                    .select {
                        filter { eq("user_id", authUid) }
                    }
                    .decodeSingleOrNull<UserCloudVaultRow>() ?: return@withLock false

                val localHasData = repository.hasMeaningfulLocalData() ||
                    UserSessionManager.getDeletedTombstones(appContext, sanitizedUserId).isNotEmpty()
                if (!isStillActiveAuthenticatedSession(appContext, sanitizedUserId, authUid)) {
                    return@withLock false
                }
                repository.applyCloudSnapshot(
                    context = appContext,
                    userId = sanitizedUserId,
                    snapshot = row.snapshot,
                    mergeWithLocal = localHasData
                )
                val syncedTs = cloudMs.takeIf { it > 0L } ?: System.currentTimeMillis()
                UserSessionManager.setLastCloudSyncedAtMillis(appContext, sanitizedUserId, syncedTs)
                completedSignInSyncUsers.add(sanitizedUserId)
                _syncState.value = CloudSyncStatus.Synced(syncedTs)
                triggerRemotePhotoDownloadAsync(appContext, sanitizedUserId, repository)
                runCatching { PlannerWidgetUpdater.refreshAll(appContext) }
                Log.i(TAG, "Pulled newer cloud snapshot for user=$sanitizedUserId (fromOtherDevice=$fromOtherDevice)")
                true
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                Log.e(TAG, "pullIfNewer failed (${t.javaClass.simpleName})")
                false
            }
        }
    }

    private fun triggerRemotePhotoDownloadAsync(
        appContext: Context,
        userId: String,
        repository: AstraRepository
    ) {
        val downloader: suspend (Context, String, AstraRepository) -> Unit =
            postSyncPhotoDownloader ?: { ctx, uid, repo ->
                WorkoutPhotoStorage.downloadMissingRemotePhotos(ctx, uid, repo)
            }
        appScopeFor(appContext).launch {
            runCatching {
                downloader(appContext, userId, repository)
            }.onFailure { err ->
                if (err !is CancellationException) {
                    Log.w(TAG, "Post-sync photo download skipped/failed (${err.javaClass.simpleName})")
                }
            }
        }
    }

    fun resetStateForSignOut() {
        debounceJobs.values.forEach { it.cancel() }
        debounceJobs.clear()
        inFlightSignInSyncUsers.clear()
        completedSignInSyncUsers.clear()
        _syncState.value = CloudSyncStatus.Idle
    }

    suspend fun deleteCloudAccountData(expectedUserId: String): Pair<Boolean, String?> {
        val client = SupabaseManager.clientOrNull() ?: return true to null
        runCatching { client.auth.awaitInitialization() }
        val activeUid = client.auth.currentUserOrNull()?.id
            ?: return false to "No active authenticated session for cloud deletion."
        if (UserSessionManager.sanitizeUserId(activeUid) != UserSessionManager.sanitizeUserId(expectedUserId)) {
            return false to "Authenticated session mismatch."
        }

        cancelPendingSyncForUser(expectedUserId)
        resetStateForSignOut()

        runCatching {
            client.postgrest.from(VAULT_TABLE).delete {
                filter { eq("user_id", activeUid) }
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "Cloud vault delete failed (${err.javaClass.simpleName})")
        }

        runCatching {
            client.postgrest.from("user_live_playback").delete {
                filter { eq("user_id", activeUid) }
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "Live playback delete failed (${err.javaClass.simpleName})")
        }

        runCatching {
            client.postgrest.from("profiles").delete {
                filter { eq("id", activeUid) }
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "Profile row delete skipped (${err.javaClass.simpleName})")
        }

        runCatching {
            val bucket = client.storage.from(SupabaseManager.WORKOUT_PHOTOS_BUCKET)
            val entries = bucket.list(prefix = activeUid)
            val paths = entries.mapNotNull { item ->
                val name = item.name.trim()
                if (name.isBlank() || name == ".emptyFolderPlaceholder") null else "$activeUid/$name"
            }
            if (paths.isNotEmpty()) {
                bucket.delete(paths)
            }
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "Storage objects cleanup skipped (${err.javaClass.simpleName})")
        }

        var note: String? = null
        runCatching {
            client.postgrest.rpc("delete_user_account")
        }.onFailure { err ->
            if (err is CancellationException) throw err
            Log.w(TAG, "delete_user_account RPC unavailable (${err.javaClass.simpleName})")
            note = "Cloud data wiped and signed out. Visit https://astra-web-mu-three.vercel.app/delete-account to complete server auth removal if needed."
        }
        return true to note
    }
}
