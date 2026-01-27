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
                onNavigateToSchedule = { navController.navigate(Routes.Schedule) },
                onNavigateToLoop = { navController.navigate(Routes.Loop) },
                onNavigateToSetTime = { navController.navigate(Routes.SetTime) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // ================== SCHEDULE SCREEN ==================
        composable(Routes.Schedule) {
            ScheduleScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToLoop = {
                    navController.navigate(Routes.Loop) {
                        popUpTo(Routes.Home) { inclusive = false }
                    }
                },
                onNavigateToSetTime = {
                    navController.navigate(Routes.SetTime) {
                        popUpTo(Routes.Home) { inclusive = false }
                    }
                }
            )
        }

        // ================== LOOP SCREEN ==================
        composable(Routes.Loop) {
            LoopScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToSchedule = {
                    navController.navigate(Routes.Schedule) {
                        popUpTo(Routes.Home) { inclusive = false }
                    }
                },
                onNavigateToSetTime = {
                    navController.navigate(Routes.SetTime) {
                        popUpTo(Routes.Home) { inclusive = false }
                    }
                }
            )
        }

        // ================== SET TIME SCREEN ==================
        composable(Routes.SetTime) {
            SetTimeScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToSchedule = {
                    navController.navigate(Routes.Schedule) {
                        popUpTo(Routes.Home) { inclusive = false }
                    }
                },
                onNavigateToLoop = {
                    navController.navigate(Routes.Loop) {
                        popUpTo(Routes.Home) { inclusive = false }
                    }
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
