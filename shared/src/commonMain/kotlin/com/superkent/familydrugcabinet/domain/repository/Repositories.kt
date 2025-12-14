package com.superkent.familydrugcabinet.domain.repository

import com.superkent.familydrugcabinet.domain.model.*
import kotlinx.coroutines.flow.Flow

interface MemberRepository {
    fun getAllMembers(): Flow<List<Member>>
    fun getMember(id: Long): Flow<Member?>
    suspend fun upsert(member: Member): Long
    suspend fun delete(member: Member)
}

interface MedicineRepository {
    fun getAllMedicines(): Flow<List<InventoryWithMedicine>>
    fun getAllCabinets(): Flow<List<CabinetEntity>> // Added
    fun getGroupSummaries(): Flow<List<GroupSummary>> // Added
    fun getDrugMonograph(activeIngredient: String): Flow<DrugMonograph?>
    fun getDrugMonographById(id: Long): Flow<DrugMonograph?>
    suspend fun searchMonographs(query: String): List<DrugMonograph>
}

interface InventoryRepository {
    fun getAllInventory(): Flow<List<InventoryWithMedicine>>
    fun getExpiringSoon(daysThreshold: Int = 30): Flow<List<InventoryWithMedicine>>
    suspend fun updateQuantity(id: Long, newQuantity: Float)
}

interface SafetyRepository {
    fun getAllRules(): Flow<List<EssentialMedicineRule>>
    fun getInteractionsFor(ingredients: List<String>): Flow<List<DrugInteraction>>
}

interface UsageLogRepository {
    fun getLogsForMember(memberId: Long): Flow<List<UsageLog>>
    fun getLogsForMedicine(medicineId: Long): Flow<List<UsageLog>>
    suspend fun logUsage(log: UsageLog)
}
