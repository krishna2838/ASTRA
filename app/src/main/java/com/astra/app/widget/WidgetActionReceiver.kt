package com.astra.app.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.remote.CloudSyncManager
import com.astra.app.data.remote.UserSessionManager
import com.astra.app.data.repository.AstraRepository
import com.astra.app.worker.TaskReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class WidgetActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handleIntent(appContext, intent)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun handleIntent(context: Context, intent: Intent) {
            val appContext = context.applicationContext
            UserSessionManager.ensureInitialized(appContext)
            val userId = UserSessionManager.getActiveUserId(appContext)
            val db = AstraDatabase.getInstance(appContext, userId)
            when (intent.action) {
                PlannerWidgetUpdater.ACTION_WIDGET_ADD_WATER -> {
                    val amountMl = intent.getIntExtra(PlannerWidgetUpdater.EXTRA_WATER_ML, 250)
                        .coerceIn(50, 2000)
                    val label = intent.getStringExtra(PlannerWidgetUpdater.EXTRA_WATER_LABEL)
                        ?.takeIf { it.isNotBlank() }
                        ?: "Widget +${amountMl} ml"
                    db.hydrationDao().insertWaterLog(
                        WaterLogEntity(
                            dateEpochDay = LocalDate.now().toEpochDay(),
                            amountMl = amountMl,
                            label = label
                        )
                    )
                    CloudSyncManager.scheduleDebouncedPush(appContext, userId, AstraRepository(db))
                    PlannerWidgetUpdater.refreshAll(appContext)
                }

                PlannerWidgetUpdater.ACTION_WIDGET_TOGGLE_TASK -> {
                    val taskId = intent.getLongExtra(PlannerWidgetUpdater.EXTRA_TASK_ID, -1L)
                    if (taskId > 0L) {
                        val dao = db.productivityDao()
                        val existing = dao.getTaskByIdOnce(taskId)
                        if (existing != null) {
                            val nowDone = !existing.isCompleted
                            val updated = existing.copy(
                                isCompleted = nowDone,
                                completedAt = if (nowDone) System.currentTimeMillis() else null
                            )
                            dao.updateTask(updated)
                            TaskReminderScheduler.scheduleOrCancelForTask(appContext, updated)
                            CloudSyncManager.scheduleDebouncedPush(appContext, userId, AstraRepository(db))
                        }
                    }
                    PlannerWidgetUpdater.refreshAll(appContext)
                }
            }
        }
    }
}
