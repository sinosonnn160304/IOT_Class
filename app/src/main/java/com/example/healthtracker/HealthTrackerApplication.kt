package com.example.healthtracker

import android.app.Application
import android.util.Log
import com.example.healthtracker.model.RoutineData
import com.example.healthtracker.service.RoutineScheduler
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HealthTrackerApplication : Application() {

    companion object {
        lateinit var instance: HealthTrackerApplication
            private set
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        // Khởi tạo và lắng nghe routines để tự động schedule
        initializeRoutineScheduler()
    }

    private fun initializeRoutineScheduler() {
        val db = FirebaseDatabase.getInstance().reference

        db.child("routines").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val routines = snapshot.children.mapNotNull {
                    it.getValue(RoutineData::class.java)?.copy(id = it.key ?: "")
                }

                // Lên lịch lại tất cả routines
                RoutineScheduler.rescheduleAllRoutines(this@HealthTrackerApplication, routines)

                Log.d("HealthTrackerApp", "Rescheduled ${routines.size} routines")
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("HealthTrackerApp", "Failed to load routines: ${error.message}")
            }
        })
    }
}
