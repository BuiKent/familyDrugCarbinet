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
import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.DrugInteractionEntity
import com.superkent.familydrugcabinet.data.local.entity.MedicineEntity
import com.superkent.familydrugcabinet.data.local.entity.UsageActionType
import com.superkent.familydrugcabinet.data.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import com.superkent.familydrugcabinet.presentation.cabinet.ExpiryStatus
import com.superkent.familydrugcabinet.ui.components.calculateExpiryStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * UI State for Medicine Detail Screen
 */
data class MedicineDetailUiState(
    val isLoading: Boolean = true,
    val medicineId: Long = 0,
    val realMedicineId: Long = 0,
    val name: String = "",
    val brandName: String? = null,
    val form: String = "",
    val strength: String? = null,
    val groupLabel: String = "",
    val groupColorKey: String = "teal",
    val isPrescription: Boolean = false,
    val isForChildren: Boolean = false,
    val notes: String? = null,
    
    // Inventory info
    val quantity: Float = 0f,
    val unit: String = "",
    val expiryDate: LocalDate? = null,
    val expiryDisplay: String = "",
    val expiryStatus: ExpiryStatus = ExpiryStatus.OK,
    val locationNote: String? = null,
    val cabinetName: String = "",
    val ownerName: String? = null,
    
    // Drug monograph
    val activeIngredient: String? = null,
    val therapeuticClass: String? = null,
    val indicationsSummary: String? = null,
    val safetySummary: String? = null,
    val commonSideEffects: String? = null,
    val specialWarnings: String? = null,
    
    // Safety warnings for family members
    val members: List<com.superkent.familydrugcabinet.data.local.entity.MemberEntity> = emptyList(),
    val drugMonograph: DrugMonographEntity? = null,
    val safetyWarnings: List<com.superkent.familydrugcabinet.util.SafetyWarning> = emptyList(),
    val hasHighSeverityWarning: Boolean = false,
    
    // Drug interactions
    val drugInteractions: List<DrugInteractionEntity> = emptyList(),

    val notFound: Boolean = false
)

/**
 * ViewModel for Medicine Detail Screen
 */
class MedicineDetailViewModel(
    private val repository: MedicineRepository,
    private val savedStateHandle: SavedStateHandle,
    private val database: AppDatabase
) : ViewModel() {

    private val inventoryId: Long = savedStateHandle.get<Long>("inventoryId") ?: 0L
    
    private val _uiState = MutableStateFlow(MedicineDetailUiState(medicineId = inventoryId))
    val uiState: StateFlow<MedicineDetailUiState> = _uiState.asStateFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Get inventory with medicine details
            database.inventoryDao().getInventoryForMedicine(inventoryId).collect { items ->
                if (items.isEmpty()) {
                    _uiState.update { it.copy(isLoading = false, notFound = true) }
                    return@collect
                }
                
                val item = items.first()
                val medicine = database.medicineDao().getMedicine(item.inventory.medicineId).firstOrNull()
                val monograph = medicine?.monographId?.let { 
                    database.drugMonographDao().getMonograph(it).firstOrNull()
                }
                val group = medicine?.groupId?.let {
                    database.medicineGroupDao().getGroup(it).firstOrNull()
                }
                
                val expiryDate = item.inventory.expiryDate
                val expiryStatus = calculateExpiryStatus(expiryDate)
                
                // Check safety warnings for owner member or all members
                val allWarnings = mutableListOf<com.superkent.familydrugcabinet.util.SafetyWarning>()
                var ownerName: String? = null
                
                if (item.inventory.ownerMemberId != null) {
                    // Check warnings for specific owner
                    val owner = database.memberDao().getMember(item.inventory.ownerMemberId).firstOrNull()
                    ownerName = owner?.name
                    if (owner != null) {
                        allWarnings.addAll(
                            com.superkent.familydrugcabinet.util.AllergyWarningHelper.checkSafetyWarnings(
                                owner, monograph, monograph?.activeIngredient
                            )
                        )
                    }
                } else {
                    // Check warnings for all family members
                    val members = database.memberDao().getAllMembers().firstOrNull() ?: emptyList()
                    for (member in members) {
                        val memberWarnings = com.superkent.familydrugcabinet.util.AllergyWarningHelper.checkSafetyWarnings(
                            member, monograph, monograph?.activeIngredient
                        )
                        allWarnings.addAll(memberWarnings)
                    }
                }

                // Determine members list for UI
                val uiMembers = if (item.inventory.ownerMemberId != null) {
                    val owner = database.memberDao().getMember(item.inventory.ownerMemberId).firstOrNull()
                    if (owner != null) listOf(owner) else emptyList()
                } else {
                    database.memberDao().getAllMembers().firstOrNull() ?: emptyList()
                }
                
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        medicineId = inventoryId, // Inventory ID
                        realMedicineId = item.inventory.medicineId, // Medicine ID
                        name = item.medicineName,
                        brandName = medicine?.brandName,
                        form = item.form,
                        strength = item.strength,
                        groupLabel = group?.label ?: item.groupLabel ?: "",
                        groupColorKey = group?.colorKey ?: item.colorKey ?: "teal",
                        isPrescription = medicine?.isPrescription ?: false,
                        isForChildren = medicine?.isForChildren ?: false,
                        notes = medicine?.notes,
                        quantity = item.inventory.quantity,
                        unit = item.inventory.unit,
                        expiryDate = expiryDate,
                        expiryDisplay = expiryDate?.format(dateFormatter) ?: "-",
                        expiryStatus = expiryStatus,
                        locationNote = item.inventory.locationNote,
                        ownerName = ownerName,
                        activeIngredient = monograph?.activeIngredient,
                        therapeuticClass = monograph?.therapeuticClass,
                        indicationsSummary = monograph?.indicationsSummary,
                        safetySummary = monograph?.safetySummary,
                        commonSideEffects = monograph?.commonSideEffects,
                        specialWarnings = monograph?.specialWarnings,
                        safetyWarnings = allWarnings.distinctBy { "${it.messageResId}:${it.messageArgs}" },
                        hasHighSeverityWarning = com.superkent.familydrugcabinet.util.AllergyWarningHelper.hasHighSeverityWarning(allWarnings),
                        members = uiMembers,
                        drugMonograph = monograph,
                        drugInteractions = emptyList() // Will be updated asynchronously if needed
                    )
                }

                // Check for drug interactions if active ingredient exists
                monograph?.activeIngredient?.let { currentIngredient ->
                    launch {
                        try {
                            val allItems = database.inventoryDao().getAllInventoryWithMedicine().first()
                            val otherIngredients = allItems
                                .filter { it.inventory.medicineId != item.inventory.medicineId }
                                .mapNotNull { it.activeIngredient }
                                .distinct()
                            
                            if (otherIngredients.isNotEmpty()) {
                                val allIngredientsToCheck = (otherIngredients + currentIngredient).distinct()
                                val foundInteractions = com.superkent.familydrugcabinet.util.DrugInteractionHelper.checkInteractions(
                                    allIngredientsToCheck,
                                    database.drugInteractionDao()
                                )
                                // Filter for interactions involving CURRENT medicine
                                val relevantInteractions = foundInteractions.filter { 
                                    it.drugA.equals(currentIngredient, ignoreCase = true) || 
                                    it.drugB.equals(currentIngredient, ignoreCase = true)
                                }
                                
                                if (relevantInteractions.isNotEmpty()) {
                                    _uiState.update { it.copy(drugInteractions = relevantInteractions) }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
            }
        }
    }

    suspend fun checkDoseSafety(memberId: Long?, amount: Float): com.superkent.familydrugcabinet.util.DoseSafetyChecker.SafetyCheckResult {
        val member = memberId?.let { id -> uiState.value.members.find { it.id == id } }
        val monograph = uiState.value.drugMonograph
        // If monograph missing, returns empty result (safe)
        
        val logs = if (memberId != null) {
            val since = java.time.LocalDateTime.now().minusHours(24)
            repository.getMemberLogsForMedicine(
                medicineId = uiState.value.realMedicineId,
                memberId = memberId,
                since = since
            )
        } else {
            emptyList()
        }
        
        return com.superkent.familydrugcabinet.util.DoseSafetyChecker.checkDoseSafety(
            member, monograph, amount, logs
        )
    }

    fun logUsageDose(amount: Float, memberId: Long?, notes: String? = null) {
        viewModelScope.launch {
            val realMedicineId = uiState.value.realMedicineId
            if (realMedicineId == 0L) return@launch

            repository.logUsage(
                medicineId = realMedicineId,
                memberId = memberId,
                action = UsageActionType.TOOK_DOSE,
                amount = -amount,
                unit = _uiState.value.unit,
                note = notes
            )
            // Update quantity
            val newQuantity = (_uiState.value.quantity - amount).coerceAtLeast(0f)
            repository.updateQuantity(inventoryId, newQuantity)
            _uiState.update { it.copy(quantity = newQuantity) }
        }
    }
    
    fun addStock(amount: Float) {
        viewModelScope.launch {
            val realMedicineId = uiState.value.realMedicineId
            val medIdToLog = if (realMedicineId > 0) realMedicineId else inventoryId // Fallback if 0 for some reason

            repository.logUsage(
                medicineId = medIdToLog,
                memberId = null,
                action = UsageActionType.ADDED_STOCK,
                amount = amount,
                unit = _uiState.value.unit,
                note = "ADDED_STOCK"
            )
            // Update quantity
            val newQuantity = _uiState.value.quantity + amount
            repository.updateQuantity(inventoryId, newQuantity)
            _uiState.update { it.copy(quantity = newQuantity) }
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
                    return MedicineDetailViewModel(repository, savedStateHandle, database) as T
                }
            }
        }
    }
}
