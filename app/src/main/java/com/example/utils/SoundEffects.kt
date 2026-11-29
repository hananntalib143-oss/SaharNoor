package com.example.utils

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.data.model.AdhanTone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 44100

    fun playTasbihClick() {
        scope.launch {
            playToneSequence(
                listOf(ToneNote(freqHz = 780.0, durationMs = 28, gain = 0.22, decay = 95.0))
            )
        }
    }

    fun playTargetChime() {
        scope.launch {
            playToneSequence(
                listOf(
                    ToneNote(freqHz = 523.25, durationMs = 170, gain = 0.28, decay = 8.0),
                    ToneNote(freqHz = 659.25, durationMs = 200, gain = 0.28, decay = 7.0),
                    ToneNote(freqHz = 783.99, durationMs = 340, gain = 0.30, decay = 5.0)
                )
            )
        }
    }

    fun playFatimaStepChime() {
        scope.launch {
            playToneSequence(
                listOf(
                    ToneNote(freqHz = 587.33, durationMs = 150, gain = 0.26, decay = 9.0),
                    ToneNote(freqHz = 880.00, durationMs = 240, gain = 0.26, decay = 7.0)
                )
            )
        }
    }

    fun playAdhanChime(tone: AdhanTone, volume: Float = 0.8f) {
        scope.launch {
            val v = volume.coerceIn(0.1f, 1.0f).toDouble()
            val notes = when (tone) {
                AdhanTone.MAKKAH -> listOf(
                    ToneNote(440.0, 260, 0.32 * v, 4.5),
                    ToneNote(523.25, 260, 0.32 * v, 4.5),
                    ToneNote(659.25, 340, 0.34 * v, 4.0),
                    ToneNote(587.33, 450, 0.30 * v, 3.5)
                )
                AdhanTone.MADINAH -> listOf(
                    ToneNote(392.0, 260, 0.30 * v, 4.5),
                    ToneNote(493.88, 280, 0.32 * v, 4.0),
                    ToneNote(587.33, 420, 0.32 * v, 3.5)
                )
                AdhanTone.AL_AQSA -> listOf(
                    ToneNote(440.0, 220, 0.28 * v, 5.0),
                    ToneNote(554.37, 260, 0.28 * v, 4.5),
                    ToneNote(659.25, 420, 0.28 * v, 3.5)
                )
                AdhanTone.GENTLE_CHIME -> listOf(
                    ToneNote(528.0, 280, 0.26 * v, 5.0),
                    ToneNote(660.0, 380, 0.26 * v, 4.0)
                )
            }
            playToneSequence(notes)
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationMs: Int,
        val gain: Double,
        val decay: Double
    )

    private fun playToneSequence(notes: List<ToneNote>) {
        runCatching {
            val totalSamples = notes.sumOf { (SAMPLE_RATE * it.durationMs) / 1000 }
            if (totalSamples <= 0) return
            val buffer = ShortArray(totalSamples)
            var offset = 0
            for (note in notes) {
                val count = (SAMPLE_RATE * note.durationMs) / 1000
                for (i in 0 until count) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val env = exp(-note.decay * t) * (1.0 - exp(-220.0 * t))
                    val wave = sin(2.0 * PI * note.freqHz * t) + 0.25 * sin(4.0 * PI * note.freqHz * t)
                    val sample = (wave * env * note.gain * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    buffer[offset + i] = sample.toShort()
                }
                offset += count
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            val waitMs = notes.sumOf { it.durationMs }.toLong() + 120L
            Thread.sleep(waitMs)
            track.stop()
            track.release()
        }
    }
}
