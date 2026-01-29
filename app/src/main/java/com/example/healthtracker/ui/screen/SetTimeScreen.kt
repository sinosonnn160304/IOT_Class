package com.example.healthtracker.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.*

import com.example.healthtracker.ui.component.SmartLightBottomBar
import com.example.healthtracker.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetTimeScreen(
    lightId: String,
    viewModel: com.example.healthtracker.viewmodel.HomeViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToLoop: () -> Unit
) {
    val light = viewModel.lights.find { it.id == lightId }
    var currentTime by remember { mutableStateOf(Calendar.getInstance()) }
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    val dateFormat = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault())

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = Calendar.getInstance()
            kotlinx.coroutines.delay(1000)
        }
    }

    Scaffold(
        containerColor = Color.Transparent, // Transparent to show global AppBackground
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            SmartLightBottomBar(
                currentRoute = "set_time",
                onNavigateToHome = onNavigateToHome,
                onNavigateToSchedule = onNavigateToSchedule,
                onNavigateToLoop = onNavigateToLoop,
                onNavigateToSetTime = { /* Already here */ }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = OnSurfaceWhite)
                }
                Text(
                    text = "Set Device Time",
                    style = MaterialTheme.typography.headlineSmall,
                    color = OnSurfaceWhite,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            if (light != null) {
                Text(
                    text = "Device: ${light.name}",
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentCyan
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Clock Display
            ElevatedCard(
                modifier = Modifier
                    .size(280.dp)
                    .padding(16.dp),
                shape = CircleShape,
                colors = CardDefaults.elevatedCardColors(containerColor = SurfaceVariantDark),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = timeFormat.format(currentTime.time),
                            style = MaterialTheme.typography.displayMedium,
                            color = OnSurfaceWhite
                        )
                        Text(
                            text = "Current System Time",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            Text(
                text = dateFormat.format(currentTime.time),
                style = MaterialTheme.typography.titleLarge,
                color = AccentCyan
            )

            Spacer(modifier = Modifier.weight(1f))

            // Sync Button
            Button(
                onClick = {
                    if (light != null) {
                        viewModel.updateLight(light.copy(lastSyncTime = System.currentTimeMillis()))
                        scope.launch {
                            snackbarHostState.showSnackbar("Time synchronized with ${light.name}")
                        }
                    } else {
                        scope.launch {
                            snackbarHostState.showSnackbar("No device selected to sync")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryMint,
                    contentColor = OnPrimaryDark
                )
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    "Sync with Device",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                "This will synchronize the LED controller's internal clock with your phone's time.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceGray,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
