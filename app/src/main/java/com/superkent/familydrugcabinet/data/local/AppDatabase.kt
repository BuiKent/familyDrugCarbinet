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
        MedicineEntity::class,
        InventoryItemEntity::class,
        UsageLogEntity::class,
        MedicationScheduleEntity::class,
        EmergencyKitEntity::class,
        KitItemEntity::class
    ],
    version = 9,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun cabinetDao(): CabinetDao
    abstract fun memberDao(): MemberDao
    abstract fun medicineGroupDao(): MedicineGroupDao
    abstract fun medicineDao(): MedicineDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun usageLogDao(): UsageLogDao
    abstract fun medicationScheduleDao(): MedicationScheduleDao
    abstract fun emergencyKitDao(): EmergencyKitDao
    abstract fun groupSummaryDao(): GroupSummaryDao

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
