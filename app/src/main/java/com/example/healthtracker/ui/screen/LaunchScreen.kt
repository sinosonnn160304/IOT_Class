package com.example.healthtracker.ui.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.healthtracker.R
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay

@SuppressLint("CustomSplashScreen", "ConfigurationScreenWidthHeight")
@Composable
fun LaunchScreen(
    onNavigateToSplash: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val currentUser = FirebaseAuth.getInstance().currentUser

    // Delay then navigate
    LaunchedEffect(Unit) {
        delay(2000)

        if (currentUser != null) {
            // Already logged in -> go to Main
            onNavigateToMain()
        } else {
            // Not logged in -> go to Splash
            onNavigateToSplash()
        }
    }

    // Logo
    // Background is handled globally by AppBackground in MainActivity
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.app_logo),
            contentDescription = "App Logo",
            modifier = Modifier
                .size((screenHeight * 0.30f))
                .clip(CircleShape)
        )
    }
}