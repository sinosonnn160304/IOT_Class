package com.example.healthtracker.ui.screen

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import com.example.healthtracker.model.LedColor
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.healthtracker.ui.theme.*
import kotlinx.coroutines.delay
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.model.ColorSequenceData
import com.example.healthtracker.model.ColorData

data class ColorSequence(
    val id: Int,
    val name: String,
    val colors: MutableList<Color>,
    var isSelected: Boolean = false
)

@SuppressLint("UnrememberedMutableState")
@Composable
fun LoopScreen(
    lightId: String,
    viewModel: HomeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToSetTime: () -> Unit
) {
    val light = viewModel.lights.find { it.id == lightId }
    
    if (light == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Device not found", color = OnSurfaceWhite)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onNavigateBack) { Text("Go Back") }
        }
        return
    }

    var isLooping by remember { mutableStateOf(light.isLooping) }
    var loopSpeed by remember { mutableLongStateOf(light.loopSpeed) }

    val sequences = remember {
        if (light.colorSequences.isNotEmpty()) {
            light.colorSequences.map { seq ->
                ColorSequence(
                    id = seq.id,
                    name = seq.name,
                    colors = seq.colors.map { Color(it.r, it.g, it.b) }.toMutableStateList(),
                    isSelected = seq.isSelected
                )
            }.toMutableStateList()
        } else {
            mutableStateListOf(
                ColorSequence(
                    id = 1,
                    name = "Sunset",
                    colors = mutableStateListOf(Color.Red, AccentOrange, AccentYellow),
                    isSelected = true
                ),
                ColorSequence(
                    id = 2,
                    name = "Ocean",
                    colors = mutableStateListOf(AccentCyan, AccentBlue, Color(0xFF3F51B5)),
                    isSelected = false
                ),
                ColorSequence(
                    id = 3,
                    name = "Forest",
                    colors = mutableStateListOf(Color.Green, SuccessGreen, Color(0xFF8BC34A)),
                    isSelected = false
                )
            )
        }
    }

    var activeSequenceId by remember { 
        mutableIntStateOf(if (light.activeSequenceId != -1) light.activeSequenceId else sequences.firstOrNull()?.id ?: 1) 
    }

    var currentColorIndex by remember { mutableIntStateOf(0) }
    var selectedColorIndex by remember { mutableIntStateOf(-1) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showSequenceDialog by remember { mutableStateOf(false) }
    var isAddingNewColor by remember { mutableStateOf(false) }
    var isFlashing by remember { mutableStateOf(false) }

    val activeSequence = sequences.find { it.id == activeSequenceId }
    val currentColors = activeSequence?.colors ?: mutableStateListOf()

    // Helper to save state to Firebase
    fun saveLightStatus(currentLight: com.example.healthtracker.model.LightDevice) {
        val sequenceData = sequences.map { seq ->
            ColorSequenceData(
                seq.id,
                seq.name,
                seq.colors.map { 
                    ColorData((it.red * 255).toInt(), (it.green * 255).toInt(), (it.blue * 255).toInt()) 
                },
                isSelected = seq.id == activeSequenceId
            )
        }
        
        val newColor = if (!isLooping && selectedColorIndex in currentColors.indices) {
            val c = currentColors[selectedColorIndex]
            LedColor((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())
        } else {
            currentLight.color
        }

        viewModel.updateLight(
            currentLight.copy(
                isLooping = isLooping,
                loopSpeed = loopSpeed,
                activeSequenceId = activeSequenceId,
                colorSequences = sequenceData,
                color = newColor,
                isOn = if (isLooping) true else currentLight.isOn
            )
        )
    }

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

    // XÓA BỎ LỆNH TỰ ĐỘNG LƯU Ở ĐÂY để tránh ghi đè dữ liệu cũ khi mới vào trang
    /* LaunchedEffect(loopSpeed, activeSequenceId, selectedColorIndex) {
        saveLightStatus(light)
    } */

    // Quan trọng: Đồng bộ trạng thái từ database khi vào màn hình hoặc khi database đổi
    LaunchedEffect(light.isLooping) {
        isLooping = light.isLooping
    }

    LaunchedEffect(isLooping, currentColorIndex, loopSpeed) {
        if (isLooping && currentColors.isNotEmpty()) {
            delay(loopSpeed * 1000L)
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
                saveLightStatus(light) // Save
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
                // Đặt bảng màu mới là duy nhất được chọn
                sequences.forEach { it.isSelected = false }
                sequences.add(
                    ColorSequence(
                        id = newId,
                        name = name,
                        colors = mutableStateListOf(Color.White),
                        isSelected = true
                    )
                )
                activeSequenceId = newId
                saveLightStatus(light) // Save
                showSequenceDialog = false
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent // Transparent to show global AppBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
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
                    Icon(Icons.Default.ArrowBack, null, tint = OnSurfaceWhite)
                }
                Text(
                    "Color Loop",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite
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
                    style = MaterialTheme.typography.titleLarge,
                    color = OnSurfaceWhite
                )
                if (!isLooping && sequences.size > 1 && activeSequence != null) {
                    IconButton(onClick = {
                        sequences.removeIf { it.id == activeSequenceId }
                        val firstSeq = sequences.firstOrNull()
                        activeSequenceId = firstSeq?.id ?: 0
                        firstSeq?.isSelected = true // Chọn bảng màu đầu tiên còn lại
                        
                        currentColorIndex = 0
                        selectedColorIndex = -1
                        saveLightStatus(light) // Save
                    }) {
                        Icon(Icons.Default.Delete, null, tint = ErrorRed)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(sequences) { _, seq ->
                    ElevatedCard(
                        modifier = Modifier
                            .width(160.dp)
                            .height(120.dp)
                            .clickable {
                                if (!isLooping) {
                                    activeSequenceId = seq.id
                                    currentColorIndex = 0
                                    selectedColorIndex = -1
                                    
                                    // Cập nhật biến isSelected cho từng bảng màu
                                    sequences.forEach { it.isSelected = (it.id == seq.id) }
                                    
                                    saveLightStatus(light) // Lưu ngay khi đổi bảng màu
                                }
                            },
                        colors = CardDefaults.elevatedCardColors(
                            containerColor =
                                if (seq.id == activeSequenceId)
                                    PrimaryMint
                                else
                                    SurfaceVariantDark
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                seq.name,
                                color = if (seq.id == activeSequenceId) OnPrimaryDark else OnSurfaceWhite,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                seq.colors.take(4).forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                1.dp,
                                                OnSurfaceWhite.copy(0.3f),
                                                CircleShape
                                            )
                                    )
                                    Spacer(Modifier.width(4.dp))
                                }
                            }
                        }
                    }
                }

                // ADD SEQUENCE CARD
                item {
                    ElevatedCard(
                        modifier = Modifier
                            .width(100.dp)
                            .height(120.dp)
                            .clickable { if (!isLooping) showSequenceDialog = true },
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = SurfaceVariantDark.copy(alpha = 0.5f)
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, null, tint = OnSurfaceGray, modifier = Modifier.size(32.dp))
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
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurfaceWhite
                )
            }

            Spacer(Modifier.height(12.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(currentColors) { index, color ->
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(color)
                            .border(
                                3.dp,
                                if (index == selectedColorIndex) OnSurfaceWhite else Color.Transparent,
                                MaterialTheme.shapes.small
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
                            .clip(MaterialTheme.shapes.small)
                            .background(SurfaceVariantDark)
                            .clickable {
                                if (!isLooping) {
                                    selectedColorIndex = -1
                                    isAddingNewColor = true
                                    showColorPicker = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, null, tint = OnSurfaceWhite)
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
                                saveLightStatus(light) // Save
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = ErrorRed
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
                            contentColor = PrimaryMint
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
                Text("Interval", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceGray)
                Text("${loopSpeed}s", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceWhite)
            }

            Slider(
                value = loopSpeed.toFloat(),
                onValueChange = { 
                    loopSpeed = it.toLong()
                    saveLightStatus(light) // Lưu ngay khi người dùng kéo thanh trượt
                },
                valueRange = 1f..10f,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryMint,
                    activeTrackColor = PrimaryMint,
                    inactiveTrackColor = SurfaceVariantDark
                )
            )

            Spacer(Modifier.height(32.dp))

            // Start/Stop Button
            Button(
                onClick = {
                    val nextLooping = !isLooping
                    selectedColorIndex = -1
                    isLooping = nextLooping
                    
                    // Cập nhật ngay lập tức xuống database
                    viewModel.updateLight(
                        light.copy(
                            isLooping = nextLooping,
                            // Nếu bật loop thì tự động bật thiết bị
                            isOn = if (nextLooping) true else light.isOn
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLooping) ErrorRed else PrimaryMint,
                    contentColor = if (isLooping) OnSurfaceWhite else OnPrimaryDark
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
                    style = MaterialTheme.typography.titleLarge
                )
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
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerDark)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "New Sequence",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite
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
                        focusedTextColor = OnSurfaceWhite,
                        unfocusedTextColor = OnSurfaceWhite,
                        focusedBorderColor = PrimaryMint,
                        unfocusedBorderColor = OnSurfaceGray,
                        focusedLabelColor = PrimaryMint,
                        unfocusedLabelColor = OnSurfaceGray
                    ),
                    isError = errorMessage.isNotEmpty()
                )

                if (errorMessage.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(errorMessage, color = ErrorRed, style = MaterialTheme.typography.labelSmall)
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
                            contentColor = OnSurfaceWhite
                        )
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { if (errorMessage.isEmpty() && name.isNotBlank()) onConfirm(name) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryMint,
                            contentColor = OnPrimaryDark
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
        AccentOrange,
        AccentYellow,
        Color.Green,
        SuccessGreen,
        Color(0xFF8BC34A), // Lime
        Color.Cyan,
        Color.Blue,
        Color(0xFF3F51B5), // Indigo
        Color.Magenta,
        Color(0xFFE91E63), // Rose
        AccentPurple,
        Color(0xFFFF5722), // Deep Orange
        Color(0xFF795548), // Brown
        AccentBlue,
        Color(0xFF03A9F4), // Azure
        AccentCyan,
        Color(0xFF0097A7)  // Marine
    )

    var selected by remember { mutableStateOf(initialColor) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerDark)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    "Choose Color",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(selected)
                        .border(3.dp, OnSurfaceWhite.copy(0.5f), CircleShape)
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
                                .clip(MaterialTheme.shapes.small)
                                .background(color)
                                .border(
                                    if (color == selected) 4.dp else 2.dp,
                                    if (color == selected) OnSurfaceWhite else OnSurfaceWhite.copy(0.3f),
                                    MaterialTheme.shapes.small
                                )
                                .clickable { selected = color },
                            contentAlignment = Alignment.Center
                        ) {
                            if (color == selected) {
                                Icon(
                                    Icons.Default.Check,
                                    null,
                                    tint = if (color == Color.White || color == AccentYellow)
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
                            contentColor = OnSurfaceWhite
                        )
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = { onConfirm(selected) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryMint,
                            contentColor = OnPrimaryDark
                        )
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}