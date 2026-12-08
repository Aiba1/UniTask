package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.analytics.AnalyticsTracker
import com.example.unitask.domain.usecase.GetCurrentUserUseCase
import com.example.unitask.domain.usecase.ObserveCurrentUserUseCase
import com.example.unitask.domain.usecase.SignOutUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SessionUiState(
    val userId: String? = null
) {
    val isSignedIn: Boolean
        get() = userId != null
}

/** App-level state: who is signed in. Decides between the login and the main part of the graph. */
class SessionViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    getCurrentUserUseCase: GetCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val analytics: AnalyticsTracker
) : ViewModel() {

    val uiState: StateFlow<SessionUiState> = observeCurrentUserUseCase()
        .map { SessionUiState(userId = it?.uid) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = SessionUiState(userId = getCurrentUserUseCase()?.uid)
        )

    fun onScreenShown(screenName: String) {
        analytics.logScreen(screenName)
    }

    fun onSignOutClick() {
        signOutUseCase()
    }
}
