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

interface ScheduleRepository {
    fun getActiveSchedules(): Flow<List<ScheduleWithDetails>>
    fun getAllSchedules(): Flow<List<ScheduleWithDetails>>
    fun getScheduleById(id: Long): Flow<ScheduleWithDetails?>
    fun getSchedulesForMember(memberId: Long): Flow<List<ScheduleWithDetails>>
    fun getActiveCount(): Flow<Int>
    suspend fun upsert(schedule: MedicationSchedule): Long
    suspend fun updateStatus(id: Long, status: ScheduleStatus)
    suspend fun delete(schedule: MedicationSchedule)
}

interface EmergencyKitRepository {
    fun getAllKits(): Flow<List<EmergencyKit>>
    fun getKitById(id: Long): Flow<EmergencyKit?>
    fun getItemsForKit(kitId: Long): Flow<List<KitItem>>
    suspend fun upsertKit(kit: EmergencyKit): Long
    suspend fun deleteKit(kit: EmergencyKit)
    suspend fun upsertItem(item: KitItem): Long
    suspend fun deleteItem(item: KitItem)
    suspend fun toggleItemChecked(itemId: Long, isChecked: Boolean)
}

interface MedicineNameRepository {
    fun getAllMedicineNames(): Flow<List<MedicineName>>
    fun searchMedicineNames(query: String): Flow<List<MedicineName>>
    suspend fun upsert(medicineName: MedicineName): Long
}

interface ParsedDrugRepository {
    fun getAllParsedDrugs(): Flow<List<ParsedDrug>>
    fun searchByName(query: String): Flow<List<ParsedDrug>>
    suspend fun upsert(drug: ParsedDrug): Long
    suspend fun incrementScanCount(id: Long)
    suspend fun incrementConfirmCount(id: Long)
}
