package com.babalegends.data.repository

import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.MatchApi
import com.babalegends.data.dto.AttendanceStatus
import com.babalegends.data.dto.CreateMatchRequestDto
import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.dto.MyAttendanceResponseDto
import com.babalegends.data.dto.RespondAttendanceRequestDto
import com.babalegends.data.dto.UpdateMatchRequestDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides match listings, details, status transitions, and attendance responses.
 */
@Singleton
class MatchRepository @Inject constructor(
    private val matchApi: MatchApi,
    private val apiErrorMapper: ApiErrorMapper,
) {
    private val _matchUpdates = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val matchUpdates: SharedFlow<Unit> = _matchUpdates.asSharedFlow()

    suspend fun createMatch(
        groupId: String,
        scheduledAt: String,
        location: String,
        slots: Int,
    ): MatchResponseDto {
        return try {
            val response = matchApi.createMatch(
                groupId = groupId,
                request = CreateMatchRequestDto(
                    scheduledAt = scheduledAt,
                    location = location,
                    slots = slots,
                ),
            )
            _matchUpdates.tryEmit(Unit)
            response
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun updateMatch(
        matchId: String,
        scheduledAt: String? = null,
        location: String? = null,
        slots: Int? = null,
    ): MatchResponseDto {
        return try {
            val response = matchApi.updateMatch(
                matchId = matchId,
                request = UpdateMatchRequestDto(
                    scheduledAt = scheduledAt,
                    location = location,
                    slots = slots,
                ),
            )
            _matchUpdates.tryEmit(Unit)
            response
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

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
            val response = matchApi.respondToMatchAttendance(
                matchId = matchId,
                request = RespondAttendanceRequestDto(status = status),
            )
            _matchUpdates.tryEmit(Unit)
            response
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun completeMatch(matchId: String): MatchResponseDto {
        return try {
            val response = matchApi.completeMatch(matchId = matchId)
            _matchUpdates.tryEmit(Unit)
            response
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun cancelMatch(matchId: String): MatchResponseDto {
        return try {
            val response = matchApi.cancelMatch(matchId = matchId)
            _matchUpdates.tryEmit(Unit)
            response
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }
}
