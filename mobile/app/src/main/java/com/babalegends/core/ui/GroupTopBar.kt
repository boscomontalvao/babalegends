package com.babalegends.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextPrimary

/**
 * Shared top bar displaying the active group selector pill (or brand icon when no group exists)
 * and the user's avatar with an account logout menu.
 */
@Composable
fun GroupTopBar(
    groupName: String?,
    userFullName: String,
    userPictureUrl: String?,
    isLoggingOut: Boolean,
    onGroupSelectorClick: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var isAccountMenuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (groupName != null) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SurfaceDark)
                    .border(width = 1.dp, color = BorderSubtle, shape = CircleShape)
                    .clickable(role = Role.Button, onClick = onGroupSelectorClick)
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = groupName,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        lineHeight = 13.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Image(
                    painter = painterResource(R.drawable.ic_chevron_down),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        } else {
            val brandBadgeShape = RoundedCornerShape(12.dp)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .dropShadow(
                        shape = brandBadgeShape,
                        shadow = Shadow(
                            radius = 6.dp,
                            color = Color.Black.copy(alpha = 0.15f),
                            offset = DpOffset(x = 0.dp, y = 4.dp),
                        ),
                    )
                    .clip(brandBadgeShape)
                    .background(SurfaceHigh),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_home_brand_ball),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        Box {
            UserAvatar(
                name = userFullName,
                pictureUrl = userPictureUrl,
                size = 36.dp,
                backgroundColor = SurfaceDark,
                borderWidth = 1.dp,
                borderColor = BorderSubtle,
                textSize = 13.sp,
                modifier = Modifier.clickable(
                    role = Role.Button,
                    onClick = { isAccountMenuExpanded = true },
                ),
            )

            DropdownMenu(
                expanded = isAccountMenuExpanded,
                onDismissRequest = { isAccountMenuExpanded = false },
                containerColor = SurfaceHigh,
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(R.string.home_button_logout),
                            style = TextStyle(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DangerRed,
                            ),
                        )
                    },
                    enabled = !isLoggingOut,
                    onClick = {
                        isAccountMenuExpanded = false
                        onLogout()
                    },
                )
            }
        }
    }
}
