package com.azanalrm.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "آلارم اذان", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "اعلان زمان اذان‌های فعال"
                setSound(
                    Uri.parse("android.resource://${context.packageName}/${R.raw.adhan}"),
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                enableVibration(true)
            }
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(intent.getStringExtra("title") ?: "وقت نماز فرا رسیده است")
            .setContentText(intent.getStringExtra("text") ?: "وقت نماز فرا رسیده است.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(System.currentTimeMillis().toInt(), notification)

        if (intent.getBooleanExtra("personalReminder", false)) {
            AlarmScheduler.schedulePersonalReminder(
                context,
                intent.getStringExtra("title") ?: "یادآوری شخصی",
                intent.getIntExtra("hour", 0),
                intent.getIntExtra("minute", 0)
            )
        }
    }

    companion object { const val CHANNEL_ID = "azan_alarm_adhan_v3" }
}
