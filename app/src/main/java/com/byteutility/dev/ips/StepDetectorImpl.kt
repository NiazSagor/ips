package com.byteutility.dev.ips

import android.content.Context

class StepDetectorImpl constructor(
    context: Context,
) : StepDetector {

    private val accelSensorDetector = AccelSensorDetector(context)
    private val stepSensorDetector = StepSenorDetector(context)

    override fun registerListener(stepListener: StepListener): Boolean {
//        val stepSenorAvailability = stepSensorDetector.registerListener(stepListener)
//        if (!stepSenorAvailability) {
//            val accelSensorAvailability = accelSensorDetector.registerListener(stepListener)
//            if (!accelSensorAvailability) {
//                return false
//            }
//        }
        return accelSensorDetector.registerListener(stepListener)
    }

    override fun unregisterListener() {
        accelSensorDetector.unregisterListener()
        stepSensorDetector.unregisterListener()
    }
}