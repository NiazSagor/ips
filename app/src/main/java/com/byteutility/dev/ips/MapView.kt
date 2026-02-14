package com.byteutility.dev.ips

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
fun MapView(
    userPos: Offset,
    currentUserFloor: Int,
    pois: List<Poi>,
    scale: Float = 30f // Increased scale: 30 pixels per meter
) {
    Canvas(modifier = Modifier
        .fillMaxSize()
        .background(Color(0xFFF5F5F5))) {
        val centerX = size.width / 2
        val centerY = size.height / 2

        // 1. Draw 1-Meter Grid Lines
        val gridColor = Color.LightGray
        val step = scale // 1 meter in pixels

        // Vertical lines
        for (i in -100..100) {
            val x = centerX + (i * step)
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        }
        // Horizontal lines
        for (i in -100..100) {
            val y = centerY + (i * step)
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }

        // 2. Draw ONLY POIs on the current floor
        pois.filter { it.z == currentUserFloor }.forEach { poi ->
            val poiOffset = Offset(
                centerX + (poi.x.toFloat() * scale),
                centerY - (poi.y.toFloat() * scale)
            )

            drawCircle(Color.Red, radius = 10f, center = poiOffset)

            // Optional: Draw POI Name
            // (Requires native canvas drawText or a custom helper)
        }

        // 3. Draw User (Blue Dot)
        drawCircle(
            color = Color(0xFF2196F3),
            radius = 18f,
            center = Offset(
                centerX + (userPos.x * scale),
                centerY - (userPos.y * scale)
            )
        )

        // Draw a "Heading Indicator" (a small arrow or nose on the dot)
        // To show which way the user is facing based on PdrManager.smoothedYaw
    }
}
