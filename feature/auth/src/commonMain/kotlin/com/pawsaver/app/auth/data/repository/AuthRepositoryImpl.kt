package com.pawsaver.app.auth.data.repository

import com.pawsaver.app.auth.domain.repository.AuthRepository
import com.pawsaver.app.data.model.AuthTokens
import com.pawsaver.app.data.model.PasswordResetResult
import com.pawsaver.app.data.session.SessionManager
import com.pawsaver.app.network.PawsaverAuthApi

internal class AuthRepositoryImpl(private val api: PawsaverAuthApi, private val sessionManager: SessionManager) :
    AuthRepository {
    override suspend fun login(email: String, password: String, rememberMe: Boolean): Result<AuthTokens> =
        api.login(email, password).onSuccess { tokens ->
            sessionManager.saveTokens(tokens.access, tokens.refresh, rememberMe)
        }

    override fun continueAsGuest() {
        sessionManager.continueAsGuest()
    }

    override suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String
    ): Result<Unit> = api.registerUser(firstName, lastName, email, password, phone)

    override suspend fun registerShelter(
        email: String,
        name: String,
        registrationNumber: String,
        phone: String,
        password: String
    ): Result<Unit> = api.registerShelter(email, name, registrationNumber, phone, password)

    override suspend fun verifyEmail(email: String, code: String): Result<Unit> = api.verifyEmail(email, code)

    override suspend fun forgotPassword(email: String): Result<PasswordResetResult> = api.forgotPassword(email)

    override suspend fun resetPassword(resetCode: String, encodedPk: String): Result<PasswordResetResult> =
        api.resetPassword(resetCode, encodedPk)

    override suspend fun setNewPassword(newPassword: String, encodedPk: String, token: String): Result<Unit> =
        api.setNewPassword(newPassword, encodedPk, token)
}
