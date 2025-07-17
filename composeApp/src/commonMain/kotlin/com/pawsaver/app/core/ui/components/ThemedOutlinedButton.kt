package com.pawsaver.app.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ThemedOutlinedButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp), // Matching the playful rounded corners of other themed components
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary, // Text color for the outlined button
            containerColor = MaterialTheme.colorScheme.surface, // Background color is typically transparent or surface for outlined
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f), // Disabled text color
            disabledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.12f) // Disabled background color
        ),
        border = if (enabled) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
        }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium // Using a suitable typography style for button text
        )
    }
}