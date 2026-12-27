package com.pawsaver.app.adoption.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.pawsaver.app.adoption.ui.screens.add.AddAdoptionListingScreen
import com.pawsaver.app.adoption.ui.screens.add.AddAdoptionListingViewModel
import com.pawsaver.app.adoption.ui.screens.details.AdoptionDetailsScreen
import com.pawsaver.app.adoption.ui.screens.details.AdoptionDetailsViewModel
import com.pawsaver.app.adoption.ui.screens.feed.AdoptionFeedScreenCompact
import com.pawsaver.app.adoption.ui.screens.feed.AdoptionFeedScreenExtended
import com.pawsaver.app.adoption.ui.screens.feed.AdoptionFeedViewModel
import com.pawsaver.app.ui.components.AppScreen
import com.pawsaver.app.ui.navigation.safeNavigateUp
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.adoptionTabGraph(onNavigateToDetails: (Int) -> Unit) {
    composable<AdoptionFeedRoute> {
        AppScreen(
            viewModel = koinViewModel<AdoptionFeedViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    is AdoptionFeedViewModel.Event.NavigateToDetails -> onNavigateToDetails(event.id)
                }
            },
            compactContent = { viewState -> AdoptionFeedScreenCompact(viewState = viewState) },
            extendedContent = { viewState -> AdoptionFeedScreenExtended(viewState = viewState) }
        )
    }
}

fun NavGraphBuilder.adoptionGlobalGraph() {
    composable<AdoptionDetailsScreenRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<AdoptionDetailsScreenRoute>()
        AppScreen(
            viewModel = koinViewModel<AdoptionDetailsViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    AdoptionDetailsViewModel.Event.NavigateBack -> safeNavigateUp()
                }
            },
            content = { viewState -> AdoptionDetailsScreen(id = route.id, viewState = viewState) }
        )
    }
    composable<AddAdoptionListingScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<AddAdoptionListingViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    AddAdoptionListingViewModel.Event.NavigateBack -> safeNavigateUp()
                    AddAdoptionListingViewModel.Event.Published -> safeNavigateUp()
                }
            },
            content = { viewState -> AddAdoptionListingScreen(viewState = viewState) }
        )
    }
}
