package com.example.unitask.data.repository

import android.util.Log
import com.example.unitask.data.error.mapErrors
import com.example.unitask.domain.model.AuthUser
import com.example.unitask.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : AuthRepository {

    companion object {
        private const val TAG = "UniTaskAuth"
        private const val FCM_TAG = "FCM"
    }

    // Firebase does not notify auth listeners about profile changes, so they are signalled here.
    private val profileUpdates = MutableStateFlow(0)

    private val authState: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid
            Log.d(TAG, "authState changed: uid=$uid")
            trySend(uid)
        }
        auth.addAuthStateListener(listener)
        awaitClose {
            auth.removeAuthStateListener(listener)
        }
    }

    override val currentUser: Flow<AuthUser?> =
        combine(authState, profileUpdates) { _, _ -> getCurrentUser() }.distinctUntilChanged()

    override fun getCurrentUser(): AuthUser? {
        val user = auth.currentUser ?: return null
        return AuthUser(
            uid = user.uid,
            email = user.email ?: "",
            displayName = user.displayName?.ifEmpty { null }
                ?: user.email?.substringBefore("@")
                ?: "Student"
        )
    }

    override suspend fun signIn(email: String, password: String) = mapErrors {
        Log.d(TAG, "signIn attempt for email=$email")
        auth.signInWithEmailAndPassword(email, password).await()
        Log.d(TAG, "signIn success for uid=${auth.currentUser?.uid}")
        saveFcmToken()
    }

    override suspend fun signUp(email: String, password: String, displayName: String) = mapErrors {
        Log.d(TAG, "signUp attempt for email=$email")
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user
        if (user != null && displayName.isNotBlank()) {
            val profileChange = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            user.updateProfile(profileChange).await()
            profileUpdates.update { it + 1 }
        }
        Log.d(TAG, "signUp success for uid=${user?.uid}")
        saveFcmToken()
    }

    override suspend fun saveFcmToken() {
        val uid = auth.currentUser?.uid ?: return
        try {
            val token = messaging.token.await()
            Log.d(FCM_TAG, "token=$token")
            firestore.collection("users").document(uid)
                .set(mapOf("fcmToken" to token), SetOptions.merge()).await()
            Log.d(FCM_TAG, "FCM token saved successfully for uid=$uid")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Push notifications are optional, so this must not fail the sign-in.
            Log.e(FCM_TAG, "Failed to save FCM token for uid=$uid", e)
        }
    }

    override fun signOut() {
        Log.d(TAG, "signOut called for uid=${auth.currentUser?.uid}")
        auth.signOut()
    }
}
