package com.pawsaver.app.feature.main.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun LocationMapPicker(
    modifier: Modifier,
    onLocationSelected: (latitude: Double, longitude: Double) -> Unit
)