package com.astra.app.data.wellness

import android.content.Context
import com.astra.app.data.remote.UserSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class RecoveryProtocolState(
    val routineOverrideByDate: Map<Long, String> = emptyMap(),
    val manualCheckoffs: Map<String, Boolean> = emptyMap(),
    val resolvedMisses: Map<String, String> = emptyMap()
) {
    fun isManualStepChecked(dateEpochDay: Long, phase: String, stepId: String): Boolean =
        manualCheckoffs[RecoveryProtocolStore.stepKey(dateEpochDay, phase, stepId)] == true

    fun overrideForDate(dateEpochDay: Long): String? = routineOverrideByDate[dateEpochDay]
}

/**
 * Per-user recovery protocol state stored as JSON inside [UserSessionManager.scopedPrefs].
 * Avoids any Room schema migration while syncing automatically via `user_cloud_vault`.
 */
object RecoveryProtocolStore {

    const val PREFS_NAME = "astra_recovery_protocol"
    private const val KEY_STATE_JSON = "recovery_protocol_state_json"
    const val REST_DAY_OVERRIDE = "REST_DAY"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _state = MutableStateFlow(RecoveryProtocolState())
    val state: StateFlow<RecoveryProtocolState> = _state.asStateFlow()

    @Volatile
    private var boundUserId: String? = null

    fun stepKey(dateEpochDay: Long, phase: String, stepId: String): String =
        "${dateEpochDay}_${phase}_${stepId}"

    fun loadForUser(context: Context, userId: String): RecoveryProtocolState {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        val raw = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
            .getString(KEY_STATE_JSON, null)
            ?.takeIf { it.isNotBlank() }
            ?: return RecoveryProtocolState()
        return runCatching {
            json.decodeFromString<RecoveryProtocolState>(raw)
        }.getOrDefault(RecoveryProtocolState())
    }

    fun reloadForUser(context: Context, userId: String): RecoveryProtocolState {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        val loaded = loadForUser(context, sanitized)
        boundUserId = sanitized
        _state.value = loaded
        return loaded
    }

    private fun persist(context: Context, userId: String, updated: RecoveryProtocolState) {
        val sanitized = UserSessionManager.sanitizeUserId(userId)
        val encoded = runCatching { json.encodeToString(updated) }.getOrNull() ?: return
        UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
            .edit()
            .putString(KEY_STATE_JSON, encoded)
            .apply()
        if (boundUserId == null || boundUserId == sanitized) {
            boundUserId = sanitized
            _state.value = updated
        }
    }

    fun setRoutineOverride(
        context: Context,
        userId: String,
        dateEpochDay: Long,
        overrideValue: String?
    ): RecoveryProtocolState {
        val current = loadForUser(context, userId)
        val updatedMap = current.routineOverrideByDate.toMutableMap()
        if (overrideValue.isNullOrBlank()) {
            updatedMap.remove(dateEpochDay)
        } else {
            updatedMap[dateEpochDay] = overrideValue
        }
        val updated = current.copy(routineOverrideByDate = updatedMap)
        persist(context, userId, updated)
        return updated
    }

    fun toggleManualCheckoff(
        context: Context,
        userId: String,
        dateEpochDay: Long,
        phase: String,
        stepId: String
    ): RecoveryProtocolState {
        val current = loadForUser(context, userId)
        val key = stepKey(dateEpochDay, phase, stepId)
        val nextValue = current.manualCheckoffs[key] != true
        val updatedMap = current.manualCheckoffs.toMutableMap()
        if (nextValue) {
            updatedMap[key] = true
        } else {
            updatedMap.remove(key)
        }
        val updated = current.copy(manualCheckoffs = updatedMap)
        persist(context, userId, updated)
        return updated
    }

    fun setResolvedMiss(
        context: Context,
        userId: String,
        dateEpochDay: Long,
        phase: String,
        stepId: String,
        status: String
    ): RecoveryProtocolState {
        val current = loadForUser(context, userId)
        val key = stepKey(dateEpochDay, phase, stepId)
        val updatedMap = current.resolvedMisses.toMutableMap()
        updatedMap[key] = status
        val updated = current.copy(resolvedMisses = updatedMap)
        persist(context, userId, updated)
        return updated
    }

    fun applyCloudState(
        context: Context,
        userId: String,
        cloudState: RecoveryProtocolState
    ) {
        persist(context, userId, cloudState)
    }
}
