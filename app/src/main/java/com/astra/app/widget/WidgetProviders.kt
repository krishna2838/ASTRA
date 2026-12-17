package com.astra.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

abstract class BaseAstraWidgetProvider(private val kind: AstraWidgetKind) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PlannerWidgetUpdater.refreshAll(appContext)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        appWidgetIds.forEach { WidgetPrefs.removeConfig(context, it) }
    }
}

class QuickActionsWidgetProvider : BaseAstraWidgetProvider(AstraWidgetKind.QUICK_ACTIONS)

class WaterWidgetProvider : BaseAstraWidgetProvider(AstraWidgetKind.WATER)

class TodayTasksWidgetProvider : BaseAstraWidgetProvider(AstraWidgetKind.TODAY_TASKS)

class DailySnapshotWidgetProvider : BaseAstraWidgetProvider(AstraWidgetKind.DAILY_SNAPSHOT)

class WidgetPinSuccessReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PlannerWidgetUpdater.ACTION_PIN_SUCCESS) return
        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val kindName = intent.getStringExtra(PlannerWidgetUpdater.EXTRA_WIDGET_KIND)
        val expectedKind = AstraWidgetKind.fromName(kindName, AstraWidgetKind.QUICK_ACTIONS)
        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
            val cfg = WidgetPrefs.consumePendingPinConfig(context, expectedKind)
            WidgetPrefs.saveConfig(context, appWidgetId, cfg)
            val appContext = context.applicationContext
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    PlannerWidgetUpdater.refreshAll(appContext)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
