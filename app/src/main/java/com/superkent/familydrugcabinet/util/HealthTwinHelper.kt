package com.superkent.familydrugcabinet.util

import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.dao.InventoryWithMedicine
import com.superkent.familydrugcabinet.data.local.entity.EssentialMedicineRuleEntity
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity
import java.time.Year

/**
 * Health Twin Helper - Analyzes family profiles and recommends essential medicines
 * 
 * Features:
 * 1. Matches family member conditions to essential medicine rules
 * 2. Compares current inventory with recommendations
 * 3. Generates prioritized list of missing medicines
 * 
 * Data sources: Vietnam Ministry of Health home medicine guidelines
 */
object HealthTwinHelper {

    /**
     * Recommendation with status and priority
     */
    data class MedicineRecommendation(
        val ruleId: String,
        val recommendedIngredients: List<String>,
        val reason: String,
        val priority: Priority,
        val targetCondition: String,
        val matchedMemberNames: List<String>,
        val status: RecommendationStatus,
        val existingMedicines: List<String> = emptyList(),
        val missingMedicines: List<String> = emptyList(),
        val categoryHint: String? = null
    )

    enum class Priority {
        HIGH, MEDIUM, LOW
    }

    enum class RecommendationStatus {
        FULFILLED,      // All recommended medicines are in cabinet
        PARTIAL,        // Some medicines are available
        MISSING         // No recommended medicines found
    }

    /**
     * Analysis result for the family
     */
    data class HealthTwinAnalysis(
        val recommendations: List<MedicineRecommendation>,
        val fulfilledCount: Int,
        val partialCount: Int,
        val missingCount: Int,
        val overallScore: Int // 0-100
    ) {
        val totalRecommendations: Int get() = recommendations.size
        val criticalMissing: List<MedicineRecommendation>
            get() = recommendations.filter { 
                it.status == RecommendationStatus.MISSING && it.priority == Priority.HIGH 
            }
    }

    /**
     * Analyze family and generate recommendations
     */
    fun analyzeFamily(
        members: List<MemberEntity>,
        currentInventory: List<InventoryWithMedicine>,
        rules: List<EssentialMedicineRuleEntity>
    ): HealthTwinAnalysis {
        val recommendations = mutableListOf<MedicineRecommendation>()
        
        // Get all active ingredients currently in cabinet
        val cabinetIngredients = currentInventory
            .mapNotNull { it.activeIngredient?.lowercase()?.trim() }
            .toSet()

        // Check each rule
        for (rule in rules) {
            val matchedMembers = getMatchingMembers(rule.targetCondition, members)
            
            if (matchedMembers.isNotEmpty()) {
                val recommendedList = rule.recommendedIngredients
                    .split(",")
                    .map { it.trim() }
                
                val existing = recommendedList.filter { ingredient ->
                    cabinetIngredients.any { it.contains(ingredient.lowercase()) }
                }
                val missing = recommendedList - existing.toSet()
                
                val status = when {
                    missing.isEmpty() -> RecommendationStatus.FULFILLED
                    existing.isNotEmpty() -> RecommendationStatus.PARTIAL
                    else -> RecommendationStatus.MISSING
                }
                
                recommendations.add(MedicineRecommendation(
                    ruleId = rule.ruleId,
                    recommendedIngredients = recommendedList,
                    reason = rule.reason,
                    priority = parsePriority(rule.priority),
                    targetCondition = rule.targetCondition,
                    matchedMemberNames = matchedMembers.map { it.name },
                    status = status,
                    existingMedicines = existing,
                    missingMedicines = missing,
                    categoryHint = rule.categoryHint
                ))
            }
        }
        
        // Sort by priority and status
        val sortedRecommendations = recommendations.sortedWith(
            compareBy(
                { it.status == RecommendationStatus.FULFILLED }, // Missing/Partial first
                { it.priority.ordinal }, // HIGH first
                { it.ruleId }
            )
        )
        
        val fulfilledCount = sortedRecommendations.count { it.status == RecommendationStatus.FULFILLED }
        val partialCount = sortedRecommendations.count { it.status == RecommendationStatus.PARTIAL }
        val missingCount = sortedRecommendations.count { it.status == RecommendationStatus.MISSING }
        
        // Calculate overall score
        val totalWeight = sortedRecommendations.sumOf { getPriorityWeight(it.priority) }
        val fulfilledWeight = sortedRecommendations
            .filter { it.status == RecommendationStatus.FULFILLED }
            .sumOf { getPriorityWeight(it.priority) }
        val partialWeight = sortedRecommendations
            .filter { it.status == RecommendationStatus.PARTIAL }
            .sumOf { getPriorityWeight(it.priority) / 2 }
        
        val overallScore = if (totalWeight > 0) {
            ((fulfilledWeight + partialWeight) * 100 / totalWeight).coerceIn(0, 100)
        } else {
            100
        }
        
        return HealthTwinAnalysis(
            recommendations = sortedRecommendations,
            fulfilledCount = fulfilledCount,
            partialCount = partialCount,
            missingCount = missingCount,
            overallScore = overallScore
        )
    }

    /**
     * Get members matching a specific condition
     */
    private fun getMatchingMembers(
        condition: String,
        members: List<MemberEntity>
    ): List<MemberEntity> {
        return when {
            condition == "EVERYONE" -> members
            
            condition == "HAS_CHILD_UNDER_6" -> members.filter { 
                val age = getAge(it)
                age != null && age < 6
            }
            
            condition == "HAS_CHILD_UNDER_12" -> members.filter {
                val age = getAge(it)
                age != null && age < 12
            }
            
            condition == "HAS_ELDERLY_OVER_60" -> members.filter {
                val age = getAge(it)
                age != null && age >= 60
            }
            
            condition == "HAS_PREGNANT_MEMBER" -> members.filter { it.isPregnant }
            
            condition == "HAS_BREASTFEEDING_MEMBER" -> members.filter { it.isBreastfeeding }
            
            condition == "HAS_LIVER_ISSUE" -> members.filter { it.hasLiverIssue }
            
            condition == "HAS_KIDNEY_ISSUE" -> members.filter { it.hasKidneyIssue }
            
            condition.startsWith("HAS_CHRONIC:") -> {
                val targetCondition = condition.removePrefix("HAS_CHRONIC:")
                members.filter { member ->
                    member.chronicConditions?.split(",")
                        ?.any { it.trim().equals(targetCondition, ignoreCase = true) } == true
                }
            }
            
            else -> emptyList()
        }
    }

    private fun getAge(member: MemberEntity): Int? {
        val yearOfBirth = member.yearOfBirth ?: return null
        return Year.now().value - yearOfBirth
    }

    private fun parsePriority(priority: String): Priority {
        return try {
            Priority.valueOf(priority.uppercase())
        } catch (e: Exception) {
            Priority.MEDIUM
        }
    }

    private fun getPriorityWeight(priority: Priority): Int {
        return when (priority) {
            Priority.HIGH -> 3
            Priority.MEDIUM -> 2
            Priority.LOW -> 1
        }
    }

    /**
     * Get string resource ID for condition display text
     * Returns Pair of (resId, formatArg) - formatArg is null if no formatting needed
     */
    fun getConditionDisplayResId(condition: String): Pair<Int, String?> {
        return when {
            condition == "EVERYONE" -> Pair(R.string.condition_everyone, null)
            condition == "HAS_CHILD_UNDER_6" -> Pair(R.string.condition_child_under_6, null)
            condition == "HAS_CHILD_UNDER_12" -> Pair(R.string.condition_child_under_12, null)
            condition == "HAS_ELDERLY_OVER_60" -> Pair(R.string.condition_elderly_over_60, null)
            condition == "HAS_PREGNANT_MEMBER" -> Pair(R.string.condition_pregnant, null)
            condition == "HAS_BREASTFEEDING_MEMBER" -> Pair(R.string.condition_breastfeeding, null)
            condition == "HAS_LIVER_ISSUE" -> Pair(R.string.condition_liver_issue, null)
            condition == "HAS_KIDNEY_ISSUE" -> Pair(R.string.condition_kidney_issue, null)
            condition.startsWith("HAS_CHRONIC:") -> {
                val disease = condition.removePrefix("HAS_CHRONIC:")
                Pair(R.string.condition_chronic_prefix, disease)
            }
            else -> Pair(0, condition) // Return 0 as fallback, use condition as raw string
        }
    }
}

