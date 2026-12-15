package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChangeRoleRequestDto(
    val role: GroupRole,
)
