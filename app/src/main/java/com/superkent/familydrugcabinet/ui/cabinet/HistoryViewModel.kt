package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.dao.TopUsedRow
import com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import com.superkent.familydrugcabinet.presentation.cabinet.ExpiryStatus
import com.superkent.familydrugcabinet.ui.components.MedicineRowUi
import com.superkent.familydrugcabinet.ui.components.calculateExpiryStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.superkent.familydrugcabinet.R
import androidx.annotation.StringRes

/**
 * Date range filter options
 */
enum class DateRangeFilter(val days: Int, @param:StringRes val labelResId: Int) {
    WEEK(7, R.string.history_filter_week),
    MONTH(30, R.string.history_filter_month),
    ALL(365, R.string.history_filter_all)
}

/**
 * UI model for usage log timeline item
 */
data class UsageLogUi(
    val id: Long,
    val medicineName: String,
    @param:StringRes val actionLabelResId: Int,
    val actionIcon: String,
    val amount: String?,
    val note: String?,
    val timestamp: String,
    val timestampDate: LocalDateTime
)

/**
 * UI model for expiring medicine
 */
data class ExpiringMedicineUi(
    val id: Long,
    val name: String,
    val expiryDisplay: String,
    val expiryStatus: ExpiryStatus,
    val daysLeft: Int
)

/**
 * UI State for History Screen
 */
data class HistoryUiState(
    val isLoading: Boolean = true,
    val dateRangeFilter: DateRangeFilter = DateRangeFilter.MONTH,
    val topUsedMedicines: List<TopUsedRow> = emptyList(),
    val expiringSoonMedicines: List<ExpiringMedicineUi> = emptyList(),
    val recentActions: List<UsageLogUi> = emptyList()
)

/**
 * ViewModel for History Screen
 */
class HistoryViewModel(
    private val repository: MedicineRepository,
    private val database: AppDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm dd/MM")

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val startDate = LocalDate.now().minusDays(_uiState.value.dateRangeFilter.days.toLong())
            val startDateStr = startDate.toString() // ISO format: yyyy-MM-dd
            
            // Top used medicines
            database.usageLogDao().getTopUsedMedicines(startDateStr, 5).collect { topUsed ->
                _uiState.update { it.copy(topUsedMedicines = topUsed) }
            }
        }

        viewModelScope.launch {
            // Expiring soon medicines
            val today = LocalDate.now()
            val in30Days = today.plusDays(30)
            val todayStr = today.toString()
            val in30DaysStr = in30Days.toString()
            
            database.inventoryDao().getExpiringBetween(todayStr, in30DaysStr).collect { expiringItems ->
                val expiringUi = expiringItems.map { item ->
                    val daysLeft = item.inventory.expiryDate?.let {
                        (it.toEpochDay() - today.toEpochDay()).toInt()
                    } ?: 999
                    
                    ExpiringMedicineUi(
                        id = item.inventory.id,
                        name = item.medicineName,
                        expiryDisplay = item.inventory.expiryDate?.format(dateFormatter) ?: "",
                        expiryStatus = calculateExpiryStatus(item.inventory.expiryDate),
                        daysLeft = daysLeft
                    )
                }.sortedBy { it.daysLeft }
                
                _uiState.update { it.copy(expiringSoonMedicines = expiringUi) }
            }
        }

        viewModelScope.launch {
            // Recent actions
            database.usageLogDao().getRecentLogs(30).collect { logs ->
                val logsUi = logs.map { log ->
                    val actionLabelResId = when (log.actionType.name) {
                        "TOOK_DOSE" -> R.string.history_action_took_dose
                        "ADDED_STOCK" -> R.string.history_action_added_stock
                        "REMOVED_EXPIRED" -> R.string.history_action_removed_expired
                        "EDITED_INFO" -> R.string.history_action_edited_info
                        else -> R.string.history_action_edited_info
                    }
                    val actionIcon = when (log.actionType.name) {
                        "TOOK_DOSE" -> "remove"
                        "ADDED_STOCK" -> "add"
                        "REMOVED_EXPIRED" -> "delete"
                        else -> "edit"
                    }
                    
                    UsageLogUi(
                        id = log.id,
                        medicineName = "", // Will be joined later if needed
                        actionLabelResId = actionLabelResId,
                        actionIcon = actionIcon,
                        amount = log.amount?.let { "${it.toInt()} ${log.unit ?: ""}" },
                        note = log.notes,
                        timestamp = log.at.format(timeFormatter),
                        timestampDate = log.at
                    )
                }
                
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        recentActions = logsUi
                    ) 
                }
            }
        }
    }

    fun onDateRangeFilterChange(filter: DateRangeFilter) {
        _uiState.update { it.copy(dateRangeFilter = filter) }
        loadData()
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    val repository = MedicineRepositoryImpl(
                        cabinetDao = database.cabinetDao(),
                        memberDao = database.memberDao(),
                        medicineGroupDao = database.medicineGroupDao(),
                        drugMonographDao = database.drugMonographDao(),
                        medicineDao = database.medicineDao(),
                        inventoryDao = database.inventoryDao(),
                        usageLogDao = database.usageLogDao(),
                        groupSummaryDao = database.groupSummaryDao()
                    )
                    return HistoryViewModel(repository, database) as T
                }
            }
        }
    }
}
