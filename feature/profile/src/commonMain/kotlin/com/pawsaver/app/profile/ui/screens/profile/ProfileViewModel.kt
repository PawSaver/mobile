package com.pawsaver.app.profile.ui.screens.profile

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.UserProfile
import com.pawsaver.app.profile.domain.usecases.GetProfileUseCase
import com.pawsaver.app.profile.domain.usecases.IsSignedInUseCase
import com.pawsaver.app.profile.domain.usecases.SignOutUseCase
import kotlinx.coroutines.launch

internal class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val isSignedInUseCase: IsSignedInUseCase,
    private val signOutUseCase: SignOutUseCase
) : BaseViewModel<ProfileViewModel.Event, ProfileViewModel.ViewState, ProfileViewModel.Action>() {

    init {
        load()
    }

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.Retry -> load()

            Action.NavigateToMyAds -> sendEvent(Event.NavigateToMyAds)

            Action.NavigateToBookmarks -> sendEvent(Event.NavigateToBookmarks)

            Action.SignOut -> {
                signOutUseCase()
                sendEvent(Event.NavigateToSignIn)
            }
        }
    }

    private fun load() {
        if (!isSignedInUseCase()) {
            updateState { it.copy(isGuest = true, isScreenLoading = false, screenError = null) }
            return
        }
        viewModelScope.launch {
            updateState { it.copy(isGuest = false, isScreenLoading = true, screenError = null) }
            getProfileUseCase()
                .onSuccess { profile ->
                    updateState {
                        it.copy(
                            isScreenLoading = false,
                            screenError = null,
                            profile = profile
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        it.copy(
                            isScreenLoading = false,
                            screenError = error.message.orEmpty()
                        )
                    }
                }
        }
    }

    sealed interface Event {
        data object NavigateToMyAds : Event
        data object NavigateToBookmarks : Event
        data object NavigateToSignIn : Event
    }

    sealed class Action : BaseAction() {
        data object Retry : Action()
        data object NavigateToMyAds : Action()
        data object NavigateToBookmarks : Action()
        data object SignOut : Action()
    }

    data class ViewState(
        val isGuest: Boolean = false,
        val isScreenLoading: Boolean = true,
        val screenError: String? = null,
        val profile: UserProfile? = null,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>()
}
