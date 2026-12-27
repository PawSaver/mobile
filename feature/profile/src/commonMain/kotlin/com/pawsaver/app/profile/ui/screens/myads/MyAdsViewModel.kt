package com.pawsaver.app.profile.ui.screens.myads

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.profile.domain.usecases.GetMyAdsUseCase
import kotlinx.coroutines.launch

internal class MyAdsViewModel(private val getMyAdsUseCase: GetMyAdsUseCase) :
    BaseViewModel<MyAdsViewModel.Event, MyAdsViewModel.ViewState, MyAdsViewModel.Action>() {

    init {
        load()
    }

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)
            Action.Retry -> load()
            is Action.OpenDetails -> sendEvent(Event.NavigateToAdoptionDetails(action.id))
        }
    }

    private fun load() {
        viewModelScope.launch {
            updateState { it.copy(isScreenLoading = true, screenError = null) }
            getMyAdsUseCase()
                .onSuccess { page ->
                    updateState {
                        it.copy(
                            isScreenLoading = false,
                            screenError = null,
                            listings = page.results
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
        data object NavigateBack : Event
        data class NavigateToAdoptionDetails(val id: Int) : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data object Retry : Action()
        data class OpenDetails(val id: Int) : Action()
    }

    data class ViewState(
        val listings: List<AdoptionListing> = emptyList(),
        val isScreenLoading: Boolean = true,
        val screenError: String? = null,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>()
}
