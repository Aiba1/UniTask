package com.example.unitask.domain.repository

import com.example.unitask.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /** Emits the signed-in user (null when signed out), including display name updates. */
    val currentUser: Flow<AuthUser?>
    fun getCurrentUser(): AuthUser?
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String, displayName: String = "")
    suspend fun saveFcmToken()
    fun signOut()
}
