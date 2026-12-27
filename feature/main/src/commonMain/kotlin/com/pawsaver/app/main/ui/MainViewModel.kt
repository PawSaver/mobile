package com.pawsaver.app.main.ui

import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.session.SessionManager

internal class MainViewModel(sessionManager: SessionManager) :
    BaseViewModel<MainViewModel.Event, MainViewModel.ViewState, MainViewModel.Action>() {

    private val signedIn = sessionManager.isAuthenticated

    override fun getInitialState(): ViewState = ViewState(
        isAuthenticated = signedIn,
        onAction = ::sendAction
    )

    override fun handleAction(action: Action) {
        when (action) {
            is Action.OpenAdoptionDetails -> sendEvent(Event.NavigateToAdoptionDetails(action.id))
            Action.OpenAddAdoption -> sendEvent(Event.NavigateToAddAdoption)
            is Action.OpenLostDetails -> sendEvent(Event.NavigateToLostDetails(action.id))
            Action.OpenAddLost -> sendEvent(Event.NavigateToAddLost)
            Action.OpenMyAds -> sendEvent(Event.NavigateToMyAds)
            Action.OpenBookmarks -> sendEvent(Event.NavigateToBookmarks)
            Action.OpenSignIn -> sendEvent(Event.NavigateToSignIn)
        }
    }

    sealed interface Event {
        data class NavigateToAdoptionDetails(val id: Int) : Event
        data object NavigateToAddAdoption : Event
        data class NavigateToLostDetails(val id: Int) : Event
        data object NavigateToAddLost : Event
        data object NavigateToMyAds : Event
        data object NavigateToBookmarks : Event
        data object NavigateToSignIn : Event
    }

    sealed class Action : BaseAction() {
        data class OpenAdoptionDetails(val id: Int) : Action()
        data object OpenAddAdoption : Action()
        data class OpenLostDetails(val id: Int) : Action()
        data object OpenAddLost : Action()
        data object OpenMyAds : Action()
        data object OpenBookmarks : Action()
        data object OpenSignIn : Action()
    }

    data class ViewState(val isAuthenticated: Boolean = false, override val onAction: (Action) -> Unit = {}) :
        BaseState<Action>()
}
