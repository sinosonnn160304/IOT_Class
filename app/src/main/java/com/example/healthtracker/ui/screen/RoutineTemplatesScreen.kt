package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.healthtracker.ui.theme.*

data class RoutineTemplate(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val defaultColor: Color = PrimaryMint,
    val defaultBrightness: Float = 0.5f,
    val defaultIsOn: Boolean = true,
    val defaultHour: Int = 18,
    val defaultMinute: Int = 0
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineTemplatesScreen(
    roomId: String = "",
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (templateName: String, roomId: String) -> Unit
) {
    val templates = listOf(
        RoutineTemplate(
            "Morning wake-up",
            "Gradually brighten lights to wake you up naturally.",
            Icons.Default.WbSunny,
            defaultColor = AccentYellow,
            defaultBrightness = 0.8f,
            defaultHour = 7,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Bedtime wind-down",
            "Slowly dim the lights to prepare for sleep.",
            Icons.Default.Bedtime,
            defaultColor = AccentPurple,
            defaultBrightness = 0.2f,
            defaultHour = 22,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Party mode",
            "Set lights to cycle through colors for a festive atmosphere.",
            Icons.Default.Celebration,
            defaultColor = Color.Magenta,
            defaultBrightness = 1.0f,
            defaultHour = 20,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Cleaning mode",
            "Increase brightness to clearly see while cleaning.",
            Icons.Default.CleaningServices,
            defaultColor = Color.White,
            defaultBrightness = 1.0f,
            defaultHour = 10,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Meal preparation",
            "Brighten the kitchen lights to improve visibility while cooking.",
            Icons.Default.Restaurant,
            defaultColor = AccentYellow,
            defaultBrightness = 0.9f,
            defaultHour = 18,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Outdoor lighting",
            "Automatically turn on porch or garden lights at dusk.",
            Icons.Default.Lightbulb,
            defaultColor = AccentOrange,
            defaultBrightness = 0.7f,
            defaultHour = 19,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Movie night",
            "Dim the lights to create a theater-like atmosphere.",
            Icons.Default.Movie,
            defaultColor = AccentBlue,
            defaultBrightness = 0.1f,
            defaultHour = 20,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Dinner ambiance",
            "Create a cozy, soft light setting for dining.",
            Icons.Default.Dining,
            defaultColor = AccentOrange,
            defaultBrightness = 0.4f,
            defaultHour = 19,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Relaxation mode",
            "Switch to warm, dim lighting to create a calming environment.",
            Icons.Default.Spa,
            defaultColor = AccentPurple,
            defaultBrightness = 0.3f,
            defaultHour = 21,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Focus time",
            "Set bright, cool lighting to help you concentrate on work or study.",
            Icons.Default.Timer,
            defaultColor = AccentCyan,
            defaultBrightness = 0.85f,
            defaultHour = 9,
            defaultMinute = 0
        ),
        RoutineTemplate(
            "Night mode",
            "Turn off all lights for sleep.",
            Icons.Default.NightsStay,
            defaultColor = Color.Black,
            defaultBrightness = 0f,
            defaultIsOn = false,
            defaultHour = 23,
            defaultMinute = 0
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Choose a Template",
                        style = MaterialTheme.typography.headlineSmall,
                        color = OnSurfaceWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnSurfaceWhite)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Custom routine option
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToEdit("Custom Routine", roomId) },
                    colors = CardDefaults.cardColors(
                        containerColor = PrimaryMint.copy(alpha = 0.2f)
                    ),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(PrimaryMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = OnPrimaryDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "Create Custom Routine",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurfaceWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Start from scratch with your own settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceGray
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Or choose a template",
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurfaceGray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            items(templates) { template ->
                RoutineTemplateItem(template, onClick = { onNavigateToEdit(template.title, roomId) })
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun RoutineTemplateItem(template: RoutineTemplate, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = SurfaceVariantDark.copy(alpha = 0.6f)
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(template.defaultColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = template.icon,
                    contentDescription = null,
                    tint = template.defaultColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurfaceWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = template.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceGray
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = OnSurfaceGray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
