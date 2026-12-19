package com.astra.app.data.wellness

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

enum class HealthConnectAvailability {
    AVAILABLE,
    UPDATE_REQUIRED,
    UNAVAILABLE
}

data class HealthConnectSleepNight(
    val targetEpochDay: Long,
    val dateKey: String,
    val durationHours: Double,
    val bedtimeLabel: String,
    val wakeTimeLabel: String,
    val bedtimeMillis: Long,
    val wakeTimeMillis: Long
)

data class HealthConnectSyncState(
    val availability: HealthConnectAvailability = HealthConnectAvailability.UNAVAILABLE,
    val hasPermissions: Boolean = false,
    val stepsToday: Long? = null,
    val activeCaloriesToday: Int? = null,
    val lastSyncedAtMillis: Long = 0L,
    val isSyncing: Boolean = false
)

/**
 * Foreground-only Android Health Connect integration for Steps, Wearable Sleep, and Active Calories.
 * Never requests background health permissions and falls back seamlessly if unavailable or denied.
 */
object HealthConnectManager {

    private const val TAG = "HealthConnectManager"
    const val SOURCE_LABEL = "Health Connect"
    const val PROVIDER_PACKAGE = "com.google.android.apps.healthdata"

    val REQUIRED_PERMISSIONS: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(SleepSessionRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class)
    )

    private val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    private val _state = MutableStateFlow(HealthConnectSyncState())
    val state: StateFlow<HealthConnectSyncState> = _state.asStateFlow()

    fun getAvailability(context: Context): HealthConnectAvailability = runCatching {
        when (HealthConnectClient.getSdkStatus(context, PROVIDER_PACKAGE)) {
            HealthConnectClient.SDK_AVAILABLE -> HealthConnectAvailability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> HealthConnectAvailability.UPDATE_REQUIRED
            else -> HealthConnectAvailability.UNAVAILABLE
        }
    }.getOrDefault(HealthConnectAvailability.UNAVAILABLE)

    fun createRequestPermissionsContract(): ActivityResultContract<Set<String>, Set<String>> =
        PermissionController.createRequestPermissionResultContract()

    fun openHealthConnectStore(context: Context) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$PROVIDER_PACKAGE")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$PROVIDER_PACKAGE")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(marketIntent) }
            .onFailure { runCatching { context.startActivity(webIntent) } }
    }

    private fun clientOrNull(context: Context): HealthConnectClient? {
        if (getAvailability(context) != HealthConnectAvailability.AVAILABLE) return null
        return runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
    }

    suspend fun refreshPermissionState(context: Context): Boolean = withContext(Dispatchers.IO) {
        val availability = getAvailability(context)
        if (availability != HealthConnectAvailability.AVAILABLE) {
            _state.value = _state.value.copy(
                availability = availability,
                hasPermissions = false,
                stepsToday = null,
                activeCaloriesToday = null
            )
            return@withContext false
        }
        val granted = runCatching {
            val client = HealthConnectClient.getOrCreate(context)
            client.permissionController.getGrantedPermissions().containsAll(REQUIRED_PERMISSIONS)
        }.getOrDefault(false)
        _state.value = _state.value.copy(
            availability = availability,
            hasPermissions = granted,
            stepsToday = if (granted) _state.value.stepsToday else null,
            activeCaloriesToday = if (granted) _state.value.activeCaloriesToday else null
        )
        granted
    }

    suspend fun readDailySteps(context: Context, date: LocalDate = LocalDate.now()): Long? =
        withContext(Dispatchers.IO) {
            val client = clientOrNull(context) ?: return@withContext null
            val zone = ZoneId.systemDefault()
            val start = date.atStartOfDay(zone).toInstant()
            val end = date.plusDays(1).atStartOfDay(zone).toInstant()
            runCatching {
                val response = client.aggregate(
                    AggregateRequest(
                        metrics = setOf(StepsRecord.COUNT_TOTAL),
                        timeRangeFilter = TimeRangeFilter.between(start, end)
                    )
                )
                response[StepsRecord.COUNT_TOTAL]
            }.onFailure { err ->
                Log.w(TAG, "readDailySteps failed", err)
            }.getOrNull()
        }

    suspend fun readDailyActiveCalories(context: Context, date: LocalDate = LocalDate.now()): Int? =
        withContext(Dispatchers.IO) {
            val client = clientOrNull(context) ?: return@withContext null
            val zone = ZoneId.systemDefault()
            val start = date.atStartOfDay(zone).toInstant()
            val end = date.plusDays(1).atStartOfDay(zone).toInstant()
            runCatching {
                val response = client.aggregate(
                    AggregateRequest(
                        metrics = setOf(ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL),
                        timeRangeFilter = TimeRangeFilter.between(start, end)
                    )
                )
                response[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories?.roundToInt()
            }.onFailure { err ->
                Log.w(TAG, "readDailyActiveCalories failed", err)
            }.getOrNull()
        }

    suspend fun readRecentSleepSessions(
        context: Context,
        daysBack: Int = 14
    ): List<HealthConnectSleepNight> = withContext(Dispatchers.IO) {
        val client = clientOrNull(context) ?: return@withContext emptyList()
        val zone = ZoneId.systemDefault()
        val end = Instant.now()
        val start = LocalDate.now(zone).minusDays(daysBack.toLong()).atStartOfDay(zone).toInstant()
        runCatching {
            val records = client.readRecords(
                ReadRecordsRequest(
                    recordType = SleepSessionRecord::class,
                    timeRangeFilter = TimeRangeFilter.between(start, end)
                )
            ).records
            val grouped = linkedMapOf<Long, HealthConnectSleepNight>()
            for (rec in records) {
                val bedMs = rec.startTime.toEpochMilli()
                val wakeMs = rec.endTime.toEpochMilli()
                val durationMin = ((wakeMs - bedMs) / 60_000L).coerceAtLeast(0L)
                if (durationMin < 30L) continue
                val durationHours = ((durationMin / 60.0) * 100.0).roundToInt() / 100.0
                val wakeLocal = rec.endTime.atZone(zone)
                val bedLocal = rec.startTime.atZone(zone)
                val targetDate = wakeLocal.toLocalDate()
                val targetEpochDay = targetDate.toEpochDay()
                val candidate = HealthConnectSleepNight(
                    targetEpochDay = targetEpochDay,
                    dateKey = targetDate.toString(),
                    durationHours = durationHours,
                    bedtimeLabel = bedLocal.format(timeFmt),
                    wakeTimeLabel = wakeLocal.format(timeFmt),
                    bedtimeMillis = bedMs,
                    wakeTimeMillis = wakeMs
                )
                val existing = grouped[targetEpochDay]
                if (existing == null || candidate.durationHours > existing.durationHours) {
                    grouped[targetEpochDay] = candidate
                }
            }
            grouped.values.sortedByDescending { it.targetEpochDay }
        }.onFailure { err ->
            Log.w(TAG, "readRecentSleepSessions failed", err)
        }.getOrDefault(emptyList())
    }

    suspend fun syncForeground(
        context: Context,
        date: LocalDate = LocalDate.now(),
        onSaveSleepNights: suspend (List<HealthConnectSleepNight>) -> Unit
    ) {
        val granted = refreshPermissionState(context)
        if (!granted) return

        _state.value = _state.value.copy(isSyncing = true)
        try {
            val steps = readDailySteps(context, date)
            val activeKcal = readDailyActiveCalories(context, date)
            val nights = readRecentSleepSessions(context, daysBack = 14)
            if (nights.isNotEmpty()) {
                runCatching { onSaveSleepNights(nights) }
                    .onFailure { Log.w(TAG, "Failed saving Health Connect sleep nights", it) }
            }
            _state.value = _state.value.copy(
                stepsToday = steps,
                activeCaloriesToday = activeKcal,
                lastSyncedAtMillis = System.currentTimeMillis(),
                isSyncing = false
            )
        } catch (t: Throwable) {
            Log.w(TAG, "syncForeground failed", t)
            _state.value = _state.value.copy(isSyncing = false)
        }
    }

    fun isHealthConnectSleepNote(note: String): Boolean =
        note.contains(SOURCE_LABEL, ignoreCase = true)

    fun isPhoneInferredSleepNote(note: String): Boolean =
        note.startsWith("Auto-detected", ignoreCase = true)
}
