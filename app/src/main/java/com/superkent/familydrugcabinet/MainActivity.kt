package com.superkent.familydrugcabinet

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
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
import com.superkent.familydrugcabinet.notification.ReminderNotificationHelper
import com.superkent.familydrugcabinet.notification.ReminderWorker
import com.superkent.familydrugcabinet.notification.ExpiryCheckWorker
import com.superkent.familydrugcabinet.notification.ExpiryNotificationHelper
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
        
        lifecycleScope.launch {
            AppUsageTracker.getInstance(applicationContext).incrementAppLaunchCount()
        }
        
        // Initialize notification channels
        ReminderNotificationHelper.createNotificationChannel(this)
        ExpiryNotificationHelper.createNotificationChannel(this)
        
        // Schedule reminder worker
        ReminderWorker.schedule(this)
        
        // Schedule daily expiry check worker
        ExpiryCheckWorker.schedule(this)
        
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
    
    // Show bottom MENU only on 4 main screens
    val showBottomMenu = currentRoute == Screen.Home.route || 
                         currentRoute == Screen.Schedule.route ||
                         currentRoute == Screen.History.route || 
                         currentRoute == Screen.Settings.route
    
    // Show banner on all screens EXCEPT onboarding and premium
    val showBanner = currentRoute != Screen.Onboarding.route && 
                     currentRoute != Screen.Premium.route

    // Use Box with overlay for floating effect
    Box(modifier = Modifier.fillMaxSize()) {
        // Main content
        NavGraph(
            navController = navController,
            modifier = Modifier.fillMaxSize()
        )
        
        // Bottom overlay (Banner + optionally BottomMenu)
        if (showBanner) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                // Scrim gradient background
                val isDarkTheme = androidx.compose.foundation.isSystemInDarkTheme()
                val scrimColor = if (isDarkTheme) {
                    com.superkent.familydrugcabinet.ui.theme.VoidBlack.copy(alpha = 0.95f)
                } else {
                    com.superkent.familydrugcabinet.ui.theme.ClinicMilk.copy(alpha = 0.95f)
                }
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (showBottomMenu) 200.dp else 120.dp)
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

                // Layout column with system navigation insets
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(
                            bottom = WindowInsets.navigationBars
                                .asPaddingValues()
                                .calculateBottomPadding()
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Bottom Navigation Bar (only on main screens)
                    if (showBottomMenu) {
                        BottomNavigationBar(
                            currentRoute = currentRoute,
                            onNavigate = { screen ->
                                // Navigate with proper back stack handling
                                if (screen.route != currentRoute) {
                                    if (screen == Screen.Home) {
                                        // Navigate to Home - clear all back stack above Home
                                        navController.navigate(screen.route) {
                                            popUpTo(Screen.Home.route) {
                                                inclusive = true
                                            }
                                            launchSingleTop = true
                                        }
                                    } else {
                                        // Navigate to other screens - keep Home in back stack
                                        navController.navigate(screen.route) {
                                            popUpTo(Screen.Home.route) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                            }
                        )
                        
                        // Spacing between bottom nav and banner
                        androidx.compose.foundation.layout.Spacer(
                            modifier = Modifier.height(4.dp)
                        )
                    }
                    
                    // Banner Ad (on all screens except onboarding/premium)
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

