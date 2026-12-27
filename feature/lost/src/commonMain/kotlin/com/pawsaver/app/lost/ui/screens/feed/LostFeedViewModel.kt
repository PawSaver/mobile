package com.pawsaver.app.lost.ui.screens.feed

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.LostListing
import com.pawsaver.app.lost.domain.usecases.GetLostListingsUseCase
import kotlinx.coroutines.launch

internal class LostFeedViewModel(private val getLostListingsUseCase: GetLostListingsUseCase) :
    BaseViewModel<LostFeedViewModel.Event, LostFeedViewModel.ViewState, LostFeedViewModel.Action>() {

    init {
        loadListings()
    }

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            Action.Retry -> loadListings(refresh = false)
            Action.Refresh -> loadListings(refresh = true)
            Action.LoadMore -> loadMore()
            is Action.OpenDetails -> sendEvent(Event.NavigateToDetails(action.id))
        }
    }

    private fun loadListings(refresh: Boolean = false) {
        viewModelScope.launch {
            updateState {
                if (refresh) {
                    it.copy(isRefreshing = true, feedError = null)
                } else {
                    it.copy(isFeedLoading = true, feedError = null)
                }
            }
            getLostListingsUseCase(page = 1)
                .onSuccess { page ->
                    updateState {
                        it.copy(
                            isFeedLoading = false,
                            isRefreshing = false,
                            feedError = null,
                            listings = page.results,
                            currentPage = 1,
                            hasMore = page.next != null
                        )
                    }
                }
                .onFailure { error ->
                    updateState {
                        it.copy(
                            isFeedLoading = false,
                            isRefreshing = false,
                            feedError = if (refresh && it.listings.isNotEmpty()) null else error.message.orEmpty()
                        )
                    }
                }
        }
    }

    private fun loadMore() {
        val current = state.value
        if (current.isFeedLoading || current.isRefreshing || current.isLoadingMore || !current.hasMore) return
        val nextPage = current.currentPage + 1
        viewModelScope.launch {
            updateState { it.copy(isLoadingMore = true) }
            getLostListingsUseCase(page = nextPage)
                .onSuccess { page ->
                    updateState { state ->
                        val merged = (state.listings + page.results).distinctBy { it.id }
                        state.copy(
                            isLoadingMore = false,
                            listings = merged,
                            currentPage = nextPage,
                            hasMore = page.next != null
                        )
                    }
                }
                .onFailure {
                    updateState { it.copy(isLoadingMore = false) }
                }
        }
    }

    sealed interface Event {
        data class NavigateToDetails(val id: Int) : Event
    }

    sealed class Action : BaseAction() {
        data object Retry : Action()
        data object Refresh : Action()
        data object LoadMore : Action()
        data class OpenDetails(val id: Int) : Action()
    }

    data class ViewState(
        val listings: List<LostListing> = emptyList(),
        val isFeedLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val currentPage: Int = 1,
        val hasMore: Boolean = false,
        val feedError: String? = null,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>()
}
