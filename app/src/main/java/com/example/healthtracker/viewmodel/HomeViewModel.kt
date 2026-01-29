package com.example.healthtracker.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.repository.FirebaseLightRepository
import androidx.compose.runtime.*
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repo = FirebaseLightRepository()

    var rooms by mutableStateOf(listOf<com.example.healthtracker.model.Room>())
        private set

    var lights by mutableStateOf(listOf<LightDevice>())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    init {
        loadLights()
        loadRooms()
    }

    private fun loadLights() {
        isLoading = true
        error = null

        repo.observeLights { lightsList ->
            lights = lightsList
            isLoading = false
            error = null
        }
    }

    private fun loadRooms() {
        repo.observeRooms { roomsList ->
            rooms = roomsList
        }
    }

    fun setRooms(rooms: Set<String>) {
        viewModelScope.launch {
            try {
                isLoading = true
                repo.setRooms(rooms)
                // We rely on observeRooms to update the UI state
                error = null
            } catch (e: Exception) {
                error = "Failed to save rooms: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun addLight(name: String, roomId: String) {
        viewModelScope.launch {
            try {
                repo.addLight(name, roomId)
                error = null
            } catch (e: Exception) {
                error = "Failed to add light: ${e.message}"
            }
        }
    }

    fun updateLight(light: LightDevice) {
        // Quy tắc: Nếu thiết bị tắt, isLooping phải là false
        val updatedLight = if (!light.isOn && light.isLooping) {
            light.copy(isLooping = false)
        } else {
            light
        }

        viewModelScope.launch {
            try {
                // Optimistic update can be done here if needed
                repo.updateLight(updatedLight)
                error = null
            } catch (e: Exception) {
                error = "Failed to update light: ${e.message}"
            }
        }
    }

    fun deleteLight(lightId: String) {
        viewModelScope.launch {
            try {
                repo.deleteLight(lightId)
                error = null
            } catch (e: Exception) {
                error = "Failed to delete light: ${e.message}"
            }
        }
    }

    fun clearError() {
        error = null
    }
}