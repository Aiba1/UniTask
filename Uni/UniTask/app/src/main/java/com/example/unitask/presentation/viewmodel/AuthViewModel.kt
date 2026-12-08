package com.example.unitask.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.usecase.AuthInputError
import com.example.unitask.domain.usecase.SignInUseCase
import com.example.unitask.domain.usecase.SignUpUseCase
import com.example.unitask.domain.usecase.ValidateAuthInputUseCase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

fun Throwable.toUserMessage(): String = when (this) {
    is FirebaseAuthWeakPasswordException -> "Password must be at least 6 characters long."
    is FirebaseAuthInvalidCredentialsException -> "Incorrect email or password."
    is FirebaseAuthUserCollisionException -> "An account with this email already exists."
    is FirebaseNetworkException -> "No network connection. Please try again."
    else -> message ?: "Something went wrong. Please try again."
}

private fun AuthInputError.toUserMessage(): String = when (this) {
    AuthInputError.EMAIL_EMPTY -> "Please enter an email"
    AuthInputError.EMAIL_INVALID -> "Please enter a valid email address"
    AuthInputError.PASSWORD_TOO_SHORT -> "Password must be at least 6 characters"
    AuthInputError.NAME_EMPTY -> "Please enter your name"
}

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isSignUpMode: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val nameError: String? = null,
    val generalError: String? = null
)

class AuthViewModel(
    private val validateAuthInputUseCase: ValidateAuthInputUseCase,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, emailError = null, generalError = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, passwordError = null, generalError = null) }
    }

    fun onDisplayNameChange(newName: String) {
        _uiState.update { it.copy(displayName = newName, nameError = null, generalError = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleAuthMode() {
        _uiState.update {
            it.copy(
                isSignUpMode = !it.isSignUpMode,
                emailError = null,
                passwordError = null,
                nameError = null,
                generalError = null
            )
        }
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val validation = validateAuthInputUseCase(
            email = state.email,
            password = state.password,
            displayName = state.displayName,
            isSignUp = state.isSignUpMode
        )
        _uiState.update {
            it.copy(
                emailError = validation.emailError?.toUserMessage(),
                passwordError = validation.passwordError?.toUserMessage(),
                nameError = validation.nameError?.toUserMessage(),
                generalError = null,
                isLoading = validation.isValid
            )
        }
        if (!validation.isValid) return

        viewModelScope.launch {
            try {
                if (state.isSignUpMode) {
                    signUpUseCase(email = state.email, password = state.password, displayName = state.displayName)
                } else {
                    signInUseCase(email = state.email, password = state.password)
                }
                // This ViewModel outlives the login screen, so do not keep the credentials around.
                _uiState.value = AuthUiState()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Authentication failed", e)
                _uiState.update { it.copy(isLoading = false, generalError = e.toUserMessage()) }
            }
        }
    }

    private companion object {
        const val TAG = "UniTaskVM"
    }
}
