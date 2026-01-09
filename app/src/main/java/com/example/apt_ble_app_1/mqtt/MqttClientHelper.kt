package com.example.apt_ble_app_1.mqtt

import android.content.Context
import android.util.Log
import android.widget.Toast
import info.mqtt.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.*

class MqttClientHelper(context: Context) {

    companion object {
        const val TAG = "MqttClientHelper"
    }

    private val mqttAndroidClient: MqttAndroidClient
    private val serverUri = SOLACE_MQTT_HOST
    private val clientId: String = MqttClient.generateClientId()

    init {
        mqttAndroidClient = MqttAndroidClient(context, serverUri, clientId)
        mqttAndroidClient.setCallback(object : MqttCallbackExtended {
            override fun connectComplete(b: Boolean, s: String) {
                Log.d(TAG, "MQTT connection established.")
                if (b) {
                    Toast.makeText(context, "Connected to MQTT broker", Toast.LENGTH_SHORT).show()
                }
            }

            override fun connectionLost(throwable: Throwable) {
                Log.w(TAG, "Connection lost: ${throwable.message}")
                Toast.makeText(context, "Connection lost: ${throwable.message}", Toast.LENGTH_SHORT).show()
            }

            override fun messageArrived(topic: String, mqttMessage: MqttMessage) {
                Log.d(TAG, "Message arrived on topic $topic: ${mqttMessage.toString()}")
            }

            override fun deliveryComplete(iMqttDeliveryToken: IMqttDeliveryToken) {
                // Optionally handle delivery completion
            }
        })
        connect()
    }

    fun connect() {
        if (mqttAndroidClient.isConnected) {
            Log.d(TAG, "Already connected to $serverUri")
            return
        }

        val mqttConnectOptions = MqttConnectOptions().apply {
            isAutomaticReconnect = SOLACE_CONNECTION_RECONNECT
            isCleanSession = SOLACE_CONNECTION_CLEAN_SESSION
            userName = SOLACE_CLIENT_USER_NAME
            password = SOLACE_CLIENT_PASSWORD.toCharArray()
            connectionTimeout = SOLACE_CONNECTION_TIMEOUT
            keepAliveInterval = SOLACE_CONNECTION_KEEP_ALIVE_INTERVAL
        }

        try {
            mqttAndroidClient.connect(mqttConnectOptions, null, object : IMqttActionListener {
                override fun onSuccess(asyncActionToken: IMqttToken) {
                    Log.d(TAG, "Successfully connected to: $serverUri")
                    Toast.makeText(mqttAndroidClient.context, "Successfully connected to the broker", Toast.LENGTH_SHORT).show()
                }

                override fun onFailure(asyncActionToken: IMqttToken, exception: Throwable) {
                    Log.e(TAG, "Failed to connect to $serverUri: ${exception.message}")
                    Toast.makeText(mqttAndroidClient.context, "Failed to connect: ${exception.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } catch (ex: MqttException) {
            Log.e(TAG, "Error during MQTT connection: ${ex.message}")
            ex.printStackTrace()
        }
    }

    fun publishBluetoothData(data: String, topic: String = "Aproposdrive", qos: Int = 0) {
        if (!mqttAndroidClient.isConnected) {
            Log.e(TAG, "Cannot publish, MQTT client is not connected")
            return
        }

        try {
            val message = MqttMessage(data.toByteArray()).apply {
                this.qos = qos
            }
            mqttAndroidClient.publish(topic, message)
            Log.d(TAG, "Message published to topic `$topic`: $data")
        } catch (e: MqttException) {
            Log.e(TAG, "Error publishing to $topic: ${e.message}")
            e.printStackTrace()
            Toast.makeText(mqttAndroidClient.context, "Error publishing to $topic: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun isConnected(): Boolean {
        return mqttAndroidClient.isConnected
    }

    fun disconnect() {
        try {
            if (mqttAndroidClient.isConnected) {
                mqttAndroidClient.disconnect(null, object : IMqttActionListener {
                    override fun onSuccess(asyncActionToken: IMqttToken) {
                        Log.d(TAG, "Disconnected successfully from $serverUri")
                        Toast.makeText(mqttAndroidClient.context, "Disconnected from MQTT broker", Toast.LENGTH_SHORT).show()
                    }

                    override fun onFailure(asyncActionToken: IMqttToken, exception: Throwable) {
                        Log.e(TAG, "Failed to disconnect: ${exception.message}")
                        Toast.makeText(mqttAndroidClient.context, "Failed to disconnect: ${exception.message}", Toast.LENGTH_SHORT).show()
                    }
                })
            }
        } catch (e: MqttException) {
            Log.e(TAG, "Error during disconnect: ${e.message}")
            e.printStackTrace()
        } finally {
            mqttAndroidClient.unregisterResources()
        }
    }

    fun destroy() {
        disconnect()  // Disconnect before destroying
        mqttAndroidClient.unregisterResources()
    }
}
