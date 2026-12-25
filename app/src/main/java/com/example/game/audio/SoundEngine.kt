package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.simulation.GameEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Self-contained procedural PCM audio engine for Lumen Bastion.
 * Generates luminous crystal chimes, reflection ticks, convergence chords, and an optional
 * gentle ambient sanctuary pad with zero external asset dependencies.
 * Fails gracefully in headless/Robolectric environments.
 */
class SoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var sfxVolume: Float = 0.75f
    private var musicVolume: Float = 0.35f
    private var musicJob: Job? = null
    private var musicTrack: AudioTrack? = null
    private var isMusicPaused: Boolean = false
    private var lastEventTimeMs: Long = 0L

    companion object {
        private const val SAMPLE_RATE = 22050
    }

    fun updateVolumes(sfx: Float, music: Float) {
        sfxVolume = sfx.coerceIn(0f, 1f)
        musicVolume = music.coerceIn(0f, 1f)
        if (musicVolume <= 0.01f) {
            stopAmbientMusic()
        } else if (musicJob == null && !isMusicPaused) {
            startAmbientMusic()
        }
    }

    fun playEvent(event: GameEngine.GameSoundEvent) {
        if (sfxVolume <= 0.01f) return
        val now = System.currentTimeMillis()
        if (event == GameEngine.GameSoundEvent.ROTATE_TICK && now - lastEventTimeMs < 55L) return
        lastEventTimeMs = now

        scope.launch {
            runCatching {
                val pcm = synthesizeEvent(event)
                playPcmOneShot(pcm, sfxVolume)
            }
        }
    }

    fun startAmbientMusic() {
        isMusicPaused = false
        if (musicVolume <= 0.01f || musicJob?.isActive == true) return
        musicJob = scope.launch {
            runCatching {
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                musicTrack = track
                track.play()

                val chunkSamples = 2048
                val buffer = ShortArray(chunkSamples)
                var sampleIndex = 0L
                val freqs = doubleArrayOf(110.0, 164.81, 220.0, 261.63) // Soft A-minor sanctuary drone

                while (isActive && !isMusicPaused && musicVolume > 0.01f) {
                    val vol = musicVolume * 0.14f
                    for (i in 0 until chunkSamples) {
                        val t = (sampleIndex + i).toDouble() / SAMPLE_RATE
                        val breathe = 0.65 + 0.35 * sin(2.0 * PI * 0.12 * t)
                        var sum = 0.0
                        for (fIdx in freqs.indices) {
                            sum += sin(2.0 * PI * freqs[fIdx] * t) * (1.0 / (fIdx + 1.4))
                        }
                        val v = (sum * breathe * vol * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = v.toShort()
                    }
                    sampleIndex += chunkSamples
                    track.write(buffer, 0, chunkSamples)
                }
                track.stop()
                track.release()
                musicTrack = null
            }
        }
    }

    fun pauseAmbientMusic() {
        isMusicPaused = true
        musicJob?.cancel()
        musicJob = null
        runCatching {
            musicTrack?.pause()
            musicTrack?.release()
        }
        musicTrack = null
    }

    fun stopAmbientMusic() {
        pauseAmbientMusic()
    }

    fun release() {
        stopAmbientMusic()
    }

    private fun synthesizeEvent(event: GameEngine.GameSoundEvent): ShortArray = when (event) {
        GameEngine.GameSoundEvent.PLACE_COMPONENT ->
            toneSequence(listOf(523.25 to 0.06f, 783.99 to 0.09f), gain = 0.55f)
        GameEngine.GameSoundEvent.ROTATE_TICK ->
            toneSequence(listOf(1046.5 to 0.025f), gain = 0.25f)
        GameEngine.GameSoundEvent.PRISM_SPLIT ->
            chord(listOf(523.25, 659.25, 783.99, 1046.5), durationSec = 0.28f, gain = 0.50f)
        GameEngine.GameSoundEvent.LENS_CONVERGE ->
            chord(listOf(261.63, 392.0, 523.25, 659.25), durationSec = 0.36f, gain = 0.60f)
        GameEngine.GameSoundEvent.ENEMY_DEFEAT ->
            sweep(startHz = 660.0, endHz = 240.0, durationSec = 0.11f, gain = 0.42f)
        GameEngine.GameSoundEvent.WAVE_START ->
            toneSequence(listOf(293.66 to 0.11f, 440.0 to 0.16f), gain = 0.55f)
        GameEngine.GameSoundEvent.WAVE_CLEAR ->
            toneSequence(listOf(440.0 to 0.08f, 554.37 to 0.08f, 659.25 to 0.16f), gain = 0.55f)
        GameEngine.GameSoundEvent.GATE_HIT ->
            sweep(startHz = 160.0, endHz = 58.0, durationSec = 0.22f, gain = 0.68f)
        GameEngine.GameSoundEvent.UPGRADE_PICKED ->
            toneSequence(listOf(523.25 to 0.07f, 659.25 to 0.07f, 783.99 to 0.07f, 1046.5 to 0.16f), gain = 0.55f)
        GameEngine.GameSoundEvent.DISCOVERY ->
            toneSequence(listOf(659.25 to 0.07f, 880.0 to 0.08f, 1318.5 to 0.18f), gain = 0.52f)
        GameEngine.GameSoundEvent.VICTORY ->
            toneSequence(listOf(523.25 to 0.10f, 659.25 to 0.10f, 783.99 to 0.10f, 1046.5 to 0.30f), gain = 0.60f)
        GameEngine.GameSoundEvent.DEFEAT ->
            toneSequence(listOf(329.63 to 0.14f, 293.66 to 0.14f, 220.0 to 0.28f), gain = 0.60f)
        GameEngine.GameSoundEvent.INVALID_ACTION ->
            sweep(startHz = 220.0, endHz = 175.0, durationSec = 0.09f, gain = 0.45f)
    }

    private fun toneSequence(notes: List<Pair<Double, Float>>, gain: Float): ShortArray {
        val totalSamples = notes.sumOf { (it.second * SAMPLE_RATE).toInt() }
        val out = ShortArray(totalSamples)
        var offset = 0
        for ((freq, dur) in notes) {
            val count = (dur * SAMPLE_RATE).toInt()
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = exp(-4.8 * (i.toDouble() / count))
                val wave = sin(2.0 * PI * freq * t) + 0.3 * sin(4.0 * PI * freq * t)
                out[offset + i] = (wave * env * gain * 0.7 * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            offset += count
        }
        return out
    }

    private fun chord(freqs: List<Double>, durationSec: Float, gain: Float): ShortArray {
        val count = (durationSec * SAMPLE_RATE).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-3.5 * (i.toDouble() / count))
            var sum = 0.0
            for (f in freqs) sum += sin(2.0 * PI * f * t)
            out[i] = ((sum / freqs.size) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun sweep(startHz: Double, endHz: Double, durationSec: Float, gain: Float): ShortArray {
        val count = (durationSec * SAMPLE_RATE).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * frac
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = exp(-4.0 * frac)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun playPcmOneShot(pcm: ShortArray, volume: Float) {
        if (pcm.isEmpty()) return
        val scaled = ShortArray(pcm.size) { idx ->
            (pcm[idx] * volume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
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
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(scaled.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(scaled, 0, scaled.size)
        track.play()
        val durationMs = (scaled.size * 1000L / SAMPLE_RATE) + 60L
        Thread.sleep(durationMs)
        track.stop()
        track.release()
    }
}
