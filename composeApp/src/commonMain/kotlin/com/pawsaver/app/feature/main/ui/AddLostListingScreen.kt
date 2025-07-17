package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.ui.components.ThemedButton
import com.pawsaver.app.core.ui.components.ThemedDialog
import com.pawsaver.app.core.ui.components.ThemedDropdownField
import com.pawsaver.app.core.ui.components.ThemedInputField
import com.pawsaver.app.core.utils.DefaultSpacer
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.formatAndValidateDate
import com.pawsaver.app.core.utils.formatAndValidateWeight
import com.pawsaver.app.core.utils.formattedAddress
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.Gender
import com.pawsaver.app.feature.main.ui.components.ImagePicker
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.add_lost_listing_birthday
import com.pawsaver.app.resources.add_lost_listing_breed
import com.pawsaver.app.resources.add_lost_listing_description
import com.pawsaver.app.resources.add_lost_listing_gender
import com.pawsaver.app.resources.add_lost_listing_last_seen_location
import com.pawsaver.app.resources.add_lost_listing_last_select_location
import com.pawsaver.app.resources.add_lost_listing_name
import com.pawsaver.app.resources.add_lost_listing_not_vaccinated
import com.pawsaver.app.resources.add_lost_listing_published
import com.pawsaver.app.resources.add_lost_listing_submit
import com.pawsaver.app.resources.add_lost_listing_title
import com.pawsaver.app.resources.add_lost_listing_type
import com.pawsaver.app.resources.add_lost_listing_vaccinated
import com.pawsaver.app.resources.add_lost_listing_weight
import com.pawsaver.app.resources.back_arrow
import dev.jordond.compass.geocoder.Geocoder
import dev.jordond.compass.geocoder.mobile
import dev.jordond.compass.geocoder.placeOrNull
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLostListingScreen(
    latitude: Double?,
    longitude: Double?,
    onNavigateBack: () -> Unit,
    onNavigateToLocationPicker: () -> Unit,
    viewModel: AddLostListingScreenViewModel = koinViewModel()
) {
    val addLostListingScreenState by viewModel.addLostListingScreenState.collectAsStateWithLifecycle()
    val geocoder = Geocoder.mobile()
    val coroutineScope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf<AnimalType?>(null) }
    var breed by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf<Gender?>(null) }
    var birthDate by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var vaccinated by remember { mutableStateOf(false) }
    var lastSeenDate by remember { mutableStateOf("") }
    var lastSeenAddress by remember { mutableStateOf("") }
    var image by remember { mutableStateOf<PlatformFile?>(null) }

    val species = when(val state = addLostListingScreenState) {
        is AddLostListingScreenViewModel.AddLostListingScreenState.SuccessBreeds -> state.breeds
        else -> emptyList()
    }


    coroutineScope.launch {
        if (latitude != null && longitude != null) {
            lastSeenAddress = geocoder.placeOrNull(latitude, longitude).formattedAddress()
        }
    }

    LaunchedEffect(type) {
        breed = ""
        if (type != null) {
            viewModel.getSpecies(type!!)
        } else {
            viewModel.resetState()
        }
    }

    val launcher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.Single
    ) { attachedImage ->
        image = attachedImage
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.add_lost_listing_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.back_arrow),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                DefaultSpacer()

                ImagePicker(
                    image = image,
                    onAddImage = { launcher.launch() },
                    onRemoveImage = { image = null }
                )

                DefaultSpacer()

                ThemedInputField(
                    value = name,
                    onValueChange = { name = it },
                    label = stringResource(Res.string.add_lost_listing_name)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = type ?: AnimalType.DOG,
                    onValueChange = { type = it },
                    label = stringResource(Res.string.add_lost_listing_type),
                    items = AnimalType.entries,
                    itemToString = { it.getPrettyName() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = breed,
                    onValueChange = {
                        breed = it
                    },
                    label = stringResource(Res.string.add_lost_listing_breed),
                    items = species,
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = gender ?: Gender.MALE,
                    onValueChange = { gender = it },
                    label = stringResource(Res.string.add_lost_listing_gender),
                    items = Gender.entries,
                    itemToString = { it.getPrettyName() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = birthDate,
                    onValueChange = { birthDate = it.formatAndValidateDate() },
                    label = stringResource(Res.string.add_lost_listing_birthday),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = weight,
                    onValueChange = { weight = it.formatAndValidateWeight() },
                    label = stringResource(Res.string.add_lost_listing_weight),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = lastSeenDate,
                    onValueChange = { lastSeenDate = it.formatAndValidateDate() },
                    label = stringResource(Res.string.add_lost_listing_description),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = lastSeenAddress,
                    onValueChange = {  },
                    label = stringResource(Res.string.add_lost_listing_last_seen_location),
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            onNavigateToLocationPicker.invoke()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = stringResource(Res.string.add_lost_listing_last_select_location),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = stringResource(Res.string.add_lost_listing_description),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = if (vaccinated) {
                        stringResource(Res.string.add_lost_listing_vaccinated)
                    } else {
                        stringResource(Res.string.add_lost_listing_not_vaccinated)
                    },
                    onValueChange = {
                        coroutineScope.launch {
                            vaccinated = it == getString(Res.string.add_lost_listing_vaccinated)
                        }
                    },
                    label = stringResource(Res.string.add_lost_listing_vaccinated),
                    items = listOf(
                        stringResource(Res.string.add_lost_listing_vaccinated),
                        stringResource(Res.string.add_lost_listing_not_vaccinated)
                    ),
                )

                DefaultSpacer()
            }

            HorizontalDivider(thickness = 1.dp)

            ThemedButton(
                text = stringResource(Res.string.add_lost_listing_submit),
                onClick = {
                    viewModel.addLostListing(
                        name = name,
                        type = type!!,
                        breed = breed,
                        birthDate = birthDate,
                        weight = weight.toDoubleOrNull() ?: 0.0,
                        gender = gender!!,
                        photo = image,
                        description = description,
                        isVaccinated = vaccinated,
                        lastSeenLocation = Pair(latitude.toString(), longitude.toString()),
                        lastSeenDate = lastSeenDate
                    )
                },
                enabled = name.isNotBlank() && type != null && breed.isNotBlank() &&
                        gender != null && birthDate.isNotBlank() &&
                        weight.isNotBlank() && description.isNotBlank(),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        when (val state = addLostListingScreenState) {
            AddLostListingScreenViewModel.AddLostListingScreenState.Idle -> Unit
            AddLostListingScreenViewModel.AddLostListingScreenState.Loading -> Loading()
            is AddLostListingScreenViewModel.AddLostListingScreenState.Error -> {
                ThemedDialog(state.error.message) {
                    viewModel.resetState()
                }
            }

            is AddLostListingScreenViewModel.AddLostListingScreenState.Success -> {
                ThemedDialog(stringResource(Res.string.add_lost_listing_published)) {
                    onNavigateBack()
                    viewModel.resetState()
                }
            }

            is AddLostListingScreenViewModel.AddLostListingScreenState.SuccessBreeds -> Unit
        }
    }
}