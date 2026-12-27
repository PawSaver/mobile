package com.pawsaver.app.lost.ui.screens.details

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.LostListingDetail
import com.pawsaver.app.lost.domain.usecases.GetLostListingDetailUseCase
import kotlinx.coroutines.launch

internal class LostDetailsViewModel(private val getDetailUseCase: GetLostListingDetailUseCase) :
    BaseViewModel<LostDetailsViewModel.Event, LostDetailsViewModel.ViewState, LostDetailsViewModel.Action>() {

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)
            is Action.Load -> loadDetail(action.id)
            Action.Retry -> state.value.listingId?.let(::loadDetail)
            Action.ShowContactSheet -> updateState { it.copy(showContactSheet = true) }
            Action.HideContactSheet -> updateState { it.copy(showContactSheet = false) }
        }
    }

    private fun loadDetail(id: Int) {
        viewModelScope.launch {
            updateState { it.copy(listingId = id, isScreenLoading = true, screenError = null) }
            getDetailUseCase(id)
                .onSuccess { detail ->
                    updateState {
                        it.copy(
                            isScreenLoading = false,
                            screenError = null,
                            detail = detail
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
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class Load(val id: Int) : Action()
        data object Retry : Action()
        data object ShowContactSheet : Action()
        data object HideContactSheet : Action()
    }

    data class ViewState(
        val listingId: Int? = null,
        val detail: LostListingDetail? = null,
        val isScreenLoading: Boolean = true,
        val screenError: String? = null,
        val showContactSheet: Boolean = false,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>()
}
