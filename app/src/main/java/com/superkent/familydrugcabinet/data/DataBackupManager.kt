package com.superkent.familydrugcabinet.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.superkent.familydrugcabinet.data.local.AppDatabase
import com.superkent.familydrugcabinet.data.local.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Manager for exporting and importing user data as JSON backup
 * Supports: Members, Medicines, Inventory, Schedules, Cabinets
 */
object DataBackupManager {
    private const val TAG = "DataBackupManager"
    private const val BACKUP_VERSION = 1
    
    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()
        .registerTypeAdapter(LocalDate::class.java, LocalDateAdapter())
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
        .create()
    
    /**
     * Complete backup data structure
     */
    data class BackupData(
        val version: Int = BACKUP_VERSION,
        val createdAt: String = LocalDateTime.now().toString(),
        val cabinets: List<CabinetEntity>,
        val members: List<MemberEntity>,
        val medicines: List<MedicineEntity>,
        val inventoryItems: List<InventoryItemEntity>,
        val schedules: List<MedicationScheduleEntity>,
        val usageLogs: List<UsageLogEntity>
    )
    
    /**
     * Export all user data to JSON string
     */
    suspend fun exportToJson(context: Context): String = withContext(Dispatchers.IO) {
        val database = AppDatabase.getInstance(context)
        
        try {
            val cabinets = database.cabinetDao().getAllCabinets().first()
            val members = database.memberDao().getAllMembers().first()
            val medicines = database.medicineDao().getAllMedicines().first()
            val inventoryItems = database.inventoryDao().getAllInventoryItems().first()
            val schedules = database.medicationScheduleDao().getAllSchedulesRaw().first()
            val usageLogs = database.usageLogDao().getAllLogs().first()
            
            val backupData = BackupData(
                cabinets = cabinets,
                members = members,
                medicines = medicines,
                inventoryItems = inventoryItems,
                schedules = schedules,
                usageLogs = usageLogs
            )
            
            Log.d(TAG, "Exported: ${cabinets.size} cabinets, ${members.size} members, " +
                    "${medicines.size} medicines, ${inventoryItems.size} inventory items, " +
                    "${schedules.size} schedules, ${usageLogs.size} logs")
            
            gson.toJson(backupData)
        } catch (e: Exception) {
            Log.e(TAG, "Export failed", e)
            throw e
        }
    }
    
    /**
     * Export data to a file URI (user-selected location)
     */
    suspend fun exportToUri(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = exportToJson(context)
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(json.toByteArray(Charsets.UTF_8))
            }
            Log.d(TAG, "Exported to URI: $uri")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Export to URI failed", e)
            false
        }
    }
    
    /**
     * Import data from JSON string
     * Note: This clears existing user data before importing
     */
    suspend fun importFromJson(context: Context, json: String): ImportResult = withContext(Dispatchers.IO) {
        val database = AppDatabase.getInstance(context)
        
        try {
            val backupData = gson.fromJson(json, BackupData::class.java)
            
            // Clear existing data
            database.usageLogDao().deleteAll()
            database.medicationScheduleDao().deleteAll()
            database.inventoryDao().deleteAll()
            database.medicineDao().deleteAll()
            database.memberDao().deleteAll()
            database.cabinetDao().deleteAll()
            
            // Import in order (respect foreign keys)
            database.cabinetDao().insertAll(backupData.cabinets)
            database.memberDao().insertAll(backupData.members)
            database.medicineDao().insertAll(backupData.medicines)
            database.inventoryDao().insertAll(backupData.inventoryItems)
            database.medicationScheduleDao().insertAll(backupData.schedules)
            database.usageLogDao().insertAll(backupData.usageLogs)
            
            Log.d(TAG, "Imported backup from ${backupData.createdAt}")
            
            ImportResult.Success(
                cabinets = backupData.cabinets.size,
                members = backupData.members.size,
                medicines = backupData.medicines.size,
                inventoryItems = backupData.inventoryItems.size,
                schedules = backupData.schedules.size
            )
        } catch (e: Exception) {
            Log.e(TAG, "Import failed", e)
            ImportResult.Error(e.message ?: "Unknown error")
        }
    }
    
    /**
     * Import data from a file URI
     */
    suspend fun importFromUri(context: Context, uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        try {
            val json = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader().readText()
            } ?: return@withContext ImportResult.Error("Cannot read file")
            
            importFromJson(context, json)
        } catch (e: Exception) {
            Log.e(TAG, "Import from URI failed", e)
            ImportResult.Error(e.message ?: "Unknown error")
        }
    }
    
    /**
     * Import result sealed class
     */
    sealed class ImportResult {
        data class Success(
            val cabinets: Int,
            val members: Int,
            val medicines: Int,
            val inventoryItems: Int,
            val schedules: Int
        ) : ImportResult()
        
        data class Error(val message: String) : ImportResult()
    }
    
    // Type adapters for LocalDate/LocalDateTime
    private class LocalDateAdapter : com.google.gson.TypeAdapter<LocalDate?>() {
        override fun write(out: com.google.gson.stream.JsonWriter, value: LocalDate?) {
            if (value == null) out.nullValue() else out.value(value.toString())
        }
        override fun read(`in`: com.google.gson.stream.JsonReader): LocalDate? {
            return if (`in`.peek() == com.google.gson.stream.JsonToken.NULL) {
                `in`.nextNull(); null
            } else LocalDate.parse(`in`.nextString())
        }
    }
    
    private class LocalDateTimeAdapter : com.google.gson.TypeAdapter<LocalDateTime?>() {
        override fun write(out: com.google.gson.stream.JsonWriter, value: LocalDateTime?) {
            if (value == null) out.nullValue() else out.value(value.toString())
        }
        override fun read(`in`: com.google.gson.stream.JsonReader): LocalDateTime? {
            return if (`in`.peek() == com.google.gson.stream.JsonToken.NULL) {
                `in`.nextNull(); null
            } else LocalDateTime.parse(`in`.nextString())
        }
    }
}
