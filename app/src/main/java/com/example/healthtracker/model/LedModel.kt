// File: model/LedModels.kt
package com.example.healthtracker.model

data class Room(
    val id: String = "",
    val name: String = "",
    val devices: List<String> = emptyList()
)

data class LightDevice(
    val id: String = "",
    val roomId: String = "",
    val name: String = "LED",
    @get:com.google.firebase.database.PropertyName("isOn")
    val isOn: Boolean = false,
    val brightness: Float = 0.5f,   // 0..1
    val color: LedColor = LedColor(255, 255, 255),
    val comPort: String = "COM3",
    val lastSyncTime: Long = 0L,
    
    // Color Loop fields
    val isLooping: Boolean = false,
    val loopSpeed: Float = 5f,  // seconds between color changes
    val activeSequenceId: Int = -1,
    val colorSequences: List<ColorSequenceData> = emptyList(),
    
    // Schedule fields
    val schedules: List<ScheduleData> = emptyList()
)

data class LedColor(
    val r: Int = 255,
    val g: Int = 255,
    val b: Int = 255
) {
    fun toComposeColor(): androidx.compose.ui.graphics.Color {
        return androidx.compose.ui.graphics.Color(r, g, b)
    }
}

// Color sequence for loop functionality
data class ColorSequenceData(
    val id: Int = 0,
    val name: String = "",
    val colors: List<ColorData> = emptyList()
)

data class ColorData(
    val r: Int = 255,
    val g: Int = 255,
    val b: Int = 255
) {
    fun toComposeColor(): androidx.compose.ui.graphics.Color {
        return androidx.compose.ui.graphics.Color(r, g, b)
    }
    
    fun toLedColor(): LedColor {
        return LedColor(r, g, b)
    }
}

// Schedule for automated control
data class ScheduleData(
    val id: String = "",
    val deviceId: String = "",
    val hour: Int = 18,
    val minute: Int = 0,
    val isOn: Boolean = true,
    val enabled: Boolean = true,
    val brightness: Float = 1.0f,
    val color: ColorData? = null,
    val repeatDays: List<Int> = listOf(0, 1, 2, 3, 4, 5, 6) // 0=Sunday, 6=Saturday
)

// Legacy Schedule for backward compatibility
data class Schedule(
    val id: String = "",
    val deviceId: String = "",
    val hour: Int = 18,
    val minute: Int = 0,
    val isOn: Boolean = true
)
