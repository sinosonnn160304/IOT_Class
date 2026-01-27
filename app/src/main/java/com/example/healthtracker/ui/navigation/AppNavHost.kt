package com.example.healthtracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.healthtracker.ui.screen.*
import com.example.healthtracker.viewmodel.*

@Composable
fun AppNavHost(
    navController: NavHostController,
    loginViewModel: LoginViewModel
) {
    val homeViewModel: com.example.healthtracker.viewmodel.HomeViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.Launch
    ) {
        // ================== LAUNCH SCREEN ==================
        composable(Routes.Launch) {
            LaunchScreen(
                onNavigateToSplash = {
                    navController.navigate(Routes.Splash) {
                        popUpTo(Routes.Launch) { inclusive = true }
                    }
                },
                onNavigateToMain = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Launch) { inclusive = true }
                    }
                }
            )
        }

        // ================== SPLASH SCREEN ==================
        composable(Routes.Splash) {
            SplashScreen(
                onNavigateToLogin = { navController.navigate(Routes.Login) },
                onNavigateToSignup = { navController.navigate(Routes.Signup) }
            )
        }

        // ================== LOGIN SCREEN ==================
        composable(Routes.Login) {
            LoginScreen(
                loginViewModel = loginViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.RoomSelection) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
                onNavigateToSignup = { navController.navigate(Routes.Signup) },
                onBackToSplash = { navController.navigate(Routes.Splash) }
            )
        }

        // ================== SIGNUP SCREEN ==================
        composable(Routes.Signup) {
            SignupScreen(
                onBackToSplash = { navController.navigate(Routes.Splash) },
                onNavigateToLogin = { navController.navigate(Routes.Login) }
            )
        }

        // ================== HOME SCREEN ==================
        composable(Routes.Home) {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToRoomSelection = { navController.navigate(Routes.RoomSelection) },
                onNavigateToLedControl = { lightId ->
                    navController.navigate(Routes.LedControl.replace("{lightId}", lightId))
                }
            )
        }

        // ================== LED CONTROL SCREEN ==================
        composable(Routes.LedControl) { backStackEntry ->
            val lightId = backStackEntry.arguments?.getString("lightId") ?: ""
            LedControlScreen(
                lightId = lightId,
                viewModel = homeViewModel,
                onLogout = {
                    loginViewModel.logout {
                        navController.navigate(Routes.Splash) {
                            popUpTo(Routes.Home) { inclusive = true }
                        }
                    }
                },
                onNavigateToSchedule = {
                    navController.navigate(Routes.Schedule.replace("{lightId}", lightId))
                },
                onNavigateToLoop = {
                    navController.navigate(Routes.Loop.replace("{lightId}", lightId))
                },
                onNavigateToSetTime = {
                    navController.navigate(Routes.SetTime.replace("{lightId}", lightId))
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ================== SCHEDULE SCREEN ==================
        composable(Routes.Schedule) { backStackEntry ->
            val lightId = backStackEntry.arguments?.getString("lightId") ?: ""
            ScheduleScreen(
                lightId = lightId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToLoop = {
                    navController.navigate(Routes.Loop.replace("{lightId}", lightId))
                },
                onNavigateToSetTime = {
                    navController.navigate(Routes.SetTime.replace("{lightId}", lightId))
                }
            )
        }

        // ================== LOOP SCREEN ==================
        composable(Routes.Loop) { backStackEntry ->
            val lightId = backStackEntry.arguments?.getString("lightId") ?: ""
            LoopScreen(
                lightId = lightId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToSchedule = {
                    navController.navigate(Routes.Schedule.replace("{lightId}", lightId))
                },
                onNavigateToSetTime = {
                    navController.navigate(Routes.SetTime.replace("{lightId}", lightId))
                }
            )
        }

        // ================== SET TIME SCREEN ==================
        composable(Routes.SetTime) { backStackEntry ->
            val lightId = backStackEntry.arguments?.getString("lightId") ?: ""
            SetTimeScreen(
                lightId = lightId,
                viewModel = homeViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToSchedule = {
                    navController.navigate(Routes.Schedule.replace("{lightId}", lightId))
                },
                onNavigateToLoop = {
                    navController.navigate(Routes.Loop.replace("{lightId}", lightId))
                }
            )
        }

        // ================== ROOM SELECTION SCREEN ==================
        composable(Routes.RoomSelection) {
            RoomSelectionScreen(
                viewModel = homeViewModel,
                onNavigateToMain = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.RoomSelection) { inclusive = true }
                    }
                }
            )
        }
    }
}
