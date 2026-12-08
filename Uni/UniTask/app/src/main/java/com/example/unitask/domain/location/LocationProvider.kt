package com.example.unitask.domain.location

data class GeoPoint(val latitude: Double, val longitude: Double)

interface LocationProvider {
    /** Returns null when the position cannot be determined, for example when location is turned off. */
    suspend fun getCurrentLocation(): GeoPoint?
}
