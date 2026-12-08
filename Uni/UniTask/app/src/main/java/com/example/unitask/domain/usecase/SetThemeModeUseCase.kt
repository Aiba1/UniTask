package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.repository.UserPreferencesRepository

class SetThemeModeUseCase(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    suspend operator fun invoke(themeMode: ThemeMode) = userPreferencesRepository.setThemeMode(themeMode)
}
