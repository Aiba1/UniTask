package com.example.unitask.data.mapper

import com.example.unitask.data.remote.dto.OverpassElementDto
import com.example.unitask.domain.model.LibraryItem
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

fun OverpassElementDto.toDomain(userLat: Double, userLon: Double): LibraryItem? {
    val elementId = id?.toString() ?: return null
    val elementLat = lat ?: return null
    val elementLon = lon ?: return null
    val name = tags?.name ?: "Public Library"
    val street = tags?.street
    val city = tags?.city
    val address = listOfNotNull(street, city).joinToString(", ").ifBlank { "Nearby Campus Area" }
    val distance = calculateDistanceKm(userLat, userLon, elementLat, elementLon)
    return LibraryItem(
        id = elementId,
        name = name,
        address = address,
        distanceKm = distance,
        latitude = elementLat,
        longitude = elementLon
    )
}

private fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return Math.round(r * c * 10.0) / 10.0
}
