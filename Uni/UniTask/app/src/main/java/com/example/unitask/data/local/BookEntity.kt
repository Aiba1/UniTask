package com.example.unitask.data.local

import androidx.room.Entity

/** A book cached for a topic. The same book may appear under several topics. */
@Entity(tableName = "books", primaryKeys = ["topic", "bookKey"])
data class BookEntity(
    val topic: String,
    val bookKey: String,
    /** Order in the API response, which is sorted by relevance. */
    val position: Int,
    val title: String?,
    /** Author names separated by line breaks. */
    val authorNames: String?,
    val firstPublishYear: Int?
)
