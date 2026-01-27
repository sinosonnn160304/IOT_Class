package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthtracker.ui.component.SmartLightBottomBar
import com.example.healthtracker.ui.theme.*

@Composable
fun RoutineLandingScreen(
    onNavigateToCreate: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToLoop: () -> Unit,
    onNavigateToSchedule: () -> Unit // Keep this for bottom bar consistency, though we are IN the schedule/routine flow
) {
    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            SmartLightBottomBar(
                currentRoute = "schedule", // Highlight "Routines" tab
                onNavigateToHome = onNavigateToHome,
                onNavigateToSchedule = { /* Already here */ },
                onNavigateToLoop = onNavigateToLoop,
                onNavigateToSetTime = { /* Not needed here */ }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Circular Image Placeholder
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF4FC3F7).copy(alpha = 0.2f),
                                Color(0xFF29B6F6).copy(alpha = 0.1f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // You would typically load the image here. 
                // Using a colored box for now to represent the "Living room" image.
                Box(
                    modifier = Modifier
                        .size(260.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.3f))
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = "Create your first routine",
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurfaceWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Routines are automations designed to integrate seamlessly into daily activities, enhancing comfort, convenience, and overall well-being.",
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurfaceGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            Button(
                onClick = onNavigateToCreate,
                modifier = Modifier
                    .height(56.dp)
                    .width(200.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB2EBF2), // Pastel Cyan/Mint
                    contentColor = Color.Black
                ),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text(
                    "Create routine",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
