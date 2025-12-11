package com.superkent.familydrugcabinet.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/**
 * Entity for storing parsed drug information from OCR scans
 * Builds a learning database for improving future OCR matching
 * 
 * This data is persisted internally to enhance the app's drug recognition
 * across all users, not exposed directly to users.
 */
@Entity(
    tableName = "parsed_drugs",
    indices = [
        Index("normalizedName"),
        Index("activeIngredient"),
        Index("manufacturer")
    ]
)
data class ParsedDrugEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Original parsed name (as scanned)
    val originalName: String,
    
    // Normalized name for matching (lowercase, trimmed)
    val normalizedName: String,
    
    // Detected active ingredient (if matched)
    val activeIngredient: String? = null,
    
    // Detected manufacturer
    val manufacturer: String? = null,
    
    // Common strength format
    val strength: String? = null,
    
    // Form key (tablet, capsule, syrup, etc.)
    val formKey: String? = null,
    
    // Number of times this drug has been scanned
    val scanCount: Int = 1,
    
    // Number of times user confirmed/accepted this parse
    val confirmCount: Int = 0,
    
    // Confidence score (0-1) based on dictionary matching
    val confidenceScore: Float = 0f,
    
    // Source language detected
    val detectedLanguage: String? = null,
    
    // First scan timestamp
    val firstSeenAt: LocalDateTime = LocalDateTime.now(),
    
    // Last scan timestamp
    val lastSeenAt: LocalDateTime = LocalDateTime.now(),
    
    // Raw OCR text that produced this parse (for debugging/improvement)
    val rawTextSample: String? = null
) {
    companion object {
        /**
         * Create from parser result
         */
        fun fromParsedMedication(
            med: com.superkent.familydrugcabinet.util.PrescriptionParser.ParsedMedication,
            language: String? = null,
            rawText: String? = null
        ): ParsedDrugEntity {
            return ParsedDrugEntity(
                originalName = med.name,
                normalizedName = med.name.lowercase().trim(),
                activeIngredient = med.activeIngredient,
                strength = med.strength,
                formKey = med.form,
                confidenceScore = med.confidence,
                detectedLanguage = language,
                rawTextSample = rawText?.take(500)
            )
        }
    }
}
