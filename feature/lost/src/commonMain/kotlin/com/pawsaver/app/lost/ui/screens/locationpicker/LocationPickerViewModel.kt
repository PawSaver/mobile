package com.pawsaver.app.lost.ui.screens.locationpicker

import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel

private const val DEFAULT_LAT = 40.181112
private const val DEFAULT_LON = 44.513611

internal class LocationPickerViewModel :
    BaseViewModel<
        LocationPickerViewModel.Event,
        LocationPickerViewModel.ViewState,
        LocationPickerViewModel.Action
        >() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)

            is Action.SelectCoordinates -> updateState {
                it.copy(latitude = action.latitude, longitude = action.longitude)
            }

            Action.Confirm -> sendEvent(Event.LocationConfirmed(state.value.latitude, state.value.longitude))
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
        data class LocationConfirmed(val latitude: Double, val longitude: Double) : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class SelectCoordinates(val latitude: Double, val longitude: Double) : Action()
        data object Confirm : Action()
    }

    data class ViewState(
        val latitude: Double = DEFAULT_LAT,
        val longitude: Double = DEFAULT_LON,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>()
}
