package com.superkent.familydrugcabinet.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Member(
    val id: Long = 0,
    val name: String,
    val yearOfBirth: Int? = null,
    val weightKg: Float? = null,
    val notes: String? = null,
    val hasLiverIssue: Boolean = false,
    val hasKidneyIssue: Boolean = false,
    val allergies: String? = null,
    val chronicConditions: String? = null,
    val isPregnant: Boolean = false,
    val isBreastfeeding: Boolean = false
)

@Serializable
data class DrugMonograph(
    val id: Long = 0,
    val activeIngredient: String,
    val therapeuticClass: String,
    val indicationsSummary: String,
    val safetySummary: String,
    val commonSideEffects: String?,
    val specialWarnings: String?,
    val tags: String? = null,
    val maxSingleDoseMg: Float? = null,
    val maxDailyDoseMg: Float? = null,
    val minIntervalHours: Float? = null,
    val childMaxMgPerKg: Float? = null,
    val childMaxDailyMgPerKg: Float? = null,
    val elderlyMaxDailyMg: Float? = null
)

@Serializable
data class UsageLog(
    val id: Long = 0,
    val medicineId: Long,
    val memberId: Long?,
    val actionType: String, // String instead of Enum for simpler serialization across boundaries
    val amount: Float?,
    val unit: String?,
    val at: LocalDateTime,
    val notes: String? = null
)

@Serializable
data class DrugInteraction(
    val id: Long = 0,
    val drugA: String,
    val drugB: String,
    val severity: InteractionSeverity,
    val description: String,
    val recommendation: String,
    val source: String = "DrugBank/FDA"
)

@Serializable
enum class InteractionSeverity {
    HIGH, MODERATE, LOW
}

@Serializable
data class EssentialMedicineRule(
    val ruleId: String,
    val targetCondition: String,
    val recommendedIngredients: String,
    val priority: String,
    val reason: String,
    val categoryHint: String? = null
)

@Serializable
data class InventoryItem(
    val id: Long = 0,
    val medicineId: Long,
    val cabinetId: Long,
    val ownerMemberId: Long? = null,
    val quantity: Float,
    val unit: String,
    val expiryDate: LocalDate?,
    val locationNote: String? = null
)

@Serializable
data class InventoryWithMedicine(
    val inventory: InventoryItem,
    val medicineName: String,
    val groupId: String,
    val form: String,
    val strength: String?,
    val groupLabel: String?,
    val colorKey: String?,
    val activeIngredient: String?
)

@Serializable
data class GroupSummary(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String,
    val totalCount: Int,
    val expiringSoonCount: Int,
    val expiredCount: Int
)

@Serializable
data class CabinetEntity(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val type: String = "general" // family, personal, travel, etc.
)
