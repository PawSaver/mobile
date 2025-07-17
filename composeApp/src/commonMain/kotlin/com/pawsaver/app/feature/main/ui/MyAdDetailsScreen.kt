package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkRemove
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.ui.components.ThemedDialog
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.feature.main.ui.components.PetDetailsSection
import com.pawsaver.app.feature.main.ui.components.PetImage
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.adoption_details_add_bookmark
import com.pawsaver.app.resources.adoption_details_remove_bookmark
import com.pawsaver.app.resources.back_arrow
import com.pawsaver.app.resources.my_ad_details_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAdDetailsScreen(
    id: Int,
    onNavigateBack: () -> Unit,
    viewModel: AdoptionDetailsScreenViewModel = koinViewModel(),
) {
    val adoptionDetailsScreenState by viewModel.adoptionDetailsScreenState.collectAsStateWithLifecycle()
    val bookmarkState by viewModel.bookmarkState.collectAsStateWithLifecycle()
    var bookmarked by remember { mutableStateOf(false) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }
    val urlHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        viewModel.getAdoptionListing(id)
    }

    if (bookmarkState.isNotEmpty()) {
        ThemedDialog(bookmarkState) {
            viewModel.resetBookmarkState()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.my_ad_details_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_arrow),
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                },
                actions = {
                    if (bookmarked) {
                        IconButton(onClick = {
                            viewModel.unmark(id)
                            bookmarked = false
                        }) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkRemove,
                                contentDescription = stringResource(Res.string.adoption_details_remove_bookmark),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    } else {
                        IconButton(onClick = {
                            viewModel.bookmark(id)
                            bookmarked = true
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = stringResource(Res.string.adoption_details_add_bookmark),
                                tint = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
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
        when (val state = adoptionDetailsScreenState) {
            AdoptionDetailsScreenViewModel.AdoptionDetailsScreenState.Idle -> Unit
            AdoptionDetailsScreenViewModel.AdoptionDetailsScreenState.Loading -> Loading()
            is AdoptionDetailsScreenViewModel.AdoptionDetailsScreenState.Error -> {
                val error = state.error.message
                ThemedDialog(error)
            }

            is AdoptionDetailsScreenViewModel.AdoptionDetailsScreenState.Success -> {
                val pet = state.response
                bookmarked = pet.isBookmarked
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
                            pet.name,
                            pet.breed,
                            pet.type,
                            pet.gender,
                            pet.age,
                            pet.weight,
                            pet.description,
                            pet.listingDate,
                            pet.isVaccinated,
                        )

                        Spacer(modifier = Modifier.height(16.dp)) // Extra padding at bottom of content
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
                        Text("ADOPT ${pet.name.uppercase()}")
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
