package com.example.apt_ble_app_1.mqtt

// Solace PubSub+ Broker Options

// Fill in your Solace Cloud PubSub+ Broker's 'MQTT Host' and 'Password' options.
// This information can be found under:
// https://console.solace.cloud/services/ -> <your-service> -> 'Connect' -> 'MQTT'
const val SOLACE_CLIENT_USER_NAME = "1"
const val SOLACE_CLIENT_PASSWORD = "1"
const val SOLACE_MQTT_HOST = "tcp://broker.hivemq.com:1883"

// Other options
const val SOLACE_CONNECTION_TIMEOUT = 30
const val SOLACE_CONNECTION_KEEP_ALIVE_INTERVAL = 180
const val SOLACE_CONNECTION_CLEAN_SESSION = true
const val SOLACE_CONNECTION_RECONNECT = true