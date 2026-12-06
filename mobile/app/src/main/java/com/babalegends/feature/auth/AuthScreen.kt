package com.babalegends.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.asString

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    AuthContent(
        uiState = uiState,
        onSelectTab = viewModel::selectAuthTab,
        onLoginEmailChange = viewModel::updateLoginEmail,
        onLoginPasswordChange = viewModel::updateLoginPassword,
        onToggleLoginPasswordVisibility = viewModel::toggleLoginPasswordVisibility,
        onSubmitLogin = viewModel::submitLogin,
        onRegisterNameChange = viewModel::updateRegisterName,
        onRegisterEmailChange = viewModel::updateRegisterEmail,
        onRegisterPasswordChange = viewModel::updateRegisterPassword,
        onRegisterConfirmPasswordChange = viewModel::updateRegisterConfirmPassword,
        onToggleRegisterPasswordVisibility = viewModel::toggleRegisterPasswordVisibility,
        onToggleConfirmPasswordVisibility = viewModel::toggleConfirmPasswordVisibility,
        onSubmitRegistration = viewModel::submitRegistration,
    )
}

@Composable
fun AuthContent(
    uiState: AuthUiState,
    onSelectTab: (AuthTab) -> Unit,
    onLoginEmailChange: (String) -> Unit,
    onLoginPasswordChange: (String) -> Unit,
    onToggleLoginPasswordVisibility: () -> Unit,
    onSubmitLogin: () -> Unit,
    onRegisterNameChange: (String) -> Unit,
    onRegisterEmailChange: (String) -> Unit,
    onRegisterPasswordChange: (String) -> Unit,
    onRegisterConfirmPasswordChange: (String) -> Unit,
    onToggleRegisterPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmitRegistration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .clipToBounds(),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_auth_pitch_lines),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding(),
        ) {
            val minContentHeight = (maxHeight - 48.dp).coerceAtLeast(0.dp)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 24.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = minContentHeight),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                    ) {
                        AuthBrandingHeader()
                        if (uiState.activeTab == AuthTab.LOGIN) {
                            ShowcaseGoldCard()
                        }
                    }

                    AuthFormCard(
                        uiState = uiState,
                        onSelectTab = onSelectTab,
                        onLoginEmailChange = onLoginEmailChange,
                        onLoginPasswordChange = onLoginPasswordChange,
                        onToggleLoginPasswordVisibility = onToggleLoginPasswordVisibility,
                        onSubmitLogin = onSubmitLogin,
                        onRegisterNameChange = onRegisterNameChange,
                        onRegisterEmailChange = onRegisterEmailChange,
                        onRegisterPasswordChange = onRegisterPasswordChange,
                        onRegisterConfirmPasswordChange = onRegisterConfirmPasswordChange,
                        onToggleRegisterPasswordVisibility = onToggleRegisterPasswordVisibility,
                        onToggleConfirmPasswordVisibility = onToggleConfirmPasswordVisibility,
                        onSubmitRegistration = onSubmitRegistration,
                        modifier = Modifier.padding(top = 24.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthBrandingHeader() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        color = SurfaceHigh,
                        shape = MaterialTheme.shapes.medium,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_ball),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
            Text(
                text = stringResource(R.string.auth_brand_name),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(R.string.auth_headline),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
            )
            Text(
                text = stringResource(R.string.auth_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun AuthFormCard(
    uiState: AuthUiState,
    onSelectTab: (AuthTab) -> Unit,
    onLoginEmailChange: (String) -> Unit,
    onLoginPasswordChange: (String) -> Unit,
    onToggleLoginPasswordVisibility: () -> Unit,
    onSubmitLogin: () -> Unit,
    onRegisterNameChange: (String) -> Unit,
    onRegisterEmailChange: (String) -> Unit,
    onRegisterPasswordChange: (String) -> Unit,
    onRegisterConfirmPasswordChange: (String) -> Unit,
    onToggleRegisterPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmitRegistration: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = SurfaceDark,
        shadowElevation = 12.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            AuthTabSwitcher(
                activeTab = uiState.activeTab,
                enabled = !uiState.isSubmitting,
                onSelectTab = onSelectTab,
            )

            Spacer(modifier = Modifier.height(20.dp))

            when (uiState.activeTab) {
                AuthTab.LOGIN -> LoginFormSection(
                    uiState = uiState,
                    onEmailChange = onLoginEmailChange,
                    onPasswordChange = onLoginPasswordChange,
                    onTogglePasswordVisibility = onToggleLoginPasswordVisibility,
                    onSubmitLogin = onSubmitLogin,
                    onSwitchToRegister = { onSelectTab(AuthTab.REGISTER) },
                )
                AuthTab.REGISTER -> RegisterFormSection(
                    uiState = uiState,
                    onNameChange = onRegisterNameChange,
                    onEmailChange = onRegisterEmailChange,
                    onPasswordChange = onRegisterPasswordChange,
                    onConfirmPasswordChange = onRegisterConfirmPasswordChange,
                    onTogglePasswordVisibility = onToggleRegisterPasswordVisibility,
                    onToggleConfirmPasswordVisibility = onToggleConfirmPasswordVisibility,
                    onSubmitRegistration = onSubmitRegistration,
                    onSwitchToLogin = { onSelectTab(AuthTab.LOGIN) },
                )
            }
        }
    }
}

@Composable
private fun AuthTabSwitcher(
    activeTab: AuthTab,
    enabled: Boolean,
    onSelectTab: (AuthTab) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(
                color = BackgroundDark,
                shape = MaterialTheme.shapes.medium,
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        AuthTabButton(
            text = stringResource(R.string.auth_tab_login),
            selected = activeTab == AuthTab.LOGIN,
            enabled = enabled,
            onClick = { onSelectTab(AuthTab.LOGIN) },
            modifier = Modifier.weight(1f),
        )
        AuthTabButton(
            text = stringResource(R.string.auth_tab_register),
            selected = activeTab == AuthTab.REGISTER,
            enabled = enabled,
            onClick = { onSelectTab(AuthTab.REGISTER) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AuthTabButton(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backgroundColor = if (selected) SurfaceHigh else Color.Transparent
    val textColor = if (selected) TextPrimary else TextMuted

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(MaterialTheme.shapes.small)
            .background(color = backgroundColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = textColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LoginFormSection(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onSubmitLogin: () -> Unit,
    onSwitchToRegister: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AuthFormField(
            label = stringResource(R.string.auth_label_email),
            value = uiState.loginEmail,
            onValueChange = onEmailChange,
            placeholder = stringResource(R.string.auth_placeholder_email),
            error = uiState.loginEmailError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthFormField(
            label = stringResource(R.string.auth_label_password),
            value = uiState.loginPassword,
            onValueChange = onPasswordChange,
            placeholder = stringResource(R.string.auth_placeholder_login_password),
            error = uiState.loginPasswordError,
            enabled = !uiState.isSubmitting,
            isPassword = true,
            isPasswordVisible = uiState.isLoginPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmitLogin()
                },
            ),
        )

        uiState.generalError?.let { error ->
            GeneralErrorBanner(error = error)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            AuthSubmitButton(
                idleText = stringResource(R.string.auth_button_login),
                loadingText = stringResource(R.string.auth_button_logging_in),
                isSubmitting = uiState.isSubmitting,
                onClick = {
                    focusManager.clearFocus()
                    onSubmitLogin()
                },
            )

            AuthSwitchPrompt(
                prefixText = stringResource(R.string.auth_prompt_no_account),
                actionText = stringResource(R.string.auth_tab_register),
                enabled = !uiState.isSubmitting,
                onClick = onSwitchToRegister,
            )
        }
    }
}

@Composable
private fun RegisterFormSection(
    uiState: AuthUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmitRegistration: () -> Unit,
    onSwitchToLogin: () -> Unit,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        AuthFormField(
            label = stringResource(R.string.auth_label_name),
            value = uiState.registerName,
            onValueChange = onNameChange,
            placeholder = stringResource(R.string.auth_placeholder_name),
            error = uiState.registerNameError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthFormField(
            label = stringResource(R.string.auth_label_email),
            value = uiState.registerEmail,
            onValueChange = onEmailChange,
            placeholder = stringResource(R.string.auth_placeholder_email),
            error = uiState.registerEmailError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthFormField(
            label = stringResource(R.string.auth_label_password),
            value = uiState.registerPassword,
            onValueChange = onPasswordChange,
            placeholder = stringResource(R.string.auth_placeholder_register_password),
            helperText = stringResource(R.string.auth_helper_password),
            error = uiState.registerPasswordError,
            enabled = !uiState.isSubmitting,
            isPassword = true,
            isPasswordVisible = uiState.isRegisterPasswordVisible,
            onTogglePasswordVisibility = onTogglePasswordVisibility,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
            ),
        )

        AuthFormField(
            label = stringResource(R.string.auth_label_confirm_password),
            value = uiState.registerConfirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = stringResource(R.string.auth_placeholder_confirm_password),
            error = uiState.registerConfirmPasswordError,
            enabled = !uiState.isSubmitting,
            isPassword = true,
            isPasswordVisible = uiState.isConfirmPasswordVisible,
            onTogglePasswordVisibility = onToggleConfirmPasswordVisibility,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmitRegistration()
                },
            ),
        )

        uiState.generalError?.let { error ->
            GeneralErrorBanner(error = error)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AuthSubmitButton(
                idleText = stringResource(R.string.auth_button_register),
                loadingText = stringResource(R.string.auth_button_registering),
                isSubmitting = uiState.isSubmitting,
                onClick = {
                    focusManager.clearFocus()
                    onSubmitRegistration()
                },
            )

            AuthSwitchPrompt(
                prefixText = stringResource(R.string.auth_prompt_has_account),
                actionText = stringResource(R.string.auth_tab_login),
                enabled = !uiState.isSubmitting,
                onClick = onSwitchToLogin,
            )
        }
    }
}

@Composable
private fun AuthFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: UiText?,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    helperText: String? = null,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = when {
        error != null -> DangerRed
        isFocused -> PrimaryGreen
        else -> Color.Transparent
    }

    val visualTransformation = if (isPassword && !isPasswordVisible) {
        PasswordVisualTransformation()
    } else {
        VisualTransformation.None
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            cursorBrush = SolidColor(PrimaryGreen),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
            decorationBox = { innerTextField ->
                val endPadding = if (isPassword) 8.dp else 16.dp
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = BackgroundDark,
                            shape = MaterialTheme.shapes.medium,
                        )
                        .border(
                            width = 1.dp,
                            color = borderColor,
                            shape = MaterialTheme.shapes.medium,
                        )
                        .padding(start = 16.dp, end = endPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSubtle,
                            )
                        }
                        innerTextField()
                    }

                    if (isPassword && onTogglePasswordVisibility != null) {
                        val iconRes = if (isPasswordVisible) {
                            R.drawable.ic_eye_off
                        } else {
                            R.drawable.ic_eye
                        }
                        val descriptionRes = if (isPasswordVisible) {
                            R.string.auth_action_hide_password
                        } else {
                            R.string.auth_action_show_password
                        }
                        IconButton(
                            onClick = onTogglePasswordVisibility,
                            enabled = enabled,
                            modifier = Modifier.size(36.dp),
                        ) {
                            Image(
                                painter = painterResource(iconRes),
                                contentDescription = stringResource(descriptionRes),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            },
        )

        if (error != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_alert_circle),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = error.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerRed,
                )
            }
        } else if (helperText != null) {
            Text(
                text = helperText,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

@Composable
private fun GeneralErrorBanner(error: UiText) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = DangerRed.copy(alpha = 0.10f),
                shape = MaterialTheme.shapes.medium,
            )
            .border(
                width = 1.dp,
                color = DangerRed.copy(alpha = 0.30f),
                shape = MaterialTheme.shapes.medium,
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = error.asString(),
            style = MaterialTheme.typography.bodyMedium,
            color = DangerRed,
        )
    }
}

@Composable
private fun AuthSubmitButton(
    idleText: String,
    loadingText: String,
    isSubmitting: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        enabled = !isSubmitting,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryGreen,
            contentColor = OnPrimaryDark,
            disabledContainerColor = PrimaryGreen.copy(alpha = 0.5f),
            disabledContentColor = OnPrimaryDark,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        if (isSubmitting) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = OnPrimaryDark,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = loadingText,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        } else {
            Text(
                text = idleText,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun AuthSwitchPrompt(
    prefixText: String,
    actionText: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val promptText = buildAnnotatedString {
        withStyle(SpanStyle(color = TextMuted, fontWeight = FontWeight.Normal)) {
            append(prefixText)
        }
        append(' ')
        withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold)) {
            append(actionText)
        }
    }

    Text(
        text = promptText,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun AuthLoginPreview() {
    BabaLegendsTheme {
        AuthContent(
            uiState = AuthUiState(activeTab = AuthTab.LOGIN),
            onSelectTab = {},
            onLoginEmailChange = {},
            onLoginPasswordChange = {},
            onToggleLoginPasswordVisibility = {},
            onSubmitLogin = {},
            onRegisterNameChange = {},
            onRegisterEmailChange = {},
            onRegisterPasswordChange = {},
            onRegisterConfirmPasswordChange = {},
            onToggleRegisterPasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmitRegistration = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, showSystemUi = true)
@Composable
private fun AuthRegisterPreview() {
    BabaLegendsTheme {
        AuthContent(
            uiState = AuthUiState(activeTab = AuthTab.REGISTER),
            onSelectTab = {},
            onLoginEmailChange = {},
            onLoginPasswordChange = {},
            onToggleLoginPasswordVisibility = {},
            onSubmitLogin = {},
            onRegisterNameChange = {},
            onRegisterEmailChange = {},
            onRegisterPasswordChange = {},
            onRegisterConfirmPasswordChange = {},
            onToggleRegisterPasswordVisibility = {},
            onToggleConfirmPasswordVisibility = {},
            onSubmitRegistration = {},
        )
    }
}
