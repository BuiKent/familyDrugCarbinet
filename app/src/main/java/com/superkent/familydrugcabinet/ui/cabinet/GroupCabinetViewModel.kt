package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.dao.InventoryWithMedicine
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import com.superkent.familydrugcabinet.ui.components.ExpiryStatus
import com.superkent.familydrugcabinet.ui.components.MedicineRowUi
import com.superkent.familydrugcabinet.ui.components.calculateExpiryStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Sort options for medicine list
 */
enum class MedicineSortOption {
    EXPIRY_ASC,    // Sắp hết hạn trước
    EXPIRY_DESC,   // Còn hạn lâu trước
    NAME_ASC,      // Tên A-Z
    NAME_DESC,     // Tên Z-A
    QUANTITY_ASC,  // Ít nhất trước
    QUANTITY_DESC  // Nhiều nhất trước
}

/**
 * UI State for Group Cabinet Screen
 */
data class GroupCabinetUiState(
    val isLoading: Boolean = true,
    val groupId: String = "",
    val groupLabel: String = "",
    val groupColorKey: String = "teal",
    val medicines: List<MedicineRowUi> = emptyList(),
    val sortOption: MedicineSortOption = MedicineSortOption.EXPIRY_ASC,
    val isEmpty: Boolean = false
)

/**
 * ViewModel for Group Cabinet Screen
 */
class GroupCabinetViewModel(
    private val repository: MedicineRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val groupId: String = savedStateHandle.get<String>("groupId") ?: ""
    
    private val _uiState = MutableStateFlow(GroupCabinetUiState(groupId = groupId))
    val uiState: StateFlow<GroupCabinetUiState> = _uiState.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Get group info first
            repository.getAllGroups().collect { groups ->
                val group = groups.find { it.id == groupId }
                if (group != null) {
                    _uiState.update { state ->
                        state.copy(
                            groupLabel = group.label,
                            groupColorKey = group.colorKey
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            repository.getInventoryForGroup(groupId)
                .map { items -> items.map { it.toUi() } }
                .collect { medicines ->
                    val sorted = sortMedicines(medicines, _uiState.value.sortOption)
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            medicines = sorted,
                            isEmpty = sorted.isEmpty()
                        )
                    }
                }
        }
    }

    fun onSortOptionChange(option: MedicineSortOption) {
        _uiState.update { state ->
            state.copy(
                sortOption = option,
                medicines = sortMedicines(state.medicines, option)
            )
        }
    }

    private fun sortMedicines(
        medicines: List<MedicineRowUi>,
        option: MedicineSortOption
    ): List<MedicineRowUi> {
        return when (option) {
            MedicineSortOption.EXPIRY_ASC -> medicines.sortedBy { 
                when (it.expiryStatus) {
                    ExpiryStatus.EXPIRED -> 0
                    ExpiryStatus.SOON -> 1
                    ExpiryStatus.OK -> 2
                }
            }
            MedicineSortOption.EXPIRY_DESC -> medicines.sortedByDescending { 
                when (it.expiryStatus) {
                    ExpiryStatus.EXPIRED -> 0
                    ExpiryStatus.SOON -> 1
                    ExpiryStatus.OK -> 2
                }
            }
            MedicineSortOption.NAME_ASC -> medicines.sortedBy { it.name }
            MedicineSortOption.NAME_DESC -> medicines.sortedByDescending { it.name }
            MedicineSortOption.QUANTITY_ASC -> medicines.sortedBy { 
                it.quantityDisplay.filter { c -> c.isDigit() || c == '.' }.toFloatOrNull() ?: 0f
            }
            MedicineSortOption.QUANTITY_DESC -> medicines.sortedByDescending { 
                it.quantityDisplay.filter { c -> c.isDigit() || c == '.' }.toFloatOrNull() ?: 0f
            }
        }
    }

    private fun InventoryWithMedicine.toUi(): MedicineRowUi {
        val expiryDate = inventory.expiryDate
        val expiryStatus = calculateExpiryStatus(expiryDate)
        val expiryDisplay = expiryDate?.format(dateFormatter) ?: "Không rõ"
        
        return MedicineRowUi(
            id = inventory.id,
            name = medicineName,
            activeIngredient = null, // TODO: Join with monograph
            expiryDisplay = expiryDisplay,
            expiryStatus = expiryStatus,
            quantityDisplay = "${inventory.quantity.toInt()} ${inventory.unit}",
            location = inventory.locationNote
        )
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    val savedStateHandle = extras.createSavedStateHandle()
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
                    return GroupCabinetViewModel(repository, savedStateHandle) as T
                }
            }
        }
    }
}
