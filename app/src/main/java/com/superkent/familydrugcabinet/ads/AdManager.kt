package com.superkent.familydrugcabinet.ads

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.superkent.familydrugcabinet.BuildConfig
import com.superkent.familydrugcabinet.data.AppUsageTracker
import com.superkent.familydrugcabinet.data.PremiumManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Centralized AdMob manager for handling all ad types:
 * - Banner Ads (handled separately in composable)
 * - Interstitial Ads
 * - App Open Ads
 */
object AdManager : Application.ActivityLifecycleCallbacks {
    private const val TAG = "AdManager"
    
    // Ad Unit IDs from BuildConfig
    val BANNER_AD_UNIT_ID: String get() = BuildConfig.AD_UNIT_BANNER
    val INTERSTITIAL_AD_UNIT_ID: String get() = BuildConfig.AD_UNIT_INTERSTITIAL
    val APP_OPEN_AD_UNIT_ID: String get() = BuildConfig.AD_UNIT_APP_OPEN
    
    // Check if using test ads
    val IS_TEST_ADS: Boolean get() = BuildConfig.IS_TEST_ADS
    
    private var interstitialAd: InterstitialAd? = null
    private var appOpenAd: AppOpenAd? = null
    private var isLoadingInterstitial = false
    private var isLoadingAppOpen = false
    private var isShowingAd = false
    private var currentActivity: Activity? = null
    private var loadTime: Long = 0
    private var application: Application? = null
    private var premiumManager: PremiumManager? = null
    private var appUsageTracker: AppUsageTracker? = null
    
    // Track if ads should be shown (overridden by premium status)
    var adsEnabled = true
    
    /**
     * Initialize the AdMob SDK
     */
    fun initialize(application: Application) {
        this.application = application
        this.premiumManager = PremiumManager.getInstance(application)
        this.appUsageTracker = AppUsageTracker.getInstance(application)
        
        // Observe premium status and disable ads when premium
        CoroutineScope(Dispatchers.Main).launch {
            premiumManager?.isPremium?.collect { isPremium ->
                if (isPremium) {
                    Log.d(TAG, "User is premium, disabling ads")
                    disableAds()
                } else {
                    Log.d(TAG, "User is not premium, enabling ads")
                    enableAds()
                }
            }
        }
        
        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(application) { initializationStatus ->
                Log.d(TAG, "AdMob initialized: $initializationStatus")
                // Preload ads after initialization
                loadInterstitialAd()
                loadAppOpenAd()
            }
        }
        application.registerActivityLifecycleCallbacks(this)
    }
    
    // ==================== Interstitial Ads ====================
    
    private var interstitialRetryCount = 0
    private val maxRetryCount = 3
    
    /**
     * Load an interstitial ad
     */
    fun loadInterstitialAd() {
        val app = application ?: return
        if (isLoadingInterstitial || interstitialAd != null || !adsEnabled) return
        
        isLoadingInterstitial = true
        val adRequest = AdRequest.Builder().build()
        
        try {
            InterstitialAd.load(
                app,
                INTERSTITIAL_AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        Log.d(TAG, "Interstitial ad loaded")
                        interstitialAd = ad
                        isLoadingInterstitial = false
                        interstitialRetryCount = 0
                    }
                    
                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        Log.e(TAG, "Interstitial ad failed to load: ${loadAdError.message}")
                        interstitialAd = null
                        isLoadingInterstitial = false
                        
                        // Exponential backoff
                        if (interstitialRetryCount < maxRetryCount) {
                            interstitialRetryCount++
                            val delayMs = (1000L * (1 shl interstitialRetryCount)).coerceAtMost(60000L)
                            Log.d(TAG, "Retrying Interstitial load in ${delayMs}ms (Attempt $interstitialRetryCount)")
                            CoroutineScope(Dispatchers.IO).launch {
                                kotlinx.coroutines.delay(delayMs)
                                loadInterstitialAd()
                            }
                        }
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Critical error loading Interstitial ad: ${e.message}")
            interstitialAd = null
            isLoadingInterstitial = false
        }
    }
    
    /**
     * Show interstitial ad with frequency cap and launch count checks
     * Same conditions as App Open ads for consistency
     */
    fun showInterstitialAd(activity: Activity, onAdDismissed: () -> Unit = {}) {
        if (!adsEnabled) {
            onAdDismissed()
            return
        }
        
        // Check conditions using coroutine (same as App Open)
        CoroutineScope(Dispatchers.Main).launch {
            val tracker = appUsageTracker
            
            // Check app launch count (must be 2nd launch or more)
            if (tracker != null && !tracker.canShowInterstitialByLaunchCount()) {
                Log.d(TAG, "Interstitial: Launch count < 2, skipping")
                onAdDismissed()
                return@launch
            }
            
            // Check frequency cap (15 minutes)
            if (tracker != null && !tracker.canShowAdByFrequency()) {
                val timeSince = tracker.getTimeSinceLastAd() / 1000
                val remaining = (AppUsageTracker.FREQUENCY_CAP_MS / 1000) - timeSince
                Log.d(TAG, "Interstitial: Frequency cap - ${remaining}s remaining, skipping")
                onAdDismissed()
                return@launch
            }
        
            val ad = interstitialAd
            if (ad == null) {
                Log.d(TAG, "Interstitial ad not ready, loading new one")
                loadInterstitialAd()
                onAdDismissed()
                return@launch
            }
            
            Log.d(TAG, "✅ Interstitial: All conditions passed, showing ad")
            
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial ad dismissed")
                    interstitialAd = null
                    loadInterstitialAd()
                    // Record ad shown for frequency cap
                    CoroutineScope(Dispatchers.Main).launch {
                        tracker?.recordAdShown()
                    }
                    onAdDismissed()
                }
                
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.e(TAG, "Interstitial ad failed to show: ${adError.message}")
                    interstitialAd = null
                    loadInterstitialAd()
                    onAdDismissed()
                }
                
                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Interstitial ad showed")
                }
            }
            
            ad.show(activity)
        }
    }
    
    /**
     * Check if interstitial ad is ready
     */
    fun isInterstitialReady(): Boolean = interstitialAd != null && adsEnabled
    
    // ==================== App Open Ads ====================
    
    /**
     * Load an app open ad
     */
    fun loadAppOpenAd() {
        val app = application ?: return
        if (isLoadingAppOpen || appOpenAd != null || !adsEnabled) return
        
        isLoadingAppOpen = true
        val adRequest = AdRequest.Builder().build()
        
        try {
            AppOpenAd.load(
                app,
                APP_OPEN_AD_UNIT_ID,
                adRequest,
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        Log.d(TAG, "App open ad loaded")
                        appOpenAd = ad
                        loadTime = System.currentTimeMillis()
                        isLoadingAppOpen = false
                    }
                    
                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        Log.e(TAG, "App open ad failed to load: ${loadAdError.message}")
                        appOpenAd = null
                        isLoadingAppOpen = false
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Critical error loading App Open ad: ${e.message}")
            appOpenAd = null
            isLoadingAppOpen = false
        }
    }
    
    /**
     * Show app open ad with smart conditions:
     * - Only from 2nd app launch
     * - Minimum 15 minutes between ads
     * - Only when called explicitly (e.g., from HomeScreen)
     */
    fun showAppOpenAdIfAvailable(activity: Activity, onAdDismissed: () -> Unit = {}) {
        if (!adsEnabled || isShowingAd) {
            onAdDismissed()
            return
        }
        
        // Check conditions using coroutine
        CoroutineScope(Dispatchers.Main).launch {
            val tracker = appUsageTracker
            
            // Check app launch count (must be 2nd launch or more)
            if (tracker != null && !tracker.canShowInterstitialByLaunchCount()) {
                val count = tracker.getAppLaunchCount()
                Log.d(TAG, "App Open: Launch count ($count) < 2, skipping")
                onAdDismissed()
                return@launch
            }
            
            // Check frequency cap (15 minutes)
            if (tracker != null && !tracker.canShowAdByFrequency()) {
                val timeSince = tracker.getTimeSinceLastAd() / 1000
                val remaining = (AppUsageTracker.FREQUENCY_CAP_MS / 1000) - timeSince
                Log.d(TAG, "App Open: Frequency cap - ${remaining}s remaining, skipping")
                onAdDismissed()
                return@launch
            }
            
            val ad = appOpenAd
            if (ad == null) {
                Log.d(TAG, "App open ad not ready")
                loadAppOpenAd()
                onAdDismissed()
                return@launch
            }
            
            Log.d(TAG, "✅ App Open: All conditions passed, showing ad")
            isShowingAd = true
            
            ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "App open ad dismissed")
                    appOpenAd = null
                    isShowingAd = false
                    loadAppOpenAd()
                    // Record ad shown for frequency cap
                    CoroutineScope(Dispatchers.Main).launch {
                        tracker?.recordAdShown()
                    }
                    onAdDismissed()
                }
                
                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    Log.e(TAG, "App open ad failed to show: ${adError.message}")
                    appOpenAd = null
                    isShowingAd = false
                    loadAppOpenAd()
                    onAdDismissed()
                }
                
                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "App open ad showed")
                }
            }
            
            ad.show(activity)
        }
    }
    
    // ==================== Activity Lifecycle ====================
    
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    
    // Note: App Open ad is NOT auto-shown here anymore
    // It should be triggered explicitly from HomeScreen
    override fun onActivityStarted(activity: Activity) {
        currentActivity = activity
    }
    
    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }
    
    override fun onActivityPaused(activity: Activity) {}
    
    override fun onActivityStopped(activity: Activity) {}
    
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    
    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity == activity) {
            currentActivity = null
        }
    }
    
    /**
     * Disable ads for premium users
     */
    fun disableAds() {
        adsEnabled = false
        interstitialAd = null
        appOpenAd = null
    }
    
    /**
     * Enable ads
     */
    fun enableAds() {
        adsEnabled = true
        loadInterstitialAd()
        loadAppOpenAd()
    }
}
