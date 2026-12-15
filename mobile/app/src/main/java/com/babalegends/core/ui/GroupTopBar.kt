package com.babalegends.core.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.data.dto.GroupRole

/**
 * Shared top bar displaying the active group selector pill (or brand icon when no group exists)
 * and the user's avatar with a profile and sign-out popup menu.
 */
@Composable
fun GroupTopBar(
    groupName: String?,
    userFullName: String,
    userPictureUrl: String?,
    onGroupSelectorClick: () -> Unit,
    modifier: Modifier = Modifier,
    userRole: GroupRole? = null,
    isLoggingOut: Boolean = false,
    onProfileClick: () -> Unit = {},
    onLogout: () -> Unit = {},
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
                borderColor = if (isAccountMenuExpanded) PrimaryGreen else BorderSubtle,
                textSize = 13.sp,
                modifier = Modifier
                    .drawBehind {
                        if (isAccountMenuExpanded) {
                            val ringStrokePx = 2.dp.toPx()
                            drawCircle(
                                color = PrimaryGreen.copy(alpha = 0.30f),
                                radius = (size.minDimension / 2f) + (ringStrokePx / 2f),
                                style = Stroke(width = ringStrokePx),
                            )
                        }
                    }
                    .clickable(
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.profile_menu_label),
                        onClick = { isAccountMenuExpanded = true },
                    ),
            )

            DropdownMenu(
                expanded = isAccountMenuExpanded,
                onDismissRequest = { isAccountMenuExpanded = false },
                offset = DpOffset(x = 0.dp, y = 8.dp),
                shape = RoundedCornerShape(16.dp),
                containerColor = SurfaceHigh,
                tonalElevation = 0.dp,
                shadowElevation = 12.dp,
                border = BorderStroke(width = 1.dp, color = BorderSubtle),
                modifier = Modifier.width(240.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(
                            name = userFullName,
                            pictureUrl = userPictureUrl,
                            size = 40.dp,
                            backgroundColor = SurfaceDark,
                            borderWidth = 1.dp,
                            borderColor = BorderSubtle,
                            textSize = 14.sp,
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userFullName,
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    color = TextPrimary,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )

                            if (userRole != null) {
                                val roleResId = when (userRole) {
                                    GroupRole.ADMIN -> R.string.home_group_role_admin
                                    GroupRole.MEMBER -> R.string.home_group_role_member
                                }
                                Text(
                                    text = stringResource(roleResId),
                                    style = TextStyle(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp,
                                        color = TextMuted,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    HorizontalDivider(
                        thickness = 1.dp,
                        color = BorderSubtle,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )

                    AccountMenuActionRow(
                        iconResId = R.drawable.ic_person,
                        iconTint = TextMuted,
                        label = stringResource(R.string.profile_title),
                        textColor = TextPrimary,
                        enabled = true,
                        onClick = {
                            isAccountMenuExpanded = false
                            onProfileClick()
                        },
                    )

                    AccountMenuActionRow(
                        iconResId = R.drawable.ic_logout,
                        iconTint = DangerRed,
                        label = stringResource(R.string.profile_action_logout),
                        textColor = DangerRed,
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
}

@Composable
private fun AccountMenuActionRow(
    @DrawableRes iconResId: Int,
    iconTint: Color,
    label: String,
    textColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = textColor,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
