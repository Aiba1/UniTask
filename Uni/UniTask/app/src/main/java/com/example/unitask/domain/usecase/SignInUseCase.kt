package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.AuthRepository

class SignInUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String) {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isEmpty()) {
            throw IllegalArgumentException("Email cannot be empty")
        }
        if (password.length < 6) {
            throw IllegalArgumentException("Password must be at least 6 characters")
        }
        authRepository.signIn(trimmedEmail, password)
    }
}
