package com.superkent.familydrugcabinet.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.superkent.familydrugcabinet.data.local.dao.*
import com.superkent.familydrugcabinet.data.local.entity.*

@Database(
    entities = [
        CabinetEntity::class,
        MemberEntity::class,
        MedicineGroupEntity::class,
        DrugMonographEntity::class,
        MedicineEntity::class,
        InventoryItemEntity::class,
        UsageLogEntity::class,
        MedicationScheduleEntity::class,
        EmergencyKitEntity::class,
        KitItemEntity::class,
        DrugInteractionEntity::class,
        EssentialMedicineRuleEntity::class,
        MedicineNameEntity::class,
        ParsedDrugEntity::class
    ],
    version = 8,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun cabinetDao(): CabinetDao
    abstract fun memberDao(): MemberDao
    abstract fun medicineGroupDao(): MedicineGroupDao
    abstract fun drugMonographDao(): DrugMonographDao
    abstract fun medicineDao(): MedicineDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun usageLogDao(): UsageLogDao
    abstract fun groupSummaryDao(): GroupSummaryDao
    abstract fun medicationScheduleDao(): MedicationScheduleDao
    abstract fun emergencyKitDao(): EmergencyKitDao
    abstract fun drugInteractionDao(): DrugInteractionDao
    abstract fun essentialMedicineRuleDao(): EssentialMedicineRuleDao
    abstract fun medicineNameDao(): MedicineNameDao
    abstract fun parsedDrugDao(): ParsedDrugDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "family_drug_cabinet.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
