package com.astra.app.widget

import android.content.Context

data class PlannerWidgetConfig(
    val variant: PlannerWidgetVariant,
    val categoryId: Long? = null,
    val selectedEpochDay: Long? = null,
    val focusIndex: Int = 0,
    val themeMode: String = "SYSTEM"
)

object WidgetPrefs {
    private const val PREFS_NAME = "astra_planner_widget_prefs"
    private const val KEY_PENDING_VARIANT = "pending_variant"
    private const val KEY_PENDING_CATEGORY = "pending_category_id"
    private const val KEY_PENDING_THEME = "pending_theme"
    private const val KEY_PENDING_TS = "pending_ts"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveConfig(context: Context, appWidgetId: Int, config: PlannerWidgetConfig) {
        prefs(context).edit().apply {
            putString("variant_$appWidgetId", config.variant.name)
            putLong("cat_$appWidgetId", config.categoryId ?: -1L)
            if (config.selectedEpochDay != null) {
                putLong("day_$appWidgetId", config.selectedEpochDay)
            } else {
                remove("day_$appWidgetId")
            }
            putInt("idx_$appWidgetId", config.focusIndex)
            putString("theme_$appWidgetId", config.themeMode)
        }.apply()
    }

    fun loadConfig(
        context: Context,
        appWidgetId: Int,
        defaultVariant: PlannerWidgetVariant
    ): PlannerWidgetConfig {
        val p = prefs(context)
        val varName = p.getString("variant_$appWidgetId", null)
        val catRaw = p.getLong("cat_$appWidgetId", -1L)
        val dayRaw = if (p.contains("day_$appWidgetId")) p.getLong("day_$appWidgetId", 0L) else null
        val idx = p.getInt("idx_$appWidgetId", 0)
        val theme = p.getString("theme_$appWidgetId", defaultVariant.defaultThemeMode) ?: "SYSTEM"
        return PlannerWidgetConfig(
            variant = PlannerWidgetVariant.fromName(varName, defaultVariant),
            categoryId = catRaw.takeIf { it > 0L },
            selectedEpochDay = dayRaw,
            focusIndex = idx,
            themeMode = theme
        )
    }

    fun updateSelectedDay(context: Context, appWidgetId: Int, epochDay: Long) {
        prefs(context).edit().putLong("day_$appWidgetId", epochDay).apply()
    }

    fun updateFocusIndex(context: Context, appWidgetId: Int, index: Int) {
        prefs(context).edit().putInt("idx_$appWidgetId", index.coerceAtLeast(0)).apply()
    }

    fun removeConfig(context: Context, appWidgetId: Int) {
        prefs(context).edit()
            .remove("variant_$appWidgetId")
            .remove("cat_$appWidgetId")
            .remove("day_$appWidgetId")
            .remove("idx_$appWidgetId")
            .remove("theme_$appWidgetId")
            .apply()
    }

    fun savePendingPinConfig(
        context: Context,
        variant: PlannerWidgetVariant,
        categoryId: Long?,
        themeMode: String
    ) {
        prefs(context).edit()
            .putString(KEY_PENDING_VARIANT, variant.name)
            .putLong(KEY_PENDING_CATEGORY, categoryId ?: -1L)
            .putString(KEY_PENDING_THEME, themeMode)
            .putLong(KEY_PENDING_TS, System.currentTimeMillis())
            .apply()
    }

    fun consumePendingPinConfig(
        context: Context,
        family: PlannerWidgetFamily,
        defaultVariant: PlannerWidgetVariant
    ): PlannerWidgetConfig {
        val p = prefs(context)
        val ts = p.getLong(KEY_PENDING_TS, 0L)
        val varName = p.getString(KEY_PENDING_VARIANT, null)
        val parsed = PlannerWidgetVariant.fromName(varName, defaultVariant)
        val fresh = (System.currentTimeMillis() - ts) < 120_000L && parsed.family == family
        if (!fresh) {
            return PlannerWidgetConfig(variant = defaultVariant)
        }
        val cat = p.getLong(KEY_PENDING_CATEGORY, -1L).takeIf { it > 0L }
        val theme = p.getString(KEY_PENDING_THEME, parsed.defaultThemeMode) ?: parsed.defaultThemeMode
        p.edit()
            .remove(KEY_PENDING_VARIANT)
            .remove(KEY_PENDING_CATEGORY)
            .remove(KEY_PENDING_THEME)
            .remove(KEY_PENDING_TS)
            .apply()
        return PlannerWidgetConfig(variant = parsed, categoryId = cat, themeMode = theme)
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
