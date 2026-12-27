package com.pawsaver.app.lost.ui.screens.locationpicker

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pawsaver.app.lost.resources.Res
import com.pawsaver.app.lost.resources.lost_picker_confirm
import com.pawsaver.app.lost.resources.lost_picker_title
import com.pawsaver.app.ui.components.AppButton
import com.pawsaver.app.ui.components.AppScaffold
import com.pawsaver.app.ui.components.LocationMapPicker
import com.pawsaver.app.ui.theme.AppSpacing
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LocationPickerScreen(viewState: LocationPickerViewModel.ViewState) {
    AppScaffold(
        title = stringResource(Res.string.lost_picker_title),
        onNavigateBack = { viewState.onAction(LocationPickerViewModel.Action.NavigateBack) },
        bottomBar = {
            Box(modifier = Modifier.padding(AppSpacing.lg)) {
                AppButton(
                    text = stringResource(Res.string.lost_picker_confirm),
                    onClick = { viewState.onAction(LocationPickerViewModel.Action.Confirm) }
                )
            }
        }
    ) { padding ->
        LocationMapPicker(
            modifier = Modifier.fillMaxSize().padding(padding),
            onLocationSelected = { lat, lon ->
                viewState.onAction(LocationPickerViewModel.Action.SelectCoordinates(lat, lon))
            }
        )
    }
}
