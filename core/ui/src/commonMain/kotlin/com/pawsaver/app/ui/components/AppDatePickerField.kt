package com.pawsaver.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.pawsaver.app.common.utils.epochMillisToIsoDate
import com.pawsaver.app.common.utils.isoDateToEpochMillis
import com.pawsaver.app.common.utils.todayUtcEpochMillis
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_cancel
import com.pawsaver.app.ui.resources.core_ok
import com.pawsaver.app.ui.resources.core_select_date
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerField(
    value: String,
    onDateSelected: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    maxDateUtcMillis: Long = todayUtcEpochMillis()
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        AppTextInput(
            value = value,
            onValueChange = {},
            label = label,
            placeholder = stringResource(Res.string.core_select_date),
            readOnly = true,
            errorMessage = errorMessage,
            trailingIcon = {
                Icon(
                    imageVector = Icons.Rounded.CalendarToday,
                    contentDescription = stringResource(Res.string.core_select_date)
                )
            }
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable(role = Role.Button, onClick = { showPicker = true })
        )
    }

    if (showPicker) {
        val initialMillis = remember(value) { isoDateToEpochMillis(value) }
        val selectableDates = remember(maxDateUtcMillis) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= maxDateUtcMillis
            }
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = selectableDates
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                AppButton(
                    text = stringResource(Res.string.core_ok),
                    fullWidth = false,
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateSelected(epochMillisToIsoDate(millis))
                        }
                        showPicker = false
                    }
                )
            },
            dismissButton = {
                AppTextButton(
                    text = stringResource(Res.string.core_cancel),
                    onClick = { showPicker = false }
                )
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
