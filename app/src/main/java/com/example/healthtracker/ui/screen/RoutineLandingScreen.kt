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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.healthtracker.model.RoutineData
import com.example.healthtracker.ui.component.SmartLightBottomBar
import com.example.healthtracker.ui.theme.*
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.viewmodel.RoutineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineLandingScreen(
    viewModel: RoutineViewModel,
    homeViewModel: HomeViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToEdit: (RoutineData) -> Unit,
    onNavigateToDetail: (RoutineData) -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToLoop: () -> Unit,
    onNavigateToSchedule: () -> Unit
) {
    val routines = viewModel.routines
    val isLoading = viewModel.isLoading
    val lights = homeViewModel.lights
    var showDeleteDialog by remember { mutableStateOf<RoutineData?>(null) }
    var showRunSuccessSnackbar by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Show snackbar when routine is executed
    LaunchedEffect(showRunSuccessSnackbar) {
        showRunSuccessSnackbar?.let { routineTitle ->
            snackbarHostState.showSnackbar(
                message = "\"$routineTitle\" executed successfully!",
                duration = SnackbarDuration.Short
            )
            showRunSuccessSnackbar = null
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SurfaceVariantDark,
                    contentColor = OnSurfaceWhite,
                    actionColor = PrimaryMint
                )
            }
        },
        bottomBar = {
            SmartLightBottomBar(
                currentRoute = "schedule",
                onNavigateToHome = onNavigateToHome,
                onNavigateToSchedule = { /* Already here */ },
                onNavigateToLoop = onNavigateToLoop,
                onNavigateToSetTime = { /* Not needed here */ }
            )
        },
        floatingActionButton = {
            if (routines.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onNavigateToCreate,
                    containerColor = PrimaryMint,
                    contentColor = OnPrimaryDark
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Routine")
                }
            }
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryMint)
            }
        } else if (routines.isEmpty()) {
            // Empty State
            EmptyRoutineState(
                modifier = Modifier.padding(paddingValues),
                onCreateClick = onNavigateToCreate
            )
        } else {
            // Routines List
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "My Routines",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${routines.size} routines",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceGray
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(routines, key = { it.id }) { routine ->
                        RoutineCard(
                            routine = routine,
                            onToggle = { viewModel.toggleRoutineEnabled(routine) },
                            onClick = { onNavigateToDetail(routine) },
                            onDelete = { showDeleteDialog = routine },
                            onRunNow = {
                                viewModel.executeRoutine(routine, lights, homeViewModel)
                                showRunSuccessSnackbar = routine.title
                            }
                        )
                    }

                    // Spacer for FAB
                    item {
                        Spacer(modifier = Modifier.height(72.dp))
                    }
                }
            }
        }
    }

    // Delete Confirmation Dialog
    showDeleteDialog?.let { routine ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Routine", color = OnSurfaceWhite) },
            text = { Text("Are you sure you want to delete \"${routine.title}\"?", color = OnSurfaceGray) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRoutine(routine.id)
                        showDeleteDialog = null
                    }
                ) {
                    Text("Delete", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Cancel", color = PrimaryMint)
                }
            },
            containerColor = SurfaceContainerDark
        )
    }
}

@Composable
private fun EmptyRoutineState(
    modifier: Modifier = Modifier,
    onCreateClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PrimaryMint.copy(alpha = 0.2f),
                            AccentCyan.copy(alpha = 0.1f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Timer,
                contentDescription = null,
                tint = PrimaryMint,
                modifier = Modifier.size(80.dp)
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
            onClick = onCreateClick,
            modifier = Modifier
                .height(56.dp)
                .width(200.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryMint,
                contentColor = OnPrimaryDark
            ),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Create routine",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoutineCard(
    routine: RoutineData,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onRunNow: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val icon = getRoutineIcon(routine.iconId)
    val timeString = formatTime(routine.hour, routine.minute)
    val daysString = formatDays(routine.repeatDays)

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (routine.isEnabled) SurfaceVariantDark else SurfaceVariantDark.copy(alpha = 0.5f)
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (routine.isEnabled) Color(routine.color.r, routine.color.g, routine.color.b).copy(alpha = 0.3f)
                        else SurfaceContainerDark
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (routine.isEnabled) OnSurfaceWhite else OnSurfaceGray,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (routine.isEnabled) OnSurfaceWhite else OnSurfaceGray,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = OnSurfaceGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceGray
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = daysString,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceGray
                    )
                }
                if (routine.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = routine.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceGray.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
            }

            // More Options Menu
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "More options",
                        tint = OnSurfaceGray
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Run Now", color = PrimaryMint) },
                        onClick = {
                            showMenu = false
                            onRunNow()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = PrimaryMint)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            showMenu = false
                            onClick()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = ErrorRed) },
                        onClick = {
                            showMenu = false
                            onDelete()
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = ErrorRed)
                        }
                    )
                }
            }

            // Toggle
            Switch(
                checked = routine.isEnabled,
                onCheckedChange = { onToggle() },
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

fun getRoutineIcon(iconId: String): ImageVector {
    return when (iconId) {
        "Bedtime wind-down" -> Icons.Default.Bedtime
        "Party mode" -> Icons.Default.Celebration
        "Cleaning mode" -> Icons.Default.CleaningServices
        "Meal preparation" -> Icons.Default.Restaurant
        "Outdoor lighting" -> Icons.Default.Lightbulb
        "Movie night" -> Icons.Default.Movie
        "Dinner ambiance" -> Icons.Default.Dining
        "Relaxation mode" -> Icons.Default.Spa
        "Focus time" -> Icons.Default.Timer
        "Morning wake-up" -> Icons.Default.WbSunny
        "Night mode" -> Icons.Default.NightsStay
        else -> Icons.Default.Timer
    }
}

fun formatTime(hour: Int, minute: Int): String {
    val period = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(java.util.Locale.US, "%d:%02d %s", displayHour, minute, period)
}

fun formatDays(days: List<Int>): String {
    if (days.size == 7) return "Every day"
    if (days.isEmpty()) return "Never"

    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    // Check for weekdays (Mon-Fri: 1,2,3,4,5)
    if (days.sorted() == listOf(1, 2, 3, 4, 5)) return "Weekdays"

    // Check for weekends (Sat-Sun: 0,6)
    if (days.sorted() == listOf(0, 6)) return "Weekends"

    return days.sorted().joinToString(", ") { dayNames[it] }
}
