package com.byteutility.dev.ips.ar

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner

private const val TAG = "ARMappingScreen"

private var mTextureId = -1

@Composable
fun ARMappingScreen(
    onPositionUpdate: (Offset) -> Unit,
    onTrackingChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

//    AndroidView(
//        factory = { ctx ->
//            ArSceneView(ctx).apply {
//                // 1. Lifecycle synchronization is key to preventing the -38 error
//                lifecycleOwner.lifecycle.addObserver(this)
//
//                // 2. This is the modern way to configure the session in SceneView
//                onSessionCreated = { session ->
//                    val config = Config(session).apply {
//                        planeFindingMode = Config.PlaneFindingMode.DISABLED
//                        lightEstimationMode = Config.LightEstimationMode.DISABLED
//                        updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
//                        depthMode = Config.DepthMode.DISABLED
//                    }
//                    session.configure(config)
//                }
//
//                // 3. The frame update loop
//                onSessionUpdated = { _, frame ->
//                    val camera = frame.camera
//                    if (camera.trackingState == TrackingState.TRACKING) {
//                        val pose = camera.pose
//                        onPositionUpdate(pose.tx(), pose.ty(), pose.tz())
//                    }
//                }
//            }
//        },
//        modifier = Modifier.fillMaxSize()
//    )
}