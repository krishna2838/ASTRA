package com.astra.app

import android.view.HapticFeedbackConstants
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.electric.ElectricConfig
import com.astra.app.ui.electric.ElectricHapticEvent
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSoundKind
import com.astra.app.ui.electric.ElectricSoundProfile
import com.astra.app.ui.electric.ElectricSoundTheme
import com.astra.app.ui.electric.HapticStrength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ElectricEnginePhase02Test {

    @Test
    fun `electric preferences defaults clamping and master toggle gates work accurately`() {
        val prefs = ElectricPreferences.inMemory()
        val def = prefs.config.value
        assertEquals(ElectricConfig(), def)
        assertTrue(def.effectiveSoundEnabled)
        assertTrue(def.effectiveHapticsEnabled)
        assertTrue(def.effectiveSparksEnabled)
        assertTrue(def.effectivePhysicsEnabled)
        assertTrue(def.effectivePrCelebrationsEnabled)

        prefs.setSoundVolume(1.75f)
        assertEquals(1.0f, prefs.config.value.soundVolume, 0.001f)
        prefs.setSoundVolume(-0.2f)
        assertEquals(0.0f, prefs.config.value.soundVolume, 0.001f)
        assertFalse(prefs.config.value.effectiveSoundEnabled)

        prefs.setSoundVolume(0.8f)
        prefs.setMasterEnabled(false)
        assertFalse(prefs.config.value.effectiveSoundEnabled)
        assertFalse(prefs.config.value.effectiveHapticsEnabled)
        assertFalse(prefs.config.value.effectiveSparksEnabled)
        assertFalse(prefs.config.value.effectivePhysicsEnabled)
        assertFalse(prefs.config.value.effectivePrCelebrationsEnabled)

        prefs.resetToDefaults()
        assertEquals(0.75f, prefs.config.value.soundVolume, 0.001f)
        assertTrue(prefs.config.value.masterEnabled)
    }

    @Test
    fun `electric sound kinds remain defined cleanly with silent facade`() {
        assertEquals(5, ElectricSoundKind.entries.size)
        assertEquals(3, ElectricSoundProfile.entries.size)
        assertTrue(ElectricSoundProfile.entries.contains(ElectricSoundProfile.SILENT))
    }

    @Test
    fun `electric haptics strictly maps events to crisp text-handle-move and long-press`() {
        assertEquals(
            HapticFeedbackType.TextHandleMove,
            ElectricHaptics.composeTypeFor(ElectricHapticEvent.TICK)
        )
        assertEquals(
            HapticFeedbackConstants.TEXT_HANDLE_MOVE,
            ElectricHaptics.viewConstantFor(ElectricHapticEvent.TICK)
        )

        listOf(
            ElectricHapticEvent.CONFIRM,
            ElectricHapticEvent.HEAVY_IMPACT,
            ElectricHapticEvent.PR_CELEBRATION
        ).forEach { event ->
            assertEquals(HapticFeedbackType.LongPress, ElectricHaptics.composeTypeFor(event))
            assertEquals(HapticFeedbackConstants.LONG_PRESS, ElectricHaptics.viewConstantFor(event))
        }
    }

    @Test
    fun `ui8 electric tokens and sound theme aliases match specification`() {
        assertEquals(Color(0xFF3E8EF7), ElectricTokens.Blue)
        assertEquals(Color(0xFF6FB2FF), ElectricTokens.BlueBright)
        assertEquals(Color(0xFF7AC9FF), ElectricTokens.IceGlow)
        assertEquals(Color(0xFFE8F4FF), ElectricTokens.IceWhite)
        assertEquals(Color(0xFFA06CF2), ElectricTokens.Violet)
        assertEquals(Color(0xFFF15BB5), ElectricTokens.Pink)
        assertEquals(Color(0xFFF59E0B), ElectricTokens.Gold)

        val prefs = ElectricPreferences.inMemory()
        prefs.setSoundTheme(ElectricSoundTheme.CRYSTAL_GLASS)
        prefs.setHapticStrength(HapticStrength.STRONG)
        prefs.setGlowEffectsEnabled(false)
        prefs.setSoundEnabled(false)

        val cfg = prefs.config.value
        assertEquals(ElectricSoundTheme.CRYSTAL_GLASS, cfg.soundTheme)
        assertEquals(ElectricSoundProfile.CRYSTAL_GLASS, cfg.soundProfile)
        assertEquals(HapticStrength.STRONG, cfg.hapticStrength)
        assertFalse(cfg.glowEffectsEnabled)
        assertFalse(cfg.effectiveGlowEnabled)
        assertFalse(cfg.soundEnabled)
        assertFalse(cfg.effectiveSoundEnabled)

        prefs.setSoundEnabled(true)
        prefs.setSoundTheme(ElectricSoundTheme.SILENT)
        assertFalse(prefs.config.value.effectiveSoundEnabled)
    }
}
