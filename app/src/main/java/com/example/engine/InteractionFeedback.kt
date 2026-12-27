package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.R
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundPack(@param:StringRes val labelRes: Int) {
    CRYSTAL(R.string.sound_pack_crystal),
    ORGANIC(R.string.sound_pack_organic),
    CYBER(R.string.sound_pack_cyber),
    SILENT(R.string.sound_pack_silent);

    companion object {
        fun fromName(name: String?): SoundPack = entries.firstOrNull { it.name == name } ?: CRYSTAL
    }
}

enum class InteractionEvent {
    TAP,
    SELECT,
    TOGGLE_ON,
    TOGGLE_OFF,
    FAVORITE,
    APPLY,
    DELETE,
    SHIMMER
}

data class AppSettings(
    val soundEnabled: Boolean = true,
    val soundPack: SoundPack = SoundPack.CRYSTAL,
    val soundVolume: Float = 0.65f,
    val hapticsEnabled: Boolean = true,
    val animationsEnabled: Boolean = true,
    val liveFpsCap: Int = 60,
    val parallaxSensitivity: Float = 1.0f,
    val followSystemDark: Boolean = false,
    val clock24Hour: Boolean = true,
    val highContrastBorders: Boolean = false
)

/**
 * Low-latency procedural interaction sound & haptic engine backed by Android [AudioTrack].
 * Generates subtle UI chimes, woody clicks, and sci-fi blips with zero external audio files.
 */
class InteractionFeedbackController {

    private val executor = Executors.newSingleThreadExecutor()
    private val sampleRate = 44100

    @Volatile
    var settings: AppSettings = AppSettings()

    @Volatile
    private var lastShimmerTimeMs = 0L

    fun play(event: InteractionEvent, view: View? = null, overridePack: SoundPack? = null) {
        val current = settings
        if (current.hapticsEnabled && view != null) {
            val constant = when (event) {
                InteractionEvent.APPLY, InteractionEvent.FAVORITE -> HapticFeedbackConstants.CONTEXT_CLICK
                InteractionEvent.DELETE -> HapticFeedbackConstants.LONG_PRESS
                else -> HapticFeedbackConstants.KEYBOARD_TAP
            }
            view.performHapticFeedback(constant)
        }

        val pack = overridePack ?: current.soundPack
        if ((!current.soundEnabled && overridePack == null) || pack == SoundPack.SILENT || current.soundVolume <= 0.01f) {
            return
        }

        if (event == InteractionEvent.SHIMMER) {
            val now = System.currentTimeMillis()
            if (now - lastShimmerTimeMs < 160L) return
            lastShimmerTimeMs = now
        }

        val volume = current.soundVolume.coerceIn(0f, 1f)
        executor.execute {
            runCatching {
                val pcm = synthesize(event, pack, volume)
                playPcm(pcm)
            }
        }
    }

    private fun synthesize(event: InteractionEvent, pack: SoundPack, volume: Float): ShortArray {
        val durationMs = when (event) {
            InteractionEvent.APPLY -> 240
            InteractionEvent.FAVORITE -> 160
            InteractionEvent.SHIMMER -> 140
            InteractionEvent.DELETE -> 120
            else -> 75
        }
        val numSamples = (sampleRate * durationMs / 1000)
        val out = ShortArray(numSamples)
        val masterGain = volume * 0.28f

        val (freq1, freq2, decay) = when (pack) {
            SoundPack.CRYSTAL -> when (event) {
                InteractionEvent.TAP -> Triple(880.0, 1760.0, 26.0)
                InteractionEvent.SELECT -> Triple(1046.5, 1567.98, 22.0)
                InteractionEvent.TOGGLE_ON -> Triple(784.0, 1174.66, 20.0)
                InteractionEvent.TOGGLE_OFF -> Triple(659.25, 493.88, 22.0)
                InteractionEvent.FAVORITE -> Triple(880.0, 1318.5, 12.0)
                InteractionEvent.APPLY -> Triple(523.25, 1046.5, 7.5)
                InteractionEvent.DELETE -> Triple(440.0, 293.66, 15.0)
                InteractionEvent.SHIMMER -> Triple(1318.5, 1975.5, 14.0)
            }
            SoundPack.ORGANIC -> when (event) {
                InteractionEvent.TAP -> Triple(340.0, 510.0, 38.0)
                InteractionEvent.SELECT -> Triple(420.0, 630.0, 30.0)
                InteractionEvent.TOGGLE_ON -> Triple(380.0, 560.0, 26.0)
                InteractionEvent.TOGGLE_OFF -> Triple(320.0, 220.0, 28.0)
                InteractionEvent.FAVORITE -> Triple(460.0, 690.0, 16.0)
                InteractionEvent.APPLY -> Triple(330.0, 495.0, 10.0)
                InteractionEvent.DELETE -> Triple(240.0, 150.0, 19.0)
                InteractionEvent.SHIMMER -> Triple(520.0, 780.0, 18.0)
            }
            SoundPack.CYBER -> when (event) {
                InteractionEvent.TAP -> Triple(620.0, 1240.0, 32.0)
                InteractionEvent.SELECT -> Triple(740.0, 1480.0, 25.0)
                InteractionEvent.TOGGLE_ON -> Triple(500.0, 1000.0, 20.0)
                InteractionEvent.TOGGLE_OFF -> Triple(680.0, 340.0, 22.0)
                InteractionEvent.FAVORITE -> Triple(800.0, 1600.0, 14.0)
                InteractionEvent.APPLY -> Triple(440.0, 1320.0, 8.5)
                InteractionEvent.DELETE -> Triple(300.0, 140.0, 16.0)
                InteractionEvent.SHIMMER -> Triple(980.0, 1960.0, 16.0)
            }
            SoundPack.SILENT -> Triple(0.0, 0.0, 1.0)
        }

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / numSamples
            // Smooth attack to avoid clicks/pops
            val attack = (i / (sampleRate * 0.004)).coerceAtMost(1.0)
            val env = attack * exp(-decay * t)

            val sample = when {
                event == InteractionEvent.APPLY -> {
                    val f = if (progress < 0.35) freq1 else if (progress < 0.68) freq1 * 1.25 else freq2
                    val wave = sin(2.0 * PI * f * t) + 0.32 * sin(2.0 * PI * (f * 2.0) * t)
                    wave * env * masterGain
                }
                event == InteractionEvent.FAVORITE -> {
                    val f = if (progress < 0.45) freq1 else freq2
                    val wave = sin(2.0 * PI * f * t) + 0.25 * sin(2.0 * PI * (f * 1.5) * t)
                    wave * env * masterGain
                }
                event == InteractionEvent.TOGGLE_OFF || event == InteractionEvent.DELETE -> {
                    val f = freq1 + (freq2 - freq1) * progress
                    val wave = sin(2.0 * PI * f * t)
                    wave * env * masterGain
                }
                pack == SoundPack.CYBER -> {
                    val f = freq1 + (freq2 - freq1) * progress * 0.65
                    val wave = sin(2.0 * PI * f * t) + 0.2 * sin(6.0 * PI * f * t)
                    wave * env * masterGain
                }
                else -> {
                    val wave = sin(2.0 * PI * freq1 * t) + 0.28 * sin(2.0 * PI * freq2 * t)
                    wave * env * masterGain
                }
            }
            out[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun playPcm(pcm: ShortArray) {
        val byteSize = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(byteSize, minBuf.coerceAtLeast(2048))

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val sleepMs = (pcm.size * 1000L / sampleRate) + 45L
        try {
            Thread.sleep(sleepMs)
        } catch (_: InterruptedException) {
            // ignore
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }

    fun release() {
        executor.shutdownNow()
    }
}

class AppSettingsPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings = AppSettings(
        soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
        soundPack = SoundPack.fromName(prefs.getString(KEY_SOUND_PACK, SoundPack.CRYSTAL.name)),
        soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.65f).coerceIn(0f, 1f),
        hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
        animationsEnabled = prefs.getBoolean(KEY_ANIMATIONS, true),
        liveFpsCap = if (prefs.getInt(KEY_FPS_CAP, 60) == 30) 30 else 60,
        parallaxSensitivity = prefs.getFloat(KEY_PARALLAX_SENS, 1.0f).coerceIn(0.3f, 2.0f),
        followSystemDark = prefs.getBoolean(KEY_FOLLOW_SYSTEM_DARK, false),
        clock24Hour = prefs.getBoolean(KEY_CLOCK_24H, true),
        highContrastBorders = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
    )

    fun save(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putString(KEY_SOUND_PACK, settings.soundPack.name)
            .putFloat(KEY_SOUND_VOLUME, settings.soundVolume)
            .putBoolean(KEY_HAPTICS, settings.hapticsEnabled)
            .putBoolean(KEY_ANIMATIONS, settings.animationsEnabled)
            .putInt(KEY_FPS_CAP, settings.liveFpsCap)
            .putFloat(KEY_PARALLAX_SENS, settings.parallaxSensitivity)
            .putBoolean(KEY_FOLLOW_SYSTEM_DARK, settings.followSystemDark)
            .putBoolean(KEY_CLOCK_24H, settings.clock24Hour)
            .putBoolean(KEY_HIGH_CONTRAST, settings.highContrastBorders)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "aether_advanced_settings"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_SOUND_PACK = "sound_pack"
        private const val KEY_SOUND_VOLUME = "sound_volume"
        private const val KEY_HAPTICS = "haptics_enabled"
        private const val KEY_ANIMATIONS = "animations_enabled"
        private const val KEY_FPS_CAP = "live_fps_cap"
        private const val KEY_PARALLAX_SENS = "parallax_sensitivity"
        private const val KEY_FOLLOW_SYSTEM_DARK = "follow_system_dark"
        private const val KEY_CLOCK_24H = "clock_24h"
        private const val KEY_HIGH_CONTRAST = "high_contrast_borders"
    }
}

val LocalInteractionFeedback = staticCompositionLocalOf<InteractionFeedbackController?> { null }
val LocalAppSettings = staticCompositionLocalOf { AppSettings() }
