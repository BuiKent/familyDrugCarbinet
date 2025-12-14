package com.superkent.familydrugcabinet

import com.superkent.familydrugcabinet.domain.repository.*
import com.superkent.familydrugcabinet.domain.usecase.*
import com.superkent.familydrugcabinet.presentation.cabinet.SharedCabinetViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

/**
 * SharedSDK - The main entry point for the KMP module.
 * iOS App will initialize this with concrete Repository implementations.
 */
class SharedSDK(
    val memberRepository: MemberRepository,
    val medicineRepository: MedicineRepository,
    val inventoryRepository: InventoryRepository,
    val safetyRepository: SafetyRepository,
    val usageLogRepository: UsageLogRepository,
    val settingsRepository: SettingsRepository // Added
) {
    private val scope = CoroutineScope(Dispatchers.Main)

    // UseCases - ready to be consumed by ViewModels (Android) or Views (iOS)
    val checkDoseSafety = CheckDoseSafetyUseCase()
    val checkAllergyWarnings = CheckAllergyWarningsUseCase()
    val analyzeHealthTwin = AnalyzeHealthTwinUseCase()
    val checkInteractions = CheckInteractionsUseCase(safetyRepository)
    
    // ViewModels - lazy to prevent recreation on each access
    val cabinetViewModel: SharedCabinetViewModel by lazy {
        SharedCabinetViewModel(medicineRepository, inventoryRepository, settingsRepository, scope)
    }

    // Helper to get formatted version string
    fun getVersion(): String = "1.0.0-Shared"
}
