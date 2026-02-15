package com.byteutility.dev.ips

import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class PdrManager {
    var x by mutableStateOf(0.0)
    var y by mutableStateOf(0.0)
    var floor by mutableStateOf(0)
    var smoothedYaw by mutableStateOf(0f)

    // Degrees to align the "Map Up" with your "Physical Forward"
    var headingOffsetDegrees by mutableStateOf(0f)

    val pathHistory = mutableStateListOf<Offset>()

    private var baselinePressure = 1013.25f

    /**
     * Called when a step is detected.
     * @param currentGyroHeading The total accumulated angle from the Gyroscope
     */
    fun updatePosition(currentGyroHeading: Float, stepLength: Float = 0.85f) {
        val offsetInRadians = Math.toRadians(headingOffsetDegrees.toDouble()).toFloat()

        // The core math: Gyro Heading + User Alignment Offset
        // We use -currentGyroHeading because Gyro Z increases CCW, but Map math usually expects CW
        smoothedYaw = (-currentGyroHeading + offsetInRadians) % (2 * PI.toFloat())

        x += (stepLength * sin(smoothedYaw)).toDouble()
        y += (stepLength * cos(smoothedYaw)).toDouble()
        pathHistory.add(Offset(x.toFloat(), y.toFloat()))
    }

    fun updateFloor(currentPressure: Float) {
        val relativeAltitude = SensorManager.getAltitude(baselinePressure, currentPressure)
        floor = (relativeAltitude / 3.2f).toInt()
    }

    fun resetOrigin(currentPressure: Float, currentGyroHeading: Float) {
        x = 0.0
        y = 0.0
        floor = 0
        baselinePressure = currentPressure
        pathHistory.clear() // Clear the trail when we reset

        // Reset the "visual" needle to match current heading
        val offsetInRadians = Math.toRadians(headingOffsetDegrees.toDouble()).toFloat()
        smoothedYaw = -currentGyroHeading + offsetInRadians
        pathHistory.add(Offset(0f, 0f))
    }
}