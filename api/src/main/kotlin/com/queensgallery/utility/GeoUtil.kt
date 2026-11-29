package com.queensgallery.utility

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

object GeoUtil {
    private const val EARTH_RADIUS_KM = 6371.0

    /** Straight-line (haversine) distance in km, rounded to 0.1 km, the same as the website (web/src/geo.ts). */
    fun distanceKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLng = Math.toRadians(lng2 - lng1)
        val h = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLng / 2).pow(2)
        val km = 2 * EARTH_RADIUS_KM * asin(sqrt(h))
        return (km * 10).roundToLong() / 10.0
    }
}
