package com.pawsaver.app.feature.main.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pawsaver.app.feature.main.data.LostListingsResponse
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.compose_multiplatform
import org.jetbrains.compose.resources.painterResource

@Composable
fun LostPetCard(
    listing: LostListingsResponse.Listing,
    onNavigateToDetailsScreen: () -> Unit
) {
    Card(
        modifier = Modifier
            .heightIn(min = 100.dp)
            .fillMaxWidth()
            .clickable {
                onNavigateToDetailsScreen()
            }
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh // Use a themed surface color for the card background
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp) // Fixed height for consistency
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest) // Themed placeholder background
            ) {
                AsyncImage(
                    model = listing.photoUrl, // Placeholder
                    contentDescription = "${listing.name} image",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(Res.drawable.compose_multiplatform), // Fallback
                    error = painterResource(Res.drawable.compose_multiplatform) // Fallback
                )
            }

            // Text Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp), // Padding between image and text
                verticalArrangement = Arrangement.spacedBy(4.dp) // Spacing between text elements
            ) {
                // Name
                Text(
                    text = listing.name,
                    style = MaterialTheme.typography.titleMedium, // Using Material Theme typography
                    color = MaterialTheme.colorScheme.onSurface // Themed text color
                )

                // Breed and Type
                Text(
                    text = "${listing.breed} (${listing.type})",
                    style = MaterialTheme.typography.bodyMedium, // Using Material Theme typography
                    color = MaterialTheme.colorScheme.onSurfaceVariant // Themed text color
                )

                listing.distance?.let {
                    // Distance
                    Text(
                        text = "Distance: $it",
                        style = MaterialTheme.typography.bodySmall, // Using Material Theme typography
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f) // Themed text color with transparency
                    )
                }

                listing.lastSeenDate?.let {
                    // Last Seen Date
                    Text(
                        text = "Last Seen: $it",
                        style = MaterialTheme.typography.bodySmall, // Using Material Theme typography
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f) // Themed text color with transparency
                    )
                }
            }
        }
    }
}