package com.babalegends.feature.match

import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import java.time.LocalDate
import java.time.LocalTime

data class EditMatchUiState(
    val matchId: String = "",
    val isLoading: Boolean = true,
    val isNotFound: Boolean = false,
    val isNonScheduled: Boolean = false,
    val loadErrorMessage: UiText? = null,
    val initialDate: LocalDate? = null,
    val initialTime: LocalTime? = null,
    val initialLocation: String = "",
    val initialSlots: Int = MatchFormRules.DEFAULT_SLOTS,
    val confirmedCount: Int = 0,
    val selectedDate: LocalDate? = null,
    val selectedTime: LocalTime = LocalTime.of(
        MatchFormRules.DEFAULT_HOUR,
        MatchFormRules.DEFAULT_MINUTE,
    ),
    val location: String = "",
    val slotsInput: String = MatchFormRules.DEFAULT_SLOTS.toString(),
    val isDatePickerVisible: Boolean = false,
    val isTimePickerVisible: Boolean = false,
    val dateError: UiText? = null,
    val timeError: UiText? = null,
    val locationError: UiText? = null,
    val slotsError: UiText? = null,
    val generalError: UiText? = null,
    val isSubmitting: Boolean = false,
    val hasSavedSuccessfully: Boolean = false,
) {
    val minAllowedSlots: Int
        get() = maxOf(MatchFormRules.MIN_SLOTS, confirmedCount)

    val dateLabel: String?
        get() = selectedDate?.let(HomeDateTimeFormatter::formatDateInput)

    val timeLabel: String
        get() = HomeDateTimeFormatter.formatTimeInput(selectedTime)

    val parsedSlots: Int?
        get() = slotsInput.toIntOrNull()

    val hasScheduleChanged: Boolean
        get() = selectedDate != initialDate || selectedTime != initialTime

    val hasChanges: Boolean
        get() = hasScheduleChanged ||
            location.trim() != initialLocation ||
            parsedSlots != initialSlots

    val canSave: Boolean
        get() = !isLoading &&
            !isNotFound &&
            !isNonScheduled &&
            loadErrorMessage == null &&
            hasChanges &&
            !isSubmitting
}
