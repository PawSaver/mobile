package com.pawsaver.app.auth.domain.usecases

import com.pawsaver.app.data.model.AuthTokens
import com.pawsaver.app.data.model.PasswordResetResult

internal interface LoginUseCase {
    suspend operator fun invoke(email: String, password: String, rememberMe: Boolean): Result<AuthTokens>
}

internal interface ContinueAsGuestUseCase {
    operator fun invoke()
}

internal interface RegisterUserUseCase {
    suspend operator fun invoke(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String
    ): Result<Unit>
}

internal interface RegisterShelterUseCase {
    suspend operator fun invoke(
        email: String,
        name: String,
        registrationNumber: String,
        phone: String,
        password: String
    ): Result<Unit>
}

internal interface VerifyEmailUseCase {
    suspend operator fun invoke(email: String, code: String): Result<Unit>
}

internal interface ForgotPasswordUseCase {
    suspend operator fun invoke(email: String): Result<PasswordResetResult>
}

internal interface ResetPasswordUseCase {
    suspend operator fun invoke(resetCode: String, encodedPk: String): Result<PasswordResetResult>
}

internal interface SetNewPasswordUseCase {
    suspend operator fun invoke(newPassword: String, encodedPk: String, token: String): Result<Unit>
}
