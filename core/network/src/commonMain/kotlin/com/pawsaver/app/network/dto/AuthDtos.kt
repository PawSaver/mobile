package com.pawsaver.app.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDto(
    @SerialName("errors")
    val errors: List<FieldErrorDto>? = null
)

@Serializable
data class FieldErrorDto(val identifier: String? = null, val message: String)

@Serializable
data class MessageDto(val message: String = "")

@Serializable
data class SignInRequestDto(val email: String, val password: String)

@Serializable
data class AuthTokensDto(val refresh: String, val access: String)

@Serializable
data class TokenRefreshRequestDto(
    @SerialName("refresh_token")
    val refreshToken: String
)

@Serializable
data class UserSignUpRequestDto(
    @SerialName("first_name")
    val firstName: String,
    @SerialName("last_name")
    val lastName: String,
    val email: String,
    val password: String,
    val phone: String
)

@Serializable
data class ShelterSignUpRequestDto(
    val email: String,
    val name: String,
    @SerialName("registration_number")
    val registrationNumber: String,
    val phone: String,
    val password: String
)

@Serializable
data class VerifyEmailRequestDto(val email: String, val code: String)

@Serializable
data class ForgotPasswordRequestDto(val email: String)

@Serializable
data class ForgotPasswordResponseDto(val message: String = "", val identifier: String)

@Serializable
data class ResetPasswordRequestDto(
    @SerialName("reset_code")
    val resetCode: String
)

@Serializable
data class ResetPasswordResponseDto(
    val message: String = "",
    val identifier: String,
    @SerialName("reset_token")
    val resetToken: String
)

@Serializable
data class NewPasswordRequestDto(
    @SerialName("new_password")
    val newPassword: String
)

@Serializable
data class BookmarkRequestDto(
    @SerialName("listing_id")
    val listingId: Int
)
