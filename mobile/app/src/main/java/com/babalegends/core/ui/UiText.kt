package com.babalegends.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

/**
 * Decouples UI messages in ViewModels from Android Context/Resources.
 */
sealed interface UiText {
    data class StringResource(
        @param:StringRes @get:StringRes val resId: Int,
    ) : UiText

    data class DynamicString(val value: String) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.StringResource -> stringResource(resId)
    is UiText.DynamicString -> value
}
