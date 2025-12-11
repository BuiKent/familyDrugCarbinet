package com.superkent.familydrugcabinet.navigation

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object Schedule : Screen("schedule")
    data object AddSchedule : Screen("add_schedule")
    data object Scanner : Screen("scanner")
    data object CabinetScan : Screen("cabinet_scan")
    data object EmergencyKits : Screen("emergency_kits")
    data object History : Screen("history")
    data object Settings : Screen("settings")
    data object ManageMembers : Screen("manage_members")
    data object Premium : Screen("premium")
    data object PrescriptionReview : Screen("prescription_review")
}
