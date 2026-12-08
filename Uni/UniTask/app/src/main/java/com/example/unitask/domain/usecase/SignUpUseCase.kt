package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.AuthRepository

/** The input is expected to have passed [ValidateAuthInputUseCase]. */
class SignUpUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, displayName: String) {
        authRepository.signUp(email.trim(), password, displayName.trim())
    }
}
