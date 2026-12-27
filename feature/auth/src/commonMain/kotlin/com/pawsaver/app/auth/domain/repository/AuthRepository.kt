package com.pawsaver.app.auth.domain.repository

import com.pawsaver.app.data.model.AuthTokens
import com.pawsaver.app.data.model.PasswordResetResult

internal interface AuthRepository {
    suspend fun login(email: String, password: String, rememberMe: Boolean): Result<AuthTokens>
    fun continueAsGuest()
    suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String
    ): Result<Unit>
    suspend fun registerShelter(
        email: String,
        name: String,
        registrationNumber: String,
        phone: String,
        password: String
    ): Result<Unit>
    suspend fun verifyEmail(email: String, code: String): Result<Unit>
    suspend fun forgotPassword(email: String): Result<PasswordResetResult>
    suspend fun resetPassword(resetCode: String, encodedPk: String): Result<PasswordResetResult>
    suspend fun setNewPassword(newPassword: String, encodedPk: String, token: String): Result<Unit>
}
