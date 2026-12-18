package com.babalegends.feature.match

import com.babalegends.core.ui.HomeDateTimeFormatter
import com.babalegends.core.ui.UiText
import java.time.LocalDate
import java.time.LocalTime

data class ScheduleMatchUiState(
    val groupId: String = "",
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
    val createdMatchId: String? = null,
) {
    val dateLabel: String?
        get() = selectedDate?.let(HomeDateTimeFormatter::formatDateInput)

    val timeLabel: String
        get() = HomeDateTimeFormatter.formatTimeInput(selectedTime)

    val parsedSlots: Int?
        get() = slotsInput.toIntOrNull()

    val canSubmit: Boolean
        get() = !isSubmitting
}
