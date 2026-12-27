package com.pawsaver.app.auth.ui.screens.verifyemail

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.VerifyEmailUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import kotlinx.coroutines.launch

private const val CODE_LENGTH = 6

internal class VerifyEmailViewModel(private val verifyEmailUseCase: VerifyEmailUseCase) :
    BaseViewModel<VerifyEmailViewModel.Event, VerifyEmailViewModel.ViewState, VerifyEmailViewModel.Action>() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)

            is Action.SetEmail -> updateState { it.copy(email = action.email) }

            is Action.UpdateCode -> updateState {
                it.copy(code = action.value.filter(Char::isDigit).take(CODE_LENGTH))
            }

            Action.Submit -> verify()
        }
    }

    private fun verify() {
        val current = state.value
        viewModelScope.launch {
            showLoading()
            verifyEmailUseCase(current.email, current.code)
                .onSuccess {
                    hideLoading()
                    sendEvent(Event.NavigateToSignIn)
                }
                .onFailure { handleError(it) }
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
        data object NavigateToSignIn : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class SetEmail(val email: String) : Action()
        data class UpdateCode(val value: String) : Action()
        data object Submit : Action()
    }

    data class ViewState(val email: String = "", val code: String = "", override val onAction: (Action) -> Unit = {}) :
        BaseState<Action>() {
        val canSubmit: Boolean get() = code.length == CODE_LENGTH
    }
}
