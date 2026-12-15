package com.astra.app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.astra.app.MainActivity
import com.astra.app.R
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.TaskEntity
import com.astra.app.data.model.PlannerDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.util.concurrent.TimeUnit

class TaskReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        val scheduledAt = inputData.getLong(KEY_SCHEDULED_AT, -1L)
        if (taskId <= 0L || scheduledAt <= 0L) return Result.success()

        val dao = AstraDatabase.getInstance(applicationContext).productivityDao()
        val liveTask = dao.getTaskByIdOnce(taskId)
            ?: return Result.success() // Deleted task

        // Cancel stale/completed occurrence cleanly
        if (liveTask.isCompleted || liveTask.reminderAtMillis != scheduledAt) {
            return Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        TaskReminderScheduler.ensureChannel(applicationContext)

        val tapIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, "PLAN")
            putExtra(EXTRA_TASK_ID, taskId)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notificationIdFor(taskId),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeText = liveTask.dueMinuteOfDay?.let { "Due ${PlannerDateTime.formatTime(it)}" } ?: "Task reminder"
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_astra_launcher)
            .setContentTitle(liveTask.title)
            .setContentText(timeText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notificationIdFor(taskId), notification)
        return Result.success()
    }

    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_SCHEDULED_AT = "scheduled_at_millis"
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val EXTRA_TASK_ID = "extra_task_id"
        private const val CHANNEL_ID = "astra_task_reminders_channel"

        private fun notificationIdFor(taskId: Long): Int =
            20_000 + ((taskId % 100_000L).toInt().coerceAtLeast(1))
    }
}

object TaskReminderScheduler {

    private const val CHANNEL_ID = "astra_task_reminders_channel"
    private const val WORK_TAG = "astra_task_reminder"

    fun uniqueWorkName(taskId: Long): String = "astra_task_reminder_$taskId"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
        val permGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        return permGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Task Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Scheduled planner task reminders (delivered via WorkManager)"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleOrCancelForTask(context: Context, task: TaskEntity, nowMillis: Long = System.currentTimeMillis()) {
        val appContext = context.applicationContext
        val wm = WorkManager.getInstance(appContext)
        val targetMillis = task.reminderAtMillis
        if (task.isCompleted || targetMillis == null || targetMillis <= nowMillis) {
            wm.cancelUniqueWork(uniqueWorkName(task.id))
            return
        }
        val delayMs = (targetMillis - nowMillis).coerceAtLeast(1_000L)
        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .addTag(WORK_TAG)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    TaskReminderWorker.KEY_TASK_ID to task.id,
                    TaskReminderWorker.KEY_SCHEDULED_AT to targetMillis
                )
            )
            .build()
        wm.enqueueUniqueWork(
            uniqueWorkName(task.id),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancelForTask(context: Context, taskId: Long) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(uniqueWorkName(taskId))
    }

    fun cancelAll(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelAllWorkByTag(WORK_TAG)
    }

    suspend fun cancelAllAndReschedulePending(
        context: Context,
        db: AstraDatabase = AstraDatabase.getInstance(context.applicationContext)
    ) {
        val dao = db.productivityDao()
        val zone = ZoneId.systemDefault()
        val pending = dao.getPendingTasksWithRemindersOnce()
        val now = System.currentTimeMillis()
        for (task in pending) {
            val recomputed = PlannerDateTime.computeReminderAtMillis(
                dueEpochDay = task.dueEpochDay,
                dueMinuteOfDay = task.dueMinuteOfDay,
                offsetMinutes = task.reminderOffsetMinutes,
                zoneId = zone
            )
            val updated = if (recomputed != task.reminderAtMillis) {
                task.copy(reminderAtMillis = recomputed).also { dao.updateTask(it) }
            } else {
                task
            }
            scheduleOrCancelForTask(context, updated, now)
        }
    }
}

class TaskReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    TaskReminderScheduler.cancelAllAndReschedulePending(appContext)
                    com.astra.app.widget.PlannerWidgetUpdater.refreshAll(appContext)
                    com.astra.app.widget.AstraQuickWidgetProvider.refreshAll(appContext)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
