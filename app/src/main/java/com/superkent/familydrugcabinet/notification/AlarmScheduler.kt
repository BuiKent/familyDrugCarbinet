package com.superkent.familydrugcabinet.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.superkent.familydrugcabinet.data.local.entity.MedicationScheduleEntity
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.Calendar

/**
 * Helper to schedule exact alarms for medication reminders using AlarmManager
 */
object AlarmScheduler {

    private const val TAG = "AlarmScheduler"

    fun scheduleAlarmsForSchedule(
        context: Context,
        schedule: MedicationScheduleEntity,
        medicineName: String,
        memberName: String?
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        
        // Parse times
        val reminderTimes = parseReminderTimes(schedule.reminderTimes)
        
        // For each time, set a daily repeating alarm
        reminderTimes.forEachIndexed { index, time ->
            val requestCode = (schedule.id * 100 + index).toInt() // Unique ID per schedule time
            
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("SCHEDULE_ID", schedule.id)
                putExtra("MEDICINE_NAME", medicineName)
                putExtra("DOSAGE", "${schedule.dosage.toInt()} ${schedule.dosageUnit}")
                if (memberName != null) {
                    putExtra("MEMBER_NAME", memberName)
                }
            }

            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Calculate first trigger time
            val now = LocalDateTime.now()
            var triggerTime = LocalDateTime.of(now.toLocalDate(), time)
            
            // If time has passed today, schedule for tomorrow
            if (triggerTime.isBefore(now)) {
                triggerTime = triggerTime.plusDays(1)
            }
            
            val triggerMillis = triggerTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerMillis,
                            pendingIntent
                        )
                        Log.d(TAG, "Scheduled exact alarm for $medicineName at $triggerTime (RC: $requestCode)")
                    } else {
                        // Fallback to inexact if permission missing
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerMillis,
                            pendingIntent
                        )
                        Log.w(TAG, "Scheduled inexact alarm (no permission) for $medicineName at $triggerTime")
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerMillis,
                        pendingIntent
                    )
                }
            } catch (e: SecurityException) {
                Log.e(TAG, "Failed to schedule alarm: ${e.message}")
            }
        }
    }

    fun cancelAlarmsForSchedule(context: Context, scheduleId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        
        // We assume max 10 reminders per day per schedule to be safe
        for (i in 0..9) {
            val requestCode = (scheduleId * 100 + i).toInt()
            val intent = Intent(context, AlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )

            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
                Log.d(TAG, "Cancelled alarm for schedule $scheduleId index $i")
            }
        }
    }

    /**
     * Parse reminder times from JSON-like string
     * Format: ["07:00","19:00"]
     */
    private fun parseReminderTimes(timesJson: String): List<LocalTime> {
        return try {
            timesJson
                .removeSurrounding("[", "]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
                .mapNotNull { timeStr ->
                    try {
                        val parts = timeStr.split(":")
                        if (parts.size == 2) {
                            LocalTime.of(parts[0].toInt(), parts[1].toInt())
                        } else null
                    } catch (e: Exception) {
                        null
                    }
                }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
