package com.pawsaver.app.main.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.pawsaver.app.adoption.navigation.AddAdoptionListingScreenRoute
import com.pawsaver.app.adoption.navigation.AdoptionDetailsScreenRoute
import com.pawsaver.app.lost.navigation.AddLostListingScreenRoute
import com.pawsaver.app.lost.navigation.LostDetailsScreenRoute
import com.pawsaver.app.main.ui.MainScreen
import com.pawsaver.app.main.ui.MainViewModel
import com.pawsaver.app.profile.navigation.BookmarksScreenRoute
import com.pawsaver.app.profile.navigation.MyAdsScreenRoute
import com.pawsaver.app.ui.components.AppScreen
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.mainGraph(onNavigateToSignIn: () -> Unit) {
    composable<MainScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<MainViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    is MainViewModel.Event.NavigateToAdoptionDetails ->
                        navigate(AdoptionDetailsScreenRoute(event.id))

                    MainViewModel.Event.NavigateToAddAdoption ->
                        navigate(AddAdoptionListingScreenRoute)

                    is MainViewModel.Event.NavigateToLostDetails ->
                        navigate(LostDetailsScreenRoute(event.id))

                    MainViewModel.Event.NavigateToAddLost ->
                        navigate(AddLostListingScreenRoute)

                    MainViewModel.Event.NavigateToMyAds ->
                        navigate(MyAdsScreenRoute)

                    MainViewModel.Event.NavigateToBookmarks ->
                        navigate(BookmarksScreenRoute)

                    MainViewModel.Event.NavigateToSignIn -> onNavigateToSignIn()
                }
            },
            content = { viewState -> MainScreen(viewState = viewState) }
        )
    }
}
