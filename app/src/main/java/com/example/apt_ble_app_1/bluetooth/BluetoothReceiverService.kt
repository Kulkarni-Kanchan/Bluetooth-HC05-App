package com.example.apt_ble_app_1.bluetooth

import android.annotation.SuppressLint
import android.app.Service
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.util.Log
import java.io.IOException
import java.io.InputStream
import java.util.UUID
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import com.example.apt_ble_app_1.mqtt.MqttClientHelper


class BluetoothReceiverService : Service() {

    private lateinit var bluetoothAdapter: BluetoothAdapter
    private lateinit var bluetoothSocket: BluetoothSocket
    private lateinit var mqttClientHelper: MqttClientHelper
    private var deviceAddress: String? = null

    companion object {
        private val MY_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
        private const val TAG = "BluetoothReceiverService"
    }

    @SuppressLint("MissingPermission")
    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        deviceAddress = intent.getStringExtra("deviceAddress")

        if (deviceAddress != null) {
            bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
            if (bluetoothAdapter == null) {
                Log.e(TAG, "Bluetooth is not supported on this device.")
                stopSelf()
                return START_NOT_STICKY
            }

            // Check if Bluetooth is enabled
            if (!bluetoothAdapter.isEnabled) {
                Log.e(TAG, "Bluetooth is not enabled.")
                stopSelf()
                return START_NOT_STICKY
            }

            val device = bluetoothAdapter.getRemoteDevice(deviceAddress)
            Log.d(TAG, "Trying to connect to device: $deviceAddress")

            try {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(MY_UUID)
                bluetoothSocket.connect() // Attempt connection
                Log.d(TAG, "Bluetooth connection established to ${device.address}")

                // Initialize MQTT client helper
                mqttClientHelper = MqttClientHelper(applicationContext)

                // Start listening for data from the Bluetooth device
                listenForDataFromDevice()

            } catch (e: IOException) {
                Log.e(TAG, "Failed to connect to the Bluetooth device: ${e.message}", e)
                stopSelf()
            }
        } else {
            Log.e(TAG, "No device address provided.")
            stopSelf()
        }
        return START_STICKY
    }

    private fun listenForDataFromDevice() {
        try {
            val inputStream: InputStream = bluetoothSocket.inputStream
            val buffer = ByteArray(1024)
            var bytes: Int

            while (true) {
                bytes = try {
                    inputStream.read(buffer)
                } catch (e: IOException) {
                    Log.e(TAG, "Error reading data", e)
                    break
                }

                if (bytes > 0) {
                    val data = String(buffer, 0, bytes).trim()
                    Log.d(TAG, "Received data: $data") // Log received data
                    if (data.isNotEmpty()) {
                        sendDataToMqttBroker(data)
                    }
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Error reading from input stream", e)
        }
    }

    private fun sendDataToMqttBroker(data: String) {
        Log.d(TAG, "Attempting to send data to MQTT broker: $data")

        if (mqttClientHelper.isConnected()) {
            mqttClientHelper.publishBluetoothData(data)
            Log.d(TAG, "Data sent to MQTT broker: $data")
        } else {
            mqttClientHelper.connect()
            // Delay before attempting to publish again
            Handler(Looper.getMainLooper()).postDelayed({
                if (mqttClientHelper.isConnected()) {
                    mqttClientHelper.publishBluetoothData(data)
                    Log.d(TAG, "Data sent to MQTT broker after connecting: $data")
                } else {
                    Log.e(TAG, "MQTT client is still not connected.")
                }
            }, 1000)  // Delay for 1 second to give it time to connect
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            bluetoothSocket.close()
            Log.d(TAG, "Bluetooth socket closed.")
        } catch (e: IOException) {
            Log.e(TAG, "Error closing Bluetooth socket", e)
        }
    }
}
