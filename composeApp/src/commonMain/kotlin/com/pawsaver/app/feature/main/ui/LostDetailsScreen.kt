package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.data.GpsPosition
import com.pawsaver.app.core.ui.components.ThemedButton
import com.pawsaver.app.core.ui.components.ThemedDialog
import com.pawsaver.app.core.utils.DefaultSpacer
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.feature.main.ui.components.LocationVisualizer
import com.pawsaver.app.feature.main.ui.components.PetDetailsSection
import com.pawsaver.app.feature.main.ui.components.PetImage
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.back_arrow
import com.pawsaver.app.resources.lost_details_contact_address
import com.pawsaver.app.resources.lost_details_contact_dial
import com.pawsaver.app.resources.lost_details_contact_email
import com.pawsaver.app.resources.lost_details_contact_info
import com.pawsaver.app.resources.lost_details_contact_name
import com.pawsaver.app.resources.lost_details_contact_owner
import com.pawsaver.app.resources.lost_details_contact_website
import com.pawsaver.app.resources.lost_details_location
import com.pawsaver.app.resources.lost_details_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostDetailsScreen(
    id: Int,
    onNavigateBack: () -> Unit,
    viewModel: LostDetailsScreenViewModel = koinViewModel(),
) {
    val lostDetailsScreenState by viewModel.lostDetailsScreenState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    val urlHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        viewModel.getLostListing(id)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.lost_details_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_arrow),
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
            )
        },
    ) { paddingValues ->
        when (val state = lostDetailsScreenState) {
            LostDetailsScreenViewModel.LostDetailsScreenState.Idle -> Unit
            LostDetailsScreenViewModel.LostDetailsScreenState.Loading -> Loading()
            is LostDetailsScreenViewModel.LostDetailsScreenState.Error -> {
                ThemedDialog(state.error.message) {
                    viewModel.resetState()
                }
            }

            is LostDetailsScreenViewModel.LostDetailsScreenState.Success -> {
                val pet = state.response
                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .background(MaterialTheme.colorScheme.background),
                ) {
                    // Main content with weight to push button to bottom
                    Column(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .verticalScroll(rememberScrollState()), // Make content scrollable
                    ) {
                        DefaultSpacer()

                        // Image Carousel
                        PetImage(pet.photoUrl)

                        DefaultSpacer()

                        // Pet Details
                        PetDetailsSection(
                            name = pet.name,
                            breed = pet.breed,
                            type = pet.type,
                            gender = pet.gender,
                            age = pet.age,
                            weight = pet.weight,
                            description = pet.description,
                            listingDate = pet.listingDate,
                            isVaccinated = pet.isVaccinated,
                            distanceInKm = pet.distanceInKm,
                            lastSeenDate = pet.lastSeenDate,
                        )

                        DefaultSpacer()

//                        if (pet.latitude != null && pet.longitude != null) {
                        val locationShape = RoundedCornerShape(10.dp)
                        LocationVisualizer(
                            Modifier
                                .clip(locationShape)
                                .border(1.dp, Color.Gray, locationShape)
                                .fillMaxWidth()
                                .height(200.dp),
                            gps =
                                GpsPosition(
                                    latitude = 40.7128,
                                    longitude = -74.0060,
//                                    latitude = pet.latitude.toDouble(),
//                                    longitude = pet.longitude.toDouble()
                                ),
                            title = stringResource(Res.string.lost_details_location),
                        )
//                        }

                        DefaultSpacer()
                    }

                    // Divider
                    HorizontalDivider(
                        thickness = 1.dp,
                    )

                    // Action Button (stuck to bottom, styled like sign-in button)
                    ThemedButton(
                        text = stringResource(Res.string.lost_details_contact_owner),
                        onClick = { showBottomSheet = true },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )

                    if (showBottomSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showBottomSheet = false },
                            sheetState = sheetState,
                        ) {
                            Column(
                                modifier =
                                    Modifier
                                        .padding(16.dp)
                                        .fillMaxWidth(),
                            ) {
                                Text(
                                    stringResource(Res.string.lost_details_contact_info),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(stringResource(Res.string.lost_details_contact_name, pet.contactInfo.fullName))
                                ThemedButton(
                                    text = stringResource(Res.string.lost_details_contact_email,pet.contactInfo.email ),
                                    onClick = { urlHandler.openUri("mailto://${pet.contactInfo.email}") },
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                ThemedButton(
                                    text = stringResource(Res.string.lost_details_contact_dial,pet.contactInfo.phone ),
                                    onClick = { urlHandler.openUri("tel://${pet.contactInfo.phone}") },
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                if (pet.contactInfo.isShelter) {
                                    pet.contactInfo.address?.let {
                                        Text(
                                            stringResource(
                                                Res.string.lost_details_contact_address,
                                                it
                                            )
                                        )
                                    }
                                    pet.contactInfo.website?.let {
                                        Text(
                                            stringResource(
                                                Res.string.lost_details_contact_website,
                                                it
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
