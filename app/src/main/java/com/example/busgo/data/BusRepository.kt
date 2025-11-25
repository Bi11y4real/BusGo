package com.example.busgo.data

import com.example.busgo.model.Bus
import com.example.busgo.utils.MapUtils
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object BusRepository {

    private val firestore = FirebaseFirestore.getInstance()

    /**
     * Fetch a single bus details
     */
    suspend fun getBusById(busId: String): Bus? {
        return try {
            val doc = firestore.collection("buses").document(busId).get().await()
            doc.toObject(Bus::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Search buses that match from/to/date and are within [distanceThresholdMeters]
     * of the provided pickupLat/pickupLng (if provided).
     */
    suspend fun searchBuses(
        from: String,
        to: String,
        pickupLat: Double?,
        pickupLng: Double?,
        date: String,
        passengers: Int,
        distanceThresholdMeters: Double = 2500.0
    ): List<Bus> {
        // 1. Basic query by from/to/date
        // Note: Firestore queries are case-sensitive!
        val snapshot = firestore.collection("buses")
            .whereEqualTo("from", from)
            .whereEqualTo("to", to)
            .whereEqualTo("date", date)
            .get()
            .await()

        val decoded = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Bus::class.java)?.copy(id = doc.id)
        }

        // 2. Filter by Seats
        val seatFiltered = decoded.filter { it.availableSeats >= passengers }

        // 3. If no geo-coordinates provided, return seat filtered list
        if (pickupLat == null || pickupLng == null) {
            return seatFiltered
        }

        // 4. Filter by Polyline Proximity using MapUtils
        val pickupPoint = LatLng(pickupLat, pickupLng)

        val finalFiltered = seatFiltered.filter { bus ->
            val polyline = bus.routePolyline
            // Check if pickup point is within threshold of the route using the new MapUtils logic
            MapUtils.isLocationOnRoute(pickupPoint, polyline, distanceThresholdMeters)
        }

        return finalFiltered
    }

    /**
     * Atomic transaction to book seats.
     * Prevents double booking of the same seat.
     */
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