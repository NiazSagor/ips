package com.byteutility.dev.ips.ar

import androidx.compose.ui.geometry.Offset
import com.google.ar.core.Pose

class ARPositionEngine {
    private var initialPose: Pose? = null

    // This converts 3D ARCore units (meters) to your internal grid
    fun processCameraPose(currentPose: Pose): Offset {
        if (initialPose == null) {
            initialPose = currentPose
        }

        // Calculate relative movement from where you started the AR session
        val relativeX = currentPose.tx() - initialPose!!.tx()
        val relativeZ = currentPose.tz() - initialPose!!.tz()
        val floorY = currentPose.ty() - initialPose!!.ty()

        // In ARCore, -Z is forward. We map this to your Y-axis.
        return Offset(relativeX, -relativeZ)
    }
}
