package com.babalegends.data.api

import com.babalegends.data.dto.MatchDetailResponseDto
import com.babalegends.data.dto.MatchResponseDto
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.dto.MyAttendanceResponseDto
import com.babalegends.data.dto.RespondAttendanceRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MatchApi {

    @GET("groups/{groupId}/matches")
    suspend fun listGroupMatches(
        @Path("groupId") groupId: String,
        @Query("status") status: MatchStatus? = null,
    ): List<MatchResponseDto>

    @GET("matches/{matchId}")
    suspend fun getMatch(
        @Path("matchId") matchId: String,
    ): MatchDetailResponseDto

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
