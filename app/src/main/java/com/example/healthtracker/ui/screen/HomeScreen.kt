package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.model.RoutineData
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.viewmodel.RoutineViewModel
import com.example.healthtracker.ui.theme.*

// Pastel colors for room tabs
private val roomPastelColors = listOf(
    PastelPink, PastelPeach, PastelMint, PastelLavender,
    PastelBlue, PastelYellow, PastelPink, PastelPeach
)

/* =========================================================
   HOME SCREEN WITH TABS
   ========================================================= */

enum class HomeTab {
    DEVICES, ROUTINES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    routineViewModel: RoutineViewModel,
    onNavigateToRoomSelection: () -> Unit,
    onNavigateToLedControl: (String) -> Unit,
    onNavigateToCreateRoutine: (String) -> Unit, // roomId
    onNavigateToEditRoutine: (RoutineData) -> Unit,
    onNavigateToRoutineDetail: (RoutineData) -> Unit
) {
    val rooms = viewModel.rooms
    val lights = viewModel.lights
    val routines = routineViewModel.routines

    var selectedRoomId by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(HomeTab.DEVICES) }
    var editingLight by remember { mutableStateOf<LightDevice?>(null) }
    var showDeleteRoutineDialog by remember { mutableStateOf<RoutineData?>(null) }
    var showRunSuccessSnackbar by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(rooms) {
        if (selectedRoomId.isEmpty() && rooms.isNotEmpty()) {
            selectedRoomId = rooms.first().id
        }
    }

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

    editingLight?.let { light ->
        EditDeviceNameDialog(
            currentName = light.name,
            onDismiss = { editingLight = null },
            onConfirm = { newName ->
                viewModel.updateLight(light.copy(name = newName))
                editingLight = null
            }
        )
    }

    // Delete Routine Confirmation Dialog
    showDeleteRoutineDialog?.let { routine ->
        AlertDialog(
            onDismissRequest = { showDeleteRoutineDialog = null },
            title = { Text("Delete Routine", color = TextPrimary) },
            text = { Text("Are you sure you want to delete \"${routine.title}\"?", color = TextSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        routineViewModel.deleteRoutine(routine.id)
                        showDeleteRoutineDialog = null
                    }
                ) {
                    Text("Delete", color = ErrorSoft)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteRoutineDialog = null }) {
                    Text("Cancel", color = PrimaryMint)
                }
            },
            containerColor = SurfaceElevated
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SurfaceElevated,
                    contentColor = TextPrimary,
                    actionColor = PrimaryMint
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
        ) {

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Welcome\nBack To Your\nHome",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(32.dp))

            /* ===== ROOM TABS ===== */
            Row(verticalAlignment = Alignment.CenterVertically) {

                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(rooms.size) { index ->
                        val room = rooms[index]
                        val pastelColor = roomPastelColors[index % roomPastelColors.size]
                        RoomTab(
                            name = room.name,
                            isSelected = room.id == selectedRoomId,
                            selectedColor = pastelColor,
                            onClick = { selectedRoomId = room.id }
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(SurfaceElevated)
                        .clickable { onNavigateToRoomSelection() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, null, tint = PrimaryMint)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ===== CONTENT TABS (Devices / Routines) ===== */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ContentTab(
                    title = "Devices",
                    isSelected = selectedTab == HomeTab.DEVICES,
                    onClick = { selectedTab = HomeTab.DEVICES },
                    modifier = Modifier.weight(1f)
                )
                ContentTab(
                    title = "Routines",
                    isSelected = selectedTab == HomeTab.ROUTINES,
                    onClick = { selectedTab = HomeTab.ROUTINES },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ===== CONTENT BASED ON TAB ===== */
            when (selectedTab) {
                HomeTab.DEVICES -> {
                    val roomLights = lights.filter { it.roomId == selectedRoomId }
                    DevicesContent(
                        roomLights = roomLights,
                        selectedRoomId = selectedRoomId,
                        onAddLight = { viewModel.addLight("New Light", selectedRoomId) },
                        onLightClick = onNavigateToLedControl,
                        onLightToggle = { light, isOn -> viewModel.updateLight(light.copy(isOn = isOn)) },
                        onLightDelete = { viewModel.deleteLight(it.id) },
                        onLightEdit = { editingLight = it }
                    )
                }
                HomeTab.ROUTINES -> {
                    val roomRoutines = routines.filter { it.roomId == selectedRoomId || it.roomId.isEmpty() }
                    RoutinesContent(
                        routines = roomRoutines,
                        lights = lights.filter { it.roomId == selectedRoomId },
                        onCreateRoutine = { onNavigateToCreateRoutine(selectedRoomId) },
                        onRoutineClick = onNavigateToRoutineDetail,
                        onRoutineToggle = { routineViewModel.toggleRoutineEnabled(it) },
                        onRoutineDelete = { showDeleteRoutineDialog = it },
                        onRoutineRunNow = { routine ->
                            routineViewModel.executeRoutine(routine, lights, viewModel)
                            showRunSuccessSnackbar = routine.title
                        }
                    )
                }
            }
        }
    }
}

/* =========================================================
   CONTENT TAB
   ========================================================= */

@Composable
fun ContentTab(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) PrimaryMint else SurfaceElevated
            )
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            color = if (isSelected) OnPrimaryLight else TextSecondary,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        )
    }
}

/* =========================================================
   DEVICES CONTENT
   ========================================================= */

@Composable
fun DevicesContent(
    roomLights: List<LightDevice>,
    selectedRoomId: String,
    onAddLight: () -> Unit,
    onLightClick: (String) -> Unit,
    onLightToggle: (LightDevice, Boolean) -> Unit,
    onLightDelete: (LightDevice) -> Unit,
    onLightEdit: (LightDevice) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        /* ===== HEADER ===== */
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${roomLights.size} Active Devices",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            TextButton(onClick = onAddLight) {
                Text("Add +", color = PrimaryMint, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ===== CONTENT - 2 COLUMN GRID ===== */
        if (roomLights.isEmpty()) {
            EmptyLightsState(onAddLight = onAddLight)
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(roomLights, key = { it.id }) { light ->
                    LightCardGrid(
                        light = light,
                        onClick = { onLightClick(light.id) },
                        onToggle = { isOn -> onLightToggle(light, isOn) },
                        onEdit = { onLightEdit(light) },
                        onDelete = { onLightDelete(light) }
                    )
                }
            }
        }
    }
}

/* =========================================================
   ROUTINES CONTENT
   ========================================================= */

@Composable
fun RoutinesContent(
    routines: List<RoutineData>,
    lights: List<LightDevice>,
    onCreateRoutine: () -> Unit,
    onRoutineClick: (RoutineData) -> Unit,
    onRoutineToggle: (RoutineData) -> Unit,
    onRoutineDelete: (RoutineData) -> Unit,
    onRoutineRunNow: (RoutineData) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        /* ===== HEADER ===== */
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${routines.size} Routines",
                style = MaterialTheme.typography.headlineSmall,
                color = OnSurfaceWhite
            )

            TextButton(onClick = onCreateRoutine) {
                Text("Add +", color = PrimaryMint, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        /* ===== CONTENT ===== */
        if (routines.isEmpty()) {
            EmptyRoutinesState(onCreateRoutine = onCreateRoutine)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(routines, key = { it.id }) { routine ->
                    RoutineCardCompact(
                        routine = routine,
                        onClick = { onRoutineClick(routine) },
                        onToggle = { onRoutineToggle(routine) },
                        onDelete = { onRoutineDelete(routine) },
                        onRunNow = { onRoutineRunNow(routine) }
                    )
                }
            }
        }
    }
}

/* =========================================================
   EMPTY ROUTINES STATE
   ========================================================= */

@Composable
fun EmptyRoutinesState(
    onCreateRoutine: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(SurfaceVariantDark.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Schedule,
                contentDescription = null,
                tint = OnSurfaceGray.copy(alpha = 0.5f),
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "No routines for this room yet.\nCreate one to automate your lights!",
            style = MaterialTheme.typography.bodyLarge,
            color = OnSurfaceGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onCreateRoutine,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryMint,
                contentColor = OnPrimaryDark
            ),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Create Routine", style = MaterialTheme.typography.titleMedium)
        }
    }
}

/* =========================================================
   ROUTINE CARD COMPACT
   ========================================================= */

@Composable
fun RoutineCardCompact(
    routine: RoutineData,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onRunNow: () -> Unit
) {
    val timeString = String.format("%02d:%02d", routine.hour, routine.minute)
    val daysString = routine.repeatDays.mapNotNull { dayIndex ->
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").getOrNull(dayIndex)
    }.joinToString(", ")

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (routine.isEnabled)
                SurfaceVariantDark
            else
                SurfaceDark.copy(alpha = 0.5f)
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (routine.isEnabled)
                            PrimaryMint.copy(alpha = 0.2f)
                        else
                            OnSurfaceGray.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (routine.iconId) {
                        "Bedtime" -> Icons.Default.Bedtime
                        "Wake Up" -> Icons.Default.WbSunny
                        "Focus" -> Icons.Default.Psychology
                        "Party" -> Icons.Default.Celebration
                        "Movie Time" -> Icons.Default.Movie
                        "Relax" -> Icons.Default.Spa
                        else -> Icons.Default.Schedule
                    },
                    contentDescription = null,
                    tint = if (routine.isEnabled) PrimaryMint else OnSurfaceGray,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurfaceWhite
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.AccessTime,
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
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = daysString,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceGray.copy(alpha = 0.7f)
                    )
                }
            }

            // Run Now Button
            IconButton(
                onClick = onRunNow,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Run Now",
                    tint = PrimaryMint,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Toggle
            Switch(
                checked = routine.isEnabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimaryDark,
                    checkedTrackColor = PrimaryMint,
                    uncheckedThumbColor = OnSurfaceGray,
                    uncheckedTrackColor = SurfaceContainerDark,
                    uncheckedBorderColor = OnSurfaceGray
                )
            )
        }
    }
}

/* =========================================================
   ROOM TAB
   ========================================================= */

@Composable
fun RoomTab(
    name: String,
    isSelected: Boolean,
    selectedColor: Color = PrimaryMint,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (isSelected) selectedColor else SurfaceElevated
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(
            text = name,
            color = if (isSelected) OnPrimaryLight else TextSecondary,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
            )
        )
    }
}

/* =========================================================
   EMPTY STATE
   ========================================================= */

@Composable
fun EmptyLightsState(
    onAddLight: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(SurfaceElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = TextTertiary,
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "You don't have any smart-lights\nconnected yet.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAddLight,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryMint,
                contentColor = OnPrimaryLight
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Add new lights", style = MaterialTheme.typography.titleMedium)
        }
    }
}

/* =========================================================
   LIGHT CARD - GRID VERSION (2 columns)
   ========================================================= */

@Composable
fun LightCardGrid(
    light: LightDevice,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    // Dark theme colors based on ON/OFF state
    val cardBackgroundColor = if (light.isOn) {
        Color(0xFFF5F0E8) // Warm cream/beige when ON (like original design)
    } else {
        SurfaceElevated // Dark when OFF
    }

    val contentColor = if (light.isOn) {
        Color(0xFF2A3540) // Dark text when card is light
    } else {
        TextSecondary // Light text when card is dark
    }

    val iconColor = if (light.isOn) {
        Color(0xFF4A5560) // Dark icon when ON
    } else {
        TextTertiary // Muted icon when OFF
    }

    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = cardBackgroundColor
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (light.isOn) 4.dp else 2.dp
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            // Edit & Delete buttons at top-right
            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit",
                        tint = contentColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = ErrorSoft.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Icon and name at top-left
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(28.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Device name
                Text(
                    text = light.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = contentColor
                )
            }

            // Switch at bottom-right
            Switch(
                checked = light.isOn,
                onCheckedChange = onToggle,
                modifier = Modifier.align(Alignment.BottomEnd),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = SwitchThumb,
                    checkedTrackColor = if (light.isOn) Color(0xFFB0B0B0) else SwitchTrackOn,
                    uncheckedThumbColor = SwitchThumb,
                    uncheckedTrackColor = SwitchTrackOff,
                    uncheckedBorderColor = Color.Transparent,
                    checkedBorderColor = Color.Transparent
                )
            )
        }
    }
}

/* =========================================================
   LIGHT CARD - LIST VERSION (legacy)
   ========================================================= */

@Composable
fun LightCard(
    light: LightDevice,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (light.isOn) 
                SurfaceVariantDark 
            else 
                SurfaceDark.copy(alpha = 0.5f)
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(
                        if (light.isOn)
                            PrimaryMint.copy(alpha = 0.2f)
                        else
                            OnSurfaceGray.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = if (light.isOn) PrimaryMint else OnSurfaceGray,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = light.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurfaceWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit name",
                            tint = OnSurfaceGray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(if (light.isOn) SuccessGreen else OnSurfaceGray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (light.isOn) "ON" else "OFF",
                        color = if (light.isOn) SuccessGreen else OnSurfaceGray,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = ErrorRed.copy(alpha = 0.7f)
                )
            }

            Switch(
                checked = light.isOn,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = OnPrimaryDark,
                    checkedTrackColor = PrimaryMint,
                    uncheckedThumbColor = OnSurfaceGray,
                    uncheckedTrackColor = SurfaceContainerDark,
                    uncheckedBorderColor = OnSurfaceGray
                )
            )
        }
    }
}
