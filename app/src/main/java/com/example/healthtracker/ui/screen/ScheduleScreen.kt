package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthtracker.ui.component.SmartLightBottomBar
import com.example.healthtracker.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    lightId: String,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToLoop: () -> Unit,
    onNavigateToSetTime: () -> Unit
) {
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedTime by remember { mutableStateOf("08:00 AM") }
    
    val schedules = remember {
        mutableStateListOf(
            ScheduleItem("Morning", "06:00 AM", AccentYellow, true), // Warm yellow
            ScheduleItem("Noon", "12:00 PM", AccentBlue, true),    // Bright blue
            ScheduleItem("Evening", "06:00 PM", AccentOrange, true), // Sunset orange
            ScheduleItem("Night", "10:00 PM", AccentPurple, false)   // Deep purple
        )
    }

    Scaffold(
        containerColor = Color.Transparent, // Transparent to show global AppBackground
        bottomBar = {
            SmartLightBottomBar(
                currentRoute = "schedule",
                onNavigateToHome = onNavigateToHome,
                onNavigateToSchedule = { /* Already here */ },
                onNavigateToLoop = onNavigateToLoop,
                onNavigateToSetTime = onNavigateToSetTime
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = OnSurfaceWhite)
                }
                Text(
                    text = "Schedule",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Current Time / Set Time Section
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Current Schedule Time", style = MaterialTheme.typography.labelLarge, color = OnSurfaceGray)
                    Text(
                        text = selectedTime,
                        style = MaterialTheme.typography.displayMedium,
                        color = OnSurfaceWhite
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { showTimePicker = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryMint,
                            contentColor = OnPrimaryDark
                        ),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Set Time", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Daily Routine",
                style = MaterialTheme.typography.titleLarge,
                color = OnSurfaceWhite,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(schedules) { item ->
                    ScheduleRow(item)
                }
            }
        }
    }
}

@Composable
fun ScheduleRow(item: ScheduleItem) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors(containerColor = SurfaceVariantDark),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(item.color)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, color = OnSurfaceWhite)
                Text(item.time, style = MaterialTheme.typography.bodyMedium, color = OnSurfaceGray)
            }
            Switch(
                checked = item.isEnabled,
                onCheckedChange = { /* Update state */ },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimaryDark,
                    checkedTrackColor = PrimaryMint,
                    uncheckedThumbColor = OnSurfaceGray,
                    uncheckedTrackColor = SurfaceContainerDark
                )
            )
        }
    }
}

data class ScheduleItem(
    val name: String,
    val time: String,
    val color: Color,
    val isEnabled: Boolean
)
