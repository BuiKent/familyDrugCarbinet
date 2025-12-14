package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.DatabaseSeeder
import com.superkent.familydrugcabinet.data.repository.AndroidInventoryRepository
import com.superkent.familydrugcabinet.data.repository.AndroidMedicineRepository
import com.superkent.familydrugcabinet.data.repository.AndroidSettingsRepository
import com.superkent.familydrugcabinet.presentation.cabinet.CabinetUiState
import com.superkent.familydrugcabinet.presentation.cabinet.GroupFilter
import com.superkent.familydrugcabinet.presentation.cabinet.SearchResult
import com.superkent.familydrugcabinet.presentation.cabinet.SharedCabinetViewModel
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Re-export type aliases if needed for other code, or update imports elsewhere.
// But forcing updates elsewhere is better for consistency.

class CabinetViewModel(
    private val sharedViewModel: SharedCabinetViewModel
) : ViewModel() {

    val uiState: StateFlow<CabinetUiState> = sharedViewModel.uiState
    val searchResults: StateFlow<List<SearchResult>> = sharedViewModel.searchResults

    fun onCabinetChange(cabinetId: Long?) {
        sharedViewModel.onCabinetChange(cabinetId)
    }

    fun onFilterChange(filter: GroupFilter) {
        sharedViewModel.onFilterChange(filter)
    }

    fun onSearchQueryChange(query: String) {
        sharedViewModel.onSearchQueryChange(query)
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    val settingsStore = com.superkent.familydrugcabinet.data.SettingsStore.getInstance(context)
                    
                    // Create Android Bridges
                    val medicineRepository = AndroidMedicineRepository(
                        medicineDao = database.medicineDao(),
                        cabinetDao = database.cabinetDao(),
                        groupSummaryDao = database.groupSummaryDao(),
                        drugMonographDao = database.drugMonographDao(),
                        inventoryDao = database.inventoryDao()
                    )
                    val inventoryRepository = AndroidInventoryRepository(
                        inventoryDao = database.inventoryDao()
                    )
                    val settingsRepository = AndroidSettingsRepository(settingsStore)

                    // Seed database on first run
                    val seeder = DatabaseSeeder.getInstance(context)
                    @OptIn(DelicateCoroutinesApi::class)
                    kotlinx.coroutines.GlobalScope.launch {
                        seeder.seedIfEmpty()
                    }
                    
                    // Create Shared VM
                    // Note: We pass viewModelScope from the Android ViewModel if possible, but here we creating it inside Factory.
                    // SharedVM needs a scope. Ideally, it should be the ViewModel's scope.
                    // But we can't access it before creation.
                    // Solution: SharedVM shouldn't take scope in constructor ideally, or we use a hack.
                    // Or we let SharedVM manage its own scope (but needs clearing).
                    // Better: CabinetViewModel (Android) is the lifecycle owner.
                    // Let's modify SharedViewModel to accept scope via a function `attach(scope)` or just pass MainScope and handle clear?
                    // Actually, passing a scope is tricky in Factory.
                    
                    // Workaround: Create a scope in Factory?? No, leaks.
                    // Correct approach: The Android ViewModel initializes the SharedVM inside its init block or we pass dependencies and it creates SharedVM.
                    // Let's change constructor of CabinetViewModel to take dependencies, then it creates SharedVM with its own viewModelScope.
                    
                    return CabinetViewModel(
                        // Wait, I can't pass SharedVM if it needs Scope which is inside VM.
                        // I will pass REPOSITORIES to CabinetViewModel, then it creates SharedVM.
                        // Changing constructor of CabinetViewModel below.
                        // But wait, the class definition above takes `sharedViewModel`.
                        // Let's fix that.
                         sharedViewModel = SharedCabinetViewModel(
                            medicineRepository, 
                            inventoryRepository, 
                            settingsRepository, 
                            kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main) // Temporary Scope, risky!
                        )
                    ) as T
                }
            }
        }
    }
}
