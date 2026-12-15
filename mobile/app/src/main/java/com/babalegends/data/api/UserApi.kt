package com.babalegends.data.api

import com.babalegends.data.dto.DeleteAccountRequestDto
import com.babalegends.data.dto.UpdateUserPasswordRequestDto
import com.babalegends.data.dto.UpdateUserProfileRequestDto
import com.babalegends.data.dto.UserResponseDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.HTTP
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.PUT
import retrofit2.http.Part

interface UserApi {

    @PATCH("users/me")
    suspend fun updateUserProfile(
        @Body request: UpdateUserProfileRequestDto,
    ): UserResponseDto

    @PATCH("users/me/password")
    suspend fun updateUserPassword(
        @Body request: UpdateUserPasswordRequestDto,
    ): Response<Unit>

    @Multipart
    @PUT("users/me/picture")
    suspend fun updateUserProfilePicture(
        @Part image: MultipartBody.Part,
    ): UserResponseDto

    @DELETE("users/me/picture")
    suspend fun removeUserProfilePicture(): UserResponseDto

    @HTTP(method = "DELETE", path = "users/me", hasBody = true)
    suspend fun deleteMyAccount(
        @Body request: DeleteAccountRequestDto,
    ): Response<Unit>
}
