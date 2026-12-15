package com.babalegends.core.network

import androidx.annotation.StringRes
import com.babalegends.R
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
                HTTP_BAD_REQUEST -> mapBadRequestError(
                    fieldErrors = problemDetail?.errors.orEmpty(),
                    detail = detail,
                )
                HTTP_UNAUTHORIZED -> ApiError.Unauthorized()
                HTTP_FORBIDDEN -> ApiError.Forbidden()
                HTTP_NOT_FOUND -> ApiError.NotFound()
                HTTP_CONFLICT -> mapConflictError(detail)
                HTTP_PAYLOAD_TOO_LARGE -> ApiError.Validation(
                    detailMessage = null,
                    messageResId = R.string.profile_error_invalid_image,
                )
                else -> ApiError.Unexpected(cause = throwable)
            }
        }

        return ApiError.Unexpected(cause = throwable)
    }

    private fun mapBadRequestError(
        fieldErrors: Map<String, String>,
        detail: String?,
    ): ApiError.Validation {
        val normalized = detail?.trim()?.removeSuffix(".")
        val knownResId = normalized?.let { KNOWN_BAD_REQUEST_MESSAGES[it] }
        return if (knownResId != null) {
            ApiError.Validation(
                fieldErrors = fieldErrors,
                detailMessage = null,
                messageResId = knownResId,
            )
        } else {
            ApiError.Validation(
                fieldErrors = fieldErrors,
                detailMessage = detail,
            )
        }
    }

    private fun mapConflictError(detail: String?): ApiError.Conflict {
        val trimmed = detail?.trim().orEmpty()
        if (trimmed.startsWith(CONFLICT_PREFIX_ONLY_ADMIN)) {
            val groupNames = trimmed
                .removePrefix(CONFLICT_PREFIX_ONLY_ADMIN)
                .replace(Regex(CONFLICT_SUFFIX_ONLY_ADMIN_REGEX), "")
                .trim()
            return if (groupNames.isNotEmpty()) {
                ApiError.Conflict(
                    detailMessage = null,
                    messageResId = R.string.error_conflict_last_admin_delete_account_groups,
                    formatArgs = listOf(groupNames),
                )
            } else {
                ApiError.Conflict(
                    detailMessage = null,
                    messageResId = R.string.error_conflict_last_admin_delete_account,
                )
            }
        }
        val mappedResId = resolveKnownConflictMessageResId(detail)
        return if (mappedResId != null) {
            ApiError.Conflict(detailMessage = null, messageResId = mappedResId)
        } else {
            ApiError.Conflict(detailMessage = detail)
        }
    }

    @StringRes
    private fun resolveKnownConflictMessageResId(detail: String?): Int? {
        val normalized = detail?.trim()?.removeSuffix(".") ?: return null
        return KNOWN_CONFLICT_MESSAGES[normalized] ?: when {
            normalized.startsWith(CONFLICT_PREFIX_SLOTS_BELOW_CONFIRMED) -> {
                R.string.error_conflict_slots_below_confirmed
            }
            normalized.startsWith(CONFLICT_PREFIX_AT_LEAST) &&
                normalized.contains(CONFLICT_SUBSTRING_CONFIRMED_NEEDED) -> {
                R.string.error_conflict_not_enough_confirmed_players
            }
            normalized.startsWith(CONFLICT_PREFIX_ONLY_ADMIN) -> {
                R.string.error_conflict_last_admin_delete_account
            }
            else -> null
        }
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
        private const val HTTP_PAYLOAD_TOO_LARGE = 413

        private const val CONFLICT_PREFIX_SLOTS_BELOW_CONFIRMED =
            "Slots cannot be lower than the number of confirmed players"
        private const val CONFLICT_PREFIX_AT_LEAST = "At least "
        private const val CONFLICT_SUBSTRING_CONFIRMED_NEEDED = " confirmed players are needed for "
        private const val CONFLICT_PREFIX_ONLY_ADMIN = "You are the only admin of: "
        private const val CONFLICT_SUFFIX_ONLY_ADMIN_REGEX =
            "\\. Promote another admin in each of them before deleting your account\\.?$"

        private val KNOWN_BAD_REQUEST_MESSAGES: Map<String, Int> = mapOf(
            "Current password is incorrect" to R.string.error_incorrect_current_password,
            "Current password is required" to R.string.error_incorrect_current_password,
            "Password is incorrect" to R.string.error_incorrect_current_password,
            "Unsupported image type" to R.string.profile_error_invalid_image,
            "File is required" to R.string.profile_error_invalid_image,
            "Name should not be empty" to R.string.validation_name_required,
            "The group must have at least one admin. Assign another admin first" to
                R.string.error_bad_request_last_admin,
        )

        private val KNOWN_CONFLICT_MESSAGES: Map<String, Int> = mapOf(
            "This match is not open for responses" to R.string.error_conflict_match_closed_for_responses,
            "Cannot respond to a past match" to R.string.error_conflict_past_match_attendance,
            "This match is full" to R.string.error_conflict_match_full,
            "Cannot complete a match that hasn't happened yet" to R.string.error_conflict_complete_future_match,
            "Only scheduled matches can be changed" to R.string.error_conflict_only_scheduled_match_editable,
            "Teams can only be drawn for scheduled matches" to R.string.error_conflict_draw_only_scheduled,
            "Cannot draw teams for a past match" to R.string.error_conflict_draw_past_match,
            "Teams can only be deleted for scheduled matches" to R.string.error_conflict_delete_teams_only_scheduled,
            "Cannot delete teams for a past match" to R.string.error_conflict_delete_teams_past_match,
            "Email already registered" to R.string.error_email_already_registered,
            "User is already a member of this group" to R.string.error_conflict_user_already_in_group,
            "Cannot edit card while the player has pending match votes to be applied" to
                R.string.error_conflict_card_has_pending_votes,
            "Cannot edit card while the player is assigned to teams in a scheduled match" to
                R.string.error_conflict_card_in_scheduled_teams,
            "You already voted in this match" to R.string.error_conflict_already_voted,
            "Voting is only available for completed matches" to R.string.error_conflict_voting_only_completed,
            "The voting period for this match has ended" to R.string.error_conflict_voting_period_ended,
        )
    }
}
