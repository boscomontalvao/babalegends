package com.babalegends.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted

enum class BabaLegendsTab(
    @param:StringRes val labelResId: Int,
    @param:DrawableRes val iconResId: Int,
) {
    HOME(labelResId = R.string.nav_home, iconResId = R.drawable.ic_nav_home),
    MATCHES(labelResId = R.string.nav_matches, iconResId = R.drawable.ic_nav_matches),
    MEMBERS(labelResId = R.string.nav_members, iconResId = R.drawable.ic_nav_members),
    CARD(labelResId = R.string.nav_card, iconResId = R.drawable.ic_nav_card),
}

/**
 * Floating pill-shaped bottom navigation bar matching the BabaLegends design system.
 */
@Composable
fun BabaLegendsBottomBar(
    selectedTab: BabaLegendsTab,
    onSelectTab: (BabaLegendsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barShape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .dropShadow(
                    shape = barShape,
                    shadow = Shadow(
                        radius = 8.dp,
                        color = Color.Black.copy(alpha = 0.45f),
                        offset = DpOffset(x = 0.dp, y = 4.dp),
                    ),
                )
                .clip(barShape)
                .background(SurfaceHigh)
                .border(width = 1.dp, color = BorderSubtle, shape = barShape)
                .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BabaLegendsTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                BottomNavItem(
                    tab = tab,
                    isSelected = isSelected,
                    onClick = { onSelectTab(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    tab: BabaLegendsTab,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(tab.labelResId)
    val contentColor = if (isSelected) PrimaryGreen else TextMuted
    val pillBackground = if (isSelected) PrimaryGreen.copy(alpha = 0.15f) else Color.Transparent

    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(pillBackground)
                .padding(horizontal = 14.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(tab.iconResId),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                color = contentColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            maxLines = 1,
        )
    }
}
