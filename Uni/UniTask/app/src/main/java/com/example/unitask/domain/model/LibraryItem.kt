package com.example.unitask.domain.model

data class LibraryItem(
    val id: String,
    val name: String?,
    val address: String?,
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double
)
