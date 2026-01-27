package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.healthtracker.ui.theme.*

@Composable
fun RoomSelectionScreen(
    viewModel: com.example.healthtracker.viewmodel.HomeViewModel,
    onNavigateToMain: () -> Unit
) {
    val rooms = listOf(
        "Living Room", "Bedroom", "Dining Room",
        "Kitchen", "Bathroom", "Office", "Garage",
        "Hallway", "Laundry", "Outdoor", "Walk-in",
        "Nursery", "Guest Room", "Basement"
    )

    var selectedRooms by remember { mutableStateOf(viewModel.rooms.map { it.name }.toSet()) }

    // Background is handled globally by AppBackground in MainActivity
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = "Add rooms",
                style = MaterialTheme.typography.displaySmall,
                color = OnSurfaceWhite
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Select rooms to add them to your home.\nYou can rename them later.",
                style = MaterialTheme.typography.bodyLarge,
                color = OnSurfaceGray
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Grid of rooms using LazyVerticalGrid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(rooms) { room ->
                    val isSelected = selectedRooms.contains(room)
                    RoomChip(
                        name = room,
                        isSelected = isSelected,
                        onClick = {
                            selectedRooms = if (isSelected) {
                                selectedRooms - room
                            } else {
                                selectedRooms + room
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = {
                    viewModel.setRooms(selectedRooms)
                    onNavigateToMain()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = OnPrimaryDark,
                    disabledContainerColor = SurfaceVariantDark,
                    disabledContentColor = OnSurfaceGray
                ),
                enabled = selectedRooms.isNotEmpty(),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
            ) {
                Text(
                    text = if (selectedRooms.isEmpty()) "Select at least one room" else "Save",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun RoomChip(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        PrimaryMint.copy(alpha = 0.9f)
    } else {
        SurfaceVariantDark.copy(alpha = 0.6f)
    }

    val textColor = if (isSelected) OnPrimaryDark else OnSurfaceWhite

    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = textColor,
            style = MaterialTheme.typography.titleMedium
        )
    }
}