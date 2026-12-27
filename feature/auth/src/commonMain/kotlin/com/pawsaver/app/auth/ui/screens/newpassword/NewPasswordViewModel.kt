package com.pawsaver.app.auth.ui.screens.newpassword

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.SetNewPasswordUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import kotlinx.coroutines.launch

internal class NewPasswordViewModel(private val setNewPasswordUseCase: SetNewPasswordUseCase) :
    BaseViewModel<NewPasswordViewModel.Event, NewPasswordViewModel.ViewState, NewPasswordViewModel.Action>() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateToSignIn)

            is Action.SetArgs -> updateState { it.copy(encodedPk = action.encodedPk, resetToken = action.resetToken) }

            is Action.UpdatePassword -> updateState { it.copy(password = action.value, passwordMismatch = false) }

            is Action.UpdateConfirmPassword -> updateState {
                it.copy(confirmPassword = action.value, passwordMismatch = false)
            }

            Action.TogglePasswordVisibility -> updateState { it.copy(passwordVisible = !it.passwordVisible) }

            Action.Submit -> submit()
        }
    }

    private fun submit() {
        val current = state.value
        if (current.password != current.confirmPassword) {
            updateState { it.copy(passwordMismatch = true) }
            return
        }
        viewModelScope.launch {
            showLoading()
            setNewPasswordUseCase(current.password, current.encodedPk, current.resetToken)
                .onSuccess {
                    hideLoading()
                    sendEvent(Event.NavigateToSignIn)
                }
                .onFailure { handleError(it) }
        }
    }

    sealed interface Event {
        data object NavigateToSignIn : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class SetArgs(val encodedPk: String, val resetToken: String) : Action()
        data class UpdatePassword(val value: String) : Action()
        data class UpdateConfirmPassword(val value: String) : Action()
        data object TogglePasswordVisibility : Action()
        data object Submit : Action()
    }

    data class ViewState(
        val encodedPk: String = "",
        val resetToken: String = "",
        val password: String = "",
        val confirmPassword: String = "",
        val passwordVisible: Boolean = false,
        val passwordMismatch: Boolean = false,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val canSubmit: Boolean get() = password.isNotBlank() && confirmPassword.isNotBlank()
    }
}
