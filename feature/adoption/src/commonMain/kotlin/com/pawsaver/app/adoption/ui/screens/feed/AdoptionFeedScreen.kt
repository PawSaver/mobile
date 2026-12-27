package com.pawsaver.app.adoption.ui.screens.feed

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pawsaver.app.adoption.resources.Res
import com.pawsaver.app.adoption.resources.adopt_clear_search
import com.pawsaver.app.adoption.resources.adopt_empty_filter_subtitle
import com.pawsaver.app.adoption.resources.adopt_empty_filter_title
import com.pawsaver.app.adoption.resources.adopt_empty_subtitle
import com.pawsaver.app.adoption.resources.adopt_empty_title
import com.pawsaver.app.adoption.resources.adopt_filter_age
import com.pawsaver.app.adoption.resources.adopt_filter_age_title
import com.pawsaver.app.adoption.resources.adopt_filter_clear
import com.pawsaver.app.adoption.resources.adopt_filter_gender
import com.pawsaver.app.adoption.resources.adopt_filter_gender_title
import com.pawsaver.app.adoption.resources.adopt_filter_gender_value
import com.pawsaver.app.adoption.resources.adopt_filter_type
import com.pawsaver.app.adoption.resources.adopt_filter_type_title
import com.pawsaver.app.adoption.resources.adopt_filter_type_value
import com.pawsaver.app.adoption.resources.adopt_filter_weight
import com.pawsaver.app.adoption.resources.adopt_filter_weight_title
import com.pawsaver.app.adoption.resources.adopt_search
import com.pawsaver.app.data.model.AnimalType
import com.pawsaver.app.data.model.Gender
import com.pawsaver.app.ui.components.AdoptionPetCard
import com.pawsaver.app.ui.components.AppCircularLoader
import com.pawsaver.app.ui.components.AppDialog
import com.pawsaver.app.ui.components.AppEmptyState
import com.pawsaver.app.ui.components.AppErrorState
import com.pawsaver.app.ui.components.AppTextInput
import com.pawsaver.app.ui.resources.Res as CoreRes
import com.pawsaver.app.ui.resources.core_apply
import com.pawsaver.app.ui.theme.AppLayout
import com.pawsaver.app.ui.theme.AppSpacing
import com.pawsaver.app.ui.utils.ScreenPreview
import org.jetbrains.compose.resources.stringResource

private const val EXTENDED_GRID_COLUMNS = 2

@Composable
internal fun AdoptionFeedScreenCompact(viewState: AdoptionFeedViewModel.ViewState) {
    AdoptionFeedContent(viewState = viewState, isExtended = false)
}

@Composable
internal fun AdoptionFeedScreenExtended(viewState: AdoptionFeedViewModel.ViewState) {
    AdoptionFeedContent(viewState = viewState, isExtended = true)
}

@Composable
private fun AdoptionFeedContent(viewState: AdoptionFeedViewModel.ViewState, isExtended: Boolean) {
    var showTypeDialog by remember { mutableStateOf(false) }
    var showGenderDialog by remember { mutableStateOf(false) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showAgeDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTextInput(
            value = viewState.searchQuery,
            onValueChange = { viewState.onAction(AdoptionFeedViewModel.Action.UpdateSearch(it)) },
            label = stringResource(Res.string.adopt_search),
            modifier = Modifier.padding(horizontal = AppSpacing.lg, vertical = AppSpacing.sm),
            leadingIcon = { Icon(imageVector = Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (viewState.searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewState.onAction(AdoptionFeedViewModel.Action.UpdateSearch("")) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = stringResource(Res.string.adopt_clear_search)
                        )
                    }
                }
            }
        )
        FilterChipRow(
            viewState = viewState,
            onOpenType = { showTypeDialog = true },
            onOpenGender = { showGenderDialog = true },
            onOpenWeight = { showWeightDialog = true },
            onOpenAge = { showAgeDialog = true }
        )
        FeedBody(viewState = viewState, isExtended = isExtended)
    }

    if (showTypeDialog) {
        SingleChoiceFilterDialog(
            title = stringResource(Res.string.adopt_filter_type_title),
            options = AnimalType.entries,
            selected = viewState.selectedType,
            labelOf = { it.prettyName() },
            onSelect = {
                viewState.onAction(AdoptionFeedViewModel.Action.SelectType(it))
                showTypeDialog = false
            },
            onDismiss = { showTypeDialog = false }
        )
    }
    if (showGenderDialog) {
        SingleChoiceFilterDialog(
            title = stringResource(Res.string.adopt_filter_gender_title),
            options = Gender.entries,
            selected = viewState.selectedGender,
            labelOf = { it.prettyName() },
            onSelect = {
                viewState.onAction(AdoptionFeedViewModel.Action.SelectGender(it))
                showGenderDialog = false
            },
            onDismiss = { showGenderDialog = false }
        )
    }
    if (showWeightDialog) {
        RangeFilterDialog(
            title = stringResource(Res.string.adopt_filter_weight_title),
            valueRange = MIN_WEIGHT..MAX_WEIGHT,
            initialRange = viewState.weightRange,
            formatLabel = { r ->
                stringResource(Res.string.adopt_filter_weight, r.start.toInt(), r.endInclusive.toInt())
            },
            onApply = {
                viewState.onAction(AdoptionFeedViewModel.Action.UpdateWeightRange(it))
                showWeightDialog = false
            },
            onDismiss = { showWeightDialog = false }
        )
    }
    if (showAgeDialog) {
        RangeFilterDialog(
            title = stringResource(Res.string.adopt_filter_age_title),
            valueRange = MIN_AGE..MAX_AGE,
            initialRange = viewState.ageRange,
            formatLabel = { r ->
                stringResource(Res.string.adopt_filter_age, r.start.toInt(), r.endInclusive.toInt())
            },
            onApply = {
                viewState.onAction(AdoptionFeedViewModel.Action.UpdateAgeRange(it))
                showAgeDialog = false
            },
            onDismiss = { showAgeDialog = false }
        )
    }
}

@Composable
private fun FilterChipRow(
    viewState: AdoptionFeedViewModel.ViewState,
    onOpenType: () -> Unit,
    onOpenGender: () -> Unit,
    onOpenWeight: () -> Unit,
    onOpenAge: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = AppSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
        item {
            FilterChip(
                selected = viewState.selectedType != null,
                onClick = onOpenType,
                label = {
                    val text = viewState.selectedType?.let {
                        stringResource(Res.string.adopt_filter_type_value, it.prettyName())
                    } ?: stringResource(Res.string.adopt_filter_type)
                    Text(text = text)
                }
            )
        }
        item {
            FilterChip(
                selected = viewState.selectedGender != null,
                onClick = onOpenGender,
                label = {
                    val text = viewState.selectedGender?.let {
                        stringResource(Res.string.adopt_filter_gender_value, it.prettyName())
                    } ?: stringResource(Res.string.adopt_filter_gender)
                    Text(text = text)
                }
            )
        }
        item {
            FilterChip(
                selected = viewState.weightRange != MIN_WEIGHT..MAX_WEIGHT,
                onClick = onOpenWeight,
                label = {
                    Text(
                        text = stringResource(
                            Res.string.adopt_filter_weight,
                            viewState.weightRange.start.toInt(),
                            viewState.weightRange.endInclusive.toInt()
                        )
                    )
                }
            )
        }
        item {
            FilterChip(
                selected = viewState.ageRange != MIN_AGE..MAX_AGE,
                onClick = onOpenAge,
                label = {
                    Text(
                        text = stringResource(
                            Res.string.adopt_filter_age,
                            viewState.ageRange.start.toInt(),
                            viewState.ageRange.endInclusive.toInt()
                        )
                    )
                }
            )
        }
        if (viewState.hasActiveFilters) {
            item {
                FilterChip(
                    selected = false,
                    onClick = { viewState.onAction(AdoptionFeedViewModel.Action.ClearFilters) },
                    label = { Text(text = stringResource(Res.string.adopt_filter_clear)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FeedBody(viewState: AdoptionFeedViewModel.ViewState, isExtended: Boolean) {
    val feedError = viewState.feedError
    when {
        viewState.isFeedLoading -> AppCircularLoader()

        feedError != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            AppErrorState(
                message = feedError,
                onRetry = { viewState.onAction(AdoptionFeedViewModel.Action.Retry) }
            )
        }

        else -> PullToRefreshBox(
            isRefreshing = viewState.isRefreshing,
            onRefresh = { viewState.onAction(AdoptionFeedViewModel.Action.Refresh) },
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                viewState.listings.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    if (viewState.hasActiveFilters) {
                        AppEmptyState(
                            icon = Icons.Rounded.SearchOff,
                            title = stringResource(Res.string.adopt_empty_filter_title),
                            description = stringResource(Res.string.adopt_empty_filter_subtitle),
                            actionLabel = stringResource(Res.string.adopt_filter_clear),
                            onAction = { viewState.onAction(AdoptionFeedViewModel.Action.ClearFilters) }
                        )
                    } else {
                        AppEmptyState(
                            icon = Icons.Rounded.Pets,
                            title = stringResource(Res.string.adopt_empty_title),
                            description = stringResource(Res.string.adopt_empty_subtitle)
                        )
                    }
                }

                isExtended -> LazyVerticalGrid(
                    columns = GridCells.Fixed(EXTENDED_GRID_COLUMNS),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(AppSpacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
                ) {
                    items(viewState.listings, key = { it.id }) { pet ->
                        AdoptionPetCard(
                            listing = pet,
                            onClick = { viewState.onAction(AdoptionFeedViewModel.Action.OpenDetails(pet.id)) }
                        )
                    }
                    if (viewState.hasMore) {
                        item(span = { GridItemSpan(EXTENDED_GRID_COLUMNS) }) {
                            PaginationFooter(
                                itemCount = viewState.listings.size,
                                isLoadingMore = viewState.isLoadingMore,
                                onLoadMore = { viewState.onAction(AdoptionFeedViewModel.Action.LoadMore) }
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
                        AdoptionPetCard(
                            listing = pet,
                            onClick = { viewState.onAction(AdoptionFeedViewModel.Action.OpenDetails(pet.id)) }
                        )
                    }
                    if (viewState.hasMore) {
                        item {
                            PaginationFooter(
                                itemCount = viewState.listings.size,
                                isLoadingMore = viewState.isLoadingMore,
                                onLoadMore = { viewState.onAction(AdoptionFeedViewModel.Action.LoadMore) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaginationFooter(itemCount: Int, isLoadingMore: Boolean, onLoadMore: () -> Unit) {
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

@Composable
private fun <T> SingleChoiceFilterDialog(
    title: String,
    options: List<T>,
    selected: T?,
    labelOf: (T) -> String,
    onSelect: (T?) -> Unit,
    onDismiss: () -> Unit
) {
    AppDialog(
        title = title,
        confirmText = null,
        onConfirm = onDismiss,
        onDismiss = onDismiss,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                options.forEach { option ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected == option,
                            onClick = { onSelect(if (selected == option) null else option) }
                        )
                        Text(
                            text = labelOf(option),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun RangeFilterDialog(
    title: String,
    valueRange: ClosedFloatingPointRange<Float>,
    initialRange: ClosedFloatingPointRange<Float>,
    formatLabel: @Composable (ClosedFloatingPointRange<Float>) -> String,
    onApply: (ClosedFloatingPointRange<Float>) -> Unit,
    onDismiss: () -> Unit
) {
    var currentRange by remember { mutableStateOf(initialRange) }
    AppDialog(
        title = title,
        confirmText = stringResource(CoreRes.string.core_apply),
        onConfirm = { onApply(currentRange) },
        onDismiss = onDismiss,
        content = {
            Column {
                Text(
                    text = formatLabel(currentRange),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(AppSpacing.md))
                RangeSlider(
                    value = currentRange,
                    onValueChange = { currentRange = it },
                    valueRange = valueRange
                )
            }
        }
    )
}

@Preview
@Composable
private fun AdoptionFeedEmptyPreview() {
    ScreenPreview {
        AdoptionFeedScreenCompact(viewState = AdoptionFeedViewModel.ViewState(isFeedLoading = false))
    }
}
