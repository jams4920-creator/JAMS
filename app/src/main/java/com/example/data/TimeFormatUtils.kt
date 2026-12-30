package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object TimeFormatUtils {
    private val localeEs = Locale.forLanguageTag("es-ES")

    val WEEKDAY_SHORT_MON_FIRST = listOf("L", "M", "X", "J", "V", "S", "D")
    val WEEKDAY_LABELS_MON_FIRST = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
    val MONTHS_ES = listOf(
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    )
    val MONTHS_SHORT_ES = listOf(
        "ene", "feb", "mar", "abr", "may", "jun",
        "jul", "ago", "sep", "oct", "nov", "dic"
    )

    /**
     * Converts Calendar.DAY_OF_WEEK (Sun=1..Sat=7) into Monday-first index (Mon=0..Sun=6).
     */
    fun calendarDayToMonZero(calendarDayOfWeek: Int): Int {
        return when (calendarDayOfWeek) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun formatTime(hour24: Int, minute: Int, use24h: Boolean): String {
        return if (use24h) {
            String.format(localeEs, "%02d:%02d", hour24, minute)
        } else {
            val h12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            String.format(localeEs, "%d:%02d", h12, minute)
        }
    }

    fun formatAmPm(hour24: Int): String = if (hour24 < 12) "AM" else "PM"

    fun formatFullDateEs(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val weekday = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Lunes"
            Calendar.TUESDAY -> "Martes"
            Calendar.WEDNESDAY -> "Miércoles"
            Calendar.THURSDAY -> "Jueves"
            Calendar.FRIDAY -> "Viernes"
            Calendar.SATURDAY -> "Sábado"
            Calendar.SUNDAY -> "Domingo"
            else -> ""
        }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = MONTHS_ES[cal.get(Calendar.MONTH)].lowercase(localeEs)
        return "$weekday, $day de $month"
    }

    fun formatShortDateEs(year: Int, monthZeroBased: Int, dayOfMonth: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
        val monIdx = calendarDayToMonZero(cal.get(Calendar.DAY_OF_WEEK))
        return "${WEEKDAY_LABELS_MON_FIRST[monIdx]} $dayOfMonth ${MONTHS_SHORT_ES[monthZeroBased]}"
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val month = MONTHS_ES.getOrElse(monthZeroBased) { "" }
        return "$month $year"
    }

    fun formatRepeatSummary(mask: Int): String {
        return when (mask) {
            0 -> "Una vez"
            0b1111111 -> "Todos los días"
            0b0011111 -> "Lun–Vie"
            0b1100000 -> "Fin de semana"
            else -> WEEKDAY_LABELS_MON_FIRST.filterIndexed { index, _ ->
                (mask and (1 shl index)) != 0
            }.joinToString(", ")
        }
    }

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        repeatDaysMask: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val candidate = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (repeatDaysMask == 0) {
            if (candidate.timeInMillis <= now.timeInMillis) {
                candidate.add(Calendar.DAY_OF_YEAR, 1)
            }
            return candidate.timeInMillis
        }

        for (dayOffset in 0..7) {
            val check = (candidate.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val monIdx = calendarDayToMonZero(check.get(Calendar.DAY_OF_WEEK))
            val matchesDay = (repeatDaysMask and (1 shl monIdx)) != 0
            if (matchesDay && check.timeInMillis > now.timeInMillis) {
                return check.timeInMillis
            }
        }
        // Fallback: tomorrow
        candidate.add(Calendar.DAY_OF_YEAR, 1)
        return candidate.timeInMillis
    }

    fun computeEventReminderMillis(event: CalendarEventEntity): Long? {
        if (event.reminderMinutesBefore < 0) return null
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, event.year)
            set(Calendar.MONTH, event.monthZeroBased)
            set(Calendar.DAY_OF_MONTH, event.dayOfMonth)
            set(Calendar.HOUR_OF_DAY, if (event.isAllDay) 9 else event.hour)
            set(Calendar.MINUTE, if (event.isAllDay) 0 else event.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, -event.reminderMinutesBefore)
        }
        return cal.timeInMillis
    }

    fun formatCountdownEs(targetMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val diffMs = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalMinutes = ((diffMs + 59_999L) / 60_000L).toInt()
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60
        return when {
            days > 0 -> "En ${days} d ${hours} h"
            hours > 0 && minutes > 0 -> "En ${hours} h ${minutes} min"
            hours > 0 -> "En ${hours} h"
            minutes > 1 -> "En $minutes min"
            else -> "En menos de 1 min"
        }
    }

    fun formatDurationTimer(millis: Long): String {
        val totalSeconds = (millis + 999L) / 1000L
        val h = totalSeconds / 3600
        val m = (totalSeconds % 3600) / 60
        val s = totalSeconds % 60
        return if (h > 0) {
            String.format(localeEs, "%02d:%02d:%02d", h, m, s)
        } else {
            String.format(localeEs, "%02d:%02d", m, s)
        }
    }

    fun formatStopwatch(millis: Long): String {
        val totalCentis = millis / 10L
        val centis = (totalCentis % 100L).toInt()
        val totalSeconds = (millis / 1000L).toInt()
        val s = totalSeconds % 60
        val m = (totalSeconds / 60) % 60
        val h = totalSeconds / 3600
        return if (h > 0) {
            String.format(localeEs, "%d:%02d:%02d.%02d", h, m, s, centis)
        } else {
            String.format(localeEs, "%02d:%02d.%02d", m, s, centis)
        }
    }

    data class WorldTimeSnapshot(
        val timeText: String,
        val amPm: String,
        val dayDeltaLabel: String,
        val offsetDiffLabel: String,
        val isDaytime: Boolean
    )

    fun worldTimeSnapshot(zoneId: String, nowMillis: Long, use24h: Boolean): WorldTimeSnapshot {
        val localTz = TimeZone.getDefault()
        val targetTz = TimeZone.getTimeZone(zoneId)
        val localCal = Calendar.getInstance(localTz).apply { timeInMillis = nowMillis }
        val targetCal = Calendar.getInstance(targetTz).apply { timeInMillis = nowMillis }

        val targetHour = targetCal.get(Calendar.HOUR_OF_DAY)
        val targetMin = targetCal.get(Calendar.MINUTE)
        val isDay = targetHour in 6..18

        val localDayKey = localCal.get(Calendar.YEAR) * 1000 + localCal.get(Calendar.DAY_OF_YEAR)
        val targetDayKey = targetCal.get(Calendar.YEAR) * 1000 + targetCal.get(Calendar.DAY_OF_YEAR)
        val dayDeltaLabel = when {
            targetDayKey > localDayKey -> "Mañana"
            targetDayKey < localDayKey -> "Ayer"
            else -> "Hoy"
        }

        val diffMinutes = (targetTz.getOffset(nowMillis) - localTz.getOffset(nowMillis)) / 60_000
        val diffHours = diffMinutes / 60
        val remMins = abs(diffMinutes % 60)
        val offsetDiffLabel = when {
            diffMinutes == 0 -> "Misma hora"
            remMins == 0 -> if (diffHours > 0) "+${diffHours} h" else "$diffHours h"
            else -> {
                val sign = if (diffMinutes > 0) "+" else "-"
                "$sign${abs(diffHours)} h ${remMins} m"
            }
        }

        return WorldTimeSnapshot(
            timeText = formatTime(targetHour, targetMin, use24h),
            amPm = if (use24h) "" else formatAmPm(targetHour),
            dayDeltaLabel = dayDeltaLabel,
            offsetDiffLabel = offsetDiffLabel,
            isDaytime = isDay
        )
    }

    /**
     * Generates a 42-cell (6 weeks × 7 days) Monday-first grid for the given month.
     * Null entries represent empty padding cells outside the current month.
     */
    fun buildMonthGrid(year: Int, monthZeroBased: Int): List<Int?> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOffset = calendarDayToMonZero(cal.get(Calendar.DAY_OF_WEEK))
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = mutableListOf<Int?>()
        repeat(firstDayOffset) { cells.add(null) }
        for (d in 1..daysInMonth) { cells.add(d) }
        while (cells.size % 7 != 0) { cells.add(null) }
        return cells
    }
}
