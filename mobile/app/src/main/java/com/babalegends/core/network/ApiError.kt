package com.babalegends.core.network

import androidx.annotation.StringRes
import com.babalegends.R
import java.io.IOException

/**
 * Domain-level error representation mapped in one place from HTTP and network failures.
 */
sealed class ApiError(
    @param:StringRes @get:StringRes open val messageResId: Int,
    open val detailMessage: String? = null,
    override val cause: Throwable? = null,
) : Exception(detailMessage, cause) {

    class Validation(
        val fieldErrors: Map<String, String> = emptyMap(),
        override val detailMessage: String? = null,
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_invalid_input,
    ) : ApiError(messageResId = messageResId, detailMessage = detailMessage)

    class Unauthorized(
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_unauthorized,
    ) : ApiError(messageResId = messageResId)

    class Forbidden(
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_forbidden,
    ) : ApiError(messageResId = messageResId)

    class NotFound(
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_not_found,
    ) : ApiError(messageResId = messageResId)

    class Conflict(
        override val detailMessage: String? = null,
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_conflict,
        val formatArgs: List<String> = emptyList(),
    ) : ApiError(messageResId = messageResId, detailMessage = detailMessage)

    class Network(
        override val cause: IOException? = null,
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_network,
    ) : ApiError(messageResId = messageResId, cause = cause)

    class Unexpected(
        override val cause: Throwable? = null,
        @param:StringRes @get:StringRes override val messageResId: Int = R.string.error_unexpected,
    ) : ApiError(messageResId = messageResId, cause = cause)
}
