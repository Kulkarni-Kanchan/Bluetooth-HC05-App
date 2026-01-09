package com.example.apt_ble_app_1.mqtt

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.apt_ble_app_1.R
import com.example.apt_ble_app_1.databinding.ActivityMqttBinding

import com.google.android.material.snackbar.Snackbar

class ActivityMqtt : AppCompatActivity() {

    private lateinit var binding: ActivityMqttBinding
    private var mqttClient: MqttClientHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMqttBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        // Enabling scrolling for the message text view
        binding.textViewMsgPayload.movementMethod = ScrollingMovementMethod()
        binding.textViewNumMsgs.text = "0"

        mqttClient = MqttClientHelper(this)

        binding.btnPub.setOnClickListener { handlePublish(it) }
    }

    private fun handlePublish(view: View) {
        val topic = binding.editTextPubTopic.text.toString().trim()
        val payload = binding.editTextMsgPayload.text.toString()

        if (topic.isNotEmpty() && payload.isNotEmpty()) {
            if (mqttClient?.isConnected() == true) {
                try {
                    mqttClient?.publishBluetoothData(payload, topic)
                    Snackbar.make(view, "Published to topic '$topic'", Snackbar.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Snackbar.make(view, "Error while publishing: ${e.message}", Snackbar.LENGTH_SHORT).show()
                }
            } else {
                Snackbar.make(view, "MQTT client not connected. Cannot publish.", Snackbar.LENGTH_SHORT).show()
                // Attempt to connect if not connected
                mqttClient?.connect()
                Snackbar.make(view, "Attempting to reconnect to MQTT broker...", Snackbar.LENGTH_SHORT).show()
            }
        } else {
            Snackbar.make(view, "Topic or Payload is empty!", Snackbar.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        mqttClient?.destroy()  // Properly clean up MQTT client
        super.onDestroy()
    }
}
