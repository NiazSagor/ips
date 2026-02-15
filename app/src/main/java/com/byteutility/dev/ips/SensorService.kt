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
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.ui.geometry.Offset
import androidx.core.app.NotificationCompat
import kotlin.math.abs
import kotlin.math.sqrt

private const val TAG = "SensorService"
const val CHANNEL_ID = "IPS_SERVICE_CHANNEL"
const val NOTIFICATION_ID = 1

class SensorService : Service(), SensorEventListener, StepListener {
    val pdrManager = PdrManager()
    private lateinit var stepDetector: StepDetector
    private var lastStepTime = 0L
    private var lastGyroTime = 0L

    // This tracks the total rotation since the service started
    private var integratedGyroAngle = 0f
    private var lastAngleForBreadcrumb = 0f
    private var lastKnownPressure = 1013.25f

    private val binder = LocalBinder()

    inner class LocalBinder : Binder() {
        fun getService(): SensorService = this@SensorService
    }

    override fun onBind(intent: Intent?) = binder

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    override fun onCreate() {
        super.onCreate()
        startForegroundServiceNotification()
//        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        val sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        stepDetector = StepDetectorImpl(this)
        stepDetector.registerListener(this)
        // Register Gyroscope instead of Rotation Vector
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE),
            SensorManager.SENSOR_DELAY_FASTEST
        )
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_FASTEST
        )
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR),
            SensorManager.SENSOR_DELAY_FASTEST
        )
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE),
            SensorManager.SENSOR_DELAY_FASTEST
        )
    }

    fun resetSystem() {
        pdrManager.resetOrigin(lastKnownPressure, integratedGyroAngle)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> {
                if (lastGyroTime != 0L) {
                    // Time elapsed since last sample (in seconds)
                    val deltaTime = (event.timestamp - lastGyroTime) * 1e-9f

                    // event.values[2] is rotation around the Z-axis (vertical)
                    val rotationVelocityZ = event.values[2]

                    // Integrate: Angle = Angle + (Velocity * Time)
                    val gyroScaleFactor = 1.02f
                    integratedGyroAngle += (rotationVelocityZ * deltaTime) * gyroScaleFactor

                    // Update the visual needle constantly for smoothness
                    pdrManager.smoothedYaw =
                        -integratedGyroAngle + Math.toRadians(pdrManager.headingOffsetDegrees.toDouble())
                            .toFloat()

                    // Drop a point if we turn more than 10 degrees, even without a step
                    if (abs(integratedGyroAngle - lastAngleForBreadcrumb) > Math.toRadians(10.0)) {
                        pdrManager.pathHistory.add(Offset(pdrManager.x.toFloat(), pdrManager.y.toFloat()))
                        lastAngleForBreadcrumb = integratedGyroAngle
                    }
                }
                lastGyroTime = event.timestamp
            }

//            Sensor.TYPE_STEP_DETECTOR -> {
//                val currentTime = System.currentTimeMillis()
//                if (currentTime - lastStepTime > 333) {
//                    // Use the integrated gyro angle for the step direction
//                    pdrManager.updatePosition(integratedGyroAngle)
//                    lastStepTime = currentTime
//                }
//            }

            Sensor.TYPE_PRESSURE -> {
                lastKnownPressure = event.values[0]
                pdrManager.updateFloor(lastKnownPressure)
            }
        }
    }

    override fun onDestroy() {
        stepDetector.unregisterListener()
        super.onDestroy()
    }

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
    private var potentialStepCount = 0
    private var lastStepTriggerTime = 0L
    override fun onStep(count: Int) {
        val currentTime = System.currentTimeMillis()

        // If steps are happening in a rhythmic way (between 0.3s and 1.0s apart)
        if (currentTime - lastStepTriggerTime < 1000) {
            potentialStepCount++
        } else {
            potentialStepCount = 1 // Reset if we stopped moving
        }

        lastStepTriggerTime = currentTime

        // Only move the dot if we have at least 2 rhythmic steps
        if (potentialStepCount >= 2) {
            pdrManager.updatePosition(integratedGyroAngle)
        }
    }
}