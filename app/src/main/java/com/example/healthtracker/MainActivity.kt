package com.example.healthtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.healthtracker.ui.navigation.AppNavHost
import com.example.healthtracker.ui.theme.SmartLedTheme
import com.example.healthtracker.viewmodel.*
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import android.util.Log

// Import cho USB Serial
import android.hardware.usb.UsbManager
import com.hoho.android.usbserial.driver.UsbSerialDriver
import com.hoho.android.usbserial.driver.UsbSerialPort
import com.hoho.android.usbserial.driver.UsbSerialProber
import com.example.healthtracker.model.LightDevice

class MainActivity : ComponentActivity() {

    private var usbPort: UsbSerialPort? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kết nối Arduino khi app khởi động
        connectArduino()

        setContent {
            SmartLedTheme {
                val navController = rememberNavController()
                val loginViewModel: LoginViewModel = viewModel()

                // Network state
                val networkMonitor = remember { NetworkMonitor(this) }
                val isConnected by networkMonitor.isConnected.collectAsState()

                com.example.healthtracker.ui.component.AppBackground {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AppNavHost(
                            navController = navController,
                            loginViewModel = loginViewModel
                        )
                    }
                }
            }
        }
    }

    private fun connectArduino() {
        try {
            val manager = getSystemService(Context.USB_SERVICE) as UsbManager
            val drivers = UsbSerialProber.getDefaultProber().findAllDrivers(manager)

            if (drivers.isNotEmpty()) {
                val driver = drivers[0]
                val connection = manager.openDevice(driver.device)

                connection?.let {
                    usbPort = driver.ports[0]
                    usbPort?.open(it)
                    usbPort?.setParameters(9600, 8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE)
                    Log.d("Arduino", "Connected successfully!")
                }
            } else {
                Log.w("Arduino", "No USB devices found")
            }
        } catch (e: Exception) {
            Log.e("Arduino", "Connection error: ${e.message}")
            e.printStackTrace()
        }
    }

    // Hàm gửi chuỗi raw đến Arduino
    fun sendToArduino(data: String) {
        try {
            usbPort?.write(data.toByteArray(), 1000)
            Log.d("Arduino", "Sent: $data")
        } catch (e: Exception) {
            Log.e("Arduino", "Send error: ${e.message}")
            e.printStackTrace()
        }
    }

    // Hàm gửi lệnh điều khiển LED dựa trên LightDevice
    fun sendLightCommand(light: LightDevice) {
        try {
            val command = if (light.isOn) {
                // Tính brightness từ 0.0-1.0 sang 0-255
                val brightnessValue = (light.brightness * 255).toInt().coerceIn(0, 255)

                // Format: RGB,R,G,B,brightness
                "RGB,${light.color.r},${light.color.g},${light.color.b},$brightnessValue\n"
            } else {
                "OFF\n"
            }

            sendToArduino(command)
            Log.d("Arduino", "Light command sent: $command for ${light.name}")
        } catch (e: Exception) {
            Log.e("Arduino", "Error sending light command: ${e.message}")
            e.printStackTrace()
        }
    }

    // Hàm bật LED
    fun turnOnLight(light: LightDevice) {
        sendToArduino("ON\n")
        Log.d("Arduino", "LED turned ON")
    }

    // Hàm tắt LED
    fun turnOffLight() {
        sendToArduino("OFF\n")
        Log.d("Arduino", "LED turned OFF")
    }

    // Hàm đổi màu LED
    fun setLightColor(r: Int, g: Int, b: Int, brightness: Float = 1.0f) {
        val brightnessValue = (brightness * 255).toInt().coerceIn(0, 255)
        val command = "RGB,$r,$g,$b,$brightnessValue\n"
        sendToArduino(command)
        Log.d("Arduino", "Color set: R=$r, G=$g, B=$b, Brightness=$brightnessValue")
    }

    // Hàm chỉ đổi độ sáng
    fun setBrightness(brightness: Float) {
        val brightnessValue = (brightness * 255).toInt().coerceIn(0, 255)
        val command = "BRIGHTNESS,$brightnessValue\n"
        sendToArduino(command)
        Log.d("Arduino", "Brightness set: $brightnessValue")
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            usbPort?.close()
            Log.d("Arduino", "USB connection closed")
        } catch (e: Exception) {
            Log.e("Arduino", "Error closing connection: ${e.message}")
            e.printStackTrace()
        }
    }

    companion object {
        private var instance: MainActivity? = null

        fun getInstance(): MainActivity? = instance
    }

    init {
        instance = this
    }
}

// ====================== Network Monitor ======================
class NetworkMonitor(context: Context) {
    private val _isConnected = MutableStateFlow(true)
    val isConnected: StateFlow<Boolean> = _isConnected

    init {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isConnected.value = true
            }

            override fun onLost(network: Network) {
                _isConnected.value = false
            }
        }

        val request = android.net.NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        connectivityManager.registerNetworkCallback(request, callback)

        // Check initial state
        val activeNetwork = connectivityManager.activeNetwork
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
        _isConnected.value =
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
    }
}