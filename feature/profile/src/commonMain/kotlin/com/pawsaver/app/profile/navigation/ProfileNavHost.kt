package com.pawsaver.app.profile.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.pawsaver.app.profile.ui.screens.bookmarks.BookmarksScreen
import com.pawsaver.app.profile.ui.screens.bookmarks.BookmarksViewModel
import com.pawsaver.app.profile.ui.screens.myads.MyAdsScreen
import com.pawsaver.app.profile.ui.screens.myads.MyAdsViewModel
import com.pawsaver.app.profile.ui.screens.profile.ProfileScreen
import com.pawsaver.app.profile.ui.screens.profile.ProfileViewModel
import com.pawsaver.app.ui.components.AppScreen
import com.pawsaver.app.ui.navigation.safeNavigateUp
import org.koin.compose.viewmodel.koinViewModel

fun NavGraphBuilder.profileTabGraph(
    onNavigateToMyAds: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToSignIn: () -> Unit
) {
    composable<ProfileRoute> {
        AppScreen(
            viewModel = koinViewModel<ProfileViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    ProfileViewModel.Event.NavigateToMyAds -> onNavigateToMyAds()
                    ProfileViewModel.Event.NavigateToBookmarks -> onNavigateToBookmarks()
                    ProfileViewModel.Event.NavigateToSignIn -> onNavigateToSignIn()
                }
            },
            content = { viewState -> ProfileScreen(viewState = viewState) }
        )
    }
}

fun NavGraphBuilder.profileGlobalGraph(onNavigateToAdoptionDetails: (Int) -> Unit) {
    composable<MyAdsScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<MyAdsViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    MyAdsViewModel.Event.NavigateBack -> safeNavigateUp()
                    is MyAdsViewModel.Event.NavigateToAdoptionDetails -> onNavigateToAdoptionDetails(event.id)
                }
            },
            content = { viewState -> MyAdsScreen(viewState = viewState) }
        )
    }
    composable<BookmarksScreenRoute> {
        AppScreen(
            viewModel = koinViewModel<BookmarksViewModel>(),
            eventsHandler = { event ->
                when (event) {
                    BookmarksViewModel.Event.NavigateBack -> safeNavigateUp()
                    is BookmarksViewModel.Event.NavigateToAdoptionDetails -> onNavigateToAdoptionDetails(event.id)
                }
            },
            content = { viewState -> BookmarksScreen(viewState = viewState) }
        )
    }
}
