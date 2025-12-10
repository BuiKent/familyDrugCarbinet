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
    const val EDIT_MEDICINE = "edit_medicine/{inventoryId}"
    const val DRUG_REFERENCE = "drug_reference"
    const val DRUG_MONOGRAPH_DETAIL = "drug_monograph/{monographId}"
    const val ADD_MEDICINE = "add_medicine"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val PREMIUM = "premium"
    const val ABOUT = "about"
    
    fun groupCabinet(groupId: String) = "group_cabinet/$groupId"
    fun medicineDetail(inventoryId: Long) = "medicine_detail/$inventoryId"
    fun editMedicine(inventoryId: Long) = "edit_medicine/$inventoryId"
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
                onSearchClick = { /* Handled inside HomeScreen with SearchDialog */ },
                onAlertClick = { 
                    navController.navigate(CabinetDestinations.HISTORY)
                },
                onAddMedicineClick = {
                    navController.navigate(CabinetDestinations.ADD_MEDICINE)
                },
                onMedicineClick = { inventoryId ->
                    navController.navigate(CabinetDestinations.medicineDetail(inventoryId))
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
                onEditClick = {
                    navController.navigate(CabinetDestinations.editMedicine(inventoryId))
                },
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
        
        // Edit Medicine Screen
        composable(
            route = CabinetDestinations.EDIT_MEDICINE,
            arguments = listOf(navArgument("inventoryId") { type = NavType.LongType })
        ) { backStackEntry ->
            val inventoryId = backStackEntry.arguments?.getLong("inventoryId") ?: 0L
            EditMedicineScreen(
                inventoryId = inventoryId,
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }
        
        // Premium Screen
        composable(CabinetDestinations.PREMIUM) {
            PremiumScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
        
        // Settings Screen
        composable(CabinetDestinations.SETTINGS) {
            SettingsScreen(
                onNavigateToPremium = {
                    navController.navigate(CabinetDestinations.PREMIUM)
                },
                onNavigateToAbout = {
                    navController.navigate(CabinetDestinations.ABOUT)
                },
                onNavigateToPrivacyPolicy = { },
                onNavigateToTermsOfService = { }
            )
        }
        
        // About Screen
        composable(CabinetDestinations.ABOUT) {
            AboutScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
