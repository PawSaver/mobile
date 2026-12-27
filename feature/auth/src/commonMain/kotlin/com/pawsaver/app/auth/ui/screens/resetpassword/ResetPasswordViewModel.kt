package com.pawsaver.app.auth.ui.screens.resetpassword

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.ResetPasswordUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import kotlinx.coroutines.launch

private const val RESET_CODE_LENGTH = 6

internal class ResetPasswordViewModel(private val resetPasswordUseCase: ResetPasswordUseCase) :
    BaseViewModel<
        ResetPasswordViewModel.Event,
        ResetPasswordViewModel.ViewState,
        ResetPasswordViewModel.Action
        >() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)

            is Action.SetEncodedPk -> updateState { it.copy(encodedPk = action.encodedPk) }

            is Action.UpdateCode -> updateState {
                it.copy(code = action.value.filter(Char::isDigit).take(RESET_CODE_LENGTH))
            }

            Action.Submit -> verifyCode()
        }
    }

    private fun verifyCode() {
        val current = state.value
        viewModelScope.launch {
            showLoading()
            resetPasswordUseCase(current.code, current.encodedPk)
                .onSuccess { result ->
                    hideLoading()
                    sendEvent(Event.NavigateToNewPassword(result.encodedPk, result.resetToken.orEmpty()))
                }
                .onFailure { handleError(it) }
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
        data class NavigateToNewPassword(val encodedPk: String, val resetToken: String) : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class SetEncodedPk(val encodedPk: String) : Action()
        data class UpdateCode(val value: String) : Action()
        data object Submit : Action()
    }

    data class ViewState(
        val encodedPk: String = "",
        val code: String = "",
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val canSubmit: Boolean get() = code.length == RESET_CODE_LENGTH
    }
}
