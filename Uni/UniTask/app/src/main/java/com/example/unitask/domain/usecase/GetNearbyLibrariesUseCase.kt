package com.example.unitask.domain.usecase

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.location.LocationProvider
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository

/** The location permission has to be granted before this is called. */
class GetNearbyLibrariesUseCase(
    private val locationProvider: LocationProvider,
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(): NetworkResult<List<LibraryItem>> {
        val location = locationProvider.getCurrentLocation()
            ?: return NetworkResult.Error(AppError.LOCATION_UNAVAILABLE)
        return taskRepository.fetchNearbyLibraries(location.latitude, location.longitude)
    }
}
