package com.babalegends.feature.match

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.babalegends.core.theme.LegendaryPurple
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
import com.babalegends.core.ui.PlayerCardBack
import com.babalegends.core.ui.PlayerCardSize
import com.babalegends.core.ui.asString
import com.babalegends.data.dto.CardResponseDto
import com.babalegends.data.dto.TeamResponseDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun TeamRevealScreen(
    matchId: String,
    onBackToMatch: () -> Unit,
    onNavigateToOverview: () -> Unit,
    onRedirectToOverview: () -> Unit,
    viewModel: TeamRevealViewModel = hiltViewModel<TeamRevealViewModel, TeamRevealViewModel.Factory>(
        creationCallback = { factory -> factory.create(matchId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.shouldRedirectToOverview) {
        if (uiState.shouldRedirectToOverview) {
            onRedirectToOverview()
        }
    }

    TeamRevealContent(
        uiState = uiState,
        onRetry = viewModel::loadRevealData,
        onAdvanceFromIntro = viewModel::advanceFromIntro,
        onAdvanceFromCard = viewModel::advanceFromCard,
        onAdvanceFromTeamComplete = viewModel::advanceFromTeamComplete,
        onSkipToFinal = viewModel::skipToFinal,
        onViewAllTeams = onNavigateToOverview,
        onBackToMatch = onBackToMatch,
    )
}

@Composable
fun TeamRevealContent(
    uiState: TeamRevealUiState,
    onRetry: () -> Unit,
    onAdvanceFromIntro: () -> Unit,
    onAdvanceFromCard: () -> Unit,
    onAdvanceFromTeamComplete: () -> Unit,
    onSkipToFinal: () -> Unit,
    onViewAllTeams: () -> Unit,
    onBackToMatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when {
        uiState.isLoading || uiState.shouldRedirectToOverview -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(BackgroundDark)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = PrimaryGreen)
            }
        }

        uiState.isNotFound -> {
            TeamRevealMessageState(
                title = stringResource(R.string.match_detail_not_found_title),
                subtitle = stringResource(R.string.match_detail_not_found_subtitle),
                actionLabel = stringResource(R.string.teams_overview_not_found_back),
                onAction = onBackToMatch,
                modifier = modifier,
            )
        }

        uiState.errorMessage != null -> {
            TeamRevealErrorState(
                message = uiState.errorMessage.asString(),
                onRetry = onRetry,
                modifier = modifier,
            )
        }

        uiState.teams.isEmpty() -> {
            TeamRevealMessageState(
                title = stringResource(R.string.teams_overview_empty_title),
                subtitle = stringResource(R.string.teams_overview_empty_subtitle),
                actionLabel = stringResource(R.string.team_reveal_back_to_match),
                onAction = onBackToMatch,
                modifier = modifier,
            )
        }

        else -> {
            when (val step = uiState.step) {
                is TeamRevealStep.TeamIntro -> {
                    val team = uiState.teams.getOrNull(step.teamIndex) ?: return
                    TeamIntroStepContent(
                        team = team,
                        teamIndex = step.teamIndex,
                        onTapContinue = onAdvanceFromIntro,
                        onSkip = onSkipToFinal,
                        modifier = modifier,
                    )
                }

                is TeamRevealStep.CardReveal -> {
                    val team = uiState.teams.getOrNull(step.teamIndex) ?: return
                    val player = team.players.getOrNull(step.playerIndex) ?: return
                    CardRevealStepContent(
                        team = team,
                        teamIndex = step.teamIndex,
                        playerIndex = step.playerIndex,
                        currentPlayer = player,
                        currentUserId = uiState.currentUserId,
                        onTapContinue = onAdvanceFromCard,
                        onSkip = onSkipToFinal,
                        modifier = modifier,
                    )
                }

                is TeamRevealStep.TeamComplete -> {
                    val team = uiState.teams.getOrNull(step.teamIndex) ?: return
                    val isLastTeam = step.teamIndex == uiState.teams.lastIndex
                    TeamCompleteStepContent(
                        team = team,
                        teamIndex = step.teamIndex,
                        isLastTeam = isLastTeam,
                        currentUserId = uiState.currentUserId,
                        onNextClick = onAdvanceFromTeamComplete,
                        onSkip = onSkipToFinal,
                        modifier = modifier,
                    )
                }

                TeamRevealStep.Final -> {
                    val myTeam = uiState.myTeam
                    val myCard = uiState.myCard
                    if (myTeam == null || myCard == null) {
                        TeamRevealMessageState(
                            title = stringResource(R.string.teams_overview_empty_title),
                            subtitle = stringResource(R.string.teams_overview_empty_subtitle),
                            actionLabel = stringResource(R.string.team_reveal_back_to_match),
                            onAction = onBackToMatch,
                            modifier = modifier,
                        )
                    } else {
                        TeamRevealFinalStepContent(
                            myTeam = myTeam,
                            myTeamIndex = uiState.myTeamIndex,
                            myCard = myCard,
                            teammates = uiState.myTeammates,
                            onViewAllTeams = onViewAllTeams,
                            onBackToMatch = onBackToMatch,
                            modifier = modifier,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamIntroStepContent(
    team: TeamResponseDto,
    teamIndex: Int,
    onTapContinue: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val accentColor = resolveTeamAccentColor(team.name, fallbackIndex = teamIndex)
    val tapInteraction = remember { MutableInteractionSource() }

    val glowAlpha = remember(team.id) { Animatable(if (isInspectionMode) 1f else 0f) }
    val letterScale = remember(team.id) { Animatable(if (isInspectionMode) 1f else 0.8f) }
    val letterAlpha = remember(team.id) { Animatable(if (isInspectionMode) 1f else 0f) }
    val chipProgress = remember(team.id) { Animatable(if (isInspectionMode) 1f else 0f) }

    LaunchedEffect(team.id) {
        val isMotionDisabled = (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f
        if (isMotionDisabled) {
            glowAlpha.snapTo(1f)
            letterScale.snapTo(1f)
            letterAlpha.snapTo(1f)
            chipProgress.snapTo(1f)
        } else {
            coroutineScope {
                launch {
                    glowAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = TeamRevealDefaults.INTRO_GLOW_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                }
                launch {
                    letterAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = TeamRevealDefaults.INTRO_LETTER_ALPHA_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                }
                launch {
                    letterScale.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = TeamRevealDefaults.INTRO_LETTER_SCALE_DURATION_MS,
                            easing = TeamRevealDefaults.OvershootEasing,
                        ),
                    )
                }
                launch {
                    chipProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = TeamRevealDefaults.INTRO_CHIP_DURATION_MS,
                            delayMillis = TeamRevealDefaults.INTRO_LETTER_SCALE_DURATION_MS,
                            easing = FastOutSlowInEasing,
                        ),
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .revealGlowBackground(
                glowColor = accentColor.copy(alpha = 0.14f * glowAlpha.value),
                centerYFraction = 0.50f,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(
                interactionSource = tapInteraction,
                indication = null,
                onClick = onTapContinue,
            )
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 32.dp),
    ) {
        SkipRevealButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.TopEnd),
        )

        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.team_reveal_intro_overline),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 2.6.sp,
                    color = TextMuted,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                modifier = Modifier.graphicsLayer { alpha = letterAlpha.value },
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = team.name.uppercase(),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 160.sp,
                    lineHeight = 148.sp,
                    color = accentColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                modifier = Modifier.graphicsLayer {
                    scaleX = letterScale.value
                    scaleY = letterScale.value
                    alpha = letterAlpha.value
                },
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier.graphicsLayer {
                    val progress = chipProgress.value
                    alpha = progress
                    translationY = (1f - progress) * TeamRevealDefaults.INTRO_CHIP_RISE_DP.dp.toPx()
                },
            ) {
                RevealAverageChip(averageRating = team.averageRating)
            }
        }

        TapContinueHint(
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

@Composable
private fun CardRevealStepContent(
    team: TeamResponseDto,
    teamIndex: Int,
    playerIndex: Int,
    currentPlayer: CardResponseDto,
    currentUserId: String?,
    onTapContinue: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val teamAccentColor = resolveTeamAccentColor(team.name, fallbackIndex = teamIndex)
    val actualTier = remember(currentPlayer.overall) { CardTier.fromOverall(currentPlayer.overall) }
    val baseGlowColor = remember(actualTier) {
        when (actualTier) {
            CardTier.BRONZE -> BronzeCardBorder
            CardTier.SILVER -> SilverCardBorder
            CardTier.GOLD -> GoldCardLight
            CardTier.LEGENDARY -> LegendaryPurple
        }
    }
    val baseGlowAlpha = remember(actualTier) {
        when (actualTier) {
            CardTier.BRONZE -> 0.16f
            CardTier.SILVER -> 0.14f
            CardTier.GOLD -> 0.16f
            CardTier.LEGENDARY -> 0.18f
        }
    }

    val cardKey = "${team.id}:${currentPlayer.userId}:$playerIndex"
    val cardScale = remember(cardKey) {
        Animatable(if (isInspectionMode) 1f else TeamRevealDefaults.CARD_ENTRY_INITIAL_SCALE)
    }
    val glowMultiplier = remember(cardKey) {
        Animatable(
            if (isInspectionMode) {
                TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER
            } else {
                TeamRevealDefaults.CARD_INITIAL_GLOW_MULTIPLIER
            },
        )
    }
    val flipRotation = remember(cardKey) { Animatable(if (isInspectionMode) 180f else 0f) }
    val overallProgress = remember(cardKey) { Animatable(if (isInspectionMode) 1f else 0f) }
    val attrProgresses = remember(cardKey) {
        List(TeamRevealDefaults.ATTRIBUTE_COUNT) { Animatable(if (isInspectionMode) 1f else 0f) }
    }
    val shimmerAnim = remember(cardKey) { Animatable(TeamRevealDefaults.SHIMMER_START) }

    var isAnimationFinished by remember(cardKey) { mutableStateOf(isInspectionMode) }
    var isFastCompleting by remember(cardKey) { mutableStateOf(false) }
    var activeRevealJob by remember(cardKey) { mutableStateOf<Job?>(null) }

    val coroutineScope = rememberCoroutineScope()
    val tapInteraction = remember { MutableInteractionSource() }
    val slotListState = rememberLazyListState()

    DisposableEffect(cardKey) {
        onDispose {
            activeRevealJob?.cancel()
            activeRevealJob = null
        }
    }

    LaunchedEffect(cardKey) {
        val motionScale = currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f
        if (motionScale == 0f) {
            cardScale.snapTo(1f)
            glowMultiplier.snapTo(TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER)
            flipRotation.snapTo(180f)
            overallProgress.snapTo(1f)
            attrProgresses.forEach { it.snapTo(1f) }
            isAnimationFinished = true
            return@LaunchedEffect
        }

        val job = launch {
            try {
                // 1. Card spawns face-down at 0.55x and grows to 1.0x with tier glow already active
                coroutineScope {
                    launch {
                        cardScale.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = TeamRevealDefaults.CARD_ENTRY_DURATION_MS,
                                easing = TeamRevealDefaults.EaseOutCubic,
                            ),
                        )
                    }
                    launch {
                        glowMultiplier.animateTo(
                            targetValue = TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER,
                            animationSpec = tween(
                                durationMillis = TeamRevealDefaults.CARD_ENTRY_DURATION_MS,
                                easing = TeamRevealDefaults.EaseOutCubic,
                            ),
                        )
                    }
                }

                // 2. First anticipation kick + tier shadow pulse
                val halfKickOne = TeamRevealDefaults.CARD_KICK_ONE_DURATION_MS / 2
                val kickOneGlowPeak = if (actualTier == CardTier.LEGENDARY) {
                    TeamRevealDefaults.LEGENDARY_KICK_ONE_GLOW_PEAK
                } else {
                    TeamRevealDefaults.CARD_KICK_ONE_GLOW_PEAK
                }
                coroutineScope {
                    launch {
                        cardScale.animateTo(
                            targetValue = TeamRevealDefaults.CARD_KICK_ONE_SCALE,
                            animationSpec = tween(
                                durationMillis = halfKickOne,
                                easing = TeamRevealDefaults.EaseOutCubic,
                            ),
                        )
                        cardScale.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = halfKickOne,
                                easing = FastOutSlowInEasing,
                            ),
                        )
                    }
                    launch {
                        glowMultiplier.animateTo(
                            targetValue = kickOneGlowPeak,
                            animationSpec = tween(
                                durationMillis = halfKickOne,
                                easing = TeamRevealDefaults.EaseOutCubic,
                            ),
                        )
                        glowMultiplier.animateTo(
                            targetValue = TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER,
                            animationSpec = tween(
                                durationMillis = halfKickOne,
                                easing = FastOutSlowInEasing,
                            ),
                        )
                    }
                }

                // 3. Short pause before second kick
                delay((TeamRevealDefaults.CARD_BETWEEN_KICKS_PAUSE_MS * motionScale).toLong())

                // 4. Second stronger kick + stronger tier shadow pulse
                val halfKickTwo = TeamRevealDefaults.CARD_KICK_TWO_DURATION_MS / 2
                val kickTwoGlowPeak = if (actualTier == CardTier.LEGENDARY) {
                    TeamRevealDefaults.LEGENDARY_KICK_TWO_GLOW_PEAK
                } else {
                    TeamRevealDefaults.CARD_KICK_TWO_GLOW_PEAK
                }
                coroutineScope {
                    launch {
                        cardScale.animateTo(
                            targetValue = TeamRevealDefaults.CARD_KICK_TWO_SCALE,
                            animationSpec = tween(
                                durationMillis = halfKickTwo,
                                easing = TeamRevealDefaults.EaseOutCubic,
                            ),
                        )
                        cardScale.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = halfKickTwo,
                                easing = FastOutSlowInEasing,
                            ),
                        )
                    }
                    launch {
                        glowMultiplier.animateTo(
                            targetValue = kickTwoGlowPeak,
                            animationSpec = tween(
                                durationMillis = halfKickTwo,
                                easing = TeamRevealDefaults.EaseOutCubic,
                            ),
                        )
                        glowMultiplier.animateTo(
                            targetValue = TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER,
                            animationSpec = tween(
                                durationMillis = halfKickTwo,
                                easing = FastOutSlowInEasing,
                            ),
                        )
                    }
                }

                // 5. Pause before flip
                delay((TeamRevealDefaults.CARD_PRE_FLIP_PAUSE_MS * motionScale).toLong())

                // 6. 3D flip (800 ms ease-in-out) + number count-up after crossing 90 degrees
                coroutineScope {
                    launch {
                        flipRotation.animateTo(
                            targetValue = 180f,
                            animationSpec = tween(
                                durationMillis = TeamRevealDefaults.CARD_FLIP_DURATION_MS,
                                easing = TeamRevealDefaults.EaseInOutCubic,
                            ),
                        )
                    }
                    launch {
                        snapshotFlow { flipRotation.value > 90f }.first { it }
                        coroutineScope {
                            launch {
                                overallProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = TeamRevealDefaults.OVERALL_COUNT_DURATION_MS,
                                        easing = FastOutSlowInEasing,
                                    ),
                                )
                            }
                            attrProgresses.forEachIndexed { attrIndex, anim ->
                                launch {
                                    anim.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(
                                            durationMillis = TeamRevealDefaults.ATTR_COUNT_DURATION_MS,
                                            delayMillis = attrIndex * TeamRevealDefaults.ATTR_STAGGER_MS,
                                            easing = FastOutSlowInEasing,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
                isAnimationFinished = true
            } finally {
                if (activeRevealJob == coroutineContext[Job]) {
                    activeRevealJob = null
                }
            }
        }
        activeRevealJob = job
        job.join()
    }

    LaunchedEffect(cardKey, actualTier) {
        if (actualTier != CardTier.LEGENDARY) return@LaunchedEffect
        val isMotionDisabled = (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f
        if (isMotionDisabled) return@LaunchedEffect
        snapshotFlow { flipRotation.value >= 180f }.first { it }
        while (true) {
            shimmerAnim.snapTo(TeamRevealDefaults.SHIMMER_START)
            shimmerAnim.animateTo(
                targetValue = TeamRevealDefaults.SHIMMER_END,
                animationSpec = tween(
                    durationMillis = TeamRevealDefaults.LEGENDARY_SHIMMER_DURATION_MS,
                    easing = LinearEasing,
                ),
            )
            delay(TeamRevealDefaults.LEGENDARY_SHIMMER_PAUSE_MS)
        }
    }

    LaunchedEffect(team.id, playerIndex) {
        val targetIndex = (playerIndex - 2).coerceAtLeast(0)
        val isMotionDisabled = (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f
        if (isMotionDisabled) {
            slotListState.scrollToItem(targetIndex)
        } else {
            slotListState.animateScrollToItem(targetIndex)
        }
    }

    val onCardAreaTap: () -> Unit = {
        when {
            isAnimationFinished -> onTapContinue()
            isFastCompleting -> {
                activeRevealJob?.cancel()
                activeRevealJob = null
                coroutineScope.launch {
                    cardScale.snapTo(1f)
                    glowMultiplier.snapTo(TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER)
                    flipRotation.snapTo(180f)
                    overallProgress.snapTo(1f)
                    attrProgresses.forEach { it.snapTo(1f) }
                    isFastCompleting = false
                    isAnimationFinished = true
                    onTapContinue()
                }
            }
            else -> {
                activeRevealJob?.cancel()
                isFastCompleting = true
                activeRevealJob = coroutineScope.launch {
                    try {
                        val fastSpec = tween<Float>(
                            durationMillis = TeamRevealDefaults.TAP_FAST_COMPLETE_MS,
                            easing = FastOutSlowInEasing,
                        )
                        coroutineScope {
                            launch { cardScale.animateTo(1f, fastSpec) }
                            launch {
                                glowMultiplier.animateTo(
                                    TeamRevealDefaults.CARD_RESTING_GLOW_MULTIPLIER,
                                    fastSpec,
                                )
                            }
                            launch { flipRotation.animateTo(180f, fastSpec) }
                            launch { overallProgress.animateTo(1f, fastSpec) }
                            attrProgresses.forEach { anim ->
                                launch { anim.animateTo(1f, fastSpec) }
                            }
                        }
                        isFastCompleting = false
                        isAnimationFinished = true
                    } finally {
                        if (activeRevealJob == coroutineContext[Job]) {
                            activeRevealJob = null
                        }
                    }
                }
            }
        }
    }

    val animatedCard = if (isAnimationFinished) {
        currentPlayer
    } else {
        currentPlayer.copy(
            overall = (currentPlayer.overall * overallProgress.value).roundToInt(),
            pace = (currentPlayer.pace * attrProgresses[0].value).roundToInt(),
            dribbling = (currentPlayer.dribbling * attrProgresses[1].value).roundToInt(),
            shooting = (currentPlayer.shooting * attrProgresses[2].value).roundToInt(),
            defending = (currentPlayer.defending * attrProgresses[3].value).roundToInt(),
            passing = (currentPlayer.passing * attrProgresses[4].value).roundToInt(),
            physicality = (currentPlayer.physicality * attrProgresses[5].value).roundToInt(),
        )
    }

    val effectiveGlowAlpha = (baseGlowAlpha * glowMultiplier.value)
        .coerceIn(0f, TeamRevealDefaults.CARD_MAX_BACKGROUND_GLOW_ALPHA)
    val flipAngle = flipRotation.value
    val isFrontVisible = flipAngle > 90f
    val isFlipFinished = flipAngle >= 180f

    Column(
        modifier = modifier
            .fillMaxSize()
            .revealGlowBackground(
                glowColor = baseGlowColor.copy(alpha = effectiveGlowAlpha),
                centerYFraction = 0.44f,
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(top = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RevealTopBar(
            teamName = team.name,
            teamAccentColor = teamAccentColor,
            current = playerIndex + 1,
            total = team.players.size,
            onSkip = onSkip,
            modifier = Modifier.padding(horizontal = 16.dp),
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clickable(
                    interactionSource = tapInteraction,
                    indication = null,
                    onClick = onCardAreaTap,
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier.graphicsLayer {
                    val flipMidBoost = 1f + (
                        TeamRevealDefaults.CARD_FLIP_MID_SCALE_BOOST *
                            sin(Math.toRadians(flipAngle.toDouble())).toFloat().coerceAtLeast(0f)
                        )
                    val totalScale = cardScale.value * flipMidBoost
                    scaleX = totalScale
                    scaleY = totalScale
                    rotationY = flipAngle
                    cameraDistance = TeamRevealDefaults.CARD_CAMERA_DISTANCE_MULTIPLIER * density
                },
            ) {
                if (isFrontVisible) {
                    PlayerCard(
                        card = animatedCard,
                        size = PlayerCardSize.REVEAL_LARGE,
                        isCurrentUser = currentPlayer.userId == currentUserId,
                        tierOverride = actualTier,
                        glowMultiplier = glowMultiplier.value,
                        shimmerProgress = if (actualTier == CardTier.LEGENDARY && isFlipFinished) {
                            shimmerAnim.value
                        } else {
                            null
                        },
                        modifier = Modifier.graphicsLayer {
                            rotationY = 180f
                        },
                    )
                } else {
                    PlayerCardBack(
                        tier = actualTier,
                        size = PlayerCardSize.REVEAL_LARGE,
                        glowMultiplier = glowMultiplier.value,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            LazyRow(
                state = slotListState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(
                    count = team.players.size,
                    key = { index -> team.players[index].userId },
                ) { slotIndex ->
                    val slotPlayer = team.players[slotIndex]
                    val isAlreadyRevealedBefore = slotIndex < playerIndex
                    val isCurrentSlotRevealed = slotIndex == playerIndex && isFrontVisible
                    RevealMiniSlotItem(
                        slotKey = "${team.id}:${slotPlayer.userId}:$slotIndex",
                        player = slotPlayer,
                        isAlreadyRevealedBefore = isAlreadyRevealedBefore,
                        isRevealed = isAlreadyRevealedBefore || isCurrentSlotRevealed,
                        onClick = onCardAreaTap,
                    )
                }
            }
        }

        TapContinueHint()
    }
}

@Composable
private fun RevealMiniSlotItem(
    slotKey: String,
    player: CardResponseDto,
    isAlreadyRevealedBefore: Boolean,
    isRevealed: Boolean,
    onClick: () -> Unit,
) {
    val isInspectionMode = LocalInspectionMode.current
    val initialProgress = if (isInspectionMode || isAlreadyRevealedBefore) 1f else 0f
    val revealProgress = remember(slotKey) { Animatable(initialProgress) }

    LaunchedEffect(slotKey, isRevealed) {
        if (!isRevealed) return@LaunchedEffect
        val isMotionDisabled = (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f
        if (isMotionDisabled) {
            revealProgress.snapTo(1f)
        } else if (revealProgress.value < 1f) {
            revealProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = TeamRevealDefaults.MINI_SLOT_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    val tapInteraction = remember { MutableInteractionSource() }
    val progress = revealProgress.value

    Box(
        modifier = Modifier
            .size(
                width = PlayerCardSize.MINI_SLOT.defaultWidth,
                height = PlayerCardSize.MINI_SLOT.defaultHeight,
            )
            .clickable(
                interactionSource = tapInteraction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (progress < 1f) {
            EmptyMiniSlot(
                modifier = Modifier.graphicsLayer { alpha = 1f - progress },
            )
        }
        if (isRevealed && progress > 0f) {
            PlayerCard(
                card = player,
                size = PlayerCardSize.MINI_SLOT,
                modifier = Modifier.graphicsLayer {
                    alpha = progress
                    val slotScale = 0.85f + (0.15f * progress)
                    scaleX = slotScale
                    scaleY = slotScale
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamCompleteStepContent(
    team: TeamResponseDto,
    teamIndex: Int,
    isLastTeam: Boolean,
    currentUserId: String?,
    onNextClick: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val teamAccentColor = resolveTeamAccentColor(team.name, fallbackIndex = teamIndex)
    val useSmallCompact = team.players.size >= TeamRevealDefaults.SMALL_COMPACT_THRESHOLD
    val cardAnimations = remember(team.id, team.players.size) {
        List(team.players.size) { Animatable(if (isInspectionMode) 1f else 0f) }
    }

    LaunchedEffect(team.id, team.players.size) {
        val isMotionDisabled = (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f
        if (isMotionDisabled) {
            cardAnimations.forEach { it.snapTo(1f) }
        } else {
            coroutineScope {
                cardAnimations.forEachIndexed { index, anim ->
                    launch {
                        anim.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = TeamRevealDefaults.TEAM_COMPLETE_CARD_DURATION_MS,
                                delayMillis = index * TeamRevealDefaults.TEAM_COMPLETE_STAGGER_MS,
                                easing = FastOutSlowInEasing,
                            ),
                        )
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .revealGlowBackground(glowColor = teamAccentColor.copy(alpha = 0.14f), centerYFraction = 0.42f)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        RevealTopBar(
            teamName = team.name,
            teamAccentColor = teamAccentColor,
            current = team.players.size,
            total = team.players.size,
            onSkip = onSkip,
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.match_detail_team_name, team.name),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    lineHeight = 48.sp,
                    color = teamAccentColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            RevealAverageChip(averageRating = team.averageRating)
            Spacer(modifier = Modifier.height(24.dp))

            FlowRow(
                maxItemsInEachRow = if (useSmallCompact) 4 else 3,
                horizontalArrangement = Arrangement.spacedBy(
                    space = if (useSmallCompact) 8.dp else 12.dp,
                    alignment = Alignment.CenterHorizontally,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) {
                team.players.forEachIndexed { index, player ->
                    val progress = cardAnimations[index].value
                    PlayerCard(
                        card = player,
                        size = if (useSmallCompact) {
                            PlayerCardSize.COMPACT_SMALL
                        } else {
                            PlayerCardSize.COMPACT_MEDIUM
                        },
                        isCurrentUser = player.userId == currentUserId,
                        modifier = Modifier.graphicsLayer {
                            alpha = progress
                            translationY = (1f - progress) * TeamRevealDefaults.TEAM_COMPLETE_RISE_DP.dp.toPx()
                        },
                    )
                }
            }
        }

        Button(
            onClick = onNextClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = OnPrimaryDark,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        if (isLastTeam) {
                            R.string.team_reveal_view_my_team
                        } else {
                            R.string.team_reveal_next_team
                        },
                    ),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    ),
                )
                if (!isLastTeam) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_right),
                        contentDescription = null,
                        tint = OnPrimaryDark,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamRevealFinalStepContent(
    myTeam: TeamResponseDto,
    myTeamIndex: Int,
    myCard: CardResponseDto,
    teammates: List<CardResponseDto>,
    onViewAllTeams: () -> Unit,
    onBackToMatch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInspectionMode = LocalInspectionMode.current
    val myTeamAccentColor = resolveTeamAccentColor(myTeam.name, fallbackIndex = myTeamIndex)
    val myCardTier = remember(myCard.overall) { CardTier.fromOverall(myCard.overall) }
    val shimmerAnim = remember(myCard.userId) { Animatable(TeamRevealDefaults.SHIMMER_START) }

    LaunchedEffect(myCard.userId, myCardTier) {
        if (isInspectionMode || myCardTier != CardTier.LEGENDARY) return@LaunchedEffect
        val isMotionDisabled = (currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f
        if (isMotionDisabled) return@LaunchedEffect
        while (true) {
            shimmerAnim.snapTo(TeamRevealDefaults.SHIMMER_START)
            shimmerAnim.animateTo(
                targetValue = TeamRevealDefaults.SHIMMER_END,
                animationSpec = tween(
                    durationMillis = TeamRevealDefaults.LEGENDARY_SHIMMER_DURATION_MS,
                    easing = LinearEasing,
                ),
            )
            delay(TeamRevealDefaults.LEGENDARY_SHIMMER_PAUSE_MS)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .revealGlowBackground(glowColor = myTeamAccentColor.copy(alpha = 0.14f), centerYFraction = 0.34f)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.team_reveal_final_overline),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 2.16.sp,
                    color = TextMuted,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.match_detail_team_name, myTeam.name),
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 56.sp,
                    lineHeight = 52.sp,
                    color = myTeamAccentColor,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            RevealAverageChip(averageRating = myTeam.averageRating)
            Spacer(modifier = Modifier.height(16.dp))

            PlayerCard(
                card = myCard,
                size = PlayerCardSize.FINAL_MEDIUM,
                isCurrentUser = false,
                shimmerProgress = if (myCardTier == CardTier.LEGENDARY && !isInspectionMode) {
                    shimmerAnim.value
                } else {
                    null
                },
            )

            if (teammates.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.team_reveal_teammates_title),
                    style = TextStyle(
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        color = TextPrimary,
                        platformStyle = PlatformTextStyle(includeFontPadding = false),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = teammates,
                        key = { teammate -> teammate.userId },
                    ) { teammate ->
                        PlayerCard(
                            card = teammate,
                            size = PlayerCardSize.COMPACT_SMALL,
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onViewAllTeams,
                shape = RoundedCornerShape(12.dp),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(
                    width = 1.dp,
                    brush = SolidColor(BorderSubtle),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.Transparent,
                    contentColor = TextPrimary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(
                    text = stringResource(R.string.team_reveal_view_all_teams),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    ),
                )
            }

            Button(
                onClick = onBackToMatch,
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
                    text = stringResource(R.string.team_reveal_back_to_match),
                    style = TextStyle(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun RevealTopBar(
    teamName: String,
    teamAccentColor: Color,
    current: Int,
    total: Int,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = BorderSubtle, shape = CircleShape)
                .padding(horizontal = 13.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(teamAccentColor),
            )
            Text(
                text = stringResource(R.string.team_reveal_progress_chip, teamName, current, total),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
            )
        }

        SkipRevealButton(onClick = onSkip)
    }
}

@Composable
private fun SkipRevealButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(R.string.team_reveal_action_skip),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun RevealAverageChip(averageRating: Int) {
    val chipShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .clip(chipShape)
            .background(SurfaceHigh)
            .border(width = 1.dp, color = BorderSubtle, shape = chipShape)
            .padding(horizontal = 17.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.teams_overview_average_label),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = TextMuted,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
        Text(
            text = averageRating.toString(),
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 26.sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
private fun EmptyMiniSlot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(
                width = PlayerCardSize.MINI_SLOT.defaultWidth,
                height = PlayerCardSize.MINI_SLOT.defaultHeight,
            )
            .clip(RoundedCornerShape(PlayerCardSize.MINI_SLOT.cornerRadius))
            .background(SurfaceDark.copy(alpha = 0.4f))
            .drawBehind {
                val cornerRadiusPx = PlayerCardSize.MINI_SLOT.cornerRadius.toPx()
                val strokeWidthPx = 1.dp.toPx()
                val dashPx = 4.dp.toPx()
                drawRoundRect(
                    color = BorderSubtle,
                    topLeft = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f),
                    size = Size(
                        width = size.width - strokeWidthPx,
                        height = size.height - strokeWidthPx,
                    ),
                    cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                    style = Stroke(
                        width = strokeWidthPx,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, dashPx)),
                    ),
                )
            },
    )
}

@Composable
private fun TapContinueHint(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.team_reveal_tap_to_continue),
        style = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = TextSubtle,
            platformStyle = PlatformTextStyle(includeFontPadding = false),
        ),
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

@Composable
private fun TeamRevealMessageState(
    title: String,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = title,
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
            text = subtitle,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextMuted,
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = onAction,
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
                text = actionLabel,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                ),
            )
        }
    }
}

@Composable
private fun TeamRevealErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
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
    }
}

private fun Modifier.revealGlowBackground(
    glowColor: Color,
    centerYFraction: Float,
): Modifier = drawBehind {
    drawRect(color = BackgroundDark)
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(glowColor, Color.Transparent),
            center = Offset(size.width / 2f, size.height * centerYFraction),
            radius = size.width * 1.15f,
        ),
    )
}

private object TeamRevealDefaults {
    const val SMALL_COMPACT_THRESHOLD = 7
    const val ATTRIBUTE_COUNT = 6

    // Team intro timings
    const val INTRO_GLOW_DURATION_MS = 1000
    const val INTRO_LETTER_ALPHA_DURATION_MS = 350
    const val INTRO_LETTER_SCALE_DURATION_MS = 750
    const val INTRO_CHIP_DURATION_MS = 400
    const val INTRO_CHIP_RISE_DP = 12f

    // Card entry, kicks, pauses, and flip
    const val CARD_ENTRY_INITIAL_SCALE = 0.55f
    const val CARD_ENTRY_DURATION_MS = 1000
    const val CARD_KICK_ONE_SCALE = 1.05f
    const val CARD_KICK_ONE_DURATION_MS = 160
    const val CARD_BETWEEN_KICKS_PAUSE_MS = 100L
    const val CARD_KICK_TWO_SCALE = 1.07f
    const val CARD_KICK_TWO_DURATION_MS = 160
    const val CARD_PRE_FLIP_PAUSE_MS = 200L
    const val CARD_FLIP_DURATION_MS = 800
    const val CARD_FLIP_MID_SCALE_BOOST = 0.06f
    const val CARD_CAMERA_DISTANCE_MULTIPLIER = 12f

    // Tier shadow / glow intensities
    const val CARD_INITIAL_GLOW_MULTIPLIER = 0.45f
    const val CARD_RESTING_GLOW_MULTIPLIER = 1.0f
    const val CARD_KICK_ONE_GLOW_PEAK = 1.45f
    const val CARD_KICK_TWO_GLOW_PEAK = 1.90f
    const val LEGENDARY_KICK_ONE_GLOW_PEAK = 1.95f
    const val LEGENDARY_KICK_TWO_GLOW_PEAK = 2.55f
    const val CARD_MAX_BACKGROUND_GLOW_ALPHA = 0.48f

    // Numbers, mini slot, team complete, tap-to-complete, and shimmer
    const val OVERALL_COUNT_DURATION_MS = 700
    const val ATTR_COUNT_DURATION_MS = 500
    const val ATTR_STAGGER_MS = 40
    const val MINI_SLOT_DURATION_MS = 300

    const val TEAM_COMPLETE_CARD_DURATION_MS = 300
    const val TEAM_COMPLETE_STAGGER_MS = 60
    const val TEAM_COMPLETE_RISE_DP = 12f

    const val TAP_FAST_COMPLETE_MS = 120
    const val LEGENDARY_SHIMMER_DURATION_MS = 1200
    const val LEGENDARY_SHIMMER_PAUSE_MS = 1800L
    const val SHIMMER_START = -0.4f
    const val SHIMMER_END = 1.4f

    val OvershootEasing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    val EaseOutCubic = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val EaseInOutCubic = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
}

private object TeamRevealPreviewData {
    val teamAPlayersAsc = listOf(
        CardResponseDto("u5", "Henrique Alves", null, 51, 54, 48, 52, 50, 49, 53, true),
        CardResponseDto("u4", "Joao Ferreira", null, 62, 66, 58, 60, 64, 56, 68, true),
        CardResponseDto("u3", "Bruno Costa", null, 66, 60, 72, 70, 62, 64, 68, true),
        CardResponseDto("u2", "Carlos Souza", null, 70, 68, 74, 72, 66, 70, 70, true),
        CardResponseDto("u1", "Eduardo Lima", null, 75, 78, 74, 76, 75, 70, 77, true),
    )

    val teamAEightPlayersAsc = teamAPlayersAsc + listOf(
        CardResponseDto("u6", "Gabriel Santos", null, 78, 80, 76, 77, 79, 72, 78, true),
        CardResponseDto("u7", "Felipe Rocha", null, 82, 84, 80, 81, 83, 75, 81, true),
        CardResponseDto("u8", "Ana Silva", null, 88, 90, 86, 89, 91, 78, 84, true),
    )

    val teamBPlayersAsc = listOf(
        CardResponseDto("u10", "Diego Almeida", null, 54, 55, 52, 54, 53, 51, 58, true),
        CardResponseDto("u9", "Igor Pereira", null, 64, 66, 62, 65, 63, 60, 66, true),
        CardResponseDto("u11", "Lucas Mendes", null, 68, 70, 66, 67, 69, 64, 70, true),
        CardResponseDto("u12", "Rafael Nunes", null, 72, 74, 71, 70, 73, 68, 74, true),
        CardResponseDto("u13", "Marcos Paulo", null, 76, 78, 75, 74, 77, 72, 78, true),
    )

    val teams = listOf(
        TeamResponseDto(id = "t1", name = "A", averageRating = 65, players = teamAPlayersAsc),
        TeamResponseDto(id = "t2", name = "B", averageRating = 67, players = teamBPlayersAsc),
    )

    val eightPlayerTeams = listOf(
        TeamResponseDto(id = "t1", name = "A", averageRating = 72, players = teamAEightPlayersAsc),
        TeamResponseDto(id = "t2", name = "B", averageRating = 67, players = teamBPlayersAsc),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 884)
@Composable
private fun TeamRevealIntroPreview() {
    BabaLegendsTheme {
        TeamRevealContent(
            uiState = TeamRevealUiState(
                matchId = "m1",
                isLoading = false,
                currentUserId = "u1",
                teams = TeamRevealPreviewData.teams,
                step = TeamRevealStep.TeamIntro(teamIndex = 0),
            ),
            onRetry = {},
            onAdvanceFromIntro = {},
            onAdvanceFromCard = {},
            onAdvanceFromTeamComplete = {},
            onSkipToFinal = {},
            onViewAllTeams = {},
            onBackToMatch = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 884)
@Composable
private fun TeamRevealCardReadyEightPlayersPreview() {
    BabaLegendsTheme {
        TeamRevealContent(
            uiState = TeamRevealUiState(
                matchId = "m1",
                isLoading = false,
                currentUserId = "u1",
                teams = TeamRevealPreviewData.eightPlayerTeams,
                step = TeamRevealStep.CardReveal(teamIndex = 0, playerIndex = 2),
            ),
            onRetry = {},
            onAdvanceFromIntro = {},
            onAdvanceFromCard = {},
            onAdvanceFromTeamComplete = {},
            onSkipToFinal = {},
            onViewAllTeams = {},
            onBackToMatch = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 884)
@Composable
private fun TeamRevealTeamCompletePreview() {
    BabaLegendsTheme {
        TeamRevealContent(
            uiState = TeamRevealUiState(
                matchId = "m1",
                isLoading = false,
                currentUserId = "u1",
                teams = TeamRevealPreviewData.teams,
                step = TeamRevealStep.TeamComplete(teamIndex = 0),
            ),
            onRetry = {},
            onAdvanceFromIntro = {},
            onAdvanceFromCard = {},
            onAdvanceFromTeamComplete = {},
            onSkipToFinal = {},
            onViewAllTeams = {},
            onBackToMatch = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1410, heightDp = 884)
@Composable
private fun TeamRevealFinalPreview() {
    BabaLegendsTheme {
        TeamRevealContent(
            uiState = TeamRevealUiState(
                matchId = "m1",
                isLoading = false,
                currentUserId = "u1",
                teams = TeamRevealPreviewData.teams,
                step = TeamRevealStep.Final,
            ),
            onRetry = {},
            onAdvanceFromIntro = {},
            onAdvanceFromCard = {},
            onAdvanceFromTeamComplete = {},
            onSkipToFinal = {},
            onViewAllTeams = {},
            onBackToMatch = {},
        )
    }
}
