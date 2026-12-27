package com.pawsaver.app.data.session

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val KEY_ACCESS_TOKEN = "accessToken"
private const val KEY_REFRESH_TOKEN = "refreshToken"
private const val KEY_REMEMBER_ME = "rememberMe"

class SessionManager(private val settings: Settings) {
    private val _authState = MutableStateFlow<AuthState>(resolveInitialState())
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val accessToken: String?
        get() = settings.getStringOrNull(KEY_ACCESS_TOKEN)

    val refreshToken: String?
        get() = settings.getStringOrNull(KEY_REFRESH_TOKEN)

    val isAuthenticated: Boolean
        get() = _authState.value == AuthState.Authenticated || !accessToken.isNullOrBlank()

    fun saveTokens(access: String, refresh: String, rememberMe: Boolean = true) {
        settings.putString(KEY_ACCESS_TOKEN, access)
        settings.putString(KEY_REFRESH_TOKEN, refresh)
        settings.putBoolean(KEY_REMEMBER_ME, rememberMe)
        _authState.value = AuthState.Authenticated
    }

    fun continueAsGuest() {
        _authState.value = AuthState.Guest
    }

    fun signOut() {
        settings.remove(KEY_ACCESS_TOKEN)
        settings.remove(KEY_REFRESH_TOKEN)
        settings.remove(KEY_REMEMBER_ME)
        _authState.value = AuthState.Unauthenticated
    }

    private fun resolveInitialState(): AuthState {
        val rememberMe = settings.getBoolean(KEY_REMEMBER_ME, defaultValue = true)
        val hasToken = !settings.getStringOrNull(KEY_ACCESS_TOKEN).isNullOrBlank()
        return if (rememberMe && hasToken) AuthState.Authenticated else AuthState.Unauthenticated
    }
}
