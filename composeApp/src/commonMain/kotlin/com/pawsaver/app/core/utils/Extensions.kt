package com.pawsaver.app.core.utils

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pawsaver.app.core.data.ApiData
import dev.jordond.compass.Place
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@Composable
fun Modifier.inputFieldPaddings(isSupportingTextEnabled: Boolean = true): Modifier =
    this.padding(
        PaddingValues(
            start = 16.dp,
            top = 0.dp,
            end = 16.dp,
            bottom = if (isSupportingTextEnabled) 0.dp else 16.dp,
        ),
    )

fun ApiData.Error.checkFieldErrors(
    identifiers: Map<String, MutableState<String>>,
    showSnackbar: (message: String) -> Unit
) {
    var hasFieldError = false
    identifiers.forEach { (identifier, state) ->
        apiErrors.find { it.identifier == identifier }?.let { error ->
            state.value = error.message
            hasFieldError = true
        }
    }
    if (!hasFieldError) {
        val message = apiErrors.joinToString(", ") { it.message }
        showSnackbar.invoke(message)
    }
}

@Composable
fun Loading() = Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.Center
) {
    CircularProgressIndicator(
        modifier = Modifier.width(64.dp),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}

@Composable
fun LoadingDialog() = Dialog(
    onDismissRequest = {},
) {
    CircularProgressIndicator(
        modifier = Modifier.width(64.dp),
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}

@Composable
fun DefaultSpacer() = Spacer(modifier = Modifier.height(16.dp))

fun Place?.formattedAddress(): String {
    this?.let {
        return listOfNotNull(
            subThoroughfare,
            thoroughfare,
            subLocality,
            locality,
            subAdministrativeArea,
            administrativeArea,
            postalCode,
            country,
        ).joinToString(", ")
    }
    return ""
}

fun String.getInitials(): String =
    this
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

@OptIn(ExperimentalTime::class)
fun String.formatAndValidateDate(): String {
    val digits = this.filter { it.isDigit() }.take(8)
    if (digits.length < 8) return digits
    val year = digits.substring(0, 4)
    val month = digits.substring(4, 6)
    val day = digits.substring(6, 8)
    var formattedMonth = month.toIntOrNull() ?: 1
    var formattedDay = day.toIntOrNull() ?: 1

    if (formattedMonth > 12) formattedMonth = 12
    if (formattedMonth < 1) formattedMonth = 1

    val yearInt = year.toIntOrNull() ?: 2000
    val maxDays = when (formattedMonth) {
        2 -> if (yearInt % 4 == 0 && (yearInt % 100 != 0 || yearInt % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
    if (formattedDay > maxDays) formattedDay = maxDays
    if (formattedDay < 1) formattedDay = 1
    val formattedDate = LocalDate(
        year = yearInt,
        month = formattedMonth,
        day = formattedDay
    )
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    val finalDate = if (formattedDate > today) today else formattedDate

    return finalDate.toString()
}

fun String.formatAndValidateWeight() : String {
    val parts = this.filter { it.isDigit() || it == '.' }.split(".")
    return when {
        parts.isEmpty() -> ""
        parts.size == 1 -> parts[0]
        else -> {
            val beforeDecimal = parts[0]
            val afterDecimal = parts.drop(1).joinToString("").take(2)
            if (afterDecimal.isEmpty()) beforeDecimal else "$beforeDecimal.$afterDecimal"
        }
    }
}

@Composable
expect fun calculateWindowSizeClass(): WindowSizeClass