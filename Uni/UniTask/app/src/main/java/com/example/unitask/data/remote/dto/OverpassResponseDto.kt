package com.example.unitask.data.remote.dto

import com.google.gson.annotations.SerializedName

data class OverpassResponseDto(
    @SerializedName("elements") val elements: List<OverpassElementDto>?
)

data class OverpassElementDto(
    @SerializedName("id") val id: Long?,
    @SerializedName("lat") val lat: Double?,
    @SerializedName("lon") val lon: Double?,
    @SerializedName("tags") val tags: OverpassTagsDto?
)

data class OverpassTagsDto(
    @SerializedName("name") val name: String?,
    @SerializedName("addr:street") val street: String?,
    @SerializedName("addr:city") val city: String?
)
