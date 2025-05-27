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
import androidx.compose.material3.Button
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.data.GpsPosition
import com.pawsaver.app.core.ui.components.MinimalDialog
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.feature.main.ui.components.LocationVisualizer
import com.pawsaver.app.feature.main.ui.components.PetDetailsSection
import com.pawsaver.app.feature.main.ui.components.PetImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostDetailsScreen(
    id: Int,
    onNavigateBack: () -> Unit,
    viewModel: LostDetailsScreenViewModel = koinViewModel(),
) {
    val lostDetailsScreenState by viewModel.lostDetailsScreenState.collectAsState()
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
                title = { Text("Pet Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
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
        when (lostDetailsScreenState) {
            LostDetailsScreenViewModel.LostDetailsScreenState.Idle -> Unit
            LostDetailsScreenViewModel.LostDetailsScreenState.Loading -> Loading()
            is LostDetailsScreenViewModel.LostDetailsScreenState.Error -> {
                val error =
                    (lostDetailsScreenState as LostDetailsScreenViewModel.LostDetailsScreenState.Error).error.message
                MinimalDialog(error)
            }

            is LostDetailsScreenViewModel.LostDetailsScreenState.Success -> {
                val pet =
                    (lostDetailsScreenState as LostDetailsScreenViewModel.LostDetailsScreenState.Success).response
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
                        Spacer(modifier = Modifier.height(16.dp)) // Padding above carousel

                        // Image Carousel
                        PetImage(pet.photoUrl)

                        Spacer(modifier = Modifier.height(16.dp))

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

                        Spacer(modifier = Modifier.height(16.dp)) // Extra padding at bottom of content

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
                            title = "Last seen location",
                        )
//                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Divider
                    HorizontalDivider(
                        thickness = 1.dp,
                    )

                    // Action Button (stuck to bottom, styled like sign-in button)
                    Button(
                        onClick = { showBottomSheet = true },
                        modifier =
                            Modifier
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .fillMaxWidth(),
                    ) {
                        Text("Contact Owner")
                    }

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
                                Text("Contact Info", style = MaterialTheme.typography.titleLarge)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Name: ${pet.contactInfo.fullName}")
                                Button(
                                    onClick = {
                                        urlHandler.openUri("mailto://${pet.contactInfo.email}")
                                    },
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "Email: ${pet.contactInfo.email}",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                Button(
                                    onClick = {
                                        urlHandler.openUri("tel://${pet.contactInfo.phone}")
                                    },
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "Dial: ${pet.contactInfo.phone}",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                }
                                if (pet.contactInfo.isShelter) {
                                    pet.contactInfo.address?.let {
                                        Text("Address: $it")
                                    }
                                    pet.contactInfo.website?.let {
                                        Text("Website: $it")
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
