package com.superkent.familydrugcabinet.util

import androidx.annotation.StringRes
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.dao.DrugInteractionDao
import com.superkent.familydrugcabinet.data.local.entity.DrugInteractionEntity
import com.superkent.familydrugcabinet.data.local.entity.InteractionSeverity

/**
 * Helper class to check drug interactions
 * Data source: DrugBank, FDA Drug Interactions, MIMS
 */
object DrugInteractionHelper {

    /**
     * Check for interactions between a list of active ingredients
     * @param ingredients List of active ingredients to check
     * @param dao DrugInteractionDao for database queries
     * @return List of found interactions, sorted by severity
     */
    suspend fun checkInteractions(
        ingredients: List<String>,
        dao: DrugInteractionDao
    ): List<DrugInteractionEntity> {
        if (ingredients.size < 2) return emptyList()
        
        val foundInteractions = mutableListOf<DrugInteractionEntity>()
        
        // Check each pair of ingredients
        for (i in ingredients.indices) {
            for (j in i + 1 until ingredients.size) {
                val interaction = dao.checkInteraction(
                    ingredients[i].trim(),
                    ingredients[j].trim()
                )
                if (interaction != null) {
                    foundInteractions.add(interaction)
                }
            }
        }
        
        // Sort by severity (HIGH first)
        return foundInteractions.sortedBy { 
            when (it.severity) {
                InteractionSeverity.HIGH -> 0
                InteractionSeverity.MODERATE -> 1
                InteractionSeverity.LOW -> 2
            }
        }
    }

    /**
     * Check if there are any high severity interactions
     */
    fun hasHighSeverityInteraction(interactions: List<DrugInteractionEntity>): Boolean {
        return interactions.any { it.severity == InteractionSeverity.HIGH }
    }

    /**
     * Get severity string resource ID for i18n support
     */
    @StringRes
    fun getSeverityTextResId(severity: InteractionSeverity): Int {
        return when (severity) {
            InteractionSeverity.HIGH -> R.string.severity_high
            InteractionSeverity.MODERATE -> R.string.severity_moderate
            InteractionSeverity.LOW -> R.string.severity_low
        }
    }

    /**
     * Get severity color (as hex string)
     */
    fun getSeverityColor(severity: InteractionSeverity): Long {
        return when (severity) {
            InteractionSeverity.HIGH -> 0xFFEF4444     // Red
            InteractionSeverity.MODERATE -> 0xFFF59E0B // Amber
            InteractionSeverity.LOW -> 0xFF3B82F6      // Blue
        }
    }
}

