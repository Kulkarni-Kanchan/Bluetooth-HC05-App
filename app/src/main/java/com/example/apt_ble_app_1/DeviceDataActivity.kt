package com.example.apt_ble_app_1

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.apt_ble_app_1.mqtt.MqttClientHelper
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class DeviceDataActivity : AppCompatActivity() {

    private lateinit var deviceName: String
    private lateinit var deviceAddress: String
    private lateinit var txtReceivedData: TextView
    private lateinit var editTextData: EditText
    private lateinit var sendButton: Button
    private lateinit var disconnectButton: Button

    private var bluetoothSocket: BluetoothSocket? = null
    private val deviceUUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    private lateinit var mqttClient: MqttClientHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_device_data)

        txtReceivedData = findViewById(R.id.txtReceivedData)
        editTextData = findViewById(R.id.editTextData)
        sendButton = findViewById(R.id.sendButton)
        disconnectButton = findViewById(R.id.disconnectButton)

        deviceName = intent.getStringExtra("deviceName")!!
        deviceAddress = intent.getStringExtra("deviceAddress")!!

        val device = BluetoothAdapter.getDefaultAdapter().getRemoteDevice(deviceAddress)

        // Initialize MQTT client
        mqttClient = MqttClientHelper(this)

        // Check and request BLUETOOTH_CONNECT permission
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestBluetoothConnectPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
            return
        }

        // Check and request BLUETOOTH_SCAN permission if needed (for scanning)
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_SCAN
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestBluetoothScanPermissionLauncher.launch(Manifest.permission.BLUETOOTH_SCAN)
            return
        }

        bluetoothSocket = device.createInsecureRfcommSocketToServiceRecord(deviceUUID)

        sendButton.setOnClickListener {
            val dataToSend = editTextData.text.toString()
            sendDataToDevice(dataToSend)
        }

        disconnectButton.setOnClickListener {
            disconnectDevice()
            mqttClient.disconnect()
        }

        connectToDevice()
    }

    @SuppressLint("MissingPermission")
    private fun connectToDevice() {
        Thread {
            try {
                bluetoothSocket?.connect()
                runOnUiThread {
                    Toast.makeText(this, "Connected to $deviceName", Toast.LENGTH_SHORT).show()
                    receiveData()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Failed to connect to $deviceName", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun sendDataToDevice(data: String) {
        Thread {
            try {
                val outputStream: OutputStream = bluetoothSocket!!.outputStream
                outputStream.write(data.toByteArray())
                runOnUiThread {
                    editTextData.setText("")
                    Toast.makeText(this, "Data Sent", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Failed to send data", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun receiveData() {
        Thread {
            try {
                val inputStream: InputStream = bluetoothSocket!!.inputStream
                val buffer = ByteArray(1024)
                var bytes: Int
                while (true) {
                    bytes = inputStream.read(buffer)
                    val receivedData = String(buffer, 0, bytes)
                    runOnUiThread {
                        txtReceivedData.text = "Received Data: $receivedData"
                    }
                    // Check if network is available and MQTT client is connected before publishing
                    if (isNetworkAvailable(this) && mqttClient.isConnected()) {
                        mqttClient.publishBluetoothData(receivedData)
                    } else {
                        runOnUiThread {
                            Toast.makeText(this, "Network or MQTT connection not available. Cannot publish data.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "Failed to receive data", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }

    private fun disconnectDevice() {
        try {
            bluetoothSocket?.close()
            Toast.makeText(this, "Disconnected", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Failed to disconnect", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            bluetoothSocket?.close()
            mqttClient.destroy()
        } catch (e: Exception) {
            // Ignore errors during cleanup
        }
    }

    // Permission request launcher for BLUETOOTH_CONNECT



    private val requestBluetoothConnectPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            connectToDevice()
        } else {
            Toast.makeText(this, "Permission denied. Cannot connect to device.", Toast.LENGTH_SHORT).show()
        }
    }

    // Permission request launcher for BLUETOOTH_SCAN

    private val requestBluetoothScanPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()) { isGranted ->
        if (isGranted) {
            connectToDevice()
        } else {
            Toast.makeText(this, "Permission denied. Cannot scan for devices.", Toast.LENGTH_SHORT).show()
        }
    }

    // Check if network is available
    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork = connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            else -> false
        }
    }
}
