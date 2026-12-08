package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.R
import com.example.unitask.domain.model.ThemeMode
import com.example.unitask.domain.usecase.ObserveUserPreferencesUseCase
import com.example.unitask.domain.usecase.SetThemeModeUseCase
import com.example.unitask.presentation.state.UiEvent
import com.example.unitask.presentation.state.launchWithMessages
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    /** Null until the saved setting has been read. */
    val themeMode: ThemeMode? = null
)

class SettingsViewModel(
    observeUserPreferencesUseCase: ObserveUserPreferencesUseCase,
    private val setThemeModeUseCase: SetThemeModeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    init {
        observeUserPreferencesUseCase()
            .onEach { preferences -> _uiState.update { it.copy(themeMode = preferences.themeMode) } }
            .launchIn(viewModelScope)
    }

    fun onThemeModeSelected(themeMode: ThemeMode) {
        viewModelScope.launchWithMessages(_events, errorRes = R.string.settings_save_failed) {
            setThemeModeUseCase(themeMode)
        }
    }
}
