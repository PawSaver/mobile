package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pawsaver.app.core.utils.koinViewModel
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    onNavigateToAdoptionDetailsScreen: (id: Int) -> Unit,
    onNavigateToAddAdoptionListingScreen: () -> Unit,
    onNavigateToLostDetailsScreen: (id: Int) -> Unit,
    onNavigateToAddLostListingScreen: () -> Unit,
    onNavigateToMyAds: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToSignInScreen: () -> Unit,
    viewModel: MainScreenViewModel = koinViewModel()
) {
    val bottomNavController = rememberNavController()
    val currentBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val isUserSignedIn by viewModel.isUserSignedIn.collectAsState()

    Scaffold(
        bottomBar = { MainBottomNavigationBar(bottomNavController) },
        floatingActionButton = {
            if (isUserSignedIn)
                currentDestination?.let { destination ->
                    when {
                        destination.hasRoute(BottomNavRouting.Home::class) -> {
                            ExtendedFloatingActionButton(
                                onClick = { onNavigateToAddAdoptionListingScreen() },
                                icon = { Icon(Icons.Filled.Add, "Add pet") },
                                text = { Text(text = "Add pet") },
                            )
                        }

                        destination.hasRoute(BottomNavRouting.Lost::class) -> {
                            ExtendedFloatingActionButton(
                                onClick = { onNavigateToAddLostListingScreen() },
                                icon = { Icon(Icons.Filled.Add, "Report pet") },
                                text = { Text(text = "Report pet") },
                            )
                        }
                    }
                }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            BottomNavHost(
                bottomNavController,
                onNavigateToAdoptionDetailsScreen,
                onNavigateToLostDetailsScreen,
                onNavigateToMyAds,
                onNavigateToBookmarks,
                onNavigateToSignInScreen,
            ) { message, handler ->
                scope.launch {
                    val result = snackbarHostState.showSnackbar(message)
                    if (result == SnackbarResult.Dismissed) {
                        handler?.invoke()
                    }
                }
            }
        }
    }
}