package com.byteutility.dev.ips

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MapView(
    userPos: Offset,
    currentUserFloor: Int,
    yaw: Float,
    pois: List<Poi>,
    paths: List<Offset>,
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

        // breadcrumbs
        if (paths.size > 1) {
            for (i in 0 until paths.size - 1) {
                val start = paths[i]
                val end = paths[i + 1]

                drawLine(
                    color = Color.Blue.copy(alpha = 0.5f), // Semi-transparent blue
                    start = Offset(centerX + (start.x * scale), centerY - (start.y * scale)),
                    end = Offset(centerX + (end.x * scale), centerY - (end.y * scale)),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }
        }

        drawCircle(
            color = Color(0xFFFF5722),
            radius = 18f,
            center = Offset(
                centerX,
                centerY
            )
        )

        // 3. Draw User (Blue Dot)
        drawCircle(
            color = Color(0xFF2196F3),
            radius = 18f,
            center = Offset(
                centerX + (userPos.x * scale),
                centerY - (userPos.y * scale)
            )
        )

        val userCanvasX = centerX + (userPos.x * scale)
        val userCanvasY = centerY - (userPos.y * scale)

        val needleLength = 90f // Slightly shorter so it looks like a "nose" on the dot
        val tipX = userCanvasX + (needleLength * sin(yaw))
        val tipY = userCanvasY - (needleLength * cos(yaw))

        drawLine(
            color = Color.Magenta,
            start = Offset(userCanvasX, userCanvasY), // Attach to the blue dot
            end = Offset(tipX, tipY),
            strokeWidth = 8f,
            cap = StrokeCap.Round
        )

        drawCircle(
            color = Color.Magenta,
            radius = 12f,
            center = Offset(tipX, tipY)
        )

        // Draw a "Heading Indicator" (a small arrow or nose on the dot)
        // To show which way the user is facing based on PdrManager.smoothedYaw
    }
}
