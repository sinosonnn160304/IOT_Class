package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.healthtracker.ui.theme.*

data class RoutineTemplate(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRoutineScreen(
    onNavigateBack: () -> Unit
) {
    val templates = listOf(
        RoutineTemplate("Bedtime wind-down", "Slowly dim the lights to prepare for sleep.", Icons.Default.Bedtime),
        RoutineTemplate("Party mode", "Set lights to cycle through colors for a festive atmosphere.", Icons.Default.Celebration),
        RoutineTemplate("Cleaning mode", "Increase brightness to clearly see while cleaning.", Icons.Default.CleaningServices),
        RoutineTemplate("Meal preparation", "Brighten the kitchen lights to improve visibility while cooking.", Icons.Default.Restaurant),
        RoutineTemplate("Outdoor lighting", "Automatically turn on porch or garden lights at dusk.", Icons.Default.Lightbulb),
        RoutineTemplate("Movie night", "Dim the lights to create a theater-like atmosphere.", Icons.Default.Movie),
        RoutineTemplate("Dinner ambiance", "Create a cozy, soft light setting for dining.", Icons.Default.Dining),
        RoutineTemplate("Relaxation mode", "Switch to warm, dim lighting to create a calming environment for relaxation or meditation.", Icons.Default.Spa),
        RoutineTemplate("Focus time", "Set bright, cool lighting to help you concentrate on work or study.", Icons.Default.Timer)
    )

    Scaffold(
        containerColor = Color.Transparent, // Transparent to show global AppBackground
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent // Transparent to blend with gradient
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(templates) { template ->
                    RoutineTemplateCard(template)
                }
            }
        }
    }
}

@Composable
fun RoutineTemplateCard(template: RoutineTemplate) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* Handle selection */ },
        colors = CardDefaults.elevatedCardColors(
            containerColor = SurfaceVariantDark
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(PrimaryMint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = template.icon,
                    contentDescription = null,
                    tint = PrimaryMint,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurfaceWhite
                )
                Text(
                    text = template.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceGray
                )
            }
        }
    }
}
