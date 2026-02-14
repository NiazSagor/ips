package com.byteutility.dev.ips

data class Poi(
    val name: String = "",
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Int = 0, // Floor level
    val timestamp: Long = System.currentTimeMillis()
)
