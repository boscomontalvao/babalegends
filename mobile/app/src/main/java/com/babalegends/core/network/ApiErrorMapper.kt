package com.babalegends.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Converts Retrofit HTTP exceptions and network throwables into a single [ApiError] hierarchy.
 */
@Singleton
class ApiErrorMapper @Inject constructor(
    private val json: Json,
) {
    fun mapApiError(throwable: Throwable): ApiError {
        if (throwable is CancellationException) throw throwable
        if (throwable is ApiError) return throwable
        if (throwable is IOException) return ApiError.Network(cause = throwable)

        if (throwable is HttpException) {
            val problemDetail = parseProblemDetail(throwable)
            val detail = problemDetail?.detail?.takeIf { it.isNotBlank() }

            return when (throwable.code()) {
                HTTP_BAD_REQUEST -> ApiError.Validation(
                    fieldErrors = problemDetail?.errors.orEmpty(),
                    detailMessage = detail,
                )
                HTTP_UNAUTHORIZED -> ApiError.Unauthorized()
                HTTP_FORBIDDEN -> ApiError.Forbidden()
                HTTP_NOT_FOUND -> ApiError.NotFound()
                HTTP_CONFLICT -> ApiError.Conflict(detailMessage = detail)
                else -> ApiError.Unexpected(cause = throwable)
            }
        }

        return ApiError.Unexpected(cause = throwable)
    }

    private fun parseProblemDetail(exception: HttpException): ProblemDetailDto? {
        val rawBody = runCatching { exception.response()?.errorBody()?.string() }.getOrNull()
        if (rawBody.isNullOrBlank()) return null
        return runCatching { json.decodeFromString<ProblemDetailDto>(rawBody) }.getOrNull()
    }

    companion object {
        private const val HTTP_BAD_REQUEST = 400
        private const val HTTP_UNAUTHORIZED = 401
        private const val HTTP_FORBIDDEN = 403
        private const val HTTP_NOT_FOUND = 404
        private const val HTTP_CONFLICT = 409
    }
}
