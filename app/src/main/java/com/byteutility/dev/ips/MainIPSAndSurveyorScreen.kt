package com.byteutility.dev.ips

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainIPSAndSurveyorScreen(pdrManager: PdrManager, onResetClick: () -> Unit, viewModel: IpsViewModel = viewModel()) {

    val sheetState = rememberModalBottomSheetState()
    var isSheetOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.fetchPois("building_alpha")
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { isSheetOpen = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Calibrate")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            // 1. The Map is always the background
            MapView(
                userPos = Offset(pdrManager.x.toFloat(), pdrManager.y.toFloat()),
                pois = viewModel.poiList,
                yaw = pdrManager.smoothedYaw,
                currentUserFloor = pdrManager.floor,
                paths = pdrManager.pathHistory,
            )

            // 2. The Bottom Sheet for Calibration & Saving
            if (isSheetOpen) {
                ModalBottomSheet(
                    onDismissRequest = { isSheetOpen = false },
                    sheetState = sheetState
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Surveyor & Calibration",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        // Calibration Slider
                        CalibrationControls(pdrManager)

                        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                        // Surveyor Fields
                        SurveyorScreen(
                            currentX = pdrManager.x,
                            currentY = pdrManager.y,
                            currentZ = pdrManager.floor,
                            onNewPoi = { poi ->
                                viewModel.savePoi("building_alpha", poi)
                            }
                        )

                        // Inside your Column in the BottomSheet:
                        Button(
                            onClick = onResetClick,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reset Origin (0,0)")
                        }
                    }
                }
            }
        }
    }
}
