package com.pawsaver.app.core.network

import com.pawsaver.app.BuildKonfig
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.data.CustomApiException
import com.pawsaver.app.feature.login.data.ForgotPasswordBody
import com.pawsaver.app.feature.login.data.ForgotPasswordResponse
import com.pawsaver.app.feature.login.data.NewPasswordBody
import com.pawsaver.app.feature.login.data.NewPasswordResponse
import com.pawsaver.app.feature.login.data.ResetPasswordBody
import com.pawsaver.app.feature.login.data.ResetPasswordResponse
import com.pawsaver.app.feature.login.data.ShelterSignUpBody
import com.pawsaver.app.feature.login.data.ShelterSignUpResponse
import com.pawsaver.app.feature.login.data.SignInBody
import com.pawsaver.app.feature.login.data.SignInResponse
import com.pawsaver.app.feature.login.data.TokenRefreshBody
import com.pawsaver.app.feature.login.data.TokenRefreshResponse
import com.pawsaver.app.feature.login.data.UserSignUpBody
import com.pawsaver.app.feature.login.data.UserSignUpResponse
import com.pawsaver.app.feature.login.data.VerifyEmailBody
import com.pawsaver.app.feature.login.data.VerifyEmailResponse
import com.pawsaver.app.feature.main.data.AdoptionListingResponse
import com.pawsaver.app.feature.main.data.AdoptionListingsResponse
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.BookmarkBody
import com.pawsaver.app.feature.main.data.BookmarkResponse
import com.pawsaver.app.feature.main.data.LostListingResponse
import com.pawsaver.app.feature.main.data.LostListingsResponse
import com.pawsaver.app.feature.main.data.ProfileResponse
import com.pawsaver.app.feature.main.data.SpeciesResponse
import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import co.touchlab.kermit.Logger as KermitLogger
import io.ktor.client.plugins.logging.Logger as KtorLogger

class PawsaverApi(
    private val settings: Settings
) {
    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                isLenient = true
                ignoreUnknownKeys = true
                useAlternativeNames = false
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 15000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 15000
        }
        install(Logging) {
            logger = object : KtorLogger {
                override fun log(message: String) {
                    KermitLogger.i(message)
                }
            }
            level = LogLevel.ALL
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
        }
    }

    private suspend inline fun <reified T> safeApiCall(
        crossinline apiCall: suspend () -> HttpResponse
    ): Result<ApiData.Response<T>> {
        return try {
            val response = apiCall()
            if (response.status.isSuccess()) {
                val successData = response.body<T>()
                Result.success(ApiData.Response(successData))
            } else {
                val errorBody = response.body<ApiData.Error>()
                Result.failure(CustomApiException(errorBody))
            }
        } catch (e: ClientRequestException) {
            val errorBody = e.response.body<ApiData.Error>()
            Result.failure(CustomApiException(errorBody))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun HttpRequestBuilder.addAuthToken() {
        settings.getStringOrNull("accessToken")?.let {
            header("Authorization", "Bearer $it")
        }
    }

    suspend fun login(email: String, password: String): Result<ApiData.Response<SignInResponse>> {
        return safeApiCall<SignInResponse> {
            httpClient.post(LOGIN_ENDPOINT) {
                setBody(SignInBody(email, password))
            }
        }.also {
            it.onSuccess { response ->
                settings.putString("accessToken", response.data.access)
                settings.putString("refreshToken", response.data.refresh)
            }
        }
    }

    suspend fun refreshToken(token: String): Result<ApiData.Response<TokenRefreshResponse>> {
        return safeApiCall<TokenRefreshResponse> {
            httpClient.post("${BuildKonfig.API_URL}/token-refresh") {
                setBody(TokenRefreshBody(token))
            }
        }.also {
            it
                .onSuccess { response ->
                    settings.putString("accessToken", response.data.access)
                    settings.putString("refreshToken", response.data.refresh)
                }
                .onFailure {
                    settings.remove("accessToken")
                    settings.remove("refreshToken")
                }
        }
    }

    suspend fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        phone: String
    ): Result<ApiData.Response<UserSignUpResponse>> {
        return safeApiCall {
            httpClient.post(REGISTER_ENDPOINT) {
                setBody(UserSignUpBody(firstName, lastName, email, password, phone))
            }
        }
    }

    suspend fun registerShelter(
        email: String,
        name: String,
        registrationNumber: String,
        phone: String,
        password: String,
    ): Result<ApiData.Response<ShelterSignUpResponse>> {
        return safeApiCall {
            httpClient.post(REGISTER_SHELTER_ENDPOINT) {
                setBody(ShelterSignUpBody(email, name, registrationNumber, phone, password))
            }
        }
    }

    suspend fun verify(
        email: String,
        code: String,
    ): Result<ApiData.Response<VerifyEmailResponse>> {
        return safeApiCall {
            httpClient.post(VERIFY_ENDPOINT) {
                setBody(VerifyEmailBody(email, code))
            }
        }
    }

    suspend fun forgotPassword(
        email: String,
    ): Result<ApiData.Response<ForgotPasswordResponse>> {
        return safeApiCall {
            httpClient.post(FORGOT_PASSWORD_ENDPOINT) {
                setBody(ForgotPasswordBody(email))
            }
        }
    }

    suspend fun resetPassword(
        resetCode: String,
        encodedPk: String,
    ): Result<ApiData.Response<ResetPasswordResponse>> {
        return safeApiCall {
            httpClient.post("$RESET_PASSWORD_ENDPOINT/${encodedPk}") {
                setBody(ResetPasswordBody(resetCode))
            }
        }
    }

    suspend fun setNewPassword(
        newPassword: String,
        encodedPk: String,
        token: String,
    ): Result<ApiData.Response<NewPasswordResponse>> {
        return safeApiCall {
            httpClient.post("$SET_NEW_PASSWORD_ENDPOINT/${encodedPk}/${token}") {
                setBody(NewPasswordBody(newPassword))
            }
        }
    }

    suspend fun getAdoptionListings(
        page: Int,
        type: String?,
        breed: String?,
        gender: String?,
        minAge: Int?,
        maxAge: Int?,
        minWeight: Float?,
        maxWeight: Float?,
        search: String?,
        isVaccinated: Boolean?
    ): Result<ApiData.Response<AdoptionListingsResponse>> {
        return safeApiCall {
            httpClient.get(ADOPTION_LISTINGS_ENDPOINT) {
                addAuthToken()
                parameter("page", page)
                type?.let { parameter("type", it) }
                breed?.let { parameter("breed", it) }
                gender?.let { parameter("gender", it) }
                minAge?.let { parameter("min_age", it) }
                maxAge?.let { parameter("max_age", it) }
                minWeight?.let { parameter("min_weight", it) }
                maxWeight?.let { parameter("max_weight", it) }
                search?.let { parameter("search", it) }
                isVaccinated?.let { parameter("is_vaccinated", it) }
            }
        }
    }

    suspend fun getAdoptionListing(
        id: Int,
    ): Result<ApiData.Response<AdoptionListingResponse>> {
        return safeApiCall {
            httpClient.get("$ADOPTION_LISTING_ENDPOINT/$id") {
                addAuthToken()
            }
        }
    }

    suspend fun addAdoptionListing(
        name: String,
        type: String,
        breed: String,
        birthDate: String,
        weight: Double,
        gender: String,
        photo: ByteArray,
        photoName: String,
        description: String,
        isVaccinated: Boolean
    ): Result<ApiData.Response<Any>> {
        return safeApiCall {
            httpClient.post(ADD_ADOPTION_LISTING_ENDPOINT) {
                addAuthToken()
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("name", name)
                            append("type", type)
                            append("breed", breed)
                            append("birth_date", birthDate)
                            append("weight", weight)
                            append("gender", gender)
                            append("photo", photo, Headers.build {
                                append(HttpHeaders.ContentType, "image/*")
                                append(HttpHeaders.ContentDisposition, "filename=\"${photoName}\"")
                            })
                            append("description", description)
                            append("is_vaccinated", isVaccinated)
                        }
                    )
                )
            }
        }
    }

    suspend fun bookmark(
        id: Int,
    ): Result<ApiData.Response<BookmarkResponse>> {
        return safeApiCall {
            httpClient.post(ADOPTION_BOOKMARK_ENDPOINT) {
                addAuthToken()
                setBody(BookmarkBody(id))
            }
        }
    }

    suspend fun unmark(
        id: Int,
    ): Result<ApiData.Response<BookmarkResponse>> {
        return safeApiCall {
            httpClient.post(UNMARK_BOOKMARK_ENDPOINT) {
                addAuthToken()
                setBody(BookmarkBody(id))
            }
        }
    }

    suspend fun getBookmarks(
        page: Int,
    ): Result<ApiData.Response<AdoptionListingsResponse>> {
        return safeApiCall {
            httpClient.get(BOOKMARKS_ENDPOINT) {
                addAuthToken()
                parameter("page", page)
            }
        }
    }

    suspend fun getLostListings(
        page: Int,
        latitude: Float?,
        longitude: Float?
    ): Result<ApiData.Response<LostListingsResponse>> {
        return safeApiCall {
            httpClient.get(LOST_LISTINGS_ENDPOINT) {
                addAuthToken()
                parameter("page", page)
                if (latitude != null && longitude != null) {
                    parameter("user_latitude", latitude)
                    parameter("user_longitude", longitude)
                }
            }
        }
    }

    suspend fun addLostListing(
        name: String,
        type: String,
        breed: String,
        birthDate: String,
        weight: Double,
        gender: String,
        photo: ByteArray,
        photoName: String,
        description: String,
        isVaccinated: Boolean,
        lastSeenLocation: Pair<String, String>,
        lastSeenDate: String
    ): Result<ApiData.Response<AdoptionListingsResponse>> {
        return safeApiCall {
            httpClient.post(ADD_LOST_LISTINGS_ENDPOINT) {
                addAuthToken()
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append("name", name)
                            append("type", type)
                            append("breed", breed)
                            append("birth_date", birthDate)
                            append("weight", weight)
                            append("gender", gender)
                            append("photo", photo, Headers.build {
                                append(HttpHeaders.ContentType, "image/*")
                                append(HttpHeaders.ContentDisposition, "filename=\"${photoName}\"")
                            })
                            append("description", description)
                            append("is_vaccinated", isVaccinated)
                            append("last_seen_location_longitude", lastSeenLocation.first)
                            append("last_seen_location_latitude", lastSeenLocation.second)
                            append("last_seen_date", lastSeenDate)
                        }
                    )
                )
            }
        }
    }

    suspend fun getLostListing(
        id: Int,
    ): Result<ApiData.Response<LostListingResponse>> {
        return safeApiCall {
            httpClient.get("$LOST_LISTING_ENDPOINT/$id") {
                addAuthToken()
            }
        }
    }

    suspend fun profile(): Result<ApiData.Response<ProfileResponse>> {
        return safeApiCall {
            httpClient.get(PROFILE_ENDPOINT) {
                addAuthToken()
            }
        }
    }

    suspend fun species(type: String): Result<ApiData.Response<SpeciesResponse>> {
        return safeApiCall {
            httpClient.get(SPECIES_ENDPOINT) {
                addAuthToken()
            }
        }
    }

    suspend fun myAds(): Result<ApiData.Response<AdoptionListingsResponse>> {
        return safeApiCall {
            httpClient.get(MY_ADS_ENDPOINT) {
                addAuthToken()
            }
        }
    }

    companion object {
        val LOGIN_ENDPOINT = "${BuildKonfig.API_URL}/login"
        val REGISTER_ENDPOINT = "${BuildKonfig.API_URL}/register"
        val REGISTER_SHELTER_ENDPOINT = "${BuildKonfig.API_URL}/register_shelter"
        val VERIFY_ENDPOINT = "${BuildKonfig.API_URL}/verify"
        val FORGOT_PASSWORD_ENDPOINT = "${BuildKonfig.API_URL}/password-reset"
        val RESET_PASSWORD_ENDPOINT = "${BuildKonfig.API_URL}/password-reset/verify-code"
        val SET_NEW_PASSWORD_ENDPOINT = "${BuildKonfig.API_URL}/password-reset-confirm"

        val ADOPTION_LISTINGS_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/adoptions"
        val ADD_ADOPTION_LISTING_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/adoptions/add"
        val ADOPTION_BOOKMARK_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/bookmark"
        val UNMARK_BOOKMARK_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/unmark"
        val ADOPTION_LISTING_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/adoptions"
        val LOST_LISTINGS_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/lost"
        val LOST_LISTING_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/lost"
        val ADD_LOST_LISTINGS_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/lost/add"

        val PROFILE_ENDPOINT = "${BuildKonfig.API_URL}/user/me"
        val MY_ADS_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/adoptions/my"
        val BOOKMARKS_ENDPOINT = "${BuildKonfig.API_URL}/user/listings/get-bookmarks"

        val SPECIES_ENDPOINT = "${BuildKonfig.API_URL}/species"
    }
}