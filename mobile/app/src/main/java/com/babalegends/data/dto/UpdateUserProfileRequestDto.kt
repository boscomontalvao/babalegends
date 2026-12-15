package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateUserProfileRequestDto(
    val newName: String? = null,
    val newEmail: String? = null,
    val currentPassword: String? = null,
)
