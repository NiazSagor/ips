package com.byteutility.dev.ips

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore

class IpsViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()

    // Use a mutableStateListOf so Compose detects changes automatically
    var poiList = mutableStateListOf<Poi>()
        private set

    fun fetchPois(buildingId: String) {
        db.collection("venues").document(buildingId).collection("points")
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                if (snapshot != null) {
                    val points = snapshot.toObjects(Poi::class.java)
                    poiList.clear()
                    poiList.addAll(points)
                }
            }
    }
}
