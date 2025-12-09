package com.superkent.familydrugcabinet.navigation

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    data object Onboarding : Screen("onboarding")
    data object Home : Screen("home")
    data object History : Screen("history")
    data object Settings : Screen("settings")
    data object Premium : Screen("premium")
}
