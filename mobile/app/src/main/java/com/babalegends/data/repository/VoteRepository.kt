package com.babalegends.data.repository

import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.data.api.VoteApi
import com.babalegends.data.dto.CastVotesRequestDto
import com.babalegends.data.dto.PlayerRatingRequestDto
import com.babalegends.data.dto.VotingStatusResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides post-match voting status lookup and ballot submission.
 */
@Singleton
class VoteRepository @Inject constructor(
    private val voteApi: VoteApi,
    private val apiErrorMapper: ApiErrorMapper,
) {
    private val _voteUpdates = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val voteUpdates: SharedFlow<String> = _voteUpdates.asSharedFlow()

    suspend fun getMyVotingStatus(matchId: String): VotingStatusResponseDto {
        return try {
            voteApi.getMyVotingStatus(matchId = matchId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun castVotes(
        matchId: String,
        ratings: List<PlayerRatingRequestDto>,
    ): VotingStatusResponseDto {
        return try {
            val response = voteApi.castVotes(
                matchId = matchId,
                request = CastVotesRequestDto(ratings = ratings),
            )
            _voteUpdates.tryEmit(matchId)
            response
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }
}
