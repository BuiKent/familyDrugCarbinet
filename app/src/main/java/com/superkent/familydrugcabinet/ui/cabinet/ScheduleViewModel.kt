package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.dao.ScheduleWithMedicine
import com.superkent.familydrugcabinet.data.local.entity.MedicationScheduleEntity
import com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus
import com.superkent.familydrugcabinet.data.local.entity.UsageActionType
import com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class ScheduleUiState(
    val schedules: List<ScheduleWithMedicine> = emptyList(),
    val isLoading: Boolean = true
)

class ScheduleViewModel(
    private val database: AppDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        loadSchedules()
    }

    private fun loadSchedules() {
        viewModelScope.launch {
            database.medicationScheduleDao().getAllSchedules().collect { schedules ->
                _uiState.update { it.copy(schedules = schedules, isLoading = false) }
            }
        }
    }

    fun markDoseTaken(schedule: MedicationScheduleEntity) {
        viewModelScope.launch {
            // Log the dose taken
            val log = UsageLogEntity(
                medicineId = schedule.medicineId,
                memberId = schedule.memberId,
                actionType = UsageActionType.TOOK_DOSE,
                amount = schedule.dosage,
                unit = schedule.dosageUnit,
                at = LocalDateTime.now(),
                notes = "Theo lịch uống thuốc"
            )
            database.usageLogDao().insert(log)

            // Subtract from inventory if enabled
            if (schedule.subtractFromInventory) {
                // Find inventory item for this medicine and subtract
                database.inventoryDao().getInventoryForMedicine(schedule.medicineId).collect { items ->
                    items.firstOrNull()?.let { inv ->
                        val newQty = (inv.inventory.quantity - schedule.dosage).coerceAtLeast(0f)
                        database.inventoryDao().updateQuantity(inv.inventory.id, newQty)
                    }
                }
            }
        }
    }

    fun updateScheduleStatus(scheduleId: Long, status: ScheduleStatus) {
        viewModelScope.launch {
            database.medicationScheduleDao().updateStatus(scheduleId, status)
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    return ScheduleViewModel(database) as T
                }
            }
        }
    }
}
