package com.superkent.familydrugcabinet.data.repository

import com.superkent.familydrugcabinet.data.local.dao.*
import com.superkent.familydrugcabinet.domain.model.*
import com.superkent.familydrugcabinet.domain.repository.InventoryRepository
import com.superkent.familydrugcabinet.domain.repository.MedicineRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import kotlinx.datetime.toKotlinLocalDate

// Aliases for DAO/DB classes to avoid conflict with Domain classes
import com.superkent.familydrugcabinet.data.local.dao.GroupSummary as DaoGroupSummary
import com.superkent.familydrugcabinet.data.local.dao.InventoryWithMedicine as DaoInventoryWithMedicine
import com.superkent.familydrugcabinet.data.local.entity.MemberEntity as DbMemberEntity
import com.superkent.familydrugcabinet.data.local.entity.CabinetEntity as DbCabinetEntity
import com.superkent.familydrugcabinet.data.local.entity.InventoryItemEntity as DbInventoryEntity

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
            type = "family" // Default to family as DB doesn't have type yet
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
}

class AndroidMedicineRepository(
    private val medicineDao: MedicineDao,
    private val cabinetDao: CabinetDao,
    private val groupSummaryDao: GroupSummaryDao
) : MedicineRepository {
    override fun getAllMedicines(): Flow<List<InventoryWithMedicine>> {
        return kotlinx.coroutines.flow.flowOf(emptyList()) 
    }

    override fun getAllCabinets(): Flow<List<CabinetEntity>> {
        return cabinetDao.getAllCabinets().map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getGroupSummaries(): Flow<List<GroupSummary>> {
        val today = LocalDate.now()
        val soonDate = today.plusDays(90)
        return groupSummaryDao.getGroupSummaries(today, soonDate).map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override fun getDrugMonograph(activeIngredient: String): Flow<DrugMonograph?> {
        return kotlinx.coroutines.flow.flowOf(null) 
    }

    override fun getDrugMonographById(id: Long): Flow<DrugMonograph?> {
        return kotlinx.coroutines.flow.flowOf(null) 
    }

    override suspend fun searchMonographs(query: String): List<DrugMonograph> {
        return emptyList() 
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
        val today = LocalDate.now()
        val targetDate = today.plusDays(daysThreshold.toLong())
        return inventoryDao.getExpiringBetween(today.toString(), targetDate.toString()).map { list ->
            list.map { Mappers.toDomain(it) }
        }
    }

    override suspend fun updateQuantity(id: Long, newQuantity: Float) {
        inventoryDao.updateQuantity(id, newQuantity)
    }
}

