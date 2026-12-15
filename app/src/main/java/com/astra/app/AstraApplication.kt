package com.astra.app

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.astra.app.data.ai.AiMessagePayloadStore
import com.astra.app.data.ai.AstraAiServerConfig
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.model.DockBadgeEventStore
import com.astra.app.data.remote.AuthRepository
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.wellness.ScreenStateReceiver
import com.astra.app.media.MusicPreferences
import com.astra.app.ui.electric.ElectricPreferences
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

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val screenStateReceiver = ScreenStateReceiver()
    private val switchLock = Any()

    private val _sessionBinding: MutableStateFlow<UserSessionBinding> by lazy {
        val initialUserId = UserSessionManager.ensureInitialized(this)
        val db = AstraDatabase.getInstance(this, initialUserId)
        MutableStateFlow(
            UserSessionBinding(
                userId = initialUserId,
                database = db,
                repository = AstraRepository(db)
            )
        )
    }
    val sessionBinding: StateFlow<UserSessionBinding> get() = _sessionBinding.asStateFlow()

    val database: AstraDatabase
        get() = sessionBinding.value.database

    val repository: AstraRepository
        get() = sessionBinding.value.repository

    override fun onCreate() {
        super.onCreate()
        UserSessionManager.ensureInitialized(this)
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
        val initialBinding = sessionBinding.value
        appScope.launch {
            initialBinding.repository.ensureSeeded(this@AstraApplication)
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
                val newDb = AstraDatabase.switchDatabaseForUser(this, sanitized)
                UserSessionBinding(
                    userId = sanitized,
                    database = newDb,
                    repository = AstraRepository(newDb)
                ).also {
                    _sessionBinding.value = it
                }
            }
        }
        updated.repository.ensureSeeded(this@AstraApplication)
        return updated
    }

    private fun reloadUserScopedPreferences(userId: String) {
        ElectricPreferences.reloadForUser(this, userId)
        AstraAiServerConfig.reloadForUser(this, userId)
        AiMessagePayloadStore.reloadForUser(this, userId)
        MusicPreferences.reloadForUser(this, userId)
        DockBadgeEventStore.reloadForUser(this, userId)
    }
}
