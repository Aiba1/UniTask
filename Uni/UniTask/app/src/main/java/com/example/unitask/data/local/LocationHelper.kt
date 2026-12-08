package com.example.unitask.data.local

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.util.Log
import com.example.unitask.domain.location.GeoPoint
import com.example.unitask.domain.location.LocationProvider
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class LocationHelper(context: Context) : LocationProvider {

    private val client = LocationServices.getFusedLocationProviderClient(context)

    override suspend fun getCurrentLocation(): GeoPoint? = try {
        val location = lastLocation() ?: requestLocation()
        location?.let { GeoPoint(it.latitude, it.longitude) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // Includes SecurityException if the permission was revoked in the meantime.
        Log.w(TAG, "Could not get the location", e)
        null
    }

    @SuppressLint("MissingPermission")
    private suspend fun lastLocation(): Location? = client.lastLocation.await()

    /** There is no last location after a reboot or when no other app has asked for one. */
    @SuppressLint("MissingPermission")
    private suspend fun requestLocation(): Location? {
        val cancellation = CancellationTokenSource()
        return try {
            withTimeoutOrNull(REQUEST_TIMEOUT_MS) {
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token).await()
            }
        } finally {
            cancellation.cancel()
        }
    }

    private companion object {
        const val TAG = "UniTaskLocation"
        const val REQUEST_TIMEOUT_MS = 15_000L
    }
}
