package com.example.healthtracker.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.scale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import kotlinx.coroutines.launch
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.healthtracker.ui.component.SmartLightBottomBar

// Extension functions để chuyển đổi giữa LedColor và Color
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
    var isMusicSyncMode by remember { mutableStateOf(false) }
    var isDarkMode by remember { mutableStateOf(true) }

    // COM connection states - LẤY TỪ DATABASE
    var showComDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var isComConnected by remember { mutableStateOf(false) }
    var selectedComPort by remember { mutableStateOf(light.comPort) } // Lấy từ light
    var deviceName by remember { mutableStateOf(light.name) }
    var comStatus by remember { mutableStateOf("Disconnected") }

    // Update light state in ViewModel when changed - BAO GỒM COM PORT
    LaunchedEffect(isPowerOn, brightness, selectedColor, selectedComPort, deviceName) {
        viewModel.updateLight(
            light.copy(
                isOn = isPowerOn,
                brightness = brightness,
                color = selectedColor.toLedColor(),
                comPort = selectedComPort,
                name = deviceName
            )
        )
    }

    // Khi light thay đổi từ database, cập nhật local state
    LaunchedEffect(light) {
        selectedComPort = light.comPort
        isPowerOn = light.isOn
        brightness = light.brightness
        selectedColor = light.color.toColor()
        deviceName = light.name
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
            isDarkMode = isDarkMode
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

    // COM Connection Dialog
    if (showComDialog) {
        ComConnectionDialog(
            selectedPort = selectedComPort,
            isConnected = isComConnected,
            onPortSelected = {
                selectedComPort = it // Cập nhật selectedComPort
                // KHÔNG gọi updateLight ở đây vì sẽ được gọi trong LaunchedEffect
            },
            onConnect = {
                isComConnected = true
                comStatus = "Connected to $selectedComPort"
                showComDialog = false
                // Khi connect, cập nhật database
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
            isDarkMode = isDarkMode
        )
    }

    // ... phần còn lại của code không đổi ...

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            Surface(
                color = Color(0xFF1E1E2E),
                modifier = Modifier
                    .width(300.dp)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Menu",
                        modifier = Modifier.padding(16.dp),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    NavigationDrawerItem(
                        label = { Text("Profile User", color = Color.White) },
                        selected = false,
                        onClick = { /* Handle Profile */ },
                        icon = {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                tint = Color.Cyan
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )
                    NavigationDrawerItem(
                        label = { Text("Settings", color = Color.White) },
                        selected = false,
                        onClick = { /* Handle Settings */ },
                        icon = {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = null,
                                tint = Color.Cyan
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )
                    NavigationDrawerItem(
                        label = { Text(if (isDarkMode) "Light Mode" else "Dark Mode", color = Color.White) },
                        selected = false,
                        onClick = { isDarkMode = !isDarkMode },
                        icon = {
                            Icon(
                                if (isDarkMode) Icons.Default.Brightness7 else Icons.Default.Brightness4,
                                contentDescription = null,
                                tint = Color.Cyan
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    NavigationDrawerItem(
                        label = { Text("Logout", color = Color.Red) },
                        selected = false,
                        onClick = onLogout,
                        icon = {
                            Icon(
                                Icons.Default.PowerSettingsNew,
                                contentDescription = null,
                                tint = Color.Red
                            )
                        },
                        colors = NavigationDrawerItemDefaults.colors(unselectedContainerColor = Color.Transparent)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    ) {
        Scaffold(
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isDarkMode) listOf(
                                Color(0xFF121212),
                                Color(0xFF1E1E2E)
                            ) else listOf(Color(0xFFF5F5F5), Color(0xFFE0E0E0))
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                                tint = if (isDarkMode) Color.White else Color.Black
                            )
                        }
                        Text(
                            text = "LED Control",
                            color = if (isDarkMode) Color.White else Color.Black,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(onClick = { showEditDialog = true }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = if (isDarkMode) Color.White else Color.Black
                                )
                            }
                            IconButton(onClick = { isPowerOn = !isPowerOn }) {
                                Icon(
                                    imageVector = Icons.Default.PowerSettingsNew,
                                    contentDescription = "Power",
                                    tint = if (isPowerOn) selectedColor else Color.Gray
                                )
                            }
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = if (isDarkMode) Color.Gray else Color.DarkGray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // COM Connection Status Card
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkMode) Color(0xFF252535) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDarkMode) 0.dp else 4.dp),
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
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isComConnected) Color(0xFF4CAF50) else Color.DarkGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Usb,
                                    contentDescription = "COM",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Connect COM",
                                    color = if (isDarkMode) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    comStatus,
                                    color = if (isComConnected) Color(0xFF4CAF50) else Color.Gray,
                                    fontSize = 11.sp
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open",
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "LAMP INTENSITY",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Circular Brightness Slider
                    CircularBrightnessSlider(
                        value = brightness,
                        onValueChange = { brightness = it },
                        color = selectedColor,
                        isDarkMode = isDarkMode,
                        modifier = Modifier.size(280.dp)
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    // Color Picker
                    Text(
                        "COLOR TEMPERATURE",
                        color = Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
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
                                    .clickable { selectedColor = color }
                                    .then(
                                        if (selectedColor == color) Modifier.border(
                                            2.dp,
                                            if (isDarkMode) Color.White else Color.Black,
                                            CircleShape
                                        ) else Modifier
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Music Sync Mode
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkMode) Color(0xFF252535) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isDarkMode) 0.dp else 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isMusicSyncMode = !isMusicSyncMode }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isMusicSyncMode) selectedColor else Color.DarkGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = "Music",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Music Sync",
                                    color = if (isDarkMode) Color.White else Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text("Sync lights with rhythm", color = Color.Gray, fontSize = 11.sp)
                            }
                            Switch(
                                checked = isMusicSyncMode,
                                onCheckedChange = { isMusicSyncMode = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = selectedColor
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
                                .height(40.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Box(
                                Modifier
                                    .width(6.dp)
                                    .fillMaxHeight(bar1Height)
                                    .background(selectedColor, RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                Modifier
                                    .width(6.dp)
                                    .fillMaxHeight(bar2Height)
                                    .background(selectedColor.copy(alpha = 0.8f), RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                Modifier
                                    .width(6.dp)
                                    .fillMaxHeight(bar3Height)
                                    .background(selectedColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                Modifier
                                    .width(6.dp)
                                    .fillMaxHeight(bar2Height)
                                    .background(selectedColor.copy(alpha = 0.8f), RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(4.dp))
                            Box(
                                Modifier
                                    .width(6.dp)
                                    .fillMaxHeight(bar1Height)
                                    .background(selectedColor, RoundedCornerShape(3.dp))
                            )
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
                containerColor = if (isDarkMode) Color(0xFF1E1E2E) else Color.White
            ),
            shape = RoundedCornerShape(20.dp),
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
                        color = if (isDarkMode) Color.White else Color.Black,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray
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
                            if (isConnected) Color(0xFF4CAF50).copy(alpha = 0.2f)
                            else Color.Gray.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Usb,
                        contentDescription = null,
                        tint = if (isConnected) Color(0xFF4CAF50) else Color.Gray,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    if (isConnected) "Connected" else "Disconnected",
                    color = if (isConnected) Color(0xFF4CAF50) else Color.Gray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(24.dp))

                // COM Port Selection
                Text(
                    "Select COM Port",
                    color = if (isDarkMode) Color.White else Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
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
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (selectedPort == port) Color(0xFF6200EE)
                                            else if (isDarkMode) Color(0xFF2D2D3D) else Color(0xFFE0E0E0)
                                        )
                                        .clickable {
                                            onPortSelected(port) // Chỉ cập nhật state
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        port,
                                        color = if (selectedPort == port) Color.White
                                        else if (isDarkMode) Color.LightGray else Color.DarkGray,
                                        fontSize = 13.sp,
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
                                containerColor = Color(0xFFE53935)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Disconnect", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onConnect,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF6200EE)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                Icons.Default.Usb,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Connect", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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
    isDarkMode: Boolean,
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
                color = if (isDarkMode) Color.DarkGray.copy(alpha = 0.3f) else Color.LightGray.copy(alpha = 0.3f),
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
                color = Color.White,
                radius = 10.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
            drawCircle(
                color = color,
                radius = 6.dp.toPx(),
                center = Offset(thumbX, thumbY)
            )
        }

        // Inner Content
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(value * 100).toInt()}%",
                color = if (isDarkMode) Color.White else Color.Black,
                fontSize = 64.sp,
                fontWeight = FontWeight.Light
            )
            Text(
                text = "POWER CONSUMPTION",
                color = Color.Gray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${(value * 12).toInt()}W/Hr",
                color = color,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FeatureButton(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF252535)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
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
    var selectedPort by remember { mutableStateOf(currentComPort) }
    val comPorts = listOf("COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isDarkMode) Color(0xFF1E1E2E) else Color.White
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Edit Device",
                    color = if (isDarkMode) Color.White else Color.Black,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Device Name") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = if (isDarkMode) Color.White else Color.Black,
                        unfocusedTextColor = if (isDarkMode) Color.White else Color.Black,
                        focusedBorderColor = Color(0xFF6200EE),
                        unfocusedBorderColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "Select COM Port",
                    color = if (isDarkMode) Color.White else Color.Black,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(8.dp))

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
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selectedPort == port) Color(0xFF6200EE)
                                            else if (isDarkMode) Color(0xFF2D2D3D) else Color(0xFFE0E0E0)
                                        )
                                        .clickable { selectedPort = port },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        port,
                                        color = if (selectedPort == port) Color.White
                                        else if (isDarkMode) Color.LightGray else Color.DarkGray,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Button(
                        onClick = { onSave(name, selectedPort) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE)),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save", color = Color.White)
                    }
                }
            }
        }
    }
}