package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.UserPreferences
import com.example.unitask.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

class ObserveUserPreferencesUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> = userPreferencesRepository.preferences
}
