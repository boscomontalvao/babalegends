package com.babalegends.feature.group

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.BronzeCardBorder
import com.babalegends.core.theme.BronzeCardRating
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.GoldCardLight
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.LegendaryCyan
import com.babalegends.core.theme.LegendaryPurple
import com.babalegends.core.theme.LegendaryPurpleLight
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SilverCardBorder
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.CardTier
import com.babalegends.core.ui.PlayerCard
import com.babalegends.core.ui.PlayerCardSize
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.VoteCategory
import kotlin.math.roundToInt

private object EditMemberCardDefaults {
    const val OVERALL_NUMBER_FEATURES = "tnum"

    val orderedAttributes = listOf(
        EditAttributeMeta(category = VoteCategory.PACE, labelResId = R.string.card_attr_pace_label),
        EditAttributeMeta(category = VoteCategory.SHOOTING, labelResId = R.string.card_attr_shooting_label),
        EditAttributeMeta(category = VoteCategory.PASSING, labelResId = R.string.card_attr_passing_label),
        EditAttributeMeta(category = VoteCategory.DRIBBLING, labelResId = R.string.card_attr_dribbling_label),
        EditAttributeMeta(category = VoteCategory.DEFENDING, labelResId = R.string.card_attr_defending_label),
        EditAttributeMeta(category = VoteCategory.PHYSICALITY, labelResId = R.string.card_attr_physicality_label),
    )
}

private data class EditAttributeMeta(
    val category: VoteCategory,
    @param:StringRes val labelResId: Int,
)

/**
 * In-sheet editor allowing group admins to adjust either individual attributes
 * or the overall rating of a member's card with live preview.
 */
@Composable
internal fun EditMemberCardSection(
    memberName: String,
    editState: EditMemberCardUiState,
    onSelectTab: (CardEditTab) -> Unit,
    onAttributeSliderChange: (VoteCategory, Int) -> Unit,
    onAttributeTextChange: (VoteCategory, String) -> Unit,
    onOverallSliderChange: (Int) -> Unit,
    onOverallTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(R.string.members_edit_card_title),
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
                Text(
                    text = memberName,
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

            if (editState.saveErrorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                EditCardErrorBanner(message = editState.saveErrorMessage.asString())
            }

            Spacer(modifier = Modifier.height(10.dp))

            EditCardSegmentedControl(
                selectedTab = editState.selectedTab,
                enabled = !editState.isSaving,
                onSelectTab = onSelectTab,
            )

            Spacer(modifier = Modifier.height(10.dp))

            EditCardLivePreviewRow(editState = editState)

            Spacer(modifier = Modifier.height(16.dp))

            when (editState.selectedTab) {
                CardEditTab.ATTRIBUTES -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        EditMemberCardDefaults.orderedAttributes.forEach { item ->
                            val rawText = editState.attributeTextValue(item.category)
                            val parsedValue = editState.parsedAttributeValue(item.category)
                            val originalValue = editState.originalAttributeValue(item.category)
                            val sliderValue = editState.effectiveAttributeValue(item.category)
                            val isChanged = editState.isAttributeChanged(item.category)

                            EditAttributeRow(
                                label = stringResource(item.labelResId),
                                rawText = rawText,
                                isInvalid = parsedValue == null,
                                isChanged = isChanged,
                                originalValue = originalValue,
                                sliderValue = sliderValue,
                                enabled = !editState.isSaving,
                                onSliderChange = { onAttributeSliderChange(item.category, it) },
                                onTextChange = { onAttributeTextChange(item.category, it) },
                            )
                        }
                    }
                }

                CardEditTab.OVERALL -> {
                    EditOverallControlSection(
                        rawText = editState.overallTextInput,
                        isInvalid = editState.parsedOverallValue == null,
                        isChanged = editState.isOverallChanged,
                        sliderValue = editState.effectiveOverallValue,
                        enabled = !editState.isSaving,
                        onSliderChange = onOverallSliderChange,
                        onTextChange = onOverallTextChange,
                    )
                }
            }
        }

        EditCardStickyFooter(
            canSave = editState.canSave,
            isSaving = editState.isSaving,
            onSave = onSave,
            onCancel = onCancel,
        )
    }
}

@Composable
private fun EditCardErrorBanner(message: String) {
    val bannerShape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bannerShape)
            .background(DangerRed.copy(alpha = 0.12f))
            .border(width = 1.dp, color = DangerRed.copy(alpha = 0.35f), shape = bannerShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert_circle),
            contentDescription = null,
            tint = DangerRed,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp),
        )
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = DangerRed,
            ),
        )
    }
}

@Composable
private fun EditCardSegmentedControl(
    selectedTab: CardEditTab,
    enabled: Boolean,
    onSelectTab: (CardEditTab) -> Unit,
) {
    val containerShape = RoundedCornerShape(12.dp)
    val tabShape = RoundedCornerShape(9.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(containerShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = containerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        EditCardSegmentTab(
            label = stringResource(R.string.members_edit_card_tab_attributes),
            isSelected = selectedTab == CardEditTab.ATTRIBUTES,
            enabled = enabled,
            shape = tabShape,
            onClick = { onSelectTab(CardEditTab.ATTRIBUTES) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        EditCardSegmentTab(
            label = stringResource(R.string.members_edit_card_tab_overall),
            isSelected = selectedTab == CardEditTab.OVERALL,
            enabled = enabled,
            shape = tabShape,
            onClick = { onSelectTab(CardEditTab.OVERALL) },
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

@Composable
private fun EditCardSegmentTab(
    label: String,
    isSelected: Boolean,
    enabled: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(if (isSelected) PrimaryGreen else Color.Transparent)
            .semantics { selected = isSelected }
            .clickable(enabled = enabled, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = if (isSelected) OnPrimaryDark else TextMuted,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun EditCardLivePreviewRow(editState: EditMemberCardUiState) {
    val liveOverall = editState.liveOverall
    val liveTier = CardTier.fromOverall(liveOverall)
    val (overallBrush, pillBackground, pillBorder, pillTextColor) = when (liveTier) {
        CardTier.BRONZE -> TierSummaryStyle(
            overallBrush = SolidColor(BronzeCardRating),
            pillBackground = BronzeCardBorder.copy(alpha = 0.15f),
            pillBorder = BronzeCardBorder.copy(alpha = 0.50f),
            pillTextColor = BronzeCardRating,
        )
        CardTier.SILVER -> TierSummaryStyle(
            overallBrush = SolidColor(SilverCardBorder),
            pillBackground = SilverCardBorder.copy(alpha = 0.15f),
            pillBorder = SilverCardBorder.copy(alpha = 0.50f),
            pillTextColor = SilverCardBorder,
        )
        CardTier.GOLD -> TierSummaryStyle(
            overallBrush = SolidColor(GoldCardLight),
            pillBackground = GoldCardLight.copy(alpha = 0.15f),
            pillBorder = GoldCardLight.copy(alpha = 0.50f),
            pillTextColor = GoldCardLight,
        )
        CardTier.LEGENDARY -> TierSummaryStyle(
            overallBrush = Brush.linearGradient(
                listOf(LegendaryCyan, LegendaryPurpleLight, GoldCardLight),
            ),
            pillBackground = LegendaryPurple.copy(alpha = 0.20f),
            pillBorder = LegendaryCyan.copy(alpha = 0.45f),
            pillTextColor = LegendaryCyan,
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PlayerCard(
            card = editState.previewCard,
            size = PlayerCardSize.COMPACT_MEDIUM,
            abbreviateNameOverride = true,
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.members_edit_card_overall_label),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                ),
            )

            Text(
                text = liveOverall.toString(),
                style = TextStyle(
                    brush = overallBrush,
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 56.sp,
                    lineHeight = 52.sp,
                    fontFeatureSettings = EditMemberCardDefaults.OVERALL_NUMBER_FEATURES,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )

            Row(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(pillBackground)
                        .border(width = 1.dp, color = pillBorder, shape = CircleShape)
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = stringResource(liveTier.labelResId),
                        style = TextStyle(
                            fontFamily = BarlowCondensedFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            letterSpacing = 0.5.sp,
                            color = pillTextColor,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                    )
                }

                if (liveOverall != editState.originalCard.overall) {
                    Text(
                        text = stringResource(
                            R.string.members_edit_card_was_value,
                            editState.originalCard.overall,
                        ),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TextMuted,
                        ),
                    )
                }
            }

            if (editState.selectedTab == CardEditTab.ATTRIBUTES) {
                Text(
                    text = stringResource(R.string.members_edit_card_attributes_caption),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextMuted,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                )
            }
        }
    }
}

private data class TierSummaryStyle(
    val overallBrush: Brush,
    val pillBackground: Color,
    val pillBorder: Color,
    val pillTextColor: Color,
)

@Composable
private fun EditAttributeRow(
    label: String,
    rawText: String,
    isInvalid: Boolean,
    isChanged: Boolean,
    originalValue: Int,
    sliderValue: Int,
    enabled: Boolean,
    onSliderChange: (Int) -> Unit,
    onTextChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        color = TextPrimary,
                    ),
                )

                if (isChanged) {
                    Text(
                        text = stringResource(R.string.members_edit_card_was_value, originalValue),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = TextMuted,
                        ),
                    )
                }
            }

            ScoreNumericInputBox(
                value = rawText,
                isInvalid = isInvalid,
                isChanged = isChanged,
                enabled = enabled,
                onValueChange = onTextChange,
            )
        }

        CardScoreSlider(
            value = sliderValue,
            enabled = enabled,
            onValueChange = onSliderChange,
        )
    }
}

@Composable
private fun EditOverallControlSection(
    rawText: String,
    isInvalid: Boolean,
    isChanged: Boolean,
    sliderValue: Int,
    enabled: Boolean,
    onSliderChange: (Int) -> Unit,
    onTextChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                ScoreNumericInputBox(
                    value = rawText,
                    isInvalid = isInvalid,
                    isChanged = isChanged,
                    enabled = enabled,
                    onValueChange = onTextChange,
                )
            }

            CardScoreSlider(
                value = sliderValue,
                enabled = enabled,
                onValueChange = onSliderChange,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.members_edit_card_min_label),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextMuted,
                    ),
                )
                Text(
                    text = stringResource(R.string.members_edit_card_max_label),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextMuted,
                    ),
                )
            }
        }

        Text(
            text = stringResource(R.string.members_edit_card_overall_helper),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ScoreNumericInputBox(
    value: String,
    isInvalid: Boolean,
    isChanged: Boolean,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val boxShape = RoundedCornerShape(10.dp)
    val borderColor = when {
        isInvalid -> DangerRed
        isChanged || isFocused -> PrimaryGreen
        else -> BorderSubtle
    }
    val textColor = when {
        isInvalid -> DangerRed
        isChanged -> PrimaryGreen
        else -> TextPrimary
    }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = TextStyle(
            fontFamily = BarlowCondensedFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 20.sp,
            color = textColor,
            textAlign = TextAlign.Center,
            fontFeatureSettings = EditMemberCardDefaults.OVERALL_NUMBER_FEATURES,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
        cursorBrush = SolidColor(PrimaryGreen),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
        ),
        modifier = Modifier
            .width(56.dp)
            .height(36.dp)
            .onFocusChanged { focusState -> isFocused = focusState.isFocused },
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(boxShape)
                    .background(SurfaceDark)
                    .border(width = 1.dp, color = borderColor, shape = boxShape),
                contentAlignment = Alignment.Center,
            ) {
                innerTextField()
            }
        },
    )
}

@Composable
private fun CardScoreSlider(
    value: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    val latestEnabled by rememberUpdatedState(enabled)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!latestEnabled) return@awaitEachGesture
                    val thumbDiameterPx = 20.dp.toPx()
                    var lastEmitted = xToScore(
                        x = down.position.x,
                        widthPx = size.width.toFloat(),
                        thumbDiameterPx = thumbDiameterPx,
                    )
                    latestOnValueChange(lastEmitted)

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        if (change.positionChange() != Offset.Zero) {
                            change.consume()
                        }
                        val nextScore = xToScore(
                            x = change.position.x,
                            widthPx = size.width.toFloat(),
                            thumbDiameterPx = thumbDiameterPx,
                        )
                        if (nextScore != lastEmitted) {
                            lastEmitted = nextScore
                            latestOnValueChange(nextScore)
                        }
                    }
                }
            },
    ) {
        val trackHeightPx = 4.dp.toPx()
        val thumbDiameterPx = 20.dp.toPx()
        val thumbRadiusPx = thumbDiameterPx / 2f
        val centerY = size.height / 2f
        val trackTop = centerY - (trackHeightPx / 2f)
        val trackCorner = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)

        drawRoundRect(
            color = BorderSubtle,
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackHeightPx),
            cornerRadius = trackCorner,
        )

        val startX = thumbRadiusPx
        val usableWidth = (size.width - thumbDiameterPx).coerceAtLeast(1f)
        val fraction = value.coerceIn(
            EditMemberCardUiState.MIN_SCORE,
            EditMemberCardUiState.MAX_SCORE,
        ) / EditMemberCardUiState.MAX_SCORE.toFloat()
        val thumbCenterX = startX + (fraction * usableWidth)

        drawRoundRect(
            color = PrimaryGreen,
            topLeft = Offset(0f, trackTop),
            size = Size(thumbCenterX.coerceAtLeast(trackHeightPx), trackHeightPx),
            cornerRadius = trackCorner,
        )

        val borderWidthPx = 2.dp.toPx()
        drawCircle(
            color = SurfaceHigh,
            radius = thumbRadiusPx,
            center = Offset(thumbCenterX, centerY),
        )
        drawCircle(
            color = PrimaryGreen,
            radius = (thumbRadiusPx - borderWidthPx).coerceAtLeast(1f),
            center = Offset(thumbCenterX, centerY),
        )
    }
}

private fun xToScore(
    x: Float,
    widthPx: Float,
    thumbDiameterPx: Float,
): Int {
    val thumbRadiusPx = thumbDiameterPx / 2f
    val usableWidth = (widthPx - thumbDiameterPx).coerceAtLeast(1f)
    val clamped = (x - thumbRadiusPx).coerceIn(0f, usableWidth)
    return ((clamped / usableWidth) * EditMemberCardUiState.MAX_SCORE)
        .roundToInt()
        .coerceIn(EditMemberCardUiState.MIN_SCORE, EditMemberCardUiState.MAX_SCORE)
}

@Composable
private fun EditCardStickyFooter(
    canSave: Boolean,
    isSaving: Boolean,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceHigh),
    ) {
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Button(
                onClick = onSave,
                enabled = canSave,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = OnPrimaryDark,
                    disabledContainerColor = SurfaceDark,
                    disabledContentColor = TextSubtle,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(
                    text = stringResource(
                        if (isSaving) {
                            R.string.members_edit_card_action_saving
                        } else {
                            R.string.members_edit_card_action_save
                        },
                    ),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }

            TextButton(
                onClick = onCancel,
                enabled = !isSaving,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.members_edit_card_action_cancel),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextMuted,
                    ),
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun EditMemberCardAttributesPreview() {
    BabaLegendsTheme {
        val originalCard = CardResponseDto(
            userId = "u-bruno",
            name = "Bruno Costa",
            pictureUrl = null,
            overall = 66,
            pace = 60,
            shooting = 68,
            passing = 65,
            dribbling = 62,
            defending = 70,
            physicality = 68,
            calibrated = true,
        )
        EditMemberCardSection(
            memberName = "Bruno Costa",
            editState = EditMemberCardUiState.fromCard(originalCard).copy(
                attributeTextInputs = mapOf(
                    VoteCategory.PACE to "60",
                    VoteCategory.SHOOTING to "72",
                    VoteCategory.PASSING to "70",
                    VoteCategory.DRIBBLING to "62",
                    VoteCategory.DEFENDING to "70",
                    VoteCategory.PHYSICALITY to "68",
                ),
            ),
            onSelectTab = {},
            onAttributeSliderChange = { _, _ -> },
            onAttributeTextChange = { _, _ -> },
            onOverallSliderChange = {},
            onOverallTextChange = {},
            onSave = {},
            onCancel = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun EditMemberCardOverallPreview() {
    BabaLegendsTheme {
        val originalCard = CardResponseDto(
            userId = "u-bruno",
            name = "Bruno Costa",
            pictureUrl = null,
            overall = 66,
            pace = 60,
            shooting = 68,
            passing = 65,
            dribbling = 62,
            defending = 70,
            physicality = 68,
            calibrated = true,
        )
        EditMemberCardSection(
            memberName = "Bruno Costa",
            editState = EditMemberCardUiState.fromCard(originalCard).copy(
                selectedTab = CardEditTab.OVERALL,
                overallTextInput = "78",
            ),
            onSelectTab = {},
            onAttributeSliderChange = { _, _ -> },
            onAttributeTextChange = { _, _ -> },
            onOverallSliderChange = {},
            onOverallTextChange = {},
            onSave = {},
            onCancel = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun EditMemberCardConflictErrorPreview() {
    BabaLegendsTheme {
        val originalCard = CardResponseDto(
            userId = "u-bruno",
            name = "Bruno Costa",
            pictureUrl = null,
            overall = 66,
            pace = 60,
            shooting = 68,
            passing = 65,
            dribbling = 62,
            defending = 70,
            physicality = 68,
            calibrated = true,
        )
        EditMemberCardSection(
            memberName = "Bruno Costa",
            editState = EditMemberCardUiState.fromCard(originalCard).copy(
                selectedTab = CardEditTab.OVERALL,
                overallTextInput = "78",
                saveErrorMessage = UiText.StringResource(R.string.error_conflict_card_in_scheduled_teams),
            ),
            onSelectTab = {},
            onAttributeSliderChange = { _, _ -> },
            onAttributeTextChange = { _, _ -> },
            onOverallSliderChange = {},
            onOverallTextChange = {},
            onSave = {},
            onCancel = {},
            modifier = Modifier.background(SurfaceHigh),
        )
    }
}
