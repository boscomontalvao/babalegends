package com.babalegends.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InfoBlue
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.data.dto.MatchStatus

/**
 * Displays a match status pill badge.
 *
 * @param showDetailStyle Uses the bordered detail-header style with check icon for completed matches.
 */
@Composable
fun MatchStatusPill(
    status: MatchStatus,
    showDetailStyle: Boolean = false,
) {
    when (status) {
        MatchStatus.SCHEDULED -> {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(InfoBlue.copy(alpha = 0.10f))
                    .border(width = 1.dp, color = InfoBlue.copy(alpha = 0.30f), shape = CircleShape)
                    .padding(horizontal = 11.dp, vertical = 3.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(InfoBlue),
                )
                Text(
                    text = stringResource(R.string.home_match_status_scheduled),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = InfoBlue,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        }

        MatchStatus.COMPLETED -> {
            if (showDetailStyle) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.15f))
                        .border(width = 1.dp, color = PrimaryGreen.copy(alpha = 0.30f), shape = CircleShape)
                        .padding(horizontal = 11.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_circle_outline),
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.home_match_status_completed),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = PrimaryGreen,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.home_match_status_completed),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = PrimaryGreen,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            }
        }

        MatchStatus.CANCELLED -> {
            if (showDetailStyle) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(DangerRed.copy(alpha = 0.15f))
                        .border(width = 1.dp, color = DangerRed.copy(alpha = 0.30f), shape = CircleShape)
                    .padding(horizontal = 11.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(DangerRed),
                    )
                    Text(
                        text = stringResource(R.string.home_match_status_cancelled),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = DangerRed,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(DangerRed.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.home_match_status_cancelled),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = DangerRed,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }
            }
        }
    }
}
