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

// ============ MEDICATION SCHEDULE ============

@Serializable
enum class ScheduleStatus {
    ACTIVE, PAUSED, COMPLETED, CANCELLED
}

@Serializable
data class MedicationSchedule(
    val id: Long = 0,
    val medicineId: Long,
    val memberId: Long?,
    val dosage: Float,
    val dosageUnit: String,
    val timesPerDay: Int,
    val reminderTimes: String, // JSON: ["07:00", "19:00"]
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val status: ScheduleStatus = ScheduleStatus.ACTIVE,
    val notes: String? = null,
    val createdAt: LocalDateTime,
    val subtractFromInventory: Boolean = true
)

@Serializable
data class ScheduleWithDetails(
    val schedule: MedicationSchedule,
    val medicineName: String,
    val form: String,
    val memberName: String?
)

// ============ EMERGENCY KIT ============

@Serializable
enum class KitType {
    TRAVEL, CAR, KIDS, ELDERLY, CUSTOM
}

@Serializable
data class EmergencyKit(
    val id: Long = 0,
    val name: String,
    val type: KitType,
    val iconEmoji: String = "🎒",
    val createdAt: LocalDateTime,
    val lastCheckedAt: LocalDateTime? = null,
    val notes: String? = null
)

@Serializable
data class KitItem(
    val id: Long = 0,
    val kitId: Long,
    val categoryLabel: String,
    val medicineId: Long? = null,
    val isChecked: Boolean = false,
    val requiredQuantity: Int = 1,
    val notes: String? = null
)

// ============ MEDICINE NAME (OCR) ============

@Serializable
data class MedicineName(
    val id: Long = 0,
    val name: String,
    val aliases: String,
    val category: String
) {
    fun getAllNames(): List<String> {
        return listOf(name) + aliases.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
    
    fun matchesQuery(query: String): Boolean {
        val lowerQuery = query.lowercase().trim()
        if (lowerQuery.length < 3) return false
        return getAllNames().any { it.lowercase().contains(lowerQuery) || lowerQuery.contains(it.lowercase()) }
    }
}

// ============ PARSED DRUG (OCR LEARNING) ============

@Serializable
data class ParsedDrug(
    val id: Long = 0,
    val originalName: String,
    val normalizedName: String,
    val activeIngredient: String? = null,
    val manufacturer: String? = null,
    val strength: String? = null,
    val formKey: String? = null,
    val scanCount: Int = 1,
    val confirmCount: Int = 0,
    val confidenceScore: Float = 0f,
    val detectedLanguage: String? = null,
    val firstSeenAt: LocalDateTime,
    val lastSeenAt: LocalDateTime,
    val rawTextSample: String? = null
)
