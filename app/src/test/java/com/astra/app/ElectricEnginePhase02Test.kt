package com.astra.app

import androidx.compose.ui.graphics.Color
import com.astra.app.ui.effects.ElectricTokens
import com.astra.app.ui.electric.ElectricConfig
import com.astra.app.ui.electric.ElectricHapticEvent
import com.astra.app.ui.electric.ElectricHaptics
import com.astra.app.ui.electric.ElectricPreferences
import com.astra.app.ui.electric.ElectricSoundKind
import com.astra.app.ui.electric.ElectricSoundProfile
import com.astra.app.ui.electric.ElectricSoundSynthesizer
import com.astra.app.ui.electric.ElectricSoundTheme
import com.astra.app.ui.electric.HapticStrength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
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
    fun `procedural synthesizer produces valid non-empty wav headers and profile differences`() {
        val tickMech = ElectricSoundSynthesizer.synthesizeWavBytes(
            ElectricSoundKind.TICK,
            ElectricSoundProfile.CRISP_MECHANICAL
        )
        val tickSynth = ElectricSoundSynthesizer.synthesizeWavBytes(
            ElectricSoundKind.TICK,
            ElectricSoundProfile.SYNTH_PULSE
        )
        val tickSoft = ElectricSoundSynthesizer.synthesizeWavBytes(
            ElectricSoundKind.TICK,
            ElectricSoundProfile.MINIMAL_SOFT
        )

        // 44-byte WAV header + 12ms at 44,100 Hz (529 * 2 = 1058 bytes) = 1102 bytes
        assertEquals(1102, tickMech.size)
        assertEquals("RIFF", String(tickMech.copyOfRange(0, 4), Charsets.US_ASCII))
        assertEquals("WAVE", String(tickMech.copyOfRange(8, 12), Charsets.US_ASCII))
        assertEquals("fmt ", String(tickMech.copyOfRange(12, 16), Charsets.US_ASCII))
        assertEquals("data", String(tickMech.copyOfRange(36, 40), Charsets.US_ASCII))

        assertNotEquals(tickMech.toList(), tickSynth.toList())
        assertNotEquals(tickSynth.toList(), tickSoft.toList())

        ElectricSoundKind.entries.forEach { kind ->
            ElectricSoundProfile.entries.forEach { profile ->
                val samples = ElectricSoundSynthesizer.generatePcmSamples(kind, profile)
                assertTrue(samples.isNotEmpty())
                assertTrue(samples.any { it.toInt() != 0 })
                assertTrue(samples.all { it >= Short.MIN_VALUE && it <= Short.MAX_VALUE })
            }
        }
    }

    @Test
    fun `haptic amplitudes and durations scale monotonically across light medium strong`() {
        ElectricHapticEvent.entries.forEach { event ->
            val lightAmp = ElectricHaptics.amplitudeFor(event, HapticStrength.LIGHT)
            val medAmp = ElectricHaptics.amplitudeFor(event, HapticStrength.MEDIUM)
            val strongAmp = ElectricHaptics.amplitudeFor(event, HapticStrength.STRONG)
            assertTrue(lightAmp < medAmp)
            assertTrue(medAmp <= strongAmp)

            val lightDur = ElectricHaptics.durationMsFor(event, HapticStrength.LIGHT)
            val medDur = ElectricHaptics.durationMsFor(event, HapticStrength.MEDIUM)
            val strongDur = ElectricHaptics.durationMsFor(event, HapticStrength.STRONG)
            assertTrue(lightDur <= medDur)
            assertTrue(medDur < strongDur)
        }
    }

    @Test
    fun `ui8 electric tokens and sound theme aliases match specification`() {
        assertEquals(Color(0xFF3E8EF7), ElectricTokens.Blue)
        assertEquals(Color(0xFF6FB2FF), ElectricTokens.BlueBright)
        assertEquals(Color(0xFF7AC9FF), ElectricTokens.IceGlow)
        assertEquals(Color(0xFFA06CF2), ElectricTokens.Violet)
        assertEquals(Color(0xFFF15BB5), ElectricTokens.Pink)
        assertEquals(Color(0xFFF59E0B), ElectricTokens.Gold)

        val prefs = ElectricPreferences.inMemory()
        prefs.setSoundTheme(ElectricSoundTheme.CYBER_SYNTH)
        prefs.setHapticStrength(HapticStrength.STRONG)
        prefs.setGlowEffectsEnabled(false)
        prefs.setSoundEnabled(false)

        val cfg = prefs.config.value
        assertEquals(ElectricSoundTheme.CYBER_SYNTH, cfg.soundTheme)
        assertEquals(ElectricSoundProfile.SYNTH_PULSE, cfg.soundProfile)
        assertEquals(HapticStrength.STRONG, cfg.hapticStrength)
        assertFalse(cfg.glowEffectsEnabled)
        assertFalse(cfg.effectiveGlowEnabled)
        assertFalse(cfg.soundEnabled)
        assertFalse(cfg.effectiveSoundEnabled)
    }
}
