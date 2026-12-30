package com.example.data

import android.content.Context
import com.example.model.AlarmToneId
import com.example.model.ClockFaceStyle
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPreferences(
    val defaultSoundId: String = AlarmToneId.AMANECER_DORADO.id,
    val defaultSoundTitle: String = AlarmToneId.AMANECER_DORADO.title,
    val defaultIsSystemSound: Boolean = false,
    val alarmVolume: Float = 0.85f,
    val themePreference: ThemePreference = ThemePreference.DARK,
    val use24HourFormat: Boolean = true,
    val preferAnalogClock: Boolean = true,
    val clockFaceStyle: ClockFaceStyle = ClockFaceStyle.SWISS_AMBER
)

class AlbaPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readFromPrefs())
    val state: StateFlow<UserPreferences> = _state.asStateFlow()

    private fun readFromPrefs(): UserPreferences {
        val analog = prefs.getBoolean(KEY_ANALOG, true)
        val defaultFace = if (analog) ClockFaceStyle.SWISS_AMBER else ClockFaceStyle.DIGITAL_MONO
        val face = prefs.getString(KEY_CLOCK_FACE, null)
            ?.let { ClockFaceStyle.fromId(it) }
            ?: defaultFace

        return UserPreferences(
            defaultSoundId = prefs.getString(KEY_DEFAULT_SOUND_ID, AlarmToneId.AMANECER_DORADO.id)
                ?: AlarmToneId.AMANECER_DORADO.id,
            defaultSoundTitle = prefs.getString(KEY_DEFAULT_SOUND_TITLE, AlarmToneId.AMANECER_DORADO.title)
                ?: AlarmToneId.AMANECER_DORADO.title,
            defaultIsSystemSound = prefs.getBoolean(KEY_DEFAULT_SOUND_SYSTEM, false),
            alarmVolume = prefs.getFloat(KEY_VOLUME, 0.85f).coerceIn(0.1f, 1f),
            themePreference = ThemePreference.fromId(
                prefs.getString(KEY_THEME, ThemePreference.DARK.id) ?: ThemePreference.DARK.id
            ),
            use24HourFormat = prefs.getBoolean(KEY_24H, true),
            preferAnalogClock = !face.isDigital,
            clockFaceStyle = face
        )
    }

    fun setDefaultSound(soundId: String, title: String, isSystem: Boolean) {
        prefs.edit()
            .putString(KEY_DEFAULT_SOUND_ID, soundId)
            .putString(KEY_DEFAULT_SOUND_TITLE, title)
            .putBoolean(KEY_DEFAULT_SOUND_SYSTEM, isSystem)
            .apply()
        _state.value = readFromPrefs()
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0.1f, 1f)
        prefs.edit().putFloat(KEY_VOLUME, clamped).apply()
        _state.value = readFromPrefs()
    }

    fun setThemePreference(preference: ThemePreference) {
        prefs.edit().putString(KEY_THEME, preference.id).apply()
        _state.value = readFromPrefs()
    }

    fun setUse24HourFormat(use24h: Boolean) {
        prefs.edit().putBoolean(KEY_24H, use24h).apply()
        _state.value = readFromPrefs()
    }

    fun setPreferAnalogClock(analog: Boolean) {
        val currentFace = _state.value.clockFaceStyle
        val targetFace = when {
            analog && currentFace.isDigital -> ClockFaceStyle.SWISS_AMBER
            !analog && !currentFace.isDigital -> ClockFaceStyle.DIGITAL_MONO
            else -> currentFace
        }
        setClockFaceStyle(targetFace)
    }

    fun setClockFaceStyle(style: ClockFaceStyle) {
        prefs.edit()
            .putString(KEY_CLOCK_FACE, style.id)
            .putBoolean(KEY_ANALOG, !style.isDigital)
            .apply()
        _state.value = readFromPrefs()
    }

    companion object {
        private const val PREFS_NAME = "alba_reloj_prefs"
        private const val KEY_DEFAULT_SOUND_ID = "default_sound_id"
        private const val KEY_DEFAULT_SOUND_TITLE = "default_sound_title"
        private const val KEY_DEFAULT_SOUND_SYSTEM = "default_sound_system"
        private const val KEY_VOLUME = "alarm_volume"
        private const val KEY_THEME = "theme_pref"
        private const val KEY_24H = "use_24h"
        private const val KEY_ANALOG = "prefer_analog"
        private const val KEY_CLOCK_FACE = "clock_face_style"
    }
}
