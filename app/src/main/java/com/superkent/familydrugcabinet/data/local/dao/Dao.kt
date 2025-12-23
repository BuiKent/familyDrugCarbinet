package com.superkent.familydrugcabinet.data.local.dao

import androidx.room.*
import com.superkent.familydrugcabinet.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime

// ============ CABINET DAO ============

@Dao
interface CabinetDao {
    @Query("SELECT * FROM cabinets ORDER BY sortOrder, name")
    fun getAllCabinets(): Flow<List<CabinetEntity>>

    @Query("SELECT * FROM cabinets WHERE isDefault = 1 LIMIT 1")
    fun getDefaultCabinet(): Flow<CabinetEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(cabinet: CabinetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cabinets: List<CabinetEntity>)

    @Delete
    suspend fun delete(cabinet: CabinetEntity)

    @Query("DELETE FROM cabinets")
    suspend fun deleteAll()
}

// ============ MEMBER DAO ============

@Dao
interface MemberDao {
    @Query("SELECT * FROM members ORDER BY name")
    fun getAllMembers(): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE id = :id")
    fun getMember(id: Long): Flow<MemberEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(member: MemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(members: List<MemberEntity>)

    @Delete
    suspend fun delete(member: MemberEntity)

    @Query("DELETE FROM members")
    suspend fun deleteAll()
}

// ============ MEDICINE GROUP DAO ============

@Dao
interface MedicineGroupDao {
    @Query("SELECT * FROM medicine_groups ORDER BY label")
    fun getAllGroups(): Flow<List<MedicineGroupEntity>>

    @Query("SELECT * FROM medicine_groups WHERE id = :id")
    fun getGroup(id: String): Flow<MedicineGroupEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(groups: List<MedicineGroupEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(group: MedicineGroupEntity)
}

// ============ MEDICINE DAO ============

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines ORDER BY name")
    fun getAllMedicines(): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE groupId = :groupId ORDER BY name")
    fun getMedicinesByGroup(groupId: String): Flow<List<MedicineEntity>>

    @Query("SELECT * FROM medicines WHERE id = :id")
    fun getMedicine(id: Long): Flow<MedicineEntity?>

    @Query("""
        SELECT * FROM medicines 
        WHERE name LIKE '%' || :query || '%' 
           OR brandName LIKE '%' || :query || '%'
        ORDER BY name
        LIMIT 100
    """)
    fun searchMedicines(query: String): Flow<List<MedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(medicine: MedicineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(medicines: List<MedicineEntity>)

    @Delete
    suspend fun delete(medicine: MedicineEntity)

    @Query("DELETE FROM medicines")
    suspend fun deleteAll()
}

// ============ INVENTORY DAO ============

@Dao
interface InventoryDao {
    @Query("""
        SELECT i.*, m.name as medicineName, m.groupId, m.form, m.strength,
               mg.label as groupLabel, mg.colorKey
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        LEFT JOIN medicine_groups mg ON mg.id = m.groupId
        ORDER BY i.expiryDate IS NULL, i.expiryDate
    """)
    fun getAllInventoryWithMedicine(): Flow<List<InventoryWithMedicine>>

    @Query("""
        SELECT i.*, m.name as medicineName, m.groupId, m.form, m.strength,
               mg.label as groupLabel, mg.colorKey
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        LEFT JOIN medicine_groups mg ON mg.id = m.groupId
        WHERE m.groupId = :groupId
        ORDER BY i.expiryDate IS NULL, i.expiryDate
    """)
    fun getInventoryForGroup(groupId: String): Flow<List<InventoryWithMedicine>>

    @Query("""
        SELECT i.*, m.name as medicineName, m.groupId, m.form, m.strength,
               mg.label as groupLabel, mg.colorKey
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        LEFT JOIN medicine_groups mg ON mg.id = m.groupId
        WHERE i.medicineId = :medicineId
    """)
    fun getInventoryForMedicine(medicineId: Long): Flow<List<InventoryWithMedicine>>

    @Query("SELECT COUNT(*) FROM inventory_items")
    fun getTotalCount(): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM inventory_items 
        WHERE expiryDate IS NOT NULL 
        AND expiryDate < :date
    """)
    fun getExpiredCount(date: LocalDate): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM inventory_items 
        WHERE expiryDate IS NOT NULL 
        AND expiryDate >= :startDate 
        AND expiryDate < :endDate
    """)
    fun getExpiringSoonCount(startDate: LocalDate, endDate: LocalDate): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: InventoryItemEntity): Long

    @Query("UPDATE inventory_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: Long, quantity: Float)

    @Delete
    suspend fun delete(item: InventoryItemEntity)

    @Query("""
        SELECT i.*, m.name as medicineName, m.groupId, m.form, m.strength,
               mg.label as groupLabel, mg.colorKey
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        LEFT JOIN medicine_groups mg ON mg.id = m.groupId
        WHERE i.expiryDate IS NOT NULL 
        AND date(i.expiryDate) >= date(:startDate)
        AND date(i.expiryDate) <= date(:endDate)
        ORDER BY i.expiryDate
    """)
    fun getExpiringBetween(startDate: String, endDate: String): Flow<List<InventoryWithMedicine>>

    @Query("""
        SELECT i.*, m.name as medicineName, m.groupId, m.form, m.strength,
               mg.label as groupLabel, mg.colorKey
        FROM inventory_items i
        JOIN medicines m ON m.id = i.medicineId
        LEFT JOIN medicine_groups mg ON mg.id = m.groupId
        WHERE i.id = :inventoryId
    """)
    fun getInventoryItem(inventoryId: Long): Flow<InventoryWithMedicine?>

    @Query("UPDATE inventory_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateInventoryQuantity(id: Long, quantity: Float)

    @Query("""
        UPDATE inventory_items 
        SET quantity = :quantity, expiryDate = :expiryDate, locationNote = :locationNote
        WHERE id = :id
    """)
    suspend fun updateInventoryItem(id: Long, quantity: Float, expiryDate: LocalDate?, locationNote: String?)

    @Query("DELETE FROM inventory_items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM inventory_items")
    fun getAllInventoryItems(): Flow<List<InventoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<InventoryItemEntity>)

    @Query("DELETE FROM inventory_items")
    suspend fun deleteAll()
}

/**
 * Projection model for inventory with item details
 */
data class InventoryWithMedicine(
    @Embedded val inventory: InventoryItemEntity,
    val medicineName: String,
    val groupId: String,
    val form: String,
    val strength: String?,
    val groupLabel: String?,
    val colorKey: String?
)

// ============ GROUP SUMMARY DAO ============

@Dao
interface GroupSummaryDao {
    @Query("""
        SELECT mg.id, mg.label, mg.iconKey, mg.colorKey,
               COUNT(DISTINCT i.id) as totalCount,
               SUM(CASE WHEN i.expiryDate IS NOT NULL AND i.expiryDate < :today THEN 1 ELSE 0 END) as expiredCount,
               SUM(CASE WHEN i.expiryDate IS NOT NULL AND i.expiryDate >= :today AND i.expiryDate < :soonDate THEN 1 ELSE 0 END) as expiringSoonCount
        FROM medicine_groups mg
        LEFT JOIN medicines m ON m.groupId = mg.id
        LEFT JOIN inventory_items i ON i.medicineId = m.id
        GROUP BY mg.id
        ORDER BY mg.label
    """)
    fun getGroupSummaries(today: LocalDate, soonDate: LocalDate): Flow<List<GroupSummary>>
}

/**
 * Summary data for a medicine group
 */
data class GroupSummary(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorKey: String,
    val totalCount: Int,
    val expiredCount: Int,
    val expiringSoonCount: Int
)

// ============ USAGE LOG DAO ============

@Dao
interface UsageLogDao {
    @Insert
    suspend fun insert(log: UsageLogEntity)

    @Query("""
        SELECT u.medicineId, m.name as medicineName, COUNT(*) as usageCount
        FROM usage_logs u
        JOIN medicines m ON m.id = u.medicineId
        WHERE u.actionType = 'TOOK_DOSE'
          AND u.at >= :from
        GROUP BY u.medicineId
        ORDER BY usageCount DESC
        LIMIT :limit
    """)
    fun getTopUsedMedicines(from: String, limit: Int): Flow<List<TopUsedRow>>

    @Query("""
        SELECT * FROM usage_logs 
        ORDER BY at DESC 
        LIMIT :limit
    """)
    fun getRecentLogs(limit: Int): Flow<List<UsageLogEntity>>

    @Query("SELECT * FROM usage_logs WHERE medicineId = :medicineId AND memberId = :memberId AND at >= :since")
    suspend fun getMemberLogsForMedicine(medicineId: Long, memberId: Long, since: String): List<UsageLogEntity>

    @Query("SELECT * FROM usage_logs")
    fun getAllLogs(): Flow<List<UsageLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(logs: List<UsageLogEntity>)

    @Query("DELETE FROM usage_logs")
    suspend fun deleteAll()
}

/**
 * Projection for top used items
 */
data class TopUsedRow(
    val medicineId: Long,
    val medicineName: String,
    val usageCount: Int
)

// ============ MEDICATION SCHEDULE DAO ============

@Dao
interface MedicationScheduleDao {
    @Query("""
        SELECT s.*, m.name as medicineName, m.form, mem.name as memberName
        FROM medication_schedules s
        JOIN medicines m ON m.id = s.medicineId
        LEFT JOIN members mem ON mem.id = s.memberId
        WHERE s.status = 'ACTIVE'
        ORDER BY s.startDate
    """)
    fun getActiveSchedules(): Flow<List<ScheduleWithMedicine>>

    @Query("""
        SELECT s.*, m.name as medicineName, m.form, mem.name as memberName
        FROM medication_schedules s
        JOIN medicines m ON m.id = s.medicineId
        LEFT JOIN members mem ON mem.id = s.memberId
        ORDER BY s.createdAt DESC
    """)
    fun getAllSchedules(): Flow<List<ScheduleWithMedicine>>

    @Query("""
        SELECT s.*, m.name as medicineName, m.form, mem.name as memberName
        FROM medication_schedules s
        JOIN medicines m ON m.id = s.medicineId
        LEFT JOIN members mem ON mem.id = s.memberId
        WHERE s.id = :id
    """)
    fun getScheduleById(id: Long): Flow<ScheduleWithMedicine?>

    @Query("""
        SELECT s.*, m.name as medicineName, m.form, mem.name as memberName
        FROM medication_schedules s
        JOIN medicines m ON m.id = s.medicineId
        LEFT JOIN members mem ON mem.id = s.memberId
        WHERE s.memberId = :memberId
        ORDER BY s.startDate
    """)
    fun getSchedulesForMember(memberId: Long): Flow<List<ScheduleWithMedicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(schedule: MedicationScheduleEntity): Long

    @Query("UPDATE medication_schedules SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: ScheduleStatus)

    @Delete
    suspend fun delete(schedule: MedicationScheduleEntity)

    @Query("SELECT COUNT(*) FROM medication_schedules WHERE status = 'ACTIVE'")
    fun getActiveCount(): Flow<Int>

    @Query("SELECT * FROM medication_schedules")
    fun getAllSchedulesRaw(): Flow<List<MedicationScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<MedicationScheduleEntity>)

    @Query("DELETE FROM medication_schedules")
    suspend fun deleteAll()
}

/**
 * Projection for schedule with item details
 */
data class ScheduleWithMedicine(
    @Embedded val schedule: MedicationScheduleEntity,
    val medicineName: String,
    val form: String,
    val memberName: String?
)

// ============ EMERGENCY KIT DAO ============

@Dao
interface EmergencyKitDao {
    @Query("SELECT * FROM emergency_kits ORDER BY createdAt DESC")
    fun getAllKits(): Flow<List<EmergencyKitEntity>>

    @Query("SELECT * FROM emergency_kits WHERE id = :id")
    fun getKit(id: Long): Flow<EmergencyKitEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKit(kit: EmergencyKitEntity): Long

    @Delete
    suspend fun deleteKit(kit: EmergencyKitEntity)

    @Query("UPDATE emergency_kits SET lastCheckedAt = :dateTime WHERE id = :kitId")
    suspend fun updateLastChecked(kitId: Long, dateTime: LocalDateTime)

    // Kit Items
    @Query("SELECT * FROM kit_items WHERE kitId = :kitId ORDER BY categoryLabel")
    fun getKitItems(kitId: Long): Flow<List<KitItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: KitItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<KitItemEntity>)

    @Delete
    suspend fun deleteItem(item: KitItemEntity)

    @Query("UPDATE kit_items SET isChecked = :checked WHERE id = :itemId")
    suspend fun updateItemChecked(itemId: Long, checked: Boolean)

    @Query("UPDATE kit_items SET medicineId = :medicineId WHERE id = :itemId")
    suspend fun assignMedicine(itemId: Long, medicineId: Long?)

    @Query("SELECT COUNT(*) FROM emergency_kits")
    fun getKitCount(): Flow<Int>
}

/**
 * Kit item with assigned item details
 */
data class KitItemWithMedicine(
    @Embedded val item: KitItemEntity,
    val medicineName: String?,
    val medicineForm: String?,
    val expiryDate: LocalDate?
)
