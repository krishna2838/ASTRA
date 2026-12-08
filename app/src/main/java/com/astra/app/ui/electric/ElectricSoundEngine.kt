package com.astra.app.ui.electric

import android.content.Context

enum class ElectricSoundKind {
    TICK,
    SNAP,
    SPARK_ZAP,
    ELECTRIC_CHARGE,
    PR_TROPHY_CHORD
}

/**
 * Sound effects have been disabled in favor of visual electric lightning bursts and crisp tactile haptics.
 * Kept as a lightweight no-op facade so callers compile without audio playback dependencies.
 */
@Suppress("UNUSED_PARAMETER")
class ElectricSoundEngine private constructor(
    context: Context,
    preferences: ElectricPreferences
) {
    fun playTick() = Unit

    fun playSnap() = Unit

    fun playSparkZap() = Unit

    fun playCharge() = Unit

    fun playElectricCharge() = Unit

    fun playPrTrophyChord() = Unit

    fun playChime() = Unit

    fun playAchievementChime() = Unit

    fun play(kind: ElectricSoundKind) = Unit

    fun release() = Unit

    companion object {
        @Volatile
        private var INSTANCE: ElectricSoundEngine? = null

        fun getInstance(context: Context): ElectricSoundEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElectricSoundEngine(
                    context = context.applicationContext,
                    preferences = ElectricPreferences.getInstance(context)
                ).also { INSTANCE = it }
            }
        }
    }
}
