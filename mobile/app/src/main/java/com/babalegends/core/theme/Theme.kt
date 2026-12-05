package com.babalegends.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BabaLegendsDarkColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = OnPrimaryDark,
    primaryContainer = SurfaceHigh,
    onPrimaryContainer = TextPrimary,
    secondary = SurfaceHigh,
    onSecondary = TextPrimary,
    secondaryContainer = SurfaceHigh,
    onSecondaryContainer = TextPrimary,
    tertiary = GoldHighlight,
    onTertiary = OnGoldDark,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = BackgroundDark,
    surfaceContainerLow = SidebarSurface,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceElevated,
    error = DangerRed,
    onError = Color.White,
    outline = BorderSubtle,
    outlineVariant = SurfaceMuted,
)

@Composable
fun BabaLegendsTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = BabaLegendsDarkColorScheme,
        typography = BabaLegendsTypography,
        shapes = BabaLegendsShapes,
        content = content,
    )
}

object BabaLegendsDefaults {

    /**
     * Borderless at rest, revealing an outline only on focus or validation error.
     */
    @Composable
    fun textFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedBorderColor = Color.Transparent,
        disabledBorderColor = Color.Transparent,
        focusedBorderColor = PrimaryGreen,
        errorBorderColor = DangerRed,
        focusedContainerColor = BackgroundDark,
        unfocusedContainerColor = BackgroundDark,
        disabledContainerColor = BackgroundDark,
        errorContainerColor = BackgroundDark,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        errorTextColor = TextPrimary,
        focusedPlaceholderColor = TextSubtle,
        unfocusedPlaceholderColor = TextSubtle,
        cursorColor = PrimaryGreen,
        errorCursorColor = DangerRed,
    )
}
