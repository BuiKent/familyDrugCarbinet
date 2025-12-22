package com.superkent.familydrugcabinet.core

import com.superkent.familydrugcabinet.domain.model.DrugMonograph
import com.superkent.familydrugcabinet.domain.model.Member

data class SafetyWarning(
    val type: WarningType,
    val args: List<String> = emptyList(),
    val severity: WarningSeverity = WarningSeverity.MEDIUM
)

enum class WarningType {
    ALLERGY,
    PREGNANCY,
    BREASTFEEDING,
    LIVER_ISSUE,
    KIDNEY_ISSUE,
    CHRONIC_CONDITION,
    GENERAL
}

enum class WarningSeverity {
    LOW,
    MEDIUM,
    HIGH
}

object AllergyWarningChecker {

    fun checkSafetyWarnings(
        member: Member?,
        monograph: DrugMonograph?,
        activeIngredient: String?
    ): List<SafetyWarning> {
        /* Hiding medical logic for rebranding
        if (member == null) return emptyList()
        
        val warnings = mutableListOf<SafetyWarning>()
        
        // 1. Check allergies
        if (!member.allergies.isNullOrBlank() && !activeIngredient.isNullOrBlank()) {
            val memberAllergies = member.allergies.split(",", ";").map { it.trim().lowercase() }
            val ingredientLower = activeIngredient.lowercase()
            
            if (memberAllergies.any { allergen -> 
                ingredientLower.contains(allergen) || allergen.contains(ingredientLower) 
            }) {
                warnings.add(SafetyWarning(
                    type = WarningType.ALLERGY,
                    args = listOf(member.name, activeIngredient),
                    severity = WarningSeverity.HIGH
                ))
            }
        }
        
        // 2. Check pregnancy
        if (member.isPregnant && monograph != null) {
            val hasPregnancyWarning = monograph.specialWarnings?.let {
                it.contains("thai", ignoreCase = true) || 
                it.contains("mang thai", ignoreCase = true) ||
                it.contains("pregnant", ignoreCase = true)
            } ?: false
            
            if (hasPregnancyWarning) {
                warnings.add(SafetyWarning(
                    type = WarningType.PREGNANCY,
                    severity = WarningSeverity.HIGH
                ))
            }
        }
        
        // 3. Check breastfeeding
        if (member.isBreastfeeding && monograph != null) {
            val hasBreastfeedingWarning = monograph.specialWarnings?.let {
                it.contains("cho con bú", ignoreCase = true) ||
                it.contains("nuôi con bằng sữa mẹ", ignoreCase = true) ||
                it.contains("breastfeed", ignoreCase = true)
            } ?: false
            
            if (hasBreastfeedingWarning) {
                warnings.add(SafetyWarning(
                    type = WarningType.BREASTFEEDING,
                    severity = WarningSeverity.HIGH
                ))
            }
        }
        
        // 4. Check liver issues
        if (member.hasLiverIssue && monograph != null) {
            val hasLiverWarning = monograph.specialWarnings?.let {
                it.contains("gan", ignoreCase = true) ||
                it.contains("liver", ignoreCase = true)
            } ?: false
            
            if (hasLiverWarning) {
                warnings.add(SafetyWarning(
                    type = WarningType.LIVER_ISSUE,
                    args = listOf(member.name),
                    severity = WarningSeverity.MEDIUM
                ))
            }
        }
        
        // 5. Check kidney issues
        if (member.hasKidneyIssue && monograph != null) {
            val hasKidneyWarning = monograph.specialWarnings?.let {
                it.contains("thận", ignoreCase = true) ||
                it.contains("kidney", ignoreCase = true)
            } ?: false
            
            if (hasKidneyWarning) {
                warnings.add(SafetyWarning(
                    type = WarningType.KIDNEY_ISSUE,
                    args = listOf(member.name),
                    severity = WarningSeverity.MEDIUM
                ))
            }
        }
        
        // 6. Check chronic conditions overlap
        if (!member.chronicConditions.isNullOrBlank() && monograph?.specialWarnings != null) {
            val conditions = member.chronicConditions.split(",", ";").map { it.trim().lowercase() }
            val warningsLower = monograph.specialWarnings.lowercase()
            
            for (condition in conditions) {
                if (condition.length > 3 && warningsLower.contains(condition)) {
                    warnings.add(SafetyWarning(
                        type = WarningType.CHRONIC_CONDITION,
                        args = listOf(member.name, condition),
                        severity = WarningSeverity.MEDIUM
                    ))
                    break // Only show one condition warning
                }
            }
        }
        */
        return emptyList()
        
        return warnings
    }
    
    fun getHighestSeverity(warnings: List<SafetyWarning>): WarningSeverity? {
        return warnings.maxByOrNull { it.severity.ordinal }?.severity
    }
    
    fun hasHighSeverityWarning(warnings: List<SafetyWarning>): Boolean {
        return warnings.any { it.severity == WarningSeverity.HIGH }
    }
}
