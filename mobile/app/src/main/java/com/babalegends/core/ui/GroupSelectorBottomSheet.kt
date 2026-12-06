package com.babalegends.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.data.dto.GroupRole

data class GroupOptionUiModel(
    val id: String,
    val name: String,
    val myRole: GroupRole,
    val allowMemberScheduling: Boolean = false,
)

/**
 * Bottom sheet for switching the active group, opening group settings (admin only), or creating a group.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupSelectorBottomSheet(
    groups: List<GroupOptionUiModel>,
    activeGroupId: String?,
    activeGroupRole: GroupRole?,
    onSelectGroup: (String) -> Unit,
    onOpenGroupSettings: () -> Unit,
    onCreateGroup: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceHigh,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 13.dp, bottom = 16.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderSubtle),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.home_group_selector_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                groups.forEach { group ->
                    GroupSelectorRow(
                        group = group,
                        isSelected = group.id == activeGroupId,
                        onClick = { onSelectGroup(group.id) },
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = BorderSubtle,
                modifier = Modifier.padding(vertical = 12.dp),
            )

            if (activeGroupRole == GroupRole.ADMIN) {
                SheetActionRow(
                    iconResId = R.drawable.ic_settings,
                    iconTint = TextPrimary,
                    label = stringResource(R.string.home_group_selector_action_settings),
                    textColor = TextPrimary,
                    fontWeight = FontWeight.Medium,
                    onClick = onOpenGroupSettings,
                )
            }

            SheetActionRow(
                iconResId = R.drawable.ic_plus,
                iconTint = PrimaryGreen,
                label = stringResource(R.string.home_group_selector_action_create),
                textColor = PrimaryGreen,
                fontWeight = FontWeight.SemiBold,
                onClick = onCreateGroup,
            )
        }
    }
}

@Composable
private fun GroupSelectorRow(
    group: GroupOptionUiModel,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val rowShape = RoundedCornerShape(12.dp)
    val backgroundColor = if (isSelected) PrimaryGreen.copy(alpha = 0.06f) else Color.Transparent
    val borderColor = if (isSelected) PrimaryGreen else BorderSubtle

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(rowShape)
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = rowShape)
            .semantics { selected = isSelected }
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 17.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = group.name,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                color = TextPrimary,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GroupRoleBadge(role = group.myRole)

            if (isSelected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun GroupRoleBadge(role: GroupRole) {
    val isAdmin = role == GroupRole.ADMIN
    val labelResId = if (isAdmin) R.string.home_group_role_admin else R.string.home_group_role_member
    val borderColor = if (isAdmin) TextPrimary.copy(alpha = 0.40f) else BorderSubtle
    val textColor = if (isAdmin) TextPrimary else TextMuted

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .border(width = 1.dp, color = borderColor, shape = CircleShape)
            .padding(horizontal = 11.dp, vertical = 3.dp),
    ) {
        Text(
            text = stringResource(labelResId),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                color = textColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun SheetActionRow(
    iconResId: Int,
    iconTint: Color,
    label: String,
    textColor: Color,
    fontWeight: FontWeight,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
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
                fontWeight = fontWeight,
                fontSize = 15.sp,
                lineHeight = 22.5.sp,
                color = textColor,
            ),
        )
    }
}
