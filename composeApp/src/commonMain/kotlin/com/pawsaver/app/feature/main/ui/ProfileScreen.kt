package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.getInitials
import com.pawsaver.app.core.utils.koinViewModel

@Composable
fun ProfileScreen(
    onNavigateToMyAds: () -> Unit,
    onNavigateToBookmarks: () -> Unit,
    onNavigateToSignIn: () -> Unit,
    errorHandler: (String, resetState: (() -> Unit)?) -> Unit,
    viewModel: ProfileScreenViewModel = koinViewModel(),
) {
    val profileScreenState by viewModel.profileScreenState.collectAsState()

    when (profileScreenState) {
        ProfileScreenViewModel.ProfileScreenState.Idle -> Unit
        ProfileScreenViewModel.ProfileScreenState.Guest -> {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Welcome! Please sign in or create an account to access your profile and save your favorite pets.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.signOut()
                        onNavigateToSignIn.invoke()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Account or Sign In")
                }
            }
        }

        ProfileScreenViewModel.ProfileScreenState.Loading -> Loading()
        is ProfileScreenViewModel.ProfileScreenState.Success -> {
            val user =
                (profileScreenState as ProfileScreenViewModel.ProfileScreenState.Success).response
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Color.Gray),
                        ) {
                            Text(
                                text = user.fullName.getInitials(),
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = user.fullName, style = MaterialTheme.typography.titleLarge)
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "My Account",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        ProfileOption(
                            text = "My Ads",
                            icon = Icons.AutoMirrored.Filled.List,
                            onClick = { onNavigateToMyAds.invoke() },
                        )
                        HorizontalDivider()
                        ProfileOption(
                            text = "Bookmarked Pets",
                            icon = Icons.Default.Bookmark,
                            onClick = { onNavigateToBookmarks.invoke() },
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Settings",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                        ProfileOption(
                            text = "Sign Out",
                            icon = Icons.AutoMirrored.Filled.ExitToApp,
                            onClick = {
                                viewModel.signOut()
                                onNavigateToSignIn.invoke()
                            },
                        )
                    }
                }
            }
        }

        is ProfileScreenViewModel.ProfileScreenState.Error -> {
            val errorMessage =
                (profileScreenState as ProfileScreenViewModel.ProfileScreenState.Error).error.message
            errorHandler.invoke(errorMessage) {
                viewModel.resetState()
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.Gray)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = text)
        Spacer(modifier = Modifier.weight(1f))
        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}