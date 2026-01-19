package com.example.wpheadphonetts

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat

object BluetoothHelper {

    fun isHeadsetConnected(context: Context): Boolean {
        val adapter = BluetoothAdapter.getDefaultAdapter() ?: return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (
                ActivityCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.BLUETOOTH_CONNECT
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Log.d("BluetoothHelper", "BLUETOOTH_CONNECT izni yok")
                return false
            }
        }

        val headset =
            adapter.getProfileConnectionState(BluetoothProfile.HEADSET) ==
                    BluetoothAdapter.STATE_CONNECTED

        val a2dp =
            adapter.getProfileConnectionState(BluetoothProfile.A2DP) ==
                    BluetoothAdapter.STATE_CONNECTED

        return headset || a2dp
    }
}