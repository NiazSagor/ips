package com.byteutility.dev.ips.ar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.ar.core.Session

@Composable
fun ARBranchMainScreen(session: Session) {
    // Hoist the coordinates and tracking state to the top level
    var currentCoords by remember { mutableStateOf(Offset(0f, 0f)) }
    var isTracking by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. The AR Camera Background (Passing the existing session)
        ARMappingScreen(
            onPositionUpdate = { newPos -> currentCoords = newPos },
            onTrackingChanged = { tracking -> isTracking = tracking }
        )

        // 2. HUD Overlay
        ARHudOverlay(currentCoords, isTracking)
    }
}

@Composable
fun ARHudOverlay(coords: Offset, isTracking: Boolean) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Text(
            text = if (isTracking) "✓ Tracking Active" else "⚠ Calibrating (Move Phone)",
            color = if (isTracking) Color.Green else Color.Yellow,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text("X: ${"%.2f".format(coords.x)}m", color = Color.White)
        Text("Y: ${"%.2f".format(coords.y)}m", color = Color.White)

        Button(
            onClick = { /* Save Logic */ },
            modifier = Modifier.padding(top = 8.dp),
            enabled = isTracking
        ) {
            Text("Mark This Shop")
        }
    }
}