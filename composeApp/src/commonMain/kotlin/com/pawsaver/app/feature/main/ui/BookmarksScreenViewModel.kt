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

class BookmarksScreenViewModel(
    private val pawsaverApi: PawsaverApi,
) : ViewModel() {
    private val _bookmarksScreenState: MutableStateFlow<BookmarksScreenState> =
        MutableStateFlow(BookmarksScreenState.Idle)
    val bookmarksScreenState = _bookmarksScreenState.asStateFlow()

    sealed class BookmarksScreenState {
        data object Idle : BookmarksScreenState()

        data object Loading : BookmarksScreenState()

        data class Error(
            val error: ApiData.Error,
        ) : BookmarksScreenState()

        data class Success(
            val response: AdoptionListingsResponse,
        ) : BookmarksScreenState()
    }

    init {
        getBookmarks()
    }

    private fun getBookmarks() {
        viewModelScope.launch {
            _bookmarksScreenState.update { BookmarksScreenState.Loading }
            pawsaverApi
                .getBookmarks(page = 1)
                .onSuccess { response ->
                    Logger.d("Listing get successful: ${response.data}")
                    _bookmarksScreenState.update { BookmarksScreenState.Success(response.data) }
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
                    _bookmarksScreenState.update { BookmarksScreenState.Error(error) }
                }
        }
    }

    fun resetState() {
        _bookmarksScreenState.update {
            BookmarksScreenState.Idle
        }
    }
}
