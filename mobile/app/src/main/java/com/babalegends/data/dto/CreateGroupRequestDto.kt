package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateGroupRequestDto(
    val name: String,
    val allowMemberScheduling: Boolean = false,
)
