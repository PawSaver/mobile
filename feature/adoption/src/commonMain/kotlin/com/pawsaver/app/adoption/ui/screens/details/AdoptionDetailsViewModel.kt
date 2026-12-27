package com.pawsaver.app.adoption.ui.screens.details

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.adoption.domain.usecases.GetAdoptionListingDetailUseCase
import com.pawsaver.app.adoption.domain.usecases.IsUserAuthenticatedUseCase
import com.pawsaver.app.adoption.domain.usecases.ToggleBookmarkUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.AdoptionListingDetail
import kotlinx.coroutines.launch

internal class AdoptionDetailsViewModel(
    private val getDetailUseCase: GetAdoptionListingDetailUseCase,
    private val toggleBookmarkUseCase: ToggleBookmarkUseCase,
    private val isUserAuthenticatedUseCase: IsUserAuthenticatedUseCase
) : BaseViewModel<
    AdoptionDetailsViewModel.Event,
    AdoptionDetailsViewModel.ViewState,
    AdoptionDetailsViewModel.Action
    >() {

    override fun getInitialState(): ViewState = ViewState(
        isAuthenticated = isUserAuthenticatedUseCase(),
        onAction = ::sendAction
    )

    override fun handleAction(action: Action) {
        when (action) {
            Action.NavigateBack -> sendEvent(Event.NavigateBack)
            is Action.Load -> loadDetail(action.id)
            Action.Retry -> state.value.listingId?.let(::loadDetail)
            Action.ToggleBookmark -> toggleBookmark()
            Action.ShowContactSheet -> updateState { it.copy(showContactSheet = true) }
            Action.HideContactSheet -> updateState { it.copy(showContactSheet = false) }
            Action.ClearBookmarkFeedback -> updateState { it.copy(bookmarkFeedback = null) }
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
                            detail = detail,
                            isBookmarked = detail.isBookmarked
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

    private fun toggleBookmark() {
        val current = state.value
        val id = current.detail?.id ?: return
        val target = !current.isBookmarked
        viewModelScope.launch {
            toggleBookmarkUseCase(id, target)
                .onSuccess {
                    val nextSeq = (current.bookmarkFeedback?.sequence ?: 0) + 1
                    updateState {
                        it.copy(
                            isBookmarked = target,
                            bookmarkFeedback = BookmarkFeedback(saved = target, sequence = nextSeq)
                        )
                    }
                }
                .onFailure { handleError(it) }
        }
    }

    sealed interface Event {
        data object NavigateBack : Event
    }

    sealed class Action : BaseAction() {
        data object NavigateBack : Action()
        data class Load(val id: Int) : Action()
        data object Retry : Action()
        data object ToggleBookmark : Action()
        data object ShowContactSheet : Action()
        data object HideContactSheet : Action()
        data object ClearBookmarkFeedback : Action()
    }

    data class BookmarkFeedback(val saved: Boolean, val sequence: Int)

    data class ViewState(
        val listingId: Int? = null,
        val detail: AdoptionListingDetail? = null,
        val isBookmarked: Boolean = false,
        val bookmarkFeedback: BookmarkFeedback? = null,
        val isAuthenticated: Boolean = false,
        val isScreenLoading: Boolean = true,
        val screenError: String? = null,
        val showContactSheet: Boolean = false,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>()
}
