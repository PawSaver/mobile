package com.pawsaver.app.data.model

data class FieldError(val identifier: String?, val message: String)

data class ApiError(val errors: List<FieldError> = listOf(defaultFieldError())) {
    val message: String
        get() = errors.firstOrNull()?.message ?: DEFAULT_ERROR_MESSAGE

    fun messageFor(identifier: String): String? = errors.firstOrNull { it.identifier == identifier }?.message

    companion object {
        const val DEFAULT_ERROR_MESSAGE =
            "Could not complete your request. Check your connection and try again."

        private fun defaultFieldError(): FieldError = FieldError(
            identifier = "unknown",
            message = DEFAULT_ERROR_MESSAGE
        )

        fun fromMessage(message: String?): ApiError = ApiError(
            errors = listOf(
                FieldError(
                    identifier = "unknown",
                    message = message.takeUnless { it.isNullOrBlank() } ?: DEFAULT_ERROR_MESSAGE
                )
            )
        )
    }
}

class ApiException(val apiError: ApiError) : Exception(apiError.message)
