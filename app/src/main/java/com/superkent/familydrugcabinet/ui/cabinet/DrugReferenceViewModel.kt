package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * UI State for Drug Reference Screen
 */
data class DrugReferenceUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedClass: String? = null,
    val therapeuticClasses: List<String> = emptyList(),
    val monographs: List<DrugMonographEntity> = emptyList(),
    val filteredMonographs: List<DrugMonographEntity> = emptyList()
)

/**
 * ViewModel for Drug Reference Screen
 */
class DrugReferenceViewModel(
    private val repository: MedicineRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DrugReferenceUiState())
    val uiState: StateFlow<DrugReferenceUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getAllTherapeuticClasses().collect { classes ->
                _uiState.update { it.copy(therapeuticClasses = classes) }
            }
        }

        viewModelScope.launch {
            repository.searchDrugMonographs("").collect { monographs ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        monographs = monographs,
                        filteredMonographs = applyFilters(monographs, state.searchQuery, state.selectedClass)
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredMonographs = applyFilters(state.monographs, query, state.selectedClass)
            )
        }
    }

    fun onClassFilterChange(therapeuticClass: String?) {
        _uiState.update { state ->
            state.copy(
                selectedClass = if (state.selectedClass == therapeuticClass) null else therapeuticClass,
                filteredMonographs = applyFilters(
                    state.monographs, 
                    state.searchQuery, 
                    if (state.selectedClass == therapeuticClass) null else therapeuticClass
                )
            )
        }
    }

    private fun applyFilters(
        monographs: List<DrugMonographEntity>,
        query: String,
        therapeuticClass: String?
    ): List<DrugMonographEntity> {
        var filtered = monographs
        
        if (query.isNotBlank()) {
            filtered = filtered.filter {
                it.activeIngredient.contains(query, ignoreCase = true) ||
                it.indicationsSummary.contains(query, ignoreCase = true) ||
                it.tags?.contains(query, ignoreCase = true) == true
            }
        }
        
        if (therapeuticClass != null) {
            filtered = filtered.filter { it.therapeuticClass == therapeuticClass }
        }
        
        return filtered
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
                    return DrugReferenceViewModel(repository) as T
                }
            }
        }
    }
}

/**
 * UI State for Drug Monograph Detail Screen
 */
data class DrugMonographDetailUiState(
    val isLoading: Boolean = true,
    val monograph: DrugMonographEntity? = null,
    val notFound: Boolean = false
)

/**
 * ViewModel for Drug Monograph Detail Screen
 */
class DrugMonographDetailViewModel(
    private val repository: MedicineRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val monographId: Long = savedStateHandle.get<Long>("monographId") ?: 0L
    
    private val _uiState = MutableStateFlow(DrugMonographDetailUiState())
    val uiState: StateFlow<DrugMonographDetailUiState> = _uiState.asStateFlow()

    init {
        loadMonograph()
    }

    private fun loadMonograph() {
        viewModelScope.launch {
            repository.getMonograph(monographId).collect { monograph ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        monograph = monograph,
                        notFound = monograph == null
                    )
                }
            }
        }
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
                    return DrugMonographDetailViewModel(repository, savedStateHandle) as T
                }
            }
        }
    }
}
