package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.AuthUser
import com.example.unitask.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class ObserveCurrentUserUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<AuthUser?> = authRepository.currentUser
}
