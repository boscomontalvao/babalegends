package com.babalegends.feature.match

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.babalegends.R
import com.babalegends.core.theme.BackgroundDark
import com.babalegends.core.theme.BarlowCondensedFontFamily
import com.babalegends.core.theme.BorderSubtle
import com.babalegends.core.theme.DangerRed
import com.babalegends.core.theme.InfoBlue
import com.babalegends.core.theme.InterFontFamily
import com.babalegends.core.theme.OnPrimaryDark
import com.babalegends.core.theme.PrimaryGreen
import com.babalegends.core.theme.SurfaceDark
import com.babalegends.core.theme.SurfaceHigh
import com.babalegends.core.theme.TextMuted
import com.babalegends.core.theme.TextPrimary
import com.babalegends.core.theme.TextSubtle
import com.babalegends.core.ui.UiText
import com.babalegends.core.ui.asString
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

/**
 * Shared validation bounds and defaults for scheduling and editing matches.
 */
object MatchFormRules {
    const val LOCATION_MAX_LENGTH = 200
    const val MIN_SLOTS = 2
    const val MAX_SLOTS = 50
    const val DEFAULT_SLOTS = 10
    const val SLOTS_MAX_DIGITS = 2
    const val DEFAULT_HOUR = 20
    const val DEFAULT_MINUTE = 0
}

@Composable
fun MatchFormTopBar(
    title: String,
    enabled: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 10.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
            .height(40.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.match_form_action_close),
                    onClick = onClose,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.match_form_action_close),
                tint = TextPrimary,
                modifier = Modifier.size(13.dp),
            )
        }

        Text(
            text = title,
            style = TextStyle(
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.6).sp,
                color = TextPrimary,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
            ),
        )
    }
}

@Composable
fun MatchFormFields(
    dateLabel: String?,
    timeLabel: String,
    location: String,
    slotsInput: String,
    minSlots: Int,
    maxSlots: Int,
    enabled: Boolean,
    dateError: UiText?,
    timeError: UiText?,
    locationError: UiText?,
    slotsError: UiText?,
    generalError: UiText?,
    onDateClick: () -> Unit,
    onTimeClick: () -> Unit,
    onLocationChange: (String) -> Unit,
    onSlotsInputChange: (String) -> Unit,
    onDecreaseSlots: () -> Unit,
    onIncreaseSlots: () -> Unit,
    modifier: Modifier = Modifier,
    infoBannerText: String? = null,
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MatchPickerField(
                label = stringResource(R.string.match_form_label_date),
                value = dateLabel ?: stringResource(R.string.match_form_placeholder_date),
                isPlaceholder = dateLabel == null,
                iconResId = R.drawable.ic_calendar,
                error = dateError,
                enabled = enabled,
                onClick = onDateClick,
                modifier = Modifier.weight(1f),
            )

            MatchPickerField(
                label = stringResource(R.string.match_form_label_time),
                value = timeLabel,
                isPlaceholder = false,
                iconResId = R.drawable.ic_clock,
                error = timeError,
                enabled = enabled,
                onClick = onTimeClick,
                modifier = Modifier.weight(1f),
            )
        }

        MatchLocationField(
            location = location,
            enabled = enabled,
            error = locationError,
            onLocationChange = onLocationChange,
            onDone = { focusManager.clearFocus() },
        )

        MatchSlotsField(
            slotsInput = slotsInput,
            minSlots = minSlots,
            maxSlots = maxSlots,
            enabled = enabled,
            error = slotsError,
            onSlotsInputChange = onSlotsInputChange,
            onDecrease = onDecreaseSlots,
            onIncrease = onIncreaseSlots,
            onDone = { focusManager.clearFocus() },
        )

        if (infoBannerText != null) {
            MatchFormInfoBox(text = infoBannerText)
        }

        if (generalError != null) {
            MatchFormGeneralErrorBanner(message = generalError.asString())
        }
    }
}

@Composable
private fun MatchPickerField(
    label: String,
    value: String,
    isPlaceholder: Boolean,
    @DrawableRes iconResId: Int,
    error: UiText?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fieldShape = RoundedCornerShape(12.dp)
    val borderColor = if (error != null) DangerRed else BorderSubtle
    val iconTint = if (error != null) DangerRed else PrimaryGreen

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(fieldShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = borderColor, shape = fieldShape)
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 15.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )

            Text(
                text = value,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    lineHeight = 20.6.sp,
                    color = if (isPlaceholder) TextMuted else TextPrimary,
                ),
                maxLines = 1,
            )
        }

        if (error != null) {
            MatchFieldErrorRow(message = error.asString())
        }
    }
}

@Composable
private fun MatchLocationField(
    location: String,
    enabled: Boolean,
    error: UiText?,
    onLocationChange: (String) -> Unit,
    onDone: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(12.dp)
    val isOverLimit = location.length > MatchFormRules.LOCATION_MAX_LENGTH
    val borderColor = when {
        error != null -> DangerRed
        isFocused -> PrimaryGreen
        else -> BorderSubtle
    }
    val iconTint = if (error != null) DangerRed else PrimaryGreen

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
                text = stringResource(R.string.match_form_label_location),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextMuted,
                ),
            )

            Text(
                text = stringResource(
                    R.string.match_form_location_counter,
                    location.length,
                    MatchFormRules.LOCATION_MAX_LENGTH,
                ),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 12.sp,
                    color = if (isOverLimit) DangerRed else TextMuted,
                ),
            )
        }

        BasicTextField(
            value = location,
            onValueChange = onLocationChange,
            enabled = enabled,
            singleLine = true,
            textStyle = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 20.6.sp,
                color = TextPrimary,
            ),
            cursorBrush = SolidColor(PrimaryGreen),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .onFocusChanged { focusState -> isFocused = focusState.isFocused },
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(fieldShape)
                        .background(SurfaceDark)
                        .border(width = 1.dp, color = borderColor, shape = fieldShape)
                        .padding(horizontal = 15.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_map_pin),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp),
                    )

                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (location.isEmpty()) {
                            Text(
                                text = stringResource(R.string.match_form_placeholder_location),
                                style = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.sp,
                                    lineHeight = 20.6.sp,
                                    color = TextMuted,
                                ),
                            )
                        }
                        innerTextField()
                    }
                }
            },
        )

        if (error != null) {
            MatchFieldErrorRow(message = error.asString())
        }
    }
}

@Composable
private fun MatchSlotsField(
    slotsInput: String,
    minSlots: Int,
    maxSlots: Int,
    enabled: Boolean,
    error: UiText?,
    onSlotsInputChange: (String) -> Unit,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onDone: () -> Unit,
) {
    var isFocused by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(12.dp)
    val borderColor = when {
        error != null -> DangerRed
        isFocused -> PrimaryGreen
        else -> BorderSubtle
    }
    val currentSlotsForStepper = slotsInput.toIntOrNull() ?: minSlots
    val canDecrease = enabled && currentSlotsForStepper > minSlots
    val canIncrease = enabled && currentSlotsForStepper < maxSlots

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.match_form_label_slots),
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = TextMuted,
            ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(fieldShape)
                .background(SurfaceDark)
                .border(width = 1.dp, color = borderColor, shape = fieldShape)
                .padding(horizontal = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StepperIconButton(
                iconResId = R.drawable.ic_minus,
                contentDescription = stringResource(R.string.match_form_slots_decrease_cd),
                enabled = canDecrease,
                onClick = onDecrease,
            )

            BasicTextField(
                value = slotsInput,
                onValueChange = onSlotsInputChange,
                enabled = enabled,
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = BarlowCondensedFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 24.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                ),
                cursorBrush = SolidColor(PrimaryGreen),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                modifier = Modifier
                    .weight(1f)
                    .onFocusChanged { focusState -> isFocused = focusState.isFocused },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        innerTextField()
                    }
                },
            )

            StepperIconButton(
                iconResId = R.drawable.ic_plus,
                contentDescription = stringResource(R.string.match_form_slots_increase_cd),
                enabled = canIncrease,
                onClick = onIncrease,
            )
        }

        if (error != null) {
            MatchFieldErrorRow(message = error.asString())
        } else {
            val helperText = if (minSlots > MatchFormRules.MIN_SLOTS) {
                stringResource(R.string.match_form_slots_helper_min_confirmed, minSlots)
            } else {
                stringResource(R.string.match_form_slots_helper_default)
            }
            Text(
                text = helperText,
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.5.sp,
                    color = TextMuted,
                ),
            )
        }
    }
}

@Composable
private fun StepperIconButton(
    @DrawableRes iconResId: Int,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceHigh)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = contentDescription,
            tint = TextPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun MatchFormInfoBox(
    text: String,
) {
    val boxShape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(boxShape)
            .background(InfoBlue.copy(alpha = 0.12f))
            .border(width = 1.dp, color = InfoBlue.copy(alpha = 0.40f), shape = boxShape)
            .padding(15.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_info_circle),
            contentDescription = null,
            tint = InfoBlue,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp),
        )

        Text(
            text = text,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 17.88.sp,
                color = TextPrimary,
            ),
        )
    }
}

@Composable
private fun MatchFieldErrorRow(
    message: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert_circle),
            contentDescription = null,
            tint = DangerRed,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = DangerRed,
            ),
        )
    }
}

@Composable
private fun MatchFormGeneralErrorBanner(
    message: String,
) {
    val bannerShape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bannerShape)
            .background(DangerRed.copy(alpha = 0.12f))
            .border(width = 1.dp, color = DangerRed.copy(alpha = 0.35f), shape = bannerShape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_alert_circle),
            contentDescription = null,
            tint = DangerRed,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = message,
            style = TextStyle(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = DangerRed,
            ),
        )
    }
}

@Composable
fun MatchFormStickyBottomBar(
    buttonLabel: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIconResId: Int? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BackgroundDark)
            .navigationBarsPadding()
            .imePadding(),
    ) {
        HorizontalDivider(thickness = 1.dp, color = BorderSubtle)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Button(
                onClick = onClick,
                enabled = enabled,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = OnPrimaryDark,
                    disabledContainerColor = PrimaryGreen.copy(alpha = 0.40f),
                    disabledContentColor = OnPrimaryDark.copy(alpha = 0.65f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (leadingIconResId != null) {
                        Icon(
                            painter = painterResource(leadingIconResId),
                            contentDescription = null,
                            tint = if (enabled) OnPrimaryDark else OnPrimaryDark.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = buttonLabel,
                        style = TextStyle(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            lineHeight = 20.63.sp,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Material 3 date picker dialog converting dates in UTC to avoid local timezone off-by-one shifts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDatePickerDialog(
    initialDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val today = remember { LocalDate.now() }
    val todayStartUtcMillis = remember(today) {
        today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val initialSelectedMillis = remember(initialDate, today) {
        (initialDate ?: today).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val selectableDates = remember(today, todayStartUtcMillis) {
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis >= todayStartUtcMillis

            override fun isSelectableYear(year: Int): Boolean =
                year >= today.year
        }
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedMillis,
        selectableDates = selectableDates,
    )
    val pickerColors = DatePickerDefaults.colors(
        containerColor = SurfaceHigh,
        titleContentColor = TextMuted,
        headlineContentColor = TextPrimary,
        weekdayContentColor = TextMuted,
        subheadContentColor = TextMuted,
        navigationContentColor = TextPrimary,
        yearContentColor = TextPrimary,
        disabledYearContentColor = TextSubtle,
        currentYearContentColor = PrimaryGreen,
        selectedYearContentColor = OnPrimaryDark,
        selectedYearContainerColor = PrimaryGreen,
        dayContentColor = TextPrimary,
        disabledDayContentColor = TextSubtle,
        selectedDayContentColor = OnPrimaryDark,
        selectedDayContainerColor = PrimaryGreen,
        todayContentColor = PrimaryGreen,
        todayDateBorderColor = PrimaryGreen,
        dividerColor = BorderSubtle,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = pickerColors,
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedDate = datePickerState.selectedDateMillis?.let { millis ->
                        Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    if (selectedDate != null) {
                        onDateSelected(selectedDate)
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text(
                    text = stringResource(R.string.match_form_picker_confirm),
                    color = PrimaryGreen,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.match_form_picker_cancel),
                    color = TextMuted,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
    ) {
        DatePicker(
            state = datePickerState,
            colors = pickerColors,
        )
    }
}

/**
 * Material 3 24-hour time picker wrapped in a dark dialog matching the app theme.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchTimePickerDialog(
    initialTime: LocalTime,
    onTimeSelected: (LocalTime) -> Unit,
    onDismiss: () -> Unit,
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialTime.hour,
        initialMinute = initialTime.minute,
        is24Hour = true,
    )
    val dialogShape = RoundedCornerShape(24.dp)

    BasicAlertDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dialogShape)
                .background(SurfaceHigh)
                .border(width = 1.dp, color = BorderSubtle, shape = dialogShape)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = stringResource(R.string.match_form_time_picker_title),
                style = TextStyle(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = TextMuted,
                ),
                modifier = Modifier.align(Alignment.Start),
            )

            TimePicker(
                state = timePickerState,
                colors = TimePickerDefaults.colors(
                    clockDialColor = SurfaceDark,
                    clockDialSelectedContentColor = OnPrimaryDark,
                    clockDialUnselectedContentColor = TextPrimary,
                    selectorColor = PrimaryGreen,
                    containerColor = SurfaceHigh,
                    timeSelectorSelectedContainerColor = PrimaryGreen.copy(alpha = 0.20f),
                    timeSelectorUnselectedContainerColor = SurfaceDark,
                    timeSelectorSelectedContentColor = PrimaryGreen,
                    timeSelectorUnselectedContentColor = TextPrimary,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = stringResource(R.string.match_form_picker_cancel),
                        color = TextMuted,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                    )
                }
                TextButton(
                    onClick = {
                        onTimeSelected(LocalTime.of(timePickerState.hour, timePickerState.minute))
                    },
                ) {
                    Text(
                        text = stringResource(R.string.match_form_picker_confirm),
                        color = PrimaryGreen,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
