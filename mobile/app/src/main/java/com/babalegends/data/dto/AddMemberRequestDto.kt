package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AddMemberRequestDto(
    val email: String,
)