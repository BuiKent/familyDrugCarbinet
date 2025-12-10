package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.MedicineEntity
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Data class for cabinet medicine search result with inventory info
 */
data class CabinetMedicineResult(
    val medicineId: Long,
    val name: String,
    val activeIngredient: String?,
    val groupName: String,
    val form: String
)

/**
 * UI State for Unified Search Screen
 */
data class UnifiedSearchUiState(
    val isLoading: Boolean = false,
    val searchQuery: String = "",
    val cabinetResults: List<CabinetMedicineResult> = emptyList(),
    val monographResults: List<DrugMonographEntity> = emptyList(),
    val hasSearched: Boolean = false
)

/**
 * ViewModel for Unified Search Screen
 * Combines cabinet medicine search and drug reference search
 */
@OptIn(FlowPreview::class)
class UnifiedSearchViewModel(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnifiedSearchUiState())
    val uiState: StateFlow<UnifiedSearchUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        // Debounce search to avoid too many queries
        viewModelScope.launch {
            _searchQuery
                .debounce(300)
                .distinctUntilChanged()
                .collect { query ->
                    if (query.isBlank()) {
                        _uiState.update { 
                            it.copy(
                                isLoading = false,
                                cabinetResults = emptyList(),
                                monographResults = emptyList(),
                                hasSearched = false
                            )
                        }
                    } else {
                        performSearch(query)
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query, isLoading = query.isNotBlank()) }
        _searchQuery.value = query
    }

    private suspend fun performSearch(query: String) {
        // Search in cabinet medicines
        val cabinetFlow = repository.searchMedicines(query)
        
        // Search in drug monographs
        val monographFlow = repository.searchDrugMonographs(query)
        
        // Combine both flows
        combine(cabinetFlow, monographFlow) { medicines, monographs ->
            Pair(medicines, monographs)
        }.collect { (medicines, monographs) ->
            val cabinetResults = medicines.map { medicine ->
                CabinetMedicineResult(
                    medicineId = medicine.id,
                    name = medicine.name,
                    activeIngredient = null, // MedicineEntity doesn't have this field
                    groupName = medicine.groupId,
                    form = medicine.form
                )
            }
            
            _uiState.update { 
                it.copy(
                    isLoading = false,
                    cabinetResults = cabinetResults,
                    monographResults = monographs,
                    hasSearched = true
                )
            }
        }
    }

    fun clearSearch() {
        _uiState.update { 
            UnifiedSearchUiState()
        }
        _searchQuery.value = ""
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
                    return UnifiedSearchViewModel(repository) as T
                }
            }
        }
    }
}
