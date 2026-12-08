package com.example.unitask.domain.usecase

enum class AuthInputError { EMAIL_EMPTY, EMAIL_INVALID, PASSWORD_TOO_SHORT, NAME_EMPTY }

data class AuthInputValidation(
    val emailError: AuthInputError?,
    val passwordError: AuthInputError?,
    val nameError: AuthInputError?
) {
    val isValid: Boolean
        get() = emailError == null && passwordError == null && nameError == null
}

class ValidateAuthInputUseCase {

    operator fun invoke(
        email: String,
        password: String,
        displayName: String,
        isSignUp: Boolean
    ): AuthInputValidation {
        val trimmedEmail = email.trim()
        return AuthInputValidation(
            emailError = when {
                trimmedEmail.isEmpty() -> AuthInputError.EMAIL_EMPTY
                !EMAIL_REGEX.matches(trimmedEmail) -> AuthInputError.EMAIL_INVALID
                else -> null
            },
            passwordError = AuthInputError.PASSWORD_TOO_SHORT.takeIf { password.length < MIN_PASSWORD_LENGTH },
            nameError = AuthInputError.NAME_EMPTY.takeIf { isSignUp && displayName.isBlank() }
        )
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
        val EMAIL_REGEX = Regex(
            "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+"
        )
    }
}
