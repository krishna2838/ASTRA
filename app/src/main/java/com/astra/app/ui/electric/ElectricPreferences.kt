package com.astra.app.ui.electric

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ElectricSoundProfile(val label: String) {
    CRISP_MECHANICAL("Mechanical"),
    SYNTH_PULSE("Synth"),
    MINIMAL_SOFT("Soft")
}

enum class ElectricSoundTheme(val label: String) {
    MECHANICAL("Mechanical"),
    CYBER_SYNTH("Cyber Synth"),
    SOFT_CLICK("Soft Click");

    fun toProfile(): ElectricSoundProfile = when (this) {
        MECHANICAL -> ElectricSoundProfile.CRISP_MECHANICAL
        CYBER_SYNTH -> ElectricSoundProfile.SYNTH_PULSE
        SOFT_CLICK -> ElectricSoundProfile.MINIMAL_SOFT
    }

    companion object {
        fun fromProfile(profile: ElectricSoundProfile): ElectricSoundTheme = when (profile) {
            ElectricSoundProfile.CRISP_MECHANICAL -> MECHANICAL
            ElectricSoundProfile.SYNTH_PULSE -> CYBER_SYNTH
            ElectricSoundProfile.MINIMAL_SOFT -> SOFT_CLICK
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
    val soundProfile: ElectricSoundProfile = ElectricSoundProfile.CRISP_MECHANICAL,
    val hapticsEnabled: Boolean = true,
    val hapticIntensity: HapticStrength = HapticStrength.MEDIUM,
    val sparkParticlesEnabled: Boolean = true,
    val glowAndSpringPhysicsEnabled: Boolean = true,
    val prCelebrationEffectsEnabled: Boolean = true
) {
    val effectiveSoundEnabled: Boolean
        get() = masterEnabled && soundEffectsEnabled && soundVolume > 0.001f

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
    private val prefs: SharedPreferences?
) {
    private val _config = MutableStateFlow(loadInitial(prefs))
    val config: StateFlow<ElectricConfig> = _config.asStateFlow()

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

        fun getInstance(context: Context): ElectricPreferences {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElectricPreferences(
                    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                ).also { INSTANCE = it }
            }
        }

        fun inMemory(initial: ElectricConfig = ElectricConfig()): ElectricPreferences {
            return ElectricPreferences(null).apply {
                updateConfig { initial }
            }
        }

        private fun loadInitial(prefs: SharedPreferences?): ElectricConfig {
            if (prefs == null) return ElectricConfig()
            val profileName = prefs.getString(KEY_SOUND_PROFILE, ElectricSoundProfile.CRISP_MECHANICAL.name)
            val strengthName = prefs.getString(KEY_HAPTIC_INTENSITY, HapticStrength.MEDIUM.name)
            return ElectricConfig(
                masterEnabled = prefs.getBoolean(KEY_MASTER, true),
                soundEffectsEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
                soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.75f).coerceIn(0.0f, 1.0f),
                soundProfile = runCatching {
                    ElectricSoundProfile.valueOf(profileName ?: ElectricSoundProfile.CRISP_MECHANICAL.name)
                }.getOrDefault(ElectricSoundProfile.CRISP_MECHANICAL),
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
