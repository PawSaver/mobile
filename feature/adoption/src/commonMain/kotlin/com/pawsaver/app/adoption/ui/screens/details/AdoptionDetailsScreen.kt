package com.pawsaver.app.adoption.ui.screens.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.pawsaver.app.adoption.resources.Res
import com.pawsaver.app.adoption.resources.adopt_bookmark_add
import com.pawsaver.app.adoption.resources.adopt_bookmark_remove
import com.pawsaver.app.adoption.resources.adopt_bookmark_removed
import com.pawsaver.app.adoption.resources.adopt_bookmark_saved
import com.pawsaver.app.adoption.resources.adopt_contact_title
import com.pawsaver.app.adoption.resources.adopt_cta
import com.pawsaver.app.adoption.resources.adopt_details_title
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.AppErrorState
import com.pawsaver.app.ui.components.AppPetImage
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.ContactInfoBottomSheet
import com.pawsaver.app.ui.components.PetDetailsSection
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun AdoptionDetailsScreen(id: Int, viewState: AdoptionDetailsViewModel.ViewState) {
    LaunchedEffect(id) {
        viewState.onAction(AdoptionDetailsViewModel.Action.Load(id))
    }

    val detail = viewState.detail
    val screenError = viewState.screenError
    val snackbarHostState = remember { SnackbarHostState() }
    val savedMessage = stringResource(Res.string.adopt_bookmark_saved)
    val removedMessage = stringResource(Res.string.adopt_bookmark_removed)

    LaunchedEffect(viewState.bookmarkFeedback) {
        val feedback = viewState.bookmarkFeedback ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(if (feedback.saved) savedMessage else removedMessage)
        viewState.onAction(AdoptionDetailsViewModel.Action.ClearBookmarkFeedback)
    }

    AppScaffold(
        title = stringResource(Res.string.adopt_details_title),
        onNavigateBack = { viewState.onAction(AdoptionDetailsViewModel.Action.NavigateBack) },
        snackbarHostState = snackbarHostState,
        actions = {
            if (viewState.isAuthenticated && detail != null) {
                IconButton(
                    onClick = { viewState.onAction(AdoptionDetailsViewModel.Action.ToggleBookmark) }
                ) {
                    Icon(
                        imageVector = if (viewState.isBookmarked) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Rounded.BookmarkBorder
                        },
                        contentDescription = stringResource(
                            if (viewState.isBookmarked) {
                                Res.string.adopt_bookmark_remove
                            } else {
                                Res.string.adopt_bookmark_add
                            }
                        )
                    )
                }
            }
        }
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
                    onRetry = { viewState.onAction(AdoptionDetailsViewModel.Action.Retry) }
                )
            }

            detail != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(AppSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.lg)
                ) {
                    AppPetImage(
                        photoUrl = detail.photoUrl,
                        contentDescription = "${detail.name}, ${detail.breed}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(AppLayout.HeroImageHeight)
                    )
                    PetDetailsSection(
                        name = detail.name,
                        breed = detail.breed,
                        type = detail.type,
                        gender = detail.gender,
                        age = detail.age,
                        weight = detail.weight,
                        description = detail.description,
                        listingDate = detail.listingDate,
                        isVaccinated = detail.isVaccinated
                    )
                    AppButton(
                        text = stringResource(Res.string.adopt_cta, detail.name),
                        onClick = { viewState.onAction(AdoptionDetailsViewModel.Action.ShowContactSheet) }
                    )
                    Spacer(modifier = Modifier.height(AppSpacing.md))
                }
                if (viewState.showContactSheet) {
                    ContactInfoBottomSheet(
                        title = stringResource(Res.string.adopt_contact_title),
                        contact = detail.contactInfo,
                        onDismiss = { viewState.onAction(AdoptionDetailsViewModel.Action.HideContactSheet) }
                    )
                }
            }
        }
    }
}
