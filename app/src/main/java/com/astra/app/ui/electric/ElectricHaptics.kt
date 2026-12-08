package com.astra.app.ui.electric

import android.content.Context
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
    private val preferences: ElectricPreferences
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
        val cfg = preferences.config.value
        if (!cfg.effectiveHapticsEnabled) return
        if (event == ElectricHapticEvent.PR_CELEBRATION && !cfg.effectivePrCelebrationsEnabled) return

        val composeType = composeTypeFor(event)
        if (hapticFeedback != null) {
            runCatching { hapticFeedback.performHapticFeedback(composeType) }
            return
        }

        if (view != null) {
            val viewConstant = viewConstantFor(event)
            runCatching { view.performHapticFeedback(viewConstant) }
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ElectricHaptics? = null

        fun getInstance(context: Context): ElectricHaptics {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElectricHaptics(
                    preferences = ElectricPreferences.getInstance(context)
                ).also { INSTANCE = it }
            }
        }

        internal fun composeTypeFor(event: ElectricHapticEvent): HapticFeedbackType = when (event) {
            ElectricHapticEvent.TICK -> HapticFeedbackType.TextHandleMove
            ElectricHapticEvent.CONFIRM,
            ElectricHapticEvent.HEAVY_IMPACT,
            ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackType.LongPress
        }

        internal fun viewConstantFor(event: ElectricHapticEvent): Int = when (event) {
            ElectricHapticEvent.TICK -> HapticFeedbackConstants.TEXT_HANDLE_MOVE
            ElectricHapticEvent.CONFIRM,
            ElectricHapticEvent.HEAVY_IMPACT,
            ElectricHapticEvent.PR_CELEBRATION -> HapticFeedbackConstants.LONG_PRESS
        }
    }
}
