package com.babalegends.feature.card

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.BronzeCardBorder
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.GoldCardLight
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.LegendaryCyan
import com.babalegends.core.theme.LegendaryPurple
import com.babalegends.core.theme.LegendaryPurpleLight
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SilverCardBorder
import com.babalegends.core.theme.SilverCardRating
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.theme.WarningAmber
import com.babalegends.core.theme.WarningSoft
import com.babalegends.core.ui.BabaLegendsBottomBar
import com.babalegends.core.ui.BabaLegendsTab
import com.babalegends.core.ui.CardTier
import com.babalegends.core.ui.CreateGroupBottomSheet
import com.babalegends.core.ui.GroupContextUiState
import com.babalegends.core.ui.GroupOptionUiModel
import com.babalegends.core.ui.GroupSelectorBottomSheet
import com.babalegends.core.ui.GroupTopBar
import com.babalegends.core.ui.PlayerCard
import com.babalegends.core.ui.PlayerCardSize
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.GroupRole

private const val MAX_ATTRIBUTE_VALUE = 99
private const val ATTRIBUTE_NUMBER_FEATURES = "tnum"

@Composable
fun MyCardScreen(
    onNavigateToGroupSettings: (String) -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateToMatches: () -> Unit = {},
    onNavigateToMembers: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    viewModel: MyCardViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MyCardContent(
        uiState = uiState,
        onRetry = viewModel::loadMyCardData,
        onOpenGroupSelector = viewModel::openGroupSelectorSheet,
        onDismissGroupSelector = viewModel::dismissGroupSelectorSheet,
        onSelectGroup = viewModel::selectActiveGroup,
        onOpenGroupSettings = {
            viewModel.dismissGroupSelectorSheet()
            uiState.groupContext.activeGroupId?.let(onNavigateToGroupSettings)
        },
        onOpenCreateGroup = viewModel::openCreateGroupSheet,
        onDismissCreateGroup = viewModel::dismissCreateGroupSheet,
        onCreateGroupNameChange = viewModel::updateCreateGroupName,
        onCreateGroupAllowSchedulingChange = viewModel::updateCreateGroupAllowMemberScheduling,
        onSubmitCreateGroup = viewModel::submitCreateGroup,
        onNavigateToProfile = onNavigateToProfile,
        onSelectTab = { tab ->
            when (tab) {
                BabaLegendsTab.HOME -> onNavigateHome()
                BabaLegendsTab.MATCHES -> onNavigateToMatches()
                BabaLegendsTab.MEMBERS -> onNavigateToMembers()
                BabaLegendsTab.CARD -> Unit
            }
        },
        onLogout = viewModel::logoutUser,
    )
}

@Composable
fun MyCardContent(
    uiState: MyCardUiState,
    onRetry: () -> Unit,
    onOpenGroupSelector: () -> Unit,
    onDismissGroupSelector: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onOpenGroupSettings: () -> Unit,
    onOpenCreateGroup: () -> Unit,
    onDismissCreateGroup: () -> Unit,
    onCreateGroupNameChange: (String) -> Unit,
    onCreateGroupAllowSchedulingChange: (Boolean) -> Unit,
    onSubmitCreateGroup: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onSelectTab: (BabaLegendsTab) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val groupContext = uiState.groupContext
    val showBottomBar = !uiState.isLoading && uiState.errorMessage == null && groupContext.activeGroupId != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = PrimaryGreen)
                }
            }

            uiState.errorMessage != null -> {
                MyCardErrorState(
                    message = uiState.errorMessage.asString(),
                    onRetry = onRetry,
                    onLogout = onLogout,
                    isLoggingOut = groupContext.isLoggingOut,
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 12.dp,
                            bottom = if (showBottomBar) 112.dp else 24.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        GroupTopBar(
                            groupName = groupContext.activeGroupName,
                            userFullName = groupContext.userFullName,
                            userPictureUrl = groupContext.userPictureUrl,
                            userRole = groupContext.activeGroupRole,
                            isLoggingOut = groupContext.isLoggingOut,
                            onGroupSelectorClick = onOpenGroupSelector,
                            onProfileClick = onNavigateToProfile,
                            onLogout = onLogout,
                        )

                        val activeGroupName = groupContext.activeGroupName
                        if (activeGroupName != null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.my_card_title),
                                    style = TextStyle(
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 30.sp,
                                        lineHeight = 34.sp,
                                        letterSpacing = (-0.75).sp,
                                        color = TextPrimary,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                                    ),
                                )
                                val subtitlePrefix = stringResource(R.string.my_card_subtitle_prefix)
                                val subtitleSuffix = stringResource(R.string.my_card_subtitle_suffix)
                                val subtitleText = buildAnnotatedString {
                                    append(subtitlePrefix)
                                    append(" ")
                                    withStyle(
                                        SpanStyle(
                                            fontWeight = FontWeight.Bold,
                                             color = TextPrimary,
                                        ),
                                    ) {
                                        append(activeGroupName)
                                    }
                                    append(subtitleSuffix)
                                }
                                Text(
                                    text = subtitleText,
                                    style = TextStyle(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = TextMuted,
                                    ),
                                )
                            }
                        } else {
                            NoGroupsCardPlaceholder(onCreateGroupClick = onOpenCreateGroup)
                        }
                    }

                    if (groupContext.activeGroupId != null) {
                        when {
                            groupContext.isSwitchingGroup -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 64.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = PrimaryGreen)
                                }
                            }

                            uiState.isNotFound -> {
                                CardNotFoundPlaceholder()
                            }

                            uiState.card != null -> {
                                val card = uiState.card
                                if (card.calibrated == false) {
                                    UncalibratedCardWarning()
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    PlayerCard(
                                        card = card,
                                        size = PlayerCardSize.REVEAL_LARGE,
                                    )
                                }

                                CardAttributesPanel(card = card)

                                CardPhotoFootnote(onNavigateToProfile = onNavigateToProfile)
                            }
                        }
                    }
                }
            }
        }

        if (showBottomBar) {
            BabaLegendsBottomBar(
                selectedTab = BabaLegendsTab.CARD,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }

    if (groupContext.isGroupSelectorSheetVisible && groupContext.groups.isNotEmpty()) {
        GroupSelectorBottomSheet(
            groups = groupContext.groups,
            activeGroupId = groupContext.activeGroupId,
            activeGroupRole = groupContext.activeGroupRole,
            onSelectGroup = onSelectGroup,
            onOpenGroupSettings = onOpenGroupSettings,
            onCreateGroup = onOpenCreateGroup,
            onDismiss = onDismissGroupSelector,
        )
    }

    if (groupContext.isCreateGroupSheetVisible) {
        CreateGroupBottomSheet(
            name = groupContext.createGroupName,
            allowMemberScheduling = groupContext.createGroupAllowMemberScheduling,
            nameError = groupContext.createGroupNameError,
            generalError = groupContext.createGroupGeneralError,
            isSubmitting = groupContext.isCreatingGroup,
            onNameChange = onCreateGroupNameChange,
            onAllowMemberSchedulingChange = onCreateGroupAllowSchedulingChange,
            onConfirm = onSubmitCreateGroup,
            onDismiss = onDismissCreateGroup,
        )
    }
}

@Composable
private fun UncalibratedCardWarning(
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WarningAmber.copy(alpha = 0.08f))
            .border(width = 1.dp, color = WarningAmber.copy(alpha = 0.50f), shape = shape)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_warning_triangle),
            contentDescription = null,
            tint = WarningAmber,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp),
        )
        Text(
            text = stringResource(R.string.my_card_uncalibrated_warning),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = WarningSoft,
            ),
        )
    }
}

@Composable
private fun CardAttributesPanel(
    card: CardResponseDto,
    modifier: Modifier = Modifier,
) {
    val panelShape = RoundedCornerShape(16.dp)
    val tier = CardTier.fromOverall(card.overall)
    val attributes = listOf(
        AttributeDisplayItem(R.string.card_attr_pace_label, card.pace),
        AttributeDisplayItem(R.string.card_attr_shooting_label, card.shooting),
        AttributeDisplayItem(R.string.card_attr_passing_label, card.passing),
        AttributeDisplayItem(R.string.card_attr_dribbling_label, card.dribbling),
        AttributeDisplayItem(R.string.card_attr_defending_label, card.defending),
        AttributeDisplayItem(R.string.card_attr_physicality_label, card.physicality),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(panelShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = panelShape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.my_card_attributes_title),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
            Text(
                text = stringResource(R.string.my_card_attributes_scale),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextSubtle,
                ),
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            attributes.forEach { item ->
                AttributeProgressRow(
                    label = stringResource(item.labelResId),
                    value = item.value,
                )
            }
        }

        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.my_card_overall_title),
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                )
                Text(
                    text = stringResource(R.string.my_card_overall_subtitle),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = TextMuted,
                    ),
                )
            }

            OverallTierBadge(
                overall = card.overall,
                tier = tier,
            )
        }
    }
}

@Composable
private fun AttributeProgressRow(
    label: String,
    value: Int,
) {
    val progress = (value / MAX_ATTRIBUTE_VALUE.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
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
            Text(
                text = value.toString(),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 18.sp,
                    color = TextPrimary,
                    fontFeatureSettings = ATTRIBUTE_NUMBER_FEATURES,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(SurfaceHigh),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = progress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(PrimaryGreen),
            )
        }
    }
}

@Composable
private fun OverallTierBadge(
    overall: Int,
    tier: CardTier,
    modifier: Modifier = Modifier,
) {
    val outerShape = RoundedCornerShape(12.dp)

    if (tier == CardTier.LEGENDARY) {
        val borderBrush = Brush.linearGradient(
            colors = listOf(LegendaryCyan, LegendaryPurple, GoldCardLight),
        )
        val textBrush = Brush.linearGradient(
            colors = listOf(LegendaryCyan, LegendaryPurpleLight, GoldCardLight),
        )
        Box(
            modifier = modifier
                .size(44.dp)
                .dropShadow(
                    shape = outerShape,
                    shadow = Shadow(
                        radius = 7.dp,
                        color = LegendaryPurple.copy(alpha = 0.25f),
                    ),
                )
                .background(brush = borderBrush, shape = outerShape)
                .padding(1.5.dp)
                .clip(RoundedCornerShape(10.5.dp))
                .background(SurfaceDark),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = overall.toString(),
                style = TextStyle(
                    brush = textBrush,
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 24.sp,
                    fontFeatureSettings = ATTRIBUTE_NUMBER_FEATURES,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }
    } else {
        val (backgroundColor, borderColor, textColor) = when (tier) {
            CardTier.BRONZE -> Triple(BronzeCardBorder.copy(alpha = 0.15f), BronzeCardBorder, BronzeCardBorder)
            CardTier.SILVER -> Triple(SilverCardBorder.copy(alpha = 0.15f), SilverCardBorder, SilverCardRating)
            CardTier.GOLD -> Triple(GoldCardLight.copy(alpha = 0.15f), GoldCardLight, GoldCardLight)
            CardTier.LEGENDARY -> error("Handled above")
        }
        Box(
            modifier = modifier
                .size(44.dp)
                .clip(outerShape)
                .background(backgroundColor)
                .border(width = 1.dp, color = borderColor, shape = outerShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = overall.toString(),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 24.sp,
                    color = textColor,
                    fontFeatureSettings = ATTRIBUTE_NUMBER_FEATURES,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }
    }
}

@Composable
private fun CardPhotoFootnote(
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_info_circle),
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(18.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
            Text(
                text = stringResource(R.string.my_card_photo_footnote_prefix),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                ),
            )
            Text(
                text = stringResource(R.string.my_card_photo_footnote_link),
                maxLines = 1,
                softWrap = false,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = PrimaryGreen,
                ),
                modifier = Modifier.clickable(role = Role.Button, onClick = onNavigateToProfile),
            )
        }
    }
}

@Composable
private fun CardNotFoundPlaceholder(
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.my_card_not_found_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.my_card_not_found_subtitle),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NoGroupsCardPlaceholder(
    onCreateGroupClick: () -> Unit,
) {
    val cardShape = RoundedCornerShape(16.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(SurfaceDark)
            .border(width = 1.dp, color = BorderSubtle, shape = cardShape)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.home_empty_groups_title),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_empty_groups_subtitle),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onCreateGroupClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.home_empty_groups_action_create),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                ),
            )
        }
    }
}

@Composable
private fun MyCardErrorState(
    message: String,
    onRetry: () -> Unit,
    onLogout: () -> Unit,
    isLoggingOut: Boolean,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = DangerRed,
            ),
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.home_button_retry),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(
            onClick = onLogout,
            enabled = !isLoggingOut,
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder(enabled = !isLoggingOut).copy(
                width = 1.dp,
                brush = SolidColor(BorderSubtle),
            ),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text(
                text = stringResource(R.string.home_button_logout),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                ),
            )
        }
    }
}

private data class AttributeDisplayItem(
    @param:StringRes val labelResId: Int,
    val value: Int,
)

private fun sampleMyCardState(card: CardResponseDto): MyCardUiState = MyCardUiState(
    isLoading = false,
    card = card,
    groupContext = GroupContextUiState(
        userFullName = "Eduardo Lima",
        groups = listOf(
            GroupOptionUiModel("g1", "Pelada de Quinta", GroupRole.ADMIN, allowMemberScheduling = false),
            GroupOptionUiModel("g2", "Racha da Firma", GroupRole.MEMBER, allowMemberScheduling = false),
        ),
        activeGroupId = "g1",
        activeGroupName = "Pelada de Quinta",
        activeGroupRole = GroupRole.ADMIN,
    ),
)

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun MyCardBronzeUncalibratedPreview() {
    BabaLegendsTheme {
        MyCardContent(
            uiState = sampleMyCardState(
                card = CardResponseDto(
                    userId = "u5",
                    name = "Eduardo Lima",
                    pictureUrl = null,
                    overall = 50,
                    pace = 50,
                    shooting = 50,
                    passing = 50,
                    dribbling = 50,
                    defending = 50,
                    physicality = 50,
                    calibrated = false,
                ),
            ),
            onRetry = {},
            onOpenGroupSelector = {},
            onDismissGroupSelector = {},
            onSelectGroup = {},
            onOpenGroupSettings = {},
            onOpenCreateGroup = {},
            onDismissCreateGroup = {},
            onCreateGroupNameChange = {},
            onCreateGroupAllowSchedulingChange = {},
            onSubmitCreateGroup = {},
            onNavigateToProfile = {},
            onSelectTab = {},
            onLogout = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410)
@Composable
private fun MyCardLegendaryCalibratedPreview() {
    BabaLegendsTheme {
        MyCardContent(
            uiState = sampleMyCardState(
                card = CardResponseDto(
                    userId = "u5",
                    name = "Eduardo Lima",
                    pictureUrl = null,
                    overall = 88,
                    pace = 95,
                    shooting = 90,
                    passing = 84,
                    dribbling = 92,
                    defending = 76,
                    physicality = 91,
                    calibrated = true,
                ),
            ),
            onRetry = {},
            onOpenGroupSelector = {},
            onDismissGroupSelector = {},
            onSelectGroup = {},
            onOpenGroupSettings = {},
            onOpenCreateGroup = {},
            onDismissCreateGroup = {},
            onCreateGroupNameChange = {},
            onCreateGroupAllowSchedulingChange = {},
            onSubmitCreateGroup = {},
            onNavigateToProfile = {},
            onSelectTab = {},
            onLogout = {},
        )
    }
}
