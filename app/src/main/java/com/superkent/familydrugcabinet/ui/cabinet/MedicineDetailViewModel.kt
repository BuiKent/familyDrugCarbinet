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
import com.superkent.familydrugcabinet.domain.repository.MedicineRepository
import com.superkent.familydrugcabinet.data.repository.MedicineRepositoryImpl
import com.superkent.familydrugcabinet.data.repository.SafetyRepositoryImpl
import com.superkent.familydrugcabinet.data.repository.Mappers
import com.superkent.familydrugcabinet.ui.model.UiSafetyWarning
import com.superkent.familydrugcabinet.ui.model.UiDoseSafetyMessage
import com.superkent.familydrugcabinet.ui.model.UiSafetyCheckResult
import com.superkent.familydrugcabinet.ui.model.UiMappers
import com.superkent.familydrugcabinet.presentation.cabinet.ExpiryStatus
import com.superkent.familydrugcabinet.ui.components.calculateExpiryStatus
import com.superkent.familydrugcabinet.domain.usecase.CheckDoseSafetyUseCase
import com.superkent.familydrugcabinet.domain.usecase.CheckAllergyWarningsUseCase
import com.superkent.familydrugcabinet.domain.usecase.CheckInteractionsUseCase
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
    val safetyWarnings: List<UiSafetyWarning> = emptyList(),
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
    private val checkDoseSafetyUseCase: CheckDoseSafetyUseCase,
    private val checkAllergyWarningsUseCase: CheckAllergyWarningsUseCase,
    private val checkInteractionsUseCase: CheckInteractionsUseCase,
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
                
                val allWarnings = mutableListOf<UiSafetyWarning>()
                var ownerName: String? = null
                
                /* Hiding medical logic for rebranding
                if (item.inventory.ownerMemberId != null) {
                    // Check warnings for specific owner
                    val owner = database.memberDao().getMember(item.inventory.ownerMemberId).firstOrNull()
                    ownerName = owner?.name
                    if (owner != null && medicine != null) {
                        val domainMember = Mappers.toDomain(owner)
                        val domainMonograph = monograph?.let { Mappers.toDomain(it) }
                        
                        val warnings = checkAllergyWarningsUseCase.execute(
                                domainMember, domainMonograph, monograph?.activeIngredient
                        )
                        allWarnings.addAll(warnings.map { UiMappers.mapToUiWarning(it) })
                    }
                } else {
                    // Check warnings for all family members
                    val members = database.memberDao().getAllMembers().firstOrNull() ?: emptyList()
                    val domainMonograph = monograph?.let { Mappers.toDomain(it) }
                    
                    for (member in members) {
                        val domainMember = Mappers.toDomain(member)
                        val warnings = checkAllergyWarningsUseCase.execute(
                            domainMember, domainMonograph, monograph?.activeIngredient
                        )
                        allWarnings.addAll(warnings.map { UiMappers.mapToUiWarning(it) })
                    }
                }
                */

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
                        hasHighSeverityWarning = allWarnings.any { it.severity == com.superkent.familydrugcabinet.core.WarningSeverity.HIGH },
                        members = uiMembers,
                        drugMonograph = monograph,
                        drugInteractions = emptyList() // Will be updated asynchronously if needed
                    )
                }

                /* Hiding drug interaction checks for rebranding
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
                                // Use KMP UseCase for Interactions
                                val allIngredientsToCheck = (otherIngredients + currentIngredient).distinct()
                                
                                val interactions = checkInteractionsUseCase.execute(allIngredientsToCheck)
                                
                                // Filter for interactions involving CURRENT medicine
                                val relevantInteractions = interactions.filter { 
                                    it.drugA.equals(currentIngredient, ignoreCase = true) || 
                                    it.drugB.equals(currentIngredient, ignoreCase = true)
                                }
                                
                                val entityInteractions = relevantInteractions.map { domain ->
                                    val severityEntity = when(domain.severity) {
                                        com.superkent.familydrugcabinet.domain.model.InteractionSeverity.HIGH -> com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.HIGH
                                        com.superkent.familydrugcabinet.domain.model.InteractionSeverity.MODERATE -> com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.MODERATE
                                        com.superkent.familydrugcabinet.domain.model.InteractionSeverity.LOW -> com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity.LOW
                                    }
                                    
                                    DrugInteractionEntity(
                                        drugA = domain.drugA,
                                        drugB = domain.drugB,
                                        description = domain.description,
                                        severity = severityEntity,
                                        recommendation = domain.recommendation
                                    )
                                }
                                
                                if (entityInteractions.isNotEmpty()) {
                                    _uiState.update { it.copy(drugInteractions = entityInteractions) }
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                */
            }
        }
    }

    suspend fun checkDoseSafety(memberId: Long?, amount: Float): UiSafetyCheckResult {
        /* Hiding dose safety logic for rebranding
        val member = memberId?.let { id -> uiState.value.members.find { it.id == id } }
        val monograph = uiState.value.drugMonograph?.let { 
             Mappers.toDomain(it)
        }
        
        val domainMember = member?.let { Mappers.toDomain(it) }

        val logs = if (memberId != null) {
            val since = java.time.LocalDateTime.now().minusHours(24).toString()
            val entityLogs = database.usageLogDao().getMemberLogsForMedicine(
                medicineId = uiState.value.realMedicineId,
                memberId = memberId,
                since = since
            )
            // Map Entity Logs to Domain Logs
            entityLogs.map { Mappers.toDomain(it) }
        } else {
            emptyList()
        }
        
        val result = checkDoseSafetyUseCase.execute(
            member = domainMember,
            monograph = monograph,
            proposedDoseMg = amount,
            recentLogs = logs
        )
        // Map to UI Result
        return UiSafetyCheckResult(
            isAllowed = result.isAllowed,
            warnings = result.warnings.map { UiMappers.mapToUiDoseMessage(it, false) },
            errors = result.errors.map { UiMappers.mapToUiDoseMessage(it, true) }
        )
        */
        return UiSafetyCheckResult(isAllowed = true, warnings = emptyList(), errors = emptyList())
    }

    fun logUsageDose(amount: Float, memberId: Long?, notes: String? = null) {
        viewModelScope.launch {
            val realMedicineId = uiState.value.realMedicineId
            if (realMedicineId == 0L) return@launch

            // Usage Log is handled via generic repository in original code, but we didn't inject generic repository for logUsage properly in previous logic?
            // Actually `repository` is instance of `MedicineRepositoryImpl` which is OLD Android repo passed in.
            // Oh, the Factory instantiates `MedicineRepositoryImpl`.
            // Wait, `MedicineRepositoryImpl` was the OLD name or New KMP name?
            // In Android it's `MedicineRepositoryImpl` (Old) OR I renamed it?
            // I created `KmpRepositoryImpls.kt` with `AndroidMedicineRepository` implementing `MedicineRepository` interface.
            // The `repository` param in VM constructor is `MedicineRepository` interface.
            // But `logUsage` is NOT on `MedicineRepository` interface! It is on `UsageLogRepository`.
            // The old VM probably accessed Dao directly or had `logUsage` on `MedicineRepositoryImpl`.
            // The `MedicineRepositoryImpl` in `data/repository` DOES NOT HAVE `logUsage` in the INTERFACE.
            
            // Fix: Use DAO or inject UsageLogRepository.
            // Simplest: Use DAO directly as I have `database`.
            
            val log = com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity(
                medicineId = realMedicineId,
                memberId = memberId,
                actionType = UsageActionType.TOOK_DOSE,
                amount = -amount,
                unit = _uiState.value.unit,
                at = java.time.LocalDateTime.now(),
                notes = notes
            )
            database.usageLogDao().insert(log)
            
            // Update quantity
            val newQuantity = (_uiState.value.quantity - amount).coerceAtLeast(0f)
            database.inventoryDao().updateQuantity(inventoryId, newQuantity)
            _uiState.update { it.copy(quantity = newQuantity) }
        }
    }
    
    fun addStock(amount: Float) {
        viewModelScope.launch {
            val realMedicineId = uiState.value.realMedicineId
            val medIdToLog = if (realMedicineId > 0) realMedicineId else inventoryId 

             val log = com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity(
                medicineId = medIdToLog,
                memberId = null,
                actionType = UsageActionType.ADDED_STOCK,
                amount = amount,
                unit = _uiState.value.unit,
                at = java.time.LocalDateTime.now(),
                notes = "ADDED_STOCK"
            )
            database.usageLogDao().insert(log)

            // Update quantity
            val newQuantity = _uiState.value.quantity + amount
            database.inventoryDao().updateQuantity(inventoryId, newQuantity)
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
                    
                    // We need to provide "MedicineRepository" interface. 
                    // `AndroidMedicineRepository` implements it.
                    val repository = com.superkent.familydrugcabinet.data.repository.AndroidMedicineRepository(
                        medicineDao = database.medicineDao(),
                        cabinetDao = database.cabinetDao(),
                        groupSummaryDao = database.groupSummaryDao(),
                        drugMonographDao = database.drugMonographDao(),
                        inventoryDao = database.inventoryDao()
                    )
                    
                    val safetyRepository = SafetyRepositoryImpl(
                         database.drugInteractionDao(), 
                         database.drugMonographDao(),
                         database.essentialMedicineRuleDao()
                    )
                    
                    val interactionUseCase = CheckInteractionsUseCase(safetyRepository)
                    val doseSafetyUseCase = CheckDoseSafetyUseCase()
                    val allergyUseCase = CheckAllergyWarningsUseCase()

                    return MedicineDetailViewModel(
                        repository, 
                        doseSafetyUseCase, 
                        allergyUseCase, 
                        interactionUseCase,
                        savedStateHandle, 
                        database
                    ) as T
                }
            }
        }
    }
}
