package com.superkent.familydrugcabinet.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.superkent.familydrugcabinet.data.local.AppDatabase
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.util.concurrent.TimeUnit

/**
 * WorkManager Worker that checks for expiring medicines once per day
 */
class ExpiryCheckWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    companion object {
        const val WORK_NAME = "expiry_check_daily"
        
        /**
         * Schedule the daily expiry check
         */
        fun schedule(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
                1, TimeUnit.DAYS
            ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        /**
         * Cancel the daily expiry check
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }

    override suspend fun doWork(): Result {
        return try {
            checkExpiringMedicines()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    private suspend fun checkExpiringMedicines() {
        val database = AppDatabase.getInstance(context)
        
        // Check if notifications are enabled
        val settingsStore = com.superkent.familydrugcabinet.data.SettingsStore.getInstance(context)
        val notificationsEnabled = settingsStore.notificationsEnabled.first()
        if (!notificationsEnabled) {
            return // User disabled notifications
        }
        
        val today = LocalDate.now()
        
        // Get settings for warning days (default 30)
        val warningDays = 30L // Could be fetched from DataStore in the future
        val warningDate = today.plusDays(warningDays)
        
        // Get expiring medicines (between today and warning date)
        val expiringItems = database.inventoryDao()
            .getExpiringBetween(today.toString(), warningDate.toString())
            .first()
        
        // Get already expired medicines
        val expiredItems = database.inventoryDao()
            .getAllInventoryWithMedicine()
            .first()
            .filter { it.inventory.expiryDate?.isBefore(today) == true }
        
        // Show notification for expired medicines
        if (expiredItems.isNotEmpty()) {
            ExpiryNotificationHelper.showExpiredNotification(
                context = context,
                count = expiredItems.size,
                firstMedicineName = expiredItems.first().medicineName
            )
        }
        
        // Show notification for expiring soon medicines
        if (expiringItems.isNotEmpty()) {
            val daysUntilExpiry = expiringItems.minOfOrNull { item ->
                item.inventory.expiryDate?.let { 
                    java.time.temporal.ChronoUnit.DAYS.between(today, it) 
                } ?: Long.MAX_VALUE
            } ?: 0
            
            ExpiryNotificationHelper.showExpiringSoonNotification(
                context = context,
                count = expiringItems.size,
                firstMedicineName = expiringItems.first().medicineName,
                daysUntilExpiry = daysUntilExpiry.toInt()
            )
        }
    }
}
