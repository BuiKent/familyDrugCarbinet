package com.superkent.familydrugcabinet.ads

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.superkent.familydrugcabinet.data.PremiumManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

/**
 * Device info helper class
 */
private data class DeviceInfo(
    val isLargeScreen: Boolean,
    val screenWidthDp: Int
)

/**
 * Enhanced Banner Ad component with:
 * - Auto-hide when Premium
 * - Retry logic with exponential backoff
 * - Adaptive sizing for tablets
 * - Better error handling
 * 
 * @param modifier Modifier for the banner container
 * @param adUnitId The AdMob ad unit ID
 * @param onNavigateToPremium Callback to navigate to Premium screen
 * @param onAdLoaded Callback when ad loads successfully
 * @param onAdFailedToLoad Callback when ad fails to load
 */
@Composable
fun BannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdManager.BANNER_AD_UNIT_ID,
    onNavigateToPremium: (() -> Unit)? = null,
    onAdLoaded: () -> Unit = {},
    onAdFailedToLoad: (LoadAdError) -> Unit = {}
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    
    // Check premium status - auto-hide if premium
    val premiumManager = remember { PremiumManager.getInstance(context) }
    val isPremium by premiumManager.isPremium.collectAsState(initial = false)
    
    // Don't show ads for premium users
    if (isPremium) return
    
    // Device detection for adaptive sizing
    val deviceInfo = remember(configuration) {
        val isTabletMode = configuration.screenWidthDp >= 600
        val isLandscapeMode = configuration.screenWidthDp > configuration.screenHeightDp
        val isFoldableMode = configuration.screenWidthDp > 1000 ||
                (configuration.screenWidthDp.toFloat() / configuration.screenHeightDp > 1.5f)
        val isLargeScreen = isTabletMode || isLandscapeMode || isFoldableMode
        
        DeviceInfo(
            isLargeScreen = isLargeScreen,
            screenWidthDp = configuration.screenWidthDp
        )
    }
    
    // Determine ad size based on device
    val adSize = remember(deviceInfo, context) {
        if (deviceInfo.isLargeScreen) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, deviceInfo.screenWidthDp)
        } else {
            AdSize.BANNER
        }
    }
    
    // Calculate banner height
    val bannerHeight = remember(adSize, deviceInfo) {
        val heightFromAdSize = adSize.height
        if (heightFromAdSize < 30) {
            if (deviceInfo.isLargeScreen) 90.dp else 50.dp
        } else {
            heightFromAdSize.dp
        }
    }
    
    var adLoaded by remember { mutableStateOf(false) }
    var retryCount by remember { mutableIntStateOf(0) }
    val maxRetries = 3
    // Use rememberCoroutineScope for proper lifecycle management
    val retryScope = rememberCoroutineScope()
    
    // Remember AdView
    val adView = remember(adUnitId, adSize) {
        AdView(context).apply {
            setAdSize(adSize)
            this.adUnitId = adUnitId
        }
    }
    
    // Load ad with retry logic
    LaunchedEffect(adUnitId, retryCount) {
        if (retryCount > maxRetries) {
            return@LaunchedEffect
        }
        
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
    }
    
    // Set up ad listeners
    DisposableEffect(adView) {
        val adListener = object : AdListener() {
            override fun onAdLoaded() {
                retryCount = 0
                adLoaded = true
                onAdLoaded()
            }
            
            override fun onAdFailedToLoad(error: LoadAdError) {
                adLoaded = false
                
                // Retry logic based on error type
                val shouldRetry = when (error.code) {
                    AdRequest.ERROR_CODE_NETWORK_ERROR,
                    AdRequest.ERROR_CODE_INTERNAL_ERROR -> retryCount < maxRetries
                    AdRequest.ERROR_CODE_NO_FILL -> false
                    else -> false
                }
                
                if (shouldRetry) {
                    val delayMs = (2000L * (retryCount + 1)).coerceAtMost(5000L)
                    retryScope.launch {
                        delay(delayMs)
                        retryCount++
                    }
                } else {
                    onAdFailedToLoad(error)
                }
            }
        }
        
        adView.adListener = adListener
        
        onDispose {
            try {
                adView.destroy()
            } catch (e: Exception) {
                // Ignore destroy errors
            }
        }
    }
    
    // Minimum height to ensure info button visibility
    val finalBannerHeight = remember(bannerHeight) {
        maxOf(bannerHeight, 50.dp)
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(finalBannerHeight)
    ) {
        // Render AdView
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    addView(adView)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        
        // Info button at top-right corner - navigates to Premium
        if (onNavigateToPremium != null) {
            IconButton(
                onClick = { onNavigateToPremium() },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Premium Info",
                    tint = Color(0xFFFF9800), // Orange color
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

/**
 * Adaptive Banner Ad that adjusts to screen width
 * Auto-hides for premium users
 */
@Composable
fun AdaptiveBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdManager.BANNER_AD_UNIT_ID,
    onNavigateToPremium: (() -> Unit)? = null
) {
    val context = LocalContext.current
    
    // Check premium status - auto-hide if premium
    val premiumManager = remember { PremiumManager.getInstance(context) }
    val isPremium by premiumManager.isPremium.collectAsState(initial = false)
    
    // Don't show ads for premium users
    if (isPremium) return
    
    var adLoaded by remember { mutableStateOf(false) }
    
    val adView = remember {
        AdView(context).apply {
            val displayMetrics = context.resources.displayMetrics
            val adWidthPixels = displayMetrics.widthPixels.toFloat()
            val density = displayMetrics.density
            val adWidth = (adWidthPixels / density).toInt()
            
            setAdSize(AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, adWidth))
            this.adUnitId = adUnitId
            
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    adLoaded = true
                }
                
                override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                    adLoaded = false
                }
            }
            
            loadAd(AdRequest.Builder().build())
        }
    }
    
    DisposableEffect(adView) {
        onDispose {
            adView.destroy()
        }
    }
    
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                    addView(adView)
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        
        // Info button
        if (onNavigateToPremium != null) {
            IconButton(
                onClick = onNavigateToPremium,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Premium Info",
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
