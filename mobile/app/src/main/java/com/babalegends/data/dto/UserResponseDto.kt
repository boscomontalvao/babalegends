package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserResponseDto(
    val id: String,
    val name: String,
    val email: String,
    val picture: String? = null,
)
