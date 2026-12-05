package com.babalegends.core.network

import kotlinx.serialization.Serializable

/**
 * Mirrors Spring Boot's ProblemDetail error payload returned by GlobalExceptionHandler.
 */
@Serializable
data class ProblemDetailDto(
    val status: Int? = null,
    val detail: String? = null,
    val errors: Map<String, String>? = null,
)
