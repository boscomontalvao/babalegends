package com.babalegends.feature.auth

import com.babalegends.core.ui.UiText

enum class AuthTab {
    LOGIN,
    REGISTER,
}

data class AuthUiState(
    val activeTab: AuthTab = AuthTab.LOGIN,
    val loginEmail: String = "",
    val loginPassword: String = "",
    val isLoginPasswordVisible: Boolean = false,
    val loginEmailError: UiText? = null,
    val loginPasswordError: UiText? = null,
    val registerName: String = "",
    val registerEmail: String = "",
    val registerPassword: String = "",
    val registerConfirmPassword: String = "",
    val isRegisterPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val registerNameError: UiText? = null,
    val registerEmailError: UiText? = null,
    val registerPasswordError: UiText? = null,
    val registerConfirmPasswordError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false,
)
