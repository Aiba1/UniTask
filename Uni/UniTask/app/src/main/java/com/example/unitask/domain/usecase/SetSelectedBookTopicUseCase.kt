package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.UserPreferencesRepository

class SetSelectedBookTopicUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend operator fun invoke(topic: String) = userPreferencesRepository.setSelectedBookTopic(topic)
}
