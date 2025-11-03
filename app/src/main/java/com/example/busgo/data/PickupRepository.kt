package com.example.busgo.data

import com.google.android.gms.maps.model.LatLng
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object PickupRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun savePickupPoint(location: LatLng, onResult: (Boolean) -> Unit) {
        val user = auth.currentUser ?: return onResult(false)

        val data = mapOf(
            "userId" to user.uid,
            "lat" to location.latitude,
            "lng" to location.longitude,
            "timestamp" to FieldValue.serverTimestamp()
        )

        db.collection("pickups")
            .add(data)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }
}
