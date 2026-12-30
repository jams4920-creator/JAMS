package com.example.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.AlarmEntity
import com.example.data.CalendarEventEntity
import com.example.data.TimeFormatUtils

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    fun scheduleAlarm(alarm: AlarmEntity) {
        val triggerAtMillis = TimeFormatUtils.computeNextTriggerMillis(
            hour = alarm.hour,
            minute = alarm.minute,
            repeatDaysMask = alarm.repeatDaysMask
        )
        val pendingIntent = buildAlarmPendingIntent(
            requestCode = alarmRequestCode(alarm.id),
            alarmId = alarm.id,
            label = alarm.label,
            soundId = alarm.soundId,
            soundTitle = alarm.soundTitle,
            isSystemSound = alarm.isSystemSound,
            vibrate = alarm.vibrate,
            gentleWake = alarm.gentleWake,
            snoozeMinutes = alarm.snoozeMinutes,
            isEventReminder = false,
            dismissChallenge = alarm.dismissChallenge
        )
        scheduleInternal(triggerAtMillis, pendingIntent)
    }

    fun scheduleSnooze(
        alarmId: Int,
        label: String,
        soundId: String,
        soundTitle: String,
        isSystemSound: Boolean,
        vibrate: Boolean,
        gentleWake: Boolean,
        snoozeMinutes: Int,
        dismissChallenge: String = "none"
    ) {
        val triggerAtMillis = System.currentTimeMillis() + snoozeMinutes.coerceAtLeast(1) * 60_000L
        val pendingIntent = buildAlarmPendingIntent(
            requestCode = alarmRequestCode(alarmId),
            alarmId = alarmId,
            label = label,
            soundId = soundId,
            soundTitle = soundTitle,
            isSystemSound = isSystemSound,
            vibrate = vibrate,
            gentleWake = gentleWake,
            snoozeMinutes = snoozeMinutes,
            isEventReminder = false,
            dismissChallenge = dismissChallenge
        )
        scheduleInternal(triggerAtMillis, pendingIntent)
    }

    fun cancelAlarm(alarmId: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmRequestCode(alarmId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    fun scheduleEventReminder(event: CalendarEventEntity) {
        val triggerAtMillis = TimeFormatUtils.computeEventReminderMillis(event) ?: return
        if (triggerAtMillis <= System.currentTimeMillis()) return

        val pendingIntent = buildAlarmPendingIntent(
            requestCode = eventRequestCode(event.id),
            alarmId = event.id,
            label = event.title,
            soundId = event.soundId,
            soundTitle = event.soundTitle,
            isSystemSound = event.isSystemSound,
            vibrate = true,
            gentleWake = true,
            snoozeMinutes = 5,
            isEventReminder = true,
            dismissChallenge = "none"
        )
        scheduleInternal(triggerAtMillis, pendingIntent)
    }

    fun cancelEventReminder(eventId: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventRequestCode(eventId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun scheduleInternal(triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            if (canScheduleExactAlarms()) {
                val showIntent = Intent(context, com.example.MainActivity::class.java)
                val showPending = PendingIntent.getActivity(
                    context,
                    0,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showPending)
                alarmManager.setAlarmClock(info, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildAlarmPendingIntent(
        requestCode: Int,
        alarmId: Int,
        label: String,
        soundId: String,
        soundTitle: String,
        isSystemSound: Boolean,
        vibrate: Boolean,
        gentleWake: Boolean,
        snoozeMinutes: Int,
        isEventReminder: Boolean,
        dismissChallenge: String = "none"
    ): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_LABEL, label)
            putExtra(EXTRA_SOUND_ID, soundId)
            putExtra(EXTRA_SOUND_TITLE, soundTitle)
            putExtra(EXTRA_IS_SYSTEM_SOUND, isSystemSound)
            putExtra(EXTRA_VIBRATE, vibrate)
            putExtra(EXTRA_GENTLE_WAKE, gentleWake)
            putExtra(EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(EXTRA_IS_EVENT, isEventReminder)
            putExtra(EXTRA_DISMISS_CHALLENGE, dismissChallenge)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun alarmRequestCode(id: Int): Int = 10_000 + id
    private fun eventRequestCode(id: Int): Int = 50_000 + id

    companion object {
        const val EXTRA_ALARM_ID = "extra_alarm_id"
        const val EXTRA_LABEL = "extra_label"
        const val EXTRA_SOUND_ID = "extra_sound_id"
        const val EXTRA_SOUND_TITLE = "extra_sound_title"
        const val EXTRA_IS_SYSTEM_SOUND = "extra_is_system_sound"
        const val EXTRA_VIBRATE = "extra_vibrate"
        const val EXTRA_GENTLE_WAKE = "extra_gentle_wake"
        const val EXTRA_SNOOZE_MIN = "extra_snooze_min"
        const val EXTRA_IS_EVENT = "extra_is_event"
        const val EXTRA_DISMISS_CHALLENGE = "extra_dismiss_challenge"
    }
}
