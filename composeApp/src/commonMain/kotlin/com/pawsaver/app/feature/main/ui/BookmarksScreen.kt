package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.ui.components.MinimalDialog
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.feature.main.ui.components.AdoptionPetCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksScreen(
    onNavigateToAdoptionDetailsScreen: (id: Int) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: BookmarksScreenViewModel = koinViewModel(),
) {
    val bookmarksScreenState by viewModel.bookmarksScreenState.collectAsState()
    val listingItems =
        when (val state = bookmarksScreenState) {
            is BookmarksScreenViewModel.BookmarksScreenState.Success -> state.response.results
            else -> emptyList()
        }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Bookmarks") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (listingItems.isNotEmpty()) {
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                ) {
                    items(listingItems) {
                        AdoptionPetCard(it) {
                            onNavigateToAdoptionDetailsScreen(it.id)
                        }
                    }
                }
            } else {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("No ads bookmarked")
                }
            }

            when (bookmarksScreenState) {
                BookmarksScreenViewModel.BookmarksScreenState.Loading -> Loading()
                is BookmarksScreenViewModel.BookmarksScreenState.Error -> {
                    val errorMessage =
                        (bookmarksScreenState as BookmarksScreenViewModel.BookmarksScreenState.Error).error.message
                    MinimalDialog(errorMessage)
                }

                else -> Unit
            }
        }
    }
}
