package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.DatabaseSeeder
import com.superkent.familydrugcabinet.data.local.dao.GroupSummary
import com.superkent.familydrugcabinet.data.local.entity.CabinetEntity
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import com.superkent.familydrugcabinet.ui.components.CabinetSummary
import com.superkent.familydrugcabinet.ui.components.MedicineGroupUi
import com.superkent.familydrugcabinet.ui.components.SearchResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.DelicateCoroutinesApi

/**
 * Filter options for medicine groups
 */
enum class GroupFilter {
    ALL,
    ADULTS,
    CHILDREN,
    EXPIRING_SOON,
    OTC,
    PRESCRIPTION
}

/**
 * UI State for Cabinet Home Screen
 */
data class CabinetUiState(
    val isLoading: Boolean = true,
    val summary: CabinetSummary = CabinetSummary(0, 0, 0),
    val groups: List<MedicineGroupUi> = emptyList(),
    val filteredGroups: List<MedicineGroupUi> = emptyList(),
    val selectedFilter: GroupFilter = GroupFilter.ALL,
    val searchQuery: String = "",
    val hasExpiredMedicines: Boolean = false,
    val hasExpiringSoonMedicines: Boolean = false,
    // Cabinet selector
    val cabinets: List<CabinetEntity> = emptyList(),
    val selectedCabinetId: Long? = null // null = Tất cả tủ
)

/**
 * ViewModel for Cabinet Home Screen
 */
class CabinetViewModel(
    private val repository: MedicineRepository,
    private val settingsStore: com.superkent.familydrugcabinet.data.SettingsStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(CabinetUiState())
    val uiState: StateFlow<CabinetUiState> = _uiState.asStateFlow()
    
    // Search results for SearchDialog
    private val _searchResults = MutableStateFlow<List<SearchResult>>(emptyList())
    val searchResults: StateFlow<List<SearchResult>> = _searchResults.asStateFlow()

    init {
        loadData()
        loadSavedPreferences()
    }
    
    private fun loadSavedPreferences() {
        // Load saved cabinet selection
        viewModelScope.launch {
            settingsStore.selectedCabinetId.collect { cabinetId ->
                _uiState.update { it.copy(selectedCabinetId = cabinetId) }
            }
        }
        
        // Load saved filter
        viewModelScope.launch {
            settingsStore.selectedFilter.collect { filterName ->
                val filter = try { 
                    GroupFilter.valueOf(filterName) 
                } catch (e: Exception) { 
                    GroupFilter.ALL 
                }
                _uiState.update { state ->
                    state.copy(
                        selectedFilter = filter,
                        filteredGroups = applyFilter(state.groups, filter, state.searchQuery)
                    )
                }
            }
        }
    }

    private fun loadData() {
        // Load cabinets
        viewModelScope.launch {
            repository.getAllCabinets().collect { cabinets ->
                _uiState.update { it.copy(cabinets = cabinets) }
            }
        }
        
        viewModelScope.launch {
            // Combine group summaries with inventory counts
            combine(
                repository.getGroupSummaries(),
                repository.getTotalCount(),
                repository.getExpiredCount(),
                repository.getExpiringSoonCount()
            ) { groupSummaries, total, expired, expiringSoon ->
                val groups = groupSummaries.map { it.toUi() }
                val summary = CabinetSummary(
                    totalMedicines = total,
                    expiringSoonCount = expiringSoon,
                    expiredCount = expired
                )
                
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        summary = summary,
                        groups = groups,
                        filteredGroups = applyFilter(groups, state.selectedFilter, state.searchQuery),
                        hasExpiredMedicines = expired > 0,
                        hasExpiringSoonMedicines = expiringSoon > 0
                    )
                }
            }.collect()
        }
    }

    fun onCabinetChange(cabinetId: Long?) {
        _uiState.update { state ->
            state.copy(selectedCabinetId = cabinetId)
        }
        // Persist selection
        viewModelScope.launch {
            settingsStore.setSelectedCabinetId(cabinetId)
        }
    }

    fun onFilterChange(filter: GroupFilter) {
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                filteredGroups = applyFilter(state.groups, filter, state.searchQuery)
            )
        }
        // Persist selection
        viewModelScope.launch {
            settingsStore.setSelectedFilter(filter.name)
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredGroups = applyFilter(state.groups, state.selectedFilter, query)
            )
        }
        
        // Search in inventory when query is provided
        if (query.isBlank()) {
            _searchResults.value = emptyList()
        } else {
            viewModelScope.launch {
                repository.getAllInventory().collect { items ->
                    val filtered = items.filter { item ->
                        item.medicineName.contains(query, ignoreCase = true) ||
                        item.groupLabel?.contains(query, ignoreCase = true) == true ||
                        item.activeIngredient?.contains(query, ignoreCase = true) == true
                    }
                    _searchResults.value = filtered.map { item ->
                        SearchResult(
                            inventoryId = item.inventory.id,
                            name = item.medicineName,
                            activeIngredient = item.activeIngredient,
                            groupName = item.groupLabel ?: "Khác",
                            quantity = item.inventory.quantity,
                            unit = item.inventory.unit
                        )
                    }
                }
            }
        }
    }

    private fun applyFilter(
        groups: List<MedicineGroupUi>,
        filter: GroupFilter,
        query: String
    ): List<MedicineGroupUi> {
        var filtered = groups
        
        // Apply category filter
        filtered = when (filter) {
            GroupFilter.ALL -> filtered
            GroupFilter.CHILDREN -> filtered.filter { it.id == "kids" }
            GroupFilter.ADULTS -> filtered.filter { it.id != "kids" }
            GroupFilter.EXPIRING_SOON -> filtered.filter { it.expiringSoonCount > 0 || it.expiredCount > 0 }
            GroupFilter.OTC -> filtered // OTC filter - show all non-prescription groups
            GroupFilter.PRESCRIPTION -> filtered.filter { it.id == "antibiotic" || it.id == "blood_pressure" }
        }
        
        // Apply search filter
        if (query.isNotBlank()) {
            filtered = filtered.filter { 
                it.label.contains(query, ignoreCase = true) 
            }
        }
        
        return filtered
    }

    private fun GroupSummary.toUi(): MedicineGroupUi {
        return MedicineGroupUi(
            id = id,
            label = label,
            iconKey = iconKey,
            colorKey = colorKey,
            totalCount = totalCount,
            expiringSoonCount = expiringSoonCount,
            expiredCount = expiredCount
        )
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
                    
                    val settingsStore = com.superkent.familydrugcabinet.data.SettingsStore.getInstance(context)
                    
                    // Seed database on first run
                    val seeder = DatabaseSeeder.getInstance(context)
                    @OptIn(DelicateCoroutinesApi::class)
                    kotlinx.coroutines.GlobalScope.launch {
                        seeder.seedIfEmpty()
                    }
                    
                    return CabinetViewModel(repository, settingsStore) as T
                }
            }
        }
    }
}
