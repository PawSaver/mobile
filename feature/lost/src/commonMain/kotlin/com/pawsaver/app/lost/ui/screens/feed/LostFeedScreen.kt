package com.pawsaver.app.lost.ui.screens.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.lost.resources.Res
import com.pawsaver.app.lost.resources.lost_empty_subtitle
import com.pawsaver.app.lost.resources.lost_empty_title
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.AppEmptyState
import com.pawsaver.app.ui.components.AppErrorState
import com.pawsaver.app.ui.components.LostPetCard
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ScreenPreview
import org.jetbrains.compose.resources.stringResource

private const val EXTENDED_GRID_COLUMNS = 2

@Composable
internal fun LostFeedScreenCompact(viewState: LostFeedViewModel.ViewState) {
    LostFeedContent(viewState = viewState, isExtended = false)
}

@Composable
internal fun LostFeedScreenExtended(viewState: LostFeedViewModel.ViewState) {
    LostFeedContent(viewState = viewState, isExtended = true)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LostFeedContent(viewState: LostFeedViewModel.ViewState, isExtended: Boolean) {
    val feedError = viewState.feedError
    when {
        viewState.isFeedLoading -> AppCircularLoader()

        feedError != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AppErrorState(
                message = feedError,
                onRetry = { viewState.onAction(LostFeedViewModel.Action.Retry) }
            )
        }

        else -> PullToRefreshBox(
            isRefreshing = viewState.isRefreshing,
            onRefresh = { viewState.onAction(LostFeedViewModel.Action.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                viewState.listings.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    AppEmptyState(
                        icon = Icons.Rounded.Pets,
                        title = stringResource(Res.string.lost_empty_title),
                        description = stringResource(Res.string.lost_empty_subtitle),
                        iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        iconTint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                isExtended -> LazyVerticalGrid(
                    columns = GridCells.Fixed(EXTENDED_GRID_COLUMNS),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppSpacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
                ) {
                    items(viewState.listings, key = { it.id }) { pet ->
                        LostPetCard(
                            listing = pet,
                            onClick = { viewState.onAction(LostFeedViewModel.Action.OpenDetails(pet.id)) }
                        )
                    }
                    if (viewState.hasMore) {
                        item(span = { GridItemSpan(EXTENDED_GRID_COLUMNS) }) {
                            LostPaginationFooter(
                                itemCount = viewState.listings.size,
                                isLoadingMore = viewState.isLoadingMore,
                                onLoadMore = { viewState.onAction(LostFeedViewModel.Action.LoadMore) }
                            )
                        }
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = AppSpacing.lg,
                        end = AppSpacing.lg,
                        top = AppSpacing.sm,
                        bottom = AppLayout.FabListBottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
                ) {
                    items(viewState.listings, key = { it.id }) { pet ->
                        LostPetCard(
                            listing = pet,
                            onClick = { viewState.onAction(LostFeedViewModel.Action.OpenDetails(pet.id)) }
                        )
                    }
                    if (viewState.hasMore) {
                        item {
                            LostPaginationFooter(
                                itemCount = viewState.listings.size,
                                isLoadingMore = viewState.isLoadingMore,
                                onLoadMore = { viewState.onAction(LostFeedViewModel.Action.LoadMore) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LostPaginationFooter(itemCount: Int, isLoadingMore: Boolean, onLoadMore: () -> Unit) {
    LaunchedEffect(itemCount) {
        onLoadMore()
    }
    if (isLoadingMore) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.md),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

@Preview
@Composable
private fun LostFeedEmptyPreview() {
    ScreenPreview {
        LostFeedScreenCompact(viewState = LostFeedViewModel.ViewState(isFeedLoading = false))
    }
}
