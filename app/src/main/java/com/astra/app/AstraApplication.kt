package com.astra.app

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import androidx.core.content.ContextCompat
import com.astra.app.data.ai.AiMessagePayloadStore
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.model.DockBadgeEventStore
import com.astra.app.data.remote.AuthMode
import com.astra.app.data.remote.AuthRepository
import com.astra.app.data.remote.CloudSyncManager
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.remote.WorkoutPhotoStorage
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.wellness.ScreenStateReceiver
import com.astra.app.data.wellness.SleepInferenceManager
import com.astra.app.media.MusicPreferences
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.worker.MotivationReminderWorker
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserSessionBinding(
    val userId: String,
    val database: AstraDatabase,
    val repository: AstraRepository
)

class AstraApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val screenStateReceiver = ScreenStateReceiver()
    private val switchLock = Any()

    private val _sessionBinding: MutableStateFlow<UserSessionBinding> by lazy {
        val initialUserId = UserSessionManager.ensureInitialized(this)
        MutableStateFlow(buildSessionBinding(initialUserId))
    }
    val sessionBinding: StateFlow<UserSessionBinding> get() = _sessionBinding.asStateFlow()

    val database: AstraDatabase
        get() = sessionBinding.value.database

    val repository: AstraRepository
        get() = sessionBinding.value.repository

    override fun onCreate() {
        super.onCreate()
        UserSessionManager.ensureInitialized(this)
        CloudSyncManager.registerPhotoDownloader { ctx, uid, repo ->
            WorkoutPhotoStorage.downloadMissingRemotePhotos(ctx, uid, repo)
        }
        val prefMutationHook: (String) -> Unit = { mutatedUserId ->
            val sanitized = UserSessionManager.sanitizeUserId(mutatedUserId)
            val currentBinding = sessionBinding.value
            if (sanitized != UserSessionManager.GUEST_USER_ID && currentBinding.userId == sanitized) {
                CloudSyncManager.scheduleDebouncedPush(this@AstraApplication, sanitized, currentBinding.repository)
            }
        }
        ElectricPreferences.setOnPrefsMutatedListener(prefMutationHook)
        AstraAiServerConfig.setOnSettingsMutatedListener(prefMutationHook)
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        AuthRepository.initialize(this)
        runCatching { MotivationReminderWorker.ensureScheduled(this) }
        applicationScope.launch {
            try {
                val bootBinding = sessionBinding.value
                bootBinding.repository.ensureSeeded(this@AstraApplication)
                val canSyncAutoSleepOnBoot =
                    UserSessionManager.getLastAuthMode(this@AstraApplication) == AuthMode.GUEST ||
                        UserSessionManager.getLastCloudSyncedAtMillis(this@AstraApplication, bootBinding.userId) > 0L
                if (canSyncAutoSleepOnBoot) {
                    val nights = SleepInferenceManager.syncRecentNights(this@AstraApplication, daysBack = 8)
                    val activeBinding = sessionBinding.value
                    if (nights.isNotEmpty() && activeBinding.userId == bootBinding.userId) {
                        activeBinding.repository.upsertAutoDetectedNights(nights)
                    }
                }
            } catch (t: Throwable) {
                if (t is CancellationException) throw t
                Log.w("AstraApplication", "Startup seed/sleep sync skipped", t)
            }
        }
    }

    suspend fun switchActiveUser(userId: String): UserSessionBinding {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        val updated = synchronized(switchLock) {
            val current = _sessionBinding.value
            UserSessionManager.setActiveUserId(sanitized)
            reloadUserScopedPreferences(sanitized)
            if (current.userId == sanitized && current.database.isOpen) {
                current
            } else {
                buildSessionBinding(sanitized).also {
                    _sessionBinding.value = it
                }
            }
        }
        try {
            updated.repository.ensureSeeded(this@AstraApplication)
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            Log.w("AstraApplication", "User DB ensureSeeded skipped", t)
        }
        return updated
    }

    private fun buildSessionBinding(userId: String): UserSessionBinding {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        val db = AstraDatabase.getInstance(this, sanitized)
        val repo = AstraRepository(db).also { created ->
            if (sanitized != UserSessionManager.GUEST_USER_ID) {
                created.setOnUserDataMutated {
                    CloudSyncManager.scheduleDebouncedPush(this@AstraApplication, sanitized, created)
                }
                created.setOnRecordDeleted { key, deletedAtMs ->
                    UserSessionManager.recordDeletedTombstone(this@AstraApplication, sanitized, key, deletedAtMs)
                }
                created.setOnRecordRestored { key ->
                    UserSessionManager.removeDeletedTombstone(this@AstraApplication, sanitized, key)
                }
            }
        }
        return UserSessionBinding(
            userId = sanitized,
            database = db,
            repository = repo
        )
    }

    private fun reloadUserScopedPreferences(userId: String) {
        ElectricPreferences.reloadForUser(this, userId)
        AstraAiServerConfig.reloadForUser(this, userId)
        AiMessagePayloadStore.reloadForUser(this, userId)
        MusicPreferences.reloadForUser(this, userId)
        DockBadgeEventStore.reloadForUser(this, userId)
    }
}
