package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.model.AuthUser
import com.example.unitask.domain.usecase.GetCurrentUserUseCase
import com.example.unitask.domain.usecase.ObserveCurrentUserUseCase
import com.example.unitask.domain.usecase.SignOutUseCase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class SessionUiState(
    val userId: String? = null,
    val displayName: String = "Student"
) {
    val isSignedIn: Boolean
        get() = userId != null
}

/** App-level state: who is signed in. Decides between the login and the main part of the graph. */
class SessionViewModel(
    observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    getCurrentUserUseCase: GetCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    val uiState: StateFlow<SessionUiState> = observeCurrentUserUseCase()
        .map { it.toSessionUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = getCurrentUserUseCase().toSessionUiState()
        )

    fun onScreenShown(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
    }

    fun onSignOutClick() {
        signOutUseCase()
    }

    private fun AuthUser?.toSessionUiState(): SessionUiState =
        if (this == null) SessionUiState() else SessionUiState(userId = uid, displayName = displayName)
}
