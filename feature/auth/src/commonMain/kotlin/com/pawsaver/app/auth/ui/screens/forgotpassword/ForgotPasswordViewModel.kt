package com.pawsaver.app.auth.ui.screens.forgotpassword

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.ForgotPasswordUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import kotlinx.coroutines.launch

internal class ForgotPasswordViewModel(private val forgotPasswordUseCase: ForgotPasswordUseCase) :
    BaseViewModel<
        ForgotPasswordViewModel.Event,
        ForgotPasswordViewModel.ViewState,
        ForgotPasswordViewModel.Action
        >() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)
            is Action.UpdateEmail -> updateState { it.copy(email = action.value) }
            Action.Submit -> requestCode()
        }
    }

    private fun requestCode() {
        val email = state.value.email.trim()
        if (email.isBlank()) return
        viewModelScope.launch {
            showLoading()
            forgotPasswordUseCase(email)
                .onSuccess { result ->
                    hideLoading()
                    sendEvent(Event.NavigateToResetCode(result.encodedPk))
                }
                .onFailure { handleError(it) }
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
        data class NavigateToResetCode(val encodedPk: String) : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class UpdateEmail(val value: String) : Action()
        data object Submit : Action()
    }

    data class ViewState(val email: String = "", override val onAction: (Action) -> Unit = {}) : BaseState<Action>() {
        val canSubmit: Boolean get() = email.isNotBlank()
    }
}
