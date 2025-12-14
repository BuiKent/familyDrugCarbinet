package com.superkent.familydrugcabinet.ui.cabinet

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.dao.InventoryWithMedicine
import com.superkent.familydrugcabinet.data.local.entity.MedicationScheduleEntity
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity
import com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

enum class AddScheduleStep {
    SELECT_MEDICINE,
    DOSAGE_FREQUENCY,
    DURATION
}

data class AddScheduleUiState(
    val currentStep: AddScheduleStep = AddScheduleStep.SELECT_MEDICINE,
    
    // Step 1: Medicine selection
    val medicines: List<InventoryWithMedicine> = emptyList(),
    val selectedMedicineId: Long? = null,
    
    // Step 2: Dosage & Frequency
    val dosage: String = "1",
    val dosageUnit: String = "viên",
    val timesPerDay: Int = 1,
    val reminderTimes: List<String> = listOf("08:00"),
    val members: List<MemberEntity> = emptyList(),
    val selectedMemberId: Long? = null,
    
    // Step 3: Duration
    val isOngoing: Boolean = false,
    val durationDays: Int = 7,
    val subtractFromInventory: Boolean = true,
    val notes: String = "",
    
    // State
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null
) {
    val canGoNext: Boolean
        get() = when (currentStep) {
            AddScheduleStep.SELECT_MEDICINE -> selectedMedicineId != null
            AddScheduleStep.DOSAGE_FREQUENCY -> dosage.toFloatOrNull() != null && 
                    dosage.toFloatOrNull()!! > 0 &&
                    reminderTimes.all { it.matches(Regex("\\d{1,2}:\\d{2}")) }
            AddScheduleStep.DURATION -> isOngoing || durationDays > 0
        }
    
    val stepProgress: Float
        get() = (currentStep.ordinal + 1) / 3f
}

@SuppressLint("StaticFieldLeak")
class AddScheduleViewModel(
    private val database: AppDatabase,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddScheduleUiState())
    val uiState: StateFlow<AddScheduleUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Load medicines from inventory
            database.inventoryDao().getAllInventoryWithMedicine().collect { medicines ->
                _uiState.update { it.copy(medicines = medicines) }
            }
        }
        viewModelScope.launch {
            // Load members
            database.memberDao().getAllMembers().collect { members ->
                _uiState.update { it.copy(members = members) }
            }
        }
    }

    fun selectMedicine(medicineId: Long) {
        _uiState.update { 
            it.copy(
                selectedMedicineId = medicineId,
                errorMessage = null
            )
        }
    }

    fun updateDosage(dosage: String) {
        _uiState.update { it.copy(dosage = dosage, errorMessage = null) }
    }

    fun updateDosageUnit(unit: String) {
        _uiState.update { it.copy(dosageUnit = unit) }
    }

    fun updateTimesPerDay(times: Int) {
        // Update reminder times list based on frequency
        val newTimes = when (times) {
            1 -> listOf("08:00")
            2 -> listOf("08:00", "20:00")
            3 -> listOf("08:00", "14:00", "20:00")
            4 -> listOf("07:00", "12:00", "18:00", "22:00")
            else -> listOf("08:00")
        }
        _uiState.update { 
            it.copy(
                timesPerDay = times,
                reminderTimes = newTimes
            )
        }
    }

    fun updateReminderTime(index: Int, time: String) {
        _uiState.update { state ->
            val newTimes = state.reminderTimes.toMutableList()
            if (index < newTimes.size) {
                newTimes[index] = time
            }
            state.copy(reminderTimes = newTimes)
        }
    }

    fun selectMember(memberId: Long?) {
        _uiState.update { it.copy(selectedMemberId = memberId) }
    }

    fun setOngoing(ongoing: Boolean) {
        _uiState.update { it.copy(isOngoing = ongoing) }
    }

    fun updateDurationDays(days: Int) {
        _uiState.update { it.copy(durationDays = days) }
    }

    fun toggleSubtractInventory() {
        _uiState.update { it.copy(subtractFromInventory = !it.subtractFromInventory) }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun goToNextStep() {
        _uiState.update { state ->
            val nextStep = when (state.currentStep) {
                AddScheduleStep.SELECT_MEDICINE -> AddScheduleStep.DOSAGE_FREQUENCY
                AddScheduleStep.DOSAGE_FREQUENCY -> AddScheduleStep.DURATION
                AddScheduleStep.DURATION -> AddScheduleStep.DURATION
            }
            state.copy(currentStep = nextStep, errorMessage = null)
        }
    }

    fun goToPreviousStep() {
        _uiState.update { state ->
            val previousStep = when (state.currentStep) {
                AddScheduleStep.SELECT_MEDICINE -> AddScheduleStep.SELECT_MEDICINE
                AddScheduleStep.DOSAGE_FREQUENCY -> AddScheduleStep.SELECT_MEDICINE
                AddScheduleStep.DURATION -> AddScheduleStep.DOSAGE_FREQUENCY
            }
            state.copy(currentStep = previousStep, errorMessage = null)
        }
    }

    fun saveSchedule() {
        val state = _uiState.value
        
        if (state.selectedMedicineId == null) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn thuốc") }
            return
        }

        val dosageFloat = state.dosage.toFloatOrNull()
        if (dosageFloat == null || dosageFloat <= 0) {
            _uiState.update { it.copy(errorMessage = "Liều lượng không hợp lệ") }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val startDate = LocalDate.now()
                val endDate = if (state.isOngoing) null else startDate.plusDays(state.durationDays.toLong())
                
                // Convert reminder times to simple JSON-like string
                val reminderTimesJson = "[" + state.reminderTimes.joinToString(",") { "\"$it\"" } + "]"

                val schedule = MedicationScheduleEntity(
                    medicineId = state.selectedMedicineId,
                    memberId = state.selectedMemberId,
                    dosage = dosageFloat,
                    dosageUnit = state.dosageUnit,
                    timesPerDay = state.timesPerDay,
                    reminderTimes = reminderTimesJson,
                    startDate = startDate,
                    endDate = endDate,
                    status = ScheduleStatus.ACTIVE,
                    notes = state.notes.ifBlank { null },
                    createdAt = LocalDateTime.now(),
                    subtractFromInventory = state.subtractFromInventory
                )

                val scheduleId = database.medicationScheduleDao().upsert(schedule)
                val savedSchedule = schedule.copy(id = scheduleId)

                // Schedule Exact Alarms
                val medicineName = state.medicines.find { it.inventory.medicineId == state.selectedMedicineId }?.medicineName ?: "Thuốc"
                val memberName = state.members.find { it.id == state.selectedMemberId }?.name

                com.superkent.familydrugcabinet.notification.AlarmScheduler.scheduleAlarmsForSchedule(
                    context,
                    savedSchedule,
                    medicineName,
                    memberName
                )

                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSaving = false, 
                        errorMessage = "Không thể lưu lịch. Vui lòng thử lại."
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    return AddScheduleViewModel(database, context.applicationContext) as T
                }
            }
        }
    }
}
