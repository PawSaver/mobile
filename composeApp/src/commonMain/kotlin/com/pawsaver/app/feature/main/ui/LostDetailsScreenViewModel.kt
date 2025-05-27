package com.pawsaver.app.feature.main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.data.CustomApiException
import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.feature.main.data.LostListingResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LostDetailsScreenViewModel(
    private val pawsaverApi: PawsaverApi,
) : ViewModel() {

    private val _lostDetailsScreenState: MutableStateFlow<LostDetailsScreenState> =
        MutableStateFlow(LostDetailsScreenState.Idle)
    val lostDetailsScreenState = _lostDetailsScreenState.asStateFlow()

    sealed class LostDetailsScreenState {
        data object Idle : LostDetailsScreenState()
        data object Loading : LostDetailsScreenState()
        data class Error(val error: ApiData.Error) : LostDetailsScreenState()
        data class Success(val response: LostListingResponse) : LostDetailsScreenState()
    }


    fun getLostListing(
        id: Int,
    ) {
        viewModelScope.launch {
            _lostDetailsScreenState.update { LostDetailsScreenState.Loading }
            pawsaverApi.getLostListing(
                id,
            )
                .onSuccess { response ->
                    _lostDetailsScreenState.update { LostDetailsScreenState.Success(response.data) }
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
                    _lostDetailsScreenState.update { LostDetailsScreenState.Error(error) }
                }
        }
    }

    fun resetState() {
        _lostDetailsScreenState.update {
            LostDetailsScreenState.Idle
        }
    }
}