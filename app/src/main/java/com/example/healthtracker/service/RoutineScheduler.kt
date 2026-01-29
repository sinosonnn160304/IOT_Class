package com.example.healthtracker.service

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.healthtracker.model.LedColor
import com.example.healthtracker.model.LightDevice
import com.example.healthtracker.model.RoutineData
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * RoutineScheduler - Quản lý việc lên lịch và thực thi routines tự động
 */
object RoutineScheduler {

    private const val TAG = "RoutineScheduler"
    private const val ROUTINE_WORK_TAG = "routine_work"

    /**
     * Lên lịch cho một routine
     */
    fun scheduleRoutine(context: Context, routine: RoutineData) {
        if (!routine.isEnabled) {
            cancelRoutine(context, routine.id)
            return
        }

        val workManager = WorkManager.getInstance(context)

        // Tính toán delay đến lần chạy tiếp theo
        val initialDelay = calculateInitialDelay(routine.hour, routine.minute, routine.repeatDays)

        if (initialDelay < 0) {
            Log.d(TAG, "No valid schedule for routine: ${routine.title}")
            return
        }

        // Tạo input data
        val inputData = Data.Builder()
            .putString("routine_id", routine.id)
            .putString("routine_title", routine.title)
            .putBoolean("is_on", routine.isOn)
            .putFloat("brightness", routine.brightness)
            .putInt("color_r", routine.color.r)
            .putInt("color_g", routine.color.g)
            .putInt("color_b", routine.color.b)
            .putString("target_device_ids", routine.targetDeviceIds.joinToString(","))
            .build()

        // Tạo OneTimeWorkRequest với delay
        val workRequest = OneTimeWorkRequestBuilder<RoutineWorker>()
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setInputData(inputData)
            .addTag(ROUTINE_WORK_TAG)
            .addTag("routine_${routine.id}")
            .build()

        // Enqueue work - replace any existing work for this routine
        workManager.enqueueUniqueWork(
            "routine_${routine.id}",
            ExistingWorkPolicy.REPLACE,
            workRequest
        )

        Log.d(TAG, "Scheduled routine '${routine.title}' to run in ${initialDelay / 1000 / 60} minutes")
    }

    /**
     * Hủy lịch của một routine
     */
    fun cancelRoutine(context: Context, routineId: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork("routine_$routineId")
        Log.d(TAG, "Cancelled routine: $routineId")
    }

    /**
     * Lên lịch lại tất cả routines
     */
    fun rescheduleAllRoutines(context: Context, routines: List<RoutineData>) {
        val workManager = WorkManager.getInstance(context)

        // Hủy tất cả routine works cũ
        workManager.cancelAllWorkByTag(ROUTINE_WORK_TAG)

        // Lên lịch lại từng routine
        routines.filter { it.isEnabled }.forEach { routine ->
            scheduleRoutine(context, routine)
        }

        Log.d(TAG, "Rescheduled ${routines.count { it.isEnabled }} routines")
    }

    /**
     * Tính toán delay đến lần chạy tiếp theo
     */
    private fun calculateInitialDelay(hour: Int, minute: Int, repeatDays: List<Int>): Long {
        if (repeatDays.isEmpty()) return -1

        val now = Calendar.getInstance()
        val targetTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Tìm ngày tiếp theo phù hợp
        for (i in 0..7) {
            val checkTime = targetTime.clone() as Calendar
            checkTime.add(Calendar.DAY_OF_YEAR, i)

            val dayOfWeek = checkTime.get(Calendar.DAY_OF_WEEK) - 1 // Convert to 0-6 (Sun-Sat)

            if (dayOfWeek in repeatDays) {
                // Nếu là hôm nay và đã qua giờ, bỏ qua
                if (i == 0 && checkTime.before(now)) {
                    continue
                }

                val delay = checkTime.timeInMillis - now.timeInMillis
                if (delay > 0) {
                    return delay
                }
            }
        }

        return -1
    }
}

/**
 * Worker thực thi routine
 */
class RoutineWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private val db = FirebaseDatabase.getInstance().reference

    override suspend fun doWork(): Result {
        val routineId = inputData.getString("routine_id") ?: return Result.failure()
        val routineTitle = inputData.getString("routine_title") ?: "Unknown"
        val isOn = inputData.getBoolean("is_on", true)
        val brightness = inputData.getFloat("brightness", 0.5f)
        val colorR = inputData.getInt("color_r", 255)
        val colorG = inputData.getInt("color_g", 255)
        val colorB = inputData.getInt("color_b", 255)
        val targetDeviceIdsString = inputData.getString("target_device_ids") ?: ""
        val targetDeviceIds = if (targetDeviceIdsString.isNotEmpty()) {
            targetDeviceIdsString.split(",")
        } else {
            emptyList()
        }

        Log.d("RoutineWorker", "Executing routine: $routineTitle")

        return try {
            // Lấy danh sách lights từ Firebase và update
            db.child("lights").get().addOnSuccessListener { snapshot ->
                val lights = snapshot.children.mapNotNull { child ->
                    child.getValue(LightDevice::class.java)?.copy(id = child.key ?: "")
                }

                // Xác định lights cần update
                val targetLights = if (targetDeviceIds.isEmpty()) {
                    lights
                } else {
                    lights.filter { it.id in targetDeviceIds }
                }

                // Update từng light
                targetLights.forEach { light ->
                    val updatedLight = light.copy(
                        isOn = isOn,
                        brightness = brightness,
                        color = LedColor(colorR, colorG, colorB)
                    )
                    db.child("lights").child(light.id).setValue(updatedLight)
                }

                Log.d("RoutineWorker", "Updated ${targetLights.size} lights for routine: $routineTitle")
            }

            // Lên lịch lại cho lần chạy tiếp theo
            rescheduleRoutine(routineId)

            Result.success()
        } catch (e: Exception) {
            Log.e("RoutineWorker", "Error executing routine: ${e.message}")
            Result.retry()
        }
    }

    private fun rescheduleRoutine(routineId: String) {
        // Lấy routine từ Firebase và lên lịch lại
        db.child("routines").child(routineId).get().addOnSuccessListener { snapshot ->
            val routine = snapshot.getValue(RoutineData::class.java)?.copy(id = routineId)
            if (routine != null && routine.isEnabled) {
                RoutineScheduler.scheduleRoutine(applicationContext, routine)
            }
        }
    }
}
