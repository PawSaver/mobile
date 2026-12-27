package com.pawsaver.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_age_year
import com.pawsaver.app.ui.resources.core_age_years
import com.pawsaver.app.ui.resources.core_distance_km
import com.pawsaver.app.ui.resources.core_last_seen
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ComponentPreview
import org.jetbrains.compose.resources.stringResource

private const val MAX_CARD_DESC_LINES = 2
private const val KM_DECIMALS_SCALE = 10.0
private const val OVERLAY_BADGE_ALPHA = 0.92f
private const val PREVIEW_AGE = 3

@Composable
fun AdoptionPetCard(listing: AdoptionListing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = AppSpacing.md
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AppPetImage(
                photoUrl = listing.photoUrl,
                contentDescription = "${listing.name}, ${listing.breed}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppLayout.CardImageHeight)
            )
            AppStatusBadge(
                label = listing.type.prettyName(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(AppSpacing.sm),
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = OVERLAY_BADGE_ALPHA),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(AppSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = listing.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            AppStatusBadge(
                label = formatAgeLabel(listing.age.toString()),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(modifier = Modifier.height(AppSpacing.xxs))
        Text(
            text = listing.breed,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (listing.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(AppSpacing.xs))
            Text(
                text = listing.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = MAX_CARD_DESC_LINES,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LostPetCard(listing: LostListing, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = AppSpacing.md
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            AppPetImage(
                photoUrl = listing.photoUrl,
                contentDescription = "${listing.name}, ${listing.breed}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppLayout.LostCardImageHeight)
            )
            listing.distanceKm?.let { km ->
                val formatted = formatKm(km)
                AppStatusBadge(
                    label = stringResource(Res.string.core_distance_km, formatted),
                    icon = Icons.Rounded.NearMe,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(AppSpacing.sm),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.height(AppSpacing.md))
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            Text(
                text = listing.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${listing.breed} · ${listing.type.prettyName()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            listing.lastSeenDate?.let { date ->
                Spacer(modifier = Modifier.height(AppSpacing.xs))
                AppStatusBadge(
                    label = stringResource(Res.string.core_last_seen, date.substringBefore("T")),
                    icon = Icons.Rounded.CalendarToday,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
internal fun formatAgeLabel(age: String): String = stringResource(
    if (age == "1") Res.string.core_age_year else Res.string.core_age_years,
    age
)

private fun formatKm(value: Double): String {
    val rounded = kotlin.math.round(value * KM_DECIMALS_SCALE) / KM_DECIMALS_SCALE
    return rounded.toString()
}

@Preview
@Composable
private fun AdoptionPetCardPreview() {
    ComponentPreview {
        AdoptionPetCard(
            listing = AdoptionListing(
                id = 1,
                name = "Luna",
                age = PREVIEW_AGE,
                type = AnimalType.DOG,
                breed = "Golden Retriever",
                description = "Gentle, leash-trained companion looking for a calm family.",
                photoUrl = null
            ),
            onClick = {}
        )
    }
}
