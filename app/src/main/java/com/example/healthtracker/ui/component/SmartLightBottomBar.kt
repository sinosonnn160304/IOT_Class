package com.example.healthtracker.ui.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun SmartLightBottomBar(
    currentRoute: String,
    onNavigateToHome: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToLoop: () -> Unit,
    onNavigateToSetTime: () -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFF1E1E2E),
        contentColor = Color.White,
        tonalElevation = 0.dp
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = onNavigateToHome,
            icon = { Icon(Icons.Default.Lightbulb, contentDescription = null) },
            label = { Text("Lights") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFB2EBF2),
                selectedTextColor = Color(0xFFB2EBF2),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == "scenes",
            onClick = { /* Navigate to Scenes */ },
            icon = { Icon(Icons.Default.Image, contentDescription = null) },
            label = { Text("Scenes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFB2EBF2),
                selectedTextColor = Color(0xFFB2EBF2),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = currentRoute == "loop",
            onClick = onNavigateToLoop,
            icon = { Icon(Icons.Default.Loop, contentDescription = null) },
            label = { Text("Loop") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFB2EBF2),
                selectedTextColor = Color(0xFFB2EBF2),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = currentRoute == "schedule",
            onClick = onNavigateToSchedule,
            icon = { Icon(Icons.Default.Timer, contentDescription = null) },
            label = { Text("Routines") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFB2EBF2),
                selectedTextColor = Color(0xFFB2EBF2),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = { /* Navigate to Profile */ },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFB2EBF2),
                selectedTextColor = Color(0xFFB2EBF2),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
    }
}
