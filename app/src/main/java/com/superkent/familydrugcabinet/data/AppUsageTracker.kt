package com.superkent.familydrugcabinet.data
import android.annotation.SuppressLint

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Extension property for DataStore
private val Context.usageDataStore: DataStore<Preferences> by preferencesDataStore(name = "app_usage")

/**
 * AppUsageTracker - Tracks app usage for smart ad placement.
 * 
 * Features:
 * - App launch count
 * - Usage count
 * - Last ad shown time (for frequency cap)
 */
class AppUsageTracker private constructor(private val context: Context) {
    
    companion object {
        private val KEY_APP_LAUNCH_COUNT = intPreferencesKey("app_launch_count")
        private val KEY_USAGE_COUNT = intPreferencesKey("usage_count")
        private val KEY_LAST_AD_SHOWN_TIME = longPreferencesKey("last_ad_shown_time")
        
        // Frequency cap: 15 minutes (900,000 ms)
        const val FREQUENCY_CAP_MS = 15 * 60 * 1000L
        
        @Volatile
        private var INSTANCE: AppUsageTracker? = null
        
        @SuppressLint("StaticFieldLeak")
        fun getInstance(context: Context): AppUsageTracker {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppUsageTracker(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    /**
     * Increment app launch count (call in MainActivity onCreate)
     */
    suspend fun incrementAppLaunchCount() {
        val currentCount = getAppLaunchCount()
        context.usageDataStore.edit { prefs ->
            prefs[KEY_APP_LAUNCH_COUNT] = currentCount + 1
        }
    }
    
    /**
     * Get current app launch count
     */
    suspend fun getAppLaunchCount(): Int {
        return context.usageDataStore.data.map { prefs ->
            prefs[KEY_APP_LAUNCH_COUNT] ?: 0
        }.first()
    }
    
    /**
     * Increment usage count (e.g., after completing an action)
     */
    suspend fun incrementUsageCount() {
        val currentCount = getUsageCount()
        context.usageDataStore.edit { prefs ->
            prefs[KEY_USAGE_COUNT] = currentCount + 1
        }
    }
    
    /**
     * Get current usage count
     */
    suspend fun getUsageCount(): Int {
        return context.usageDataStore.data.map { prefs ->
            prefs[KEY_USAGE_COUNT] ?: 0
        }.first()
    }
    
    /**
     * Record when an ad was shown
     */
    suspend fun recordAdShown() {
        context.usageDataStore.edit { prefs ->
            prefs[KEY_LAST_AD_SHOWN_TIME] = System.currentTimeMillis()
        }
    }
    
    /**
     * Get time since last ad was shown
     */
    suspend fun getTimeSinceLastAd(): Long {
        val lastTime = context.usageDataStore.data.map { prefs ->
            prefs[KEY_LAST_AD_SHOWN_TIME] ?: 0L
        }.first()
        return System.currentTimeMillis() - lastTime
    }
    
    /**
     * Check if enough time has passed since last ad (frequency cap)
     */
    suspend fun canShowAdByFrequency(): Boolean {
        return getTimeSinceLastAd() >= FREQUENCY_CAP_MS
    }
    
    /**
     * Check if app launch count allows showing interstitial (from 2nd launch)
     */
    suspend fun canShowInterstitialByLaunchCount(): Boolean {
        return getAppLaunchCount() >= 2
    }
    
    /**
     * Check if usage count allows showing interstitial (after 2 uses)
     */
    suspend fun canShowInterstitialByUsageCount(): Boolean {
        return getUsageCount() >= 2
    }
}
