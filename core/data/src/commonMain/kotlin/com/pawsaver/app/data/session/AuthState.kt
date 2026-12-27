package com.pawsaver.app.data.session

sealed interface AuthState {
    data object Loading : AuthState
    data object Unauthenticated : AuthState
    data object Guest : AuthState
    data object Authenticated : AuthState
}
