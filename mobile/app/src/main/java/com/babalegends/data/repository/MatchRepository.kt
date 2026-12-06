package com.babalegends.data.repository

import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.MatchApi
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.dto.MyAttendanceResponseDto
import com.babalegends.data.dto.RespondAttendanceRequestDto
import kotlinx.coroutines.CancellationException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides match listings, details, and attendance responses.
 */
@Singleton
class MatchRepository @Inject constructor(
    private val matchApi: MatchApi,
    private val apiErrorMapper: ApiErrorMapper,
) {
    suspend fun listGroupMatches(
        groupId: String,
        status: MatchStatus? = null,
    ): List<MatchResponseDto> {
        return try {
            matchApi.listGroupMatches(groupId = groupId, status = status)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun getMatch(matchId: String): MatchDetailResponseDto {
        return try {
            matchApi.getMatch(matchId = matchId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun respondToMatchAttendance(
        matchId: String,
        status: AttendanceStatus,
    ): MyAttendanceResponseDto {
        return try {
            matchApi.respondToMatchAttendance(
                matchId = matchId,
                request = RespondAttendanceRequestDto(status = status),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }
}
