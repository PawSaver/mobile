package com.pawsaver.app.auth.ui.screens.sheltersignup

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.RegisterShelterUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.ApiException
import kotlinx.coroutines.launch

internal class ShelterSignUpViewModel(private val registerShelterUseCase: RegisterShelterUseCase) :
    BaseViewModel<
        ShelterSignUpViewModel.Event,
        ShelterSignUpViewModel.ViewState,
        ShelterSignUpViewModel.Action
        >() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)
            is Action.UpdateName -> updateState { it.copy(name = action.value, nameError = null) }
            is Action.UpdateRegNumber -> updateState { it.copy(registrationNumber = action.value, regError = null) }
            is Action.UpdateEmail -> updateState { it.copy(email = action.value, emailError = null) }
            is Action.UpdatePhone -> updateState { it.copy(phone = action.value, phoneError = null) }
            is Action.UpdatePassword -> updateState { it.copy(password = action.value, passwordError = null) }
            Action.TogglePasswordVisibility -> updateState { it.copy(passwordVisible = !it.passwordVisible) }
            Action.Submit -> submit()
        }
    }

    private fun submit() {
        val current = state.value
        viewModelScope.launch {
            showLoading()
            registerShelterUseCase(
                email = current.email.trim(),
                name = current.name.trim(),
                registrationNumber = current.registrationNumber.trim(),
                phone = current.phone.trim(),
                password = current.password
            ).onSuccess {
                hideLoading()
                sendEvent(Event.NavigateToVerifyEmail(current.email.trim()))
            }.onFailure { error ->
                hideLoading()
                if (error is ApiException) {
                    applyFieldErrors(error)
                } else {
                    handleError(error)
                }
            }
        }
    }

    private fun applyFieldErrors(error: ApiException) {
        val apiError = error.apiError
        val nameErr = apiError.messageFor("name")
        val regErr = apiError.messageFor("registration_number")
        val emailErr = apiError.messageFor("email")
        val phoneErr = apiError.messageFor("phone")
        val passErr = apiError.messageFor("password")
        val hasField = listOf(nameErr, regErr, emailErr, phoneErr, passErr).any { it != null }
        if (hasField) {
            updateState {
                it.copy(
                    nameError = nameErr,
                    regError = regErr,
                    emailError = emailErr,
                    phoneError = phoneErr,
                    passwordError = passErr
                )
            }
        } else {
            handleError(error)
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
        data class NavigateToVerifyEmail(val email: String) : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class UpdateName(val value: String) : Action()
        data class UpdateRegNumber(val value: String) : Action()
        data class UpdateEmail(val value: String) : Action()
        data class UpdatePhone(val value: String) : Action()
        data class UpdatePassword(val value: String) : Action()
        data object TogglePasswordVisibility : Action()
        data object Submit : Action()
    }

    data class ViewState(
        val name: String = "",
        val registrationNumber: String = "",
        val email: String = "",
        val phone: String = "+",
        val password: String = "",
        val passwordVisible: Boolean = false,
        val nameError: String? = null,
        val regError: String? = null,
        val emailError: String? = null,
        val phoneError: String? = null,
        val passwordError: String? = null,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val canSubmit: Boolean
            get() = name.isNotBlank() &&
                registrationNumber.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank()
    }
}
