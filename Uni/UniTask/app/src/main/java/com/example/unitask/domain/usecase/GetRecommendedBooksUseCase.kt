package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository

class GetRecommendedBooksUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(query: String = "computer science"): NetworkResult<List<BookDoc>> {
        return taskRepository.fetchRecommendedBooks(query)
    }
}
