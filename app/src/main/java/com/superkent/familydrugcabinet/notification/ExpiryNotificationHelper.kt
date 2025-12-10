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
 * Helper class for medicine expiry notifications
 */
object ExpiryNotificationHelper {
    
    const val CHANNEL_ID = "medicine_expiry"
    const val CHANNEL_NAME = "Cảnh báo hạn dùng"
    const val CHANNEL_DESCRIPTION = "Thông báo về thuốc sắp hết hạn hoặc đã hết hạn"
    
    private const val NOTIFICATION_ID_EXPIRED = 20001
    private const val NOTIFICATION_ID_EXPIRING = 20002

    /**
     * Create notification channel (required for Android O+)
     */
    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
            }
            
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Show notification for expired medicines
     */
    fun showExpiredNotification(
        context: Context,
        count: Int,
        firstMedicineName: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "history")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_EXPIRED,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "⚠️ Thuốc đã hết hạn"
        val contentText = if (count == 1) {
            "$firstMedicineName đã hết hạn sử dụng"
        } else {
            "$firstMedicineName và ${count - 1} thuốc khác đã hết hạn"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "$contentText\n\nVui lòng kiểm tra và xử lý thuốc hết hạn để đảm bảo an toàn."
            ))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_EXPIRED, notification)
    }

    /**
     * Show notification for medicines expiring soon
     */
    fun showExpiringSoonNotification(
        context: Context,
        count: Int,
        firstMedicineName: String,
        daysUntilExpiry: Int
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigate_to", "history")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_EXPIRING,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "📅 Thuốc sắp hết hạn"
        val daysText = if (daysUntilExpiry <= 1) "hôm nay" else "trong $daysUntilExpiry ngày"
        val contentText = if (count == 1) {
            "$firstMedicineName sẽ hết hạn $daysText"
        } else {
            "$firstMedicineName và ${count - 1} thuốc khác sẽ hết hạn sớm"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                "$contentText\n\nHãy kiểm tra tủ thuốc để kịp thời bổ sung thuốc mới."
            ))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID_EXPIRING, notification)
    }
}
