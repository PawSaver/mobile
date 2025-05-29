package com.pawsaver.app.feature.main.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.pawsaver.app.core.data.ApiData
import com.pawsaver.app.core.data.CustomApiException
import com.pawsaver.app.core.network.PawsaverApi
import com.pawsaver.app.feature.main.data.LostListingResponse
import com.pawsaver.app.feature.main.ui.ProfileScreenViewModel.ProfileScreenState
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainScreenViewModel(
    private val settings: Settings,
) : ViewModel() {

    private val _isUserSignedIn: MutableStateFlow<Boolean> =
        MutableStateFlow(false)
    val isUserSignedIn = _isUserSignedIn.asStateFlow()

    init {
        isGuest()
    }


    private fun isGuest() {
        if (settings.getStringOrNull("accessToken") != null) {
            _isUserSignedIn.update { true }
        }
    }
}