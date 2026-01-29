package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.healthtracker.ui.theme.*

// Room data with assigned pastel color
data class RoomOption(
    val name: String,
    val pastelColor: Color
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoomSelectionScreen(
    viewModel: com.example.healthtracker.viewmodel.HomeViewModel,
    onNavigateToMain: () -> Unit
) {
    val rooms = listOf(
        RoomOption("Living Room", PastelPink),
        RoomOption("Bedroom", PastelPeach),
        RoomOption("Dining Room", PastelMint),
        RoomOption("Kitchen", PastelPink),
        RoomOption("Bathroom", PastelPeach),
        RoomOption("Office", PastelMint),
        RoomOption("Garage", PastelLavender),
        RoomOption("Hallway", PastelBlue),
        RoomOption("Laundry", PastelPeach),
        RoomOption("Outdoor", PastelMint),
        RoomOption("Walk-in", PastelLavender),
        RoomOption("Nursery", PastelBlue),
        RoomOption("Guest Room", PastelPeach),
        RoomOption("Basement", PastelMint)
    )

    var selectedRooms by remember { mutableStateOf(viewModel.rooms.map { it.name }.toSet()) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(80.dp))

            // Title
            Text(
                text = "Add rooms",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle
            Text(
                text = "Select rooms to add them to your home.\nYou can rename them later.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.3
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Flow layout for chips (wrapping rows)
            FlowRow(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rooms.forEach { room ->
                    val isSelected = selectedRooms.contains(room.name)
                    RoomChip(
                        name = room.name,
                        isSelected = isSelected,
                        selectedColor = room.pastelColor,
                        onClick = {
                            selectedRooms = if (isSelected) {
                                selectedRooms - room.name
                            } else {
                                selectedRooms + room.name
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Save Button - Full width rounded
            Button(
                onClick = {
                    viewModel.setRooms(selectedRooms)
                    onNavigateToMain()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = OnPrimaryLight,
                    disabledContainerColor = SurfaceVariant,
                    disabledContentColor = TextTertiary
                ),
                enabled = selectedRooms.isNotEmpty(),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 4.dp
                )
            ) {
                Text(
                    text = if (selectedRooms.isEmpty()) "Select at least one room" else "Save",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun RoomChip(
    name: String,
    isSelected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        selectedColor
    } else {
        SurfaceElevated // Dark surface when unselected
    }

    val textColor = if (isSelected) OnPrimaryLight else TextSecondary

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            color = textColor,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
            )
        )
    }
}