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
    val routineViewModel: RoutineViewModel = viewModel()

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
                routineViewModel = routineViewModel,
                onNavigateToRoomSelection = { navController.navigate(Routes.RoomSelection) },
                onNavigateToLedControl = { lightId ->
                    navController.navigate(Routes.LedControl.replace("{lightId}", lightId))
                },
                onNavigateToCreateRoutine = { roomId ->
                    navController.navigate(Routes.RoutineTemplates.replace("{roomId}", roomId))
                },
                onNavigateToEditRoutine = { routine ->
                    routineViewModel.editingRoutine = routine
                    navController.navigate(Routes.EditRoutine)
                },
                onNavigateToRoutineDetail = { routine ->
                    navController.navigate(Routes.RoutineDetail.replace("{routineId}", routine.id))
                }
            )
        }

        // ================== ROUTINE TEMPLATES SCREEN ==================
        composable(Routes.RoutineTemplates) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            RoutineTemplatesScreen(
                roomId = roomId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { templateName, routineRoomId ->
                    routineViewModel.editingRoutine = null // New routine based on template
                    navController.navigate("edit_routine_new/$routineRoomId?template=$templateName")
                }
            )
        }

        // ================== EDIT ROUTINE SCREEN (for new routines with roomId) ==================
        composable("edit_routine_new/{roomId}?template={template}") { backStackEntry ->
            val templateName = backStackEntry.arguments?.getString("template") ?: "New Routine"
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            EditRoutineScreen(
                routineTitle = templateName,
                routineViewModel = routineViewModel,
                homeViewModel = homeViewModel,
                roomId = roomId,
                existingRoutine = null,
                onNavigateBack = { navController.popBackStack() },
                onSave = {
                    routineViewModel.editingRoutine = null
                    navController.popBackStack(Routes.Home, inclusive = false)
                }
            )
        }

        // ================== EDIT ROUTINE SCREEN (for editing existing) ==================
        composable(Routes.EditRoutine) {
            val existingRoutine = routineViewModel.editingRoutine
            EditRoutineScreen(
                routineTitle = existingRoutine?.title ?: "New Routine",
                routineViewModel = routineViewModel,
                homeViewModel = homeViewModel,
                roomId = existingRoutine?.roomId ?: "",
                existingRoutine = existingRoutine,
                onNavigateBack = { navController.popBackStack() },
                onSave = { 
                    routineViewModel.editingRoutine = null
                    navController.popBackStack(Routes.Home, inclusive = false)
                }
            )
        }

        // ================== ROUTINE DETAIL SCREEN ==================
        composable(Routes.RoutineDetail) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString("routineId") ?: ""
            val routine = routineViewModel.routines.find { it.id == routineId }

            if (routine != null) {
                RoutineDetailScreen(
                    routine = routine,
                    routineViewModel = routineViewModel,
                    homeViewModel = homeViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToEdit = {
                        routineViewModel.editingRoutine = routine
                        navController.navigate(Routes.EditRoutine)
                    }
                )
            } else {
                // Routine not found, go back
                navController.popBackStack()
            }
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
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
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
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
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
                    navController.navigate(Routes.Home) {
                        popUpTo(Routes.Home) { inclusive = true }
                    }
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
