package com.pawsaver.app.main.ui

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.pawsaver.app.adoption.navigation.AdoptionFeedRoute
import com.pawsaver.app.adoption.navigation.adoptionTabGraph
import com.pawsaver.app.lost.navigation.lostTabGraph
import com.pawsaver.app.main.navigation.MainTab
import com.pawsaver.app.main.resources.Res
import com.pawsaver.app.main.resources.main_fab_add_pet
import com.pawsaver.app.main.resources.main_fab_report_pet
import com.pawsaver.app.profile.navigation.profileTabGraph
import com.pawsaver.app.ui.adaptive.rememberIsExpandedWindow
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.theme.AppMotion
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun MainScreen(viewState: MainViewModel.ViewState) {
    val isExpanded = rememberIsExpandedWindow()
    MainScreenContent(viewState = viewState, isExpanded = isExpanded)
}

@Composable
private fun MainScreenContent(viewState: MainViewModel.ViewState, isExpanded: Boolean) {
    val tabNavController = rememberNavController()
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentTab = MainTab.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
    } ?: MainTab.ADOPT

    AppScaffold(
        title = stringResource(currentTab.labelRes),
        bottomBar = {
            if (!isExpanded) {
                MainBottomBar(
                    currentDestination = currentDestination,
                    onSelectTab = { tab -> navigateToTab(tabNavController, tab) }
                )
            }
        },
        floatingActionButton = {
            if (!isExpanded && viewState.isAuthenticated) {
                MainFab(currentTab = currentTab, onAction = viewState.onAction)
            }
        }
    ) { padding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isExpanded) {
                MainSideRail(
                    currentTab = currentTab,
                    currentDestination = currentDestination,
                    isAuthenticated = viewState.isAuthenticated,
                    onSelectTab = { tab -> navigateToTab(tabNavController, tab) },
                    onAction = viewState.onAction
                )
            }
            NavHost(
                navController = tabNavController,
                startDestination = AdoptionFeedRoute,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                enterTransition = { fadeIn(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS)) },
                exitTransition = { fadeOut(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS)) },
                popEnterTransition = { fadeIn(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS)) },
                popExitTransition = { fadeOut(animationSpec = tween(AppMotion.TAB_FADE_DURATION_MS)) }
            ) {
                adoptionTabGraph(
                    onNavigateToDetails = { id -> viewState.onAction(MainViewModel.Action.OpenAdoptionDetails(id)) }
                )
                lostTabGraph(
                    onNavigateToDetails = { id -> viewState.onAction(MainViewModel.Action.OpenLostDetails(id)) }
                )
                profileTabGraph(
                    onNavigateToMyAds = { viewState.onAction(MainViewModel.Action.OpenMyAds) },
                    onNavigateToBookmarks = { viewState.onAction(MainViewModel.Action.OpenBookmarks) },
                    onNavigateToSignIn = { viewState.onAction(MainViewModel.Action.OpenSignIn) }
                )
            }
        }
    }
}

@Composable
private fun MainBottomBar(currentDestination: NavDestination?, onSelectTab: (MainTab) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = NavigationBarDefaults.windowInsets
    ) {
        MainTab.entries.forEach { tab ->
            val selected = currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                label = { Text(text = label, maxLines = 1) },
                alwaysShowLabel = true
            )
        }
    }
}

@Composable
private fun MainSideRail(
    currentTab: MainTab,
    currentDestination: NavDestination?,
    isAuthenticated: Boolean,
    onSelectTab: (MainTab) -> Unit,
    onAction: (MainViewModel.Action) -> Unit
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = WindowInsets(0),
        header = {
            if (isAuthenticated && currentTab != MainTab.PROFILE) {
                val (labelRes, action) = if (currentTab == MainTab.ADOPT) {
                    Res.string.main_fab_add_pet to MainViewModel.Action.OpenAddAdoption
                } else {
                    Res.string.main_fab_report_pet to MainViewModel.Action.OpenAddLost
                }
                FloatingActionButton(onClick = { onAction(action) }) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = stringResource(labelRes))
                }
            }
        }
    ) {
        Spacer(modifier = Modifier.weight(1f))
        MainTab.entries.forEach { tab ->
            val selected = currentDestination?.hierarchy?.any { it.hasRoute(tab.route::class) } == true
            val label = stringResource(tab.labelRes)
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = tab.icon, contentDescription = null) },
                label = { Text(text = label, maxLines = 1) }
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MainFab(currentTab: MainTab, onAction: (MainViewModel.Action) -> Unit) {
    when (currentTab) {
        MainTab.ADOPT -> ExtendedFloatingActionButton(
            onClick = { onAction(MainViewModel.Action.OpenAddAdoption) },
            icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
            text = { Text(text = stringResource(Res.string.main_fab_add_pet)) },
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )

        MainTab.LOST -> ExtendedFloatingActionButton(
            onClick = { onAction(MainViewModel.Action.OpenAddLost) },
            icon = { Icon(imageVector = Icons.Rounded.Add, contentDescription = null) },
            text = { Text(text = stringResource(Res.string.main_fab_report_pet)) },
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )

        MainTab.PROFILE -> Unit
    }
}

private fun navigateToTab(navController: NavHostController, tab: MainTab) {
    navController.navigate(tab.route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
