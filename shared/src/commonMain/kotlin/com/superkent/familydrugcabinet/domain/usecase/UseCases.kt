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
    suspend fun execute(ingredients: List<String>): List<DrugInteraction> {
        // We create an anonymous DataSource that delegates to the repository
        val dataSource = object : DrugInteractionDataSource {
            override suspend fun checkInteraction(drugA: String, drugB: String): DrugInteraction? {
                // In a real implementation, we might query the repo specifically.
                // For now, let's assume the repo provides a flow of all relevant interactions
                // or we use a direct lookup if the repo supported it.
                // This part requires the Repository to support single interaction lookup.
                // Let's defer this implementation or update the generic checker.
                
                // For simplicity now, we assume the repository CAN check interactions.
                // But our defined repository returns Flow<List>.
                // We'll update this logic when we have the real implementation.
                return null // Placeholder
            }
        }
        
        // Actually, DrugInteractionChecker is simpler.
        // It takes a LIST of ingredients and finds interactions among them.
        // The Repository likely has a "getInteractionsFor(list)" method.
        return repository.getInteractionsFor(ingredients).first()
    }
}
