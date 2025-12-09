package com.superkent.familydrugcabinet.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.superkent.familydrugcabinet.ui.screens.*

/**
 * Navigation destinations for the app
 */
object CabinetDestinations {
    const val HOME = "home"
    const val GROUP_CABINET = "group_cabinet/{groupId}"
    const val MEDICINE_DETAIL = "medicine_detail/{inventoryId}"
    const val DRUG_REFERENCE = "drug_reference"
    const val DRUG_MONOGRAPH_DETAIL = "drug_monograph/{monographId}"
    const val ADD_MEDICINE = "add_medicine"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    
    fun groupCabinet(groupId: String) = "group_cabinet/$groupId"
    fun medicineDetail(inventoryId: Long) = "medicine_detail/$inventoryId"
    fun drugMonographDetail(monographId: Long) = "drug_monograph/$monographId"
}

/**
 * Main navigation graph for the app
 */
@Composable
fun CabinetNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = CabinetDestinations.HOME
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Home Screen (Cabinet View)
        composable(CabinetDestinations.HOME) {
            HomeScreen(
                onGroupClick = { groupId ->
                    navController.navigate(CabinetDestinations.groupCabinet(groupId))
                },
                onSearchClick = { /* TODO: Search dialog/screen */ },
                onAlertClick = { /* TODO: Alerts screen */ },
                onAddMedicineClick = {
                    navController.navigate(CabinetDestinations.ADD_MEDICINE)
                }
            )
        }
        
        // Group Cabinet Screen
        composable(
            route = CabinetDestinations.GROUP_CABINET,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            GroupCabinetScreen(
                groupId = groupId,
                onBackClick = { navController.popBackStack() },
                onMedicineClick = { inventoryId ->
                    navController.navigate(CabinetDestinations.medicineDetail(inventoryId))
                },
                onAddMedicineClick = {
                    navController.navigate(CabinetDestinations.ADD_MEDICINE)
                }
            )
        }
        
        // Medicine Detail Screen
        composable(
            route = CabinetDestinations.MEDICINE_DETAIL,
            arguments = listOf(navArgument("inventoryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val inventoryId = backStackEntry.arguments?.getLong("inventoryId") ?: 0L
            MedicineDetailScreen(
                inventoryId = inventoryId,
                onBackClick = { navController.popBackStack() },
                onEditClick = { /* TODO: Edit medicine screen */ },
                onDrugReferenceClick = {
                    navController.navigate(CabinetDestinations.DRUG_REFERENCE)
                }
            )
        }
        
        // Drug Reference Screen
        composable(CabinetDestinations.DRUG_REFERENCE) {
            DrugReferenceScreen(
                onBackClick = { navController.popBackStack() },
                onMonographClick = { monographId ->
                    navController.navigate(CabinetDestinations.drugMonographDetail(monographId))
                }
            )
        }
        
        // Drug Monograph Detail Screen
        composable(
            route = CabinetDestinations.DRUG_MONOGRAPH_DETAIL,
            arguments = listOf(navArgument("monographId") { type = NavType.LongType })
        ) { backStackEntry ->
            val monographId = backStackEntry.arguments?.getLong("monographId") ?: 0L
            DrugMonographDetailScreen(
                monographId = monographId,
                onBackClick = { navController.popBackStack() }
            )
        }
        
        // Add Medicine Screen
        composable(CabinetDestinations.ADD_MEDICINE) {
            AddMedicineScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.popBackStack()
                }
            )
        }
        
        // History Screen
        composable(CabinetDestinations.HISTORY) {
            HistoryScreen(
                onMedicineClick = { inventoryId ->
                    navController.navigate(CabinetDestinations.medicineDetail(inventoryId))
                }
            )
        }
        
        // Settings Screen
        composable(CabinetDestinations.SETTINGS) {
            SettingsScreen(
                onNavigateToPremium = { /* TODO: Premium screen */ },
                onNavigateToAbout = { /* TODO: About screen */ },
                onNavigateToPrivacyPolicy = { },
                onNavigateToTermsOfService = { }
            )
        }
    }
}
