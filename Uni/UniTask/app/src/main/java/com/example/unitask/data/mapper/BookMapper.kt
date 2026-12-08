package com.example.unitask.data.mapper

import com.example.unitask.data.local.BookEntity
import com.example.unitask.data.remote.dto.BookDto
import com.example.unitask.domain.model.BookDoc

private const val AUTHOR_SEPARATOR = "\n"

fun BookDto.toDomain(): BookDoc = BookDoc(
    key = key,
    title = title,
    authorNames = authorNames,
    firstPublishYear = firstPublishYear
)

/** Returns null for a book that has neither a key nor a title: there is nothing to show or identify. */
fun BookDoc.toEntity(topic: String, position: Int): BookEntity? {
    val bookKey = key ?: title ?: return null
    return BookEntity(
        topic = topic,
        bookKey = bookKey,
        position = position,
        title = title,
        authorNames = authorNames?.joinToString(AUTHOR_SEPARATOR),
        firstPublishYear = firstPublishYear
    )
}

fun BookEntity.toDomain(): BookDoc = BookDoc(
    key = bookKey,
    title = title,
    authorNames = authorNames?.split(AUTHOR_SEPARATOR),
    firstPublishYear = firstPublishYear
)
