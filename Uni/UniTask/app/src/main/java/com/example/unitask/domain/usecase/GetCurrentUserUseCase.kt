package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.AuthUser
import com.example.unitask.domain.repository.AuthRepository

class GetCurrentUserUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): AuthUser? = authRepository.getCurrentUser()
}
