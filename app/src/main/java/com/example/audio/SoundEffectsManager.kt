package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin PCM sound-effects synthesizer using Android AudioTrack.
 * Generates crisp, responsive game-like audio effects with zero external asset dependency.
 */
class SoundEffectsManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val sampleRate = 22050

    @Volatile
    var isMuted: Boolean = false

    fun playClick() {
        if (isMuted) return
        scope.launch {
            playPcm(synthesizeClick())
        }
    }

    fun playCorrect() {
        if (isMuted) return
        scope.launch {
            playPcm(synthesizeCorrectWithSoftApplause())
        }
    }

    fun playWrong() {
        if (isMuted) return
        scope.launch {
            playPcm(synthesizeGentleError())
        }
    }

    fun playCoinJingle() {
        if (isMuted) return
        scope.launch {
            playPcm(synthesizeCoinJingle())
        }
    }

    fun playCelebration() {
        if (isMuted) return
        scope.launch {
            playPcm(synthesizeVictoryFanfare())
        }
    }

    private fun synthesizeClick(): ShortArray {
        val durationSec = 0.045
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 85.0)
            val freq = 620.0 + (1.0 - t / durationSec) * 340.0
            val wave = sin(2.0 * PI * freq * t) * env
            buffer[i] = (wave * 0.35 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeCorrectWithSoftApplause(): ShortArray {
        val durationSec = 0.62
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C5 E5 G5 C6
        val random = Random(42)

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0

            // Bright upward chime notes
            notes.forEachIndexed { idx, freq ->
                val start = idx * 0.065
                if (t >= start) {
                    val lt = t - start
                    val env = exp(-lt * 8.5)
                    sample += (sin(2.0 * PI * freq * lt) * 0.6 + sin(2.0 * PI * freq * 2.0 * lt) * 0.18) * env * 0.32
                }
            }

            // Soft applause-like rhythmic filtered noise bursts starting at 0.18s
            if (t >= 0.18) {
                val at = t - 0.18
                val overallEnv = sin(PI * (at / 0.44).coerceIn(0.0, 1.0)) * 0.14
                val burstPulse = 0.55 + 0.45 * sin(2.0 * PI * 14.0 * at)
                val noise = (random.nextDouble() * 2.0 - 1.0) * overallEnv * burstPulse
                sample += noise
            }

            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeGentleError(): ShortArray {
        val durationSec = 0.32
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            if (t < 0.14) {
                val env = exp(-t * 14.0)
                sample = sin(2.0 * PI * 310.0 * t) * env * 0.32
            } else {
                val lt = t - 0.14
                val env = exp(-lt * 13.0)
                sample = sin(2.0 * PI * 245.0 * lt) * env * 0.34
            }
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeCoinJingle(): ShortArray {
        val durationSec = 0.55
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        val coinHits = listOf(
            0.0 to 1318.5,   // E6
            0.065 to 1567.98, // G6
            0.13 to 1975.53, // B6
            0.20 to 2637.02  // E7
        )
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((start, freq) in coinHits) {
                if (t >= start) {
                    val lt = t - start
                    val env = exp(-lt * 11.0)
                    val shimmer = sin(2.0 * PI * freq * lt) + 0.45 * sin(2.0 * PI * (freq * 1.503) * lt)
                    sample += shimmer * env * 0.24
                }
            }
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeVictoryFanfare(): ShortArray {
        val durationSec = 1.05
        val count = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(count)
        val fanfare = listOf(
            Triple(0.0, 523.25, 0.14),   // C5
            Triple(0.12, 659.25, 0.14),  // E5
            Triple(0.24, 783.99, 0.16),  // G5
            Triple(0.38, 1046.50, 0.55), // C6
            Triple(0.38, 659.25, 0.55),  // E5 harmony
            Triple(0.38, 783.99, 0.55),  // G5 harmony
            Triple(0.55, 1318.51, 0.45)  // E6 sparkle
        )
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((start, freq, hold) in fanfare) {
                if (t >= start && t <= start + hold + 0.18) {
                    val lt = t - start
                    val attack = (lt / 0.015).coerceIn(0.0, 1.0)
                    val decay = exp(-lt * (if (hold > 0.3) 3.4 else 7.5))
                    val brassy = sin(2.0 * PI * freq * lt) * 0.65 +
                        sin(2.0 * PI * freq * 2.0 * lt) * 0.22 +
                        sin(2.0 * PI * freq * 3.0 * lt) * 0.08
                    sample += brassy * attack * decay * 0.24
                }
            }
            buffer[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun playPcm(samples: ShortArray) {
        try {
            val byteSize = samples.size * 2
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(byteSize)

            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()

            val sleepMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 60L
            Thread.sleep(sleepMs)
            try {
                track.stop()
            } catch (_: IllegalStateException) {
            }
            track.release()
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/muted environments
        }
    }
}
