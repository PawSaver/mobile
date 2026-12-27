package com.pawsaver.app.lost.ui.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.pawsaver.app.data.model.GpsPosition
import com.pawsaver.app.lost.resources.Res
import com.pawsaver.app.lost.resources.lost_contact_owner
import com.pawsaver.app.lost.resources.lost_contact_title
import com.pawsaver.app.lost.resources.lost_details_title
import com.pawsaver.app.lost.resources.lost_last_seen_location
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.AppErrorState
import com.pawsaver.app.ui.components.AppPetImage
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.ContactInfoBottomSheet
import com.pawsaver.app.ui.components.LocationVisualizer
import com.pawsaver.app.ui.components.PetDetailsSection
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.theme.media
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LostDetailsScreen(id: Int, viewState: LostDetailsViewModel.ViewState) {
    LaunchedEffect(id) {
        viewState.onAction(LostDetailsViewModel.Action.Load(id))
    }

    val detail = viewState.detail
    val screenError = viewState.screenError
    AppScaffold(
        title = stringResource(Res.string.lost_details_title),
        onNavigateBack = { viewState.onAction(LostDetailsViewModel.Action.NavigateBack) }
    ) { padding ->
        when {
            viewState.isScreenLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                AppCircularLoader()
            }

            screenError != null -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                AppErrorState(
                    message = screenError,
                    onRetry = { viewState.onAction(LostDetailsViewModel.Action.Retry) }
                )
            }

            detail != null -> {
                val lat = detail.latitude
                val lon = detail.longitude
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)
                ) {
                    AppPetImage(
                        photoUrl = detail.photoUrl,
                        contentDescription = "${detail.name}, ${detail.breed}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AppLayout.HeroImageHeight)
                    )
                    PetDetailsSection(
                        name = detail.name,
                        breed = detail.breed,
                        type = detail.type,
                        gender = detail.gender,
                        age = detail.age,
                        weight = detail.weight,
                        description = detail.description,
                        listingDate = detail.listingDate,
                        isVaccinated = detail.isVaccinated,
                        distanceInKm = detail.distanceKm,
                        lastSeenDate = detail.lastSeenDate
                    )
                    if (lat != null && lon != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                            Text(
                                text = stringResource(Res.string.lost_last_seen_location),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LocationVisualizer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(AppLayout.MapPreviewHeight)
                                    .clip(MaterialTheme.shapes.media),
                                gps = GpsPosition(latitude = lat, longitude = lon),
                                title = detail.name
                            )
                        }
                    }
                    AppButton(
                        text = stringResource(Res.string.lost_contact_owner),
                        onClick = { viewState.onAction(LostDetailsViewModel.Action.ShowContactSheet) },
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                    Spacer(modifier = Modifier.height(AppSpacing.md))
                }
                if (viewState.showContactSheet) {
                    ContactInfoBottomSheet(
                        title = stringResource(Res.string.lost_contact_title),
                        contact = detail.contactInfo,
                        onDismiss = { viewState.onAction(LostDetailsViewModel.Action.HideContactSheet) }
                    )
                }
            }
        }
    }
}
