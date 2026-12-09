package com.miniverse.games.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin

enum class SoundEffect {
    TAP,
    FLIP,
    MATCH,
    MERGE,
    EAT,
    BOUNCE,
    BRICK_BREAK,
    POWER_UP,
    WIN,
    GAME_OVER,
    POP,
    EXPLOSION,
    PAD_0,
    PAD_1,
    PAD_2,
    PAD_3,
}

enum class HapticType {
    LIGHT,
    MEDIUM,
    SUCCESS,
    ERROR,
}

/**
 * Generates crisp, lightweight synthesized sound effects in memory (no bundled audio files)
 * and coordinates haptic feedback while strictly respecting user settings.
 */
class SoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val audioExecutor = Executors.newSingleThreadExecutor()

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Throwable) {
            null
        }
    }

    private val sampleRate = 22050

    private val toneCache: Map<SoundEffect, ShortArray> by lazy {
        mapOf(
            SoundEffect.TAP to synthesizeChirp(520.0, 640.0, 45, 0.25),
            SoundEffect.FLIP to synthesizeChirp(380.0, 560.0, 60, 0.25),
            SoundEffect.MATCH to synthesizeChord(listOf(523.25, 659.25, 783.99), 150, 0.28),
            SoundEffect.MERGE to synthesizeChirp(440.0, 740.0, 80, 0.28),
            SoundEffect.EAT to synthesizeChirp(580.0, 920.0, 75, 0.28),
            SoundEffect.BOUNCE to synthesizeChirp(360.0, 460.0, 40, 0.22),
            SoundEffect.BRICK_BREAK to synthesizeChirp(620.0, 880.0, 65, 0.26),
            SoundEffect.POWER_UP to synthesizeArpeggio(listOf(523.25, 659.25, 783.99, 1046.5), 55, 0.28),
            SoundEffect.WIN to synthesizeArpeggio(listOf(523.25, 659.25, 783.99, 1046.5), 85, 0.30),
            SoundEffect.GAME_OVER to synthesizeArpeggio(listOf(392.0, 349.23, 311.13, 261.63), 95, 0.28),
            SoundEffect.POP to synthesizeChirp(420.0, 860.0, 55, 0.28),
            SoundEffect.EXPLOSION to synthesizeChirp(210.0, 75.0, 220, 0.32),
            SoundEffect.PAD_0 to synthesizeChord(listOf(329.63, 659.25), 210, 0.26),
            SoundEffect.PAD_1 to synthesizeChord(listOf(277.18, 554.37), 210, 0.26),
            SoundEffect.PAD_2 to synthesizeChord(listOf(440.00, 880.00), 210, 0.26),
            SoundEffect.PAD_3 to synthesizeChord(listOf(196.00, 392.00), 210, 0.26),
        )
    }

    fun play(effect: SoundEffect) {
        if (!soundEnabled) return
        val samples = toneCache[effect] ?: return
        audioExecutor.execute {
            playPcm(samples)
        }
    }

    fun haptic(type: HapticType) {
        if (!vibrationEnabled) return
        val vib = vibrator ?: return
        try {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when (type) {
                    HapticType.LIGHT -> VibrationEffect.createOneShot(18L, 80)
                    HapticType.MEDIUM -> VibrationEffect.createOneShot(32L, 140)
                    HapticType.SUCCESS -> VibrationEffect.createWaveform(
                        longArrayOf(0, 30, 40, 45),
                        intArrayOf(0, 140, 0, 210),
                        -1,
                    )
                    HapticType.ERROR -> VibrationEffect.createWaveform(
                        longArrayOf(0, 50, 40, 70),
                        intArrayOf(0, 180, 0, 180),
                        -1,
                    )
                }
                vib.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(if (type == HapticType.LIGHT) 20L else 45L)
            }
        } catch (_: Throwable) {
            // Ignore hardware vibrator issues on unsupported devices
        }
    }

    private fun playPcm(samples: ShortArray) {
        var track: AudioTrack? = null
        try {
            val byteSize = samples.size * 2
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(byteSize)

            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuffer.coerceAtLeast(byteSize))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 20L
            Thread.sleep(durationMs)
        } catch (_: Throwable) {
            // Safe no-op if audio hardware is unavailable
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun synthesizeChirp(
        startHz: Double,
        endHz: Double,
        durationMs: Int,
        volume: Double,
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * progress
            val envelope = envelope(progress)
            phase += 2.0 * PI * freq / sampleRate
            val sample = sin(phase) * envelope * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeChord(
        frequencies: List<Double>,
        durationMs: Int,
        volume: Double,
    ): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val scale = 1.0 / frequencies.size.coerceAtLeast(1)
        for (i in 0 until count) {
            val progress = i.toDouble() / count.coerceAtLeast(1)
            val env = envelope(progress)
            var mix = 0.0
            for (freq in frequencies) {
                mix += sin(2.0 * PI * freq * i / sampleRate)
            }
            val sample = mix * scale * env * volume
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun synthesizeArpeggio(
        notesHz: List<Double>,
        noteDurationMs: Int,
        volume: Double,
    ): ShortArray {
        val perNote = (sampleRate * noteDurationMs) / 1000
        val out = ShortArray(perNote * notesHz.size)
        for ((index, freq) in notesHz.withIndex()) {
            val offset = index * perNote
            for (i in 0 until perNote) {
                val progress = i.toDouble() / perNote.coerceAtLeast(1)
                val env = envelope(progress)
                val sample = sin(2.0 * PI * freq * i / sampleRate) * env * volume
                out[offset + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
        }
        return out
    }

    private fun envelope(progress: Double): Double {
        val attack = (progress / 0.12).coerceIn(0.0, 1.0)
        val decay = ((1.0 - progress) / 0.35).coerceIn(0.0, 1.0)
        return minOf(attack, decay)
    }

    fun release() {
        audioExecutor.shutdownNow()
    }
}
