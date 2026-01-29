package com.example.healthtracker.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Material 3 Shapes for Smart LED App
 * Consistent rounded corners: 20-28dp
 */
val Shapes = Shapes(
    // Small components (chips, small buttons)
    small = RoundedCornerShape(12.dp),
    
    // Medium components (cards, dialogs)
    medium = RoundedCornerShape(20.dp),
    
    // Large components (bottom sheets, large cards)
    large = RoundedCornerShape(28.dp),
    
    // Extra small (color dots, indicators)
    extraSmall = RoundedCornerShape(8.dp),
    
    // Extra large (full screen modals)
    extraLarge = RoundedCornerShape(32.dp)
)
