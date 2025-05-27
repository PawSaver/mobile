package com.pawsaver.app.feature.main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.data.CustomApiException
import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.feature.main.data.AdoptionListingsResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MyAdsScreenViewModel(
    private val pawsaverApi: PawsaverApi,
) : ViewModel() {
    private val _myAdsScreenState: MutableStateFlow<MyAdsScreenState> =
        MutableStateFlow(MyAdsScreenState.Idle)
    val myAdsScreenState = _myAdsScreenState.asStateFlow()

    sealed class MyAdsScreenState {
        data object Idle : MyAdsScreenState()

        data object Loading : MyAdsScreenState()

        data class Error(
            val error: ApiData.Error,
        ) : MyAdsScreenState()

        data class Success(
            val response: AdoptionListingsResponse,
        ) : MyAdsScreenState()
    }

    init {
        getMyAds()
    }

    private fun getMyAds() {
        viewModelScope.launch {
            _myAdsScreenState.update { MyAdsScreenState.Loading }
            pawsaverApi
                .myAds()
                .onSuccess { response ->
                    Logger.d("Listing get successful: ${response.data}")
                    _myAdsScreenState.update { MyAdsScreenState.Success(response.data) }
                }.onFailure { e ->
                    val error =
                        when (e) {
                            is CustomApiException -> e.error
                            else ->
                                ApiData.Error(
                                    _apiErrors =
                                        listOf(
                                            ApiData.Error.ApiError(
                                                identifier = "unknown",
                                                message = e.message ?: "",
                                            ),
                                        ),
                                )
                        }
                    Logger.e("Listing get failed: $error", e)
                    _myAdsScreenState.update { MyAdsScreenState.Error(error) }
                }
        }
    }

    fun resetState() {
        _myAdsScreenState.update {
            MyAdsScreenState.Idle
        }
    }
}
