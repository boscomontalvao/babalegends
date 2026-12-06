package com.babalegends.feature.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.CardCrestBackground
import com.babalegends.core.theme.GoldCard
import com.babalegends.core.theme.GoldCardDark
import com.babalegends.core.theme.GoldCardLight
import com.babalegends.core.theme.GoldSurfaceMid
import com.babalegends.core.theme.GoldSurfaceTop
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary

/**
 * Decorative tilted Gold player card displayed on the Login tab.
 */
@Composable
fun ShowcaseGoldCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier = Modifier
                .offset(x = 18.dp)
                .size(width = 160.dp, height = 214.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .wrapContentSize(unbounded = true)
                    .size(width = 220.dp, height = 260.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                GoldCardLight.copy(alpha = 0.24f),
                                GoldCardLight.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )

            Box(
                modifier = Modifier
                    .size(width = 140.dp, height = 200.dp)
                    .graphicsLayer { rotationZ = 6f }
                    .dropShadow(
                        shape = RoundedCornerShape(12.dp),
                        shadow = Shadow(
                            radius = 20.dp,
                            color = Color.Black.copy(alpha = 0.55f),
                            offset = DpOffset(x = 0.dp, y = 10.dp),
                        ),
                    )
                    .dropShadow(
                        shape = RoundedCornerShape(12.dp),
                        shadow = Shadow(
                            radius = 24.dp,
                            spread = 2.dp,
                            color = GoldCardLight.copy(alpha = 0.35f),
                        ),
                    )
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(GoldCardLight, GoldCard, GoldCardDark),
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    .padding(1.5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.5.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(GoldSurfaceTop, GoldSurfaceMid, BackgroundDark),
                            ),
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldCardLight.copy(alpha = 0.28f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(180f, 0f),
                                    radius = 320f,
                                ),
                            ),
                    )

                    Image(
                        painter = painterResource(R.drawable.ic_card_frame_gold),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "80",
                                    style = TextStyle(
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp,
                                        lineHeight = 24.sp,
                                        letterSpacing = (-1.2).sp,
                                        color = GoldCardLight,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    ),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = GoldCardLight,
                                            shape = RoundedCornerShape(50),
                                        )
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = stringResource(R.string.auth_showcase_tier_gold),
                                        style = TextStyle(
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp,
                                            lineHeight = 10.sp,
                                            letterSpacing = 0.35.sp,
                                            color = OnPrimaryDark,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                        ),
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 28.dp)
                                    .background(
                                        brush = Brush.linearGradient(
                                            colors = listOf(GoldCardLight, GoldCard, GoldCardDark),
                                        ),
                                        shape = RoundedCornerShape(
                                            bottomStart = 6.dp,
                                            bottomEnd = 6.dp,
                                        ),
                                    )
                                    .padding(1.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            color = CardCrestBackground,
                                            shape = RoundedCornerShape(
                                                bottomStart = 5.dp,
                                                bottomEnd = 5.dp,
                                            ),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_card_shield_gold),
                                        contentDescription = null,
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_card_silhouette_gold),
                                contentDescription = null,
                                modifier = Modifier.size(width = 28.dp, height = 36.dp),
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = stringResource(R.string.auth_showcase_player_name),
                                style = TextStyle(
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    lineHeight = 11.sp,
                                    letterSpacing = 0.275.sp,
                                    color = TextPrimary,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                                ),
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                GoldCardLight.copy(alpha = 0.6f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                ShowcaseStatRow(
                                    leftLabel = stringResource(R.string.card_attr_pace),
                                    leftValue = "88",
                                    rightLabel = stringResource(R.string.card_attr_dribbling),
                                    rightValue = "84",
                                )
                                ShowcaseStatRow(
                                    leftLabel = stringResource(R.string.card_attr_shooting),
                                    leftValue = "82",
                                    rightLabel = stringResource(R.string.card_attr_defending),
                                    rightValue = "66",
                                )
                                ShowcaseStatRow(
                                    leftLabel = stringResource(R.string.card_attr_passing),
                                    leftValue = "76",
                                    rightLabel = stringResource(R.string.card_attr_physicality),
                                    rightValue = "84",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseStatRow(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ShowcaseStatItem(label = leftLabel, value = leftValue, modifier = Modifier.weight(1f))
        ShowcaseStatItem(label = rightLabel, value = rightValue, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ShowcaseStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                lineHeight = 9.sp,
                color = TextMuted,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}
