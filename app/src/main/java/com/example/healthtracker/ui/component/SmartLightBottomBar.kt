package com.example.healthtracker.ui.component

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.healthtracker.ui.theme.OnSurfaceGray
import com.example.healthtracker.ui.theme.PrimaryMint
import com.example.healthtracker.ui.theme.SurfaceDark

@Composable
fun SmartLightBottomBar(
    currentRoute: String,
    onNavigateToHome: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToLoop: () -> Unit,
    onNavigateToSetTime: () -> Unit
) {
    // NavigationBar with slightly translucent background over the gradient
    NavigationBar(
        containerColor = SurfaceDark.copy(alpha = 0.95f),
        contentColor = Color.White,
        tonalElevation = 0.dp,
        modifier = Modifier.height(80.dp)
    ) {
        NavigationBarItem(
            selected = currentRoute == "home",
            onClick = onNavigateToHome,
            icon = { 
                Icon(
                    Icons.Default.Lightbulb, 
                    contentDescription = "Lights",
                    modifier = Modifier.size(24.dp)
                ) 
            },
            label = { Text("Lights") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryMint,
                selectedTextColor = PrimaryMint,
                unselectedIconColor = OnSurfaceGray,
                unselectedTextColor = OnSurfaceGray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == "scenes",
            onClick = { /* Navigate to Scenes */ },
            icon = { 
                Icon(
                    Icons.Default.Image, 
                    contentDescription = "Scenes",
                    modifier = Modifier.size(24.dp)
                ) 
            },
            label = { Text("Scenes") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryMint,
                selectedTextColor = PrimaryMint,
                unselectedIconColor = OnSurfaceGray,
                unselectedTextColor = OnSurfaceGray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = currentRoute == "loop",
            onClick = onNavigateToLoop,
            icon = { 
                Icon(
                    Icons.Default.Loop, 
                    contentDescription = "Loop",
                    modifier = Modifier.size(24.dp)
                ) 
            },
            label = { Text("Loop") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryMint,
                selectedTextColor = PrimaryMint,
                unselectedIconColor = OnSurfaceGray,
                unselectedTextColor = OnSurfaceGray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = currentRoute == "schedule",
            onClick = onNavigateToSchedule,
            icon = { 
                Icon(
                    Icons.Default.Timer, 
                    contentDescription = "Routines",
                    modifier = Modifier.size(24.dp)
                ) 
            },
            label = { Text("Routines") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryMint,
                selectedTextColor = PrimaryMint,
                unselectedIconColor = OnSurfaceGray,
                unselectedTextColor = OnSurfaceGray,
                indicatorColor = Color.Transparent
            )
        )
        NavigationBarItem(
            selected = currentRoute == "profile",
            onClick = { /* Navigate to Profile */ },
            icon = { 
                Icon(
                    Icons.Default.Person, 
                    contentDescription = "Profile",
                    modifier = Modifier.size(24.dp)
                ) 
            },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PrimaryMint,
                selectedTextColor = PrimaryMint,
                unselectedIconColor = OnSurfaceGray,
                unselectedTextColor = OnSurfaceGray,
                indicatorColor = Color.Transparent
            )
        )
    }
}
