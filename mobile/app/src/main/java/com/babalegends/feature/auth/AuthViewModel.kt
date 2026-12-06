package com.babalegends.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.UiText
import com.babalegends.data.repository.AuthRepository
import com.babalegends.data.repository.RegistrationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun selectAuthTab(tab: AuthTab) {
        val currentState = _uiState.value
        if (currentState.isSubmitting || currentState.activeTab == tab) return
        _uiState.update { it.copy(activeTab = tab, generalError = null) }
    }

    fun updateLoginEmail(email: String) {
        _uiState.update {
            it.copy(
                loginEmail = email,
                loginEmailError = null,
                generalError = null,
            )
        }
    }

    fun updateLoginPassword(password: String) {
        _uiState.update {
            it.copy(
                loginPassword = password,
                loginPasswordError = null,
                generalError = null,
            )
        }
    }

    fun toggleLoginPasswordVisibility() {
        _uiState.update { it.copy(isLoginPasswordVisible = !it.isLoginPasswordVisible) }
    }

    fun updateRegisterName(name: String) {
        _uiState.update {
            it.copy(
                registerName = name,
                registerNameError = null,
                generalError = null,
            )
        }
    }

    fun updateRegisterEmail(email: String) {
        _uiState.update {
            it.copy(
                registerEmail = email,
                registerEmailError = null,
                generalError = null,
            )
        }
    }

    fun updateRegisterPassword(password: String) {
        _uiState.update { state ->
            val clearedConfirmError = if (state.registerConfirmPassword == password) {
                null
            } else {
                state.registerConfirmPasswordError
            }
            state.copy(
                registerPassword = password,
                registerPasswordError = null,
                registerConfirmPasswordError = clearedConfirmError,
                generalError = null,
            )
        }
    }

    fun updateRegisterConfirmPassword(confirmPassword: String) {
        _uiState.update {
            it.copy(
                registerConfirmPassword = confirmPassword,
                registerConfirmPasswordError = null,
                generalError = null,
            )
        }
    }

    fun toggleRegisterPasswordVisibility() {
        _uiState.update { it.copy(isRegisterPasswordVisible = !it.isRegisterPasswordVisible) }
    }

    fun toggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun submitLogin() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val emailError = validateEmail(currentState.loginEmail, enforceMaxLengthMessage = false)
        val passwordError = if (currentState.loginPassword.isEmpty()) {
            UiText.StringResource(R.string.validation_password_required)
        } else {
            null
        }

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    loginEmailError = emailError,
                    loginPasswordError = passwordError,
                    generalError = null,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                loginEmailError = null,
                loginPasswordError = null,
                generalError = null,
                isSubmitting = true,
            )
        }

        viewModelScope.launch {
            try {
                authRepository.loginUser(
                    email = currentState.loginEmail,
                    password = currentState.loginPassword,
                )
                _uiState.update { it.copy(isSubmitting = false) }
            } catch (error: ApiError) {
                handleLoginError(error)
            }
        }
    }

    fun submitRegistration() {
        val currentState = _uiState.value
        if (currentState.isSubmitting) return

        val nameError = validateName(currentState.registerName)
        val emailError = validateEmail(currentState.registerEmail, enforceMaxLengthMessage = true)
        val passwordError = validateRegistrationPassword(currentState.registerPassword)
        val confirmPasswordError = validateConfirmPassword(
            password = currentState.registerPassword,
            confirmPassword = currentState.registerConfirmPassword,
        )

        if (nameError != null || emailError != null || passwordError != null || confirmPasswordError != null) {
            _uiState.update {
                it.copy(
                    registerNameError = nameError,
                    registerEmailError = emailError,
                    registerPasswordError = passwordError,
                    registerConfirmPasswordError = confirmPasswordError,
                    generalError = null,
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                registerNameError = null,
                registerEmailError = null,
                registerPasswordError = null,
                registerConfirmPasswordError = null,
                generalError = null,
                isSubmitting = true,
            )
        }

        viewModelScope.launch {
            try {
                val result = authRepository.registerUser(
                    name = currentState.registerName,
                    email = currentState.registerEmail,
                    password = currentState.registerPassword,
                )
                when (result) {
                    is RegistrationResult.Authenticated -> {
                        _uiState.update { it.copy(isSubmitting = false) }
                    }
                    is RegistrationResult.RequiresManualLogin -> {
                        _uiState.update {
                            it.copy(
                                activeTab = AuthTab.LOGIN,
                                loginEmail = currentState.registerEmail.trim(),
                                loginPassword = "",
                                registerPassword = "",
                                registerConfirmPassword = "",
                                generalError = UiText.StringResource(
                                    R.string.auth_account_created_login_prompt,
                                ),
                                isSubmitting = false,
                            )
                        }
                    }
                }
            } catch (error: ApiError) {
                handleRegistrationError(error)
            }
        }
    }

    private fun handleLoginError(error: ApiError) {
        if (error is ApiError.Validation) {
            val emailError = error.fieldErrors[FIELD_EMAIL]?.let(UiText::DynamicString)
            val passwordError = error.fieldErrors[FIELD_PASSWORD]?.let(UiText::DynamicString)
            val fallbackError = if (emailError == null && passwordError == null) {
                error.toUiText()
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    loginEmailError = emailError,
                    loginPasswordError = passwordError,
                    generalError = fallbackError,
                    isSubmitting = false,
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    generalError = error.toUiText(),
                    isSubmitting = false,
                )
            }
        }
    }

    private fun handleRegistrationError(error: ApiError) {
        when (error) {
            is ApiError.Conflict -> {
                _uiState.update {
                    it.copy(
                        registerEmailError = UiText.StringResource(error.messageResId),
                        isSubmitting = false,
                    )
                }
            }
            is ApiError.Validation -> {
                val nameError = error.fieldErrors[FIELD_NAME]?.let(UiText::DynamicString)
                val emailError = error.fieldErrors[FIELD_EMAIL]?.let(UiText::DynamicString)
                val passwordError = error.fieldErrors[FIELD_PASSWORD]?.let(UiText::DynamicString)
                val fallbackError = if (nameError == null && emailError == null && passwordError == null) {
                    error.toUiText()
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        registerNameError = nameError,
                        registerEmailError = emailError,
                        registerPasswordError = passwordError,
                        generalError = fallbackError,
                        isSubmitting = false,
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        generalError = error.toUiText(),
                        isSubmitting = false,
                    )
                }
            }
        }
    }

    private fun validateName(name: String): UiText? {
        val trimmedName = name.trim()
        return when {
            trimmedName.isEmpty() -> UiText.StringResource(R.string.validation_name_required)
            trimmedName.length > NAME_MAX_LENGTH -> {
                UiText.StringResource(R.string.validation_name_max_length)
            }
            else -> null
        }
    }

    private fun validateEmail(email: String, enforceMaxLengthMessage: Boolean): UiText? {
        val trimmedEmail = email.trim()
        return when {
            trimmedEmail.isEmpty() -> UiText.StringResource(R.string.validation_email_required)
            trimmedEmail.length > EMAIL_MAX_LENGTH -> {
                if (enforceMaxLengthMessage) {
                    UiText.StringResource(R.string.validation_email_max_length)
                } else {
                    UiText.StringResource(R.string.validation_email_invalid)
                }
            }
            !EMAIL_REGEX.matches(trimmedEmail) -> {
                UiText.StringResource(R.string.validation_email_invalid)
            }
            else -> null
        }
    }

    private fun validateRegistrationPassword(password: String): UiText? {
        return when {
            password.isBlank() || password.length < PASSWORD_MIN_LENGTH -> {
                UiText.StringResource(R.string.validation_password_min_length)
            }
            password.length > PASSWORD_MAX_LENGTH -> {
                UiText.StringResource(R.string.validation_password_max_length)
            }
            else -> null
        }
    }

    private fun validateConfirmPassword(password: String, confirmPassword: String): UiText? {
        return when {
            confirmPassword.isEmpty() -> {
                UiText.StringResource(R.string.validation_confirm_password_required)
            }
            confirmPassword != password -> {
                UiText.StringResource(R.string.validation_passwords_mismatch)
            }
            else -> null
        }
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    companion object {
        private const val NAME_MAX_LENGTH = 150
        private const val EMAIL_MAX_LENGTH = 150
        private const val PASSWORD_MIN_LENGTH = 8
        private const val PASSWORD_MAX_LENGTH = 72
        private const val FIELD_NAME = "name"
        private const val FIELD_EMAIL = "email"
        private const val FIELD_PASSWORD = "password"
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@([A-Za-z0-9-]+\\.)+[A-Za-z]{2,}$")
    }
}
