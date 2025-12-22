package com.superkent.familydrugcabinet.core

import com.superkent.familydrugcabinet.domain.model.DrugInteraction
import com.superkent.familydrugcabinet.domain.model.InteractionSeverity

interface DrugInteractionDataSource {
    suspend fun checkInteraction(drugA: String, drugB: String): DrugInteraction?
}

object DrugInteractionChecker {

    suspend fun checkInteractions(
        ingredients: List<String>,
        dataSource: DrugInteractionDataSource
    ): List<DrugInteraction> {
        /* Hiding medical logic for rebranding
        if (ingredients.size < 2) return emptyList()
        
        val foundInteractions = mutableListOf<DrugInteraction>()
        
        // Check each pair of ingredients
        for (i in ingredients.indices) {
            for (j in i + 1 until ingredients.size) {
                val interaction = dataSource.checkInteraction(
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
        */
        return emptyList()
    }

    fun hasHighSeverityInteraction(interactions: List<DrugInteraction>): Boolean {
        return interactions.any { it.severity == InteractionSeverity.HIGH }
    }
    
    // UI Helper methods like getSeverityColor should be in UI layer, not core logic
}
