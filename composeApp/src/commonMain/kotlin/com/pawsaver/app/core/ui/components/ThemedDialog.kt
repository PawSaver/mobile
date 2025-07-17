package com.pawsaver.app.core.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

@Composable
fun ThemedDialog(
    dialogText: String,
    onDismissRequest: () -> Unit = {},
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp) // Fixed height for consistency, adjust as needed
                .padding(16.dp),
            shape = RoundedCornerShape(12.dp), // Matching the playful rounded corners
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface, // Use surface color for dialog background
                contentColor = MaterialTheme.colorScheme.onSurface // Use onSurface for text color
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp) // Add some elevation for visual depth
        ) {
            Text(
                text = dialogText,
                modifier = Modifier
                    .fillMaxSize()
                    .wrapContentSize(Alignment.Center)
                    .padding(8.dp), // Center the text within the card
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge, // Use a suitable typography style for dialog text
                color = MaterialTheme.colorScheme.onSurface // Ensure text color matches theme
            )
        }
    }
}