package com.babalegends.data.api

import com.babalegends.data.dto.CreateMatchRequestDto
import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.dto.MyAttendanceResponseDto
import com.babalegends.data.dto.RespondAttendanceRequestDto
import com.babalegends.data.dto.UpdateMatchRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MatchApi {

    @POST("groups/{groupId}/matches")
    suspend fun createMatch(
        @Path("groupId") groupId: String,
        @Body request: CreateMatchRequestDto,
    ): MatchResponseDto

    @GET("groups/{groupId}/matches")
    suspend fun listGroupMatches(
        @Path("groupId") groupId: String,
        @Query("status") status: MatchStatus? = null,
    ): List<MatchResponseDto>

    @GET("matches/{matchId}")
    suspend fun getMatch(
        @Path("matchId") matchId: String,
    ): MatchDetailResponseDto

    @PATCH("matches/{matchId}")
    suspend fun updateMatch(
        @Path("matchId") matchId: String,
        @Body request: UpdateMatchRequestDto,
    ): MatchResponseDto

    @PUT("matches/{matchId}/attendance/me")
    suspend fun respondToMatchAttendance(
        @Path("matchId") matchId: String,
        @Body request: RespondAttendanceRequestDto,
    ): MyAttendanceResponseDto

    @POST("matches/{matchId}/complete")
    suspend fun completeMatch(
        @Path("matchId") matchId: String,
    ): MatchResponseDto

    @POST("matches/{matchId}/cancel")
    suspend fun cancelMatch(
        @Path("matchId") matchId: String,
    ): MatchResponseDto
}
