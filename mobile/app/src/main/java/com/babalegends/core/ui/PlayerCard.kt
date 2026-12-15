package com.babalegends.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BronzeCardBorder
import com.babalegends.core.theme.BronzeCardBottom
import com.babalegends.core.theme.BronzeCardRating
import com.babalegends.core.theme.BronzeCardSilhouette
import com.babalegends.core.theme.BronzeCardTop
import com.babalegends.core.theme.CardCrestBackground
import com.babalegends.core.theme.GoldCard
import com.babalegends.core.theme.GoldCardDark
import com.babalegends.core.theme.GoldCardLight
import com.babalegends.core.theme.GoldSurfaceMid
import com.babalegends.core.theme.GoldSurfaceTop
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.LegendaryBlue
import com.babalegends.core.theme.LegendaryCyan
import com.babalegends.core.theme.LegendaryPurple
import com.babalegends.core.theme.LegendaryPurpleLight
import com.babalegends.core.theme.LegendarySurfaceMid
import com.babalegends.core.theme.LegendarySurfaceTop
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SilverCardBorder
import com.babalegends.core.theme.SilverCardBottom
import com.babalegends.core.theme.SilverCardRating
import com.babalegends.core.theme.SilverCardSilhouette
import com.babalegends.core.theme.SilverCardTop
import com.babalegends.core.theme.SilverLight
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.data.dto.CardResponseDto

/**
 * Visual tier of a player card, derived from its overall rating.
 */
enum class CardTier(@param:StringRes val labelResId: Int) {
    BRONZE(R.string.card_tier_bronze),
    SILVER(R.string.card_tier_silver),
    GOLD(R.string.card_tier_gold),
    LEGENDARY(R.string.card_tier_legendary);

    companion object {
        private const val BRONZE_MAX = 59
        private const val SILVER_MAX = 75
        private const val GOLD_MAX = 85

        fun fromOverall(overall: Int): CardTier = when {
            overall <= BRONZE_MAX -> BRONZE
            overall <= SILVER_MAX -> SILVER
            overall <= GOLD_MAX -> GOLD
            else -> LEGENDARY
        }
    }
}

/**
 * Layout presets for [PlayerCard] covering every context from full reveal to mini strip slots.
 */
enum class PlayerCardSize(
    val defaultWidth: Dp,
    val defaultHeight: Dp,
    val cornerRadius: Dp,
    val borderWidth: Dp,
    val contentPadding: Dp,
    val isFullLayout: Boolean,
    val abbreviateName: Boolean,
) {
    REVEAL_LARGE(
        defaultWidth = 300.dp,
        defaultHeight = 430.dp,
        cornerRadius = 20.dp,
        borderWidth = 2.5.dp,
        contentPadding = 20.dp,
        isFullLayout = true,
        abbreviateName = false,
    ),
    FINAL_MEDIUM(
        defaultWidth = 220.dp,
        defaultHeight = 315.dp,
        cornerRadius = 16.dp,
        borderWidth = 2.dp,
        contentPadding = 16.dp,
        isFullLayout = true,
        abbreviateName = false,
    ),
    OVERVIEW_FULL(
        defaultWidth = 173.dp,
        defaultHeight = 248.dp,
        cornerRadius = 14.dp,
        borderWidth = 2.dp,
        contentPadding = 12.dp,
        isFullLayout = true,
        abbreviateName = false,
    ),
    COMPACT_MEDIUM(
        defaultWidth = 111.dp,
        defaultHeight = 150.dp,
        cornerRadius = 12.dp,
        borderWidth = 1.dp,
        contentPadding = 11.dp,
        isFullLayout = false,
        abbreviateName = false,
    ),
    COMPACT_SMALL(
        defaultWidth = 83.dp,
        defaultHeight = 116.dp,
        cornerRadius = 10.dp,
        borderWidth = 1.dp,
        contentPadding = 9.dp,
        isFullLayout = false,
        abbreviateName = true,
    ),
    MINI_SLOT(
        defaultWidth = 48.dp,
        defaultHeight = 66.dp,
        cornerRadius = 8.dp,
        borderWidth = 1.5.dp,
        contentPadding = 4.dp,
        isFullLayout = false,
        abbreviateName = false,
    ),
}

private data class CardTierVisuals(
    val borderBrush: Brush,
    val surfaceBrush: Brush,
    val glowColor: Color,
    val topShimmerColor: Color,
    val ratingBrush: Brush,
    val pillBackground: Color,
    val pillBorder: Color,
    val pillTextColor: Color,
    val crestBackground: Color,
    val crestBorderBrush: Brush,
    val crestTextBrush: Brush,
    val nameBrush: Brush,
    val dividerBrush: Brush,
    val silhouetteTint: Color?,
    val frameTint: Color?,
    val frameAlpha: Float,
    @param:DrawableRes val frameResId: Int,
    @param:DrawableRes val shieldResId: Int,
    @param:DrawableRes val silhouetteResId: Int,
    val isLegendary: Boolean,
)

private data class FullCardMetrics(
    val overallFontSize: TextUnit,
    val overallLineHeight: TextUnit,
    val overallLetterSpacing: TextUnit,
    val pillFontSize: TextUnit,
    val pillLineHeight: TextUnit,
    val pillHorizontalPadding: Dp,
    val pillVerticalPadding: Dp,
    val crestWidth: Dp,
    val crestHeight: Dp,
    val crestCornerRadius: Dp,
    val crestIconSize: Dp,
    val crestFontSize: TextUnit,
    val portraitContainerSize: Dp,
    val silhouetteWidth: Dp,
    val silhouetteHeight: Dp,
    val photoCornerRadius: Dp,
    val photoOffsetY: Dp,
    val nameFontSize: TextUnit,
    val nameLineHeight: TextUnit,
    val dividerVerticalPadding: Dp,
    val attrRowHeight: Dp,
    val attrHorizontalGap: Dp,
    val attrHorizontalPadding: Dp,
    val attrLabelFontSize: TextUnit,
    val attrValueFontSize: TextUnit,
)

private data class CompactCardMetrics(
    val overallFontSize: TextUnit,
    val overallLineHeight: TextUnit,
    val portraitContainerSize: Dp,
    val silhouetteWidth: Dp,
    val silhouetteHeight: Dp,
    val photoCornerRadius: Dp,
    val photoOffsetY: Dp,
    val nameFontSize: TextUnit,
    val nameLineHeight: TextUnit,
)

private object PlayerCardDefaults {
    const val ATTRIBUTE_NUMBER_FEATURES = "tnum"
    const val BADGE_CORNER_PERCENT = 50

    fun visualsFor(tier: CardTier): CardTierVisuals = when (tier) {
        CardTier.BRONZE -> CardTierVisuals(
            borderBrush = SolidColor(BronzeCardBorder),
            surfaceBrush = Brush.verticalGradient(listOf(BronzeCardTop, BronzeCardBottom)),
            glowColor = BronzeCardBorder.copy(alpha = 0.22f),
            topShimmerColor = BronzeCardBorder.copy(alpha = 0.18f),
            ratingBrush = SolidColor(BronzeCardRating),
            pillBackground = BronzeCardBorder.copy(alpha = 0.14f),
            pillBorder = BronzeCardBorder,
            pillTextColor = BronzeCardRating,
            crestBackground = BronzeCardBottom.copy(alpha = 0.9f),
            crestBorderBrush = SolidColor(BronzeCardBorder),
            crestTextBrush = SolidColor(BronzeCardRating),
            nameBrush = SolidColor(TextPrimary),
            dividerBrush = Brush.horizontalGradient(
                listOf(Color.Transparent, BronzeCardBorder.copy(alpha = 0.6f), Color.Transparent),
            ),
            silhouetteTint = BronzeCardSilhouette,
            frameTint = BronzeCardSilhouette,
            frameAlpha = 0.20f,
            frameResId = R.drawable.ic_card_frame,
            shieldResId = R.drawable.ic_card_shield,
            silhouetteResId = R.drawable.ic_card_silhouette,
            isLegendary = false,
        )

        CardTier.SILVER -> CardTierVisuals(
            borderBrush = SolidColor(SilverCardBorder),
            surfaceBrush = Brush.verticalGradient(listOf(SilverCardTop, SilverCardBottom)),
            glowColor = SilverCardBorder.copy(alpha = 0.18f),
            topShimmerColor = SilverCardBorder.copy(alpha = 0.16f),
            ratingBrush = SolidColor(SilverCardRating),
            pillBackground = SilverCardBorder.copy(alpha = 0.12f),
            pillBorder = SilverCardBorder,
            pillTextColor = SilverCardRating,
            crestBackground = SilverCardBottom.copy(alpha = 0.9f),
            crestBorderBrush = SolidColor(SilverCardBorder),
            crestTextBrush = SolidColor(SilverCardRating),
            nameBrush = SolidColor(TextPrimary),
            dividerBrush = Brush.horizontalGradient(
                listOf(Color.Transparent, SilverCardBorder.copy(alpha = 0.55f), Color.Transparent),
            ),
            silhouetteTint = SilverCardSilhouette,
            frameTint = SilverCardSilhouette,
            frameAlpha = 0.14f,
            frameResId = R.drawable.ic_card_frame,
            shieldResId = R.drawable.ic_card_shield,
            silhouetteResId = R.drawable.ic_card_silhouette,
            isLegendary = false,
        )

        CardTier.GOLD -> CardTierVisuals(
            borderBrush = Brush.linearGradient(listOf(GoldCardLight, GoldCard, GoldCardDark)),
            surfaceBrush = Brush.verticalGradient(
                listOf(GoldSurfaceTop, GoldSurfaceMid, BackgroundDark),
            ),
            glowColor = GoldCardLight.copy(alpha = 0.24f),
            topShimmerColor = GoldCardLight.copy(alpha = 0.26f),
            ratingBrush = SolidColor(GoldCardLight),
            pillBackground = GoldCardLight.copy(alpha = 0.15f),
            pillBorder = GoldCardLight.copy(alpha = 0.35f),
            pillTextColor = GoldCardLight,
            crestBackground = CardCrestBackground,
            crestBorderBrush = Brush.linearGradient(listOf(GoldCardLight, GoldCard, GoldCardDark)),
            crestTextBrush = SolidColor(GoldCardLight),
            nameBrush = SolidColor(TextPrimary),
            dividerBrush = Brush.horizontalGradient(
                listOf(Color.Transparent, GoldCardLight.copy(alpha = 0.6f), Color.Transparent),
            ),
            silhouetteTint = GoldCardLight,
            frameTint = GoldCardLight,
            frameAlpha = 0.20f,
            frameResId = R.drawable.ic_card_frame,
            shieldResId = R.drawable.ic_card_shield,
            silhouetteResId = R.drawable.ic_card_silhouette,
            isLegendary = false,
        )

        CardTier.LEGENDARY -> CardTierVisuals(
            borderBrush = Brush.linearGradient(
                listOf(LegendaryCyan, LegendaryPurple, GoldCardLight),
            ),
            surfaceBrush = Brush.verticalGradient(
                listOf(LegendarySurfaceTop, LegendarySurfaceMid, BackgroundDark),
            ),
            glowColor = LegendaryPurple.copy(alpha = 0.28f),
            topShimmerColor = LegendaryCyan.copy(alpha = 0.22f),
            ratingBrush = Brush.linearGradient(
                listOf(LegendaryCyan, LegendaryPurpleLight, GoldCardLight),
            ),
            pillBackground = LegendaryPurple.copy(alpha = 0.20f),
            pillBorder = LegendaryCyan.copy(alpha = 0.40f),
            pillTextColor = LegendaryCyan,
            crestBackground = CardCrestBackground,
            crestBorderBrush = Brush.linearGradient(
                listOf(LegendaryCyan, LegendaryPurple, GoldCardLight),
            ),
            crestTextBrush = Brush.linearGradient(
                listOf(LegendaryCyan, LegendaryPurpleLight, GoldCardLight),
            ),
            nameBrush = Brush.linearGradient(listOf(TextPrimary, SilverLight, GoldCardLight)),
            dividerBrush = Brush.horizontalGradient(
                listOf(
                    Color.Transparent,
                    LegendaryCyan.copy(alpha = 0.6f),
                    LegendaryPurple.copy(alpha = 0.6f),
                    GoldCardLight.copy(alpha = 0.6f),
                    Color.Transparent,
                ),
            ),
            silhouetteTint = null,
            frameTint = null,
            frameAlpha = 1f,
            frameResId = R.drawable.ic_card_frame_legendary,
            shieldResId = R.drawable.ic_card_shield_legendary,
            silhouetteResId = R.drawable.ic_card_silhouette_legendary,
            isLegendary = true,
        )
    }

    fun fullMetricsFor(size: PlayerCardSize): FullCardMetrics = when (size) {
        PlayerCardSize.REVEAL_LARGE -> FullCardMetrics(
            overallFontSize = 56.sp,
            overallLineHeight = 56.sp,
            overallLetterSpacing = 1.sp,
            pillFontSize = 11.sp,
            pillLineHeight = 14.sp,
            pillHorizontalPadding = 9.dp,
            pillVerticalPadding = 3.dp,
            crestWidth = 48.dp,
            crestHeight = 56.dp,
            crestCornerRadius = 11.dp,
            crestIconSize = 18.dp,
            crestFontSize = 8.sp,
            portraitContainerSize = 128.dp,
            silhouetteWidth = 75.dp,
            silhouetteHeight = 96.dp,
            photoCornerRadius = 20.dp,
            photoOffsetY = (-8).dp,
            nameFontSize = 28.sp,
            nameLineHeight = 28.sp,
            dividerVerticalPadding = 6.dp,
            attrRowHeight = 24.dp,
            attrHorizontalGap = 24.dp,
            attrHorizontalPadding = 12.dp,
            attrLabelFontSize = 14.sp,
            attrValueFontSize = 20.sp,
        )

        PlayerCardSize.FINAL_MEDIUM -> FullCardMetrics(
            overallFontSize = 48.sp,
            overallLineHeight = 46.sp,
            overallLetterSpacing = 0.8.sp,
            pillFontSize = 10.sp,
            pillLineHeight = 12.sp,
            pillHorizontalPadding = 9.dp,
            pillVerticalPadding = 3.dp,
            crestWidth = 36.dp,
            crestHeight = 44.dp,
            crestCornerRadius = 8.dp,
            crestIconSize = 15.dp,
            crestFontSize = 7.sp,
            portraitContainerSize = 80.dp,
            silhouetteWidth = 47.dp,
            silhouetteHeight = 60.dp,
            photoCornerRadius = 14.dp,
            photoOffsetY = (-6).dp,
            nameFontSize = 22.sp,
            nameLineHeight = 22.sp,
            dividerVerticalPadding = 5.dp,
            attrRowHeight = 18.dp,
            attrHorizontalGap = 16.dp,
            attrHorizontalPadding = 8.dp,
            attrLabelFontSize = 12.sp,
            attrValueFontSize = 16.sp,
        )

        PlayerCardSize.OVERVIEW_FULL,
        PlayerCardSize.COMPACT_MEDIUM,
        PlayerCardSize.COMPACT_SMALL,
        PlayerCardSize.MINI_SLOT,
        -> FullCardMetrics(
            overallFontSize = 38.sp,
            overallLineHeight = 36.sp,
            overallLetterSpacing = 0.6.sp,
            pillFontSize = 8.sp,
            pillLineHeight = 9.sp,
            pillHorizontalPadding = 7.dp,
            pillVerticalPadding = 2.dp,
            crestWidth = 28.dp,
            crestHeight = 34.dp,
            crestCornerRadius = 6.dp,
            crestIconSize = 12.dp,
            crestFontSize = 6.sp,
            portraitContainerSize = 64.dp,
            silhouetteWidth = 38.dp,
            silhouetteHeight = 48.dp,
            photoCornerRadius = 12.dp,
            photoOffsetY = (-5).dp,
            nameFontSize = 16.sp,
            nameLineHeight = 16.sp,
            dividerVerticalPadding = 4.dp,
            attrRowHeight = 16.dp,
            attrHorizontalGap = 12.dp,
            attrHorizontalPadding = 6.dp,
            attrLabelFontSize = 9.sp,
            attrValueFontSize = 13.sp,
        )
    }

    fun compactMetricsFor(size: PlayerCardSize): CompactCardMetrics = when (size) {
        PlayerCardSize.COMPACT_SMALL -> CompactCardMetrics(
            overallFontSize = 24.sp,
            overallLineHeight = 24.sp,
            portraitContainerSize = 36.dp,
            silhouetteWidth = 23.dp,
            silhouetteHeight = 30.dp,
            photoCornerRadius = 8.dp,
            photoOffsetY = (-2).dp,
            nameFontSize = 10.sp,
            nameLineHeight = 12.sp,
        )

        else -> CompactCardMetrics(
            overallFontSize = 28.sp,
            overallLineHeight = 28.sp,
            portraitContainerSize = 48.dp,
            silhouetteWidth = 30.dp,
            silhouetteHeight = 38.dp,
            photoCornerRadius = 10.dp,
            photoOffsetY = (-3).dp,
            nameFontSize = 12.sp,
            nameLineHeight = 14.sp,
        )
    }

    fun formatAbbreviatedName(name: String): String {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return ""
        if (words.size == 1) return words.first().uppercase()
        return "${words.first().first().uppercaseChar()}. ${words.last().uppercase()}"
    }
}

/**
 * Shared FIFA-style player card supporting all sizes from reveal to compact grids and strip slots.
 */
@Composable
fun PlayerCard(
    card: CardResponseDto,
    size: PlayerCardSize,
    modifier: Modifier = Modifier,
    isCurrentUser: Boolean = false,
    tierOverride: CardTier? = null,
    shimmerProgress: Float? = null,
    glowMultiplier: Float = 1f,
    abbreviateNameOverride: Boolean? = null,
) {
    val tier = remember(card.overall, tierOverride) {
        tierOverride ?: CardTier.fromOverall(card.overall)
    }
    val visuals = remember(tier) { PlayerCardDefaults.visualsFor(tier) }
    val tierLabel = stringResource(tier.labelResId)
    val accessibilityDescription = stringResource(
        R.string.card_content_description,
        card.name,
        card.overall,
        tierLabel,
    )
    val outerShape = RoundedCornerShape(size.cornerRadius)
    val innerShape = RoundedCornerShape((size.cornerRadius - size.borderWidth).coerceAtLeast(2.dp))

    Box(
        modifier = modifier
            .width(size.defaultWidth)
            .height(size.defaultHeight)
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDescription
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (size != PlayerCardSize.MINI_SLOT) {
                        Modifier.cardTierGlowShadow(
                            shape = outerShape,
                            baseRadius = if (size.isFullLayout) 18.dp else 12.dp,
                            visuals = visuals,
                            glowMultiplier = glowMultiplier,
                        )
                    } else {
                        Modifier
                    },
                )
                .background(brush = visuals.borderBrush, shape = outerShape)
                .padding(size.borderWidth),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(innerShape)
                    .background(brush = visuals.surfaceBrush),
            ) {
                when {
                    size == PlayerCardSize.MINI_SLOT -> {
                        MiniSlotCardBody(
                            card = card,
                            visuals = visuals,
                            contentPadding = size.contentPadding,
                        )
                    }

                    size.isFullLayout -> {
                        FullCardBody(
                            card = card,
                            tierLabel = tierLabel,
                            visuals = visuals,
                            metrics = PlayerCardDefaults.fullMetricsFor(size),
                            contentPadding = size.contentPadding,
                            shimmerProgress = shimmerProgress,
                        )
                    }

                    else -> {
                        CompactCardBody(
                            card = card,
                            abbreviateName = abbreviateNameOverride ?: size.abbreviateName,
                            visuals = visuals,
                            metrics = PlayerCardDefaults.compactMetricsFor(size),
                            contentPadding = size.contentPadding,
                        )
                    }
                }
            }
        }

        if (isCurrentUser && size != PlayerCardSize.MINI_SLOT) {
            YouBadge(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-8).dp, y = (-10).dp),
            )
        }
    }
}

@Composable
private fun FullCardBody(
    card: CardResponseDto,
    tierLabel: String,
    visuals: CardTierVisuals,
    metrics: FullCardMetrics,
    contentPadding: Dp,
    shimmerProgress: Float? = null,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(visuals.topShimmerColor, Color.Transparent),
                        center = Offset(300f, 0f),
                        radius = 450f,
                    ),
                ),
        )

        if (visuals.isLegendary) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 40.dp, y = (-40).dp)
                    .size(140.dp)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                LegendaryBlue.copy(alpha = 0.22f),
                                LegendaryPurple.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                        ),
                        shape = CircleShape,
                    ),
            )
        }

        Image(
            painter = painterResource(visuals.frameResId),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            alpha = visuals.frameAlpha,
            colorFilter = visuals.frameTint?.let { ColorFilter.tint(it) },
            modifier = Modifier.fillMaxSize(),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = card.overall.toString(),
                        style = TextStyle(
                            brush = visuals.ratingBrush,
                            fontFamily = BarlowCondensedFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = metrics.overallFontSize,
                            lineHeight = metrics.overallLineHeight,
                            letterSpacing = metrics.overallLetterSpacing,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .background(
                                color = visuals.pillBackground,
                                shape = RoundedCornerShape(PlayerCardDefaults.BADGE_CORNER_PERCENT),
                            )
                            .border(
                                width = 1.dp,
                                color = visuals.pillBorder,
                                shape = RoundedCornerShape(PlayerCardDefaults.BADGE_CORNER_PERCENT),
                            )
                            .padding(
                                horizontal = metrics.pillHorizontalPadding,
                                vertical = metrics.pillVerticalPadding,
                            ),
                    ) {
                        Text(
                            text = tierLabel,
                            style = TextStyle(
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = metrics.pillFontSize,
                                lineHeight = metrics.pillLineHeight,
                                letterSpacing = 0.9.sp,
                                color = visuals.pillTextColor,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                            ),
                        )
                    }
                }

                CrestBadge(visuals = visuals, metrics = metrics)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(metrics.portraitContainerSize + 24.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(visuals.glowColor, Color.Transparent),
                            ),
                            shape = CircleShape,
                        ),
                )
                PlayerPortrait(
                    pictureUrl = card.pictureUrl,
                    visuals = visuals,
                    containerSize = metrics.portraitContainerSize,
                    silhouetteWidth = metrics.silhouetteWidth,
                    silhouetteHeight = metrics.silhouetteHeight,
                    photoCornerRadius = metrics.photoCornerRadius,
                    photoOffsetY = metrics.photoOffsetY,
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = card.name.uppercase(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        brush = visuals.nameBrush,
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = metrics.nameFontSize,
                        lineHeight = metrics.nameLineHeight,
                        letterSpacing = 0.5.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = metrics.dividerVerticalPadding)
                        .height(1.dp)
                        .background(brush = visuals.dividerBrush),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = metrics.attrHorizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    AttributeRow(
                        leftLabel = stringResource(R.string.card_attr_pace),
                        leftValue = card.pace,
                        rightLabel = stringResource(R.string.card_attr_dribbling),
                        rightValue = card.dribbling,
                        metrics = metrics,
                    )
                    AttributeRow(
                        leftLabel = stringResource(R.string.card_attr_shooting),
                        leftValue = card.shooting,
                        rightLabel = stringResource(R.string.card_attr_defending),
                        rightValue = card.defending,
                        metrics = metrics,
                    )
                    AttributeRow(
                        leftLabel = stringResource(R.string.card_attr_passing),
                        leftValue = card.passing,
                        rightLabel = stringResource(R.string.card_attr_physicality),
                        rightValue = card.physicality,
                        metrics = metrics,
                    )
                }
            }
        }

        if (visuals.isLegendary && shimmerProgress != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val width = this.size.width
                        val height = this.size.height
                        val bandWidth = width * 0.65f
                        val centerX = shimmerProgress * width
                        val start = Offset(centerX - bandWidth, 0f)
                        val end = Offset(centerX + bandWidth, height)
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    LegendaryCyan.copy(alpha = 0.16f),
                                    Color.White.copy(alpha = 0.22f),
                                    LegendaryPurpleLight.copy(alpha = 0.16f),
                                    GoldCardLight.copy(alpha = 0.12f),
                                    Color.Transparent,
                                ),
                                start = start,
                                end = end,
                            ),
                        )
                    },
            )
        }
    }
}

/**
 * Face-down card back matching the auth-shell showcase design, styled per card tier.
 */
@Composable
fun PlayerCardBack(
    tier: CardTier,
    size: PlayerCardSize = PlayerCardSize.REVEAL_LARGE,
    modifier: Modifier = Modifier,
    glowMultiplier: Float = 1f,
) {
    val visuals = remember(tier) { PlayerCardDefaults.visualsFor(tier) }
    val outerShape = RoundedCornerShape(size.cornerRadius)
    val innerShape = RoundedCornerShape((size.cornerRadius - size.borderWidth).coerceAtLeast(2.dp))

    Box(
        modifier = modifier
            .width(size.defaultWidth)
            .height(size.defaultHeight)
            .cardTierGlowShadow(
                shape = outerShape,
                baseRadius = if (size.isFullLayout) 18.dp else 12.dp,
                visuals = visuals,
                glowMultiplier = glowMultiplier,
            )
            .background(brush = visuals.borderBrush, shape = outerShape)
            .padding(size.borderWidth),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .background(brush = visuals.surfaceBrush),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(visuals.topShimmerColor, Color.Transparent),
                                center = Offset(this.size.width / 2f, this.size.height / 2f),
                                radius = this.size.maxDimension * 0.65f,
                            ),
                        )
                    },
            )

            Image(
                painter = painterResource(visuals.frameResId),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                alpha = visuals.frameAlpha,
                colorFilter = visuals.frameTint?.let { ColorFilter.tint(it) },
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(size.contentPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val crestShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .dropShadow(
                            shape = crestShape,
                            shadow = Shadow(
                                radius = 10.dp,
                                color = Color.Black.copy(alpha = 0.35f),
                                offset = DpOffset(x = 0.dp, y = 4.dp),
                            ),
                        )
                        .clip(crestShape)
                        .background(CardCrestBackground)
                        .border(width = 1.dp, color = visuals.pillBorder, shape = crestShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(visuals.shieldResId),
                        contentDescription = null,
                        colorFilter = visuals.silhouetteTint?.let { ColorFilter.tint(it) },
                        modifier = Modifier.size(width = 28.dp, height = 35.dp),
                    )
                }

                Text(
                    text = stringResource(R.string.auth_brand_name),
                    style = TextStyle(
                        brush = visuals.ratingBrush,
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        letterSpacing = 2.24.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
            }
        }
    }
}

private fun Modifier.cardTierGlowShadow(
    shape: RoundedCornerShape,
    baseRadius: Dp,
    visuals: CardTierVisuals,
    glowMultiplier: Float,
): Modifier {
    val clampedMultiplier = glowMultiplier.coerceAtLeast(0.4f)
    val effectiveRadius = (baseRadius.value * clampedMultiplier).dp
    val effectiveSpread = ((clampedMultiplier - 1f).coerceAtLeast(0f) * 5f).dp
    val effectiveAlpha = (visuals.glowColor.alpha * clampedMultiplier).coerceIn(0f, 0.85f)

    val primaryShadow = dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = effectiveRadius,
            spread = effectiveSpread,
            color = visuals.glowColor.copy(alpha = effectiveAlpha),
            offset = DpOffset.Zero,
        ),
    )

    return if (visuals.isLegendary && clampedMultiplier > 1.05f) {
        val secondaryAlpha = ((clampedMultiplier - 1f) * 0.28f).coerceIn(0f, 0.55f)
        primaryShadow.dropShadow(
            shape = shape,
            shadow = Shadow(
                radius = (22f * clampedMultiplier).dp,
                spread = ((clampedMultiplier - 1f) * 3f).dp,
                color = LegendaryCyan.copy(alpha = secondaryAlpha),
                offset = DpOffset.Zero,
            ),
        )
    } else {
        primaryShadow
    }
}

@Composable
private fun CrestBadge(
    visuals: CardTierVisuals,
    metrics: FullCardMetrics,
) {
    val outerShape = RoundedCornerShape(
        bottomStart = metrics.crestCornerRadius,
        bottomEnd = metrics.crestCornerRadius,
    )
    val innerShape = RoundedCornerShape(
        bottomStart = (metrics.crestCornerRadius - 1.dp).coerceAtLeast(2.dp),
        bottomEnd = (metrics.crestCornerRadius - 1.dp).coerceAtLeast(2.dp),
    )

    Box(
        modifier = Modifier
            .size(width = metrics.crestWidth, height = metrics.crestHeight)
            .background(brush = visuals.crestBorderBrush, shape = outerShape)
            .padding(1.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = visuals.crestBackground, shape = innerShape),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(visuals.shieldResId),
                contentDescription = null,
                colorFilter = visuals.silhouetteTint?.let { ColorFilter.tint(it) },
                modifier = Modifier.size(metrics.crestIconSize),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.card_crest_label),
                style = TextStyle(
                    brush = visuals.crestTextBrush,
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = metrics.crestFontSize,
                    lineHeight = metrics.crestFontSize,
                    letterSpacing = 0.35.sp,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }
    }
}

@Composable
private fun AttributeRow(
    leftLabel: String,
    leftValue: Int,
    rightLabel: String,
    rightValue: Int,
    metrics: FullCardMetrics,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(metrics.attrRowHeight),
        horizontalArrangement = Arrangement.spacedBy(metrics.attrHorizontalGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AttributeCell(label = leftLabel, value = leftValue, metrics = metrics, modifier = Modifier.weight(1f))
        AttributeCell(label = rightLabel, value = rightValue, metrics = metrics, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun AttributeCell(
    label: String,
    value: Int,
    metrics: FullCardMetrics,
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
                fontSize = metrics.attrLabelFontSize,
                lineHeight = metrics.attrLabelFontSize,
                letterSpacing = 0.4.sp,
                color = TextMuted,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
        Text(
            text = value.toString(),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = metrics.attrValueFontSize,
                lineHeight = metrics.attrValueFontSize,
                color = TextPrimary,
                fontFeatureSettings = PlayerCardDefaults.ATTRIBUTE_NUMBER_FEATURES,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun CompactCardBody(
    card: CardResponseDto,
    abbreviateName: Boolean,
    visuals: CardTierVisuals,
    metrics: CompactCardMetrics,
    contentPadding: Dp,
) {
    val displayName = remember(card.name, abbreviateName) {
        if (abbreviateName) {
            PlayerCardDefaults.formatAbbreviatedName(card.name)
        } else {
            card.name.trim().uppercase()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = card.overall.toString(),
            style = TextStyle(
                brush = visuals.ratingBrush,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = metrics.overallFontSize,
                lineHeight = metrics.overallLineHeight,
                letterSpacing = 0.4.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            PlayerPortrait(
                pictureUrl = card.pictureUrl,
                visuals = visuals,
                containerSize = metrics.portraitContainerSize,
                silhouetteWidth = metrics.silhouetteWidth,
                silhouetteHeight = metrics.silhouetteHeight,
                photoCornerRadius = metrics.photoCornerRadius,
                photoOffsetY = metrics.photoOffsetY,
            )
        }

        Text(
            text = displayName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = metrics.nameFontSize,
                lineHeight = metrics.nameLineHeight,
                letterSpacing = 0.25.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun MiniSlotCardBody(
    card: CardResponseDto,
    visuals: CardTierVisuals,
    contentPadding: Dp,
) {
    val initials = remember(card.name) { computeNameInitials(card.name) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
    ) {
        PlayerPortrait(
            pictureUrl = card.pictureUrl,
            visuals = visuals,
            containerSize = 14.dp,
            silhouetteWidth = 11.dp,
            silhouetteHeight = 14.dp,
            photoCornerRadius = 4.dp,
        )
        Text(
            text = initials,
            maxLines = 1,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 11.sp,
                letterSpacing = 0.4.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
        Text(
            text = card.overall.toString(),
            maxLines = 1,
            style = TextStyle(
                brush = visuals.ratingBrush,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                lineHeight = 13.sp,
                letterSpacing = 0.4.sp,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun PlayerPortrait(
    pictureUrl: String?,
    visuals: CardTierVisuals,
    containerSize: Dp,
    silhouetteWidth: Dp,
    silhouetteHeight: Dp,
    photoCornerRadius: Dp,
    photoOffsetY: Dp = 0.dp,
) {
    val trimmedUrl = pictureUrl?.trim()?.takeIf { it.isNotEmpty() }
    if (trimmedUrl != null) {
        SubcomposeAsyncImage(
            model = trimmedUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(containerSize),
            loading = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CardSilhouette(
                        visuals = visuals,
                        width = silhouetteWidth,
                        height = silhouetteHeight,
                    )
                }
            },
            error = {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CardSilhouette(
                        visuals = visuals,
                        width = silhouetteWidth,
                        height = silhouetteHeight,
                    )
                }
            },
            success = {
                SubcomposeAsyncImageContent(
                    modifier = Modifier
                        .offset(y = photoOffsetY)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(photoCornerRadius)),
                )
            },
        )
    } else {
        CardSilhouette(
            visuals = visuals,
            width = silhouetteWidth,
            height = silhouetteHeight,
        )
    }
}

@Composable
private fun CardSilhouette(
    visuals: CardTierVisuals,
    width: Dp,
    height: Dp,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(width = width, height = height),
    ) {
        Image(
            painter = painterResource(visuals.silhouetteResId),
            contentDescription = null,
            colorFilter = visuals.silhouetteTint?.let { ColorFilter.tint(it) },
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun YouBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                color = PrimaryGreen,
                shape = RoundedCornerShape(PlayerCardDefaults.BADGE_CORNER_PERCENT),
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = stringResource(R.string.card_you_badge),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                color = OnPrimaryDark,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

private object PlayerCardPreviewData {
    val bronze = CardResponseDto(
        userId = "u-bronze",
        name = "Henrique Alves",
        overall = 51,
        pace = 54,
        shooting = 48,
        passing = 52,
        dribbling = 50,
        defending = 49,
        physicality = 53,
    )
    val silver = CardResponseDto(
        userId = "u-silver",
        name = "Eduardo Lima",
        overall = 75,
        pace = 78,
        shooting = 74,
        passing = 76,
        dribbling = 75,
        defending = 70,
        physicality = 77,
    )
    val gold = CardResponseDto(
        userId = "u-gold",
        name = "Bruno Costa",
        overall = 82,
        pace = 86,
        shooting = 80,
        passing = 79,
        dribbling = 84,
        defending = 68,
        physicality = 83,
    )
    val legendary = CardResponseDto(
        userId = "u-legendary",
        name = "Ana Paula Silva",
        overall = 91,
        pace = 94,
        shooting = 89,
        passing = 92,
        dribbling = 93,
        defending = 78,
        physicality = 88,
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun PlayerCardFullFourTiersPreview() {
    BabaLegendsTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PlayerCard(
                    card = PlayerCardPreviewData.bronze,
                    size = PlayerCardSize.OVERVIEW_FULL,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.silver,
                    size = PlayerCardSize.OVERVIEW_FULL,
                    isCurrentUser = true,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PlayerCard(
                    card = PlayerCardPreviewData.gold,
                    size = PlayerCardSize.OVERVIEW_FULL,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.legendary,
                    size = PlayerCardSize.OVERVIEW_FULL,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun PlayerCardRevealAndFinalPreview() {
    BabaLegendsTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PlayerCard(
                card = PlayerCardPreviewData.legendary,
                size = PlayerCardSize.REVEAL_LARGE,
            )
            PlayerCard(
                card = PlayerCardPreviewData.gold,
                size = PlayerCardSize.FINAL_MEDIUM,
                isCurrentUser = true,
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun PlayerCardCompactFourTiersPreview() {
    BabaLegendsTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlayerCard(
                    card = PlayerCardPreviewData.bronze,
                    size = PlayerCardSize.COMPACT_MEDIUM,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.silver,
                    size = PlayerCardSize.COMPACT_MEDIUM,
                    isCurrentUser = true,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.gold,
                    size = PlayerCardSize.COMPACT_MEDIUM,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlayerCard(
                    card = PlayerCardPreviewData.bronze,
                    size = PlayerCardSize.COMPACT_SMALL,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.silver,
                    size = PlayerCardSize.COMPACT_SMALL,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.gold,
                    size = PlayerCardSize.COMPACT_SMALL,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.legendary,
                    size = PlayerCardSize.COMPACT_SMALL,
                    isCurrentUser = true,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlayerCard(
                    card = PlayerCardPreviewData.bronze,
                    size = PlayerCardSize.MINI_SLOT,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.silver,
                    size = PlayerCardSize.MINI_SLOT,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.gold,
                    size = PlayerCardSize.MINI_SLOT,
                )
                PlayerCard(
                    card = PlayerCardPreviewData.legendary,
                    size = PlayerCardSize.MINI_SLOT,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun PlayerCardBackPreview() {
    BabaLegendsTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PlayerCardBack(
                tier = CardTier.GOLD,
                size = PlayerCardSize.REVEAL_LARGE,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PlayerCardBack(
                    tier = CardTier.BRONZE,
                    size = PlayerCardSize.OVERVIEW_FULL,
                )
                PlayerCardBack(
                    tier = CardTier.LEGENDARY,
                    size = PlayerCardSize.OVERVIEW_FULL,
                )
            }
        }
    }
}
