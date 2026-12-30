package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.util.Log
import com.example.model.AlarmToneId
import com.example.model.SystemRingtoneItem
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
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Real-time polyphonic alarm sound synthesizer & system ringtone player.
 * Uses USAGE_ALARM so alarms remain audible even in silent/vibrate media contexts when permitted.
 */
object AlarmAudioEngine {
    private const val TAG = "AlarmAudioEngine"
    private const val SAMPLE_RATE = 24000

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var synthJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrack: AudioTrack? = null

    private val _playingSoundId = MutableStateFlow<String?>(null)
    val playingSoundId: StateFlow<String?> = _playingSoundId.asStateFlow()

    private val _waveformLevels = MutableStateFlow(List(18) { 0.12f })
    val waveformLevels: StateFlow<List<Float>> = _waveformLevels.asStateFlow()

    private val pcmCache = HashMap<String, ShortArray>()

    fun querySystemAlarmRingtones(context: Context): List<SystemRingtoneItem> {
        val result = mutableListOf<SystemRingtoneItem>()
        try {
            val manager = RingtoneManager(context).apply {
                setType(RingtoneManager.TYPE_ALARM)
            }
            val cursor = manager.cursor ?: return emptyList()
            cursor.use { c ->
                val seen = HashSet<String>()
                while (c.moveToNext()) {
                    val title = c.getString(RingtoneManager.TITLE_COLUMN_INDEX) ?: "Tono de alarma"
                    val uri = manager.getRingtoneUri(c.position)?.toString() ?: continue
                    if (seen.add(uri)) {
                        result.add(SystemRingtoneItem(uriString = uri, title = title))
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to query system alarm ringtones", e)
        }
        return result.take(20)
    }

    fun play(
        context: Context,
        soundId: String,
        isSystemSound: Boolean,
        volume: Float = 0.85f,
        gentleWake: Boolean = false,
        loop: Boolean = true
    ) {
        AmbientSoundEngine.stop()
        stop()
        _playingSoundId.value = soundId
        val targetVolume = volume.coerceIn(0.08f, 1.0f)

        if (isSystemSound) {
            playSystemUri(context, soundId, targetVolume, gentleWake, loop)
        } else {
            val tone = AlarmToneId.fromId(soundId) ?: AlarmToneId.AMANECER_DORADO
            playSynthesizedTone(tone, targetVolume, gentleWake, loop)
        }
    }

    fun togglePreview(
        context: Context,
        soundId: String,
        isSystemSound: Boolean,
        volume: Float
    ) {
        if (_playingSoundId.value == soundId) {
            stop()
        } else {
            play(
                context = context,
                soundId = soundId,
                isSystemSound = isSystemSound,
                volume = volume,
                gentleWake = false,
                loop = true
            )
        }
    }

    fun stop() {
        synthJob?.cancel()
        synthJob = null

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

        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null

        _playingSoundId.value = null
        _waveformLevels.value = List(18) { 0.12f }
    }

    private fun playSystemUri(
        context: Context,
        uriString: String,
        targetVolume: Float,
        gentleWake: Boolean,
        loop: Boolean
    ) {
        synthJob = scope.launch {
            try {
                val uri = runCatching { Uri.parse(uriString) }.getOrNull()
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    setDataSource(context.applicationContext, uri)
                    isLooping = loop
                    prepare()
                    val startVol = if (gentleWake) 0.1f else targetVolume
                    setVolume(startVol, startVol)
                    start()
                }
                mediaPlayer = player

                var tick = 0
                val fadeTicks = if (gentleWake) 250 else 1
                while (isActive && _playingSoundId.value == uriString) {
                    if (gentleWake && tick <= fadeTicks) {
                        val frac = (tick.toFloat() / fadeTicks).coerceIn(0f, 1f)
                        val v = 0.08f + (targetVolume - 0.08f) * frac
                        runCatching { player.setVolume(v, v) }
                    }
                    // Gentle pulsing visualizer for system ringtones
                    val bars = List(18) { idx ->
                        val wave = sin(tick * 0.28 + idx * 0.55) * 0.35 + 0.45
                        (wave * (0.65 + 0.35 * sin(tick * 0.11 + idx))).toFloat().coerceIn(0.14f, 0.95f)
                    }
                    _waveformLevels.value = bars
                    tick++
                    delay(85L)
                }
            } catch (e: Exception) {
                Log.w(TAG, "System tone failed, falling back to synthesized chime", e)
                playSynthesizedTone(AlarmToneId.AMANECER_DORADO, targetVolume, gentleWake, loop)
            }
        }
    }

    private fun playSynthesizedTone(
        tone: AlarmToneId,
        targetVolume: Float,
        gentleWake: Boolean,
        loop: Boolean
    ) {
        synthJob = scope.launch {
            try {
                val pcm = synchronized(pcmCache) {
                    pcmCache.getOrPut(tone.id) { synthesizePattern(tone) }
                }

                val minBuffer = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(SAMPLE_RATE / 4)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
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
                val startVol = if (gentleWake) 0.10f else targetVolume
                track.setVolume(startVol)
                track.play()

                val chunkSize = 1600 // ~66 ms chunks for crisp live waveform updates
                val fadeSamplesTotal = if (gentleWake) SAMPLE_RATE * 25 else 1
                var totalWritten = 0L

                do {
                    var offset = 0
                    while (offset < pcm.size && isActive && _playingSoundId.value == tone.id) {
                        val count = minOf(chunkSize, pcm.size - offset)
                        track.write(pcm, offset, count)
                        totalWritten += count

                        if (gentleWake && totalWritten <= fadeSamplesTotal) {
                            val frac = (totalWritten.toFloat() / fadeSamplesTotal).coerceIn(0f, 1f)
                            val v = 0.08f + (targetVolume - 0.08f) * frac * frac
                            runCatching { track.setVolume(v) }
                        }

                        // Compute real RMS-based spectrum bars from the live audio chunk
                        _waveformLevels.value = computeBars(pcm, offset, count, totalWritten)
                        offset += count
                    }
                } while (loop && isActive && _playingSoundId.value == tone.id)
            } catch (e: Exception) {
                Log.e(TAG, "Error playing synthesized alarm tone", e)
            } finally {
                if (_playingSoundId.value == tone.id) {
                    _waveformLevels.value = List(18) { 0.12f }
                }
            }
        }
    }

    private fun computeBars(pcm: ShortArray, offset: Int, count: Int, phaseSeed: Long): List<Float> {
        val barCount = 18
        val step = (count / barCount).coerceAtLeast(1)
        return List(barCount) { b ->
            val start = offset + b * step
            val end = minOf(start + step, offset + count)
            var sum = 0.0
            for (i in start until end) {
                sum += abs(pcm[i].toDouble())
            }
            val avg = if (end > start) sum / (end - start) / 22000.0 else 0.0
            val organic = 0.72 + 0.28 * sin(phaseSeed * 0.0005 + b * 0.7)
            (avg * organic * 2.2).toFloat().coerceIn(0.12f, 1f)
        }
    }

    private fun synthesizePattern(tone: AlarmToneId): ShortArray {
        val durationSec = when (tone) {
            AlarmToneId.AMANECER_DORADO -> 5.2
            AlarmToneId.CAMPANAS_CRISTAL -> 4.6
            AlarmToneId.BRISA_MARIMBA -> 4.0
            AlarmToneId.PULSO_ZEN -> 6.0
            AlarmToneId.PIANO_MATINAL -> 5.4
            AlarmToneId.CLASICO_DESPERTADOR -> 2.8
            AlarmToneId.HORIZONTE_DIGITAL -> 3.6
            AlarmToneId.SIRENA_ENFOQUE -> 2.8
        }
        val numSamples = (SAMPLE_RATE * durationSec).toInt()
        val buffer = DoubleArray(numSamples)

        when (tone) {
            AlarmToneId.AMANECER_DORADO -> {
                // Warm Dmaj9 sunrise pad + delicate harp arpeggio
                val arpNotes = listOf(
                    0.0 to 293.66, 0.35 to 369.99, 0.70 to 440.00, 1.05 to 554.37,
                    1.40 to 659.25, 2.00 to 587.33, 2.45 to 440.00, 2.90 to 369.99,
                    3.45 to 493.88, 3.85 to 554.37, 4.25 to 659.25
                )
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val padEnv = sin(PI * (t / durationSec).coerceIn(0.0, 1.0))
                    val pad = (sin(2 * PI * 146.83 * t) * 0.16 +
                        sin(2 * PI * 220.0 * t) * 0.12 +
                        sin(2 * PI * 277.18 * t) * 0.08) * padEnv
                    var harp = 0.0
                    for ((start, freq) in arpNotes) {
                        val dt = t - start
                        if (dt in 0.0..1.6) {
                            val env = (1.0 - exp(-dt * 45.0)) * exp(-dt * 2.9)
                            harp += (sin(2 * PI * freq * dt) * 0.36 +
                                sin(2 * PI * freq * 2 * dt) * 0.09) * env
                        }
                    }
                    buffer[i] = pad + harp * 0.52
                }
            }

            AlarmToneId.CAMPANAS_CRISTAL -> {
                val chimes = listOf(
                    0.0 to 523.25, 0.42 to 659.25, 0.84 to 783.99, 1.32 to 1046.50,
                    2.10 to 987.77, 2.52 to 783.99, 2.94 to 659.25, 3.45 to 587.33
                )
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0
                    for ((start, freq) in chimes) {
                        val dt = t - start
                        if (dt in 0.0..1.8) {
                            val env = (1.0 - exp(-dt * 120.0)) * exp(-dt * 2.6)
                            sample += (
                                sin(2 * PI * freq * dt) * 0.45 +
                                    sin(2 * PI * freq * 2.01 * dt) * 0.18 +
                                    sin(2 * PI * freq * 3.02 * dt) * 0.07
                                ) * env
                        }
                    }
                    buffer[i] = sample * 0.65
                }
            }

            AlarmToneId.BRISA_MARIMBA -> {
                val melody = listOf(
                    0.00 to 523.25, 0.22 to 659.25, 0.44 to 783.99, 0.70 to 659.25,
                    0.96 to 880.00, 1.30 to 783.99, 1.70 to 659.25, 1.94 to 587.33,
                    2.20 to 659.25, 2.46 to 783.99, 2.74 to 1046.50, 3.16 to 783.99
                )
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0
                    for ((start, freq) in melody) {
                        val dt = t - start
                        if (dt in 0.0..0.65) {
                            val env = (1.0 - exp(-dt * 180.0)) * exp(-dt * 8.5)
                            sample += (sin(2 * PI * freq * dt) * 0.72 +
                                sin(2 * PI * freq * 3.98 * dt) * 0.14 * exp(-dt * 18.0)) * env
                        }
                    }
                    buffer[i] = sample * 0.7
                }
            }

            AlarmToneId.PULSO_ZEN -> {
                // Singing bowl with subtle beating shimmer
                val strikes = listOf(0.0 to 256.0, 2.9 to 322.0)
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0
                    for ((start, base) in strikes) {
                        val dt = t - start
                        if (dt in 0.0..3.6) {
                            val env = (1.0 - exp(-dt * 14.0)) * exp(-dt * 0.95)
                            val shimmer = sin(2 * PI * 1.4 * dt) * 0.12 + 0.88
                            sample += (
                                sin(2 * PI * base * dt) * 0.45 +
                                    sin(2 * PI * (base * 1.006) * dt) * 0.25 +
                                    sin(2 * PI * (base * 2.71) * dt) * 0.14 * exp(-dt * 1.8) +
                                    sin(2 * PI * (base * 4.02) * dt) * 0.06 * exp(-dt * 2.6)
                                ) * env * shimmer
                        }
                    }
                    buffer[i] = sample * 0.72
                }
            }

            AlarmToneId.PIANO_MATINAL -> {
                val chords = listOf(
                    0.0 to listOf(261.63, 329.63, 392.00, 493.88), // Cmaj7
                    1.35 to listOf(220.00, 261.63, 329.63, 392.00), // Am7
                    2.70 to listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                    4.05 to listOf(196.00, 246.94, 293.66, 392.00)  // G
                )
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0
                    for ((start, notes) in chords) {
                        val dt = t - start
                        if (dt in 0.0..1.55) {
                            val env = (1.0 - exp(-dt * 55.0)) * exp(-dt * 1.8)
                            val tremolo = 0.88 + 0.12 * sin(2 * PI * 4.5 * dt)
                            notes.forEachIndexed { idx, f ->
                                val noteDt = (dt - idx * 0.05).coerceAtLeast(0.0)
                                sample += (sin(2 * PI * f * noteDt) * 0.28 +
                                    sin(2 * PI * f * 2 * noteDt) * 0.06 * exp(-noteDt * 4.0)) * env * tremolo
                            }
                        }
                    }
                    buffer[i] = sample * 0.72
                }
            }

            AlarmToneId.CLASICO_DESPERTADOR -> {
                // Classic twin-bell mechanical alarm burst with crisp silence gap
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val activeBurst = (t in 0.0..0.85) || (t in 1.25..2.10)
                    if (activeBurst) {
                        val hammer = abs(sin(2 * PI * 14.0 * t))
                        val env = 0.35 + 0.65 * hammer
                        val bell = sin(2 * PI * 1050.0 * t) * 0.40 +
                            sin(2 * PI * 2120.0 * t) * 0.28 +
                            sin(2 * PI * 3210.0 * t) * 0.16
                        buffer[i] = bell * env * 0.78
                    }
                }
            }

            AlarmToneId.HORIZONTE_DIGITAL -> {
                val pulses = listOf(
                    0.00 to 698.46, 0.16 to 880.00, 0.32 to 1046.50, 0.50 to 1396.91,
                    1.15 to 698.46, 1.31 to 880.00, 1.47 to 1046.50, 1.65 to 1396.91,
                    2.45 to 880.00, 2.63 to 1046.50, 2.81 to 1396.91
                )
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    var sample = 0.0
                    for ((start, f) in pulses) {
                        val dt = t - start
                        if (dt in 0.0..0.18) {
                            val env = (1.0 - exp(-dt * 240.0)) * exp(-dt * 12.0)
                            sample += (sin(2 * PI * f * dt) * 0.65 +
                                sin(2 * PI * f * 2 * dt) * 0.20) * env
                        }
                    }
                    buffer[i] = sample * 0.75
                }
            }

            AlarmToneId.SIRENA_ENFOQUE -> {
                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    val cycle = t % 0.70
                    val active = cycle < 0.48
                    if (active) {
                        val freq = if ((t / 0.70).toInt() % 2 == 0) 920.0 else 1180.0
                        val env = sin(PI * (cycle / 0.48)).coerceAtLeast(0.0)
                        val raw = sin(2 * PI * freq * t) * 0.68 +
                            sin(2 * PI * (freq * 1.5) * t) * 0.22
                        buffer[i] = raw * (0.35 + 0.65 * env) * 0.85
                    }
                }
            }
        }

        // Convert to soft-saturated 16-bit PCM with gentle seam fade
        val fadeEdge = (SAMPLE_RATE * 0.03).toInt().coerceAtLeast(1)
        return ShortArray(numSamples) { i ->
            val edgeGain = when {
                i < fadeEdge -> i.toDouble() / fadeEdge
                i > numSamples - fadeEdge -> (numSamples - i).toDouble() / fadeEdge
                else -> 1.0
            }
            val limited = tanh(buffer[i] * edgeGain * 1.15)
            (limited * Short.MAX_VALUE * 0.90).toInt().toShort()
        }
    }
}
