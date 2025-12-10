package com.superkent.familydrugcabinet.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.superkent.familydrugcabinet.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
            // Show notification efficiently without heavy DB queries if data is passed
            ReminderNotificationHelper.showReminderNotification(
                context,
                scheduleId,
                medicineName,
                dosage,
                memberName
            )
            
            // Optional: Reschedule for next day if it's a repeating alarm
            // Note: If using setRepeating or setExactAndAllowWhileIdle logic,
            // we might need to handle rescheduling here or rely on the scheduler.
            // For now, assuming we use repeating alarms or handle next alarm logic.
        }
    }
}
