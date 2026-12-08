package com.example.unitask.presentation.viewmodel

import android.util.Log
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.R
import com.example.unitask.domain.usecase.AuthInputError
import com.example.unitask.domain.usecase.SignInUseCase
import com.example.unitask.domain.usecase.SignUpUseCase
import com.example.unitask.domain.usecase.ValidateAuthInputUseCase
import com.example.unitask.presentation.state.toMessageRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@StringRes
private fun AuthInputError.toMessageRes(): Int = when (this) {
    AuthInputError.EMAIL_EMPTY -> R.string.error_email_empty
    AuthInputError.EMAIL_INVALID -> R.string.error_email_invalid
    AuthInputError.PASSWORD_TOO_SHORT -> R.string.error_password_short
    AuthInputError.NAME_EMPTY -> R.string.error_name_empty
}

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val displayName: String = "",
    val isSignUpMode: Boolean = false,
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val emailErrorRes: Int? = null,
    @param:StringRes val passwordErrorRes: Int? = null,
    @param:StringRes val nameErrorRes: Int? = null,
    @param:StringRes val generalErrorRes: Int? = null
)

class AuthViewModel(
    private val validateAuthInputUseCase: ValidateAuthInputUseCase,
    private val signInUseCase: SignInUseCase,
    private val signUpUseCase: SignUpUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _uiState.update { it.copy(email = newEmail, emailErrorRes = null, generalErrorRes = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, passwordErrorRes = null, generalErrorRes = null) }
    }

    fun onDisplayNameChange(newName: String) {
        _uiState.update { it.copy(displayName = newName, nameErrorRes = null, generalErrorRes = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleAuthMode() {
        _uiState.update {
            it.copy(
                isSignUpMode = !it.isSignUpMode,
                emailErrorRes = null,
                passwordErrorRes = null,
                nameErrorRes = null,
                generalErrorRes = null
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
                emailErrorRes = validation.emailError?.toMessageRes(),
                passwordErrorRes = validation.passwordError?.toMessageRes(),
                nameErrorRes = validation.nameError?.toMessageRes(),
                generalErrorRes = null,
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
                _uiState.update { it.copy(isLoading = false, generalErrorRes = e.toMessageRes()) }
            }
        }
    }

    private companion object {
        const val TAG = "UniTaskVM"
    }
}
