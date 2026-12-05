package com.babalegends.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String,
) {
    override fun toString(): String = "LoginRequestDto(email=$email, password=[REDACTED])"
}
