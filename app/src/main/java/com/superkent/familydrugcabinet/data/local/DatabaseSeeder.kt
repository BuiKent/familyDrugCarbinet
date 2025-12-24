package com.superkent.familydrugcabinet.data.local

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.superkent.familydrugcabinet.R
import com.superkent.familydrugcabinet.data.local.entity.CabinetEntity
import com.superkent.familydrugcabinet.data.local.entity.DrugInteractionEntity
import com.superkent.familydrugcabinet.data.local.entity.DrugMonographEntity
import com.superkent.familydrugcabinet.data.local.entity.EssentialMedicineRuleEntity
import com.superkent.familydrugcabinet.data.local.entity.MedicineGroupEntity
import com.superkent.familydrugcabinet.data.local.entity.MedicineNameEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

/**
 * Utility to seed initial data into the database from JSON assets
 */
class DatabaseSeeder(
    private val context: Context,
    private val database: AppDatabase
) {
    private val gson = Gson()
    private val tag = "DatabaseSeeder"

    /**
     * Seed all initial data (call on first app launch)
     */
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        try {
            // Check if already seeded
            val existingGroups = database.medicineGroupDao().getAllGroups().firstOrNull()
            if (!existingGroups.isNullOrEmpty()) {
                Log.d(tag, "Database already seeded, skipping")
                // Drug interaction seeding disabled for personal account compliance
                // seedDrugInteractionsIfEmpty()
                seedEssentialMedicineRulesIfEmpty()
                return@withContext
            }

            Log.d(tag, "Seeding database...")
            
            // Seed medicine groups
            seedMedicineGroups()
            
            // Drug monograph seeding disabled for personal account compliance
            // seedDrugMonographs()
            
            // Seed default cabinet
            seedDefaultCabinet()
            
            // Drug interaction seeding disabled for personal account compliance
            // seedDrugInteractions()
            
            // Seed essential medicine rules (Health Twin)
            seedEssentialMedicineRules()
            
            // Seed medicine names for OCR matching
            seedMedicineNames()
            
            Log.d(tag, "Database seeding complete")
        } catch (e: Exception) {
            Log.e(tag, "Error seeding database", e)
        }
    }

    private suspend fun seedMedicineGroups() {
        try {
            val json = context.assets.open("seed/medicine_groups.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<List<MedicineGroupEntity>>() {}.type
            val groups: List<MedicineGroupEntity> = gson.fromJson(json, type)
            
            database.medicineGroupDao().upsertAll(groups)
            Log.d(tag, "Seeded ${groups.size} medicine groups")
        } catch (e: Exception) {
            Log.e(tag, "Error seeding medicine groups", e)
        }
    }

    private suspend fun seedDrugMonographs() {
        try {
            val json = context.assets.open("seed/drug_monographs.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<List<DrugMonographEntity>>() {}.type
            val monographs: List<DrugMonographEntity> = gson.fromJson(json, type)
            
            database.drugMonographDao().upsertAll(monographs)
            Log.d(tag, "Seeded ${monographs.size} drug monographs")
        } catch (e: Exception) {
            Log.e(tag, "Error seeding drug monographs", e)
        }
    }
    
    private suspend fun seedDrugInteractions() {
        try {
            val json = context.assets.open("seed/drug_interactions.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<List<DrugInteractionEntity>>() {}.type
            val interactions: List<DrugInteractionEntity> = gson.fromJson(json, type)
            
            database.drugInteractionDao().upsertAll(interactions)
            Log.d(tag, "Seeded ${interactions.size} drug interactions")
        } catch (e: Exception) {
            Log.e(tag, "Error seeding drug interactions", e)
        }
    }
    
    private suspend fun seedDrugInteractionsIfEmpty() {
        try {
            val count = database.drugInteractionDao().getCount()
            if (count == 0) {
                seedDrugInteractions()
            }
        } catch (e: Exception) {
            Log.e(tag, "Error checking drug interactions", e)
        }
    }

    private suspend fun seedDefaultCabinet() {
        try {
            val defaultCabinet = CabinetEntity(
                name = context.getString(R.string.default_cabinet_name),
                description = context.getString(R.string.default_cabinet_description),
                isDefault = true,
                sortOrder = 0
            )
            database.cabinetDao().upsert(defaultCabinet)
            Log.d(tag, "Seeded default cabinet")
        } catch (e: Exception) {
            Log.d(tag, "Error seeding default cabinet", e)
        }
    }
    
    private suspend fun seedEssentialMedicineRules() {
        try {
            val json = context.assets.open("seed/essential_medicine_rules.json")
                .bufferedReader()
                .use { it.readText() }

            val type = object : TypeToken<List<EssentialMedicineRuleEntity>>() {}.type
            val rules: List<EssentialMedicineRuleEntity> = gson.fromJson(json, type)
            
            database.essentialMedicineRuleDao().upsertAll(rules)
            Log.d(tag, "Seeded ${rules.size} essential medicine rules")
        } catch (e: Exception) {
            Log.e(tag, "Error seeding essential medicine rules", e)
        }
    }
    
    private suspend fun seedEssentialMedicineRulesIfEmpty() {
        try {
            val count = database.essentialMedicineRuleDao().getCount()
            if (count == 0) {
                seedEssentialMedicineRules()
            }
        } catch (e: Exception) {
            Log.e(tag, "Error checking essential medicine rules", e)
        }
    }
    
    private suspend fun seedMedicineNames() {
        try {
            val count = database.medicineNameDao().count()
            if (count > 0) {
                Log.d(tag, "Medicine names already seeded ($count records)")
                return
            }
            
            val jsonString = context.assets.open("seed/medicine_names.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<MedicineNameJson>>() {}.type
            val items: List<MedicineNameJson> = gson.fromJson(jsonString, type)
            
            val entities = items.map { item ->
                MedicineNameEntity(
                    name = item.name,
                    aliases = item.aliases.joinToString(","),
                    category = item.category
                )
            }
            
            database.medicineNameDao().insertAll(entities)
            Log.d(tag, "Seeded ${entities.size} medicine names")
        } catch (e: Exception) {
            Log.e(tag, "Error seeding medicine names", e)
        }
    }
    
    // Helper data class for JSON parsing
    private data class MedicineNameJson(
        val name: String,
        val aliases: List<String>,
        val category: String
    )

    companion object {
        @Volatile
        @SuppressLint("StaticFieldLeak")
        private var INSTANCE: DatabaseSeeder? = null

        fun getInstance(context: Context): DatabaseSeeder {
            return INSTANCE ?: synchronized(this) {
                val database = AppDatabase.getInstance(context)
                val instance = DatabaseSeeder(context.applicationContext, database)
                INSTANCE = instance
                instance
            }
        }
    }
}
