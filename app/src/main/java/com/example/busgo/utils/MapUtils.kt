package com.example.busgo.utils

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import kotlin.math.*

object MapUtils {

    /** Decode an encoded polyline string into a list of LatLng points. */
    fun decodePolyline(encoded: String?): List<LatLng> {
        if (encoded.isNullOrBlank()) return emptyList()
        return PolyUtil.decode(encoded)
    }

    /**
     * Compute minimum distance (in meters) from `point` to a list of LatLng (polyline).
     * Uses an equirectangular projection for reasonable local accuracy.
     */
    fun distanceToPolylineMeters(point: LatLng, polyline: List<LatLng>): Double {
        if (polyline.isEmpty()) return Double.POSITIVE_INFINITY
        var minDist = Double.POSITIVE_INFINITY

        val R = 6371000.0 // Earth radius in meters
        fun toRad(d: Double) = Math.toRadians(d)

        val meanLatRad = toRad((polyline.map { it.latitude }.average() + point.latitude) / 2.0)

        fun toXY(latLng: LatLng): Pair<Double, Double> {
            val x = toRad(latLng.longitude) * R * cos(meanLatRad)
            val y = toRad(latLng.latitude) * R
            return Pair(x, y)
        }

        val (px, py) = toXY(point)

        // Iterate through polyline segments
        for (i in 0 until polyline.size - 1) {
            val a = polyline[i]
            val b = polyline[i + 1]
            val (ax, ay) = toXY(a)
            val (bx, by) = toXY(b)

            val vx = bx - ax
            val vy = by - ay
            val wx = px - ax
            val wy = py - ay

            val vLen2 = vx * vx + vy * vy
            val t = if (vLen2 == 0.0) 0.0 else ((wx * vx + wy * vy) / vLen2).coerceIn(0.0, 1.0)

            val projX = ax + t * vx
            val projY = ay + t * vy

            val dx = px - projX
            val dy = py - projY

            val dist = sqrt(dx * dx + dy * dy)
            if (dist < minDist) minDist = dist
        }

        // If polyline has only one point
        if (polyline.size == 1) {
            val (ax, ay) = toXY(polyline.first())
            val d = sqrt((px - ax).pow(2) + (py - ay).pow(2))
            minDist = min(minDist, d)
        }

        return minDist
    }

    /** Convenience method: decode an encoded polyline and compute distance. */
    fun distanceToEncodedPolylineMeters(point: LatLng, encodedPolyline: String?): Double {
        val routePoints = decodePolyline(encodedPolyline)
        return distanceToPolylineMeters(point, routePoints)
    }
}
