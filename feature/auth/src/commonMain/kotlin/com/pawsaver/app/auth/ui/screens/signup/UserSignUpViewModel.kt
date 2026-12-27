package com.pawsaver.app.auth.ui.screens.signup

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.auth.domain.usecases.RegisterUserUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.ApiException
import kotlinx.coroutines.launch

internal class UserSignUpViewModel(private val registerUserUseCase: RegisterUserUseCase) :
    BaseViewModel<UserSignUpViewModel.Event, UserSignUpViewModel.ViewState, UserSignUpViewModel.Action>() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)

            is Action.UpdateFirstName -> updateState { it.copy(firstName = action.value, firstNameError = null) }

            is Action.UpdateLastName -> updateState { it.copy(lastName = action.value, lastNameError = null) }

            is Action.UpdateEmail -> updateState { it.copy(email = action.value, emailError = null) }

            is Action.UpdatePhone -> updateState { it.copy(phone = action.value, phoneError = null) }

            is Action.UpdatePassword -> updateState { it.copy(password = action.value, passwordError = null) }

            is Action.UpdateConfirmPassword -> updateState {
                it.copy(confirmPassword = action.value, passwordMismatch = false)
            }

            Action.TogglePasswordVisibility -> updateState { it.copy(passwordVisible = !it.passwordVisible) }

            Action.ToggleConfirmPasswordVisibility -> updateState {
                it.copy(confirmPasswordVisible = !it.confirmPasswordVisible)
            }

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
            registerUserUseCase(
                firstName = current.firstName.trim(),
                lastName = current.lastName.trim(),
                email = current.email.trim(),
                password = current.password,
                phone = current.phone.trim()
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
        val fnErr = apiError.messageFor("first_name")
        val lnErr = apiError.messageFor("last_name")
        val emailErr = apiError.messageFor("email")
        val phoneErr = apiError.messageFor("phone")
        val passErr = apiError.messageFor("password")
        val hasField = listOf(fnErr, lnErr, emailErr, phoneErr, passErr).any { it != null }
        if (hasField) {
            updateState {
                it.copy(
                    firstNameError = fnErr,
                    lastNameError = lnErr,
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
        data class UpdateFirstName(val value: String) : Action()
        data class UpdateLastName(val value: String) : Action()
        data class UpdateEmail(val value: String) : Action()
        data class UpdatePhone(val value: String) : Action()
        data class UpdatePassword(val value: String) : Action()
        data class UpdateConfirmPassword(val value: String) : Action()
        data object TogglePasswordVisibility : Action()
        data object ToggleConfirmPasswordVisibility : Action()
        data object Submit : Action()
    }

    data class ViewState(
        val firstName: String = "",
        val lastName: String = "",
        val email: String = "",
        val phone: String = "+",
        val password: String = "",
        val confirmPassword: String = "",
        val passwordVisible: Boolean = false,
        val confirmPasswordVisible: Boolean = false,
        val firstNameError: String? = null,
        val lastNameError: String? = null,
        val emailError: String? = null,
        val phoneError: String? = null,
        val passwordError: String? = null,
        val passwordMismatch: Boolean = false,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val canSubmit: Boolean
            get() = firstName.isNotBlank() &&
                lastName.isNotBlank() &&
                email.isNotBlank() &&
                password.isNotBlank() &&
                confirmPassword.isNotBlank()
    }
}
