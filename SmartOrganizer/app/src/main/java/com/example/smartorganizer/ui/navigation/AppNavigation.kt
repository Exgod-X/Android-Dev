package com.example.smartorganizer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartorganizer.auth.GoogleAuthManager
import com.example.smartorganizer.ui.screens.DashboardScreen
import com.example.smartorganizer.ui.screens.IntegrationsScreen
import com.example.smartorganizer.ui.screens.PaymentsScreen
import com.example.smartorganizer.ui.screens.TasksScreen
import com.example.smartorganizer.ui.viewmodel.IntegrationsViewModel
import com.example.smartorganizer.ui.viewmodel.PaymentViewModel
import com.example.smartorganizer.ui.viewmodel.TaskViewModel

@Composable
fun AppNavigation(
    googleAuthManager: GoogleAuthManager
) {
    val navController = rememberNavController()
    val taskViewModel: TaskViewModel = hiltViewModel()
    val paymentViewModel: PaymentViewModel = hiltViewModel()
    val integrationsViewModel: IntegrationsViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = "dashboard") {
        composable("dashboard") { 
            DashboardScreen(
                navController = navController,
                taskViewModel = taskViewModel,
                paymentViewModel = paymentViewModel
            ) 
        }
        composable("tasks") {
            TasksScreen(
                navController = navController,
                taskViewModel = taskViewModel
            )
        }
        composable("payments") {
            PaymentsScreen(
                navController = navController,
                paymentViewModel = paymentViewModel
            )
        }
        composable("integrations") {
            IntegrationsScreen(
                navController = navController,
                viewModel = integrationsViewModel,
                googleAuthManager = googleAuthManager
            )
        }
    }
}
