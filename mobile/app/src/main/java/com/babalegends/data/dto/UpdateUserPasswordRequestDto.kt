package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserPasswordRequestDto(
    val currentPassword: String,
    val newPassword: String,
)
