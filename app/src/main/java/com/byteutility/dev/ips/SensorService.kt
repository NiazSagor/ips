package com.byteutility.dev.ips

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat

private const val TAG = "SensorService"
const val CHANNEL_ID = "IPS_SERVICE_CHANNEL"
const val NOTIFICATION_ID = 1

class SensorService : Service(), SensorEventListener {

    private var lastStepTime = 0L

    private var lastKnownPressure = 1013.25f
    private var lastKnownYaw = 0f

    private lateinit var sensorManager: SensorManager
    val pdrManager = PdrManager()

    inner class LocalBinder : Binder() {
        fun getService(): SensorService = this@SensorService
    }

    private val binder = LocalBinder()


    override fun onBind(intent: Intent?): IBinder = binder

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        registerSensors()
        startForegroundServiceNotification()
    }

    private fun registerSensors() {
        val stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        val rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val pressureSensor = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)

        // Using SENSOR_DELAY_FASTEST for maximum PDR precision
        sensorManager.registerListener(this, stepDetector, SensorManager.SENSOR_DELAY_FASTEST)
        sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_FASTEST)
        sensorManager.registerListener(this, pressureSensor, SensorManager.SENSOR_DELAY_FASTEST)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {

    }

    fun resetSystem() {
        pdrManager.resetOrigin(lastKnownPressure, lastKnownYaw)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> {
                val currentTime = System.currentTimeMillis()
                // Average human cannot take more than 3 steps per second (333ms)
                if (currentTime - lastStepTime > 333) {
                    pdrManager.updatePosition(currentYaw)
                    lastStepTime = currentTime
                    Log.e(
                        TAG,
                        "onSensorChanged: Sensor.TYPE_STEP_DETECTOR Current X: ${pdrManager.x} Current Y: ${pdrManager.y} floor ${pdrManager.floor}",
                    )
                }
                //broadcastUpdate()
            }

            Sensor.TYPE_ROTATION_VECTOR -> {
                val rotationMatrix = FloatArray(9)
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val orientation = FloatArray(3)
                SensorManager.getOrientation(rotationMatrix, orientation)
                // orientation[0] is Azimuth (Yaw)
                currentYaw = orientation[0]
                lastKnownYaw = orientation[0]
            }

            Sensor.TYPE_PRESSURE -> {
                lastKnownPressure = event.values[0]
                pdrManager.updateFloor(lastKnownPressure)
            }
        }
    }

    private var currentYaw = 0f

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    private fun startForegroundServiceNotification() {
        // 1. Create the Notification Channel
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Indoor Positioning System",
            NotificationManager.IMPORTANCE_LOW // Low priority so it doesn't beep constantly
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)

        // 2. Create an Intent so clicking the notification opens the App
        val pendingIntent = Intent(this, MainActivity::class.java).let {
            PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE)
        }

        // 3. Build the Notification
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("IPS Active")
            .setContentText("Tracking your 3D position...")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation) // Ensure this icon exists in res/drawable
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()

        // 4. Start as Foreground
        // Note: For API 34+, you must specify the service type in the manifest and here
        startForeground(
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )
    }
}