package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.AuthRepository

/** The input is expected to have passed [ValidateAuthInputUseCase]. */
class SignInUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String) {
        authRepository.signIn(email.trim(), password)
    }
}
