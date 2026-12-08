package com.astra.app.ui.electric

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View

enum class ElectricHapticEvent {
    TICK,
    CONFIRM,
    HEAVY_IMPACT,
    PR_CELEBRATION
}

/**
 * Tactile haptic engine reading [ElectricPreferences] in real time and mapping UI events
 * to intensity-scaled VibrationEffect bursts and View HapticFeedbackConstants.
 */
class ElectricHaptics private constructor(
    context: Context,
    private val preferences: ElectricPreferences
) {
    private val appContext = context.applicationContext

    private val vibrator: Vibrator? by lazy {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        }.getOrNull()
    }

    fun tick(view: View? = null) = perform(ElectricHapticEvent.TICK, view)

    fun confirm(view: View? = null) = perform(ElectricHapticEvent.CONFIRM, view)

    fun heavyImpact(view: View? = null) = perform(ElectricHapticEvent.HEAVY_IMPACT, view)

    fun prCelebration(view: View? = null) = perform(ElectricHapticEvent.PR_CELEBRATION, view)

    fun perform(event: ElectricHapticEvent, view: View? = null) {
        val cfg = preferences.config.value
        if (!cfg.effectiveHapticsEnabled) return
        if (event == ElectricHapticEvent.PR_CELEBRATION && !cfg.effectivePrCelebrationsEnabled) return

        val strength = cfg.hapticIntensity
        val vib = vibrator
        val hasVibrator = runCatching { vib?.hasVibrator() == true }.getOrDefault(false)

        if (hasVibrator && vib != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val playedCustom = runCatching {
                val effect = buildVibrationEffect(event, strength)
                vib.vibrate(effect)
                true
            }.getOrDefault(false)
            if (playedCustom) return
        }

        // Safe fallback to View haptic constants
        if (view != null) {
            val constant = mapViewConstant(event, strength)
            runCatching { view.performHapticFeedback(constant) }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ElectricHaptics? = null

        fun getInstance(context: Context): ElectricHaptics {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElectricHaptics(
                    context = context,
                    preferences = ElectricPreferences.getInstance(context)
                ).also { INSTANCE = it }
            }
        }

        internal fun amplitudeFor(event: ElectricHapticEvent, strength: HapticStrength): Int {
            val base = when (event) {
                ElectricHapticEvent.TICK -> 55
                ElectricHapticEvent.CONFIRM -> 115
                ElectricHapticEvent.HEAVY_IMPACT -> 195
                ElectricHapticEvent.PR_CELEBRATION -> 185
            }
            val multiplier = when (strength) {
                HapticStrength.LIGHT -> 0.55f
                HapticStrength.MEDIUM -> 1.0f
                HapticStrength.STRONG -> 1.45f
            }
            return (base * multiplier).toInt().coerceIn(20, 255)
        }

        internal fun durationMsFor(event: ElectricHapticEvent, strength: HapticStrength): Long {
            val baseMs = when (event) {
                ElectricHapticEvent.TICK -> 12L
                ElectricHapticEvent.CONFIRM -> 24L
                ElectricHapticEvent.HEAVY_IMPACT -> 42L
                ElectricHapticEvent.PR_CELEBRATION -> 36L
            }
            return when (strength) {
                HapticStrength.LIGHT -> (baseMs - 4L).coerceAtLeast(8L)
                HapticStrength.MEDIUM -> baseMs
                HapticStrength.STRONG -> baseMs + 10L
            }
        }

        private fun buildVibrationEffect(event: ElectricHapticEvent, strength: HapticStrength): VibrationEffect {
            val amp = amplitudeFor(event, strength)
            val dur = durationMsFor(event, strength)
            return when (event) {
                ElectricHapticEvent.PR_CELEBRATION -> {
                    val lowAmp = (amp * 0.65f).toInt().coerceIn(20, 255)
                    VibrationEffect.createWaveform(
                        longArrayOf(0L, 18L, 45L, dur),
                        intArrayOf(0, lowAmp, 0, amp),
                        -1
                    )
                }
                else -> VibrationEffect.createOneShot(dur, amp)
            }
        }

        private fun mapViewConstant(event: ElectricHapticEvent, strength: HapticStrength): Int {
            return when (event) {
                ElectricHapticEvent.TICK -> HapticFeedbackConstants.CLOCK_TICK
                ElectricHapticEvent.CONFIRM -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.KEYBOARD_TAP
                    }
                }
                ElectricHapticEvent.HEAVY_IMPACT -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && strength == HapticStrength.STRONG) {
                        HapticFeedbackConstants.REJECT
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                }
                ElectricHapticEvent.PR_CELEBRATION -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        HapticFeedbackConstants.CONFIRM
                    } else {
                        HapticFeedbackConstants.LONG_PRESS
                    }
                }
            }
        }
    }
}
