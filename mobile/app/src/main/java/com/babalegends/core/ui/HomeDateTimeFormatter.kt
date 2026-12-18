package com.babalegends.core.ui

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

sealed interface MatchCountdown {
    data object AlreadyReached : MatchCountdown
    data class DaysAndHours(val days: Int, val hours: Int) : MatchCountdown
    data class DaysOnly(val days: Int) : MatchCountdown
    data class HoursAndMinutes(val hours: Int, val minutes: Int) : MatchCountdown
    data class HoursOnly(val hours: Int) : MatchCountdown
    data class MinutesOnly(val minutes: Int) : MatchCountdown
}

/**
 * Formats backend local match dates (`scheduledAt`), UTC response instants, and countdowns.
 */
object HomeDateTimeFormatter {

    private val ptBrLocale: Locale = Locale.forLanguageTag("pt-BR")
    private val dateInputFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", ptBrLocale)
    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", ptBrLocale)
    private val respondedAtFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM, HH:mm", ptBrLocale)

    fun parseScheduledLocalDateTime(rawScheduledAt: String): LocalDateTime =
        LocalDateTime.parse(rawScheduledAt)

    /**
     * Formats a local date as "dd/MM/yyyy" for form fields.
     */
    fun formatDateInput(date: LocalDate): String =
        dateInputFormatter.format(date)

    /**
     * Formats a local time as "HH:mm" for form fields.
     */
    fun formatTimeInput(time: LocalTime): String =
        timeFormatter.format(time)

    /**
     * Formats a local date and time as an ISO-8601 local date-time string for match create/update APIs.
     */
    fun formatScheduledLocalDateTimeForApi(date: LocalDate, time: LocalTime): String =
        DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(
            LocalDateTime.of(date, time.withSecond(0).withNano(0)),
        )

    /**
     * Formats a local match date-time as e.g. "Quinta, 26 Nov · 20:00".
     */
    fun formatMatchSchedule(scheduledAt: LocalDateTime): String {
        val shortWeekday = scheduledAt.dayOfWeek
            .getDisplayName(TextStyle.FULL, ptBrLocale)
            .substringBefore("-")
            .capitalizePtBr()
        val day = scheduledAt.dayOfMonth.toString().padStart(2, '0')
        val shortMonth = scheduledAt.month
            .getDisplayName(TextStyle.SHORT, ptBrLocale)
            .removeSuffix(".")
            .capitalizePtBr()
        val time = timeFormatter.format(scheduledAt)
        return "$shortWeekday, $day $shortMonth · $time"
    }

    /**
     * Formats a local match date-time with full weekday name as e.g. "Quinta-feira, 26 Nov · 20:00".
     */
    fun formatMatchFullWeekdaySchedule(scheduledAt: LocalDateTime): String {
        val fullWeekday = scheduledAt.dayOfWeek
            .getDisplayName(TextStyle.FULL, ptBrLocale)
            .capitalizePtBr()
        val day = scheduledAt.dayOfMonth.toString().padStart(2, '0')
        val shortMonth = scheduledAt.month
            .getDisplayName(TextStyle.SHORT, ptBrLocale)
            .removeSuffix(".")
            .capitalizePtBr()
        val time = timeFormatter.format(scheduledAt)
        return "$fullWeekday, $day $shortMonth · $time"
    }

    /**
     * Converts an Instant to the device time zone formatted as "dd/MM, HH:mm".
     */
    fun formatRespondedInstant(rawInstant: String): String? {
        val parsedInstant = runCatching { Instant.parse(rawInstant) }.getOrNull() ?: return null
        val localZonedDateTime = parsedInstant.atZone(ZoneId.systemDefault())
        return respondedAtFormatter.format(localZonedDateTime)
    }

    /**
     * Formats a local match date as e.g. "12 dez".
     */
    fun formatShortDayMonth(scheduledAt: LocalDateTime): String {
        val day = scheduledAt.dayOfMonth.toString()
        val shortMonth = scheduledAt.month
            .getDisplayName(TextStyle.SHORT, ptBrLocale)
            .removeSuffix(".")
            .lowercase(ptBrLocale)
        return "$day $shortMonth"
    }

    /**
     * Formats a UTC voting deadline instant in the device time zone as e.g. "sáb, 14 dez · 18:30".
     */
    fun formatVotingDeadline(rawInstant: String): String? {
        val parsedInstant = runCatching { Instant.parse(rawInstant) }.getOrNull() ?: return null
        val localDateTime = parsedInstant.atZone(ZoneId.systemDefault()).toLocalDateTime()
        val shortWeekday = localDateTime.dayOfWeek
            .getDisplayName(TextStyle.SHORT, ptBrLocale)
            .removeSuffix(".")
            .lowercase(ptBrLocale)
        val shortDayMonth = formatShortDayMonth(localDateTime)
        val time = timeFormatter.format(localDateTime)
        return "$shortWeekday, $shortDayMonth · $time"
    }

    /**
     * Returns remaining whole hours until voting closes (rounded down), `0` if under 1 hour,
     * or `null` if invalid or already elapsed.
     */
    fun computeVotingRemainingHours(
        rawInstant: String?,
        now: Instant = Instant.now(),
    ): Long? {
        val trimmed = rawInstant?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val closesAt = runCatching { Instant.parse(trimmed) }.getOrNull() ?: return null
        val duration = Duration.between(now, closesAt)
        if (duration.isZero || duration.isNegative) {
            return null
        }
        return duration.toHours()
    }

    fun computeCountdown(
        scheduledAt: LocalDateTime,
        now: LocalDateTime = LocalDateTime.now(),
    ): MatchCountdown {
        val totalMinutes = Duration.between(now, scheduledAt).toMinutes()
        if (totalMinutes <= 0L) {
            return MatchCountdown.AlreadyReached
        }

        val days = (totalMinutes / MINUTES_PER_DAY).toInt()
        val hours = ((totalMinutes % MINUTES_PER_DAY) / MINUTES_PER_HOUR).toInt()
        val minutes = (totalMinutes % MINUTES_PER_HOUR).toInt()

        return when {
            days > 0 && hours > 0 -> MatchCountdown.DaysAndHours(days = days, hours = hours)
            days > 0 -> MatchCountdown.DaysOnly(days = days)
            hours > 0 && minutes > 0 -> MatchCountdown.HoursAndMinutes(hours = hours, minutes = minutes)
            hours > 0 -> MatchCountdown.HoursOnly(hours = hours)
            else -> MatchCountdown.MinutesOnly(minutes = minutes)
        }
    }

    private fun String.capitalizePtBr(): String =
        replaceFirstChar { char ->
            if (char.isLowerCase()) char.titlecase(ptBrLocale) else char.toString()
        }

    private const val MINUTES_PER_HOUR = 60L
    private const val MINUTES_PER_DAY = 24L * MINUTES_PER_HOUR
}
