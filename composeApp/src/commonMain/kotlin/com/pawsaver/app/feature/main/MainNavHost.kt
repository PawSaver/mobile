package com.pawsaver.app.feature.main

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.pawsaver.app.feature.login.ui.LoginRouting
import com.pawsaver.app.feature.main.ui.AddAdoptionListingScreen
import com.pawsaver.app.feature.main.ui.AddLostListingScreen
import com.pawsaver.app.feature.main.ui.AdoptionDetailsScreen
import com.pawsaver.app.feature.main.ui.LocationPickerScreen
import com.pawsaver.app.feature.main.ui.LostDetailsScreen
import com.pawsaver.app.feature.main.ui.MyAdsScreen
import kotlinx.serialization.Serializable

sealed interface MainRouting {
    @Serializable
    data object Main : MainRouting

    @Serializable
    data class AdoptionDetailsScreen(
        val id: Int,
    ) : MainRouting

    @Serializable
    data object AddAdoptionListingScreen : MainRouting

    @Serializable
    data class LostDetailsScreen(
        val id: Int,
    ) : MainRouting

    @Serializable
    data object AddLostListingScreen : MainRouting

    @Serializable
    data object LocationPickerScreen : MainRouting

    @Serializable
    data object MyAdsScreen : MainRouting

    @Serializable
    data object BookmarksScreen : MainRouting
}

fun NavGraphBuilder.mainRouting(navController: NavHostController) {
    composable<MainRouting.Main> {
        MainScreen(
            onNavigateToAdoptionDetailsScreen = { id ->
                navController.navigate(MainRouting.AdoptionDetailsScreen(id))
            },
            onNavigateToAddAdoptionListingScreen = {
                navController.navigate(MainRouting.AddAdoptionListingScreen)
            },
            onNavigateToLostDetailsScreen = { id ->
                navController.navigate(MainRouting.LostDetailsScreen(id))
            },
            onNavigateToAddLostListingScreen = {
                navController.navigate(MainRouting.AddLostListingScreen)
            },
            onNavigateToMyAds = {
                navController.navigate(MainRouting.MyAdsScreen)
            },
            onNavigateToBookmarks = {
            },
            onNavigateToSignInScreen = {
                navController.navigate(LoginRouting.SignIn) {
                    popUpTo(navController.graph.startDestinationId) {
                        inclusive = true
                    }
                }
            },
        )
    }

    composable<MainRouting.AdoptionDetailsScreen> { backStackEntry ->
        val id = backStackEntry.toRoute<MainRouting.AdoptionDetailsScreen>().id
        AdoptionDetailsScreen(
            id = id,
            onNavigateBack = { navController.navigateUp() },
        )
    }

    composable<MainRouting.AddAdoptionListingScreen> {
        AddAdoptionListingScreen(
            onNavigateBack = { navController.navigateUp() },
        )
    }

    composable<MainRouting.LostDetailsScreen> { backStackEntry ->
        val id = backStackEntry.toRoute<MainRouting.LostDetailsScreen>().id
        LostDetailsScreen(
            id = id,
            onNavigateBack = { navController.navigateUp() },
        )
    }

    composable<MainRouting.AddLostListingScreen> { backStackEntry ->
        val (latitude, longitude) = (
            backStackEntry.savedStateHandle.get<Double>("latitude") to
                backStackEntry.savedStateHandle.get<Double>(
                    "longitude",
                )
        )
        AddLostListingScreen(
            latitude,
            longitude,
            onNavigateBack = { navController.navigateUp() },
            onNavigateToLocationPicker = {
                navController.navigate(MainRouting.LocationPickerScreen)
            },
        )
    }

    composable<MainRouting.LocationPickerScreen> {
        LocationPickerScreen(
            onNavigateBack = { navController.navigateUp() },
            onLocationSelected = { latitude, longitude ->
                navController.previousBackStackEntry?.savedStateHandle?.let {
                    it["latitude"] = latitude
                    it["longitude"] = longitude
                }
                navController.navigateUp()
            },
        )
    }

    composable<MainRouting.MyAdsScreen> {
        MyAdsScreen(
            onNavigateToAdoptionDetailsScreen = { id ->
                navController.navigate(MainRouting.AdoptionDetailsScreen(id))
            },
            onNavigateBack = { navController.navigateUp() },
        )
    }
}
