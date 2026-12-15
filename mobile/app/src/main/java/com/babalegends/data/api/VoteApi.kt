package com.babalegends.data.api

import com.babalegends.data.dto.CastVotesRequestDto
import com.babalegends.data.dto.VotingStatusResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface VoteApi {

    @GET("matches/{matchId}/votes/me")
    suspend fun getMyVotingStatus(
        @Path("matchId") matchId: String,
    ): VotingStatusResponseDto

    @POST("matches/{matchId}/votes")
    suspend fun castVotes(
        @Path("matchId") matchId: String,
        @Body request: CastVotesRequestDto,
    ): VotingStatusResponseDto
}
