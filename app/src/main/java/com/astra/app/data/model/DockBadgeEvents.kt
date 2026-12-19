package com.astra.app.data.model

import android.content.Context
import android.content.SharedPreferences
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.local.entity.WorkoutSessionEntity
import com.astra.app.data.remote.UserSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate

data class DockBadgeEventState(
    val nutritionReminderFiredEpochDay: Long? = null,
    val nutritionReminderDismissedEpochDay: Long? = null,
    val windDownFiredEpochDay: Long? = null,
    val windDownDismissedEpochDay: Long? = null,
    val sleepReportReadyEpochDay: Long? = null,
    val sleepReportViewedEpochDay: Long? = null
)

data class DockBadgeSummary(
    val nutritionActive: Boolean = false,
    val workoutsActive: Boolean = false,
    val wellnessActive: Boolean = false,
    val planPendingCount: Int = 0
)

/**
 * Pure event-driven badge calculator for ASTRA's 5 bottom-dock tabs:
 * - Today: always hidden
 * - Nutrition: visible strictly if a scheduled nutrition reminder fired today and wasn't dismissed
 * - Workouts: visible strictly if a workout session / rest timer is running or a PR unlocked this session
 * - Wellness: visible strictly if an auto-detected sleep report is ready or a wind-down reminder fired today
 * - Plan: numeric count strictly for incomplete user tasks due today/overdue + uncompleted user habits
 */
fun computeDockBadges(
    todayEpoch: Long,
    events: DockBadgeEventState,
    activeSession: WorkoutSessionEntity?,
    restTimerRunning: Boolean,
    activeSessionHasPr: Boolean,
    tasks: List<TaskEntity>,
    habitStats: List<HabitStats>
): DockBadgeSummary {
    val nutritionActive = events.nutritionReminderFiredEpochDay == todayEpoch &&
        events.nutritionReminderDismissedEpochDay != todayEpoch

    val workoutsActive = activeSession != null ||
        restTimerRunning ||
        activeSessionHasPr

    val hasUnviewedSleepReport = events.sleepReportReadyEpochDay == todayEpoch &&
        events.sleepReportViewedEpochDay != todayEpoch
    val hasActiveWindDown = events.windDownFiredEpochDay == todayEpoch &&
        events.windDownDismissedEpochDay != todayEpoch
    val wellnessActive = hasUnviewedSleepReport || hasActiveWindDown

    val pendingTasksToday = tasks.count {
        !it.isCompleted && it.dueEpochDay != null && it.dueEpochDay <= todayEpoch
    }
    val pendingHabitsToday = habitStats.count { !it.completedToday }
    val planPendingCount = pendingTasksToday + pendingHabitsToday

    return DockBadgeSummary(
        nutritionActive = nutritionActive,
        workoutsActive = workoutsActive,
        wellnessActive = wellnessActive,
        planPendingCount = planPendingCount
    )
}

class DockBadgeEventStore private constructor(
    context: Context,
    userId: String
) {

    @Volatile
    private var prefs: SharedPreferences = UserSessionManager.scopedPrefs(
        context = context,
        baseName = PREFS_NAME,
        userId = userId
    )

    private val _events = MutableStateFlow(readState())
    val events: StateFlow<DockBadgeEventState> = _events.asStateFlow()

    private fun rebindPrefs(newPrefs: SharedPreferences) {
        prefs = newPrefs
        _events.value = readState()
    }

    private fun readState(): DockBadgeEventState {
        fun optLong(key: String): Long? =
            if (prefs.contains(key)) prefs.getLong(key, -1L).takeIf { it >= 0L } else null

        return DockBadgeEventState(
            nutritionReminderFiredEpochDay = optLong(KEY_NUTRITION_FIRED),
            nutritionReminderDismissedEpochDay = optLong(KEY_NUTRITION_DISMISSED),
            windDownFiredEpochDay = optLong(KEY_WINDDOWN_FIRED),
            windDownDismissedEpochDay = optLong(KEY_WINDDOWN_DISMISSED),
            sleepReportReadyEpochDay = optLong(KEY_SLEEP_READY),
            sleepReportViewedEpochDay = optLong(KEY_SLEEP_VIEWED)
        )
    }

    fun markNutritionReminderFired(epochDay: Long = LocalDate.now().toEpochDay()) {
        prefs.edit().putLong(KEY_NUTRITION_FIRED, epochDay).apply()
        _events.value = readState()
    }

    fun dismissNutritionReminder(epochDay: Long = LocalDate.now().toEpochDay()) {
        prefs.edit().putLong(KEY_NUTRITION_DISMISSED, epochDay).apply()
        _events.value = readState()
    }

    fun markWindDownReminderFired(epochDay: Long = LocalDate.now().toEpochDay()) {
        prefs.edit().putLong(KEY_WINDDOWN_FIRED, epochDay).apply()
        _events.value = readState()
    }

    fun markSleepReportReady(epochDay: Long = LocalDate.now().toEpochDay()) {
        prefs.edit().putLong(KEY_SLEEP_READY, epochDay).apply()
        _events.value = readState()
    }

    fun dismissWellnessEvents(epochDay: Long = LocalDate.now().toEpochDay()) {
        prefs.edit()
            .putLong(KEY_WINDDOWN_DISMISSED, epochDay)
            .putLong(KEY_SLEEP_VIEWED, epochDay)
            .apply()
        _events.value = readState()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
        _events.value = DockBadgeEventState()
    }

    companion object {
        private const val PREFS_NAME = "astra_dock_badge_events"
        private const val KEY_NUTRITION_FIRED = "nutrition_fired_day"
        private const val KEY_NUTRITION_DISMISSED = "nutrition_dismissed_day"
        private const val KEY_WINDDOWN_FIRED = "winddown_fired_day"
        private const val KEY_WINDDOWN_DISMISSED = "winddown_dismissed_day"
        private const val KEY_SLEEP_READY = "sleep_ready_day"
        private const val KEY_SLEEP_VIEWED = "sleep_viewed_day"

        @Volatile
        private var instance: DockBadgeEventStore? = null

        @Volatile
        private var boundUserId: String? = null

        fun getInstance(context: Context): DockBadgeEventStore {
            val activeUserId = UserSessionManager.getActiveUserId(context)
            val existing = instance
            if (existing != null && boundUserId == activeUserId) return existing
            return synchronized(this) {
                val nowUserId = UserSessionManager.getActiveUserId(context)
                val current = instance
                if (current != null && boundUserId == nowUserId) {
                    current
                } else {
                    DockBadgeEventStore(context.applicationContext, nowUserId).also {
                        instance = it
                        boundUserId = nowUserId
                    }
                }
            }
        }

        fun reloadForUser(context: Context, userId: String): DockBadgeEventStore {
            return synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                boundUserId = sanitized
                val current = instance
                if (current != null) {
                    current.rebindPrefs(scoped)
                    current
                } else {
                    DockBadgeEventStore(context.applicationContext, sanitized).also {
                        instance = it
                    }
                }
            }
        }
    }
}
