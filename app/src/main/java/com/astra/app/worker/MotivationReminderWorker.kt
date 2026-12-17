package com.astra.app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.astra.app.MainActivity
import com.astra.app.R
import com.astra.app.data.remote.AuthMode
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.widget.PlannerWidgetUpdater
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import kotlin.random.Random

internal data class MotivationMessage(
    val id: Int,
    val title: String,
    val body: String
)

internal val MOTIVATION_MESSAGES: List<MotivationMessage> = listOf(
    MotivationMessage(
        id = 0,
        title = "Remember why she left?",
        body = "Make her regret the doubt."
    ),
    MotivationMessage(
        id = 1,
        title = "Comfort kills potential.",
        body = "Starve the excuses."
    ),
    MotivationMessage(
        id = 2,
        title = "Zero motivation today?",
        body = "Execute anyway."
    ),
    MotivationMessage(
        id = 3,
        title = "Keep your promise.",
        body = "Earn tonight's rest."
    ),
    MotivationMessage(
        id = 4,
        title = "Yesterday is gone.",
        body = "Attack today's sets."
    ),
    MotivationMessage(
        id = 5,
        title = "Your future self is watching.",
        body = "Don't fold now."
    )
)

/**
 * Selects a random index from [poolSize] that never equals [lastIndex] back-to-back.
 */
internal fun selectNextMotivationIndex(
    lastIndex: Int,
    poolSize: Int = MOTIVATION_MESSAGES.size,
    randomInt: (Int) -> Int = { bound -> Random.nextInt(bound) }
): Int {
    if (poolSize <= 1) return 0
    val candidates = (0 until poolSize).filter { it != lastIndex }
    val pickPos = randomInt(candidates.size).coerceIn(0, candidates.lastIndex)
    return candidates[pickPos]
}

class MotivationReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val hour = LocalTime.now().hour
        // Keep reality-check alerts within daytime/evening waking hours (8 AM - 9 PM)
        if (hour !in 8..21) return Result.success()

        // Skip only if user hasn't entered app (explicitly signed out / unauthenticated)
        if (UserSessionManager.getLastAuthMode(applicationContext) == AuthMode.NONE) {
            return Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            return Result.success()
        }

        ensureChannel(applicationContext)

        val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastIndex = prefs.getInt(KEY_LAST_MESSAGE_INDEX, -1)
        val nextIndex = selectNextMotivationIndex(lastIndex = lastIndex)
        prefs.edit().putInt(KEY_LAST_MESSAGE_INDEX, nextIndex).apply()

        val message = MOTIVATION_MESSAGES[nextIndex]
        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(PlannerWidgetUpdater.EXTRA_LAUNCH_ACTION, PlannerWidgetUpdater.ACTION_LAUNCH_WORKOUTS)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            NOTIFICATION_ID,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_astra)
            .setContentTitle(message.title)
            .setContentText(message.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "astra_motivation"
        const val CHANNEL_NAME = "ASTRA Motivation"
        private const val WORK_NAME = "astra_motivation_reminder"
        private const val NOTIFICATION_ID = 1005
        private const val PREFS_NAME = "astra_motivation_prefs"
        private const val KEY_LAST_MESSAGE_INDEX = "last_message_index"
        private const val REPEAT_INTERVAL_HOURS = 6L

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Built-in daily discipline and reality-check prompts"
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun ensureScheduled(context: Context) {
            val appContext = context.applicationContext
            ensureChannel(appContext)
            val request = PeriodicWorkRequestBuilder<MotivationReminderWorker>(
                REPEAT_INTERVAL_HOURS,
                TimeUnit.HOURS
            )
                .setInitialDelay(REPEAT_INTERVAL_HOURS, TimeUnit.HOURS)
                .build()

            WorkManager.getInstance(appContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
