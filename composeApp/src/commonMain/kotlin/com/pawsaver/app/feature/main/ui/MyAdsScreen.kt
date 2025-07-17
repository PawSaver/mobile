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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pawsaver.app.core.ui.components.ThemedDialog
import com.pawsaver.app.core.utils.LoadingDialog
import com.pawsaver.app.feature.main.ui.components.AdoptionPetCard
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAdsScreen(
    onNavigateToAdoptionDetailsScreen: (id: Int) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: MyAdsScreenViewModel = koinViewModel(),
) {
    val myAdsScreenState by viewModel.myAdsScreenState.collectAsStateWithLifecycle()
    val listingItems = when (val state = myAdsScreenState) {
        is MyAdsScreenViewModel.MyAdsScreenState.Success -> state.response.results
        else -> emptyList()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("My Ads") },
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
                    Text("You have no ads submitted.")
                }
            }

            when (val state = myAdsScreenState) {
                MyAdsScreenViewModel.MyAdsScreenState.Loading -> LoadingDialog()
                is MyAdsScreenViewModel.MyAdsScreenState.Error -> {
                    ThemedDialog(state.error.message)
                }

                else -> Unit
            }
        }
    }
}
