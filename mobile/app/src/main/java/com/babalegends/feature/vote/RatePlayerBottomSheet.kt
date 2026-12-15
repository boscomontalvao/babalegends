package com.babalegends.feature.vote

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.UserAvatar
import com.babalegends.data.dto.VoteCategory
import kotlin.math.roundToInt

private data class VoteAttributeItem(
    val category: VoteCategory,
    @param:StringRes val labelResId: Int,
)

private val orderedVoteAttributes = listOf(
    VoteAttributeItem(category = VoteCategory.PACE, labelResId = R.string.card_attr_pace_label),
    VoteAttributeItem(category = VoteCategory.SHOOTING, labelResId = R.string.card_attr_shooting_label),
    VoteAttributeItem(category = VoteCategory.PASSING, labelResId = R.string.card_attr_passing_label),
    VoteAttributeItem(category = VoteCategory.DRIBBLING, labelResId = R.string.card_attr_dribbling_label),
    VoteAttributeItem(category = VoteCategory.DEFENDING, labelResId = R.string.card_attr_defending_label),
    VoteAttributeItem(category = VoteCategory.PHYSICALITY, labelResId = R.string.card_attr_physicality_label),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RatePlayerBottomSheet(
    sheetState: RatingSheetState,
    onSelectTab: (VoteRatingTab) -> Unit,
    onOverallScoreChange: (Int) -> Unit,
    onAttributeScoreChange: (VoteCategory, Int) -> Unit,
    onClearAttributeScore: (VoteCategory) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalSheetState,
        containerColor = SurfaceHigh,
        scrimColor = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 17.dp, bottom = 16.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderSubtle),
            )
        },
    ) {
        RatePlayerSheetBody(
            sheetState = sheetState,
            onSelectTab = onSelectTab,
            onOverallScoreChange = onOverallScoreChange,
            onAttributeScoreChange = onAttributeScoreChange,
            onClearAttributeScore = onClearAttributeScore,
            onSave = onSave,
            onRemove = onRemove,
        )
    }
}

@Composable
private fun RatePlayerSheetBody(
    sheetState: RatingSheetState,
    onSelectTab: (VoteRatingTab) -> Unit,
    onOverallScoreChange: (Int) -> Unit,
    onAttributeScoreChange: (VoteCategory, Int) -> Unit,
    onClearAttributeScore: (VoteCategory) -> Unit,
    onSave: () -> Unit,
    onRemove: () -> Unit,
) {
    val contentGap = if (sheetState.selectedTab == VoteRatingTab.ATTRIBUTES) 16.dp else 20.dp
    val titleText = if (sheetState.isEditing) {
        stringResource(R.string.vote_sheet_title_edit)
    } else {
        stringResource(R.string.vote_sheet_title_new, sheetState.playerName)
    }
    val subtitleText = if (sheetState.isEditing) {
        sheetState.playerName
    } else {
        stringResource(R.string.vote_sheet_subtitle_new)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(contentGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UserAvatar(
                name = sheetState.playerName,
                pictureUrl = sheetState.playerPictureUrl,
                size = 44.dp,
                backgroundColor = SurfaceDark,
                borderWidth = 1.dp,
                borderColor = BorderSubtle,
                textSize = 14.sp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitleText,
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

        VoteSegmentedControl(
            selectedTab = sheetState.selectedTab,
            onSelectTab = onSelectTab,
        )

        when (sheetState.selectedTab) {
            VoteRatingTab.OVERALL -> {
                OverallRatingSection(
                    score = sheetState.overallScore,
                    onScoreChange = onOverallScoreChange,
                )
            }
            VoteRatingTab.ATTRIBUTES -> {
                AttributesRatingSection(
                    attributeScores = sheetState.attributeScores,
                    onAttributeScoreChange = onAttributeScoreChange,
                    onClearAttributeScore = onClearAttributeScore,
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(
                    if (sheetState.selectedTab == VoteRatingTab.OVERALL) {
                        R.string.vote_sheet_helper_overall
                    } else {
                        R.string.vote_sheet_helper_attributes
                    },
                ),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSubtle,
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = onSave,
                enabled = sheetState.canSave,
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
                    text = stringResource(R.string.vote_sheet_action_save),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                    ),
                )
            }

            if (sheetState.isEditing) {
                TextButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                ) {
                    Text(
                        text = stringResource(R.string.vote_sheet_action_remove),
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = DangerRed,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun VoteSegmentedControl(
    selectedTab: VoteRatingTab,
    onSelectTab: (VoteRatingTab) -> Unit,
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
        VoteSegmentTab(
            label = stringResource(R.string.vote_sheet_tab_overall),
            isSelected = selectedTab == VoteRatingTab.OVERALL,
            shape = tabShape,
            onClick = { onSelectTab(VoteRatingTab.OVERALL) },
            modifier = Modifier.weight(1f),
        )
        VoteSegmentTab(
            label = stringResource(R.string.vote_sheet_tab_attributes),
            isSelected = selectedTab == VoteRatingTab.ATTRIBUTES,
            shape = tabShape,
            onClick = { onSelectTab(VoteRatingTab.ATTRIBUTES) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun VoteSegmentTab(
    label: String,
    isSelected: Boolean,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .background(if (isSelected) PrimaryGreen else Color.Transparent)
            .semantics { selected = isSelected }
            .clickable(role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = if (isSelected) OnPrimaryDark else TextSubtle,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun OverallRatingSection(
    score: Int?,
    onScoreChange: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = score?.toString() ?: stringResource(R.string.vote_sheet_unset_value),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 72.sp,
                    lineHeight = 72.sp,
                    color = if (score != null) PrimaryGreen else TextSubtle,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.vote_sheet_overall_label),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                ),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DiscreteRatingSlider(
                value = score,
                onValueChange = onScoreChange,
                trackHeight = 6.dp,
                tickDiameter = 4.dp,
                thumbDiameter = 24.dp,
                touchHeight = 32.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.vote_sheet_min_label),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextSubtle,
                    ),
                )
                Text(
                    text = stringResource(R.string.vote_sheet_max_label),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextSubtle,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AttributesRatingSection(
    attributeScores: Map<VoteCategory, Int>,
    onAttributeScoreChange: (VoteCategory, Int) -> Unit,
    onClearAttributeScore: (VoteCategory) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        orderedVoteAttributes.forEach { item ->
            val label = stringResource(item.labelResId)
            val score = attributeScores[item.category]
            AttributeRatingRow(
                label = label,
                score = score,
                onScoreChange = { newScore -> onAttributeScoreChange(item.category, newScore) },
                onClearScore = { onClearAttributeScore(item.category) },
            )
        }
    }
}

@Composable
private fun AttributeRatingRow(
    label: String,
    score: Int?,
    onScoreChange: (Int) -> Unit,
    onClearScore: () -> Unit,
) {
    val clearLabel = stringResource(R.string.vote_sheet_clear_attribute_cd, label)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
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

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = score?.toString() ?: stringResource(R.string.vote_sheet_unset_value),
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 22.sp,
                        color = if (score != null) PrimaryGreen else TextSubtle,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )

                // Keep the clear button slot reserved on unset rows so dashes align with numbers.
                if (score != null) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .semantics { contentDescription = clearLabel }
                            .clickable(
                                role = Role.Button,
                                onClickLabel = clearLabel,
                                onClick = onClearScore,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = null,
                            tint = TextSubtle,
                            modifier = Modifier.size(10.dp),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(22.dp))
                }
            }
        }

        DiscreteRatingSlider(
            value = score,
            onValueChange = onScoreChange,
            trackHeight = 4.dp,
            tickDiameter = 2.dp,
            thumbDiameter = 20.dp,
            touchHeight = 28.dp,
        )
    }
}

@Composable
private fun DiscreteRatingSlider(
    value: Int?,
    onValueChange: (Int) -> Unit,
    trackHeight: Dp,
    tickDiameter: Dp,
    thumbDiameter: Dp,
    touchHeight: Dp,
    modifier: Modifier = Modifier,
) {
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(touchHeight)
            .pointerInput(thumbDiameter) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val thumbDiameterPx = thumbDiameter.toPx()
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
        val trackHeightPx = trackHeight.toPx()
        val tickRadiusPx = tickDiameter.toPx() / 2f
        val thumbDiameterPx = thumbDiameter.toPx()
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

        if (value != null) {
            val activeFraction = value.coerceIn(0, MAX_SLIDER_SCORE) / MAX_SLIDER_SCORE.toFloat()
            val thumbCenterX = startX + (activeFraction * usableWidth)
            drawRoundRect(
                color = PrimaryGreen,
                topLeft = Offset(0f, trackTop),
                size = Size(thumbCenterX.coerceAtLeast(trackHeightPx), trackHeightPx),
                cornerRadius = trackCorner,
            )
        }

        for (step in 0..MAX_SLIDER_SCORE) {
            val dotX = startX + ((step / MAX_SLIDER_SCORE.toFloat()) * usableWidth)
            val dotColor = if (value != null && step <= value) {
                OnPrimaryDark.copy(alpha = 0.4f)
            } else {
                TextSubtle
            }
            drawCircle(
                color = dotColor,
                radius = tickRadiusPx,
                center = Offset(dotX, centerY),
            )
        }

        if (value != null) {
            val activeFraction = value.coerceIn(0, MAX_SLIDER_SCORE) / MAX_SLIDER_SCORE.toFloat()
            val thumbCenterX = startX + (activeFraction * usableWidth)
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
}

private fun xToScore(
    x: Float,
    widthPx: Float,
    thumbDiameterPx: Float,
): Int {
    val thumbRadius = thumbDiameterPx / 2f
    val usable = (widthPx - thumbDiameterPx).coerceAtLeast(1f)
    val fraction = ((x - thumbRadius) / usable).coerceIn(0f, 1f)
    return (fraction * MAX_SLIDER_SCORE).roundToInt().coerceIn(0, MAX_SLIDER_SCORE)
}

private const val MAX_SLIDER_SCORE = 10

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun RatePlayerOverallEmptyPreview() {
    BabaLegendsTheme {
        RatePlayerSheetBody(
            sheetState = RatingSheetState(
                playerId = "u1",
                playerName = "Bruno Lima",
                playerPictureUrl = null,
                isEditing = false,
                selectedTab = VoteRatingTab.OVERALL,
                overallScore = null,
            ),
            onSelectTab = {},
            onOverallScoreChange = {},
            onAttributeScoreChange = { _, _ -> },
            onClearAttributeScore = {},
            onSave = {},
            onRemove = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun RatePlayerOverallFilledPreview() {
    BabaLegendsTheme {
        RatePlayerSheetBody(
            sheetState = RatingSheetState(
                playerId = "u1",
                playerName = "Bruno Lima",
                playerPictureUrl = null,
                isEditing = false,
                selectedTab = VoteRatingTab.OVERALL,
                overallScore = 8,
            ),
            onSelectTab = {},
            onOverallScoreChange = {},
            onAttributeScoreChange = { _, _ -> },
            onClearAttributeScore = {},
            onSave = {},
            onRemove = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun RatePlayerAttributesPreview() {
    BabaLegendsTheme {
        RatePlayerSheetBody(
            sheetState = RatingSheetState(
                playerId = "u1",
                playerName = "Bruno Lima",
                playerPictureUrl = null,
                isEditing = false,
                selectedTab = VoteRatingTab.ATTRIBUTES,
                attributeScores = mapOf(
                    VoteCategory.PACE to 7,
                    VoteCategory.PASSING to 9,
                    VoteCategory.DEFENDING to 6,
                ),
            ),
            onSelectTab = {},
            onOverallScoreChange = {},
            onAttributeScoreChange = { _, _ -> },
            onClearAttributeScore = {},
            onSave = {},
            onRemove = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF1A2D24)
@Composable
private fun RatePlayerEditOverallPreview() {
    BabaLegendsTheme {
        RatePlayerSheetBody(
            sheetState = RatingSheetState(
                playerId = "u1",
                playerName = "Bruno Lima",
                playerPictureUrl = null,
                isEditing = true,
                selectedTab = VoteRatingTab.OVERALL,
                overallScore = 8,
            ),
            onSelectTab = {},
            onOverallScoreChange = {},
            onAttributeScoreChange = { _, _ -> },
            onClearAttributeScore = {},
            onSave = {},
            onRemove = {},
        )
    }
}
