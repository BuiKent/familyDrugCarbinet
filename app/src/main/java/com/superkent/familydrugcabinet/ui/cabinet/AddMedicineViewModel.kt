package com.superkent.familydrugcabinet.ui.cabinet

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.*
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Steps in Add Medicine flow
 */
enum class AddMedicineStep {
    SELECT_GROUP,      // Step 1: Select medicine group
    SELECT_MONOGRAPH,  // Step 2: Select from drug reference or manual
    MEDICINE_INFO,     // Step 3: Enter medicine details
    INVENTORY_INFO     // Step 4: Enter inventory (quantity, expiry, location)
}

/**
 * UI State for Add Medicine Screen
 */
data class AddMedicineUiState(
    val currentStep: AddMedicineStep = AddMedicineStep.SELECT_GROUP,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null,
    
    // Step 1: Groups
    val groups: List<MedicineGroupEntity> = emptyList(),
    val selectedGroup: MedicineGroupEntity? = null,
    
    // Step 2: Monograph
    val monographs: List<DrugMonographEntity> = emptyList(),
    val selectedMonograph: DrugMonographEntity? = null,
    val isManualEntry: Boolean = true,
    val monographSearchQuery: String = "",
    
    // Step 3: Medicine Info
    val medicineName: String = "",
    val brandName: String = "",
    val form: String = "Viên nén",
    val strength: String = "",
    val isPrescription: Boolean = false,
    val isForChildren: Boolean = false,
    val notes: String = "",
    
    // Step 4: Inventory Info
    val cabinets: List<CabinetEntity> = emptyList(),
    val selectedCabinet: CabinetEntity? = null,
    val members: List<MemberEntity> = emptyList(),
    val selectedMember: MemberEntity? = null,
    val quantity: String = "",
    val unit: String = "viên",
    val expiryDate: LocalDate? = null,
    val locationNote: String = "",
    
    // Duplicate warning
    val showDuplicateWarning: Boolean = false,
    val duplicateMedicines: List<String> = emptyList()
) {
    val canGoNext: Boolean
        get() = when (currentStep) {
            AddMedicineStep.SELECT_GROUP -> selectedGroup != null
            AddMedicineStep.SELECT_MONOGRAPH -> selectedMonograph != null || isManualEntry
            AddMedicineStep.MEDICINE_INFO -> medicineName.isNotBlank() && form.isNotBlank()
            AddMedicineStep.INVENTORY_INFO -> selectedCabinet != null && quantity.isNotBlank()
        }
    
    val stepProgress: Float
        get() = when (currentStep) {
            AddMedicineStep.SELECT_GROUP -> 0.25f
            AddMedicineStep.SELECT_MONOGRAPH -> 0.5f
            AddMedicineStep.MEDICINE_INFO -> 0.75f
            AddMedicineStep.INVENTORY_INFO -> 1f
        }
}

/**
 * ViewModel for Add Medicine Flow
 */
class AddMedicineViewModel(
    private val repository: MedicineRepository,
    private val database: AppDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddMedicineUiState())
    val uiState: StateFlow<AddMedicineUiState> = _uiState.asStateFlow()

    val formOptions = listOf("Viên nén", "Viên nang", "Viên sủi", "Siro", "Gói bột", "Thuốc mỡ", "Thuốc nhỏ", "Ống tiêm", "Khác")
    val unitOptions = listOf("viên", "gói", "ml", "ống", "tuýp", "chai", "hộp")

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            combine(
                repository.getAllGroups(),
                repository.getAllCabinets(),
                repository.getAllMembers()
            ) { groups, cabinets, members ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        groups = groups,
                        cabinets = cabinets,
                        selectedCabinet = cabinets.firstOrNull { it.isDefault } ?: cabinets.firstOrNull(),
                        members = members
                    )
                }
            }.collect()
        }
    }

    // Navigation
    fun goToNextStep() {
        _uiState.update { state ->
            val nextStep = when (state.currentStep) {
                AddMedicineStep.SELECT_GROUP -> AddMedicineStep.MEDICINE_INFO // Skip Step 2
                AddMedicineStep.SELECT_MONOGRAPH -> AddMedicineStep.MEDICINE_INFO
                AddMedicineStep.MEDICINE_INFO -> AddMedicineStep.INVENTORY_INFO
                AddMedicineStep.INVENTORY_INFO -> AddMedicineStep.INVENTORY_INFO
            }
            state.copy(currentStep = nextStep, isManualEntry = true)
        }
        
        // Load monographs when entering step 2
        if (_uiState.value.currentStep == AddMedicineStep.SELECT_MONOGRAPH) {
            loadMonographs()
        }
    }

    fun goToPreviousStep() {
        _uiState.update { state ->
            val prevStep = when (state.currentStep) {
                AddMedicineStep.SELECT_GROUP -> AddMedicineStep.SELECT_GROUP
                AddMedicineStep.SELECT_MONOGRAPH -> AddMedicineStep.SELECT_GROUP
                AddMedicineStep.MEDICINE_INFO -> AddMedicineStep.SELECT_GROUP // Skip Step 2
                AddMedicineStep.INVENTORY_INFO -> AddMedicineStep.MEDICINE_INFO
            }
            state.copy(currentStep = prevStep)
        }
    }

    private fun loadMonographs() {
        viewModelScope.launch {
            database.drugMonographDao().searchMonographs("").collect { monographs ->
                _uiState.update { it.copy(monographs = monographs) }
            }
        }
    }

    // Step 1: Group selection
    fun selectGroup(group: MedicineGroupEntity) {
        _uiState.update { it.copy(selectedGroup = group) }
    }

    // Step 2: Monograph selection
    fun selectMonograph(monograph: DrugMonographEntity) {
        viewModelScope.launch {
            // Check for existing medicines with same monograph
            val existingMedicines = database.medicineDao()
                .getMedicinesByMonograph(monograph.id)
            
            if (existingMedicines.isNotEmpty()) {
                // Show duplicate warning
                val duplicateNames = existingMedicines.map { med ->
                    buildString {
                        append(med.name)
                        med.brandName?.let { append(" ($it)") }
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        selectedMonograph = monograph,
                        isManualEntry = false,
                        medicineName = monograph.activeIngredient,
                        form = "Viên nén",
                        showDuplicateWarning = true,
                        duplicateMedicines = duplicateNames
                    )
                }
            } else {
                // No duplicates, proceed normally
                _uiState.update { state ->
                    state.copy(
                        selectedMonograph = monograph,
                        isManualEntry = false,
                        medicineName = monograph.activeIngredient,
                        form = "Viên nén",
                        showDuplicateWarning = false,
                        duplicateMedicines = emptyList()
                    )
                }
            }
        }
    }

    fun dismissDuplicateWarning() {
        _uiState.update { it.copy(showDuplicateWarning = false) }
    }

    fun clearMonographSelection() {
        _uiState.update { state ->
            state.copy(
                selectedMonograph = null,
                showDuplicateWarning = false,
                duplicateMedicines = emptyList()
            )
        }
    }

    fun setManualEntry() {
        _uiState.update { state ->
            state.copy(
                selectedMonograph = null,
                isManualEntry = true
            )
        }
    }

    fun updateMonographSearch(query: String) {
        _uiState.update { it.copy(monographSearchQuery = query) }
    }

    // Step 3: Medicine Info
    fun updateMedicineName(name: String) {
        _uiState.update { it.copy(medicineName = name) }
    }

    fun updateBrandName(brand: String) {
        _uiState.update { it.copy(brandName = brand) }
    }

    fun updateForm(form: String) {
        _uiState.update { it.copy(form = form) }
    }

    fun updateStrength(strength: String) {
        _uiState.update { it.copy(strength = strength) }
    }

    fun updateIsPrescription(isPrescription: Boolean) {
        _uiState.update { it.copy(isPrescription = isPrescription) }
    }

    fun updateIsForChildren(isForChildren: Boolean) {
        _uiState.update { it.copy(isForChildren = isForChildren) }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    // Step 4: Inventory Info
    fun selectCabinet(cabinet: CabinetEntity) {
        _uiState.update { it.copy(selectedCabinet = cabinet) }
    }

    fun selectMember(member: MemberEntity?) {
        _uiState.update { it.copy(selectedMember = member) }
    }

    fun updateQuantity(quantity: String) {
        _uiState.update { it.copy(quantity = quantity.filter { c -> c.isDigit() || c == '.' }) }
    }

    fun updateUnit(unit: String) {
        _uiState.update { it.copy(unit = unit) }
    }

    fun updateExpiryDate(date: LocalDate?) {
        _uiState.update { it.copy(expiryDate = date) }
    }

    fun updateLocationNote(location: String) {
        _uiState.update { it.copy(locationNote = location) }
    }

    // Save
    fun saveMedicine() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            
            try {
                // Create Medicine
                val medicineEntity = MedicineEntity(
                    name = state.medicineName,
                    brandName = state.brandName.ifBlank { null },
                    form = state.form,
                    strength = state.strength.ifBlank { null },
                    groupId = state.selectedGroup!!.id,
                    monographId = state.selectedMonograph?.id,
                    isPrescription = state.isPrescription,
                    isForChildren = state.isForChildren,
                    notes = state.notes.ifBlank { null }
                )
                
                val medicineId = repository.upsertMedicine(medicineEntity)
                
                // Create Inventory Item
                val inventoryEntity = InventoryItemEntity(
                    medicineId = medicineId,
                    cabinetId = state.selectedCabinet!!.id,
                    ownerMemberId = state.selectedMember?.id,
                    quantity = state.quantity.toFloatOrNull() ?: 0f,
                    unit = state.unit,
                    expiryDate = state.expiryDate,
                    locationNote = state.locationNote.ifBlank { null }
                )
                
                repository.upsertInventory(inventoryEntity)
                
                // Log action
                repository.logUsage(
                    medicineId = medicineId,
                    memberId = null,
                    action = UsageActionType.ADDED_STOCK,
                    amount = state.quantity.toFloatOrNull(),
                    unit = state.unit,
                    note = "Thêm thuốc mới"
                )
                
                _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isSaving = false, 
                        errorMessage = "Lỗi khi lưu: ${e.message}"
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
                    return AddMedicineViewModel(repository, database) as T
                }
            }
        }
    }
}
