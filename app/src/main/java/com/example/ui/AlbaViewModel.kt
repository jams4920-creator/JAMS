package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AlbaApplication
import com.example.alarm.AlarmRingingActivity
import com.example.alarm.AlarmScheduler
import com.example.data.AlarmEntity
import com.example.data.CalendarEventEntity
import com.example.data.TimeFormatUtils
import com.example.data.UserPreferences
import com.example.data.WorldClockEntity
import com.example.engine.AlarmAudioEngine
import com.example.engine.AmbientSoundEngine
import com.example.model.AlarmToneId
import com.example.model.AmbientSoundId
import com.example.model.ClockFaceStyle
import com.example.model.SystemRingtoneItem
import com.example.model.ThemePreference
import com.example.model.WorldCityPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class NextAlarmSummary(
    val alarm: AlarmEntity,
    val triggerAtMillis: Long
)

enum class TimerMode { SIMPLE, POMODORO }

data class TimerState(
    val presetSeconds: Int = 300,
    val remainingMillis: Long = 300_000L,
    val isRunning: Boolean = false,
    val isFinished: Boolean = false,
    val mode: TimerMode = TimerMode.SIMPLE,
    val focusSeconds: Int = 25 * 60,
    val breakSeconds: Int = 5 * 60,
    val isBreakPhase: Boolean = false,
    val completedCycles: Int = 0
)

data class StopwatchLap(
    val index: Int,
    val splitMillis: Long,
    val totalMillis: Long
)

data class StopwatchState(
    val elapsedMillis: Long = 0L,
    val isRunning: Boolean = false,
    val laps: List<StopwatchLap> = emptyList()
)

class AlbaViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as AlbaApplication
    private val repository = app.repository
    private val scheduler = app.scheduler

    val alarms: StateFlow<List<AlarmEntity>> = repository.alarms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val events: StateFlow<List<CalendarEventEntity>> = repository.events
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val worldClocks: StateFlow<List<WorldClockEntity>> = repository.worldClocks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val preferences: StateFlow<UserPreferences> = repository.userPreferences

    val playingSoundId: StateFlow<String?> = AlarmAudioEngine.playingSoundId
    val waveformLevels: StateFlow<List<Float>> = AlarmAudioEngine.waveformLevels

    // Ambient sleep soundscape flows
    val activeAmbientSound: StateFlow<AmbientSoundId?> = AmbientSoundEngine.activeSoundId
    val ambientTimerMinutes: StateFlow<Int> = AmbientSoundEngine.sleepTimerMinutes
    val ambientRemainingMillis: StateFlow<Long?> = AmbientSoundEngine.remainingMillis
    val ambientVolume: StateFlow<Float> = AmbientSoundEngine.volume

    private val _systemRingtones = MutableStateFlow<List<SystemRingtoneItem>>(emptyList())
    val systemRingtones: StateFlow<List<SystemRingtoneItem>> = _systemRingtones.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _exactAlarmAllowed = MutableStateFlow(scheduler.canScheduleExactAlarms())
    val exactAlarmAllowed: StateFlow<Boolean> = _exactAlarmAllowed.asStateFlow()

    // Calendar navigation state
    private val initialCal = Calendar.getInstance()
    private val _calYear = MutableStateFlow(initialCal.get(Calendar.YEAR))
    val calYear: StateFlow<Int> = _calYear.asStateFlow()

    private val _calMonth = MutableStateFlow(initialCal.get(Calendar.MONTH))
    val calMonth: StateFlow<Int> = _calMonth.asStateFlow()

    private val _selectedDay = MutableStateFlow(initialCal.get(Calendar.DAY_OF_MONTH))
    val selectedDay: StateFlow<Int> = _selectedDay.asStateFlow()

    // Timer & Stopwatch states
    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()
    private var timerJob: Job? = null

    private val _stopwatchState = MutableStateFlow(StopwatchState())
    val stopwatchState: StateFlow<StopwatchState> = _stopwatchState.asStateFlow()
    private var stopwatchJob: Job? = null
    private var stopwatchLastLapTotal = 0L

    val nextAlarm: StateFlow<NextAlarmSummary?> = combine(alarms, nowMillis) { list, now ->
        list.filter { it.isEnabled }
            .map { alarm ->
                NextAlarmSummary(
                    alarm = alarm,
                    triggerAtMillis = TimeFormatUtils.computeNextTriggerMillis(
                        hour = alarm.hour,
                        minute = alarm.minute,
                        repeatDaysMask = alarm.repeatDaysMask,
                        nowMillis = now
                    )
                )
            }
            .minByOrNull { it.triggerAtMillis }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        startClockTicker()
        loadSystemRingtones()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                val wait = 1000L - (now % 1000L)
                delay(wait.coerceIn(250L, 1000L))
            }
        }
    }

    fun refreshExactAlarmPermission() {
        _exactAlarmAllowed.value = scheduler.canScheduleExactAlarms()
    }

    fun loadSystemRingtones() {
        viewModelScope.launch(Dispatchers.IO) {
            _systemRingtones.value = AlarmAudioEngine.querySystemAlarmRingtones(app)
        }
    }

    // --- Alarms ---
    fun saveAlarm(alarm: AlarmEntity, onSaved: (() -> Unit)? = null) {
        viewModelScope.launch {
            repository.saveAlarm(alarm)
            onSaved?.invoke()
        }
    }

    fun toggleAlarm(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.setAlarmEnabled(alarm, enabled)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.deleteAlarm(alarm)
        }
    }

    fun createQuickPresetAlarm(hour: Int, minute: Int, label: String, repeatMask: Int) {
        val prefs = preferences.value
        val alarm = AlarmEntity(
            hour = hour,
            minute = minute,
            label = label,
            isEnabled = true,
            repeatDaysMask = repeatMask,
            soundId = prefs.defaultSoundId,
            soundTitle = prefs.defaultSoundTitle,
            isSystemSound = prefs.defaultIsSystemSound,
            vibrate = true,
            gentleWake = true,
            snoozeMinutes = 10
        )
        saveAlarm(alarm)
    }

    fun duplicateAlarm(alarm: AlarmEntity) {
        saveAlarm(
            alarm.copy(
                id = 0,
                isEnabled = true,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    fun launchTestAlarm(
        label: String,
        soundId: String,
        soundTitle: String,
        isSystemSound: Boolean,
        vibrate: Boolean,
        gentleWake: Boolean,
        snoozeMinutes: Int,
        dismissChallenge: String = "none"
    ) {
        AlarmAudioEngine.stop()
        AmbientSoundEngine.stop()
        val intent = Intent(app, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, -999)
            putExtra(AlarmScheduler.EXTRA_LABEL, label.ifBlank { "Prueba de alarma" })
            putExtra(AlarmScheduler.EXTRA_SOUND_ID, soundId)
            putExtra(AlarmScheduler.EXTRA_SOUND_TITLE, soundTitle)
            putExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, isSystemSound)
            putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate)
            putExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, gentleWake)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(AlarmScheduler.EXTRA_IS_EVENT, false)
            putExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE, dismissChallenge)
            putExtra(AlarmRingingActivity.EXTRA_START_AUDIO_IMMEDIATELY, true)
        }
        app.startActivity(intent)
    }

    // --- Calendar ---
    fun selectMonthDelta(delta: Int) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, _calYear.value)
            set(Calendar.MONTH, _calMonth.value)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        _calYear.value = cal.get(Calendar.YEAR)
        _calMonth.value = cal.get(Calendar.MONTH)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        _selectedDay.value = _selectedDay.value.coerceAtMost(maxDay)
    }

    fun jumpToToday() {
        val today = Calendar.getInstance()
        _calYear.value = today.get(Calendar.YEAR)
        _calMonth.value = today.get(Calendar.MONTH)
        _selectedDay.value = today.get(Calendar.DAY_OF_MONTH)
    }

    fun jumpToDate(year: Int, monthZeroBased: Int, dayOfMonth: Int) {
        _calYear.value = year
        _calMonth.value = monthZeroBased
        _selectedDay.value = dayOfMonth
    }

    fun selectDay(day: Int) {
        _selectedDay.value = day
    }

    fun saveEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repository.saveEvent(event)
        }
    }

    fun deleteEvent(event: CalendarEventEntity) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }

    // --- World clocks ---
    fun addWorldClock(preset: WorldCityPreset) {
        viewModelScope.launch {
            repository.addWorldClock(
                WorldClockEntity(
                    zoneId = preset.zoneId,
                    city = preset.city,
                    country = preset.country,
                    sortOrder = worldClocks.value.size
                )
            )
        }
    }

    fun removeWorldClock(zoneId: String) {
        viewModelScope.launch {
            repository.removeWorldClock(zoneId)
        }
    }

    // --- Sounds & preferences ---
    fun togglePreviewSound(soundId: String, isSystemSound: Boolean) {
        AlarmAudioEngine.togglePreview(
            context = app,
            soundId = soundId,
            isSystemSound = isSystemSound,
            volume = preferences.value.alarmVolume
        )
    }

    fun stopPreview() {
        AlarmAudioEngine.stop()
    }

    fun setDefaultSound(soundId: String, title: String, isSystemSound: Boolean) {
        repository.setDefaultSound(soundId, title, isSystemSound)
    }

    fun setVolume(volume: Float) {
        repository.setVolume(volume)
    }

    fun setThemePreference(preference: ThemePreference) {
        repository.setThemePreference(preference)
    }

    fun setUse24HourFormat(use24h: Boolean) {
        repository.setUse24HourFormat(use24h)
    }

    fun setPreferAnalogClock(analog: Boolean) {
        repository.setPreferAnalogClock(analog)
    }

    fun setClockFaceStyle(style: ClockFaceStyle) {
        repository.setClockFaceStyle(style)
    }

    // --- Ambient sleep soundscapes ---
    fun toggleAmbientSound(sound: AmbientSoundId) {
        AlarmAudioEngine.stop()
        AmbientSoundEngine.toggle(sound)
    }

    fun stopAmbientSound() {
        AmbientSoundEngine.stop()
    }

    fun setAmbientSleepTimerMinutes(minutes: Int) {
        AmbientSoundEngine.setSleepTimerMinutes(minutes)
    }

    fun setAmbientVolume(volume: Float) {
        AmbientSoundEngine.setVolume(volume)
    }

    // --- Timer & Pomodoro ---
    fun setTimerPresetSeconds(seconds: Int) {
        timerJob?.cancel()
        val clamped = seconds.coerceIn(10, 12 * 3600)
        _timerState.value = TimerState(
            presetSeconds = clamped,
            remainingMillis = clamped * 1000L,
            isRunning = false,
            isFinished = false,
            mode = TimerMode.SIMPLE
        )
    }

    fun adjustTimerSeconds(deltaSeconds: Int) {
        val current = _timerState.value
        if (current.isRunning) return
        val newSecs = (current.presetSeconds + deltaSeconds).coerceIn(15, 12 * 3600)
        _timerState.value = current.copy(
            presetSeconds = newSecs,
            remainingMillis = newSecs * 1000L,
            isFinished = false
        )
    }

    fun setPomodoroConfig(focusMinutes: Int, breakMinutes: Int) {
        timerJob?.cancel()
        val fSecs = focusMinutes * 60
        val bSecs = breakMinutes * 60
        _timerState.value = TimerState(
            presetSeconds = fSecs,
            remainingMillis = fSecs * 1000L,
            isRunning = false,
            isFinished = false,
            mode = TimerMode.POMODORO,
            focusSeconds = fSecs,
            breakSeconds = bSecs,
            isBreakPhase = false,
            completedCycles = 0
        )
    }

    fun switchTimerMode(mode: TimerMode) {
        if (mode == TimerMode.POMODORO) {
            setPomodoroConfig(25, 5)
        } else {
            setTimerPresetSeconds(300)
        }
    }

    fun startOrPauseTimer() {
        val current = _timerState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _timerState.value = current.copy(isRunning = false)
            return
        }
        val startRemaining = if (current.remainingMillis <= 0L || current.isFinished) {
            current.presetSeconds * 1000L
        } else {
            current.remainingMillis
        }
        AlarmAudioEngine.stop()
        val endTime = System.currentTimeMillis() + startRemaining
        _timerState.value = current.copy(
            remainingMillis = startRemaining,
            isRunning = true,
            isFinished = false
        )
        timerJob = viewModelScope.launch {
            while (isActive) {
                val rem = endTime - System.currentTimeMillis()
                if (rem <= 0L) {
                    val stateNow = _timerState.value
                    _timerState.value = stateNow.copy(
                        remainingMillis = 0L,
                        isRunning = false,
                        isFinished = true
                    )
                    val prefs = preferences.value
                    AlarmAudioEngine.play(
                        context = app,
                        soundId = prefs.defaultSoundId,
                        isSystemSound = prefs.defaultIsSystemSound,
                        volume = prefs.alarmVolume,
                        gentleWake = false,
                        loop = true
                    )
                    break
                } else {
                    _timerState.value = _timerState.value.copy(remainingMillis = rem)
                    delay(100L)
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        AlarmAudioEngine.stop()
        val current = _timerState.value
        _timerState.value = current.copy(
            remainingMillis = current.presetSeconds * 1000L,
            isRunning = false,
            isFinished = false
        )
    }

    fun dismissFinishedTimer() {
        AlarmAudioEngine.stop()
        val current = _timerState.value
        if (current.mode == TimerMode.POMODORO) {
            val nextIsBreak = !current.isBreakPhase
            val nextDuration = if (nextIsBreak) current.breakSeconds else current.focusSeconds
            val cycles = if (nextIsBreak) current.completedCycles + 1 else current.completedCycles
            timerJob?.cancel()
            _timerState.value = current.copy(
                presetSeconds = nextDuration,
                remainingMillis = nextDuration * 1000L,
                isRunning = false,
                isFinished = false,
                isBreakPhase = nextIsBreak,
                completedCycles = cycles
            )
        } else {
            resetTimer()
        }
    }

    // --- Stopwatch ---
    fun startOrPauseStopwatch() {
        val current = _stopwatchState.value
        if (current.isRunning) {
            stopwatchJob?.cancel()
            _stopwatchState.value = current.copy(isRunning = false)
            return
        }
        val baseStart = System.currentTimeMillis() - current.elapsedMillis
        _stopwatchState.value = current.copy(isRunning = true)
        stopwatchJob = viewModelScope.launch {
            while (isActive) {
                _stopwatchState.value = _stopwatchState.value.copy(
                    elapsedMillis = System.currentTimeMillis() - baseStart
                )
                delay(33L)
            }
        }
    }

    fun lapStopwatch() {
        val current = _stopwatchState.value
        if (!current.isRunning && current.elapsedMillis == 0L) return
        val split = (current.elapsedMillis - stopwatchLastLapTotal).coerceAtLeast(0L)
        stopwatchLastLapTotal = current.elapsedMillis
        val newLap = StopwatchLap(
            index = current.laps.size + 1,
            splitMillis = split,
            totalMillis = current.elapsedMillis
        )
        _stopwatchState.value = current.copy(laps = listOf(newLap) + current.laps)
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchLastLapTotal = 0L
        _stopwatchState.value = StopwatchState()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        stopwatchJob?.cancel()
    }

    companion object {
        val defaultBuiltInTones: List<AlarmToneId> = AlarmToneId.entries
    }
}
