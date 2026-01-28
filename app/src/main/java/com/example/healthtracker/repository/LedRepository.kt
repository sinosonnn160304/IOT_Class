package com.example.healthtracker.repository

import android.util.Log
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.model.Room
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class FirebaseLightRepository {

    private val db = FirebaseDatabase.getInstance().reference
    private var lightsListener: ValueEventListener? = null
    private var roomsListener: ValueEventListener? = null

    /* ===== ROOMS ===== */
    fun setRooms(rooms: Set<String>) {
        // Warning: This replaces all rooms. In a real app, you might want to merge/update.
        db.child("rooms").removeValue()
        rooms.forEach {
            val id = db.child("rooms").push().key!!
            db.child("rooms").child(id).setValue(Room(id, it))
                .addOnSuccessListener {
                    Log.d("FirebaseRepo", "Room added: $it")
                }
        }
    }

    fun observeRooms(onChange: (List<Room>) -> Unit) {
        // Remove existing listener if any
        roomsListener?.let {
            db.child("rooms").removeEventListener(it)
        }

        roomsListener = db.child("rooms")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(Room::class.java)?.copy(id = it.key ?: "")
                    }
                    Log.d("FirebaseRepo", "Rooms updated: ${list.size} rooms")
                    onChange(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseRepo", "Database error: ${error.message}")
                }
            })
    }

    /* ===== LIGHTS ===== */
    fun observeLights(onChange: (List<LightDevice>) -> Unit) {
        // Remove existing listener if any
        lightsListener?.let {
            db.child("lights").removeEventListener(it)
        }

        lightsListener = db.child("lights")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val list = snapshot.children.mapNotNull {
                        it.getValue(LightDevice::class.java)
                            ?.copy(id = it.key ?: "")
                    }
                    Log.d("FirebaseRepo", "Lights updated: ${list.size} devices")
                    onChange(list)
                }

                override fun onCancelled(error: DatabaseError) {
                    Log.e("FirebaseRepo", "Database error: ${error.message}")
                }
            })
    }

    fun addLight(name: String, roomId: String) {
        val id = db.child("lights").push().key!!
        val light = LightDevice(
            id = id,
            roomId = roomId,
            name = name,
            comPort = "COM3" // Default COM port
        )
        db.child("lights").child(id).setValue(light)
            .addOnSuccessListener {
                Log.d("FirebaseRepo", "Light added: $name")
            }
    }

    fun updateLight(light: LightDevice) {
        Log.d("FirebaseRepo", "Updating light: ${light.name}, isOn: ${light.isOn}")
        db.child("lights").child(light.id).setValue(light)
            .addOnSuccessListener {
                Log.d("FirebaseRepo", "Light updated successfully: ${light.name} (isOn: ${light.isOn}, COM: ${light.comPort})")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseRepo", "Failed to update light: ${e.message}")
            }
    }

    fun deleteLight(lightId: String) {
        db.child("lights").child(lightId).removeValue()
            .addOnSuccessListener {
                Log.d("FirebaseRepo", "Light deleted: $lightId")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseRepo", "Failed to delete light: ${e.message}")
            }
    }

    // Clean up listener
    fun cleanup() {
        lightsListener?.let {
            db.child("lights").removeEventListener(it)
            lightsListener = null
        }
        roomsListener?.let {
            db.child("rooms").removeEventListener(it)
            roomsListener = null
        }
    }
}