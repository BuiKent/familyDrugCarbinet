package com.superkent.familydrugcabinet.data.repository

import com.superkent.familydrugcabinet.data.local.dao.*
import com.superkent.familydrugcabinet.domain.model.*
import com.superkent.familydrugcabinet.domain.repository.InventoryRepository
import com.superkent.familydrugcabinet.domain.repository.MedicineRepository
import com.superkent.familydrugcabinet.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

// Java Time Imports (Aliased to avoid conflict)
import java.time.LocalDate as JLocalDate
import java.time.LocalDateTime as JLocalDateTime

// Kotlin Time Imports
import kotlinx.datetime.LocalDate as KLocalDate
import kotlinx.datetime.LocalDateTime as KLocalDateTime

// Aliases for DAO/DB classes
import com.superkent.familydrugcabinet.data.local.dao.GroupSummary as DaoGroupSummary
import com.superkent.familydrugcabinet.data.local.dao.InventoryWithMedicine as DaoInventoryWithMedicine
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity as DbMemberEntity
import com.superkent.familydrugcabinet.data.local.entity.CabinetEntity as DbCabinetEntity
import com.superkent.familydrugcabinet.data.local.entity.InventoryItemEntity as DbInventoryEntity
import com.superkent.familydrugcabinet.data.local.entity.DrugInteractionEntity as DbDrugInteractionEntity
import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity as DbDrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity as DbInteractionSeverity

object Mappers {
    fun toDomain(entity: DbMemberEntity): Member {
        return Member(
            id = entity.id,
            name = entity.name,
            yearOfBirth = entity.yearOfBirth,
            weightKg = entity.weightKg,
            notes = entity.notes,
            hasLiverIssue = entity.hasLiverIssue,
            hasKidneyIssue = entity.hasKidneyIssue,
            allergies = entity.allergies,
            chronicConditions = entity.chronicConditions,
            isPregnant = entity.isPregnant,
            isBreastfeeding = entity.isBreastfeeding
        )
    }

    fun toDomain(entity: DbCabinetEntity): CabinetEntity {
        return CabinetEntity(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            type = "family" // Default
        )
    }
    
    fun toDomain(dto: DaoGroupSummary): GroupSummary {
        return GroupSummary(
            id = dto.id,
            label = dto.label,
            iconKey = dto.iconKey,
            colorKey = dto.colorKey,
            totalCount = dto.totalCount,
            expiringSoonCount = dto.expiringSoonCount,
            expiredCount = dto.expiredCount
        )
    }
    
    fun toDomain(dto: DaoInventoryWithMedicine): InventoryWithMedicine {
        val inv = dto.inventory
        return InventoryWithMedicine(
            inventory = InventoryItem(
                id = inv.id,
                medicineId = inv.medicineId,
                cabinetId = inv.cabinetId,
                quantity = inv.quantity,
                unit = inv.unit,
                expiryDate = inv.expiryDate?.toKotlinLocalDate(),
                locationNote = inv.locationNote
            ),
            medicineName = dto.medicineName,
            groupId = dto.groupId,
            form = dto.form,
            strength = dto.strength,
            groupLabel = dto.groupLabel,
            colorKey = dto.colorKey,
            activeIngredient = dto.activeIngredient
        )
    }
    
    fun toDomain(entity: DbDrugInteractionEntity): DrugInteraction {
        val domainSeverity = when(entity.severity) {
            DbInteractionSeverity.HIGH -> InteractionSeverity.HIGH
            DbInteractionSeverity.MODERATE -> InteractionSeverity.MODERATE
            DbInteractionSeverity.LOW -> InteractionSeverity.LOW
        }
        
        return DrugInteraction(
            id = entity.id,
            drugA = entity.drugA,
            drugB = entity.drugB,
            severity = domainSeverity,
            description = entity.description,
            recommendation = entity.recommendation,
            source = entity.source
        )
    }

    fun toDomain(entity: DbDrugMonographEntity): DrugMonograph {
        return DrugMonograph(
            id = entity.id,
            activeIngredient = entity.activeIngredient,
            therapeuticClass = entity.therapeuticClass,
            indicationsSummary = entity.indicationsSummary,
            safetySummary = entity.safetySummary,
            commonSideEffects = entity.commonSideEffects,
            specialWarnings = entity.specialWarnings,
            tags = entity.tags,
            maxSingleDoseMg = entity.maxSingleDoseMg,
            maxDailyDoseMg = entity.maxDailyDoseMg,
            minIntervalHours = entity.minIntervalHours,
            childMaxMgPerKg = entity.childMaxMgPerKg,
            childMaxDailyMgPerKg = entity.childMaxDailyMgPerKg,
            elderlyMaxDailyMg = entity.elderlyMaxDailyMg
        )
    }
    
    fun toDomain(entity: com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity): UsageLog {
         return UsageLog(
            id = entity.id,
            medicineId = entity.medicineId,
            memberId = entity.memberId,
            actionType = entity.actionType.name,
            amount = entity.amount,
            unit = entity.unit,
            at = entity.at.toKotlinLocalDateTime(),
            notes = entity.notes
        )
    }
    
    fun toDomain(entity: com.superkent.familydrugcabinet.data.local.entity.EssentialMedicineRuleEntity): EssentialMedicineRule {
        return EssentialMedicineRule(
            ruleId = entity.ruleId,
            targetCondition = entity.targetCondition,
            recommendedIngredients = entity.recommendedIngredients,
            priority = entity.priority,
            reason = entity.reason,
            categoryHint = entity.categoryHint
        )
    }
}

// Extensions for Date Conversion
fun JLocalDate.toKotlinLocalDate(): KLocalDate {
    return KLocalDate(this.year, this.monthValue, this.dayOfMonth)
}

fun JLocalDateTime.toKotlinLocalDateTime(): KLocalDateTime {
    return KLocalDateTime(
        this.year, this.monthValue, this.dayOfMonth, 
        this.hour, this.minute, this.second, this.nano
    )
}

class AndroidMedicineRepository(
    private val medicineDao: MedicineDao,
    private val cabinetDao: CabinetDao,
    private val groupSummaryDao: GroupSummaryDao,
    private val drugMonographDao: DrugMonographDao,
    private val inventoryDao: InventoryDao
) : MedicineRepository {
    override fun getAllMedicines(): Flow<List<InventoryWithMedicine>> {
        return inventoryDao.getAllInventoryWithMedicine().map { list ->
             list.map { Mappers.toDomain(it) }
        }
    }

    override fun getAllCabinets(): Flow<List<CabinetEntity>> {
        return cabinetDao.getAllCabinets().map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getGroupSummaries(): Flow<List<GroupSummary>> {
        val today = JLocalDate.now()
        val soonDate = today.plusDays(90)
        return groupSummaryDao.getGroupSummaries(today, soonDate).map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getDrugMonograph(activeIngredient: String): Flow<DrugMonograph?> {
       return drugMonographDao.searchMonographs(activeIngredient).map { list ->
           val entity = list.firstOrNull { it.activeIngredient.equals(activeIngredient, ignoreCase = true) }
           entity?.let { Mappers.toDomain(it) }
       }
    }

    override fun getDrugMonographById(id: Long): Flow<DrugMonograph?> {
        return drugMonographDao.getMonograph(id).map { it?.let { Mappers.toDomain(it) } }
    }

    override suspend fun searchMonographs(query: String): List<DrugMonograph> {
         return drugMonographDao.searchMonographs(query).first().map { Mappers.toDomain(it) }
    }
}

class AndroidInventoryRepository(
    private val inventoryDao: InventoryDao
) : InventoryRepository {
    override fun getAllInventory(): Flow<List<InventoryWithMedicine>> {
        return inventoryDao.getAllInventoryWithMedicine().map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getExpiringSoon(daysThreshold: Int): Flow<List<InventoryWithMedicine>> {
        val today = JLocalDate.now()
        val targetDate = today.plusDays(daysThreshold.toLong())
        return inventoryDao.getExpiringBetween(today.toString(), targetDate.toString()).map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override suspend fun updateQuantity(id: Long, newQuantity: Float) {
        inventoryDao.updateQuantity(id, newQuantity)
    }
}

class SafetyRepositoryImpl(
    private val drugInteractionDao: DrugInteractionDao,
    private val drugMonographDao: DrugMonographDao,
    private val essentialMedicineRuleDao: EssentialMedicineRuleDao
) : SafetyRepository {
    override fun getAllRules(): Flow<List<EssentialMedicineRule>> {
        return essentialMedicineRuleDao.getAllRules().map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getInteractionsFor(ingredients: List<String>): Flow<List<DrugInteraction>> {
        if (ingredients.isEmpty()) return flowOf(emptyList())
        return drugInteractionDao.getInteractionsForMultiple(ingredients).map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }
}

class AndroidMemberRepository(
    private val memberDao: MemberDao
) : com.superkent.familydrugcabinet.domain.repository.MemberRepository {
    override fun getAllMembers(): Flow<List<Member>> {
        return memberDao.getAllMembers().map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getMember(id: Long): Flow<Member?> {
        return memberDao.getMember(id).map { it?.let { Mappers.toDomain(it) } }
    }

    override suspend fun upsert(member: Member): Long {
        val entity = com.superkent.familydrugcabinet.data.local.entity.MemberEntity(
            id = member.id,
            name = member.name,
            yearOfBirth = member.yearOfBirth,
            weightKg = member.weightKg,
            notes = member.notes,
            hasLiverIssue = member.hasLiverIssue,
            hasKidneyIssue = member.hasKidneyIssue,
            allergies = member.allergies,
            chronicConditions = member.chronicConditions,
            isPregnant = member.isPregnant,
            isBreastfeeding = member.isBreastfeeding
        )
        return memberDao.upsert(entity)
    }

    override suspend fun delete(member: Member) {
        val entity = com.superkent.familydrugcabinet.data.local.entity.MemberEntity(
            id = member.id,
            name = member.name,
            yearOfBirth = member.yearOfBirth,
            weightKg = member.weightKg,
            notes = member.notes,
            hasLiverIssue = member.hasLiverIssue,
            hasKidneyIssue = member.hasKidneyIssue,
            allergies = member.allergies,
            chronicConditions = member.chronicConditions,
            isPregnant = member.isPregnant,
            isBreastfeeding = member.isBreastfeeding
        )
        memberDao.delete(entity)
    }
}

class AndroidUsageLogRepository(
    private val usageLogDao: UsageLogDao
) : com.superkent.familydrugcabinet.domain.repository.UsageLogRepository {
    override fun getLogsForMember(memberId: Long): Flow<List<UsageLog>> {
        return usageLogDao.getAllLogs().map { list ->
            list.filter { it.memberId == memberId }.map { Mappers.toDomain(it) }
        }
    }

    override fun getLogsForMedicine(medicineId: Long): Flow<List<UsageLog>> {
        return usageLogDao.getAllLogs().map { list ->
            list.filter { it.medicineId == medicineId }.map { Mappers.toDomain(it) }
        }
    }

    override suspend fun logUsage(log: UsageLog) {
        val entity = com.superkent.familydrugcabinet.data.local.entity.UsageLogEntity(
            id = if (log.id == 0L) 0 else log.id,
            medicineId = log.medicineId,
            memberId = log.memberId,
            actionType = try { 
                com.superkent.familydrugcabinet.data.local.entity.UsageActionType.valueOf(log.actionType) 
            } catch (e: Exception) { 
                com.superkent.familydrugcabinet.data.local.entity.UsageActionType.TOOK_DOSE 
            },
            amount = log.amount,
            unit = log.unit,
            at = JLocalDateTime.of(log.at.year, log.at.monthNumber, log.at.dayOfMonth, log.at.hour, log.at.minute, log.at.second),
            notes = log.notes
        )
        usageLogDao.insert(entity)
    }
}

// ============ SCHEDULE REPOSITORY ============

class AndroidScheduleRepository(
    private val scheduleDao: MedicationScheduleDao
) : com.superkent.familydrugcabinet.domain.repository.ScheduleRepository {
    
    override fun getActiveSchedules(): Flow<List<ScheduleWithDetails>> {
        return scheduleDao.getActiveSchedules().map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override fun getAllSchedules(): Flow<List<ScheduleWithDetails>> {
        return scheduleDao.getAllSchedules().map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override fun getScheduleById(id: Long): Flow<ScheduleWithDetails?> {
        return scheduleDao.getScheduleById(id).map { it?.let { toDomain(it) } }
    }
    
    override fun getSchedulesForMember(memberId: Long): Flow<List<ScheduleWithDetails>> {
        return scheduleDao.getSchedulesForMember(memberId).map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override fun getActiveCount(): Flow<Int> = scheduleDao.getActiveCount()
    
    override suspend fun upsert(schedule: MedicationSchedule): Long {
        val entity = com.superkent.familydrugcabinet.data.local.entity.MedicationScheduleEntity(
            id = schedule.id,
            medicineId = schedule.medicineId,
            memberId = schedule.memberId,
            dosage = schedule.dosage,
            dosageUnit = schedule.dosageUnit,
            timesPerDay = schedule.timesPerDay,
            reminderTimes = schedule.reminderTimes,
            startDate = java.time.LocalDate.of(schedule.startDate.year, schedule.startDate.monthNumber, schedule.startDate.dayOfMonth),
            endDate = schedule.endDate?.let { java.time.LocalDate.of(it.year, it.monthNumber, it.dayOfMonth) },
            status = com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus.valueOf(schedule.status.name),
            notes = schedule.notes,
            createdAt = JLocalDateTime.of(schedule.createdAt.year, schedule.createdAt.monthNumber, schedule.createdAt.dayOfMonth, schedule.createdAt.hour, schedule.createdAt.minute, schedule.createdAt.second),
            subtractFromInventory = schedule.subtractFromInventory
        )
        return scheduleDao.upsert(entity)
    }
    
    override suspend fun updateStatus(id: Long, status: ScheduleStatus) {
        scheduleDao.updateStatus(id, com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus.valueOf(status.name))
    }
    
    override suspend fun delete(schedule: MedicationSchedule) {
        scheduleDao.delete(com.superkent.familydrugcabinet.data.local.entity.MedicationScheduleEntity(
            id = schedule.id,
            medicineId = schedule.medicineId,
            memberId = schedule.memberId,
            dosage = schedule.dosage,
            dosageUnit = schedule.dosageUnit,
            timesPerDay = schedule.timesPerDay,
            reminderTimes = schedule.reminderTimes,
            startDate = java.time.LocalDate.of(schedule.startDate.year, schedule.startDate.monthNumber, schedule.startDate.dayOfMonth),
            endDate = schedule.endDate?.let { java.time.LocalDate.of(it.year, it.monthNumber, it.dayOfMonth) },
            status = com.superkent.familydrugcabinet.data.local.entity.ScheduleStatus.valueOf(schedule.status.name),
            notes = schedule.notes,
            createdAt = JLocalDateTime.of(schedule.createdAt.year, schedule.createdAt.monthNumber, schedule.createdAt.dayOfMonth, schedule.createdAt.hour, schedule.createdAt.minute, schedule.createdAt.second),
            subtractFromInventory = schedule.subtractFromInventory
        ))
    }
    
    private fun toDomain(dto: ScheduleWithMedicine): ScheduleWithDetails {
        val s = dto.schedule
        return ScheduleWithDetails(
            schedule = MedicationSchedule(
                id = s.id,
                medicineId = s.medicineId,
                memberId = s.memberId,
                dosage = s.dosage,
                dosageUnit = s.dosageUnit,
                timesPerDay = s.timesPerDay,
                reminderTimes = s.reminderTimes,
                startDate = s.startDate.toKotlinLocalDate(),
                endDate = s.endDate?.toKotlinLocalDate(),
                status = ScheduleStatus.valueOf(s.status.name),
                notes = s.notes,
                createdAt = s.createdAt.toKotlinLocalDateTime(),
                subtractFromInventory = s.subtractFromInventory
            ),
            medicineName = dto.medicineName,
            form = dto.form,
            memberName = dto.memberName
        )
    }
}

// ============ EMERGENCY KIT REPOSITORY ============

class AndroidEmergencyKitRepository(
    private val emergencyKitDao: EmergencyKitDao
) : com.superkent.familydrugcabinet.domain.repository.EmergencyKitRepository {
    
    override fun getAllKits(): Flow<List<EmergencyKit>> {
        return emergencyKitDao.getAllKits().map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override fun getKitById(id: Long): Flow<EmergencyKit?> {
        return emergencyKitDao.getKit(id).map { it?.let { toDomain(it) } }
    }
    
    override fun getItemsForKit(kitId: Long): Flow<List<KitItem>> {
        return emergencyKitDao.getKitItems(kitId).map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override suspend fun upsertKit(kit: EmergencyKit): Long {
        val entity = com.superkent.familydrugcabinet.data.local.entity.EmergencyKitEntity(
            id = kit.id,
            name = kit.name,
            type = com.superkent.familydrugcabinet.data.local.entity.KitType.valueOf(kit.type.name),
            iconEmoji = kit.iconEmoji,
            createdAt = JLocalDateTime.of(kit.createdAt.year, kit.createdAt.monthNumber, kit.createdAt.dayOfMonth, kit.createdAt.hour, kit.createdAt.minute, kit.createdAt.second),
            lastCheckedAt = kit.lastCheckedAt?.let { JLocalDateTime.of(it.year, it.monthNumber, it.dayOfMonth, it.hour, it.minute, it.second) },
            notes = kit.notes
        )
        return emergencyKitDao.upsertKit(entity)
    }
    
    override suspend fun deleteKit(kit: EmergencyKit) {
        emergencyKitDao.deleteKit(com.superkent.familydrugcabinet.data.local.entity.EmergencyKitEntity(
            id = kit.id,
            name = kit.name,
            type = com.superkent.familydrugcabinet.data.local.entity.KitType.valueOf(kit.type.name),
            iconEmoji = kit.iconEmoji,
            createdAt = JLocalDateTime.of(kit.createdAt.year, kit.createdAt.monthNumber, kit.createdAt.dayOfMonth, kit.createdAt.hour, kit.createdAt.minute, kit.createdAt.second),
            lastCheckedAt = kit.lastCheckedAt?.let { JLocalDateTime.of(it.year, it.monthNumber, it.dayOfMonth, it.hour, it.minute, it.second) },
            notes = kit.notes
        ))
    }
    
    override suspend fun upsertItem(item: KitItem): Long {
        val entity = com.superkent.familydrugcabinet.data.local.entity.KitItemEntity(
            id = item.id,
            kitId = item.kitId,
            categoryLabel = item.categoryLabel,
            medicineId = item.medicineId,
            isChecked = item.isChecked,
            requiredQuantity = item.requiredQuantity,
            notes = item.notes
        )
        return emergencyKitDao.upsertItem(entity)
    }
    
    override suspend fun deleteItem(item: KitItem) {
        emergencyKitDao.deleteItem(com.superkent.familydrugcabinet.data.local.entity.KitItemEntity(
            id = item.id,
            kitId = item.kitId,
            categoryLabel = item.categoryLabel,
            medicineId = item.medicineId,
            isChecked = item.isChecked,
            requiredQuantity = item.requiredQuantity,
            notes = item.notes
        ))
    }
    
    override suspend fun toggleItemChecked(itemId: Long, isChecked: Boolean) {
        emergencyKitDao.updateItemChecked(itemId, isChecked)
    }
    
    private fun toDomain(entity: com.superkent.familydrugcabinet.data.local.entity.EmergencyKitEntity): EmergencyKit {
        return EmergencyKit(
            id = entity.id,
            name = entity.name,
            type = KitType.valueOf(entity.type.name),
            iconEmoji = entity.iconEmoji,
            createdAt = entity.createdAt.toKotlinLocalDateTime(),
            lastCheckedAt = entity.lastCheckedAt?.toKotlinLocalDateTime(),
            notes = entity.notes
        )
    }
    
    private fun toDomain(entity: com.superkent.familydrugcabinet.data.local.entity.KitItemEntity): KitItem {
        return KitItem(
            id = entity.id,
            kitId = entity.kitId,
            categoryLabel = entity.categoryLabel,
            medicineId = entity.medicineId,
            isChecked = entity.isChecked,
            requiredQuantity = entity.requiredQuantity,
            notes = entity.notes
        )
    }
}

// ============ MEDICINE NAME REPOSITORY ============

class AndroidMedicineNameRepository(
    private val medicineNameDao: MedicineNameDao
) : com.superkent.familydrugcabinet.domain.repository.MedicineNameRepository {
    
    override fun getAllMedicineNames(): Flow<List<MedicineName>> {
        return medicineNameDao.getAllNames().map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override fun searchMedicineNames(query: String): Flow<List<MedicineName>> {
        return flow {
            emit(medicineNameDao.searchByName(query).map { toDomain(it) })
        }
    }
    
    override suspend fun upsert(medicineName: MedicineName): Long {
        val entity = com.superkent.familydrugcabinet.data.local.entity.MedicineNameEntity(
            id = medicineName.id,
            name = medicineName.name,
            aliases = medicineName.aliases,
            category = medicineName.category
        )
        medicineNameDao.insert(entity)
        return medicineName.id
    }
    
    private fun toDomain(entity: com.superkent.familydrugcabinet.data.local.entity.MedicineNameEntity): MedicineName {
        return MedicineName(
            id = entity.id,
            name = entity.name,
            aliases = entity.aliases,
            category = entity.category
        )
    }
}

// ============ PARSED DRUG REPOSITORY ============

class AndroidParsedDrugRepository(
    private val parsedDrugDao: ParsedDrugDao
) : com.superkent.familydrugcabinet.domain.repository.ParsedDrugRepository {
    
    override fun getAllParsedDrugs(): Flow<List<ParsedDrug>> {
        return parsedDrugDao.getAllParsedDrugs().map { list ->
            list.map { toDomain(it) }
        }
    }
    
    override fun searchByName(query: String): Flow<List<ParsedDrug>> {
        return flow {
            emit(parsedDrugDao.searchByName(query).map { toDomain(it) })
        }
    }
    
    override suspend fun upsert(drug: ParsedDrug): Long {
        val entity = com.superkent.familydrugcabinet.data.local.entity.ParsedDrugEntity(
            id = drug.id,
            originalName = drug.originalName,
            normalizedName = drug.normalizedName,
            activeIngredient = drug.activeIngredient,
            manufacturer = drug.manufacturer,
            strength = drug.strength,
            formKey = drug.formKey,
            scanCount = drug.scanCount,
            confirmCount = drug.confirmCount,
            confidenceScore = drug.confidenceScore,
            detectedLanguage = drug.detectedLanguage,
            firstSeenAt = JLocalDateTime.of(drug.firstSeenAt.year, drug.firstSeenAt.monthNumber, drug.firstSeenAt.dayOfMonth, drug.firstSeenAt.hour, drug.firstSeenAt.minute, drug.firstSeenAt.second),
            lastSeenAt = JLocalDateTime.of(drug.lastSeenAt.year, drug.lastSeenAt.monthNumber, drug.lastSeenAt.dayOfMonth, drug.lastSeenAt.hour, drug.lastSeenAt.minute, drug.lastSeenAt.second),
            rawTextSample = drug.rawTextSample
        )
        return parsedDrugDao.upsertParsedDrug(entity)
    }
    
    override suspend fun incrementScanCount(id: Long) {
        parsedDrugDao.incrementScanCount(id, java.time.LocalDateTime.now().toString())
    }
    
    override suspend fun incrementConfirmCount(id: Long) {
        parsedDrugDao.incrementConfirmCount(id)
    }
    
    private fun toDomain(entity: com.superkent.familydrugcabinet.data.local.entity.ParsedDrugEntity): ParsedDrug {
        return ParsedDrug(
            id = entity.id,
            originalName = entity.originalName,
            normalizedName = entity.normalizedName,
            activeIngredient = entity.activeIngredient,
            manufacturer = entity.manufacturer,
            strength = entity.strength,
            formKey = entity.formKey,
            scanCount = entity.scanCount,
            confirmCount = entity.confirmCount,
            confidenceScore = entity.confidenceScore,
            detectedLanguage = entity.detectedLanguage,
            firstSeenAt = entity.firstSeenAt.toKotlinLocalDateTime(),
            lastSeenAt = entity.lastSeenAt.toKotlinLocalDateTime(),
            rawTextSample = entity.rawTextSample
        )
    }
}
