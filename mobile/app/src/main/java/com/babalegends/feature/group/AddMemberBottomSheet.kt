package com.babalegends.feature.group

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.asString

/**
 * Bottom sheet for adding a member to the active group by e-mail,
 * matching the Profile edit bottom sheets styling.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMemberBottomSheet(
    sheetState: AddMemberSheetUiState,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalSheetState,
        containerColor = SurfaceHigh,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 17.dp, bottom = 16.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderSubtle),
            )
        },
    ) {
        AddMemberSheetContent(
            sheetState = sheetState,
            onEmailChange = onEmailChange,
            onSubmit = onSubmit,
        )
    }
}

@Composable
internal fun AddMemberSheetContent(
    sheetState: AddMemberSheetUiState,
    onEmailChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.members_sheet_add_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )

        AddMemberEmailInputField(
            label = stringResource(R.string.members_sheet_add_email_label),
            value = sheetState.emailInput,
            placeholder = stringResource(R.string.members_sheet_add_email_placeholder),
            helperText = stringResource(R.string.members_sheet_add_email_helper),
            error = sheetState.emailError,
            enabled = !sheetState.isSubmitting,
            onValueChange = onEmailChange,
            onDone = onSubmit,
        )

        if (sheetState.generalError != null) {
            AddMemberErrorBanner(message = sheetState.generalError.asString())
        }

        Button(
            onClick = onSubmit,
            enabled = sheetState.canSubmit,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
                disabledContainerColor = PrimaryGreen.copy(alpha = 0.40f),
                disabledContentColor = OnPrimaryDark.copy(alpha = 0.65f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text(
                text = stringResource(
                    if (sheetState.isSubmitting) {
                        R.string.members_sheet_add_submitting
                    } else {
                        R.string.members_sheet_add_submit
                    },
                ),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                ),
            )
        }
    }
}

@Composable
private fun AddMemberEmailInputField(
    label: String,
    value: String,
    placeholder: String,
    helperText: String,
    error: UiText?,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = when {
        error != null -> DangerRed
        isFocused -> PrimaryGreen
        else -> BorderSubtle
    }
    val fieldShape = RoundedCornerShape(12.dp)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TextPrimary,
            ),
            cursorBrush = SolidColor(PrimaryGreen),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(fieldShape)
                        .background(SurfaceDark)
                        .border(width = 1.dp, color = borderColor, shape = fieldShape)
                        .padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    color = TextSubtle,
                                ),
                            )
                        }
                        innerTextField()
                    }
                }
            },
        )

        if (error != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_alert_circle),
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = error.asString(),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = DangerRed,
                    ),
                )
            }
        } else {
            Text(
                text = helperText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSubtle,
                ),
            )
        }
    }
}

@Composable
private fun AddMemberErrorBanner(message: String) {
    val bannerShape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bannerShape)
            .background(DangerRed.copy(alpha = 0.12f))
            .border(width = 1.dp, color = DangerRed.copy(alpha = 0.35f), shape = bannerShape)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = DangerRed,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun AddMemberSheetPreview() {
    BabaLegendsTheme {
        AddMemberSheetContent(
            sheetState = AddMemberSheetUiState(emailInput = "novo@example.com"),
            onEmailChange = {},
            onSubmit = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun AddMemberSheetErrorPreview() {
    BabaLegendsTheme {
        AddMemberSheetContent(
            sheetState = AddMemberSheetUiState(
                emailInput = "naoexiste@example.com",
                emailError = UiText.StringResource(R.string.members_sheet_add_error_user_not_found),
            ),
            onEmailChange = {},
            onSubmit = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}
