package com.superkent.familydrugcabinet.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * WorkManager Worker that checks and triggers medication reminders
 */
class ReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "medication_reminder_check"
        private const val CHECK_INTERVAL_MINUTES = 15L

        /**
         * Schedule the periodic reminder check
         */
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(
                CHECK_INTERVAL_MINUTES, TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        /**
         * Cancel all scheduled reminder checks
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    override suspend fun doWork(): Result {
        try {
            checkAndTriggerReminders()
            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }

    private suspend fun checkAndTriggerReminders() {
        // Check if notifications are enabled
        val settingsStore = com.superkent.familydrugcabinet.data.SettingsStore.getInstance(context)
        val notificationsEnabled = settingsStore.notificationsEnabled.first()
        if (!notificationsEnabled) {
            return // User disabled notifications
        }
        
        val database = AppDatabase.getInstance(context)
        val today = LocalDate.now()
        val currentTime = LocalTime.now()
        val currentMinutes = currentTime.hour * 60 + currentTime.minute

        // Get all active schedules
        val schedules = database.medicationScheduleDao()
            .getActiveSchedules()
            .first()

        for (scheduleWithMedicine in schedules) {
            val schedule = scheduleWithMedicine.schedule

            // Check if schedule is still valid
            if (schedule.status != ScheduleStatus.ACTIVE) continue
            if (schedule.endDate != null && today.isAfter(schedule.endDate)) continue

            // Parse reminder times
            val reminderTimes = parseReminderTimes(schedule.reminderTimes)

            // Check if any reminder time is within the check window
            for (reminderTime in reminderTimes) {
                val reminderMinutes = reminderTime.hour * 60 + reminderTime.minute
                
                // Check if reminder is within last CHECK_INTERVAL_MINUTES minutes
                val timeDiff = currentMinutes - reminderMinutes
                if (timeDiff in 0 until CHECK_INTERVAL_MINUTES.toInt()) {
                    // Trigger notification
                    ReminderNotificationHelper.showReminderNotification(
                        context = context,
                        scheduleId = schedule.id,
                        medicineName = scheduleWithMedicine.medicineName,
                        dosage = "${schedule.dosage.toInt()} ${schedule.dosageUnit}",
                        memberName = scheduleWithMedicine.memberName
                    )
                }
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
