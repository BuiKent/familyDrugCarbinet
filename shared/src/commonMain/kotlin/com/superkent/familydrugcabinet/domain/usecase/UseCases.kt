package com.superkent.familydrugcabinet.domain.usecase

import com.superkent.familydrugcabinet.core.AllergyWarningChecker
import com.superkent.familydrugcabinet.core.DoseSafetyChecker
import com.superkent.familydrugcabinet.core.DrugInteractionChecker
import com.superkent.familydrugcabinet.core.DrugInteractionDataSource
import com.superkent.familydrugcabinet.core.HealthTwinHelper
import com.superkent.familydrugcabinet.core.SafetyWarning
import com.superkent.familydrugcabinet.domain.model.*
import com.superkent.familydrugcabinet.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.first

class CheckDoseSafetyUseCase {
    fun execute(
        member: Member?,
        monograph: DrugMonograph?,
        proposedDoseMg: Float,
        recentLogs: List<UsageLog>
    ): DoseSafetyChecker.SafetyCheckResult {
        return DoseSafetyChecker.checkDoseSafety(
            member, monograph, proposedDoseMg, recentLogs
        )
    }
}

class CheckAllergyWarningsUseCase {
    fun execute(
        member: Member?,
        monograph: DrugMonograph?,
        activeIngredient: String?
    ): List<SafetyWarning> {
        return AllergyWarningChecker.checkSafetyWarnings(
            member, monograph, activeIngredient
        )
    }
}

class AnalyzeHealthTwinUseCase {
    fun execute(
        members: List<Member>,
        inventory: List<InventoryWithMedicine>,
        rules: List<EssentialMedicineRule>
    ): HealthTwinHelper.HealthTwinAnalysis {
        return HealthTwinHelper.analyzeFamily(members, inventory, rules)
    }
}

class CheckInteractionsUseCase(private val repository: SafetyRepository) {
    /**
     * Check for drug interactions among the given ingredients.
     * Returns a list of interactions found in the database.
     */
    suspend fun execute(ingredients: List<String>): List<DrugInteraction> {
        if (ingredients.isEmpty()) return emptyList()
        return repository.getInteractionsFor(ingredients).first()
    }
}
