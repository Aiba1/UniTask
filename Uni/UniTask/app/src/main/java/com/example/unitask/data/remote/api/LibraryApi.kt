package com.example.unitask.data.remote.api

import com.example.unitask.data.remote.dto.OverpassResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface LibraryApi {
    @GET("api/interpreter")
    suspend fun getNearbyLibraries(
        @Query("data") query: String
    ): OverpassResponseDto
}
