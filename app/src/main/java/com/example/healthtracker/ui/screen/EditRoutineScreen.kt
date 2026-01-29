package com.example.healthtracker.ui.screen

import android.app.TimePickerDialog
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.healthtracker.model.LedColor
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.model.RoutineData
import com.example.healthtracker.ui.theme.*
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.viewmodel.RoutineViewModel
import kotlin.math.PI
import kotlin.math.atan2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRoutineScreen(
    routineTitle: String,
    routineViewModel: RoutineViewModel,
    homeViewModel: HomeViewModel,
    roomId: String = "", // Room this routine belongs to
    existingRoutine: RoutineData? = null,
    onNavigateBack: () -> Unit,
    onSave: () -> Unit
) {
    val isEditing = existingRoutine != null
    val context = LocalContext.current
    val lights = homeViewModel.lights

    // Form state
    var title by remember { mutableStateOf(existingRoutine?.title ?: routineTitle) }
    var description by remember { mutableStateOf(existingRoutine?.description ?: "") }
    val iconId = existingRoutine?.iconId ?: routineTitle
    var brightness by remember { mutableFloatStateOf(existingRoutine?.brightness ?: 0.5f) }
    var selectedColor by remember {
        mutableStateOf(
            existingRoutine?.color?.let { Color(it.r, it.g, it.b) } ?: Color(0xFFB2EBF2)
        )
    }
    var isOn by remember { mutableStateOf(existingRoutine?.isOn ?: true) }
    var hour by remember { mutableIntStateOf(existingRoutine?.hour ?: 18) }
    var minute by remember { mutableIntStateOf(existingRoutine?.minute ?: 0) }
    var repeatDays by remember {
        mutableStateOf(existingRoutine?.repeatDays?.toSet() ?: setOf(0, 1, 2, 3, 4, 5, 6))
    }
    var selectedDeviceIds by remember {
        mutableStateOf(existingRoutine?.targetDeviceIds?.toSet() ?: emptySet())
    }

    // Dialogs
    var showColorPicker by remember { mutableStateOf(false) }
    var showDeviceSelector by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        if (isEditing) "Edit Routine" else "Create Routine",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceWhite
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Cancel", color = OnSurfaceGray, style = MaterialTheme.typography.labelLarge)
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val routine = RoutineData(
                                id = existingRoutine?.id ?: "",
                                roomId = existingRoutine?.roomId ?: roomId,
                                title = title.ifBlank { "Untitled Routine" },
                                description = description,
                                iconId = iconId,
                                isEnabled = existingRoutine?.isEnabled ?: true,
                                brightness = brightness,
                                color = LedColor(
                                    (selectedColor.red * 255).toInt(),
                                    (selectedColor.green * 255).toInt(),
                                    (selectedColor.blue * 255).toInt()
                                ),
                                targetDeviceIds = selectedDeviceIds.toList(),
                                isOn = isOn,
                                hour = hour,
                                minute = minute,
                                repeatDays = repeatDays.toList(),
                                createdAt = existingRoutine?.createdAt ?: System.currentTimeMillis()
                            )
                            if (isEditing) {
                                routineViewModel.updateRoutine(routine) { onSave() }
                            } else {
                                routineViewModel.createRoutine(routine) { onSave() }
                            }
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("Save", color = PrimaryMint, style = MaterialTheme.typography.labelLarge)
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
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Title
            SectionLabel("Title")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter routine name", color = OnSurfaceGray) },
                trailingIcon = {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = OnSurfaceGray)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = OnSurfaceWhite,
                    unfocusedTextColor = OnSurfaceWhite,
                    focusedBorderColor = PrimaryMint,
                    unfocusedBorderColor = OnSurfaceGray.copy(alpha = 0.5f),
                    cursorColor = PrimaryMint
                ),
                shape = MaterialTheme.shapes.medium,
                singleLine = true
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Description (optional)
            SectionLabel("Description (optional)")
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Add a description...", color = OnSurfaceGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = OnSurfaceWhite,
                    unfocusedTextColor = OnSurfaceWhite,
                    focusedBorderColor = PrimaryMint,
                    unfocusedBorderColor = OnSurfaceGray.copy(alpha = 0.5f),
                    cursorColor = PrimaryMint
                ),
                shape = MaterialTheme.shapes.medium,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Time Picker
            SectionLabel("Schedule Time")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        TimePickerDialog(
                            context,
                            { _, h, m ->
                                hour = h
                                minute = m
                            },
                            hour,
                            minute,
                            false
                        ).show()
                    },
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = PrimaryMint)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = formatTime(hour, minute),
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurfaceWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = OnSurfaceGray)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Repeat Days
            SectionLabel("Repeat")
            DaySelector(
                selectedDays = repeatDays,
                onDaysChanged = { repeatDays = it }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action - Turn On/Off
            SectionLabel("Action")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (isOn) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = null,
                            tint = if (isOn) AccentYellow else OnSurfaceGray
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isOn) "Turn lights ON" else "Turn lights OFF",
                            style = MaterialTheme.typography.bodyLarge,
                            color = OnSurfaceWhite
                        )
                    }
                    Switch(
                        checked = isOn,
                        onCheckedChange = { isOn = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OnPrimaryDark,
                            checkedTrackColor = PrimaryMint,
                            uncheckedThumbColor = OnSurfaceGray,
                            uncheckedTrackColor = SurfaceContainerDark
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Target Devices
            SectionLabel("Target Devices")
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDeviceSelector = true },
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Devices, contentDescription = null, tint = PrimaryMint)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = when {
                                selectedDeviceIds.isEmpty() -> "All devices"
                                selectedDeviceIds.size == 1 -> lights.find { it.id == selectedDeviceIds.first() }?.name ?: "1 device"
                                else -> "${selectedDeviceIds.size} devices"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = OnSurfaceWhite
                        )
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = OnSurfaceGray)
                }
            }

            // Only show brightness and color if turning ON
            if (isOn) {
                Spacer(modifier = Modifier.height(20.dp))

                // Brightness
                SectionLabel("Brightness")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = OnSurfaceGray,
                            modifier = Modifier.size(20.dp)
                        )
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 12.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = OnSurfaceWhite,
                                activeTrackColor = PrimaryMint,
                                inactiveTrackColor = OnSurfaceGray.copy(alpha = 0.3f)
                            )
                        )
                        Text(
                            text = "${(brightness * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceWhite
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Color
                SectionLabel("Color")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(selectedColor)
                        .clickable { showColorPicker = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Palette,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Color Picker Dialog
    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = selectedColor,
            onColorSelected = { selectedColor = it },
            onDismiss = { showColorPicker = false }
        )
    }

    // Device Selector Dialog
    if (showDeviceSelector) {
        DeviceSelectorDialog(
            devices = lights,
            selectedDeviceIds = selectedDeviceIds,
            onDevicesSelected = { selectedDeviceIds = it },
            onDismiss = { showDeviceSelector = false }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = OnSurfaceGray,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun DaySelector(
    selectedDays: Set<Int>,
    onDaysChanged: (Set<Int>) -> Unit
) {
    val days = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEachIndexed { index, day ->
            val isSelected = index in selectedDays
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) PrimaryMint else SurfaceVariantDark)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) PrimaryMint else OnSurfaceGray.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .clickable {
                        onDaysChanged(
                            if (isSelected) selectedDays - index
                            else selectedDays + index
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = day.take(1),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) OnPrimaryDark else OnSurfaceGray,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DeviceSelectorDialog(
    devices: List<LightDevice>,
    selectedDeviceIds: Set<String>,
    onDevicesSelected: (Set<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var tempSelection by remember { mutableStateOf(selectedDeviceIds) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerDark),
            shape = MaterialTheme.shapes.large
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    "Select Devices",
                    style = MaterialTheme.typography.titleLarge,
                    color = OnSurfaceWhite,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    "Leave all unchecked to apply to all devices",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceGray
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (devices.isEmpty()) {
                    Text(
                        "No devices available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceGray
                    )
                } else {
                    devices.forEach { device ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    tempSelection = if (device.id in tempSelection) {
                                        tempSelection - device.id
                                    } else {
                                        tempSelection + device.id
                                    }
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = device.id in tempSelection,
                                onCheckedChange = {
                                    tempSelection = if (it) {
                                        tempSelection + device.id
                                    } else {
                                        tempSelection - device.id
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = PrimaryMint,
                                    uncheckedColor = OnSurfaceGray
                                )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = device.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = OnSurfaceWhite
                                )
                                Text(
                                    text = if (device.isOn) "On" else "Off",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceGray
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = OnSurfaceGray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onDevicesSelected(tempSelection)
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryMint,
                            contentColor = OnPrimaryDark
                        )
                    ) {
                        Text("Done")
                    }
                }
            }
        }
    }
}

@Composable
fun ColorPickerDialog(
    initialColor: Color,
    onColorSelected: (Color) -> Unit,
    onDismiss: () -> Unit
) {
    var currentColor by remember { mutableStateOf(initialColor) }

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
                    "Choose Color",
                    style = MaterialTheme.typography.titleLarge,
                    color = OnSurfaceWhite,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Preview
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(currentColor)
                        .border(2.dp, OnSurfaceWhite.copy(alpha = 0.3f), CircleShape)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Color Wheel
                ColorWheel(
                    modifier = Modifier.size(220.dp),
                    initialColor = currentColor,
                    onColorChanged = { currentColor = it }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Preset Colors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(
                        Color.Red, Color.Yellow, Color.Green,
                        Color.Cyan, Color.Blue, Color.Magenta, Color.White
                    ).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (currentColor == color) 2.dp else 1.dp,
                                    color = if (currentColor == color) OnSurfaceWhite else OnSurfaceGray.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable { currentColor = color }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        onColorSelected(currentColor)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryMint,
                        contentColor = OnPrimaryDark
                    ),
                    shape = MaterialTheme.shapes.large
                ) {
                    Text("Done", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ColorWheel(
    modifier: Modifier = Modifier,
    initialColor: Color,
    onColorChanged: (Color) -> Unit
) {
    // Calculate initial angle from initialColor
    val initialHsv = FloatArray(3)
    android.graphics.Color.colorToHSV(
        android.graphics.Color.argb(
            255,
            (initialColor.red * 255).toInt(),
            (initialColor.green * 255).toInt(),
            (initialColor.blue * 255).toInt()
        ),
        initialHsv
    )
    var selectedAngle by remember { mutableStateOf(initialHsv[0]) }
    var center by remember { mutableStateOf(Offset.Zero) }
    
    Box(
        modifier = modifier.onSizeChanged { 
            center = Offset(it.width / 2f, it.height / 2f) 
        },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val touch = change.position
                        val angleDouble = atan2((touch.y - center.y).toDouble(), (touch.x - center.x).toDouble()) * (180 / PI)
                        val angle = angleDouble.toFloat()
                        selectedAngle = if (angle < 0) angle + 360f else angle
                        
                        val hue = selectedAngle
                        val hsv = floatArrayOf(hue, 1f, 1f)
                        val colorInt = android.graphics.Color.HSVToColor(hsv)
                        onColorChanged(Color(colorInt))
                        change.consume()
                    }
                }
        ) {
            val radius = size.minDimension / 2
            val strokeWidth = 50.dp.toPx()

            val colors = listOf(
                Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
            )
            
            drawCircle(
                brush = Brush.sweepGradient(colors, center),
                radius = radius - strokeWidth / 2,
                style = Stroke(width = strokeWidth)
            )
            
            drawCircle(
                color = SurfaceContainerDark,
                radius = radius - strokeWidth
            )
        }
    }
}

