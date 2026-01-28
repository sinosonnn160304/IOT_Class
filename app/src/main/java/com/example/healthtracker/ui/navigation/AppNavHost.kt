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

        // ================== ROUTINE LANDING SCREEN ==================
        composable(Routes.RoutineLanding) {
            RoutineLandingScreen(
                onNavigateToCreate = { navController.navigate(Routes.RoutineTemplates) },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToLoop = {
                    // Loop needs a lightId, but we are in global context. 
                    // For now, maybe navigate to Home or show a toast?
                    // Or navigate to Loop with a default/first light?
                    // Let's just navigate to Home for now as Loop is device-specific.
                    navController.navigate(Routes.Home) 
                },
                onNavigateToSchedule = { /* Already here */ }
            )
        }

        // ================== ROUTINE TEMPLATES SCREEN ==================
        composable(Routes.RoutineTemplates) {
            RoutineTemplatesScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { templateName ->
                    navController.navigate(Routes.EditRoutine)
                }
            )
        }

        // ================== EDIT ROUTINE SCREEN ==================
        composable(Routes.EditRoutine) {
            EditRoutineScreen(
                routineTitle = "New Routine",
                onNavigateBack = { navController.popBackStack() },
                onSave = { 
                    // Save logic here
                    navController.popBackStack(Routes.RoutineLanding, inclusive = false)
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
                    navController.navigate(Routes.RoutineLanding)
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

        // ================== SCHEDULE SCREEN (Legacy/Specific Device) ==================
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
                viewModel = homeViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = {
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
                },
                onNavigateToSchedule = {
                    navController.navigate(Routes.RoutineLanding)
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
                    navController.navigate(Routes.RoutineLanding)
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
