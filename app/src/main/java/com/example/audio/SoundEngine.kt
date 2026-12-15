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
 * Procedural zero-latency sound effects synthesizer for Tropic Crush.
 * Generates crisp tropical marimba notes, laser sweeps, wrapped booms,
 * rainbow harp arpeggios, and spin wheel peg ticks directly into PCM buffers.
 */
class SoundEngine {
    @Volatile
    var enabled: Boolean = true

    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // Pentatonic island marimba scale (C5, D5, E5, G5, A5, C6, D6, E6)
    private val comboNotesHz = doubleArrayOf(
        523.25, 587.33, 659.25, 783.99, 880.00, 1046.50, 1174.66, 1318.51
    )

    private val swapBuffer: ShortArray by lazy { synthesizeSwoosh(280.0, 560.0, 90, 0.35) }
    private val invalidSwapBuffer: ShortArray by lazy { synthesizeDoublePop(220.0, 165.0, 150) }
    private val clickBuffer: ShortArray by lazy { synthesizeMarimbaNote(740.0, 65, 0.32) }
    private val wheelTickBuffer: ShortArray by lazy { synthesizeWoodTick(1180.0, 32, 0.42) }
    private val stripedBlastBuffer: ShortArray by lazy { synthesizeLaserSweep(420.0, 1680.0, 240) }
    private val wrappedBoomBuffer: ShortArray by lazy { synthesizeWrappedBoom(260) }
    private val colorBombBuffer: ShortArray by lazy {
        synthesizeArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 1318.51, 1567.98), 46)
    }
    private val rewardFanfareBuffer: ShortArray by lazy {
        synthesizeArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1046.50), 75)
    }
    private val victoryBuffer: ShortArray by lazy {
        synthesizeArpeggio(doubleArrayOf(523.25, 659.25, 783.99, 1046.50, 783.99, 1046.50, 1318.51), 85)
    }
    private val outOfMovesBuffer: ShortArray by lazy {
        synthesizeArpeggio(doubleArrayOf(440.0, 392.0, 349.23, 293.66), 110)
    }
    private val comboBuffers: List<ShortArray> by lazy {
        comboNotesHz.map { freq -> synthesizeMarimbaNote(freq, 170, 0.50) }
    }

    fun playButtonClick() = playBuffer(clickBuffer)
    fun playSwap() = playBuffer(swapBuffer)
    fun playInvalidSwap() = playBuffer(invalidSwapBuffer)
    fun playWheelTick() = playBuffer(wheelTickBuffer)
    fun playStripedBlast() = playBuffer(stripedBlastBuffer)
    fun playWrappedBoom() = playBuffer(wrappedBoomBuffer)
    fun playColorBomb() = playBuffer(colorBombBuffer)
    fun playRewardFanfare() = playBuffer(rewardFanfareBuffer)
    fun playLevelVictory() = playBuffer(victoryBuffer)
    fun playOutOfMoves() = playBuffer(outOfMovesBuffer)

    fun playMatch(comboStep: Int) {
        val idx = comboStep.coerceIn(0, comboBuffers.lastIndex)
        playBuffer(comboBuffers[idx])
    }

    private fun playBuffer(pcm: ShortArray) {
        if (!enabled) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                val byteSize = pcm.size * 2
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
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
            } catch (_: Exception) {
                // Swallow audio hardware edge cases on emulators without audio sinks
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    private fun synthesizeMarimbaNote(freqHz: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - exp(-t * 320.0)) * exp(-t * 14.5)
            val fundamental = sin(2.0 * PI * freqHz * t)
            val overtone = 0.28 * sin(2.0 * PI * (freqHz * 2.0) * t) * exp(-t * 28.0)
            val shimmer = 0.10 * sin(2.0 * PI * (freqHz * 3.98) * t) * exp(-t * 45.0)
            val sample = ((fundamental + overtone + shimmer) * env * gain * 32767.0)
                .toInt().coerceIn(-32767, 32767)
            out[i] = sample.toShort()
        }
        return out
    }

    private fun synthesizeWoodTick(freqHz: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 120.0)
            val body = sin(2.0 * PI * freqHz * t) + 0.4 * sin(2.0 * PI * (freqHz * 2.4) * t)
            out[i] = ((body * env * gain * 32767.0).toInt().coerceIn(-32767, 32767)).toShort()
        }
        return out
    }

    private fun synthesizeSwoosh(startHz: Double, endHz: Double, durationMs: Int, gain: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * frac
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * frac) * 0.85
            out[i] = ((sin(phase) * env * gain * 32767.0).toInt().coerceIn(-32767, 32767)).toShort()
        }
        return out
    }

    private fun synthesizeDoublePop(freq1: Double, freq2: Double, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val half = count / 2
        for (i in 0 until count) {
            val localIdx = if (i < half) i else i - half
            val t = localIdx.toDouble() / sampleRate
            val f = if (i < half) freq1 else freq2
            val env = exp(-t * 36.0)
            val s = sin(2.0 * PI * f * t) * env * 0.35
            out[i] = ((s * 32767.0).toInt().coerceIn(-32767, 32767)).toShort()
        }
        return out
    }

    private fun synthesizeLaserSweep(startHz: Double, endHz: Double, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * (frac * frac)
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - frac) * sin(PI * frac.coerceAtMost(0.95))
            val tone = sin(phase) + 0.35 * sin(phase * 2.0)
            out[i] = ((tone * env * 0.42 * 32767.0).toInt().coerceIn(-32767, 32767)).toShort()
        }
        return out
    }

    private fun synthesizeWrappedBoom(durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        var phase = 0.0
        val rng = Random(42)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val frac = i.toDouble() / count
            val freq = 190.0 * exp(-t * 9.0) + 55.0
            phase += 2.0 * PI * freq / sampleRate
            val sub = sin(phase) * exp(-t * 11.0)
            val fizz = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 28.0) * 0.25
            val pop = sin(2.0 * PI * 980.0 * t) * exp(-t * 35.0) * 0.25
            val mix = (sub * 0.75 + fizz + pop) * (1.0 - frac * 0.2) * 0.55
            out[i] = ((mix * 32767.0).toInt().coerceIn(-32767, 32767)).toShort()
        }
        return out
    }

    private fun synthesizeArpeggio(notes: DoubleArray, stepMs: Int): ShortArray {
        val stepSamples = (sampleRate * stepMs) / 1000
        val tailSamples = (sampleRate * 260) / 1000
        val total = stepSamples * notes.size + tailSamples
        val mix = DoubleArray(total)
        notes.forEachIndexed { idx, freq ->
            val offset = idx * stepSamples
            val noteLen = (sampleRate * 240) / 1000
            for (j in 0 until noteLen) {
                val pos = offset + j
                if (pos >= total) break
                val t = j.toDouble() / sampleRate
                val env = (1.0 - exp(-t * 280.0)) * exp(-t * 11.0)
                mix[pos] += (sin(2.0 * PI * freq * t) + 0.25 * sin(4.0 * PI * freq * t)) * env * 0.28
            }
        }
        return ShortArray(total) { i ->
            (mix[i].coerceIn(-0.95, 0.95) * 32767.0).toInt().toShort()
        }
    }
}
