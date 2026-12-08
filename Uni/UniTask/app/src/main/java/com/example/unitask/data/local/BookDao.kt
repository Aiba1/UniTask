package com.example.unitask.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books WHERE topic = :topic ORDER BY position")
    fun observeBooks(topic: String): Flow<List<BookEntity>>

    @Upsert
    suspend fun upsertBooks(books: List<BookEntity>)

    @Query("DELETE FROM books WHERE topic = :topic")
    suspend fun deleteByTopic(topic: String)

    @Transaction
    suspend fun replaceTopic(topic: String, books: List<BookEntity>) {
        deleteByTopic(topic)
        upsertBooks(books)
    }
}
