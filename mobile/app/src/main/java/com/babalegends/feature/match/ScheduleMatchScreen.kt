package com.babalegends.feature.match

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.babalegends.R
import com.babalegends.core.theme.BabaLegendsTheme
import com.babalegends.core.theme.BackgroundDark

@Composable
fun ScheduleMatchScreen(
    groupId: String,
    onClose: () -> Unit,
    onMatchCreated: (String) -> Unit,
    viewModel: ScheduleMatchViewModel = hiltViewModel<ScheduleMatchViewModel, ScheduleMatchViewModel.Factory>(
        creationCallback = { factory -> factory.create(groupId) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.createdMatchId) {
        val createdMatchId = uiState.createdMatchId
        if (createdMatchId != null) {
            onMatchCreated(createdMatchId)
        }
    }

    BackHandler(enabled = uiState.isSubmitting) {
        // Block system back navigation while submitting the new match.
    }

    ScheduleMatchContent(
        uiState = uiState,
        onClose = {
            if (!uiState.isSubmitting) {
                onClose()
            }
        },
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
        onSubmit = viewModel::submitScheduleMatch,
    )
}

@Composable
fun ScheduleMatchContent(
    uiState: ScheduleMatchUiState,
    onClose: () -> Unit,
    onDateClick: () -> Unit,
    onDismissDatePicker: () -> Unit,
    onSelectDate: (java.time.LocalDate) -> Unit,
    onTimeClick: () -> Unit,
    onDismissTimePicker: () -> Unit,
    onSelectTime: (java.time.LocalTime) -> Unit,
    onLocationChange: (String) -> Unit,
    onSlotsInputChange: (String) -> Unit,
    onDecreaseSlots: () -> Unit,
    onIncreaseSlots: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
        containerColor = BackgroundDark,
        topBar = {
            MatchFormTopBar(
                title = stringResource(R.string.match_form_schedule_title),
                enabled = !uiState.isSubmitting,
                onClose = onClose,
            )
        },
        bottomBar = {
            MatchFormStickyBottomBar(
                buttonLabel = stringResource(
                    if (uiState.isSubmitting) {
                        R.string.match_form_action_scheduling
                    } else {
                        R.string.match_form_action_schedule
                    },
                ),
                leadingIconResId = R.drawable.ic_calendar,
                enabled = uiState.canSubmit,
                onClick = onSubmit,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            MatchFormFields(
                dateLabel = uiState.dateLabel,
                timeLabel = uiState.timeLabel,
                location = uiState.location,
                slotsInput = uiState.slotsInput,
                minSlots = MatchFormRules.MIN_SLOTS,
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
                infoBannerText = stringResource(R.string.match_form_schedule_info),
            )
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

@Preview(showBackground = true)
@Composable
private fun ScheduleMatchContentPreview() {
    BabaLegendsTheme {
        ScheduleMatchContent(
            uiState = ScheduleMatchUiState(
                groupId = "group-1",
            ),
            onClose = {},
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
            onSubmit = {},
        )
    }
}
