package com.pawsaver.app.feature.main.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.data.CustomApiException
import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.feature.main.data.AdoptionListingResponse
import com.pawsaver.app.feature.main.data.AnimalType
import com.pawsaver.app.feature.main.data.Gender
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AdoptionDetailsScreenViewModel(
    private val pawsaverApi: PawsaverApi,
) : ViewModel() {

    private val _adoptionDetailsScreenState: MutableStateFlow<AdoptionDetailsScreenState> =
        MutableStateFlow(AdoptionDetailsScreenState.Idle)
    val adoptionDetailsScreenState = _adoptionDetailsScreenState.asStateFlow()

    private val _bookmarkState: MutableStateFlow<String> =
        MutableStateFlow("")
    val bookmarkState = _bookmarkState.asStateFlow()

    sealed class AdoptionDetailsScreenState {
        data object Idle : AdoptionDetailsScreenState()
        data object Loading : AdoptionDetailsScreenState()
        data class Error(val error: ApiData.Error) : AdoptionDetailsScreenState()
        data class Success(val response: AdoptionListingResponse) : AdoptionDetailsScreenState()
    }


    fun getAdoptionListing(
        id: Int,
    ) {
        viewModelScope.launch {
            _adoptionDetailsScreenState.update { AdoptionDetailsScreenState.Loading }
            pawsaverApi.getAdoptionListing(
                id,
            )
                .onSuccess { response ->
                    _adoptionDetailsScreenState.update { AdoptionDetailsScreenState.Success(response.data) }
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
                    _adoptionDetailsScreenState.update { AdoptionDetailsScreenState.Error(error) }
                }
        }
    }

    fun bookmark(
        id: Int,
    ) {
        viewModelScope.launch {
            pawsaverApi.bookmark(
                id,
            )
                .onSuccess { response ->
                    _bookmarkState.update { response.data.message }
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
                    _bookmarkState.update { error.message }
                }
        }
    }

    fun unmark(
        id: Int,
    ) {
        viewModelScope.launch {
            pawsaverApi.unmark(
                id,
            )
                .onSuccess { response ->
                    _bookmarkState.update { response.data.message }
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
                    _bookmarkState.update { error.message }
                }
        }
    }

    fun resetState() {
        _adoptionDetailsScreenState.update {
            AdoptionDetailsScreenState.Idle
        }
    }

    fun resetBookmarkState() {
        _bookmarkState.update { "" }
    }
}