package com.pawsaver.app.common.utils

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.todayIn

private const val MAX_INITIALS_COUNT = 2
private const val DATE_DIGITS_COUNT = 8
private const val YEAR_END_INDEX = 4
private const val MONTH_END_INDEX = 6
private const val DEFAULT_YEAR = 2000
private const val MIN_MONTH = 1
private const val MAX_MONTH = 12
private const val FEBRUARY = 2
private const val APRIL = 4
private const val JUNE = 6
private const val SEPTEMBER = 9
private const val NOVEMBER = 11
private const val LEAP_DIVISOR = 4
private const val CENTURY_DIVISOR = 100
private const val FOUR_CENTURY_DIVISOR = 400
private const val LEAP_FEB_DAYS = 29
private const val COMMON_FEB_DAYS = 28
private const val SHORT_MONTH_DAYS = 30
private const val LONG_MONTH_DAYS = 31
private const val MAX_WEIGHT_DECIMALS = 2

fun String.getInitials(): String = trim()
    .split(Regex("\\s+"))
    .filter { it.isNotEmpty() }
    .take(MAX_INITIALS_COUNT)
    .map { it.first().uppercaseChar() }
    .joinToString("")

@OptIn(ExperimentalTime::class)
fun String.formatAndValidateDate(): String {
    val digits = filter { it.isDigit() }.take(DATE_DIGITS_COUNT)
    if (digits.length < DATE_DIGITS_COUNT) return digits
    val yearInt = digits.substring(0, YEAR_END_INDEX).toIntOrNull() ?: DEFAULT_YEAR
    val monthInt = (digits.substring(YEAR_END_INDEX, MONTH_END_INDEX).toIntOrNull() ?: MIN_MONTH)
        .coerceIn(MIN_MONTH, MAX_MONTH)
    val maxDays = daysInMonth(yearInt, monthInt)
    val dayInt = (digits.substring(MONTH_END_INDEX, DATE_DIGITS_COUNT).toIntOrNull() ?: MIN_MONTH)
        .coerceIn(MIN_MONTH, maxDays)
    val formattedDate = LocalDate(year = yearInt, month = monthInt, day = dayInt)
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val finalDate = if (formattedDate > today) today else formattedDate
    return finalDate.toString()
}

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    FEBRUARY -> if (isLeapYear(year)) LEAP_FEB_DAYS else COMMON_FEB_DAYS
    APRIL, JUNE, SEPTEMBER, NOVEMBER -> SHORT_MONTH_DAYS
    else -> LONG_MONTH_DAYS
}

private fun isLeapYear(year: Int): Boolean =
    year % LEAP_DIVISOR == 0 && (year % CENTURY_DIVISOR != 0 || year % FOUR_CENTURY_DIVISOR == 0)

fun String.formatAndValidateWeight(): String {
    val parts = filter { it.isDigit() || it == '.' }.split(".")
    return when {
        parts.isEmpty() -> ""

        parts.size == 1 -> parts[0]

        else -> {
            val beforeDecimal = parts[0]
            val afterDecimal = parts.drop(1).joinToString("").take(MAX_WEIGHT_DECIMALS)
            if (afterDecimal.isEmpty()) beforeDecimal else "$beforeDecimal.$afterDecimal"
        }
    }
}

@OptIn(ExperimentalTime::class)
fun epochMillisToIsoDate(epochMillis: Long): String =
    Instant.fromEpochMilliseconds(epochMillis).toLocalDateTime(TimeZone.UTC).date.toString()

@OptIn(ExperimentalTime::class)
fun isoDateToEpochMillis(isoDate: String): Long? =
    runCatching { LocalDate.parse(isoDate.trim()).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds() }.getOrNull()

@OptIn(ExperimentalTime::class)
fun todayUtcEpochMillis(): Long = Clock.System.todayIn(TimeZone.UTC).atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()
