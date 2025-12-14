package com.superkent.familydrugcabinet.ads

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.superkent.familydrugcabinet.BuildConfig
import com.superkent.familydrugcabinet.data.AppUsageTracker
import com.superkent.familydrugcabinet.data.PremiumManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Placement for Interstitial Ads
 */
enum class InterstitialPlacement {
    /** After completing an action */
    AFTER_ACTION,
    /** On specific screen (from 2nd app launch) */
    SCREEN_ENTRY
}

/**
 * InterstitialAdManager manages full-screen ads with smart placement logic.
 * 
 * Features:
 * - Placement system for different ad triggers
 * - Frequency cap (15 minutes between ads)
 * - App launch counter check
 * - Usage counter check
 * - Premium check (auto-skip if premium)
 * - Delay before showing (3 seconds)
 * - Preload for each placement
 * - Retry logic for network errors
 */
@SuppressLint("StaticFieldLeak")
object InterstitialAdManager {
    private const val TAG = "InterstitialAdManager"
    
    // Delay before showing ad (seconds)
    private const val SHOW_DELAY_SECONDS = 3L
    
    // Retry delay for network errors (ms)
    private const val RETRY_DELAY_MS = 30_000L
    
    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    // Map of ads for each placement
    private val interstitialAds = mutableMapOf<InterstitialPlacement, InterstitialAd?>()
    private val isLoadingMap = mutableMapOf<InterstitialPlacement, Boolean>()
    
    private var application: Application? = null
    private var appUsageTracker: AppUsageTracker? = null
    private var premiumManager: PremiumManager? = null
    
    init {
        // Initialize maps
        InterstitialPlacement.entries.forEach { placement ->
            interstitialAds[placement] = null
            isLoadingMap[placement] = false
        }
    }
    
    /**
     * Initialize the manager
     */
    fun initialize(application: Application) {
        this.application = application
        this.appUsageTracker = AppUsageTracker.getInstance(application)
        this.premiumManager = PremiumManager.getInstance(application)
        
        // Preload ads
        InterstitialPlacement.entries.forEach { placement ->
            loadInterstitialAd(placement)
        }
    }
    
    /**
     * Load interstitial ad for a specific placement
     */
    fun loadInterstitialAd(placement: InterstitialPlacement) {
        val app = application ?: return
        
        Log.d(TAG, "[loadInterstitialAd] placement=$placement, isLoading=${isLoadingMap[placement]}, hasAd=${interstitialAds[placement] != null}")
        
        if (isLoadingMap[placement] == true || interstitialAds[placement] != null) {
            Log.d(TAG, "Ad for $placement already loaded or loading")
            return
        }
        
        isLoadingMap[placement] = true
        Log.d(TAG, "Starting to load Interstitial ad for $placement...")
        
        val adRequest = AdRequest.Builder().build()
        
        InterstitialAd.load(
            app,
            BuildConfig.AD_UNIT_INTERSTITIAL,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad loaded for $placement")
                    interstitialAds[placement] = ad
                    isLoadingMap[placement] = false
                    
                    // Set callback for when ad is dismissed
                    ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                        override fun onAdDismissedFullScreenContent() {
                            Log.d(TAG, "Ad dismissed for $placement")
                            interstitialAds[placement] = null
                            // Preload next ad
                            loadInterstitialAd(placement)
                        }
                        
                        override fun onAdFailedToShowFullScreenContent(error: AdError) {
                            Log.e(TAG, "Ad failed to show for $placement: ${error.message}")
                            interstitialAds[placement] = null
                            loadInterstitialAd(placement)
                        }
                        
                        override fun onAdShowedFullScreenContent() {
                            Log.d(TAG, "Ad showed for $placement")
                        }
                    }
                }
                
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e(TAG, "Interstitial ad failed to load for $placement: ${error.message} (code: ${error.code})")
                    interstitialAds[placement] = null
                    isLoadingMap[placement] = false
                    
                    // Retry on network errors
                    when (error.code) {
                        AdRequest.ERROR_CODE_NETWORK_ERROR,
                        AdRequest.ERROR_CODE_INTERNAL_ERROR -> {
                            retryLoadAfterDelay(placement)
                        }
                    }
                }
            }
        )
    }
    
    private fun retryLoadAfterDelay(placement: InterstitialPlacement) {
        managerScope.launch {
            delay(RETRY_DELAY_MS)
            if (isLoadingMap[placement] != true && interstitialAds[placement] == null) {
                Log.d(TAG, "Retrying interstitial ad load for $placement")
                loadInterstitialAd(placement)
            }
        }
    }
    
    /**
     * Show interstitial ad for a specific placement.
     * Checks all conditions before showing.
     * 
     * @param placement Placement to show ad for
     * @param activity Activity to show ad on
     * @param onAdDismissed Callback when ad is dismissed
     */
    fun showInterstitialAd(
        placement: InterstitialPlacement,
        activity: Activity,
        onAdDismissed: (() -> Unit)? = null
    ) {
        Log.d(TAG, "[showInterstitialAd] placement=$placement")
        
        managerScope.launch {
            val tracker = appUsageTracker
            
            // Check premium status from PremiumManager
            val isPremium = premiumManager?.isPremium?.first() ?: false
            if (isPremium) {
                Log.d(TAG, "User is premium, skipping ad for $placement")
                onAdDismissed?.invoke()
                return@launch
            }
            
            // Check placement-specific conditions
            if (tracker != null) {
                when (placement) {
                    InterstitialPlacement.AFTER_ACTION -> {
                        if (!tracker.canShowInterstitialByUsageCount()) {
                            val count = tracker.getUsageCount()
                            Log.d(TAG, "Usage count ($count) < 2, skipping ad for $placement")
                            onAdDismissed?.invoke()
                            return@launch
                        }
                    }
                    InterstitialPlacement.SCREEN_ENTRY -> {
                        if (!tracker.canShowInterstitialByLaunchCount()) {
                            val count = tracker.getAppLaunchCount()
                            Log.d(TAG, "App launch count ($count) < 2, skipping ad for $placement")
                            onAdDismissed?.invoke()
                            return@launch
                        }
                    }
                }
                
                // Check frequency cap
                if (!tracker.canShowAdByFrequency()) {
                    val timeSince = tracker.getTimeSinceLastAd() / 1000
                    val remaining = (AppUsageTracker.FREQUENCY_CAP_MS / 1000) - timeSince
                    Log.d(TAG, "Frequency cap - ${remaining}s remaining, skipping ad")
                    onAdDismissed?.invoke()
                    return@launch
                }
            }
            
            // Check if ad is loaded
            val ad = interstitialAds[placement]
            if (ad == null) {
                Log.d(TAG, "No ad available for $placement, loading...")
                loadInterstitialAd(placement)
                onAdDismissed?.invoke()
                return@launch
            }
            
            // All conditions passed - show with delay
            Log.d(TAG, "✅ All conditions passed, showing ad for $placement after ${SHOW_DELAY_SECONDS}s delay")
            delay(SHOW_DELAY_SECONDS * 1000)
            
            // Double-check premium after delay
            val isPremiumAfterDelay = premiumManager?.isPremium?.first() ?: false
            if (isPremiumAfterDelay) {
                Log.d(TAG, "User became premium during delay, skipping ad")
                onAdDismissed?.invoke()
                return@launch
            }
            
            // Show ad and record
            ad.show(activity)
            tracker?.recordAdShown()
            interstitialAds[placement] = null
        }
    }
    
    /**
     * Check if ad is loaded for a placement
     */
    fun isAdLoaded(placement: InterstitialPlacement): Boolean {
        return interstitialAds[placement] != null
    }
    
    /**
     * Check if ad can be shown (all conditions met)
     */
    suspend fun canShowAd(placement: InterstitialPlacement): Boolean {
        val isPremium = premiumManager?.isPremium?.first() ?: false
        if (isPremium) return false
        
        val tracker = appUsageTracker ?: return false
        if (!tracker.canShowAdByFrequency()) return false
        
        return when (placement) {
            InterstitialPlacement.AFTER_ACTION -> 
                tracker.canShowInterstitialByUsageCount() && interstitialAds[placement] != null
            InterstitialPlacement.SCREEN_ENTRY -> 
                tracker.canShowInterstitialByLaunchCount() && interstitialAds[placement] != null
        }
    }
}
