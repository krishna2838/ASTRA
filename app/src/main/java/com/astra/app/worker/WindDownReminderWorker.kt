package com.astra.app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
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
import com.astra.app.R
import com.astra.app.data.model.DockBadgeEventStore
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class WindDownReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        ensureChannel(applicationContext)

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_astra_launcher)
            .setContentTitle("Evening Wind-Down")
            .setContentText("Dim screens, log today's mood or gratitude, and protect your sleep target.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
        DockBadgeEventStore.getInstance(applicationContext).markWindDownReminderFired()
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "astra_wind_down_reminder"
        private const val CHANNEL_ID = "astra_wind_down_channel"
        private const val NOTIFICATION_ID = 1002

        private fun ensureChannel(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Evening Wind-Down",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Daily evening reminder to wind down for sleep"
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun scheduleDaily(context: Context, hour: Int, minute: Int) {
            val now = LocalDateTime.now()
            var target = now.withHour(hour.coerceIn(0, 23))
                .withMinute(minute.coerceIn(0, 59))
                .withSecond(0)
                .withNano(0)
            if (!target.isAfter(now)) {
                target = target.plusDays(1)
            }
            val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1)

            val request = PeriodicWorkRequestBuilder<WindDownReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
