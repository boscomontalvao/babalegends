package com.babalegends.data.api

import com.babalegends.data.dto.DrawTeamsRequestDto
import com.babalegends.data.dto.TeamResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface TeamApi {

    @GET("matches/{matchId}/teams")
    suspend fun getMatchTeams(
        @Path("matchId") matchId: String,
    ): List<TeamResponseDto>

    @POST("matches/{matchId}/teams/draw")
    suspend fun drawMatchTeams(
        @Path("matchId") matchId: String,
        @Body request: DrawTeamsRequestDto,
    ): List<TeamResponseDto>

    @DELETE("matches/{matchId}/teams")
    suspend fun deleteMatchTeams(
        @Path("matchId") matchId: String,
    ): Response<Unit>
}
