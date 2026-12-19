package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SystemSound {
    BUTTON_CLICK,
    MENU_OPEN,
    MENU_CLOSE,
    MISSION_ACCEPTED,
    MISSION_COMPLETED,
    LEVEL_UP,
    REWARD_RECEIVED,
    PENALTY_NOTIFICATION,
    ITEM_PURCHASE,
    AWAKENING,
    LOOT_BOX_OPEN,
    RANK_UP,
    DAILY_LOGIN_CLAIM,
    // V2.1 Action-specific SFX
    WORKOUT_TICK,
    HYDRATION_COMPLETE,
    EQUIP_GEAR,
    SELL_ITEM,
    PENALTY_CLEARED
}

/**
 * Synthesizes original futuristic RPG holographic sound effects via PCM AudioTrack.
 */
class SystemSoundEngine {
    @Volatile
    var soundEnabled: Boolean = true

    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 44100

    fun play(sound: SystemSound) {
        if (!soundEnabled) return
        executor.execute {
            runCatching {
                val samples = synthesize(sound)
                playPcm(samples)
            }
        }
    }

    private fun playPcm(samples: ShortArray) {
        val byteCount = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteCount)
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
        val durationMs = (samples.size * 1000L) / sampleRate + 60L
        Thread.sleep(durationMs)
        track.stop()
        track.release()
    }

    private fun synthesize(sound: SystemSound): ShortArray {
        return when (sound) {
            SystemSound.BUTTON_CLICK -> renderSweep(0.05f, 1180.0, 1760.0, 0.35, overtone = 2.0)
            SystemSound.MENU_OPEN -> renderSequence(
                listOf(
                    ToneSegment(0.06f, 523.25, 783.99, 0.32, 1.5),
                    ToneSegment(0.09f, 783.99, 1174.66, 0.36, 2.0)
                )
            )
            SystemSound.MENU_CLOSE -> renderSequence(
                listOf(
                    ToneSegment(0.06f, 987.77, 659.25, 0.30, 1.5),
                    ToneSegment(0.08f, 659.25, 392.00, 0.25, 1.0)
                )
            )
            SystemSound.MISSION_ACCEPTED -> renderSequence(
                listOf(
                    ToneSegment(0.07f, 587.33, 587.33, 0.35, 2.0),
                    ToneSegment(0.07f, 880.00, 880.00, 0.38, 2.0),
                    ToneSegment(0.14f, 1174.66, 1244.51, 0.40, 1.5)
                )
            )
            SystemSound.MISSION_COMPLETED -> renderSequence(
                listOf(
                    ToneSegment(0.08f, 659.25, 659.25, 0.38, 2.0),
                    ToneSegment(0.08f, 880.00, 880.00, 0.40, 2.0),
                    ToneSegment(0.22f, 1318.51, 1318.51, 0.44, 1.5)
                )
            )
            SystemSound.LEVEL_UP -> renderLevelUp()
            SystemSound.REWARD_RECEIVED -> renderSequence(
                listOf(
                    ToneSegment(0.06f, 1046.50, 1046.50, 0.34, 2.0),
                    ToneSegment(0.06f, 1318.51, 1318.51, 0.36, 2.0),
                    ToneSegment(0.06f, 1567.98, 1567.98, 0.38, 2.0),
                    ToneSegment(0.20f, 2093.00, 2093.00, 0.42, 1.5)
                )
            )
            SystemSound.PENALTY_NOTIFICATION -> renderSequence(
                listOf(
                    ToneSegment(0.14f, 246.94, 196.00, 0.45, 1.414),
                    ToneSegment(0.04f, 0.0, 0.0, 0.0, 1.0),
                    ToneSegment(0.22f, 220.00, 146.83, 0.48, 1.414)
                )
            )
            SystemSound.ITEM_PURCHASE -> renderSequence(
                listOf(
                    ToneSegment(0.07f, 987.77, 987.77, 0.36, 2.0),
                    ToneSegment(0.16f, 1479.98, 1567.98, 0.42, 2.0)
                )
            )
            SystemSound.AWAKENING -> renderSequence(
                listOf(
                    ToneSegment(0.12f, 261.63, 523.25, 0.38, 1.5),
                    ToneSegment(0.12f, 523.25, 783.99, 0.40, 2.0),
                    ToneSegment(0.14f, 783.99, 1046.50, 0.42, 2.0),
                    ToneSegment(0.32f, 1046.50, 1567.98, 0.45, 1.5)
                )
            )
            SystemSound.LOOT_BOX_OPEN -> renderSequence(
                listOf(
                    ToneSegment(0.08f, 330.00, 440.00, 0.32, 1.5),
                    ToneSegment(0.08f, 440.00, 659.25, 0.36, 1.5),
                    ToneSegment(0.10f, 880.00, 1318.51, 0.42, 2.0),
                    ToneSegment(0.26f, 1567.98, 2093.00, 0.45, 2.0)
                )
            )
            SystemSound.RANK_UP -> renderSequence(
                listOf(
                    ToneSegment(0.09f, 440.00, 440.00, 0.38, 2.0),
                    ToneSegment(0.09f, 554.37, 554.37, 0.40, 2.0),
                    ToneSegment(0.09f, 659.25, 659.25, 0.42, 2.0),
                    ToneSegment(0.12f, 880.00, 880.00, 0.44, 2.0),
                    ToneSegment(0.38f, 1108.73, 1760.00, 0.48, 1.5)
                )
            )
            SystemSound.DAILY_LOGIN_CLAIM -> renderSequence(
                listOf(
                    ToneSegment(0.06f, 783.99, 783.99, 0.34, 2.0),
                    ToneSegment(0.06f, 1046.50, 1046.50, 0.38, 2.0),
                    ToneSegment(0.16f, 1567.98, 1567.98, 0.42, 1.5)
                )
            )
            SystemSound.WORKOUT_TICK -> renderSequence(
                listOf(
                    ToneSegment(0.05f, 659.25, 987.77, 0.36, 2.0),
                    ToneSegment(0.09f, 987.77, 1318.51, 0.40, 1.5)
                )
            )
            SystemSound.HYDRATION_COMPLETE -> renderSequence(
                listOf(
                    ToneSegment(0.07f, 783.99, 1046.50, 0.32, 2.0),
                    ToneSegment(0.07f, 1046.50, 1318.51, 0.35, 2.0),
                    ToneSegment(0.16f, 1567.98, 1975.53, 0.38, 2.0)
                )
            )
            SystemSound.EQUIP_GEAR -> renderSequence(
                listOf(
                    ToneSegment(0.05f, 440.00, 659.25, 0.36, 1.5),
                    ToneSegment(0.11f, 880.00, 1174.66, 0.42, 2.0)
                )
            )
            SystemSound.SELL_ITEM -> renderSequence(
                listOf(
                    ToneSegment(0.06f, 1174.66, 1479.98, 0.34, 2.0),
                    ToneSegment(0.06f, 1479.98, 1760.00, 0.38, 2.0),
                    ToneSegment(0.16f, 1760.00, 2093.00, 0.40, 1.5)
                )
            )
            SystemSound.PENALTY_CLEARED -> renderSequence(
                listOf(
                    ToneSegment(0.07f, 523.25, 659.25, 0.36, 1.5),
                    ToneSegment(0.08f, 783.99, 1046.50, 0.40, 2.0),
                    ToneSegment(0.18f, 1046.50, 1318.51, 0.42, 2.0)
                )
            )
        }
    }

    private data class ToneSegment(
        val durationSec: Float,
        val startFreq: Double,
        val endFreq: Double,
        val amplitude: Double,
        val overtone: Double
    )

    private fun renderSweep(
        durationSec: Float,
        startFreq: Double,
        endFreq: Double,
        amplitude: Double,
        overtone: Double
    ): ShortArray = renderSequence(listOf(ToneSegment(durationSec, startFreq, endFreq, amplitude, overtone)))

    private fun renderSequence(segments: List<ToneSegment>): ShortArray {
        val totalSamples = segments.sumOf { (it.durationSec * sampleRate).toInt() }
        val output = ShortArray(totalSamples)
        var offset = 0
        for (seg in segments) {
            val count = (seg.durationSec * sampleRate).toInt()
            var phase = 0.0
            var phase2 = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = seg.startFreq + (seg.endFreq - seg.startFreq) * t
                phase += 2.0 * PI * freq / sampleRate
                phase2 += 2.0 * PI * (freq * seg.overtone) / sampleRate
                val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                val decay = exp(-3.5 * t)
                val wave = (sin(phase) * 0.72 + sin(phase2) * 0.28)
                val value = (wave * seg.amplitude * attack * decay * Short.MAX_VALUE).toInt()
                output[offset + i] = value.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += count
        }
        return output
    }

    private fun renderLevelUp(): ShortArray {
        val notes = listOf(523.25, 659.25, 783.99, 1046.50)
        val arpeggio = renderSequence(
            notes.map { f -> ToneSegment(0.075f, f, f, 0.36, 2.0) } +
                listOf(ToneSegment(0.38f, 1318.51, 1567.98, 0.44, 1.5))
        )
        val tailStart = (0.30f * sampleRate).toInt().coerceAtMost(arpeggio.size)
        for (i in tailStart until arpeggio.size) {
            val t = (i - tailStart).toDouble() / (arpeggio.size - tailStart).coerceAtLeast(1)
            val sub = sin(2.0 * PI * 261.63 * i / sampleRate) * 0.18 * exp(-2.5 * t) * Short.MAX_VALUE
            val mixed = arpeggio[i].toInt() + sub.toInt()
            arpeggio[i] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return arpeggio
    }

    fun release() {
        executor.shutdown()
    }
}
