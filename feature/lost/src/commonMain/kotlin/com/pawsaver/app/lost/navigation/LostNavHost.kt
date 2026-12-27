package com.pawsaver.app.lost.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.pawsaver.app.lost.ui.screens.add.AddLostListingScreen
import com.pawsaver.app.lost.ui.screens.add.AddLostListingViewModel
import com.pawsaver.app.lost.ui.screens.details.LostDetailsScreen
import com.pawsaver.app.lost.ui.screens.details.LostDetailsViewModel
import com.pawsaver.app.lost.ui.screens.feed.LostFeedScreenCompact
import com.pawsaver.app.lost.ui.screens.feed.LostFeedScreenExtended
import com.pawsaver.app.lost.ui.screens.feed.LostFeedViewModel
import com.pawsaver.app.lost.ui.screens.locationpicker.LocationPickerScreen
import com.pawsaver.app.lost.ui.screens.locationpicker.LocationPickerViewModel
import com.pawsaver.app.ui.components.AppScreen
import com.pawsaver.app.ui.navigation.safeNavigateUp
import org.koin.compose.viewmodel.koinViewModel

private const val KEY_LAT = "picked_latitude"
private const val KEY_LON = "picked_longitude"

fun NavGraphBuilder.lostTabGraph(onNavigateToDetails: (Int) -> Unit) {
    composable<LostFeedRoute> {
        AppScreen(
            viewModel = koinViewModel<LostFeedViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    is LostFeedViewModel.Event.NavigateToDetails -> onNavigateToDetails(event.id)
                }
            },
            compactContent = { viewState -> LostFeedScreenCompact(viewState = viewState) },
            extendedContent = { viewState -> LostFeedScreenExtended(viewState = viewState) }
        )
    }
}

fun NavGraphBuilder.lostGlobalGraph() {
    composable<LostDetailsScreenRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<LostDetailsScreenRoute>()
        AppScreen(
            viewModel = koinViewModel<LostDetailsViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    LostDetailsViewModel.Event.NavigateBack -> safeNavigateUp()
                }
            },
            content = { viewState -> LostDetailsScreen(id = route.id, viewState = viewState) }
        )
    }
    composable<AddLostListingScreenRoute> { backStackEntry ->
        val lat = backStackEntry.savedStateHandle.get<Double>(KEY_LAT)
        val lon = backStackEntry.savedStateHandle.get<Double>(KEY_LON)
        AppScreen(
            viewModel = koinViewModel<AddLostListingViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    AddLostListingViewModel.Event.NavigateBack -> safeNavigateUp()
                    AddLostListingViewModel.Event.NavigateToLocationPicker -> navigate(LocationPickerScreenRoute)
                    AddLostListingViewModel.Event.Published -> safeNavigateUp()
                }
            },
            content = { viewState ->
                AddLostListingScreen(pickedLatitude = lat, pickedLongitude = lon, viewState = viewState)
            }
        )
    }
    composable<LocationPickerScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<LocationPickerViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    LocationPickerViewModel.Event.NavigateBack -> safeNavigateUp()

                    is LocationPickerViewModel.Event.LocationConfirmed -> {
                        previousBackStackEntry?.savedStateHandle?.let { handle ->
                            handle[KEY_LAT] = event.latitude
                            handle[KEY_LON] = event.longitude
                        }
                        safeNavigateUp()
                    }
                }
            },
            content = { viewState -> LocationPickerScreen(viewState = viewState) }
        )
    }
}
