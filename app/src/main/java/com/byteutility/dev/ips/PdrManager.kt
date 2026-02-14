package com.byteutility.dev.ips

import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.cos
import kotlin.math.sin

class PdrManager {
    // Current live coordinates
// Change these to Compose States so the UI "listens" to them
    var x by mutableStateOf(0.0)
    var y by mutableStateOf(0.0)
    var floor by mutableStateOf(0)

    // Calibration and Smoothing
    var headingOffset = 0.0f    // Controlled by your Calibration Slider (Radians)
    private var alpha = 0.15f   // Smoothing constant (0.0 to 1.0)
    private var smoothedYaw = 0f

    /**
     * Updates the user's X, Y position.
     * @param rawYaw The Azimuth/Yaw value directly from the Rotation Vector sensor.
     * @param stepLength Distance covered per step (default 0.7m for Pixel 7 calibration).
     */
    fun updatePosition(rawYaw: Float, stepLength: Float = 0.7f) {
        // 1. Apply the manual calibration offset
        val calibratedYaw = rawYaw + headingOffset

        // 2. Apply Low-pass filter to prevent jittery movement on the map
        // Formula: Output = Output + alpha * (Input - Output)
        smoothedYaw = smoothedYaw + alpha * (calibratedYaw - smoothedYaw)

        // 3. PDR Vector Math
        // X uses Sine (horizontal component), Y uses Cosine (vertical component)
        x += (stepLength * sin(smoothedYaw)).toDouble()
        y += (stepLength * cos(smoothedYaw)).toDouble()
    }

    /**
     * Calculates current floor based on barometric pressure relative to the entrance.
     */
    fun updateFloor(currentPressure: Float, baselinePressure: Float, floorHeight: Float = 3.2f) {
        // Hypsometric formula to get altitude difference in meters
        val altitude = SensorManager.getAltitude(baselinePressure, currentPressure)

        // Convert altitude to floor number (rounding prevents "floor jumping" on small changes)
        floor = (altitude / floorHeight).toInt()
    }

    /**
     * Resets the system (Call this when user stands at the Main Entrance)
     */
    fun resetOrigin(currentPressure: Float): Float {
        x = 0.0
        y = 0.0
        floor = 0
        return currentPressure // Return this to save as the new baselinePressure
    }
}