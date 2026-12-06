package com.babalegends.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextPrimary

/**
 * Returns up to two uppercase initials for a user name (e.g. "Eduardo Lima" -> "EL").
 */
fun computeNameInitials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return "?"
    val initials = if (words.size == 1) {
        words[0].take(2)
    } else {
        "${words.first().first()}${words.last().first()}"
    }
    return initials.uppercase()
}

/**
 * Circular user avatar displaying a profile image when available, falling back to initials.
 */
@Composable
fun UserAvatar(
    name: String,
    pictureUrl: String?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    backgroundColor: Color = SurfaceHigh,
    borderWidth: Dp = 0.dp,
    borderColor: Color = Color.Transparent,
    textSize: TextUnit = 12.sp,
    textColor: Color = TextPrimary,
) {
    val initials = remember(name) { computeNameInitials(name) }
    val borderModifier = if (borderWidth > 0.dp) {
        Modifier.border(width = borderWidth, color = borderColor, shape = CircleShape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor)
            .then(borderModifier),
        contentAlignment = Alignment.Center,
    ) {
        val trimmedUrl = pictureUrl?.trim()?.takeIf { it.isNotEmpty() }
        if (trimmedUrl != null) {
            SubcomposeAsyncImage(
                model = trimmedUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    AvatarInitialsText(
                        initials = initials,
                        textSize = textSize,
                        textColor = textColor,
                    )
                },
                error = {
                    AvatarInitialsText(
                        initials = initials,
                        textSize = textSize,
                        textColor = textColor,
                    )
                },
            )
        } else {
            AvatarInitialsText(
                initials = initials,
                textSize = textSize,
                textColor = textColor,
            )
        }
    }
}

@Composable
private fun AvatarInitialsText(
    initials: String,
    textSize: TextUnit,
    textColor: Color,
) {
    Text(
        text = initials,
        style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = textSize,
            lineHeight = textSize,
            color = textColor,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
        textAlign = TextAlign.Center,
    )
}
