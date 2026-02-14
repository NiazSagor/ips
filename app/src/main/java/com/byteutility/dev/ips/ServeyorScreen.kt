package com.byteutility.dev.ips


import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SurveyorScreen(currentX: Double, currentY: Double, currentZ: Int) {
    var poiName by remember { mutableStateOf("") }
    val db = FirebaseFirestore.getInstance()


    Column(modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth()) {
        Text("Current Position: X: ${"%.2f".format(currentX)}, Y: ${"%.2f".format(currentY)}")
        Text("Floor: $currentZ")

        TextField(
            value = poiName,
            onValueChange = { poiName = it },
            label = { Text("Point of Interest Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val newPoi = Poi(poiName, currentX, currentY, currentZ)
                db.collection("venues").document("building_alpha")
                    .collection("points").add(newPoi)
                    .addOnSuccessListener { poiName = "" } // Clear field
            },
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Save POI to Cloud")
        }
    }
}

@Composable
fun CalibrationControls(pdrManager: PdrManager) {
    var sliderValue by remember { mutableStateOf(0f) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Align Map Heading: ${sliderValue.toInt()}°")

        Slider(
            value = sliderValue,
            onValueChange = {
                sliderValue = it
                // Convert degrees to radians and update manager
                pdrManager.headingOffset = Math.toRadians(it.toDouble()).toFloat()
            },
            valueRange = 0f..360f,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Walk straight and adjust until the dot follows the hallway.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}