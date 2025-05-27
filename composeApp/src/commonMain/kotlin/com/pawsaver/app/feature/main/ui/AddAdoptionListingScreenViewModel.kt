package com.pawsaver.app.feature.main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.data.CustomApiException
import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.Gender
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.extension
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddAdoptionListingScreenViewModel(
    private val pawsaverApi: PawsaverApi
) : ViewModel() {

    private val _addAdoptionListingScreenState: MutableStateFlow<AddAdoptionListingScreenState> =
        MutableStateFlow(AddAdoptionListingScreenState.Idle)
    val addAdoptionListingScreenState = _addAdoptionListingScreenState.asStateFlow()

    private val _breeds: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val breeds = _breeds.asStateFlow()

    private val _isFetchingBreeds: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isFetchingBreeds = _isFetchingBreeds.asStateFlow()

    private val _breedFetchError: MutableStateFlow<String?> = MutableStateFlow(null)
    val breedFetchError = _breedFetchError.asStateFlow()

    sealed class AddAdoptionListingScreenState {
        data object Idle : AddAdoptionListingScreenState()
        data object Loading : AddAdoptionListingScreenState()
        data class Error(val error: ApiData.Error) : AddAdoptionListingScreenState()
        data class Success(val response: Any) : AddAdoptionListingScreenState()
    }

    fun addAdoptionListing(
        name: String,
        type: AnimalType,
        breed: String,
        birthDate: String,
        weight: Double,
        gender: Gender,
        photo: PlatformFile?,
        description: String,
        isVaccinated: Boolean
    ) {
        viewModelScope.launch {
            _addAdoptionListingScreenState.update { AddAdoptionListingScreenState.Loading }
            pawsaverApi.addAdoptionListing(
                name,
                type.getSerialName(),
                breed,
                birthDate,
                weight,
                gender.getSerialName(),
                photo?.readBytes() ?: byteArrayOf(),
                photo?.name ?: "",
                description,
                isVaccinated
            )
                .onSuccess { response ->
                    _addAdoptionListingScreenState.update { AddAdoptionListingScreenState.Success(response.data) }
                }
                .onFailure { e ->
                    val error = when (e) {
                        is CustomApiException -> e.error
                        else -> ApiData.Error(
                            _apiErrors = listOf(
                                ApiData.Error.ApiError(
                                    identifier = "unknown",
                                    message = e.message ?: ""
                                )
                            )
                        )
                    }
                    Logger.e("Listing get failed: $error", e)
                    _addAdoptionListingScreenState.update { AddAdoptionListingScreenState.Error(error) }
                }
        }
    }

    fun getSpecies(type: AnimalType) {
        viewModelScope.launch {
            _isFetchingBreeds.update { true }
            _breedFetchError.update { null }
            try {
                val response = pawsaverApi.species(type.getSerialName())
                val fetchedBreeds = response.getOrThrow().data
                _breeds.update { fetchedBreeds }
            } catch (e: Exception) {
                val errorMessage = e.message ?: "Failed to fetch breeds"
                _breedFetchError.update { errorMessage }
                Logger.e("Species fetch failed: $errorMessage", e)
            } finally {
                _isFetchingBreeds.update { false }
            }
        }
    }

    fun resetState() {
        _addAdoptionListingScreenState.update { AddAdoptionListingScreenState.Idle }
        _breeds.update { emptyList() }
        _isFetchingBreeds.update { false }
        _breedFetchError.update { null }
    }
}