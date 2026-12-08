package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow

class GetRecommendedBooksUseCase(
    private val bookRepository: BookRepository
) {
    operator fun invoke(topic: String): Flow<List<BookDoc>> = bookRepository.observeBooks(topic)
}
