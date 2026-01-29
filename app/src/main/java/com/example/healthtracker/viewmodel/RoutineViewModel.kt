package com.example.healthtracker.viewmodel

import android.util.Log
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.model.RoutineData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.launch

class RoutineViewModel : ViewModel() {

    private val db = FirebaseDatabase.getInstance().reference
    private var routinesListener: ValueEventListener? = null

    var routines by mutableStateOf(listOf<RoutineData>())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // For editing a routine
    var editingRoutine by mutableStateOf<RoutineData?>(null)

    init {
        observeRoutines()
    }

    private fun observeRoutines() {
        routinesListener?.let {
            db.child("routines").removeEventListener(it)
        }

        isLoading = true

        routinesListener = db.child("routines")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(RoutineData::class.java)?.copy(id = it.key ?: "")
                    }.sortedByDescending { it.createdAt }
                    Log.d("RoutineViewModel", "Routines updated: ${list.size} routines")
                    routines = list
                    isLoading = false
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("RoutineViewModel", "Database error: ${error.message}")
                    this@RoutineViewModel.error = error.message
                    isLoading = false
                }
            })
    }

    fun createRoutine(routine: RoutineData, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                val id = db.child("routines").push().key!!
                val newRoutine = routine.copy(id = id, createdAt = System.currentTimeMillis())
                db.child("routines").child(id).setValue(newRoutine)
                    .addOnSuccessListener {
                        Log.d("RoutineViewModel", "Routine created: ${routine.title}")
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        error = "Failed to create routine: ${e.message}"
                    }
            } catch (e: Exception) {
                error = "Failed to create routine: ${e.message}"
            }
        }
    }

    fun updateRoutine(routine: RoutineData, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                db.child("routines").child(routine.id).setValue(routine)
                    .addOnSuccessListener {
                        Log.d("RoutineViewModel", "Routine updated: ${routine.title}")
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        error = "Failed to update routine: ${e.message}"
                    }
            } catch (e: Exception) {
                error = "Failed to update routine: ${e.message}"
            }
        }
    }

    fun toggleRoutineEnabled(routine: RoutineData) {
        val updated = routine.copy(isEnabled = !routine.isEnabled)
        updateRoutine(updated)
    }

    fun deleteRoutine(routineId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                db.child("routines").child(routineId).removeValue()
                    .addOnSuccessListener {
                        Log.d("RoutineViewModel", "Routine deleted: $routineId")
                        onSuccess()
                    }
                    .addOnFailureListener { e ->
                        error = "Failed to delete routine: ${e.message}"
                    }
            } catch (e: Exception) {
                error = "Failed to delete routine: ${e.message}"
            }
        }
    }

    fun executeRoutine(routine: RoutineData, lights: List<LightDevice>, homeViewModel: HomeViewModel) {
        // Apply routine settings to all target devices
        val targetLights = if (routine.targetDeviceIds.isEmpty()) {
            lights // Apply to all lights
        } else {
            lights.filter { it.id in routine.targetDeviceIds }
        }

        targetLights.forEach { light ->
            val updatedLight = light.copy(
                isOn = routine.isOn,
                brightness = routine.brightness,
                color = routine.color
            )
            homeViewModel.updateLight(updatedLight)
        }
    }

    fun clearError() {
        error = null
    }

    override fun onCleared() {
        super.onCleared()
        routinesListener?.let {
            db.child("routines").removeEventListener(it)
        }
    }
}
