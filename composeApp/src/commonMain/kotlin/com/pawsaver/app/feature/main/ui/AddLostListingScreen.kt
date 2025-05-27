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
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.ui.components.MinimalDialog
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.formattedAddress
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.Gender
import com.pawsaver.app.feature.main.ui.components.ImagePicker
import dev.jordond.compass.geocoder.Geocoder
import dev.jordond.compass.geocoder.mobile
import dev.jordond.compass.geocoder.placeOrNull
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLostListingScreen(
    latitude: Double?,
    longitude: Double?,
    onNavigateBack: () -> Unit,
    onNavigateToLocationPicker: () -> Unit,
    viewModel: AddLostListingScreenViewModel = koinViewModel()
) {
    val addLostListingScreenState by viewModel.addLostListingScreenState.collectAsState()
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

    coroutineScope.launch {
        if (latitude != null && longitude != null) {
            lastSeenAddress = geocoder.placeOrNull(latitude, longitude).formattedAddress()
        }
    }

    // State for breeds dropdown (aligned with HomeScreen)
    var breedExpanded by remember { mutableStateOf(false) }
    var breedText by remember { mutableStateOf(breed) }
    val breeds by viewModel.breeds.collectAsState()
    val isFetchingBreeds by viewModel.isFetchingBreeds.collectAsState()
    val breedFetchError by viewModel.breedFetchError.collectAsState()

    // Fetch breeds when type changes
    LaunchedEffect(type) {
        if (type != null) {
            viewModel.getSpecies(type!!)
        } else {
            viewModel.resetState()
            breed = ""
            breedText = ""
        }
    }

    // Handle breed fetch errors
    LaunchedEffect(breedFetchError) {
        breedFetchError?.let { }
    }

    val launcher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        mode = FileKitMode.Single
    ) { attachedImage ->
        image = attachedImage
    }

    // Dropdown setups
    var typeExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }
    var vaccinatedExpanded by remember { mutableStateOf(false) }
    val typeOptions = AnimalType.entries.toTypedArray()
    val genderOptions = Gender.entries.toTypedArray()

    // Filter breeds based on user input
    val filteredBreeds = breeds.filter {
        it.contains(breedText, ignoreCase = true)
    }

    // Date formatting and validation (used for both birthDate and lastSeenDate)
    fun formatAndValidateDate(input: String): String {
        val digits = input.filter { it.isDigit() }.take(8)
        if (digits.length < 8) return digits

        val year = digits.substring(0, 4)
        val month = digits.substring(4, 6)
        val day = digits.substring(6, 8)
        var formattedMonth = month.toIntOrNull() ?: 1
        var formattedDay = day.toIntOrNull() ?: 1

        if (formattedMonth > 12) formattedMonth = 12
        if (formattedMonth < 1) formattedMonth = 1

        val yearInt = year.toIntOrNull() ?: 2000
        val maxDays = when (formattedMonth) {
            2 -> if (yearInt % 4 == 0 && (yearInt % 100 != 0 || yearInt % 400 == 0)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }
        if (formattedDay > maxDays) formattedDay = maxDays
        if (formattedDay < 1) formattedDay = 1

        val formattedDate = LocalDate(
            year = yearInt,
            monthNumber = formattedMonth,
            dayOfMonth = formattedDay
        )
        val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
        val finalDate = if (formattedDate > today) today else formattedDate

        return finalDate.toString()
    }

    // Weight formatting and validation
    fun formatAndValidateWeight(input: String): String {
        val parts = input.filter { it.isDigit() || it == '.' }.split(".")
        return when {
            parts.isEmpty() -> ""
            parts.size == 1 -> parts[0]
            else -> {
                val beforeDecimal = parts[0]
                val afterDecimal = parts.drop(1).joinToString("").take(2)
                if (afterDecimal.isEmpty()) beforeDecimal else "$beforeDecimal.$afterDecimal"
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Add Animal Listing") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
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
                Spacer(modifier = Modifier.height(16.dp))

                ImagePicker(
                    image = image,
                    onAddImage = { launcher.launch() },
                    onRemoveImage = { image = null }
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Type Dropdown
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = !typeExpanded }
                ) {
                    OutlinedTextField(
                        value = type?.name?.replaceFirstChar { it.titlecase() } ?: "",
                        onValueChange = { },
                        label = { Text("Type") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded)
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        typeOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name.replaceFirstChar { it.titlecase() }) },
                                onClick = {
                                    type = option
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Breed Dropdown (aligned with HomeScreen)
                ExposedDropdownMenuBox(
                    expanded = breedExpanded,
                    onExpandedChange = { breedExpanded = !breedExpanded }
                ) {
                    OutlinedTextField(
                        value = breedText,
                        onValueChange = {
                            breedText = it
                            breedExpanded = true
                        },
                        label = { Text("Breed") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryEditable),
                        enabled = type != null && !isFetchingBreeds && breedFetchError == null,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = breedExpanded)
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = breedExpanded && filteredBreeds.isNotEmpty(),
                        onDismissRequest = { breedExpanded = false }
                    ) {
                        filteredBreeds.forEach { breedOption ->
                            DropdownMenuItem(
                                text = { Text(breedOption) },
                                onClick = {
                                    breed = breedOption
                                    breedText = breedOption
                                    breedExpanded = false
                                }
                            )
                        }
                    }
                }

                // Show loading or error state for breeds
                if (type != null) {
                    if (isFetchingBreeds) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Loading breeds...", style = MaterialTheme.typography.bodySmall)
                    } else if (breedFetchError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Error: $breedFetchError",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else if (breeds.isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No breeds available",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Gender Dropdown
                ExposedDropdownMenuBox(
                    expanded = genderExpanded,
                    onExpandedChange = { genderExpanded = !genderExpanded }
                ) {
                    OutlinedTextField(
                        value = gender?.name?.replaceFirstChar { it.titlecase() } ?: "",
                        onValueChange = { },
                        label = { Text("Gender") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded)
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false }
                    ) {
                        genderOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name.replaceFirstChar { it.titlecase() }) },
                                onClick = {
                                    gender = option
                                    genderExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { newValue ->
                        birthDate = formatAndValidateDate(newValue)
                    },
                    label = { Text("Birth Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = weight,
                    onValueChange = { newValue ->
                        weight = formatAndValidateWeight(newValue)
                    },
                    label = { Text("Weight (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = lastSeenDate,
                    onValueChange = { newValue ->
                        lastSeenDate = formatAndValidateDate(newValue)
                    },
                    label = { Text("Last Seen Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = lastSeenAddress,
                    onValueChange = { }, // No-op to prevent manual edits
                    label = { Text("Last Seen Location") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    trailingIcon = {
                        IconButton(onClick = {
                            onNavigateToLocationPicker.invoke()
                        }) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Select Location",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Vaccinated Dropdown
                ExposedDropdownMenuBox(
                    expanded = vaccinatedExpanded,
                    onExpandedChange = { vaccinatedExpanded = !vaccinatedExpanded }
                ) {
                    OutlinedTextField(
                        value = if (vaccinated) "Vaccinated" else "Not vaccinated",
                        onValueChange = { },
                        label = { Text("Vaccinated") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = vaccinatedExpanded)
                        }
                    )
                    ExposedDropdownMenu(
                        expanded = vaccinatedExpanded,
                        onDismissRequest = { vaccinatedExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Vaccinated") },
                            onClick = {
                                vaccinated = true
                                vaccinatedExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Not vaccinated") },
                            onClick = {
                                vaccinated = false
                                vaccinatedExpanded = false
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            HorizontalDivider(thickness = 1.dp)

            Button(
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
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .fillMaxWidth(),
                enabled = name.isNotBlank() && type != null && breed.isNotBlank() &&
                        gender != null && birthDate.isNotBlank() &&
                        weight.isNotBlank() && description.isNotBlank()
            ) {
                Text("SUBMIT LISTING")
            }
        }

        when (addLostListingScreenState) {
            AddLostListingScreenViewModel.AddLostListingScreenState.Idle -> Unit
            AddLostListingScreenViewModel.AddLostListingScreenState.Loading -> Loading()
            is AddLostListingScreenViewModel.AddLostListingScreenState.Error -> {
                val error =
                    (addLostListingScreenState as AddLostListingScreenViewModel.AddLostListingScreenState.Error).error.message
                MinimalDialog(error)
            }

            is AddLostListingScreenViewModel.AddLostListingScreenState.Success -> {
                MinimalDialog("Report added successfully.") {
                    onNavigateBack()
                    viewModel.resetState()
                }
            }
        }
    }
}