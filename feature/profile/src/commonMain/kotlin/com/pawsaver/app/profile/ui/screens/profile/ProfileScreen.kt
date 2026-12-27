package com.pawsaver.app.profile.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.common.utils.getInitials
import com.pawsaver.app.data.model.UserProfile
import com.pawsaver.app.profile.resources.Res
import com.pawsaver.app.profile.resources.profile_bookmarks
import com.pawsaver.app.profile.resources.profile_guest_cta
import com.pawsaver.app.profile.resources.profile_guest_subtitle
import com.pawsaver.app.profile.resources.profile_guest_title
import com.pawsaver.app.profile.resources.profile_my_ads
import com.pawsaver.app.profile.resources.profile_section_account
import com.pawsaver.app.profile.resources.profile_section_preferences
import com.pawsaver.app.profile.resources.profile_sign_out
import com.pawsaver.app.profile.resources.profile_sign_out_message
import com.pawsaver.app.profile.resources.profile_sign_out_title
import com.pawsaver.app.ui.components.AppCard
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.AppDialog
import com.pawsaver.app.ui.components.AppEmptyState
import com.pawsaver.app.ui.components.AppErrorState
import com.pawsaver.app.ui.resources.Res as CoreRes
import com.pawsaver.app.ui.resources.core_cancel
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ScreenPreview
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProfileScreen(viewState: ProfileViewModel.ViewState) {
    val screenError = viewState.screenError
    val profile = viewState.profile
    when {
        viewState.isScreenLoading -> AppCircularLoader()

        viewState.isGuest -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AppEmptyState(
                icon = Icons.Rounded.Pets,
                title = stringResource(Res.string.profile_guest_title),
                description = stringResource(Res.string.profile_guest_subtitle),
                actionLabel = stringResource(Res.string.profile_guest_cta),
                onAction = { viewState.onAction(ProfileViewModel.Action.SignOut) }
            )
        }

        screenError != null -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AppErrorState(
                message = screenError,
                onRetry = { viewState.onAction(ProfileViewModel.Action.Retry) }
            )
        }

        profile != null -> SignedInProfileContent(profile = profile, viewState = viewState)
    }
}

@Composable
private fun SignedInProfileContent(profile: UserProfile, viewState: ProfileViewModel.ViewState) {
    var showSignOutConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = AppLayout.MaxContentWidth)
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = AppSpacing.lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(AppLayout.AvatarSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.fullName.getInitials(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(modifier = Modifier.width(AppSpacing.lg))
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xxs)) {
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = profile.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = stringResource(Res.string.profile_section_account),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = AppSpacing.sm, bottom = AppSpacing.xs)
            )
            ProfileMenuItem(
                text = stringResource(Res.string.profile_my_ads),
                icon = Icons.AutoMirrored.Rounded.List,
                onClick = { viewState.onAction(ProfileViewModel.Action.NavigateToMyAds) }
            )
            ProfileMenuItem(
                text = stringResource(Res.string.profile_bookmarks),
                icon = Icons.Rounded.Bookmark,
                onClick = { viewState.onAction(ProfileViewModel.Action.NavigateToBookmarks) }
            )
            Spacer(modifier = Modifier.height(AppSpacing.md))
            Text(
                text = stringResource(Res.string.profile_section_preferences),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = AppSpacing.xs)
            )
            ProfileMenuItem(
                text = stringResource(Res.string.profile_sign_out),
                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                isDestructive = true,
                onClick = { showSignOutConfirm = true }
            )
        }
    }

    if (showSignOutConfirm) {
        AppDialog(
            title = stringResource(Res.string.profile_sign_out_title),
            content = {
                Text(
                    text = stringResource(Res.string.profile_sign_out_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmText = stringResource(Res.string.profile_sign_out),
            dismissText = stringResource(CoreRes.string.core_cancel),
            onConfirm = {
                showSignOutConfirm = false
                viewState.onAction(ProfileViewModel.Action.SignOut)
            },
            onDismiss = { showSignOutConfirm = false }
        )
    }
}

@Composable
private fun ProfileMenuItem(text: String, icon: ImageVector, onClick: () -> Unit, isDestructive: Boolean = false) {
    val iconTint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val textColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    AppCard(
        onClick = onClick,
        contentPadding = AppSpacing.lg
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint
            )
            Spacer(modifier = Modifier.width(AppSpacing.lg))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = textColor,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview
@Composable
private fun GuestProfilePreview() {
    ScreenPreview {
        ProfileScreen(viewState = ProfileViewModel.ViewState(isGuest = true, isScreenLoading = false))
    }
}
