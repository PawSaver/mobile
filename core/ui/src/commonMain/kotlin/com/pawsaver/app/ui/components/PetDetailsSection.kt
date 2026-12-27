package com.pawsaver.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.Gender
import com.pawsaver.app.ui.resources.Res
import com.pawsaver.app.ui.resources.core_age
import com.pawsaver.app.ui.resources.core_description
import com.pawsaver.app.ui.resources.core_distance_km
import com.pawsaver.app.ui.resources.core_gender
import com.pawsaver.app.ui.resources.core_last_seen
import com.pawsaver.app.ui.resources.core_listing_date
import com.pawsaver.app.ui.resources.core_not_vaccinated
import com.pawsaver.app.ui.resources.core_vaccinated
import com.pawsaver.app.ui.resources.core_weight
import com.pawsaver.app.ui.resources.core_weight_kg
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun PetDetailsSection(
    name: String,
    breed: String,
    type: AnimalType,
    gender: Gender,
    age: String,
    weight: Double,
    description: String,
    listingDate: String,
    isVaccinated: Boolean,
    modifier: Modifier = Modifier,
    distanceInKm: Double? = null,
    lastSeenDate: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
            Text(
                text = name,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "$breed · ${type.prettyName()}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppStatusBadge(
                label = stringResource(
                    if (isVaccinated) Res.string.core_vaccinated else Res.string.core_not_vaccinated
                ),
                icon = if (isVaccinated) Icons.Rounded.CheckCircle else Icons.Rounded.Schedule,
                containerColor = if (isVaccinated) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = if (isVaccinated) {
                    MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            distanceInKm?.let { km ->
                AppStatusBadge(
                    label = stringResource(Res.string.core_distance_km, km.toString()),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            PetStatTile(
                label = stringResource(Res.string.core_gender),
                value = gender.prettyName(),
                modifier = Modifier.weight(1f)
            )
            PetStatTile(
                label = stringResource(Res.string.core_age),
                value = formatAgeLabel(age),
                modifier = Modifier.weight(1f)
            )
            PetStatTile(
                label = stringResource(Res.string.core_weight),
                value = stringResource(Res.string.core_weight_kg, weight.toString()),
                modifier = Modifier.weight(1f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            Text(
                text = stringResource(Res.string.core_description),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(AppSpacing.xs))
        Text(
            text = stringResource(Res.string.core_listing_date, listingDate.substringBefore("T")),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        lastSeenDate?.let { date ->
            Text(
                text = stringResource(Res.string.core_last_seen, date.substringBefore("T")),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun PetStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
