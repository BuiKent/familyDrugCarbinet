package com.superkent.familydrugcabinet.data.local.dao

import androidx.room.*
import com.superkent.familydrugcabinet.data.local.entity.MedicineNameEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO for medicine name lookup and OCR matching
 */
@Dao
interface MedicineNameDao {
    
    @Query("SELECT * FROM medicine_names ORDER BY name ASC")
    fun getAllNames(): Flow<List<MedicineNameEntity>>
    
    @Query("SELECT * FROM medicine_names WHERE name LIKE '%' || :query || '%' OR aliases LIKE '%' || :query || '%' LIMIT 10")
    suspend fun searchByName(query: String): List<MedicineNameEntity>
    
    @Query("SELECT * FROM medicine_names WHERE category = :category ORDER BY name ASC")
    fun getByCategory(category: String): Flow<List<MedicineNameEntity>>
    
    @Query("SELECT COUNT(*) FROM medicine_names")
    suspend fun count(): Int
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(names: List<MedicineNameEntity>)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(name: MedicineNameEntity)
    
    @Query("DELETE FROM medicine_names")
    suspend fun deleteAll()
}
