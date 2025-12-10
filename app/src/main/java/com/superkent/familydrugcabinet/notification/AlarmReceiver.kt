package com.superkent.familydrugcabinet.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.superkent.familydrugcabinet.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Receiver for AlarmManager broadcasts to trigger medication reminders
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra("SCHEDULE_ID", -1)
        val medicineName = intent.getStringExtra("MEDICINE_NAME") ?: "Thuốc"
        val dosage = intent.getStringExtra("DOSAGE") ?: ""
        val memberName = intent.getStringExtra("MEMBER_NAME")

        if (scheduleId != -1L) {
            // Check notification settings (using goAsync for receiver)
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settingsStore = com.superkent.familydrugcabinet.data.SettingsStore.getInstance(context)
                    val notificationsEnabled = settingsStore.notificationsEnabled.first()
                    
                    if (notificationsEnabled) {
                        // Show notification
                        ReminderNotificationHelper.showReminderNotification(
                            context,
                            scheduleId,
                            medicineName,
                            dosage,
                            memberName
                        )
                    }
                } catch (e: Exception) {
                    // Show notification anyway if check fails
                    ReminderNotificationHelper.showReminderNotification(
                        context,
                        scheduleId,
                        medicineName,
                        dosage,
                        memberName
                    )
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
