package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UpdateGroupRequestDto(
    val name: String? = null,
    val allowMemberScheduling: Boolean? = null,
)
