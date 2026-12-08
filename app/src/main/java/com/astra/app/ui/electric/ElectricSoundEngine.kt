package com.astra.app.ui.electric

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

enum class ElectricSoundKind {
    TICK,
    SNAP,
    ELECTRIC_CHARGE,
    ACHIEVEMENT_CHIME
}

/**
 * Pure Kotlin procedural 16-bit PCM WAV synthesizer so zero external MP3 assets are needed.
 */
object ElectricSoundSynthesizer {
    const val SAMPLE_RATE = 44_100

    fun synthesizeWavBytes(kind: ElectricSoundKind, profile: ElectricSoundProfile): ByteArray {
        val samples = generatePcmSamples(kind, profile)
        return encodeMonoPcm16Wav(samples, SAMPLE_RATE)
    }

    fun generatePcmSamples(kind: ElectricSoundKind, profile: ElectricSoundProfile): ShortArray {
        return when (kind) {
            ElectricSoundKind.TICK -> synthesizeTick(profile)
            ElectricSoundKind.SNAP -> synthesizeSnap(profile)
            ElectricSoundKind.ELECTRIC_CHARGE -> synthesizeCharge(profile)
            ElectricSoundKind.ACHIEVEMENT_CHIME -> synthesizeChime(profile)
        }
    }

    private fun synthesizeTick(profile: ElectricSoundProfile): ShortArray {
        val durationMs = 12
        val count = (SAMPLE_RATE * durationMs) / 1000
        val baseFreq = when (profile) {
            ElectricSoundProfile.CRISP_MECHANICAL -> 2500.0
            ElectricSoundProfile.SYNTH_PULSE -> 1650.0
            ElectricSoundProfile.MINIMAL_SOFT -> 940.0
        }
        val decayRate = when (profile) {
            ElectricSoundProfile.CRISP_MECHANICAL -> 260.0
            ElectricSoundProfile.SYNTH_PULSE -> 210.0
            ElectricSoundProfile.MINIMAL_SOFT -> 170.0
        }
        return ShortArray(count) { idx ->
            val t = idx.toDouble() / SAMPLE_RATE
            val attack = (idx / 12.0).coerceIn(0.0, 1.0)
            val env = attack * exp(-t * decayRate)
            val wave = when (profile) {
                ElectricSoundProfile.CRISP_MECHANICAL -> {
                    val primary = sin(2.0 * PI * baseFreq * t)
                    val overtone = 0.45 * sin(2.0 * PI * (baseFreq * 1.72) * t)
                    val click = if (idx < 10) 0.35 * (1.0 - idx / 10.0) else 0.0
                    (primary + overtone + click) * 0.58
                }
                ElectricSoundProfile.SYNTH_PULSE -> {
                    (sin(2.0 * PI * baseFreq * t) + 0.25 * sin(2.0 * PI * (baseFreq * 2.0) * t)) * 0.65
                }
                ElectricSoundProfile.MINIMAL_SOFT -> {
                    sin(2.0 * PI * baseFreq * t) * 0.52
                }
            }
            (wave * env).toPcm16()
        }
    }

    private fun synthesizeSnap(profile: ElectricSoundProfile): ShortArray {
        val durationMs = 42
        val count = (SAMPLE_RATE * durationMs) / 1000
        val (fStart, fEnd) = when (profile) {
            ElectricSoundProfile.CRISP_MECHANICAL -> 1420.0 to 420.0
            ElectricSoundProfile.SYNTH_PULSE -> 1120.0 to 560.0
            ElectricSoundProfile.MINIMAL_SOFT -> 720.0 to 360.0
        }
        var phase = 0.0
        return ShortArray(count) { idx ->
            val progress = idx.toDouble() / count
            val t = idx.toDouble() / SAMPLE_RATE
            val freq = fStart + (fEnd - fStart) * progress
            phase += (2.0 * PI * freq) / SAMPLE_RATE
            val env = (idx / 18.0).coerceIn(0.0, 1.0) * exp(-t * 95.0)
            val harmonic = if (profile == ElectricSoundProfile.CRISP_MECHANICAL) {
                0.28 * sin(phase * 2.1)
            } else {
                0.0
            }
            val raw = (sin(phase) + harmonic) * env * 0.72
            raw.toPcm16()
        }
    }

    private fun synthesizeCharge(profile: ElectricSoundProfile): ShortArray {
        val durationMs = 175
        val count = (SAMPLE_RATE * durationMs) / 1000
        val (fStart, fEnd) = when (profile) {
            ElectricSoundProfile.CRISP_MECHANICAL -> 340.0 to 1080.0
            ElectricSoundProfile.SYNTH_PULSE -> 290.0 to 960.0
            ElectricSoundProfile.MINIMAL_SOFT -> 260.0 to 640.0
        }
        var phase = 0.0
        return ShortArray(count) { idx ->
            val p = idx.toDouble() / count
            val freq = fStart + (fEnd - fStart) * (p * p)
            phase += (2.0 * PI * freq) / SAMPLE_RATE
            val riseEnv = (p / 0.85).coerceIn(0.0, 1.0)
            val tailFade = if (p > 0.85) ((1.0 - p) / 0.15).coerceIn(0.0, 1.0) else 1.0
            val pop = if (p in 0.82..0.91) 0.25 * sin(2.0 * PI * 1950.0 * (p - 0.82)) else 0.0
            val hum = 0.42 * sin(phase) + 0.18 * sin(phase * 1.5)
            ((hum * riseEnv * tailFade) + pop).toPcm16()
        }
    }

    private fun synthesizeChime(profile: ElectricSoundProfile): ShortArray {
        val durationMs = 360
        val count = (SAMPLE_RATE * durationMs) / 1000
        val (note1, note2, note3) = when (profile) {
            ElectricSoundProfile.CRISP_MECHANICAL -> Triple(587.33, 880.0, 1174.66) // D5, A5, D6
            ElectricSoundProfile.SYNTH_PULSE -> Triple(523.25, 659.25, 1046.50) // C5, E5, C6
            ElectricSoundProfile.MINIMAL_SOFT -> Triple(440.0, 554.37, 659.25) // A4, C#5, E5
        }
        return ShortArray(count) { idx ->
            val t = idx.toDouble() / SAMPLE_RATE
            val env1 = (idx / 30.0).coerceIn(0.0, 1.0) * exp(-t * 6.5)
            val t2 = (t - 0.055).coerceAtLeast(0.0)
            val env2 = if (t >= 0.055) ((t - 0.055) * 800.0).coerceIn(0.0, 1.0) * exp(-t2 * 6.0) else 0.0
            val t3 = (t - 0.11).coerceAtLeast(0.0)
            val env3 = if (t >= 0.11) ((t - 0.11) * 700.0).coerceIn(0.0, 1.0) * exp(-t3 * 5.2) else 0.0

            val v1 = sin(2.0 * PI * note1 * t) * env1
            val v2 = sin(2.0 * PI * note2 * t) * env2
            val v3 = sin(2.0 * PI * note3 * t) * env3
            val shimmer = 0.14 * sin(2.0 * PI * (note3 * 2.0) * t) * env3
            val mix = (v1 * 0.34 + v2 * 0.36 + v3 * 0.42 + shimmer)
            mix.toPcm16()
        }
    }

    private fun Double.toPcm16(): Short {
        val clamped = coerceIn(-0.92, 0.92)
        return (clamped * Short.MAX_VALUE).roundToInt().toShort()
    }

    fun encodeMonoPcm16Wav(samples: ShortArray, sampleRate: Int): ByteArray {
        val dataSize = samples.size * 2
        val byteRate = sampleRate * 2
        val totalSize = 36 + dataSize
        val out = ByteArrayOutputStream(44 + dataSize)

        fun writeAscii(text: String) = out.write(text.toByteArray(Charsets.US_ASCII))
        fun writeIntLe(v: Int) {
            out.write(v and 0xFF)
            out.write((v ushr 8) and 0xFF)
            out.write((v ushr 16) and 0xFF)
            out.write((v ushr 24) and 0xFF)
        }
        fun writeShortLe(v: Int) {
            out.write(v and 0xFF)
            out.write((v ushr 8) and 0xFF)
        }

        writeAscii("RIFF")
        writeIntLe(totalSize)
        writeAscii("WAVE")
        writeAscii("fmt ")
        writeIntLe(16) // PCM chunk size
        writeShortLe(1) // AudioFormat = PCM
        writeShortLe(1) // NumChannels = 1 (Mono)
        writeIntLe(sampleRate)
        writeIntLe(byteRate)
        writeShortLe(2) // BlockAlign
        writeShortLe(16) // BitsPerSample
        writeAscii("data")
        writeIntLe(dataSize)

        for (sample in samples) {
            val s = sample.toInt()
            out.write(s and 0xFF)
            out.write((s ushr 8) and 0xFF)
        }
        return out.toByteArray()
    }
}

/**
 * Low-latency SoundPool manager using procedurally synthesized PCM WAV buffers and live
 * ElectricPreferences observation.
 */
class ElectricSoundEngine private constructor(
    context: Context,
    private val preferences: ElectricPreferences
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val soundPool: SoundPool? = runCatching {
        SoundPool.Builder()
            .setMaxStreams(6)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }.getOrNull()

    private val soundIds = ConcurrentHashMap<Pair<ElectricSoundProfile, ElectricSoundKind>, Int>()
    private val loadedIds = ConcurrentHashMap.newKeySet<Int>()
    @Volatile
    private var initialized = false

    init {
        soundPool?.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loadedIds.add(sampleId)
            }
        }
        warmUpAsync()
    }

    private fun warmUpAsync() {
        val pool = soundPool ?: return
        if (initialized) return
        initialized = true
        scope.launch {
            runCatching {
                val dir = File(appContext.cacheDir, "electric_sounds").apply { mkdirs() }
                ElectricSoundProfile.entries.forEach { profile ->
                    ElectricSoundKind.entries.forEach { kind ->
                        val wavFile = File(dir, "${profile.name.lowercase()}_${kind.name.lowercase()}.wav")
                        if (!wavFile.exists() || wavFile.length() < 44L) {
                            wavFile.writeBytes(ElectricSoundSynthesizer.synthesizeWavBytes(kind, profile))
                        }
                        val id = pool.load(wavFile.absolutePath, 1)
                        if (id > 0) {
                            soundIds[profile to kind] = id
                        }
                    }
                }
            }
        }
    }

    fun playTick() = play(ElectricSoundKind.TICK)

    fun playSnap() = play(ElectricSoundKind.SNAP)

    fun playCharge() = playElectricCharge()

    fun playElectricCharge() = play(ElectricSoundKind.ELECTRIC_CHARGE)

    fun playChime() = playAchievementChime()

    fun playAchievementChime() {
        val cfg = preferences.config.value
        if (!cfg.effectivePrCelebrationsEnabled) return
        play(ElectricSoundKind.ACHIEVEMENT_CHIME)
    }

    fun play(kind: ElectricSoundKind) {
        val cfg = preferences.config.value
        if (!cfg.effectiveSoundEnabled) return
        val pool = soundPool ?: return
        val id = soundIds[cfg.soundProfile to kind] ?: return
        if (id !in loadedIds) return
        val vol = cfg.soundVolume.coerceIn(0f, 1f)
        runCatching {
            pool.play(id, vol, vol, 1, 0, 1.0f)
        }
    }

    fun release() {
        runCatching { soundPool?.release() }
        soundIds.clear()
        loadedIds.clear()
    }

    companion object {
        @Volatile
        private var INSTANCE: ElectricSoundEngine? = null

        fun getInstance(context: Context): ElectricSoundEngine {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ElectricSoundEngine(
                    context = context,
                    preferences = ElectricPreferences.getInstance(context)
                ).also { INSTANCE = it }
            }
        }
    }
}
