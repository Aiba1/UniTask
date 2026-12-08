package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.usecase.ObserveUserPreferencesUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** [themeMode] is null until the saved setting has been read. */
data class ThemeUiState(val themeMode: ThemeMode? = null)

class ThemeViewModel(
    observeUserPreferencesUseCase: ObserveUserPreferencesUseCase
) : ViewModel() {

    val uiState: StateFlow<ThemeUiState> = observeUserPreferencesUseCase()
        .map { ThemeUiState(it.themeMode) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeUiState())
}
