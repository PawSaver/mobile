package com.pawsaver.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.pawsaver.app.common.base.BaseAction
import com.pawsaver.app.common.base.BaseState
import com.pawsaver.app.common.base.BaseViewModel
import com.pawsaver.app.ui.adaptive.rememberIsExpandedWindow
import kotlinx.coroutines.flow.collectLatest

val LocalNavController =
    staticCompositionLocalOf<NavController> { error("No NavController provided") }

@Composable
fun <Event : Any, State : BaseState<Action>, Action : BaseAction> AppScreen(
    viewModel: BaseViewModel<Event, State, Action>,
    eventsHandler: NavController.(Event) -> Unit,
    compactContent: @Composable (State) -> Unit,
    extendedContent: @Composable (State) -> Unit = compactContent
) {
    val viewState by viewModel.state.collectAsStateWithLifecycle()
    val navController = LocalNavController.current
    val errorText by viewModel.error.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isExpanded = rememberIsExpandedWindow()

    LaunchedEffect(viewModel, navController) {
        with(navController) {
            viewModel.events.collectLatest { event ->
                eventsHandler.invoke(this, event)
            }
        }
    }

    if (isExpanded) {
        extendedContent(viewState)
    } else {
        compactContent(viewState)
    }

    if (isLoading) {
        AppBlockingLoader()
    }

    if (errorText.isNotEmpty()) {
        AppErrorDialog(
            text = errorText,
            onDismiss = viewModel::clearError
        )
    }
}

@Composable
fun <Event : Any, State : BaseState<Action>, Action : BaseAction> AppScreen(
    viewModel: BaseViewModel<Event, State, Action>,
    eventsHandler: NavController.(Event) -> Unit,
    content: @Composable (State) -> Unit
) = AppScreen(
    viewModel = viewModel,
    eventsHandler = eventsHandler,
    compactContent = content,
    extendedContent = content
)
