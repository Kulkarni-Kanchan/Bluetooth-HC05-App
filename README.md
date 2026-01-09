# 📡 Bluetooth IoT Bridge App

**Android Kotlin application** that connects to Classic Bluetooth devices (HC-05 / HM-10), reads sensor data, validates it, converts it to JSON, and publishes it to an **MQTT broker** for real-time remote monitoring.

---

## 🧭 Project Overview
- **Platform:** Android  
- **Language:** Kotlin  
- **Technologies:** Classic Bluetooth, MQTT (Paho Client), JSON  
- **Tools:** Android Studio  
- **Purpose:** Enable offline IoT devices to transmit real-time sensor data to cloud dashboards for monitoring and control  

---

## 🧩 Problem Statement
Many IoT devices operate offline or in limited-range areas. Sensor data such as temperature, voltage, and device status is often transmitted via Bluetooth but cannot reach cloud platforms, limiting real-time monitoring and remote automation.

---

## 💡 Solution
This app acts as a **bridge between Bluetooth IoT devices and the cloud**:

**Bluetooth Device → Android App → MQTT Broker → Cloud Dashboard**

- Receives sensor packets (94 bytes)  
- Validates data using checksum  
- Converts raw Bluetooth data into JSON  
- Publishes JSON to MQTT broker  
- Implements acknowledgment and automated request cycles for reliable communication  

---

## ⚙️ Key Features
- Connect and communicate with HC-05/HM-10 devices  
- Receive and validate sensor packets  
- Convert data to structured JSON format  
- Publish JSON messages to MQTT broker  
- Automated command and acknowledgment cycle for continuous data flow  

---

## 🚀 Technical Highlights
- **Bluetooth Integration:** `BluetoothAdapter`, `BluetoothDevice`, `BluetoothSocket`  
- **MQTT Integration:** Eclipse Paho MQTT client for publishing messages  
- **Data Processing:** Manual JSON conversion using `org.json.JSONObject`  
- **Checksum Validation:** Ensures integrity of IoT data packets  
- **Automated Commands:** Sends timestamp, requests data, validates, and confirms delivery  

---
