package com.pawsaver.app.network

import com.pawsaver.app.data.model.AuthTokens
import com.pawsaver.app.data.model.PasswordResetResult
import com.pawsaver.app.network.dto.AuthTokensDto
import com.pawsaver.app.network.dto.ForgotPasswordRequestDto
import com.pawsaver.app.network.dto.ForgotPasswordResponseDto
import com.pawsaver.app.network.dto.NewPasswordRequestDto
import com.pawsaver.app.network.dto.ResetPasswordRequestDto
import com.pawsaver.app.network.dto.ResetPasswordResponseDto
import com.pawsaver.app.network.dto.ShelterSignUpRequestDto
import com.pawsaver.app.network.dto.SignInRequestDto
import com.pawsaver.app.network.dto.TokenRefreshRequestDto
import com.pawsaver.app.network.dto.UserSignUpRequestDto
import com.pawsaver.app.network.dto.VerifyEmailRequestDto
import io.ktor.client.request.post
import io.ktor.client.request.setBody

class PawsaverAuthApi(private val client: PawsaverHttpClient) {
    suspend fun login(email: String, password: String): Result<AuthTokens> = client.safeRequest<AuthTokensDto> {
        client.httpClient.post(LOGIN_ENDPOINT) { setBody(SignInRequestDto(email, password)) }
    }.map { AuthTokens(access = it.access, refresh = it.refresh) }

    suspend fun refreshToken(refreshToken: String): Result<AuthTokens> = client.safeRequest<AuthTokensDto> {
        client.httpClient.post(REFRESH_ENDPOINT) { setBody(TokenRefreshRequestDto(refreshToken)) }
    }.map { AuthTokens(access = it.access, refresh = it.refresh) }

    suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String
    ): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(REGISTER_ENDPOINT) {
            setBody(UserSignUpRequestDto(firstName, lastName, email, password, phone))
        }
    }

    suspend fun registerShelter(
        email: String,
        name: String,
        registrationNumber: String,
        phone: String,
        password: String
    ): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(REGISTER_SHELTER_ENDPOINT) {
            setBody(ShelterSignUpRequestDto(email, name, registrationNumber, phone, password))
        }
    }

    suspend fun verifyEmail(email: String, code: String): Result<Unit> = client.safeRequest<Unit> {
        client.httpClient.post(VERIFY_ENDPOINT) { setBody(VerifyEmailRequestDto(email, code)) }
    }

    suspend fun forgotPassword(email: String): Result<PasswordResetResult> =
        client.safeRequest<ForgotPasswordResponseDto> {
            client.httpClient.post(FORGOT_PASSWORD_ENDPOINT) { setBody(ForgotPasswordRequestDto(email)) }
        }.map { PasswordResetResult(encodedPk = it.identifier) }

    suspend fun resetPassword(resetCode: String, encodedPk: String): Result<PasswordResetResult> =
        client.safeRequest<ResetPasswordResponseDto> {
            client.httpClient.post("$RESET_PASSWORD_ENDPOINT/$encodedPk") {
                setBody(ResetPasswordRequestDto(resetCode))
            }
        }.map { PasswordResetResult(encodedPk = it.identifier, resetToken = it.resetToken) }

    suspend fun setNewPassword(newPassword: String, encodedPk: String, token: String): Result<Unit> =
        client.safeRequest<Unit> {
            client.httpClient.post("$SET_NEW_PASSWORD_ENDPOINT/$encodedPk/$token") {
                setBody(NewPasswordRequestDto(newPassword))
            }
        }

    companion object {
        private val BASE_URL = BuildKonfig.API_URL
        val LOGIN_ENDPOINT = "$BASE_URL/login"
        val REFRESH_ENDPOINT = "$BASE_URL/token-refresh"
        val REGISTER_ENDPOINT = "$BASE_URL/register"
        val REGISTER_SHELTER_ENDPOINT = "$BASE_URL/register_shelter"
        val VERIFY_ENDPOINT = "$BASE_URL/verify"
        val FORGOT_PASSWORD_ENDPOINT = "$BASE_URL/password-reset"
        val RESET_PASSWORD_ENDPOINT = "$BASE_URL/password-reset/verify-code"
        val SET_NEW_PASSWORD_ENDPOINT = "$BASE_URL/password-reset-confirm"
    }
}
