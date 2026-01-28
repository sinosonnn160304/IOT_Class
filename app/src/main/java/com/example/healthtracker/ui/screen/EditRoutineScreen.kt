package com.example.healthtracker.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.healthtracker.ui.theme.*
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditRoutineScreen(
    routineTitle: String,
    onNavigateBack: () -> Unit,
    onSave: () -> Unit
) {
    var title by remember { mutableStateOf(routineTitle) }
    var brightness by remember { mutableFloatStateOf(0.5f) }
    var selectedColor by remember { mutableStateOf(Color.Blue) }
    var showColorPicker by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Create Routine",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceWhite
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Back", color = PrimaryMint, style = MaterialTheme.typography.labelLarge)
                    }
                },
                actions = {
                    TextButton(onClick = onSave) {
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
                .padding(24.dp)
        ) {
            // Title
            Text("Title", style = MaterialTheme.typography.labelLarge, color = OnSurfaceGray)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = OnSurfaceGray)
                },
                // Removed explicit color params to avoid version conflicts. 
                // Theme should handle most of it, or use defaults.
                colors = OutlinedTextFieldDefaults.colors(), 
                shape = MaterialTheme.shapes.medium
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Lights
            Text("Lights", style = MaterialTheme.typography.labelLarge, color = OnSurfaceGray)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* Add lights logic */ },
                colors = CardDefaults.cardColors(containerColor = SurfaceVariantDark),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Add lights",
                        style = MaterialTheme.typography.bodyLarge,
                        color = OnSurfaceGray,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.Add, contentDescription = null, tint = OnSurfaceGray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Brightness
            Text("Brightness", style = MaterialTheme.typography.labelLarge, color = OnSurfaceGray)
            Spacer(modifier = Modifier.height(8.dp))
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
                        Icons.Default.Lightbulb, // Fallback to Lightbulb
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
                    Icon(
                        Icons.Default.Lightbulb, // Fallback to Lightbulb
                        contentDescription = null,
                        tint = OnSurfaceWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Color
            Text("Color", style = MaterialTheme.typography.labelLarge, color = OnSurfaceGray)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(selectedColor)
                    .clickable { showColorPicker = true }
            )
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColor = selectedColor,
            onColorSelected = { selectedColor = it },
            onDismiss = { showColorPicker = false }
        )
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

                Spacer(modifier = Modifier.height(32.dp))

                // Color Wheel
                ColorWheel(
                    modifier = Modifier.size(250.dp),
                    initialColor = currentColor,
                    onColorChanged = { currentColor = it }
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        onColorSelected(currentColor)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB2EBF2), // Pastel Cyan
                        contentColor = Color.Black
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
    var selectedAngle by remember { mutableStateOf(0f) }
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
                        
                        // Convert angle to color (HSV)
                        val hue = selectedAngle
                        val hsv = floatArrayOf(hue, 1f, 1f)
                        val colorInt = android.graphics.Color.HSVToColor(hsv)
                        onColorChanged(Color(colorInt))
                        change.consume()
                    }
                }
        ) {
            val radius = size.minDimension / 2
            val strokeWidth = 60.dp.toPx()

            // Draw Sweep Gradient
            val colors = listOf(
                Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
            )
            
            drawCircle(
                brush = Brush.sweepGradient(colors, center),
                radius = radius - strokeWidth / 2,
                style = Stroke(width = strokeWidth)
            )
            
            // Draw Inner Circle (Dark)
            drawCircle(
                color = SurfaceContainerDark,
                radius = radius - strokeWidth
            )
        }
    }
}
