package com.byteutility.dev.ips.ar

import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.byteutility.dev.ips.R
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import com.google.ar.core.Plane
import com.google.ar.core.Point
import com.google.ar.core.Session
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.node.AnchorNode
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.launch

private const val TAG = "ARActivity"

class ARActivity : AppCompatActivity() {

    private lateinit var sceneView: ARSceneView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sceneView = findViewById(R.id.sceneView)

        // 1. Configure for IPS (High Performance)
        sceneView.sessionConfiguration = { session, config ->
            config.planeFindingMode = Config.PlaneFindingMode.HORIZONTAL_AND_VERTICAL
            config.lightEstimationMode = Config.LightEstimationMode.DISABLED
            config.updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE
            config.depthMode = Config.DepthMode.DISABLED
            config.cloudAnchorMode = Config.CloudAnchorMode.ENABLED
        }

        // 2. Data Processing Loop
        sceneView.onSessionUpdated = { session, frame ->
            val camera = frame.camera
            if (camera.trackingState == TrackingState.TRACKING) {
                val pose = camera.pose


                // YOUR IPS ENGINE HERE
                // val gridPos = engine.process(pose.tx(), pose.tz())

                updateUI(pose.tx(), pose.ty(), pose.tz())
            }
        }

        sceneView.onTouchEvent = { event, _ -> // We ignore the generic hitResult here
            if (event.action == MotionEvent.ACTION_UP) {
                val session = sceneView.session
                val frame = session?.update()

                // Perform an ARCore-specific HitTest (this gives us the correct HitResult)
                val hitResults = frame?.hitTest(event.x, event.y)
                val firstHit =
                    hitResults?.firstOrNull { it.trackable is Plane || it.trackable is Point }

                firstHit?.let { hit ->
                    // Now 'createAnchor()' will be resolved because 'hit' is a com.google.ar.core.HitResult
                    val anchor = hit.createAnchor()
                    placePoi(anchor, "POI_${System.currentTimeMillis()}")
                    true
                } ?: false
            } else {
                false
            }
        }


    }

    private fun placePoi(anchor: Anchor, name: String) {
        // 1. Create the AnchorNode immediately
        val anchorNode = AnchorNode(sceneView.engine, anchor)

        // 2. Launch a coroutine to load the 3D model in the background
        lifecycleScope.launch {
            // Now we can safely call the suspend function
            val modelInstance = sceneView.modelLoader.loadModelInstance("models/marker.glb")

            if (modelInstance != null) {
                val modelNode = ModelNode(
                    modelInstance = modelInstance,
                    scaleToUnits = 0.5f // Marker size: 50cm
                )
                anchorNode.addChildNode(modelNode)
            } else {
                Log.e("IPS", "Failed to load marker model!")
            }
        }

        // 3. Add the node to the scene (the model will appear once loaded)
        sceneView.addChildNode(anchorNode)

        // 4. Host the Cloud Anchor
        hostPoi(anchor, name)
    }

    private fun hostPoi(anchor: Anchor, poiName: String) {
        // 1. Check if mapping quality is good (Direct access via .session)
        val session = sceneView.session ?: return
        val ttlDays = 1
        val quality = session.estimateFeatureMapQualityForHosting(anchor.pose)

        if (quality == Session.FeatureMapQuality.INSUFFICIENT) {
            Log.e("IPS", "Point the camera at more angles to improve mapping!")
            return
        }

        // 2. Host the Cloud Anchor
//        session.hostCloudAnchorAsync(anchor, 1) { cloudAnchor, state ->
//            if (state == Anchor.CloudAnchorState.SUCCESS) {
//                // SUCCESS: cloudAnchor contains the ID
//                val id = cloudAnchor
//                //saveLandmarkToDb(poiName, id)
//                Log.e(TAG, "hostPoi: id $id")
//            } else {
//                Log.e("IPS", "Hosting failed for $poiName: $state")
//            }
//        }
    }

    private fun updateUI(x: Float, y: Float, z: Float) {
        runOnUiThread {
            // Update your text or map markers
        }
    }
}