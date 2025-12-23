package com.superkent.familydrugcabinet.data.local.entity

import androidx.room.*
import java.time.LocalDate
import java.time.LocalDateTime

// ============ ENUMS ============

/**
 * Types of usage actions logged for items
 */
enum class UsageActionType {
    TOOK_DOSE,      // User used the item
    ADDED_STOCK,    // Added new stock to inventory
    REMOVED_EXPIRED,// Removed expired item
    EDITED_INFO     // Edited item information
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
}

// ============ CABINET & MEMBER ============

/**
 * Storage location for items (Home cabinet, Travel bag, Car kit...)
 */
@Entity(tableName = "cabinets")
data class CabinetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String? = null,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)

/**
 * Family member or owner of items
 */
@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val yearOfBirth: Int? = null,
    val weightKg: Float? = null,
    val notes: String? = null,
    // Optional member attributes for UI (not used for medical logic)
    val hasLiverIssue: Boolean? = null,
    val hasKidneyIssue: Boolean? = null,
    val allergies: String? = null,
    val chronicConditions: String? = null,
    val isPregnant: Boolean? = null,
    val isBreastfeeding: Boolean? = null
)

// ============ GROUP ============

/**
 * Item category/group (Cleaning, Food, Tools...)
 */
@Entity(tableName = "medicine_groups")
data class MedicineGroupEntity(
    @PrimaryKey val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String
)

// ============ MEDICINE & INVENTORY ============

/**
 * Individual item (e.g., Soap, Batteries...)
 */
@Entity(
    tableName = "medicines",
    indices = [Index("groupId")]
)
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brandName: String? = null,
    val form: String,
    val strength: String? = null,
    val groupId: String,
    val notes: String? = null
)

/**
 * Inventory item - specific stock of an item in a cabinet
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
    val ownerMemberId: Long? = null,
    val quantity: Float,
    val unit: String,
    val expiryDate: LocalDate?,
    val locationNote: String? = null
)

// ============ USAGE LOG ============

/**
 * Log of item usage and inventory changes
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
    val amount: Float?,
    val unit: String?,
    val at: LocalDateTime,
    val notes: String? = null
)

// ============ SCHEDULE ============

/**
 * Status of a reminder schedule
 */
enum class ScheduleStatus {
    ACTIVE,
    PAUSED,
    COMPLETED,
    CANCELLED
}

/**
 * Schedule for reminders (e.g., "Item A - use daily")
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
    val medicineId: Long,
    val memberId: Long?,
    val dosage: Float,
    val dosageUnit: String,
    val timesPerDay: Int,
    val reminderTimes: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val status: ScheduleStatus = ScheduleStatus.ACTIVE,
    val notes: String? = null,
    val createdAt: LocalDateTime,
    val subtractFromInventory: Boolean = true
)

// ============ EMERGENCY KIT ============

/**
 * Kit type presets
 */
enum class KitType {
    TRAVEL,
    CAR,
    KIDS,
    ELDERLY,
    CUSTOM
}

/**
 * Emergency Kit - a collection of items for specific purposes
 */
@Entity(tableName = "emergency_kits")
data class EmergencyKitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: KitType,
    val iconEmoji: String = "🎒",
    val createdAt: LocalDateTime,
    val lastCheckedAt: LocalDateTime? = null,
    val notes: String? = null
)

/**
 * Item in an emergency kit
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
    val categoryLabel: String,
    val medicineId: Long? = null,
    val isChecked: Boolean = false,
    val requiredQuantity: Int = 1,
    val notes: String? = null
)
