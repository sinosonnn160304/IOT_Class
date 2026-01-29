package com.example.healthtracker.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.healthtracker.ui.component.SmartLightBottomBar
import com.example.healthtracker.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

// Extension functions to convert between LedColor and Color
fun com.example.healthtracker.model.LedColor.toColor(): Color {
    return Color(r / 255f, g / 255f, b / 255f)
}

fun Color.toLedColor(): com.example.healthtracker.model.LedColor {
    return com.example.healthtracker.model.LedColor(
        (red * 255).toInt(),
        (green * 255).toInt(),
        (blue * 255).toInt()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedControlScreen(
    lightId: String,
    viewModel: com.example.healthtracker.viewmodel.HomeViewModel,
    onLogout: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToLoop: () -> Unit,
    onNavigateToSetTime: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val light = viewModel.lights.find { it.id == lightId } ?: return

    var isPowerOn by remember { mutableStateOf(light.isOn) }
    var brightness by remember { mutableFloatStateOf(light.brightness) }
    var selectedColor by remember { mutableStateOf(light.color.toColor()) }
    var isMusicSyncMode by remember { mutableStateOf(light.musicMode) }
    
    // COM connection states
    var showComDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var isComConnected by remember { mutableStateOf(false) }
    var selectedComPort by remember { mutableStateOf(light.comPort) }
    var deviceName by remember { mutableStateOf(light.name) }
    var comStatus by remember { mutableStateOf("Disconnected") }

    // XÓA BỎ LaunchedEffect tự động lưu ở đây. 
    // Chúng ta sẽ chỉ thực hiện cập nhật khi người dùng thao tác trực tiếp trên UI.

    // When light changes from database, update local state
    LaunchedEffect(light) {
        selectedComPort = light.comPort
        isPowerOn = light.isOn
        brightness = light.brightness
        selectedColor = light.color.toColor()
        deviceName = light.name
        isMusicSyncMode = light.musicMode
    }

    // Edit Device Dialog
    if (showEditDialog) {
        EditDeviceDialog(
            currentName = deviceName,
            currentComPort = selectedComPort,
            onDismiss = { showEditDialog = false },
            onSave = { newName: String, newComPort: String ->
                deviceName = newName
                selectedComPort = newComPort
                showEditDialog = false
            },
            isDarkMode = true
        )
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Animation for music visualizer
    val infiniteTransition = rememberInfiniteTransition(label = "music_viz")
    val bar1Height by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar1"
    )
    val bar2Height by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar2"
    )
    val bar3Height by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar3"
    )
    val bar4Height by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar4"
    )
    val bar5Height by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar5"
    )

    // COM Connection Dialog
    if (showComDialog) {
        ComConnectionDialog(
            selectedPort = selectedComPort,
            isConnected = isComConnected,
            onPortSelected = {
                selectedComPort = it
            },
            onConnect = {
                isComConnected = true
                comStatus = "Connected to $selectedComPort"
                showComDialog = false
                viewModel.updateLight(
                    light.copy(
                        isOn = isPowerOn,
                        brightness = brightness,
                        color = selectedColor.toLedColor(),
                        comPort = selectedComPort
                    )
                )
            },
            onDisconnect = {
                isComConnected = false
                comStatus = "Disconnected"
                showComDialog = false
            },
            onDismiss = { showComDialog = false },
            isDarkMode = true
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceContainerDark,
                drawerContentColor = OnSurfaceWhite
            ) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "Menu",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
                NavigationDrawerItem(
                    label = { Text("Profile User") },
                    selected = false,
                    onClick = { /* Handle Profile */ },
                    icon = { Icon(Icons.Default.Person, null, tint = AccentCyan) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
                NavigationDrawerItem(
                    label = { Text("Settings") },
                    selected = false,
                    onClick = { /* Handle Settings */ },
                    icon = { Icon(Icons.Default.Settings, null, tint = AccentCyan) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
                Spacer(modifier = Modifier.weight(1f))
                NavigationDrawerItem(
                    label = { Text("Logout", color = ErrorRed) },
                    selected = false,
                    onClick = onLogout,
                    icon = { Icon(Icons.Default.PowerSettingsNew, null, tint = ErrorRed) },
                    colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    ) {
        Scaffold(
            containerColor = Color.Transparent, // Transparent to show global AppBackground
            bottomBar = {
                SmartLightBottomBar(
                    currentRoute = "home",
                    onNavigateToHome = { /* Already here */ },
                    onNavigateToSchedule = onNavigateToSchedule,
                    onNavigateToLoop = onNavigateToLoop,
                    onNavigateToSetTime = onNavigateToSetTime
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        scope.launch { drawerState.open() }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu",
                            tint = OnSurfaceWhite
                        )
                    }
                    Text(
                        text = "LED Control",
                        style = MaterialTheme.typography.titleLarge,
                        color = OnSurfaceWhite
                    )
                    Row {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit",
                                tint = OnSurfaceWhite
                            )
                        }
                        IconButton(onClick = { 
                            val nextPower = !isPowerOn
                            isPowerOn = nextPower
                            viewModel.updateLight(light.copy(isOn = nextPower))
                        }) {
                            Icon(
                                imageVector = Icons.Default.PowerSettingsNew,
                                contentDescription = "Power",
                                tint = if (isPowerOn) PrimaryMint else OnSurfaceGray
                            )
                        }
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = OnSurfaceGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // COM Connection Status Card
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = SurfaceVariantDark
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showComDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(if (isComConnected) SuccessGreen else OnSurfaceGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Usb,
                                contentDescription = "COM",
                                tint = OnPrimaryDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Connect COM",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurfaceWhite
                            )
                            Text(
                                comStatus,
                                color = if (isComConnected) SuccessGreen else OnSurfaceGray,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Open",
                            tint = OnSurfaceGray,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    "LAMP INTENSITY",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceGray,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Circular Brightness Slider
                CircularBrightnessSlider(
                    value = brightness,
                    onValueChange = { 
                        brightness = it 
                        viewModel.updateLight(light.copy(brightness = it))
                    },
                    color = selectedColor,
                    modifier = Modifier.size(280.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Color Picker
                Text(
                    "COLOR TEMPERATURE",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceGray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val colors = listOf(
                        Color.Red,
                        Color.Green,
                        Color.Blue,
                        Color.Cyan,
                        Color.Magenta,
                        Color.Yellow
                    )
                    colors.forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { 
                                    selectedColor = color 
                                    viewModel.updateLight(light.copy(color = color.toLedColor()))
                                }
                                .then(
                                    if (selectedColor == color) Modifier.border(
                                        2.dp,
                                        OnSurfaceWhite,
                                        CircleShape
                                    ) else Modifier
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Music Sync Mode
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = SurfaceVariantDark
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .clickable { 
                            val nextMode = !isMusicSyncMode
                            isMusicSyncMode = nextMode
                            viewModel.updateLight(light.copy(musicMode = nextMode))
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(if (isMusicSyncMode) selectedColor else OnSurfaceGray),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = "Music",
                                tint = OnPrimaryDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Music Sync",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurfaceWhite
                            )
                            Text(
                                "Sync lights with rhythm",
                                color = OnSurfaceGray,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Switch(
                            checked = isMusicSyncMode,
                            onCheckedChange = { 
                                isMusicSyncMode = it 
                                viewModel.updateLight(light.copy(musicMode = it))
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = OnPrimaryDark,
                                checkedTrackColor = PrimaryMint,
                                uncheckedThumbColor = OnSurfaceGray,
                                uncheckedTrackColor = SurfaceContainerDark
                            ),
                            modifier = Modifier.scale(0.8f)
                        )
                    }
                }

                // Visualizer
                if (isMusicSyncMode) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .height(60.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val vizColors = listOf(
                            Color.Red, AccentOrange, AccentYellow, Color.Green, 
                            AccentCyan, AccentBlue, AccentPurple, Color.Magenta,
                            Color.Red, AccentOrange, AccentYellow // Repeat some for more bars
                        )
                        val barHeights = listOf(
                            bar1Height, bar2Height, bar3Height, bar4Height, bar5Height,
                            bar3Height, bar4Height, bar2Height, bar5Height, bar1Height
                        )

                        barHeights.forEachIndexed { index, height ->
                            Box(
                                Modifier
                                    .width(8.dp)
                                    .fillMaxHeight(height)
                                    .background(vizColors[index % vizColors.size], CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                            )
                            if (index < barHeights.size - 1) {
                                Spacer(Modifier.width(6.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ComConnectionDialog(
    selectedPort: String,
    isConnected: Boolean,
    onPortSelected: (String) -> Unit,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onDismiss: () -> Unit,
    isDarkMode: Boolean
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceContainerDark
            ),
            shape = MaterialTheme.shapes.medium,
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "COM Connection",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceWhite
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OnSurfaceGray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Connection Status Indicator
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            if (isConnected) SuccessGreen.copy(alpha = 0.2f)
                            else OnSurfaceGray.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Usb,
                        contentDescription = null,
                        tint = if (isConnected) SuccessGreen else OnSurfaceGray,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    if (isConnected) "Connected" else "Disconnected",
                    color = if (isConnected) SuccessGreen else OnSurfaceGray,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(24.dp))

                // COM Port Selection
                Text(
                    "Select COM Port",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceWhite,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // COM Port Options
                val comPorts = listOf("COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8")
                Column(modifier = Modifier.fillMaxWidth()) {
                    comPorts.chunked(4).forEach { rowPorts ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPorts.forEach { port ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(MaterialTheme.shapes.small)
                                        .background(
                                            if (selectedPort == port) PrimaryMint
                                            else SurfaceVariantDark
                                        )
                                        .clickable {
                                            onPortSelected(port)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        port,
                                        color = if (selectedPort == port) OnPrimaryDark else OnSurfaceGray,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selectedPort == port) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isConnected) {
                        Button(
                            onClick = onDisconnect,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ErrorRed
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Disconnect", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Button(
                            onClick = onConnect,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryMint,
                                contentColor = OnPrimaryDark
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Icon(
                                Icons.Default.Usb,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Connect", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CircularBrightnessSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    color: Color,
    modifier: Modifier = Modifier
) {
    var center by remember { mutableStateOf(Offset.Zero) }
    val strokeWidth = 12.dp

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val touchPosition = change.position
                        val angle = atan2(
                            touchPosition.y - center.y,
                            touchPosition.x - center.x
                        )
                        var normalizedAngle = (angle * 180 / PI).toFloat() + 90
                        if (normalizedAngle < 0) normalizedAngle += 360

                        // Map 0-360 to 0-1
                        onValueChange(normalizedAngle / 360f)
                        change.consume()
                    }
                }
        ) {
            center = Offset(size.width / 2, size.height / 2)
            val radius = (size.minDimension - strokeWidth.toPx()) / 2

            // Background track
            drawArc(
                color = SurfaceVariantDark,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )

            // Progress track
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = value * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )

            // Thumb
            val thumbAngle = (value * 360f - 90f) * PI / 180
            val thumbX = center.x + radius * cos(thumbAngle).toFloat()
            val thumbY = center.y + radius * sin(thumbAngle).toFloat()

            drawCircle(
                color = OnSurfaceWhite,
                radius = 10.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = color,
                radius = 6.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
        }
        
        // Center Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.displayMedium,
                color = OnSurfaceWhite
            )
            Text(
                text = "Brightness",
                style = MaterialTheme.typography.labelMedium,
                color = OnSurfaceGray
            )
        }
    }
}

@Composable
fun EditDeviceDialog(
    currentName: String,
    currentComPort: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
    isDarkMode: Boolean
) {
    var name by remember { mutableStateOf(currentName) }
    var comPort by remember { mutableStateOf(currentComPort) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerDark),
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Edit Device",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Device Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OnSurfaceWhite,
                        unfocusedTextColor = OnSurfaceWhite,
                        focusedBorderColor = PrimaryMint,
                        unfocusedBorderColor = OnSurfaceGray,
                        focusedLabelColor = PrimaryMint,
                        unfocusedLabelColor = OnSurfaceGray,
                        cursorColor = PrimaryMint
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = comPort,
                    onValueChange = { comPort = it },
                    label = { Text("COM Port") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = OnSurfaceWhite,
                        unfocusedTextColor = OnSurfaceWhite,
                        focusedBorderColor = PrimaryMint,
                        unfocusedBorderColor = OnSurfaceGray,
                        focusedLabelColor = PrimaryMint,
                        unfocusedLabelColor = OnSurfaceGray,
                        cursorColor = PrimaryMint
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = OnSurfaceWhite
                        ),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { if (name.isNotBlank()) onSave(name, comPort) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryMint,
                            contentColor = OnPrimaryDark
                        ),
                        shape = MaterialTheme.shapes.small,
                        enabled = name.isNotBlank()
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}