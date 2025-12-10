package com.superkent.familydrugcabinet.data.local.entity

import androidx.room.*
import java.time.LocalDate
import java.time.LocalDateTime

// ============ ENUMS ============

/**
 * Types of usage actions logged for medicines
 */
enum class UsageActionType {
    TOOK_DOSE,      // User took a dose of medicine
    ADDED_STOCK,    // Added new stock to inventory
    REMOVED_EXPIRED,// Removed expired medicine
    EDITED_INFO     // Edited medicine information
}

// ============ TYPE CONVERTERS ============

/**
 * Room Type Converters for complex types
 */
class Converters {
    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? = value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let(LocalDate::parse)

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? = value?.let(LocalDateTime::parse)

    @TypeConverter
    fun fromUsageActionType(value: UsageActionType?): String? = value?.name

    @TypeConverter
    fun toUsageActionType(value: String?): UsageActionType? =
        value?.let { UsageActionType.valueOf(it) }

    @TypeConverter
    fun fromScheduleStatus(value: ScheduleStatus?): String? = value?.name

    @TypeConverter
    fun toScheduleStatus(value: String?): ScheduleStatus? =
        value?.let { ScheduleStatus.valueOf(it) }

    @TypeConverter
    fun fromKitType(value: KitType?): String? = value?.name

    @TypeConverter
    fun toKitType(value: String?): KitType? =
        value?.let { KitType.valueOf(it) }

    @TypeConverter
    fun fromInteractionSeverity(value: InteractionSeverity?): String? = value?.name

    @TypeConverter
    fun toInteractionSeverity(value: String?): InteractionSeverity? =
        value?.let { InteractionSeverity.valueOf(it) }
}

// ============ CABINET & MEMBER ============

/**
 * Storage location for medicines (Home cabinet, Travel bag, Car kit...)
 */
@Entity(tableName = "cabinets")
data class CabinetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                // "Nhà chính", "Túi du lịch"
    val description: String? = null,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)

/**
 * Family member with health information
 */
@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                // "Bố", "Mẹ", "Bé Na"
    val yearOfBirth: Int? = null,
    val weightKg: Float? = null,
    val notes: String? = null,       // Ghi chú chung
    val hasLiverIssue: Boolean = false,
    val hasKidneyIssue: Boolean = false,
    // Health profile
    val allergies: String? = null,           // "Penicillin,Aspirin" (comma-separated)
    val chronicConditions: String? = null,   // "Cao huyết áp,Tiểu đường" (comma-separated)
    val isPregnant: Boolean = false,
    val isBreastfeeding: Boolean = false
)

// ============ GROUP & DRUG REFERENCE ============

/**
 * Medicine category/group (Pain relief, Blood pressure, Digestive...)
 */
@Entity(tableName = "medicine_groups")
data class MedicineGroupEntity(
    @PrimaryKey val id: String,      // "pain_fever"
    val label: String,               // "Hạ sốt – Giảm đau"
    val iconKey: String,             // "pill", "heart", "stomach"...
    val colorKey: String             // Map to extra colors
)

/**
 * Drug reference/monograph information for active ingredients
 */
@Entity(tableName = "drug_monographs")
data class DrugMonographEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activeIngredient: String,        // "Paracetamol"
    val therapeuticClass: String,        // "Giảm đau – hạ sốt"
    val indicationsSummary: String,      // Mô tả rất ngắn
    val safetySummary: String,           // Lưu ý chung
    val commonSideEffects: String?,      // Tác dụng phụ
    val specialWarnings: String?,        // Thai kỳ, gan, thận...
    val tags: String? = null,            // "Sốt;Đau đầu;Đau cơ"
    
    // Safety dosing rules (for Rule-based Safety Check)
    val maxSingleDoseMg: Float? = null,      // Max mg per single dose (adults)
    val maxDailyDoseMg: Float? = null,       // Max mg per day (adults)
    val minIntervalHours: Float? = null,     // Min hours between doses
    val childMaxMgPerKg: Float? = null,      // Max mg/kg for children (<12y)
    val childMaxDailyMgPerKg: Float? = null, // Max daily mg/kg for children
    val elderlyMaxDailyMg: Float? = null     // Reduced max for elderly (>65y)
)

/**
 * Essential medicine rules for Health Twin feature
 * Recommends medicines based on family member profiles
 */
@Entity(tableName = "essential_medicine_rules")
data class EssentialMedicineRuleEntity(
    @PrimaryKey val ruleId: String,              // "child_fever", "elderly_bp"
    val targetCondition: String,                  // "HAS_CHILD_UNDER_12", "HAS_CHRONIC:Cao huyết áp"
    val recommendedIngredients: String,           // Comma-separated: "Paracetamol,Ibuprofen"
    val priority: String,                         // "HIGH", "MEDIUM", "LOW"
    val reason: String,                           // Explanation for the recommendation
    val categoryHint: String? = null              // Optional group hint: "pain_fever"
)


// ============ MEDICINE & INVENTORY ============

/**
 * Individual medicine item (Paracetamol 500mg, Oresol...)
 */
@Entity(
    tableName = "medicines",
    indices = [Index("groupId"), Index("monographId")]
)
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                    // "Paracetamol 500mg"
    val brandName: String? = null,       // Tên thương mại
    val form: String,                    // "Viên nén", "Siro"
    val strength: String? = null,        // "500mg"
    val groupId: String,                 // FK -> MedicineGroupEntity.id
    val monographId: Long? = null,       // FK -> DrugMonographEntity.id
    val isPrescription: Boolean = false,
    val isForChildren: Boolean = false,
    val notes: String? = null
)

/**
 * Inventory item - specific stock of a medicine in a cabinet
 */
@Entity(
    tableName = "inventory_items",
    foreignKeys = [
        ForeignKey(
            entity = MedicineEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = CabinetEntity::class,
            parentColumns = ["id"],
            childColumns = ["cabinetId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["ownerMemberId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("medicineId"), Index("cabinetId"), Index("ownerMemberId")]
)
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val cabinetId: Long,
    val ownerMemberId: Long? = null, // Thuốc riêng của 1 người
    val quantity: Float,             // 16
    val unit: String,                // "viên", "gói", "ml"
    val expiryDate: LocalDate?,
    val locationNote: String? = null // "Ngăn trên", "Hộc trái"...
)

// ============ USAGE LOG ============

/**
 * Log of medicine usage and inventory changes
 */
@Entity(
    tableName = "usage_logs",
    indices = [Index("medicineId"), Index("memberId")]
)
data class UsageLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,
    val memberId: Long?,
    val actionType: UsageActionType,
    val amount: Float?,               // +10, -2...
    val unit: String?,                // "viên"
    val at: LocalDateTime,
    val notes: String? = null
)

// ============ MEDICATION SCHEDULE ============

/**
 * Status of a medication schedule
 */
enum class ScheduleStatus {
    ACTIVE,     // Currently running
    PAUSED,     // Temporarily paused
    COMPLETED,  // Finished (end date reached)
    CANCELLED   // User cancelled
}

/**
 * Medication schedule for reminders (e.g., "Paracetamol - 2 times/day for 7 days")
 */
@Entity(
    tableName = "medication_schedules",
    foreignKeys = [
        ForeignKey(
            entity = MedicineEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MemberEntity::class,
            parentColumns = ["id"],
            childColumns = ["memberId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("medicineId"), Index("memberId")]
)
data class MedicationScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineId: Long,               // FK -> medicines
    val memberId: Long?,                // For whom (null = cả nhà)
    val dosage: Float,                  // 1, 2, 0.5...
    val dosageUnit: String,             // "viên", "ml"
    val timesPerDay: Int,               // 1, 2, 3...
    val reminderTimes: String,          // JSON: ["07:00", "19:00"]
    val startDate: LocalDate,
    val endDate: LocalDate?,            // null = ongoing
    val status: ScheduleStatus = ScheduleStatus.ACTIVE,
    val notes: String? = null,
    val createdAt: LocalDateTime,
    val subtractFromInventory: Boolean = true  // Auto-deduct inventory
)

// ============ EMERGENCY KIT ============

/**
 * Kit type presets
 */
enum class KitType {
    TRAVEL,     // Du lịch
    CAR,        // Xe hơi
    KIDS,       // Trẻ nhỏ
    ELDERLY,    // Người già
    CUSTOM      // Tùy chỉnh
}

/**
 * Emergency Kit - a collection of medicines for specific purposes
 */
@Entity(tableName = "emergency_kits")
data class EmergencyKitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,                   // "Kit du lịch"
    val type: KitType,
    val iconEmoji: String = "🎒",        // Display emoji
    val createdAt: LocalDateTime,
    val lastCheckedAt: LocalDateTime? = null,
    val notes: String? = null
)

/**
 * Item in an emergency kit - links to medicine category or actual medicine
 */
@Entity(
    tableName = "kit_items",
    foreignKeys = [
        ForeignKey(
            entity = EmergencyKitEntity::class,
            parentColumns = ["id"],
            childColumns = ["kitId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MedicineEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicineId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("kitId"), Index("medicineId")]
)
data class KitItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kitId: Long,
    val categoryLabel: String,          // "Hạ sốt", "Bù nước", "Băng gạc"
    val medicineId: Long? = null,        // Link to actual medicine if assigned
    val isChecked: Boolean = false,      // Packed/ready status
    val requiredQuantity: Int = 1,
    val notes: String? = null
)

// ============ DRUG INTERACTION ============

/**
 * Severity levels for drug interactions
 */
enum class InteractionSeverity {
    HIGH,       // Tránh phối hợp - Nguy hiểm
    MODERATE,   // Cần thận trọng - Theo dõi
    LOW         // Tương tác nhẹ - Có thể xảy ra
}

/**
 * Drug interaction database - verified from pharmaceutical sources
 * Source: DrugBank, FDA Drug Interactions, MIMS
 */
@Entity(
    tableName = "drug_interactions",
    indices = [Index("drugA"), Index("drugB")]
)
data class DrugInteractionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val drugA: String,                    // Active ingredient A (e.g., "Ibuprofen")
    val drugB: String,                    // Active ingredient B (e.g., "Aspirin")
    val severity: InteractionSeverity,    // Mức độ nghiêm trọng
    val description: String,              // Mô tả tương tác
    val recommendation: String,           // Khuyến nghị xử lý
    val source: String = "DrugBank/FDA"   // Nguồn tham khảo
)
