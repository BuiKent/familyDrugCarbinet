package com.superkent.familydrugcabinet.util

import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity

/**
 * Data class representing a safety warning for medicine usage
 */
data class SafetyWarning(
    val type: WarningType,
    val message: String,
    val severity: WarningSeverity = WarningSeverity.MEDIUM
)

enum class WarningType {
    ALLERGY,           // Dị ứng với hoạt chất
    PREGNANCY,         // Không dùng khi mang thai
    BREASTFEEDING,     // Không dùng khi cho con bú
    LIVER_ISSUE,       // Vấn đề về gan
    KIDNEY_ISSUE,      // Vấn đề về thận
    CHRONIC_CONDITION, // Bệnh nền khác
    GENERAL            // Cảnh báo chung
}

enum class WarningSeverity {
    LOW,    // Cần lưu ý
    MEDIUM, // Cảnh báo
    HIGH    // Nguy hiểm - cần tham khảo bác sĩ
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
                    message = "⚠️ ${member.name} có thể dị ứng với ${activeIngredient}",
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
                    message = "⚠️ Thuốc này cần thận trọng khi mang thai",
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
                    message = "⚠️ Thuốc này cần thận trọng khi cho con bú",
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
                    message = "⚠️ ${member.name} có vấn đề về gan - cần thận trọng",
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
                    message = "⚠️ ${member.name} có vấn đề về thận - cần thận trọng",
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
                        message = "⚠️ Lưu ý: ${member.name} có bệnh nền \"$condition\"",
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
