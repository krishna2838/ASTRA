package com.astra.app.ui.electric

import android.content.Context
import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

enum class ElectricHapticEvent {
    TICK,
    CONFIRM,
    HEAVY_IMPACT,
    PR_CELEBRATION
}

/**
 * Crisp tactile haptic engine mapping UI events strictly to [HapticFeedbackType.TextHandleMove]
 * (for ticks/steppers/tabs) and [HapticFeedbackType.LongPress] (for PRs/hold-confirm)
 * without long or buzzy vibrator calls.
 */
class ElectricHaptics private constructor(
    private val preferences: ElectricPreferences,
    private val appContext: Context? = null
) {
    fun tick(view: View? = null, hapticFeedback: HapticFeedback? = null) =
        perform(ElectricHapticEvent.TICK, view, hapticFeedback)

    fun confirm(view: View? = null, hapticFeedback: HapticFeedback? = null) =
        perform(ElectricHapticEvent.CONFIRM, view, hapticFeedback)

    fun heavyImpact(view: View? = null, hapticFeedback: HapticFeedback? = null) =
        perform(ElectricHapticEvent.HEAVY_IMPACT, view, hapticFeedback)

    fun prCelebration(view: View? = null, hapticFeedback: HapticFeedback? = null) =
        perform(ElectricHapticEvent.PR_CELEBRATION, view, hapticFeedback)

    fun perform(
        event: ElectricHapticEvent,
        view: View? = null,
        hapticFeedback: HapticFeedback? = null
    ) {
        val cfg = (appContext?.let { ElectricPreferences.getInstance(it) } ?: preferences).config.value
        if (!cfg.effectiveHapticsEnabled) return
        if (event == ElectricHapticEvent.PR_CELEBRATION && !cfg.effectivePrCelebrationsEnabled) return

        val composeType = composeTypeFor(event, cfg.hapticIntensity)
        if (view != null) {
            val viewConstant = viewConstantFor(event, cfg.hapticIntensity)
            runCatching { view.performHapticFeedback(viewConstant) }
            return
        }

        if (hapticFeedback != null) {
            runCatching { hapticFeedback.performHapticFeedback(composeType) }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ElectricHaptics? = null

        fun getInstance(context: Context): ElectricHaptics {
            val appCtx = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElectricHaptics(
                    preferences = ElectricPreferences.getInstance(appCtx),
                    appContext = appCtx
                ).also { INSTANCE = it }
            }
        }

        internal fun composeTypeFor(
            event: ElectricHapticEvent,
            strength: HapticStrength = HapticStrength.MEDIUM
        ): HapticFeedbackType = when (strength) {
            HapticStrength.LIGHT -> when (event) {
                ElectricHapticEvent.TICK,
                ElectricHapticEvent.CONFIRM -> HapticFeedbackType.TextHandleMove
                ElectricHapticEvent.HEAVY_IMPACT,
                ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackType.LongPress
            }
            HapticStrength.MEDIUM -> when (event) {
                ElectricHapticEvent.TICK -> HapticFeedbackType.TextHandleMove
                ElectricHapticEvent.CONFIRM,
                ElectricHapticEvent.HEAVY_IMPACT,
                ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackType.LongPress
            }
            HapticStrength.STRONG -> HapticFeedbackType.LongPress
        }

        private fun viewConstantFor(
            event: ElectricHapticEvent,
            strength: HapticStrength = HapticStrength.MEDIUM
        ): Int = when (strength) {
            HapticStrength.LIGHT -> when (event) {
                ElectricHapticEvent.TICK -> HapticFeedbackConstants.CLOCK_TICK
                ElectricHapticEvent.CONFIRM -> HapticFeedbackConstants.KEYBOARD_TAP
                ElectricHapticEvent.HEAVY_IMPACT,
                ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackConstants.LONG_PRESS
            }
            HapticStrength.MEDIUM -> when (event) {
                ElectricHapticEvent.TICK -> HapticFeedbackConstants.KEYBOARD_TAP
                ElectricHapticEvent.CONFIRM,
                ElectricHapticEvent.HEAVY_IMPACT,
                ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackConstants.LONG_PRESS
            }
            HapticStrength.STRONG -> when (event) {
                ElectricHapticEvent.TICK -> HapticFeedbackConstants.CONTEXT_CLICK
                ElectricHapticEvent.CONFIRM,
                ElectricHapticEvent.HEAVY_IMPACT,
                ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackConstants.LONG_PRESS
            }
        }

        internal fun viewConstantFor(event: ElectricHapticEvent): Int = when (event) {
            ElectricHapticEvent.TICK -> if (
                Build.VERSION.SDK_INT == 0 || Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1
            ) {
                HapticFeedbackConstants.TEXT_HANDLE_MOVE
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            ElectricHapticEvent.CONFIRM,
            ElectricHapticEvent.HEAVY_IMPACT,
            ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackConstants.LONG_PRESS
        }
    }
}
