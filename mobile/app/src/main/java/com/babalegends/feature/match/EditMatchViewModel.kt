package com.babalegends.feature.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.babalegends.R
import com.babalegends.core.network.ApiError
import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import com.babalegends.data.dto.MatchStatus
import com.babalegends.data.repository.MatchRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

@HiltViewModel(assistedFactory = EditMatchViewModel.Factory::class)
class EditMatchViewModel @AssistedInject constructor(
    @Assisted private val matchId: String,
    private val matchRepository: MatchRepository,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(matchId: String): EditMatchViewModel
    }

    private val _uiState = MutableStateFlow(EditMatchUiState(matchId = matchId))
    val uiState: StateFlow<EditMatchUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadMatch()
    }

    fun loadMatch() {
        loadJob?.cancel()
        _uiState.update {
            it.copy(
                isLoading = true,
                isNotFound = false,
                isNonScheduled = false,
                loadErrorMessage = null,
                generalError = null,
            )
        }

        loadJob = viewModelScope.launch {
            try {
                val detail = matchRepository.getMatch(matchId = matchId)
                val match = detail.match
                if (match.status != MatchStatus.SCHEDULED) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNonScheduled = true,
                            loadErrorMessage = null,
                        )
                    }
                    return@launch
                }

                val scheduledAt = HomeDateTimeFormatter.parseScheduledLocalDateTime(match.scheduledAt)
                val initialDate = scheduledAt.toLocalDate()
                val initialTime = scheduledAt.toLocalTime().withSecond(0).withNano(0)
                val confirmedCount = match.confirmedCount.toInt()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isNotFound = false,
                        isNonScheduled = false,
                        loadErrorMessage = null,
                        initialDate = initialDate,
                        initialTime = initialTime,
                        initialLocation = match.location,
                        initialSlots = match.slots,
                        confirmedCount = confirmedCount,
                        selectedDate = initialDate,
                        selectedTime = initialTime,
                        location = match.location,
                        slotsInput = match.slots.toString(),
                        dateError = null,
                        timeError = null,
                        locationError = null,
                        slotsError = null,
                        generalError = null,
                    )
                }
            } catch (error: ApiError) {
                if (error is ApiError.NotFound) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = true,
                            loadErrorMessage = null,
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isNotFound = false,
                            loadErrorMessage = error.toUiText(),
                        )
                    }
                }
            }
        }
    }

    fun openDatePicker() {
        val state = _uiState.value
        if (state.isLoading || state.isSubmitting) return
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
        val state = _uiState.value
        if (state.isLoading || state.isSubmitting) return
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
        val currentSlots = state.parsedSlots ?: state.initialSlots
        val nextSlots = (currentSlots - 1).coerceIn(
            state.minAllowedSlots,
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
        val currentSlots = state.parsedSlots ?: state.initialSlots
        val nextSlots = (currentSlots + 1).coerceIn(
            state.minAllowedSlots,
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

    fun submitEditMatch() {
        val state = _uiState.value
        if (!state.canSave) return

        val today = LocalDate.now()
        val now = LocalDateTime.now()
        val selectedDate = state.selectedDate
        val trimmedLocation = state.location.trim()
        val scheduleChanged = state.hasScheduleChanged

        val dateError = when {
            selectedDate == null -> UiText.StringResource(R.string.match_form_validation_date_required)
            scheduleChanged && selectedDate.isBefore(today) ->
                UiText.StringResource(R.string.match_form_validation_date_past)
            else -> null
        }

        val timeError = if (
            scheduleChanged &&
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

        val minAllowed = state.minAllowedSlots
        val parsedSlots = state.parsedSlots
        val slotsError = if (
            parsedSlots == null ||
            parsedSlots !in minAllowed..MatchFormRules.MAX_SLOTS
        ) {
            UiText.StringResource(
                R.string.match_form_validation_slots_range,
                listOf(minAllowed, MatchFormRules.MAX_SLOTS),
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
        val scheduledAtArg = if (scheduleChanged) {
            HomeDateTimeFormatter.formatScheduledLocalDateTimeForApi(
                date = confirmedDate,
                time = state.selectedTime,
            )
        } else {
            null
        }
        val locationArg = if (trimmedLocation != state.initialLocation) trimmedLocation else null
        val slotsArg = if (confirmedSlots != state.initialSlots) confirmedSlots else null

        if (scheduledAtArg == null && locationArg == null && slotsArg == null) {
            return
        }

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
                matchRepository.updateMatch(
                    matchId = matchId,
                    scheduledAt = scheduledAtArg,
                    location = locationArg,
                    slots = slotsArg,
                )
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        hasSavedSuccessfully = true,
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
