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

class AddLostListingScreenViewModel(
    private val pawsaverApi: PawsaverApi
) : ViewModel() {

    private val _addLostListingScreenState: MutableStateFlow<AddLostListingScreenState> =
        MutableStateFlow(AddLostListingScreenState.Idle)
    val addLostListingScreenState = _addLostListingScreenState.asStateFlow()

    sealed class AddLostListingScreenState {
        data object Idle : AddLostListingScreenState()
        data object Loading : AddLostListingScreenState()
        data class Error(val error: ApiData.Error) : AddLostListingScreenState()
        data class Success(val response: Any) : AddLostListingScreenState()
        data class SuccessBreeds(val breeds: List<String>) : AddLostListingScreenState()
    }

    fun addLostListing(
        name: String,
        type: AnimalType,
        breed: String,
        birthDate: String,
        weight: Double,
        gender: Gender,
        photo: PlatformFile?,
        description: String,
        isVaccinated: Boolean,
        lastSeenLocation: Pair<String, String>,
        lastSeenDate: String
    ) {
        viewModelScope.launch {
            _addLostListingScreenState.update { AddLostListingScreenState.Loading }
            pawsaverApi.addLostListing(
                name,
                type.getSerialName(),
                breed,
                birthDate,
                weight,
                gender.getSerialName(),
                photo?.readBytes() ?: byteArrayOf(),
                photo?.name ?: "",
                description,
                isVaccinated,
                lastSeenLocation,
                lastSeenDate
            )
                .onSuccess { response ->
                    _addLostListingScreenState.update { AddLostListingScreenState.Success(response.data) }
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
                    _addLostListingScreenState.update { AddLostListingScreenState.Error(error) }
                }
        }
    }

    fun getSpecies(type: AnimalType) {
        viewModelScope.launch {
            _addLostListingScreenState.update { AddLostListingScreenState.Loading }
            pawsaverApi.species(type.getSerialName())
                .onSuccess { response ->
                    _addLostListingScreenState.update {
                        AddLostListingScreenState.SuccessBreeds(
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
                    _addLostListingScreenState.update {
                        AddLostListingScreenState.Error(
                            error
                        )
                    }
                }
        }
    }


    fun resetState() {
        _addLostListingScreenState.update {
            AddLostListingScreenState.Idle
        }
    }
}