package com.superkent.familydrugcabinet.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.superkent.familydrugcabinet.MainActivity
import com.superkent.familydrugcabinet.R

/**
 * Helper class for medication reminder notifications
 */
object ReminderNotificationHelper {
    
    const val CHANNEL_ID = "item_reminders"
    const val CHANNEL_NAME = "Item reminders"
    const val CHANNEL_DESCRIPTION = "Notifications for item use reminders"
    
    private const val NOTIFICATION_ID_BASE = 10000

    /**
     * Create notification channel (required for Android O+)
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Show a medication reminder notification
     */
    fun showReminderNotification(
        context: Context,
        scheduleId: Long,
        medicineName: String,
        dosage: String,
        memberName: String?
    ) {
        // Create intent to open app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("schedule_id", scheduleId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            scheduleId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create "Đã uống" action
        val takenIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ReminderActionReceiver.ACTION_DOSE_TAKEN
            putExtra(ReminderActionReceiver.EXTRA_SCHEDULE_ID, scheduleId)
        }
        val takenPendingIntent = PendingIntent.getBroadcast(
            context,
            (scheduleId * 2).toInt(),
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create "Bỏ qua" action
        val skipIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ReminderActionReceiver.ACTION_SKIP_DOSE
            putExtra(ReminderActionReceiver.EXTRA_SCHEDULE_ID, scheduleId)
        }
        val skipPendingIntent = PendingIntent.getBroadcast(
            context,
            (scheduleId * 2 + 1).toInt(),
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification content
        val title = "📅 Time for item usage"
        val contentText = buildString {
            append(medicineName)
            append(" - ")
            append(dosage)
            if (memberName != null) {
                append(" (")
                append(memberName)
                append(")")
            }
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_launcher_foreground,
                "✓ Completed",
                takenPendingIntent
            )
            .addAction(
                R.drawable.ic_launcher_foreground,
                "Bỏ qua",
                skipPendingIntent
            )
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(
            NOTIFICATION_ID_BASE + scheduleId.toInt(),
            notification
        )
    }

    /**
     * Cancel a specific reminder notification
     */
    fun cancelNotification(context: Context, scheduleId: Long) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(NOTIFICATION_ID_BASE + scheduleId.toInt())
    }
}
