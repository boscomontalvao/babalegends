package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class GroupResponseDto(
    val id: String,
    val name: String,
    val allowMemberScheduling: Boolean,
    val myRole: GroupRole,
)
