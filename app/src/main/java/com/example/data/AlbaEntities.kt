package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Alarm entity stored locally via Room.
 * [repeatDaysMask] uses bit positions 0=Monday .. 6=Sunday (matching Spanish calendar week).
 */
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val label: String = "Alarma",
    val isEnabled: Boolean = true,
    val repeatDaysMask: Int = 0,
    val soundId: String = "alba_amanecer",
    val soundTitle: String = "Amanecer Dorado",
    val isSystemSound: Boolean = false,
    val vibrate: Boolean = true,
    val gentleWake: Boolean = true,
    val snoozeMinutes: Int = 10,
    val accentHex: Long = 0xFFF5A623,
    val dismissChallenge: String = "none",
    val createdAt: Long = System.currentTimeMillis()
) {
    fun repeatsOnDayIndex(dayIndexMonZero: Int): Boolean {
        return (repeatDaysMask and (1 shl dayIndexMonZero)) != 0
    }

    val isRepeating: Boolean get() = repeatDaysMask != 0
}

@Entity(tableName = "calendar_events")
data class CalendarEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val notes: String = "",
    val year: Int,
    val monthZeroBased: Int, // 0 = Enero .. 11 = Diciembre
    val dayOfMonth: Int,
    val hour: Int = 9,
    val minute: Int = 0,
    val isAllDay: Boolean = false,
    val categoryId: String = "work",
    val reminderMinutesBefore: Int = 10, // -1 = none
    val soundId: String = "alba_cristal",
    val soundTitle: String = "Campanas de Cristal",
    val isSystemSound: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "world_clocks")
data class WorldClockEntity(
    @PrimaryKey val zoneId: String,
    val city: String,
    val country: String,
    val sortOrder: Int = 0
)
