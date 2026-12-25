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

/**
 * Pure offline zero-permission synthesized sound engine using Android AudioTrack PCM tones.
 * Zero bundled MP3 bloat, instant low-latency gaming audio feedback.
 */
class SoundEngine {

    @Volatile
    var isEnabled: Boolean = true

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playPickup() = playToneSequence(listOf(520.0 to 38))

    fun playRotate() = playToneSequence(listOf(640.0 to 35, 760.0 to 30))

    fun playSnap() = playToneSequence(listOf(660.0 to 55, 880.0 to 80, 1175.0 to 95))

    fun playHint() = playToneSequence(listOf(784.0 to 65, 1046.5 to 65, 1318.5 to 110))

    fun playSort() = playToneSequence(listOf(420.0 to 40, 560.0 to 40, 720.0 to 55))

    fun playError() = playToneSequence(listOf(280.0 to 90, 210.0 to 120))

    fun playVictory() = playToneSequence(
        listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.5 to 220),
    )

    private fun playToneSequence(notes: List<Pair<Double, Int>>) {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                for ((freq, ms) in notes) {
                    val count = (sampleRate * ms) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-4.5 * i / count) * (1.0 - exp(-60.0 * i / count))
                        val sample = sin(2.0 * PI * freq * t) * env * 0.35
                        pcm[cursor++] = (sample * Short.MAX_VALUE).toInt().coerceIn(
                            Short.MIN_VALUE.toInt(),
                            Short.MAX_VALUE.toInt(),
                        ).toShort()
                    }
                }
                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = notes.sumOf { it.second }.toLong() + 60L
                Thread.sleep(sleepMs)
                track.stop()
                track.release()
            }
        }
    }
}
