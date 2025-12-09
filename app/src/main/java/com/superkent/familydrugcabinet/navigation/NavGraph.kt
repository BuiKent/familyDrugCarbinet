package com.superkent.familydrugcabinet.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.superkent.familydrugcabinet.data.SettingsStore
import com.superkent.familydrugcabinet.ui.screens.HistoryScreen
import com.superkent.familydrugcabinet.ui.screens.HomeScreen
import com.superkent.familydrugcabinet.ui.screens.OnboardingScreen
import com.superkent.familydrugcabinet.ui.screens.PremiumScreen
import com.superkent.familydrugcabinet.ui.screens.SettingsScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment

/**
 * Main navigation graph for the app
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settingsStore = remember { SettingsStore.getInstance(context) }
    
    // Use null as initial to distinguish "not yet loaded" from actual value
    // This ensures first-time users see onboarding instead of being skipped to Home
    val onboardingCompleted by settingsStore.onboardingCompleted.collectAsState(initial = null)
    
    // Show loading indicator while waiting for DataStore value
    if (onboardingCompleted == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }
    
    // Determine start destination based on onboarding status
    val startDestination = if (onboardingCompleted == true) Screen.Home.route else Screen.Onboarding.route
    
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onNavigateToRate = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=${context.packageName}")
                    )
                    context.startActivity(intent)
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen()
        }
        
        composable(Screen.History.route) {
            HistoryScreen()
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToPremium = {
                    navController.navigate(Screen.Premium.route)
                }
            )
        }
        
        composable(Screen.Premium.route) {
            PremiumScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

