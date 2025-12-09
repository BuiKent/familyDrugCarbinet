package com.superkent.familydrugcabinet

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.superkent.familydrugcabinet.ads.AdManager
import com.superkent.familydrugcabinet.ads.InterstitialAdManager
import com.superkent.familydrugcabinet.data.AppUsageTracker
import com.superkent.familydrugcabinet.data.SettingsStore
import com.superkent.familydrugcabinet.navigation.NavGraph
import com.superkent.familydrugcabinet.navigation.Screen
import com.superkent.familydrugcabinet.ui.components.BottomNavigationBar
import com.superkent.familydrugcabinet.ui.theme.FamilyDrugCabinetTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Restore saved language preference BEFORE setContent
        // Use runBlocking briefly to ensure locale is applied before UI renders
        val settingsStore = SettingsStore.getInstance(applicationContext)
        runBlocking {
            val savedLanguage = settingsStore.language.first()
            Log.d("LanguageSwitch", "=== APP STARTUP ===")
            Log.d("LanguageSwitch", "Read from DataStore: savedLanguage='$savedLanguage' (empty=${savedLanguage.isEmpty()})")
            
            // Default to Vietnamese if no language saved
            val languageToApply = savedLanguage.ifEmpty { "vi" }
            Log.d("LanguageSwitch", "Applying locale: '$languageToApply'")
            
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageToApply)
            )
            Log.d("LanguageSwitch", "Locale applied successfully: $languageToApply")
        }
        
        // Initialize AdManager
        AdManager.initialize(application)
        
        // Initialize InterstitialAdManager
        InterstitialAdManager.initialize(application)
        
        // Increment app launch count
        lifecycleScope.launch {
            AppUsageTracker.getInstance(applicationContext).incrementAppLaunchCount()
        }
        
        enableEdgeToEdge()
        setContent {
            FamilyDrugCabinetTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    
    // Show bottom bar ONLY on 3 main screens: Home, History, Settings
    // Hide on Onboarding, Premium, and all detail screens (GroupCabinet, MedicineDetail, etc.)
    val showBottomBar = currentRoute == Screen.Home.route || 
                        currentRoute == Screen.History.route || 
                        currentRoute == Screen.Settings.route

    // Use Box with overlay bottom bar for floating glass effect
    Box(modifier = Modifier.fillMaxSize()) {
        // Main content
        NavGraph(
            navController = navController,
            modifier = Modifier.fillMaxSize()
        )
        

        // Floating bottom navigation bar (overlays content)
        if (showBottomBar) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                // Scrim box remains behind everything
                // Theme-aware: White scrim for light mode, Black scrim for dark mode
                val isDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
                val scrimColor = if (isDarkTheme) {
                    com.superkent.familydrugcabinet.ui.theme.VoidBlack.copy(alpha = 0.95f)
                } else {
                    com.superkent.familydrugcabinet.ui.theme.ClinicMilk.copy(alpha = 0.95f) // Light milky white
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp) // Increase height to cover ad area too
                        .align(Alignment.BottomCenter)
                        .background(
                            brush = androidx.compose.ui.graphics.Brush.verticalGradient(
                                colors = listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,
                                    scrimColor
                                )
                            )
                        )
                )

                // Layout: Bottom Nav -> Banner Ad (banner below bottom menu)
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Bottom Navigation Bar (above banner)
                    BottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigate = { screen ->
                            navController.navigate(screen.route) {
                                popUpTo(Screen.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    
                    // Spacing between bottom nav and banner
                    androidx.compose.foundation.layout.Spacer(
                        modifier = Modifier.height(4.dp)
                    )
                    
                    // Banner Ad below bottom nav (only in non-premium mode)
                    com.superkent.familydrugcabinet.ads.BannerAd(
                        onNavigateToPremium = {
                            navController.navigate(Screen.Premium.route)
                        }
                    )
                }
            }
        }
    }
}
