package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pawsaver.app.core.ui.components.MinimalDialog
import com.pawsaver.app.core.utils.LoadingV2
import com.pawsaver.app.core.utils.koinViewModel
import com.pawsaver.app.feature.main.ui.components.LostPetCard
import org.jetbrains.compose.resources.stringResource
import pawsaver.composeapp.generated.resources.Res
import pawsaver.composeapp.generated.resources.no_lost_pets

@Composable
fun LostScreen(
    onNavigateToLostDetailsScreen: (id: Int) -> Unit,
    errorHandler: (String, resetState: (() -> Unit)?) -> Unit,
    viewModel: LostScreenViewModel = koinViewModel()
) {

    val lostScreenState by viewModel.lostScreenState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (lostScreenState) {
            LostScreenViewModel.LostScreenState.Idle -> Unit
            LostScreenViewModel.LostScreenState.Loading -> LoadingV2()

            is LostScreenViewModel.LostScreenState.Error -> {
                val errorMessage =
                    (lostScreenState as LostScreenViewModel.LostScreenState.Error).error.message
                errorHandler.invoke(errorMessage) {
                    viewModel.resetState()
                }
            }

            is LostScreenViewModel.LostScreenState.Success -> {
                val listingItems =
                    (lostScreenState as LostScreenViewModel.LostScreenState.Success).response.results
                if (listingItems.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        items(listingItems) {
                            LostPetCard(it) {
                                onNavigateToLostDetailsScreen(it.id)
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.no_lost_pets))
                    }
                }
            }
        }
    }
}