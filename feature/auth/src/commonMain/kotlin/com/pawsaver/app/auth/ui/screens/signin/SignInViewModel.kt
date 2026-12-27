package com.pawsaver.app.auth.ui.screens.signin

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.ContinueAsGuestUseCase
import com.pawsaver.app.auth.domain.usecases.LoginUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.ApiException
import kotlinx.coroutines.launch

internal class SignInViewModel(
    private val loginUseCase: LoginUseCase,
    private val continueAsGuestUseCase: ContinueAsGuestUseCase
) : BaseViewModel<SignInViewModel.Event, SignInViewModel.ViewState, SignInViewModel.Action>() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            is Action.UpdateEmail -> updateState { it.copy(email = action.value, emailError = null) }

            is Action.UpdatePassword -> updateState { it.copy(password = action.value, passwordError = null) }

            Action.ToggleRememberMe -> updateState { it.copy(rememberMe = !it.rememberMe) }

            Action.TogglePasswordVisibility -> updateState { it.copy(passwordVisible = !it.passwordVisible) }

            Action.Submit -> signIn()

            Action.ContinueAsGuest -> {
                continueAsGuestUseCase()
                sendEvent(Event.NavigateToMain)
            }

            Action.NavigateToUserSignUp -> sendEvent(Event.NavigateToUserSignUp)

            Action.NavigateToShelterSignUp -> sendEvent(Event.NavigateToShelterSignUp)

            Action.NavigateToForgotPassword -> sendEvent(Event.NavigateToForgotPassword)
        }
    }

    private fun signIn() {
        val current = state.value
        if (current.email.isBlank() || current.password.isBlank()) return
        viewModelScope.launch {
            showLoading()
            loginUseCase(current.email.trim(), current.password, current.rememberMe)
                .onSuccess {
                    hideLoading()
                    sendEvent(Event.NavigateToMain)
                }
                .onFailure { error ->
                    hideLoading()
                    if (error is ApiException) {
                        val emailErr = error.apiError.messageFor("email")
                        val passErr = error.apiError.messageFor("password")
                        if (emailErr != null || passErr != null) {
                            updateState { it.copy(emailError = emailErr, passwordError = passErr) }
                        } else {
                            handleError(error)
                        }
                    } else {
                        handleError(error)
                    }
                }
        }
    }

    sealed interface Event {
        data object NavigateToMain : Event
        data object NavigateToUserSignUp : Event
        data object NavigateToShelterSignUp : Event
        data object NavigateToForgotPassword : Event
    }

    sealed class Action : BaseAction() {
        data class UpdateEmail(val value: String) : Action()
        data class UpdatePassword(val value: String) : Action()
        data object ToggleRememberMe : Action()
        data object TogglePasswordVisibility : Action()
        data object Submit : Action()
        data object ContinueAsGuest : Action()
        data object NavigateToUserSignUp : Action()
        data object NavigateToShelterSignUp : Action()
        data object NavigateToForgotPassword : Action()
    }

    data class ViewState(
        val email: String = "",
        val password: String = "",
        val emailError: String? = null,
        val passwordError: String? = null,
        val rememberMe: Boolean = true,
        val passwordVisible: Boolean = false,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val canSubmit: Boolean get() = email.isNotBlank() && password.isNotBlank()
    }
}
