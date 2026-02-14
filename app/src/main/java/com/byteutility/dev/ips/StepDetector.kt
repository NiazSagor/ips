package com.byteutility.dev.ips

interface StepDetector {

    fun registerListener(stepListener: StepListener): Boolean

    fun unregisterListener()
}