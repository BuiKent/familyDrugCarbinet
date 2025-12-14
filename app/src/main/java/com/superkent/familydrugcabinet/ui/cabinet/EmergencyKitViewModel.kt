package com.superkent.familydrugcabinet.ui.cabinet

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.PresetKitData
import com.superkent.familydrugcabinet.data.local.entity.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class EmergencyKitUiState(
    val kits: List<EmergencyKitEntity> = emptyList(),
    val isLoading: Boolean = true,
    val showCreateDialog: Boolean = false,
    val selectedKitForItems: EmergencyKitEntity? = null,
    val kitItems: List<KitItemEntity> = emptyList(),
    val errorMessage: String? = null
)

@SuppressLint("StaticFieldLeak")
class EmergencyKitViewModel(
    private val database: AppDatabase,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmergencyKitUiState())
    val uiState: StateFlow<EmergencyKitUiState> = _uiState.asStateFlow()

    private val dao = database.emergencyKitDao()

    init {
        loadKits()
    }

    private fun loadKits() {
        viewModelScope.launch {
            dao.getAllKits().collect { kits ->
                _uiState.update { it.copy(kits = kits, isLoading = false) }
            }
        }
    }

    fun showCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = true) }
    }

    fun hideCreateDialog() {
        _uiState.update { it.copy(showCreateDialog = false) }
    }

    fun createKit(name: String, type: KitType) {
        viewModelScope.launch {
            val info = PresetKitData.getKitTypeInfo(type)
            val kit = EmergencyKitEntity(
                name = name,
                type = type,
                iconEmoji = info.emoji,
                createdAt = LocalDateTime.now()
            )
            val kitId = dao.upsertKit(kit)

            // Add preset items - resolve resource IDs to strings
            val suggestedItemResIds = PresetKitData.getSuggestedItems(type)
            val items = suggestedItemResIds.map { resId ->
                KitItemEntity(
                    kitId = kitId,
                    categoryLabel = context.getString(resId)
                )
            }
            if (items.isNotEmpty()) {
                dao.upsertItems(items)
            }

            _uiState.update { it.copy(showCreateDialog = false) }
        }
    }

    fun selectKit(kit: EmergencyKitEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedKitForItems = kit) }
            dao.getKitItems(kit.id).collect { items ->
                _uiState.update { it.copy(kitItems = items) }
            }
        }
    }

    fun clearSelectedKit() {
        _uiState.update { it.copy(selectedKitForItems = null, kitItems = emptyList()) }
    }

    fun toggleItemChecked(item: KitItemEntity) {
        viewModelScope.launch {
            dao.updateItemChecked(item.id, !item.isChecked)
        }
    }

    fun addCustomItem(label: String) {
        val kit = _uiState.value.selectedKitForItems ?: return
        viewModelScope.launch {
            dao.upsertItem(
                KitItemEntity(
                    kitId = kit.id,
                    categoryLabel = label
                )
            )
        }
    }

    fun deleteItem(item: KitItemEntity) {
        viewModelScope.launch {
            dao.deleteItem(item)
        }
    }

    fun deleteKit(kit: EmergencyKitEntity) {
        viewModelScope.launch {
            dao.deleteKit(kit)
            _uiState.update { it.copy(selectedKitForItems = null, kitItems = emptyList()) }
        }
    }

    fun markKitAsChecked(kit: EmergencyKitEntity) {
        viewModelScope.launch {
            dao.updateLastChecked(kit.id, LocalDateTime.now())
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    return EmergencyKitViewModel(database, context.applicationContext) as T
                }
            }
        }
    }
}
