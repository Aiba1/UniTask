package com.example.unitask.domain.repository

import com.example.unitask.domain.model.BookDoc
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    /** Books cached for [topic]; emits again after every successful [refreshBooks]. */
    fun observeBooks(topic: String): Flow<List<BookDoc>>

    /** Loads [topic] from the network into the cache and returns how many books were stored. */
    suspend fun refreshBooks(topic: String): NetworkResult<Int>
}
