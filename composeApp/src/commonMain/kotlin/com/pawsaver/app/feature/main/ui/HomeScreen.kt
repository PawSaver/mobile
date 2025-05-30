package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.LoadingV2
import com.pawsaver.app.core.utils.calculateWindowSizeClass
import com.pawsaver.app.core.utils.getStringArrayBlocking
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.Gender
import com.pawsaver.app.feature.main.ui.components.AdoptionPetCard
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.age
import pawsaver.composeapp.generated.resources.age_selected
import pawsaver.composeapp.generated.resources.age_title
import pawsaver.composeapp.generated.resources.apply
import pawsaver.composeapp.generated.resources.breed
import pawsaver.composeapp.generated.resources.breed_hint
import pawsaver.composeapp.generated.resources.breed_title
import pawsaver.composeapp.generated.resources.cancel
import pawsaver.composeapp.generated.resources.clear_search
import pawsaver.composeapp.generated.resources.gender
import pawsaver.composeapp.generated.resources.gender_title
import pawsaver.composeapp.generated.resources.genders
import pawsaver.composeapp.generated.resources.no_pets
import pawsaver.composeapp.generated.resources.no_pets_filter
import pawsaver.composeapp.generated.resources.search
import pawsaver.composeapp.generated.resources.search_icon
import pawsaver.composeapp.generated.resources.type
import pawsaver.composeapp.generated.resources.type_title
import pawsaver.composeapp.generated.resources.types
import pawsaver.composeapp.generated.resources.weight
import pawsaver.composeapp.generated.resources.weight_selected
import pawsaver.composeapp.generated.resources.weight_title

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToDetailsScreen: (id: Int) -> Unit,
    errorHandler: (String, resetState: (() -> Unit)?) -> Unit,
    viewModel: HomeScreenViewModel = koinViewModel()
) {
    val homeScreenState by viewModel.homeScreenState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<AnimalType?>(null) }
    var selectedBreed by remember { mutableStateOf<String?>(null) }
    var selectedGender by remember { mutableStateOf<Gender?>(null) }
    var weightRange by remember { mutableStateOf(0f..100f) }
    var ageRange by remember { mutableStateOf(0f..20f) }
    var isVaccinated by remember { mutableStateOf<Boolean?>(null) } // null means "All", true means "Vaccinated Only"

    // Use mutableStateOf with a MutableList instead of mutableStateListOf
    var breeds by remember { mutableStateOf<MutableList<String>>(mutableListOf()) }

    var showTypeDialog by remember { mutableStateOf(false) }
    var showBreedDialog by remember { mutableStateOf(false) }
    var showGenderDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showAgeDialog by remember { mutableStateOf(false) }
    var showVaccinationDialog by remember { mutableStateOf(false) }

    // Dynamic breedsByType map based on fetched breeds
    var breedsByType by remember { mutableStateOf(mapOf<String, List<String>>()) }

    // State for breed fetching
    var isFetchingBreeds by remember { mutableStateOf(false) }
    var breedFetchError by remember { mutableStateOf<String?>(null) }

    val windowSizeClass = calculateWindowSizeClass()

    // Fetch breeds when selectedType changes
    LaunchedEffect(selectedType) {
        if (selectedType != null) {
            isFetchingBreeds = true
            breedFetchError = null
            try {
                val fetchedBreeds = viewModel.getSpecies(selectedType!!)
                breeds.clear()
                breeds.addAll(fetchedBreeds)
                breedsByType = breedsByType + (selectedType!!.name.lowercase() to fetchedBreeds)
            } catch (e: Exception) {
                breedFetchError = e.message ?: "Failed to fetch breeds"
                errorHandler(breedFetchError!!) {}
            } finally {
                isFetchingBreeds = false
            }
        } else {
            breeds.clear()
            breedsByType = emptyMap()
            selectedBreed = null // Reset breed when type is cleared
        }
    }

    // Create Flows for each state
    val searchQueryFlow = snapshotFlow { searchQuery }
    val selectedTypeFlow = snapshotFlow { selectedType }
    val selectedBreedFlow = snapshotFlow { selectedBreed }
    val selectedGenderFlow = snapshotFlow { selectedGender }
    val weightRangeFlow = snapshotFlow { weightRange }
    val ageRangeFlow = snapshotFlow { ageRange }
    val isVaccinatedFlow = snapshotFlow { isVaccinated }

    // Combine Flows and trigger getAdoptionAnimals on change
    LaunchedEffect(Unit) {
        combine(
            searchQueryFlow,
            selectedTypeFlow,
            selectedBreedFlow,
            selectedGenderFlow,
            weightRangeFlow,
            ageRangeFlow,
            isVaccinatedFlow
        ) { values ->
            arrayOf(
                values[0] as String,
                values[1] as AnimalType?,
                values[2] as String?,
                values[3] as Gender?,
                values[4] as ClosedFloatingPointRange<Float>,
                values[5] as ClosedFloatingPointRange<Float>,
                values[6] as Boolean?
            )
        }
            .distinctUntilChanged()
            .collect {
                viewModel.getAdoptionAnimals(
                    page = 1,
                    type = selectedType?.name?.lowercase(),
                    breed = selectedBreed,
                    gender = selectedGender?.name?.lowercase(),
                    minAge = if (ageRange.start == 0f && ageRange.endInclusive == 20f) null else ageRange.start.toInt(),
                    maxAge = if (ageRange.start == 0f && ageRange.endInclusive == 20f) null else ageRange.endInclusive.toInt(),
                    minWeight = if (weightRange.start == 0f && weightRange.endInclusive == 100f) null else weightRange.start,
                    maxWeight = if (weightRange.start == 0f && weightRange.endInclusive == 100f) null else weightRange.endInclusive,
                    search = if (searchQuery.isBlank()) null else searchQuery,
                    isVaccinated = isVaccinated // Pass the vaccination filter
                )
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .padding(top = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                placeholder = { Text(stringResource(Res.string.search)) },
                singleLine = true,
                trailingIcon = {
                    if (searchQuery.isEmpty()) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = stringResource(Res.string.search_icon)
                        )
                    } else {
                        IconButton(
                            onClick = { searchQuery = "" }
                        ) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = stringResource(Res.string.clear_search)
                            )
                        }
                    }
                }
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedType != null,
                        onClick = { showTypeDialog = true },
                        label = {
                            Text(
                                stringResource(
                                    Res.string.type,
                                    selectedType?.let { ": ${it.getPrettyName()}" } ?: ""
                                )
                            )
                        }
                    )
                }

                if (selectedType != null) {
                    item {
                        FilterChip(
                            selected = selectedBreed.isNullOrBlank().not(),
                            onClick = { showBreedDialog = true },
                            label = {
                                Text(
                                    stringResource(
                                        Res.string.breed,
                                        selectedBreed?.let { ": $it" } ?: ""
                                    )
                                )
                            },
                            enabled = !isFetchingBreeds && breedFetchError == null
                        )
                    }
                }

                item {
                    FilterChip(
                        selected = selectedGender != null,
                        onClick = { showGenderDialog = true },
                        label = {
                            Text(
                                stringResource(
                                    Res.string.gender,
                                    selectedGender?.let { ": $it" } ?: ""
                                )
                            )
                        }
                    )
                }

                item {
                    FilterChip(
                        selected = weightRange != 0f..100f,
                        onClick = { showWeightDialog = true },
                        label = {
                            Text(
                                stringResource(
                                    Res.string.weight,
                                    weightRange.start.toInt(),
                                    weightRange.endInclusive.toInt()
                                )
                            )
                        }
                    )
                }

                item {
                    FilterChip(
                        selected = ageRange != 0f..20f,
                        onClick = { showAgeDialog = true },
                        label = {
                            Text(
                                stringResource(
                                    Res.string.age,
                                    ageRange.start.toInt(),
                                    ageRange.endInclusive.toInt()
                                )
                            )
                        }
                    )
                }

                item {
                    FilterChip(
                        selected = isVaccinated != null,
                        onClick = { showVaccinationDialog = true },
                        label = {
                            Text(
                                if (isVaccinated == null) "Vaccination"
                                else if (isVaccinated == true) "Vaccinated Only"
                                else "Vaccination: All"
                            )
                        }
                    )
                }
            }
        }

        when (homeScreenState) {
            HomeScreenViewModel.HomeScreenState.Idle -> Unit
            HomeScreenViewModel.HomeScreenState.Loading -> LoadingV2()

            is HomeScreenViewModel.HomeScreenState.Success -> {
                val listingItems =
                    (homeScreenState as HomeScreenViewModel.HomeScreenState.Success).response.results
                if (listingItems.isNotEmpty()) {
                    if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            items(listingItems) {
                                AdoptionPetCard(it) {
                                    onNavigateToDetailsScreen(it.id)
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(count = if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium) 2 else 3),
                        ) {
                            items(listingItems) {
                                AdoptionPetCard(it) {
                                    onNavigateToDetailsScreen(it.id)
                                }
                            }
                        }
                    }
                } else if (
                    selectedType != null ||
                    selectedBreed != null ||
                    selectedGender != null ||
                    weightRange != 0f..100f ||
                    ageRange != 0f..20f ||
                    isVaccinated != null
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.no_pets_filter))
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.no_pets))
                    }
                }
            }

            is HomeScreenViewModel.HomeScreenState.Error -> {
                val errorMessage =
                    (homeScreenState as HomeScreenViewModel.HomeScreenState.Error).error.message
                errorHandler.invoke(errorMessage) { viewModel.resetState() }
            }
        }
    }

    if (showTypeDialog) {
        Dialog(onDismissRequest = { showTypeDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(Res.string.type_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    var tempType by remember { mutableStateOf(selectedType) }
                    stringArrayResource(Res.array.types).forEachIndexed { index, type ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = tempType?.getPrettyName() == type,
                                onClick = {
                                    tempType = AnimalType.entries[index]
                                }
                            )
                            Text(type)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showTypeDialog = false }) {
                            Text(stringResource(Res.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                selectedType = tempType
                                showTypeDialog = false
                            }
                        ) {
                            Text(stringResource(Res.string.apply))
                        }
                    }
                }
            }
        }
    }

    if (showBreedDialog && selectedType != null) {
        Dialog(onDismissRequest = { showBreedDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(Res.string.breed_title),
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (isFetchingBreeds) {
                        Text("Loading breeds...")
                    } else if (breedFetchError != null) {
                        Text("Error: $breedFetchError")
                    } else {
                        var expanded by remember { mutableStateOf(false) }
                        var tempBreed by remember { mutableStateOf(selectedBreed ?: "") }

                        val allBreeds = breedsByType[selectedType!!.name.lowercase()] ?: emptyList()
                        val filteredBreeds = allBreeds.filter {
                            it.contains(tempBreed, ignoreCase = true)
                        }

                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = tempBreed,
                                onValueChange = {
                                    tempBreed = it
                                    expanded = true
                                },
                                label = { Text(stringResource(Res.string.breed_hint)) },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryEditable)
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = expanded && filteredBreeds.isNotEmpty(),
                                onDismissRequest = { expanded = false }
                            ) {
                                filteredBreeds.forEach { breed ->
                                    DropdownMenuItem(
                                        text = { Text(breed) },
                                        onClick = {
                                            tempBreed = breed
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showBreedDialog = false }) {
                                Text(stringResource(Res.string.cancel))
                            }
                            TextButton(
                                onClick = {
                                    selectedBreed =
                                        if (tempBreed.isNotBlank() && tempBreed !in allBreeds) {
                                            getStringArrayBlocking(Res.array.types)[7]
                                        } else {
                                            tempBreed
                                        }
                                    showBreedDialog = false
                                }
                            ) {
                                Text(stringResource(Res.string.apply))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGenderDialog) {
        Dialog(onDismissRequest = { showGenderDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(Res.string.gender_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    var tempGender by remember { mutableStateOf(selectedGender) }
                    stringArrayResource(Res.array.genders).forEachIndexed { index, gender ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = tempGender?.getPrettyName() == gender,
                                onClick = {
                                    tempGender = Gender.entries[index]
                                }
                            )
                            Text(gender)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showGenderDialog = false }) {
                            Text(stringResource(Res.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                selectedGender = tempGender
                                showGenderDialog = false
                            }
                        ) {
                            Text(stringResource(Res.string.apply))
                        }
                    }
                }
            }
        }
    }

    if (showWeightDialog) {
        Dialog(onDismissRequest = { showWeightDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(Res.string.weight_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    var tempWeightRange by remember { mutableStateOf(weightRange) }
                    RangeSlider(
                        value = tempWeightRange,
                        onValueChange = { tempWeightRange = it },
                        valueRange = 0f..100f,
                        steps = 99,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        stringResource(
                            Res.string.weight_selected,
                            tempWeightRange.start.toInt(),
                            tempWeightRange.endInclusive.toInt()
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showWeightDialog = false }) {
                            Text(stringResource(Res.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                weightRange = tempWeightRange
                                showWeightDialog = false
                            }
                        ) {
                            Text(stringResource(Res.string.apply))
                        }
                    }
                }
            }
        }
    }

    if (showAgeDialog) {
        Dialog(onDismissRequest = { showAgeDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        stringResource(Res.string.age_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    var tempAgeRange by remember { mutableStateOf(ageRange) }
                    RangeSlider(
                        value = tempAgeRange,
                        onValueChange = { tempAgeRange = it },
                        valueRange = 0f..20f,
                        steps = 19,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        stringResource(
                            Res.string.age_selected,
                            tempAgeRange.start.toInt(),
                            tempAgeRange.endInclusive.toInt()
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showAgeDialog = false }) {
                            Text(stringResource(Res.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                ageRange = tempAgeRange
                                showAgeDialog = false
                            }
                        ) {
                            Text(stringResource(Res.string.apply))
                        }
                    }
                }
            }
        }
    }

    if (showVaccinationDialog) {
        Dialog(onDismissRequest = { showVaccinationDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Vaccination Filter",
                        style = MaterialTheme.typography.titleMedium
                    )
                    var tempVaccinated by remember { mutableStateOf(isVaccinated) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = tempVaccinated == null,
                            onClick = { tempVaccinated = null }
                        )
                        Text("All")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = tempVaccinated == true,
                            onClick = { tempVaccinated = true }
                        )
                        Text("Vaccinated Only")
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showVaccinationDialog = false }) {
                            Text(stringResource(Res.string.cancel))
                        }
                        TextButton(
                            onClick = {
                                isVaccinated = tempVaccinated
                                showVaccinationDialog = false
                            }
                        ) {
                            Text(stringResource(Res.string.apply))
                        }
                    }
                }
            }
        }
    }
}