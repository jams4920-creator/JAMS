package com.example.data

import com.example.alarm.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class AlbaRepository(
    private val alarmDao: AlarmDao,
    private val eventDao: CalendarEventDao,
    private val worldClockDao: WorldClockDao,
    private val preferences: AlbaPreferences,
    private val scheduler: AlarmScheduler
) {
    val alarms: Flow<List<AlarmEntity>> = alarmDao.observeAll()
    val events: Flow<List<CalendarEventEntity>> = eventDao.observeAll()
    val worldClocks: Flow<List<WorldClockEntity>> = worldClockDao.observeAll()
    val userPreferences: StateFlow<UserPreferences> = preferences.state

    suspend fun ensureSeedWorldClocks() {
        if (worldClockDao.count() == 0) {
            worldClockDao.insertAll(
                listOf(
                    WorldClockEntity("Europe/Madrid", "Madrid", "España", 0),
                    WorldClockEntity("America/Mexico_City", "Ciudad de México", "México", 1),
                    WorldClockEntity("Asia/Tokyo", "Tokio", "Japón", 2)
                )
            )
        }
    }

    suspend fun saveAlarm(alarm: AlarmEntity): AlarmEntity {
        val id = if (alarm.id == 0) {
            alarmDao.insert(alarm).toInt()
        } else {
            alarmDao.update(alarm)
            alarm.id
        }
        val persisted = alarm.copy(id = id)
        if (persisted.isEnabled) {
            scheduler.scheduleAlarm(persisted)
        } else {
            scheduler.cancelAlarm(persisted.id)
        }
        return persisted
    }

    suspend fun setAlarmEnabled(alarm: AlarmEntity, enabled: Boolean) {
        val updated = alarm.copy(isEnabled = enabled)
        alarmDao.update(updated)
        if (enabled) {
            scheduler.scheduleAlarm(updated)
        } else {
            scheduler.cancelAlarm(updated.id)
        }
    }

    suspend fun deleteAlarm(alarm: AlarmEntity) {
        scheduler.cancelAlarm(alarm.id)
        alarmDao.delete(alarm)
    }

    suspend fun saveEvent(event: CalendarEventEntity): CalendarEventEntity {
        val id = if (event.id == 0) {
            eventDao.insert(event).toInt()
        } else {
            eventDao.update(event)
            event.id
        }
        val persisted = event.copy(id = id)
        if (persisted.reminderMinutesBefore >= 0) {
            scheduler.scheduleEventReminder(persisted)
        } else {
            scheduler.cancelEventReminder(persisted.id)
        }
        return persisted
    }

    suspend fun deleteEvent(event: CalendarEventEntity) {
        scheduler.cancelEventReminder(event.id)
        eventDao.delete(event)
    }

    suspend fun addWorldClock(clock: WorldClockEntity) {
        worldClockDao.insert(clock)
    }

    suspend fun removeWorldClock(zoneId: String) {
        worldClockDao.deleteByZoneId(zoneId)
    }

    suspend fun rescheduleAll() {
        val activeAlarms = alarmDao.getAllEnabled()
        activeAlarms.forEach { scheduler.scheduleAlarm(it) }
        val reminders = eventDao.getAllWithReminders()
        reminders.forEach { scheduler.scheduleEventReminder(it) }
    }

    suspend fun getAlarmById(id: Int): AlarmEntity? = alarmDao.getById(id)
    suspend fun getEventById(id: Int): CalendarEventEntity? = eventDao.getById(id)

    fun setDefaultSound(soundId: String, title: String, isSystem: Boolean) =
        preferences.setDefaultSound(soundId, title, isSystem)

    fun setVolume(volume: Float) = preferences.setVolume(volume)
    fun setThemePreference(theme: com.example.model.ThemePreference) = preferences.setThemePreference(theme)
    fun setUse24HourFormat(use24h: Boolean) = preferences.setUse24HourFormat(use24h)
    fun setPreferAnalogClock(analog: Boolean) = preferences.setPreferAnalogClock(analog)
    fun setClockFaceStyle(style: com.example.model.ClockFaceStyle) = preferences.setClockFaceStyle(style)
}
