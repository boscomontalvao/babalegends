package com.babalegends.data.api

import com.babalegends.data.dto.LoginRequestDto
import com.babalegends.data.dto.RegisterRequestDto
import com.babalegends.data.dto.UserResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun loginUser(@Body request: LoginRequestDto): Response<Unit>

    @POST("auth/register")
    suspend fun registerUser(@Body request: RegisterRequestDto): UserResponseDto

    @GET("users/me")
    suspend fun getLoggedUser(): UserResponseDto
}
