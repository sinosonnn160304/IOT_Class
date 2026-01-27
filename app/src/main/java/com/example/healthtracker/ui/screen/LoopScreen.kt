package com.example.healthtracker.ui.screen

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay

data class ColorSequence(
    val id: Int,
    val name: String,
    val colors: MutableList<Color>
)

@SuppressLint("UnrememberedMutableState")
@Composable
fun LoopScreen(
    lightId: String,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToSetTime: () -> Unit
) {
    var isLooping by remember { mutableStateOf(false) }
    var loopSpeed by remember { mutableFloatStateOf(5f) }

    val sequences = remember {
        mutableStateListOf(
            ColorSequence(
                id = 1,
                name = "Sunset",
                colors = mutableStateListOf(Color.Red, Color(0xFFFF9800), Color.Yellow)
            ),
            ColorSequence(
                id = 2,
                name = "Ocean",
                colors = mutableStateListOf(Color.Cyan, Color.Blue, Color(0xFF3F51B5))
            ),
            ColorSequence(
                id = 3,
                name = "Forest",
                colors = mutableStateListOf(Color.Green, Color(0xFF4CAF50), Color(0xFF8BC34A))
            )
        )
    }

    var activeSequenceId by remember { mutableIntStateOf(1) }
    var currentColorIndex by remember { mutableIntStateOf(0) }
    var selectedColorIndex by remember { mutableIntStateOf(-1) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showSequenceDialog by remember { mutableStateOf(false) }
    var isAddingNewColor by remember { mutableStateOf(false) }
    var isFlashing by remember { mutableStateOf(false) }

    val activeSequence = sequences.find { it.id == activeSequenceId }
    val currentColors = activeSequence?.colors ?: mutableStateListOf()

    val animatedColor by animateColorAsState(
        targetValue = when {
            !isLooping && selectedColorIndex in currentColors.indices ->
                currentColors[selectedColorIndex]
            !isLooping && currentColors.isNotEmpty() ->
                currentColors[0]
            isFlashing ->
                if (System.currentTimeMillis() % 200 < 100) Color.White else Color.Transparent
            currentColors.isNotEmpty() ->
                currentColors[currentColorIndex % currentColors.size]
            else -> Color.Black
        },
        animationSpec = tween(if (isFlashing) 50 else 500),
        label = "color_loop"
    )

    LaunchedEffect(isLooping, currentColorIndex, loopSpeed) {
        if (isLooping && currentColors.isNotEmpty()) {
            delay((loopSpeed * 1000).toLong())
            isFlashing = true
            delay(800)
            isFlashing = false
            currentColorIndex = (currentColorIndex + 1) % currentColors.size
        }
    }

    if (showColorPicker) {
        ColorPaletteDialog(
            initialColor = if (isAddingNewColor) Color.White else currentColors.getOrNull(selectedColorIndex) ?: Color.White,
            onDismiss = {
                showColorPicker = false
                if (!isAddingNewColor) selectedColorIndex = -1
            },
            onConfirm = { color ->
                if (isAddingNewColor) {
                    currentColors.add(color)
                } else if (selectedColorIndex in currentColors.indices) {
                    currentColors[selectedColorIndex] = color
                }
                showColorPicker = false
                selectedColorIndex = -1
                isAddingNewColor = false
            }
        )
    }

    if (showSequenceDialog) {
        AddSequenceDialog(
            existingNames = sequences.map { it.name },
            onDismiss = { showSequenceDialog = false },
            onConfirm = { name ->
                val newId = (sequences.maxOfOrNull { it.id } ?: 0) + 1
                sequences.add(
                    ColorSequence(
                        id = newId,
                        name = name,
                        colors = mutableStateListOf(Color.White)
                    )
                )
                activeSequenceId = newId
                showSequenceDialog = false
            }
        )
    }

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF121212), Color(0xFF1E1E2E))
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                    Text(
                        "Color Loop",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Sequences Section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Sequences",
                        color = Color.White,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isLooping && sequences.size > 1 && activeSequence != null) {
                        IconButton(onClick = {
                            sequences.removeIf { it.id == activeSequenceId }
                            activeSequenceId = sequences.firstOrNull()?.id ?: 0
                            currentColorIndex = 0
                            selectedColorIndex = -1
                        }) {
                            Icon(Icons.Default.Delete, null, tint = Color.Red)
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(sequences) { _, seq ->
                        Card(
                            modifier = Modifier
                                .fillParentMaxWidth()   // ⭐ FULL MÀN
                                .clickable {
                                    if (!isLooping) {
                                        activeSequenceId = seq.id
                                        currentColorIndex = 0
                                        selectedColorIndex = -1
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    if (seq.id == activeSequenceId)
                                        Color(0xFF4CAF50)
                                    else
                                        Color(0xFF2C2C3C)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(20.dp)
                                    .fillMaxWidth(), // Thêm dòng này
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center // Thêm dòng này để căn giữa dọc
                            ) {
                                Text(
                                    seq.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center // Căn giữa text
                                )

                                Spacer(Modifier.height(12.dp))

                                Row(
                                    horizontalArrangement = Arrangement.Center, // Căn giữa hàng các màu
                                    verticalAlignment = Alignment.CenterVertically,

                                ) {
                                    seq.colors.take(6).forEach { color ->
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    1.dp,
                                                    Color.White.copy(0.3f),
                                                    CircleShape
                                                )
                                        )
                                    }

                                    if (seq.colors.size > 6) {
                                        Text(
                                            "+${seq.colors.size - 6}",
                                            color = Color.White.copy(0.7f),
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ADD SEQUENCE CARD
                    item {
                        Card(
                            modifier = Modifier
                                .fillParentMaxWidth()
                                .clickable { if (!isLooping) showSequenceDialog = true },
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF2C2C3C)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 48.dp)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }


                Spacer(Modifier.height(32.dp))

                // Colors in Active Sequence
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Colors (${activeSequence?.name ?: ""})",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(currentColors) { index, color ->
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(color)
                                .border(
                                    3.dp,
                                    if (index == selectedColorIndex) Color.White else Color.White.copy(0.3f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (!isLooping) {
                                        selectedColorIndex = if (selectedColorIndex == index) -1 else index
                                    }
                                }
                        )
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF2C2C3C))
                                .clickable {
                                    if (!isLooping) {
                                        selectedColorIndex = -1
                                        isAddingNewColor = true
                                        showColorPicker = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                if (selectedColorIndex in currentColors.indices) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        // DELETE
                        if (currentColors.size > 1) {
                            TextButton(
                                onClick = {
                                    currentColors.removeAt(selectedColorIndex)
                                    selectedColorIndex = -1
                                    currentColorIndex = 0
                                },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = Color.Red
                                )
                            ) {
                                Icon(Icons.Default.Delete, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Delete")
                            }
                        }

                        // EDIT
                        TextButton(
                            onClick = {
                                isAddingNewColor = false
                                showColorPicker = true
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = Color(0xFF4CAF50)
                            )
                        ) {
                            Icon(Icons.Default.Edit, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Edit")
                        }
                    }
                }



                Spacer(Modifier.height(24.dp))

                // Speed Control
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Interval", color = Color.Gray)
                    Text("${loopSpeed.toInt()}s", color = Color.White)
                }

                Slider(
                    value = loopSpeed,
                    onValueChange = { loopSpeed = it },
                    valueRange = 1f..10f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF4CAF50),
                        activeTrackColor = Color(0xFF4CAF50)
                    )
                )

                Spacer(Modifier.height(32.dp))

                // Start/Stop Button
                Button(
                    onClick = {
                        selectedColorIndex = -1
                        isLooping = !isLooping
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLooping) Color.Red else Color(0xFF4CAF50)
                    ),
                    enabled = currentColors.isNotEmpty()
                ) {
                    Icon(
                        if (isLooping) Icons.Default.Stop else Icons.Default.PlayArrow,
                        null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (isLooping) "Stop Loop" else "Start Loop",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun AddSequenceDialog(
    existingNames: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "New Sequence",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = when {
                            it.isBlank() -> "Name cannot be empty"
                            it in existingNames -> "Name already exists"
                            else -> ""
                        }
                    },
                    label = { Text("Sequence Name") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF4CAF50),
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color(0xFF4CAF50),
                        unfocusedLabelColor = Color.Gray
                    ),
                    isError = errorMessage.isNotEmpty()
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(errorMessage, color = Color.Red, fontSize = 12.sp)
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        )
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { if (errorMessage.isEmpty() && name.isNotBlank()) onConfirm(name) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        enabled = errorMessage.isEmpty() && name.isNotBlank()
                    ) {
                        Text("Create")
                    }
                }
            }
        }
    }
}

@Composable
fun ColorPaletteDialog(
    initialColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (Color) -> Unit
) {
    val palette = listOf(
        Color.White,
        Color.Black,
        Color.Red,
        Color(0xFFFF9800), // Orange
        Color.Yellow,
        Color.Green,
        Color(0xFF4CAF50), // Light Green
        Color(0xFF8BC34A), // Lime
        Color.Cyan,
        Color.Blue,
        Color(0xFF3F51B5), // Indigo
        Color.Magenta,
        Color(0xFFE91E63), // Rose
        Color(0xFF9C27B0), // Purple
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        Color(0xFF2196F3), // Light Blue
        Color(0xFF03A9F4), // Azure
        Color(0xFF00BCD4), // Aqua
        Color(0xFF0097A7)  // Marine

    )

    var selected by remember { mutableStateOf(initialColor) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    "Choose Color",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(selected)
                        .border(3.dp, Color.White.copy(0.5f), CircleShape)
                )

                Spacer(Modifier.height(24.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.height(280.dp)
                ) {
                    items(palette.size) { i ->
                        val color = palette[i]
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(color)
                                .border(
                                    if (color == selected) 4.dp else 2.dp,
                                    if (color == selected) Color.White else Color.White.copy(0.3f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { selected = color },
                            contentAlignment = Alignment.Center
                        ) {
                            if (color == selected) {
                                Icon(
                                    Icons.Default.Check,
                                    null,
                                    tint = if (color == Color.White || color == Color.Yellow)
                                        Color.Black else Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color.White
                        )
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onConfirm(selected) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        )
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}