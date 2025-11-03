package com.example.busgo.data

import com.example.busgo.model.Bus
import com.example.busgo.utils.MapUtils
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object BusRepository {

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * Search buses that match from/to/date and are within [distanceThresholdMeters]
     * of the provided pickupLat/pickupLng and have enough seats.
     */

    suspend fun getBusById(busId: String): Bus? {
        val doc = firestore.collection("buses").document(busId).get().await()
        return doc.toObject(Bus::class.java)?.copy(id = doc.id)
    }

    suspend fun searchBuses(
        from: String,
        to: String,
        pickupLat: Double?,
        pickupLng: Double?,
        date: String,
        passengers: Int,
        distanceThresholdMeters: Double = 1500.0 // default 50 m
    ): List<Bus> {
        // Basic query by from/to/date
        val snapshot = firestore.collection("buses")
            .whereEqualTo("from", from)
            .whereEqualTo("to", to)
            .whereEqualTo("date", date)
            .get()
            .await()

        // transform
        val decoded = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Bus::class.java)?.copy(id = doc.id)
        }

        // If no pickup coordinates provided, fall back to original "routeStops contains pickup string" behavior
        if (pickupLat == null || pickupLng == null) {
            // no geo-check possible — filter only by seats
            return decoded.filter { bus ->
                bus.availableSeats >= passengers
            }
        }

        val pickupPoint = LatLng(pickupLat, pickupLng)

        // compute distance between pickup and each bus route and keep those within threshold & seats
        val filtered = decoded.filter { bus ->
            val polyline = bus.routePolyline
            if (polyline.isNullOrBlank()) return@filter false // can't check
            val distMeters = MapUtils.distanceToEncodedPolylineMeters(pickupPoint, polyline)
            val sufficientSeats = bus.availableSeats >= passengers
            sufficientSeats && (distMeters <= distanceThresholdMeters)
        }

        return filtered
    }
    suspend fun bookSeats(busId: String, selectedSeats: List<String>): Boolean {
        val busRef = firestore.collection("buses").document(busId)

        return try {
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(busRef)
                val currentBookedSeats =
                    snapshot.get("bookedSeats") as? List<String> ?: emptyList()

                // Check for conflicts (if someone else booked the same seats)
                val alreadyTaken = selectedSeats.any { it in currentBookedSeats }
                if (alreadyTaken) {
                    throw Exception("One or more seats are already booked")
                }

                val updatedBookedSeats = currentBookedSeats + selectedSeats
                val totalSeats = snapshot.getLong("totalSeats")?.toInt() ?: 0
                val availableSeats = totalSeats - updatedBookedSeats.size

                // Update Firestore atomically
                transaction.update(busRef, mapOf(
                    "bookedSeats" to updatedBookedSeats,
                    "availableSeats" to availableSeats
                ))
            }.await()

            true // success
        } catch (e: Exception) {
            e.printStackTrace()
            false // failure
        }
    }

}
