package com.example.apt_ble_app_1

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity


class MainActivity : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val connectDevicesButton: Button = findViewById(R.id.connectdevices)
        val clickableText: TextView = findViewById(R.id.clickableText)

        connectDevicesButton.setOnClickListener {
            // Start DeviceListActivity when the button is clicked
            val intent = Intent(this, DeviceListActivity::class.java)
            startActivity(intent)
        }

        clickableText.setOnClickListener {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("http://www.aproposdrive.com"))
            startActivity(browserIntent)
        }
    }
}
