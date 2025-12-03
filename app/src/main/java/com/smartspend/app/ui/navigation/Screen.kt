package com.smartspend.app.ui.navigation

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object AddExpense : Screen("add_expense")
    object Tips : Screen("tips")
}
