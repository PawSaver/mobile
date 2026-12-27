package com.pawsaver.app.auth.data.usecases

import com.pawsaver.app.auth.domain.repository.AuthRepository
import com.pawsaver.app.auth.domain.usecases.ContinueAsGuestUseCase
import com.pawsaver.app.auth.domain.usecases.ForgotPasswordUseCase
import com.pawsaver.app.auth.domain.usecases.LoginUseCase
import com.pawsaver.app.auth.domain.usecases.RegisterShelterUseCase
import com.pawsaver.app.auth.domain.usecases.RegisterUserUseCase
import com.pawsaver.app.auth.domain.usecases.ResetPasswordUseCase
import com.pawsaver.app.auth.domain.usecases.SetNewPasswordUseCase
import com.pawsaver.app.auth.domain.usecases.VerifyEmailUseCase
import com.pawsaver.app.data.model.AuthTokens
import com.pawsaver.app.data.model.PasswordResetResult

internal class LoginUseCaseImpl(private val repository: AuthRepository) : LoginUseCase {
    override suspend fun invoke(email: String, password: String, rememberMe: Boolean): Result<AuthTokens> =
        repository.login(email, password, rememberMe)
}

internal class ContinueAsGuestUseCaseImpl(private val repository: AuthRepository) : ContinueAsGuestUseCase {
    override fun invoke() = repository.continueAsGuest()
}

internal class RegisterUserUseCaseImpl(private val repository: AuthRepository) : RegisterUserUseCase {
    override suspend fun invoke(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String
    ): Result<Unit> = repository.registerUser(firstName, lastName, email, password, phone)
}

internal class RegisterShelterUseCaseImpl(private val repository: AuthRepository) : RegisterShelterUseCase {
    override suspend fun invoke(
        email: String,
        name: String,
        registrationNumber: String,
        phone: String,
        password: String
    ): Result<Unit> = repository.registerShelter(email, name, registrationNumber, phone, password)
}

internal class VerifyEmailUseCaseImpl(private val repository: AuthRepository) : VerifyEmailUseCase {
    override suspend fun invoke(email: String, code: String): Result<Unit> = repository.verifyEmail(email, code)
}

internal class ForgotPasswordUseCaseImpl(private val repository: AuthRepository) : ForgotPasswordUseCase {
    override suspend fun invoke(email: String): Result<PasswordResetResult> = repository.forgotPassword(email)
}

internal class ResetPasswordUseCaseImpl(private val repository: AuthRepository) : ResetPasswordUseCase {
    override suspend fun invoke(resetCode: String, encodedPk: String): Result<PasswordResetResult> =
        repository.resetPassword(resetCode, encodedPk)
}

internal class SetNewPasswordUseCaseImpl(private val repository: AuthRepository) : SetNewPasswordUseCase {
    override suspend fun invoke(newPassword: String, encodedPk: String, token: String): Result<Unit> =
        repository.setNewPassword(newPassword, encodedPk, token)
}
