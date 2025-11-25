package com.example.busgo.utils

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil

object MapUtils {

    /** * Checks if [point] is within [toleranceMeters] of the [encodedPolyline].
     * Returns true if on path (or close enough), false otherwise.
     */
    fun isLocationOnRoute(
        point: LatLng,
        encodedPolyline: String?,
        toleranceMeters: Double
    ): Boolean {
        if (encodedPolyline.isNullOrBlank()) return false

        val polyline = PolyUtil.decode(encodedPolyline)

        // PolyUtil.isLocationOnPath args: (point, polygon, geodesic, tolerance)
        // geodesic = true ensures it calculates based on Earth's curvature
        return PolyUtil.isLocationOnPath(point, polyline, true, toleranceMeters)
    }
}