package com.askitloud.hard75challengetracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.askitloud.hard75challengetracker.presentation.viewmodel.DashboardViewModel
import com.askitloud.hard75challengetracker.presentation.viewmodel.HistoryViewModel
import com.askitloud.hard75challengetracker.ui.screens.DashboardScreen
import com.askitloud.hard75challengetracker.ui.screens.FailureScreen
import com.askitloud.hard75challengetracker.ui.screens.HistoryScreen
import com.askitloud.hard75challengetracker.ui.screens.MotivationScreen

/**
 * Navigation routes for the app
 */
sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Motivation : Screen("motivation")
    data object Failure : Screen("failure")
    data object History : Screen("history")
}

/**
 * Main navigation host for the app
 */
@Composable
fun Hard75NavHost(
    navController: NavHostController,
    dashboardViewModel: DashboardViewModel,
    historyViewModel: HistoryViewModel,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motivationState by dashboardViewModel.motivationState.collectAsState()
    val failureState by dashboardViewModel.failureState.collectAsState()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            // Check if we need to show motivation or failure screens
            when {
                motivationState.isVisible -> {
                    MotivationScreen(
                        dayCompleted = motivationState.dayCompleted,
                        quote = motivationState.quote,
                        streakMessage = motivationState.streakMessage,
                        onDismiss = { dashboardViewModel.dismissMotivation() }
                    )
                }
                failureState.isVisible -> {
                    FailureScreen(
                        daysLost = failureState.daysLost,
                        failedTask = failureState.failedTask,
                        attemptNumber = failureState.attemptNumber,
                        longestStreak = failureState.longestStreak,
                        onRestart = { dashboardViewModel.confirmRestart() }
                    )
                }
                else -> {
                    DashboardScreen(
                        viewModel = dashboardViewModel,
                        onTakePhoto = onTakePhoto,
                        onNavigateToHistory = {
                            navController.navigate(Screen.History.route)
                        }
                    )
                }
            }
        }
        
        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = historyViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

