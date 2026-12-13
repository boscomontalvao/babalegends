package com.babalegends.data.repository

import com.babalegends.core.network.ApiErrorMapper
import com.babalegends.core.session.TeamRevealStorage
import com.babalegends.data.api.TeamApi
import com.babalegends.data.dto.DrawTeamsRequestDto
import com.babalegends.data.dto.TeamResponseDto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provides match team retrieval, drawing, and deletion.
 */
@Singleton
class TeamRepository @Inject constructor(
    private val teamApi: TeamApi,
    private val apiErrorMapper: ApiErrorMapper,
    private val teamRevealStorage: TeamRevealStorage,
) {
    fun observeRevealedTeamIdsSignature(userId: String, matchId: String): Flow<String?> =
        teamRevealStorage.observeRevealedSignature(userId = userId, matchId = matchId)

    suspend fun markTeamsRevealed(
        userId: String,
        matchId: String,
        teamIds: Collection<String>,
    ) {
        teamRevealStorage.saveRevealedSignature(
            userId = userId,
            matchId = matchId,
            teamIds = teamIds,
        )
    }

    suspend fun getMatchTeams(matchId: String): List<TeamResponseDto> {
        return try {
            teamApi.getMatchTeams(matchId = matchId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun drawMatchTeams(
        matchId: String,
        teamCount: Int,
    ): List<TeamResponseDto> {
        return try {
            teamApi.drawMatchTeams(
                matchId = matchId,
                request = DrawTeamsRequestDto(teamCount = teamCount),
            )
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }
    }

    suspend fun deleteMatchTeams(matchId: String) {
        val response = try {
            teamApi.deleteMatchTeams(matchId = matchId)
        } catch (throwable: Throwable) {
            if (throwable is CancellationException) throw throwable
            throw apiErrorMapper.mapApiError(throwable)
        }

        if (!response.isSuccessful) {
            throw apiErrorMapper.mapApiError(HttpException(response))
        }
    }
}
