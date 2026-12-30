package com.example.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import com.example.AlbaApplication
import com.example.engine.AlarmAudioEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as? AlbaApplication ?: return
        val alarmId = intent.getIntExtra(AlarmScheduler.EXTRA_ALARM_ID, -1)
        val isEvent = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_EVENT, false)

        when (intent.action) {
            ACTION_DISMISS -> {
                AlarmAudioEngine.stop()
                AlarmVibrator.stop()
                AlarmNotificationHelper.cancelNotification(context, alarmId, isEvent)
                return
            }

            ACTION_SNOOZE -> {
                AlarmAudioEngine.stop()
                AlarmVibrator.stop()
                AlarmNotificationHelper.cancelNotification(context, alarmId, isEvent)
                val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Alarma"
                val soundId = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_ID) ?: "alba_amanecer"
                val soundTitle = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_TITLE) ?: "Amanecer Dorado"
                val isSystem = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, false)
                val vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true)
                val gentleWake = intent.getBooleanExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, true)
                val snoozeMin = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, 10)
                val challenge = intent.getStringExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE) ?: "none"
                app.scheduler.scheduleSnooze(
                    alarmId = alarmId,
                    label = label,
                    soundId = soundId,
                    soundTitle = soundTitle,
                    isSystemSound = isSystem,
                    vibrate = vibrate,
                    gentleWake = gentleWake,
                    snoozeMinutes = snoozeMin,
                    dismissChallenge = challenge
                )
                return
            }

            ACTION_ALARM_TRIGGER -> {
                val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                val wakeLock = pm.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "AlbaReloj::AlarmTriggerWakeLock"
                )
                wakeLock.acquire(30_000L)

                val label = intent.getStringExtra(AlarmScheduler.EXTRA_LABEL) ?: "Alarma"
                val soundId = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_ID) ?: "alba_amanecer"
                val soundTitle = intent.getStringExtra(AlarmScheduler.EXTRA_SOUND_TITLE) ?: "Amanecer Dorado"
                val isSystem = intent.getBooleanExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, false)
                val vibrate = intent.getBooleanExtra(AlarmScheduler.EXTRA_VIBRATE, true)
                val gentleWake = intent.getBooleanExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, true)
                val snoozeMin = intent.getIntExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, 10)
                val challenge = intent.getStringExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE) ?: "none"

                val prefs = app.preferences.state.value
                AlarmAudioEngine.play(
                    context = context.applicationContext,
                    soundId = soundId,
                    isSystemSound = isSystem,
                    volume = prefs.alarmVolume,
                    gentleWake = gentleWake,
                    loop = true
                )
                if (vibrate) {
                    AlarmVibrator.start(context.applicationContext)
                }

                AlarmNotificationHelper.showAlarmNotification(
                    context = context.applicationContext,
                    alarmId = alarmId,
                    label = label,
                    soundId = soundId,
                    soundTitle = soundTitle,
                    isSystemSound = isSystem,
                    vibrate = vibrate,
                    gentleWake = gentleWake,
                    snoozeMinutes = snoozeMin,
                    isEventReminder = isEvent,
                    dismissChallenge = challenge
                )

                // Open full-screen ringing activity if permitted
                try {
                    val ringingIntent = Intent(context, AlarmRingingActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
                        putExtra(AlarmScheduler.EXTRA_LABEL, label)
                        putExtra(AlarmScheduler.EXTRA_SOUND_ID, soundId)
                        putExtra(AlarmScheduler.EXTRA_SOUND_TITLE, soundTitle)
                        putExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, isSystem)
                        putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate)
                        putExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, gentleWake)
                        putExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, snoozeMin)
                        putExtra(AlarmScheduler.EXTRA_IS_EVENT, isEvent)
                        putExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE, challenge)
                    }
                    context.startActivity(ringingIntent)
                } catch (_: Exception) {
                }

                // Reschedule repeating alarms or turn off one-shot alarms
                if (!isEvent && alarmId > 0) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val alarm = app.repository.getAlarmById(alarmId)
                            if (alarm != null) {
                                if (alarm.isRepeating && alarm.isEnabled) {
                                    app.scheduler.scheduleAlarm(alarm)
                                } else if (!alarm.isRepeating) {
                                    app.repository.setAlarmEnabled(alarm, false)
                                }
                            }
                        } finally {
                            pendingResult.finish()
                            if (wakeLock.isHeld) wakeLock.release()
                        }
                    }
                } else {
                    if (wakeLock.isHeld) wakeLock.release()
                }
            }
        }
    }

    companion object {
        const val ACTION_ALARM_TRIGGER = "com.example.action.ALARM_TRIGGER"
        const val ACTION_DISMISS = "com.example.action.ALARM_DISMISS"
        const val ACTION_SNOOZE = "com.example.action.ALARM_SNOOZE"
    }
}
