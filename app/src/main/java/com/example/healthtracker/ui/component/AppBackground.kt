package com.example.healthtracker.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import com.example.healthtracker.ui.theme.BackgroundGradientBottom
import com.example.healthtracker.ui.theme.BackgroundGradientMid
import com.example.healthtracker.ui.theme.BackgroundGradientTop

/**
 * Premium Smart Home Background
 * Soft blue-gray gradient - bright, airy, and luxurious
 */
@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BackgroundGradientTop,
                        BackgroundGradientMid,
                        BackgroundGradientBottom
                    )
                )
            )
    ) {
        content()
    }
}
