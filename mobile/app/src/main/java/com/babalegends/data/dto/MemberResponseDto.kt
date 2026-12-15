package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class MemberResponseDto(
    val userId: String,
    val name: String,
    val picture: String? = null,
    val role: GroupRole,
    val overall: Int,
    val calibrated: Boolean,
)
