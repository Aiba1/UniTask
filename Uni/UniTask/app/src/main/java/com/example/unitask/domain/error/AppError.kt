package com.example.unitask.domain.error

/** Everything that can go wrong from the user's point of view. The UI picks the text. */
enum class AppError {
    NO_NETWORK,
    TIMEOUT,
    SERVER,
    NOT_SIGNED_IN,
    PERMISSION_DENIED,
    NOT_FOUND,
    LOCATION_UNAVAILABLE,
    EMPTY_TITLE,
    WEAK_PASSWORD,
    INVALID_CREDENTIALS,
    EMAIL_IN_USE,
    TOO_MANY_REQUESTS,
    UNKNOWN
}

class AppException(val error: AppError, cause: Throwable? = null) : Exception(error.name, cause)
