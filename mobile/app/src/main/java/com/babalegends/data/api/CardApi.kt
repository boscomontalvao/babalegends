package com.babalegends.data.api

import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.UpdateGroupCardRequestDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface CardApi {

    @GET("groups/{groupId}/cards/me")
    suspend fun getMyGroupCard(
        @Path("groupId") groupId: String,
    ): CardResponseDto

    @GET("groups/{groupId}/members/{userId}/card")
    suspend fun getMemberGroupCard(
        @Path("groupId") groupId: String,
        @Path("userId") userId: String,
    ): CardResponseDto

    @PATCH("groups/{groupId}/members/{userId}/card")
    suspend fun updateMemberGroupCard(
        @Path("groupId") groupId: String,
        @Path("userId") userId: String,
        @Body request: UpdateGroupCardRequestDto,
    ): CardResponseDto

    @GET("users/me/card")
    suspend fun getMyProfileCard(): CardResponseDto

    @Multipart
    @PUT("users/me/card/picture")
    suspend fun updateMyCardPicture(
        @Part image: MultipartBody.Part,
    ): CardResponseDto

    @DELETE("users/me/card/picture")
    suspend fun removeMyCardPicture(): CardResponseDto
}