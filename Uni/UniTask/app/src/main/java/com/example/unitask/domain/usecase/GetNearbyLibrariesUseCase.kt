package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository

class GetNearbyLibrariesUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): NetworkResult<List<LibraryItem>> {
        return taskRepository.fetchNearbyLibraries(latitude, longitude)
    }
}
