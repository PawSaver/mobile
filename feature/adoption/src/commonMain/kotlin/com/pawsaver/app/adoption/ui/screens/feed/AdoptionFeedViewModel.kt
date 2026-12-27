package com.pawsaver.app.adoption.ui.screens.feed

import androidx.lifecycle.viewModelScope
import com.pawsaver.app.adoption.domain.usecases.GetAdoptionListingsUseCase
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.data.model.AdoptionFilter
import com.pawsaver.app.data.model.AdoptionListing
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.Gender
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 350L
internal const val MIN_AGE = 0f
internal const val MAX_AGE = 20f
internal const val MIN_WEIGHT = 0f
internal const val MAX_WEIGHT = 100f

internal class AdoptionFeedViewModel(private val getAdoptionListingsUseCase: GetAdoptionListingsUseCase) :
    BaseViewModel<
        AdoptionFeedViewModel.Event,
        AdoptionFeedViewModel.ViewState,
        AdoptionFeedViewModel.Action
        >() {

    private var searchJob: Job? = null

    init {
        loadListings()
    }

    override fun getInitialState(): ViewState = ViewState(onAction = ::sendAction)

    override fun handleAction(action: Action) {
        when (action) {
            is Action.UpdateSearch -> onSearchChanged(action.query)

            is Action.SelectType -> {
                updateState { it.copy(selectedType = action.type) }
                loadListings()
            }

            is Action.SelectGender -> {
                updateState { it.copy(selectedGender = action.gender) }
                loadListings()
            }

            is Action.UpdateWeightRange -> {
                updateState { it.copy(weightRange = action.range) }
                loadListings()
            }

            is Action.UpdateAgeRange -> {
                updateState { it.copy(ageRange = action.range) }
                loadListings()
            }

            Action.ClearFilters -> {
                updateState {
                    it.copy(
                        searchQuery = "",
                        selectedType = null,
                        selectedGender = null,
                        weightRange = MIN_WEIGHT..MAX_WEIGHT,
                        ageRange = MIN_AGE..MAX_AGE
                    )
                }
                loadListings()
            }

            Action.Retry -> loadListings(page = 1, refresh = false)

            Action.Refresh -> loadListings(page = 1, refresh = true)

            Action.LoadMore -> loadMore()

            is Action.OpenDetails -> sendEvent(Event.NavigateToDetails(action.id))
        }
    }

    private fun onSearchChanged(query: String) {
        updateState { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            loadListings()
        }
    }

    private fun loadListings(page: Int = 1, refresh: Boolean = false) {
        val current = state.value
        val filter = buildFilter(current, page)
        viewModelScope.launch {
            updateState {
                if (refresh) {
                    it.copy(isRefreshing = true, feedError = null)
                } else {
                    it.copy(isFeedLoading = true, feedError = null)
                }
            }
            getAdoptionListingsUseCase(filter)
                .onSuccess { result ->
                    updateState {
                        it.copy(
                            isFeedLoading = false,
                            isRefreshing = false,
                            feedError = null,
                            listings = result.results,
                            currentPage = page,
                            hasMore = result.next != null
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
        val filter = buildFilter(current, nextPage)
        viewModelScope.launch {
            updateState { it.copy(isLoadingMore = true) }
            getAdoptionListingsUseCase(filter)
                .onSuccess { result ->
                    updateState { state ->
                        val merged = (state.listings + result.results).distinctBy { it.id }
                        state.copy(
                            isLoadingMore = false,
                            listings = merged,
                            currentPage = nextPage,
                            hasMore = result.next != null
                        )
                    }
                }
                .onFailure {
                    updateState { it.copy(isLoadingMore = false) }
                }
        }
    }

    private fun buildFilter(current: ViewState, page: Int): AdoptionFilter = AdoptionFilter(
        page = page,
        type = current.selectedType,
        gender = current.selectedGender,
        minAge = current.ageRange.start.toInt().takeIf { it > MIN_AGE.toInt() },
        maxAge = current.ageRange.endInclusive.toInt().takeIf { it < MAX_AGE.toInt() },
        minWeight = current.weightRange.start.takeIf { it > MIN_WEIGHT },
        maxWeight = current.weightRange.endInclusive.takeIf { it < MAX_WEIGHT },
        search = current.searchQuery.trim().ifBlank { null }
    )

    sealed interface Event {
        data class NavigateToDetails(val id: Int) : Event
    }

    sealed class Action : BaseAction() {
        data class UpdateSearch(val query: String) : Action()
        data class SelectType(val type: AnimalType?) : Action()
        data class SelectGender(val gender: Gender?) : Action()
        data class UpdateWeightRange(val range: ClosedFloatingPointRange<Float>) : Action()
        data class UpdateAgeRange(val range: ClosedFloatingPointRange<Float>) : Action()
        data object ClearFilters : Action()
        data object Retry : Action()
        data object Refresh : Action()
        data object LoadMore : Action()
        data class OpenDetails(val id: Int) : Action()
    }

    data class ViewState(
        val listings: List<AdoptionListing> = emptyList(),
        val isFeedLoading: Boolean = true,
        val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val currentPage: Int = 1,
        val hasMore: Boolean = false,
        val feedError: String? = null,
        val searchQuery: String = "",
        val selectedType: AnimalType? = null,
        val selectedGender: Gender? = null,
        val weightRange: ClosedFloatingPointRange<Float> = MIN_WEIGHT..MAX_WEIGHT,
        val ageRange: ClosedFloatingPointRange<Float> = MIN_AGE..MAX_AGE,
        override val onAction: (Action) -> Unit = {}
    ) : BaseState<Action>() {
        val hasActiveFilters: Boolean
            get() = searchQuery.isNotBlank() ||
                selectedType != null ||
                selectedGender != null ||
                weightRange != MIN_WEIGHT..MAX_WEIGHT ||
                ageRange != MIN_AGE..MAX_AGE
    }
}
