package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
enum class AttendanceStatus {
    PENDING,
    CONFIRMED,
    DECLINED,
}
