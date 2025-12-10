package com.superkent.familydrugcabinet.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.UsageActionType
import com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * BroadcastReceiver to handle notification action buttons
 */
class ReminderActionReceiver : BroadcastReceiver() {
    
    companion object {
        const val ACTION_DOSE_TAKEN = "com.superkent.familydrugcabinet.DOSE_TAKEN"
        const val ACTION_SKIP_DOSE = "com.superkent.familydrugcabinet.SKIP_DOSE"
        const val EXTRA_SCHEDULE_ID = "schedule_id"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val scheduleId = intent.getLongExtra(EXTRA_SCHEDULE_ID, -1L)
        if (scheduleId == -1L) return

        // Cancel the notification
        ReminderNotificationHelper.cancelNotification(context, scheduleId)

        when (intent.action) {
            ACTION_DOSE_TAKEN -> handleDoseTaken(context, scheduleId)
            ACTION_SKIP_DOSE -> handleSkipDose(context, scheduleId)
        }
    }

    private fun handleDoseTaken(context: Context, scheduleId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getInstance(context)
            
            // Get schedule details
            val schedule = database.medicationScheduleDao()
                .getScheduleById(scheduleId)
                .first()
                ?: return@launch

            // Log the dose taken
            val log = UsageLogEntity(
                medicineId = schedule.schedule.medicineId,
                memberId = schedule.schedule.memberId,
                actionType = UsageActionType.TOOK_DOSE,
                amount = schedule.schedule.dosage,
                unit = schedule.schedule.dosageUnit,
                at = LocalDateTime.now(),
                notes = "Đã uống từ thông báo nhắc nhở"
            )
            database.usageLogDao().insert(log)

            // Subtract from inventory if enabled
            if (schedule.schedule.subtractFromInventory) {
                database.inventoryDao()
                    .getInventoryForMedicine(schedule.schedule.medicineId)
                    .first()
                    .firstOrNull()
                    ?.let { inv ->
                        val newQty = (inv.inventory.quantity - schedule.schedule.dosage).coerceAtLeast(0f)
                        database.inventoryDao().updateQuantity(inv.inventory.id, newQty)
                    }
            }
        }
    }

    private fun handleSkipDose(context: Context, scheduleId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            val database = AppDatabase.getInstance(context)
            
            // Get schedule details
            val schedule = database.medicationScheduleDao()
                .getScheduleById(scheduleId)
                .first()
                ?: return@launch

            // Log the skipped dose
            val log = UsageLogEntity(
                medicineId = schedule.schedule.medicineId,
                memberId = schedule.schedule.memberId,
                actionType = UsageActionType.TOOK_DOSE, // Using same type but with note
                amount = 0f,
                unit = schedule.schedule.dosageUnit,
                at = LocalDateTime.now(),
                notes = "Đã bỏ qua liều thuốc"
            )
            database.usageLogDao().insert(log)
        }
    }
}
