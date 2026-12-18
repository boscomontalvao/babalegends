package com.babalegends.feature.match

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.ui.asString
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun EditMatchScreen(
    matchId: String,
    onClose: () -> Unit,
    onMatchUpdated: () -> Unit,
    viewModel: EditMatchViewModel = hiltViewModel<EditMatchViewModel, EditMatchViewModel.Factory>(
        creationCallback = { factory -> factory.create(matchId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.hasSavedSuccessfully) {
        if (uiState.hasSavedSuccessfully) {
            onMatchUpdated()
        }
    }

    BackHandler(enabled = uiState.isSubmitting) {
        // Block system back navigation while saving match edits.
    }

    EditMatchContent(
        uiState = uiState,
        onClose = {
            if (!uiState.isSubmitting) {
                onClose()
            }
        },
        onRetry = viewModel::loadMatch,
        onDateClick = viewModel::openDatePicker,
        onDismissDatePicker = viewModel::dismissDatePicker,
        onSelectDate = viewModel::selectDate,
        onTimeClick = viewModel::openTimePicker,
        onDismissTimePicker = viewModel::dismissTimePicker,
        onSelectTime = viewModel::selectTime,
        onLocationChange = viewModel::updateLocation,
        onSlotsInputChange = viewModel::updateSlotsInput,
        onDecreaseSlots = viewModel::decreaseSlots,
        onIncreaseSlots = viewModel::increaseSlots,
        onSave = viewModel::submitEditMatch,
    )
}

@Composable
fun EditMatchContent(
    uiState: EditMatchUiState,
    onClose: () -> Unit,
    onRetry: () -> Unit,
    onDateClick: () -> Unit,
    onDismissDatePicker: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onTimeClick: () -> Unit,
    onDismissTimePicker: () -> Unit,
    onSelectTime: (LocalTime) -> Unit,
    onLocationChange: (String) -> Unit,
    onSlotsInputChange: (String) -> Unit,
    onDecreaseSlots: () -> Unit,
    onIncreaseSlots: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showForm = !uiState.isLoading &&
        !uiState.isNotFound &&
        !uiState.isNonScheduled &&
        uiState.loadErrorMessage == null

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
        containerColor = BackgroundDark,
        topBar = {
            MatchFormTopBar(
                title = stringResource(R.string.match_form_edit_title),
                enabled = !uiState.isSubmitting,
                onClose = onClose,
            )
        },
        bottomBar = {
            if (showForm) {
                MatchFormStickyBottomBar(
                    buttonLabel = stringResource(
                        if (uiState.isSubmitting) {
                            R.string.match_form_action_saving
                        } else {
                            R.string.match_form_action_save
                        },
                    ),
                    enabled = uiState.canSave,
                    onClick = onSave,
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                }

                uiState.isNotFound -> {
                    EditMatchMessageState(
                        title = stringResource(R.string.match_detail_not_found_title),
                        body = stringResource(R.string.match_detail_not_found_subtitle),
                        actionLabel = stringResource(R.string.match_form_edit_action_back),
                        onAction = onClose,
                    )
                }

                uiState.isNonScheduled -> {
                    EditMatchMessageState(
                        title = stringResource(R.string.match_form_edit_title),
                        body = stringResource(R.string.error_conflict_only_scheduled_match_editable),
                        actionLabel = stringResource(R.string.match_form_edit_action_back),
                        onAction = onClose,
                    )
                }

                uiState.loadErrorMessage != null -> {
                    EditMatchMessageState(
                        title = null,
                        body = uiState.loadErrorMessage.asString(),
                        actionLabel = stringResource(R.string.home_button_retry),
                        isError = true,
                        onAction = onRetry,
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        MatchFormFields(
                            dateLabel = uiState.dateLabel,
                            timeLabel = uiState.timeLabel,
                            location = uiState.location,
                            slotsInput = uiState.slotsInput,
                            minSlots = uiState.minAllowedSlots,
                            maxSlots = MatchFormRules.MAX_SLOTS,
                            enabled = !uiState.isSubmitting,
                            dateError = uiState.dateError,
                            timeError = uiState.timeError,
                            locationError = uiState.locationError,
                            slotsError = uiState.slotsError,
                            generalError = uiState.generalError,
                            onDateClick = onDateClick,
                            onTimeClick = onTimeClick,
                            onLocationChange = onLocationChange,
                            onSlotsInputChange = onSlotsInputChange,
                            onDecreaseSlots = onDecreaseSlots,
                            onIncreaseSlots = onIncreaseSlots,
                        )
                    }
                }
            }
        }
    }

    if (uiState.isDatePickerVisible) {
        MatchDatePickerDialog(
            initialDate = uiState.selectedDate,
            onDateSelected = onSelectDate,
            onDismiss = onDismissDatePicker,
        )
    }

    if (uiState.isTimePickerVisible) {
        MatchTimePickerDialog(
            initialTime = uiState.selectedTime,
            onTimeSelected = onSelectTime,
            onDismiss = onDismissTimePicker,
        )
    }
}

@Composable
private fun EditMatchMessageState(
    title: String?,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    isError: Boolean = false,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (title != null) {
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    color = TextPrimary,
                ),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = body,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = if (isError) DangerRed else TextMuted,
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
                    fontSize = 15.sp,
                ),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditMatchContentPreview() {
    val sampleDate = LocalDate.of(2026, 12, 18)
    val sampleTime = LocalTime.of(20, 0)
    BabaLegendsTheme {
        EditMatchContent(
            uiState = EditMatchUiState(
                matchId = "match-1",
                isLoading = false,
                initialDate = sampleDate,
                initialTime = sampleTime,
                initialLocation = "Society Gol de Placa",
                initialSlots = 10,
                confirmedCount = 0,
                selectedDate = sampleDate,
                selectedTime = sampleTime,
                location = "Society Gol de Placa",
                slotsInput = "10",
            ),
            onClose = {},
            onRetry = {},
            onDateClick = {},
            onDismissDatePicker = {},
            onSelectDate = {},
            onTimeClick = {},
            onDismissTimePicker = {},
            onSelectTime = {},
            onLocationChange = {},
            onSlotsInputChange = {},
            onDecreaseSlots = {},
            onIncreaseSlots = {},
            onSave = {},
        )
    }
}
