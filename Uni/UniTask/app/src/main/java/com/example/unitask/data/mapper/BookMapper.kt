package com.example.unitask.data.mapper

import com.example.unitask.data.remote.dto.BookDto
import com.example.unitask.domain.model.BookDoc

fun BookDto.toDomain(): BookDoc = BookDoc(
    key = key,
    title = title,
    authorNames = authorNames,
    firstPublishYear = firstPublishYear
)
