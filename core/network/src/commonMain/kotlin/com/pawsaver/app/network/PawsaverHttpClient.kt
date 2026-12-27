package com.pawsaver.app.network

import co.touchlab.kermit.Logger as KermitLogger
import com.pawsaver.app.data.model.ApiError
import com.pawsaver.app.data.model.ApiException
import com.pawsaver.app.data.session.SessionManager
import com.pawsaver.app.network.dto.ApiErrorDto
import com.pawsaver.app.network.dto.toDomain
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger as KtorLogger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

private const val TIMEOUT_MILLIS = 15_000L

class PawsaverHttpClient(private val sessionManager: SessionManager) {
    val httpClient: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    isLenient = true
                    ignoreUnknownKeys = true
                    useAlternativeNames = false
                }
            )
        }
        install(HttpTimeout) {
            requestTimeoutMillis = TIMEOUT_MILLIS
            connectTimeoutMillis = TIMEOUT_MILLIS
            socketTimeoutMillis = TIMEOUT_MILLIS
        }
        install(Logging) {
            logger = object : KtorLogger {
                override fun log(message: String) {
                    KermitLogger.i(message)
                }
            }
            level = LogLevel.INFO
        }
        defaultRequest {
            contentType(ContentType.Application.Json)
        }
    }

    fun HttpRequestBuilder.addAuthToken() {
        sessionManager.accessToken?.let { token ->
            header(HttpHeaders.Authorization, "Bearer $token")
        }
    }

    suspend inline fun <reified T> safeRequest(crossinline call: suspend () -> HttpResponse): Result<T> = try {
        val response = call()
        if (response.status.isSuccess()) {
            Result.success(response.body<T>())
        } else {
            Result.failure(parseApiException(response))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: ResponseException) {
        Result.failure(parseApiException(e.response))
    } catch (e: HttpRequestTimeoutException) {
        Result.failure(ApiException(ApiError.fromMessage(e.message)))
    } catch (e: UnresolvedAddressException) {
        Result.failure(ApiException(ApiError.fromMessage(e.message)))
    } catch (e: IOException) {
        Result.failure(ApiException(ApiError.fromMessage(e.message)))
    } catch (e: SerializationException) {
        Result.failure(ApiException(ApiError.fromMessage(e.message)))
    } catch (e: ContentConvertException) {
        Result.failure(ApiException(ApiError.fromMessage(e.message)))
    }

    suspend fun parseApiException(response: HttpResponse): ApiException = try {
        ApiException(response.body<ApiErrorDto>().toDomain())
    } catch (e: CancellationException) {
        throw e
    } catch (_: SerializationException) {
        fallbackApiException(response)
    } catch (_: ContentConvertException) {
        fallbackApiException(response)
    } catch (_: NoTransformationFoundException) {
        fallbackApiException(response)
    } catch (_: IOException) {
        fallbackApiException(response)
    }

    private fun fallbackApiException(response: HttpResponse): ApiException =
        ApiException(ApiError.fromMessage("Request failed with status ${response.status.value}."))
}
