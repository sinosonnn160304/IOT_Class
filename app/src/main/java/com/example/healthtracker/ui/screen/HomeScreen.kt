package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.ui.screen.EditDeviceNameDialog

/* =========================================================
   HOME SCREEN
   ========================================================= */

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToRoomSelection: () -> Unit,
    onNavigateToLedControl: (String) -> Unit
) {
    val rooms = viewModel.rooms
    val lights = viewModel.lights

    var selectedRoomId by remember { mutableStateOf("") }
    var editingLight by remember { mutableStateOf<LightDevice?>(null) }

    LaunchedEffect(rooms) {
        if (selectedRoomId.isEmpty() && rooms.isNotEmpty()) {
            selectedRoomId = rooms.first().id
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

    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1A1C2E), Color(0xFF121212))
                    )
                )
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Welcome\nBack To Your\nHome",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 40.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                /* ===== ROOM TABS ===== */
                Row(verticalAlignment = Alignment.CenterVertically) {

                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(rooms) { room ->
                            RoomTab(
                                name = room.name,
                                isSelected = room.id == selectedRoomId,
                                onClick = { selectedRoomId = room.id }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { onNavigateToRoomSelection() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, null, tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                val roomLights = lights.filter { it.roomId == selectedRoomId }

                /* ===== HEADER ===== */
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${roomLights.size} Active Device",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        onClick = {
                            if (selectedRoomId.isNotEmpty()) {
                                viewModel.addLight("New Light", selectedRoomId)
                            }
                        }
                    ) {
                        Text("Add +", color = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                /* ===== CONTENT ===== */
                if (roomLights.isEmpty()) {
                    EmptyLightsState {
                        if (selectedRoomId.isNotEmpty()) {
                            viewModel.addLight("New Light", selectedRoomId)
                        }
                    }
                } else {
                    roomLights.forEach { light ->
                        LightCard(
                            light = light,
                            onClick = { onNavigateToLedControl(light.id) },
                            onToggle = { isOn ->
                                viewModel.updateLight(
                                    light.copy(isOn = isOn)
                                )
                            },
                            onDelete = {
                                viewModel.deleteLight(light.id)
                            },
                            onEdit = {
                                editingLight = light
                            }
                        )
                    }
                }
            }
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected) Color.White.copy(alpha = 0.2f)
                else Color.Transparent
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = name,
            color = if (isSelected) Color.White else Color.Gray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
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
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.1f),
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "You don't have any smart-lights\nconnected yet.",
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAddLight,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Add new lights")
        }
    }
}

/* =========================================================
   LIGHT CARD
   ========================================================= */

@Composable
fun LightCard(
    light: LightDevice,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (light.isOn) 
                Color(0xFF1E3A2E).copy(alpha = 0.6f) 
            else 
                Color.White.copy(alpha = 0.05f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (light.isOn)
                            Color(0xFF4CAF50).copy(alpha = 0.3f)
                        else
                            Color.Gray.copy(alpha = 0.2f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Lightbulb,
                    contentDescription = null,
                    tint = if (light.isOn) Color(0xFF4CAF50) else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = light.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Edit name",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (light.isOn) Color(0xFF4CAF50) else Color.Gray)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (light.isOn) "ON" else "OFF",
                        color = if (light.isOn) Color(0xFF4CAF50) else Color.Gray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Color.Red.copy(alpha = 0.7f)
                )
            }

            Switch(
                checked = light.isOn,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF4CAF50),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.Gray
                )
            )
        }
    }
}
