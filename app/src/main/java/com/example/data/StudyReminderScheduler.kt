package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.i18n.KokoroLocale
import com.example.i18n.KokoroStrings
import java.util.Calendar

/**
 * Play-Policy-compliant daily local study reminder using AlarmManager.setInexactRepeating
 * (does not request SCHEDULE_EXACT_ALARM) and checks POST_NOTIFICATIONS runtime permission on API 33+.
 */
object StudyReminderScheduler {
    const val CHANNEL_ID = "kokoro_study_reminder"
    private const val NOTIFICATION_ID = 4701
    private const val REQUEST_CODE = 4702
    const val EXTRA_LOCALE = "kokoro_locale"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "KOKORO Study Reminder",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Gentle once-a-day local Japanese study reminder"
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun scheduleDaily(context: Context, hour: Int, minute: Int, locale: KokoroLocale) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntent(context, locale)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        runCatching {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                cal.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pi
            )
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = pendingIntent(context, KokoroLocale.RU)
        runCatching { alarmManager.cancel(pi) }
    }

    private fun pendingIntent(context: Context, locale: KokoroLocale): PendingIntent {
        val intent = Intent(context, StudyReminderReceiver::class.java).apply {
            putExtra(EXTRA_LOCALE, locale.code)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }

    internal fun showReminderNotification(context: Context, locale: KokoroLocale) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            REQUEST_CODE + 1,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.art_logo)
            .setContentTitle(KokoroStrings.get("reminderNotificationTitle", locale))
            .setContentText(KokoroStrings.get("reminderNotificationBody", locale))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked at runtime
        }
    }
}

class StudyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val localeCode = intent.getStringExtra(StudyReminderScheduler.EXTRA_LOCALE) ?: KokoroLocale.RU.code
        StudyReminderScheduler.showReminderNotification(context, KokoroLocale.fromCode(localeCode))
    }
}
