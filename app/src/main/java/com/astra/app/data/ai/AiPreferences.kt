package com.astra.app.data.ai

import android.content.Context
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.TaskSortOption
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.remote.UserSessionManager

class AiPreferences(
    context: Context,
    private val userId: String = UserSessionManager.getActiveUserId(context)
) {
    private val prefs = UserSessionManager.scopedPrefs(
        context = context,
        baseName = "astra_ai_prefs",
        userId = userId
    )

    fun getApiKey(): String = prefs.getString(KEY_GEMINI_API_KEY, "") ?: ""

    fun setApiKey(key: String) {
        prefs.edit().putString(KEY_GEMINI_API_KEY, key.trim()).apply()
    }

    fun getUsdaApiKey(): String = prefs.getString(KEY_USDA_API_KEY, "") ?: ""

    fun setUsdaApiKey(key: String) {
        prefs.edit().putString(KEY_USDA_API_KEY, key.trim()).apply()
    }

    fun isMiniPlayerEnabled(): Boolean = prefs.getBoolean(KEY_MINI_PLAYER_ENABLED, true)

    fun setMiniPlayerEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MINI_PLAYER_ENABLED, enabled).apply()
    }

    fun getPreferredMusicPackage(): String? =
        prefs.getString(KEY_PREFERRED_MUSIC_PACKAGE, null)?.takeIf { it.isNotBlank() }

    fun setPreferredMusicPackage(packageName: String?) {
        val editor = prefs.edit()
        if (packageName.isNullOrBlank()) {
            editor.remove(KEY_PREFERRED_MUSIC_PACKAGE)
        } else {
            editor.putString(KEY_PREFERRED_MUSIC_PACKAGE, packageName)
        }
        editor.apply()
    }

    fun isRememberMusicProvider(): Boolean = prefs.getBoolean(KEY_REMEMBER_MUSIC_PROVIDER, false)

    fun setRememberMusicProvider(remember: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER_MUSIC_PROVIDER, remember).apply()
    }

    fun getTaskSortOption(): TaskSortOption {
        val raw = prefs.getString(KEY_TASK_SORT_OPTION, null)
        return TaskSortOption.entries.firstOrNull { it.name == raw } ?: TaskSortOption.DUE_DATE
    }

    fun setTaskSortOption(option: TaskSortOption) {
        prefs.edit().putString(KEY_TASK_SORT_OPTION, option.name).apply()
    }

    fun isShowTaskSubtasks(): Boolean = prefs.getBoolean(KEY_TASK_SHOW_SUBTASKS, true)

    fun setShowTaskSubtasks(show: Boolean) {
        prefs.edit().putBoolean(KEY_TASK_SHOW_SUBTASKS, show).apply()
    }

    fun isTaskReminderBannerDismissed(): Boolean = prefs.getBoolean(KEY_TASK_REMINDER_BANNER_DISMISSED, false)

    fun setTaskReminderBannerDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_TASK_REMINDER_BANNER_DISMISSED, dismissed).apply()
    }

    fun isMusicPromptDismissed(): Boolean = prefs.getBoolean(KEY_MUSIC_PROMPT_DISMISSED, false)

    fun setMusicPromptDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_MUSIC_PROMPT_DISMISSED, dismissed).apply()
    }

    fun isMealRemindersEnabled(): Boolean = prefs.getBoolean(KEY_MEAL_REMINDERS_ENABLED, false)

    fun setMealRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MEAL_REMINDERS_ENABLED, enabled).apply()
    }

    fun isWorkoutRemindersEnabled(): Boolean = prefs.getBoolean(KEY_WORKOUT_REMINDERS_ENABLED, false)

    fun setWorkoutRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WORKOUT_REMINDERS_ENABLED, enabled).apply()
    }

    fun getWaterTargetOverrideMl(): Int? {
        val v = prefs.getInt(KEY_WATER_TARGET_OVERRIDE_ML, -1)
        return v.takeIf { it >= 500 }
    }

    fun setWaterTargetOverrideMl(targetMl: Int?) {
        val editor = prefs.edit()
        if (targetMl == null || targetMl < 500) {
            editor.remove(KEY_WATER_TARGET_OVERRIDE_ML)
        } else {
            editor.putInt(KEY_WATER_TARGET_OVERRIDE_ML, targetMl.coerceIn(500, 10_000))
        }
        editor.apply()
    }

    fun getWeightUnit(): WeightUnit {
        val raw = prefs.getString(KEY_WEIGHT_UNIT, null)
        return WeightUnit.entries.firstOrNull { it.name == raw } ?: WeightUnit.KG
    }

    fun setWeightUnit(unit: WeightUnit) {
        prefs.edit().putString(KEY_WEIGHT_UNIT, unit.name).apply()
    }

    fun getHeightUnit(): HeightUnit {
        val raw = prefs.getString(KEY_HEIGHT_UNIT, null)
        return HeightUnit.entries.firstOrNull { it.name == raw } ?: HeightUnit.CM
    }

    fun setHeightUnit(unit: HeightUnit) {
        prefs.edit().putString(KEY_HEIGHT_UNIT, unit.name).apply()
    }

    fun getWeeklyWorkoutTargetDays(): Int =
        prefs.getInt(KEY_WEEKLY_WORKOUT_TARGET_DAYS, 4).coerceIn(1, 7)

    fun setWeeklyWorkoutTargetDays(days: Int) {
        prefs.edit().putInt(KEY_WEEKLY_WORKOUT_TARGET_DAYS, days.coerceIn(1, 7)).apply()
    }

    fun getCalorieTargetOverride(): Int? =
        prefs.getInt(KEY_CALORIE_TARGET_OVERRIDE, -1).takeIf { it >= 900 }

    fun setCalorieTargetOverride(value: Int?) {
        val ed = prefs.edit()
        if (value == null || value < 900) ed.remove(KEY_CALORIE_TARGET_OVERRIDE)
        else ed.putInt(KEY_CALORIE_TARGET_OVERRIDE, value.coerceIn(900, 10_000))
        ed.apply()
    }

    fun getProteinTargetOverride(): Int? =
        prefs.getInt(KEY_PROTEIN_TARGET_OVERRIDE, -1).takeIf { it >= 30 }

    fun setProteinTargetOverride(value: Int?) {
        val ed = prefs.edit()
        if (value == null || value < 30) ed.remove(KEY_PROTEIN_TARGET_OVERRIDE)
        else ed.putInt(KEY_PROTEIN_TARGET_OVERRIDE, value.coerceIn(30, 500))
        ed.apply()
    }

    fun getCarbsTargetOverride(): Int? =
        prefs.getInt(KEY_CARBS_TARGET_OVERRIDE, -1).takeIf { it >= 20 }

    fun setCarbsTargetOverride(value: Int?) {
        val ed = prefs.edit()
        if (value == null || value < 20) ed.remove(KEY_CARBS_TARGET_OVERRIDE)
        else ed.putInt(KEY_CARBS_TARGET_OVERRIDE, value.coerceIn(20, 1_000))
        ed.apply()
    }

    fun getFatTargetOverride(): Int? =
        prefs.getInt(KEY_FAT_TARGET_OVERRIDE, -1).takeIf { it >= 15 }

    fun setFatTargetOverride(value: Int?) {
        val ed = prefs.edit()
        if (value == null || value < 15) ed.remove(KEY_FAT_TARGET_OVERRIDE)
        else ed.putInt(KEY_FAT_TARGET_OVERRIDE, value.coerceIn(15, 400))
        ed.apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_USDA_API_KEY = "usda_api_key"
        private const val KEY_MINI_PLAYER_ENABLED = "mini_player_enabled"
        private const val KEY_PREFERRED_MUSIC_PACKAGE = "preferred_music_package"
        private const val KEY_REMEMBER_MUSIC_PROVIDER = "remember_music_provider"
        private const val KEY_TASK_SORT_OPTION = "task_sort_option"
        private const val KEY_TASK_SHOW_SUBTASKS = "task_show_subtasks"
        private const val KEY_TASK_REMINDER_BANNER_DISMISSED = "task_reminder_banner_dismissed"
        private const val KEY_MUSIC_PROMPT_DISMISSED = "music_prompt_dismissed"
        private const val KEY_MEAL_REMINDERS_ENABLED = "meal_reminders_enabled"
        private const val KEY_WORKOUT_REMINDERS_ENABLED = "workout_reminders_enabled"
        private const val KEY_WATER_TARGET_OVERRIDE_ML = "water_target_override_ml"
        private const val KEY_WEIGHT_UNIT = "weight_unit"
        private const val KEY_HEIGHT_UNIT = "height_unit"
        private const val KEY_WEEKLY_WORKOUT_TARGET_DAYS = "weekly_workout_target_days"
        private const val KEY_CALORIE_TARGET_OVERRIDE = "calorie_target_override"
        private const val KEY_PROTEIN_TARGET_OVERRIDE = "protein_target_override"
        private const val KEY_CARBS_TARGET_OVERRIDE = "carbs_target_override"
        private const val KEY_FAT_TARGET_OVERRIDE = "fat_target_override"
    }
}
