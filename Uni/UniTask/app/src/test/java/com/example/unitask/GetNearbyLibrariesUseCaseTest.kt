package com.example.unitask

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.location.GeoPoint
import com.example.unitask.domain.location.LocationProvider
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.usecase.GetNearbyLibrariesUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetNearbyLibrariesUseCaseTest {

    private val repository = FakeTaskRepository()

    @Test
    fun searchesAroundCurrentLocation() = runTest {
        val result = useCase(GeoPoint(43.2, 76.9))()

        assertEquals(NetworkResult.Success(emptyList<Nothing>()), result)
        assertEquals(GeoPoint(43.2, 76.9), repository.librariesRequestedAt)
    }

    @Test
    fun unknownLocationIsReportedWithoutNetworkRequest() = runTest {
        assertEquals(NetworkResult.Error(AppError.LOCATION_UNAVAILABLE), useCase(null)())
        assertNull(repository.librariesRequestedAt)
    }

    private fun useCase(location: GeoPoint?) = GetNearbyLibrariesUseCase(
        locationProvider = object : LocationProvider {
            override suspend fun getCurrentLocation() = location
        },
        taskRepository = repository
    )
}
