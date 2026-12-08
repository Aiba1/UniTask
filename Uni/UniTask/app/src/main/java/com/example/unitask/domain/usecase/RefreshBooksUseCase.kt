package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.BookRepository
import com.example.unitask.domain.repository.NetworkResult

class RefreshBooksUseCase(
    private val bookRepository: BookRepository
) {
    suspend operator fun invoke(topic: String): NetworkResult<Int> = bookRepository.refreshBooks(topic)
}
