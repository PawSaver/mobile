package com.pawsaver.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.pawsaver.app.ui.theme.input

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AppDropdownField(
    value: T,
    onValueChange: (T) -> Unit,
    label: String,
    items: List<T>,
    modifier: Modifier = Modifier,
    itemToString: (T) -> String = { it.toString() },
    editable: Boolean = false,
    onTextChange: ((String) -> Unit)? = null,
    textValue: String = itemToString(value),
    errorMessage: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        val anchorType = if (editable) {
            ExposedDropdownMenuAnchorType.PrimaryEditable
        } else {
            ExposedDropdownMenuAnchorType.PrimaryNotEditable
        }
        OutlinedTextField(
            value = textValue,
            onValueChange = { updated ->
                if (editable) {
                    onTextChange?.invoke(updated)
                    expanded = true
                }
            },
            modifier = Modifier
                .menuAnchor(anchorType)
                .fillMaxWidth(),
            label = { Text(text = label) },
            readOnly = !editable,
            isError = !errorMessage.isNullOrBlank(),
            supportingText = errorMessage?.let { msg -> { Text(text = msg) } },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            shape = MaterialTheme.shapes.input,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        ExposedDropdownMenu(
            expanded = expanded && items.isNotEmpty(),
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { option ->
                DropdownMenuItem(
                    text = { Text(text = itemToString(option)) },
                    onClick = {
                        onValueChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
