package com.example.unitask.data.remote.api

import com.example.unitask.data.remote.dto.BookSearchResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String = "computer science",
        @Query("limit") limit: Int = 10
    ): BookSearchResponseDto
}
