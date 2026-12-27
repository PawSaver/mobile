package com.pawsaver.app.auth.navigation

import kotlinx.serialization.Serializable

@Serializable
data object SignInScreenRoute

@Serializable
data object UserSignUpScreenRoute

@Serializable
data object ShelterSignUpScreenRoute

@Serializable
data class VerifyEmailScreenRoute(val email: String)

@Serializable
data object ForgotPasswordScreenRoute

@Serializable
data class ResetPasswordScreenRoute(val encodedPk: String)

@Serializable
data class NewPasswordScreenRoute(val encodedPk: String, val resetToken: String)
