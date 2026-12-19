package com.astra.app.data.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import com.astra.app.data.model.HeightUnit
import com.astra.app.data.model.TaskSortOption
import com.astra.app.data.model.WeightUnit
import com.astra.app.data.remote.UserSessionManager
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal object ApiKeyKeystoreCipher {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "astra_api_key_aes_gcm_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    const val ENC_PREFIX = "enc_v1:"

    @Volatile
    private var jvmFallbackKey: SecretKey? = null

    private fun resolveKey(): Pair<SecretKey, Boolean> {
        val ksAttempt = runCatching {
            val ks = KeyStore.getInstance(ANDROID_KEYSTORE)
            ks.load(null)
            val existing = ks.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) {
                existing to true
            } else {
                val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
                val spec = KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .setRandomizedEncryptionRequired(true)
                    .build()
                generator.init(spec)
                generator.generateKey() to true
            }
        }
        ksAttempt.getOrNull()?.let { return it }

        // JVM unit tests run without AndroidKeyStore; fall back to in-memory 256-bit AES key.
        val key = jvmFallbackKey ?: synchronized(this) {
            jvmFallbackKey ?: KeyGenerator.getInstance("AES").apply {
                init(256)
            }.generateKey().also { jvmFallbackKey = it }
        }
        return key to false
    }

    fun encrypt(plaintext: String): String {
        if (plaintext.isEmpty()) return ""
        val (key, _) = resolveKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val iv = cipher.iv
        require(iv.size == GCM_IV_BYTES) { "Unexpected GCM IV length: ${iv.size}" }
        val ciphertext = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(iv.size + ciphertext.size)
        System.arraycopy(iv, 0, combined, 0, iv.size)
        System.arraycopy(ciphertext, 0, combined, iv.size, ciphertext.size)
        return ENC_PREFIX + Base64.getEncoder().encodeToString(combined)
    }

    fun decrypt(stored: String): String? {
        if (stored.isEmpty()) return ""
        if (!stored.startsWith(ENC_PREFIX)) return stored
        return runCatching {
            val encoded = stored.removePrefix(ENC_PREFIX)
            val combined = Base64.getDecoder().decode(encoded)
            if (combined.size <= GCM_IV_BYTES) return null
            val iv = combined.copyOfRange(0, GCM_IV_BYTES)
            val ciphertext = combined.copyOfRange(GCM_IV_BYTES, combined.size)
            val (key, _) = resolveKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        }.getOrNull()
    }
}

class AiPreferences(
    context: Context,
    private val userId: String = UserSessionManager.getActiveUserId(context)
) {
    private val prefs = UserSessionManager.scopedPrefs(
        context = context,
        baseName = "astra_ai_prefs",
        userId = userId
    )

    fun getApiKey(): String = readAndMigrateSecret(KEY_GEMINI_API_KEY)

    fun setApiKey(key: String) {
        writeSecret(KEY_GEMINI_API_KEY, key.trim())
    }

    fun getUsdaApiKey(): String = readAndMigrateSecret(KEY_USDA_API_KEY)

    fun setUsdaApiKey(key: String) {
        writeSecret(KEY_USDA_API_KEY, key.trim())
    }

    private fun readAndMigrateSecret(prefKey: String): String {
        val raw = prefs.getString(prefKey, "") ?: ""
        if (raw.isBlank()) return ""
        if (!raw.startsWith(ApiKeyKeystoreCipher.ENC_PREFIX)) {
            val trimmed = raw.trim()
            if (trimmed.isNotEmpty()) {
                writeSecret(prefKey, trimmed)
            } else {
                prefs.edit().remove(prefKey).apply()
            }
            return trimmed
        }
        return ApiKeyKeystoreCipher.decrypt(raw).orEmpty()
    }

    private fun writeSecret(prefKey: String, cleanValue: String) {
        if (cleanValue.isBlank()) {
            prefs.edit().remove(prefKey).apply()
            return
        }
        val encrypted = runCatching { ApiKeyKeystoreCipher.encrypt(cleanValue) }.getOrNull()
        if (encrypted != null) {
            prefs.edit().putString(prefKey, encrypted).apply()
        } else {
            prefs.edit().remove(prefKey).apply()
        }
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
