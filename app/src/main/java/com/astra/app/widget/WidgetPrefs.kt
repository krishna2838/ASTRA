package com.astra.app.widget

import android.content.Context

data class AstraWidgetConfig(
    val kind: AstraWidgetKind,
    val categoryId: Long? = null
)

object WidgetPrefs {
    private const val PREFS_NAME = "astra_widget_prefs_v2"
    private const val KEY_PENDING_KIND = "pending_kind"
    private const val KEY_PENDING_CATEGORY = "pending_category_id"
    private const val KEY_PENDING_TS = "pending_ts"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveConfig(context: Context, appWidgetId: Int, config: AstraWidgetConfig) {
        prefs(context).edit()
            .putString("kind_$appWidgetId", config.kind.name)
            .putLong("cat_$appWidgetId", config.categoryId ?: -1L)
            .apply()
    }

    fun loadConfig(
        context: Context,
        appWidgetId: Int,
        defaultKind: AstraWidgetKind
    ): AstraWidgetConfig {
        val p = prefs(context)
        val kind = AstraWidgetKind.fromName(p.getString("kind_$appWidgetId", null), defaultKind)
        val catRaw = p.getLong("cat_$appWidgetId", -1L)
        return AstraWidgetConfig(
            kind = kind,
            categoryId = catRaw.takeIf { it > 0L }
        )
    }

    fun removeConfig(context: Context, appWidgetId: Int) {
        prefs(context).edit()
            .remove("kind_$appWidgetId")
            .remove("cat_$appWidgetId")
            .apply()
    }

    fun savePendingPinConfig(
        context: Context,
        kind: AstraWidgetKind,
        categoryId: Long?
    ) {
        prefs(context).edit()
            .putString(KEY_PENDING_KIND, kind.name)
            .putLong(KEY_PENDING_CATEGORY, categoryId ?: -1L)
            .putLong(KEY_PENDING_TS, System.currentTimeMillis())
            .apply()
    }

    fun consumePendingPinConfig(
        context: Context,
        expectedKind: AstraWidgetKind
    ): AstraWidgetConfig {
        val p = prefs(context)
        val ts = p.getLong(KEY_PENDING_TS, 0L)
        val parsed = AstraWidgetKind.fromName(p.getString(KEY_PENDING_KIND, null), expectedKind)
        val fresh = (System.currentTimeMillis() - ts) < 120_000L && parsed == expectedKind
        if (!fresh) {
            return AstraWidgetConfig(kind = expectedKind)
        }
        val catRaw = p.getLong(KEY_PENDING_CATEGORY, -1L)
        p.edit()
            .remove(KEY_PENDING_KIND)
            .remove(KEY_PENDING_CATEGORY)
            .remove(KEY_PENDING_TS)
            .apply()
        return AstraWidgetConfig(
            kind = parsed,
            categoryId = catRaw.takeIf { it > 0L }
        )
    }

    fun clearAll(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
