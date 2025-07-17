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
import io.github.vinceglb.filekit.name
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

    sealed class AddAdoptionListingScreenState {
        data object Idle : AddAdoptionListingScreenState()
        data object Loading : AddAdoptionListingScreenState()
        data class Error(val error: ApiData.Error) : AddAdoptionListingScreenState()
        data class Success(val response: Any) : AddAdoptionListingScreenState()
        data class SuccessBreeds(val breeds: List<String>) : AddAdoptionListingScreenState()
    }

    init {
        getSpecies(AnimalType.DOG)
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
                    _addAdoptionListingScreenState.update {
                        AddAdoptionListingScreenState.Success(
                            response.data
                        )
                    }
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
                    _addAdoptionListingScreenState.update {
                        AddAdoptionListingScreenState.Error(
                            error
                        )
                    }
                }
        }
    }

    fun getSpecies(type: AnimalType) {
        viewModelScope.launch {
            _addAdoptionListingScreenState.update { AddAdoptionListingScreenState.Loading }
            pawsaverApi.species(type.getSerialName())
                .onSuccess { response ->
                    _addAdoptionListingScreenState.update {
                        AddAdoptionListingScreenState.SuccessBreeds(
                            response.data
                        )
                    }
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
                    Logger.e("Species fetch failed: $error", e)
                    _addAdoptionListingScreenState.update {
                        AddAdoptionListingScreenState.Error(
                            error
                        )
                    }
                }
        }
    }

    fun resetState() {
        _addAdoptionListingScreenState.update { AddAdoptionListingScreenState.Idle }
    }
}