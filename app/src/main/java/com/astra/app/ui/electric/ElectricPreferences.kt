package com.astra.app.ui.electric

import android.content.Context
import android.content.SharedPreferences
import com.astra.app.data.remote.UserSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ElectricSoundProfile(val label: String) {
    LUBRICATED_THOCK("Lubricated Thock"),
    CRYSTAL_GLASS("Crystal Glass"),
    SILENT("Silent")
}

enum class ElectricSoundTheme(val label: String) {
    MECHANICAL("Lubricated Thock"),
    CRYSTAL_GLASS("Crystal Glass"),
    SILENT("Silent");

    fun toProfile(): ElectricSoundProfile = when (this) {
        MECHANICAL -> ElectricSoundProfile.LUBRICATED_THOCK
        CRYSTAL_GLASS -> ElectricSoundProfile.CRYSTAL_GLASS
        SILENT -> ElectricSoundProfile.SILENT
    }

    companion object {
        fun fromProfile(profile: ElectricSoundProfile): ElectricSoundTheme = when (profile) {
            ElectricSoundProfile.LUBRICATED_THOCK -> MECHANICAL
            ElectricSoundProfile.CRYSTAL_GLASS -> CRYSTAL_GLASS
            ElectricSoundProfile.SILENT -> SILENT
        }
    }
}

enum class HapticStrength(val label: String) {
    LIGHT("Light"),
    MEDIUM("Medium"),
    STRONG("Strong")
}

data class ElectricConfig(
    val masterEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val soundVolume: Float = 0.75f,
    val soundProfile: ElectricSoundProfile = ElectricSoundProfile.LUBRICATED_THOCK,
    val hapticsEnabled: Boolean = true,
    val hapticIntensity: HapticStrength = HapticStrength.MEDIUM,
    val sparkParticlesEnabled: Boolean = true,
    val glowAndSpringPhysicsEnabled: Boolean = true,
    val prCelebrationEffectsEnabled: Boolean = true
) {
    val effectiveSoundEnabled: Boolean
        get() = masterEnabled && soundEffectsEnabled && soundVolume > 0.001f && soundProfile != ElectricSoundProfile.SILENT

    val effectiveHapticsEnabled: Boolean
        get() = masterEnabled && hapticsEnabled

    val effectiveSparksEnabled: Boolean
        get() = masterEnabled && sparkParticlesEnabled

    val effectivePhysicsEnabled: Boolean
        get() = masterEnabled && glowAndSpringPhysicsEnabled

    val effectiveGlowEnabled: Boolean
        get() = masterEnabled && glowAndSpringPhysicsEnabled

    val effectivePrCelebrationsEnabled: Boolean
        get() = masterEnabled && prCelebrationEffectsEnabled

    val soundEnabled: Boolean
        get() = soundEffectsEnabled

    val soundTheme: ElectricSoundTheme
        get() = ElectricSoundTheme.fromProfile(soundProfile)

    val hapticStrength: HapticStrength
        get() = hapticIntensity

    val glowEffectsEnabled: Boolean
        get() = glowAndSpringPhysicsEnabled
}

/**
 * Persistent preference state holder for the ASTRA Electric tactile, haptic, particle,
 * spring-physics, and procedural sound experience.
 */
class ElectricPreferences private constructor(
    @Volatile
    private var prefs: SharedPreferences?
) {
    private val _config = MutableStateFlow(loadInitial(prefs))
    val config: StateFlow<ElectricConfig> = _config.asStateFlow()

    internal fun rebindPrefs(newPrefs: SharedPreferences?) {
        prefs = newPrefs
        _config.value = loadInitial(newPrefs)
    }

    fun setMasterEnabled(enabled: Boolean) = updateConfig { it.copy(masterEnabled = enabled) }

    fun setSoundEffectsEnabled(enabled: Boolean) = updateConfig { it.copy(soundEffectsEnabled = enabled) }

    fun setSoundEnabled(enabled: Boolean) = setSoundEffectsEnabled(enabled)

    fun setSoundVolume(volume: Float) = updateConfig {
        it.copy(soundVolume = volume.coerceIn(0.0f, 1.0f))
    }

    fun setSoundProfile(profile: ElectricSoundProfile) = updateConfig {
        it.copy(soundProfile = profile)
    }

    fun setSoundTheme(theme: ElectricSoundTheme) = setSoundProfile(theme.toProfile())

    fun setHapticsEnabled(enabled: Boolean) = updateConfig { it.copy(hapticsEnabled = enabled) }

    fun setHapticIntensity(strength: HapticStrength) = updateConfig {
        it.copy(hapticIntensity = strength)
    }

    fun setHapticStrength(strength: HapticStrength) = setHapticIntensity(strength)

    fun setSparkParticlesEnabled(enabled: Boolean) = updateConfig {
        it.copy(sparkParticlesEnabled = enabled)
    }

    fun setGlowAndSpringPhysicsEnabled(enabled: Boolean) = updateConfig {
        it.copy(glowAndSpringPhysicsEnabled = enabled)
    }

    fun setGlowEffectsEnabled(enabled: Boolean) = setGlowAndSpringPhysicsEnabled(enabled)

    fun setPrCelebrationEffectsEnabled(enabled: Boolean) = updateConfig {
        it.copy(prCelebrationEffectsEnabled = enabled)
    }

    fun updateConfig(transform: (ElectricConfig) -> ElectricConfig) {
        _config.update { current ->
            val updated = transform(current).let { cfg ->
                cfg.copy(soundVolume = cfg.soundVolume.coerceIn(0.0f, 1.0f))
            }
            persist(prefs, updated)
            if (prefs != null) {
                boundUserId?.let { uid -> onPrefsMutatedListener?.invoke(uid) }
            }
            updated
        }
    }

    fun resetToDefaults() {
        updateConfig { ElectricConfig() }
    }

    companion object {
        private const val PREFS_NAME = "astra_electric_prefs"
        private const val KEY_MASTER = "master_enabled"
        private const val KEY_SOUND_ENABLED = "sound_effects_enabled"
        private const val KEY_SOUND_VOLUME = "sound_volume"
        private const val KEY_SOUND_PROFILE = "sound_profile"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
        private const val KEY_HAPTIC_INTENSITY = "haptic_intensity"
        private const val KEY_SPARKS_ENABLED = "spark_particles_enabled"
        private const val KEY_PHYSICS_ENABLED = "glow_and_spring_physics_enabled"
        private const val KEY_PR_CELEBRATION_ENABLED = "pr_celebration_effects_enabled"

        @Volatile
        private var INSTANCE: ElectricPreferences? = null

        @Volatile
        private var boundUserId: String? = null

        @Volatile
        private var onPrefsMutatedListener: ((String) -> Unit)? = null

        internal fun setOnPrefsMutatedListener(listener: ((String) -> Unit)?) {
            onPrefsMutatedListener = listener
        }

        fun getInstance(context: Context): ElectricPreferences {
            val activeUserId = UserSessionManager.getActiveUserId(context)
            val existing = INSTANCE
            if (existing != null && boundUserId == activeUserId) return existing
            return synchronized(this) {
                val nowUserId = UserSessionManager.getActiveUserId(context)
                val current = INSTANCE
                if (current != null && boundUserId == nowUserId) {
                    current
                } else {
                    ElectricPreferences(
                        UserSessionManager.scopedPrefs(context, PREFS_NAME, nowUserId)
                    ).also {
                        INSTANCE = it
                        boundUserId = nowUserId
                    }
                }
            }
        }

        fun reloadForUser(context: Context, userId: String): ElectricPreferences {
            return synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val newPrefs = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                val existing = INSTANCE
                if (existing != null) {
                    existing.rebindPrefs(newPrefs)
                    boundUserId = sanitized
                    existing
                } else {
                    ElectricPreferences(newPrefs).also {
                        INSTANCE = it
                        boundUserId = sanitized
                    }
                }
            }
        }

        fun inMemory(initial: ElectricConfig = ElectricConfig()): ElectricPreferences {
            return ElectricPreferences(null).apply {
                updateConfig { initial }
            }
        }

        fun loadForUser(context: Context, userId: String): ElectricConfig {
            val sanitized = UserSessionManager.sanitizeUserId(userId)
            val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
            return loadInitial(scoped)
        }

        fun applyCloudConfig(context: Context, userId: String, updated: ElectricConfig) {
            synchronized(this) {
                val sanitized = UserSessionManager.sanitizeUserId(userId)
                val scoped = UserSessionManager.scopedPrefs(context, PREFS_NAME, sanitized)
                persist(scoped, updated)
                if (boundUserId == sanitized) {
                    INSTANCE?.rebindPrefs(scoped)
                }
            }
        }

        private fun decodeProfile(raw: String?): ElectricSoundProfile = when (raw) {
            ElectricSoundProfile.CRYSTAL_GLASS.name, "SYNTH_PULSE", "CYBER_SYNTH" -> ElectricSoundProfile.CRYSTAL_GLASS
            ElectricSoundProfile.SILENT.name, "MINIMAL_SOFT", "SOFT_CLICK" -> ElectricSoundProfile.SILENT
            else -> ElectricSoundProfile.LUBRICATED_THOCK
        }

        private fun loadInitial(prefs: SharedPreferences?): ElectricConfig {
            if (prefs == null) return ElectricConfig()
            val profileName = prefs.getString(KEY_SOUND_PROFILE, ElectricSoundProfile.LUBRICATED_THOCK.name)
            val strengthName = prefs.getString(KEY_HAPTIC_INTENSITY, HapticStrength.MEDIUM.name)
            return ElectricConfig(
                masterEnabled = prefs.getBoolean(KEY_MASTER, true),
                soundEffectsEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
                soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.75f).coerceIn(0.0f, 1.0f),
                soundProfile = decodeProfile(profileName),
                hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true),
                hapticIntensity = runCatching {
                    HapticStrength.valueOf(strengthName ?: HapticStrength.MEDIUM.name)
                }.getOrDefault(HapticStrength.MEDIUM),
                sparkParticlesEnabled = prefs.getBoolean(KEY_SPARKS_ENABLED, true),
                glowAndSpringPhysicsEnabled = prefs.getBoolean(KEY_PHYSICS_ENABLED, true),
                prCelebrationEffectsEnabled = prefs.getBoolean(KEY_PR_CELEBRATION_ENABLED, true)
            )
        }

        private fun persist(prefs: SharedPreferences?, config: ElectricConfig) {
            prefs ?: return
            prefs.edit()
                .putBoolean(KEY_MASTER, config.masterEnabled)
                .putBoolean(KEY_SOUND_ENABLED, config.soundEffectsEnabled)
                .putFloat(KEY_SOUND_VOLUME, config.soundVolume)
                .putString(KEY_SOUND_PROFILE, config.soundProfile.name)
                .putBoolean(KEY_HAPTICS_ENABLED, config.hapticsEnabled)
                .putString(KEY_HAPTIC_INTENSITY, config.hapticIntensity.name)
                .putBoolean(KEY_SPARKS_ENABLED, config.sparkParticlesEnabled)
                .putBoolean(KEY_PHYSICS_ENABLED, config.glowAndSpringPhysicsEnabled)
                .putBoolean(KEY_PR_CELEBRATION_ENABLED, config.prCelebrationEffectsEnabled)
                .apply()
        }
    }
}
