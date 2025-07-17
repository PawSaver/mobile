package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.ui.components.ThemedButton
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.getInitials
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.profile_screen_bookmarked_pets
import com.pawsaver.app.resources.profile_screen_guest_sign_in
import com.pawsaver.app.resources.profile_screen_guest_title
import com.pawsaver.app.resources.profile_screen_my_account
import com.pawsaver.app.resources.profile_screen_my_ads
import com.pawsaver.app.resources.profile_screen_settings
import com.pawsaver.app.resources.profile_screen_sign_out
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfileScreen(
    onNavigateToMyAds: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToSignIn: () -> Unit,
    errorHandler: (String, resetState: (() -> Unit)?) -> Unit,
    viewModel: ProfileScreenViewModel = koinViewModel(),
) {
    val profileScreenState by viewModel.profileScreenState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val state = profileScreenState) {
            ProfileScreenViewModel.ProfileScreenState.Idle -> Unit
            ProfileScreenViewModel.ProfileScreenState.Guest -> {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(Res.string.profile_screen_guest_title),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(24.dp))
                ThemedButton(
                    text = stringResource(Res.string.profile_screen_guest_sign_in),
                    onClick = {
                        viewModel.signOut()
                        onNavigateToSignIn.invoke()
                    }
                )
                Spacer(modifier = Modifier.weight(1f))
            }

            ProfileScreenViewModel.ProfileScreenState.Loading -> Loading()
            is ProfileScreenViewModel.ProfileScreenState.Success -> {
                val user = state.response
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    ) {
                        Text(
                            text = user.fullName.getInitials(),
                            modifier = Modifier.align(Alignment.Center),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.profile_screen_my_account),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp, start = 8.dp),
                    )
                    ProfileOption(
                        text = stringResource(Res.string.profile_screen_my_ads),
                        icon = Icons.AutoMirrored.Filled.List,
                        onClick = { onNavigateToMyAds.invoke() },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileOption(
                        text = stringResource(Res.string.profile_screen_bookmarked_pets),
                        icon = Icons.Default.Bookmark,
                        onClick = { onNavigateToBookmarks.invoke() },
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(Res.string.profile_screen_settings),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp, start = 8.dp),
                    )
                    ProfileOption(
                        text = stringResource(Res.string.profile_screen_sign_out),
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        onClick = {
                            viewModel.signOut()
                            onNavigateToSignIn.invoke()
                        },
                    )
                }
            }

            is ProfileScreenViewModel.ProfileScreenState.Error -> {
                errorHandler.invoke(state.error.message) {
                    viewModel.resetState()
                }
            }
        }
    }
}

@Composable
fun ProfileOption(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .padding(
                    vertical = 16.dp,
                    horizontal = 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}