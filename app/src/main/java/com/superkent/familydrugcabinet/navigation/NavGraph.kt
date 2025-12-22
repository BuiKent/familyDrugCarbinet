package com.superkent.familydrugcabinet.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.superkent.familydrugcabinet.data.SettingsStore
import com.superkent.familydrugcabinet.ui.screens.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment

// Smooth navigation transitions to prevent screen flash
private const val TRANSITION_DURATION = 300

private fun enterTransition(): EnterTransition = fadeIn(
    animationSpec = tween(TRANSITION_DURATION)
) + slideInHorizontally(
    initialOffsetX = { it / 4 },
    animationSpec = tween(TRANSITION_DURATION)
)

private fun exitTransition(): ExitTransition = fadeOut(
    animationSpec = tween(TRANSITION_DURATION)
) + slideOutHorizontally(
    targetOffsetX = { -it / 4 },
    animationSpec = tween(TRANSITION_DURATION)
)

private fun popEnterTransition(): EnterTransition = fadeIn(
    animationSpec = tween(TRANSITION_DURATION)
) + slideInHorizontally(
    initialOffsetX = { -it / 4 },
    animationSpec = tween(TRANSITION_DURATION)
)

private fun popExitTransition(): ExitTransition = fadeOut(
    animationSpec = tween(TRANSITION_DURATION)
) + slideOutHorizontally(
    targetOffsetX = { it / 4 },
    animationSpec = tween(TRANSITION_DURATION)
)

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
        modifier = modifier,
        enterTransition = { enterTransition() },
        exitTransition = { exitTransition() },
        popEnterTransition = { popEnterTransition() },
        popExitTransition = { popExitTransition() }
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
                        "https://play.google.com/store/apps/details?id=${context.packageName}".toUri()
                    )
                    context.startActivity(intent)
                }
            )
        }
        
        // Home Screen with navigation callbacks
        composable(Screen.Home.route) {
            HomeScreen(
                onGroupClick = { groupId ->
                    navController.navigate("group_cabinet/$groupId")
                },
                onSearchClick = {
                    navController.navigate("unified_search")
                },
                onAlertClick = {
                    // Navigate to history to see expiring medicines
                    navController.navigate(Screen.History.route)
                },
                onAddMedicineClick = {
                    navController.navigate("add_medicine")
                },
                onCabinetScanClick = {
                    navController.navigate(Screen.CabinetScan.route)
                },
                onHealthTwinClick = {
                    // navController.navigate("health_twin")
                }
            )
        }
        
        // Group Cabinet Screen
        composable(
            route = "group_cabinet/{groupId}",
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            GroupCabinetScreen(
                groupId = groupId,
                onBackClick = { navController.popBackStack() },
                onMedicineClick = { inventoryId ->
                    navController.navigate("medicine_detail/$inventoryId")
                },
                onAddMedicineClick = {
                    navController.navigate("add_medicine")
                }
            )
        }
        
        // Medicine Detail Screen
        composable(
            route = "medicine_detail/{inventoryId}",
            arguments = listOf(navArgument("inventoryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val inventoryId = backStackEntry.arguments?.getLong("inventoryId") ?: 0L
            MedicineDetailScreen(
                inventoryId = inventoryId,
                onBackClick = { navController.popBackStack() },
                onEditClick = { 
                    navController.navigate("edit_medicine/$inventoryId")
                },
                onDrugReferenceClick = {
                    // navController.navigate("drug_reference")
                }
            )
        }
        
        // Edit Medicine Screen
        composable(
            route = "edit_medicine/{inventoryId}",
            arguments = listOf(navArgument("inventoryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val inventoryId = backStackEntry.arguments?.getLong("inventoryId") ?: 0L
            EditMedicineScreen(
                inventoryId = inventoryId,
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }
        
        /* Hiding for rebranding
        // Health Twin Screen
        composable("health_twin") {
            HealthTwinScreen(
                onBackClick = { navController.popBackStack() },
                onAddMedicineClick = {
                    // Navigate to add medicine
                    navController.navigate("add_medicine")
                }
            )
        }
        */

        // Unified Search Screen (combines cabinet search + drug reference)
        composable("unified_search") {
            UnifiedSearchScreen(
                onBackClick = { navController.popBackStack() },
                onMedicineClick = { medicineId ->
                    navController.navigate("medicine_detail/$medicineId")
                },
                onMonographClick = { monographId ->
                    // navController.navigate("drug_monograph/$monographId")
                }
            )
        }
        
        /* Hiding for rebranding
        // Drug Reference Screen (kept for deep linking / settings access)
        composable("drug_reference") {
            DrugReferenceScreen(
                onBackClick = { navController.popBackStack() },
                onMonographClick = { monographId ->
                    navController.navigate("drug_monograph/$monographId")
                }
            )
        }
        */
        
        /* Hiding for rebranding
        // Drug Monograph Detail Screen
        composable(
            route = "drug_monograph/{monographId}",
            arguments = listOf(navArgument("monographId") { type = NavType.LongType })
        ) { backStackEntry ->
            val monographId = backStackEntry.arguments?.getLong("monographId") ?: 0L
            DrugMonographDetailScreen(
                monographId = monographId,
                onBackClick = { navController.popBackStack() }
            )
        }
        */
        
        // Add Medicine Screen
        composable("add_medicine") {
            AddMedicineScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.popBackStack()
                },
                onScanClick = {
                    navController.navigate(Screen.Scanner.route)
                }
            )
        }
        
        // Scanner Screen
        composable(Screen.Scanner.route) {
            ScannerScreen(
                onBackClick = { navController.popBackStack() },
                onScanComplete = { scannedInfo ->
                    // Check if this is from prescription mode with rawText
                    /* Hiding prescription review for rebranding
                    val rawText = scannedInfo.rawText
                    if (rawText != null && rawText.length > 100) {
                        // For full prescriptions, navigate to review screen
                        // Store prescription data for review
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "prescription_text", rawText
                        )
                        navController.navigate(Screen.PrescriptionReview.route)
                    } else {
                    */
                        // For simple scans, go back to AddMedicineScreen
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "scanned_name", scannedInfo.name ?: ""
                        )
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "scanned_strength", scannedInfo.strength ?: ""
                        )
                        navController.previousBackStackEntry?.savedStateHandle?.set(
                            "scanned_form", scannedInfo.form ?: ""
                        )
                        navController.popBackStack()
                    // }
                }
            )
        }
        
        /* Hiding prescription review screen for rebranding
        // Prescription Review Screen
        composable(Screen.PrescriptionReview.route) {
            val prescriptionText = navController.previousBackStackEntry
                ?.savedStateHandle?.get<String>("prescription_text") ?: ""
            
            // Parse prescription using PrescriptionParser
            val parsedPrescription = remember(prescriptionText) {
                com.superkent.familydrugcabinet.ocr.PrescriptionParser.parse(prescriptionText)
            }
            
            PrescriptionReviewScreen(
                prescription = parsedPrescription,
                onBackClick = { navController.popBackStack() },
                onRetakeClick = {
                    navController.popBackStack()
                    // Stay on scanner
                },
                onSaveAll = { medications ->
                    // Navigate to add medicine with first medication prefilled
                    val first = medications.firstOrNull()
                    if (first != null) {
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "scanned_name", first.name
                        )
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "scanned_strength", first.strength ?: ""
                        )
                    }
                    navController.navigate("add_medicine") {
                        popUpTo(Screen.Scanner.route) { inclusive = true }
                    }
                },
                onAddMedicine = {
                    // User wants to manually add a medicine
                    navController.navigate("add_medicine")
                }
            )
        }
        */
        
        // Schedule Screen
        composable(Screen.Schedule.route) {
            ScheduleScreen(
                onAddScheduleClick = {
                    navController.navigate(Screen.AddSchedule.route)
                },
                onScheduleClick = { /* Schedule detail - future enhancement */ }
            )
        }
        
        // Add Schedule Screen
        composable(Screen.AddSchedule.route) {
            AddScheduleScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.popBackStack()
                }
            )
        }
        
        // History Screen
        composable(Screen.History.route) {
            HistoryScreen(
                onMedicineClick = { inventoryId ->
                    navController.navigate("medicine_detail/$inventoryId")
                }
            )
        }
        
        // Settings Screen
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToPremium = {
                    navController.navigate(Screen.Premium.route)
                },
                onNavigateToEmergencyKits = {
                    navController.navigate(Screen.EmergencyKits.route)
                },
                onNavigateToManageMembers = {
                    navController.navigate(Screen.ManageMembers.route)
                },
                onNavigateToAbout = {
                    navController.navigate("about")
                }
            )
        }
        
        // About Screen
        composable("about") {
            com.superkent.familydrugcabinet.ui.screens.AboutScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        
        // Manage Members Screen
        composable(Screen.ManageMembers.route) {
            val viewModel: com.superkent.familydrugcabinet.ui.cabinet.MemberManagementViewModel = 
                androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = com.superkent.familydrugcabinet.ui.cabinet.MemberManagementViewModel.provideFactory(LocalContext.current)
                )
            
            MemberManagementScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
        
        // Emergency Kits Screen
        composable(Screen.EmergencyKits.route) {
            EmergencyKitsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        
        // Cabinet Scan Screen
        composable(Screen.CabinetScan.route) {
            CabinetScanScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddMedicines = { medicines ->
                    if (medicines.isNotEmpty()) {
                        // Save first scanned name to AddMedicine prefill
                        navController.currentBackStackEntry?.savedStateHandle?.set(
                            "scanned_name", medicines.firstOrNull() ?: ""
                        )
                        navController.navigate("add_medicine") {
                            popUpTo(Screen.CabinetScan.route) { inclusive = true }
                        }
                    } else {
                        navController.popBackStack()
                    }
                }
            )
        }
        
        // Premium Screen
        composable(Screen.Premium.route) {
            PremiumScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}

