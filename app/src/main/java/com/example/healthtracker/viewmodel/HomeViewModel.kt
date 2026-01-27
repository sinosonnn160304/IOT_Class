package com.example.healthtracker.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.ui.graphics.Color

data class LightDevice(
    val id: String,
    val name: String,
    val room: String,
    var isOn: Boolean = false,
    var brightness: Float = 0.8f,
    var color: Color = Color.Cyan
)

class HomeViewModel : ViewModel() {
    private val _selectedRooms = mutableStateListOf<String>("Living Room", "Bedroom", "Dining Room")
    val selectedRooms: List<String> = _selectedRooms

    private val _lights = mutableStateListOf<LightDevice>()
    val lights: List<LightDevice> = _lights

    fun addRoom(room: String) {
        if (!_selectedRooms.contains(room)) {
            _selectedRooms.add(room)
        }
    }

    fun removeRoom(room: String) {
        _selectedRooms.remove(room)
    }

    fun setRooms(rooms: Set<String>) {
        _selectedRooms.clear()
        _selectedRooms.addAll(rooms)
    }

    fun addLight(name: String, room: String) {
        _lights.add(
            LightDevice(
                id = java.util.UUID.randomUUID().toString(),
                name = name,
                room = room
            )
        )
    }

    fun updateLight(updatedLight: LightDevice) {
        val index = _lights.indexOfFirst { it.id == updatedLight.id }
        if (index != -1) {
            _lights[index] = updatedLight
        }
    }
}
