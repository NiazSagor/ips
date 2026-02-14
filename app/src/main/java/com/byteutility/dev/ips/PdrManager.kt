package com.byteutility.dev.ips

import android.hardware.SensorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.cos
import kotlin.math.sin

class PdrManager {
    var x by mutableStateOf(0.0)
    var y by mutableStateOf(0.0)
    var floor by mutableStateOf(0)
    var smoothedYaw by mutableStateOf(0f)

    // Degrees is easier for humans, so let's keep it in degrees here...
    private var _headingOffsetDegrees = mutableStateOf(-28.0f)
    var headingOffsetDegrees: Float
        get() = _headingOffsetDegrees.value
        set(value) {
            val oldOffset = _headingOffsetDegrees.value
            _headingOffsetDegrees.value = value
            val diffInRadians = Math.toRadians((value - oldOffset).toDouble()).toFloat()
            smoothedYaw += diffInRadians
        }

    private var alpha = 0.15f
    private var baselinePressure = 1013.25f
    var startFloorOffset = 0

    fun updatePosition(rawYaw: Float, stepLength: Float = 1.0f) {
        // !!! FIX: Convert degrees to Radians before adding to rawYaw
        val offsetInRadians = Math.toRadians(headingOffsetDegrees.toDouble()).toFloat()
        val calibratedYaw = rawYaw + offsetInRadians

        smoothedYaw = smoothedYaw + alpha * (calibratedYaw - smoothedYaw)

        // Math Check: Sine for X, Cosine for Y is correct for "Top of phone = North"
        x += (stepLength * sin(smoothedYaw)).toDouble()
        y += (stepLength * cos(smoothedYaw)).toDouble()
    }

    fun updateFloor(currentPressure: Float) {
        val relativeAltitude = SensorManager.getAltitude(baselinePressure, currentPressure)
        floor = startFloorOffset + (relativeAltitude / 3.2f).toInt()
    }

    fun resetOrigin(currentPressure: Float, currentRawYaw: Float) {
        x = 0.0
        y = 0.0
        floor = 0
        baselinePressure = currentPressure
        val offsetInRadians = Math.toRadians(headingOffsetDegrees.toDouble()).toFloat()
        smoothedYaw = currentRawYaw + offsetInRadians
    }
}