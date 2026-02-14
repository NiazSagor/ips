package com.byteutility.dev.ips

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.PersistableBundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue


class MainActivity : ComponentActivity() {
    private var pdrManager by mutableStateOf<PdrManager?>(null)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as SensorService.LocalBinder
            pdrManager = binder.getService().pdrManager
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            pdrManager = null
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(
        savedInstanceState: Bundle?,
        persistentState: PersistableBundle?
    ) {
        super.onCreate(savedInstanceState)
        val intent = Intent(this, SensorService::class.java)
        startForegroundService(intent)
        bindService(intent, connection, BIND_AUTO_CREATE)
        setContent {
            // Only show UI once the service is connected
            pdrManager?.let { manager ->
                MainIPSAndSurveyorScreen(manager)
            }
        }
    }
}