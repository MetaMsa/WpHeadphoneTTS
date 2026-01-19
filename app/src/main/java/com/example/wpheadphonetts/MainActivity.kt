package com.example.wpheadphonetts

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.wpheadphonetts.ui.theme.WpHeadphoneTTSTheme

class MainActivity : ComponentActivity() {

    private val bluetoothPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WpHeadphoneTTSTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ControlScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }

        checkBluetoothPermission()
        checkNotificationListenerPermission()
    }

    private fun checkBluetoothPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.BLUETOOTH_CONNECT
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            bluetoothPermissionLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
    }

    private fun checkNotificationListenerPermission() {
        if (!isNotificationListenerEnabled()) {
            startActivity(
                Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
            )
        }
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val enabledListeners = Settings.Secure.getString(
            contentResolver,
            "enabled_notification_listeners"
        )
        return enabledListeners?.contains(packageName) == true
    }
}

@Composable
fun ControlScreen(modifier: Modifier = Modifier) {
    val enabled = remember { mutableStateOf(AppState.readerEnabled) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (enabled.value)
                "WhatsApp mesaj okuma: AÇIK"
            else
                "WhatsApp mesaj okuma: KAPALI"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = {
            enabled.value = !enabled.value
            AppState.readerEnabled = enabled.value
        }) {
            Text(text = if (enabled.value) "Kapat" else "Aç")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewUI() {
    WpHeadphoneTTSTheme {
        ControlScreen()
    }
}