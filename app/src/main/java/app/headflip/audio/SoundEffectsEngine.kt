package app.headflip.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

enum class SoundEffect {
    POP_SELECT,
    POP_DESELECT,
    SURPRISE_SHUFFLE,
    COUNTDOWN_TICK,
    COUNTDOWN_GO,
    CORRECT,
    PASS,
    WARNING_TICK,
    TIME_UP
}

/**
 * Generates clean, zero-dependency PCM arcade/party sound effects at startup
 * and plays them via AudioTrack with low latency.
 */
class SoundEffectsEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 44100

    private val samples: Map<SoundEffect, ShortArray> by lazy {
        mapOf(
            SoundEffect.POP_SELECT to synthNotes(listOf(Note(523.25, 38, 0.28), Note(783.99, 55, 0.30))),
            SoundEffect.POP_DESELECT to synthNotes(listOf(Note(523.25, 42, 0.24), Note(392.0, 48, 0.22))),
            SoundEffect.SURPRISE_SHUFFLE to synthNotes(
                listOf(
                    Note(523.25, 55, 0.32),
                    Note(659.25, 55, 0.34),
                    Note(783.99, 55, 0.36),
                    Note(1046.5, 110, 0.38)
                )
            ),
            SoundEffect.COUNTDOWN_TICK to synthNotes(listOf(Note(660.0, 90))),
            SoundEffect.COUNTDOWN_GO to synthNotes(listOf(Note(880.0, 110), Note(1318.5, 220))),
            SoundEffect.CORRECT to synthNotes(listOf(Note(587.33, 85), Note(880.0, 95), Note(1174.66, 180))),
            SoundEffect.PASS to synthNotes(listOf(Note(392.0, 100), Note(261.63, 190))),
            SoundEffect.WARNING_TICK to synthNotes(listOf(Note(987.77, 65))),
            SoundEffect.TIME_UP to synthNotes(
                listOf(
                    Note(523.25, 110),
                    Note(659.25, 110),
                    Note(783.99, 110),
                    Note(1046.5, 340)
                )
            )
        )
    }

    private data class Note(val freqHz: Double, val durationMs: Int, val volume: Double = 0.45)

    fun warmUp() {
        scope.launch { samples.size }
    }

    fun play(effect: SoundEffect, enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val pcm = samples[effect] ?: return@runCatching
                val bufferBytes = pcm.size * 2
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(bufferBytes)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
                runCatching { track.stop() }
                track.release()
            }
        }
    }

    private fun synthNotes(notes: List<Note>): ShortArray {
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        val output = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
            val count = (sampleRate * note.durationMs) / 1000
            val attack = (count * 0.08).toInt().coerceAtLeast(1)
            val release = (count * 0.25).toInt().coerceAtLeast(1)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val env = when {
                    i < attack -> i.toDouble() / attack
                    i > count - release -> (count - i).toDouble() / release
                    else -> 1.0
                }.coerceIn(0.0, 1.0)
                // Fundamental + subtle second harmonic for a warm synth timbre
                val wave = 0.78 * sin(2.0 * PI * note.freqHz * t) +
                    0.22 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                val value = (wave * env * note.volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                output[offset + i] = value.toShort()
            }
            offset += count
        }
        return output
    }
}
