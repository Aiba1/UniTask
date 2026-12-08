package com.example.unitask.data.repository

import android.util.Log
import com.example.unitask.data.local.BookDao
import com.example.unitask.data.mapper.toDomain
import com.example.unitask.data.mapper.toEntity
import com.example.unitask.data.remote.api.OpenLibraryApi
import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.repository.BookRepository
import com.example.unitask.domain.repository.NetworkResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException

class BookRepositoryImpl(
    private val openLibraryApi: OpenLibraryApi,
    private val bookDao: BookDao
) : BookRepository {

    override fun observeBooks(topic: String): Flow<List<BookDoc>> =
        bookDao.observeBooks(topic).map { entities -> entities.map { it.toDomain() } }

    override suspend fun refreshBooks(topic: String): NetworkResult<Int> {
        return try {
            val response = openLibraryApi.searchBooks(query = topic, limit = BOOKS_PER_TOPIC)
            val entities = response.docs.orEmpty().mapIndexedNotNull { index, dto ->
                dto.toDomain().toEntity(topic = topic, position = index)
            }
            bookDao.replaceTopic(topic, entities)
            NetworkResult.Success(entities.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.w(TAG, "refreshBooks failed for topic=$topic", e)
            NetworkResult.Error("No internet connection. Please check your network and try again.")
        } catch (e: HttpException) {
            NetworkResult.Error("Server error (${e.code()}). Please try again later.")
        } catch (e: Exception) {
            NetworkResult.Error("An unexpected error occurred: ${e.localizedMessage}")
        }
    }

    private companion object {
        const val TAG = "UniTaskBooks"
        const val BOOKS_PER_TOPIC = 8
    }
}
