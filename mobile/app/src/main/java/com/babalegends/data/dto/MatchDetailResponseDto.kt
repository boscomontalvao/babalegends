package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class MatchDetailResponseDto(
    val match: MatchResponseDto,
    val myStatus: AttendanceStatus? = null,
    val attendances: List<AttendanceResponseDto>,
)
