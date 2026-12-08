package com.example.unitask.presentation.viewmodel

import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.model.AuthUser
import com.example.unitask.domain.repository.AuthRepository
import com.example.unitask.domain.usecase.SignInUseCase
import com.example.unitask.domain.usecase.SignOutUseCase
import com.example.unitask.domain.usecase.SignUpUseCase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

fun Throwable.toUserMessage(): String = when (this) {
    is FirebaseAuthWeakPasswordException -> "Password must be at least 6 characters long."
    is FirebaseAuthInvalidCredentialsException -> "Incorrect email or password."
    is FirebaseAuthUserCollisionException -> "An account with this email already exists."
    is FirebaseNetworkException -> "No network connection. Please try again."
    else -> message ?: "Something went wrong. Please try again."
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    companion object {
        private const val TAG = "UniTaskVM"
    }

    val currentUserId: String?
        get() = authRepository.currentUserId

    val uid: StateFlow<String?> = authRepository.authState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = authRepository.currentUserId
    )

    val currentUser: AuthUser?
        get() = authRepository.getCurrentUser()

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var displayName by mutableStateOf("")
        private set

    var isSignUpMode by mutableStateOf(false)
        private set

    var isPasswordVisible by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun logScreen(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
    }

    fun onEmailChange(newEmail: String) {
        email = newEmail
        errorMessage = null
    }

    fun onPasswordChange(newPassword: String) {
        password = newPassword
        errorMessage = null
    }

    fun onDisplayNameChange(newName: String) {
        displayName = newName
        errorMessage = null
    }

    fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
    }

    fun toggleAuthMode() {
        isSignUpMode = !isSignUpMode
        errorMessage = null
    }

    fun clearError() {
        errorMessage = null
    }

    fun submit() {
        if (!validateInputs()) return

        isLoading = true
        errorMessage = null
        Log.d(TAG, "submit: starting auth mode=${if (isSignUpMode) "signUp" else "signIn"} for email=$email")

        viewModelScope.launch {
            try {
                if (isSignUpMode) {
                    signUpUseCase(email = email, password = password, displayName = displayName)
                } else {
                    signInUseCase(email = email, password = password)
                }
                Log.d(TAG, "submit success: currentUserId=${authRepository.currentUserId}")
            } catch (e: CancellationException) {
                Log.d(TAG, "submit cancelled")
                throw e
            } catch (e: Throwable) {
                Log.e(TAG, "submit error: ${e.message}", e)
                errorMessage = e.toUserMessage()
            } finally {
                isLoading = false
            }
        }
    }

    fun signOut() {
        Log.d(TAG, "signOut: signing out user $currentUserId")
        signOutUseCase()
        email = ""
        password = ""
        displayName = ""
        errorMessage = null
    }

    private fun validateInputs(): Boolean {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            errorMessage = "Please enter an Email"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errorMessage = "Please enter a valid Email address"
            return false
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters"
            return false
        }
        if (isSignUpMode && displayName.trim().isEmpty()) {
            errorMessage = "Please enter your name"
            return false
        }
        return true
    }
}
