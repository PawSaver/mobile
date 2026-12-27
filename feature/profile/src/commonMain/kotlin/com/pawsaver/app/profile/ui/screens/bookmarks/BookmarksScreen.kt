package com.pawsaver.app.profile.ui.screens.bookmarks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pawsaver.app.profile.resources.Res
import com.pawsaver.app.profile.resources.profile_bookmarks_empty_subtitle
import com.pawsaver.app.profile.resources.profile_bookmarks_empty_title
import com.pawsaver.app.profile.resources.profile_bookmarks_title
import com.pawsaver.app.ui.components.AdoptionPetCard
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.AppEmptyState
import com.pawsaver.app.ui.components.AppErrorState
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun BookmarksScreen(viewState: BookmarksViewModel.ViewState) {
    val screenError = viewState.screenError
    AppScaffold(
        title = stringResource(Res.string.profile_bookmarks_title),
        onNavigateBack = { viewState.onAction(BookmarksViewModel.Action.NavigateBack) }
    ) { padding ->
        when {
            viewState.isScreenLoading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                AppCircularLoader()
            }

            screenError != null -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                AppErrorState(
                    message = screenError,
                    onRetry = { viewState.onAction(BookmarksViewModel.Action.Retry) }
                )
            }

            viewState.listings.isEmpty() -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                AppEmptyState(
                    icon = Icons.Rounded.BookmarkBorder,
                    title = stringResource(Res.string.profile_bookmarks_empty_title),
                    description = stringResource(Res.string.profile_bookmarks_empty_subtitle)
                )
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(AppSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
                items(viewState.listings, key = { it.id }) { pet ->
                    AdoptionPetCard(
                        listing = pet,
                        onClick = { viewState.onAction(BookmarksViewModel.Action.OpenDetails(pet.id)) }
                    )
                }
            }
        }
    }
}
