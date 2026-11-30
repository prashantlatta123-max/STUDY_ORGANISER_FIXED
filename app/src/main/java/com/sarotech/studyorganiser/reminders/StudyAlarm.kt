package com.sarotech.studyorganiser.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.sarotech.studyorganiser.MainActivity
import com.sarotech.studyorganiser.R
import java.util.Calendar

object StudyAlarm {
    const val MORNING = 1
    const val FEEDBACK = 2
    const val CHANNEL_ID = "study_alerts"
    private const val PREFS = "study_schedule"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val sound = Uri.parse("android.resource://${context.packageName}/${R.raw.study_chime}")
            val audio = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Study reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Daily study plan and 9 PM feedback reminders"
                setSound(sound, audio)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun canScheduleExact(context: Context): Boolean {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || manager.canScheduleExactAlarms()
    }

    fun scheduleAll(context: Context) {
        ensureChannel(context)
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!p.getBoolean("started", false)) return
        schedule(context, MORNING, p.getInt("morningHour", 8), p.getInt("morningMinute", 0))
        schedule(context, FEEDBACK, 21, 0)
    }

    fun cancelAll(context: Context) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(MORNING, FEEDBACK).forEach { manager.cancel(pending(context, it)) }
    }

    fun schedule(
        context: Context,
        type: Int,
        hour: Int,
        minute: Int,
        forceNextDay: Boolean = false
    ) {
        val manager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val next = Calendar.getInstance().apply {
            if (forceNextDay) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!forceNextDay && timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val pi = pending(context, type)
        if (canScheduleExact(context)) {
            try {
                manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
            } catch (_: SecurityException) {
                manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
            }
        } else {
            manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.timeInMillis, pi)
        }
    }

    private fun pending(context: Context, type: Int): PendingIntent = PendingIntent.getBroadcast(
        context,
        7300 + type,
        Intent(context, StudyAlarmReceiver::class.java).putExtra("type", type),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class StudyAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = context.getSharedPreferences("study_schedule", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("started", false)) return

        val type = intent?.getIntExtra("type", StudyAlarm.MORNING) ?: StudyAlarm.MORNING
        StudyAlarm.ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val feedback = type == StudyAlarm.FEEDBACK
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_feedback", feedback)
        }
        val open = PendingIntent.getActivity(
            context,
            8800 + type,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, StudyAlarm.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(if (feedback) "9:00 PM • Daily Study Feedback" else "Today's RPSC Study Plan")
            .setContentText(
                if (feedback) "Tick today's work and save your study report."
                else "Open Study Organiser to see today's Chemistry and GK topics."
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()

        runCatching { manager.notify(8800 + type, notification) }

        val targetHour = if (feedback) 21 else prefs.getInt("morningHour", 8)
        val targetMinute = if (feedback) 0 else prefs.getInt("morningMinute", 0)
        StudyAlarm.schedule(context, type, targetHour, targetMinute, forceNextDay = true)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED" -> {
                StudyAlarm.scheduleAll(context)
            }
        }
    }
}
