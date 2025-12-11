package com.superkent.familydrugcabinet.data.local.dao

import androidx.room.*
import com.superkent.familydrugcabinet.data.local.entity.ParsedDrugEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for parsed drug learning database
 * Used to improve OCR matching over time
 */
@Dao
interface ParsedDrugDao {
    
    @Query("SELECT * FROM parsed_drugs ORDER BY scanCount DESC, lastSeenAt DESC")
    fun getAllParsedDrugs(): Flow<List<ParsedDrugEntity>>
    
    @Query("SELECT * FROM parsed_drugs WHERE normalizedName LIKE '%' || :query || '%' OR activeIngredient LIKE '%' || :query || '%' ORDER BY scanCount DESC LIMIT 20")
    suspend fun searchByName(query: String): List<ParsedDrugEntity>
    
    @Query("SELECT * FROM parsed_drugs WHERE normalizedName = :normalizedName LIMIT 1")
    suspend fun findByNormalizedName(normalizedName: String): ParsedDrugEntity?
    
    @Query("SELECT * FROM parsed_drugs ORDER BY scanCount DESC LIMIT :limit")
    suspend fun getTopScanned(limit: Int = 50): List<ParsedDrugEntity>
    
    @Query("SELECT * FROM parsed_drugs WHERE confirmCount > 0 ORDER BY confirmCount DESC LIMIT :limit")
    suspend fun getTopConfirmed(limit: Int = 50): List<ParsedDrugEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(drug: ParsedDrugEntity): Long
    
    @Update
    suspend fun update(drug: ParsedDrugEntity)
    
    @Query("UPDATE parsed_drugs SET scanCount = scanCount + 1, lastSeenAt = :now WHERE id = :id")
    suspend fun incrementScanCount(id: Long, now: String)
    
    @Query("UPDATE parsed_drugs SET confirmCount = confirmCount + 1 WHERE id = :id")
    suspend fun incrementConfirmCount(id: Long)
    
    @Query("SELECT COUNT(*) FROM parsed_drugs")
    suspend fun count(): Int
    
    @Query("DELETE FROM parsed_drugs")
    suspend fun deleteAll()
    
    /**
     * Upsert: insert if new, update scan count if exists
     */
    @Transaction
    suspend fun upsertParsedDrug(drug: ParsedDrugEntity): Long {
        val existing = findByNormalizedName(drug.normalizedName)
        return if (existing != null) {
            incrementScanCount(existing.id, java.time.LocalDateTime.now().toString())
            existing.id
        } else {
            insert(drug)
        }
    }
}
