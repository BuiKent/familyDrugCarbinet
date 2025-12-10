package com.superkent.familydrugcabinet.data.repository

import com.superkent.familydrugcabinet.data.local.dao.*
import com.superkent.familydrugcabinet.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Repository interface for medicine cabinet operations
 */
interface MedicineRepository {
    // Groups
    fun getAllGroups(): Flow<List<MedicineGroupEntity>>
    fun getGroupSummaries(): Flow<List<GroupSummary>>
    
    // Cabinets
    fun getAllCabinets(): Flow<List<CabinetEntity>>
    suspend fun upsertCabinet(cabinet: CabinetEntity): Long
    
    // Members
    fun getAllMembers(): Flow<List<MemberEntity>>
    suspend fun upsertMember(member: MemberEntity): Long
    
    // Medicines
    fun getAllMedicines(): Flow<List<MedicineEntity>>
    fun getMedicinesByGroup(groupId: String): Flow<List<MedicineEntity>>
    fun searchMedicines(query: String): Flow<List<MedicineEntity>>
    suspend fun upsertMedicine(medicine: MedicineEntity): Long
    suspend fun deleteMedicine(medicine: MedicineEntity)
    
    // Inventory
    fun getAllInventory(): Flow<List<InventoryWithMedicine>>
    fun getInventoryForGroup(groupId: String): Flow<List<InventoryWithMedicine>>
    fun getInventoryForMedicine(medicineId: Long): Flow<List<InventoryWithMedicine>>
    fun getTotalCount(): Flow<Int>
    fun getExpiredCount(): Flow<Int>
    fun getExpiringSoonCount(): Flow<Int>
    suspend fun upsertInventory(item: InventoryItemEntity): Long
    suspend fun updateQuantity(id: Long, quantity: Float)
    suspend fun deleteInventory(item: InventoryItemEntity)
    
    // Drug Reference
    fun searchDrugMonographs(query: String): Flow<List<DrugMonographEntity>>
    fun getMonographsByClass(therapeuticClass: String): Flow<List<DrugMonographEntity>>
    fun getMonograph(id: Long): Flow<DrugMonographEntity?>
    fun getAllTherapeuticClasses(): Flow<List<String>>
    
    // Usage Logs
    fun getTopUsedMedicines(days: Int, limit: Int = 5): Flow<List<TopUsedRow>>
    fun getRecentLogs(limit: Int): Flow<List<UsageLogEntity>>
    suspend fun logUsage(
        medicineId: Long,
        memberId: Long?,
        action: UsageActionType,
        amount: Float?,
        unit: String?,
        note: String?
    )
    suspend fun getMemberLogsForMedicine(medicineId: Long, memberId: Long, since: LocalDateTime): List<UsageLogEntity>
}

/**
 * Implementation of MedicineRepository
 */
class MedicineRepositoryImpl(
    private val cabinetDao: CabinetDao,
    private val memberDao: MemberDao,
    private val medicineGroupDao: MedicineGroupDao,
    private val drugMonographDao: DrugMonographDao,
    private val medicineDao: MedicineDao,
    private val inventoryDao: InventoryDao,
    private val usageLogDao: UsageLogDao,
    private val groupSummaryDao: GroupSummaryDao
) : MedicineRepository {

    // ============ GROUPS ============
    
    override fun getAllGroups(): Flow<List<MedicineGroupEntity>> =
        medicineGroupDao.getAllGroups()

    override fun getGroupSummaries(): Flow<List<GroupSummary>> {
        val today = LocalDate.now()
        val soonDate = today.plusDays(90) // 90 days warning
        return groupSummaryDao.getGroupSummaries(today, soonDate)
    }

    // ============ CABINETS ============
    
    override fun getAllCabinets(): Flow<List<CabinetEntity>> =
        cabinetDao.getAllCabinets()

    override suspend fun upsertCabinet(cabinet: CabinetEntity): Long =
        cabinetDao.upsert(cabinet)

    // ============ MEMBERS ============
    
    override fun getAllMembers(): Flow<List<MemberEntity>> =
        memberDao.getAllMembers()

    override suspend fun upsertMember(member: MemberEntity): Long =
        memberDao.upsert(member)

    // ============ MEDICINES ============
    
    override fun getAllMedicines(): Flow<List<MedicineEntity>> =
        medicineDao.getAllMedicines()

    override fun getMedicinesByGroup(groupId: String): Flow<List<MedicineEntity>> =
        medicineDao.getMedicinesByGroup(groupId)

    override fun searchMedicines(query: String): Flow<List<MedicineEntity>> =
        medicineDao.searchMedicines(query)

    override suspend fun upsertMedicine(medicine: MedicineEntity): Long =
        medicineDao.upsert(medicine)

    override suspend fun deleteMedicine(medicine: MedicineEntity) =
        medicineDao.delete(medicine)

    // ============ INVENTORY ============
    
    override fun getAllInventory(): Flow<List<InventoryWithMedicine>> =
        inventoryDao.getAllInventoryWithMedicine()

    override fun getInventoryForGroup(groupId: String): Flow<List<InventoryWithMedicine>> =
        inventoryDao.getInventoryForGroup(groupId)

    override fun getInventoryForMedicine(medicineId: Long): Flow<List<InventoryWithMedicine>> =
        inventoryDao.getInventoryForMedicine(medicineId)

    override fun getTotalCount(): Flow<Int> =
        inventoryDao.getTotalCount()

    override fun getExpiredCount(): Flow<Int> =
        inventoryDao.getExpiredCount(LocalDate.now())

    override fun getExpiringSoonCount(): Flow<Int> {
        val today = LocalDate.now()
        return inventoryDao.getExpiringSoonCount(today, today.plusDays(90))
    }

    override suspend fun upsertInventory(item: InventoryItemEntity): Long =
        inventoryDao.upsert(item)

    override suspend fun updateQuantity(id: Long, quantity: Float) =
        inventoryDao.updateQuantity(id, quantity)

    override suspend fun deleteInventory(item: InventoryItemEntity) =
        inventoryDao.delete(item)

    // ============ DRUG REFERENCE ============
    
    override fun searchDrugMonographs(query: String): Flow<List<DrugMonographEntity>> =
        drugMonographDao.searchMonographs(query)

    override fun getMonographsByClass(therapeuticClass: String): Flow<List<DrugMonographEntity>> =
        drugMonographDao.getMonographsByClass(therapeuticClass)

    override fun getMonograph(id: Long): Flow<DrugMonographEntity?> =
        drugMonographDao.getMonograph(id)

    override fun getAllTherapeuticClasses(): Flow<List<String>> =
        drugMonographDao.getAllTherapeuticClasses()

    // ============ USAGE LOGS ============
    
    override fun getTopUsedMedicines(days: Int, limit: Int): Flow<List<TopUsedRow>> {
        val from = LocalDateTime.now().minusDays(days.toLong()).toString()
        return usageLogDao.getTopUsedMedicines(from, limit)
    }

    override fun getRecentLogs(limit: Int): Flow<List<UsageLogEntity>> =
        usageLogDao.getRecentLogs(limit)

    override suspend fun logUsage(
        medicineId: Long,
        memberId: Long?,
        action: UsageActionType,
        amount: Float?,
        unit: String?,
        note: String?
    ) {
        usageLogDao.insert(
            UsageLogEntity(
                medicineId = medicineId,
                memberId = memberId,
                actionType = action,
                amount = amount,
                unit = unit,
                at = LocalDateTime.now(),
                notes = note
            )
        )
    }

    override suspend fun getMemberLogsForMedicine(
        medicineId: Long, 
        memberId: Long, 
        since: LocalDateTime
    ): List<UsageLogEntity> {
        return usageLogDao.getMemberLogsForMedicine(medicineId, memberId, since.toString())
    }
}
