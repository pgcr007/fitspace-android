package com.fitspace.ar.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.fitspace.ar.ui.screens.ArScanScreen
import com.fitspace.ar.ui.screens.HomeScreen
import com.fitspace.ar.ui.screens.LoginScreen
import com.fitspace.ar.ui.screens.RegisterScreen

@Composable
fun FitSpaceNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = NavRoutes.LOGIN) {
        composable(NavRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) }
            )
        }
        composable(NavRoutes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.HOME) {
            HomeScreen(
                onLaunchArScan = { navController.navigate(NavRoutes.AR_SCAN) }
            )
        }
        composable(NavRoutes.AR_SCAN) {
            ArScanScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}