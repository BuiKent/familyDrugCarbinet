package com.superkent.familydrugcabinet.util

import androidx.annotation.StringRes
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity

/**
 * Data class representing a safety warning for medicine usage
 * Uses string resource ID for i18n support
 */
data class SafetyWarning(
    val type: WarningType,
    @param:StringRes val messageResId: Int,
    val messageArgs: List<String> = emptyList(),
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

/**
 * Helper object to check medication safety based on member health profile
 */
object AllergyWarningHelper {

    /**
     * Check for safety warnings when a member uses a medicine
     * @param member The family member who will use the medicine
     * @param monograph The drug monograph with safety information
     * @param activeIngredient The active ingredient name (for allergy check)
     * @return List of safety warnings, empty if no issues found
     */
    fun checkSafetyWarnings(
        member: MemberEntity?,
        monograph: DrugMonographEntity?,
        activeIngredient: String?
    ): List<SafetyWarning> {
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
                    messageResId = R.string.warning_allergy,
                    messageArgs = listOf(member.name, activeIngredient),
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
                    messageResId = R.string.warning_pregnancy,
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
                    messageResId = R.string.warning_breastfeeding,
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
                    messageResId = R.string.warning_liver,
                    messageArgs = listOf(member.name),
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
                    messageResId = R.string.warning_kidney,
                    messageArgs = listOf(member.name),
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
                        messageResId = R.string.warning_chronic_condition,
                        messageArgs = listOf(member.name, condition),
                        severity = WarningSeverity.MEDIUM
                    ))
                    break // Only show one condition warning
                }
            }
        }
        
        return warnings
    }
    
    /**
     * Get the highest severity warning from a list
     */
    fun getHighestSeverity(warnings: List<SafetyWarning>): WarningSeverity? {
        return warnings.maxByOrNull { it.severity.ordinal }?.severity
    }
    
    /**
     * Check if any high severity warning exists
     */
    fun hasHighSeverityWarning(warnings: List<SafetyWarning>): Boolean {
        return warnings.any { it.severity == WarningSeverity.HIGH }
    }
}

