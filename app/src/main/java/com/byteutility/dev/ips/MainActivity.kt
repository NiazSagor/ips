package com.byteutility.dev.ips

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {
    private var pdrManager by mutableStateOf<PdrManager?>(null)
    private var sensorService: SensorService? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as SensorService.LocalBinder
            val serviceInstance = binder.getService()
            sensorService = serviceInstance
            pdrManager = serviceInstance.pdrManager
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            sensorService = null
            pdrManager = null
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.ACTIVITY_RECOGNITION),
                100
            )
        }
//        val intent = Intent(this, SensorService::class.java)
//        startForegroundService(intent)
        bindService(intent, connection, BIND_AUTO_CREATE)
        setContent {
            val manager = pdrManager
            if (manager == null) {
                // If you see this, the Service isn't binding correctly
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Text("Connecting to Sensor Service...")
                    }
                }
            } else {
                MainIPSAndSurveyorScreen(
                    manager,
                    onResetClick = {
                        sensorService?.resetSystem()
                    }
                )
            }
        }
    }
}