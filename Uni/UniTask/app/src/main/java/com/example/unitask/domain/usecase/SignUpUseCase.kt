package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.AuthRepository

class SignUpUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, displayName: String) {
        val trimmedEmail = email.trim()
        val trimmedName = displayName.trim()
        if (trimmedEmail.isEmpty()) {
            throw IllegalArgumentException("Email cannot be empty")
        }
        if (password.length < 6) {
            throw IllegalArgumentException("Password must be at least 6 characters")
        }
        if (trimmedName.isEmpty()) {
            throw IllegalArgumentException("Name cannot be empty")
        }
        authRepository.signUp(trimmedEmail, password, trimmedName)
    }
}
