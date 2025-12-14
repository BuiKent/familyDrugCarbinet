package com.superkent.familydrugcabinet.data

import android.annotation.SuppressLint
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property for DataStore
private val Context.premiumDataStore: DataStore<Preferences> by preferencesDataStore(name = "premium_prefs")

/**
 * PremiumManager - Manages premium status for the app.
 * 
 * This is a placeholder implementation that stores premium status locally.
 * When Google Play Billing is integrated, this should be replaced with
 * actual billing verification.
 * 
 * Features:
 * - Premium status persistence
 * - Flow-based state observation
 * - Ready for BillingManager integration
 */
class PremiumManager private constructor(private val context: Context) {
    
    companion object {
        private val KEY_IS_PREMIUM = booleanPreferencesKey("is_premium")
        
        @Volatile
        private var INSTANCE: PremiumManager? = null
        
        @SuppressLint("StaticFieldLeak")
        fun getInstance(context: Context): PremiumManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PremiumManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * Flow of premium status - observe this to react to premium changes
     */
    val isPremium: Flow<Boolean> = context.premiumDataStore.data.map { prefs ->
        prefs[KEY_IS_PREMIUM] ?: false
    }
    
    /**
     * Set premium status
     * TODO: This should be called by BillingManager after successful purchase verification
     */
    suspend fun setPremiumStatus(isPremium: Boolean) {
        context.premiumDataStore.edit { prefs ->
            prefs[KEY_IS_PREMIUM] = isPremium
        }
    }
    
    /**
     * Clear premium status (for testing or when purchase is revoked)
     */
    suspend fun clearPremiumStatus() {
        context.premiumDataStore.edit { prefs ->
            prefs[KEY_IS_PREMIUM] = false
        }
    }
}
