package com.babalegends.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import com.babalegends.data.repository.MatchRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@HiltViewModel(assistedFactory = ScheduleMatchViewModel.Factory::class)
class ScheduleMatchViewModel @AssistedInject constructor(
    @Assisted private val groupId: String,
    private val matchRepository: MatchRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(groupId: String): ScheduleMatchViewModel
    }

    private val _uiState = MutableStateFlow(ScheduleMatchUiState(groupId = groupId))
    val uiState: StateFlow<ScheduleMatchUiState> = _uiState.asStateFlow()

    fun openDatePicker() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isDatePickerVisible = true) }
    }

    fun dismissDatePicker() {
        _uiState.update { it.copy(isDatePickerVisible = false) }
    }

    fun selectDate(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                isDatePickerVisible = false,
                dateError = null,
                timeError = null,
                generalError = null,
            )
        }
    }

    fun openTimePicker() {
        if (_uiState.value.isSubmitting) return
        _uiState.update { it.copy(isTimePickerVisible = true) }
    }

    fun dismissTimePicker() {
        _uiState.update { it.copy(isTimePickerVisible = false) }
    }

    fun selectTime(time: LocalTime) {
        _uiState.update {
            it.copy(
                selectedTime = time,
                isTimePickerVisible = false,
                timeError = null,
                generalError = null,
            )
        }
    }

    fun updateLocation(value: String) {
        if (_uiState.value.isSubmitting) return
        _uiState.update {
            it.copy(
                location = value,
                locationError = null,
                generalError = null,
            )
        }
    }

    fun updateSlotsInput(rawValue: String) {
        if (_uiState.value.isSubmitting) return
        val filtered = rawValue.filter(Char::isDigit).take(MatchFormRules.SLOTS_MAX_DIGITS)
        _uiState.update {
            it.copy(
                slotsInput = filtered,
                slotsError = null,
                generalError = null,
            )
        }
    }

    fun decreaseSlots() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val currentSlots = state.parsedSlots ?: MatchFormRules.DEFAULT_SLOTS
        val nextSlots = (currentSlots - 1).coerceIn(
            MatchFormRules.MIN_SLOTS,
            MatchFormRules.MAX_SLOTS,
        )
        val nextInput = nextSlots.toString()
        if (nextInput == state.slotsInput) return
        _uiState.update {
            it.copy(
                slotsInput = nextInput,
                slotsError = null,
                generalError = null,
            )
        }
    }

    fun increaseSlots() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val currentSlots = state.parsedSlots ?: MatchFormRules.DEFAULT_SLOTS
        val nextSlots = (currentSlots + 1).coerceIn(
            MatchFormRules.MIN_SLOTS,
            MatchFormRules.MAX_SLOTS,
        )
        val nextInput = nextSlots.toString()
        if (nextInput == state.slotsInput) return
        _uiState.update {
            it.copy(
                slotsInput = nextInput,
                slotsError = null,
                generalError = null,
            )
        }
    }

    fun submitScheduleMatch() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val today = LocalDate.now()
        val now = LocalDateTime.now()
        val selectedDate = state.selectedDate
        val trimmedLocation = state.location.trim()

        val dateError = when {
            selectedDate == null -> UiText.StringResource(R.string.match_form_validation_date_required)
            selectedDate.isBefore(today) -> UiText.StringResource(R.string.match_form_validation_date_past)
            else -> null
        }

        val timeError = if (
            selectedDate != null &&
            selectedDate.isEqual(today) &&
            !LocalDateTime.of(selectedDate, state.selectedTime).isAfter(now)
        ) {
            UiText.StringResource(R.string.match_form_validation_time_past)
        } else {
            null
        }

        val locationError = when {
            trimmedLocation.isEmpty() -> UiText.StringResource(R.string.match_form_validation_location_required)
            trimmedLocation.length > MatchFormRules.LOCATION_MAX_LENGTH ->
                UiText.StringResource(R.string.match_form_validation_location_max_length)
            else -> null
        }

        val parsedSlots = state.parsedSlots
        val slotsError = if (
            parsedSlots == null ||
            parsedSlots !in MatchFormRules.MIN_SLOTS..MatchFormRules.MAX_SLOTS
        ) {
            UiText.StringResource(
                R.string.match_form_validation_slots_range,
                listOf(MatchFormRules.MIN_SLOTS, MatchFormRules.MAX_SLOTS),
            )
        } else {
            null
        }

        if (dateError != null || timeError != null || locationError != null || slotsError != null) {
            _uiState.update {
                it.copy(
                    dateError = dateError,
                    timeError = timeError,
                    locationError = locationError,
                    slotsError = slotsError,
                    generalError = null,
                )
            }
            return
        }

        val confirmedDate = selectedDate ?: return
        val confirmedSlots = parsedSlots ?: return
        val scheduledAtApi = HomeDateTimeFormatter.formatScheduledLocalDateTimeForApi(
            date = confirmedDate,
            time = state.selectedTime,
        )

        _uiState.update {
            it.copy(
                isSubmitting = true,
                dateError = null,
                timeError = null,
                locationError = null,
                slotsError = null,
                generalError = null,
            )
        }

        viewModelScope.launch {
            try {
                val createdMatch = matchRepository.createMatch(
                    groupId = groupId,
                    scheduledAt = scheduledAtApi,
                    location = trimmedLocation,
                    slots = confirmedSlots,
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        createdMatchId = createdMatch.id,
                    )
                }
            } catch (error: ApiError) {
                applyApiError(error)
            }
        }
    }

    private fun applyApiError(error: ApiError) {
        if (error is ApiError.Validation) {
            val fieldErrors = error.fieldErrors
            val serverDateTimeError = fieldErrors[FIELD_SCHEDULED_AT]
            val serverLocationError = fieldErrors[FIELD_LOCATION]
            val serverSlotsError = fieldErrors[FIELD_SLOTS]

            val mappedTimeError = serverDateTimeError?.let {
                UiText.StringResource(R.string.match_form_validation_datetime_future)
            }
            val hasFieldError = mappedTimeError != null ||
                serverLocationError != null ||
                serverSlotsError != null

            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    timeError = mappedTimeError,
                    locationError = serverLocationError?.let(UiText::DynamicString),
                    slotsError = serverSlotsError?.let(UiText::DynamicString),
                    generalError = if (hasFieldError) null else error.toUiText(),
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isSubmitting = false,
                generalError = error.toUiText(),
            )
        }
    }

    private fun ApiError.toUiText(): UiText =
        detailMessage?.let(UiText::DynamicString) ?: UiText.StringResource(messageResId)

    companion object {
        private const val FIELD_SCHEDULED_AT = "scheduledAt"
        private const val FIELD_LOCATION = "location"
        private const val FIELD_SLOTS = "slots"
    }
}
