package com.babalegends.data.api

import com.babalegends.data.dto.AddMemberRequestDto
import com.babalegends.data.dto.ChangeRoleRequestDto
import com.babalegends.data.dto.CreateGroupRequestDto
import com.babalegends.data.dto.GroupResponseDto
import com.babalegends.data.dto.MemberResponseDto
import com.babalegends.data.dto.UpdateGroupRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface GroupApi {

    @GET("groups/{groupId}")
    suspend fun getGroup(
        @Path("groupId") groupId: String
    ): GroupResponseDto

    @GET("groups")
    suspend fun listMyGroups(): List<GroupResponseDto>

    @POST("groups")
    suspend fun createGroup(@Body request: CreateGroupRequestDto): GroupResponseDto

    @PATCH("groups/{groupId}")
    suspend fun updateGroup(
        @Path("groupId") groupId: String,
        @Body request: UpdateGroupRequestDto
    ): GroupResponseDto

    @POST("groups/{groupId}/members")
    suspend fun addGroupMember(
        @Path("groupId") groupId: String,
        @Body request: AddMemberRequestDto
    ): MemberResponseDto

    @GET("groups/{groupId}/members")
    suspend fun listGroupMembers(
        @Path("groupId") groupId: String,
    ): List<MemberResponseDto>

    @PATCH("groups/{groupId}/members/{userId}")
    suspend fun changeMemberRole(
        @Path("groupId") groupId: String,
        @Path("userId") userId: String,
        @Body request: ChangeRoleRequestDto,
    ): MemberResponseDto

    @DELETE("groups/{groupId}/members/{userId}")
    suspend fun removeGroupMember(
        @Path("groupId") groupId: String,
        @Path("userId") userId: String,
    )
}
