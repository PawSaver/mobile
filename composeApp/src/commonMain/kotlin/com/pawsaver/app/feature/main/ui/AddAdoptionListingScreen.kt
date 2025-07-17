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
import com.pawsaver.app.core.utils.LoadingDialog
import com.pawsaver.app.core.utils.formatAndValidateDate
import com.pawsaver.app.core.utils.formatAndValidateWeight
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.Gender
import com.pawsaver.app.feature.main.ui.components.ImagePicker
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.add_adoption_listing_birthday
import com.pawsaver.app.resources.add_adoption_listing_breed
import com.pawsaver.app.resources.add_adoption_listing_description
import com.pawsaver.app.resources.add_adoption_listing_gender
import com.pawsaver.app.resources.add_adoption_listing_name
import com.pawsaver.app.resources.add_adoption_listing_not_vaccinated
import com.pawsaver.app.resources.add_adoption_listing_published
import com.pawsaver.app.resources.add_adoption_listing_submit
import com.pawsaver.app.resources.add_adoption_listing_title
import com.pawsaver.app.resources.add_adoption_listing_type
import com.pawsaver.app.resources.add_adoption_listing_vaccinated
import com.pawsaver.app.resources.add_adoption_listing_weight
import com.pawsaver.app.resources.back_arrow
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
fun AddAdoptionListingScreen(
    onNavigateBack: () -> Unit,
    viewModel: AddAdoptionListingScreenViewModel = koinViewModel()
) {
    val coroutineScope = rememberCoroutineScope()
    val addAdoptionListingScreenState by viewModel.addAdoptionListingScreenState.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf<AnimalType?>(null) }
    var breed by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf<Gender?>(null) }
    var birthDate by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var vaccinated by remember { mutableStateOf(false) }
    var image by remember { mutableStateOf<PlatformFile?>(null) }

    val species = when (val state = addAdoptionListingScreenState) {
        is AddAdoptionListingScreenViewModel.AddAdoptionListingScreenState.SuccessBreeds -> state.breeds
        else -> emptyList()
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
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.add_adoption_listing_title)) },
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
                    .verticalScroll(rememberScrollState()),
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
                    label = stringResource(Res.string.add_adoption_listing_name)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = type ?: AnimalType.DOG,
                    onValueChange = { type = it },
                    label = stringResource(Res.string.add_adoption_listing_type),
                    items = AnimalType.entries,
                    itemToString = { it.getPrettyName() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = breed,
                    onValueChange = {
                        breed = it
                    },
                    label = stringResource(Res.string.add_adoption_listing_breed),
                    items = species,
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = gender ?: Gender.MALE,
                    onValueChange = { gender = it },
                    label = stringResource(Res.string.add_adoption_listing_gender),
                    items = Gender.entries,
                    itemToString = { it.getPrettyName() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = birthDate,
                    onValueChange = { birthDate = it.formatAndValidateDate() },
                    label = stringResource(Res.string.add_adoption_listing_birthday),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = weight,
                    onValueChange = { weight = it.formatAndValidateWeight() },
                    label = stringResource(Res.string.add_adoption_listing_weight),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = stringResource(Res.string.add_adoption_listing_description),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(8.dp))

                ThemedDropdownField(
                    value = if (vaccinated) {
                        stringResource(Res.string.add_adoption_listing_vaccinated)
                    } else {
                        stringResource(Res.string.add_adoption_listing_not_vaccinated)
                    },
                    onValueChange = {
                        coroutineScope.launch {
                            vaccinated = it == getString(Res.string.add_adoption_listing_vaccinated)
                        }
                    },
                    label = stringResource(Res.string.add_adoption_listing_vaccinated),
                    items = listOf(
                        stringResource(Res.string.add_adoption_listing_vaccinated),
                        stringResource(Res.string.add_adoption_listing_not_vaccinated)
                    ),
                )

                DefaultSpacer()
            }

            HorizontalDivider(thickness = 1.dp)

            ThemedButton(
                text = stringResource(Res.string.add_adoption_listing_submit),
                onClick = {
                    viewModel.addAdoptionListing(
                        name,
                        type!!,
                        breed,
                        birthDate,
                        weight.toDouble(),
                        gender!!,
                        image,
                        description,
                        vaccinated
                    )
                },
                enabled = name.isNotBlank() && type != null && breed.isNotBlank() &&
                        gender != null && birthDate.isNotBlank() &&
                        weight.isNotBlank() && description.isNotBlank(),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        when (val state = addAdoptionListingScreenState) {
            AddAdoptionListingScreenViewModel.AddAdoptionListingScreenState.Idle -> Unit
            AddAdoptionListingScreenViewModel.AddAdoptionListingScreenState.Loading -> LoadingDialog()
            is AddAdoptionListingScreenViewModel.AddAdoptionListingScreenState.Error -> {
                ThemedDialog(state.error.message) {
                    viewModel.resetState()
                }
            }

            is AddAdoptionListingScreenViewModel.AddAdoptionListingScreenState.Success -> {
                ThemedDialog(stringResource(Res.string.add_adoption_listing_published)) {
                    onNavigateBack()
                    viewModel.resetState()
                }
            }

            is AddAdoptionListingScreenViewModel.AddAdoptionListingScreenState.SuccessBreeds -> Unit
        }
    }
}