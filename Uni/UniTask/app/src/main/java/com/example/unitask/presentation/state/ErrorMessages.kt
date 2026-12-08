package com.example.unitask.presentation.state

import androidx.annotation.StringRes
import com.example.unitask.R
import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException

@StringRes
fun AppError.toMessageRes(): Int = when (this) {
    AppError.NO_NETWORK -> R.string.error_no_network
    AppError.TIMEOUT -> R.string.error_timeout
    AppError.SERVER -> R.string.error_server
    AppError.NOT_SIGNED_IN -> R.string.error_not_signed_in
    AppError.PERMISSION_DENIED -> R.string.error_permission_denied
    AppError.NOT_FOUND -> R.string.error_not_found
    AppError.LOCATION_UNAVAILABLE -> R.string.error_location_unavailable
    AppError.EMPTY_TITLE -> R.string.error_empty_title
    AppError.WEAK_PASSWORD -> R.string.error_password_short
    AppError.INVALID_CREDENTIALS -> R.string.error_invalid_credentials
    AppError.EMAIL_IN_USE -> R.string.error_email_in_use
    AppError.TOO_MANY_REQUESTS -> R.string.error_too_many_requests
    AppError.UNKNOWN -> R.string.error_unknown
}

@StringRes
fun Throwable.toMessageRes(): Int = ((this as? AppException)?.error ?: AppError.UNKNOWN).toMessageRes()
