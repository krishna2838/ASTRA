package com.astra.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.astra.app.MainActivity
import com.astra.app.R
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.local.entity.WaterLogEntity
import com.astra.app.data.model.HealthCalculations
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Home-screen widget for quick water logging (+250ml / +500ml) without opening the app
 * and live daily calorie/water snapshot (PDF Extra Features: Widget support).
 */
class AstraQuickWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action == ACTION_ADD_WATER_100 || action == ACTION_ADD_WATER_250 || action == ACTION_ADD_WATER_500) {
            val amount = when (action) {
                ACTION_ADD_WATER_100 -> 100
                ACTION_ADD_WATER_250 -> 250
                else -> 500
            }
            val label = when (amount) {
                100 -> "Widget Sip"
                250 -> "Widget Glass"
                else -> "Widget Bottle"
            }
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AstraDatabase.getInstance(context)
                    db.hydrationDao().insertWaterLog(
                        WaterLogEntity(
                            dateEpochDay = LocalDate.now().toEpochDay(),
                            amountMl = amount,
                            label = label
                        )
                    )
                    refreshAll(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        private const val ACTION_ADD_WATER_100 = "com.astra.app.widget.ADD_WATER_100"
        private const val ACTION_ADD_WATER_250 = "com.astra.app.widget.ADD_WATER_250"
        private const val ACTION_ADD_WATER_500 = "com.astra.app.widget.ADD_WATER_500"

        suspend fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, AstraQuickWidgetProvider::class.java)
            )
            if (ids.isNotEmpty()) {
                updateWidgets(context, manager, ids)
            }
        }

        private suspend fun updateWidgets(
            context: Context,
            manager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val db = AstraDatabase.getInstance(context)
            val today = LocalDate.now().toEpochDay()
            val profile = db.profileDao().getProfileOnce()
            val foodLogs = db.nutritionDao().observeFoodLogsForDay(today).first()
            val waterLogs = db.hydrationDao().observeWaterLogsForDay(today).first()

            val calories = foodLogs.sumOf { it.calories }
            val waterMl = waterLogs.sumOf { it.amountMl }

            val calText: String
            val waterText: String
            if (profile != null) {
                val targets = HealthCalculations.computePersonalizedTargets(
                    weightKg = profile.currentWeightKg,
                    heightCm = profile.heightCm,
                    age = profile.age,
                    gender = profile.gender,
                    activityLevel = profile.activityLevel,
                    goal = profile.goal
                )
                calText = "Calories: $calories / ${targets.calorieTarget} kcal"
                waterText = "Water: $waterMl / ${targets.waterTargetMl} ml"
            } else {
                calText = "Calories: $calories kcal"
                waterText = "Water: $waterMl ml"
            }

            val openIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val add100Intent = PendingIntent.getBroadcast(
                context,
                3,
                Intent(context, AstraQuickWidgetProvider::class.java).setAction(ACTION_ADD_WATER_100),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val add250Intent = PendingIntent.getBroadcast(
                context,
                1,
                Intent(context, AstraQuickWidgetProvider::class.java).setAction(ACTION_ADD_WATER_250),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val add500Intent = PendingIntent.getBroadcast(
                context,
                2,
                Intent(context, AstraQuickWidgetProvider::class.java).setAction(ACTION_ADD_WATER_500),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            for (appWidgetId in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_astra_quick)
                views.setTextViewText(R.id.widget_calories_text, calText)
                views.setTextViewText(R.id.widget_water_text, waterText)
                views.setOnClickPendingIntent(R.id.widget_root, openIntent)
                views.setOnClickPendingIntent(R.id.widget_btn_water_100, add100Intent)
                views.setOnClickPendingIntent(R.id.widget_btn_water_250, add250Intent)
                views.setOnClickPendingIntent(R.id.widget_btn_water_500, add500Intent)
                manager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
