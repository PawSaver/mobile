package com.pawsaver.app.feature.main.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.utils.Loading
import com.pawsaver.app.feature.main.ui.components.LostPetCard
import com.pawsaver.app.resources.Res
import com.pawsaver.app.resources.no_lost_pets
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LostScreen(
    onNavigateToLostDetailsScreen: (id: Int) -> Unit,
    errorHandler: (String, resetState: (() -> Unit)?) -> Unit,
    viewModel: LostScreenViewModel = koinViewModel()
) {

    val lostScreenState by viewModel.lostScreenState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val state = lostScreenState) {
            LostScreenViewModel.LostScreenState.Idle -> Unit
            LostScreenViewModel.LostScreenState.Loading -> Loading()
            is LostScreenViewModel.LostScreenState.Error -> {
                errorHandler.invoke(state.error.message) {
                    viewModel.resetState()
                }
            }

            is LostScreenViewModel.LostScreenState.Success -> {
                val listingItems = state.response.results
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