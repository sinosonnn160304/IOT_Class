package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthtracker.model.RoutineData
import com.example.healthtracker.ui.theme.*
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.viewmodel.RoutineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailScreen(
    routine: RoutineData,
    routineViewModel: RoutineViewModel,
    homeViewModel: HomeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToEdit: () -> Unit
) {
    val lights = homeViewModel.lights
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isExecuting by remember { mutableStateOf(false) }

    val icon = getRoutineIcon(routine.iconId)
    val routineColor = Color(routine.color.r, routine.color.g, routine.color.b)

    LaunchedEffect(isExecuting) {
        if (isExecuting) {
            snackbarHostState.showSnackbar(
                message = "Routine executed successfully!",
                duration = SnackbarDuration.Short
            )
            isExecuting = false
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SuccessGreen,
                    contentColor = OnSurfaceWhite
                )
            }
        },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Routine Details",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnSurfaceWhite)
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryMint)
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = ErrorRed)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Large Icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(routineColor.copy(alpha = 0.2f))
                    .border(3.dp, routineColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = routineColor,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Title
            Text(
                text = routine.title,
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurfaceWhite,
                fontWeight = FontWeight.Bold
            )

            if (routine.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = routine.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceGray
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Schedule Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Schedule",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurfaceWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Time
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = PrimaryMint,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Time", style = MaterialTheme.typography.labelMedium, color = OnSurfaceGray)
                            Text(
                                formatTime(routine.hour, routine.minute),
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnSurfaceWhite
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Days
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = PrimaryMint,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Repeat", style = MaterialTheme.typography.labelMedium, color = OnSurfaceGray)
                            Text(
                                formatDays(routine.repeatDays),
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnSurfaceWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Info Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Action",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurfaceWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Turn On/Off
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (routine.isOn) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = if (routine.isOn) AccentYellow else OnSurfaceGray,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Power", style = MaterialTheme.typography.labelMedium, color = OnSurfaceGray)
                            Text(
                                if (routine.isOn) "Turn ON" else "Turn OFF",
                                style = MaterialTheme.typography.bodyLarge,
                                color = OnSurfaceWhite
                            )
                        }
                    }

                    if (routine.isOn) {
                        Spacer(modifier = Modifier.height(16.dp))

                        // Brightness
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = PrimaryMint,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Brightness", style = MaterialTheme.typography.labelMedium, color = OnSurfaceGray)
                                Text(
                                    "${(routine.brightness * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = OnSurfaceWhite
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Color
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(routineColor)
                                    .border(1.dp, OnSurfaceWhite.copy(alpha = 0.3f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Color", style = MaterialTheme.typography.labelMedium, color = OnSurfaceGray)
                                Text(
                                    "Custom Color",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = OnSurfaceWhite
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Target Devices Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Target Devices",
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurfaceWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val targetDevices = if (routine.targetDeviceIds.isEmpty()) {
                        lights
                    } else {
                        lights.filter { it.id in routine.targetDeviceIds }
                    }

                    if (targetDevices.isEmpty()) {
                        Text(
                            "All devices (${lights.size} total)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceGray
                        )
                    } else {
                        targetDevices.forEach { device ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = OnSurfaceGray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    device.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceWhite
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Status Toggle
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (routine.isEnabled) PrimaryMint.copy(alpha = 0.1f) else SurfaceVariantDark
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Routine Status",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurfaceWhite
                        )
                        Text(
                            if (routine.isEnabled) "Active - Will run at scheduled time" else "Disabled",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceGray
                        )
                    }
                    Switch(
                        checked = routine.isEnabled,
                        onCheckedChange = { routineViewModel.toggleRoutineEnabled(routine) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimaryDark,
                            checkedTrackColor = PrimaryMint,
                            uncheckedThumbColor = OnSurfaceGray,
                            uncheckedTrackColor = SurfaceContainerDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Run Now Button
            Button(
                onClick = {
                    routineViewModel.executeRoutine(routine, lights, homeViewModel)
                    isExecuting = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = OnPrimaryDark
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Run Now",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Routine", color = OnSurfaceWhite) },
            text = { Text("Are you sure you want to delete \"${routine.title}\"?", color = OnSurfaceGray) },
            confirmButton = {
                TextButton(
                    onClick = {
                        routineViewModel.deleteRoutine(routine.id) {
                            onNavigateBack()
                        }
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = PrimaryMint)
                }
            },
            containerColor = SurfaceContainerDark
        )
    }
}
