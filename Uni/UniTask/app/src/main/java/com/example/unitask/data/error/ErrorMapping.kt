package com.example.unitask.data.error

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

fun Throwable.toAppError(): AppError = when (this) {
    is AppException -> error
    // Subclass of FirebaseAuthInvalidCredentialsException, so it has to be checked first.
    is FirebaseAuthWeakPasswordException -> AppError.WEAK_PASSWORD
    is FirebaseAuthInvalidCredentialsException,
    is FirebaseAuthInvalidUserException -> AppError.INVALID_CREDENTIALS
    is FirebaseAuthUserCollisionException -> AppError.EMAIL_IN_USE
    is FirebaseTooManyRequestsException -> AppError.TOO_MANY_REQUESTS
    is FirebaseNetworkException -> AppError.NO_NETWORK
    is FirebaseFirestoreException -> when (code) {
        FirebaseFirestoreException.Code.UNAVAILABLE -> AppError.NO_NETWORK
        FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AppError.TIMEOUT
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.PERMISSION_DENIED
        FirebaseFirestoreException.Code.UNAUTHENTICATED -> AppError.NOT_SIGNED_IN
        FirebaseFirestoreException.Code.NOT_FOUND -> AppError.NOT_FOUND
        else -> AppError.UNKNOWN
    }
    is SocketTimeoutException -> AppError.TIMEOUT
    is HttpException -> AppError.SERVER
    is IOException -> AppError.NO_NETWORK
    else -> AppError.UNKNOWN
}

fun Throwable.toAppException(): AppException =
    this as? AppException ?: AppException(toAppError(), this)

/** Runs [block] and rethrows its failures as [AppException], leaving cancellation alone. */
inline fun <T> mapErrors(block: () -> T): T = try {
    block()
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    throw e.toAppException()
}
