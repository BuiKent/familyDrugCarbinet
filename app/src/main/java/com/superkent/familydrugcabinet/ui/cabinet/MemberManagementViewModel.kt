package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MemberManagementUiState(
    val members: List<MemberEntity> = emptyList(),
    val isEditing: Boolean = false,
    val selectedMember: MemberEntity? = null, // null means adding new member
    
    // Form fields
    val name: String = "",
    val birthYear: String = "",
    val weight: String = "",
    val allergies: String = "",
    val conditions: String = "",
    val notes: String = "",
    val isPregnant: Boolean = false,
    val isBreastfeeding: Boolean = false,
    
    @param:StringRes val nameErrorResId: Int? = null,
    val isSaving: Boolean = false
)

class MemberManagementViewModel(
    private val database: AppDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MemberManagementUiState())
    val uiState: StateFlow<MemberManagementUiState> = _uiState.asStateFlow()

    init {
        loadMembers()
    }

    private fun loadMembers() {
        viewModelScope.launch {
            database.memberDao().getAllMembers().collect { members ->
                _uiState.update { it.copy(members = members) }
            }
        }
    }

    fun startAddMember() {
        _uiState.update { 
            it.copy(
                isEditing = true,
                selectedMember = null,
                name = "",
                birthYear = "",
                weight = "",
                allergies = "",
                conditions = "",
                notes = "",
                isPregnant = false,
                isBreastfeeding = false,
                nameErrorResId = null
            )
        }
    }

    fun startEditMember(member: MemberEntity) {
        _uiState.update { 
            it.copy(
                isEditing = true,
                selectedMember = member,
                name = member.name,
                birthYear = member.yearOfBirth?.toString() ?: "",
                weight = member.weightKg?.toString() ?: "",
                allergies = member.allergies ?: "",
                conditions = member.chronicConditions ?: "",
                notes = member.notes ?: "",
                isPregnant = member.isPregnant ?: false,
                isBreastfeeding = member.isBreastfeeding ?: false,
                nameErrorResId = null
            )
        }
    }

    fun cancelEdit() {
        _uiState.update { it.copy(isEditing = false) }
    }

    fun updateName(value: String) {
        _uiState.update { it.copy(name = value, nameErrorResId = null) }
    }

    fun updateBirthYear(value: String) {
        // Only allow numeric input
        if (value.all { it.isDigit() }) {
            _uiState.update { it.copy(birthYear = value) }
        }
    }

    fun updateWeight(value: String) {
        // Allow numeric and one decimal point
        if (value.matches(Regex("^\\d*\\.?\\d*$"))) {
            _uiState.update { it.copy(weight = value) }
        }
    }

    fun updateAllergies(value: String) {
        _uiState.update { it.copy(allergies = value) }
    }

    fun updateConditions(value: String) {
        _uiState.update { it.copy(conditions = value) }
    }

    fun updateNotes(value: String) {
        _uiState.update { it.copy(notes = value) }
    }
    
    fun updatePregnant(value: Boolean) {
        _uiState.update { it.copy(isPregnant = value) }
    }
    
    fun updateBreastfeeding(value: Boolean) {
        _uiState.update { it.copy(isBreastfeeding = value) }
    }

    fun saveMember() {
        val state = uiState.value
        
        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameErrorResId = R.string.error_name_required) }
            return
        }

        _uiState.update { it.copy(isSaving = true) }

        viewModelScope.launch {
            try {
                val member = MemberEntity(
                    id = state.selectedMember?.id ?: 0,
                    name = state.name.trim(),
                    yearOfBirth = state.birthYear.toIntOrNull(),
                    weightKg = state.weight.toFloatOrNull(),
                    allergies = state.allergies.ifBlank { null },
                    chronicConditions = state.conditions.ifBlank { null },
                    notes = state.notes.ifBlank { null },
                    isPregnant = state.isPregnant,
                    isBreastfeeding = state.isBreastfeeding
                )

                database.memberDao().upsert(member)
                _uiState.update { it.copy(isSaving = false, isEditing = false) }
            } catch (e: Exception) {
                // Handle error if needed
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteMember(member: MemberEntity) {
        viewModelScope.launch {
            database.memberDao().delete(member)
        }
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val database = AppDatabase.getInstance(context)
                    return MemberManagementViewModel(database) as T
                }
            }
        }
    }
}
