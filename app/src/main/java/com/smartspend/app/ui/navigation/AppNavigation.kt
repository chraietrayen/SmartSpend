package com.smartspend.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.smartspend.app.data.repository.ExpenseRepository
import com.smartspend.app.ui.screens.AddExpenseScreen
import com.smartspend.app.ui.screens.HomeScreen
import com.smartspend.app.ui.screens.TipsScreen
import com.smartspend.app.ui.viewmodel.*

/**
 * Navigation graph for the app
 */
@Composable
fun AppNavigation(
    navController: NavHostController,
    repository: ExpenseRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            com.smartspend.app.ui.screens.SplashScreen(
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Home Screen
        composable(Screen.Home.route) {
            val viewModel: HomeViewModel = viewModel(
                factory = HomeViewModelFactory(repository)
            )
            HomeScreen(
                viewModel = viewModel,
                onNavigateToAddExpense = {
                    navController.navigate(Screen.AddExpense.route)
                },
                onNavigateToTips = {
                    navController.navigate(Screen.Tips.route)
                }
            )
        }
        
        // Add Expense Screen
        composable(Screen.AddExpense.route) {
            val viewModel: AddExpenseViewModel = viewModel(
                factory = AddExpenseViewModelFactory(repository)
            )
            AddExpenseScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        // Tips Screen
        composable(Screen.Tips.route) {
            val viewModel: TipsViewModel = viewModel(
                factory = TipsViewModelFactory(repository)
            )
            TipsScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
