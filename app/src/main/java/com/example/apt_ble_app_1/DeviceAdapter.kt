package com.example.apt_ble_app_1

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class DeviceAdapter(
    private val context: Context,
    private val deviceList: List<Pair<String, String>>
) : BaseAdapter() {

    override fun getCount(): Int {
        return deviceList.size
    }

    override fun getItem(position: Int): Pair<String, String> {
        return deviceList[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val inflater = LayoutInflater.from(context)
        val view = convertView ?: inflater.inflate(R.layout.item_device, parent, false)

        val (name, address) = getItem(position)
        val deviceName = view.findViewById<TextView>(R.id.deviceName)
        val deviceAddress = view.findViewById<TextView>(R.id.deviceAddress)

        deviceName.text = name
        deviceAddress.text = address

        return view
    }
}
