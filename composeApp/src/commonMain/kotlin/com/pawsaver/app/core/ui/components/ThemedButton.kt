package com.pawsaver.app.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.ui.PawSaverTheme
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun ThemedButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp), // Matching the playful rounded corners of the input field
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary, // Primary color for the button background
            contentColor = MaterialTheme.colorScheme.onPrimary, // Text color on the primary background
            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), // Disabled background color
            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f) // Disabled text color
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium // Using a suitable typography style for button text
        )
    }
}

@Preview
@Composable
fun ThemedButtonPreview() {
    PawSaverTheme {
        Column {
            ThemedButton("Button Text", {})
            ThemedButton("Button Text", {}, enabled = false)
        }
    }
}
