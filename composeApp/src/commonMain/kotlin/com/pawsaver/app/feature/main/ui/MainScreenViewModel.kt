package com.pawsaver.app.feature.main.ui

import androidx.lifecycle.ViewModel
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainScreenViewModel(
    private val settings: Settings,
) : ViewModel() {

    private val _isUserSignedIn: MutableStateFlow<Boolean> =
        MutableStateFlow(false)
    val isUserSignedIn = _isUserSignedIn.asStateFlow()

    init {
        if (settings.getStringOrNull("accessToken") != null) {
            _isUserSignedIn.update { true }
        }
    }
}