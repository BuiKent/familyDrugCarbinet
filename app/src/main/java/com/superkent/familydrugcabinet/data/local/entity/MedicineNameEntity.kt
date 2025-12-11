package com.superkent.familydrugcabinet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity for storing medicine names with aliases for OCR matching
 * Used to suggest correct medicine names based on OCR text detection
 */
@Entity(tableName = "medicine_names")
data class MedicineNameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,           // Generic/official name (e.g., "Paracetamol")
    val aliases: String,        // Comma-separated brand names (e.g., "Panadol,Hapacol,Tylenol")
    val category: String        // Category key for grouping (e.g., "pain_fever")
) {
    /**
     * Get all searchable names (main name + all aliases)
     */
    fun getAllNames(): List<String> {
        return listOf(name) + aliases.split(",").map { it.trim() }.filter { it.isNotBlank() }
    }
    
    /**
     * Check if any name matches the search query (case-insensitive contains)
     */
    fun matchesQuery(query: String): Boolean {
        val lowerQuery = query.lowercase().trim()
        if (lowerQuery.length < 3) return false
        return getAllNames().any { it.lowercase().contains(lowerQuery) || lowerQuery.contains(it.lowercase()) }
    }
}
