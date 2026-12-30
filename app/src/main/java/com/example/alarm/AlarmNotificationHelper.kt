package com.example.alarm

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R

object AlarmNotificationHelper {
    const val CHANNEL_ALARMS = "alba_alarms_channel"
    const val CHANNEL_EVENTS = "alba_events_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val alarmChannel = NotificationChannel(
                CHANNEL_ALARMS,
                "Alarmas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alertas puntuales y pantalla completa de alarma"
                setSound(null, null) // Audio is managed directly by AlarmAudioEngine on USAGE_ALARM
                enableVibration(false) // Vibration is controlled per-alarm
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }

            val eventChannel = NotificationChannel(
                CHANNEL_EVENTS,
                "Recordatorios de calendario",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Avisos programados para eventos del calendario"
                setSound(null, null)
                enableVibration(false)
            }

            manager.createNotificationChannel(alarmChannel)
            manager.createNotificationChannel(eventChannel)
        }
    }

    fun showAlarmNotification(
        context: Context,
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
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannels(context)

        val fullScreenIntent = Intent(context, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_SOUND_ID, soundId)
            putExtra(AlarmScheduler.EXTRA_SOUND_TITLE, soundTitle)
            putExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, isSystemSound)
            putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate)
            putExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, gentleWake)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(AlarmScheduler.EXTRA_IS_EVENT, isEventReminder)
            putExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE, dismissChallenge)
        }
        val fullScreenPending = PendingIntent.getActivity(
            context,
            alarmId + if (isEventReminder) 60_000 else 20_000,
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_DISMISS
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_IS_EVENT, isEventReminder)
        }
        val dismissPending = PendingIntent.getBroadcast(
            context,
            alarmId + 30_000,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_SNOOZE
            putExtra(AlarmScheduler.EXTRA_ALARM_ID, alarmId)
            putExtra(AlarmScheduler.EXTRA_LABEL, label)
            putExtra(AlarmScheduler.EXTRA_SOUND_ID, soundId)
            putExtra(AlarmScheduler.EXTRA_SOUND_TITLE, soundTitle)
            putExtra(AlarmScheduler.EXTRA_IS_SYSTEM_SOUND, isSystemSound)
            putExtra(AlarmScheduler.EXTRA_VIBRATE, vibrate)
            putExtra(AlarmScheduler.EXTRA_GENTLE_WAKE, gentleWake)
            putExtra(AlarmScheduler.EXTRA_SNOOZE_MIN, snoozeMinutes)
            putExtra(AlarmScheduler.EXTRA_DISMISS_CHALLENGE, dismissChallenge)
        }
        val snoozePending = PendingIntent.getBroadcast(
            context,
            alarmId + 40_000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            context,
            if (isEventReminder) CHANNEL_EVENTS else CHANNEL_ALARMS
        )
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (isEventReminder) "Recordatorio: $label" else label.ifBlank { "Alarma" })
            .setContentText(if (isEventReminder) "Evento de calendario · $soundTitle" else "Sonando ahora · $soundTitle")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPending, true)
            .setContentIntent(fullScreenPending)
            .addAction(0, "Posponer $snoozeMinutes min", snoozePending)
            .addAction(0, "Descartar", dismissPending)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId(alarmId, isEventReminder), notification)
    }

    fun cancelNotification(context: Context, alarmId: Int, isEventReminder: Boolean) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(notificationId(alarmId, isEventReminder))
    }

    private fun notificationId(alarmId: Int, isEventReminder: Boolean): Int {
        return if (isEventReminder) 80_000 + alarmId else 40_000 + alarmId
    }
}
