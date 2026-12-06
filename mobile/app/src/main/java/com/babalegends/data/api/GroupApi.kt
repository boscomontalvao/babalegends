package com.babalegends.data.api

import com.babalegends.data.dto.CreateGroupRequestDto
import com.babalegends.data.dto.GroupResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface GroupApi {

    @GET("groups")
    suspend fun listMyGroups(): List<GroupResponseDto>

    @POST("groups")
    suspend fun createGroup(@Body request: CreateGroupRequestDto): GroupResponseDto
}
