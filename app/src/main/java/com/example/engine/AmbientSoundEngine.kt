package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import com.example.model.AmbientSoundId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Procedural ambient soundscape synthesizer for restful sleep and focus sessions.
 * Uses USAGE_MEDIA so users can comfortably adjust loudness with device media controls.
 */
object AmbientSoundEngine {
    private const val TAG = "AmbientSoundEngine"
    private const val SAMPLE_RATE = 22050

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playJob: Job? = null
    private var timerJob: Job? = null
    private var currentTrack: AudioTrack? = null

    private val _activeSoundId = MutableStateFlow<AmbientSoundId?>(null)
    val activeSoundId: StateFlow<AmbientSoundId?> = _activeSoundId.asStateFlow()

    private val _sleepTimerMinutes = MutableStateFlow(30)
    val sleepTimerMinutes: StateFlow<Int> = _sleepTimerMinutes.asStateFlow()

    private val _remainingMillis = MutableStateFlow<Long?>(null)
    val remainingMillis: StateFlow<Long?> = _remainingMillis.asStateFlow()

    private val _volume = MutableStateFlow(0.55f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val loopCache = HashMap<AmbientSoundId, ShortArray>()

    fun toggle(sound: AmbientSoundId) {
        if (_activeSoundId.value == sound) {
            stop()
        } else {
            play(sound)
        }
    }

    fun play(sound: AmbientSoundId) {
        stop()
        _activeSoundId.value = sound
        val timerMins = _sleepTimerMinutes.value
        if (timerMins > 0) {
            startSleepTimer(timerMins)
        } else {
            _remainingMillis.value = null
        }

        playJob = scope.launch {
            try {
                val pcm = synchronized(loopCache) {
                    loopCache.getOrPut(sound) { synthesizeLoop(sound) }
                }
                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(SAMPLE_RATE / 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                currentTrack = track
                track.setVolume(_volume.value.coerceIn(0.05f, 1f))
                track.play()

                val chunk = 2048
                var offset = 0
                while (isActive && _activeSoundId.value == sound) {
                    val count = minOf(chunk, pcm.size - offset)
                    track.write(pcm, offset, count)
                    offset += count
                    if (offset >= pcm.size) offset = 0

                    // Smooth fade-out during the final 10 seconds of the sleep timer
                    val rem = _remainingMillis.value
                    val baseVol = _volume.value.coerceIn(0.05f, 1f)
                    val targetVol = if (rem != null && rem in 1L..10_000L) {
                        baseVol * (rem / 10_000f).coerceIn(0f, 1f)
                    } else {
                        baseVol
                    }
                    runCatching { track.setVolume(targetVol) }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error playing ambient soundscape", e)
            }
        }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        val sanitized = minutes.coerceIn(0, 120)
        _sleepTimerMinutes.value = sanitized
        if (_activeSoundId.value != null) {
            if (sanitized > 0) {
                startSleepTimer(sanitized)
            } else {
                timerJob?.cancel()
                _remainingMillis.value = null
            }
        }
    }

    fun setVolume(value: Float) {
        val clamped = value.coerceIn(0.05f, 1f)
        _volume.value = clamped
        runCatching { currentTrack?.setVolume(clamped) }
    }

    private fun startSleepTimer(minutes: Int) {
        timerJob?.cancel()
        val endAt = System.currentTimeMillis() + minutes * 60_000L
        _remainingMillis.value = minutes * 60_000L
        timerJob = scope.launch {
            while (isActive && _activeSoundId.value != null) {
                val rem = endAt - System.currentTimeMillis()
                if (rem <= 0L) {
                    stop()
                    break
                }
                _remainingMillis.value = rem
                delay(500L)
            }
        }
    }

    fun stop() {
        playJob?.cancel()
        playJob = null
        timerJob?.cancel()
        timerJob = null
        try {
            currentTrack?.apply {
                pause()
                flush()
                stop()
                release()
            }
        } catch (_: Exception) {
        }
        currentTrack = null
        _activeSoundId.value = null
        _remainingMillis.value = null
    }

    private fun synthesizeLoop(sound: AmbientSoundId): ShortArray {
        val durationSec = 8
        val totalSamples = SAMPLE_RATE * durationSec
        val rng = Random(sound.id.hashCode())
        val raw = DoubleArray(totalSamples)

        when (sound) {
            AmbientSoundId.LLUVIA_SUAVE -> {
                var brown = 0.0
                var prev = 0.0
                for (i in 0 until totalSamples) {
                    val white = rng.nextDouble(-1.0, 1.0)
                    brown = (brown + 0.04 * white) / 1.04
                    val softHiss = (white - prev) * 0.14
                    prev = white
                    val droplet = if (rng.nextInt(1400) == 0) rng.nextDouble(0.2, 0.55) else 0.0
                    raw[i] = brown * 2.1 + softHiss + droplet
                }
                smoothLoopEdges(raw, SAMPLE_RATE / 2)
            }

            AmbientSoundId.RUIDO_MARRON -> {
                var last = 0.0
                for (i in 0 until totalSamples) {
                    val white = rng.nextDouble(-1.0, 1.0)
                    last = (last + 0.024 * white) / 1.024
                    raw[i] = last * 3.1
                }
                smoothLoopEdges(raw, SAMPLE_RATE / 2)
            }

            AmbientSoundId.OLAS_MAR -> {
                var brown = 0.0
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val swell = 0.35 + 0.65 * ((sin(2 * PI * t / durationSec - PI / 2) + 1.0) / 2.0)
                    val white = rng.nextDouble(-1.0, 1.0)
                    brown = (brown + 0.032 * white) / 1.032
                    val foam = white * 0.10 * swell * swell
                    raw[i] = (brown * 2.5 + foam) * swell
                }
                smoothLoopEdges(raw, SAMPLE_RATE / 2)
            }

            AmbientSoundId.BRISA_NOCTURNA -> {
                var brown = 0.0
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val gust = 0.55 + 0.45 * sin(2 * PI * t / durationSec)
                    val white = rng.nextDouble(-1.0, 1.0)
                    brown = (brown + 0.018 * white) / 1.018
                    val hum = sin(2 * PI * 110.0 * t) * 0.035 + sin(2 * PI * 164.81 * t) * 0.02
                    raw[i] = (brown * 2.6 * gust) + hum
                }
                smoothLoopEdges(raw, SAMPLE_RATE / 2)
            }

            AmbientSoundId.CHIMENEA_CALIDA -> {
                var brown = 0.0
                var crackleEnv = 0.0
                for (i in 0 until totalSamples) {
                    val white = rng.nextDouble(-1.0, 1.0)
                    brown = (brown + 0.022 * white) / 1.022
                    if (rng.nextInt(1800) == 0) {
                        crackleEnv = rng.nextDouble(0.28, 0.72)
                    } else {
                        crackleEnv *= 0.992
                    }
                    val pop = white * crackleEnv * 0.55
                    val ember = abs(sin(2 * PI * i / (SAMPLE_RATE * 4.0))) * 0.25 + 0.75
                    raw[i] = brown * 2.2 * ember + pop
                }
                smoothLoopEdges(raw, SAMPLE_RATE / 2)
            }
        }

        return ShortArray(totalSamples) { i ->
            val v = tanh(raw[i] * 0.95)
            (v * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
    }

    private fun smoothLoopEdges(buffer: DoubleArray, fadeLen: Int) {
        val len = fadeLen.coerceAtMost(buffer.size / 4)
        for (i in 0 until len) {
            val w = i.toDouble() / len
            val tailIdx = buffer.size - len + i
            val blended = buffer[tailIdx] * (1.0 - w) + buffer[i] * w
            buffer[tailIdx] = blended
            buffer[i] = blended
        }
    }
}
