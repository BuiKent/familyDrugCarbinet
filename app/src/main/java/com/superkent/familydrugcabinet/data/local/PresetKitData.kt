package com.superkent.familydrugcabinet.data.local

import androidx.annotation.StringRes
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.entity.KitType

/**
 * Preset kit templates with suggested items
 */
object PresetKitData {
    
    /**
     * Get suggested items for a kit type
     * Returns list of string resource IDs (not direct strings)
     */
    fun getSuggestedItems(kitType: KitType): List<Int> = when (kitType) {
        KitType.TRAVEL -> listOf(
            R.string.kit_item_fever_reducer,
            R.string.kit_item_diarrhea,
            R.string.kit_item_motion_sickness,
            R.string.kit_item_allergy,
            R.string.kit_item_bandages,
            R.string.kit_item_balm,
            R.string.kit_item_antiseptic,
            R.string.kit_item_insect_repellent,
            R.string.kit_item_eye_drops
        )
        KitType.CAR -> listOf(
            R.string.kit_item_fever_reducer,
            R.string.kit_item_pain_reliever,
            R.string.kit_item_gauze,
            R.string.kit_item_alcohol,
            R.string.kit_item_allergy,
            R.string.kit_item_motion_sickness,
            R.string.kit_item_balm,
            R.string.kit_item_scissors
        )
        KitType.KIDS -> listOf(
            R.string.kit_item_kids_fever_syrup,
            R.string.kit_item_kids_diarrhea,
            R.string.kit_item_ors,
            R.string.kit_item_nasal_drops,
            R.string.kit_item_diaper_cream,
            R.string.kit_item_kids_cough,
            R.string.kit_item_thermometer,
            R.string.kit_item_bandages,
            R.string.kit_item_antiseptic
        )
        KitType.ELDERLY -> listOf(
            R.string.kit_item_blood_pressure,
            R.string.kit_item_diabetes,
            R.string.kit_item_stomach,
            R.string.kit_item_joint,
            R.string.kit_item_pain_reliever,
            R.string.kit_item_heart,
            R.string.kit_item_muscle_balm,
            R.string.kit_item_bp_monitor,
            R.string.kit_item_sleep
        )
        KitType.CUSTOM -> emptyList()
    }
    
    /**
     * Get display info for kit type
     */
    fun getKitTypeInfo(kitType: KitType): KitTypeInfo = when (kitType) {
        KitType.TRAVEL -> KitTypeInfo(
            emoji = "🧳",
            titleResId = R.string.kit_type_travel_title,
            descriptionResId = R.string.kit_type_travel_desc
        )
        KitType.CAR -> KitTypeInfo(
            emoji = "🚗",
            titleResId = R.string.kit_type_car_title,
            descriptionResId = R.string.kit_type_car_desc
        )
        KitType.KIDS -> KitTypeInfo(
            emoji = "👶",
            titleResId = R.string.kit_type_kids_title,
            descriptionResId = R.string.kit_type_kids_desc
        )
        KitType.ELDERLY -> KitTypeInfo(
            emoji = "👴",
            titleResId = R.string.kit_type_elderly_title,
            descriptionResId = R.string.kit_type_elderly_desc
        )
        KitType.CUSTOM -> KitTypeInfo(
            emoji = "📦",
            titleResId = R.string.kit_type_custom_title,
            descriptionResId = R.string.kit_type_custom_desc
        )
    }
    
    data class KitTypeInfo(
        val emoji: String,
        @param:StringRes val titleResId: Int,
        @param:StringRes val descriptionResId: Int
    )
}

