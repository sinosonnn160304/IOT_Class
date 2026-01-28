package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.viewmodel.HomeViewModel
import com.example.healthtracker.ui.screen.EditDeviceNameDialog
import com.example.healthtracker.ui.theme.*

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

    Scaffold(
        containerColor = Color.Transparent // Transparent to show global AppBackground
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
                style = MaterialTheme.typography.displaySmall,
                color = OnSurfaceWhite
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

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(SurfaceVariantDark)
                        .clickable { onNavigateToRoomSelection() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, null, tint = PrimaryMint)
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
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite
                )

                TextButton(
                    onClick = {
                        if (selectedRoomId.isNotEmpty()) {
                            viewModel.addLight("New Light", selectedRoomId)
                        }
                    }
                ) {
                    Text("Add +", color = PrimaryMint, style = MaterialTheme.typography.labelLarge)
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
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (isSelected) PrimaryMint else SurfaceVariantDark
            )
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text(
            text = name,
            color = if (isSelected) OnPrimaryDark else OnSurfaceGray,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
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
                .background(SurfaceVariantDark.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = OnSurfaceGray.copy(alpha = 0.5f),
                modifier = Modifier.size(60.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "You don't have any smart-lights\nconnected yet.",
            style = MaterialTheme.typography.bodyLarge,
            color = OnSurfaceGray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAddLight,
            shape = MaterialTheme.shapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryMint,
                contentColor = OnPrimaryDark
            ),
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Add new lights", style = MaterialTheme.typography.titleMedium)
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
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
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
